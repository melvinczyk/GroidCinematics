package com.groid.cinematics.added.monsterexpansion.entity.ai.skrythe;

import java.util.EnumSet;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import com.groid.cinematics.added.monsterexpansion.entity.custom.AbstractLargeMonster;
import com.groid.cinematics.added.monsterexpansion.entity.custom.SkrytheEntity;
import com.groid.cinematics.added.monsterexpansion.sounds.ModSounds;
import com.groid.cinematics.added.monsterexpansion.util.AttackDefinition;

public class SkrytheAirTailSlamGoal extends Goal {
   private SkrytheEntity skrythe;
   private int tickCount = 0;
   private Vec3 direction = Vec3.ZERO;
   private boolean isExecuting = false;

   public SkrytheAirTailSlamGoal(SkrytheEntity skrythe) {
      this.skrythe = skrythe;
      this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
   }

   public boolean canUse() {
      return this.skrythe.getTarget() != null && this.skrythe.getCurrentAbility() == SkrytheEntity.Ability.AIR_TAIL_SLAM;
   }

   public boolean canContinueToUse() {
      return this.isExecuting && this.skrythe.getCurrentAbility() == SkrytheEntity.Ability.AIR_TAIL_SLAM;
   }

   public void start() {
      this.tickCount = 0;
      this.isExecuting = true;
      this.skrythe.getNavigation().stop();
      this.skrythe.setRotationManual(true);
      this.skrythe.level().playSound((Player)null, this.skrythe.getX(), this.skrythe.getY(), this.skrythe.getZ(), (SoundEvent)ModSounds.SKRYTHE_TAIL_SLAM.get(), this.skrythe.getSoundSource(), 1.0F, 1.0F);
   }

   public void stop() {
      this.isExecuting = false;
      this.skrythe.getNavigation().stop();
      this.skrythe.disableFly();
      if (this.skrythe.getCurrentAbility() == SkrytheEntity.Ability.AIR_TAIL_SLAM) {
         this.skrythe.setRotationManual(false);
         this.skrythe.setCurrentAbility(SkrytheEntity.Ability.NONE);
      }

   }

   public void tick() {
      ++this.tickCount;
      if (this.skrythe.getTarget() != null && this.skrythe.distanceToSqr(this.skrythe.getTarget()) < 25.0D && this.tickCount < 16) {
         Vec3 retreatVector = this.skrythe.getLookAngle().scale(-0.35D);
         this.skrythe.setDeltaMovement(retreatVector);
      }

      if (this.tickCount < 5) {
         this.skrythe.setTargetRotation(this.skrythe.getPredictedAngle(1), 0.0F, 5);
      }

      if (this.tickCount > 10 && this.tickCount <= 25 && !this.skrythe.onGround()) {
         this.skrythe.setDeltaMovement(new Vec3(0.0D, -2.0D, 0.0D));
      }

      if (this.tickCount == 16) {
         AttackDefinition attackDefinition = (new AttackDefinition.Builder()).damage(3.0F).knockback(AbstractLargeMonster.KnockbackType.FORWARD, 3.0D).ignoreShield().stun(55).build();
         if (!this.skrythe.isTailCut()) {
            this.skrythe.dealDamageInOrientedBox(this.skrythe.position(), new Vec3(0.0D, 0.0D, 8.0D), 6.0D, 12.0D, 16.0D, attackDefinition);
            this.skrythe.spawnSmashedGroundEffect(new Vec3(0.0D, 0.0D, 3.0D), 1.0F, 240);
            this.skrythe.spawnSmashedGroundEffect(new Vec3(0.0D, 0.0D, 6.0D), 1.0F, 240);
            this.skrythe.spawnSmashedGroundEffect(new Vec3(0.0D, 0.0D, 9.0D), 3.0F, 240);
            this.skrythe.spawnGroundEffects(new Vec3(0.0D, 0.0D, 3.0D), 3.0F, 10, 10, 1);
            this.skrythe.spawnGroundEffects(new Vec3(0.0D, 0.0D, 6.0D), 3.0F, 10, 10, 1);
            this.skrythe.spawnGroundEffects(new Vec3(0.0D, 0.0D, 9.0D), 3.0F, 10, 10, 1);
         } else {
            this.skrythe.dealDamageInOrientedBox(this.skrythe.position(), new Vec3(0.0D, 0.0D, 4.0D), 6.0D, 12.0D, 8.0D, attackDefinition);
            this.skrythe.spawnSmashedGroundEffect(new Vec3(0.0D, 0.0D, 3.0D), 1.0F, 240);
            this.skrythe.spawnSmashedGroundEffect(new Vec3(0.0D, 0.0D, 5.0D), 1.0F, 240);
            this.skrythe.spawnGroundEffects(new Vec3(0.0D, 0.0D, 3.0D), 3.0F, 10, 10, 1);
            this.skrythe.spawnGroundEffects(new Vec3(0.0D, 0.0D, 5.0D), 3.0F, 10, 10, 1);
         }

         this.skrythe.disableFly();
         this.skrythe.level().playSound((Player)null, this.skrythe.getX(), this.skrythe.getY(), this.skrythe.getZ(), (SoundEvent)ModSounds.GENERIC_LARGE_STOMP.get(), this.skrythe.getSoundSource(), 2.0F, 1.0F);
      }

      if (this.tickCount == 25) {
         this.skrythe.setDeltaMovement(new Vec3(0.0D, 0.5D, 0.0D));
      }

      if (this.tickCount == 27) {
         this.skrythe.setDeltaMovement(new Vec3(0.0D, -0.5D, 0.0D));
      }

      if (this.tickCount >= 41) {
         this.isExecuting = false;
      }

   }
}
