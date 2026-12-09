package com.notrotmg.server;

import com.notrotmg.common.logging.GameLogger;
import com.notrotmg.domain.Player;
import com.notrotmg.domain.WorldVisitor;
import com.notrotmg.domain.enemy.Enemy;
import com.notrotmg.domain.projectile.Projectile;

/** Logs diagnostic information for world objects. */
public final class DebugLogVisitor implements WorldVisitor {
    private final GameLogger logger = GameLogger.getInstance();

    @Override
    public void visit(Player player) {
        logger.log("Player " + player.id()
                + " hp=" + player.currentHealth() + "/" + player.stats().maxHealth());
    }

    @Override
    public void visit(Enemy enemy) {
        logger.log("Enemy " + enemy.id()
                + " type=" + enemy.type()
                + " hp=" + enemy.currentHealth() + "/" + enemy.stats().maxHealth());
    }

    @Override
    public void visit(Projectile projectile) {
        logger.log("Projectile " + projectile.id()
                + " owner=" + projectile.ownerId()
                + " damage=" + projectile.damage());
    }
}
