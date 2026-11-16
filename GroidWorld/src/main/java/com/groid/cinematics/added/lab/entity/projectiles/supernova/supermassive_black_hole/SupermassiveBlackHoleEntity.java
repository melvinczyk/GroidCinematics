/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.groid.cinematics.added.lab.iron.MagicData
 *  com.groid.cinematics.added.lab.iron.AbstractSpell
 *  com.groid.cinematics.added.lab.iron.CameraShakeData
 *  com.groid.cinematics.added.lab.iron.CameraShakeManager
 *  com.groid.cinematics.added.lab.iron.DamageSources
 *  com.groid.cinematics.added.lab.iron.AntiMagicSusceptible
 *  com.groid.cinematics.added.lab.iron.SoundRegistry
 *  net.minecraft.core.particles.ParticleOptions
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.network.syncher.EntityDataAccessor
 *  net.minecraft.network.syncher.EntityDataSerializer
 *  net.minecraft.network.syncher.EntityDataSerializers
 *  net.minecraft.network.syncher.SynchedEntityData
 *  net.minecraft.sounds.SoundEvent
 *  net.minecraft.util.RandomSource
 *  net.minecraft.world.damagesource.DamageSource
 *  net.minecraft.world.effect.MobEffect
 *  net.minecraft.world.effect.MobEffectInstance
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.TamableAnimal
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.entity.projectile.Projectile
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.phys.AABB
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
package com.groid.cinematics.added.lab.entity.projectiles.supernova.supermassive_black_hole;

import com.groid.cinematics.added.lab.LabEntities;
import com.groid.cinematics.added.lab.LabParticles;
import com.groid.cinematics.added.lab.LabSpells;
import com.groid.cinematics.added.lab.util.TravelopticsTags;
import com.groid.cinematics.added.lab.iron.MagicData;
import com.groid.cinematics.added.lab.iron.AbstractSpell;
import com.groid.cinematics.added.lab.iron.CameraShakeData;
import com.groid.cinematics.added.lab.iron.CameraShakeManager;
import com.groid.cinematics.added.lab.iron.DamageSources;
import com.groid.cinematics.added.lab.iron.AntiMagicSusceptible;
import com.groid.cinematics.added.lab.iron.SoundRegistry;
import java.util.List;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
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

