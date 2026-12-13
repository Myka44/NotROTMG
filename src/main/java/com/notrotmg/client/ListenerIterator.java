package com.notrotmg.client;

import com.notrotmg.domain.GameIterator;

import java.util.Iterator;
import java.util.Queue;

/** Iterates a listener queue, typically backed by a {@link java.util.concurrent.ConcurrentLinkedQueue}. */
public final class ListenerIterator implements GameIterator<GameClientListener> {
    private final Iterator<GameClientListener> delegate;

    public ListenerIterator(Queue<GameClientListener> listeners) {
        this.delegate = listeners.iterator();
    }

    @Override
    public boolean hasNext() {
        return delegate.hasNext();
    }

    @Override
    public GameClientListener next() {
        return delegate.next();
    }
}
