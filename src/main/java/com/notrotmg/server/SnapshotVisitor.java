package com.notrotmg.server;

import com.notrotmg.domain.Player;
import com.notrotmg.domain.WorldVisitor;
import com.notrotmg.domain.enemy.Enemy;
import com.notrotmg.domain.projectile.Projectile;
import com.notrotmg.protocol.servertoclient.EnemySnapshot;
import com.notrotmg.protocol.servertoclient.PlayerSnapshot;
import com.notrotmg.protocol.servertoclient.ProjectileSnapshot;

import java.util.ArrayList;
import java.util.List;

/** Collects network snapshots for every visited world object. */
public final class SnapshotVisitor implements WorldVisitor {
    private final List<PlayerSnapshot> players = new ArrayList<>();
    private final List<EnemySnapshot> enemies = new ArrayList<>();
    private final List<ProjectileSnapshot> projectiles = new ArrayList<>();

    @Override
    public void visit(Player player) {
        players.add(new PlayerSnapshot(
                player.id(),
                (int) Math.round(player.position().x()),
                (int) Math.round(player.position().y()),
                (int) Math.round(player.size()),
                player.level(),
                player.currentHealth(),
                player.stats().maxHealth(),
                player.characterClass()
        ));
    }

    @Override
    public void visit(Enemy enemy) {
        enemies.add(new EnemySnapshot(
                enemy.id(),
                enemy.type(),
                (int) Math.round(enemy.position().x()),
                (int) Math.round(enemy.position().y()),
                (int) Math.round(enemy.size()),
                enemy.currentHealth(),
                enemy.stats().maxHealth(),
                enemy.accessories()
        ));
    }

    @Override
    public void visit(Projectile projectile) {
        projectiles.add(new ProjectileSnapshot(
                projectile.id(),
                projectile.spriteId(),
                projectile.position().x(),
                projectile.position().y(),
                projectile.trajectory().x(),
                projectile.trajectory().y(),
                projectile.length()
        ));
    }

    public List<PlayerSnapshot> players() {
        return List.copyOf(players);
    }

    public List<EnemySnapshot> enemies() {
        return List.copyOf(enemies);
    }

    public List<ProjectileSnapshot> projectiles() {
        return List.copyOf(projectiles);
    }
}
