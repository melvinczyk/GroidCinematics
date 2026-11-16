/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.github.L_Ender.cataclysm.client.particle.Options.CustomPoofParticleOptions
 *  com.github.L_Ender.cataclysm.client.particle.Options.NotSpinTrailParticleOptions
 *  com.groid.cinematics.added.lab.iron.AoeEntity
 *  com.groid.cinematics.added.lab.iron.TargetedAreaEntity
 *  com.groid.cinematics.added.lab.iron.MobEffectRegistry
 *  com.groid.cinematics.added.lab.iron.ParticleHelper
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.particles.ParticleOptions
 *  net.minecraft.core.particles.ParticleTypes
 *  net.minecraft.core.particles.SimpleParticleType
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.network.syncher.EntityDataAccessor
 *  net.minecraft.network.syncher.EntityDataSerializer
 *  net.minecraft.network.syncher.EntityDataSerializers
 *  net.minecraft.network.syncher.SynchedEntityData
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.sounds.SoundEvent
 *  net.minecraft.world.damagesource.DamageSource
 *  net.minecraft.world.effect.MobEffect
 *  net.minecraft.world.effect.MobEffectInstance
 *  net.minecraft.world.effect.MobEffects
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.projectile.Projectile
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.block.state.BlockState
 *  net.minecraft.world.phys.Vec3
 */
package com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.projectiles.catalytic_field;

