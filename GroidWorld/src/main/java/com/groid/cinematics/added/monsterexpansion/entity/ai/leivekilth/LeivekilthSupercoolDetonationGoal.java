package com.groid.cinematics.added.monsterexpansion.entity.ai.leivekilth;

import java.util.EnumSet;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import com.groid.cinematics.added.monsterexpansion.entity.custom.AbstractLargeMonster;
import com.groid.cinematics.added.monsterexpansion.entity.custom.LeivekilthEntity;
import com.groid.cinematics.added.monsterexpansion.entity.custom.projectile.IceSpikeMarkerEntity;
import com.groid.cinematics.added.monsterexpansion.entity.util.DamageTypes;
import com.groid.cinematics.added.monsterexpansion.network.GenericParticlePacket;
import com.groid.cinematics.added.monsterexpansion.network.ModNetwork;
import com.groid.cinematics.added.monsterexpansion.network.ScreenShakePacket;
import com.groid.cinematics.added.monsterexpansion.particles.ModParticles;
import com.groid.cinematics.added.monsterexpansion.particles.options.ColorParticleOptions;
import com.groid.cinematics.added.monsterexpansion.sounds.ModSounds;
import com.groid.cinematics.added.monsterexpansion.util.AttackDefinition;

public class LeivekilthSupercoolDetonationGoal extends Goal {
   private LeivekilthEntity leivekilth;
   private int tickCount = 0;
   private int explosionTick = 0;
   private boolean isExecuting = false;
   private boolean isExploding = false;
   private Vec3 impactLocation;
   private static final int NUM_RINGS = 10;
   private static final int SPIKES_PER_RING = 8;
   private static final double INITIAL_RADIUS = 2.5D;
   private static final double RADIUS_STEP = 5.0D;
   private static final int TICKS_BETWEEN_RINGS = 3;
   private static final int FREEZE_RADIUS = 8;

   public LeivekilthSupercoolDetonationGoal(LeivekilthEntity leivekilth) {
      this.leivekilth = leivekilth;
      this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
   }

   public boolean canUse() {
      return this.leivekilth.getTarget() != null && this.leivekilth.getCurrentAbility() == LeivekilthEntity.Ability.SUPERCOOL_DETONATION;
   }

   public boolean canContinueToUse() {
      return this.isExecuting && this.leivekilth.getCurrentAbility() == LeivekilthEntity.Ability.SUPERCOOL_DETONATION;
   }

   public void start() {
      this.tickCount = 0;
      this.explosionTick = 0;
      this.isExecuting = true;
      this.leivekilth.getNavigation().stop();
      this.leivekilth.setDeltaMovement(Vec3.ZERO);
      this.leivekilth.setRotationManual(true);
      this.leivekilth.setBlowHoleActive(false);
      this.isExploding = false;
      this.impactLocation = this.findGroundBelow(this.leivekilth.getX(), this.leivekilth.getY(), this.leivekilth.getZ());
   }

   public void stop() {
      this.isExecuting = false;
      this.leivekilth.setDeltaMovement(Vec3.ZERO);
      if (this.leivekilth.getCurrentAbility() == LeivekilthEntity.Ability.SUPERCOOL_DETONATION) {
         this.leivekilth.setCurrentAbility(LeivekilthEntity.Ability.NONE);
         this.leivekilth.setRotationManual(false);
      }

      this.leivekilth.toggleIceBreath(false);
      this.leivekilth.disableFly();
      this.leivekilth.setBlowHoleActive(false);
      this.leivekilth.toggleSuperBlowhole(false);
      this.leivekilth.setRightUpperIceBroken(false);
      this.leivekilth.setRightLowerIceBroken(false);
      this.leivekilth.setLeftUpperIceBroken(false);
      this.leivekilth.setLeftLowerIceBroken(false);
   }

