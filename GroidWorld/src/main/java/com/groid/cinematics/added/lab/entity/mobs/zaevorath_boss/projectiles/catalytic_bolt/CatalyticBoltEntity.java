/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.github.L_Ender.cataclysm.client.particle.Options.CustomPoofParticleOptions
 *  com.groid.cinematics.added.lab.iron.Utils
 *  com.groid.cinematics.added.lab.iron.AbstractMagicProjectile
 *  com.groid.cinematics.added.lab.iron.FieryExplosionParticlesPacket
 *  com.groid.cinematics.added.lab.iron.SoundRegistry
 *  com.groid.cinematics.added.lab.iron.PacketDistributor
 *  com.groid.cinematics.added.lab.iron.ParticleHelper
 *  net.minecraft.core.particles.ParticleOptions
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.network.syncher.EntityDataAccessor
 *  net.minecraft.network.syncher.EntityDataSerializer
 *  net.minecraft.network.syncher.EntityDataSerializers
 *  net.minecraft.network.syncher.SynchedEntityData
 *  net.minecraft.sounds.SoundEvent
 *  net.minecraft.sounds.SoundEvents
 *  net.minecraft.util.Mth
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.projectile.Projectile
 *  net.minecraft.world.level.ClipContext$Fluid
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.phys.EntityHitResult
 *  net.minecraft.world.phys.HitResult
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
package com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.projectiles.catalytic_bolt;

import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.misc.IZaevorathDiscardable;
import com.groid.cinematics.added.lab.LabEntities;
import com.groid.cinematics.added.lab.LabMessages;
import com.groid.cinematics.added.lab.LabParticles;
import com.groid.cinematics.added.lab.LabSounds;
import com.groid.cinematics.added.lab.network.AcidicExplosionParticlesPacket;
import com.groid.cinematics.added.lab.network.AquaExplosionParticlesPacket;
import com.groid.cinematics.added.lab.util.TravelopticsDamageTypes;
import com.github.L_Ender.cataclysm.client.particle.Options.CustomPoofParticleOptions;
import com.groid.cinematics.added.lab.iron.Utils;
import com.groid.cinematics.added.lab.iron.AbstractMagicProjectile;
import com.groid.cinematics.added.lab.iron.FieryExplosionParticlesPacket;
import com.groid.cinematics.added.lab.iron.SoundRegistry;
import com.groid.cinematics.added.lab.iron.PacketDistributor;
import com.groid.cinematics.added.lab.iron.ParticleHelper;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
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

