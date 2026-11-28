package com.notrotmg.domain.projectile;

import com.notrotmg.domain.Position;
import com.notrotmg.domain.Vector2;

import java.util.Objects;

/** Immutable intrinsic state shared by projectiles with identical final properties. */
public final class ProjectileDefinition implements ProjectileFlyweight {
    private final String spriteId;
    private final double speed;
    private final double length;
    private final double damage;
    private final double lifetimeSeconds;

    ProjectileDefinition(String spriteId, double speed, double length, double damage,
                         double lifetimeSeconds) {
        if (spriteId == null || spriteId.isBlank()) {
            throw new IllegalArgumentException("Projectile sprite ID cannot be blank");
        }
        if (speed < 0 || length < 0 || damage < 0) {
            throw new IllegalArgumentException("Projectile statistics cannot be negative");
        }
        if (lifetimeSeconds <= 0) {
            throw new IllegalArgumentException("Projectile lifetime must be positive");
        }
        this.spriteId = spriteId;
        this.speed = speed;
        this.length = length;
        this.damage = damage;
        this.lifetimeSeconds = lifetimeSeconds;
    }

    @Override public String spriteId() { return spriteId; }

    @Override public double speed() { return speed; }

    @Override public double length() { return length; }

    @Override public double damage() { return damage; }

    @Override public double lifetimeSeconds() { return lifetimeSeconds; }

    @Override
    public Position advance(Position position, Vector2 trajectory, double deltaSeconds) {
        return Objects.requireNonNull(position)
                .translated(Objects.requireNonNull(trajectory), speed * deltaSeconds);
    }
}