   public void tick() {
      ++this.tickCount;
      if (this.tickCount == 10) {
         this.leivekilth.toggleSuperBlowhole(true);
      }

      if (this.tickCount == 60) {
         this.leivekilth.toggleSuperBlowhole(false);
         this.isExploding = true;
         this.explosionTick = 0;
         this.impactLocation = this.findGroundBelow(this.leivekilth.getX(), this.leivekilth.getY(), this.leivekilth.getZ());
         AttackDefinition attackDefinition = (new AttackDefinition.Builder()).damage(10.0F).knockback(AbstractLargeMonster.KnockbackType.STANDARD, 1.0D).ignoreShield().withElement(DamageTypes.ElementType.ICE).stun(75).build();
         this.leivekilth.dealDamageInOrientedBox(this.impactLocation, Vec3.ZERO, 60.0D, 60.0D, 60.0D, attackDefinition);
         this.leivekilth.level().playSound((Player)null, this.impactLocation.x(), this.impactLocation.y(), this.impactLocation.z(), (SoundEvent)ModSounds.GENERIC_LARGE_EXPLOSION.get(), this.leivekilth.getSoundSource(), 5.0F, 0.9F);
         ModNetwork.sendToClientsTracking(new ScreenShakePacket(200, 5.0F), this.leivekilth);
         this.spawnImpactParticles();
      }

      if (this.isExploding) {
         ++this.explosionTick;
         if (this.explosionTick % 3 == 0) {
            int ringIndex = this.explosionTick / 3;
            if (ringIndex <= 10) {
               this.spawnSpikeRing(ringIndex);
               this.spawnShardParticles(ringIndex);
               this.spawnSmallImpactParticles();
               this.spawnSmallMistParticles(ringIndex);
            }
         }
      }

      if (this.tickCount == 70) {
         this.leivekilth.disableFly();
      }

      if (this.tickCount == 90) {
         this.isExploding = false;
      }

      if (this.tickCount >= 102) {
         this.isExecuting = false;
      }

   }

   private void spawnImpactParticles() {
      if (this.impactLocation != null) {
         int particleCount = 100;

         for(int j = 0; j < particleCount; ++j) {
            double theta = this.leivekilth.getRandom().nextDouble() * 3.141592653589793D * 2.0D;
            double phi = Math.acos(2.0D * this.leivekilth.getRandom().nextDouble() - 1.0D);
            double x = Math.sin(phi) * Math.cos(theta);
            double y = Math.cos(phi);
            double z = Math.sin(phi) * Math.sin(theta);
            Vec3 direction = new Vec3(x, y, z);
            double speed = 5.0D + this.leivekilth.getRandom().nextDouble() * 1.5D;
            Vec3 velocity = direction.scale(speed);
            ColorParticleOptions options = new ColorParticleOptions((ParticleType)ModParticles.CORE_MIST.get(), 1.0F, 1.0F, 1.0F, 0.5F, -1);
            ModNetwork.sendToClientsTracking(new GenericParticlePacket(options, this.impactLocation, velocity, true), this.leivekilth);
         }

      }
   }

   private void spawnSmallImpactParticles() {
      if (this.impactLocation != null) {
         int particleCount = 20;

         for(int j = 0; j < particleCount; ++j) {
            double theta = this.leivekilth.getRandom().nextDouble() * 3.141592653589793D * 2.0D;
            double phi = Math.acos(2.0D * this.leivekilth.getRandom().nextDouble() - 1.0D);
            double x = Math.sin(phi) * Math.cos(theta);
            double y = Math.cos(phi);
            double z = Math.sin(phi) * Math.sin(theta);
            Vec3 direction = new Vec3(x, y, z);
            double speed = 2.5D + this.leivekilth.getRandom().nextDouble() * 1.5D;
            Vec3 velocity = direction.scale(speed);
            ColorParticleOptions options = new ColorParticleOptions((ParticleType)ModParticles.CORE_MIST.get(), 1.0F, 1.0F, 1.0F, 0.5F, -1);
            ModNetwork.sendToClientsTracking(new GenericParticlePacket(options, this.impactLocation.add(new Vec3(0.0D, 1.0D, 0.0D)), velocity, true), this.leivekilth);
         }

      }
   }

