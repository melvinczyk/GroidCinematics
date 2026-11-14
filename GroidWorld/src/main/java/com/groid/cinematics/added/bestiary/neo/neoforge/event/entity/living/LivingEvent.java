/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.LivingEntity
 */
package com.groid.cinematics.added.bestiary.neo.neoforge.event.entity.living;

import com.groid.cinematics.added.bestiary.neo.neoforge.event.entity.EntityEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

public abstract class LivingEvent
extends EntityEvent {
    private final LivingEntity living;

    protected LivingEvent(LivingEntity entity) {
        super((Entity)entity);
        this.living = entity;
    }

    public LivingEntity getEntity() {
        return this.living;
    }
}

