/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.github.L_Ender.cataclysm.client.particle.Options.NotSpinTrailParticleOptions
 *  com.groid.cinematics.added.lab.iron.MobEffectRegistry
 *  com.groid.cinematics.added.lab.iron.ParticleHelper
 *  javax.annotation.Nullable
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.particles.BlockParticleOption
 *  net.minecraft.core.particles.ParticleOptions
 *  net.minecraft.core.particles.ParticleTypes
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.network.protocol.Packet
 *  net.minecraft.network.protocol.game.ClientGamePacketListener
 *  net.minecraft.network.syncher.EntityDataAccessor
 *  net.minecraft.network.syncher.EntityDataSerializer
 *  net.minecraft.network.syncher.EntityDataSerializers
 *  net.minecraft.network.syncher.SynchedEntityData
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.sounds.SoundEvents
 *  net.minecraft.sounds.SoundSource
 *  net.minecraft.world.damagesource.DamageSource
 *  net.minecraft.world.effect.MobEffect
 *  net.minecraft.world.effect.MobEffectInstance
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.block.state.BlockState
 *  net.minecraft.world.phys.AABB
 *  net.minecraftforge.network.NetworkHooks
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
package com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.projectiles.rising_magma_spike;

import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.misc.IZaevorathDiscardable;
import com.groid.cinematics.added.lab.entity.visual.TOScreenShakeEntity;
import com.groid.cinematics.added.lab.entity.visual.attack_indicator.AttackIndicatorRadiusEntity;
import com.groid.cinematics.added.lab.LabEffects;
import com.groid.cinematics.added.lab.LabEntities;
import com.groid.cinematics.added.lab.LabParticles;
import com.groid.cinematics.added.lab.util.TravelopticsDamageTypes;
import com.github.L_Ender.cataclysm.client.particle.Options.NotSpinTrailParticleOptions;
import com.groid.cinematics.added.lab.iron.MobEffectRegistry;
import com.groid.cinematics.added.lab.iron.ParticleHelper;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.network.NetworkHooks;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

