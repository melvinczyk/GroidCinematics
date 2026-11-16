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
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.util.Mth
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.level.Level
 *  net.minecraftforge.fluids.FluidType
 */
package com.groid.cinematics.added.lab.entity.visual.attack_indicator;

import com.groid.cinematics.added.lab.LabEntities;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraftforge.fluids.FluidType;

public class AttackIndicatorRadiusEntity
extends Entity {
    private static final EntityDataAccessor<Float> DATA_RADIUS = SynchedEntityData.defineId(AttackIndicatorRadiusEntity.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> DATA_COLOR = SynchedEntityData.defineId(AttackIndicatorRadiusEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_DURATION = SynchedEntityData.defineId(AttackIndicatorRadiusEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_FOLLOW_OWNER = SynchedEntityData.defineId(AttackIndicatorRadiusEntity.class, (EntityDataSerializer)EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_REVERSE = SynchedEntityData.defineId(AttackIndicatorRadiusEntity.class, (EntityDataSerializer)EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Float> DATA_OUTER_ALPHA = SynchedEntityData.defineId(AttackIndicatorRadiusEntity.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_INNER_ALPHA = SynchedEntityData.defineId(AttackIndicatorRadiusEntity.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> DATA_FADE_IN = SynchedEntityData.defineId(AttackIndicatorRadiusEntity.class, (EntityDataSerializer)EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_FADE_OUT = SynchedEntityData.defineId(AttackIndicatorRadiusEntity.class, (EntityDataSerializer)EntityDataSerializers.BOOLEAN);
    @Nullable
    private UUID ownerUUID;
    @Nullable
    private Entity cachedOwner;

    public AttackIndicatorRadiusEntity(EntityType<? extends AttackIndicatorRadiusEntity> entityType, Level level) {
        super(entityType, level);
        this.noPhysics = true;
        this.blocksBuilding = false;
        this.noCulling = true;
    }

    public static AttackIndicatorRadiusEntity createIndicator(Level level, double x, double y, double z, @Nullable Entity owner, float radius, int duration, int color) {
        AttackIndicatorRadiusEntity indicator = new AttackIndicatorRadiusEntity((EntityType<? extends AttackIndicatorRadiusEntity>)((EntityType)LabEntities.ATTACK_INDICATOR_RADIUS.get()), level);
        indicator.setPos(x, y, z);
        indicator.setRadius(radius);
        indicator.setDuration(duration);
        indicator.setColor(color);
        if (owner != null) {
            indicator.setOwner(owner);
        }
        level.addFreshEntity(indicator);
        return indicator;
    }

    protected void defineSynchedData() {
        this.getEntityData().define(DATA_RADIUS, Float.valueOf(3.0f));
        this.getEntityData().define(DATA_COLOR, 0xFF0000);
        this.getEntityData().define(DATA_DURATION, 100);
        this.getEntityData().define(DATA_FOLLOW_OWNER, false);
        this.getEntityData().define(DATA_REVERSE, false);
        this.getEntityData().define(DATA_OUTER_ALPHA, Float.valueOf(0.2f));
        this.getEntityData().define(DATA_INNER_ALPHA, Float.valueOf(0.35f));
        this.getEntityData().define(DATA_FADE_IN, false);
        this.getEntityData().define(DATA_FADE_OUT, false);
    }

    protected void addAdditionalSaveData(CompoundTag compound) {
        compound.putInt("Age", this.tickCount);
        compound.putInt("Duration", this.getDuration());
        compound.putFloat("Radius", this.getRadius());
        compound.putInt("Color", this.getColor());
        compound.putBoolean("FollowOwner", this.shouldFollowOwner());
        compound.putBoolean("Reverse", this.isReverse());
        compound.putFloat("OuterAlpha", this.getOuterAlpha());
        compound.putFloat("InnerAlpha", this.getInnerAlpha());
        if (this.ownerUUID != null) {
            compound.putUUID("Owner", this.ownerUUID);
        }
        compound.putBoolean("FadeIn", this.shouldFadeIn());
        compound.putBoolean("FadeOut", this.shouldFadeOut());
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
        if (compound.contains("FollowOwner")) {
            this.setFollowOwner(compound.getBoolean("FollowOwner"));
        }
        if (compound.contains("Reverse")) {
            this.setReverse(compound.getBoolean("Reverse"));
        }
        if (compound.contains("OuterAlpha")) {
            this.setOuterAlpha(compound.getFloat("OuterAlpha"));
        }
        if (compound.contains("InnerAlpha")) {
            this.setInnerAlpha(compound.getFloat("InnerAlpha"));
        }
        if (compound.hasUUID("Owner")) {
            this.ownerUUID = compound.getUUID("Owner");
        }
        if (compound.contains("FadeIn")) {
            this.setFadeIn(compound.getBoolean("FadeIn"));
        }
        if (compound.contains("FadeOut")) {
            this.setFadeOut(compound.getBoolean("FadeOut"));
        }
    }

    public void tick() {
        Entity owner;
        super.tick();
        if (this.tickCount >= this.getDuration()) {
            this.discard();
            return;
        }
        if (this.shouldFollowOwner() && (owner = this.getOwner()) != null && owner.isAlive()) {
            this.setPos(owner.getX(), owner.getY(), owner.getZ());
        }
        this.setDeltaMovement(0.0, 0.0, 0.0);
    }

    public void setRadius(float radius) {
        this.getEntityData().set(DATA_RADIUS, Float.valueOf(Math.max(0.0f, radius)));
    }

    public float getRadius() {
        return ((Float)this.getEntityData().get(DATA_RADIUS)).floatValue();
    }

    public void setColor(int hexColor) {
        this.getEntityData().set(DATA_COLOR, hexColor);
    }

    public int getColor() {
        return (Integer)this.getEntityData().get(DATA_COLOR);
    }

    public float[] getRGBColor() {
        int color = this.getColor();
        float r = (float)(color >> 16 & 0xFF) / 255.0f;
        float g = (float)(color >> 8 & 0xFF) / 255.0f;
        float b = (float)(color & 0xFF) / 255.0f;
        return new float[]{r, g, b};
    }

    public void setDuration(int duration) {
        this.getEntityData().set(DATA_DURATION, Math.max(1, duration));
    }

    public int getDuration() {
        return (Integer)this.getEntityData().get(DATA_DURATION);
    }

    public void setOuterAlpha(float alpha) {
        this.getEntityData().set(DATA_OUTER_ALPHA, Float.valueOf(Mth.clamp((float)alpha, (float)0.0f, (float)1.0f)));
    }

    public float getOuterAlpha() {
        return ((Float)this.getEntityData().get(DATA_OUTER_ALPHA)).floatValue();
    }

    public void setInnerAlpha(float alpha) {
        this.getEntityData().set(DATA_INNER_ALPHA, Float.valueOf(Mth.clamp((float)alpha, (float)0.0f, (float)1.0f)));
    }

    public float getInnerAlpha() {
        return ((Float)this.getEntityData().get(DATA_INNER_ALPHA)).floatValue();
    }

    public void setFollowOwner(boolean follow) {
        this.getEntityData().set(DATA_FOLLOW_OWNER, follow);
    }

    public boolean shouldFollowOwner() {
        return (Boolean)this.getEntityData().get(DATA_FOLLOW_OWNER);
    }

    public void setReverse(boolean reverse) {
        this.getEntityData().set(DATA_REVERSE, reverse);
    }

    public boolean isReverse() {
        return (Boolean)this.getEntityData().get(DATA_REVERSE);
    }

    public void setOwner(@Nullable Entity owner) {
        if (owner != null) {
            this.ownerUUID = owner.getUUID();
            this.cachedOwner = owner;
        }
    }

    @Nullable
    public Entity getOwner() {
        Level level;
        if (this.cachedOwner != null && this.cachedOwner.isAlive()) {
            return this.cachedOwner;
        }
        if (this.ownerUUID != null && (level = this.level()) instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel)level;
            this.cachedOwner = serverLevel.getEntity(this.ownerUUID);
            return this.cachedOwner;
        }
        return null;
    }

    @Nullable
    public UUID getOwnerUUID() {
        return this.ownerUUID;
    }

    public void setFadeIn(boolean fadeIn) {
        this.getEntityData().set(DATA_FADE_IN, fadeIn);
    }

    public boolean shouldFadeIn() {
        return (Boolean)this.getEntityData().get(DATA_FADE_IN);
    }

    public void setFadeOut(boolean fadeOut) {
        this.getEntityData().set(DATA_FADE_OUT, fadeOut);
    }

    public boolean shouldFadeOut() {
        return (Boolean)this.getEntityData().get(DATA_FADE_OUT);
    }

    public float getFadeMultiplier(float partialTicks) {
        float progress = ((float)this.tickCount + partialTicks) / (float)this.getDuration();
        float multiplier = 1.0f;
        if (this.shouldFadeIn() && progress < 0.1f) {
            multiplier *= progress / 0.1f;
        }
        if (this.shouldFadeOut() && progress > 0.95f) {
            multiplier *= (1.0f - progress) / 0.05f;
        }
        return Mth.clamp((float)multiplier, (float)0.0f, (float)1.0f);
    }

    public void setAlpha(float outerAlpha, float innerAlpha) {
        this.setOuterAlpha(outerAlpha);
        this.setInnerAlpha(innerAlpha);
    }

    public void setFading(boolean fadeIn, boolean fadeOut) {
        this.setFadeIn(fadeIn);
        this.setFadeOut(fadeOut);
    }

    public void refreshDimensions() {
        double x = this.getX();
        double y = this.getY();
        double z = this.getZ();
        super.refreshDimensions();
        this.setPos(x, y, z);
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