public class SupermassiveBlackHoleEntity
extends Projectile
implements GeoEntity,
AntiMagicSusceptible {
    private static final EntityDataAccessor<Float> DATA_DAMAGE = SynchedEntityData.defineId(SupermassiveBlackHoleEntity.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_RADIUS = SynchedEntityData.defineId(SupermassiveBlackHoleEntity.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    private int maxAge = 200;
    private static final int loopSoundDurationInTicks = 320;
    private final RawAnimation SPIN_ANIMATION = RawAnimation.begin().thenPlay("blackhole_spin_loop");
    private final AnimationController controller = new AnimationController(this, "blackhole_controller", 0, this::animationPredicate);
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public SupermassiveBlackHoleEntity(EntityType<? extends Projectile> entityType, Level level) {
        super(entityType, level);
    }

    public SupermassiveBlackHoleEntity(Level level) {
        this((EntityType<? extends Projectile>)((EntityType)LabEntities.SUPERMASSIVE_BLACK_HOLE.get()), level);
    }

    protected void defineSynchedData() {
        this.entityData.define(DATA_DAMAGE, Float.valueOf(4.0f));
        this.entityData.define(DATA_RADIUS, Float.valueOf(20.0f));
    }

    protected void addAdditionalSaveData(CompoundTag compound) {
        super.addAdditionalSaveData(compound);
        compound.putFloat("Damage", this.getDamage());
        compound.putFloat("Radius", this.getRadius());
        compound.putInt("MaxAge", this.maxAge);
        compound.putInt("Age", this.tickCount);
    }

    protected void readAdditionalSaveData(CompoundTag compound) {
        super.readAdditionalSaveData(compound);
        if (compound.contains("Damage")) {
            this.setDamage(compound.getFloat("Damage"));
        }
        if (compound.contains("Radius")) {
            this.setRadius(compound.getFloat("Radius"));
        }
        if (compound.contains("MaxAge")) {
            this.maxAge = compound.getInt("MaxAge");
        }
        if (compound.contains("Age")) {
            this.tickCount = compound.getInt("Age");
        }
    }

    public void setRadius(float radius) {
        this.entityData.set(DATA_RADIUS, Float.valueOf(radius));
    }

    public float getRadius() {
        return ((Float)this.entityData.get(DATA_RADIUS)).floatValue();
    }

    public void setDamage(float damage) {
        this.entityData.set(DATA_DAMAGE, Float.valueOf(damage));
    }

    public float getDamage() {
        return ((Float)this.entityData.get(DATA_DAMAGE)).floatValue();
    }

    public void setMaxAge(int ticks) {
        this.maxAge = ticks;
    }

    public int getMaxAge() {
        return this.maxAge;
    }

    public void tick() {
        super.tick();
        if (!this.level().isClientSide) {
            LivingEntity living;
            Entity entity;
            if (this.tickCount >= this.maxAge) {
                this.playSound((SoundEvent)SoundRegistry.BLACK_HOLE_CAST.get(), this.getRadius() / 2.0f, 1.0f);
                this.discard();
                return;
            }
            if ((this.tickCount - 1) % 320 == 0) {
                this.playSound((SoundEvent)SoundRegistry.BLACK_HOLE_LOOP.get(), this.getRadius() / 3.0f, 1.0f);
            }
            if (this.tickCount % 30 == 0) {
                CameraShakeManager.addCameraShake((CameraShakeData)new CameraShakeData(this.level(), 35, this.position(), this.getRadius()));
            }
            LivingEntity owner = (entity = this.getOwner()) instanceof LivingEntity ? (living = (LivingEntity)entity) : null;
            AABB aabb = new AABB(this.blockPosition()).inflate((double)this.getRadius());
            Vec3 center = this.position();
            for (Entity entity2 : this.level().getEntities(this, aabb, e -> e != this && e != owner)) {
                Vec3 entityPos;
                double distance;
                Player player;
                if (entity2.getType().is(TravelopticsTags.SUPERMASSIVE_BLACKHOLE_PULL_BLACKLIST) || entity2 instanceof Player && ((player = (Player)entity2).isCreative() || player.isSpectator()) || (distance = center.distanceTo(entityPos = entity2.position())) > (double)this.getRadius()) continue;
                double deadZoneRadius = 2.0;
                if (distance <= deadZoneRadius) {
                    Vec3 centeringForce = center.subtract(entityPos).scale(0.15);
                    Vec3 currentMotion = entity2.getDeltaMovement();
                    Vec3 dampedMotion = currentMotion.scale(0.7);
                    entity2.setDeltaMovement(centeringForce.add(dampedMotion));
                    entity2.hurtMarked = true;
                } else {
                    double pullStrength = distance > (double)this.getRadius() * 0.7 ? 0.02 + 0.05 * (1.0 - distance / (double)this.getRadius()) : 0.08 + 0.15 * (1.0 - distance / (double)this.getRadius());
                    Vec3 pullVec = center.subtract(entityPos).normalize();
                    double verticalBoost = 1.5;
                    pullVec = entity2.onGround() && pullVec.y < 0.4 ? new Vec3(pullVec.x, Math.max(pullVec.y, 0.2) * verticalBoost, pullVec.z).normalize() : new Vec3(pullVec.x, pullVec.y * verticalBoost, pullVec.z).normalize();
                    Vec3 currentVelocity = entity2.getDeltaMovement();
                    Vec3 newVelocity = currentVelocity.add(pullVec.scale(pullStrength));
                    double speedCap = 0.6;
                    if (newVelocity.length() > speedCap) {
                        newVelocity = newVelocity.normalize().scale(speedCap);
                    }
                    entity2.setDeltaMovement(newVelocity);
                    entity2.hurtMarked = true;
                }
                entity2.fallDistance = 0.0f;
                if (!(entity2 instanceof LivingEntity)) continue;
                LivingEntity target = (LivingEntity)entity2;
                if (owner != null && (this.isAlly(owner, target) || this.isTamed(target))) continue;
                if (this.tickCount % 10 == 0 && distance < 8.0) {
                    DamageSources.applyDamage(target, (float)this.getDamage(), (DamageSource)((AbstractSpell)LabSpells.SUPERNOVA_SPELL.get()).getDamageSource(this, this.getOwner()));
                }
                if (this.tickCount % 20 != 0) continue;
                List<MobEffect> effectsToRemove = target.getActiveEffects().stream().map(MobEffectInstance::getEffect).toList();
                effectsToRemove.forEach(arg_0 -> ((LivingEntity)target).removeEffect(arg_0));
            }
        }
        if (this.tickCount % 2 == 0) {
            this.createPulsarJets(10.0f, 2.0f, 2.0f, 0.15f);
        }
    }

    private void createPulsarJets(float jetLength, float jetDensity, float jetSpread, float jetSpeed) {
        if (!this.level().isClientSide) {
            return;
        }
        Vec3 center = this.position();
        RandomSource random = this.level().getRandom();
        Vec3 upVector = new Vec3(0.0, 1.5, 0.0);
        Vec3 downVector = new Vec3(0.0, -1.5, 0.0);
        this.createJet(center, upVector, jetLength, jetDensity, jetSpread, jetSpeed, random);
        this.createJet(center, downVector, jetLength, jetDensity, jetSpread, jetSpeed, random);
    }

    private void createJet(Vec3 center, Vec3 direction, float jetLength, float jetDensity, float jetSpread, float jetSpeed, RandomSource random) {
        int particleCount = (int)(jetDensity * 15.0f);
        for (int i = 0; i < particleCount; ++i) {
            float distanceFactor = random.nextFloat();
            float distance = distanceFactor * jetLength;
            float coneRadius = distanceFactor * jetSpread;
            double angle = random.nextDouble() * 2.0 * Math.PI;
            double offsetX = Math.cos(angle) * (double)coneRadius;
            double offsetZ = Math.sin(angle) * (double)coneRadius;
            Vec3 pos = center.add(direction.x * (double)distance + offsetX, direction.y * (double)distance, direction.z * (double)distance + offsetZ);
            Vec3 particleDirection = new Vec3(direction.x + offsetX * 0.1, direction.y, direction.z + offsetZ * 0.1).normalize();
            double speedVariation = 0.5 + random.nextDouble();
            Vec3 velocity = particleDirection.scale((double)jetSpeed * speedVariation);
            this.level().addParticle((ParticleOptions)LabParticles.PURPLE_STAR_OUTWARD_PARTICLE.get(), true, pos.x, pos.y, pos.z, velocity.x, velocity.y, velocity.z);
        }
    }

    private boolean isAlly(LivingEntity owner, LivingEntity target) {
        return owner.getTeam() != null && owner.getTeam().isAlliedTo(target.getTeam());
    }

    private boolean isTamed(LivingEntity target) {
        if (target instanceof TamableAnimal) {
            TamableAnimal tamableAnimal = (TamableAnimal)target;
            return tamableAnimal.isTame();
        }
        return false;
    }

    public void onAntiMagic(MagicData playerMagicData) {
    }

    private PlayState animationPredicate(AnimationState event) {
        event.getController().setAnimation(this.SPIN_ANIMATION);
        return PlayState.CONTINUE;
    }

    public void registerControllers(AnimatableManager.ControllerRegistrar controllerRegistrar) {
        controllerRegistrar.add(new AnimationController[]{this.controller});
    }

    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }
}

