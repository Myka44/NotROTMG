package com.notrotmg.domain;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * Depth-first iterator over a composite tree. It yields leaves only, so callers
 * can safely invoke {@link WorldNode#accept(WorldVisitor)} on every element
 * without visiting nested groups twice.
 */
public final class WorldNodeIterator implements GameIterator<WorldNode> {
    private final Deque<Iterator<WorldNode>> stack = new ArrayDeque<>();
    private WorldNode next;

    public WorldNodeIterator(List<? extends WorldNode> roots) {
        stack.push(List.<WorldNode>copyOf(roots).iterator());
        advance();
    }

    @Override
    public boolean hasNext() {
        return next != null;
    }

    @Override
    public WorldNode next() {
        if (next == null) {
            throw new NoSuchElementException("No more world nodes");
        }
        WorldNode current = next;
        advance();
        return current;
    }

    private void advance() {
        next = null;
        while (!stack.isEmpty()) {
            Iterator<WorldNode> iterator = stack.peek();
            if (!iterator.hasNext()) {
                stack.pop();
                continue;
            }
            WorldNode node = iterator.next();
            if (node instanceof WorldGroup group) {
                stack.push(group.children().iterator());
                continue;
            }
            next = node;
            return;
        }
    }
}
