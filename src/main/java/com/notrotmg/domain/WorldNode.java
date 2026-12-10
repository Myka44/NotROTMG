package com.notrotmg.domain;

/**
 * Composite component. This is the transparent variant: child management is
 * declared on the component itself, so every node has the same API. Leaves
 * reject {@link #add(WorldNode)} and {@link #remove(WorldNode)} at runtime.
 */
public interface WorldNode {
    void accept(WorldVisitor visitor);

    GameIterator<WorldNode> iterator();

    int size();

    WorldNode add(WorldNode node);

    boolean remove(WorldNode node);
}
