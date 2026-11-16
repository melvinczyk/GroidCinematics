/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.groid.cinematics.added.lab.iron.AbstractSpell
 *  com.groid.cinematics.added.lab.iron.Utils
 *  com.groid.cinematics.added.lab.iron.MagicManager
 *  com.groid.cinematics.added.lab.iron.TargetedAreaEntity
 *  javax.annotation.Nullable
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.particles.ParticleOptions
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.network.protocol.Packet
 *  net.minecraft.network.protocol.game.ClientGamePacketListener
 *  net.minecraft.network.syncher.EntityDataAccessor
 *  net.minecraft.network.syncher.EntityDataSerializer
 *  net.minecraft.network.syncher.EntityDataSerializers
 *  net.minecraft.network.syncher.SynchedEntityData
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.sounds.SoundEvent
 *  net.minecraft.sounds.SoundSource
 *  net.minecraft.world.damagesource.DamageSource
 *  net.minecraft.world.effect.MobEffect
 *  net.minecraft.world.effect.MobEffectInstance
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.block.state.BlockState
 *  net.minecraft.world.phys.AABB
 *  net.minecraft.world.phys.Vec3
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
package com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.projectiles.radioactive_tree;

import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.misc.IZaevorathDiscardable;
import com.groid.cinematics.added.lab.entity.visual.TOScreenShakeEntity;
import com.groid.cinematics.added.lab.entity.visual.attack_indicator.AttackIndicatorRadiusEntity;
import com.groid.cinematics.added.lab.entity.visual.flying_block_visual.TOFlyingBlockVisualEntity;
import com.groid.cinematics.added.lab.LabEffects;
import com.groid.cinematics.added.lab.LabEntities;
import com.groid.cinematics.added.lab.LabMessages;
import com.groid.cinematics.added.lab.LabParticles;
import com.groid.cinematics.added.lab.LabSounds;
import com.groid.cinematics.added.lab.LabSpells;
import com.groid.cinematics.added.lab.network.AcidicExplosionParticlesPacket;
import com.groid.cinematics.added.lab.particle.animated_star.AnimatedStarNatureParticleOptions;
import com.groid.cinematics.added.lab.particle.custom_cozy_smoke.CustomCozySmokeParticleOptions;
import com.groid.cinematics.added.lab.util.TravelopticsDamageTypes;
import com.groid.cinematics.added.lab.util.TravelopticsImpactFramePresets;
import com.groid.cinematics.added.lab.iron.AbstractSpell;
import com.groid.cinematics.added.lab.iron.Utils;
import com.groid.cinematics.added.lab.iron.MagicManager;
import com.groid.cinematics.added.lab.iron.TargetedAreaEntity;
import java.util.ArrayList;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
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

