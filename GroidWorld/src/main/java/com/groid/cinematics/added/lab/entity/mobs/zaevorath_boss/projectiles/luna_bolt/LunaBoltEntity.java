/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.github.L_Ender.cataclysm.client.particle.Options.CircleLightningParticleOptions
 *  com.groid.cinematics.added.lab.iron.Utils
 *  com.groid.cinematics.added.lab.iron.AbstractMagicProjectile
 *  javax.annotation.Nullable
 *  net.minecraft.core.particles.ParticleOptions
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.network.syncher.EntityDataAccessor
 *  net.minecraft.network.syncher.EntityDataSerializer
 *  net.minecraft.network.syncher.EntityDataSerializers
 *  net.minecraft.network.syncher.SynchedEntityData
 *  net.minecraft.sounds.SoundEvent
 *  net.minecraft.sounds.SoundEvents
 *  net.minecraft.sounds.SoundSource
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.projectile.Projectile
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.phys.AABB
 *  net.minecraft.world.phys.HitResult
 *  net.minecraft.world.phys.HitResult$Type
 *  net.minecraft.world.phys.Vec3
 *  software.bernie.geckolib.animatable.GeoEntity
 *  software.bernie.geckolib.core.animatable.GeoAnimatable
 *  software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache
 *  software.bernie.geckolib.core.animation.AnimatableManager$ControllerRegistrar
 *  software.bernie.geckolib.core.animation.AnimationController
 *  software.bernie.geckolib.core.animation.AnimationState
 *  software.bernie.geckolib.core.animation.RawAnimation
 *  software.bernie.geckolib.core.object.PlayState
 *  software.bernie.geckolib.util.GeckoLibUtil
 */
package com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.projectiles.luna_bolt;

import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.misc.IZaevorathDiscardable;
import com.groid.cinematics.added.lab.LabEntities;
import com.groid.cinematics.added.lab.LabMessages;
import com.groid.cinematics.added.lab.LabParticles;
import com.groid.cinematics.added.lab.util.TravelopticsDamageTypes;
import com.github.L_Ender.cataclysm.client.particle.Options.CircleLightningParticleOptions;
import com.groid.cinematics.added.lab.iron.Utils;
import com.groid.cinematics.added.lab.iron.AbstractMagicProjectile;
import java.util.Optional;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

