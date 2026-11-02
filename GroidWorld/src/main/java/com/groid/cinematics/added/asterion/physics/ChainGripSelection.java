package com.groid.cinematics.added.asterion.physics;

import java.lang.ref.WeakReference;
import java.util.Collections;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;

public final class ChainGripSelection<W, P, C> {
    private final Map<W, Map<UUID, Grip<P, C>>> worlds = Collections.synchronizedMap(new WeakHashMap());

    public void select(W world, UUID id, P player, C chain) {
        this.worlds.computeIfAbsent(world, ignored -> new ConcurrentHashMap()).put(id, new Grip<P, C>(new WeakReference<P>(player), new WeakReference<C>(chain)));
    }

    public void toggle(W world, UUID id, P player, C chain) {
        Map selections = this.worlds.computeIfAbsent(world, ignored -> new ConcurrentHashMap());
        Grip existing = (Grip)selections.get(id);
        if (existing != null && existing.player.get() == player && existing.chain.get() == chain) {
            selections.remove(id);
        } else {
            selections.put(id, new Grip<P, C>(new WeakReference<P>(player), new WeakReference<C>(chain)));
        }
    }

    public C target(W world, UUID id, P player) {
        Map<UUID, Grip<P, C>> selections = this.worlds.get(world);
        if (selections == null) {
            return null;
        }
        Grip<P, C> grip = selections.get(id);
        if (grip == null) {
            return null;
        }
        Object chain = grip.chain.get();
        if (grip.player.get() != player || chain == null) {
            selections.remove(id);
            return null;
        }
        return (C)chain;
    }

    public void release(W world, UUID id) {
        Map<UUID, Grip<P, C>> selections = this.worlds.get(world);
        if (selections != null) {
            selections.remove(id);
        }
    }

    private record Grip<P, C>(WeakReference<P> player, WeakReference<C> chain) {
    }
}