public class RisingMagmaSpikeEntity
extends Entity
implements GeoEntity,
IZaevorathDiscardable {
    private static final EntityDataAccessor<Boolean> ACTIVATE = SynchedEntityData.defineId(RisingMagmaSpikeEntity.class, (EntityDataSerializer)EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Float> DAMAGE = SynchedEntityData.defineId(RisingMagmaSpikeEntity.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> HP_DAMAGE = SynchedEntityData.defineId(RisingMagmaSpikeEntity.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> WARMUP_TICKS = SynchedEntityData.defineId(RisingMagmaSpikeEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> ELEMENT = SynchedEntityData.defineId(RisingMagmaSpikeEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final int DAMAGE_TICK = 5;
    private static final int DISCARD_TICK = 50;
    private static final int REND_INTERVAL = 5;
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private int warmupDelayTicks;
    private LivingEntity caster;
    private UUID casterUuid;
    private boolean hasDamaged = false;
    private boolean hasSpawnedIndicator = false;
    private int riseTickCount = 0;
    private int rendTickTimer = 0;
    private int clientRiseTickCount = 0;
    private int clientRendTickTimer = 0;
    private static final RawAnimation IDLE_ANIM = RawAnimation.begin().thenLoop("idle");
    private static final RawAnimation RISE_ANIM = RawAnimation.begin().thenPlay("rise");

    public RisingMagmaSpikeEntity(EntityType<? extends RisingMagmaSpikeEntity> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
        this.noPhysics = true;
        this.noCulling = true;
    }

    public RisingMagmaSpikeEntity(Level level, double x, double y, double z, float yRot, int warmupDelay, float damage, float hpDamage, int element, @Nullable LivingEntity casterIn) {
        this((EntityType<? extends RisingMagmaSpikeEntity>)((EntityType)LabEntities.RISING_MAGMA_SPIKE.get()), level);
        this.warmupDelayTicks = warmupDelay;
        this.setCaster(casterIn);
        this.setDamage(damage);
        this.setHpDamage(hpDamage);
        this.setWarmupTicks(warmupDelay);
        this.setElement(element);
        this.setYRot(yRot);
        this.setPos(x, y, z);
    }

    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }

    protected void defineSynchedData() {
        this.entityData.define(ACTIVATE, false);
        this.entityData.define(DAMAGE, Float.valueOf(0.0f));
        this.entityData.define(HP_DAMAGE, Float.valueOf(0.0f));
        this.entityData.define(WARMUP_TICKS, 0);
        this.entityData.define(ELEMENT, 1);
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

    public int getWarmupTicks() {
        return (Integer)this.entityData.get(WARMUP_TICKS);
    }

    public void setWarmupTicks(int ticks) {
        this.entityData.set(WARMUP_TICKS, ticks);
    }

    public boolean isActivated() {
        return (Boolean)this.entityData.get(ACTIVATE);
    }

    public void setActivated(boolean activated) {
        this.entityData.set(ACTIVATE, activated);
    }

    public int getElement() {
        return (Integer)this.entityData.get(ELEMENT);
    }

    public void setElement(int element) {
        this.entityData.set(ELEMENT, element);
    }

    public void setCaster(@Nullable LivingEntity caster) {
        this.caster = caster;
        this.casterUuid = caster == null ? null : caster.getUUID();
    }

    @Nullable
    public LivingEntity getCaster() {
        ServerLevel serverLevel;
        Entity entity;
        Level level;
        if (this.caster == null && this.casterUuid != null && (level = this.level()) instanceof ServerLevel && (entity = (serverLevel = (ServerLevel)level).getEntity(this.casterUuid)) instanceof LivingEntity) {
            LivingEntity living;
            this.caster = living = (LivingEntity)entity;
        }
        return this.caster;
    }

    public void tick() {
        super.tick();
        if (!this.level().isClientSide) {
            this.serverTick();
        } else {
            this.clientTick();
        }
    }

    private void serverTick() {
        int currentWarmup;
        if (this.tickCount == 1 && !this.hasSpawnedIndicator) {
            AttackIndicatorRadiusEntity indicator = new AttackIndicatorRadiusEntity((EntityType<? extends AttackIndicatorRadiusEntity>)((EntityType)LabEntities.ATTACK_INDICATOR_RADIUS.get()), this.level());
            indicator.setPos(this.getX(), this.getY(), this.getZ());
            indicator.setRadius(this.getBbWidth() * 0.5f);
            indicator.setDuration(this.warmupDelayTicks);
            indicator.setColor(this.getIndicatorColor());
            indicator.setFading(true, true);
            this.level().addFreshEntity(indicator);
            this.hasSpawnedIndicator = true;
        }
        if ((currentWarmup = this.getWarmupTicks()) > 0) {
            this.setWarmupTicks(currentWarmup - 1);
        } else if (!this.isActivated()) {
            this.setActivated(true);
        }
        if (this.isActivated()) {
            ++this.riseTickCount;
            if (this.riseTickCount == 5 && !this.hasDamaged) {
                this.dealDamageOnce();
                this.hasDamaged = true;
                this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.FIRECHARGE_USE, SoundSource.NEUTRAL, 1.5f, 0.8f + this.random.nextFloat() * 0.3f);
                this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.GENERIC_EXPLODE, SoundSource.NEUTRAL, 1.0f, 0.8f + this.random.nextFloat() * 0.3f);
                TOScreenShakeEntity.createScreenShake(this.level(), this.position(), this.getBbWidth() + 2.5f, 0.01f, 8, 0, 3, true);
            }
            ++this.rendTickTimer;
            if (this.rendTickTimer >= 5 && (this.rendTickTimer - 5) % 5 == 0) {
                double cx = this.getX();
                double cy = this.getY();
                double cz = this.getZ();
                float halfWidth = this.getBbWidth() * 0.5f;
                float height = this.getBbHeight();
                AABB searchBox = new AABB(cx - (double)halfWidth, cy, cz - (double)halfWidth, cx + (double)halfWidth, cy + (double)height, cz + (double)halfWidth);
                for (LivingEntity entity : this.level().getEntitiesOfClass(LivingEntity.class, searchBox)) {
                    double dz;
                    double dx = entity.getX() - cx;
                    if (!(dx * dx + (dz = entity.getZ() - cz) * dz <= (double)(halfWidth * halfWidth)) || entity == this.getCaster() || !entity.isAlive()) continue;
                    this.applyElementStack(entity);
                }
            }
            if (this.riseTickCount >= 50) {
                this.discard();
            }
        }
    }

    private void clientTick() {
        if (!this.isActivated()) {
            return;
        }
        if (this.clientRiseTickCount < 5) {
            this.spawnRisingBlockParticles();
        }
        if (this.clientRiseTickCount == 5) {
            this.spawnEruptionBurst();
        }
        ++this.clientRendTickTimer;
        if (this.clientRendTickTimer >= 5 && (this.clientRendTickTimer - 5) % 5 == 0) {
            this.spawnRendTickParticles();
        }
        ++this.clientRiseTickCount;
    }

    private void dealDamageOnce() {
        double cx = this.getX();
        double cy = this.getY();
        double cz = this.getZ();
        float halfWidth = this.getBbWidth() * 0.5f;
        float height = this.getBbHeight();
        AABB searchBox = new AABB(cx - (double)halfWidth, cy, cz - (double)halfWidth, cx + (double)halfWidth, cy + (double)height, cz + (double)halfWidth);
        for (LivingEntity entity : this.level().getEntitiesOfClass(LivingEntity.class, searchBox)) {
            double dz;
            double dx = entity.getX() - cx;
            if (!(dx * dx + (dz = entity.getZ() - cz) * dz <= (double)(halfWidth * halfWidth))) continue;
            this.damageLiving(entity);
            entity.setDeltaMovement(entity.getDeltaMovement().x * 0.3, 1.4 + this.random.nextDouble() * 0.6, entity.getDeltaMovement().z * 0.3);
            entity.hurtMarked = true;
        }
    }

    private void damageLiving(LivingEntity target) {
        LivingEntity owner = this.getCaster();
        if (!target.isAlive() || target.isInvulnerable() || target == owner) {
            return;
        }
        float totalDamage = this.getDamage();
        if (this.getHpDamage() > 0.0f) {
            totalDamage += target.getMaxHealth() * this.getHpDamage();
        }
        if (owner == null) {
            target.hurt(this.damageSources().magic(), totalDamage);
        } else if (!owner.isAlliedTo(target) && !target.isAlliedTo(owner)) {
            target.hurt(TravelopticsDamageTypes.causeZaevorathMagicDamage(this, owner), totalDamage);
        }
    }

    private void applyElementStack(LivingEntity target) {
        if (this.getElement() == 0) {
            int amp;
            MobEffectInstance existing = target.getEffect((MobEffect)LabEffects.LESSER_IRRADIATED.get());
            int n = amp = existing != null ? Math.min(existing.getAmplifier() + 1, 2) : 0;
            if (existing != null) {
                target.removeEffectNoUpdate((MobEffect)LabEffects.LESSER_IRRADIATED.get());
            }
            target.addEffect(new MobEffectInstance((MobEffect)LabEffects.LESSER_IRRADIATED.get(), 600, amp, false, false, true));
        } else {
            MobEffectInstance existing = target.getEffect((MobEffect)MobEffectRegistry.REND.get());
            int amp = existing != null ? existing.getAmplifier() + 1 : 0;
            target.addEffect(new MobEffectInstance((MobEffect)MobEffectRegistry.REND.get(), 400, amp, false, false, true));
        }
    }

    private void spawnRisingBlockParticles() {
        double x = this.getX();
        double y = this.getY();
        double z = this.getZ();
        float r = this.getBbWidth() * 0.65f;
        BlockPos centerPos = this.blockPosition().below();
        BlockState groundBlock = this.level().getBlockState(centerPos);
        if (groundBlock.isAir()) {
            groundBlock = this.level().getBlockState(centerPos.below());
        }
        if (groundBlock.isAir()) {
            return;
        }
        int count = 8 + this.random.nextInt(6);
        for (int i = 0; i < count; ++i) {
            double angle = this.random.nextDouble() * 2.0 * Math.PI;
            double dist = this.random.nextDouble() * (double)r;
            double ox = Math.cos(angle) * dist;
            double oz = Math.sin(angle) * dist;
            double mx = Math.cos(angle) * (0.15 + this.random.nextDouble() * 0.25);
            double my = 0.3 + this.random.nextDouble() * 0.7;
            double mz = Math.sin(angle) * (0.15 + this.random.nextDouble() * 0.25);
            this.level().addParticle((ParticleOptions)new BlockParticleOption(ParticleTypes.BLOCK, groundBlock), x + ox, y + 0.1, z + oz, mx, my, mz);
        }
    }

    private void spawnEruptionBurst() {
        double my;
        double x = this.getX();
        double y = this.getY();
        double z = this.getZ();
        float r = this.getBbWidth() * 0.5f;
        if (this.getElement() == 0) {
            int smokeCount = 40 + (int)(r * 10.0f);
            for (int i = 0; i < smokeCount; ++i) {
                double angle = this.random.nextDouble() * 2.0 * Math.PI;
                double dist = this.random.nextDouble() * (double)r;
                double ox = Math.cos(angle) * dist;
                double oz = Math.sin(angle) * dist;
                double mx = ox * 0.14;
                double my2 = 0.4 + this.random.nextDouble() * 0.9;
                double mz = oz * 0.14;
                this.level().addParticle((ParticleOptions)LabParticles.ACIDIC_SMOKE_PARTICLE.get(), x + ox, y + this.random.nextDouble() * (double)r * 0.35, z + oz, mx, my2, mz);
            }
            int bubbleCount = 32 + (int)(r * 8.0f);
            for (int i = 0; i < bubbleCount; ++i) {
                double angle = this.random.nextDouble() * 2.0 * Math.PI;
                double dist = this.random.nextDouble() * (double)r * 0.9;
                double ox = Math.cos(angle) * dist;
                double oz = Math.sin(angle) * dist;
                double mx = ox * 0.2;
                double my3 = 0.6 + this.random.nextDouble() * 1.1;
                double mz = oz * 0.2;
                this.level().addParticle((ParticleOptions)LabParticles.ACID_BUBBLE_ENERGY_PARTICLE.get(), x + ox, y + 0.1, z + oz, mx, my3, mz);
            }
            int spitCount = 5 + this.random.nextInt(3);
            for (int i = 0; i < spitCount; ++i) {
                double angle = this.random.nextDouble() * 2.0 * Math.PI;
                double spawnDistance = (double)r * (0.4 + this.random.nextDouble() * 0.4);
                double spawnX = x + Math.cos(angle) * spawnDistance;
                double spawnY = y + 0.1;
                double spawnZ = z + Math.sin(angle) * spawnDistance;
                float velocity = 0.8f + this.random.nextFloat() * 0.5f;
                double extraX = spawnX + (double)velocity * Math.cos(angle);
                double extraY = spawnY + (double)0.45f + (double)(this.random.nextFloat() * 0.45f);
                double extraZ = spawnZ + (double)velocity * Math.sin(angle);
                this.level().addParticle((ParticleOptions)new NotSpinTrailParticleOptions(140.0f, 255.0f, 8.0f, 0.035f, 0.5f, 0.65f, 0.0, 40 + this.random.nextInt(20)), spawnX, spawnY, spawnZ, extraX, extraY, extraZ);
            }
            return;
        }
        int smokeCount = 40 + (int)(r * 10.0f);
        for (int i = 0; i < smokeCount; ++i) {
            double angle = this.random.nextDouble() * 2.0 * Math.PI;
            double dist = this.random.nextDouble() * (double)r;
            double ox = Math.cos(angle) * dist;
            double oz = Math.sin(angle) * dist;
            double mx = ox * 0.14;
            my = 0.4 + this.random.nextDouble() * 0.9;
            double mz = oz * 0.14;
            this.level().addParticle(ParticleHelper.FIERY_SMOKE, x + ox, y + this.random.nextDouble() * (double)r * 0.35, z + oz, mx, my, mz);
        }
        int emberCount = 32 + (int)(r * 8.0f);
        for (int i = 0; i < emberCount; ++i) {
            double angle = this.random.nextDouble() * 2.0 * Math.PI;
            double dist = this.random.nextDouble() * (double)r * 0.9;
            double ox = Math.cos(angle) * dist;
            double oz = Math.sin(angle) * dist;
            double mx = ox * 0.2;
            double my4 = 0.6 + this.random.nextDouble() * 1.1;
            double mz = oz * 0.2;
            this.level().addParticle(ParticleHelper.EMBERS, x + ox, y + 0.1, z + oz, mx, my4, mz);
        }
        int lavaCount = 15 + this.random.nextInt(10);
        for (int i = 0; i < lavaCount; ++i) {
            double angle = this.random.nextDouble() * 2.0 * Math.PI;
            double dist = this.random.nextDouble() * (double)r;
            double ox = Math.cos(angle) * dist;
            double oz = Math.sin(angle) * dist;
            my = 0.6 + this.random.nextDouble() * 1.4;
            this.level().addParticle((ParticleOptions)ParticleTypes.LAVA, x + ox, y + 0.05, z + oz, 0.0, my, 0.0);
        }
    }

    private void spawnRendTickParticles() {
        double x = this.getX();
        double y = this.getY();
        double z = this.getZ();
        float r = this.getBbWidth() * 0.5f;
        if (this.getElement() == 0) {
            int smokeCount = 10 + (int)(r * 3.0f);
            for (int i = 0; i < smokeCount; ++i) {
                double angle = this.random.nextDouble() * 2.0 * Math.PI;
                double dist = this.random.nextDouble() * (double)r;
                double ox = Math.cos(angle) * dist;
                double oz = Math.sin(angle) * dist;
                double mx = ox * 0.08;
                double my = 0.2 + this.random.nextDouble() * 0.4;
                double mz = oz * 0.08;
                this.level().addParticle((ParticleOptions)LabParticles.ACIDIC_SMOKE_PARTICLE.get(), x + ox, y + this.random.nextDouble() * 0.3, z + oz, mx, my, mz);
            }
            int bubbleCount = 7 + this.random.nextInt(4);
            for (int i = 0; i < bubbleCount; ++i) {
                double angle = this.random.nextDouble() * 2.0 * Math.PI;
                double dist = this.random.nextDouble() * (double)r * 0.6;
                double ox = Math.cos(angle) * dist;
                double oz = Math.sin(angle) * dist;
                double mx = ox * 0.1;
                double my = 0.3 + this.random.nextDouble() * 0.5;
                double mz = oz * 0.1;
                this.level().addParticle((ParticleOptions)LabParticles.ACID_BUBBLE_ENERGY_PARTICLE.get(), x + ox, y + 0.05, z + oz, mx, my, mz);
            }
            int spitCount = 2 + this.random.nextInt(2);
            for (int i = 0; i < spitCount; ++i) {
                double angle = this.random.nextDouble() * 2.0 * Math.PI;
                double spawnDistance = (double)r * (0.25 + this.random.nextDouble() * 0.3);
                double spawnX = x + Math.cos(angle) * spawnDistance;
                double spawnY = y + 0.08;
                double spawnZ = z + Math.sin(angle) * spawnDistance;
                float velocity = 0.45f + this.random.nextFloat() * 0.25f;
                double extraX = spawnX + (double)velocity * Math.cos(angle);
                double extraY = spawnY + 0.25 + (double)(this.random.nextFloat() * 0.25f);
                double extraZ = spawnZ + (double)velocity * Math.sin(angle);
                this.level().addParticle((ParticleOptions)new NotSpinTrailParticleOptions(140.0f, 255.0f, 8.0f, 0.03f, 0.4f, 0.5f, 0.0, 28 + this.random.nextInt(12)), spawnX, spawnY, spawnZ, extraX, extraY, extraZ);
            }
            return;
        }
        int smokeCount = 10 + (int)(r * 3.0f);
        for (int i = 0; i < smokeCount; ++i) {
            double angle = this.random.nextDouble() * 2.0 * Math.PI;
            double dist = this.random.nextDouble() * (double)r;
            double ox = Math.cos(angle) * dist;
            double oz = Math.sin(angle) * dist;
            double mx = ox * 0.08;
            double my = 0.2 + this.random.nextDouble() * 0.4;
            double mz = oz * 0.08;
            this.level().addParticle(ParticleHelper.FIERY_SMOKE, x + ox, y + this.random.nextDouble() * 0.3, z + oz, mx, my, mz);
        }
        int emberCount = 7 + this.random.nextInt(4);
        for (int i = 0; i < emberCount; ++i) {
            double angle = this.random.nextDouble() * 2.0 * Math.PI;
            double dist = this.random.nextDouble() * (double)r * 0.6;
            double ox = Math.cos(angle) * dist;
            double oz = Math.sin(angle) * dist;
            double mx = ox * 0.1;
            double my = 0.3 + this.random.nextDouble() * 0.5;
            double mz = oz * 0.1;
            this.level().addParticle(ParticleHelper.EMBERS, x + ox, y + 0.05, z + oz, mx, my, mz);
        }
        int lavaCount = 3 + this.random.nextInt(3);
        for (int i = 0; i < lavaCount; ++i) {
            double angle = this.random.nextDouble() * 2.0 * Math.PI;
            double dist = this.random.nextDouble() * (double)r * 0.5;
            double ox = Math.cos(angle) * dist;
            double oz = Math.sin(angle) * dist;
            this.level().addParticle((ParticleOptions)ParticleTypes.LAVA, x + ox, y + 0.05, z + oz, 0.0, 0.3 + this.random.nextDouble() * 0.5, 0.0);
        }
    }

    private int getIndicatorColor() {
        return switch (this.getElement()) {
            case 0 -> 7591680;
            case 2 -> 7787510;
            default -> 16746269;
        };
    }

    public boolean isInvulnerableTo(DamageSource source) {
        return true;
    }

    public boolean isPushable() {
        return false;
    }

    public boolean canBeCollidedWith() {
        return false;
    }

    public boolean fireImmune() {
        return true;
    }

    public boolean ignoreExplosion() {
        return true;
    }

    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("Warmup", this.warmupDelayTicks);
        tag.putFloat("Damage", this.getDamage());
        tag.putFloat("HpDamage", this.getHpDamage());
        tag.putBoolean("Activated", this.isActivated());
        tag.putInt("RiseTickCount", this.riseTickCount);
        tag.putInt("RendTickTimer", this.rendTickTimer);
        tag.putBoolean("HasDamaged", this.hasDamaged);
        tag.putBoolean("HasSpawnedIndicator", this.hasSpawnedIndicator);
        tag.putInt("Element", this.getElement());
        if (this.casterUuid != null) {
            tag.putUUID("Owner", this.casterUuid);
        }
    }

    protected void readAdditionalSaveData(CompoundTag tag) {
        this.warmupDelayTicks = tag.getInt("Warmup");
        this.setDamage(tag.getFloat("Damage"));
        this.setHpDamage(tag.getFloat("HpDamage"));
        this.setWarmupTicks(this.warmupDelayTicks);
        if (tag.contains("Activated")) {
            this.setActivated(tag.getBoolean("Activated"));
        }
        if (tag.contains("RiseTickCount")) {
            this.riseTickCount = tag.getInt("RiseTickCount");
        }
        if (tag.contains("RendTickTimer")) {
            this.rendTickTimer = tag.getInt("RendTickTimer");
        }
        if (tag.contains("HasDamaged")) {
            this.hasDamaged = tag.getBoolean("HasDamaged");
        }
        if (tag.contains("HasSpawnedIndicator")) {
            this.hasSpawnedIndicator = tag.getBoolean("HasSpawnedIndicator");
        }
        if (tag.contains("Element")) {
            this.setElement(tag.getInt("Element"));
        }
        if (tag.hasUUID("Owner")) {
            this.casterUuid = tag.getUUID("Owner");
        }
    }

    private PlayState animationPredicate(AnimationState<RisingMagmaSpikeEntity> state) {
        state.getController().setAnimation(this.isActivated() ? RISE_ANIM : IDLE_ANIM);
        return PlayState.CONTINUE;
    }

    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController[]{new AnimationController(this, "magma_spike_controller", 0, this::animationPredicate)});
    }

    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }
}

