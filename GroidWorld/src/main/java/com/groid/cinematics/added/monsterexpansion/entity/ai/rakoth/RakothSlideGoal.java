package com.groid.cinematics.added.monsterexpansion.entity.ai.rakoth;

import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import com.groid.cinematics.added.monsterexpansion.entity.custom.AbstractLargeMonster;
import com.groid.cinematics.added.monsterexpansion.entity.custom.RakothEntity;
import com.groid.cinematics.added.monsterexpansion.network.GenericParticlePacket;
import com.groid.cinematics.added.monsterexpansion.network.ModNetwork;
import com.groid.cinematics.added.monsterexpansion.particles.options.DebrisParticleOptions;
import com.groid.cinematics.added.monsterexpansion.particles.options.DustParticleOptions;
import com.groid.cinematics.added.monsterexpansion.sounds.ModSounds;
import com.groid.cinematics.added.monsterexpansion.util.AttackDefinition;

public class RakothSlideGoal extends Goal {
   private RakothEntity rakoth;
   private int tickCount = 0;
   private boolean isExecuting = false;

   public RakothSlideGoal(RakothEntity rakoth) {
      this.rakoth = rakoth;
      this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
   }

   public boolean canUse() {
      return this.rakoth.getTarget() != null && this.rakoth.getCurrentAbility() == RakothEntity.Ability.SLIDE;
   }

   public boolean canContinueToUse() {
      return this.isExecuting && this.rakoth.getCurrentAbility() == RakothEntity.Ability.SLIDE;
   }

   public void start() {
      this.tickCount = 0;
      this.isExecuting = true;
      this.rakoth.getNavigation().stop();
      this.rakoth.setDeltaMovement(Vec3.ZERO);
      this.rakoth.setRotationManual(true);
      this.rakoth.level().playSound((Player)null, this.rakoth.getX(), this.rakoth.getY(), this.rakoth.getZ(), (SoundEvent)ModSounds.RAKOTH_GROWL_SHORT.get(), this.rakoth.getSoundSource(), 2.0F, 1.0F);
      this.rakoth.startTrackingEntity(this.rakoth.getTarget(), 60, 1.5F);
   }

   public void stop() {
      this.isExecuting = false;
      this.rakoth.setDeltaMovement(Vec3.ZERO);
      if (this.rakoth.getCurrentAbility() == RakothEntity.Ability.SLIDE) {
         this.rakoth.setCurrentAbility(RakothEntity.Ability.NONE);
      }

      this.rakoth.setRotationManual(false);
   }

