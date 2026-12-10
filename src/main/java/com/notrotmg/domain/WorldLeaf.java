package com.notrotmg.domain;

import java.util.List;
import java.util.Objects;

/** Composite leaf that wraps exactly one world object. */
public final class WorldLeaf implements WorldNode {
    private final WorldObject object;

    public WorldLeaf(WorldObject object) {
        this.object = Objects.requireNonNull(object);
    }

    public WorldObject object() {
        return object;
    }

    public String id() {
        return object.id();
    }

    @Override
    public void accept(WorldVisitor visitor) {
        object.accept(visitor);
    }

    @Override
    public GameIterator<WorldNode> iterator() {
        return new WorldNodeIterator(List.of(this));
    }

    @Override
    public int size() {
        return 1;
    }

    @Override
    public WorldNode add(WorldNode node) {
        throw new UnsupportedOperationException("WorldLeaf cannot contain children");
    }

    @Override
    public boolean remove(WorldNode node) {
        throw new UnsupportedOperationException("WorldLeaf has no children");
    }
}
