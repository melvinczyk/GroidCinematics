/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.github.L_Ender.cataclysm.client.particle.Options.LightningParticleOptions
 *  com.github.L_Ender.cataclysm.client.particle.Options.NotSpinTrailParticleOptions
 *  com.github.L_Ender.cataclysm.client.tool.ControlledAnimation
 *  com.groid.cinematics.added.lab.iron.MagicManager
 *  com.groid.cinematics.added.lab.iron.ParticleHelper
 *  net.minecraft.core.BlockPos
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
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.level.ClipContext
 *  net.minecraft.world.level.ClipContext$Block
 *  net.minecraft.world.level.ClipContext$Fluid
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.block.state.BlockState
 *  net.minecraft.world.level.material.PushReaction
 *  net.minecraft.world.phys.BlockHitResult
 *  net.minecraft.world.phys.HitResult$Type
 *  net.minecraft.world.phys.Vec3
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.api.distmarker.OnlyIn
 *  net.minecraftforge.network.NetworkHooks
 */
package com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.projectiles.catalytic_eruption_beam;

import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.ZaevorathBossEntity;
import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.misc.IZaevorathDiscardable;
import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.projectiles.catalytic_eruption_field.CatalyticEruptionFieldEntity;
import com.groid.cinematics.added.lab.entity.visual.flying_block_visual.TOFlyingBlockVisualEntity;
import com.groid.cinematics.added.lab.LabEntities;
import com.groid.cinematics.added.lab.LabParticles;
import com.groid.cinematics.added.lab.LabSounds;
import com.groid.cinematics.added.lab.particle.charging_trail.ChargingTrailParticleOptions;
import com.groid.cinematics.added.lab.particle.custom_cozy_smoke.CustomCozySmokeParticleOptions;
import com.github.L_Ender.cataclysm.client.particle.Options.LightningParticleOptions;
import com.github.L_Ender.cataclysm.client.particle.Options.NotSpinTrailParticleOptions;
import com.github.L_Ender.cataclysm.client.tool.ControlledAnimation;
import com.groid.cinematics.added.lab.iron.MagicManager;
import com.groid.cinematics.added.lab.iron.ParticleHelper;
import net.minecraft.core.BlockPos;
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
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.network.NetworkHooks;

