package com.notrotmg.domain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Composite node that treats a group of world nodes as a single world node.
 * Transparent variant: child management is part of {@link WorldNode}.
 */
public class WorldGroup implements WorldNode {
    private final List<WorldNode> children = new ArrayList<>();

    @Override
    public WorldGroup add(WorldNode node) {
        children.add(Objects.requireNonNull(node));
        return this;
    }

    /**
     * Removes the exact node reference from this group or any nested group.
     * Domain objects should be wrapped in a {@link WorldLeaf} before calling.
     */
    @Override
    public boolean remove(WorldNode node) {
        Objects.requireNonNull(node);
        if (children.remove(node)) {
            return true;
        }
        for (WorldNode child : children) {
            if (child instanceof WorldGroup group && group.remove(node)) {
                return true;
            }
        }
        return false;
    }

    List<WorldNode> children() {
        return Collections.unmodifiableList(children);
    }

    @Override
    public void accept(WorldVisitor visitor) {
        Objects.requireNonNull(visitor);
        for (WorldNode child : children) {
            child.accept(visitor);
        }
    }

    @Override
    public GameIterator<WorldNode> iterator() {
        return new WorldNodeIterator(children);
    }

    @Override
    public int size() {
        int total = 0;
        for (WorldNode child : children) {
            total += child.size();
        }
        return total;
    }
}
