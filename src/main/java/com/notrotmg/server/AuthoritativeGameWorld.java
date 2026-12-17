package com.notrotmg.server;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

import com.notrotmg.common.logging.GameLogger;
import com.notrotmg.domain.CharacterClass;
import com.notrotmg.domain.Entity;
import com.notrotmg.domain.GameIterator;
import com.notrotmg.domain.GameRules;
import com.notrotmg.domain.Player;
import com.notrotmg.domain.Position;
import com.notrotmg.domain.Vector2;
import com.notrotmg.domain.WorldBounds;
import com.notrotmg.domain.WorldGroup;
import com.notrotmg.domain.WorldLeaf;
import com.notrotmg.domain.WorldNode;
import com.notrotmg.domain.WorldObject;
import com.notrotmg.domain.enemy.Enemy;
import com.notrotmg.domain.enemy.EnemyFactory;
import com.notrotmg.domain.enemy.EnemyType;
import com.notrotmg.domain.item.ArcherItemFactory;
import com.notrotmg.domain.item.CharacterItemFactory;
import com.notrotmg.domain.item.EquipmentSlot;
import com.notrotmg.domain.item.WarriorItemFactory;
import com.notrotmg.domain.item.WizardItemFactory;
import com.notrotmg.domain.item.mediator.ConcreteInventoryMediator;
import com.notrotmg.domain.item.mediator.EnemyInventoryColleague;
import com.notrotmg.domain.item.mediator.PlayerInventoryColleague;
import com.notrotmg.domain.item.mediator.InventoryMediator;
import com.notrotmg.domain.item.mediator.InventoryColleague;
import com.notrotmg.domain.projectile.Projectile;
import com.notrotmg.domain.projectile.ProjectileDefinitionFactory;
import com.notrotmg.domain.projectile.ProjectileSide;
import com.notrotmg.protocol.clienttoserver.AttackInput;
import com.notrotmg.protocol.clienttoserver.PlayerInput;
import com.notrotmg.protocol.servertoclient.CombatEvent;
import com.notrotmg.protocol.servertoclient.GameSnapshot;
import com.notrotmg.protocol.servertoclient.InventorySnapshot;

/** Application service that owns and updates all authoritative domain entities. */
public final class AuthoritativeGameWorld {
    private static final int STARTING_WEAPON_INVENTORY_SLOT = 0;
    private static final int[][] SPAWN_POSITIONS = {
            {64, 64},
            {GameRules.WORLD_WIDTH - GameRules.PLAYER_SIZE - 64, 64},
            {64, GameRules.WORLD_HEIGHT - GameRules.PLAYER_SIZE - 64},
            {
                GameRules.WORLD_WIDTH - GameRules.PLAYER_SIZE - 64,
                GameRules.WORLD_HEIGHT - GameRules.PLAYER_SIZE - 64
            }
    };

    private final WorldBounds bounds = new WorldBounds(
            GameRules.WORLD_WIDTH,
            GameRules.WORLD_HEIGHT
    );
    private final WorldGroup world = new WorldGroup();
    private final WorldGroup playersGroup = new WorldGroup();
    private final WorldGroup enemiesGroup = new WorldGroup();
    private final WorldGroup orphanProjectiles = new WorldGroup();
    private final Map<String, ActorGroup> actorGroups = new LinkedHashMap<>();
    private final List<CombatEvent> combatEvents = new ArrayList<>();
    private final SnapshotMapper snapshotMapper;
    private final CommandInvoker commandInvoker = new CommandInvoker();
    private final ProjectileDefinitionFactory projectileDefinitions = new ProjectileDefinitionFactory();
    private final EnemySpawner enemySpawner = new EnemySpawner();
    private final GameLogger logger = GameLogger.getInstance();
    private long nextDebugSpawnId = 1;

    private final InventoryMediator inventoryMediator = new ConcreteInventoryMediator();

    private final Map<String, String> enemyKillerIds = new LinkedHashMap<>();
    private final Set<String> inventoryUpdatePlayerIds = new LinkedHashSet<>();

    private final Map<String, InventoryColleague> inventoryColleagues = new LinkedHashMap<>();

    public AuthoritativeGameWorld() {
        this(new SnapshotMapper());
    }

    public AuthoritativeGameWorld(SnapshotMapper snapshotMapper) {
        this.snapshotMapper = Objects.requireNonNull(snapshotMapper);
        world.add(playersGroup).add(enemiesGroup).add(orphanProjectiles);
        commandInvoker.execute(new SpawnEnemyCommand(
                this,
                EnemyFactory.create(EnemyType.REGULAR, "slime-1", new Position(220, 170), projectileDefinitions)
        ));
        commandInvoker.execute(new SpawnBossCommand(
                this,
                EnemyFactory.create(EnemyType.BOSS, "boss-1", new Position(400, 260), projectileDefinitions)
        ));
    }

