/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.github.L_Ender.cataclysm.client.particle.Options.RingParticleOptions
 *  com.github.alexmodguy.alexscaves.server.misc.ACSoundRegistry
 *  com.groid.cinematics.added.lab.iron.IMagicEntity
 *  com.groid.cinematics.added.lab.iron.MagicManager
 *  com.groid.cinematics.added.lab.iron.AttackAnimationData
 *  com.groid.cinematics.added.lab.iron.SyncAnimationPacket
 *  com.groid.cinematics.added.lab.iron.BlastwaveParticleOptions
 *  com.groid.cinematics.added.lab.iron.SoundRegistry
 *  com.groid.cinematics.added.lab.iron.PacketDistributor
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.Position
 *  net.minecraft.core.particles.ParticleOptions
 *  net.minecraft.core.particles.ParticleTypes
 *  net.minecraft.core.particles.SimpleParticleType
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.sounds.SoundEvent
 *  net.minecraft.sounds.SoundEvents
 *  net.minecraft.util.Mth
 *  net.minecraft.util.RandomSource
 *  net.minecraft.world.InteractionHand
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.ai.attributes.Attributes
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.phys.AABB
 *  net.minecraft.world.phys.Vec3
 *  org.joml.Vector3f
 */
package com.groid.cinematics.added.lab.entity.mobs.confluct;

import com.groid.cinematics.added.lab.api.entity.ai.WarlockAttackGoal;
import com.groid.cinematics.added.lab.api.utils.TOGeneralUtils;
import com.groid.cinematics.added.lab.entity.mobs.confluct.ConfluctAcidAttackHelper;
import com.groid.cinematics.added.lab.entity.mobs.confluct.ConfluctAcidEntity;
import com.groid.cinematics.added.lab.entity.mobs.confluct.abomination_beam.AbominationBeamEntity;
import com.groid.cinematics.added.lab.entity.visual.TOScreenShakeEntity;
import com.groid.cinematics.added.lab.entity.visual.attack_indicator.AttackIndicatorLaserEntity;
import com.groid.cinematics.added.lab.entity.visual.attack_indicator.AttackIndicatorRadiusEntity;
import com.groid.cinematics.added.lab.LabEntities;
import com.groid.cinematics.added.lab.LabParticles;
import com.groid.cinematics.added.lab.LabSounds;
import com.groid.cinematics.added.lab.particle.glowing_enchantment.GlowingEnchantmentParticleOptions;
import com.groid.cinematics.added.lab.particle.jump_indicator.JumpIndicatorParticleOptions;
import com.github.L_Ender.cataclysm.client.particle.Options.RingParticleOptions;
import com.github.alexmodguy.alexscaves.server.misc.ACSoundRegistry;
import com.groid.cinematics.added.lab.iron.IMagicEntity;
import com.groid.cinematics.added.lab.iron.MagicManager;
import com.groid.cinematics.added.lab.iron.AttackAnimationData;
import com.groid.cinematics.added.lab.iron.SyncAnimationPacket;
import com.groid.cinematics.added.lab.iron.BlastwaveParticleOptions;
import com.groid.cinematics.added.lab.iron.SoundRegistry;
import com.groid.cinematics.added.lab.iron.PacketDistributor;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Position;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

