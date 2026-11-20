/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.github.L_Ender.cataclysm.client.particle.Options.RingParticleOptions
 *  com.github.L_Ender.cataclysm.client.particle.RingParticle$EnumRingBehavior
 *  com.google.common.base.Supplier
 *  com.groid.cinematics.added.lab.iron.IMagicEntity
 *  com.groid.cinematics.added.lab.iron.MagicManager
 *  com.groid.cinematics.added.lab.iron.AttackAnimationData
 *  com.groid.cinematics.added.lab.iron.SyncAnimationPacket
 *  com.groid.cinematics.added.lab.iron.BlastwaveParticleOptions
 *  com.groid.cinematics.added.lab.iron.PacketDistributor
 *  com.groid.cinematics.added.lab.iron.ParticleHelper
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.Position
 *  net.minecraft.core.particles.ParticleOptions
 *  net.minecraft.core.particles.ParticleTypes
 *  net.minecraft.network.chat.Component
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.sounds.SoundEvent
 *  net.minecraft.sounds.SoundEvents
 *  net.minecraft.sounds.SoundSource
 *  net.minecraft.util.Mth
 *  net.minecraft.world.InteractionHand
 *  net.minecraft.world.damagesource.DamageSource
 *  net.minecraft.world.effect.MobEffect
 *  net.minecraft.world.effect.MobEffectInstance
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.Mob
 *  net.minecraft.world.entity.ai.attributes.Attributes
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.entity.projectile.Projectile
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.phys.AABB
 *  net.minecraft.world.phys.Vec3
 *  org.joml.Vector3f
 */
package com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss;

import com.groid.cinematics.added.lab.api.entity.ai.WarlockAttackGoal;
import com.groid.cinematics.added.lab.api.utils.TOGeneralUtils;
import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.ZaevorathAttackHelper;
import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.ZaevorathBossEntity;
import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.animated_particle.ZaevorathDescentOfDecayAnimatedParticle;
import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.animated_particle.ZaevorathRiftOfWaningMoonAnimatedParticle;
import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.misc.ZaevorathTargetVelocityTracker;
import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.projectiles.aqua_quake_beam.AquaQuakeBeamEntity;
import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.projectiles.catalytic_ball.CatalyticBallEntity;
import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.projectiles.catalytic_beam.CatalyticBeamEntity;
import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.projectiles.catalytic_eruption_beam.CatalyticEruptionBeamEntity;
import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.projectiles.radioactive_tree.RadioactiveTreeEntity;
import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.projectiles.waning_moon.WaningMoonEntity;
import com.groid.cinematics.added.lab.entity.visual.TOScreenShakeEntity;
import com.groid.cinematics.added.lab.entity.visual.attack_indicator.AttackIndicatorPathEntity;
import com.groid.cinematics.added.lab.entity.visual.attack_indicator.AttackIndicatorRadiusEntity;
import com.groid.cinematics.added.lab.entity.visual.end_portal_visual.EndPortalVisualEntity;
import com.groid.cinematics.added.lab.LabEffects;
import com.groid.cinematics.added.lab.LabEntities;
import com.groid.cinematics.added.lab.LabMessages;
import com.groid.cinematics.added.lab.LabSounds;
import com.groid.cinematics.added.lab.network.ClientboundSpawnChargingTrailParticle;
import com.groid.cinematics.added.lab.network.ForceLookAtPacket;
import com.groid.cinematics.added.lab.particle.animated_star.AnimatedStarFireParticleOptions;
import com.groid.cinematics.added.lab.particle.animated_star.AnimatedStarLunaParticleOptions;
import com.groid.cinematics.added.lab.particle.jump_indicator.JumpIndicatorParticleOptions;
import com.groid.cinematics.added.lab.particle.jump_indicator.JumpIndicatorPurpleParticleOptions;
import com.groid.cinematics.added.lab.util.TravelopticsColors;
import com.groid.cinematics.added.lab.util.TravelopticsImpactFramePresets;
import com.groid.cinematics.added.lab.util.TravelopticsParticleHelper;
import com.github.L_Ender.cataclysm.client.particle.Options.RingParticleOptions;
import com.github.L_Ender.cataclysm.client.particle.RingParticle;
import com.google.common.base.Supplier;
import com.groid.cinematics.added.lab.iron.IMagicEntity;
import com.groid.cinematics.added.lab.iron.MagicManager;
import com.groid.cinematics.added.lab.iron.AttackAnimationData;
import com.groid.cinematics.added.lab.iron.SyncAnimationPacket;
import com.groid.cinematics.added.lab.iron.BlastwaveParticleOptions;
import com.groid.cinematics.added.lab.iron.PacketDistributor;
import com.groid.cinematics.added.lab.iron.ParticleHelper;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Position;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