public class CatalyticBoltEntity
extends AbstractMagicProjectile
implements GeoEntity,
IZaevorathDiscardable {
    private static final EntityDataAccessor<Integer> ELEMENT = SynchedEntityData.defineId(CatalyticBoltEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> HP_DAMAGE = SynchedEntityData.defineId(CatalyticBoltEntity.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private static final RawAnimation ANIMATION_LOOP = RawAnimation.begin().thenLoop("idle");

    public CatalyticBoltEntity(EntityType<? extends Projectile> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
        this.setNoGravity(true);
    }

    public CatalyticBoltEntity(Level pLevel, LivingEntity pShooter) {
        this((EntityType<? extends Projectile>)((EntityType)LabEntities.CATALYTIC_BOLT.get()), pLevel);
        this.setOwner(pShooter);
    }

    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(ELEMENT, 0);
        this.entityData.define(HP_DAMAGE, Float.valueOf(0.0f));
    }

    protected void addAdditionalSaveData(CompoundTag pCompound) {
        super.addAdditionalSaveData(pCompound);
        pCompound.putInt("Element", this.getElement());
        pCompound.putFloat("HpDamage", this.getHpDamage());
    }

    protected void readAdditionalSaveData(CompoundTag pCompound) {
        super.readAdditionalSaveData(pCompound);
        if (pCompound.contains("Element")) {
            this.setElement(pCompound.getInt("Element"));
        }
        if (pCompound.contains("HpDamage")) {
            this.setHpDamage(pCompound.getFloat("HpDamage"));
        }
    }

    public int getElement() {
        return (Integer)this.entityData.get(ELEMENT);
    }

    public void setElement(int element) {
        this.entityData.set(ELEMENT, element);
    }

    public float getHpDamage() {
        return ((Float)this.entityData.get(HP_DAMAGE)).floatValue();
    }

    public void setHpDamage(float hpDamage) {
        this.entityData.set(HP_DAMAGE, Float.valueOf(Math.max(0.0f, hpDamage)));
    }

    private float computeDamageFor(LivingEntity target) {
        return this.damage + target.getMaxHealth() * this.getHpDamage();
    }

    public void trailParticles() {
        Vec3 vec3 = this.getDeltaMovement();
        double d0 = this.getX() - vec3.x;
        double d1 = this.getY() - vec3.y;
        double d2 = this.getZ() - vec3.z;
        int count = Mth.clamp((int)((int)(vec3.lengthSqr() * 2.0)), (int)1, (int)4);
        switch (this.getElement()) {
            case 0: {
                for (int i = 0; i < count; ++i) {
                    Vec3 random = Utils.getRandomVec3((double)(this.getBbHeight() * 0.2f));
                    float f = (float)i / (float)count;
                    double x = Mth.lerp((double)f, (double)d0, (double)(this.getX() + vec3.x));
                    double y = Mth.lerp((double)f, (double)d1, (double)(this.getY() + vec3.y));
                    double z = Mth.lerp((double)f, (double)d2, (double)(this.getZ() + vec3.z));
                    this.level().addParticle((ParticleOptions)LabParticles.ACIDIC_SMOKE_PARTICLE.get(), true, x - random.x, y + (double)(this.getBbHeight() * 0.5f) - random.y, z - random.z, 0.0, 0.0, 0.0);
                }
                break;
            }
            case 1: {
                for (int i = 0; i < count; ++i) {
                    Vec3 random = Utils.getRandomVec3((double)(this.getBbHeight() * 0.2f));
                    float f = (float)i / (float)count;
                    double x = Mth.lerp((double)f, (double)d0, (double)(this.getX() + vec3.x));
                    double y = Mth.lerp((double)f, (double)d1, (double)(this.getY() + vec3.y));
                    double z = Mth.lerp((double)f, (double)d2, (double)(this.getZ() + vec3.z));
                    this.level().addParticle(ParticleHelper.FIERY_SMOKE, true, x - random.x, y + (double)(this.getBbHeight() * 0.5f) - random.y, z - random.z, 0.0, 0.0, 0.0);
                }
                break;
            }
            case 2: {
                float yHeading = -((float)(Mth.atan2((double)this.getDeltaMovement().z, (double)this.getDeltaMovement().x) * 57.2957763671875) + 90.0f);
                float radius = 0.4f;
                int spiralSteps = 8;
                for (int j = 0; j < spiralSteps; ++j) {
                    float offset = 1.0f / (float)spiralSteps * (float)j;
                    double radians = ((float)this.tickCount + offset) / 7.5f * 360.0f * ((float)Math.PI / 180);
                    Vec3 swirl = new Vec3(Math.cos(radians) * (double)radius, Math.sin(radians) * (double)radius, 0.0).yRot(yHeading * ((float)Math.PI / 180));
                    double sx = this.getX() + swirl.x;
                    double sy = this.getY() + swirl.y + (double)(this.getBbHeight() / 2.0f);
                    double sz = this.getZ() + swirl.z;
                    Vec3 jitter = Utils.getRandomVec3((double)0.05f);
                    this.level().addAlwaysVisibleParticle((ParticleOptions)LabParticles.WATER_BUBBLE_ENERGY_PARTICLE.get(), true, sx, sy, sz, jitter.x, jitter.y, jitter.z);
                }
                int foamCount = Mth.clamp((int)((int)(vec3.lengthSqr() * 3.0)), (int)2, (int)6);
                for (int i = 0; i < foamCount; ++i) {
                    Vec3 random = Utils.getRandomVec3((double)(this.getBbHeight() * 0.2f));
                    float f = (float)i / (float)foamCount;
                    double x = Mth.lerp((double)f, (double)d0, (double)(this.getX() + vec3.x));
                    double y = Mth.lerp((double)f, (double)d1, (double)(this.getY() + vec3.y));
                    double z = Mth.lerp((double)f, (double)d2, (double)(this.getZ() + vec3.z));
                    if (!(this.random.nextFloat() < 0.5f)) continue;
                    float[] rgb = new float[]{0.46f, 0.83f, 0.96f};
                    int rand = this.random.nextInt(20) - 10;
                    int r = Math.max(0, Math.min(255, (int)(rgb[0] * 255.0f) + rand));
                    int g = Math.max(0, Math.min(255, (int)(rgb[1] * 255.0f) + rand));
                    int b = Math.max(0, Math.min(255, (int)(rgb[2] * 255.0f) + rand));
                    this.level().addParticle((ParticleOptions)new CustomPoofParticleOptions(r, g, b, 0.05f), x - random.x, y + (double)(this.getBbHeight() * 0.5f) - random.y, z - random.z, 0.0, -0.01, 0.0);
                }
                break;
            }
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
            EntityHitResult entityHit;
            this.impactParticles(this.xOld, this.yOld, this.zOld);
            Entity directHitEntity = null;
            if (hitResult instanceof EntityHitResult && (directHitEntity = (entityHit = (EntityHitResult)hitResult).getEntity()) instanceof LivingEntity) {
                LivingEntity livingEntity = (LivingEntity)directHitEntity;
                if (this.canHitEntity(directHitEntity)) {
                    livingEntity.hurt(TravelopticsDamageTypes.causeZaevorathMagicDamage(this, this.getOwner()), this.computeDamageFor(livingEntity));
                }
            }
            float explosionRadius = this.getExplosionRadius();
            float explosionRadiusSqr = explosionRadius * explosionRadius;
            var entities = this.level().getEntities(this, this.getBoundingBox().inflate((double)explosionRadius));
            Vec3 losPoint = Utils.raycastForBlock((Level)this.level(), (Vec3)this.position(), (Vec3)this.position().add(0.0, 2.0, 0.0), (ClipContext.Fluid)ClipContext.Fluid.NONE).getLocation();
            for (Entity entity : entities) {
                double distanceSqr;
                if (entity == directHitEntity || !((distanceSqr = entity.distanceToSqr(hitResult.getLocation())) < (double)explosionRadiusSqr) || !this.canHitEntity(entity) || !Utils.hasLineOfSight((Level)this.level(), (Vec3)losPoint, (Vec3)entity.getBoundingBox().getCenter(), (boolean)true) || !(entity instanceof LivingEntity)) continue;
                LivingEntity livingEntity = (LivingEntity)entity;
                livingEntity.hurt(TravelopticsDamageTypes.causeZaevorathMagicDamage(this, this.getOwner()), this.computeDamageFor(livingEntity));
            }
            this.spawnExplosionParticles(hitResult);
            this.playElementImpactSounds();
            this.discardHelper(hitResult);
        }
    }

    private void playElementImpactSounds() {
        float pitch = (1.0f + (this.level().random.nextFloat() - this.level().random.nextFloat()) * 0.2f) * 0.7f;
        SoundEvent sound = switch (this.getElement()) {
            case 0 -> (SoundEvent)SoundRegistry.ACID_ORB_IMPACT.get();
            case 1 -> SoundEvents.GENERIC_EXPLODE;
            case 2 -> (SoundEvent)LabSounds.HYDROSHOT_IMPACT.get();
            default -> (SoundEvent)SoundRegistry.ACID_ORB_IMPACT.get();
        };
        this.playSound(sound, 1.0f, pitch);
    }

    private void spawnExplosionParticles(HitResult hitResult) {
        Vec3 impactPos = hitResult.getLocation().subtract(this.getDeltaMovement().scale(0.5));
        float radius = this.getExplosionRadius();
        switch (this.getElement()) {
            case 0: {
                LabMessages.sendToPlayersTrackingEntity(this, new AcidicExplosionParticlesPacket(impactPos, radius));
                break;
            }
            case 1: {
                PacketDistributor.sendToPlayersTrackingEntity(this, new FieryExplosionParticlesPacket(impactPos, radius));
                break;
            }
            case 2: {
                LabMessages.sendToPlayersTrackingEntity(this, new AquaExplosionParticlesPacket(impactPos, radius));
            }
        }
    }

    public float[] getElementRGB() {
        float[] fArray;
        switch (this.getElement()) {
            case 1: {
                float[] fArray2 = new float[3];
                fArray2[0] = 1.0f;
                fArray2[1] = 0.53f;
                fArray = fArray2;
                fArray2[2] = 0.11f;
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

    private PlayState animationPredicate(AnimationState<CatalyticBoltEntity> event) {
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

