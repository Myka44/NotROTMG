package com.notrotmg.domain.projectile;

import com.notrotmg.domain.Position;
import com.notrotmg.domain.Vector2;

/** Shared projectile properties; movement receives the state unique to one projectile. */
public interface ProjectileFlyweight {
    String spriteId();

    double speed();

    double length();

    double damage();

    double lifetimeSeconds();

    Position advance(Position position, Vector2 trajectory, double deltaSeconds);
}