public class LunaBoltEntity
extends AbstractMagicProjectile
implements GeoEntity,
IZaevorathDiscardable {
    private static final EntityDataAccessor<Integer> MAX_AGE = SynchedEntityData.defineId(LunaBoltEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> TARGET_X = SynchedEntityData.defineId(LunaBoltEntity.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> TARGET_Y = SynchedEntityData.defineId(LunaBoltEntity.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> TARGET_Z = SynchedEntityData.defineId(LunaBoltEntity.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> HAS_TARGET = SynchedEntityData.defineId(LunaBoltEntity.class, (EntityDataSerializer)EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> HIT_ENTITY = SynchedEntityData.defineId(LunaBoltEntity.class, (EntityDataSerializer)EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Float> HP_DAMAGE = SynchedEntityData.defineId(LunaBoltEntity.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    private static final RawAnimation ANIMATION_LOOP = RawAnimation.begin().thenLoop("idle");
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    public float homingStrength = 0.22f;
    private boolean hasReachedTarget = false;

    public LunaBoltEntity(EntityType<? extends Projectile> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
        this.setNoGravity(true);
        this.noPhysics = true;
    }

    public LunaBoltEntity(Level pLevel, LivingEntity pShooter) {
        this((EntityType<? extends Projectile>)((EntityType)LabEntities.LUNA_BOLT.get()), pLevel);
        this.setOwner(pShooter);
    }

    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(MAX_AGE, -1);
        this.entityData.define(TARGET_X, Float.valueOf(0.0f));
        this.entityData.define(TARGET_Y, Float.valueOf(0.0f));
        this.entityData.define(TARGET_Z, Float.valueOf(0.0f));
        this.entityData.define(HAS_TARGET, false);
        this.entityData.define(HIT_ENTITY, true);
        this.entityData.define(HP_DAMAGE, Float.valueOf(0.0f));
    }

    public int getMaxAge() {
        return (Integer)this.entityData.get(MAX_AGE);
    }

    public void setMaxAge(int age) {
        this.entityData.set(MAX_AGE, age);
    }

    public boolean canHitEntities() {
        return (Boolean)this.entityData.get(HIT_ENTITY);
    }

    public void setHitEntity(boolean hitEntity) {
        this.entityData.set(HIT_ENTITY, hitEntity);
    }

    public float getHpDamage() {
        return ((Float)this.entityData.get(HP_DAMAGE)).floatValue();
    }

    public void setHpDamage(float hpDamage) {
        this.entityData.set(HP_DAMAGE, Float.valueOf(hpDamage));
    }

    private float computeDamageFor(LivingEntity target) {
        return this.damage + target.getMaxHealth() * this.getHpDamage();
    }

    public boolean hasTarget() {
        return (Boolean)this.entityData.get(HAS_TARGET);
    }

    public void setTargetPosition(Vec3 target) {
        if (target != null) {
            this.entityData.set(TARGET_X, Float.valueOf((float)target.x));
            this.entityData.set(TARGET_Y, Float.valueOf((float)target.y));
            this.entityData.set(TARGET_Z, Float.valueOf((float)target.z));
            this.entityData.set(HAS_TARGET, true);
        } else {
            this.entityData.set(HAS_TARGET, false);
        }
    }

    @Nullable
    public Vec3 getTargetPosition() {
        if (!this.hasTarget()) {
            return null;
        }
        return new Vec3((double)((Float)this.entityData.get(TARGET_X)).floatValue(), (double)((Float)this.entityData.get(TARGET_Y)).floatValue(), (double)((Float)this.entityData.get(TARGET_Z)).floatValue());
    }

    public void tick() {
        Vec3 targetPos;
        super.tick();
        if (this.getMaxAge() > 0 && this.tickCount >= this.getMaxAge()) {
            if (!this.level().isClientSide) {
                this.explodeAtTarget();
            }
            this.discard();
            return;
        }
        if (!this.level().isClientSide && this.hasTarget() && !this.hasReachedTarget && (targetPos = this.getTargetPosition()) != null) {
            double distSq = this.position().distanceToSqr(targetPos);
            if (distSq < 0.25 || this.getY() <= targetPos.y + 0.1) {
                this.hasReachedTarget = true;
                this.explodeAtTarget();
                this.discard();
                return;
            }
            this.homeTowards(targetPos, this.homingStrength);
        }
    }

    protected Vec3 homeTowards(Vec3 target, float strength) {
        double speed = this.getDeltaMovement().length();
        Vec3 currentMotion = this.getDeltaMovement().normalize();
        Vec3 wantedMotion = target.subtract(this.position()).normalize();
        Vec3 newMotion = Utils.slerp((double)strength, (Vec3)currentMotion, (Vec3)wantedMotion).scale(speed);
        this.setDeltaMovement(newMotion);
        return newMotion;
    }

    public void trailParticles() {
        Vec3 vec3 = this.getDeltaMovement();
        double movementLength = vec3.length();
        if (movementLength < 0.01) {
            return;
        }
        AABB bb = this.getBoundingBox();
        int lightningCount = 2;
        Vec3 backDir = vec3.normalize().scale(-1.0);
        for (int i = 0; i < lightningCount; ++i) {
            double startX = bb.minX + this.random.nextDouble() * (bb.maxX - bb.minX);
            double startY = bb.minY + this.random.nextDouble() * (bb.maxY - bb.minY);
            double startZ = bb.minZ + this.random.nextDouble() * (bb.maxZ - bb.minZ);
            double trailDist = 0.6 + movementLength * 0.4;
            double endX = startX + backDir.x * trailDist;
            double endY = startY + backDir.y * trailDist;
            double endZ = startZ + backDir.z * trailDist;
            this.level().addParticle((ParticleOptions)new CircleLightningParticleOptions(0.1f, 175, 174, 215), startX, startY, startZ, endX, endY, endZ);
        }
        int spiralSteps = 6;
        float yHeading = -((float)(Math.atan2(vec3.z, vec3.x) * 57.29577951308232) + 90.0f);
        float swirlRadius = 0.35f;
        for (int j = 0; j < spiralSteps; ++j) {
            float offset = 1.0f / (float)spiralSteps * (float)j;
            double radians = ((float)this.tickCount + offset) / 7.5f * 360.0f * ((float)Math.PI / 180);
            Vec3 swirl = new Vec3(Math.cos(radians) * (double)swirlRadius, Math.sin(radians) * (double)swirlRadius, 0.0).yRot(yHeading * ((float)Math.PI / 180));
            Vec3 jitter = Utils.getRandomVec3((double)0.04f);
            this.level().addAlwaysVisibleParticle((ParticleOptions)LabParticles.MOON_BUBBLE_ENERGY.get(), true, this.getX() + swirl.x, this.getY() + swirl.y + (double)(this.getBbHeight() / 2.0f), this.getZ() + swirl.z, jitter.x, jitter.y, jitter.z);
        }
    }

    public void impactParticles(double x, double y, double z) {
    }

    public float getSpeed() {
        return 1.0f;
    }

    public Optional<Supplier<SoundEvent>> getImpactSound() {
        return Optional.empty();
    }

    protected void onHit(HitResult hitResult) {
        if (!this.level().isClientSide) {
            if (hitResult.getType() == HitResult.Type.BLOCK) {
                return;
            }
            if (hitResult.getType() == HitResult.Type.ENTITY && !this.canHitEntities()) {
                return;
            }
            this.explodeAtTarget();
            this.discardHelper(hitResult);
        }
    }

    private void explodeAtTarget() {
        Vec3 explosionPos = this.position();
        float explosionRadius = this.getExplosionRadius();
        float explosionRadiusSqr = explosionRadius * explosionRadius;
        AABB searchBox = new AABB(explosionPos.x - (double)explosionRadius, explosionPos.y - (double)explosionRadius, explosionPos.z - (double)explosionRadius, explosionPos.x + (double)explosionRadius, explosionPos.y + (double)explosionRadius, explosionPos.z + (double)explosionRadius);
        for (Entity entity : this.level().getEntities(this, searchBox, e -> e instanceof LivingEntity)) {
            if (!this.canHitEntity(entity) || !(entity.distanceToSqr(explosionPos) < (double)explosionRadiusSqr) || !(entity instanceof LivingEntity)) continue;
            LivingEntity living = (LivingEntity)entity;
            living.hurt(TravelopticsDamageTypes.causeZaevorathMagicDamage(this, this.getOwner()), this.computeDamageFor(living));
        }
        this.level().playSound(null, explosionPos.x, explosionPos.y, explosionPos.z, SoundEvents.LARGE_AMETHYST_BUD_BREAK, SoundSource.NEUTRAL, 2.0f, (1.0f + (this.level().random.nextFloat() - this.level().random.nextFloat()) * 0.2f) * 0.7f);
        LabMessages.sendExplosionBurstToRange(this.level(), this.position(), 32.0, explosionRadius * 1.35f, 10, 12172772, true, explosionRadius * 2.0f, 12172772);
    }

    protected void addAdditionalSaveData(CompoundTag pCompound) {
        super.addAdditionalSaveData(pCompound);
        pCompound.putInt("MaxAge", this.getMaxAge());
        pCompound.putFloat("HomingStrength", this.homingStrength);
        pCompound.putBoolean("HasReachedTarget", this.hasReachedTarget);
        pCompound.putBoolean("HitEntity", this.canHitEntities());
        pCompound.putFloat("HpDamage", this.getHpDamage());
        Vec3 target = this.getTargetPosition();
        if (target != null) {
            pCompound.putDouble("TargetX", target.x);
            pCompound.putDouble("TargetY", target.y);
            pCompound.putDouble("TargetZ", target.z);
        }
    }

    protected void readAdditionalSaveData(CompoundTag pCompound) {
        super.readAdditionalSaveData(pCompound);
        if (pCompound.contains("MaxAge")) {
            this.setMaxAge(pCompound.getInt("MaxAge"));
        }
        if (pCompound.contains("HomingStrength")) {
            this.homingStrength = pCompound.getFloat("HomingStrength");
        }
        if (pCompound.contains("HasReachedTarget")) {
            this.hasReachedTarget = pCompound.getBoolean("HasReachedTarget");
        }
        if (pCompound.contains("HitEntity")) {
            this.setHitEntity(pCompound.getBoolean("HitEntity"));
        }
        if (pCompound.contains("HpDamage")) {
            this.setHpDamage(pCompound.getFloat("HpDamage"));
        }
        if (pCompound.contains("TargetX")) {
            this.setTargetPosition(new Vec3(pCompound.getDouble("TargetX"), pCompound.getDouble("TargetY"), pCompound.getDouble("TargetZ")));
        }
    }

    private PlayState animationPredicate(AnimationState<LunaBoltEntity> event) {
        event.getController().setAnimation(ANIMATION_LOOP);
        return PlayState.CONTINUE;
    }

    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController[]{new AnimationController(this, "controller", 0, this::animationPredicate)});
    }

    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }
}

