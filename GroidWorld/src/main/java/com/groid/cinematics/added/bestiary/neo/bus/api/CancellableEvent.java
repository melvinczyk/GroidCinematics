/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 */
package com.groid.cinematics.added.bestiary.neo.bus.api;

import com.groid.cinematics.added.bestiary.neo.bus.api.Event;
import com.groid.cinematics.added.bestiary.neo.bus.api.ICancellableEvent;

public abstract class CancellableEvent
extends Event
implements ICancellableEvent {
    private boolean canceled;

    @Override
    public void setCanceled(boolean canceled) {
        this.canceled = canceled;
    }

    @Override
    public boolean isCanceled() {
        return this.canceled;
    }
}

