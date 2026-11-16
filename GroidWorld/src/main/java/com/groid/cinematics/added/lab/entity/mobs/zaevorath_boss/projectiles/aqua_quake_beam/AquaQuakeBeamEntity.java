/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.github.L_Ender.cataclysm.client.particle.Options.NotSpinTrailParticleOptions
 *  com.github.L_Ender.cataclysm.client.tool.ControlledAnimation
 *  net.minecraft.core.Direction
 *  net.minecraft.core.particles.ParticleOptions
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.network.protocol.Packet
 *  net.minecraft.network.protocol.game.ClientGamePacketListener
 *  net.minecraft.network.syncher.EntityDataAccessor
 *  net.minecraft.network.syncher.EntityDataSerializer
 *  net.minecraft.network.syncher.EntityDataSerializers
 *  net.minecraft.network.syncher.SynchedEntityData
 *  net.minecraft.util.Mth
 *  net.minecraft.world.damagesource.DamageSource
 *  net.minecraft.world.effect.MobEffect
 *  net.minecraft.world.effect.MobEffectInstance
 *  net.minecraft.world.effect.MobEffects
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.level.ClipContext
 *  net.minecraft.world.level.ClipContext$Block
 *  net.minecraft.world.level.ClipContext$Fluid
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.material.PushReaction
 *  net.minecraft.world.phys.AABB
 *  net.minecraft.world.phys.BlockHitResult
 *  net.minecraft.world.phys.HitResult
 *  net.minecraft.world.phys.HitResult$Type
 *  net.minecraft.world.phys.Vec3
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.api.distmarker.OnlyIn
 *  net.minecraftforge.network.NetworkHooks
 */
package com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.projectiles.aqua_quake_beam;

import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.ZaevorathBossEntity;
import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.misc.IZaevorathDiscardable;
import com.groid.cinematics.added.lab.LabEffects;
import com.groid.cinematics.added.lab.LabParticles;
import com.groid.cinematics.added.lab.particle.charging_trail.ChargingTrailParticleOptions;
import com.groid.cinematics.added.lab.util.TravelopticsDamageTypes;
import com.github.L_Ender.cataclysm.client.particle.Options.NotSpinTrailParticleOptions;
import com.github.L_Ender.cataclysm.client.tool.ControlledAnimation;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.network.NetworkHooks;

