package com.notrotmg.domain.enemy;

import com.notrotmg.domain.EntityStats;
import com.notrotmg.domain.Position;
import com.notrotmg.domain.projectile.AttackStrategy;
import com.notrotmg.domain.projectile.MagicProjectileBuilder;
import com.notrotmg.domain.projectile.ProjectileDefinitionFactory;
import com.notrotmg.domain.projectile.ProjectileSpec;
import com.notrotmg.domain.projectile.RadialShotStrategy;

import java.util.Objects;

public final class BossEnemy extends Enemy implements IPrototype<BossEnemy> {
    static final double SIZE = 64;
    private static final EntityStats STATS = EntityStats.builder()
            .maxHealth(500)
            .maxMana(100)
            .damage(35)
            .defense(18)
            .speed(90)
            .spellStrength(20)
            .build();
    private static final ProjectileSpec PROJECTILE =
            new ProjectileSpec("guardian-projectile", 35, 300, 14, 2);
    private static final AttackStrategy ATTACK_STRATEGY = new RadialShotStrategy(8);
    private static final double STOP_DISTANCE = 160;
    private static final double ATTACK_RANGE = 300;
    private static final double ATTACK_COOLDOWN_SECONDS = 2;
    private final ProjectileDefinitionFactory definitions;

    public BossEnemy(String id, Position position) {
        this(id, position, new ProjectileDefinitionFactory());
    }

    public BossEnemy(String id, Position position, ProjectileDefinitionFactory definitions) {
        super(
                id,
                "Ancient Guardian",
                EnemyType.BOSS,
                position,
                SIZE,
                STATS,
                PROJECTILE,
                ATTACK_STRATEGY,
                () -> new MagicProjectileBuilder("arcane", definitions),
                STOP_DISTANCE,
                ATTACK_RANGE,
                ATTACK_COOLDOWN_SECONDS
        );
        this.definitions = Objects.requireNonNull(definitions);
    }

    @Override
    public BossEnemy copy() {
        return copy(id(), position());
    }

    @Override
    public BossEnemy copy(String id, Position position) {
        return new BossEnemy(id, position, definitions);
    }

}
