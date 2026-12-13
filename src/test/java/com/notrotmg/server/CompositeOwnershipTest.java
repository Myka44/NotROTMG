package com.notrotmg.server;

import com.notrotmg.domain.CharacterClass;
import com.notrotmg.domain.Position;
import com.notrotmg.domain.enemy.BossEnemy;
import com.notrotmg.protocol.clienttoserver.AttackInput;
import com.notrotmg.protocol.servertoclient.GameSnapshot;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CompositeOwnershipTest {
    @Test
    void spawningBossWithMinionsAddsTwoNestedMinionsAndDespawnCascades() {
        AuthoritativeGameWorld world = emptyWorld();

        BossEnemy boss = new BossEnemy("boss-x", new Position(400, 260));
        assertTrue(world.spawnWithMinions(boss));

        GameSnapshot snapshot = world.snapshot();
        assertEquals(3, snapshot.enemies().size());
        assertTrue(snapshot.enemies().stream()
                .anyMatch(enemy -> enemy.id().equals("boss-x-minion-1")));
        assertTrue(snapshot.enemies().stream()
                .anyMatch(enemy -> enemy.id().equals("boss-x-minion-2")));

        assertTrue(world.despawn("boss-x"));
        assertTrue(world.snapshot().enemies().isEmpty());
    }

    @Test
    void spawnBossCommandSpawnsMinionsAndUndoRemovesTheEncounter() {
        AuthoritativeGameWorld world = emptyWorld();
        BossEnemy boss = new BossEnemy("command-boss", new Position(400, 260));

        world.executeCommand(new SpawnBossCommand(world, boss));
        assertEquals(3, world.snapshot().enemies().size());

        assertTrue(world.undoLastCommand());
        assertTrue(world.snapshot().enemies().isEmpty());
    }

    @Test
    void debugBossSpawnCreatesBossWithMinions() {
        AuthoritativeGameWorld world = emptyWorld();
        world.spawnBoss(new Position(400, 260));

        assertEquals(3, world.snapshot().enemies().size());
    }

    @Test
    void bossDeathKillsItsMinions() {
        AuthoritativeGameWorld world = emptyWorld();
        BossEnemy boss = new BossEnemy("dying-boss", new Position(400, 260));
        world.spawnWithMinions(boss);

        boss.takeDamage(1000);
        world.tick();

        assertTrue(world.snapshot().enemies().isEmpty());
    }

    @Test
    void removingPlayerCascadesToOwnedProjectiles() {
        AuthoritativeGameWorld world = emptyWorld();
        world.addPlayer("player-1", CharacterClass.WARRIOR);
        world.acceptAttackInput("player-1", new AttackInput(200, 200, true));

        GameSnapshot afterAttack = world.tick();
        assertFalse(afterAttack.projectiles().isEmpty());

        world.removePlayer("player-1");
        assertTrue(world.snapshot().projectiles().isEmpty());
    }

    private AuthoritativeGameWorld emptyWorld() {
        AuthoritativeGameWorld world = new AuthoritativeGameWorld();
        world.despawn("slime-1");
        world.despawn("boss-1");
        return world;
    }
}