public class AquaQuakeBeamEntity
extends Entity
implements IZaevorathDiscardable {
    public static final double RADIUS = 50.0;
    public LivingEntity caster;
    public double endPosX;
    public double endPosY;
    public double endPosZ;
    public double collidePosX;
    public double collidePosY;
    public double collidePosZ;
    public double prevCollidePosX;
    public double prevCollidePosY;
    public double prevCollidePosZ;
    public float renderYaw;
    public float renderPitch;
    public float prevYaw;
    public float prevPitch;
    public ControlledAnimation appear = new ControlledAnimation(3);
    public boolean on = true;
    public Direction blockSide = null;
    private static final EntityDataAccessor<Float> YAW = SynchedEntityData.defineId(AquaQuakeBeamEntity.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> PITCH = SynchedEntityData.defineId(AquaQuakeBeamEntity.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> DURATION = SynchedEntityData.defineId(AquaQuakeBeamEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> CASTER = SynchedEntityData.defineId(AquaQuakeBeamEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> BEAMDIRECTION = SynchedEntityData.defineId(AquaQuakeBeamEntity.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DAMAGE = SynchedEntityData.defineId(AquaQuakeBeamEntity.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> HPDAMAGE = SynchedEntityData.defineId(AquaQuakeBeamEntity.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> HIT_COUNT = SynchedEntityData.defineId(AquaQuakeBeamEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    @OnlyIn(value=Dist.CLIENT)
    private Vec3[] attractorPos;

    public AquaQuakeBeamEntity(EntityType<? extends AquaQuakeBeamEntity> type, Level world) {
        super(type, world);
        this.noCulling = true;
        if (world.isClientSide) {
            this.attractorPos = new Vec3[]{new Vec3(0.0, 0.0, 0.0)};
        }
    }

    public AquaQuakeBeamEntity(EntityType<? extends AquaQuakeBeamEntity> type, Level world, LivingEntity caster, double x, double y, double z, float yaw, float pitch, int duration, float direction, float damage, float hpDamage) {
        this(type, world);
        this.caster = caster;
        this.setYaw(yaw);
        this.setPitch(pitch);
        this.setDuration(duration);
        this.setBeamDirection(direction);
        this.setDamage(damage);
        this.setHpDamage(hpDamage);
        this.setPos(x, y, z);
        this.calculateEndPos();
        if (!world.isClientSide) {
            this.setCasterID(caster.getId());
        }
    }

    protected void defineSynchedData() {
        this.entityData.define(YAW, Float.valueOf(0.0f));
        this.entityData.define(PITCH, Float.valueOf(0.0f));
        this.entityData.define(DURATION, 0);
        this.entityData.define(CASTER, -1);
        this.entityData.define(BEAMDIRECTION, Float.valueOf(90.0f));
        this.entityData.define(DAMAGE, Float.valueOf(0.0f));
        this.entityData.define(HPDAMAGE, Float.valueOf(0.0f));
        this.entityData.define(HIT_COUNT, 0);
    }

    protected void readAdditionalSaveData(CompoundTag compound) {
        this.setYaw(compound.getFloat("Yaw"));
        this.setPitch(compound.getFloat("Pitch"));
        this.setDuration(compound.getInt("Duration"));
        this.setBeamDirection(compound.getFloat("BeamDirection"));
        this.setDamage(compound.getFloat("damage"));
        this.setHpDamage(compound.getFloat("Hpdamage"));
        this.setHitCount(compound.getInt("HitCount"));
    }

    protected void addAdditionalSaveData(CompoundTag compound) {
        compound.putFloat("Yaw", this.getYaw());
        compound.putFloat("Pitch", this.getPitch());
        compound.putInt("Duration", this.getDuration());
        compound.putFloat("BeamDirection", this.getBeamDirection());
        compound.putFloat("damage", this.getDamage());
        compound.putFloat("Hpdamage", this.getHpDamage());
        compound.putInt("HitCount", this.getHitCount());
    }

    public PushReaction getPistonPushReaction() {
        return PushReaction.IGNORE;
    }

    public void tick() {
        super.tick();
        this.prevCollidePosX = this.collidePosX;
        this.prevCollidePosY = this.collidePosY;
        this.prevCollidePosZ = this.collidePosZ;
        this.prevYaw = this.renderYaw;
        this.prevPitch = this.renderPitch;
        this.xo = this.getX();
        this.yo = this.getY();
        this.zo = this.getZ();
        if (this.tickCount == 1 && this.level().isClientSide) {
            this.caster = (LivingEntity)this.level().getEntity(this.getCasterID());
        }
        if (!this.level().isClientSide && this.caster instanceof ZaevorathBossEntity) {
            this.updateWithCaster();
        }
        if (this.caster != null) {
            this.renderYaw = (float)((double)(this.caster.yHeadRot + this.getBeamDirection()) * Math.PI / 180.0);
            this.renderPitch = (float)((double)(-this.caster.getXRot()) * Math.PI / 180.0);
        }
        if (!this.on && this.appear.getTimer() == 0) {
            this.discard();
        }
        if (this.on && this.tickCount > 20) {
            this.appear.increaseTimer();
        } else {
            this.appear.decreaseTimer();
        }
        if (this.caster != null && !this.caster.isAlive()) {
            this.discard();
        }
        if (this.tickCount > 10) {
            this.calculateEndPos();
            this.raytraceEntities(this.level(), new Vec3(this.getX(), this.getY(), this.getZ()), new Vec3(this.endPosX, this.endPosY, this.endPosZ));
            if (this.level().isClientSide) {
                this.spawnChargingTrailParticles(5);
            }
        }
        if (this.tickCount > 20) {
            List<LivingEntity> hit = this.raytraceEntities((Level)this.level(), (Vec3)new Vec3((double)this.getX(), (double)this.getY(), (double)this.getZ()), (Vec3)new Vec3((double)this.endPosX, (double)this.endPosY, (double)this.endPosZ)).entities;
            if (this.blockSide != null) {
                this.spawnExplosionParticles();
            }
            if (!this.level().isClientSide) {
                for (LivingEntity target : hit) {
                    float hpDamage;
                    float baseDamage;
                    DamageSource damageSource;
                    boolean flag;
                    if (this.caster == null || this.caster.isAlliedTo(target) || target == this.caster || !(flag = target.hurt(damageSource = TravelopticsDamageTypes.causeZaevorathMagicDamage(this, this.caster), (baseDamage = this.getDamage()) + (hpDamage = target.getMaxHealth() * this.getHpDamage())))) continue;
                    this.setHitCount(this.getHitCount() + 1);
                    target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 0, false, true, true));
                    MobEffectInstance existing = target.getEffect((MobEffect)LabEffects.MANA_WITHER.get());
                    int amp = 0;
                    if (existing != null) {
                        amp = Math.min(existing.getAmplifier() + 1, 9);
                        target.removeEffectNoUpdate((MobEffect)LabEffects.MANA_WITHER.get());
                    }
                    target.addEffect(new MobEffectInstance((MobEffect)LabEffects.MANA_WITHER.get(), 300, amp, false, true, true));
                }
            }
        }
        if (this.tickCount - 20 > this.getDuration()) {
            this.on = false;
        }
    }

    private void spawnChargingTrailParticles(int amount) {
        if (!this.level().isClientSide) {
            return;
        }
        float[] color = this.getElementColor();
        Vec3 beamStart = new Vec3(this.getX(), this.getY(), this.getZ());
        Vec3 beamEnd = new Vec3(this.collidePosX, this.collidePosY, this.collidePosZ);
        Vec3 dir = beamEnd.subtract(beamStart).normalize();
        double length = beamStart.distanceTo(beamEnd);
        Vec3 perp1 = Math.abs(dir.y) < 0.9 ? dir.cross(new Vec3(0.0, 1.0, 0.0)).normalize() : dir.cross(new Vec3(1.0, 0.0, 0.0)).normalize();
        Vec3 perp2 = dir.cross(perp1).normalize();
        for (int i = 0; i < amount; ++i) {
            double r = 1.65;
            double a1 = (double)(this.random.nextFloat() * 2.0f) * Math.PI;
            double ro1 = Math.sqrt(this.random.nextFloat()) * r;
            Vec3 offset1 = perp1.scale(Math.cos(a1) * ro1).add(perp2.scale(Math.sin(a1) * ro1));
            Vec3 spawnPos = beamStart.add(dir.scale(this.random.nextDouble() * length * 0.3)).add(offset1);
            double a2 = (double)(this.random.nextFloat() * 2.0f) * Math.PI;
            double ro2 = Math.sqrt(this.random.nextFloat()) * r;
            Vec3 offset2 = perp1.scale(Math.cos(a2) * ro2).add(perp2.scale(Math.sin(a2) * ro2));
            Vec3 targetPos = beamEnd.add(offset2).add(dir.scale(-0.5));
            this.level().addParticle((ParticleOptions)new ChargingTrailParticleOptions(color[0], color[1], color[2], 10, true, false), spawnPos.x, spawnPos.y, spawnPos.z, targetPos.x, targetPos.y, targetPos.z);
        }
    }

    private void spawnExplosionParticles() {
        int i;
        if (!this.level().isClientSide) {
            return;
        }
        float[] color = this.getElementColor();
        int splashCount = 1 + this.random.nextInt(1);
        for (i = 0; i < 6; ++i) {
            double px = this.collidePosX + (this.random.nextDouble() - 0.5) * 0.6;
            double py = this.collidePosY + this.random.nextDouble() * 0.2;
            double pz = this.collidePosZ + (this.random.nextDouble() - 0.5) * 0.6;
            this.level().addParticle((ParticleOptions)LabParticles.WATER_BUBBLE_ENERGY_PARTICLE.get(), px, py, pz, (this.random.nextDouble() - 0.5) * 0.2, this.random.nextDouble() * 0.25 + 0.1, (this.random.nextDouble() - 0.5) * 0.2);
        }
        for (i = 0; i < 8; ++i) {
            float angle = (float)((double)i * Math.PI / 2.0 + (double)this.random.nextFloat() * 0.5);
            this.level().addParticle((ParticleOptions)LabParticles.WATER_BUBBLE_ENERGY_PARTICLE.get(), this.collidePosX, this.collidePosY + 0.1, this.collidePosZ, Math.cos(angle) * 0.3, 0.15, Math.sin(angle) * 0.3);
        }
        for (i = 0; i < splashCount; ++i) {
            float angle = (float)((double)(this.random.nextFloat() * 2.0f) * Math.PI);
            float vel = 0.8f + this.random.nextFloat() * 0.6f;
            this.level().addParticle((ParticleOptions)new NotSpinTrailParticleOptions(color[0], color[1], color[2], 0.032f, 0.5f, 0.75f, 0.0, 60 + this.random.nextInt(30)), this.collidePosX, this.collidePosY + 0.1, this.collidePosZ, this.collidePosX + (double)(vel * Mth.cos((float)angle)), this.collidePosY + 0.1 + (double)0.6f + (double)(this.random.nextFloat() * 0.75f), this.collidePosZ + (double)(vel * Mth.sin((float)angle)));
        }
    }

    private float[] getElementColor() {
        return new float[]{0.46f, 0.83f, 0.96f};
    }

    public float getDamage() {
        return ((Float)this.entityData.get(DAMAGE)).floatValue();
    }

    public void setDamage(float v) {
        this.entityData.set(DAMAGE, Float.valueOf(v));
    }

    public float getHpDamage() {
        return ((Float)this.entityData.get(HPDAMAGE)).floatValue();
    }

    public void setHpDamage(float v) {
        this.entityData.set(HPDAMAGE, Float.valueOf(v));
    }

    public float getYaw() {
        return ((Float)this.entityData.get(YAW)).floatValue();
    }

    public void setYaw(float v) {
        this.entityData.set(YAW, Float.valueOf(v));
    }

    public float getPitch() {
        return ((Float)this.entityData.get(PITCH)).floatValue();
    }

    public void setPitch(float v) {
        this.entityData.set(PITCH, Float.valueOf(v));
    }

    public int getDuration() {
        return (Integer)this.entityData.get(DURATION);
    }

    public void setDuration(int v) {
        this.entityData.set(DURATION, v);
    }

    public float getBeamDirection() {
        return ((Float)this.entityData.get(BEAMDIRECTION)).floatValue();
    }

    public void setBeamDirection(float v) {
        this.entityData.set(BEAMDIRECTION, Float.valueOf(v));
    }

    public int getCasterID() {
        return (Integer)this.entityData.get(CASTER);
    }

    public void setCasterID(int v) {
        this.entityData.set(CASTER, v);
    }

    public int getHitCount() {
        return (Integer)this.entityData.get(HIT_COUNT);
    }

    public void setHitCount(int v) {
        this.entityData.set(HIT_COUNT, v);
    }

    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }

    private void calculateEndPos() {
        if (this.level().isClientSide()) {
            this.endPosX = this.getX() + 50.0 * Math.cos(this.renderYaw) * Math.cos(this.renderPitch);
            this.endPosZ = this.getZ() + 50.0 * Math.sin(this.renderYaw) * Math.cos(this.renderPitch);
            this.endPosY = this.getY() + 50.0 * Math.sin(this.renderPitch);
        } else {
            this.endPosX = this.getX() + 50.0 * Math.cos(this.getYaw()) * Math.cos(this.getPitch());
            this.endPosZ = this.getZ() + 50.0 * Math.sin(this.getYaw()) * Math.cos(this.getPitch());
            this.endPosY = this.getY() + 50.0 * Math.sin(this.getPitch());
        }
    }

    public LaserbeamHitResult raytraceEntities(Level world, Vec3 from, Vec3 to) {
        LaserbeamHitResult result = new LaserbeamHitResult();
        result.setBlockHit((HitResult)world.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this)));
        if (result.blockHit != null) {
            Vec3 hitVec = result.blockHit.getLocation();
            this.collidePosX = hitVec.x;
            this.collidePosY = hitVec.y;
            this.collidePosZ = hitVec.z;
            this.blockSide = result.blockHit.getDirection();
        } else {
            this.collidePosX = this.endPosX;
            this.collidePosY = this.endPosY;
            this.collidePosZ = this.endPosZ;
            this.blockSide = null;
        }
        var entities = world.getEntitiesOfClass(LivingEntity.class, new AABB(Math.min(this.getX(), this.collidePosX), Math.min(this.getY(), this.collidePosY), Math.min(this.getZ(), this.collidePosZ), Math.max(this.getX(), this.collidePosX), Math.max(this.getY(), this.collidePosY), Math.max(this.getZ(), this.collidePosZ)).inflate(2.0, 2.0, 2.0));
        for (LivingEntity entity : entities) {
            if (entity == this.caster) continue;
            float pad = entity.getPickRadius() + 0.5f;
            AABB aabb = entity.getBoundingBox().inflate((double)pad, (double)pad, (double)pad);
            Optional hit = aabb.clip(from, to);
            if (!aabb.contains(from) && !hit.isPresent()) continue;
            result.addEntityHit(entity);
        }
        return result;
    }

    public void push(Entity entityIn) {
    }

    public boolean canBeCollidedWith() {
        return false;
    }

    public boolean isPushable() {
        return false;
    }

    public boolean shouldRender(double x, double y, double z) {
        return true;
    }

    public boolean shouldRenderAtSqrDistance(double d) {
        double d0 = this.getBoundingBox().getSize() * 10.0;
        if (Double.isNaN(d0)) {
            d0 = 4.0;
        }
        return d < (d0 *= 64.0) * d0;
    }

    private void updateWithCaster() {
        this.setYaw((float)((double)(this.caster.yHeadRot + 90.0f) * Math.PI / 180.0));
        this.setPitch((float)((double)(-this.caster.getXRot()) * Math.PI / 180.0));
        float yawRad = (float)((double)this.caster.yHeadRot * Math.PI / 180.0);
        double forwardX = -Math.sin(yawRad);
        double forwardZ = Math.cos(yawRad);
        double forwardOffset = 0.65;
        double upOffset = 1.0;
        this.setPos(this.caster.getX() + forwardX * forwardOffset, this.caster.getY() + (double)this.caster.getEyeHeight() + upOffset, this.caster.getZ() + forwardZ * forwardOffset);
    }

    public static class LaserbeamHitResult {
        private BlockHitResult blockHit;
        private final List<LivingEntity> entities = new ArrayList<LivingEntity>();

        public BlockHitResult getBlockHit() {
            return this.blockHit;
        }

        public void setBlockHit(HitResult rayTraceResult) {
            if (rayTraceResult.getType() == HitResult.Type.BLOCK) {
                this.blockHit = (BlockHitResult)rayTraceResult;
            }
        }

        public void addEntityHit(LivingEntity entity) {
            this.entities.add(entity);
        }
    }
}

