package com.notrotmg.domain;

import com.notrotmg.domain.enemy.Enemy;
import com.notrotmg.domain.projectile.Projectile;

/** Visitor contract for operations over the world object hierarchy. */
public interface WorldVisitor {
    void visit(Player player);

    void visit(Enemy enemy);

    void visit(Projectile projectile);
}
