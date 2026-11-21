/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.world.entity.Entity
 */
package com.groid.cinematics.added.bestiary.neo.neoforge.event.entity;

import com.groid.cinematics.added.bestiary.neo.bus.api.CancellableEvent;
import net.minecraft.world.entity.Entity;

public abstract class EntityEvent
extends CancellableEvent {
    private final Entity entity;

    protected EntityEvent(Entity entity) {
        this.entity = entity;
    }

    public Entity getEntity() {
        return this.entity;
    }
}

