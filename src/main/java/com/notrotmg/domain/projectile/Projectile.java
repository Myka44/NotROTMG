package com.notrotmg.domain.projectile;

import com.notrotmg.domain.Position;
import com.notrotmg.domain.Vector2;
import com.notrotmg.domain.WorldObject;
import com.notrotmg.domain.WorldVisitor;

import java.util.Objects;

public final class Projectile implements WorldObject {
    private final String id;
    private final String ownerId;
    private final ProjectileSide side;
    private final ProjectileFlyweight definition;
    private Vector2 trajectory;
    private Position position;
    private double remainingLifetimeSeconds;
    private double turnRateRadiansPerSecond;

    Projectile(
            String id,
            String ownerId,
            ProjectileSide side,
            ProjectileFlyweight definition,
            Position position,
            Vector2 trajectory
    ) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Projectile ID cannot be blank");
        }
        if (ownerId == null || ownerId.isBlank()) {
            throw new IllegalArgumentException("Projectile owner ID cannot be blank");
        }
        this.id = id;
        this.ownerId = ownerId;
        this.side = Objects.requireNonNull(side);
        this.definition = Objects.requireNonNull(definition);
        this.position = Objects.requireNonNull(position);
        this.trajectory = Objects.requireNonNull(trajectory).normalized();
        if (this.trajectory.equals(Vector2.ZERO)) {
            throw new IllegalArgumentException("Projectile trajectory cannot be zero");
        }
        this.remainingLifetimeSeconds = definition.lifetimeSeconds();
    }

    void setTurnRate(double radiansPerSecond) {
        if (!Double.isFinite(radiansPerSecond)) {
            throw new IllegalArgumentException("Projectile turn rate must be finite");
        }
        turnRateRadiansPerSecond = radiansPerSecond;
    }

    public void update(double deltaSeconds) {
        if (deltaSeconds < 0) {
            throw new IllegalArgumentException("Delta time cannot be negative");
        }
        position = definition.advance(position, trajectory, deltaSeconds);
        if (turnRateRadiansPerSecond != 0) {
            trajectory = trajectory.rotated(turnRateRadiansPerSecond * deltaSeconds).normalized();
        }
        remainingLifetimeSeconds = Math.max(0, remainingLifetimeSeconds - deltaSeconds);
    }

    public boolean isExpired() {
        return remainingLifetimeSeconds <= 0;
    }

    @Override
    public void accept(WorldVisitor visitor) {
        visitor.visit(this);
    }

    public String id() {
        return id;
    }

    public String ownerId() {
        return ownerId;
    }

    public ProjectileSide side() {
        return side;
    }

    public String spriteId() {
        return definition.spriteId();
    }

    public ProjectileFlyweight definition() {
        return definition;
    }

    public Position position() {
        return position;
    }

    public Vector2 trajectory() {
        return trajectory;
    }

    public double speed() {
        return definition.speed();
    }

    public double length() {
        return definition.length();
    }

    public double damage() {
        return definition.damage();
    }

    public double lifetimeSeconds() {
        return definition.lifetimeSeconds();
    }

    public double remainingLifetimeSeconds() {
        return remainingLifetimeSeconds;
    }
}
