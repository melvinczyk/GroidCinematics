/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.github.L_Ender.cataclysm.client.particle.Options.LightningParticleOptions
 *  com.github.L_Ender.cataclysm.client.particle.Options.NotSpinTrailParticleOptions
 *  com.github.L_Ender.cataclysm.client.tool.ControlledAnimation
 *  com.groid.cinematics.added.lab.iron.AbstractSpell
 *  com.groid.cinematics.added.lab.iron.MobEffectRegistry
 *  com.groid.cinematics.added.lab.iron.ParticleHelper
 *  net.minecraft.core.Direction
 *  net.minecraft.core.particles.ParticleOptions
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.network.protocol.Packet
 *  net.minecraft.network.protocol.game.ClientGamePacketListener
 *  net.minecraft.network.syncher.EntityDataAccessor
 *  net.minecraft.network.syncher.EntityDataSerializer
 *  net.minecraft.network.syncher.EntityDataSerializers
 *  net.minecraft.network.syncher.SynchedEntityData
 *  net.minecraft.sounds.SoundEvent
 *  net.minecraft.sounds.SoundSource
 *  net.minecraft.util.Mth
 *  net.minecraft.world.damagesource.DamageSource
 *  net.minecraft.world.effect.MobEffect
 *  net.minecraft.world.effect.MobEffectInstance
 *  net.minecraft.world.effect.MobEffects
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.player.Player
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
package com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.projectiles.catalytic_beam;

import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.ZaevorathBossEntity;
import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.misc.IZaevorathDiscardable;
import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.projectiles.catalytic_field.CatalyticFieldEntity;
import com.groid.cinematics.added.lab.LabEffects;
import com.groid.cinematics.added.lab.LabParticles;
import com.groid.cinematics.added.lab.LabSounds;
import com.groid.cinematics.added.lab.LabSpells;
import com.groid.cinematics.added.lab.particle.charging_trail.ChargingTrailParticleOptions;
import com.groid.cinematics.added.lab.util.TravelopticsDamageTypes;
import com.github.L_Ender.cataclysm.client.particle.Options.LightningParticleOptions;
import com.github.L_Ender.cataclysm.client.particle.Options.NotSpinTrailParticleOptions;
import com.github.L_Ender.cataclysm.client.tool.ControlledAnimation;
import com.groid.cinematics.added.lab.iron.AbstractSpell;
import com.groid.cinematics.added.lab.iron.MobEffectRegistry;
import com.groid.cinematics.added.lab.iron.ParticleHelper;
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
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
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

