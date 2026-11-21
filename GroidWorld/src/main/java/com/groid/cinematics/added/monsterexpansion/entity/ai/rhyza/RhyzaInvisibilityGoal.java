package com.groid.cinematics.added.monsterexpansion.entity.ai.rhyza;

import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import com.groid.cinematics.added.monsterexpansion.client.ShakeEasing;
import com.groid.cinematics.added.monsterexpansion.effect.ModEffects;
import com.groid.cinematics.added.monsterexpansion.entity.custom.AbstractLargeMonster;
import com.groid.cinematics.added.monsterexpansion.entity.custom.RhyzaEntity;
import com.groid.cinematics.added.monsterexpansion.network.GenericParticlePacket;
import com.groid.cinematics.added.monsterexpansion.network.ModNetwork;
import com.groid.cinematics.added.monsterexpansion.network.ScreenShakePacket;
import com.groid.cinematics.added.monsterexpansion.particles.options.DebrisParticleOptions;
import com.groid.cinematics.added.monsterexpansion.particles.options.DustParticleOptions;
import com.groid.cinematics.added.monsterexpansion.sounds.ModSounds;
import com.groid.cinematics.added.monsterexpansion.util.AttackDefinition;

public class RhyzaInvisibilityGoal extends Goal {
   private RhyzaEntity rhyza;
   private int tickCount = 0;
   private boolean isExecuting = false;
   private RhyzaInvisibilityGoal.Phase currentPhase;

   public RhyzaInvisibilityGoal(RhyzaEntity rhyza) {
      this.rhyza = rhyza;
      this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
   }

   public boolean canUse() {
      return this.rhyza.getTarget() != null && this.rhyza.getCurrentAbility() == RhyzaEntity.Ability.INVISIBILITY;
   }

   public boolean canContinueToUse() {
      return this.isExecuting && this.rhyza.getCurrentAbility() == RhyzaEntity.Ability.INVISIBILITY;
   }

   public void start() {
      this.tickCount = 0;
      this.isExecuting = true;
      this.rhyza.getNavigation().stop();
      this.rhyza.setDeltaMovement(Vec3.ZERO);
      this.rhyza.setRotationManual(true);
      if (!this.rhyza.antiFallMove) {
         this.rhyza.setFadeTicks(0);
         this.rhyza.setInvisible(true);
         this.rhyza.setInvisibilityState(RhyzaEntity.InvisibilityState.START.ordinal());
         this.currentPhase = RhyzaInvisibilityGoal.Phase.START;
      } else {
         this.rhyza.setFadeTicks(30);
         this.rhyza.setInvisible(true);
         this.rhyza.setInvisibilityState(RhyzaEntity.InvisibilityState.ATTACK.ordinal());
         this.rhyza.startTrackingEntity(this.rhyza.getTarget(), 5, 100.0F);
         this.currentPhase = RhyzaInvisibilityGoal.Phase.ATTACK;
         LivingEntity target = this.rhyza.getTarget();
         if (target != null) {
            boolean foundSpot = false;
            double radius = 8.0D;

            for(int i = 0; i < 10; ++i) {
               double angle = this.rhyza.getRandom().nextDouble() * 2.0D * 3.141592653589793D;
               double destX = target.getX() + radius * Math.cos(angle);
               double destZ = target.getZ() + radius * Math.sin(angle);
               int targetY = target.getBlockY();

               for(int yOffset = 2; yOffset >= -3; --yOffset) {
                  BlockPos testPos = new BlockPos((int)destX, targetY + yOffset, (int)destZ);
                  BlockState groundState = this.rhyza.level().getBlockState(testPos);
                  if (groundState.isSolid() && this.rhyza.level().getBlockState(testPos.above()).isAir() && this.rhyza.level().getBlockState(testPos.above(2)).isAir()) {
                     this.rhyza.teleportTo(destX, (double)(targetY + yOffset + 1), destZ);
                     foundSpot = true;
                     break;
                  }
               }

               if (foundSpot) {
                  break;
               }
            }
         }

         this.rhyza.antiFallMove = false;
      }

   }

