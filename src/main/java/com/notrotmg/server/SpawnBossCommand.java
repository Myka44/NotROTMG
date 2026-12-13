package com.notrotmg.server;

import com.notrotmg.domain.enemy.Enemy;
import com.notrotmg.domain.enemy.EnemyType;

import java.util.Objects;

/**
 * Concrete command that spawns a boss together with its minions and despawns
 * the whole encounter subtree when undone.
 */
public final class SpawnBossCommand implements GameCommand {
    private final AuthoritativeGameWorld world;
    private final Enemy boss;
    private boolean spawned;

    public SpawnBossCommand(AuthoritativeGameWorld world, Enemy boss) {
        this.world = Objects.requireNonNull(world);
        this.boss = Objects.requireNonNull(boss);
        if (boss.type() != EnemyType.BOSS) {
            throw new IllegalArgumentException("SpawnBossCommand requires a boss enemy");
        }
    }

    @Override
    public void execute() {
        if (spawned) {
            return;
        }
        if (!world.spawnWithMinions(boss)) {
            throw new IllegalStateException("Boss already present in world: " + boss.id());
        }
        spawned = true;
    }

    @Override
    public void undo() {
        if (!spawned) {
            return;
        }
        world.despawn(boss.id());
        spawned = false;
    }

    public String bossId() {
        return boss.id();
    }
}
