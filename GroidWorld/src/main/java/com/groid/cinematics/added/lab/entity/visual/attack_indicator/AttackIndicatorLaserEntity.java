/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.network.protocol.Packet
 *  net.minecraft.network.protocol.game.ClientGamePacketListener
 *  net.minecraft.network.syncher.EntityDataAccessor
 *  net.minecraft.network.syncher.EntityDataSerializer
 *  net.minecraft.network.syncher.EntityDataSerializers
 *  net.minecraft.network.syncher.SynchedEntityData
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.util.Mth
 *  net.minecraft.world.damagesource.DamageSource
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.projectile.ProjectileUtil
 *  net.minecraft.world.level.ClipContext
 *  net.minecraft.world.level.ClipContext$Block
 *  net.minecraft.world.level.ClipContext$Fluid
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.phys.AABB
 *  net.minecraft.world.phys.BlockHitResult
 *  net.minecraft.world.phys.EntityHitResult
 *  net.minecraft.world.phys.HitResult$Type
 *  net.minecraft.world.phys.Vec3
 *  net.minecraftforge.fluids.FluidType
 *  net.minecraftforge.network.NetworkHooks
 */
package com.groid.cinematics.added.lab.entity.visual.attack_indicator;

import com.groid.cinematics.added.lab.LabEntities;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.fluids.FluidType;
import net.minecraftforge.network.NetworkHooks;