   public void stop() {
      this.isExecuting = false;
      this.rhyza.setDeltaMovement(Vec3.ZERO);
      if (this.rhyza.getCurrentAbility() == RhyzaEntity.Ability.INVISIBILITY) {
         this.rhyza.setCurrentAbility(RhyzaEntity.Ability.NONE);
      }

      this.rhyza.setRotationManual(false);
      this.rhyza.setInvisibilityState(RhyzaEntity.InvisibilityState.NONE.ordinal());
      this.currentPhase = null;
      this.rhyza.setInvisible(false);
      this.rhyza.setFadeTicks(0);
   }

   public void tick() {
      ++this.tickCount;
      switch (this.currentPhase) {
         case START:
            if (this.tickCount > 2 && this.tickCount < 5) {
               Vec3 frontVec = this.rhyza.getLookAngle();
               this.rhyza.setDeltaMovement(frontVec.scale(0.30000001192092896D));
            }

            if (this.tickCount == 5) {
               this.rhyza.inflictRoar(30.0D, 40);
               this.rhyza.level().playSound((Player)null, this.rhyza.getX(), this.rhyza.getY(), this.rhyza.getZ(), (SoundEvent)ModSounds.RHYZA_ROAR_ENRAGE.get(), this.rhyza.getSoundSource(), 5.0F, 1.0F);
               ModNetwork.sendToClientsTracking(new ScreenShakePacket(60, 1.0F, ShakeEasing.EASE_OUT_QUAD), this.rhyza);
            }

            if (this.tickCount > 5 && this.tickCount < 17) {
               ModNetwork.sendToClientsTracking(new GenericParticlePacket(ParticleTypes.FLASH, this.rhyza.getHeadPart().position(), Vec3.ZERO, true), this.rhyza);
            }

            if (this.tickCount > 26 && this.tickCount < 30) {
               Vec3 rightVec = this.rhyza.getLookAngle().cross(new Vec3(0.0D, -1.0D, 0.0D));
               this.rhyza.setDeltaMovement(rightVec.scale(-1.5D));
               if (this.rhyza.getFadeTicks() < 30) {
                  this.rhyza.setFadeTicks(this.rhyza.getFadeTicks() + 10);
               }
            }

            int debrisCount = 30;
            int dustCount = 30;
            double spawnRadius = 2.0D;
            if (this.tickCount == 28) {
               this.rhyza.setInvisible(true);

               for(int i = 0; i < debrisCount; ++i) {
                  double angle = this.rhyza.getRandom().nextDouble() * 2.0D * 3.141592653589793D;
                  double distance = this.rhyza.getRandom().nextDouble() * spawnRadius;
                  double offsetX = Math.cos(angle) * distance;
                  double offsetZ = Math.sin(angle) * distance;
                  Vec3 particleSpawnPos = this.rhyza.position().add(offsetX, 0.2D, offsetZ);
                  BlockPos groundPos = BlockPos.containing(particleSpawnPos).below();
                  BlockState groundState = this.rhyza.level().getBlockState(groundPos);
                  if (!groundState.isAir()) {
                     DebrisParticleOptions options = new DebrisParticleOptions(groundState);
                     double velX = (this.rhyza.getRandom().nextDouble() - 0.2D) * 0.8D;
                     double velY = this.rhyza.getRandom().nextDouble() * 0.3D;
                     double velZ = (this.rhyza.getRandom().nextDouble() - 0.2D) * 0.8D;
                     ModNetwork.sendToClientsTracking(new GenericParticlePacket(options, particleSpawnPos, (new Vec3(velX, velY, velZ)).add(this.rhyza.getLookAngle().normalize().cross(new Vec3(0.0D, -1.0D, 0.0D))).scale(1.0D), true), this.rhyza);
                  }
               }

               for(int i = 0; i < dustCount; ++i) {
                  double angle = this.rhyza.getRandom().nextDouble() * 2.0D * 3.141592653589793D;
                  double distance = this.rhyza.getRandom().nextDouble() * spawnRadius;
                  double offsetX = Math.cos(angle) * distance;
                  double offsetZ = Math.sin(angle) * distance;
                  Vec3 particleSpawnPos = this.rhyza.position().add(offsetX, 0.2D, offsetZ);
                  BlockPos groundPos = BlockPos.containing(particleSpawnPos).below();
                  BlockState groundState = this.rhyza.level().getBlockState(groundPos);
                  if (!groundState.isAir()) {
                     DustParticleOptions options = new DustParticleOptions(groundState);
                     double velX = (this.rhyza.getRandom().nextDouble() - 0.2D) * 0.15D;
                     double velY = this.rhyza.getRandom().nextDouble() * 0.05D;
                     double velZ = (this.rhyza.getRandom().nextDouble() - 0.2D) * 0.15D;
                     ModNetwork.sendToClientsTracking(new GenericParticlePacket(options, particleSpawnPos, (new Vec3(velX, velY, velZ)).add(this.rhyza.getLookAngle().normalize().cross(new Vec3(0.0D, -1.0D, 0.0D))).scale(0.25D), true), this.rhyza);
                  }
               }
            }

            if (this.tickCount == 36) {
               LivingEntity target = this.rhyza.getTarget();
               this.rhyza.setInvisible(true);
               this.rhyza.setFadeTicks(30);
               if (target != null) {
                  boolean foundSpot = false;
                  double radius = 8.0D;

                  for(int i = 0; i < 10; ++i) {
                     double angle = this.rhyza.getRandom().nextDouble() * 2.0D * 3.141592653589793D;
                     double destX = target.getX() + radius * Math.cos(angle);
                     double destZ = target.getZ() + radius * Math.sin(angle);
                     int targetY = target.getBlockY();

                     for(int yOffset = 2; yOffset >= -3; --yOffset) {
                        BlockPos testPos = new BlockPos((int)destX, targetY + yOffset, (int)destZ);
                        BlockState groundState = this.rhyza.level().getBlockState(testPos);
                        if (groundState.isSolid() && this.rhyza.level().getBlockState(testPos.above()).isAir() && this.rhyza.level().getBlockState(testPos.above(2)).isAir()) {
                           this.rhyza.teleportTo(destX, (double)(targetY + yOffset + 1), destZ);
                           foundSpot = true;
                           break;
                        }
                     }

                     if (foundSpot) {
                        break;
                     }
                  }
               }
            }

            if (this.tickCount == 39) {
               this.rhyza.startTrackingEntity(this.rhyza.getTarget(), 10, 100.0F);
            }

            if (this.tickCount > 40) {
               this.currentPhase = RhyzaInvisibilityGoal.Phase.ATTACK;
               this.rhyza.setInvisibilityState(RhyzaEntity.InvisibilityState.ATTACK.ordinal());
               this.tickCount = 0;
            }
            break;
         case ATTACK:
            if (this.rhyza.getFadeTicks() > 0) {
               this.rhyza.setFadeTicks(this.rhyza.getFadeTicks() - 3);
            }

            if (this.tickCount == 1) {
            }

            if (this.tickCount > 3 && this.tickCount < 7) {
               this.rhyza.setDeltaMovement(this.rhyza.getLookAngle().normalize().scale(1.2999999523162842D));
            }

            if (this.tickCount >= 7 && this.tickCount < 10) {
               this.rhyza.setDeltaMovement(this.rhyza.getLookAngle().normalize().scale(0.25D));
            }

            if (this.tickCount == 6) {
               AttackDefinition attackDefinition = (new AttackDefinition.Builder()).damage(3.0F).knockback(AbstractLargeMonster.KnockbackType.FORWARD, 1.0D).ignoreShield().addEffect(new MobEffectInstance((MobEffect)ModEffects.BLEEDING.get(), 200), 1.0F).build();
               this.rhyza.dealDamageInOrientedBox(this.rhyza.position(), new Vec3(0.0D, 0.0D, 3.0D), 8.0D, 8.0D, 6.0D, attackDefinition);
            }

            if (this.tickCount == 32) {
               this.isExecuting = false;
            }
      }

   }

   private static enum Phase {
      START,
      ATTACK;

      private Phase() {
      }
   }
}
