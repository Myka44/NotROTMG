package com.notrotmg.domain;

/** Common traversal interface used by the Iterator pattern implementations. */
public interface GameIterator<T> {
    boolean hasNext();

    T next();
}
