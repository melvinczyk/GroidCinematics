package com.groid.cinematics.added.monsterexpansion.entity.ai.rhyza;

import com.google.common.collect.Lists;
import java.util.EnumSet;
import java.util.List;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import com.groid.cinematics.added.monsterexpansion.effect.ModEffects;
import com.groid.cinematics.added.monsterexpansion.entity.custom.AbstractLargeMonster;
import com.groid.cinematics.added.monsterexpansion.entity.custom.RhyzaEntity;
import com.groid.cinematics.added.monsterexpansion.network.FlashbangSequencePacket;
import com.groid.cinematics.added.monsterexpansion.network.GenericParticlePacket;
import com.groid.cinematics.added.monsterexpansion.network.ModNetwork;
import com.groid.cinematics.added.monsterexpansion.network.SoundPacket;
import com.groid.cinematics.added.monsterexpansion.particles.ModParticles;
import com.groid.cinematics.added.monsterexpansion.sounds.ModSounds;

public class RhyzaFlashGoal extends Goal {
   private RhyzaEntity rhyza;
   private int tickCount = 0;
   private final List<ServerPlayer> playersToBlind = Lists.newArrayList();
   public RhyzaFlashGoal.Phase currentPhase;
   private boolean isExecuting = false;

   public RhyzaFlashGoal(RhyzaEntity rhyza) {
      this.rhyza = rhyza;
      this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
   }

   public boolean canUse() {
      return this.rhyza.getTarget() != null && this.rhyza.getCurrentAbility() == RhyzaEntity.Ability.FLASH;
   }

   public boolean canContinueToUse() {
      return this.isExecuting && this.rhyza.getCurrentAbility() == RhyzaEntity.Ability.FLASH;
   }

   public void start() {
      this.tickCount = 0;
      this.isExecuting = true;
      this.rhyza.getNavigation().stop();
      this.rhyza.setDeltaMovement(Vec3.ZERO);
      this.rhyza.setRotationManual(true);
      this.playersToBlind.clear();
      this.rhyza.startTrackingEntity(this.rhyza.getTarget(), 30, 5.0F);
      LivingEntity target = this.rhyza.getTarget();
      if (target != null) {
         Vec3 playerLook = target.getViewVector(1.0F);
         Vec3 playerEyePos = target.getEyePosition();
         Vec3 leftDir = this.rhyza.getLookAngle().cross(new Vec3(0.0D, -1.0D, 0.0D)).normalize();
         Vec3 rightDir = leftDir.scale(-1.0D);
         Vec3 futurePosLeft = this.rhyza.position().add(leftDir.scale(5.0D));
         Vec3 futurePosRight = this.rhyza.position().add(rightDir.scale(5.0D));
         Vec3 toFutureLeft = futurePosLeft.subtract(playerEyePos).normalize();
         Vec3 toFutureRight = futurePosRight.subtract(playerEyePos).normalize();
         double dotLeft = playerLook.dot(toFutureLeft);
         double dotRight = playerLook.dot(toFutureRight);
         this.currentPhase = dotLeft > dotRight ? RhyzaFlashGoal.Phase.LEFT : RhyzaFlashGoal.Phase.RIGHT;
         this.rhyza.setFlashState(dotLeft > dotRight ? RhyzaEntity.FlashState.LEFT.ordinal() : RhyzaEntity.FlashState.RIGHT.ordinal());
      } else {
         this.currentPhase = this.rhyza.getRandom().nextBoolean() ? RhyzaFlashGoal.Phase.LEFT : RhyzaFlashGoal.Phase.RIGHT;
         this.rhyza.setFlashState(this.rhyza.getRandom().nextBoolean() ? RhyzaEntity.FlashState.LEFT.ordinal() : RhyzaEntity.FlashState.RIGHT.ordinal());
      }

   }

   public void stop() {
      this.isExecuting = false;
      this.rhyza.setDeltaMovement(Vec3.ZERO);
      if (this.rhyza.getCurrentAbility() == RhyzaEntity.Ability.FLASH) {
         this.rhyza.setCurrentAbility(RhyzaEntity.Ability.NONE);
      }

      this.rhyza.setRotationManual(false);
      this.playersToBlind.clear();
      this.rhyza.setFlashState(RhyzaEntity.FlashState.NONE.ordinal());
      this.currentPhase = null;
   }