public class AttackIndicatorLaserEntity
extends Entity {
    private static final EntityDataAccessor<Float> DATA_LENGTH = SynchedEntityData.defineId(AttackIndicatorLaserEntity.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_WIDTH = SynchedEntityData.defineId(AttackIndicatorLaserEntity.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> DATA_COLOR = SynchedEntityData.defineId(AttackIndicatorLaserEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_DURATION = SynchedEntityData.defineId(AttackIndicatorLaserEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> DATA_ALPHA = SynchedEntityData.defineId(AttackIndicatorLaserEntity.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> DATA_FOLLOW_OWNER = SynchedEntityData.defineId(AttackIndicatorLaserEntity.class, (EntityDataSerializer)EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_FOLLOW_DIR = SynchedEntityData.defineId(AttackIndicatorLaserEntity.class, (EntityDataSerializer)EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Float> DATA_ANCHOR_X = SynchedEntityData.defineId(AttackIndicatorLaserEntity.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_ANCHOR_Y = SynchedEntityData.defineId(AttackIndicatorLaserEntity.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_ANCHOR_Z = SynchedEntityData.defineId(AttackIndicatorLaserEntity.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> DATA_USE_EYE_HEIGHT = SynchedEntityData.defineId(AttackIndicatorLaserEntity.class, (EntityDataSerializer)EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Float> DATA_FLASH_START = SynchedEntityData.defineId(AttackIndicatorLaserEntity.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_EFFECTIVE_LENGTH = SynchedEntityData.defineId(AttackIndicatorLaserEntity.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    @Nullable
    private UUID ownerUUID;
    @Nullable
    private Entity cachedOwner;
    private float fixedYaw = 0.0f;
    private float fixedPitch = 0.0f;

    public AttackIndicatorLaserEntity(EntityType<? extends AttackIndicatorLaserEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.noCulling = true;
        this.blocksBuilding = false;
    }

    public AttackIndicatorLaserEntity(Level level, @Nullable LivingEntity owner, float length, float width, int color, float alpha, int duration, boolean followOwner, boolean followDirection, float anchorOffsetX, float anchorOffsetY, float anchorOffsetZ, boolean useEyeHeight, float flashStartProgress) {
        this((EntityType<? extends AttackIndicatorLaserEntity>)((EntityType)LabEntities.ATTACK_INDICATOR_LASER.get()), level);
        this.setLength(length);
        this.setWidth(width);
        this.setColor(color);
        this.setAlpha(alpha);
        this.setDuration(duration);
        this.setFollowOwner(followOwner);
        this.setFollowDirection(followDirection);
        this.setAnchorOffset(anchorOffsetX, anchorOffsetY, anchorOffsetZ);
        this.setUseEyeHeight(useEyeHeight);
        this.setFlashStart(flashStartProgress);
        if (owner != null) {
            this.setOwner(owner);
            double spawnY = useEyeHeight ? owner.getEyeY() : owner.getY();
            this.setPos(owner.getX() + (double)anchorOffsetX, spawnY + (double)anchorOffsetY, owner.getZ() + (double)anchorOffsetZ);
            this.fixedYaw = owner.getYRot();
            this.fixedPitch = owner.getXRot();
            this.setYRot(this.fixedYaw);
            this.setXRot(this.fixedPitch);
        }
    }

    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }

    protected void defineSynchedData() {
        this.entityData.define(DATA_LENGTH, Float.valueOf(10.0f));
        this.entityData.define(DATA_WIDTH, Float.valueOf(0.15f));
        this.entityData.define(DATA_COLOR, 0xFF0000);
        this.entityData.define(DATA_DURATION, 60);
        this.entityData.define(DATA_ALPHA, Float.valueOf(0.7f));
        this.entityData.define(DATA_FOLLOW_OWNER, true);
        this.entityData.define(DATA_FOLLOW_DIR, true);
        this.entityData.define(DATA_ANCHOR_X, Float.valueOf(0.0f));
        this.entityData.define(DATA_ANCHOR_Y, Float.valueOf(0.0f));
        this.entityData.define(DATA_ANCHOR_Z, Float.valueOf(0.0f));
        this.entityData.define(DATA_USE_EYE_HEIGHT, true);
        this.entityData.define(DATA_FLASH_START, Float.valueOf(0.85f));
        this.entityData.define(DATA_EFFECTIVE_LENGTH, Float.valueOf(-1.0f));
    }

    public void tick() {
        Entity owner;
        super.tick();
        if (this.tickCount >= this.getDuration()) {
            this.discard();
            return;
        }
        if (this.shouldFollowOwner() && (owner = this.getOwner()) != null && owner.isAlive()) {
            double d;
            if (this.shouldUseEyeHeight() && owner instanceof LivingEntity) {
                LivingEntity le = (LivingEntity)owner;
                d = le.getEyeY();
            } else {
                d = owner.getY();
            }
            double baseY = d;
            this.setPos(owner.getX() + (double)this.getAnchorX(), baseY + (double)this.getAnchorY(), owner.getZ() + (double)this.getAnchorZ());
            this.xo = owner.xo + (double)this.getAnchorX();
            this.yo = owner.yo + (double)this.getAnchorY();
            this.zo = owner.zo + (double)this.getAnchorZ();
            if (this.shouldFollowDirection()) {
                this.yRotO = this.getYRot();
                this.xRotO = this.getXRot();
                float dyaw = Mth.wrapDegrees((float)(owner.getYRot() - this.getYRot()));
                float dpitch = Mth.wrapDegrees((float)(owner.getXRot() - this.getXRot()));
                this.setYRot(this.getYRot() + dyaw * 0.35f);
                this.setXRot(this.getXRot() + dpitch * 0.35f);
            }
        }
        this.setDeltaMovement(0.0, 0.0, 0.0);
        if (!this.level().isClientSide) {
            this.performLengthRaycast();
        }
    }

    private void performLengthRaycast() {
        AABB box;
        float entityDist;
        EntityHitResult entityHit;
        float yaw = this.getYRot();
        float pitch = this.getXRot();
        float yawRad = (float)Math.toRadians(yaw);
        float pitchRad = (float)Math.toRadians(pitch);
        double dirX = -(Math.sin(yawRad) * Math.cos(pitchRad));
        double dirY = -Math.sin(pitchRad);
        double dirZ = Math.cos(yawRad) * Math.cos(pitchRad);
        float maxLen = this.getLength();
        Vec3 start = new Vec3(this.getX(), this.getY(), this.getZ());
        Vec3 end = start.add(dirX * (double)maxLen, dirY * (double)maxLen, dirZ * (double)maxLen);
        BlockHitResult blockHit = this.level().clip(new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
        float effectiveLen = maxLen;
        if (blockHit.getType() != HitResult.Type.MISS) {
            effectiveLen = (float)blockHit.getLocation().distanceTo(start);
        }
        if ((entityHit = ProjectileUtil.getEntityHitResult((Level)this.level(), this, (Vec3)start, (Vec3)end, (AABB)this.getBoundingBox().expandTowards(dirX * (double)maxLen, dirY * (double)maxLen, dirZ * (double)maxLen).inflate(1.0), e -> e != this && e.isAlive() && !(e instanceof AttackIndicatorLaserEntity))) != null && (entityDist = (float)this.nearFaceDistance(start, dirX, dirY, dirZ, box = entityHit.getEntity().getBoundingBox())) < effectiveLen) {
            effectiveLen = entityDist;
        }
        this.entityData.set(DATA_EFFECTIVE_LENGTH, Float.valueOf(effectiveLen));
    }

    private double nearFaceDistance(Vec3 start, double dx, double dy, double dz, AABB box) {
        double[] ts = new double[]{dx != 0.0 ? (box.minX - start.x) / dx : Double.MAX_VALUE, dx != 0.0 ? (box.maxX - start.x) / dx : Double.MAX_VALUE, dy != 0.0 ? (box.minY - start.y) / dy : Double.MAX_VALUE, dy != 0.0 ? (box.maxY - start.y) / dy : Double.MAX_VALUE, dz != 0.0 ? (box.minZ - start.z) / dz : Double.MAX_VALUE, dz != 0.0 ? (box.maxZ - start.z) / dz : Double.MAX_VALUE};
        double best = Double.MAX_VALUE;
        for (double t : ts) {
            if (!(t > 0.0) || !(t < best)) continue;
            best = t;
        }
        return best == Double.MAX_VALUE ? (double)this.getLength() : best;
    }

    public float getLength() {
        return ((Float)this.entityData.get(DATA_LENGTH)).floatValue();
    }

    public void setLength(float v) {
        this.entityData.set(DATA_LENGTH, Float.valueOf(Math.max(0.0f, v)));
    }

    public float getWidth() {
        return ((Float)this.entityData.get(DATA_WIDTH)).floatValue();
    }

    public void setWidth(float v) {
        this.entityData.set(DATA_WIDTH, Float.valueOf(Math.max(0.0f, v)));
    }

    public int getColor() {
        return (Integer)this.entityData.get(DATA_COLOR);
    }

    public void setColor(int v) {
        this.entityData.set(DATA_COLOR, v);
    }

    public float[] getRGBColor() {
        int c = this.getColor();
        return new float[]{(float)(c >> 16 & 0xFF) / 255.0f, (float)(c >> 8 & 0xFF) / 255.0f, (float)(c & 0xFF) / 255.0f};
    }

    public int getDuration() {
        return (Integer)this.entityData.get(DATA_DURATION);
    }

    public void setDuration(int v) {
        this.entityData.set(DATA_DURATION, Math.max(1, v));
    }

    public float getAlpha() {
        return ((Float)this.entityData.get(DATA_ALPHA)).floatValue();
    }

    public void setAlpha(float v) {
        this.entityData.set(DATA_ALPHA, Float.valueOf(Mth.clamp((float)v, (float)0.0f, (float)1.0f)));
    }

    public boolean shouldFollowOwner() {
        return (Boolean)this.entityData.get(DATA_FOLLOW_OWNER);
    }

    public void setFollowOwner(boolean v) {
        this.entityData.set(DATA_FOLLOW_OWNER, v);
    }

    public boolean shouldFollowDirection() {
        return (Boolean)this.entityData.get(DATA_FOLLOW_DIR);
    }

    public void setFollowDirection(boolean v) {
        this.entityData.set(DATA_FOLLOW_DIR, v);
    }

    public float getAnchorX() {
        return ((Float)this.entityData.get(DATA_ANCHOR_X)).floatValue();
    }

    public float getAnchorY() {
        return ((Float)this.entityData.get(DATA_ANCHOR_Y)).floatValue();
    }

    public float getAnchorZ() {
        return ((Float)this.entityData.get(DATA_ANCHOR_Z)).floatValue();
    }

    public void setAnchorOffset(float x, float y, float z) {
        this.entityData.set(DATA_ANCHOR_X, Float.valueOf(x));
        this.entityData.set(DATA_ANCHOR_Y, Float.valueOf(y));
        this.entityData.set(DATA_ANCHOR_Z, Float.valueOf(z));
    }

    public boolean shouldUseEyeHeight() {
        return (Boolean)this.entityData.get(DATA_USE_EYE_HEIGHT);
    }

    public void setUseEyeHeight(boolean v) {
        this.entityData.set(DATA_USE_EYE_HEIGHT, v);
    }

    public float getFlashStart() {
        return ((Float)this.entityData.get(DATA_FLASH_START)).floatValue();
    }

    public void setFlashStart(float v) {
        this.entityData.set(DATA_FLASH_START, Float.valueOf(Mth.clamp((float)v, (float)0.0f, (float)1.0f)));
    }

    public float getEffectiveLength() {
        float v = ((Float)this.entityData.get(DATA_EFFECTIVE_LENGTH)).floatValue();
        return v < 0.0f ? this.getLength() : v;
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
            ServerLevel sl = (ServerLevel)level;
            this.cachedOwner = sl.getEntity(this.ownerUUID);
            return this.cachedOwner;
        }
        return null;
    }

    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("Age", this.tickCount);
        tag.putFloat("Length", this.getLength());
        tag.putFloat("Width", this.getWidth());
        tag.putInt("Color", this.getColor());
        tag.putInt("Duration", this.getDuration());
        tag.putFloat("Alpha", this.getAlpha());
        tag.putBoolean("FollowOwner", this.shouldFollowOwner());
        tag.putBoolean("FollowDirection", this.shouldFollowDirection());
        tag.putFloat("AnchorX", this.getAnchorX());
        tag.putFloat("AnchorY", this.getAnchorY());
        tag.putFloat("AnchorZ", this.getAnchorZ());
        tag.putBoolean("UseEyeHeight", this.shouldUseEyeHeight());
        tag.putFloat("FlashStart", this.getFlashStart());
        tag.putFloat("FixedYaw", this.fixedYaw);
        tag.putFloat("FixedPitch", this.fixedPitch);
        if (this.ownerUUID != null) {
            tag.putUUID("Owner", this.ownerUUID);
        }
        tag.putFloat("EffectiveLength", this.getEffectiveLength());
    }

    protected void readAdditionalSaveData(CompoundTag tag) {
        this.tickCount = tag.getInt("Age");
        if (tag.contains("Length")) {
            this.setLength(tag.getFloat("Length"));
        }
        if (tag.contains("Width")) {
            this.setWidth(tag.getFloat("Width"));
        }
        if (tag.contains("Color")) {
            this.setColor(tag.getInt("Color"));
        }
        if (tag.contains("Duration")) {
            this.setDuration(tag.getInt("Duration"));
        }
        if (tag.contains("Alpha")) {
            this.setAlpha(tag.getFloat("Alpha"));
        }
        if (tag.contains("FollowOwner")) {
            this.setFollowOwner(tag.getBoolean("FollowOwner"));
        }
        if (tag.contains("FollowDirection")) {
            this.setFollowDirection(tag.getBoolean("FollowDirection"));
        }
        if (tag.contains("AnchorX")) {
            this.entityData.set(DATA_ANCHOR_X, Float.valueOf(tag.getFloat("AnchorX")));
        }
        if (tag.contains("AnchorY")) {
            this.entityData.set(DATA_ANCHOR_Y, Float.valueOf(tag.getFloat("AnchorY")));
        }
        if (tag.contains("AnchorZ")) {
            this.entityData.set(DATA_ANCHOR_Z, Float.valueOf(tag.getFloat("AnchorZ")));
        }
        if (tag.contains("UseEyeHeight")) {
            this.setUseEyeHeight(tag.getBoolean("UseEyeHeight"));
        }
        if (tag.contains("FlashStart")) {
            this.setFlashStart(tag.getFloat("FlashStart"));
        }
        if (tag.contains("FixedYaw")) {
            this.fixedYaw = tag.getFloat("FixedYaw");
        }
        if (tag.contains("FixedPitch")) {
            this.fixedPitch = tag.getFloat("FixedPitch");
        }
        if (tag.hasUUID("Owner")) {
            this.ownerUUID = tag.getUUID("Owner");
        }
        if (tag.contains("EffectiveLength")) {
            this.entityData.set(DATA_EFFECTIVE_LENGTH, Float.valueOf(tag.getFloat("EffectiveLength")));
        }
    }

    public boolean isInvulnerableTo(DamageSource s) {
        return true;
    }

    public boolean isPushable() {
        return false;
    }

    public boolean canBeCollidedWith() {
        return false;
    }

    public boolean isPushedByFluid(FluidType t) {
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

    public void refreshDimensions() {
        double x = this.getX();
        double y = this.getY();
        double z = this.getZ();
        super.refreshDimensions();
        this.setPos(x, y, z);
    }
}

