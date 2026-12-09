package com.notrotmg.server;

import com.notrotmg.domain.GameIterator;

import java.util.Deque;
import java.util.Iterator;

/** Iterates command history kept in an {@link java.util.ArrayDeque}. */
public final class CommandHistoryIterator implements GameIterator<GameCommand> {
    private final Iterator<GameCommand> delegate;

    public CommandHistoryIterator(Deque<GameCommand> history) {
        this.delegate = history.iterator();
    }

    @Override
    public boolean hasNext() {
        return delegate.hasNext();
    }

    @Override
    public GameCommand next() {
        return delegate.next();
    }
}
