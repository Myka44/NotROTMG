package com.notrotmg.domain.projectile;

import com.notrotmg.domain.Position;
import com.notrotmg.domain.Vector2;

import java.util.Objects;
import java.util.UUID;

public final class MagicProjectileBuilder implements ProjectileBuilder {
    private static final double ELEMENTAL_DAMAGE_MULTIPLIER = 1.25;

    private final String element;
    private final ProjectileDefinitionFactory definitions;
    private Position position;
    private Vector2 trajectory;
    private String ownerId;
    private ProjectileSide side;
    private ProjectileSpec spec;

    public MagicProjectileBuilder(String element, ProjectileDefinitionFactory definitions) {
        if (element == null || element.isBlank()) {
            throw new IllegalArgumentException("A magic projectile requires an element");
        }
        this.element = element;
        this.definitions = Objects.requireNonNull(definitions);
    }

    @Override
    public void setMovement(Position position, Vector2 trajectory) {
        this.position = position;
        this.trajectory = trajectory;
    }

    @Override
    public void setOwner(String ownerId, ProjectileSide side) {
        this.ownerId = ownerId;
        this.side = side;
    }

    @Override
    public void setStats(ProjectileSpec spec) {
        this.spec = spec;
    }

    public String element() {
        return element;
    }

    @Override
    public Projectile build() {
        ProjectileSpec stats = Objects.requireNonNull(spec, "Projectile stats must be set before building");
        return new Projectile(
                UUID.randomUUID().toString(),
                ownerId,
                side,
                definitions.get(
                        stats.spriteId(),
                        stats.speed(),
                        stats.length(),
                        stats.damage() * ELEMENTAL_DAMAGE_MULTIPLIER,
                        stats.lifetimeSeconds()
                ),
                position,
                trajectory
        );
    }
}