public class ConfluctAcidAttackGoal
extends WarlockAttackGoal {
    final ConfluctAcidEntity confluctAcid;
    private static final float BODY_ROTATION_SPEED = 8.0f;
    private static final float HEAD_ROTATION_SPEED = 12.0f;
    private static final float MAX_HEAD_BODY_DIFFERENCE = 45.0f;
    private static final double CLOSE_RANGE_SQR = 4.0;
    private static final double STOP_RANGE_SQR = 2.25;
    private static final boolean DEBUG_HITBOXES = false;
    private int nextFlingTick = -1;
    private int meleeAnimTimer = -1;
    private AttackType currentAttack;
    private AttackType nextAttack;
    private AttackType queueCombo;
    private AttackType lastSpecialAttack = null;
    private float comboChance = 0.3f;

    public ConfluctAcidAttackGoal(ConfluctAcidEntity entity, double speedModifier, int minAttackInterval, int maxAttackInterval, float meleeRange) {
        super((IMagicEntity)entity, speedModifier, minAttackInterval, maxAttackInterval, meleeRange);
        this.confluctAcid = entity;
        this.nextAttack = this.randomizeNextAttack();
        this.wantsToMelee = true;
    }

    private int getAnimationTick() {
        if (this.currentAttack == null || this.meleeAnimTimer < 0) {
            return -1;
        }
        return this.currentAttack.data.lengthInTicks - this.meleeAnimTimer;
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
            this.confluctAcid.isMeleeing = true;
            if (this.currentAttack == AttackType.MELEE_ATTACK) {
                this.handleMeleeAttackLogic(this.getAnimationTick());
            }
            if (this.currentAttack == AttackType.LASER_ATTACK) {
                this.handleLaserAttackLogic(this.getAnimationTick());
            }
            if (this.currentAttack == AttackType.SPIN_ATTACK) {
                this.handleSpinAttackLogic(this.getAnimationTick());
            }
            if (this.currentAttack == AttackType.REPOSITION) {
                this.handleRepositionLogic(this.getAnimationTick());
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

    private void handleMeleeAttackLogic(int animTick) {
        float progress;
        if (animTick >= 12 && animTick <= 16) {
            progress = (float)(animTick - 12) / 4.0f;
            ConfluctAcidAttackHelper.spawnSwipeTrail(this.confluctAcid, progress, true);
        }
        if (animTick >= 28 && animTick <= 32) {
            progress = (float)(animTick - 28) / 4.0f;
            ConfluctAcidAttackHelper.spawnSwipeTrail(this.confluctAcid, progress, false);
        }
        if (animTick == 12 || animTick == 26) {
            this.confluctAcid.level().playSound(null, this.confluctAcid.blockPosition(), (SoundEvent)ACSoundRegistry.CANIAC_SWING.get(), this.confluctAcid.getSoundSource(), 4.0f, 1.2f + this.confluctAcid.getRandom().nextFloat() * 1.5f);
            this.confluctAcid.playSound((SoundEvent)LabSounds.CONFLUCT_SWIPE_MECHANICAL.get(), 2.0f, 1.0f);
        }
        if (animTick == 14 || animTick == 28) {
            Vec3 lookDir = this.confluctAcid.getLookAngle();
            Vec3 dashVec = new Vec3(lookDir.x, 0.0, lookDir.z).normalize().scale(0.55);
            this.confluctAcid.setDeltaMovement(dashVec.x, this.confluctAcid.getDeltaMovement().y, dashVec.z);
        }
        if (animTick == 40) {
            this.spawnTeleportParticles();
            this.confluctAcid.playSound((SoundEvent)LabSounds.SPECTRAL_BLINK_SUCCESS.get(), 2.0f, 1.0f);
            TOScreenShakeEntity.createScreenShake(this.confluctAcid.level(), this.confluctAcid.position(), 12.0f, 0.012f, 8, 0, 5, false);
            this.teleportToTarget();
        }
        if (animTick >= 40 && animTick <= 58) {
            this.confluctAcid.getNavigation().stop();
            this.confluctAcid.setDeltaMovement(0.0, this.confluctAcid.getDeltaMovement().y, 0.0);
            this.confluctAcid.setXxa(0.0f);
            this.confluctAcid.setZza(0.0f);
        }
        if (animTick == 43) {
            this.confluctAcid.level().playSound(null, BlockPos.containing((Position)this.confluctAcid.position()), (SoundEvent)LabSounds.BOSS_ATTACK_WARNING.get(), this.confluctAcid.getSoundSource(), 2.0f, 1.0f);
            AttackIndicatorRadiusEntity indicator = new AttackIndicatorRadiusEntity((EntityType<? extends AttackIndicatorRadiusEntity>)((EntityType)LabEntities.ATTACK_INDICATOR_RADIUS.get()), this.confluctAcid.level());
            indicator.setPos(this.confluctAcid.getX(), this.confluctAcid.getY(), this.confluctAcid.getZ());
            indicator.setRadius(6.5f);
            indicator.setDuration(15);
            indicator.setColor(this.confluctAcid.getElementColorHex());
            indicator.setReverse(false);
            indicator.setFading(true, true);
            this.confluctAcid.level().addFreshEntity(indicator);
            MagicManager.spawnParticles((Level)this.confluctAcid.level(), (ParticleOptions)new JumpIndicatorParticleOptions(2.5f, 10, 3, 5.0f), (double)this.confluctAcid.getX(), (double)(this.confluctAcid.getY() + (double)(this.confluctAcid.getBbHeight() / 2.0f)), (double)this.confluctAcid.getZ(), (int)1, (double)0.0, (double)0.0, (double)0.0, (double)0.0, (boolean)true);
        }
        if (animTick == 50) {
            this.spawnTeleportParticles();
        }
        if (animTick == 56) {
            double radius = 6.5;
            Vec3 impactPos = this.confluctAcid.position();
            MagicManager.spawnParticles((Level)this.confluctAcid.level(), (ParticleOptions)new BlastwaveParticleOptions(this.confluctAcid.getElementColorVector3f(), (float)radius), (double)impactPos.x, (double)(impactPos.y + (double)0.165f), (double)impactPos.z, (int)1, (double)0.0, (double)0.0, (double)0.0, (double)0.0, (boolean)true);
        }
        if (animTick == 58) {
            double radius = 6.5;
            AABB checkBox = new AABB(this.confluctAcid.getX() - radius, this.confluctAcid.getY() - 1.0, this.confluctAcid.getZ() - radius, this.confluctAcid.getX() + radius, this.confluctAcid.getY() + radius, this.confluctAcid.getZ() + radius);
            var nearbyEntities = this.confluctAcid.level().getEntitiesOfClass(LivingEntity.class, checkBox, entity -> entity != this.confluctAcid && entity.isAlive());
            for (LivingEntity entity2 : nearbyEntities) {
                float lifestealAmount;
                double heightDifference = entity2.getY() - this.confluctAcid.getY();
                if (!(heightDifference < 0.45)) continue;
                double baseAttack = this.mob.getAttributeValue(Attributes.ATTACK_DAMAGE);
                float attackDamage = (float)(baseAttack * (double)this.currentAttack.damageMultiplier);
                float hpBasedDamage = entity2.getMaxHealth() * this.currentAttack.hpBasedDamage;
                float totalDamage = attackDamage + hpBasedDamage;
                if (!TOGeneralUtils.isPlayerActuallyBlocking(entity2, (LivingEntity)this.mob) && (lifestealAmount = totalDamage * this.currentAttack.lifesteal) > 0.0f) {
                    this.mob.heal(lifestealAmount);
                }
                entity2.hurt(this.mob.damageSources().mobAttack((LivingEntity)this.mob), totalDamage);
                entity2.invulnerableTime = 0;
            }
            Vec3 impactPos = this.confluctAcid.position();
            this.confluctAcid.level().playSound(null, BlockPos.containing((Position)impactPos), SoundEvents.GENERIC_EXPLODE, this.confluctAcid.getSoundSource(), 2.0f, 0.8f + this.confluctAcid.getRandom().nextFloat() * 0.3f);
            MagicManager.spawnParticles((Level)this.confluctAcid.level(), (ParticleOptions)new BlastwaveParticleOptions(this.confluctAcid.getElementColorVector3f(), (float)radius), (double)impactPos.x, (double)(impactPos.y + (double)0.165f), (double)impactPos.z, (int)1, (double)0.0, (double)0.0, (double)0.0, (double)0.0, (boolean)true);
            ConfluctAcidAttackHelper.spawnSlamFlyingBlocks(this.confluctAcid, impactPos);
            ConfluctAcidAttackHelper.spawnSlamBlockParticles(this.confluctAcid, impactPos, (float)radius);
            ConfluctAcidAttackHelper.spawnSlamElementBubbles(this.confluctAcid, impactPos, (float)radius);
            ConfluctAcidAttackHelper.spawnSlamDustClouds(this.confluctAcid, impactPos, (float)radius);
            TOScreenShakeEntity.createScreenShake(this.confluctAcid.level(), impactPos, (float)(radius * 1.5), 0.025f, 7, 0, 3, false);
        }
    }

    private void handleLaserAttackLogic(int animTick) {
        if (animTick >= 1 && animTick <= 45) {
            ConfluctAcidAttackHelper.spawnLaserChargingParticles(this.confluctAcid);
        }
        if (animTick >= 50 && animTick <= 90) {
            ConfluctAcidAttackHelper.spawnLaserReleaseParticles(this.confluctAcid);
        }
        if (animTick == 1) {
            this.confluctAcid.playSound((SoundEvent)LabSounds.CONFLUCT_LASER_CHARGE.get(), 3.0f, 1.0f);
            AttackIndicatorLaserEntity laserIndicator = new AttackIndicatorLaserEntity(this.confluctAcid.level(), (LivingEntity)this.confluctAcid, 28.0f, 0.24f, this.confluctAcid.getElementColorHex(), 0.75f, 40, true, true, 0.0f, 0.0f, 0.0f, true, 0.85f);
            this.confluctAcid.level().addFreshEntity(laserIndicator);
        }
        if (animTick == 3) {
            TOScreenShakeEntity.createScreenShake(this.confluctAcid.level(), this.confluctAcid.position(), 28.0f, 0.01f, 5, 0, 5, false);
        }
        if (animTick == 26 || animTick == 40) {
            TOScreenShakeEntity.createScreenShake(this.confluctAcid.level(), this.confluctAcid.position(), 28.0f, 0.01f, 6, 0, 7, false);
            Level level = this.confluctAcid.level();
            if (level instanceof ServerLevel) {
                ServerLevel serverLevel = (ServerLevel)level;
                double x = this.confluctAcid.getX();
                double y = this.confluctAcid.getY() + (double)this.confluctAcid.getBbHeight() / 2.0;
                double z = this.confluctAcid.getZ();
                float yaw = (float)Math.toRadians(-this.confluctAcid.yHeadRot);
                float yaw2 = (float)Math.toRadians(-this.confluctAcid.yHeadRot + 180.0f);
                int[] rgb = TOGeneralUtils.hexToRGB255(this.confluctAcid.getElementColorHex());
                serverLevel.sendParticles((ParticleOptions)new RingParticleOptions(yaw, 0.0f, 13, rgb[0], rgb[1], rgb[2], 1.0f, 60.0f, false, 1), x, y, z, 0, 0.0, 0.0, 0.0, 1.0);
                serverLevel.sendParticles((ParticleOptions)new RingParticleOptions(yaw2, 0.0f, 13, rgb[0], rgb[1], rgb[2], 1.0f, 60.0f, false, 1), x, y, z, 0, 0.0, 0.0, 0.0, 1.0);
            }
        }
        if (animTick == 30) {
            Vec3 spawnPos = this.confluctAcid.getEyePosition();
            float yaw = (float)((double)(this.confluctAcid.yHeadRot + 90.0f) * Math.PI / 180.0);
            float pitch = (float)((double)(-this.confluctAcid.getXRot()) * Math.PI / 180.0);
            double baseDamage = this.mob.getAttributeValue(Attributes.ATTACK_DAMAGE);
            float damage = (float)(baseDamage * (double)this.currentAttack.damageMultiplier);
            float hpDamage = this.currentAttack.hpBasedDamage * 100.0f;
            AbominationBeamEntity laserBeamEntity = new AbominationBeamEntity((EntityType<? extends AbominationBeamEntity>)((EntityType)LabEntities.ABOMINATION_BEAM.get()), this.confluctAcid.level(), (LivingEntity)this.confluctAcid, spawnPos.x, spawnPos.y, spawnPos.z, yaw, pitch, 40, 90.0f, damage, hpDamage, this.confluctAcid.getElement().ordinal());
            this.confluctAcid.level().addFreshEntity(laserBeamEntity);
        }
        if (animTick == 45) {
            this.confluctAcid.setTimedRotationLock(55);
        }
        if (animTick == 50) {
            this.confluctAcid.playSound((SoundEvent)LabSounds.CONFLUCT_LASER_SHOOT.get(), 3.0f, 1.0f);
        }
    }

    private void handleSpinAttackLogic(int animTick) {
        if (animTick == 15) {
            Vec3 dashDir = Vec3.directionFromRotation((float)0.0f, (float)this.confluctAcid.yHeadRot);
            this.confluctAcid.setDeltaMovement(dashDir.scale(0.5));
            this.confluctAcid.hurtMarked = true;
            this.confluctAcid.playSound((SoundEvent)ACSoundRegistry.CANIAC_SWING.get(), 4.0f, 0.8f + this.confluctAcid.getRandom().nextFloat() * 1.2f);
        }
        if (animTick == 28) {
            TOScreenShakeEntity.createScreenShake(this.confluctAcid.level(), this.confluctAcid.position(), 15.0f, 0.01f, 5, 0, 2, false);
            this.confluctAcid.playSound(SoundEvents.SLIME_SQUISH, 2.0f, 0.8f + this.confluctAcid.getRandom().nextFloat() * 1.2f);
        }
        if (animTick == 45) {
            this.nextFlingTick = 49 + this.confluctAcid.getRandom().nextInt(5);
        }
        if (animTick >= 45 && animTick <= 185 && animTick % 5 == 0) {
            ConfluctAcidAttackHelper.spawnSpinFlingBlocks(this.confluctAcid);
            this.nextFlingTick = animTick + 4 + this.confluctAcid.getRandom().nextInt(5);
            TOScreenShakeEntity.createScreenShake(this.confluctAcid.level(), this.confluctAcid.position(), 15.0f, 0.008f, 2, 2, 3, true);
            ConfluctAcidAttackHelper.spawnSpinParticles(this.confluctAcid, animTick);
            this.confluctAcid.level().playSound(null, this.confluctAcid.blockPosition(), (SoundEvent)SoundRegistry.ICE_SPIDER_SWING.get(), this.confluctAcid.getSoundSource(), 2.0f, 1.2f + this.confluctAcid.getRandom().nextFloat() * 1.5f);
        }
        if (animTick >= 45 && animTick <= 185 && animTick % 40 == 0) {
            this.confluctAcid.playSound((SoundEvent)LabSounds.CONFLUCT_SWIPE_MECHANICAL.get(), 2.0f, 0.8f + this.confluctAcid.getRandom().nextFloat() * 1.2f);
        }
        if (animTick >= 55 && animTick <= 175 && this.target != null && this.target.isAlive()) {
            Vec3 dir = this.target.position().subtract(this.confluctAcid.position()).normalize();
            this.confluctAcid.setDeltaMovement(dir.scale(0.2));
            this.confluctAcid.hurtMarked = true;
        }
        if (animTick == 186) {
            this.confluctAcid.playSound((SoundEvent)LabSounds.SPECTRAL_BLINK_SUCCESS.get(), 2.0f, 1.0f);
        }
    }

    private void handleRepositionLogic(int animTick) {
        if (animTick == 5) {
            this.confluctAcid.playSound((SoundEvent)LabSounds.SPECTRAL_BLINK_SUCCESS.get(), 2.0f, 1.0f);
            TOScreenShakeEntity.createScreenShake(this.confluctAcid.level(), this.confluctAcid.position(), 12.0f, 0.012f, 8, 0, 5, false);
            this.spawnTeleportParticles();
        }
        if (animTick >= 5 && animTick <= 16) {
            this.confluctAcid.getNavigation().stop();
            this.confluctAcid.setXxa(0.0f);
            this.confluctAcid.setZza(0.0f);
            Vec3 lookDir = Vec3.directionFromRotation((float)0.0f, (float)this.confluctAcid.yHeadRot);
            Vec3 backDir = new Vec3(-lookDir.x, 0.0, -lookDir.z).normalize();
            float progress = (float)(animTick - 5) / 11.0f;
            double speed = 0.6 + (double)progress * 0.55;
            this.confluctAcid.setDeltaMovement(backDir.x * speed, this.confluctAcid.getDeltaMovement().y, backDir.z * speed);
            this.confluctAcid.hurtMarked = true;
        }
        if (animTick == 21) {
            this.confluctAcid.setDeltaMovement(0.0, this.confluctAcid.getDeltaMovement().y, 0.0);
            this.queueCombo = AttackType.LASER_ATTACK;
            this.lastSpecialAttack = AttackType.LASER_ATTACK;
            this.meleeAttackDelay = 0;
        }
    }

    private void teleportToTarget() {
        if (this.target == null) {
            return;
        }
        Vec3 targetPos = this.target.position();
        Vec3 lookDir = this.confluctAcid.getLookAngle();
        Vec3 forward = new Vec3(lookDir.x, 0.0, lookDir.z).normalize();
        Vec3 spawnPos = targetPos.subtract(forward.scale(2.0));
        this.confluctAcid.teleportTo(spawnPos.x, spawnPos.y, spawnPos.z);
    }

    private void spawnTeleportParticles() {
        int i;
        if (this.confluctAcid.level().isClientSide) {
            return;
        }
        Vec3 pos = this.confluctAcid.position();
        double width = this.confluctAcid.getBbWidth();
        double height = this.confluctAcid.getBbHeight();
        RandomSource rand = this.confluctAcid.getRandom();
        Vector3f elementColor = this.confluctAcid.getElementColorVector3f();
        SimpleParticleType bubbleParticle = switch (this.confluctAcid.getElement()) {
            default -> throw new IncompatibleClassChangeError();
            case FIRE -> ParticleTypes.LAVA;
            case AQUA -> (SimpleParticleType)LabParticles.WATER_BUBBLE_ENERGY_PARTICLE.get();
            case NATURE -> (SimpleParticleType)LabParticles.ACID_BUBBLE_ENERGY_PARTICLE.get();
        };
        for (i = 0; i < 40; ++i) {
            int lifetime = 10 + rand.nextInt(10);
            double xOffset = (rand.nextDouble() - 0.5) * width * 2.5;
            double yOffset = rand.nextDouble() * height * 1.3;
            double zOffset = (rand.nextDouble() - 0.5) * width * 2.5;
            double dx = (rand.nextDouble() - 0.5) * 0.15;
            double dy = (rand.nextDouble() - 0.5) * 0.15;
            double dz = (rand.nextDouble() - 0.5) * 0.15;
            MagicManager.spawnParticles((Level)this.confluctAcid.level(), (ParticleOptions)new GlowingEnchantmentParticleOptions(elementColor, 0.08f, false, lifetime), (double)(pos.x + xOffset), (double)(pos.y + yOffset), (double)(pos.z + zOffset), (int)1, (double)dx, (double)dy, (double)dz, (double)0.4, (boolean)true);
        }
        for (i = 0; i < 15; ++i) {
            double xOffset = (rand.nextDouble() - 0.5) * width * 2.5;
            double yOffset = rand.nextDouble() * height * 1.3;
            double zOffset = (rand.nextDouble() - 0.5) * width * 2.5;
            double dx = (rand.nextDouble() - 0.5) * 0.2;
            double dy = rand.nextDouble() * 0.15;
            double dz = (rand.nextDouble() - 0.5) * 0.2;
            MagicManager.spawnParticles((Level)this.confluctAcid.level(), (ParticleOptions)bubbleParticle, (double)(pos.x + xOffset), (double)(pos.y + yOffset), (double)(pos.z + zOffset), (int)1, (double)dx, (double)dy, (double)dz, (double)0.2, (boolean)false);
        }
    }

    private boolean isPointInOrientedBox(Vec3 point, HitBoxConfig config) {
        Vec3 entityPos = this.confluctAcid.position();
        Vec3 lookDir = this.confluctAcid.getLookAngle();
        Vec3 forward = new Vec3(lookDir.x, 0.0, lookDir.z).normalize();
        Vec3 right = forward.cross(new Vec3(0.0, 1.0, 0.0)).normalize();
        Vec3 up = new Vec3(0.0, 1.0, 0.0);
        Vec3 boxCenter = entityPos.add(forward.scale(config.forwardOffset)).add(right.scale(config.sideOffset)).add(0.0, config.upOffset, 0.0);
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
        Vec3 entityPos = this.confluctAcid.position();
        Vec3 lookDir = this.confluctAcid.getLookAngle();
        Vec3 forward = new Vec3(lookDir.x, 0.0, lookDir.z).normalize();
        Vec3 right = forward.cross(new Vec3(0.0, 1.0, 0.0)).normalize();
        Vec3 boxCenter = entityPos.add(forward.scale(config.forwardOffset)).add(right.scale(config.sideOffset)).add(0.0, config.upOffset, 0.0);
        double maxHorizontalExtent = Math.sqrt(config.forward * config.forward + config.width * config.width) / 2.0;
        return new AABB(boxCenter.x - maxHorizontalExtent, boxCenter.y - config.height / 2.0, boxCenter.z - maxHorizontalExtent, boxCenter.x + maxHorizontalExtent, boxCenter.y + config.height / 2.0, boxCenter.z + maxHorizontalExtent);
    }

    private void visualizeOrientedHitBox(HitBoxConfig config) {
        if (config == null || this.confluctAcid.level().isClientSide) {
            return;
        }
        Vec3 entityPos = this.confluctAcid.position();
        Vec3 lookDir = this.confluctAcid.getLookAngle();
        Vec3 forward = new Vec3(lookDir.x, 0.0, lookDir.z).normalize();
        Vec3 right = forward.cross(new Vec3(0.0, 1.0, 0.0)).normalize();
        Vec3 up = new Vec3(0.0, 1.0, 0.0);
        Vec3 boxCenter = entityPos.add(forward.scale(config.forwardOffset)).add(right.scale(config.sideOffset)).add(0.0, config.upOffset, 0.0);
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
            MagicManager.spawnParticles((Level)this.confluctAcid.level(), (ParticleOptions)ParticleTypes.FLAME, (double)point.x, (double)point.y, (double)point.z, (int)1, (double)0.0, (double)0.0, (double)0.0, (double)0.0, (boolean)true);
        }
    }

    private void performMeleeAttack(double distanceSquared) {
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
        AABB broadPhaseAABB = this.calculateBroadPhaseAABB(hitBoxConfig);
        if (broadPhaseAABB == null) {
            return;
        }
        var potentialEntities = this.confluctAcid.level().getEntitiesOfClass(LivingEntity.class, broadPhaseAABB, entity -> entity != this.confluctAcid && entity.isAlive());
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
            float totalDamage = attackDamage + hpBasedDamage;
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
            float totalDamage = attackDamage + hpBasedDamage;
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
        AttackType result;
        double dist;
        ArrayList<int[]> pool = new ArrayList<int[]>();
        double d = dist = this.target != null ? (double)this.confluctAcid.distanceTo(this.target) : 0.0;
        if (dist > 6.0) {
            this.add(pool, AttackType.MELEE_ATTACK, 20);
            if (this.lastSpecialAttack != AttackType.SPIN_ATTACK) {
                this.add(pool, AttackType.SPIN_ATTACK, 30);
            }
            if (this.lastSpecialAttack != AttackType.LASER_ATTACK) {
                this.add(pool, AttackType.LASER_ATTACK, 50);
            }
        } else {
            this.add(pool, AttackType.MELEE_ATTACK, 50);
            this.add(pool, AttackType.REPOSITION, 30);
            if (this.lastSpecialAttack != AttackType.SPIN_ATTACK) {
                this.add(pool, AttackType.SPIN_ATTACK, 20);
            }
            if (this.lastSpecialAttack != AttackType.LASER_ATTACK) {
                this.add(pool, AttackType.LASER_ATTACK, 15);
            }
        }
        if ((result = this.rollWeighted(this.confluctAcid.getRandom(), pool)) != AttackType.MELEE_ATTACK && result != AttackType.REPOSITION) {
            this.lastSpecialAttack = result;
        }
        return result;
    }

    private void add(List<int[]> pool, AttackType attack, int weight) {
        pool.add(new int[]{attack.ordinal(), weight});
    }

    private AttackType rollWeighted(RandomSource rand, List<int[]> pool) {
        int total = 0;
        for (int[] entry : pool) {
            total += entry[1];
        }
        int roll = rand.nextInt(total);
        int cursor = 0;
        for (int[] entry : pool) {
            if (roll >= (cursor += entry[1])) continue;
            return AttackType.values()[entry[0]];
        }
        return AttackType.MELEE_ATTACK;
    }

    @Override
    protected void doMeleeAction() {
        this.currentAttack = this.nextAttack;
        if (this.currentAttack != null) {
            this.mob.swing(InteractionHand.MAIN_HAND);
            this.meleeAnimTimer = this.currentAttack.data.lengthInTicks;
            PacketDistributor.sendToPlayersTrackingEntity(this.confluctAcid, new SyncAnimationPacket(this.currentAttack.toString(), this.confluctAcid));
        }
    }

    public void stopMeleeAction() {
        if (this.currentAttack != null) {
            this.meleeAnimTimer = 0;
            PacketDistributor.sendToPlayersTrackingEntity(this.confluctAcid, new SyncAnimationPacket("", this.confluctAcid));
        }
    }

    @Override
    protected void doMovement(double distanceSquared) {
        if (this.target == null || this.target.isDeadOrDying()) {
            this.mob.getNavigation().stop();
            return;
        }
        double baseSpeed = (this.spellCastingMob.isCasting() ? 0.75 : 1.0) * this.speedModifier;
        if (this.meleeAnimTimer > 0 && this.currentAttack != null) {
            baseSpeed *= (double)this.currentAttack.movementMultiplier;
        }
        float meleeRange = this.meleeRange();
        float meleeRangeSqr = meleeRange * meleeRange;
        if (this.seeTime >= 5) {
            this.mob.getNavigation().stop();
            this.mob.setXxa(0.0f);
            if (distanceSquared <= 2.25) {
                return;
            }
            float forward = distanceSquared > (double)(meleeRangeSqr * 9.0f) ? (float)baseSpeed * 2.0f : (distanceSquared > (double)meleeRangeSqr ? (float)baseSpeed * 1.3f : (float)baseSpeed * 0.4f);
            this.mob.getMoveControl().strafe(forward, 0.0f);
        } else {
            if (this.mob.tickCount % 5 == 0) {
                this.mob.setXxa(0.0f);
                this.mob.getNavigation().moveTo(this.target, baseSpeed);
            }
            if (this.mob.onGround() && this.mob.horizontalCollision && this.mob.getNavigation().isDone()) {
                this.mob.getJumpControl().jump();
            }
        }
    }

    public ConfluctAcidAttackGoal setComboChance(float chance) {
        this.comboChance = chance;
        return this;
    }

    public boolean canContinueToUse() {
        return super.canContinueToUse() || this.meleeAnimTimer > 0;
    }

    @Override
    public void tick() {
        super.tick();
        this.forceFaceTarget();
    }

    @Override
    public void stop() {
        super.stop();
        this.meleeAnimTimer = -1;
        this.queueCombo = null;
    }

    private void forceFaceTarget() {
        if (this.target == null) {
            return;
        }
        if (this.confluctAcid.isRotationLocked()) {
            return;
        }
        double dx = this.target.getX() - this.mob.getX();
        double dz = this.target.getZ() - this.mob.getZ();
        float targetAngle = (float)(Mth.atan2((double)dz, (double)dx) * 57.29577951308232) - 90.0f;
        targetAngle = Mth.wrapDegrees((float)targetAngle);
        float currentBodyRot = Mth.wrapDegrees((float)this.mob.yBodyRot);
        float currentHeadRot = Mth.wrapDegrees((float)this.mob.yHeadRot);
        float headDelta = Mth.wrapDegrees((float)(targetAngle - currentHeadRot));
        float headRotationStep = Mth.clamp((float)headDelta, (float)-12.0f, (float)12.0f);
        float newHeadRot = currentHeadRot + headRotationStep;
        float newBodyRot = ConfluctAcidAttackGoal.getNewBodyRot(newHeadRot, currentBodyRot, targetAngle);
        this.mob.setYBodyRot(newBodyRot);
        this.mob.setYHeadRot(newHeadRot);
        this.mob.setYRot(newBodyRot);
    }

    private static float getNewBodyRot(float newHeadRot, float currentBodyRot, float targetAngle) {
        float headBodyDifference = Mth.wrapDegrees((float)(newHeadRot - currentBodyRot));
        float bodyDelta = Mth.wrapDegrees((float)(targetAngle - currentBodyRot));
        float bodyRotationStep = Math.abs(headBodyDifference) > 45.0f ? Mth.clamp((float)bodyDelta, (float)-8.0f, (float)8.0f) : Mth.clamp((float)bodyDelta, (float)-2.4f, (float)2.4f);
        return currentBodyRot + bodyRotationStep;
    }

    public static enum AttackType {
        MELEE_ATTACK(65, "melee_attack", 1.0f, 0.25f, 0.1f, 4.0f, 0.15f, new MultiHitBoxConfig(null).addHitBox(16, new HitBoxConfig(2.75, 3.0, 5.5, 1.5, 0.0, 1.5)).addHitBox(30, new HitBoxConfig(2.75, 3.0, 5.5, 1.5, 0.0, 1.5)), 16, 30),
        LASER_ATTACK(115, "laser_thingy", 0.0f, 0.25f, 0.05f, 2.0f, 0.15f, null, 50, 90),
        SPIN_ATTACK(215, "bayblade", 1.0f, 0.2f, 0.15f, 5.0f, 0.25f, new MultiHitBoxConfig(null).addHitBox(45, new HitBoxConfig(5.0, 4.0, 5.0, 0.0, 0.0, 2.0)).addHitBox(50, new HitBoxConfig(5.0, 4.0, 5.0, 0.0, 0.0, 2.0)).addHitBox(55, new HitBoxConfig(5.0, 4.0, 5.0, 0.0, 0.0, 2.0)).addHitBox(60, new HitBoxConfig(5.0, 4.0, 5.0, 0.0, 0.0, 2.0)).addHitBox(65, new HitBoxConfig(5.0, 4.0, 5.0, 0.0, 0.0, 2.0)).addHitBox(70, new HitBoxConfig(5.0, 4.0, 5.0, 0.0, 0.0, 2.0)).addHitBox(75, new HitBoxConfig(5.0, 4.0, 5.0, 0.0, 0.0, 2.0)).addHitBox(80, new HitBoxConfig(5.0, 4.0, 5.0, 0.0, 0.0, 2.0)).addHitBox(85, new HitBoxConfig(5.0, 4.0, 5.0, 0.0, 0.0, 2.0)).addHitBox(90, new HitBoxConfig(5.0, 4.0, 5.0, 0.0, 0.0, 2.0)).addHitBox(95, new HitBoxConfig(5.0, 4.0, 5.0, 0.0, 0.0, 2.0)).addHitBox(100, new HitBoxConfig(5.0, 4.0, 5.0, 0.0, 0.0, 2.0)).addHitBox(105, new HitBoxConfig(5.0, 4.0, 5.0, 0.0, 0.0, 2.0)).addHitBox(110, new HitBoxConfig(5.0, 4.0, 5.0, 0.0, 0.0, 2.0)).addHitBox(115, new HitBoxConfig(5.0, 4.0, 5.0, 0.0, 0.0, 2.0)).addHitBox(120, new HitBoxConfig(5.0, 4.0, 5.0, 0.0, 0.0, 2.0)).addHitBox(125, new HitBoxConfig(5.0, 4.0, 5.0, 0.0, 0.0, 2.0)).addHitBox(130, new HitBoxConfig(5.0, 4.0, 5.0, 0.0, 0.0, 2.0)).addHitBox(135, new HitBoxConfig(5.0, 4.0, 5.0, 0.0, 0.0, 2.0)).addHitBox(140, new HitBoxConfig(5.0, 4.0, 5.0, 0.0, 0.0, 2.0)).addHitBox(145, new HitBoxConfig(5.0, 4.0, 5.0, 0.0, 0.0, 2.0)).addHitBox(150, new HitBoxConfig(5.0, 4.0, 5.0, 0.0, 0.0, 2.0)).addHitBox(155, new HitBoxConfig(5.0, 4.0, 5.0, 0.0, 0.0, 2.0)).addHitBox(160, new HitBoxConfig(5.0, 4.0, 5.0, 0.0, 0.0, 2.0)).addHitBox(165, new HitBoxConfig(5.0, 4.0, 5.0, 0.0, 0.0, 2.0)).addHitBox(170, new HitBoxConfig(5.0, 4.0, 5.0, 0.0, 0.0, 2.0)).addHitBox(175, new HitBoxConfig(5.0, 4.0, 5.0, 0.0, 0.0, 2.0)).addHitBox(180, new HitBoxConfig(5.0, 4.0, 5.0, 0.0, 0.0, 2.0)).addHitBox(185, new HitBoxConfig(5.0, 4.0, 5.0, 0.0, 0.0, 2.0)), 45, 50, 55, 60, 65, 70, 75, 80, 85, 90, 95, 100, 105, 110, 115, 120, 125, 130, 135, 140, 145, 150, 155, 160, 165, 170, 175, 180, 185),
        REPOSITION(25, "basic_reposition", 0.0f, 0.0f, 0.0f, 4.0f, 0.0f, null, new int[0]);

        public final AttackAnimationData data;
        public final float movementMultiplier;
        public final float damageMultiplier;
        public final float hpBasedDamage;
        public final float attackRange;
        public final float lifesteal;
        public final MultiHitBoxConfig hitBoxes;

        private AttackType(int lengthInTicks, String animationId, float movementMultiplier, float damageMultiplier, float hpBasedDamage, float attackRange, float lifesteal, MultiHitBoxConfig hitBoxes, int ... attackTimestamps) {
            this.data = new AttackAnimationData(lengthInTicks, animationId, attackTimestamps);
            this.movementMultiplier = movementMultiplier;
            this.damageMultiplier = damageMultiplier;
            this.hpBasedDamage = hpBasedDamage;
            this.attackRange = attackRange;
            this.lifesteal = lifesteal;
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
}

