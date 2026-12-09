package com.notrotmg.server;

import com.notrotmg.domain.Entity;
import com.notrotmg.domain.Player;
import com.notrotmg.domain.Position;
import com.notrotmg.domain.WorldVisitor;
import com.notrotmg.domain.enemy.Enemy;
import com.notrotmg.domain.projectile.Projectile;

/** Finds the entity hit first by a projectile sweep along its current tick. */
public final class HitDetectionVisitor implements WorldVisitor {
    private final Projectile projectile;
    private final Position previousPosition;
    private Entity bestTarget;
    private double bestFraction = Double.POSITIVE_INFINITY;

    public HitDetectionVisitor(Projectile projectile, Position previousPosition) {
        this.projectile = projectile;
        this.previousPosition = previousPosition;
    }

    @Override
    public void visit(Player player) {
        consider(player);
    }

    @Override
    public void visit(Enemy enemy) {
        consider(enemy);
    }

    @Override
    public void visit(Projectile projectile) {
        // Projectiles are not valid sweep targets.
    }

    private void consider(Entity entity) {
        if (!entity.isAlive()) {
            return;
        }
        double fraction = ProjectileCollision.hitFraction(projectile, previousPosition, entity);
        if (fraction < bestFraction) {
            bestFraction = fraction;
            bestTarget = entity;
        }
    }

    public Entity bestTarget() {
        return bestTarget;
    }

    public double bestFraction() {
        return bestFraction;
    }
}