   private void spawnShardParticles(int ringIndex) {
      if (this.impactLocation != null) {
         int particleCount = 100 + ringIndex * 15;

         for(int j = 0; j < particleCount; ++j) {
            double randomAngle = this.leivekilth.getRandom().nextDouble() * 3.141592653589793D * 2.0D;
            Vec3 direction = new Vec3(Math.cos(randomAngle), 0.0D, Math.sin(randomAngle));
            double upSpeed = 0.1D + this.leivekilth.getRandom().nextDouble() * 0.5D;
            double speed = 3.0D + this.leivekilth.getRandom().nextDouble() * 0.8D;
            Vec3 velocity = direction.scale(speed).add(0.0D, upSpeed, 0.0D);
            ColorParticleOptions options = new ColorParticleOptions((ParticleType)ModParticles.ICE_SHARD.get(), 1.0F, 1.0F, 1.0F, 0.3F, -1);
            ModNetwork.sendToClientsTracking(new GenericParticlePacket(options, this.impactLocation, velocity, true), this.leivekilth);
         }

      }
   }

   private void spawnSmallMistParticles(int ringIndex) {
      if (this.impactLocation != null) {
         int particleCount = 100 + ringIndex * 15;

         for(int j = 0; j < particleCount; ++j) {
            double randomAngle = this.leivekilth.getRandom().nextDouble() * 3.141592653589793D * 2.0D;
            Vec3 direction = new Vec3(Math.cos(randomAngle), 0.0D, Math.sin(randomAngle));
            double upSpeed = 0.1D + this.leivekilth.getRandom().nextDouble() * 0.5D;
            double speed = 7.0D + this.leivekilth.getRandom().nextDouble() * 0.8D;
            Vec3 velocity = direction.scale(speed).add(0.0D, upSpeed, 0.0D);
            ColorParticleOptions options = new ColorParticleOptions((ParticleType)ModParticles.DRIVING_WIND.get(), 1.0F, 0.97F, 1.0F, 1.0F, -1);
            ModNetwork.sendToClientsTracking(new GenericParticlePacket(options, this.impactLocation, velocity, true), this.leivekilth);
         }

      }
   }

   private void spawnSpikeRing(int ringIndex) {
      if (!this.leivekilth.level().isClientSide && this.impactLocation != null) {
         LivingEntity owner = this.leivekilth;
         double currentRadius = 2.5D + (double)ringIndex * 5.0D;
         int spikesInThisRing = 8 + ringIndex * 6;
         double angleOffset = ringIndex % 2 == 0 ? 0.0D : 3.141592653589793D / (double)spikesInThisRing;

         for(int i = 0; i < spikesInThisRing; ++i) {
            double angle = 6.283185307179586D / (double)spikesInThisRing * (double)i + angleOffset;
            double xOffset = Math.cos(angle) * currentRadius;
            double zOffset = Math.sin(angle) * currentRadius;
            Vec3 spawnPos = new Vec3(this.impactLocation.x() + xOffset, this.impactLocation.y(), this.impactLocation.z() + zOffset);
            float yaw = (float)(Mth.atan2(xOffset, zOffset) * 57.29577951308232D);
            IceSpikeMarkerEntity marker = new IceSpikeMarkerEntity(this.leivekilth.level(), spawnPos, yaw, owner);
            this.leivekilth.level().addFreshEntity(marker);
         }

      }
   }

   private Vec3 findGroundBelow(double x, double y, double z) {
      Vec3 start = new Vec3(x, y, z);
      Vec3 end = new Vec3(x, (double)this.leivekilth.level().getMinBuildHeight(), z);
      BlockHitResult result = this.leivekilth.level().clip(new ClipContext(start, end, Block.COLLIDER, Fluid.NONE, this.leivekilth));
      return result.getLocation();
   }
}