public class CatalyticEruptionBeamEntity
extends Entity
implements IZaevorathDiscardable {
    public static final double RADIUS = 50.0;
    private static final int BEAM_CHARGE_TICKS = 20;
    private static final int FIELD_SPAWN_INTERVAL = 1;
    private static final int IMPACT_DEBRIS_INTERVAL = 2;
    private static final int LAST_FIELD_WARMUP = 40;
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
    public Direction blockSide = null;
    private BlockPos collideBlockPos = null;
    private boolean postProcessFieldSpawned = false;
    private int lastFieldId = -1;
    private Vec3 lastFieldPos = null;
    private static final EntityDataAccessor<Float> YAW = SynchedEntityData.defineId(CatalyticEruptionBeamEntity.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> PITCH = SynchedEntityData.defineId(CatalyticEruptionBeamEntity.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> DURATION = SynchedEntityData.defineId(CatalyticEruptionBeamEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> CASTER = SynchedEntityData.defineId(CatalyticEruptionBeamEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> BEAMDIRECTION = SynchedEntityData.defineId(CatalyticEruptionBeamEntity.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DAMAGE = SynchedEntityData.defineId(CatalyticEruptionBeamEntity.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> HPDAMAGE = SynchedEntityData.defineId(CatalyticEruptionBeamEntity.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> ELEMENT = SynchedEntityData.defineId(CatalyticEruptionBeamEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> FIELD_DURATION = SynchedEntityData.defineId(CatalyticEruptionBeamEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    public float prevYaw;
    public float prevPitch;
    @OnlyIn(value=Dist.CLIENT)
    private Vec3[] attractorPos;

    public CatalyticEruptionBeamEntity(EntityType<? extends CatalyticEruptionBeamEntity> type, Level world) {
        super(type, world);
        this.noCulling = true;
        if (world.isClientSide) {
            this.attractorPos = new Vec3[]{new Vec3(0.0, 0.0, 0.0)};
        }
    }

    public CatalyticEruptionBeamEntity(EntityType<? extends CatalyticEruptionBeamEntity> type, Level world, LivingEntity caster, double x, double y, double z, float yaw, float pitch, int duration, float direction, float fieldDamage, float fieldHpDamage, int element, int fieldDuration) {
        this(type, world);
        this.caster = caster;
        this.setYaw(yaw);
        this.setPitch(pitch);
        this.setDuration(duration);
        this.setBeamDirection(direction);
        this.setDamage(fieldDamage);
        this.setHpDamage(fieldHpDamage);
        this.setElement(element);
        this.setFieldDuration(fieldDuration);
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
        this.entityData.define(FIELD_DURATION, 20);
    }

    protected void readAdditionalSaveData(CompoundTag compound) {
        this.setYaw(compound.getFloat("Yaw"));
        this.setPitch(compound.getFloat("Pitch"));
        this.setDuration(compound.getInt("Duration"));
        this.setBeamDirection(compound.getFloat("BeamDirection"));
        this.setDamage(compound.getFloat("damage"));
        this.setHpDamage(compound.getFloat("Hpdamage"));
        this.setElement(compound.getInt("element"));
        this.setFieldDuration(compound.getInt("FieldDuration"));
        this.postProcessFieldSpawned = compound.getBoolean("PostProcessFieldSpawned");
    }

    protected void addAdditionalSaveData(CompoundTag compound) {
        compound.putFloat("Yaw", this.getYaw());
        compound.putFloat("Pitch", this.getPitch());
        compound.putInt("Duration", this.getDuration());
        compound.putFloat("BeamDirection", this.getBeamDirection());
        compound.putFloat("damage", this.getDamage());
        compound.putFloat("Hpdamage", this.getHpDamage());
        compound.putInt("element", this.getElement());
        compound.putInt("FieldDuration", this.getFieldDuration());
        compound.putBoolean("PostProcessFieldSpawned", this.postProcessFieldSpawned);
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
            this.traceBlockHit(new Vec3(this.getX(), this.getY(), this.getZ()), new Vec3(this.endPosX, this.endPosY, this.endPosZ));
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
            if (this.blockSide != null) {
                this.spawnExplosionParticles();
            }
            if (!this.level().isClientSide) {
                this.tickFieldTrail();
                this.tickImpactDebris();
            }
        }
        if (this.tickCount - 20 > this.getDuration()) {
            this.on = false;
        }
    }

    private int getActiveTick() {
        return this.tickCount - 21;
    }

    private void tickFieldTrail() {
        int activeTick = this.getActiveTick();
        if (activeTick < 0 || activeTick >= this.getDuration()) {
            return;
        }
        if (activeTick % 1 != 0) {
            return;
        }
        if (this.blockSide == null || this.collideBlockPos == null) {
            return;
        }
        int lastSpawnTick = (this.getDuration() - 1) / 1 * 1;
        int warmup = 40 + (lastSpawnTick - activeTick);
        boolean playPostProcess = false;
        if (!this.postProcessFieldSpawned && activeTick >= this.getDuration() / 2) {
            playPostProcess = true;
            this.postProcessFieldSpawned = true;
        }
        double spawnX = (double)this.collideBlockPos.getX() + 0.5;
        double spawnY = (double)this.collideBlockPos.getY() + 1.0;
        double spawnZ = (double)this.collideBlockPos.getZ() + 0.5;
        CatalyticEruptionFieldEntity field = new CatalyticEruptionFieldEntity(this.level(), spawnX, spawnY, spawnZ, this.caster, this.getDamage(), this.getHpDamage(), warmup, this.getFieldDuration(), this.getElement(), playPostProcess);
        if (this.lastFieldPos != null) {
            field.setLinkPosition(this.lastFieldPos);
        }
        this.lastFieldPos = new Vec3(spawnX, spawnY, spawnZ);
        this.level().addFreshEntity(field);
    }

    private void tickImpactDebris() {
        double angle;
        int i;
        int activeTick = this.getActiveTick();
        if (activeTick < 0 || activeTick >= this.getDuration()) {
            return;
        }
        if (activeTick % 2 != 0) {
            return;
        }
        if (this.blockSide == null || this.collideBlockPos == null) {
            return;
        }
        BlockState hitState = this.level().getBlockState(this.collideBlockPos);
        if (hitState.isAir() || hitState.liquid()) {
            return;
        }
        Vec3 impactPos = new Vec3(this.collidePosX, this.collidePosY, this.collidePosZ);
        Vec3 beamFlow = impactPos.subtract(new Vec3(this.getX(), this.getY(), this.getZ()));
        double baseAngle = Math.atan2(beamFlow.z, beamFlow.x);
        for (i = 0; i < 2; ++i) {
            angle = baseAngle + (this.random.nextDouble() - 0.5) * 2.199114857512855;
            TOFlyingBlockVisualEntity flyingBlock = new TOFlyingBlockVisualEntity((EntityType)LabEntities.FLYING_BLOCK.get(), this.level(), 25 + this.random.nextInt(15), hitState, true, 3, 0);
            flyingBlock.setPos(impactPos.x + (this.random.nextDouble() - 0.5) * 0.5, impactPos.y + 0.1, impactPos.z + (this.random.nextDouble() - 0.5) * 0.5);
            double vx = Math.cos(angle) * (0.65 + this.random.nextDouble() * 0.65);
            double vz = Math.sin(angle) * (0.65 + this.random.nextDouble() * 0.65);
            double vy = 0.7 + this.random.nextDouble() * 0.6;
            flyingBlock.setDeltaMovement(vx, vy, vz);
            this.level().addFreshEntity(flyingBlock);
        }
        for (i = 0; i < 3; ++i) {
            angle = baseAngle + (this.random.nextDouble() - 0.5) * 3.7699111843077517;
            float size = 2.2f + this.random.nextFloat() * 2.0f;
            float gravity = 0.008f + this.random.nextFloat() * 0.015f;
            int age = 40 + this.random.nextInt(35);
            double velX = Math.cos(angle) * (0.12 + this.random.nextDouble() * 0.2);
            double velY = 0.07 + this.random.nextDouble() * 0.14;
            double velZ = Math.sin(angle) * (0.12 + this.random.nextDouble() * 0.2);
            MagicManager.spawnParticles((Level)this.level(), (ParticleOptions)new CustomCozySmokeParticleOptions(size, gravity, age), (double)(impactPos.x + (this.random.nextDouble() - 0.5) * 0.8), (double)(impactPos.y + 0.15), (double)(impactPos.z + (this.random.nextDouble() - 0.5) * 0.8), (int)1, (double)velX, (double)velY, (double)velZ, (double)0.0, (boolean)false);
        }
    }

    private void traceBlockHit(Vec3 from, Vec3 to) {
        BlockHitResult hitResult = this.level().clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
        if (hitResult.getType() == HitResult.Type.BLOCK) {
            BlockHitResult blockHit = hitResult;
            Vec3 hitVec = blockHit.getLocation();
            this.collidePosX = hitVec.x;
            this.collidePosY = hitVec.y;
            this.collidePosZ = hitVec.z;
            this.blockSide = blockHit.getDirection();
            this.collideBlockPos = blockHit.getBlockPos();
        } else {
            this.collidePosX = this.endPosX;
            this.collidePosY = this.endPosY;
            this.collidePosZ = this.endPosZ;
            this.blockSide = null;
            this.collideBlockPos = null;
        }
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

    public int getFieldDuration() {
        return (Integer)this.entityData.get(FIELD_DURATION);
    }

    public void setFieldDuration(int duration) {
        this.entityData.set(FIELD_DURATION, duration);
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
}