public class ZaevorathAttackGoal
extends WarlockAttackGoal {
    final ZaevorathBossEntity zaevorath;
    private boolean visualizeHitboxes = false;
    private static final float BODY_ROTATION_SPEED = 8.0f;
    private static final float HEAD_ROTATION_SPEED = 12.0f;
    private static final float MAX_HEAD_BODY_DIFFERENCE = 45.0f;
    private static final float descentOfDecayDamageMultiplier = 1.5f;
    private static final float descentOfDecayHpDamage = 1.0f;
    private static final float riftOfWaningMoonBoltDamageMultiplier = 1.5f;
    private static final float riftOfWaningMoonBoltHpDamage = 1.0f;
    private float sweepStartYaw;
    private float sweepEndYaw;
    private float sweepWindUpYaw;
    private int meleeAnimTimer = -1;
    private AttackType currentAttack;
    private AttackType nextAttack;
    private AttackType queueCombo;
    private float comboChance = 0.3f;

    public ZaevorathAttackGoal(ZaevorathBossEntity boss, double speedModifier, int minAttackInterval, int maxAttackInterval, float meleeRange) {
        super((IMagicEntity)boss, speedModifier, minAttackInterval, maxAttackInterval, meleeRange);
        this.zaevorath = boss;
        this.nextAttack = this.randomizeNextAttack();
        this.wantsToMelee = true;
    }

    public boolean isCurrentAttack(AttackType type) {
        return this.currentAttack == type;
    }

    @Override
    protected void resetMeleeAttackInterval(double distanceSquared) {
        if (this.currentAttack != null) {
            super.resetMeleeAttackInterval(distanceSquared, this.currentAttack.minInterval, this.currentAttack.maxInterval);
        } else {
            super.resetMeleeAttackInterval(distanceSquared);
        }
    }

    public void setNextAttack(AttackType attackType) {
        this.nextAttack = attackType;
        this.queueCombo = null;
    }

    private int getAnimationTick() {
        if (this.currentAttack == null || this.meleeAnimTimer < 0) {
            return -1;
        }
        return this.currentAttack.data.lengthInTicks - this.meleeAnimTimer;
    }

    private Vec3 getTailPosition() {
        Vec3 look = this.zaevorath.getLookAngle();
        Vec3 flatLook = new Vec3(look.x, 0.0, look.z).normalize();
        Vec3 right = flatLook.cross(new Vec3(0.0, 1.0, 0.0)).normalize();
        Vec3 tailOffset = right.scale(3.5);
        return this.zaevorath.position().add(tailOffset).add(0.0, 0.5, 0.0);
    }

    @Override
    protected void handleAttackLogic(double distanceSquared) {
        --this.meleeAnimTimer;
        float meleeRange = this.meleeRange();
        if (this.meleeAnimTimer < 0 && (!this.wantsToMelee || distanceSquared > (double)(meleeRange * meleeRange) || this.spellCastingMob.isCasting())) {
            super.handleAttackLogic(distanceSquared);
            return;
        }
        if (this.meleeAnimTimer > 0) {
            this.zaevorath.isMeleeing = true;
            if (this.currentAttack == AttackType.TAIL_STOMP) {
                this.handleTailStompLogic(this.getAnimationTick());
            } else if (this.currentAttack == AttackType.DEVOUR) {
                this.handleDevourLogic(this.getAnimationTick());
            } else if (this.currentAttack == AttackType.LASER_BREATH) {
                this.handleLaserBreathLogic(this.getAnimationTick());
            } else if (this.currentAttack == AttackType.HEAD_SLAM) {
                this.handleHeadSlamLogic(this.getAnimationTick());
            } else if (this.currentAttack == AttackType.CATALYTIC_STRIKE) {
                this.handleCatalyticStrikeLogic(this.getAnimationTick());
            } else if (this.currentAttack == AttackType.SHOOT_CATALYTIC_BOLT) {
                this.handleShootCatalyticBoltLogic(this.getAnimationTick());
            } else if (this.currentAttack == AttackType.BURROWED_STRIKE) {
                this.handleBurrowedStrikeLogic(this.getAnimationTick());
            } else if (this.currentAttack == AttackType.DESCENT_OF_DECAY) {
                this.handleDescentOfDecayLogic(this.getAnimationTick());
            } else if (this.currentAttack == AttackType.HEAD_SWIPE_RIGHT) {
                this.handleHeadSwipeRightLogic(this.getAnimationTick());
            } else if (this.currentAttack == AttackType.HEAD_SWIPE_LEFT) {
                this.handleHeadSwipeLeftLogic(this.getAnimationTick());
            } else if (this.currentAttack == AttackType.HEAD_COMBO) {
                this.handleHeadComboLogic(this.getAnimationTick());
            } else if (this.currentAttack == AttackType.REAPPEARANCE_OF_RUIN) {
                this.handleReappearanceOfRuinLogic(this.getAnimationTick());
            } else if (this.currentAttack == AttackType.DELUGE_BENEATH_THE_HEAVENS) {
                this.handleDelugeBeneathTheHeavensLogic(this.getAnimationTick());
            } else if (this.currentAttack == AttackType.RIFT_OF_THE_WANING_MOON) {
                this.handleRiftOfTheWaningMoonLogic(this.getAnimationTick());
            } else if (this.currentAttack == AttackType.MAGMA_STOMP) {
                this.handleMagmaStompLogic(this.getAnimationTick());
            } else if (this.currentAttack == AttackType.BASIC_RANGED) {
                this.handleBasicRangedLogic(this.getAnimationTick());
            } else if (this.currentAttack == AttackType.SWEEPING_LASER_BREATH) {
                this.handleSweepingLaserBreathLogic(this.getAnimationTick());
            } else if (com.groid.cinematics.added.lab.entity.mobs.dungeon_guardian.KeeperAttacks.isSignature(this.currentAttack)) {
                com.groid.cinematics.added.lab.entity.mobs.dungeon_guardian.KeeperAttacks.tick(this.zaevorath, this.currentAttack, this.getAnimationTick(), this.target);
            }
            if (this.currentAttack.data.isHitFrame(this.meleeAnimTimer)) {
                this.performMeleeAttack(distanceSquared);
            }
        } else if (this.queueCombo != null && this.target != null && !this.target.isDeadOrDying()) {
            this.nextAttack = this.queueCombo;
            this.queueCombo = null;
            this.doMeleeAction();
        } else if (this.meleeAnimTimer == 0) {
            this.nextAttack = this.randomizeNextAttack();
            this.resetMeleeAttackInterval(distanceSquared);
            this.meleeAnimTimer = -1;
        } else if (distanceSquared < (double)(meleeRange * meleeRange) * 1.44) {
            if (--this.meleeAttackDelay == 0) {
                this.doMeleeAction();
            } else if (this.meleeAttackDelay < 0) {
                this.resetMeleeAttackInterval(distanceSquared);
            }
        }
    }

    private void handleHeadSwipeRightLogic(int animTick) {
        if (animTick == 2) {
            this.zaevorath.level().playSound(null, BlockPos.containing((Position)this.zaevorath.position()), (SoundEvent)LabSounds.ZAEVORATH_SHORT_GROWL.get(), this.zaevorath.getSoundSource(), 5.0f, 1.0f);
        }
        if (animTick == 34) {
            this.zaevorath.playSound((SoundEvent)LabSounds.ZAEVORATH_HEAD_SWIPE.get(), 5.0f, 1.0f);
        }
        if (animTick == 40) {
            TOScreenShakeEntity.createScreenShake(this.zaevorath.level(), this.zaevorath.position(), 64.0f, 0.015f, 15, 0, 10, false);
        }
        if (animTick == 40) {
            ZaevorathAttackHelper.spawnHeadSwipeFlyingBlocks(this.zaevorath, -1);
        }
        if (animTick == 41) {
            ZaevorathAttackHelper.spawnHeadSwipeFlyingBlocks(this.zaevorath, 0);
        }
        if (animTick == 43) {
            ZaevorathAttackHelper.spawnHeadSwipeFlyingBlocks(this.zaevorath, 1);
        }
        if (animTick >= 37 && animTick <= 46) {
            float progress = (float)(animTick - 37) / 9.0f;
            double interpolatedSide = -8.0 + 16.0 * (double)progress;
            ZaevorathAttackHelper.spawnHeadSwipeSmokeTrailContinuous(this.zaevorath, interpolatedSide);
        }
        if (animTick == 43) {
            ZaevorathAttackHelper.spawnHeadSwipeFinalSmokeBurst(this.zaevorath, 1);
        }
    }

    private void handleHeadSwipeLeftLogic(int animTick) {
        if (animTick == 2) {
            this.zaevorath.level().playSound(null, BlockPos.containing((Position)this.zaevorath.position()), (SoundEvent)LabSounds.ZAEVORATH_SHORT_GROWL.get(), this.zaevorath.getSoundSource(), 5.0f, 1.0f);
        }
        if (animTick == 34) {
            this.zaevorath.playSound((SoundEvent)LabSounds.ZAEVORATH_HEAD_SWIPE.get(), 5.0f, 1.0f);
        }
        if (animTick == 40) {
            TOScreenShakeEntity.createScreenShake(this.zaevorath.level(), this.zaevorath.position(), 64.0f, 0.015f, 15, 0, 10, false);
        }
        if (animTick == 40) {
            ZaevorathAttackHelper.spawnHeadSwipeFlyingBlocks(this.zaevorath, 1);
        }
        if (animTick == 41) {
            ZaevorathAttackHelper.spawnHeadSwipeFlyingBlocks(this.zaevorath, 0);
        }
        if (animTick == 43) {
            ZaevorathAttackHelper.spawnHeadSwipeFlyingBlocks(this.zaevorath, -1);
        }
        if (animTick >= 37 && animTick <= 46) {
            float progress = (float)(animTick - 37) / 9.0f;
            double interpolatedSide = 8.0 - 16.0 * (double)progress;
            ZaevorathAttackHelper.spawnHeadSwipeSmokeTrailContinuous(this.zaevorath, interpolatedSide);
        }
        if (animTick == 43) {
            ZaevorathAttackHelper.spawnHeadSwipeFinalSmokeBurst(this.zaevorath, -1);
        }
    }

    private void handleHeadSlamLogic(int animTick) {
        if (animTick >= 0 && animTick <= 25 && this.zaevorath.getRandom().nextBoolean()) {
            int particleCount = this.zaevorath.getRandom().nextBoolean() ? 1 : 2;
            for (int i = 0; i < particleCount; ++i) {
                double angle = this.zaevorath.getRandom().nextDouble() * 2.0 * Math.PI;
                double distance = this.zaevorath.getRandom().nextDouble() * 10.0;
                double spawnX = this.zaevorath.getX() + Math.cos(angle) * distance;
                double spawnY = this.zaevorath.getY();
                double spawnZ = this.zaevorath.getZ() + Math.sin(angle) * distance;
                Vec3 eyePos = this.zaevorath.getEyePosition();
                Vector3f rgb = this.zaevorath.getShieldColorVector3f();
                int age = 8 + this.zaevorath.getRandom().nextInt(8);
                LabMessages.sendToPlayersTrackingEntity(this.zaevorath, new ClientboundSpawnChargingTrailParticle(rgb.x, rgb.y, rgb.z, age, true, false, 1.5f, true, spawnX, spawnY, spawnZ, eyePos.x, eyePos.y, eyePos.z));
            }
        }
        if (animTick == 15) {
            AttackIndicatorPathEntity indicator = new AttackIndicatorPathEntity((EntityType<? extends AttackIndicatorPathEntity>)((EntityType)LabEntities.ATTACK_INDICATOR_PATH.get()), this.zaevorath.level(), this.zaevorath.getYRot());
            indicator.setPos(this.zaevorath.getX(), this.zaevorath.getY(), this.zaevorath.getZ());
            indicator.setDimensions(15.0f, 8.0f);
            indicator.setDuration(15);
            indicator.setColor(this.zaevorath.getShieldColorHex());
            indicator.setOwner(this.zaevorath);
            indicator.setOwnerBehavior(true, true);
            indicator.setFading(true, true);
            this.zaevorath.level().addFreshEntity(indicator);
        }
        if (animTick == 15) {
            this.zaevorath.setTimedRotationLock(90);
        }
        if (animTick == 33) {
            this.zaevorath.playSound((SoundEvent)LabSounds.ZAEVORATH_HEAD_SLAM.get(), 5.0f, 0.85f);
            ZaevorathAttackHelper.spawnHeadSlamDustClouds(this.zaevorath);
        }
        if (animTick == 36) {
            ZaevorathAttackHelper.spawnHeadSlamFlyingBlocks(this.zaevorath);
            TOScreenShakeEntity.createScreenShake(this.zaevorath.level(), this.zaevorath.position(), 64.0f, 0.045f, 10, 0, 5, false);
        }
    }

    private void handleHeadComboLogic(int animTick) {
        double interpolatedSide;
        float progress;
        if (animTick == 2) {
            this.zaevorath.level().playSound(null, BlockPos.containing((Position)this.zaevorath.position()), (SoundEvent)LabSounds.ZAEVORATH_SHORT_GROWL.get(), this.zaevorath.getSoundSource(), 5.0f, 1.0f);
        }
        if (animTick == 34) {
            this.zaevorath.playSound((SoundEvent)LabSounds.ZAEVORATH_HEAD_SWIPE.get(), 5.0f, 1.0f);
        }
        if (animTick == 40) {
            TOScreenShakeEntity.createScreenShake(this.zaevorath.level(), this.zaevorath.position(), 64.0f, 0.015f, 15, 0, 10, false);
        }
        if (animTick == 40) {
            ZaevorathAttackHelper.spawnHeadSwipeFlyingBlocks(this.zaevorath, 1);
        }
        if (animTick == 41) {
            ZaevorathAttackHelper.spawnHeadSwipeFlyingBlocks(this.zaevorath, 0);
        }
        if (animTick == 43) {
            ZaevorathAttackHelper.spawnHeadSwipeFlyingBlocks(this.zaevorath, -1);
        }
        if (animTick >= 37 && animTick <= 46) {
            progress = (float)(animTick - 37) / 9.0f;
            interpolatedSide = 8.0 - 16.0 * (double)progress;
            ZaevorathAttackHelper.spawnHeadSwipeSmokeTrailContinuous(this.zaevorath, interpolatedSide);
        }
        if (animTick == 43) {
            ZaevorathAttackHelper.spawnHeadSwipeFinalSmokeBurst(this.zaevorath, -1);
        }
        if (animTick == 61) {
            this.zaevorath.playSound((SoundEvent)LabSounds.ZAEVORATH_HEAD_SWIPE.get(), 5.0f, 1.25f);
        }
        if (animTick == 67) {
            TOScreenShakeEntity.createScreenShake(this.zaevorath.level(), this.zaevorath.position(), 64.0f, 0.015f, 15, 0, 10, false);
        }
        if (animTick == 67) {
            ZaevorathAttackHelper.spawnHeadSwipeFlyingBlocks(this.zaevorath, -1);
        }
        if (animTick == 68) {
            ZaevorathAttackHelper.spawnHeadSwipeFlyingBlocks(this.zaevorath, 0);
        }
        if (animTick == 70) {
            ZaevorathAttackHelper.spawnHeadSwipeFlyingBlocks(this.zaevorath, 1);
        }
        if (animTick >= 64 && animTick <= 73) {
            progress = (float)(animTick - 64) / 9.0f;
            interpolatedSide = -8.0 + 16.0 * (double)progress;
            ZaevorathAttackHelper.spawnHeadSwipeSmokeTrailContinuous(this.zaevorath, interpolatedSide);
        }
        if (animTick == 70) {
            ZaevorathAttackHelper.spawnHeadSwipeFinalSmokeBurst(this.zaevorath, 1);
        }
        if (animTick >= 85 && animTick <= 105 && this.zaevorath.getRandom().nextBoolean()) {
            int particleCount = this.zaevorath.getRandom().nextBoolean() ? 1 : 2;
            for (int i = 0; i < particleCount; ++i) {
                double angle = this.zaevorath.getRandom().nextDouble() * 2.0 * Math.PI;
                double distance = this.zaevorath.getRandom().nextDouble() * 10.0;
                double spawnX = this.zaevorath.getX() + Math.cos(angle) * distance;
                double spawnY = this.zaevorath.getY();
                double spawnZ = this.zaevorath.getZ() + Math.sin(angle) * distance;
                Vec3 eyePos = this.zaevorath.getEyePosition();
                Vector3f rgb = this.zaevorath.getShieldColorVector3f();
                int age = 8 + this.zaevorath.getRandom().nextInt(8);
                LabMessages.sendToPlayersTrackingEntity(this.zaevorath, new ClientboundSpawnChargingTrailParticle(rgb.x, rgb.y, rgb.z, age, true, false, 1.5f, true, spawnX, spawnY, spawnZ, eyePos.x, eyePos.y, eyePos.z));
            }
        }
        if (animTick == 100) {
            AttackIndicatorPathEntity indicator = new AttackIndicatorPathEntity((EntityType<? extends AttackIndicatorPathEntity>)((EntityType)LabEntities.ATTACK_INDICATOR_PATH.get()), this.zaevorath.level(), this.zaevorath.getYRot());
            indicator.setPos(this.zaevorath.getX(), this.zaevorath.getY(), this.zaevorath.getZ());
            indicator.setDimensions(15.0f, 8.0f);
            indicator.setDuration(15);
            indicator.setColor(this.zaevorath.getShieldColorHex());
            indicator.setOwner(this.zaevorath);
            indicator.setOwnerBehavior(true, true);
            indicator.setFading(true, true);
            this.zaevorath.level().addFreshEntity(indicator);
        }
        if (animTick == 100) {
            this.zaevorath.setTimedRotationLock(85);
        }
        if (animTick == 113) {
            this.zaevorath.playSound((SoundEvent)LabSounds.ZAEVORATH_HEAD_SLAM.get(), 5.0f, 0.85f);
            ZaevorathAttackHelper.spawnHeadSlamDustClouds(this.zaevorath);
        }
        if (animTick == 115) {
            ZaevorathAttackHelper.spawnHeadSlamFlyingBlocks(this.zaevorath);
            TOScreenShakeEntity.createScreenShake(this.zaevorath.level(), this.zaevorath.position(), 64.0f, 0.045f, 10, 0, 5, false);
        }
    }

    private void handleDevourLogic(int animTick) {
        Vec3 directionToBoss;
        LivingEntity targetMob;
        if (this.target == null || this.target.isDeadOrDying()) {
            return;
        }
        double pullStartDistance = 26.0;
        double pullEndDistance = 10.0;
        int pullStartTick = 15;
        int pullEndTick = 150;
        int roarTick = 162;
        int interruptWindowStart = 175;
        int interruptWindowDuration = 20;
        int holdPhaseEnd = 190;
        int hitFrame = 198;
        int totalDuration = 230;
        int devourEndSoundTick = 122;
        if (animTick >= 0 && animTick < 15) {
            double dx = this.target.getX() - this.zaevorath.getX();
            double dz = this.target.getZ() - this.zaevorath.getZ();
            float targetYaw = (float)(Mth.atan2((double)dz, (double)dx) * 57.29577951308232) - 90.0f;
            this.zaevorath.setYRot(targetYaw);
            this.zaevorath.setYHeadRot(targetYaw);
            this.zaevorath.yBodyRot = targetYaw;
            this.zaevorath.yBodyRotO = targetYaw;
            this.zaevorath.yRotO = targetYaw;
            this.zaevorath.yHeadRotO = targetYaw;
        }
        if (animTick == 2 && !(this.target instanceof Player)) {
            Player nearbyPlayer = this.zaevorath.findNearestValidPlayer();
            ZaevorathAttackHelper.clearZaevorathEntitiesInRange(this.zaevorath);
            if (nearbyPlayer != null) {
                this.zaevorath.setTarget((LivingEntity)nearbyPlayer);
                this.target = nearbyPlayer;
            }
        }
        if (animTick == 10) {
            this.zaevorath.setTimedMouthOpen(145);
            this.zaevorath.setTimedDevourActive(220);
        }
        if (animTick == 15) {
            LabMessages.sendGradientCinematicToRange(this.zaevorath, this.zaevorath.position(), 64.0f, 1.0f, 25, 110, 15);
            LabMessages.sendRadialBlurToRange(this.zaevorath, this.zaevorath.position(), 64.0f, 1.0f, 10, 40, 20, false);
        }
        if (animTick % 10 == 0 && animTick < 230) {
            this.target.addEffect(new MobEffectInstance((MobEffect)LabEffects.ZAEVORATH_DEVOUR.get(), 20, 0, false, false, false));
        }
        if (animTick == 15) {
            LivingEntity dz = this.target;
            if (dz instanceof ServerPlayer) {
                ServerPlayer serverPlayer = (ServerPlayer)dz;
                LabMessages.sendToPlayer(new ForceLookAtPacket(this.zaevorath.getId(), false, 2.0), serverPlayer);
            } else {
                dz = this.target;
                if (dz instanceof Mob) {
                    targetMob = (Mob)dz;
                    ((Mob)targetMob).setNoAi(true);
                    this.forceLookAtBossForMob(this.target, this.zaevorath, false);
                }
            }
            this.zaevorath.setTimedBreathCharge(135);
            this.zaevorath.playSound((SoundEvent)LabSounds.ZAEVORATH_DEVOUR_ROAR.get(), 2.5f, 1.0f);
            TOScreenShakeEntity.createScreenShake(this.zaevorath.level(), this.zaevorath.position(), 64.0f, 0.01f, 45, 5, 175, false);
        }
        if (animTick == 40) {
            targetMob = this.target;
            if (targetMob instanceof ServerPlayer) {
                ServerPlayer serverPlayer = (ServerPlayer)targetMob;
                LabMessages.sendToPlayer(new ForceLookAtPacket(this.zaevorath.getId(), false, 3.0), serverPlayer);
            } else {
                this.forceLookAtBossForMob(this.target, this.zaevorath, false);
            }
        }
        if (animTick >= 15 && animTick <= 150) {
            float pullProgress = (float)(animTick - 15) / 135.0f;
            double currentTargetDistance = 26.0 - 16.0 * (double)pullProgress;
            Vec3 bossPos = this.zaevorath.position().add(0.0, 2.0, 0.0);
            Vec3 targetPosFlat = new Vec3(this.target.getX(), bossPos.y, this.target.getZ());
            directionToBoss = bossPos.subtract(targetPosFlat).normalize();
            Vec3 targetPos = bossPos.subtract(directionToBoss.scale(currentTargetDistance));
            this.target.teleportTo(targetPos.x, targetPos.y, targetPos.z);
            this.target.setDeltaMovement(0.0, 0.0, 0.0);
            this.target.setOnGround(false);
            if (!this.zaevorath.level().isClientSide) {
                Vec3 targetCenter = this.target.position().add(0.0, (double)this.target.getBbHeight() * 0.5, 0.0);
                if (animTick % 20 == 0) {
                    LabMessages.sendImplosionBurstToRange(this.zaevorath.level(), targetCenter, 64.0, 4.0f, 5, this.zaevorath.getShieldColorHex());
                }
                if (animTick % 2 == 0) {
                    ZaevorathAttackHelper.spawnInwardChargingTrailSphere(this.zaevorath, targetCenter, 3, 0.5, 4.0, this.zaevorath.getShieldColorVector3f());
                }
            }
        }
        if (animTick >= 15 && animTick <= 150 && (animTick - 15) % 5 == 0) {
            LabMessages.sendBossMessageToRange(this.zaevorath, (Component)Component.translatable((String)"entity.traveloptics.message.zaevorath.devour_begun"), TravelopticsColors.rgbToARGB(this.zaevorath.getShieldColorHex(), 0.5f), 60, 32.0, false);
        }
        if (animTick == 122) {
            this.zaevorath.level().playSound(null, this.zaevorath.getX(), this.zaevorath.getY(), this.zaevorath.getZ(), (SoundEvent)LabSounds.ZAEVORATH_DEVOUR_END.get(), this.zaevorath.getSoundSource(), 2.5f, 1.0f);
        }
        if (animTick == 165) {
            this.zaevorath.setTimedLunarColor(20, 20);
        }
        if (animTick == 162) {
            this.zaevorath.setTimedRoaring(20, true);
            this.zaevorath.setTimedMouthOpen(20);
            if (!(this.target instanceof Player)) {
                this.forceLookAtBossForMob(this.target, this.zaevorath, true);
            }
        }
        if (animTick == 175) {
            this.zaevorath.setTimedDevourInterruptWindow(20);
        }
        if (animTick == 160) {
            LabMessages.sendLetterboxToRange(this.zaevorath, 33, 2, 5, 0.12f, 64.0);
            TOScreenShakeEntity.createScreenShake(this.zaevorath.level(), this.zaevorath.position(), 64.0f, 0.015f, 20, 5, 10, false);
            LabMessages.sendRadialBlurToRange(this.zaevorath, this.zaevorath.position(), 32.0f, 0.8f, 10, 20, 10, false);
        }
        if (animTick > 150 && animTick < 190) {
            Vec3 bossPos = this.zaevorath.position().add(0.0, 2.0, 0.0);
            Vec3 targetPosFlat = new Vec3(this.target.getX(), bossPos.y, this.target.getZ());
            Vec3 directionToBoss2 = bossPos.subtract(targetPosFlat).normalize();
            Vec3 holdPos = bossPos.subtract(directionToBoss2.scale(10.0));
            this.target.teleportTo(holdPos.x, holdPos.y, holdPos.z);
            this.target.setDeltaMovement(0.0, 0.0, 0.0);
            this.target.setOnGround(false);
            if (animTick == 151 && this.target instanceof ServerPlayer) {
                ServerPlayer serverPlayer = (ServerPlayer)this.target;
                LabMessages.sendToPlayer(new ForceLookAtPacket(this.zaevorath.getId(), true), serverPlayer);
            }
        }
        if (animTick == 198) {
            if (this.target == null || this.target.isDeadOrDying() || this.target.isRemoved()) {
                return;
            }
            double distanceSquared = this.zaevorath.distanceToSqr(this.target);
            if (distanceSquared <= 144.0) {
                TOScreenShakeEntity.createScreenShake(this.zaevorath.level(), this.zaevorath.position(), 64.0f, 0.04f, 8, 0, 5, false);
                Vec3 victimPos = this.target.position();
                Level level = this.zaevorath.level();
                MagicManager.spawnParticles((Level)level, (ParticleOptions)TravelopticsParticleHelper.BLOOD_FOG, (double)victimPos.x, (double)(this.zaevorath.getY() + 0.1), (double)victimPos.z, (int)30, (double)1.5, (double)0.0, (double)2.5, (double)0.1, (boolean)true);
                MagicManager.spawnParticles((Level)level, (ParticleOptions)ParticleHelper.BLOOD, (double)victimPos.x, (double)(victimPos.y + 0.5), (double)victimPos.z, (int)200, (double)0.3, (double)0.3, (double)0.3, (double)0.55, (boolean)false);
                this.zaevorath.incrementSuccessfulDevours();
                this.zaevorath.setHealth(this.zaevorath.getMaxHealth());
                this.zaevorath.healShield(this.zaevorath.getMaxShieldValue());
                if (this.target instanceof ServerPlayer) {
                    ServerPlayer serverPlayer = (ServerPlayer)this.target;
                    DamageSource devourSource = this.zaevorath.damageSources().mobAttack((LivingEntity)this.zaevorath);
                    TOGeneralUtils.forcePlayerDie(serverPlayer, devourSource);
                } else {
                    LivingEntity livingEntity = this.target;
                    if (livingEntity instanceof Mob) {
                        Mob targetMob2 = (Mob)livingEntity;
                        targetMob2.setNoAi(false);
                    }
                    TOGeneralUtils.forceDiscardEntity(this.target);
                }
            } else {
                LivingEntity livingEntity = this.target;
                if (livingEntity instanceof Mob) {
                    Mob targetMob3 = (Mob)livingEntity;
                    targetMob3.setNoAi(false);
                }
            }
            this.zaevorath.putDevourOnCooldown(false);
            this.nextAttack = AttackType.LASER_BREATH;
            this.queueCombo = null;
        }
    }

    private void handleTailStompLogic(int animTick) {
        ZaevorathTargetVelocityTracker.trackTargetMovement(this.zaevorath);
        Vec3 tailPos = this.getTailPosition();
        float radius = 30.0f;
        if (animTick == 5) {
            this.zaevorath.level().playSound(null, BlockPos.containing((Position)this.zaevorath.position()), (SoundEvent)LabSounds.ZAEVORATH_SHORT_GROWL_TENSE.get(), this.zaevorath.getSoundSource(), 6.0f, 1.0f);
        }
        if (animTick == 35) {
            this.zaevorath.level().playSound(null, BlockPos.containing((Position)this.zaevorath.position()), (SoundEvent)LabSounds.BOSS_ATTACK_WARNING.get(), this.zaevorath.getSoundSource(), 4.0f, 1.0f);
        }
        if (animTick == 35 || animTick == 59 || animTick == 85) {
            this.zaevorath.level().playSound(null, BlockPos.containing((Position)this.zaevorath.position()), (SoundEvent)LabSounds.ZAEVORATH_VERY_SHORT_GROWL.get(), this.zaevorath.getSoundSource(), 6.0f, 1.0f);
            AttackIndicatorRadiusEntity indicator = new AttackIndicatorRadiusEntity((EntityType<? extends AttackIndicatorRadiusEntity>)((EntityType)LabEntities.ATTACK_INDICATOR_RADIUS.get()), this.zaevorath.level());
            indicator.setPos(this.zaevorath.getX(), this.zaevorath.getY(), this.zaevorath.getZ());
            indicator.setRadius(radius);
            indicator.setDuration(15);
            indicator.setColor(this.zaevorath.getShieldColorHex());
            indicator.setReverse(true);
            indicator.setFading(true, true);
            this.zaevorath.level().addFreshEntity(indicator);
            MagicManager.spawnParticles((Level)this.zaevorath.level(), (ParticleOptions)new JumpIndicatorParticleOptions(5.0f, 10, 3, 4.0f), (double)this.zaevorath.getX(), (double)(this.zaevorath.getY() + 6.0), (double)this.zaevorath.getZ(), (int)1, (double)0.0, (double)0.0, (double)0.0, (double)0.0, (boolean)true);
        }
        if (animTick == 50 || animTick == 74 || animTick == 100) {
            MagicManager.spawnParticles((Level)this.zaevorath.level(), (ParticleOptions)new BlastwaveParticleOptions(this.zaevorath.getShieldColorVector3f(), radius), (double)this.zaevorath.getX(), (double)(this.zaevorath.getY() + (double)0.165f), (double)this.zaevorath.getZ(), (int)1, (double)0.0, (double)0.0, (double)0.0, (double)0.0, (boolean)true);
        }
        if (animTick == 52 || animTick == 76 || animTick == 102) {
            AABB checkBox = new AABB(this.zaevorath.getX() - (double)radius, this.zaevorath.getY() - 1.0, this.zaevorath.getZ() - (double)radius, this.zaevorath.getX() + (double)radius, this.zaevorath.getY() + 8.0, this.zaevorath.getZ() + (double)radius);
            var nearbyEntities = this.zaevorath.level().getEntitiesOfClass(LivingEntity.class, checkBox, entity -> entity != this.zaevorath && entity.isAlive());
            for (LivingEntity entity2 : nearbyEntities) {
                double heightDifference = entity2.getY() - this.zaevorath.getY();
                if (!(heightDifference < 0.45)) continue;
                float attackDamage = (float)(this.mob.getAttributeValue(Attributes.ATTACK_DAMAGE) * (double)this.currentAttack.damageMultiplier);
                float hpBasedDamage = entity2.getMaxHealth() * this.currentAttack.hpBasedDamage;
                entity2.hurt(this.mob.damageSources().mobAttack((LivingEntity)this.mob), this.zaevorath.getDevourScaledPostAttack(attackDamage + hpBasedDamage));
            }
            ZaevorathAttackHelper.spawnTailStompFlyingBlocksBurst(this.zaevorath, tailPos);
            ZaevorathAttackHelper.spawnTailStompDustClouds(this.zaevorath, tailPos);
            ZaevorathAttackHelper.spawnTailStompTremorBlockParticles(this.zaevorath, tailPos, radius);
            MagicManager.spawnParticles((Level)this.zaevorath.level(), (ParticleOptions)new BlastwaveParticleOptions(this.zaevorath.getShieldColorVector3f(), radius), (double)this.zaevorath.getX(), (double)(this.zaevorath.getY() + (double)0.165f), (double)this.zaevorath.getZ(), (int)1, (double)0.0, (double)0.0, (double)0.0, (double)0.0, (boolean)true);
            TOScreenShakeEntity.createScreenShake(this.zaevorath.level(), this.zaevorath.position(), 64.0f, 0.035f, 8, 0, 5, false);
            float stompPitch = animTick == 52 ? 1.0f : (animTick == 76 ? 1.2f : 0.8f);
            this.zaevorath.level().playSound(null, new BlockPos((int)tailPos.x, (int)tailPos.y, (int)tailPos.z), (SoundEvent)LabSounds.ZAEVORATH_STOMP.get(), this.zaevorath.getSoundSource(), 6.0f, stompPitch);
        }
        if (this.zaevorath.isAquaPhase() && (animTick == 52 || animTick == 57 || animTick == 62 || animTick == 67 || animTick == 76 || animTick == 81 || animTick == 86 || animTick == 91 || animTick == 102 || animTick == 107 || animTick == 112 || animTick == 117)) {
            ZaevorathAttackHelper.spawnHomingCatalyticBolt(this.zaevorath, this.target);
        }
        if (animTick == 102 && this.zaevorath.isFirePhase()) {
            ZaevorathAttackHelper.spawnTailStompCatalyticPortals(this.zaevorath, this.target);
            ZaevorathTargetVelocityTracker.clearHistory(this.zaevorath);
        }
    }

    private void handleMagmaStompLogic(int animTick) {
        Vec3 stompPos = this.zaevorath.position();
        float radius = 30.0f;
        if (animTick == 5) {
            this.zaevorath.level().playSound(null, BlockPos.containing((Position)this.zaevorath.position()), (SoundEvent)LabSounds.ZAEVORATH_SHORT_GROWL.get(), this.zaevorath.getSoundSource(), 6.0f, 1.0f);
        }
        if (animTick == 23) {
            AttackIndicatorRadiusEntity indicator = new AttackIndicatorRadiusEntity((EntityType<? extends AttackIndicatorRadiusEntity>)((EntityType)LabEntities.ATTACK_INDICATOR_RADIUS.get()), this.zaevorath.level());
            indicator.setPos(this.zaevorath.getX(), this.zaevorath.getY(), this.zaevorath.getZ());
            indicator.setRadius(radius);
            indicator.setDuration(15);
            indicator.setColor(this.zaevorath.getShieldColorHex());
            indicator.setReverse(true);
            indicator.setFading(true, true);
            this.zaevorath.level().addFreshEntity(indicator);
            this.zaevorath.level().playSound(null, BlockPos.containing((Position)this.zaevorath.position()), (SoundEvent)LabSounds.BOSS_ATTACK_WARNING.get(), this.zaevorath.getSoundSource(), 4.0f, 1.0f);
            MagicManager.spawnParticles((Level)this.zaevorath.level(), (ParticleOptions)new JumpIndicatorParticleOptions(5.0f, 6, 3, 5.0f), (double)this.zaevorath.getX(), (double)(this.zaevorath.getY() + 6.0), (double)this.zaevorath.getZ(), (int)1, (double)0.0, (double)0.0, (double)0.0, (double)0.0, (boolean)true);
        }
        if (animTick == 38) {
            MagicManager.spawnParticles((Level)this.zaevorath.level(), (ParticleOptions)new BlastwaveParticleOptions(this.zaevorath.getShieldColorVector3f(), radius), (double)this.zaevorath.getX(), (double)(this.zaevorath.getY() + (double)0.165f), (double)this.zaevorath.getZ(), (int)1, (double)0.0, (double)0.0, (double)0.0, (double)0.0, (boolean)true);
        }
        if (animTick == 40) {
            AABB checkBox = new AABB(this.zaevorath.getX() - (double)radius, this.zaevorath.getY() - 1.0, this.zaevorath.getZ() - (double)radius, this.zaevorath.getX() + (double)radius, this.zaevorath.getY() + 8.0, this.zaevorath.getZ() + (double)radius);
            var nearbyEntities = this.zaevorath.level().getEntitiesOfClass(LivingEntity.class, checkBox, entity -> entity != this.zaevorath && entity.isAlive());
            for (LivingEntity entity2 : nearbyEntities) {
                double heightDifference = entity2.getY() - this.zaevorath.getY();
                if (!(heightDifference < 0.45)) continue;
                float attackDamage = (float)(this.mob.getAttributeValue(Attributes.ATTACK_DAMAGE) * (double)this.currentAttack.damageMultiplier);
                float hpBasedDamage = entity2.getMaxHealth() * this.currentAttack.hpBasedDamage;
                entity2.hurt(this.mob.damageSources().mobAttack((LivingEntity)this.mob), this.zaevorath.getDevourScaledPostAttack(attackDamage + hpBasedDamage));
            }
            ZaevorathAttackHelper.spawnMagmaStompRockFan(this.zaevorath);
            ZaevorathAttackHelper.spawnMagmaStompSpikeCrescent(this.zaevorath);
            ZaevorathAttackHelper.spawnTailStompFlyingBlocksBurst(this.zaevorath, stompPos);
            ZaevorathAttackHelper.spawnTailStompDustClouds(this.zaevorath, stompPos);
            ZaevorathAttackHelper.spawnMagmaStompFireVisuals(this.zaevorath, stompPos);
            ZaevorathAttackHelper.spawnTailStompTremorBlockParticles(this.zaevorath, stompPos, radius);
            MagicManager.spawnParticles((Level)this.zaevorath.level(), (ParticleOptions)new BlastwaveParticleOptions(this.zaevorath.getShieldColorVector3f(), radius), (double)this.zaevorath.getX(), (double)(this.zaevorath.getY() + (double)0.165f), (double)this.zaevorath.getZ(), (int)1, (double)0.0, (double)0.0, (double)0.0, (double)0.0, (boolean)true);
            TOScreenShakeEntity.createScreenShake(this.zaevorath.level(), this.zaevorath.position(), 64.0f, 0.035f, 8, 0, 5, false);
            this.zaevorath.level().playSound(null, new BlockPos((int)stompPos.x, (int)stompPos.y, (int)stompPos.z), (SoundEvent)LabSounds.ZAEVORATH_STOMP.get(), this.zaevorath.getSoundSource(), 6.0f, 1.0f);
        }
    }

    private void handleLaserBreathLogic(int animTick) {
        Vec3 eyePos = this.zaevorath.getEyePosition();
        if (animTick == 7) {
            this.zaevorath.setTimedBreathCharge(33);
            this.zaevorath.setTimedMouthOpen(33);
            this.zaevorath.playSound((SoundEvent)LabSounds.ZAEVORATH_CHARGE_LASER.get(), 5.0f, 1.0f);
            TOScreenShakeEntity.createScreenShake(this.zaevorath.level(), this.zaevorath.position(), 64.0f, 0.008f, 15, 10, 10, false);
        }
        if (animTick == 30) {
            Vec3 spawnPos = eyePos.add(0.0, 0.0, 0.0);
            int laserDuration = 30;
            float yaw = (float)((double)(this.zaevorath.yHeadRot + 90.0f) * Math.PI / 180.0);
            float pitch = (float)((double)(-this.zaevorath.getXRot()) * Math.PI / 180.0);
            float scaledDamage = this.zaevorath.getDevourScaledPostAttack((float)(this.mob.getAttributeValue(Attributes.ATTACK_DAMAGE) * (double)this.currentAttack.damageMultiplier));
            float hpDamage = this.currentAttack.hpBasedDamage;
            CatalyticBeamEntity laserBeamEntity = new CatalyticBeamEntity((EntityType<? extends CatalyticBeamEntity>)((EntityType)LabEntities.CATALYTIC_BEAM.get()), this.zaevorath.level(), (LivingEntity)this.zaevorath, spawnPos.x, spawnPos.y, spawnPos.z, yaw, pitch, laserDuration, 90.0f, scaledDamage, hpDamage, this.zaevorath.getShieldElement().value);
            this.zaevorath.level().addFreshEntity(laserBeamEntity);
            ZaevorathAttackHelper.spawnLaserAimParticle(this.zaevorath);
        }
        if (animTick == 37) {
            this.zaevorath.level().playSound(null, eyePos.x, eyePos.y, eyePos.z, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.HOSTILE, 6.0f, 1.0f);
        }
        if (animTick >= 30 && animTick < 45) {
            Vec3 targetEyePos = this.target.getEyePosition();
            Vec3 bossEyePos = this.zaevorath.getEyePosition();
            double dx = targetEyePos.x - bossEyePos.x;
            double dy = targetEyePos.y - bossEyePos.y;
            double dz = targetEyePos.z - bossEyePos.z;
            double horizontalDist = Math.sqrt(dx * dx + dz * dz);
            float targetYaw = (float)(Mth.atan2((double)dz, (double)dx) * 57.29577951308232) - 90.0f;
            float targetPitch = (float)(-(Mth.atan2((double)dy, (double)horizontalDist) * 57.29577951308232));
            this.zaevorath.setYRot(targetYaw);
            this.zaevorath.setXRot(targetPitch);
            this.zaevorath.setYHeadRot(targetYaw);
            this.zaevorath.yBodyRot = targetYaw;
            this.zaevorath.yBodyRotO = targetYaw;
            this.zaevorath.yRotO = targetYaw;
            this.zaevorath.xRotO = targetPitch;
            this.zaevorath.yHeadRotO = targetYaw;
        }
        if (animTick == 40) {
            this.zaevorath.level().playSound(null, this.zaevorath.blockPosition(), (SoundEvent)LabSounds.ZAEVORATH_VERY_SHORT_GROWL.get(), this.zaevorath.getSoundSource(), 4.0f, 1.0f);
            TOScreenShakeEntity.createScreenShake(this.zaevorath.level(), this.zaevorath.position(), 64.0f, 0.01f, 5, 15, 5, false);
        }
        if (animTick == 45) {
            SoundEvent beamSound = switch (this.zaevorath.getShieldElement().value) {
                case 0 -> (SoundEvent)LabSounds.ZAEVORATH_CATALYTIC_BEAM_ROAR_NATURE.get();
                case 1 -> (SoundEvent)LabSounds.ZAEVORATH_CATALYTIC_BEAM_ROAR_FIRE.get();
                case 2 -> (SoundEvent)LabSounds.ZAEVORATH_CATALYTIC_BEAM_ROAR_AQUA.get();
                default -> (SoundEvent)LabSounds.ZAEVORATH_CATALYTIC_BEAM_ROAR_FIRE.get();
            };
            this.zaevorath.playSound(beamSound, 4.0f, 1.0f);
            this.zaevorath.setTimedRotationLock(40);
        }
        if (animTick == 50) {
            TOScreenShakeEntity.createScreenShake(this.zaevorath.level(), this.zaevorath.position(), 64.0f, 0.01f, 20, 0, 40, false);
        }
    }

    private void handleSweepingLaserBreathLogic(int animTick) {
        float yaw;
        Vec3 eyePos = this.zaevorath.getEyePosition();
        int beamSpawnTick = 30;
        int laserDuration = 30;
        int beamChargeTicks = 20;
        int sweepStartTick = 51;
        int sweepEndTick = 80;
        int aimLockTick = 46;
        float sweepArcDegrees = 120.0f;
        if (animTick == 7) {
            this.zaevorath.setTimedBreathCharge(33);
            this.zaevorath.setTimedMouthOpen(33);
            this.zaevorath.playSound((SoundEvent)LabSounds.ZAEVORATH_CHARGE_LASER.get(), 5.0f, 1.0f);
            TOScreenShakeEntity.createScreenShake(this.zaevorath.level(), this.zaevorath.position(), 64.0f, 0.008f, 15, 10, 10, false);
            LabMessages.sendImplosionBurstToRange(this.zaevorath.level(), this.zaevorath.position().add(0.0, (double)(this.zaevorath.getBbHeight() / 2.0f), 0.0), 64.0, 15.0f, 13, this.zaevorath.getShieldColorHex());
        }
        if (animTick == 30) {
            Vec3 spawnPos = eyePos.add(0.0, 0.0, 0.0);
            yaw = (float)((double)(this.zaevorath.yHeadRot + 90.0f) * Math.PI / 180.0);
            float pitch = (float)((double)(-this.zaevorath.getXRot()) * Math.PI / 180.0);
            float scaledDamage = this.zaevorath.getDevourScaledPostAttack((float)(this.mob.getAttributeValue(Attributes.ATTACK_DAMAGE) * (double)this.currentAttack.damageMultiplier));
            float hpDamage = this.currentAttack.hpBasedDamage;
            CatalyticEruptionBeamEntity laserBeamEntity = new CatalyticEruptionBeamEntity((EntityType<? extends CatalyticEruptionBeamEntity>)((EntityType)LabEntities.CATALYTIC_ERUPTION_BEAM.get()), this.zaevorath.level(), (LivingEntity)this.zaevorath, spawnPos.x, spawnPos.y, spawnPos.z, yaw, pitch, 30, 90.0f, scaledDamage, hpDamage, this.zaevorath.getShieldElement().value, 200);
            this.zaevorath.level().addFreshEntity(laserBeamEntity);
            ZaevorathAttackHelper.spawnLaserAimParticle(this.zaevorath);
        }
        if (animTick == 37) {
            this.zaevorath.level().playSound(null, eyePos.x, eyePos.y, eyePos.z, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.HOSTILE, 6.0f, 1.0f);
        }
        if (animTick == 40) {
            this.zaevorath.level().playSound(null, this.zaevorath.blockPosition(), (SoundEvent)LabSounds.ZAEVORATH_VERY_SHORT_GROWL.get(), this.zaevorath.getSoundSource(), 4.0f, 1.0f);
            TOScreenShakeEntity.createScreenShake(this.zaevorath.level(), this.zaevorath.position(), 64.0f, 0.01f, 5, 15, 5, false);
        }
        if (animTick == 45) {
            SoundEvent beamSound = switch (this.zaevorath.getShieldElement().value) {
                case 0 -> (SoundEvent)LabSounds.ZAEVORATH_CATALYTIC_BEAM_ROAR_NATURE.get();
                case 1 -> (SoundEvent)LabSounds.ZAEVORATH_CATALYTIC_BEAM_ROAR_FIRE.get();
                case 2 -> (SoundEvent)LabSounds.ZAEVORATH_CATALYTIC_BEAM_ROAR_AQUA.get();
                default -> (SoundEvent)LabSounds.ZAEVORATH_CATALYTIC_BEAM_ROAR_FIRE.get();
            };
            this.zaevorath.playSound(beamSound, 4.0f, 1.0f);
        }
        if (animTick == 46) {
            this.captureSweepArc(120.0f);
        }
        if (animTick > 46 && animTick < 51) {
            float windUp = (float)(animTick - 46) / 5.0f;
            yaw = this.sweepWindUpYaw + Mth.wrapDegrees((float)(this.sweepStartYaw - this.sweepWindUpYaw)) * windUp;
            this.setLaserRotation(yaw, this.pitchToTarget(), false);
        }
        if (animTick >= 51 && animTick <= 80) {
            float progress = (float)(animTick - 51) / 29.0f;
            this.setLaserRotation(Mth.lerp((float)progress, (float)this.sweepStartYaw, (float)this.sweepEndYaw), this.pitchToTarget(), false);
        }
        if (animTick == 50) {
            TOScreenShakeEntity.createScreenShake(this.zaevorath.level(), this.zaevorath.position(), 64.0f, 0.01f, 20, 0, 40, false);
        }
    }

    private void handleDelugeBeneathTheHeavensLogic(int animTick) {
        Vec3 eyePos = this.zaevorath.getEyePosition();
        if (animTick == 7) {
            this.zaevorath.setTimedBreathCharge(33);
            this.zaevorath.setTimedMouthOpen(33);
            this.zaevorath.playSound((SoundEvent)LabSounds.ZAEVORATH_CHARGE_LASER.get(), 5.0f, 1.0f);
            TOScreenShakeEntity.createScreenShake(this.zaevorath.level(), this.zaevorath.position(), 64.0f, 0.008f, 15, 10, 10, false);
            LabMessages.sendImplosionBurstToRange(this.zaevorath.level(), this.zaevorath.position().add(0.0, (double)(this.zaevorath.getBbHeight() / 2.0f), 0.0), 64.0, 15.0f, 13, this.zaevorath.getShieldColorHex());
        }
        if (animTick == 30) {
            float yaw = (float)((double)(this.zaevorath.yHeadRot + 90.0f) * Math.PI / 180.0);
            float pitch = (float)((double)(-this.zaevorath.getXRot()) * Math.PI / 180.0);
            float damage = (float)(this.mob.getAttributeValue(Attributes.ATTACK_DAMAGE) * (double)this.currentAttack.damageMultiplier);
            float hpDamage = this.currentAttack.hpBasedDamage;
            AquaQuakeBeamEntity beam = new AquaQuakeBeamEntity((EntityType<? extends AquaQuakeBeamEntity>)((EntityType)LabEntities.AQUA_QUAKE_BEAM.get()), this.zaevorath.level(), (LivingEntity)this.zaevorath, eyePos.x, eyePos.y, eyePos.z, yaw, pitch, 30, 90.0f, this.zaevorath.getDevourScaledPostAttack(damage), this.zaevorath.getDevourScaledPostAttack(hpDamage));
            this.zaevorath.level().addFreshEntity(beam);
            ZaevorathAttackHelper.spawnLaserAimParticle(this.zaevorath);
        }
        if (animTick == 32) {
            this.zaevorath.level().playSound(null, this.zaevorath.blockPosition(), (SoundEvent)LabSounds.ZAEVORATH_SHORT_GROWL.get(), this.zaevorath.getSoundSource(), 5.0f, 1.0f);
        }
        if (animTick == 37) {
            this.zaevorath.level().playSound(null, eyePos.x, eyePos.y, eyePos.z, SoundEvents.EXPERIENCE_ORB_PICKUP, this.zaevorath.getSoundSource(), 6.0f, 1.0f);
        }
        if (animTick >= 30 && animTick < 50) {
            float tiltProgress = (float)(animTick - 30) / 20.0f;
            tiltProgress *= tiltProgress;
            float currentPitch = Mth.lerp((float)tiltProgress, (float)this.zaevorath.getXRot(), (float)-80.0f);
            float lockedYaw = this.zaevorath.yHeadRot;
            this.zaevorath.setYRot(lockedYaw);
            this.zaevorath.setXRot(currentPitch);
            this.zaevorath.setYHeadRot(lockedYaw);
            this.zaevorath.yBodyRot = lockedYaw;
            this.zaevorath.yBodyRotO = lockedYaw;
            this.zaevorath.yRotO = lockedYaw;
            this.zaevorath.xRotO = currentPitch;
            this.zaevorath.yHeadRotO = lockedYaw;
        }
        if (animTick == 42) {
            LabMessages.sendLetterboxToRange(this.zaevorath, 33, 2, 5, 0.12f, 64.0);
        }
        if (animTick == 45) {
            this.zaevorath.playSound((SoundEvent)LabSounds.ZAEVORATH_CATALYTIC_BEAM_NOROAR_AQUA.get(), 4.0f, 1.0f);
        }
        if (animTick >= 50 && animTick <= 80) {
            float lockedYaw = this.zaevorath.yHeadRot;
            this.zaevorath.setYRot(lockedYaw);
            this.zaevorath.setXRot(-80.0f);
            this.zaevorath.setYHeadRot(lockedYaw);
            this.zaevorath.yBodyRot = lockedYaw;
            this.zaevorath.yBodyRotO = lockedYaw;
            this.zaevorath.yRotO = lockedYaw;
            this.zaevorath.xRotO = -80.0f;
            this.zaevorath.yHeadRotO = lockedYaw;
        }
        if (animTick == 50) {
            TOScreenShakeEntity.createScreenShake(this.zaevorath.level(), this.zaevorath.position(), 64.0f, 0.01f, 20, 0, 40, false);
        }
        if (animTick == 75) {
            MagicManager.spawnParticles((Level)this.zaevorath.level(), (ParticleOptions)new AnimatedStarLunaParticleOptions(12.5f, 5), (double)this.zaevorath.getX(), (double)(this.zaevorath.getY() + 15.0), (double)this.zaevorath.getZ(), (int)1, (double)0.0, (double)0.0, (double)0.0, (double)0.0, (boolean)true);
        }
        if (animTick == 80) {
            ZaevorathAttackHelper.spawnDelugeBlockBlast(this.zaevorath);
            ZaevorathAttackHelper.spawnDelugeRainFields(this.zaevorath);
            TOScreenShakeEntity.createScreenShake(this.zaevorath.level(), this.zaevorath.position(), 64.0f, 0.035f, 8, 0, 5, false);
            LabMessages.sendExplosionBurstToRange(this.zaevorath.level(), this.zaevorath.position().add(0.0, 21.0, 0.0), 64.0, 20.0f, 10, this.zaevorath.getShieldColorHex(), true, 30.0f, this.zaevorath.getShieldColorHex());
            this.zaevorath.level().playSound(null, this.zaevorath.getX(), this.zaevorath.getY() + 20.0, this.zaevorath.getZ(), (SoundEvent)LabSounds.ZAEVORATH_HEAD_SLAM.get(), this.zaevorath.getSoundSource(), 4.0f, 0.85f);
            this.zaevorath.level().playSound(null, this.zaevorath.getX(), this.zaevorath.getY() + 20.0, this.zaevorath.getZ(), SoundEvents.GENERIC_EXPLODE, this.zaevorath.getSoundSource(), 2.5f, 0.9f);
        }
        if (animTick >= 81 && animTick <= 95) {
            float resetProgress = (float)(animTick - 81) / 14.0f;
            resetProgress = 1.0f - (1.0f - resetProgress) * (1.0f - resetProgress);
            float targetPitch = 0.0f;
            float targetYaw = this.zaevorath.yHeadRot;
            if (this.target != null && !this.target.isDeadOrDying()) {
                Vec3 bossEyePos = this.zaevorath.getEyePosition();
                Vec3 targetEyePos = this.target.getEyePosition();
                double dx = targetEyePos.x - bossEyePos.x;
                double dy = targetEyePos.y - bossEyePos.y;
                double dz = targetEyePos.z - bossEyePos.z;
                double horizontalDist = Math.sqrt(dx * dx + dz * dz);
                targetPitch = (float)(-(Mth.atan2((double)dy, (double)horizontalDist) * 57.29577951308232));
                targetYaw = (float)(Mth.atan2((double)dz, (double)dx) * 57.29577951308232) - 90.0f;
            }
            float currentPitch = Mth.lerp((float)resetProgress, (float)-80.0f, (float)targetPitch);
            float currentYaw = this.zaevorath.yHeadRot;
            this.zaevorath.setYRot(currentYaw);
            this.zaevorath.setXRot(currentPitch);
            this.zaevorath.setYHeadRot(currentYaw);
            this.zaevorath.yBodyRot = currentYaw;
            this.zaevorath.yBodyRotO = currentYaw;
            this.zaevorath.yRotO = currentYaw;
            this.zaevorath.xRotO = currentPitch;
            this.zaevorath.yHeadRotO = currentYaw;
        }
    }

    private void handleCatalyticStrikeLogic(int animTick) {
        ZaevorathTargetVelocityTracker.trackTargetMovement(this.zaevorath);
        int stage1End = 61;
        int stage2End = 110;
        float radius = 32.0f;
        if (animTick == 1) {
            LabMessages.sendRadialBlurToRange(this.zaevorath, this.zaevorath.position(), 64.0f, 0.7f, 20, 155, 20, false);
            this.zaevorath.playSound((SoundEvent)LabSounds.ZAEVORATH_CATALYTIC_STRIKE_SEQUENCE.get(), 5.0f, 1.0f);
        }
        if (animTick == 30) {
            this.zaevorath.setTimedRotationLock(150);
        }
        if (animTick == 50 || animTick == 70 || animTick == 90 || animTick == 110 || animTick == 130 || animTick == 150 || animTick == 170) {
            ZaevorathAttackHelper.spawnCatalyticStrike(this.zaevorath, this.target);
        }
        if (animTick >= 10 && animTick <= stage1End && animTick % 5 == 0) {
            ZaevorathAttackHelper.spawnRandomCatalyticStrike(this.zaevorath);
        } else if (animTick > stage1End && animTick <= stage2End && animTick % 3 == 0) {
            ZaevorathAttackHelper.spawnRandomCatalyticStrike(this.zaevorath);
        } else if (animTick > stage2End && animTick <= 170 && animTick % 2 == 0) {
            ZaevorathAttackHelper.spawnRandomCatalyticStrike(this.zaevorath);
        }
        if (animTick == 10) {
            this.zaevorath.setTimedRoaring(165, true);
            this.zaevorath.setTimedMouthOpen(165);
            TOScreenShakeEntity.createScreenShake(this.zaevorath.level(), this.zaevorath.position(), 64.0f, 0.007f, stage1End - 10, 10, 10, false);
            ZaevorathAttackHelper.spawnCatalyticStrike(this.zaevorath, this.target);
        }
        if (animTick == stage1End) {
            TOScreenShakeEntity.createScreenShake(this.zaevorath.level(), this.zaevorath.position(), 64.0f, 0.008f, stage2End - stage1End, 10, 10, false);
            MagicManager.spawnParticles((Level)this.zaevorath.level(), (ParticleOptions)new BlastwaveParticleOptions(this.zaevorath.getShieldColorVector3f(), radius), (double)this.zaevorath.getX(), (double)(this.zaevorath.getY() + (double)0.165f), (double)this.zaevorath.getZ(), (int)1, (double)0.0, (double)0.0, (double)0.0, (double)0.0, (boolean)true);
        }
        if (animTick == stage1End + 2) {
            MagicManager.spawnParticles((Level)this.zaevorath.level(), (ParticleOptions)new BlastwaveParticleOptions(this.zaevorath.getShieldColorVector3f(), radius), (double)this.zaevorath.getX(), (double)(this.zaevorath.getY() + (double)0.165f), (double)this.zaevorath.getZ(), (int)1, (double)0.0, (double)0.0, (double)0.0, (double)0.0, (boolean)true);
        }
        if (animTick == stage2End) {
            TOScreenShakeEntity.createScreenShake(this.zaevorath.level(), this.zaevorath.position(), 64.0f, 0.009f, 170 - stage2End, 10, 30, false);
            MagicManager.spawnParticles((Level)this.zaevorath.level(), (ParticleOptions)new BlastwaveParticleOptions(this.zaevorath.getShieldColorVector3f(), radius), (double)this.zaevorath.getX(), (double)(this.zaevorath.getY() + (double)0.165f), (double)this.zaevorath.getZ(), (int)1, (double)0.0, (double)0.0, (double)0.0, (double)0.0, (boolean)true);
        }
        if (animTick == stage2End + 2) {
            MagicManager.spawnParticles((Level)this.zaevorath.level(), (ParticleOptions)new BlastwaveParticleOptions(this.zaevorath.getShieldColorVector3f(), radius), (double)this.zaevorath.getX(), (double)(this.zaevorath.getY() + (double)0.165f), (double)this.zaevorath.getZ(), (int)1, (double)0.0, (double)0.0, (double)0.0, (double)0.0, (boolean)true);
        }
        if (animTick >= 10 && animTick <= 170) {
            int chargeCount = animTick <= stage1End ? 1 : (animTick <= stage2End ? 2 : 3);
            Vec3 center = this.zaevorath.position().add(0.0, (double)this.zaevorath.getBbHeight() * 0.5, 0.0);
            ZaevorathAttackHelper.spawnInwardChargingTrailSphere(this.zaevorath, center, chargeCount, 7.0, 18.0, this.zaevorath.getShieldColorVector3f());
            ZaevorathAttackHelper.spawnFallingBlockSingle(this.zaevorath);
            if (animTick % 8 == 0) {
                MagicManager.spawnParticles((Level)this.zaevorath.level(), (ParticleOptions)new BlastwaveParticleOptions(this.zaevorath.getShieldColorVector3f(), 24.0f), (double)this.zaevorath.getX(), (double)(this.zaevorath.getY() + (double)0.165f), (double)this.zaevorath.getZ(), (int)1, (double)0.0, (double)0.0, (double)0.0, (double)0.0, (boolean)true);
            }
        }
        if (animTick == 194) {
            ZaevorathTargetVelocityTracker.clearHistory(this.zaevorath);
        }
    }

    private void handleShootCatalyticBoltLogic(int animTick) {
        ZaevorathTargetVelocityTracker.trackTargetMovement(this.zaevorath);
        if (animTick == 1) {
            TOScreenShakeEntity.createScreenShake(this.zaevorath.level(), this.zaevorath.position(), 64.0f, 0.008f, 30, 10, 10, false);
        }
        if (animTick == 5) {
            this.zaevorath.setTimedRoaring(35, false);
            this.zaevorath.setTimedMouthOpen(35);
            this.zaevorath.playSound((SoundEvent)LabSounds.ZAEVORATH_SHORT_ROAR.get(), 4.0f, 1.0f);
        }
        if (animTick >= 15 && animTick <= 40 && animTick % 4 == 1) {
            ZaevorathAttackHelper.spawnHomingCatalyticBolt(this.zaevorath, this.target);
        }
        if (animTick == 50) {
            ZaevorathTargetVelocityTracker.clearHistory(this.zaevorath);
        }
    }

    private void handleBurrowedStrikeLogic(int animTick) {
        int boltFrequency;
        if (animTick >= 0 && animTick <= 240) {
            ZaevorathTargetVelocityTracker.trackTargetMovement(this.zaevorath);
        }
        if (animTick == 1) {
            this.zaevorath.playSound((SoundEvent)LabSounds.ZAEVORATH_SHORT_ROAR_2.get(), 6.0f, 1.2f);
            TOScreenShakeEntity.createScreenShake(this.zaevorath.level(), this.zaevorath.position(), 64.0f, 0.015f, 45, 15, 10, false);
        }
        if (animTick == 10) {
            this.zaevorath.setTimedRoaring(42, true);
            this.zaevorath.setTimedMouthOpen(42);
            LabMessages.sendRadialBlurToRange(this.zaevorath, this.zaevorath.position(), 64.0f, 0.7f, 5, 20, 15, false);
        }
        if (animTick >= 10 && animTick <= 40) {
            ZaevorathAttackHelper.spawnChargingTrailSphere(this.zaevorath, 1, 7.0, 15.0);
        }
        if (animTick >= 45 && animTick <= 280 && (animTick - 45) % 60 == 0) {
            TOScreenShakeEntity.createScreenShake(this.zaevorath.level(), this.zaevorath.position(), 64.0f, 0.008f, 61, 0, 0, false);
        }
        if (animTick == 25) {
            this.zaevorath.level().playSound(null, BlockPos.containing((Position)this.zaevorath.position()), (SoundEvent)LabSounds.ZAEVORATH_BURROW_STRIKE_LOOP.get(), this.zaevorath.getSoundSource(), 6.0f, 1.0f);
        }
        if (animTick == 48) {
            this.zaevorath.playSound((SoundEvent)LabSounds.SPECTRAL_BLINK_SUCCESS.get(), 4.0f, 1.0f);
            TOScreenShakeEntity.createScreenShake(this.zaevorath.level(), this.zaevorath.position(), 64.0f, 0.02f, 10, 0, 5, false);
            ZaevorathAttackHelper.spawnInvisParticles(this.zaevorath);
            LabMessages.sendExplosionBurstToRange(this.zaevorath.level(), this.zaevorath.position(), 64.0, 15.0f, 12, this.zaevorath.getShieldColorHex(), true, 20.0f, this.zaevorath.getShieldColorHex());
            this.zaevorath.setTimedOnlyHeadDamage(237);
        }
        if (animTick >= 50 && animTick <= 240 && (animTick - 50) % 35 == 0) {
            ZaevorathAttackHelper.spawnBurrowedHead(this.zaevorath, this.target);
        }
        double heightDifference = this.target != null ? this.target.getY() - this.zaevorath.getY() : 0.0;
        boolean isFlying = heightDifference > 4.5;
        int n = boltFrequency = isFlying ? 4 : 8;
        if (animTick >= 50 && animTick <= 240 && (animTick - 50) % boltFrequency == 0) {
            ZaevorathAttackHelper.spawnBurrowedStrikeBolt(this.zaevorath, this.target);
        }
        if (animTick >= 48 && animTick <= 285 && (animTick - 48) % 1 == 0) {
            ZaevorathAttackHelper.spawnFallingBlockSingle(this.zaevorath);
            ZaevorathAttackHelper.spawnBurrowEarthquakeParticles(this.zaevorath);
        }
        if (animTick == 285) {
            this.zaevorath.playSound((SoundEvent)LabSounds.SPECTRAL_BLINK_SUCCESS.get(), 4.0f, 0.8f);
            TOScreenShakeEntity.createScreenShake(this.zaevorath.level(), this.zaevorath.position(), 64.0f, 0.02f, 10, 0, 25, false);
            ZaevorathAttackHelper.spawnInvisParticles(this.zaevorath);
        }
        if (animTick == 299) {
            ZaevorathTargetVelocityTracker.clearHistory(this.zaevorath);
        }
    }

    private void handleDescentOfDecayLogic(int animTick) {
        LivingEntity target = this.target;
        if (animTick >= 1 && animTick <= 85 && animTick % 2 == 0) {
            ZaevorathDescentOfDecayAnimatedParticle.descentChargeAnimation(this.zaevorath, animTick);
        }
        if (animTick == 1) {
            EndPortalVisualEntity portal = new EndPortalVisualEntity((EntityType<? extends EndPortalVisualEntity>)((EntityType)LabEntities.END_PORTAL_VISUAL.get()), this.zaevorath.level());
            portal.setPos(this.zaevorath.getX(), this.zaevorath.getY() + 21.0, this.zaevorath.getZ());
            portal.setRadius(26.0f);
            portal.setDuration(130);
            portal.setColor(this.zaevorath.getShieldColorHex());
            portal.setOwner(this.zaevorath);
            this.zaevorath.level().addFreshEntity(portal);
            LabMessages.sendChromaticAberrationToRange(this.zaevorath, this.zaevorath.position(), 48.0f, 1.2f, 50, 20, 40, true);
            TOScreenShakeEntity.createScreenShake(this.zaevorath.level(), this.zaevorath.position(), 64.0f, 0.025f, 8, 0, 5, false);
            this.zaevorath.level().playSound(null, this.zaevorath.getX(), this.zaevorath.getY() + 21.0, this.zaevorath.getZ(), SoundEvents.END_PORTAL_SPAWN, this.zaevorath.getSoundSource(), 4.0f, 1.0f);
        }
        if (animTick == 10 && !this.zaevorath.hasShownMiniUltimateWarning()) {
            LabMessages.sendBossMessageToRange(this.zaevorath, (Component)Component.translatable((String)"entity.traveloptics.message.zaevorath.channeling_descent_of_decay"), TravelopticsColors.rgbToARGB(this.zaevorath.getShieldColorHex(), 0.5f), 120, 32.0, false);
        }
        if (animTick == 18) {
            TOScreenShakeEntity.createScreenShake(this.zaevorath.level(), this.zaevorath.position(), 64.0f, 0.015f, 30, 15, 15, false);
            LabMessages.sendRadialBlurToRange(this.zaevorath, this.zaevorath.position(), 64.0f, 1.0f, 15, 30, 15, false);
        }
        if (animTick == 20) {
            this.zaevorath.setTimedRoaring(50, true);
            this.zaevorath.setTimedMouthOpen(70);
            this.zaevorath.playSound((SoundEvent)LabSounds.ZAEVORATH_LONG_ROAR_2.get(), 4.0f, 1.0f);
        }
        if (animTick == 65 && target != null && target.isAlive()) {
            Vec3 bossPos = this.zaevorath.position();
            Vec3 targetPos = target.position();
            double x = targetPos.x;
            double y = bossPos.y;
            double z = targetPos.z;
            double dx = x - bossPos.x;
            double dz = z - bossPos.z;
            float yRotOutward = (float)(Math.atan2(dz, dx) * 57.29577951308232) - 90.0f;
            float treeRadius = 18.0f;
            float scaledDamage = this.zaevorath.getDevourScaledPostAttack((float)this.zaevorath.getAttributeValue(Attributes.ATTACK_DAMAGE) * 1.5f);
            float hpDamage = 1.0f;
            RadioactiveTreeEntity tree = new RadioactiveTreeEntity(this.zaevorath.level(), (LivingEntity)this.zaevorath, x, y, z, yRotOutward, this.zaevorath.getDevourScaledPostAttack(scaledDamage), this.zaevorath.getDevourScaledPostAttack(hpDamage), treeRadius);
            this.zaevorath.level().addFreshEntity(tree);
            this.zaevorath.level().playSound(null, this.zaevorath.getX(), this.zaevorath.getY(), this.zaevorath.getZ(), (SoundEvent)LabSounds.ZAEVORATH_VERY_SHORT_GROWL.get(), SoundSource.HOSTILE, 4.0f, 1.0f);
        }
        if (animTick == 90) {
            this.zaevorath.putMiniUltimateOnCooldown();
        }
    }

    private void handleReappearanceOfRuinLogic(int animTick) {
        if (animTick == 1) {
            this.zaevorath.playSound((SoundEvent)LabSounds.ZAEVORATH_LONG_ROAR.get(), 4.0f, 1.0f);
            TOScreenShakeEntity.createScreenShake(this.zaevorath.level(), this.zaevorath.position(), 64.0f, 0.01f, 45, 15, 10, false);
        }
        if (animTick == 10) {
            this.zaevorath.setTimedRoaring(35, true);
            this.zaevorath.setTimedMouthOpen(40);
            LabMessages.sendRadialBlurToRange(this.zaevorath, this.zaevorath.position(), 64.0f, 1.0f, 5, 20, 15, false);
            if (!this.zaevorath.hasShownMiniUltimateWarning()) {
                LabMessages.sendBossMessageToRange(this.zaevorath, (Component)Component.translatable((String)"entity.traveloptics.message.zaevorath.channeling_reappearance_of_ruin"), TravelopticsColors.rgbToARGB(this.zaevorath.getShieldColorHex(), 0.5f), 120, 32.0, false);
            }
        }
        if (animTick == 35) {
            if (!this.zaevorath.level().isClientSide) {
                EndPortalVisualEntity portal = new EndPortalVisualEntity((EntityType<? extends EndPortalVisualEntity>)((EntityType)LabEntities.END_PORTAL_VISUAL.get()), this.zaevorath.level());
                portal.setPos(this.zaevorath.getX(), this.zaevorath.getY() + 21.0, this.zaevorath.getZ());
                portal.setRadius(26.0f);
                portal.setDuration(90);
                portal.setColor(this.zaevorath.getShieldColorHex());
                portal.setOwner(this.zaevorath);
                this.zaevorath.level().addFreshEntity(portal);
                LabMessages.sendHeatHazeToRange(this.zaevorath, this.zaevorath.position(), 32.0f, 1.0f, 20, 20, 20, false);
            }
            this.zaevorath.level().playSound(null, this.zaevorath.getX(), this.zaevorath.getY() + 21.0, this.zaevorath.getZ(), SoundEvents.END_PORTAL_SPAWN, this.zaevorath.getSoundSource(), 4.0f, 1.0f);
        }
        if (animTick == 44) {
            this.zaevorath.playSound((SoundEvent)LabSounds.SPECTRAL_BLINK_SUCCESS.get(), 4.0f, 1.0f);
            TOScreenShakeEntity.createScreenShake(this.zaevorath.level(), this.zaevorath.position(), 64.0f, 0.01f, 5, 0, 2, false);
            ZaevorathAttackHelper.spawnInvisParticles(this.zaevorath);
            LabMessages.sendExplosionBurstToRange(this.zaevorath.level(), this.zaevorath.position(), 64.0, 15.0f, 12, this.zaevorath.getShieldColorHex(), true, 20.0f, this.zaevorath.getShieldColorHex());
            LabMessages.sendLetterboxToRange(this.zaevorath, 20, 15, 5, 0.12f, 64.0);
        }
        if (animTick == 50) {
            ZaevorathAttackHelper.spawnEruptionRing(this.zaevorath);
        }
        if (animTick == 55) {
            ZaevorathAttackHelper.spawnEruptionLineArms(this.zaevorath, 0.0, 90.0, 180.0, 270.0);
        }
        if (animTick == 57) {
            ZaevorathAttackHelper.spawnEruptionLineArms(this.zaevorath, 45.0, 135.0, 225.0, 315.0);
        }
        if (animTick == 60) {
            ZaevorathAttackHelper.spawnEruptionLineArms(this.zaevorath, 22.5, 67.5, 112.5, 157.5, 202.5, 247.5, 292.5, 337.5);
        }
        if (animTick == 65) {
            AttackIndicatorRadiusEntity outerIndicator = new AttackIndicatorRadiusEntity((EntityType<? extends AttackIndicatorRadiusEntity>)((EntityType)LabEntities.ATTACK_INDICATOR_RADIUS.get()), this.zaevorath.level());
            outerIndicator.setPos(this.zaevorath.getX(), this.zaevorath.getY(), this.zaevorath.getZ());
            outerIndicator.setRadius(26.0f);
            outerIndicator.setDuration(15);
            outerIndicator.setColor(this.zaevorath.getShieldColorHex());
            outerIndicator.setFading(true, true);
            this.zaevorath.level().addFreshEntity(outerIndicator);
            this.zaevorath.level().playSound(null, BlockPos.containing((Position)this.zaevorath.position()), (SoundEvent)LabSounds.BOSS_ATTACK_WARNING.get(), this.zaevorath.getSoundSource(), 4.0f, 1.0f);
            MagicManager.spawnParticles((Level)this.zaevorath.level(), (ParticleOptions)new JumpIndicatorPurpleParticleOptions(7.5f, 8, 3, 6.0f), (double)this.zaevorath.getX(), (double)(this.zaevorath.getY() + 7.5), (double)this.zaevorath.getZ(), (int)1, (double)0.0, (double)0.0, (double)0.0, (double)0.0, (boolean)true);
        }
        if (animTick == 75) {
            LabMessages.sendImpactFrameToRange(this.zaevorath, 64.0f, TravelopticsImpactFramePresets.sequence(TravelopticsImpactFramePresets.FIRE_SHADOWS, TravelopticsImpactFramePresets.FIRE_TONES));
            MagicManager.spawnParticles((Level)this.zaevorath.level(), (ParticleOptions)new AnimatedStarFireParticleOptions(12.5f, 5), (double)this.zaevorath.getX(), (double)(this.zaevorath.getY() + 9.0), (double)this.zaevorath.getZ(), (int)1, (double)0.0, (double)0.0, (double)0.0, (double)0.0, (boolean)true);
        }
        if (animTick == 81) {
            MagicManager.spawnParticles((Level)this.zaevorath.level(), (ParticleOptions)new BlastwaveParticleOptions(this.zaevorath.getShieldColorVector3f(), 26.0f), (double)this.zaevorath.getX(), (double)(this.zaevorath.getY() + (double)0.165f), (double)this.zaevorath.getZ(), (int)1, (double)0.0, (double)0.0, (double)0.0, (double)0.0, (boolean)true);
        }
        if (animTick == 83) {
            this.zaevorath.playSound((SoundEvent)LabSounds.ZAEVORATH_CATALYTIC_BLAST_FIRE.get(), 6.0f, 1.0f);
            TOScreenShakeEntity.createScreenShake(this.zaevorath.level(), this.zaevorath.position(), 64.0f, 0.045f, 8, 0, 2, false);
            ZaevorathAttackHelper.spawnReappearanceImpactEffects(this.zaevorath);
            MagicManager.spawnParticles((Level)this.zaevorath.level(), (ParticleOptions)new BlastwaveParticleOptions(this.zaevorath.getShieldColorVector3f(), 26.0f), (double)this.zaevorath.getX(), (double)(this.zaevorath.getY() + (double)0.165f), (double)this.zaevorath.getZ(), (int)1, (double)0.0, (double)0.0, (double)0.0, (double)0.0, (boolean)true);
            float rorRadius = 26.0f;
            AABB checkBox = new AABB(this.zaevorath.getX() - (double)rorRadius, this.zaevorath.getY() - 1.0, this.zaevorath.getZ() - (double)rorRadius, this.zaevorath.getX() + (double)rorRadius, this.zaevorath.getY() + 8.0, this.zaevorath.getZ() + (double)rorRadius);
            var nearbyEntities = this.zaevorath.level().getEntitiesOfClass(LivingEntity.class, checkBox, entity -> entity != this.zaevorath && entity.isAlive());
            for (LivingEntity entity2 : nearbyEntities) {
                double heightDifference = entity2.getY() - this.zaevorath.getY();
                if (!(heightDifference < 0.45)) continue;
                float attackDamage = (float)(this.mob.getAttributeValue(Attributes.ATTACK_DAMAGE) * (double)this.currentAttack.damageMultiplier);
                float hpBasedDamage = entity2.getMaxHealth() * this.currentAttack.hpBasedDamage;
                entity2.hurt(this.mob.damageSources().mobAttack((LivingEntity)this.mob), this.zaevorath.getDevourScaledPostAttack(attackDamage + hpBasedDamage));
            }
            this.zaevorath.putMiniUltimateOnCooldown();
        }
    }

    private void handleRiftOfTheWaningMoonLogic(int animTick) {
        LivingEntity target = this.target;
        if (animTick >= 1 && animTick <= 85 && animTick % 2 == 0) {
            ZaevorathRiftOfWaningMoonAnimatedParticle.riftChargeAnimation(this.zaevorath, animTick);
        }
        if (animTick == 1) {
            ZaevorathAttackHelper.clearZaevorathEntitiesInRange(this.zaevorath);
            EndPortalVisualEntity portal = new EndPortalVisualEntity((EntityType<? extends EndPortalVisualEntity>)((EntityType)LabEntities.END_PORTAL_VISUAL.get()), this.zaevorath.level());
            portal.setPos(this.zaevorath.getX(), this.zaevorath.getY() + 21.0, this.zaevorath.getZ());
            portal.setColor(11513559);
            portal.setRadius(26.0f);
            portal.setDuration(130);
            portal.setOwner(this.zaevorath);
            this.zaevorath.level().addFreshEntity(portal);
            this.zaevorath.setTimedLunarColor(60, 20);
            this.zaevorath.level().playSound(null, this.zaevorath.getX(), this.zaevorath.getY() + 21.0, this.zaevorath.getZ(), SoundEvents.END_PORTAL_SPAWN, this.zaevorath.getSoundSource(), 4.0f, 1.0f);
        }
        if (animTick == 10) {
            if (!this.zaevorath.hasShownMiniUltimateWarning()) {
                LabMessages.sendBossMessageToRange(this.zaevorath, (Component)Component.translatable((String)"entity.traveloptics.message.zaevorath.channeling_rift_of_the_waning_moon"), TravelopticsColors.rgbToARGB(this.zaevorath.getShieldColorHex(), 0.5f), 120, 64.0, false);
            }
            TOScreenShakeEntity.createScreenShake(this.zaevorath.level(), this.zaevorath.position(), 64.0f, 0.01f, 10, 20, 40, false);
            WaningMoonEntity waningMoon = new WaningMoonEntity((EntityType<? extends Projectile>)((EntityType)LabEntities.WANING_MOON.get()), this.zaevorath.level());
            waningMoon.setPos(this.zaevorath.getX(), this.zaevorath.getY() + 22.0, this.zaevorath.getZ());
            waningMoon.setBoltDamage(this.zaevorath.getDevourScaledPostAttack((float)this.zaevorath.getAttributeValue(Attributes.ATTACK_DAMAGE) * 1.5f));
            waningMoon.setBoltHpDamage(this.zaevorath.getDevourScaledPostAttack(1.0f));
            if (target != null) {
                waningMoon.setTarget(target);
            }
            waningMoon.setOwner(this.zaevorath);
            this.zaevorath.level().addFreshEntity(waningMoon);
        }
        if (animTick == 20) {
            this.zaevorath.setTimedRoaring(50, true);
            this.zaevorath.setTimedMouthOpen(70);
            LabMessages.sendRadialBlurToRange(this.zaevorath, this.zaevorath.position(), 64.0f, 1.0f, 15, 30, 15, false);
            this.zaevorath.playSound((SoundEvent)LabSounds.ZAEVORATH_LONG_ROAR_2.get(), 4.0f, 1.0f);
            ZaevorathAttackHelper.spawnTsunamiRingIndicators(this.zaevorath, 10, 20);
        }
        if (animTick == 30) {
            this.zaevorath.level().playSound(null, this.zaevorath.getX(), this.zaevorath.getY() + 21.0, this.zaevorath.getZ(), (SoundEvent)LabSounds.TSUNAMI_CAST.get(), this.zaevorath.getSoundSource(), 6.0f, 1.0f);
        }
        if (animTick == 40) {
            ZaevorathAttackHelper.spawnTsunamiRing(this.zaevorath, 10);
        }
        if (animTick == 90) {
            this.zaevorath.putMiniUltimateOnCooldown();
        }
    }

    private void handleBasicRangedLogic(int animTick) {
        ZaevorathTargetVelocityTracker.trackTargetMovement(this.zaevorath);
        if (animTick == 1) {
            this.zaevorath.setTimedMouthOpen(18);
            this.zaevorath.setTimedBreathCharge(18);
        }
        if (animTick >= 1 && animTick <= 15 && this.target != null && this.target.isAlive()) {
            Vec3 targetEyePos = this.target.getEyePosition();
            Vec3 bossEyePos = this.zaevorath.getEyePosition();
            double dx = targetEyePos.x - bossEyePos.x;
            double dy = targetEyePos.y - bossEyePos.y;
            double dz = targetEyePos.z - bossEyePos.z;
            double horizontalDist = Math.sqrt(dx * dx + dz * dz);
            float targetYaw = (float)(Mth.atan2((double)dz, (double)dx) * 57.29577951308232) - 90.0f;
            float targetPitch = (float)(-(Mth.atan2((double)dy, (double)horizontalDist) * 57.29577951308232));
            this.zaevorath.setYRot(targetYaw);
            this.zaevorath.setXRot(targetPitch);
            this.zaevorath.setYHeadRot(targetYaw);
            this.zaevorath.yBodyRot = targetYaw;
            this.zaevorath.yBodyRotO = targetYaw;
            this.zaevorath.yRotO = targetYaw;
            this.zaevorath.xRotO = targetPitch;
            this.zaevorath.yHeadRotO = targetYaw;
        }
        if (animTick == 5) {
            this.zaevorath.level().playSound(null, BlockPos.containing((Position)this.zaevorath.position()), (SoundEvent)LabSounds.ZAEVORATH_VERY_SHORT_GROWL.get(), this.zaevorath.getSoundSource(), 4.0f, 1.0f);
            TOScreenShakeEntity.createScreenShake(this.zaevorath.level(), this.zaevorath.position(), 64.0f, 0.008f, 5, 5, 5, false);
        }
        if (animTick == 16) {
            this.zaevorath.setTimedRoaring(6, true);
        }
        if (animTick == 19) {
            Vec3 direction;
            Vec3 flatForward = new Vec3(this.zaevorath.getLookAngle().x, 0.0, this.zaevorath.getLookAngle().z).normalize();
            Vec3 spawnPos = new Vec3(this.zaevorath.getX(), this.zaevorath.getEyeY() + 1.2, this.zaevorath.getZ()).add(flatForward.scale(2.5));
            if (this.target != null && this.target.isAlive()) {
                Vec3 targetCenter = this.target.position().add(0.0, (double)this.target.getBbHeight() * 0.5, 0.0);
                Vec3 averageVelocity = ZaevorathTargetVelocityTracker.getAverageTargetVelocity(this.zaevorath);
                double projectileSpeed = 1.0;
                double distanceToTarget = spawnPos.distanceTo(targetCenter);
                double travelTime = distanceToTarget / projectileSpeed;
                Vec3 predictedPos = targetCenter.add(averageVelocity.scale(travelTime * 0.45));
                direction = predictedPos.subtract(spawnPos).normalize();
            } else {
                direction = this.zaevorath.getLookAngle();
            }
            Level averageVelocity = this.zaevorath.level();
            if (averageVelocity instanceof ServerLevel) {
                ServerLevel serverLevel = (ServerLevel)averageVelocity;
                double ringX = this.zaevorath.getX();
                double ringY = this.zaevorath.getEyeY();
                double ringZ = this.zaevorath.getZ();
                float yaw = (float)Math.toRadians(-this.zaevorath.yHeadRot);
                float yaw2 = (float)Math.toRadians(-this.zaevorath.yHeadRot + 180.0f);
                int[] rgb = TOGeneralUtils.hexToRGB255(this.zaevorath.getShieldColorHex());
                serverLevel.sendParticles((ParticleOptions)new RingParticleOptions(yaw, 0.0f, 5, rgb[0], rgb[1], rgb[2], 1.0f, 60.0f, false, RingParticle.EnumRingBehavior.GROW.ordinal()), ringX, ringY + 2.0, ringZ, 0, 0.0, 0.0, 0.0, 1.0);
                serverLevel.sendParticles((ParticleOptions)new RingParticleOptions(yaw2, 0.0f, 5, rgb[0], rgb[1], rgb[2], 1.0f, 60.0f, false, RingParticle.EnumRingBehavior.GROW.ordinal()), ringX, ringY + 2.0, ringZ, 0, 0.0, 0.0, 0.0, 1.0);
            }
            CatalyticBallEntity ball = new CatalyticBallEntity(this.zaevorath.level(), (LivingEntity)this.zaevorath);
            ball.setPos(spawnPos.x, spawnPos.y, spawnPos.z);
            ball.setScale(1.5f);
            ball.setScreenshake(true);
            ball.setElement(this.zaevorath.getShieldElement().value);
            ball.setExplosionRadius(5.0f);
            double baseDamage = this.zaevorath.getAttributeValue(Attributes.ATTACK_DAMAGE);
            ball.setDamage(this.zaevorath.getDevourScaledPostAttack((float)baseDamage * this.currentAttack.damageMultiplier));
            ball.setHpDamage(this.zaevorath.getDevourScaledPostAttack(this.currentAttack.hpBasedDamage));
            ball.setDeltaMovement(direction.scale(1.0));
            this.zaevorath.level().addFreshEntity(ball);
            this.zaevorath.level().playSound(null, BlockPos.containing((Position)this.zaevorath.position()), (SoundEvent)LabSounds.ZAEVORATH_BITE.get(), this.zaevorath.getSoundSource(), 4.0f, 1.0f);
            TOScreenShakeEntity.createScreenShake(this.zaevorath.level(), this.zaevorath.position(), 64.0f, 0.015f, 5, 0, 2, false);
            ZaevorathTargetVelocityTracker.clearHistory(this.zaevorath);
        }
    }

    private boolean isPointInOrientedBox(Vec3 point, HitBoxConfig config) {
        Vec3 bossPos = this.zaevorath.position();
        Vec3 lookDir = this.zaevorath.getLookAngle();
        Vec3 forward = new Vec3(lookDir.x, 0.0, lookDir.z).normalize();
        Vec3 right = forward.cross(new Vec3(0.0, 1.0, 0.0)).normalize();
        Vec3 up = new Vec3(0.0, 1.0, 0.0);
        Vec3 boxCenter = bossPos.add(forward.scale(config.forwardOffset)).add(right.scale(config.sideOffset)).add(0.0, config.upOffset, 0.0);
        Vec3 localPoint = point.subtract(boxCenter);
        double distForward = localPoint.dot(forward);
        double distRight = localPoint.dot(right);
        double distUp = localPoint.dot(up);
        boolean inForward = Math.abs(distForward) <= config.forward / 2.0;
        boolean inRight = Math.abs(distRight) <= config.width / 2.0;
        boolean inUp = Math.abs(distUp) <= config.height / 2.0;
        return inForward && inRight && inUp;
    }

    private AABB calculateBroadPhaseAABB(HitBoxConfig config) {
        if (config == null) {
            return null;
        }
        Vec3 bossPos = this.zaevorath.position();
        Vec3 lookDir = this.zaevorath.getLookAngle();
        Vec3 forward = new Vec3(lookDir.x, 0.0, lookDir.z).normalize();
        Vec3 right = forward.cross(new Vec3(0.0, 1.0, 0.0)).normalize();
        Vec3 boxCenter = bossPos.add(forward.scale(config.forwardOffset)).add(right.scale(config.sideOffset)).add(0.0, config.upOffset, 0.0);
        double maxHorizontalExtent = Math.sqrt(config.forward * config.forward + config.width * config.width) / 2.0;
        return new AABB(boxCenter.x - maxHorizontalExtent, boxCenter.y - config.height / 2.0, boxCenter.z - maxHorizontalExtent, boxCenter.x + maxHorizontalExtent, boxCenter.y + config.height / 2.0, boxCenter.z + maxHorizontalExtent);
    }

    private void visualizeOrientedHitBox(HitBoxConfig config) {
        if (config == null || this.zaevorath.level().isClientSide) {
            return;
        }
        Vec3 bossPos = this.zaevorath.position();
        Vec3 lookDir = this.zaevorath.getLookAngle();
        Vec3 forward = new Vec3(lookDir.x, 0.0, lookDir.z).normalize();
        Vec3 right = forward.cross(new Vec3(0.0, 1.0, 0.0)).normalize();
        Vec3 up = new Vec3(0.0, 1.0, 0.0);
        Vec3 boxCenter = bossPos.add(forward.scale(config.forwardOffset)).add(right.scale(config.sideOffset)).add(0.0, config.upOffset, 0.0);
        double halfForward = config.forward / 2.0;
        double halfWidth = config.width / 2.0;
        double halfHeight = config.height / 2.0;
        Vec3[] corners = new Vec3[8];
        for (int i = 0; i < 8; ++i) {
            double fSign = (i & 1) == 0 ? -1.0 : 1.0;
            double rSign = (i & 2) == 0 ? -1.0 : 1.0;
            double uSign = (i & 4) == 0 ? -1.0 : 1.0;
            corners[i] = boxCenter.add(forward.scale(fSign * halfForward)).add(right.scale(rSign * halfWidth)).add(up.scale(uSign * halfHeight));
        }
        int particlesPerEdge = 10;
        this.spawnBoxEdge(corners[0], corners[1], particlesPerEdge);
        this.spawnBoxEdge(corners[1], corners[3], particlesPerEdge);
        this.spawnBoxEdge(corners[3], corners[2], particlesPerEdge);
        this.spawnBoxEdge(corners[2], corners[0], particlesPerEdge);
        this.spawnBoxEdge(corners[4], corners[5], particlesPerEdge);
        this.spawnBoxEdge(corners[5], corners[7], particlesPerEdge);
        this.spawnBoxEdge(corners[7], corners[6], particlesPerEdge);
        this.spawnBoxEdge(corners[6], corners[4], particlesPerEdge);
        this.spawnBoxEdge(corners[0], corners[4], particlesPerEdge);
        this.spawnBoxEdge(corners[1], corners[5], particlesPerEdge);
        this.spawnBoxEdge(corners[2], corners[6], particlesPerEdge);
        this.spawnBoxEdge(corners[3], corners[7], particlesPerEdge);
    }

    private void spawnBoxEdge(Vec3 start, Vec3 end, int count) {
        for (int i = 0; i <= count; ++i) {
            double t = (double)i / (double)count;
            Vec3 point = start.add(end.subtract(start).scale(t));
            MagicManager.spawnParticles((Level)this.zaevorath.level(), (ParticleOptions)ParticleTypes.FLAME, (double)point.x, (double)point.y, (double)point.z, (int)1, (double)0.0, (double)0.0, (double)0.0, (double)0.0, (boolean)true);
        }
    }

    private void performMeleeAttack(double distanceSquared) {
        AABB broadPhaseAABB;
        if (this.target == null || this.target.isDeadOrDying()) {
            return;
        }
        MultiHitBoxConfig multiConfig = this.currentAttack.hitBoxes;
        if (multiConfig == null || !multiConfig.hasHitBoxes()) {
            this.performLegacyMeleeAttack(distanceSquared);
            return;
        }
        int currentTimestamp = this.currentAttack.data.lengthInTicks - this.meleeAnimTimer;
        HitBoxConfig hitBoxConfig = multiConfig.getHitBoxForTimestamp(currentTimestamp);
        if (hitBoxConfig == null) {
            this.performLegacyMeleeAttack(distanceSquared);
            return;
        }
        if (this.visualizeHitboxes) {
            this.visualizeOrientedHitBox(hitBoxConfig);
        }
        if ((broadPhaseAABB = this.calculateBroadPhaseAABB(hitBoxConfig)) == null) {
            return;
        }
        var potentialEntities = this.zaevorath.level().getEntitiesOfClass(LivingEntity.class, broadPhaseAABB, entity -> entity != this.zaevorath && entity.isAlive());
        ArrayList<LivingEntity> entitiesInBox = new ArrayList<LivingEntity>();
        for (LivingEntity entity2 : potentialEntities) {
            Vec3 entityCenter = entity2.position().add(0.0, (double)entity2.getBbHeight() / 2.0, 0.0);
            Vec3 entityFeet = entity2.position();
            Vec3 entityHead = entity2.position().add(0.0, (double)entity2.getBbHeight(), 0.0);
            if (!this.isPointInOrientedBox(entityCenter, hitBoxConfig) && !this.isPointInOrientedBox(entityFeet, hitBoxConfig) && !this.isPointInOrientedBox(entityHead, hitBoxConfig)) continue;
            entitiesInBox.add(entity2);
        }
        for (LivingEntity entity2 : entitiesInBox) {
            float lifestealAmount;
            double baseAttack = this.mob.getAttributeValue(Attributes.ATTACK_DAMAGE);
            float attackDamage = (float)(baseAttack * (double)this.currentAttack.damageMultiplier);
            float hpBasedDamage = entity2.getMaxHealth() * this.currentAttack.hpBasedDamage;
            float totalDamage = this.zaevorath.getDevourScaledPostAttack(attackDamage + hpBasedDamage);
            if (!TOGeneralUtils.isPlayerActuallyBlocking(entity2, (LivingEntity)this.mob) && (lifestealAmount = totalDamage * this.currentAttack.lifesteal) > 0.0f) {
                this.mob.heal(lifestealAmount);
            }
            boolean hit = entity2.hurt(this.mob.damageSources().mobAttack((LivingEntity)this.mob), totalDamage);
            entity2.invulnerableTime = 0;
            if (!hit || entity2 != this.target || !this.currentAttack.data.isSingleHit()) continue;
            float comboRoll = this.mob.getRandom().nextFloat();
            float f = entity2.isBlocking() ? 2.0f : 1.0f;
            float effectiveChance = this.comboChance * f;
            if (!(comboRoll < effectiveChance)) continue;
            this.queueCombo = this.randomizeNextAttack();
        }
    }

    private void performLegacyMeleeAttack(double distanceSquared) {
        float range = this.currentAttack.attackRange;
        double maxAttackRange = range * range;
        if (distanceSquared <= maxAttackRange) {
            float effectiveChance;
            float comboRoll;
            float lifestealAmount;
            double baseAttack = this.mob.getAttributeValue(Attributes.ATTACK_DAMAGE);
            float attackDamage = (float)(baseAttack * (double)this.currentAttack.damageMultiplier);
            float hpBasedDamage = this.target.getMaxHealth() * this.currentAttack.hpBasedDamage;
            float totalDamage = this.zaevorath.getDevourScaledPostAttack(attackDamage + hpBasedDamage);
            if (!TOGeneralUtils.isPlayerActuallyBlocking(this.target, (LivingEntity)this.mob) && (lifestealAmount = totalDamage * this.currentAttack.lifesteal) > 0.0f) {
                this.mob.heal(lifestealAmount);
            }
            boolean hit = this.target.hurt(this.mob.damageSources().mobAttack((LivingEntity)this.mob), totalDamage);
            this.target.invulnerableTime = 0;
            if (hit && this.currentAttack.data.isSingleHit() && (comboRoll = this.mob.getRandom().nextFloat()) < (effectiveChance = this.comboChance * (this.target.isBlocking() ? 2.0f : 1.0f))) {
                this.queueCombo = this.randomizeNextAttack();
            }
        }
    }

    private AttackType randomizeNextAttack() {
        if (this.target == null || this.target.isDeadOrDying()) {
            return AttackType.HEAD_SLAM;
        }
        double distance = this.mob.distanceTo(this.target);
        boolean isNature = this.zaevorath.isNaturePhase();
        boolean isFire = this.zaevorath.isFirePhase();
        boolean isAqua = this.zaevorath.isAquaPhase();
        if (!this.zaevorath.isDevourOnCooldown() && this.zaevorath.getHealth() <= this.zaevorath.getMaxHealth() * 0.5f) {
            return AttackType.DEVOUR;
        }
        AttackType signature = com.groid.cinematics.added.lab.entity.mobs.dungeon_guardian.KeeperAttacks.pick(this.zaevorath);   // a Dungeon Guardian's verse or finale
        if (signature != null) {
            return signature;
        }
        if (isNature && !this.zaevorath.isMiniUltimateOnCooldown()) {
            this.zaevorath.putMiniUltimateOnCooldown();
            return AttackType.DESCENT_OF_DECAY;
        }
        if (isFire && !this.zaevorath.isMiniUltimateOnCooldown()) {
            this.zaevorath.putMiniUltimateOnCooldown();
            return AttackType.REAPPEARANCE_OF_RUIN;
        }
        if (isAqua && !this.zaevorath.isMiniUltimateOnCooldown()) {
            this.zaevorath.putMiniUltimateOnCooldown();
            return AttackType.RIFT_OF_THE_WANING_MOON;
        }
        List<WeightedAttack> pool = this.buildPool(distance, isNature, isFire, isAqua);
        AttackType pick = this.rollWeighted(pool);
        for (int i = 0; i < 4 && this.zaevorath.attackWeight(pick, 100) <= 0; i++) pick = this.rollWeighted(pool);   // a paired pick it bans
        return pick;
    }

    private List<WeightedAttack> buildPool(double distance, boolean isNature, boolean isFire, boolean isAqua) {
        if (isNature) {
            return this.buildNaturePool(distance);
        }
        if (isFire) {
            return this.buildFirePool(distance);
        }
        return this.buildAquaPool(distance);
    }

    private List<WeightedAttack> buildNaturePool(double distance) {
        ArrayList<WeightedAttack> pool = new ArrayList<WeightedAttack>();
        boolean isClose = distance <= 8.0;
        this.addPair(pool, isClose ? 25 : 5, (Supplier<AttackType>)((Supplier)this::pickHeadSwipe));
        this.add(pool, AttackType.HEAD_SLAM, isClose ? 18 : 3);
        this.addPair(pool, isClose ? 14 : 12, (Supplier<AttackType>)((Supplier)() -> this.pickRatio(70, (Supplier<AttackType>)((Supplier)() -> AttackType.LASER_BREATH), 30, (Supplier<AttackType>)((Supplier)() -> AttackType.CATALYTIC_STRIKE))));
        this.add(pool, AttackType.SHOOT_CATALYTIC_BOLT, isClose ? 8 : 7);
        if (!isClose) {
            this.add(pool, AttackType.BASIC_RANGED, 18);
            this.addPair(pool, 10, (Supplier<AttackType>)((Supplier)() -> this.pickRatio(75, (Supplier<AttackType>)((Supplier)() -> AttackType.MAGMA_STOMP), 25, (Supplier<AttackType>)((Supplier)() -> AttackType.TAIL_STOMP))));
            this.addBurrowStrike(pool, 5);
        }
        return pool;
    }

    private List<WeightedAttack> buildFirePool(double distance) {
        ArrayList<WeightedAttack> pool = new ArrayList<WeightedAttack>();
        boolean isClose = distance <= 8.0;
        this.addPair(pool, isClose ? 25 : 5, (Supplier<AttackType>)((Supplier)this::pickHeadSwipe));
        this.add(pool, AttackType.HEAD_SLAM, isClose ? 18 : 4);
        this.addBurrowStrike(pool, 10);
        this.addPair(pool, 15, (Supplier<AttackType>)((Supplier)this::pickLaserOrSweep));
        this.add(pool, AttackType.CATALYTIC_STRIKE, isClose ? 8 : 10);
        if (!isClose) {
            this.add(pool, AttackType.BASIC_RANGED, 16);
            this.addPair(pool, 10, (Supplier<AttackType>)((Supplier)() -> this.pickRatio(40, (Supplier<AttackType>)((Supplier)() -> AttackType.MAGMA_STOMP), 60, (Supplier<AttackType>)((Supplier)() -> AttackType.TAIL_STOMP))));
        }
        return pool;
    }

    private List<WeightedAttack> buildAquaPool(double distance) {
        ArrayList<WeightedAttack> pool = new ArrayList<WeightedAttack>();
        boolean isClose = distance <= 8.0;
        this.addPair(pool, isClose ? 26 : 5, (Supplier<AttackType>)((Supplier)() -> this.pickRatio(20, (Supplier<AttackType>)((Supplier)this::pickHeadSwipe), 80, (Supplier<AttackType>)((Supplier)() -> AttackType.HEAD_COMBO))));
        this.add(pool, AttackType.HEAD_SLAM, isClose ? 16 : 3);
        if (isClose) {
            this.add(pool, AttackType.LASER_BREATH, 10);
        } else {
            this.add(pool, AttackType.BASIC_RANGED, 18);
            this.addPair(pool, 12, (Supplier<AttackType>)((Supplier)this::pickDelugeOrLaser));
            this.add(pool, AttackType.TAIL_STOMP, 10);
            this.add(pool, AttackType.SHOOT_CATALYTIC_BOLT, 7);
        }
        this.addPair(pool, isClose ? 14 : 10, (Supplier<AttackType>)((Supplier)this::pickCatalyticOrBurrow));
        return pool;
    }

    private AttackType pickHeadSwipe() {
        return this.mob.getRandom().nextBoolean() ? AttackType.HEAD_SWIPE_LEFT : AttackType.HEAD_SWIPE_RIGHT;
    }

    private AttackType pickRatio(int weightA, Supplier<AttackType> a, int weightB, Supplier<AttackType> b) {
        return this.mob.getRandom().nextInt(weightA + weightB) < weightA ? (AttackType)(a.get()) : (AttackType)(b.get());
    }

    private AttackType pickLaserOrSweep() {
        if (!this.zaevorath.isTracingLaserBreathOnCooldown()) {
            this.zaevorath.putTracingLaserBreathOnCooldown();
            return AttackType.SWEEPING_LASER_BREATH;
        }
        return AttackType.LASER_BREATH;
    }

    private AttackType pickDelugeOrLaser() {
        if (!this.zaevorath.isDelugeBeneathHeavensOnCooldown()) {
            this.zaevorath.putDelugeBeneathHeavensOnCooldown();
            return AttackType.DELUGE_BENEATH_THE_HEAVENS;
        }
        return AttackType.LASER_BREATH;
    }

    private AttackType pickCatalyticOrBurrow() {
        if (!this.zaevorath.hasShield() && !this.zaevorath.isBurrowStrikeOnCooldown()) {
            this.zaevorath.putBurrowStrikeOnCooldown();
            return AttackType.BURROWED_STRIKE;
        }
        return AttackType.CATALYTIC_STRIKE;
    }

    private void add(List<WeightedAttack> pool, AttackType attack, int weight) {
        weight = this.zaevorath.attackWeight(attack, weight);
        if (weight <= 0) {
            return;
        }
        pool.add(new WeightedAttack(weight, (Supplier<AttackType>)((Supplier)() -> attack)));
    }

    private void addPair(List<WeightedAttack> pool, int weight, Supplier<AttackType> pick) {
        if (weight <= 0) {
            return;
        }
        pool.add(new WeightedAttack(weight, pick));
    }

    private void addBurrowStrike(List<WeightedAttack> pool, int weight) {
        if (weight <= 0 || this.zaevorath.hasShield() || this.zaevorath.isBurrowStrikeOnCooldown()) {
            return;
        }
        pool.add(new WeightedAttack(weight, (Supplier<AttackType>)((Supplier)() -> {
            this.zaevorath.putBurrowStrikeOnCooldown();
            return AttackType.BURROWED_STRIKE;
        })));
    }

    private AttackType rollWeighted(List<WeightedAttack> pool) {
        int total = 0;
        for (WeightedAttack entry : pool) {
            total += entry.weight();
        }
        if (total <= 0) {
            return AttackType.HEAD_SLAM;
        }
        int roll = this.mob.getRandom().nextInt(total);
        int cursor = 0;
        for (WeightedAttack entry : pool) {
            if (roll >= (cursor += entry.weight())) continue;
            return (AttackType)(entry.pick().get());
        }
        return AttackType.HEAD_SLAM;
    }

    @Override
    protected void doMeleeAction() {
        this.currentAttack = this.nextAttack;
        if (this.currentAttack != null) {
            this.mob.swing(InteractionHand.MAIN_HAND);
            this.meleeAnimTimer = this.currentAttack.data.lengthInTicks;
            PacketDistributor.sendToPlayersTrackingEntity(this.zaevorath, new SyncAnimationPacket(this.currentAttack.toString(), this.zaevorath));
        }
    }

    public void stopMeleeAction() {
        if (this.currentAttack != null) {
            this.meleeAnimTimer = 0;
            PacketDistributor.sendToPlayersTrackingEntity(this.zaevorath, new SyncAnimationPacket("", this.zaevorath));
        }
    }

    @Override
    protected void doMovement(double distanceSquared) {
        this.mob.getNavigation().stop();
        this.mob.setDeltaMovement(0.0, this.mob.getDeltaMovement().y, 0.0);
        this.mob.setXxa(0.0f);
        this.mob.setZza(0.0f);
    }

    public ZaevorathAttackGoal setComboChance(float chance) {
        this.comboChance = chance;
        return this;
    }

    public boolean canContinueToUse() {
        return super.canContinueToUse() || this.meleeAnimTimer > 0;
    }

    @Override
    public void tick() {
        if (this.zaevorath.isPhaseTransitioning() || this.zaevorath.isSpawning()) {
            return;
        }
        super.tick();
        this.forceFaceTarget();
    }

    @Override
    public void stop() {
        super.stop();
        this.meleeAnimTimer = -1;
        this.queueCombo = null;
    }

    private void captureSweepArc(float arcDegrees) {
        float centerYaw;
        if (this.target == null) {
            centerYaw = this.zaevorath.yHeadRot;
        } else {
            Vec3 targetEyePos = this.target.getEyePosition();
            Vec3 bossEyePos = this.zaevorath.getEyePosition();
            double dx = targetEyePos.x - bossEyePos.x;
            double dz = targetEyePos.z - bossEyePos.z;
            centerYaw = (float)(Mth.atan2((double)dz, (double)dx) * 57.29577951308232) - 90.0f;
        }
        float halfArc = arcDegrees / 2.0f;
        boolean leftToRight = this.zaevorath.getRandom().nextBoolean();
        this.sweepStartYaw = centerYaw + (leftToRight ? -halfArc : halfArc);
        this.sweepEndYaw = centerYaw + (leftToRight ? halfArc : -halfArc);
        this.sweepWindUpYaw = this.zaevorath.yHeadRot;
    }

    private void setLaserRotation(float yaw, float pitch, boolean resetInterpolation) {
        float newYaw = Mth.wrapDegrees((float)yaw);
        this.zaevorath.setYRot(newYaw);
        this.zaevorath.setXRot(pitch);
        this.zaevorath.setYHeadRot(newYaw);
        this.zaevorath.yBodyRot = newYaw;
        if (resetInterpolation) {
            this.zaevorath.yBodyRotO = newYaw;
            this.zaevorath.yRotO = newYaw;
            this.zaevorath.xRotO = pitch;
            this.zaevorath.yHeadRotO = newYaw;
        }
    }

    private float pitchToTarget() {
        float pitch = this.zaevorath.getXRot();
        if (this.target != null) {
            Vec3 targetEyePos = this.target.getEyePosition();
            Vec3 bossEyePos = this.zaevorath.getEyePosition();
            double dx = targetEyePos.x - bossEyePos.x;
            double dy = targetEyePos.y - bossEyePos.y;
            double dz = targetEyePos.z - bossEyePos.z;
            double horizontalDist = Math.sqrt(dx * dx + dz * dz);
            pitch = (float)(-(Mth.atan2((double)dy, (double)horizontalDist) * 57.29577951308232));
        }
        return pitch;
    }

    private void forceFaceTarget() {
        if (this.target == null) {
            return;
        }
        if (this.zaevorath.isRotationLocked()) {
            return;
        }
        double dx = this.target.getX() - this.mob.getX();
        double dz = this.target.getZ() - this.mob.getZ();
        float targetAngle = (float)(Mth.atan2((double)dz, (double)dx) * 57.29577951308232) - 90.0f;
        targetAngle = Mth.wrapDegrees((float)targetAngle);
        float currentBodyRot = Mth.wrapDegrees((float)this.mob.yBodyRot);
        float currentHeadRot = Mth.wrapDegrees((float)this.mob.yHeadRot);
        float effectiveHeadSpeed = 12.0f;
        float headDelta = Mth.wrapDegrees((float)(targetAngle - currentHeadRot));
        float headRotationStep = Mth.clamp((float)headDelta, (float)(-effectiveHeadSpeed), (float)effectiveHeadSpeed);
        float newHeadRot = currentHeadRot + headRotationStep;
        float newBodyRot = ZaevorathAttackGoal.getNewBodyRot(newHeadRot, currentBodyRot, targetAngle);
        this.mob.setYBodyRot(newBodyRot);
        this.mob.setYHeadRot(newHeadRot);
        this.mob.setYRot(newBodyRot);
    }

    private void forceLookAtBossForMob(LivingEntity entity, ZaevorathBossEntity boss, boolean includeVertical) {
        Vec3 bossPos = includeVertical ? boss.getEyePosition() : boss.position();
        Vec3 entityPos = includeVertical ? entity.getEyePosition() : entity.position();
        double dx = bossPos.x - entityPos.x;
        double dy = bossPos.y - entityPos.y;
        double dz = bossPos.z - entityPos.z;
        double horizontalDist = Math.sqrt(dx * dx + dz * dz);
        float yaw = (float)(Mth.atan2((double)dz, (double)dx) * 57.29577951308232) - 90.0f;
        float pitch = includeVertical ? (float)(-(Mth.atan2((double)dy, (double)horizontalDist) * 57.29577951308232)) : 0.0f;
        entity.setYRot(yaw);
        entity.setXRot(pitch);
        entity.setYHeadRot(yaw);
        entity.yBodyRot = yaw;
    }

    private static float getNewBodyRot(float newHeadRot, float currentBodyRot, float targetAngle) {
        float headBodyDifference = Mth.wrapDegrees((float)(newHeadRot - currentBodyRot));
        float bodyRotationStep = 0.0f;
        float bodyDelta = Mth.wrapDegrees((float)(targetAngle - currentBodyRot));
        bodyRotationStep = Math.abs(headBodyDifference) > 45.0f ? Mth.clamp((float)bodyDelta, (float)-8.0f, (float)8.0f) : Mth.clamp((float)bodyDelta, (float)-2.4f, (float)2.4f);
        return currentBodyRot + bodyRotationStep;
    }

    public void forceInterruptDevour() {
        if (this.currentAttack != null) {
            if (this.target != null && !this.target.isDeadOrDying()) {
                LivingEntity livingEntity = this.target;
                if (livingEntity instanceof Mob) {
                    Mob targetMob = (Mob)livingEntity;
                    ((Mob)targetMob).setNoAi(false);
                }
                this.target.setOnGround(this.target.onGround());
            }
            this.zaevorath.setCanInterruptDevour(false);
            this.meleeAnimTimer = -1;
            this.currentAttack = null;
            this.nextAttack = AttackType.LASER_BREATH;
            this.queueCombo = null;
            this.zaevorath.isMeleeing = false;
            PacketDistributor.sendToPlayersTrackingEntity(this.zaevorath, new SyncAnimationPacket("", this.zaevorath));
        }
    }

    public void forceStopAttack() {
        if (this.currentAttack != null) {
            if (this.currentAttack == AttackType.DEVOUR && this.target != null && !this.target.isDeadOrDying()) {
                LivingEntity livingEntity = this.target;
                if (livingEntity instanceof Mob) {
                    Mob targetMob = (Mob)livingEntity;
                    ((Mob)targetMob).setNoAi(false);
                }
                this.target.setOnGround(this.target.onGround());
            }
            this.zaevorath.setCanInterruptDevour(false);
            this.zaevorath.setDevourActive(false);
            this.meleeAnimTimer = -1;
            this.currentAttack = null;
            this.zaevorath.isMeleeing = false;
            PacketDistributor.sendToPlayersTrackingEntity(this.zaevorath, new SyncAnimationPacket("", this.zaevorath));
        }
        this.nextAttack = this.randomizeNextAttack();
        this.queueCombo = null;
    }

    public static enum AttackType {
        HEAD_SWIPE_RIGHT(80, "zaevorath_head_swipe_right", 0.25f, 0.1f, 8.5f, 0.08f, 15, 20, new MultiHitBoxConfig(null).addHitBox(39, new HitBoxConfig(8.0, 7.0, 9.0, 3.0, -8.0, 3.0)).addHitBox(40, new HitBoxConfig(8.0, 7.0, 9.0, 3.0, -8.0, 3.0)).addHitBox(41, new HitBoxConfig(8.0, 7.0, 9.0, 5.0, 0.0, 3.0)).addHitBox(42, new HitBoxConfig(8.0, 7.0, 9.0, 5.0, 0.0, 3.0)).addHitBox(43, new HitBoxConfig(8.0, 7.0, 9.0, 3.0, 8.0, 3.0)).addHitBox(44, new HitBoxConfig(8.0, 7.0, 9.0, 3.0, 8.0, 3.0)), 39, 40, 41, 42, 43, 44),
        HEAD_SWIPE_LEFT(80, "zaevorath_head_swipe_left", 0.25f, 0.1f, 8.5f, 0.08f, 15, 20, new MultiHitBoxConfig(null).addHitBox(39, new HitBoxConfig(8.0, 7.0, 9.0, 3.0, 8.0, 3.0)).addHitBox(40, new HitBoxConfig(8.0, 7.0, 9.0, 3.0, 8.0, 3.0)).addHitBox(41, new HitBoxConfig(8.0, 7.0, 9.0, 5.0, 0.0, 3.0)).addHitBox(42, new HitBoxConfig(8.0, 7.0, 9.0, 5.0, 0.0, 3.0)).addHitBox(43, new HitBoxConfig(8.0, 7.0, 9.0, 3.0, -8.0, 3.0)).addHitBox(44, new HitBoxConfig(8.0, 7.0, 9.0, 3.0, -8.0, 3.0)), 39, 40, 41, 42, 43, 44),
        HEAD_SLAM(105, "zaevorath_head_slam", 0.45f, 0.15f, 9.0f, 0.1f, 20, 25, new MultiHitBoxConfig(null).addHitBox(31, new HitBoxConfig(8.0, 3.0, 7.5, 6.0, 0.0, 8.0)).addHitBox(33, new HitBoxConfig(8.0, 3.0, 11.25, 6.0, 0.0, 5.0)).addHitBox(36, new HitBoxConfig(8.0, 5.0, 15.0, 7.5, 0.0, 1.5)).addHitBox(37, new HitBoxConfig(8.0, 5.0, 15.0, 7.5, 0.0, 1.5)), 31, 33, 36, 37),
        HEAD_COMBO(185, "zaevorath_head_combo", 0.35f, 0.1f, 9.0f, 0.1f, 25, 30, new MultiHitBoxConfig(null).addHitBox(40, new HitBoxConfig(8.0, 7.0, 9.0, 3.0, 8.0, 3.0)).addHitBox(41, new HitBoxConfig(8.0, 7.0, 9.0, 5.0, 0.0, 3.0)).addHitBox(43, new HitBoxConfig(8.0, 7.0, 9.0, 3.0, -8.0, 3.0)).addHitBox(67, new HitBoxConfig(8.0, 7.0, 9.0, 3.0, -8.0, 3.0)).addHitBox(68, new HitBoxConfig(8.0, 7.0, 9.0, 5.0, 0.0, 3.0)).addHitBox(70, new HitBoxConfig(8.0, 7.0, 9.0, 3.0, 8.0, 3.0)).addHitBox(111, new HitBoxConfig(8.0, 3.0, 7.5, 6.0, 0.0, 8.0)).addHitBox(113, new HitBoxConfig(8.0, 3.0, 11.25, 6.0, 0.0, 5.0)).addHitBox(115, new HitBoxConfig(8.0, 5.0, 15.0, 7.5, 0.0, 1.5)), 40, 41, 43, 67, 68, 70, 111, 113, 115),
        BASIC_RANGED(40, "zaevorath_basic_ranged", 0.15f, 0.1f, 1.0f, 0.0f, 15, 20, null, 18),
        TAIL_STOMP(140, "zaevorath_tail_stomp", 0.7f, 0.33f, 5.0f, 0.1f, 30, 35, new MultiHitBoxConfig(null).addHitBox(52, new HitBoxConfig(7.0, 4.0, 7.0, 0.0, 0.0, 2.0)).addHitBox(76, new HitBoxConfig(7.0, 4.0, 7.0, 0.0, 0.0, 2.0)).addHitBox(102, new HitBoxConfig(8.0, 4.0, 8.0, 0.0, 0.0, 2.0)), 52, 76, 102),
        MAGMA_STOMP(80, "zaevorath_short_tail_stomp", 0.5f, 0.42f, 5.0f, 0.1f, 35, 40, new MultiHitBoxConfig(null).addHitBox(40, new HitBoxConfig(7.0, 4.0, 7.0, 0.0, 0.0, 2.0)), 40),
        REAPPEARANCE_OF_RUIN(125, "zaevorath_ground_eruption", 2.0f, 1.0f, 9.0f, 0.1f, 40, 50, new MultiHitBoxConfig(null).addHitBox(75, new HitBoxConfig(15.0, 4.0, 15.0, 0.0, 0.0, 18.0)).addHitBox(78, new HitBoxConfig(18.0, 4.0, 18.0, 0.0, 0.0, 12.0)).addHitBox(81, new HitBoxConfig(22.0, 4.0, 22.0, 0.0, 0.0, 6.0)), 75, 78, 81, 83),
        DEVOUR(230, "zaevorath_devour", 2.5f, 2.0f, 12.0f, 1.0f, 5, 10, null, 198),
        LASER_BREATH(95, "zaevorath_laser_breath", 0.25f, 0.05f, 3.0f, 0.0f, 25, 30, null, 50),
        SWEEPING_LASER_BREATH(95, "zaevorath_laser_breath", 0.25f, 0.1f, 3.0f, 0.0f, 35, 40, null, 50),
        DELUGE_BENEATH_THE_HEAVENS(95, "zaevorath_laser_breath", 0.45f, 0.15f, 3.0f, 0.0f, 60, 80, null, 50),
        CATALYTIC_STRIKE(195, "zaevorath_catalytic_strike", 0.15f, 0.15f, 2.0f, 0.1f, 40, 50, null, 10, 30, 50, 70, 90, 110, 130, 150, 170, 190),
        SHOOT_CATALYTIC_BOLT(51, "zaevorath_roar_facing_up", 0.15f, 0.1f, 2.0f, 0.1f, 20, 30, null, 40),
        BURROWED_STRIKE(300, "zaevorath_burrow_bite", 0.35f, 0.15f, 2.0f, 0.0f, 50, 60, null, 49, 285),
        DESCENT_OF_DECAY(103, "zaevorath_mini_ultimates", 1.5f, 0.75f, 1.5f, 2.0f, 60, 80, null, 80),
        RIFT_OF_THE_WANING_MOON(103, "zaevorath_mini_ultimates", 1.5f, 0.75f, 1.5f, 2.0f, 55, 60, null, 80),
        FROZEN_VERSE(51, "zaevorath_roar_facing_up", 0.6f, 0.08f, 2.0f, 0.0f, 25, 35, null),
        TOMB_VERSE(105, "zaevorath_head_slam", 0.6f, 0.08f, 9.0f, 0.0f, 25, 35, null),
        COPPER_VERSE(51, "zaevorath_roar_facing_up", 0.6f, 0.08f, 2.0f, 0.0f, 25, 35, null),
        STONE_VERSE(80, "zaevorath_short_tail_stomp", 0.6f, 0.08f, 5.0f, 0.0f, 25, 35, null),
        MAGNETIC_VERSE(95, "zaevorath_laser_breath", 0.6f, 0.08f, 3.0f, 0.0f, 25, 35, null),
        ARCHAION_VERSE(105, "zaevorath_head_slam", 0.6f, 0.08f, 9.0f, 0.0f, 25, 35, null),
        ASTERION_VERSE(185, "zaevorath_head_combo", 0.6f, 0.08f, 9.0f, 0.0f, 25, 35, null),
        DRAUGR_VERSE(51, "zaevorath_roar_facing_up", 0.6f, 0.08f, 2.0f, 0.0f, 25, 35, null),
        DWEMER_VERSE(140, "zaevorath_tail_stomp", 0.6f, 0.08f, 5.0f, 0.0f, 25, 35, null),
        SANCTUM_VERSE(51, "zaevorath_roar_facing_up", 0.6f, 0.08f, 2.0f, 0.0f, 25, 35, null),
        FROZEN_EXTRA(80, "zaevorath_short_tail_stomp", 0.6f, 0.08f, 5.0f, 0.0f, 25, 35, null),
        TOMB_EXTRA(105, "zaevorath_head_slam", 0.6f, 0.08f, 9.0f, 0.0f, 25, 35, null),
        COPPER_EXTRA(95, "zaevorath_laser_breath", 0.6f, 0.08f, 3.0f, 0.0f, 25, 35, null),
        STONE_EXTRA(140, "zaevorath_tail_stomp", 0.6f, 0.08f, 5.0f, 0.0f, 25, 35, null),
        MAGNETIC_EXTRA(51, "zaevorath_roar_facing_up", 0.6f, 0.08f, 2.0f, 0.0f, 25, 35, null),
        ARCHAION_EXTRA(51, "zaevorath_roar_facing_up", 0.6f, 0.08f, 2.0f, 0.0f, 25, 35, null),
        ASTERION_EXTRA(80, "zaevorath_short_tail_stomp", 0.6f, 0.08f, 5.0f, 0.0f, 25, 35, null),
        DRAUGR_EXTRA(105, "zaevorath_head_slam", 0.6f, 0.08f, 9.0f, 0.0f, 25, 35, null),
        DWEMER_EXTRA(105, "zaevorath_head_slam", 0.6f, 0.08f, 9.0f, 0.0f, 25, 35, null),
        SANCTUM_EXTRA(95, "zaevorath_laser_breath", 0.6f, 0.08f, 3.0f, 0.0f, 25, 35, null),
        FROZEN_FINALE(103, "zaevorath_mini_ultimates", 1.0f, 0.15f, 1.5f, 0.0f, 55, 60, null),
        TOMB_FINALE(103, "zaevorath_mini_ultimates", 1.0f, 0.15f, 1.5f, 0.0f, 55, 60, null),
        COPPER_FINALE(103, "zaevorath_mini_ultimates", 1.0f, 0.15f, 1.5f, 0.0f, 55, 60, null),
        STONE_FINALE(103, "zaevorath_mini_ultimates", 1.0f, 0.15f, 1.5f, 0.0f, 55, 60, null),
        MAGNETIC_FINALE(103, "zaevorath_mini_ultimates", 1.0f, 0.15f, 1.5f, 0.0f, 55, 60, null),
        ARCHAION_FINALE(103, "zaevorath_mini_ultimates", 1.0f, 0.15f, 1.5f, 0.0f, 55, 60, null),
        ASTERION_FINALE(103, "zaevorath_mini_ultimates", 1.0f, 0.15f, 1.5f, 0.0f, 55, 60, null),
        DRAUGR_FINALE(103, "zaevorath_mini_ultimates", 1.0f, 0.15f, 1.5f, 0.0f, 55, 60, null),
        DWEMER_FINALE(103, "zaevorath_mini_ultimates", 1.0f, 0.15f, 1.5f, 0.0f, 55, 60, null),
        SANCTUM_FINALE(103, "zaevorath_mini_ultimates", 1.0f, 0.15f, 1.5f, 0.0f, 55, 60, null);

        public final AttackAnimationData data;
        public final float damageMultiplier;
        public final float hpBasedDamage;
        public final float attackRange;
        public final float lifesteal;
        public final int minInterval;
        public final int maxInterval;
        public final MultiHitBoxConfig hitBoxes;

        private AttackType(int lengthInTicks, String animationId, float damageMultiplier, float hpBasedDamage, float attackRange, float lifesteal, int minInterval, int maxInterval, MultiHitBoxConfig hitBoxes, int ... attackTimestamps) {
            this.data = new AttackAnimationData(lengthInTicks, animationId, attackTimestamps);
            this.damageMultiplier = damageMultiplier;
            this.hpBasedDamage = hpBasedDamage;
            this.attackRange = attackRange;
            this.lifesteal = lifesteal;
            this.minInterval = minInterval;
            this.maxInterval = maxInterval;
            this.hitBoxes = hitBoxes;
        }
    }

    public static class HitBoxConfig {
        public final double width;
        public final double height;
        public final double forward;
        public final double forwardOffset;
        public final double sideOffset;
        public final double upOffset;

        public HitBoxConfig(double width, double height, double forward, double forwardOffset, double sideOffset, double upOffset) {
            this.width = width;
            this.height = height;
            this.forward = forward;
            this.forwardOffset = forwardOffset;
            this.sideOffset = sideOffset;
            this.upOffset = upOffset;
        }
    }

    public static class MultiHitBoxConfig {
        private final Map<Integer, HitBoxConfig> hitBoxMap = new HashMap<Integer, HitBoxConfig>();
        private final HitBoxConfig defaultBox;

        public MultiHitBoxConfig(HitBoxConfig defaultBox) {
            this.defaultBox = defaultBox;
        }

        public MultiHitBoxConfig addHitBox(int timestamp, HitBoxConfig box) {
            this.hitBoxMap.put(timestamp, box);
            return this;
        }

        public HitBoxConfig getHitBoxForTimestamp(int timestamp) {
            return this.hitBoxMap.getOrDefault(timestamp, this.defaultBox);
        }

        public boolean hasHitBoxes() {
            return this.defaultBox != null || !this.hitBoxMap.isEmpty();
        }
    }

    private record WeightedAttack(int weight, Supplier<AttackType> pick) {
    }
}