    public synchronized GameSnapshot addPlayer(String playerId, CharacterClass characterClass) {
        Objects.requireNonNull(characterClass);
        if (!actorGroups.containsKey(playerId)) {
            int spawnSlot = firstAvailableSpawnSlot();
            int[] spawn = SPAWN_POSITIONS[spawnSlot];
            Player player = new Player(
                    playerId,
                    spawnSlot,
                    new Position(spawn[0], spawn[1]),
                    characterClass
            );
            addStartingItems(player);
            registerActor(player, playersGroup, false);
        }
        return snapshot();
    }

    private CharacterClass _randomClass() {
    List<CharacterClass> classes = new ArrayList<>(List.of(
        CharacterClass.WARRIOR,
        CharacterClass.ARCHER,
        CharacterClass. WIZARD
    ));

    Collections.shuffle(classes, ThreadLocalRandom.current());
    return classes.get(0);
}

    public synchronized GameSnapshot removePlayer(String playerId) {
        if (findPlayer(playerId) != null) {
            removeActor(playerId);
        }
        return snapshot();
    }

    public synchronized void acceptInput(String playerId, PlayerInput input) {
        Player player = findPlayer(playerId);
        if (player != null) {
            player.movementDirection(new Vector2(input.horizontal(), input.vertical()));
        }
    }

    public synchronized boolean teleportPlayer(String playerId, Position position) {
        Objects.requireNonNull(position);
        if (!Double.isFinite(position.x()) || !Double.isFinite(position.y())) {
            throw new IllegalArgumentException("Teleport coordinates must be finite");
        }
        Player player = findPlayer(playerId);
        if (player == null) {
            return false;
        }
        player.movementDirection(Vector2.ZERO);
        player.setPosition(bounds.clamp(position, player.size()));
        return true;
    }

    public synchronized boolean setPlayerInvincible(String playerId, boolean invincible) {
        Player player = findPlayer(playerId);
        if (player == null) {
            return false;
        }
        player.invincible(invincible);
        return true;
    }

    public synchronized void acceptAttackInput(String playerId, AttackInput input) {
        Player player = findPlayer(playerId);
        if (player != null) {
            player.attackInput(new Position(input.targetX(), input.targetY()), input.firing());
        }
    }

    public synchronized void equipItem(String playerId, int inventorySlot) {
        inventoryMediator.equip(playerId, inventorySlot);
    }

    public synchronized boolean unequipItem(String playerId, EquipmentSlot equipmentSlot) {
        return inventoryMediator.unequip(playerId, equipmentSlot);
    }

    public synchronized boolean dropItem(String playerId, int inventorySlot) {
        return inventoryMediator.drop(playerId, inventorySlot);
    }

    public synchronized Optional<InventorySnapshot> inventorySnapshot(String playerId) {
        Player player = findPlayer(playerId);
        return player == null
                ? Optional.empty()
                : Optional.of(snapshotMapper.inventorySnapshot(player.inventory()));
    }

