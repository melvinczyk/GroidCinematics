/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.network.syncher.EntityDataAccessor
 *  net.minecraft.network.syncher.EntityDataSerializer
 *  net.minecraft.network.syncher.EntityDataSerializers
 *  net.minecraft.network.syncher.SynchedEntityData
 *  net.minecraft.util.Mth
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.level.Level
 *  net.minecraftforge.fluids.FluidType
 */
package com.groid.cinematics.added.lab.entity.visual.end_portal_visual;

import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraftforge.fluids.FluidType;

public class EndPortalVisualEntity
extends Entity {
    private static final EntityDataAccessor<Float> DATA_RADIUS = SynchedEntityData.defineId(EndPortalVisualEntity.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> DATA_DURATION = SynchedEntityData.defineId(EndPortalVisualEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_COLOR = SynchedEntityData.defineId(EndPortalVisualEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final int OPEN_DURATION = 10;
    private static final int CLOSE_DURATION = 10;
    @Nullable
    private UUID ownerUUID;
    @Nullable
    private Entity cachedOwner;

    public EndPortalVisualEntity(EntityType<? extends EndPortalVisualEntity> entityType, Level level) {
        super(entityType, level);
        this.noPhysics = true;
        this.blocksBuilding = false;
        this.noCulling = true;
    }

    protected void defineSynchedData() {
        this.getEntityData().define(DATA_RADIUS, Float.valueOf(8.0f));
        this.getEntityData().define(DATA_DURATION, 200);
        this.getEntityData().define(DATA_COLOR, 52479);
    }

    public void tick() {
        super.tick();
        if (this.tickCount >= this.getDuration()) {
            this.discard();
            return;
        }
        this.setDeltaMovement(0.0, 0.0, 0.0);
    }

    public float getScaleMultiplier(float partialTicks) {
        float age = (float)this.tickCount + partialTicks;
        float duration = this.getDuration();
        if (age < 10.0f) {
            float progress = age / 10.0f;
            return progress * progress;
        }
        if (age > duration - 10.0f) {
            float remainingTime = duration - age;
            float progress = remainingTime / 10.0f;
            return progress * progress;
        }
        return 1.0f;
    }

    public float getAlphaMultiplier(float partialTicks) {
        float age = (float)this.tickCount + partialTicks;
        float duration = this.getDuration();
        if (age < 10.0f) {
            return Mth.clamp((float)(age / 10.0f), (float)0.0f, (float)1.0f);
        }
        if (age > duration - 10.0f) {
            float remainingTime = duration - age;
            return Mth.clamp((float)(remainingTime / 10.0f), (float)0.0f, (float)1.0f);
        }
        return 1.0f;
    }

    public void setRadius(float radius) {
        this.getEntityData().set(DATA_RADIUS, Float.valueOf(Math.max(0.0f, radius)));
    }

    public float getRadius() {
        return ((Float)this.getEntityData().get(DATA_RADIUS)).floatValue();
    }

    public void setDuration(int duration) {
        this.getEntityData().set(DATA_DURATION, Math.max(1, duration));
    }

    public int getDuration() {
        return (Integer)this.getEntityData().get(DATA_DURATION);
    }

    public void setColor(int intHex) {
        this.getEntityData().set(DATA_COLOR, intHex);
    }

    public int getColor() {
        return (Integer)this.getEntityData().get(DATA_COLOR);
    }

    public float getColorR() {
        return (float)(this.getColor() >> 16 & 0xFF) / 255.0f;
    }

    public float getColorG() {
        return (float)(this.getColor() >> 8 & 0xFF) / 255.0f;
    }

    public float getColorB() {
        return (float)(this.getColor() & 0xFF) / 255.0f;
    }

    public void setOwner(@Nullable Entity owner) {
        if (owner != null) {
            this.ownerUUID = owner.getUUID();
            this.cachedOwner = owner;
        }
    }

    @Nullable
    public Entity getOwner() {
        return this.cachedOwner;
    }

    protected void addAdditionalSaveData(CompoundTag compound) {
        compound.putInt("Age", this.tickCount);
        compound.putInt("Duration", this.getDuration());
        compound.putFloat("Radius", this.getRadius());
        compound.putInt("Color", this.getColor());
        if (this.ownerUUID != null) {
            compound.putUUID("Owner", this.ownerUUID);
        }
    }

    protected void readAdditionalSaveData(CompoundTag compound) {
        this.tickCount = compound.getInt("Age");
        if (compound.contains("Duration")) {
            this.setDuration(compound.getInt("Duration"));
        }
        if (compound.contains("Radius")) {
            this.setRadius(compound.getFloat("Radius"));
        }
        if (compound.contains("Color")) {
            this.setColor(compound.getInt("Color"));
        }
        if (compound.hasUUID("Owner")) {
            this.ownerUUID = compound.getUUID("Owner");
        }
    }

    public boolean isPushable() {
        return false;
    }

    public boolean canBeCollidedWith() {
        return false;
    }

    public boolean isPushedByFluid(FluidType type) {
        return false;
    }

    public boolean isOnFire() {
        return false;
    }

    public boolean ignoreExplosion() {
        return true;
    }

    public boolean isPickable() {
        return false;
    }
}

