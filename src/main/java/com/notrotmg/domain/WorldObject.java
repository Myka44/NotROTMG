package com.notrotmg.domain;

/** Leaf object that can participate in a world composite tree and accept visitors. */
public interface WorldObject {
    String id();

    void accept(WorldVisitor visitor);
}