   public void tick() {
      ++this.tickCount;
      if (this.tickCount >= 3 && this.tickCount <= 7) {
         this.rakoth.setScaledHorizontalDeltaMovement(this.rakoth.getLookAngle().normalize().scale(-0.10000000149011612D));
      }

      if (this.tickCount >= 7 && this.tickCount <= 8) {
         this.rakoth.setScaledHorizontalDeltaMovement(this.rakoth.getLookAngle().normalize().scale(0.5D));
      }

      if (this.tickCount == 9) {
         this.rakoth.level().playSound((Player)null, this.rakoth.getX(), this.rakoth.getY(), this.rakoth.getZ(), (SoundEvent)ModSounds.GENERIC_DRAG.get(), this.rakoth.getSoundSource(), 2.0F, 1.0F);
      }

      if (this.tickCount == 8) {
         AttackDefinition attackDefinition = (new AttackDefinition.Builder()).damage(2.0F).knockback(AbstractLargeMonster.KnockbackType.FORWARD, 1.0D).breakShield(100).stun(35).build();
         this.rakoth.dealDamageInOrientedBox(this.rakoth.position(), new Vec3(0.0D, 0.0D, 6.0D), 8.0D, 8.0D, 8.0D, attackDefinition);
         this.rakoth.spawnSmashedGroundEffect(new Vec3(0.0D, 0.0D, 6.0D), 2.0F, 240);
         this.rakoth.spawnGroundEffects(new Vec3(0.0D, 0.0D, 6.0D), 4.0F, 10, 20, 5);
         this.rakoth.level().playSound((Player)null, this.rakoth.getX(), this.rakoth.getY(), this.rakoth.getZ(), (SoundEvent)ModSounds.SKRYTHE_LEG_STOMP.get(), this.rakoth.getSoundSource(), 2.0F, 1.0F);
      }

      int debrisCount = 30;
      int dustCount = 30;
      double spawnRadius = 3.0D;
      if (this.tickCount == 25) {
         AttackDefinition attackDefinition = (new AttackDefinition.Builder()).damage(2.0F).knockback(AbstractLargeMonster.KnockbackType.FORWARD, 1.0D).breakShield(100).stun(35).build();
         this.rakoth.dealDamageInOrientedBox(this.rakoth.position(), new Vec3(0.0D, 0.0D, 6.0D), 6.0D, 8.0D, 6.0D, attackDefinition);

         for(int i = 0; i < debrisCount; ++i) {
            double angle = this.rakoth.getRandom().nextDouble() * 2.0D * 3.141592653589793D;
            double distance = this.rakoth.getRandom().nextDouble() * spawnRadius;
            double offsetX = Math.cos(angle) * distance;
            double offsetZ = Math.sin(angle) * distance;
            Vec3 particleSpawnPos = this.rakoth.getHeadPos().add(new Vec3(0.0D, 1.0D, 0.0D));
            BlockPos groundPos = BlockPos.containing(particleSpawnPos).below();
            BlockState groundState = this.rakoth.level().getBlockState(groundPos);
            if (!groundState.isAir()) {
               DebrisParticleOptions options = new DebrisParticleOptions(groundState);
               double velX = (this.rakoth.getRandom().nextDouble() - 0.5D) * 0.8D;
               double velY = this.rakoth.getRandom().nextDouble() * 0.5D;
               double velZ = (this.rakoth.getRandom().nextDouble() - 0.5D) * 0.8D;
               ModNetwork.sendToClientsTracking(new GenericParticlePacket(options, particleSpawnPos, (new Vec3(velX, velY, velZ)).add(this.rakoth.getLookAngle().normalize().scale(0.25D)), true), this.rakoth);
            }
         }

         for(int i = 0; i < dustCount; ++i) {
            double angle = this.rakoth.getRandom().nextDouble() * 2.0D * 3.141592653589793D;
            double distance = this.rakoth.getRandom().nextDouble() * spawnRadius;
            double offsetX = Math.cos(angle) * distance;
            double offsetZ = Math.sin(angle) * distance;
            Vec3 particleSpawnPos = this.rakoth.getHeadPos().add(new Vec3(0.0D, 1.0D, 0.0D));
            BlockPos groundPos = BlockPos.containing(particleSpawnPos).below();
            BlockState groundState = this.rakoth.level().getBlockState(groundPos);
            if (!groundState.isAir()) {
               DustParticleOptions options = new DustParticleOptions(groundState);
               double velX = (this.rakoth.getRandom().nextDouble() - 0.5D) * 0.3D;
               double velY = this.rakoth.getRandom().nextDouble() * 0.3D;
               double velZ = (this.rakoth.getRandom().nextDouble() - 0.5D) * 0.3D;
               ModNetwork.sendToClientsTracking(new GenericParticlePacket(options, particleSpawnPos, (new Vec3(velX, velY, velZ)).add(this.rakoth.getLookAngle().normalize().scale(0.25D)), true), this.rakoth);
            }
         }
      }

      if (this.tickCount >= 9 && this.tickCount <= 25) {
         this.rakoth.setScaledHorizontalDeltaMovement(this.rakoth.getLookAngle().normalize().scale(0.5D));
         this.rakoth.spawnGroundEffects(new Vec3(0.0D, 0.0D, 4.0D), 3.0F, 4, 2, 0);
      }

      if (this.tickCount >= 25 && this.tickCount <= 30) {
         this.rakoth.setScaledHorizontalDeltaMovement(this.rakoth.getLookAngle().normalize().scale(0.10000000149011612D));
      }

      if (this.tickCount == 37) {
         this.isExecuting = false;
      }

   }
}