    public synchronized GameSnapshot tick() {
        combatEvents.clear();
        List<Player> players = actors(playersGroup, Player.class);
        List<Enemy> enemies = actors(enemiesGroup, Enemy.class);

        players.forEach(player -> player.move(GameRules.FIXED_DELTA_SECONDS, bounds));
        players.forEach(player -> addAttack(player.updateAttack(GameRules.FIXED_DELTA_SECONDS)));
        for (Enemy enemy : enemies) {
            Player target = nearestLivingPlayer(enemy, players);
            if (target != null) {
                addAttack(enemy.update(target.center(), GameRules.FIXED_DELTA_SECONDS, bounds));
            }
        }

        List<Projectile> projectiles = actors(world, Projectile.class);
        for (Projectile projectile : projectiles) {
            Position previousPosition = projectile.position();
            projectile.update(GameRules.FIXED_DELTA_SECONDS);

            Entity target = firstHitTarget(projectile, previousPosition);
            if (target != null) {
                int previousHealth = target.currentHealth();
                target.takeDamage(projectile.damage());
                if (target.currentHealth() < previousHealth) {
                    CombatEvent.Kind kind = target instanceof Player
                            ? CombatEvent.Kind.PLAYER_HIT
                            : CombatEvent.Kind.ENEMY_HIT;
                    combatEvents.add(new CombatEvent(kind, ""));
                }
                if (target instanceof Enemy enemy
                        && !enemy.isAlive()
                        && projectile.side() == ProjectileSide.PLAYER) {
                    enemyKillerIds.put(enemy.id(), projectile.ownerId());
                }
                removeProjectile(projectile);
            } else if (projectile.isExpired() || isOutsideWorld(projectile)) {
                removeProjectile(projectile);
            }
        }

        List<String> deadEnemyIds = new ArrayList<>();
        for (Enemy enemy : actors(enemiesGroup, Enemy.class)) {
            if (!enemy.isAlive()) {
                deadEnemyIds.add(enemy.id());
            }
        }
        for (String deadEnemyId : deadEnemyIds) {
            ActorGroup deadGroup = actorGroups.get(deadEnemyId);
            if (deadGroup != null && deadGroup.actor() instanceof Enemy deadEnemy) {
                String killerId = enemyKillerIds.remove(deadEnemy.id());
                Player killer = killerId == null ? null : findPlayer(killerId);
                if (killer != null) {
                    InventoryColleague colleague = inventoryColleagues.get(deadEnemy.id());
                    if (colleague instanceof EnemyInventoryColleague enemyColleague
                            && enemyColleague.notifyDefeated(killer.id())) {
                        inventoryUpdatePlayerIds.add(killer.id());
                    }
                }
                if (deadEnemy.type() == EnemyType.BOSS) {
                    killBossMinions(deadEnemy);
                }
            }
            if (actorGroups.containsKey(deadEnemyId)) {
                removeActor(deadEnemyId);
            }
        }

        enemySpawner.tick(
                        GameRules.FIXED_DELTA_SECONDS,
                        players,
                        actors(enemiesGroup, Enemy.class),
                        bounds,
                        projectileDefinitions
                )
                .ifPresent(this::spawnWithMinions);

        return snapshot();
    }

    public synchronized boolean spawn(Enemy enemy) {
        return spawn(enemy, false);
    }

    /**
     * Spawns an enemy and, for a boss, attaches two regular enemies as minions
     * to that boss's subtree.
     */
    public synchronized boolean spawnWithMinions(Enemy enemy) {
        Objects.requireNonNull(enemy);
        return spawn(enemy, enemy.type() == EnemyType.BOSS);
    }

    private boolean spawn(Enemy enemy, boolean withMinions) {
        Objects.requireNonNull(enemy);
        if (actorGroups.containsKey(enemy.id())) {
            return false;
        }
        ActorGroup group = registerActor(enemy, enemiesGroup, withMinions);
        new WorldLeaf(enemy).accept(new DebugLogVisitor());
        if (withMinions) {
            spawnBossMinions(enemy, group);
        }
        return true;
    }

    public synchronized boolean despawn(String enemyId) {
        Objects.requireNonNull(enemyId);
        ActorGroup group = actorGroups.get(enemyId);
        if (group == null || !(group.actor() instanceof Enemy)) {
            return false;
        }
        removeActor(enemyId);
        return true;
    }

    public synchronized void executeCommand(GameCommand command) {
        commandInvoker.execute(Objects.requireNonNull(command));
    }

    public synchronized void spawnEnemy(EnemyType type, Position position) {
        Objects.requireNonNull(type);
        Objects.requireNonNull(position);
        String enemyId = "debug-" + nextDebugSpawnId++;
        executeCommand(new SpawnEnemyCommand(this,
                EnemyFactory.create(type, enemyId, position, projectileDefinitions)));
    }

    public synchronized void spawnBoss(Position position) {
        Objects.requireNonNull(position);
        String bossId = "debug-boss-" + nextDebugSpawnId++;
        executeCommand(new SpawnBossCommand(this,
                EnemyFactory.create(EnemyType.BOSS, bossId, position, projectileDefinitions)));
    }

    public synchronized boolean undoLastCommand() {
        logger.log("Undoing command");
        return commandInvoker.undo();
    }

    public synchronized boolean redoLastCommand() {
        logger.log("Redoing command");
        return commandInvoker.redo();
    }

    public synchronized GameSnapshot snapshot() {
        SnapshotVisitor visitor = new SnapshotVisitor();
        GameIterator<WorldNode> iterator = world.iterator();
        while (iterator.hasNext()) {
            iterator.next().accept(visitor);
        }
        return snapshotMapper.gameSnapshot(visitor);
    }

    public synchronized List<CombatEvent> drainCombatEvents() {
        List<CombatEvent> events = List.copyOf(combatEvents);
        combatEvents.clear();
        return events;
    }

    public synchronized List<String> drainInventoryUpdatePlayerIds() {
        List<String> playerIds = List.copyOf(inventoryUpdatePlayerIds);
        inventoryUpdatePlayerIds.clear();
        return playerIds;
    }

