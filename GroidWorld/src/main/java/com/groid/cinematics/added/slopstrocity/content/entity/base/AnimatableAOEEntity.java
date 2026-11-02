package com.groid.cinematics.added.slopstrocity.content.entity.base;

import com.groid.cinematics.added.slopstrocity.content.entity.base.AnimatableEntity;
import com.groid.cinematics.added.slopstrocity.util.EntityUtil;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.PushReaction;
import org.jetbrains.annotations.NotNull;

public abstract class AnimatableAOEEntity
extends AnimatableEntity {
    private static final EntityDataAccessor<Float> CUR_RADIUS = SynchedEntityData.defineId(AnimatableAOEEntity.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> EXPANSION_SPEED = SynchedEntityData.defineId(AnimatableAOEEntity.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> RADIUS_CAP = SynchedEntityData.defineId(AnimatableAOEEntity.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> LIFETIME = SynchedEntityData.defineId(AnimatableAOEEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> ACTION_EXECUTION_INTERVAL = SynchedEntityData.defineId(AnimatableAOEEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private Consumer<LivingEntity> actionOnIntersection;

    public AnimatableAOEEntity(EntityType<?> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
        this.noPhysics = true;
        this.noCulling = true;
    }

    protected AnimatableAOEEntity(EntityType<?> pType, Level curLevel, BlockPos spawnPos, float maxRad, float expSpeed, int maxAge, int execInterv, Consumer<LivingEntity> actionOnInters) {
        this(pType, curLevel);
        this.noPhysics = true;
        this.noCulling = true;
        this.setMaxRadius(maxRad);
        this.setExpansionSpeed(expSpeed);
        this.setMaxAge(maxAge);
        this.setActionExecutionInterval(execInterv);
        this.setActionOnIntersection(actionOnInters);
        this.setPos(spawnPos.getX(), spawnPos.getY(), spawnPos.getZ());
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(CUR_RADIUS, Float.valueOf(0.5f));
        this.entityData.define(EXPANSION_SPEED, Float.valueOf(0.1f));
        this.entityData.define(RADIUS_CAP, Float.valueOf(6.0f));
        this.entityData.define(ACTION_EXECUTION_INTERVAL, 20);
        this.entityData.define(LIFETIME, 200);
    }

    public float getRadius() {
        return ((Float)this.entityData.get(CUR_RADIUS)).floatValue();
    }

    public void setRadius(float curRadius) {
        this.entityData.set(CUR_RADIUS, Float.valueOf(curRadius));
    }

    protected void incrementRadius() {
        this.setRadius(this.getRadius() + this.getExpansionSpeed());
    }

    public float getExpansionSpeed() {
        return ((Float)this.entityData.get(EXPANSION_SPEED)).floatValue();
    }

    public void setExpansionSpeed(float expansionSpeed) {
        this.entityData.set(EXPANSION_SPEED, Float.valueOf(expansionSpeed));
    }

    public float getMaxRadius() {
        return ((Float)this.entityData.get(RADIUS_CAP)).floatValue();
    }

    public void setMaxRadius(float radiusCap) {
        this.entityData.set(RADIUS_CAP, Float.valueOf(radiusCap));
    }

    public int getMaxAge() {
        return (Integer)this.entityData.get(LIFETIME);
    }

    public void setMaxAge(int lifetime) {
        this.entityData.set(LIFETIME, lifetime);
    }

    protected void setAge(int tickCount) {
        this.tickCount = tickCount;
    }

    public int getActionExecutionInterval() {
        return (Integer)this.entityData.get(ACTION_EXECUTION_INTERVAL);
    }

    public void setActionExecutionInterval(int actionExecutionInterval) {
        this.entityData.set(ACTION_EXECUTION_INTERVAL, actionExecutionInterval);
    }

    public Consumer<LivingEntity> getActionOnIntersection() {
        return this.actionOnIntersection;
    }

    public void setActionOnIntersection(Consumer<LivingEntity> actionOnIntersection) {
        this.actionOnIntersection = actionOnIntersection;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.tickCount >= this.getMaxAge()) {
            this.discard();
            return;
        }
        this.updateHitbox();
    }

    protected void updateHitbox() {
        if (this.getRadius() < this.getMaxRadius()) {
            this.incrementRadius();
        }
        if (this.getRadius() > this.getMaxRadius()) {
            this.setRadius(this.getMaxRadius());
        }
        if (this.getRadius() < 0.5f) {
            this.discard();
            return;
        }
        List<LivingEntity> potentialAffectedTargets = EntityUtil.getAllEntitiesAround(this, this.getBoundingBox().getXsize(), this.getBoundingBox().getYsize(), this.getBoundingBox().getZsize(), this.getBoundingBox().getSize());
        for (LivingEntity potentialTarget : potentialAffectedTargets) {
            if (this.actionOnIntersection == null) break;
            if (potentialTarget == null || (this.getActionExecutionInterval() <= 0 || this.tickCount % this.getActionExecutionInterval() != 0) && this.getActionExecutionInterval() > 0) continue;
            this.actionOnIntersection.accept(potentialTarget);
        }
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag pCompound) {
        this.setAge(pCompound.getInt("Age"));
        this.setRadius(pCompound.getFloat("Radius"));
        this.setExpansionSpeed(pCompound.getFloat("RadiusExpansionSpeed"));
        this.setMaxRadius(pCompound.getFloat("RadiusCap"));
        this.setMaxAge(pCompound.getInt("Lifetime"));
        this.setActionExecutionInterval(pCompound.getInt("ActionExecutionInterval"));
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag pCompound) {
        pCompound.putInt("Age", this.tickCount);
        pCompound.putFloat("Radius", this.getRadius());
        pCompound.putFloat("RadiusExpansionSpeed", this.getExpansionSpeed());
        pCompound.putFloat("RadiusCap", this.getMaxRadius());
        pCompound.putInt("Lifetime", this.getMaxAge());
        pCompound.putInt("ActionExecutionInterval", this.getActionExecutionInterval());
    }

    @NotNull
    public EntityDimensions getDimensions(Pose pPose) {
        return EntityDimensions.scalable((float)(this.getRadius() * 2.0f), (float)(this.getRadius() * 2.0f));
    }

    public void refreshDimensions() {
        double curX = this.getX();
        double curY = this.getY();
        double curZ = this.getZ();
        super.refreshDimensions();
        this.setPos(curX, curY, curZ);
    }

    public void onSyncedDataUpdated(EntityDataAccessor<?> pKey) {
        if (CUR_RADIUS.equals(pKey)) {
            this.refreshDimensions();
        }
        super.onSyncedDataUpdated(pKey);
    }

    public boolean displayFireAnimation() {
        return false;
    }

    @NotNull
    public PushReaction getPistonPushReaction() {
        return PushReaction.IGNORE;
    }
}

