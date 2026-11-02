package com.groid.cinematics.added.asterion.physics;

import java.util.function.LongSupplier;

public final class TickWorkBudget {
    private final LongSupplier clock;
    private final long started;
    private final long nanos;
    private int remaining;

    public TickWorkBudget(int operations, long nanos) {
        this(operations, nanos, System::nanoTime);
    }

    public TickWorkBudget(int operations, long nanos, LongSupplier clock) {
        this.remaining = operations;
        this.nanos = nanos;
        this.clock = clock;
        this.started = clock.getAsLong();
    }

    public boolean hasTime() {
        return this.remaining > 0 && this.clock.getAsLong() - this.started < this.nanos;
    }

    public boolean tryStep() {
        if (!this.hasTime()) {
            return false;
        }
        --this.remaining;
        return true;
    }
}

