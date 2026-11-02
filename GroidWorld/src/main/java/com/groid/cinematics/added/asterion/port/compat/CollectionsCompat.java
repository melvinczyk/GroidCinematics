package com.groid.cinematics.added.asterion.port.compat;

import java.util.Iterator;
import java.util.Set;

public final class CollectionsCompat {
    private CollectionsCompat() {
    }

    public static <T> T removeFirst(Set<T> values) {
        Iterator<T> iterator = values.iterator();
        T first = iterator.next();
        iterator.remove();
        return first;
    }
}

