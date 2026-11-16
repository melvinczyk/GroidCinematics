/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.github.L_Ender.cataclysm.client.particle.Options.CustomPoofParticleOptions
 *  com.github.L_Ender.cataclysm.client.particle.Options.NotSpinTrailParticleOptions
 *  com.groid.cinematics.added.lab.iron.MagicData
 *  com.groid.cinematics.added.lab.iron.Utils
 *  com.groid.cinematics.added.lab.iron.DamageSources
 *  com.groid.cinematics.added.lab.iron.AntiMagicSusceptible
 *  com.groid.cinematics.added.lab.iron.MobEffectRegistry
 *  com.groid.cinematics.added.lab.iron.SoundRegistry
 *  com.groid.cinematics.added.lab.iron.ParticleHelper
 *  javax.annotation.Nonnull
 *  net.minecraft.core.particles.ParticleOptions
 *  net.minecraft.core.particles.ParticleTypes
 *  net.minecraft.core.particles.SimpleParticleType
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.network.protocol.Packet
 *  net.minecraft.network.protocol.game.ClientGamePacketListener
 *  net.minecraft.network.syncher.EntityDataAccessor
 *  net.minecraft.network.syncher.EntityDataSerializer
 *  net.minecraft.network.syncher.EntityDataSerializers
 *  net.minecraft.network.syncher.SynchedEntityData
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.sounds.SoundEvent
 *  net.minecraft.sounds.SoundSource
 *  net.minecraft.world.damagesource.DamageSource
 *  net.minecraft.world.effect.MobEffect
 *  net.minecraft.world.effect.MobEffectInstance
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.phys.AABB
 *  net.minecraftforge.network.NetworkHooks
 *  org.jetbrains.annotations.Nullable
 */
package com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.projectiles.catalytic_strike;

import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.misc.IZaevorathDiscardable;
import com.groid.cinematics.added.lab.entity.visual.attack_indicator.AttackIndicatorRadiusEntity;
import com.groid.cinematics.added.lab.LabEffects;
import com.groid.cinematics.added.lab.LabParticles;
import com.groid.cinematics.added.lab.util.TravelopticsDamageTypes;
import com.github.L_Ender.cataclysm.client.particle.Options.CustomPoofParticleOptions;
import com.github.L_Ender.cataclysm.client.particle.Options.NotSpinTrailParticleOptions;
import com.groid.cinematics.added.lab.iron.MagicData;
import com.groid.cinematics.added.lab.iron.Utils;
import com.groid.cinematics.added.lab.iron.DamageSources;
import com.groid.cinematics.added.lab.iron.AntiMagicSusceptible;
import com.groid.cinematics.added.lab.iron.MobEffectRegistry;
import com.groid.cinematics.added.lab.iron.SoundRegistry;
import com.groid.cinematics.added.lab.iron.ParticleHelper;
import java.util.List;
import java.util.UUID;
import javax.annotation.Nonnull;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.network.NetworkHooks;
import org.jetbrains.annotations.Nullable;

