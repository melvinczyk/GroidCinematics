/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.core.particles.ParticleOptions
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.network.protocol.Packet
 *  net.minecraft.network.protocol.game.ClientGamePacketListener
 *  net.minecraft.network.syncher.EntityDataAccessor
 *  net.minecraft.network.syncher.EntityDataSerializer
 *  net.minecraft.network.syncher.EntityDataSerializers
 *  net.minecraft.network.syncher.SynchedEntityData
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.sounds.SoundEvents
 *  net.minecraft.world.damagesource.DamageSource
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.phys.Vec3
 *  net.minecraftforge.network.NetworkHooks
 */
package com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.projectiles.catalytic_portal;

import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.misc.IZaevorathDiscardable;
import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.projectiles.catalytic_bolt.CatalyticBoltEntity;
import com.groid.cinematics.added.lab.LabEntities;
import com.groid.cinematics.added.lab.particle.animated_star.AnimatedStarAquaParticleOptions;
import com.groid.cinematics.added.lab.particle.animated_star.AnimatedStarFireParticleOptions;
import com.groid.cinematics.added.lab.particle.animated_star.AnimatedStarNatureParticleOptions;
import com.groid.cinematics.added.lab.particle.charging_trail.ChargingTrailParticleOptions;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;

public class CatalyticPortalEntity
extends Entity
implements IZaevorathDiscardable {
    private static final EntityDataAccessor<Integer> WARMUP_TICKS = SynchedEntityData.defineId(CatalyticPortalEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> DAMAGE = SynchedEntityData.defineId(CatalyticPortalEntity.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> HP_DAMAGE = SynchedEntityData.defineId(CatalyticPortalEntity.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> EXPLOSION_RADIUS = SynchedEntityData.defineId(CatalyticPortalEntity.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> PROJECTILE_SPEED = SynchedEntityData.defineId(CatalyticPortalEntity.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> ELEMENT = SynchedEntityData.defineId(CatalyticPortalEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> HAS_FIRED = SynchedEntityData.defineId(CatalyticPortalEntity.class, (EntityDataSerializer)EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> WARMUP_COMPLETE = SynchedEntityData.defineId(CatalyticPortalEntity.class, (EntityDataSerializer)EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> SHOOT_DELAY = SynchedEntityData.defineId(CatalyticPortalEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private LivingEntity owner;
    private UUID ownerUuid;
    private LivingEntity target;
    private UUID targetUuid;

    public CatalyticPortalEntity(EntityType<? extends CatalyticPortalEntity> entityType, Level level) {
        super(entityType, level);
        this.noPhysics = true;
    }

    public CatalyticPortalEntity(Level level, double x, double y, double z, LivingEntity owner, @Nullable LivingEntity target, int warmup, float damage, float hpDamage, float radius, float speed, int element) {
        this((EntityType<? extends CatalyticPortalEntity>)((EntityType)LabEntities.CATALYTIC_PORTAL.get()), level);
        this.setPos(x, y, z);
        this.setOwner(owner);
        this.setTarget(target);
        this.setWarmupTicks(warmup);
        this.setDamage(damage);
        this.setHpDamage(hpDamage);
        this.setExplosionRadius(radius);
        this.setProjectileSpeed(speed);
        this.setElement(element);
        this.noPhysics = true;
    }

    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }

    protected void defineSynchedData() {
        this.entityData.define(WARMUP_TICKS, 20);
        this.entityData.define(DAMAGE, Float.valueOf(10.0f));
        this.entityData.define(HP_DAMAGE, Float.valueOf(0.0f));
        this.entityData.define(EXPLOSION_RADIUS, Float.valueOf(3.0f));
        this.entityData.define(PROJECTILE_SPEED, Float.valueOf(1.5f));
        this.entityData.define(ELEMENT, 0);
        this.entityData.define(HAS_FIRED, false);
        this.entityData.define(WARMUP_COMPLETE, false);
        this.entityData.define(SHOOT_DELAY, 0);
    }

    public int getWarmupTicks() {
        return (Integer)this.entityData.get(WARMUP_TICKS);
    }

    public void setWarmupTicks(int ticks) {
        this.entityData.set(WARMUP_TICKS, ticks);
    }

    public float getDamage() {
        return ((Float)this.entityData.get(DAMAGE)).floatValue();
    }

    public void setDamage(float damage) {
        this.entityData.set(DAMAGE, Float.valueOf(damage));
    }

    public float getHpDamage() {
        return ((Float)this.entityData.get(HP_DAMAGE)).floatValue();
    }

    public void setHpDamage(float hpDamage) {
        this.entityData.set(HP_DAMAGE, Float.valueOf(hpDamage));
    }

    public float getExplosionRadius() {
        return ((Float)this.entityData.get(EXPLOSION_RADIUS)).floatValue();
    }

    public void setExplosionRadius(float radius) {
        this.entityData.set(EXPLOSION_RADIUS, Float.valueOf(radius));
    }

    public float getProjectileSpeed() {
        return ((Float)this.entityData.get(PROJECTILE_SPEED)).floatValue();
    }

    public void setProjectileSpeed(float speed) {
        this.entityData.set(PROJECTILE_SPEED, Float.valueOf(speed));
    }

    public int getElement() {
        return (Integer)this.entityData.get(ELEMENT);
    }

    public void setElement(int element) {
        this.entityData.set(ELEMENT, element);
    }

    public boolean hasFired() {
        return (Boolean)this.entityData.get(HAS_FIRED);
    }

    public void setHasFired(boolean fired) {
        this.entityData.set(HAS_FIRED, fired);
    }

    public boolean isWarmupComplete() {
        return (Boolean)this.entityData.get(WARMUP_COMPLETE);
    }

    public void setWarmupComplete(boolean complete) {
        this.entityData.set(WARMUP_COMPLETE, complete);
    }

    public int getShootDelay() {
        return (Integer)this.entityData.get(SHOOT_DELAY);
    }

    public void setShootDelay(int delay) {
        this.entityData.set(SHOOT_DELAY, delay);
    }

    public void setOwner(@Nullable LivingEntity owner) {
        this.owner = owner;
        this.ownerUuid = owner == null ? null : owner.getUUID();
    }

    @Nullable
    public LivingEntity getOwner() {
        Entity entity;
        if (this.owner == null && this.ownerUuid != null && this.level() instanceof ServerLevel && (entity = ((ServerLevel)this.level()).getEntity(this.ownerUuid)) instanceof LivingEntity) {
            this.owner = (LivingEntity)entity;
        }
        return this.owner;
    }

    public void setTarget(@Nullable LivingEntity target) {
        this.target = target;
        this.targetUuid = target == null ? null : target.getUUID();
    }

    @Nullable
    public LivingEntity getTarget() {
        Entity entity;
        if (this.target == null && this.targetUuid != null && this.level() instanceof ServerLevel && (entity = ((ServerLevel)this.level()).getEntity(this.targetUuid)) instanceof LivingEntity) {
            this.target = (LivingEntity)entity;
        }
        return this.target;
    }

    public void tick() {
        super.tick();
        if (!this.level().isClientSide) {
            int currentWarmup = this.getWarmupTicks();
            if (currentWarmup > 0) {
                this.setWarmupTicks(currentWarmup - 1);
                if (currentWarmup == 1) {
                    this.setWarmupComplete(true);
                    this.setShootDelay(8);
                    this.playSound(SoundEvents.EXPERIENCE_ORB_PICKUP, 3.0f, 1.2f);
                }
            } else if (this.isWarmupComplete() && !this.hasFired()) {
                int delay = this.getShootDelay();
                if (delay > 0) {
                    this.setShootDelay(delay - 1);
                } else {
                    this.playSound(SoundEvents.FIRECHARGE_USE, 3.0f, 1.0f);
                    this.fireProjectile();
                    this.setHasFired(true);
                    this.discard();
                }
            }
        } else {
            if (this.getWarmupTicks() > 0 && this.tickCount % 2 == 0) {
                this.spawnChargingParticles();
            }
            if (this.isWarmupComplete() && this.getShootDelay() == 8) {
                this.spawnStarParticle();
            }
        }
    }

    private void fireProjectile() {
        LivingEntity target = this.getTarget();
        if (target == null || !target.isAlive()) {
            return;
        }
        Vec3 targetPos = target.position().add(0.0, (double)target.getBbHeight() * 0.5, 0.0);
        Vec3 direction = targetPos.subtract(this.position()).normalize();
        CatalyticBoltEntity bolt = new CatalyticBoltEntity(this.level(), this.getOwner());
        bolt.setPos(this.getX(), this.getY() + 0.5, this.getZ());
        bolt.setElement(this.getElement());
        bolt.setDamage(this.getDamage());
        bolt.setHpDamage(this.getHpDamage());
        bolt.setExplosionRadius(this.getExplosionRadius());
        bolt.setDeltaMovement(direction.scale((double)this.getProjectileSpeed()));
        this.level().addFreshEntity(bolt);
    }

    private void spawnChargingParticles() {
        Vec3 portalCenter = this.position();
        float[] rgb = this.getElementRGB();
        int particleCount = 1;
        for (int i = 0; i < particleCount; ++i) {
            double angle = this.random.nextDouble() * Math.PI * 2.0;
            double verticalAngle = (this.random.nextDouble() - 0.5) * Math.PI;
            double radius = 4.0 + this.random.nextDouble();
            double xOffset = Math.cos(angle) * Math.cos(verticalAngle) * radius;
            double yOffset = Math.sin(verticalAngle) * radius;
            double zOffset = Math.sin(angle) * Math.cos(verticalAngle) * radius;
            Vec3 spawnPos = portalCenter.add(xOffset, yOffset, zOffset);
            this.level().addParticle((ParticleOptions)new ChargingTrailParticleOptions(rgb[0], rgb[1], rgb[2], 8, true, false, 1.2f), spawnPos.x, spawnPos.y, spawnPos.z, portalCenter.x, portalCenter.y, portalCenter.z);
        }
    }

    private void spawnStarParticle() {
        Vec3 pos = this.position();
        switch (this.getElement()) {
            case 0: {
                this.level().addParticle((ParticleOptions)new AnimatedStarNatureParticleOptions(2.0f, 8), pos.x, pos.y, pos.z, 0.0, 0.0, 0.0);
                break;
            }
            case 1: {
                this.level().addParticle((ParticleOptions)new AnimatedStarFireParticleOptions(2.0f, 8), pos.x, pos.y, pos.z, 0.0, 0.0, 0.0);
                break;
            }
            case 2: {
                this.level().addParticle((ParticleOptions)new AnimatedStarAquaParticleOptions(2.0f, 8), pos.x, pos.y, pos.z, 0.0, 0.0, 0.0);
            }
        }
    }

    private float[] getElementRGB() {
        float[] fArray;
        switch (this.getElement()) {
            case 1: {
                float[] fArray2 = new float[3];
                fArray2[0] = 1.0f;
                fArray2[1] = 0.42f;
                fArray = fArray2;
                fArray2[2] = 0.1f;
                break;
            }
            case 2: {
                float[] fArray3 = new float[3];
                fArray3[0] = 0.46f;
                fArray3[1] = 0.83f;
                fArray = fArray3;
                fArray3[2] = 0.96f;
                break;
            }
            default: {
                float[] fArray4 = new float[3];
                fArray4[0] = 0.55f;
                fArray4[1] = 1.0f;
                fArray = fArray4;
                fArray4[2] = 0.03f;
            }
        }
        return fArray;
    }

    public boolean isInvulnerableTo(DamageSource source) {
        return true;
    }

    public boolean isPushable() {
        return false;
    }

    public boolean isPickable() {
        return false;
    }

    public boolean fireImmune() {
        return true;
    }

    public boolean ignoreExplosion() {
        return true;
    }

    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("Warmup", this.getWarmupTicks());
        tag.putFloat("Damage", this.getDamage());
        tag.putFloat("HpDamage", this.getHpDamage());
        tag.putFloat("ExplosionRadius", this.getExplosionRadius());
        tag.putFloat("ProjectileSpeed", this.getProjectileSpeed());
        tag.putInt("Element", this.getElement());
        tag.putBoolean("HasFired", this.hasFired());
        tag.putBoolean("WarmupComplete", this.isWarmupComplete());
        tag.putInt("ShootDelay", this.getShootDelay());
        if (this.ownerUuid != null) {
            tag.putUUID("Owner", this.ownerUuid);
        }
        if (this.targetUuid != null) {
            tag.putUUID("Target", this.targetUuid);
        }
    }

    protected void readAdditionalSaveData(CompoundTag tag) {
        this.setWarmupTicks(tag.getInt("Warmup"));
        this.setDamage(tag.getFloat("Damage"));
        this.setHpDamage(tag.getFloat("HpDamage"));
        this.setExplosionRadius(tag.getFloat("ExplosionRadius"));
        this.setProjectileSpeed(tag.getFloat("ProjectileSpeed"));
        this.setElement(tag.getInt("Element"));
        this.setHasFired(tag.getBoolean("HasFired"));
        this.setWarmupComplete(tag.getBoolean("WarmupComplete"));
        this.setShootDelay(tag.getInt("ShootDelay"));
        if (tag.hasUUID("Owner")) {
            this.ownerUuid = tag.getUUID("Owner");
        }
        if (tag.hasUUID("Target")) {
            this.targetUuid = tag.getUUID("Target");
        }
    }
}

