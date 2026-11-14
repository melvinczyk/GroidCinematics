/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.world.damagesource.DamageSource
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EntityDimensions
 *  net.minecraft.world.entity.Pose
 *  net.minecraftforge.entity.PartEntity
 */
package com.groid.cinematics.added.exomech;

import com.groid.cinematics.added.exomech.MechEffectBridge;
import com.groid.cinematics.added.exomech.MechEntity;
import com.groid.cinematics.added.exomech.SiegeRules;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Pose;
import net.minecraftforge.entity.PartEntity;

public final class MechPart
extends PartEntity<MechEntity> {
    public final int index;

    public MechPart(MechEntity parent, int index) {
        super(parent);
        this.index = index;
        this.noPhysics = true;
        this.refreshDimensions();
    }

    protected void defineSynchedData() {
    }

    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    protected void addAdditionalSaveData(CompoundTag tag) {
    }

    public EntityDimensions getDimensions(Pose pose) {
        int type = this.getParent() == null ? 0 : ((MechEntity)this.getParent()).variant();
        float s = SiegeRules.scale(type) * (type == 2 ? SiegeRules.tailScale(this.index) : 1.0f);
        return EntityDimensions.scalable((float)((type == 2 ? 1.5f : (type == 1 ? 2.5f : 1.85f)) * s), (float)((type == 2 ? 1.7f : (type == 1 ? 2.65f : 1.65f)) * s));
    }

    public boolean isPickable() {
        return (this.index == 101 || this.index < ((MechEntity)this.getParent()).partCount()) && ((MechEntity)this.getParent()).active();
    }

    public boolean isAttackable() {
        return this.isPickable();
    }

    public boolean hurt(DamageSource source, float amount) {
        boolean accepted = ((MechEntity)this.getParent()).hurtPart(this.index, source, amount);
        if (accepted) {
            MechEffectBridge.arrow((MechEntity)this.getParent(), source.getDirectEntity(), source.getEntity());
            if (source.getDirectEntity() != null && source.getDirectEntity().isOnFire()) {
                ((MechEntity)this.getParent()).setSecondsOnFire(5);
            }
        }
        return accepted;
    }

    public boolean is(Entity other) {
        return this == other || this.getParent() == other;
    }

    public boolean shouldBeSaved() {
        return false;
    }
}