public class CatalyticStrikeEntity
extends Entity
implements AntiMagicSusceptible,
IZaevorathDiscardable {
    private static final EntityDataAccessor<Integer> ELEMENT = SynchedEntityData.defineId(CatalyticStrikeEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> BASE_AMPLIFIER = SynchedEntityData.defineId(CatalyticStrikeEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> DAMAGE = SynchedEntityData.defineId(CatalyticStrikeEntity.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> WIDTH = SynchedEntityData.defineId(CatalyticStrikeEntity.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> HEIGHT = SynchedEntityData.defineId(CatalyticStrikeEntity.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> HP_DAMAGE = SynchedEntityData.defineId(CatalyticStrikeEntity.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    public static final int WARMUP_TIME = 15;
    @Nullable
    private UUID ownerUUID;
    @Nullable
    private LivingEntity cachedOwner;
    private boolean indicatorSpawned = false;
    private boolean hasDealtDamage = false;

    public CatalyticStrikeEntity(EntityType<?> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
        this.noPhysics = true;
        this.blocksBuilding = false;
        this.noCulling = true;
    }

    protected void defineSynchedData() {
        this.entityData.define(ELEMENT, 0);
        this.entityData.define(BASE_AMPLIFIER, 0);
        this.entityData.define(DAMAGE, Float.valueOf(10.0f));
        this.entityData.define(WIDTH, Float.valueOf(2.5f));
        this.entityData.define(HEIGHT, Float.valueOf(250.0f));
        this.entityData.define(HP_DAMAGE, Float.valueOf(0.0f));
    }

    protected void addAdditionalSaveData(CompoundTag compound) {
        compound.putInt("Element", this.getElement());
        compound.putInt("BaseAmplifier", this.getBaseAmplifier());
        compound.putFloat("Damage", this.getDamage());
        compound.putFloat("Width", this.getWidth());
        compound.putFloat("Height", this.getHeight());
        compound.putFloat("HpDamage", this.getHpDamage());
        compound.putInt("Age", this.tickCount);
        compound.putBoolean("HasDealtDamage", this.hasDealtDamage);
        if (this.ownerUUID != null) {
            compound.putUUID("Owner", this.ownerUUID);
        }
    }

    protected void readAdditionalSaveData(CompoundTag compound) {
        if (compound.contains("Element")) {
            this.setElement(compound.getInt("Element"));
        }
        if (compound.contains("BaseAmplifier")) {
            this.setBaseAmplifier(compound.getInt("BaseAmplifier"));
        }
        if (compound.contains("Damage")) {
            this.setDamage(compound.getFloat("Damage"));
        }
        if (compound.contains("Width")) {
            this.setWidth(compound.getFloat("Width"));
        }
        if (compound.contains("Height")) {
            this.setHeight(compound.getFloat("Height"));
        }
        if (compound.contains("HpDamage")) {
            this.setHpDamage(compound.getFloat("HpDamage"));
        }
        if (compound.contains("Age")) {
            this.tickCount = compound.getInt("Age");
        }
        if (compound.contains("HasDealtDamage")) {
            this.hasDealtDamage = compound.getBoolean("HasDealtDamage");
        }
        if (compound.hasUUID("Owner")) {
            this.ownerUUID = compound.getUUID("Owner");
        }
    }

    public void tick() {
        super.tick();
        this.setOldPosAndRot();
        if (this.tickCount == 1 && !this.level().isClientSide && !this.indicatorSpawned) {
            AttackIndicatorRadiusEntity indicatorRadius = AttackIndicatorRadiusEntity.createIndicator(this.level(), this.getX(), this.getY(), this.getZ(), this, this.getWidth(), 15, this.getElementHexColor());
            indicatorRadius.setFading(true, true);
            this.indicatorSpawned = true;
        }
        if (this.tickCount == 15 && !this.hasDealtDamage && !this.level().isClientSide) {
            this.checkHits();
            this.spawnImpactEffects();
            this.hasDealtDamage = true;
        }
        if (this.tickCount > 18) {
            this.discard();
        }
    }

    private void checkHits() {
        if (this.level().isClientSide) {
            return;
        }
        float width = this.getWidth();
        float height = this.getHeight();
        AABB hitBox = new AABB(this.getX() - (double)width, this.getY(), this.getZ() - (double)width, this.getX() + (double)width, this.getY() + (double)height, this.getZ() + (double)width);
        var targets = this.level().getEntitiesOfClass(LivingEntity.class, hitBox);
        for (LivingEntity target : targets) {
            if (!this.canHitEntity(target)) continue;
            double horizontalDistSqr = Math.pow(target.getX() - this.getX(), 2.0) + Math.pow(target.getZ() - this.getZ(), 2.0);
            double radiusSqr = width * width;
            double verticalDist = target.getY() - this.getY();
            if (!(horizontalDistSqr <= radiusSqr) || !(verticalDist >= 0.0) || !(verticalDist <= (double)height)) continue;
            this.applyEffect(target);
        }
    }

    protected boolean canHitEntity(LivingEntity target) {
        LivingEntity owner = this.getOwner();
        if (owner == null) {
            return true;
        }
        return target != owner && !owner.isAlliedTo(target);
    }

    protected void applyEffect(LivingEntity target) {
        LivingEntity owner = this.getOwner();
        DamageSource damageSource = owner != null ? TravelopticsDamageTypes.causeZaevorathMagicDamage(this, owner) : this.damageSources().magic();
        DamageSources.applyDamage(target, (float)this.computeDamageFor(target), (DamageSource)damageSource);
        this.applyElementEffects(target);
    }

    private void applyElementEffects(LivingEntity target) {
        int baseAmp = this.getBaseAmplifier();
        switch (this.getElement()) {
            case 0: {
                MobEffectInstance irradiatedInstance = target.getEffect((MobEffect)LabEffects.LESSER_IRRADIATED.get());
                int irradiatedAmp = baseAmp;
                if (irradiatedInstance != null) {
                    irradiatedAmp = irradiatedInstance.getAmplifier() + 1 + baseAmp;
                    target.removeEffectNoUpdate((MobEffect)LabEffects.LESSER_IRRADIATED.get());
                }
                target.addEffect(new MobEffectInstance((MobEffect)LabEffects.LESSER_IRRADIATED.get(), 600, irradiatedAmp, false, true, true));
                break;
            }
            case 1: {
                target.setSecondsOnFire(3);
                MobEffectInstance rendInstance = target.getEffect((MobEffect)MobEffectRegistry.REND.get());
                int rendAmp = baseAmp;
                if (rendInstance != null) {
                    rendAmp = rendInstance.getAmplifier() + 1 + baseAmp;
                    target.removeEffectNoUpdate((MobEffect)MobEffectRegistry.REND.get());
                }
                target.addEffect(new MobEffectInstance((MobEffect)MobEffectRegistry.REND.get(), 300, rendAmp, false, true, true));
                break;
            }
            case 2: {
                MobEffectInstance manaWitherInstance = target.getEffect((MobEffect)LabEffects.MANA_WITHER.get());
                int manaWitherAmp = baseAmp;
                if (manaWitherInstance != null) {
                    manaWitherAmp = manaWitherInstance.getAmplifier() + 1 + baseAmp;
                    target.removeEffectNoUpdate((MobEffect)LabEffects.MANA_WITHER.get());
                }
                target.addEffect(new MobEffectInstance((MobEffect)LabEffects.MANA_WITHER.get(), 300, manaWitherAmp, false, true, true));
            }
        }
    }

    private void spawnImpactEffects() {
        Level level = this.level();
        if (!(level instanceof ServerLevel)) {
            return;
        }
        ServerLevel serverLevel = (ServerLevel)level;
        float width = this.getWidth();
        float[] rgb = this.getElementRGB();
        int splashCount = (int)(6.0f + width);
        int bubbleCount = Math.round(width * 7.0f);
        int foamCount = Math.round(width * 4.5f);
        int emberCount = Math.round(width * 6.0f);
        int lavaCount = Math.round(width * 4.5f);
        int smokeCount = Math.round(width * 6.0f);
        int burstCount = Math.round(width * 2.5f);
        switch (this.getElement()) {
            case 0: {
                double particleZ;
                double particleY;
                double particleX;
                double distance;
                double angle;
                int i;
                for (i = 0; i < splashCount; ++i) {
                    angle = this.random.nextDouble() * 2.0 * Math.PI;
                    double spawnDistance = (double)width * (0.6 + this.random.nextDouble() * 0.3);
                    double spawnX = this.getX() + Math.cos(angle) * spawnDistance;
                    double spawnY = this.getY() + 0.1;
                    double spawnZ = this.getZ() + Math.sin(angle) * spawnDistance;
                    float velocity = 0.8f + this.random.nextFloat() * 0.6f;
                    double extraX = spawnX + (double)velocity * Math.cos(angle);
                    double extraY = spawnY + (double)0.6f + (double)(this.random.nextFloat() * 0.8f);
                    double extraZ = spawnZ + (double)velocity * Math.sin(angle);
                    serverLevel.sendParticles((ParticleOptions)new NotSpinTrailParticleOptions(rgb[0], rgb[1], rgb[2], 0.04f, 0.6f, 0.75f, 0.0, 50 + this.random.nextInt(30)), spawnX, spawnY, spawnZ, 0, extraX, extraY, extraZ, 1.0);
                }
                for (i = 0; i < bubbleCount; ++i) {
                    angle = this.random.nextDouble() * 2.0 * Math.PI;
                    distance = this.random.nextDouble() * (double)width * 0.8;
                    particleX = this.getX() + Math.cos(angle) * distance;
                    particleY = this.getY() + 0.1;
                    particleZ = this.getZ() + Math.sin(angle) * distance;
                    double motionX = (this.random.nextDouble() - 0.5) * 0.18;
                    double motionY = 0.35 + this.random.nextDouble() * 0.5;
                    double motionZ = (this.random.nextDouble() - 0.5) * 0.18;
                    serverLevel.sendParticles((ParticleOptions)((SimpleParticleType)LabParticles.ACID_BUBBLE_ENERGY_PARTICLE.get()), particleX, particleY, particleZ, 0, motionX, motionY, motionZ, 1.0);
                }
                for (i = 0; i < foamCount; ++i) {
                    angle = this.random.nextDouble() * 2.0 * Math.PI;
                    distance = this.random.nextDouble() * (double)width * 0.75;
                    particleX = this.getX() + Math.cos(angle) * distance;
                    particleY = this.getY() + 0.2;
                    particleZ = this.getZ() + Math.sin(angle) * distance;
                    int rand = this.random.nextInt(30) - 15;
                    int r = Math.max(0, Math.min(255, (int)(rgb[0] * 255.0f) + rand));
                    int g = Math.max(0, Math.min(255, (int)(rgb[1] * 255.0f) + rand));
                    int b = Math.max(0, Math.min(255, (int)(rgb[2] * 255.0f) + rand));
                    double motionX = (this.random.nextDouble() - 0.5) * 0.35;
                    double motionY = 0.25 + this.random.nextDouble() * 0.35;
                    double motionZ = (this.random.nextDouble() - 0.5) * 0.35;
                    serverLevel.sendParticles((ParticleOptions)new CustomPoofParticleOptions(r, g, b, 0.15f), particleX, particleY, particleZ, 0, motionX, motionY, motionZ, 1.0);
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
                for (i = 0; i < emberCount; ++i) {
                    angle = this.random.nextDouble() * 2.0 * Math.PI;
                    distance = this.random.nextDouble() * (double)width * 0.85;
                    particleX = this.getX() + Math.cos(angle) * distance;
                    particleY = this.getY() + 0.1;
                    particleZ = this.getZ() + Math.sin(angle) * distance;
                    motionX = (this.random.nextDouble() - 0.5) * 0.25;
                    motionY = 0.4 + this.random.nextDouble() * 0.6;
                    motionZ = (this.random.nextDouble() - 0.5) * 0.25;
                    serverLevel.sendParticles(ParticleHelper.EMBERS, particleX, particleY, particleZ, 0, motionX, motionY, motionZ, 1.0);
                }
                for (i = 0; i < lavaCount; ++i) {
                    angle = this.random.nextDouble() * 2.0 * Math.PI;
                    distance = this.random.nextDouble() * (double)width * 0.85;
                    particleX = this.getX() + Math.cos(angle) * distance;
                    particleY = this.getY() + 0.1;
                    particleZ = this.getZ() + Math.sin(angle) * distance;
                    motionX = (this.random.nextDouble() - 0.5) * 0.3;
                    motionY = 0.3 + this.random.nextDouble() * 0.5;
                    motionZ = (this.random.nextDouble() - 0.5) * 0.3;
                    serverLevel.sendParticles((ParticleOptions)ParticleTypes.LAVA, particleX, particleY, particleZ, 0, motionX, motionY, motionZ, 1.0);
                }
                for (i = 0; i < smokeCount; ++i) {
                    angle = this.random.nextDouble() * 2.0 * Math.PI;
                    distance = this.random.nextDouble() * (double)width * 0.95;
                    particleX = this.getX() + Math.cos(angle) * distance;
                    particleY = this.getY() + 0.3 + this.random.nextDouble() * 1.0;
                    particleZ = this.getZ() + Math.sin(angle) * distance;
                    motionX = (this.random.nextDouble() - 0.5) * 0.3;
                    motionY = 0.2 + this.random.nextDouble() * 0.25;
                    motionZ = (this.random.nextDouble() - 0.5) * 0.3;
                    serverLevel.sendParticles(ParticleHelper.FIERY_SMOKE, particleX, particleY, particleZ, 0, motionX, motionY, motionZ, 1.0);
                }
                for (i = 0; i < burstCount; ++i) {
                    angle = this.random.nextDouble() * 2.0 * Math.PI;
                    distance = this.random.nextDouble() * (double)width * 0.7;
                    particleX = this.getX() + Math.cos(angle) * distance;
                    particleY = this.getY() + 0.2;
                    particleZ = this.getZ() + Math.sin(angle) * distance;
                    motionX = (this.random.nextDouble() - 0.5) * 0.45;
                    motionY = 0.35 + this.random.nextDouble() * 0.3;
                    motionZ = (this.random.nextDouble() - 0.5) * 0.45;
                    serverLevel.sendParticles(ParticleHelper.FIERY_SMOKE, particleX, particleY, particleZ, 0, motionX, motionY, motionZ, 1.0);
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
                for (i = 0; i < splashCount; ++i) {
                    angle = this.random.nextDouble() * 2.0 * Math.PI;
                    double spawnDistance = (double)width * (0.6 + this.random.nextDouble() * 0.3);
                    double spawnX = this.getX() + Math.cos(angle) * spawnDistance;
                    double spawnY = this.getY() + 0.1;
                    double spawnZ = this.getZ() + Math.sin(angle) * spawnDistance;
                    float velocity = 0.8f + this.random.nextFloat() * 0.6f;
                    double extraX = spawnX + (double)velocity * Math.cos(angle);
                    double extraY = spawnY + (double)0.6f + (double)(this.random.nextFloat() * 0.8f);
                    double extraZ = spawnZ + (double)velocity * Math.sin(angle);
                    serverLevel.sendParticles((ParticleOptions)new NotSpinTrailParticleOptions(rgb[0], rgb[1], rgb[2], 0.04f, 0.6f, 0.75f, 0.0, 50 + this.random.nextInt(30)), spawnX, spawnY, spawnZ, 0, extraX, extraY, extraZ, 1.0);
                }
                for (i = 0; i < bubbleCount; ++i) {
                    angle = this.random.nextDouble() * 2.0 * Math.PI;
                    distance = this.random.nextDouble() * (double)width * 0.8;
                    particleX = this.getX() + Math.cos(angle) * distance;
                    particleY = this.getY() + 0.1;
                    particleZ = this.getZ() + Math.sin(angle) * distance;
                    double motionX = (this.random.nextDouble() - 0.5) * 0.18;
                    double motionY = 0.35 + this.random.nextDouble() * 0.5;
                    double motionZ = (this.random.nextDouble() - 0.5) * 0.18;
                    serverLevel.sendParticles((ParticleOptions)((SimpleParticleType)LabParticles.WATER_BUBBLE_ENERGY_PARTICLE.get()), particleX, particleY, particleZ, 0, motionX, motionY, motionZ, 1.0);
                }
                for (i = 0; i < foamCount; ++i) {
                    angle = this.random.nextDouble() * 2.0 * Math.PI;
                    distance = this.random.nextDouble() * (double)width * 0.75;
                    particleX = this.getX() + Math.cos(angle) * distance;
                    particleY = this.getY() + 0.2;
                    particleZ = this.getZ() + Math.sin(angle) * distance;
                    int rand = this.random.nextInt(30) - 15;
                    int r = Math.max(0, Math.min(255, (int)(rgb[0] * 255.0f) + rand));
                    int g = Math.max(0, Math.min(255, (int)(rgb[1] * 255.0f) + rand));
                    int b = Math.max(0, Math.min(255, (int)(rgb[2] * 255.0f) + rand));
                    double motionX = (this.random.nextDouble() - 0.5) * 0.35;
                    double motionY = 0.25 + this.random.nextDouble() * 0.35;
                    double motionZ = (this.random.nextDouble() - 0.5) * 0.35;
                    serverLevel.sendParticles((ParticleOptions)new CustomPoofParticleOptions(r, g, b, 0.15f), particleX, particleY, particleZ, 0, motionX, motionY, motionZ, 1.0);
                }
                break;
            }
        }
        this.level().playSound(null, this.blockPosition(), (SoundEvent)SoundRegistry.SUNBEAM_IMPACT.get(), SoundSource.NEUTRAL, 1.0f, (float)Utils.random.nextIntBetweenInclusive(9, 11) * 0.1f);
    }

    public void setOwner(@Nullable LivingEntity owner) {
        if (owner != null) {
            this.ownerUUID = owner.getUUID();
            this.cachedOwner = owner;
        }
    }

    @Nullable
    public LivingEntity getOwner() {
        ServerLevel serverLevel;
        Entity entity;
        Level level;
        if (this.cachedOwner != null && this.cachedOwner.isAlive()) {
            return this.cachedOwner;
        }
        if (this.ownerUUID != null && (level = this.level()) instanceof ServerLevel && (entity = (serverLevel = (ServerLevel)level).getEntity(this.ownerUUID)) instanceof LivingEntity) {
            LivingEntity livingEntity;
            this.cachedOwner = livingEntity = (LivingEntity)entity;
            return this.cachedOwner;
        }
        return null;
    }

    public int getElement() {
        return (Integer)this.entityData.get(ELEMENT);
    }

    public void setElement(int element) {
        this.entityData.set(ELEMENT, element);
    }

    public int getBaseAmplifier() {
        return (Integer)this.entityData.get(BASE_AMPLIFIER);
    }

    public void setBaseAmplifier(int amplifier) {
        this.entityData.set(BASE_AMPLIFIER, amplifier);
    }

    public float getDamage() {
        return ((Float)this.entityData.get(DAMAGE)).floatValue();
    }

    public void setDamage(float damage) {
        this.entityData.set(DAMAGE, Float.valueOf(damage));
    }

    public float getWidth() {
        return ((Float)this.entityData.get(WIDTH)).floatValue();
    }

    public void setWidth(float width) {
        this.entityData.set(WIDTH, Float.valueOf(width));
    }

    public float getHeight() {
        return ((Float)this.entityData.get(HEIGHT)).floatValue();
    }

    public void setHeight(float height) {
        this.entityData.set(HEIGHT, Float.valueOf(height));
    }

    public float getHpDamage() {
        return ((Float)this.entityData.get(HP_DAMAGE)).floatValue();
    }

    public void setHpDamage(float hpDamage) {
        this.entityData.set(HP_DAMAGE, Float.valueOf(Math.max(0.0f, hpDamage)));
    }

    private float computeDamageFor(LivingEntity target) {
        return this.getDamage() + target.getMaxHealth() * this.getHpDamage();
    }

    private int getElementHexColor() {
        float[] rgb = this.getElementRGB();
        int r = (int)(rgb[0] * 255.0f);
        int g = (int)(rgb[1] * 255.0f);
        int b = (int)(rgb[2] * 255.0f);
        return r << 16 | g << 8 | b;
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

    public void onAntiMagic(MagicData magicData) {
        this.discard();
    }

    public boolean isPushable() {
        return false;
    }

    public boolean canBeCollidedWith() {
        return false;
    }

    public boolean isPickable() {
        return false;
    }

    public boolean isOnFire() {
        return false;
    }

    public boolean ignoreExplosion() {
        return true;
    }

    public void push(Entity pEntity) {
    }

    @Nonnull
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}

