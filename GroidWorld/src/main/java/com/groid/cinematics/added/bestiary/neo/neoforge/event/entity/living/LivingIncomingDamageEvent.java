/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.world.damagesource.DamageSource
 *  net.minecraft.world.entity.LivingEntity
 */
package com.groid.cinematics.added.bestiary.neo.neoforge.event.entity.living;

import com.groid.cinematics.added.bestiary.neo.bus.api.ICancellableEvent;
import com.groid.cinematics.added.bestiary.neo.neoforge.common.damagesource.DamageContainer;
import com.groid.cinematics.added.bestiary.neo.neoforge.event.entity.living.LivingEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;

public class LivingIncomingDamageEvent
extends LivingEvent
implements ICancellableEvent {
    private final DamageSource source;
    private final float original;
    private float amount;
    private boolean canceled;

    public LivingIncomingDamageEvent(LivingEntity entity, DamageSource source, float amount) {
        super(entity);
        this.source = source;
        this.original = amount;
        this.amount = amount;
    }

    public DamageSource getSource() {
        return this.source;
    }

    public float getAmount() {
        return this.amount;
    }

    public void setAmount(float amount) {
        this.amount = amount;
    }

    public float getOriginalAmount() {
        return this.original;
    }

    public void addReductionModifier(DamageContainer.Reduction type, DamageContainer.IReductionFunction f) {
    }

    @Override
    public void setCanceled(boolean canceled) {
        this.canceled = canceled;
    }

    @Override
    public boolean isCanceled() {
        return this.canceled;
    }
}