   public void tick() {
      ++this.tickCount;
      switch (this.currentPhase) {
         case LEFT:
            if (this.tickCount > 4 && this.tickCount <= 17) {
               Vec3 retreatVector = this.rhyza.getLookAngle().cross(new Vec3(0.0D, -1.0D, 0.0D)).normalize();
               this.rhyza.setDeltaMovement(retreatVector.scale(1.0D).x, this.rhyza.getDeltaMovement().y, retreatVector.scale(1.0D).z);
            }

            if (this.tickCount > 17 && this.tickCount <= 25) {
               Vec3 retreatVector = this.rhyza.getLookAngle().cross(new Vec3(0.0D, -1.0D, 0.0D)).normalize();
               this.rhyza.setDeltaMovement(retreatVector.scale(0.25D).x, this.rhyza.getDeltaMovement().y, retreatVector.scale(0.25D).z);
            }
            break;
         case RIGHT:
            if (this.tickCount > 4 && this.tickCount <= 17) {
               Vec3 retreatVector = this.rhyza.getLookAngle().cross(new Vec3(0.0D, -1.0D, 0.0D)).normalize();
               this.rhyza.setDeltaMovement(retreatVector.scale(-1.0D).x, this.rhyza.getDeltaMovement().y, retreatVector.scale(-1.0D).z);
            }

            if (this.tickCount > 17 && this.tickCount <= 25) {
               Vec3 retreatVector = this.rhyza.getLookAngle().cross(new Vec3(0.0D, -1.0D, 0.0D)).normalize();
               this.rhyza.setDeltaMovement(retreatVector.scale(-0.25D).x, this.rhyza.getDeltaMovement().y, retreatVector.scale(-0.25D).z);
            }
      }

      if (this.tickCount > 4 && this.tickCount <= 8) {
         this.rhyza.setDeltaMovement(this.rhyza.getDeltaMovement().add(new Vec3(0.0D, 0.15D, 0.0D)));
      }

      if (this.tickCount == 1) {
         this.rhyza.level().playSound((Player)null, this.rhyza.getX(), this.rhyza.getY(), this.rhyza.getZ(), (SoundEvent)ModSounds.RHYZA_FLASHBANG_HUM.get(), this.rhyza.getSoundSource(), 3.0F, 1.0F);
      }

      if (this.tickCount == 15 && !this.rhyza.isRightTailCut() && !this.rhyza.isLeftTailCut()) {
         Vec3 tailPos = this.rhyza.getTailTipPart().position();
         ParticleOptions flashParticle = ParticleTypes.FLASH;
         ParticleOptions flash = (ParticleOptions)ModParticles.FLASH.get();
         GenericParticlePacket particlePacket = new GenericParticlePacket(flashParticle, tailPos, Vec3.ZERO, true);
         GenericParticlePacket flashParticlePacket = new GenericParticlePacket(flash, tailPos, Vec3.ZERO, true);
         ModNetwork.sendToClientsTracking(particlePacket, this.rhyza);
         ModNetwork.sendToClientsTracking(flashParticlePacket, this.rhyza);
      }

      if (this.tickCount == 16 && !this.rhyza.isRightTailCut() && !this.rhyza.isLeftTailCut()) {
         this.rhyza.level().playSound((Player)null, this.rhyza.getX(), this.rhyza.getY(), this.rhyza.getZ(), (SoundEvent)ModSounds.RHYZA_FLASHBANG.get(), this.rhyza.getSoundSource(), 5.0F, 1.0F);
         AABB area = this.rhyza.getBoundingBox().inflate(50.0D);

         for(LivingEntity entity : this.rhyza.level().getEntitiesOfClass(LivingEntity.class, area)) {
            if (entity != this.rhyza) {
               if (entity instanceof ServerPlayer) {
                  ServerPlayer player = (ServerPlayer)entity;
                  this.handlePlayerFlash(player);
               } else if (entity instanceof AbstractLargeMonster) {
                  AbstractLargeMonster<?, ?> largeMonster = (AbstractLargeMonster)entity;
                  largeMonster.flash();
               } else if (entity instanceof Mob) {
                  Mob mob = (Mob)entity;
                  mob.addEffect(new MobEffectInstance((MobEffect)ModEffects.BLINDED.get(), 400, 0));
               }
            }
         }
      }

      if (this.tickCount == 25) {
         for(ServerPlayer player : this.playersToBlind) {
            if (player.isAlive()) {
               player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 400, 0));
            }
         }

         this.rhyza.resetPartOffsets();
      }

      if (this.tickCount == 30) {
         this.isExecuting = false;
      }

   }

   private void handlePlayerFlash(ServerPlayer player) {
      double GUARANTEED_FLASH_RANGE = 2.0D;
      double distanceSq = this.rhyza.distanceToSqr(player);
      if (distanceSq <= 4.0D) {
         this.flashPlayer(player);
      } else {
         boolean hasLineOfSight = player.hasLineOfSight(this.rhyza.getTailTipPart());
         Vec3 playerLookVec = player.getViewVector(1.0F);
         Vec3 directionToBoss = this.rhyza.getEyePosition().subtract(player.getEyePosition()).normalize();
         double dotProduct = playerLookVec.dot(directionToBoss);
         if (hasLineOfSight && dotProduct > 0.5D) {
            this.flashPlayer(player);
         }

      }
   }

   private void flashPlayer(ServerPlayer player) {
      if (!player.isSpectator() && !player.isCreative()) {
         this.playersToBlind.add(player);
         ModNetwork.sendToPlayer(new FlashbangSequencePacket(), player);
         ModNetwork.sendToPlayer(new SoundPacket(((SoundEvent)ModSounds.RHYZA_FLASHBANG_RING.get()).getLocation(), true), player);
      }

   }

   public static enum Phase {
      LEFT,
      RIGHT;

      private Phase() {
      }
   }
}