public class CatalyticBeamEntity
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
    public ControlledAnimation appear = new ControlledAnimation(3);
    public boolean on = true;
    private boolean fieldSpawned = false;
    public Direction blockSide = null;
    private static final EntityDataAccessor<Float> YAW = SynchedEntityData.defineId(CatalyticBeamEntity.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> PITCH = SynchedEntityData.defineId(CatalyticBeamEntity.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> DURATION = SynchedEntityData.defineId(CatalyticBeamEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> CASTER = SynchedEntityData.defineId(CatalyticBeamEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> BEAMDIRECTION = SynchedEntityData.defineId(CatalyticBeamEntity.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DAMAGE = SynchedEntityData.defineId(CatalyticBeamEntity.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> HPDAMAGE = SynchedEntityData.defineId(CatalyticBeamEntity.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> ELEMENT = SynchedEntityData.defineId(CatalyticBeamEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> HIT_COUNT = SynchedEntityData.defineId(CatalyticBeamEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    public float prevYaw;
    public float prevPitch;
    @OnlyIn(value=Dist.CLIENT)
    private Vec3[] attractorPos;

    public CatalyticBeamEntity(EntityType<? extends CatalyticBeamEntity> type, Level world) {
        super(type, world);
        this.noCulling = true;
        if (world.isClientSide) {
            this.attractorPos = new Vec3[]{new Vec3(0.0, 0.0, 0.0)};
        }
    }

    public CatalyticBeamEntity(EntityType<? extends CatalyticBeamEntity> type, Level world, LivingEntity caster, double x, double y, double z, float yaw, float pitch, int duration, float direction, float damage, float Hpdamage, int element) {
        this(type, world);
        this.caster = caster;
        this.setYaw(yaw);
        this.setPitch(pitch);
        this.setDuration(duration);
        this.setBeamDirection(direction);
        this.setDamage(damage);
        this.setHpDamage(Hpdamage);
        this.setElement(element);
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
        this.entityData.define(ELEMENT, 0);
        this.entityData.define(HIT_COUNT, 0);
    }

    protected void readAdditionalSaveData(CompoundTag compound) {
        this.setYaw(compound.getFloat("Yaw"));
        this.setPitch(compound.getFloat("Pitch"));
        this.setDuration(compound.getInt("Duration"));
        this.setBeamDirection(compound.getFloat("BeamDirection"));
        this.setDamage(compound.getFloat("damage"));
        this.setHpDamage(compound.getFloat("Hpdamage"));
        this.setElement(compound.getInt("element"));
        this.setHitCount(compound.getInt("HitCount"));
    }

    protected void addAdditionalSaveData(CompoundTag compound) {
        compound.putFloat("Yaw", this.getYaw());
        compound.putFloat("Pitch", this.getPitch());
        compound.putInt("Duration", this.getDuration());
        compound.putFloat("BeamDirection", this.getBeamDirection());
        compound.putFloat("damage", this.getDamage());
        compound.putFloat("Hpdamage", this.getHpDamage());
        compound.putInt("element", this.getElement());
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
        if (!this.level().isClientSide && (this.caster instanceof ZaevorathBossEntity || this.caster instanceof Player)) {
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
            if (this.tickCount == 21 && this.caster instanceof Player) {
                SoundEvent castSound = switch (this.getElement()) {
                    case 1 -> (SoundEvent)LabSounds.ZAEVORATH_CATALYTIC_BEAM_NOROAR_FIRE.get();
                    case 2 -> (SoundEvent)LabSounds.ZAEVORATH_CATALYTIC_BEAM_NOROAR_AQUA.get();
                    default -> (SoundEvent)LabSounds.ZAEVORATH_CATALYTIC_BEAM_NOROAR_NATURE.get();
                };
                this.level().playSound(null, this, castSound, SoundSource.PLAYERS, 1.0f, 1.0f);
            }
            List<LivingEntity> hit = this.raytraceEntities((Level)this.level(), (Vec3)new Vec3((double)this.getX(), (double)this.getY(), (double)this.getZ()), (Vec3)new Vec3((double)this.endPosX, (double)this.endPosY, (double)this.endPosZ)).entities;
            if (this.blockSide != null) {
                this.spawnExplosionParticles();
            }
            if (!this.level().isClientSide) {
                for (LivingEntity target : hit) {
                    if (this.caster == null || this.caster.isAlliedTo(target) || target == this.caster) continue;
                    float baseDamage = this.getDamage();
                    float hpDamage = target.getMaxHealth() * this.getHpDamage();
                    float totalDamage = baseDamage + hpDamage;
                    boolean flag = target.hurt(this.getBeamDamageSource(), totalDamage);
                    if (!flag) continue;
                    this.setHitCount(this.getHitCount() + 1);
                    switch (this.getElement()) {
                        case 0: {
                            MobEffectInstance irradiatedInstance = target.getEffect((MobEffect)LabEffects.LESSER_IRRADIATED.get());
                            int irradiatedAmp = 0;
                            if (irradiatedInstance != null) {
                                irradiatedAmp = Math.min(irradiatedInstance.getAmplifier() + 1, 4);
                                target.removeEffectNoUpdate((MobEffect)LabEffects.LESSER_IRRADIATED.get());
                            }
                            target.addEffect(new MobEffectInstance((MobEffect)LabEffects.LESSER_IRRADIATED.get(), 600, irradiatedAmp, false, true, true));
                            break;
                        }
                        case 1: {
                            target.setSecondsOnFire(3);
                            MobEffectInstance rendInstance = target.getEffect((MobEffect)MobEffectRegistry.REND.get());
                            int rendAmp = 0;
                            if (rendInstance != null) {
                                rendAmp = Math.min(rendInstance.getAmplifier() + 1, 9);
                                target.removeEffectNoUpdate((MobEffect)MobEffectRegistry.REND.get());
                            }
                            target.addEffect(new MobEffectInstance((MobEffect)MobEffectRegistry.REND.get(), 300, rendAmp, false, true, true));
                            break;
                        }
                        case 2: {
                            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 0, false, true, true));
                            if (this.caster instanceof Player) {
                                MobEffectInstance wetInstance = target.getEffect((MobEffect)LabEffects.WET.get());
                                int wetAmp = 0;
                                if (wetInstance != null) {
                                    wetAmp = Math.min(wetInstance.getAmplifier() + 1, 4);
                                    target.removeEffectNoUpdate((MobEffect)LabEffects.WET.get());
                                }
                                target.addEffect(new MobEffectInstance((MobEffect)LabEffects.WET.get(), 200, wetAmp, false, true, true));
                                break;
                            }
                            MobEffectInstance manaWitherInstance = target.getEffect((MobEffect)LabEffects.MANA_WITHER.get());
                            int manaWitherAmp = 0;
                            if (manaWitherInstance != null) {
                                manaWitherAmp = Math.min(manaWitherInstance.getAmplifier() + 1, 9);
                                target.removeEffectNoUpdate((MobEffect)LabEffects.MANA_WITHER.get());
                            }
                            target.addEffect(new MobEffectInstance((MobEffect)LabEffects.MANA_WITHER.get(), 300, manaWitherAmp, false, true, true));
                        }
                    }
                }
            }
        }
        if (this.tickCount - 20 > this.getDuration()) {
            if (!this.level().isClientSide && !this.fieldSpawned) {
                this.spawnCatalyticField();
                this.fieldSpawned = true;
            }
            this.on = false;
        }
    }

    private DamageSource getBeamDamageSource() {
        if (this.caster instanceof Player) {
            return switch (this.getElement()) {
                case 1 -> ((AbstractSpell)LabSpells.CATALYTIC_BLAST_FIRE.get()).getDamageSource(this, this.caster);
                case 2 -> ((AbstractSpell)LabSpells.CATALYTIC_BLAST_AQUA.get()).getDamageSource(this, this.caster);
                default -> ((AbstractSpell)LabSpells.CATALYTIC_BLAST_NATURE.get()).getDamageSource(this, this.caster);
            };
        }
        return TravelopticsDamageTypes.causeZaevorathMagicDamage(this, this.caster);
    }

    private void spawnCatalyticField() {
        if (this.level().isClientSide) {
            return;
        }
        Vec3 spawnPos = new Vec3(this.collidePosX, this.collidePosY, this.collidePosZ);
        CatalyticFieldEntity field = new CatalyticFieldEntity(this.level());
        field.setOwner(this.caster);
        field.setPos(spawnPos.x, spawnPos.y, spawnPos.z);
        boolean playerOwned = this.caster instanceof Player;
        float hitMultiplier = playerOwned ? 1.0f + (float)this.getHitCount() * 0.25f : 3.0f * (float)Math.max(1, this.getHitCount());
        field.setDamage(this.getDamage() * hitMultiplier);
        field.setHpDamage(this.getHpDamage() * hitMultiplier);
        field.setRadius(playerOwned ? 7.5f : 12.0f);
        field.setElement(this.getElement());
        this.level().addFreshEntity(field);
    }

    private void spawnChargingTrailParticles(int amount) {
        if (!this.level().isClientSide) {
            return;
        }
        float[] color = this.getElementColor();
        Vec3 beamStart = new Vec3(this.getX(), this.getY(), this.getZ());
        Vec3 beamEnd = new Vec3(this.collidePosX, this.collidePosY, this.collidePosZ);
        Vec3 beamDirection = beamEnd.subtract(beamStart).normalize();
        double beamLength = beamStart.distanceTo(beamEnd);
        Vec3 perpendicular1 = Math.abs(beamDirection.y) < 0.9 ? beamDirection.cross(new Vec3(0.0, 1.0, 0.0)).normalize() : beamDirection.cross(new Vec3(1.0, 0.0, 0.0)).normalize();
        Vec3 perpendicular2 = beamDirection.cross(perpendicular1).normalize();
        for (int i = 0; i < amount; ++i) {
            double cylinderRadius = 1.65;
            double angle = (double)(this.random.nextFloat() * 2.0f) * Math.PI;
            double radiusOffset = Math.sqrt(this.random.nextFloat()) * cylinderRadius;
            double offsetX = Math.cos(angle) * radiusOffset;
            double offsetZ = Math.sin(angle) * radiusOffset;
            Vec3 cylinderOffset = perpendicular1.scale(offsetX).add(perpendicular2.scale(offsetZ));
            double distanceAlongBeam = this.random.nextDouble() * beamLength * 0.3;
            Vec3 spawnPos = beamStart.add(beamDirection.scale(distanceAlongBeam)).add(cylinderOffset);
            double endCylinderRadius = 1.65;
            double endAngle = (double)(this.random.nextFloat() * 2.0f) * Math.PI;
            double endRadiusOffset = Math.sqrt(this.random.nextFloat()) * endCylinderRadius;
            double endOffsetX = Math.cos(endAngle) * endRadiusOffset;
            double endOffsetZ = Math.sin(endAngle) * endRadiusOffset;
            Vec3 endCylinderOffset = perpendicular1.scale(endOffsetX).add(perpendicular2.scale(endOffsetZ));
            Vec3 targetPos = beamEnd.add(endCylinderOffset);
            Vec3 offsetBack = beamDirection.scale(-0.5);
            targetPos = targetPos.add(offsetBack);
            this.level().addParticle((ParticleOptions)new ChargingTrailParticleOptions(color[0], color[1], color[2], 10, true, false), spawnPos.x, spawnPos.y, spawnPos.z, targetPos.x, targetPos.y, targetPos.z);
        }
    }

    private void spawnExplosionParticles() {
        float[] color = this.getElementColor();
        int[] rgbInt = new int[]{(int)(color[0] * 255.0f), (int)(color[1] * 255.0f), (int)(color[2] * 255.0f)};
        int splashCount = 1 + this.random.nextInt(1);
        switch (this.getElement()) {
            case 0: {
                int i;
                for (i = 0; i < 6; ++i) {
                    double spread = 0.6;
                    double px = this.collidePosX + (this.random.nextDouble() - 0.5) * spread;
                    double py = this.collidePosY + this.random.nextDouble() * 0.2;
                    double pz = this.collidePosZ + (this.random.nextDouble() - 0.5) * spread;
                    double vx = (this.random.nextDouble() - 0.5) * 0.2;
                    double vy = this.random.nextDouble() * 0.25 + 0.1;
                    double vz = (this.random.nextDouble() - 0.5) * 0.2;
                    this.level().addParticle((ParticleOptions)LabParticles.ACID_BUBBLE_ENERGY_PARTICLE.get(), px, py, pz, vx, vy, vz);
                }
                for (i = 0; i < 8; ++i) {
                    float angle = (float)((double)i * Math.PI / 2.0 + (double)this.random.nextFloat() * 0.5);
                    double vx = Math.cos(angle) * 0.3;
                    double vz = Math.sin(angle) * 0.3;
                    this.level().addParticle((ParticleOptions)LabParticles.ACID_BUBBLE_ENERGY_PARTICLE.get(), this.collidePosX, this.collidePosY + 0.1, this.collidePosZ, vx, 0.15, vz);
                }
                for (i = 0; i < splashCount; ++i) {
                    float angle = (float)((double)(this.random.nextFloat() * 2.0f) * Math.PI);
                    float velocity = 0.8f + this.random.nextFloat() * 0.6f;
                    double d0 = this.collidePosX;
                    double d1 = this.collidePosY + 0.1;
                    double d2 = this.collidePosZ;
                    double extraX = d0 + (double)(velocity * Mth.cos((float)angle));
                    double extraY = d1 + (double)0.6f + (double)(this.random.nextFloat() * 0.75f);
                    double extraZ = d2 + (double)(velocity * Mth.sin((float)angle));
                    this.level().addParticle((ParticleOptions)new NotSpinTrailParticleOptions(color[0], color[1], color[2], 0.032f, 0.5f, 0.75f, 0.0, 60 + this.random.nextInt(30)), d0, d1, d2, extraX, extraY, extraZ);
                }
                break;
            }
            case 1: {
                int i;
                for (i = 0; i < 6; ++i) {
                    double spread = 0.6;
                    double px = this.collidePosX + (this.random.nextDouble() - 0.5) * spread;
                    double py = this.collidePosY + this.random.nextDouble() * 0.2;
                    double pz = this.collidePosZ + (this.random.nextDouble() - 0.5) * spread;
                    double vx = (this.random.nextDouble() - 0.5) * 0.2;
                    double vy = this.random.nextDouble() * 0.25 + 0.1;
                    double vz = (this.random.nextDouble() - 0.5) * 0.2;
                    this.level().addParticle(ParticleHelper.EMBERS, px, py, pz, vx, vy, vz);
                }
                for (i = 0; i < 8; ++i) {
                    float angle = (float)((double)i * Math.PI / 2.0 + (double)this.random.nextFloat() * 0.5);
                    double vx = Math.cos(angle) * 0.3;
                    double vz = Math.sin(angle) * 0.3;
                    this.level().addParticle(ParticleHelper.EMBERS, this.collidePosX, this.collidePosY + 0.1, this.collidePosZ, vx, 0.15, vz);
                }
                for (i = 0; i < 3; ++i) {
                    float velocity = 1.5f;
                    float yaw = (float)((double)(this.random.nextFloat() * 2.0f) * Math.PI);
                    float motionY = this.random.nextFloat() * 0.15f;
                    float motionX = 1.5f * Mth.cos((float)yaw);
                    float motionZ = 1.5f * Mth.sin((float)yaw);
                    this.level().addParticle((ParticleOptions)new LightningParticleOptions(rgbInt[0], rgbInt[1], rgbInt[2]), this.collidePosX, this.collidePosY + 0.1, this.collidePosZ, (double)motionX, (double)motionY, (double)motionZ);
                }
                break;
            }
            case 2: {
                int i;
                for (i = 0; i < 6; ++i) {
                    double spread = 0.6;
                    double px = this.collidePosX + (this.random.nextDouble() - 0.5) * spread;
                    double py = this.collidePosY + this.random.nextDouble() * 0.2;
                    double pz = this.collidePosZ + (this.random.nextDouble() - 0.5) * spread;
                    double vx = (this.random.nextDouble() - 0.5) * 0.2;
                    double vy = this.random.nextDouble() * 0.25 + 0.1;
                    double vz = (this.random.nextDouble() - 0.5) * 0.2;
                    this.level().addParticle((ParticleOptions)LabParticles.WATER_BUBBLE_ENERGY_PARTICLE.get(), px, py, pz, vx, vy, vz);
                }
                for (i = 0; i < 8; ++i) {
                    float angle = (float)((double)i * Math.PI / 2.0 + (double)this.random.nextFloat() * 0.5);
                    double vx = Math.cos(angle) * 0.3;
                    double vz = Math.sin(angle) * 0.3;
                    this.level().addParticle((ParticleOptions)LabParticles.WATER_BUBBLE_ENERGY_PARTICLE.get(), this.collidePosX, this.collidePosY + 0.1, this.collidePosZ, vx, 0.15, vz);
                }
                for (i = 0; i < splashCount; ++i) {
                    float angle = (float)((double)(this.random.nextFloat() * 2.0f) * Math.PI);
                    float velocity = 0.8f + this.random.nextFloat() * 0.6f;
                    double d0 = this.collidePosX;
                    double d1 = this.collidePosY + 0.1;
                    double d2 = this.collidePosZ;
                    double extraX = d0 + (double)(velocity * Mth.cos((float)angle));
                    double extraY = d1 + (double)0.6f + (double)(this.random.nextFloat() * 0.75f);
                    double extraZ = d2 + (double)(velocity * Mth.sin((float)angle));
                    this.level().addParticle((ParticleOptions)new NotSpinTrailParticleOptions(color[0], color[1], color[2], 0.032f, 0.5f, 0.75f, 0.0, 60 + this.random.nextInt(30)), d0, d1, d2, extraX, extraY, extraZ);
                }
                break;
            }
        }
    }

    public float getDamage() {
        return ((Float)this.entityData.get(DAMAGE)).floatValue();
    }

    public void setDamage(float damage) {
        this.entityData.set(DAMAGE, Float.valueOf(damage));
    }

    public float getHpDamage() {
        return ((Float)this.entityData.get(HPDAMAGE)).floatValue();
    }

    public void setHpDamage(float damage) {
        this.entityData.set(HPDAMAGE, Float.valueOf(damage));
    }

    public float getYaw() {
        return ((Float)this.entityData.get(YAW)).floatValue();
    }

    public void setYaw(float yaw) {
        this.entityData.set(YAW, Float.valueOf(yaw));
    }

    public float getPitch() {
        return ((Float)this.entityData.get(PITCH)).floatValue();
    }

    public void setPitch(float pitch) {
        this.entityData.set(PITCH, Float.valueOf(pitch));
    }

    public int getDuration() {
        return (Integer)this.entityData.get(DURATION);
    }

    public void setDuration(int duration) {
        this.entityData.set(DURATION, duration);
    }

    public float getBeamDirection() {
        return ((Float)this.entityData.get(BEAMDIRECTION)).floatValue();
    }

    public void setBeamDirection(float beamDirection) {
        this.entityData.set(BEAMDIRECTION, Float.valueOf(beamDirection));
    }

    public int getCasterID() {
        return (Integer)this.entityData.get(CASTER);
    }

    public void setCasterID(int id) {
        this.entityData.set(CASTER, id);
    }

    public int getElement() {
        return (Integer)this.entityData.get(ELEMENT);
    }

    public void setElement(int element) {
        this.entityData.set(ELEMENT, element);
    }

    public int getHitCount() {
        return (Integer)this.entityData.get(HIT_COUNT);
    }

    public void setHitCount(int count) {
        this.entityData.set(HIT_COUNT, count);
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
            if (aabb.contains(from)) {
                result.addEntityHit(entity);
                continue;
            }
            if (!hit.isPresent()) continue;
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

    public boolean shouldRender(double p_37588_, double p_37589_, double p_37590_) {
        return true;
    }

    public boolean shouldRenderAtSqrDistance(double p_36837_) {
        double d0 = this.getBoundingBox().getSize() * 10.0;
        if (Double.isNaN(d0)) {
            d0 = 4.0;
        }
        return p_36837_ < (d0 *= 64.0) * d0;
    }

    private void updateWithCaster() {
        this.setYaw((float)((double)(this.caster.yHeadRot + 90.0f) * Math.PI / 180.0));
        this.setPitch((float)((double)(-this.caster.getXRot()) * Math.PI / 180.0));
        double eyeOffset = 0.06;
        this.setPos(this.caster.getX(), this.caster.getY() + (double)this.caster.getEyeHeight() - eyeOffset, this.caster.getZ());
    }

    private float[] getElementColor() {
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

