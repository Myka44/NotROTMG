package com.notrotmg.domain;

/**
 * Composite component. This is the safe variant: child management is declared
 * only on {@link WorldGroup}, so leaves do not expose meaningless add/remove
 * operations.
 */
public interface WorldNode {
    void accept(WorldVisitor visitor);

    GameIterator<WorldNode> iterator();

    int size();
}
