package com.notrotmg.client;

import com.notrotmg.domain.GameIterator;

import java.util.Iterator;
import java.util.List;

/** Iterates a listener list, typically backed by a {@link java.util.concurrent.CopyOnWriteArrayList}. */
public final class ListenerIterator implements GameIterator<GameClientListener> {
    private final Iterator<GameClientListener> delegate;

    public ListenerIterator(List<GameClientListener> listeners) {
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
