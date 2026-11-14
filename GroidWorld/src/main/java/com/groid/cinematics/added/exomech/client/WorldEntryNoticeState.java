/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 */
package com.groid.cinematics.added.exomech.client;

public final class WorldEntryNoticeState {
    private boolean connected;
    private boolean pending;

    public void loggedIn() {
        if (this.connected) {
            return;
        }
        this.connected = true;
        this.pending = true;
    }

    public void loggedOut() {
        this.connected = false;
        this.pending = false;
    }

    public boolean consume(boolean ready, boolean enabled) {
        if (!this.pending || !ready) {
            return false;
        }
        this.pending = false;
        return enabled;
    }
}