    private void addAttack(List<Projectile> attack) {
        if (attack.isEmpty()) {
            return;
        }
        attack.forEach(projectile -> {
            ActorGroup owner = actorGroups.get(projectile.ownerId());
            WorldGroup parent = owner == null ? orphanProjectiles : owner.projectiles();
            parent.add(new WorldLeaf(projectile));
        });
        // A spread or radial attack is one event, regardless of its projectile count.
        Projectile first = attack.get(0);
        CombatEvent.Kind kind = first.side() == ProjectileSide.PLAYER
                ? CombatEvent.Kind.PLAYER_SHOT
                : CombatEvent.Kind.ENEMY_SHOT;
        combatEvents.add(new CombatEvent(kind, first.spriteId()));
    }

    private Player nearestLivingPlayer(Enemy enemy, List<Player> players) {
        Position origin = enemy.center();
        return players.stream()
                .filter(Player::isAlive)
                .min(Comparator.comparingDouble(player -> squaredDistance(origin, player.center())))
                .orElse(null);
    }

    private static double squaredDistance(Position first, Position second) {
        double dx = first.x() - second.x();
        double dy = first.y() - second.y();
        return dx * dx + dy * dy;
    }

    private Entity firstHitTarget(Projectile projectile, Position previousPosition) {
        HitDetectionVisitor visitor = new HitDetectionVisitor(projectile, previousPosition);
        WorldGroup targets = projectile.side() == ProjectileSide.PLAYER ? enemiesGroup : playersGroup;
        targets.accept(visitor);
        return visitor.bestTarget();
    }

    private void removeProjectile(Projectile projectile) {
        ActorGroup owner = actorGroups.get(projectile.ownerId());
        WorldGroup parent = owner == null ? orphanProjectiles : owner.projectiles();
        removeNode(parent, projectile.id());
    }

    private ActorGroup registerActor(WorldObject actor, WorldGroup parent, boolean withMinions) {
        ActorGroup group = createActorGroup(actor, parent, withMinions);
        parent.add(group.group());
        actorGroups.put(actor.id(), group);
        if (actor instanceof Player player) {
            InventoryColleague colleague = new PlayerInventoryColleague(player);
            inventoryMediator.addColleague(colleague);
            inventoryColleagues.put(actor.id(), colleague);
        } else if (actor instanceof Enemy enemy) {
            InventoryColleague colleague = new EnemyInventoryColleague(enemy);
            inventoryMediator.addColleague(colleague);
            inventoryColleagues.put(actor.id(), colleague);
        }
        return group;
    }

    private ActorGroup createActorGroup(WorldObject actor, WorldGroup parent, boolean withMinions) {
        WorldGroup group = new WorldGroup();
        group.add(new WorldLeaf(actor));
        WorldGroup projectileGroup = new WorldGroup();
        group.add(projectileGroup);
        WorldGroup minionGroup = withMinions ? new WorldGroup() : null;
        if (minionGroup != null) {
            group.add(minionGroup);
        }
        return new ActorGroup(actor, parent, group, projectileGroup, minionGroup);
    }

    private void spawnBossMinions(Enemy boss, ActorGroup bossGroup) {
        WorldGroup minions = bossGroup.minions();
        if (minions == null) {
            return;
        }
        double minionSize = EnemyFactory.sizeOf(EnemyType.REGULAR);
        for (int index = 1; index <= 2; index++) {
            String minionId = boss.id() + "-minion-" + index;
            if (actorGroups.containsKey(minionId)) {
                continue;
            }
            Position spawnPosition = bounds.clamp(new Position(
                    boss.position().x() + index * 40,
                    boss.position().y() + 30
            ), minionSize);
            Enemy minion = EnemyFactory.create(
                    EnemyType.REGULAR,
                    minionId,
                    spawnPosition,
                    projectileDefinitions
            );
            registerActor(minion, minions, false);
            new WorldLeaf(minion).accept(new DebugLogVisitor());
        }
    }

    private void killBossMinions(Enemy boss) {
        ActorGroup bossGroup = actorGroups.get(boss.id());
        if (bossGroup == null || bossGroup.minions() == null) {
            return;
        }
        GameIterator<WorldNode> iterator = bossGroup.minions().iterator();
        while (iterator.hasNext()) {
            WorldNode node = iterator.next();
            if (node instanceof WorldLeaf leaf && leaf.object() instanceof Enemy minion && minion.isAlive()) {
                minion.takeDamage(minion.currentHealth() + minion.stats().defense() + 1);
            }
        }
    }

