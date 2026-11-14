/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.network.syncher.EntityDataAccessor
 *  net.minecraft.network.syncher.SynchedEntityData
 */
package com.groid.cinematics.added.bestiary.v21;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.SynchedEntityData;

public final class SyncBuilder {
    private final SynchedEntityData data;

    public SyncBuilder(SynchedEntityData data) {
        this.data = data;
    }

    public <T> SyncBuilder define(EntityDataAccessor<T> key, T value) {
        this.data.define(key, value);
        return this;
    }
}