import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.misc.IZaevorathDiscardable;
import com.groid.cinematics.added.lab.entity.visual.TOScreenShakeEntity;
import com.groid.cinematics.added.lab.entity.visual.flying_block_visual.TOFlyingBlockVisualEntity;
import com.groid.cinematics.added.lab.LabEffects;
import com.groid.cinematics.added.lab.LabEntities;
import com.groid.cinematics.added.lab.LabMessages;
import com.groid.cinematics.added.lab.LabParticles;
import com.groid.cinematics.added.lab.LabSounds;
import com.groid.cinematics.added.lab.util.TravelopticsDamageTypes;
import com.groid.cinematics.added.lab.util.TravelopticsParticleHelper;
import com.github.L_Ender.cataclysm.client.particle.Options.CustomPoofParticleOptions;
import com.github.L_Ender.cataclysm.client.particle.Options.NotSpinTrailParticleOptions;
import com.groid.cinematics.added.lab.iron.AoeEntity;
import com.groid.cinematics.added.lab.iron.TargetedAreaEntity;
import com.groid.cinematics.added.lab.iron.MobEffectRegistry;
import com.groid.cinematics.added.lab.iron.ParticleHelper;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class CatalyticFieldEntity
extends AoeEntity
implements IZaevorathDiscardable {
    private static final EntityDataAccessor<Integer> ELEMENT = SynchedEntityData.defineId(CatalyticFieldEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> HPDAMAGE = SynchedEntityData.defineId(CatalyticFieldEntity.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    private static final int WINDUP_DURATION = 20;
    private boolean visualSpawned = false;
    private boolean windupEffectSpawned = false;
    private boolean hasDealtDamage = false;

    public CatalyticFieldEntity(EntityType<? extends Projectile> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
    }

    public CatalyticFieldEntity(Level level) {
        this((EntityType<? extends Projectile>)((EntityType)LabEntities.CATALYTIC_FIELD_AOE.get()), level);
        this.setCircular();
    }

    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(ELEMENT, 0);
        this.entityData.define(HPDAMAGE, Float.valueOf(0.0f));
    }

    protected void addAdditionalSaveData(CompoundTag pCompound) {
        super.addAdditionalSaveData(pCompound);
        pCompound.putInt("Element", this.getElement());
        pCompound.putBoolean("VisualSpawned", this.visualSpawned);
        pCompound.putBoolean("HasDealtDamage", this.hasDealtDamage);
        pCompound.putBoolean("WindupEffectSpawned", this.windupEffectSpawned);
    }

    protected void readAdditionalSaveData(CompoundTag pCompound) {
        super.readAdditionalSaveData(pCompound);
        if (pCompound.contains("Element")) {
            this.setElement(pCompound.getInt("Element"));
        }
        if (pCompound.contains("VisualSpawned")) {
            this.visualSpawned = pCompound.getBoolean("VisualSpawned");
        }
        if (pCompound.contains("HasDealtDamage")) {
            this.hasDealtDamage = pCompound.getBoolean("HasDealtDamage");
        }
        if (pCompound.contains("WindupEffectSpawned")) {
            this.windupEffectSpawned = pCompound.getBoolean("WindupEffectSpawned");
        }
    }

    public void tick() {
        super.tick();
        if (!this.level().isClientSide && this.tickCount == 1 && !this.visualSpawned) {
            this.spawnVisualTargetArea();
            this.visualSpawned = true;
        }
        if (!this.level().isClientSide && this.tickCount == 1 && !this.windupEffectSpawned) {
            this.spawnWindupEffect();
            this.windupEffectSpawned = true;
        }
        if (this.level().isClientSide && this.tickCount < 20) {
            this.spawnWindupParticles();
        }
        if (this.tickCount == 20 && !this.hasDealtDamage && !this.level().isClientSide) {
            this.dealDamageToEntitiesInRadius();
            this.spawnFlyingBlocks();
            this.hasDealtDamage = true;
            this.spawnBlastParticles();
            LabMessages.sendExplosionBurstToRange(this.level(), this.position(), 32.0, this.getRadius() * 1.35f, 10, this.getElementHexColor(), true, this.getRadius() * 2.0f, this.getElementHexColor());
            this.discard();
        }
    }

    private void dealDamageToEntitiesInRadius() {
        var targets = this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(0.0, 2.0, 0.0));
        float radiusSqr = this.getRadius() * this.getRadius();
        DamageSource damageSource = TravelopticsDamageTypes.causeZaevorathMagicDamage(this, this.getOwner());
        for (LivingEntity target : targets) {
            if (!this.canHitEntity(target) || !(target.distanceToSqr(this) < (double)radiusSqr)) continue;
            target.hurt(damageSource, this.getDamage() + target.getMaxHealth() * this.getHpDamage());
            this.applyElementEffects(target);
        }
        SoundEvent blastSound = switch (this.getElement()) {
            case 0 -> (SoundEvent)LabSounds.ZAEVORATH_CATALYTIC_BLAST_NATURE.get();
            case 1 -> (SoundEvent)LabSounds.ZAEVORATH_CATALYTIC_BLAST_FIRE.get();
            case 2 -> (SoundEvent)LabSounds.ZAEVORATH_CATALYTIC_BLAST_AQUA.get();
            default -> (SoundEvent)LabSounds.ZAEVORATH_CATALYTIC_BLAST_FIRE.get();
        };
        this.playSound(blastSound, 3.0f, 1.2f);
        TOScreenShakeEntity.createScreenShake(this.level(), this.position(), this.getRadius() * 2.0f, 0.045f, 8, 0, 4, false);
    }

    private void applyElementEffects(LivingEntity target) {
        switch (this.getElement()) {
            case 0: {
                target.addEffect(new MobEffectInstance((MobEffect)LabEffects.LESSER_IRRADIATED.get(), 1200, 2, false, true, true));
                break;
            }
            case 1: {
                target.setSecondsOnFire(6);
                target.addEffect(new MobEffectInstance((MobEffect)MobEffectRegistry.REND.get(), 600, 9, false, true, true));
                break;
            }
            case 2: {
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 120, 1, false, true, true));
                target.addEffect(new MobEffectInstance((MobEffect)LabEffects.MANA_WITHER.get(), 600, 4, false, true, true));
            }
        }
    }

    private void spawnFlyingBlocks() {
        ArrayList<BlockState> nearbyBlocks = new ArrayList<BlockState>();
        BlockPos centerPos = this.blockPosition().below();
        int searchRadius = (int)Math.ceil(this.getRadius());
        for (int x = -searchRadius; x <= searchRadius; ++x) {
            for (int z = -searchRadius; z <= searchRadius; ++z) {
                for (int y = -1; y <= 1; ++y) {
                    BlockPos checkPos = centerPos.offset(x, y, z);
                    BlockState blockState = this.level().getBlockState(checkPos);
                    if (blockState.isAir() || blockState.liquid()) continue;
                    nearbyBlocks.add(blockState);
                }
            }
        }
        if (nearbyBlocks.isEmpty()) {
            return;
        }
        int baseBlockCount = (int)(this.getRadius() * 2.0f);
        int blockCount = baseBlockCount + this.random.nextInt(baseBlockCount / 2 + 1);
        Vec3 centerPos3 = this.position();
        for (int i = 0; i < blockCount; ++i) {
            BlockState randomBlock = (BlockState)nearbyBlocks.get(this.random.nextInt(nearbyBlocks.size()));
            TOFlyingBlockVisualEntity flyingBlock = new TOFlyingBlockVisualEntity((EntityType)LabEntities.FLYING_BLOCK.get(), this.level(), 30 + this.random.nextInt(20), randomBlock, true, 3, 0);
            double angle = this.random.nextDouble() * 2.0 * Math.PI;
            double roll = this.random.nextDouble();
            double distance = roll < 0.25 ? (double)this.getRadius() * (this.random.nextDouble() * 0.4) : (roll < 0.6 ? (double)this.getRadius() * (0.4 + this.random.nextDouble() * 0.3) : (double)this.getRadius() * (0.7 + this.random.nextDouble() * 0.3));
            double spawnX = centerPos3.x + Math.cos(angle) * distance;
            double spawnZ = centerPos3.z + Math.sin(angle) * distance;
            flyingBlock.setPos(spawnX, centerPos3.y + 0.1, spawnZ);
            double velocityMultiplier = 0.5 + distance / (double)this.getRadius() * 0.5;
            double vx = Math.cos(angle) * (0.3 + this.random.nextDouble() * 0.4) * velocityMultiplier;
            double vz = Math.sin(angle) * (0.3 + this.random.nextDouble() * 0.4) * velocityMultiplier;
            double vy = 0.4 + this.random.nextDouble() * 0.5;
            flyingBlock.setDeltaMovement(vx += (this.random.nextDouble() - 0.5) * 0.3, vy += (this.random.nextDouble() - 0.5) * 0.2, vz += (this.random.nextDouble() - 0.5) * 0.3);
            this.level().addFreshEntity(flyingBlock);
        }
    }

    private void spawnVisualTargetArea() {
        int elementColor = this.getElementHexColor();
        TargetedAreaEntity visualEntity = TargetedAreaEntity.createTargetAreaEntity((Level)this.level(), (Vec3)this.position(), (float)this.getRadius(), (int)elementColor);
        visualEntity.setDuration(40);
        visualEntity.setOwner(this);
        visualEntity.setShouldFade(true);
        this.level().addFreshEntity(visualEntity);
    }

    private void spawnWindupEffect() {
        switch (this.getElement()) {
            case 0: {
                LabMessages.sendChromaticAberrationToRange(this, this.position(), this.getRadius() * 1.2f, 0.8f, 10, 20, 10, false);
                break;
            }
            case 1: {
                LabMessages.sendHeatHazeToRange(this, this.position(), this.getRadius() * 1.2f, 0.8f, 10, 20, 10, false);
                break;
            }
            case 2: {
                LabMessages.sendWaterDistortionToRange(this, this.position(), this.getRadius() * 1.2f, 0.8f, 10, 20, 10, false);
            }
        }
    }

    private int getElementHexColor() {
        float[] rgb = this.getElementRGB();
        int r = (int)(rgb[0] * 255.0f);
        int g = (int)(rgb[1] * 255.0f);
        int b = (int)(rgb[2] * 255.0f);
        return r << 16 | g << 8 | b;
    }

    float[] getElementRGB() {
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

    public int getElement() {
        return (Integer)this.entityData.get(ELEMENT);
    }

    public void setElement(int element) {
        this.entityData.set(ELEMENT, element);
    }

    public float getHpDamage() {
        return ((Float)this.entityData.get(HPDAMAGE)).floatValue();
    }

    public void setHpDamage(float damage) {
        this.entityData.set(HPDAMAGE, Float.valueOf(damage));
    }

    private void spawnWindupParticles() {
        if (!this.level().isClientSide) {
            return;
        }
        float radius = this.getRadius();
        float[] rgb = this.getElementRGB();
        int natureBubbleCount = Math.max(1, Math.round(radius * 0.4f));
        int natureFoamCount = Math.max(1, Math.round(radius * 0.3f));
        int fireEmberCount = Math.max(1, Math.round(radius * 0.4f));
        int aquaBubbleCount = Math.max(1, Math.round(radius * 0.4f));
        int aquaFoamCount = Math.max(1, Math.round(radius * 0.3f));
        switch (this.getElement()) {
            case 0: {
                double particleZ;
                double particleY;
                double particleX;
                double distance;
                double angle;
                int i;
                for (i = 0; i < natureBubbleCount; ++i) {
                    angle = this.random.nextDouble() * 2.0 * Math.PI;
                    distance = this.random.nextDouble() * (double)radius;
                    particleX = this.getX() + Math.cos(angle) * distance;
                    particleY = this.getY() + 0.1 + this.random.nextDouble() * 0.2;
                    particleZ = this.getZ() + Math.sin(angle) * distance;
                    double motionY = 0.1 + this.random.nextDouble() * 0.15;
                    this.level().addParticle((ParticleOptions)LabParticles.ACID_BUBBLE_ENERGY_PARTICLE.get(), particleX, particleY, particleZ, 0.0, motionY, 0.0);
                }
                for (i = 0; i < natureFoamCount; ++i) {
                    angle = this.random.nextDouble() * 2.0 * Math.PI;
                    distance = this.random.nextDouble() * (double)radius;
                    particleX = this.getX() + Math.cos(angle) * distance;
                    particleY = this.getY() + 0.1;
                    particleZ = this.getZ() + Math.sin(angle) * distance;
                    int rand = this.random.nextInt(20) - 10;
                    int r = Math.max(0, Math.min(255, (int)(rgb[0] * 255.0f) + rand));
                    int g = Math.max(0, Math.min(255, (int)(rgb[1] * 255.0f) + rand));
                    int b = Math.max(0, Math.min(255, (int)(rgb[2] * 255.0f) + rand));
                    this.level().addParticle((ParticleOptions)new CustomPoofParticleOptions(r, g, b, 0.08f), particleX, particleY, particleZ, 0.0, -0.01, 0.0);
                }
                break;
            }
            case 1: {
                for (int i = 0; i < fireEmberCount; ++i) {
                    double angle = this.random.nextDouble() * 2.0 * Math.PI;
                    double distance = this.random.nextDouble() * (double)radius;
                    double particleX = this.getX() + Math.cos(angle) * distance;
                    double particleY = this.getY() + 0.05;
                    double particleZ = this.getZ() + Math.sin(angle) * distance;
                    double motionY = 0.08 + this.random.nextDouble() * 0.12;
                    this.level().addParticle(ParticleHelper.EMBERS, particleX, particleY, particleZ, 0.0, motionY, 0.0);
                }
                break;
            }
            case 2: {
                double particleZ;
                double particleY;
                double particleX;
                double distance;
                double angle;
                int i;
                for (i = 0; i < aquaBubbleCount; ++i) {
                    angle = this.random.nextDouble() * 2.0 * Math.PI;
                    distance = this.random.nextDouble() * (double)radius;
                    particleX = this.getX() + Math.cos(angle) * distance;
                    particleY = this.getY() + 0.1 + this.random.nextDouble() * 0.2;
                    particleZ = this.getZ() + Math.sin(angle) * distance;
                    double motionY = 0.1 + this.random.nextDouble() * 0.15;
                    this.level().addParticle((ParticleOptions)LabParticles.WATER_BUBBLE_ENERGY_PARTICLE.get(), particleX, particleY, particleZ, 0.0, motionY, 0.0);
                }
                for (i = 0; i < aquaFoamCount; ++i) {
                    angle = this.random.nextDouble() * 2.0 * Math.PI;
                    distance = this.random.nextDouble() * (double)radius;
                    particleX = this.getX() + Math.cos(angle) * distance;
                    particleY = this.getY() + 0.1;
                    particleZ = this.getZ() + Math.sin(angle) * distance;
                    int rand = this.random.nextInt(20) - 10;
                    int r = Math.max(0, Math.min(255, (int)(rgb[0] * 255.0f) + rand));
                    int g = Math.max(0, Math.min(255, (int)(rgb[1] * 255.0f) + rand));
                    int b = Math.max(0, Math.min(255, (int)(rgb[2] * 255.0f) + rand));
                    this.level().addParticle((ParticleOptions)new CustomPoofParticleOptions(r, g, b, 0.08f), particleX, particleY, particleZ, 0.0, -0.01, 0.0);
                }
                break;
            }
        }
    }

    private void spawnBlastParticles() {
        Level level = this.level();
        if (!(level instanceof ServerLevel)) {
            return;
        }
        ServerLevel serverLevel = (ServerLevel)level;
        float radius = this.getRadius();
        float[] rgb = this.getElementRGB();
        int natureSplashCount = 8 + (int)(radius * 1.5f);
        int bubbleCount = Math.round(radius * 3.0f);
        int foamCount = Math.round(radius * 2.5f);
        int poisonCount = Math.round(radius * 2.2f);
        int lavaCount = Math.round(radius * 2.5f);
        int smokeCount = Math.round(radius * 4.0f);
        int burstCount = Math.round(radius * 1.5f);
        int aquaSplashCount = 8 + (int)(radius * 1.5f);
        int fogCount = Math.round(radius * 2.2f);
        switch (this.getElement()) {
            case 0: {
                double motionZ;
                double motionY;
                double particleZ;
                double particleY;
                double particleX;
                double distance;
                double angle;
                int i;
                for (i = 0; i < natureSplashCount; ++i) {
                    angle = this.random.nextDouble() * 2.0 * Math.PI;
                    double spawnDistance = (double)radius * (0.5 + this.random.nextDouble() * 0.5);
                    double spawnX = this.getX() + Math.cos(angle) * spawnDistance;
                    double spawnY = this.getY() + 0.1;
                    double spawnZ = this.getZ() + Math.sin(angle) * spawnDistance;
                    float velocity = 1.2f + this.random.nextFloat() * 1.0f;
                    double extraX = spawnX + (double)velocity * Math.cos(angle);
                    double extraY = spawnY + (double)0.8f + (double)(this.random.nextFloat() * 1.2f);
                    double extraZ = spawnZ + (double)velocity * Math.sin(angle);
                    serverLevel.sendParticles((ParticleOptions)new NotSpinTrailParticleOptions(rgb[0], rgb[1], rgb[2], 0.04f, 0.6f, 0.75f, 0.0, 50 + this.random.nextInt(30)), spawnX, spawnY, spawnZ, 0, extraX, extraY, extraZ, 1.0);
                }
                for (i = 0; i < bubbleCount; ++i) {
                    angle = this.random.nextDouble() * 2.0 * Math.PI;
                    distance = this.random.nextDouble() * (double)radius * 0.8;
                    particleX = this.getX() + Math.cos(angle) * distance;
                    particleY = this.getY() + 0.1;
                    particleZ = this.getZ() + Math.sin(angle) * distance;
                    double motionX = (this.random.nextDouble() - 0.5) * 0.15;
                    motionY = 0.3 + this.random.nextDouble() * 0.4;
                    motionZ = (this.random.nextDouble() - 0.5) * 0.15;
                    serverLevel.sendParticles((ParticleOptions)((SimpleParticleType)LabParticles.ACID_BUBBLE_ENERGY_PARTICLE.get()), particleX, particleY, particleZ, 0, motionX, motionY, motionZ, 1.0);
                }
                for (i = 0; i < burstCount; ++i) {
                    angle = this.random.nextDouble() * 2.0 * Math.PI;
                    distance = this.random.nextDouble() * (double)radius * 0.6;
                    particleX = this.getX() + Math.cos(angle) * distance;
                    particleY = this.getY() + 0.2;
                    particleZ = this.getZ() + Math.sin(angle) * distance;
                    double motionX = (this.random.nextDouble() - 0.5) * 0.3;
                    motionY = 0.25 + this.random.nextDouble() * 0.2;
                    motionZ = (this.random.nextDouble() - 0.5) * 0.3;
                    serverLevel.sendParticles((ParticleOptions)((SimpleParticleType)LabParticles.ACIDIC_SMOKE_PARTICLE.get()), particleX, particleY, particleZ, 0, motionX, motionY, motionZ, 1.0);
                }
                for (i = 0; i < poisonCount; ++i) {
                    angle = this.random.nextDouble() * 2.0 * Math.PI;
                    distance = this.random.nextDouble() * (double)radius * 0.85;
                    particleX = this.getX() + Math.cos(angle) * distance;
                    particleY = this.getY() + 0.15 + this.random.nextDouble() * 0.5;
                    particleZ = this.getZ() + Math.sin(angle) * distance;
                    double motionX = (this.random.nextDouble() - 0.5) * 0.08;
                    motionY = 0.06 + this.random.nextDouble() * 0.04;
                    motionZ = (this.random.nextDouble() - 0.5) * 0.08;
                    serverLevel.sendParticles(ParticleHelper.POISON_CLOUD, particleX, particleY, particleZ, 0, motionX, motionY, motionZ, 1.0);
                }
                break;
            }
            case 1: {
                double motionZ;
                double motionY;
                double motionX;
                double particleZ;
                double particleY;
                double particleX;
                double distance;
                double angle;
                int i;
                for (i = 0; i < lavaCount; ++i) {
                    angle = this.random.nextDouble() * 2.0 * Math.PI;
                    distance = this.random.nextDouble() * (double)radius * 0.8;
                    particleX = this.getX() + Math.cos(angle) * distance;
                    particleY = this.getY() + 0.1;
                    particleZ = this.getZ() + Math.sin(angle) * distance;
                    serverLevel.sendParticles((ParticleOptions)ParticleTypes.LAVA, particleX, particleY, particleZ, 1, 0.0, 0.0, 0.0, 0.0);
                }
                for (i = 0; i < smokeCount; ++i) {
                    angle = this.random.nextDouble() * 2.0 * Math.PI;
                    distance = this.random.nextDouble() * (double)radius * 0.9;
                    particleX = this.getX() + Math.cos(angle) * distance;
                    particleY = this.getY() + 0.3 + this.random.nextDouble() * 0.8;
                    particleZ = this.getZ() + Math.sin(angle) * distance;
                    motionX = (this.random.nextDouble() - 0.5) * 0.2;
                    motionY = 0.15 + this.random.nextDouble() * 0.15;
                    motionZ = (this.random.nextDouble() - 0.5) * 0.2;
                    serverLevel.sendParticles(ParticleHelper.FIERY_SMOKE, particleX, particleY, particleZ, 0, motionX, motionY, motionZ, 1.0);
                }
                for (i = 0; i < burstCount; ++i) {
                    angle = this.random.nextDouble() * 2.0 * Math.PI;
                    distance = this.random.nextDouble() * (double)radius * 0.6;
                    particleX = this.getX() + Math.cos(angle) * distance;
                    particleY = this.getY() + 0.2;
                    particleZ = this.getZ() + Math.sin(angle) * distance;
                    motionX = (this.random.nextDouble() - 0.5) * 0.3;
                    motionY = 0.25 + this.random.nextDouble() * 0.2;
                    motionZ = (this.random.nextDouble() - 0.5) * 0.3;
                    serverLevel.sendParticles(ParticleHelper.FIERY_SMOKE, particleX, particleY, particleZ, 0, motionX, motionY, motionZ, 1.0);
                }
                break;
            }
            case 2: {
                double motionZ;
                double particleZ;
                double particleY;
                double particleX;
                double distance;
                double angle;
                int i;
                for (i = 0; i < aquaSplashCount; ++i) {
                    angle = this.random.nextDouble() * 2.0 * Math.PI;
                    double spawnDistance = (double)radius * (0.5 + this.random.nextDouble() * 0.5);
                    double spawnX = this.getX() + Math.cos(angle) * spawnDistance;
                    double spawnY = this.getY() + 0.1;
                    double spawnZ = this.getZ() + Math.sin(angle) * spawnDistance;
                    float velocity = 1.2f + this.random.nextFloat() * 1.0f;
                    double extraX = spawnX + (double)velocity * Math.cos(angle);
                    double extraY = spawnY + (double)0.8f + (double)(this.random.nextFloat() * 1.2f);
                    double extraZ = spawnZ + (double)velocity * Math.sin(angle);
                    serverLevel.sendParticles((ParticleOptions)new NotSpinTrailParticleOptions(rgb[0], rgb[1], rgb[2], 0.04f, 0.6f, 0.75f, 0.0, 50 + this.random.nextInt(30)), spawnX, spawnY, spawnZ, 0, extraX, extraY, extraZ, 1.0);
                }
                for (i = 0; i < bubbleCount; ++i) {
                    angle = this.random.nextDouble() * 2.0 * Math.PI;
                    distance = this.random.nextDouble() * (double)radius * 0.8;
                    particleX = this.getX() + Math.cos(angle) * distance;
                    particleY = this.getY() + 0.1;
                    particleZ = this.getZ() + Math.sin(angle) * distance;
                    double motionX = (this.random.nextDouble() - 0.5) * 0.15;
                    double motionY = 0.3 + this.random.nextDouble() * 0.4;
                    motionZ = (this.random.nextDouble() - 0.5) * 0.15;
                    serverLevel.sendParticles((ParticleOptions)((SimpleParticleType)LabParticles.WATER_BUBBLE_ENERGY_PARTICLE.get()), particleX, particleY, particleZ, 0, motionX, motionY, motionZ, 1.0);
                }
                for (i = 0; i < foamCount; ++i) {
                    angle = this.random.nextDouble() * 2.0 * Math.PI;
                    distance = this.random.nextDouble() * (double)radius * 0.7;
                    particleX = this.getX() + Math.cos(angle) * distance;
                    particleY = this.getY() + 0.2;
                    particleZ = this.getZ() + Math.sin(angle) * distance;
                    int rand = this.random.nextInt(30) - 15;
                    int r = Math.max(0, Math.min(255, (int)(rgb[0] * 255.0f) + rand));
                    int g = Math.max(0, Math.min(255, (int)(rgb[1] * 255.0f) + rand));
                    int b = Math.max(0, Math.min(255, (int)(rgb[2] * 255.0f) + rand));
                    double motionX = (this.random.nextDouble() - 0.5) * 0.3;
                    double motionY = 0.2 + this.random.nextDouble() * 0.3;
                    double motionZ2 = (this.random.nextDouble() - 0.5) * 0.3;
                    serverLevel.sendParticles((ParticleOptions)new CustomPoofParticleOptions(r, g, b, 0.15f), particleX, particleY, particleZ, 0, motionX, motionY, motionZ2, 1.0);
                }
                for (i = 0; i < fogCount; ++i) {
                    angle = this.random.nextDouble() * 2.0 * Math.PI;
                    distance = this.random.nextDouble() * (double)radius * 0.85;
                    particleX = this.getX() + Math.cos(angle) * distance;
                    particleY = this.getY() + 0.15 + this.random.nextDouble() * 0.5;
                    particleZ = this.getZ() + Math.sin(angle) * distance;
                    double motionX = (this.random.nextDouble() - 0.5) * 0.08;
                    double motionY = 0.06 + this.random.nextDouble() * 0.04;
                    motionZ = (this.random.nextDouble() - 0.5) * 0.08;
                    serverLevel.sendParticles(TravelopticsParticleHelper.WATER_FOG, particleX, particleY, particleZ, 0, motionX, motionY, motionZ, 1.0);
                }
                break;
            }
        }
    }

    public void applyEffect(LivingEntity target) {
    }

    public float getParticleCount() {
        return 0.0f;
    }

    public Optional<ParticleOptions> getParticle() {
        return Optional.empty();
    }
}