public class RadioactiveTreeEntity
extends Entity
implements GeoEntity,
IZaevorathDiscardable {
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private static final EntityDataAccessor<Float> HORIZONTAL_RADIUS = SynchedEntityData.defineId(RadioactiveTreeEntity.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> IS_DISSOLVING = SynchedEntityData.defineId(RadioactiveTreeEntity.class, (EntityDataSerializer)EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Float> MODEL_SCALE = SynchedEntityData.defineId(RadioactiveTreeEntity.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    private static final int LIFETIME_TICKS = 140;
    private static final int DAMAGE_TICK = 30;
    private static final int DISSOLVE_START_TICK = 45;
    private static final int INDICATOR_DURATION = 20;
    private static final int IMPACT_FRAME_TICK = 20;
    private static final int DISSOLVE_DAMAGE_INTERVAL = 5;
    private static final float DISSOLVE_DAMAGE_PERCENT = 0.2f;
    private static final float VERTICAL_HEIGHT = 24.0f;
    private static final float DOWN_RANGE = 10.0f;
    private float damage;
    private float hpDamage;
    private LivingEntity owner;
    private UUID ownerUuid;
    private boolean hasDamaged = false;
    private boolean hasSpawnedIndicator = false;
    private boolean hasSpawnedImpactEffects = false;
    private boolean hasSpawnedImpactFrame = false;
    private static final RawAnimation FALL_TREE_ANIM = RawAnimation.begin().thenPlayAndHold("fall_tree");

    public RadioactiveTreeEntity(EntityType<? extends RadioactiveTreeEntity> entityType, Level level) {
        super(entityType, level);
        this.noPhysics = true;
        this.noCulling = true;
    }

    public RadioactiveTreeEntity(Level level, LivingEntity owner, double x, double y, double z, float yRot, float damage, float hpDamage, float horizontalRadius) {
        this((EntityType<? extends RadioactiveTreeEntity>)((EntityType)LabEntities.RADIOACTIVE_TREE.get()), level);
        this.setPos(x, y, z);
        this.setYRot(yRot);
        this.setOwner(owner);
        this.damage = damage;
        this.hpDamage = hpDamage;
        this.setHorizontalRadius(horizontalRadius);
        this.noPhysics = true;
        this.noCulling = true;
    }

    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }

    protected void defineSynchedData() {
        this.entityData.define(HORIZONTAL_RADIUS, Float.valueOf(8.0f));
        this.entityData.define(IS_DISSOLVING, false);
        this.entityData.define(MODEL_SCALE, Float.valueOf(1.75f));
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

    public float getHorizontalRadius() {
        return ((Float)this.entityData.get(HORIZONTAL_RADIUS)).floatValue();
    }

    public void setHorizontalRadius(float radius) {
        this.entityData.set(HORIZONTAL_RADIUS, Float.valueOf(radius));
    }

    public boolean isDissolving() {
        return (Boolean)this.entityData.get(IS_DISSOLVING);
    }

    public void setDissolving(boolean dissolving) {
        this.entityData.set(IS_DISSOLVING, dissolving);
    }

    public float getModelScale() {
        return ((Float)this.entityData.get(MODEL_SCALE)).floatValue();
    }

    public void setModelScale(float scale) {
        this.entityData.set(MODEL_SCALE, Float.valueOf(scale));
    }

    public void tick() {
        super.tick();
        if (this.tickCount == 1 && !this.hasSpawnedIndicator) {
            this.spawnAttackIndicator();
            this.hasSpawnedIndicator = true;
        }
        if (this.tickCount == 20 && !this.hasSpawnedImpactFrame) {
            this.spawnImpactFrame();
            this.hasSpawnedImpactFrame = true;
        }
        if (this.tickCount == 30 && !this.hasDamaged) {
            this.dealDamage();
            this.hasDamaged = true;
            if (!this.hasSpawnedImpactEffects) {
                this.spawnImpactEffects();
                this.hasSpawnedImpactEffects = true;
            }
        }
        if (this.tickCount == 70) {
            this.level().playSound(null, this.position().x, this.position().y, this.position().z, (SoundEvent)LabSounds.RADIOACTIVE_TREE_DISSOLVE.get(), SoundSource.NEUTRAL, 4.0f, 1.0f);
        }
        if (!this.level().isClientSide && this.tickCount == 45 && !this.isDissolving()) {
            this.setDissolving(true);
        }
        if (!this.level().isClientSide && this.isDissolving() && this.tickCount > 45 && this.tickCount % 5 == 0) {
            this.dealDissolveTickDamage();
        }
        if (this.level().isClientSide && this.isDissolving()) {
            this.spawnDissolvingParticles();
        }
        if (this.tickCount >= 140) {
            this.discard();
        }
    }

    private void spawnImpactFrame() {
        Vec3 centerPos = this.position();
        if (!this.level().isClientSide && !this.hasSpawnedImpactFrame) {
            float radius = this.getHorizontalRadius() * 2.0f;
            LivingEntity livingEntity = this.getOwner();
            if (livingEntity instanceof ServerPlayer) {
                ServerPlayer serverPlayer = (ServerPlayer)livingEntity;
                LabMessages.sendImpactFrame(serverPlayer, TravelopticsImpactFramePresets.sequenceShorter(TravelopticsImpactFramePresets.NATURE_SHADOWS, TravelopticsImpactFramePresets.NATURE_TONES));
            } else {
                LabMessages.sendImpactFrameToRange(this, radius, TravelopticsImpactFramePresets.sequence(TravelopticsImpactFramePresets.NATURE_SHADOWS, TravelopticsImpactFramePresets.NATURE_TONES));
            }
        }
        if (this.level().isClientSide) {
            AnimatedStarNatureParticleOptions starParticle = new AnimatedStarNatureParticleOptions(10.0f, 7);
            this.level().addAlwaysVisibleParticle((ParticleOptions)starParticle, true, centerPos.x, centerPos.y + 7.0, centerPos.z, 0.0, 0.0, 0.0);
        }
    }

    private void spawnDissolvingParticles() {
        float forwardZ;
        Vec3 centerPos = this.position();
        float scale = this.getModelScale();
        float yawRad = (float)Math.toRadians(this.getYRot());
        float forwardX = -((float)Math.sin(yawRad));
        float rightX = forwardZ = (float)Math.cos(yawRad);
        float rightZ = -forwardX;
        float frontRadius = 7.0f * scale;
        float backRadius = 5.0f * scale;
        float sideRadius = 6.0f * scale;
        int centerParticleCount = (int)((double)(8 + this.random.nextInt(5)) * Math.sqrt(scale));
        for (int i = 0; i < centerParticleCount; ++i) {
            double spawnX;
            float randomProgress = this.random.nextFloat();
            float centerOffset = (randomProgress - 0.5f) * 2.0f;
            int side = this.random.nextInt(4);
            double spawnZ = switch (side) {
                case 0 -> {
                    spawnX = centerPos.x + (double)(forwardX * frontRadius * (0.3f + this.random.nextFloat() * 0.7f)) + (double)(rightX * centerOffset * sideRadius * 0.5f);
                    yield centerPos.z + (double)(forwardZ * frontRadius * (0.3f + this.random.nextFloat() * 0.7f)) + (double)(rightZ * centerOffset * sideRadius * 0.5f);
                }
                case 1 -> {
                    spawnX = centerPos.x - (double)(forwardX * backRadius * (0.3f + this.random.nextFloat() * 0.7f)) + (double)(rightX * centerOffset * sideRadius * 0.5f);
                    yield centerPos.z - (double)(forwardZ * backRadius * (0.3f + this.random.nextFloat() * 0.7f)) + (double)(rightZ * centerOffset * sideRadius * 0.5f);
                }
                case 2 -> {
                    spawnX = centerPos.x - (double)(rightX * sideRadius * (0.3f + this.random.nextFloat() * 0.7f)) + (double)(forwardX * centerOffset * (frontRadius + backRadius) * 0.25f);
                    yield centerPos.z - (double)(rightZ * sideRadius * (0.3f + this.random.nextFloat() * 0.7f)) + (double)(forwardZ * centerOffset * (frontRadius + backRadius) * 0.25f);
                }
                default -> {
                    spawnX = centerPos.x + (double)(rightX * sideRadius * (0.3f + this.random.nextFloat() * 0.7f)) + (double)(forwardX * centerOffset * (frontRadius + backRadius) * 0.25f);
                    yield centerPos.z + (double)(rightZ * sideRadius * (0.3f + this.random.nextFloat() * 0.7f)) + (double)(forwardZ * centerOffset * (frontRadius + backRadius) * 0.25f);
                }
            };
            double velX = (this.random.nextDouble() - 0.5) * 0.08;
            double velY = 0.15 + this.random.nextDouble() * 0.25;
            double velZ = (this.random.nextDouble() - 0.5) * 0.08;
            if (this.random.nextFloat() < 0.6f) {
                this.level().addParticle((ParticleOptions)LabParticles.ACIDIC_SMOKE_PARTICLE.get(), spawnX, centerPos.y + 0.2, spawnZ, velX, velY, velZ);
                continue;
            }
            this.level().addParticle((ParticleOptions)LabParticles.ACID_BUBBLE_ENERGY_PARTICLE.get(), spawnX, centerPos.y + 0.2, spawnZ, velX, velY, velZ);
        }
        float radius = this.getHorizontalRadius();
        int radiusParticleCount = (int)((double)(2.0f + radius * 0.4f) * Math.sqrt(scale));
        for (int i = 0; i < radiusParticleCount; ++i) {
            float angle = this.random.nextFloat() * 360.0f;
            float distance = this.random.nextFloat() * radius;
            double angleRad = Math.toRadians(angle);
            double offsetX = Math.cos(angleRad) * (double)distance;
            double offsetZ = Math.sin(angleRad) * (double)distance;
            double spawnX = centerPos.x + offsetX;
            double spawnZ = centerPos.z + offsetZ;
            double velX = (this.random.nextDouble() - 0.5) * 0.05;
            double velY = 0.1 + this.random.nextDouble() * 0.15;
            double velZ = (this.random.nextDouble() - 0.5) * 0.05;
            if (this.random.nextFloat() < 0.65f) {
                this.level().addParticle((ParticleOptions)LabParticles.ACIDIC_SMOKE_PARTICLE.get(), spawnX, centerPos.y + 0.2, spawnZ, velX, velY, velZ);
                continue;
            }
            this.level().addParticle((ParticleOptions)LabParticles.ACID_BUBBLE_ENERGY_PARTICLE.get(), spawnX, centerPos.y + 0.2, spawnZ, velX, velY, velZ);
        }
    }

    private void spawnAttackIndicator() {
        if (this.level().isClientSide) {
            return;
        }
        AttackIndicatorRadiusEntity indicator = AttackIndicatorRadiusEntity.createIndicator(this.level(), this.getX(), this.getY(), this.getZ(), null, this.getHorizontalRadius(), 20, 65280);
        indicator.setFading(true, true);
        indicator.setFollowOwner(false);
    }

    private void spawnImpactEffects() {
        if (this.level().isClientSide) {
            return;
        }
        Vec3 centerPos = this.position();
        this.level().playSound(null, centerPos.x, centerPos.y, centerPos.z, (SoundEvent)LabSounds.ZAEVORATH_CATALYTIC_BLAST_NATURE.get(), SoundSource.NEUTRAL, 4.0f, 0.8f);
        this.spawnEdgeSmokeParticles(centerPos);
        this.spawnAcidicBurstParticles(centerPos);
        this.spawnEdgeFlyingBlocks(centerPos);
        this.spawnTargetingArea(centerPos);
        TOScreenShakeEntity.createScreenShake(this.level(), centerPos, this.getHorizontalRadius() * 2.0f, 0.02f, 15, 0, 5, false);
    }

    private void spawnTargetingArea(Vec3 centerPos) {
        int remainingDuration = 140 - this.tickCount;
        TargetedAreaEntity visualEntity = TargetedAreaEntity.createTargetAreaEntity((Level)this.level(), (Vec3)centerPos, (float)this.getHorizontalRadius(), (int)65280);
        visualEntity.setDuration(remainingDuration);
        visualEntity.setOwner(this);
        visualEntity.setShouldFade(true);
    }

    private void spawnEdgeSmokeParticles(Vec3 centerPos) {
        float forwardZ;
        if (this.level().isClientSide) {
            return;
        }
        float scale = this.getModelScale();
        float yawRad = (float)Math.toRadians(this.getYRot());
        float forwardX = -((float)Math.sin(yawRad));
        float rightX = forwardZ = (float)Math.cos(yawRad);
        float rightZ = -forwardX;
        float frontRadius = 7.0f * scale;
        float backRadius = 5.0f * scale;
        float sideRadius = 6.0f * scale;
        int particlesPerEdge = (int)(45.0 * Math.sqrt(scale));
        for (int i = 0; i < particlesPerEdge; ++i) {
            float edgeProgress = (float)i / (float)particlesPerEdge;
            float centerOffset = (edgeProgress - 0.5f) * 2.0f;
            float narrowFactor = 0.6f;
            float extremeVariation = (this.random.nextFloat() - 0.5f) * 5.0f * scale;
            float mediumVariation = (this.random.nextFloat() - 0.5f) * 3.5f * scale;
            float perpVariation = (this.random.nextFloat() - 0.5f) * 4.0f * scale;
            double frontX = centerPos.x + (double)(forwardX * frontRadius) + (double)(rightX * centerOffset * sideRadius * narrowFactor);
            double frontZ = centerPos.z + (double)(forwardZ * frontRadius) + (double)(rightZ * centerOffset * sideRadius * narrowFactor);
            this.spawnSmokeAt(frontX + (double)mediumVariation, centerPos.y, frontZ + (double)perpVariation, true);
            double backX = centerPos.x - (double)(forwardX * backRadius) + (double)(rightX * centerOffset * sideRadius * narrowFactor);
            double backZ = centerPos.z - (double)(forwardZ * backRadius) + (double)(rightZ * centerOffset * sideRadius * narrowFactor);
            this.spawnSmokeAt(backX + (double)extremeVariation, centerPos.y, backZ + (double)perpVariation, false);
            double leftX = centerPos.x - (double)(rightX * sideRadius * narrowFactor) + (double)(forwardX * centerOffset * (frontRadius + backRadius) * 0.5f);
            double leftZ = centerPos.z - (double)(rightZ * sideRadius * narrowFactor) + (double)(forwardZ * centerOffset * (frontRadius + backRadius) * 0.5f);
            this.spawnSmokeAt(leftX + (double)perpVariation, centerPos.y, leftZ + (double)mediumVariation, false);
            double rightXPos = centerPos.x + (double)(rightX * sideRadius * narrowFactor) + (double)(forwardX * centerOffset * (frontRadius + backRadius) * 0.5f);
            double rightZPos = centerPos.z + (double)(rightZ * sideRadius * narrowFactor) + (double)(forwardZ * centerOffset * (frontRadius + backRadius) * 0.5f);
            this.spawnSmokeAt(rightXPos + (double)perpVariation, centerPos.y, rightZPos + (double)mediumVariation, false);
        }
    }

    private void spawnSmokeAt(double x, double y, double z, boolean isInside) {
        float scale = this.getModelScale();
        float size = isInside ? (4.5f + this.random.nextFloat() * 2.5f) * scale : (2.5f + this.random.nextFloat() * 2.0f) * scale;
        float gravity = 0.003f + this.random.nextFloat() * 0.008f;
        int age = 80 + this.random.nextInt(60);
        double velX = (this.random.nextDouble() - 0.5) * 0.02;
        double velY = 0.015 + this.random.nextDouble() * 0.04;
        double velZ = (this.random.nextDouble() - 0.5) * 0.02;
        CustomCozySmokeParticleOptions smokeOptions = new CustomCozySmokeParticleOptions(size, gravity, age);
        MagicManager.spawnParticles((Level)this.level(), (ParticleOptions)smokeOptions, (double)x, (double)(y + 0.2), (double)z, (int)1, (double)velX, (double)velY, (double)velZ, (double)0.0, (boolean)false);
    }

    private void spawnAcidicBurstParticles(Vec3 centerPos) {
        if (this.level().isClientSide) {
            return;
        }
        LabMessages.sendToPlayersTrackingEntity(this, new AcidicExplosionParticlesPacket(centerPos, this.getHorizontalRadius()));
    }

    private void spawnEdgeFlyingBlocks(Vec3 centerPos) {
        float forwardZ;
        if (this.level().isClientSide) {
            return;
        }
        ArrayList<BlockState> nearbyBlocks = new ArrayList<BlockState>();
        BlockPos centerBlockPos = new BlockPos((int)centerPos.x, (int)centerPos.y - 1, (int)centerPos.z);
        int searchRadius = (int)(8.0f * this.getModelScale());
        for (int x = -searchRadius; x <= searchRadius; ++x) {
            for (int z = -searchRadius; z <= searchRadius; ++z) {
                for (int y = -1; y <= 1; ++y) {
                    BlockPos checkPos = centerBlockPos.offset(x, y, z);
                    BlockState blockState = this.level().getBlockState(checkPos);
                    if (blockState.isAir() || blockState.liquid()) continue;
                    nearbyBlocks.add(blockState);
                }
            }
        }
        if (nearbyBlocks.isEmpty()) {
            return;
        }
        float scale = this.getModelScale();
        float yawRad = (float)Math.toRadians(this.getYRot());
        float forwardX = -((float)Math.sin(yawRad));
        float rightX = forwardZ = (float)Math.cos(yawRad);
        float rightZ = -forwardX;
        float frontRadius = 7.0f * scale;
        float backRadius = 5.0f * scale;
        float sideRadius = 6.0f * scale;
        int blockCount = (int)((float)(35 + this.random.nextInt(20)) * scale);
        for (int i = 0; i < blockCount; ++i) {
            double spawnX;
            BlockState randomBlock = (BlockState)nearbyBlocks.get(this.random.nextInt(nearbyBlocks.size()));
            int edge = this.random.nextInt(4);
            float edgeProgress = this.random.nextFloat();
            float centerOffset = (edgeProgress - 0.5f) * 2.0f;
            float extremeVariation = (this.random.nextFloat() - 0.5f) * 4.0f * scale;
            float mediumVariation = (this.random.nextFloat() - 0.5f) * 2.5f * scale;
            float perpVariation = (this.random.nextFloat() - 0.5f) * 3.0f * scale;
            double spawnZ = switch (edge) {
                case 0 -> {
                    spawnX = centerPos.x + (double)(forwardX * frontRadius) + (double)(rightX * centerOffset * sideRadius) + (double)mediumVariation;
                    yield centerPos.z + (double)(forwardZ * frontRadius) + (double)(rightZ * centerOffset * sideRadius) + (double)perpVariation;
                }
                case 1 -> {
                    spawnX = centerPos.x - (double)(forwardX * backRadius) + (double)(rightX * centerOffset * sideRadius) + (double)extremeVariation;
                    yield centerPos.z - (double)(forwardZ * backRadius) + (double)(rightZ * centerOffset * sideRadius) + (double)perpVariation;
                }
                case 2 -> {
                    spawnX = centerPos.x - (double)(rightX * sideRadius) + (double)(forwardX * centerOffset * (frontRadius + backRadius) * 0.5f) + (double)perpVariation;
                    yield centerPos.z - (double)(rightZ * sideRadius) + (double)(forwardZ * centerOffset * (frontRadius + backRadius) * 0.5f) + (double)mediumVariation;
                }
                default -> {
                    spawnX = centerPos.x + (double)(rightX * sideRadius) + (double)(forwardX * centerOffset * (frontRadius + backRadius) * 0.5f) + (double)perpVariation;
                    yield centerPos.z + (double)(rightZ * sideRadius) + (double)(forwardZ * centerOffset * (frontRadius + backRadius) * 0.5f) + (double)mediumVariation;
                }
            };
            TOFlyingBlockVisualEntity flyingBlock = new TOFlyingBlockVisualEntity((EntityType)LabEntities.FLYING_BLOCK.get(), this.level(), 55 + this.random.nextInt(45), randomBlock, true, 2, 2);
            flyingBlock.setPos(spawnX, centerPos.y, spawnZ);
            double dx = spawnX - centerPos.x;
            double dz = spawnZ - centerPos.z;
            double distance = Math.sqrt(dx * dx + dz * dz);
            if (!(distance > 0.0)) continue;
            double normalX = dx / distance;
            double normalZ = dz / distance;
            double horizontalSpeed = 0.5 + this.random.nextDouble() * 0.8;
            double upwardSpeed = 1.2 + this.random.nextDouble() * 0.8;
            double vx = normalX * horizontalSpeed;
            double vz = normalZ * horizontalSpeed;
            double vy = upwardSpeed;
            flyingBlock.setDeltaMovement(vx += (this.random.nextDouble() - 0.5) * 0.25, vy += (this.random.nextDouble() - 0.5) * 0.3, vz += (this.random.nextDouble() - 0.5) * 0.25);
            this.level().addFreshEntity(flyingBlock);
        }
    }

    private void dealDamage() {
        if (this.level().isClientSide) {
            return;
        }
        Vec3 centerPos = this.position();
        float horizontalRadius = this.getHorizontalRadius();
        AABB damageBox = new AABB(centerPos.x - (double)horizontalRadius, centerPos.y - 10.0, centerPos.z - (double)horizontalRadius, centerPos.x + (double)horizontalRadius, centerPos.y + 24.0, centerPos.z + (double)horizontalRadius);
        DamageSource damageSource = this.getTreeDamageSource();
        for (LivingEntity target : this.level().getEntitiesOfClass(LivingEntity.class, damageBox)) {
            boolean hurt;
            double radiusSqr;
            double dz;
            double dx;
            double horizontalDistSqr;
            if (target == this.getOwner() || this.getOwner() != null && target.isAlliedTo(this.getOwner()) || !((horizontalDistSqr = (dx = target.getX() - centerPos.x) * dx + (dz = target.getZ() - centerPos.z) * dz) <= (radiusSqr = (double)(horizontalRadius * horizontalRadius)))) continue;
            Vec3 targetCenter = target.getBoundingBox().getCenter();
            if (!Utils.hasLineOfSight((Level)this.level(), (Vec3)centerPos, (Vec3)targetCenter, (boolean)true)) continue;
            float totalDamage = this.damage;
            if (this.hpDamage > 0.0f) {
                float maxHealthDamage = target.getMaxHealth() * this.hpDamage;
                totalDamage += maxHealthDamage;
            }
            if (!(hurt = target.hurt(damageSource, totalDamage))) continue;
            this.applyRadiation(target);
        }
    }

    private void dealDissolveTickDamage() {
        Vec3 centerPos = this.position();
        float horizontalRadius = this.getHorizontalRadius();
        AABB damageBox = new AABB(centerPos.x - (double)horizontalRadius, centerPos.y - 10.0, centerPos.z - (double)horizontalRadius, centerPos.x + (double)horizontalRadius, centerPos.y + 24.0, centerPos.z + (double)horizontalRadius);
        DamageSource damageSource = this.getTreeDamageSource();
        float tickDamage = this.damage * 0.2f;
        for (LivingEntity target : this.level().getEntitiesOfClass(LivingEntity.class, damageBox)) {
            double radiusSqr;
            double dz;
            double dx;
            double horizontalDistSqr;
            if (target == this.getOwner() || this.getOwner() != null && target.isAlliedTo(this.getOwner()) || !((horizontalDistSqr = (dx = target.getX() - centerPos.x) * dx + (dz = target.getZ() - centerPos.z) * dz) <= (radiusSqr = (double)(horizontalRadius * horizontalRadius)))) continue;
            Vec3 targetCenter = target.getBoundingBox().getCenter();
            if (!Utils.hasLineOfSight((Level)this.level(), (Vec3)centerPos, (Vec3)targetCenter, (boolean)true)) continue;
            target.hurt(damageSource, tickDamage);
        }
    }

    private DamageSource getTreeDamageSource() {
        LivingEntity treeOwner = this.getOwner();
        if (treeOwner instanceof Player) {
            return ((AbstractSpell)LabSpells.DESCENT_OF_DECAY_SPELL.get()).getDamageSource(this, treeOwner);
        }
        return TravelopticsDamageTypes.causeZaevorathMagicDamage(this, treeOwner);
    }

    private void applyRadiation(LivingEntity target) {
        target.addEffect(new MobEffectInstance((MobEffect)LabEffects.LESSER_IRRADIATED.get(), 200, 9, false, true, true));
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
        tag.putFloat("Damage", this.damage);
        tag.putFloat("HpDamage", this.hpDamage);
        tag.putFloat("HorizontalRadius", this.getHorizontalRadius());
        tag.putBoolean("HasDamaged", this.hasDamaged);
        tag.putBoolean("HasSpawnedIndicator", this.hasSpawnedIndicator);
        tag.putBoolean("HasSpawnedImpactEffects", this.hasSpawnedImpactEffects);
        tag.putBoolean("HasSpawnedImpactFrame", this.hasSpawnedImpactFrame);
        tag.putBoolean("IsDissolving", this.isDissolving());
        tag.putFloat("ModelScale", this.getModelScale());
        if (this.ownerUuid != null) {
            tag.putUUID("Owner", this.ownerUuid);
        }
    }

    protected void readAdditionalSaveData(CompoundTag tag) {
        this.damage = tag.getFloat("Damage");
        this.hpDamage = tag.getFloat("HpDamage");
        this.setHorizontalRadius(tag.getFloat("HorizontalRadius"));
        this.hasDamaged = tag.getBoolean("HasDamaged");
        this.hasSpawnedIndicator = tag.getBoolean("HasSpawnedIndicator");
        this.hasSpawnedImpactEffects = tag.getBoolean("HasSpawnedImpactEffects");
        this.hasSpawnedImpactFrame = tag.getBoolean("HasSpawnedImpactFrame");
        if (tag.contains("IsDissolving")) {
            this.setDissolving(tag.getBoolean("IsDissolving"));
        }
        if (tag.contains("ModelScale")) {
            this.setModelScale(tag.getFloat("ModelScale"));
        }
        if (tag.hasUUID("Owner")) {
            this.ownerUuid = tag.getUUID("Owner");
        }
    }

    private PlayState animationPredicate(AnimationState<RadioactiveTreeEntity> state) {
        state.getController().setAnimation(FALL_TREE_ANIM);
        return PlayState.CONTINUE;
    }

    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController[]{new AnimationController(this, "tree_controller", 0, this::animationPredicate)});
    }

    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }
}