    private boolean removeActor(String actorId) {
        ActorGroup actor = actorGroups.get(actorId);
        if (actor == null) {
            return false;
        }
        enemyKillerIds.remove(actorId);
        inventoryColleagues.remove(actorId);
        List<String> actorIds = new ArrayList<>();
        collectActorIds(actor.group(), actorIds);
        for (String id : actorIds) {
            actorGroups.remove(id);
        }
        actor.parent().remove(actor.group());
        return true;
    }

    private void collectActorIds(WorldGroup group, List<String> actorIds) {
        GameIterator<WorldNode> iterator = group.iterator();
        while (iterator.hasNext()) {
            WorldNode node = iterator.next();
            if (node instanceof WorldLeaf leaf) {
                WorldObject object = leaf.object();
                if (!(object instanceof Projectile)) {
                    actorIds.add(object.id());
                }
            }
        }
    }

    private void removeNode(WorldGroup group, String id) {
        GameIterator<WorldNode> iterator = group.iterator();
        while (iterator.hasNext()) {
            WorldNode node = iterator.next();
            if (node instanceof WorldLeaf leaf && leaf.id().equals(id)) {
                group.remove(node);
                return;
            }
        }
    }

    private boolean isOutsideWorld(Projectile projectile) {
        double margin = projectile.length();
        Position position = projectile.position();
        return position.x() < -margin
                || position.y() < -margin
                || position.x() > bounds.width() + margin
                || position.y() > bounds.height() + margin;
    }

    private void addStartingItems(Player player) {
        CharacterItemFactory itemFactory = itemFactoryFor(player.characterClass());
        player.addItem(itemFactory.createWeapon());
        player.addItem(itemFactory.createArmor());
        player.addItem(itemFactory.createAbility());
        player.addItem(itemFactory.createRing());
        player.equipFromInventorySlot(STARTING_WEAPON_INVENTORY_SLOT);
    }

    private CharacterItemFactory itemFactoryFor(CharacterClass characterClass) {
        return switch (characterClass) {
            case WARRIOR -> new WarriorItemFactory(projectileDefinitions);
            case WIZARD -> new WizardItemFactory(projectileDefinitions);
            case ARCHER -> new ArcherItemFactory(projectileDefinitions);
        };
    }

    private int firstAvailableSpawnSlot() {
        List<Player> players = actors(playersGroup, Player.class);
        for (int slot = 0; slot < SPAWN_POSITIONS.length; slot++) {
            int candidate = slot;
            boolean occupied = players.stream()
                    .anyMatch(player -> player.spawnSlot() == candidate);
            if (!occupied) {
                return slot;
            }
        }
        throw new IllegalStateException("No player spawn slot is available");
    }

    private Player requirePlayer(String playerId) {
        Player player = findPlayer(playerId);
        if (player == null) {
            throw new IllegalArgumentException("Unknown player: " + playerId);
        }
        return player;
    }

    private Player findPlayer(String playerId) {
        ActorGroup group = actorGroups.get(playerId);
        if (group == null || !(group.actor() instanceof Player player)) {
            return null;
        }
        return player;
    }

    private <T extends WorldObject> List<T> actors(WorldGroup group, Class<T> type) {
        List<T> result = new ArrayList<>();
        GameIterator<WorldNode> iterator = group.iterator();
        while (iterator.hasNext()) {
            WorldNode node = iterator.next();
            if (node instanceof WorldLeaf leaf && type.isInstance(leaf.object())) {
                result.add(type.cast(leaf.object()));
            }
        }
        return result;
    }

    private record ActorGroup(
            WorldObject actor,
            WorldGroup parent,
            WorldGroup group,
            WorldGroup projectiles,
            WorldGroup minions
    ) {
    }

    public synchronized boolean setPlayerName(String playerId, String newPlayerId) {
        Player player = findPlayer(playerId);
        if (player == null) {
            return false;
        }
        if (newPlayerId == null || newPlayerId.isBlank()) {
            throw new IllegalArgumentException("Player name cannot be blank");
        }
        if (!newPlayerId.equals(playerId) && actorGroups.containsKey(newPlayerId)) {
            throw new IllegalArgumentException("Player name already in use: " + newPlayerId);
        }
        if (newPlayerId.equals(playerId)) {
            return true;
        }
        player.setId(newPlayerId);
        inventoryMediator.renameColleague(playerId, newPlayerId);
        ActorGroup group = actorGroups.remove(playerId);
        actorGroups.put(newPlayerId, group);
        InventoryColleague colleague = inventoryColleagues.remove(playerId);
        if (colleague != null) {
            inventoryColleagues.put(newPlayerId, colleague);
        }
        return true;
    }
}
