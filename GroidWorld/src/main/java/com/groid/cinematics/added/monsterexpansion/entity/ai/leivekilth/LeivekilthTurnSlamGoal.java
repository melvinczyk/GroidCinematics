package com.groid.cinematics.added.monsterexpansion.entity.ai.leivekilth;

import java.util.EnumSet;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import com.groid.cinematics.added.monsterexpansion.entity.custom.AbstractLargeMonster;
import com.groid.cinematics.added.monsterexpansion.entity.custom.LeivekilthEntity;
import com.groid.cinematics.added.monsterexpansion.sounds.ModSounds;
import com.groid.cinematics.added.monsterexpansion.util.AttackDefinition;

public class LeivekilthTurnSlamGoal extends Goal {
   private LeivekilthEntity leivekilth;
   private int tickCount = 0;
   private float targetYaw;
   private boolean isExecuting = false;
   private Vec3 retreatVector = Vec3.ZERO;
   private boolean right;

   public LeivekilthTurnSlamGoal(LeivekilthEntity leivekilth) {
      this.leivekilth = leivekilth;
      this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
   }

   public boolean canUse() {
      return this.leivekilth.getCurrentAbility() == LeivekilthEntity.Ability.TURN_SLAM;
   }

   public boolean canContinueToUse() {
      return this.isExecuting && this.leivekilth.getCurrentAbility() == LeivekilthEntity.Ability.TURN_SLAM;
   }

   public void start() {
      this.tickCount = 0;
      this.isExecuting = true;
      this.leivekilth.getNavigation().stop();
      this.leivekilth.setRotationManual(true);
      this.leivekilth.setDeltaMovement(Vec3.ZERO);
      this.targetYaw = this.leivekilth.getPredictedAngle(5, this.leivekilth.turnTarget);
      if (this.leivekilth.isTargetOnLeft(this.leivekilth.getTarget())) {
         this.leivekilth.setTurnSlamState(LeivekilthEntity.TurnSlamState.LEFT.ordinal());
         this.right = false;
      } else {
         this.leivekilth.setTurnSlamState(LeivekilthEntity.TurnSlamState.RIGHT.ordinal());
         this.right = true;
      }

      this.leivekilth.clearActiveDamageParts();
      this.leivekilth.clearHitEntities();
   }

   public void stop() {
      this.isExecuting = false;
      if (this.leivekilth.getCurrentAbility() == LeivekilthEntity.Ability.TURN_SLAM) {
         this.leivekilth.setCurrentAbility(LeivekilthEntity.Ability.NONE);
         this.leivekilth.setRotationManual(false);
      }

      this.leivekilth.setTurnState(LeivekilthEntity.TurnSlamState.NONE.ordinal());
      this.right = false;
      this.leivekilth.stopTracking();
   }

   public void tick() {
      ++this.tickCount;
      if (this.right) {
         if (this.tickCount == 1) {
            this.leivekilth.setTargetRotation(this.leivekilth.yBodyRot - 25.0F, 0.0F, 15, AbstractLargeMonster.TurnDirection.SHORTEST, true);
         }

         if (this.tickCount == 7) {
            this.retreatVector = this.leivekilth.getLookAngle().cross(new Vec3(0.0D, 1.0D, 0.0D)).normalize().scale(-1.0D);
            this.leivekilth.setTargetRotation(this.leivekilth.yBodyRot + 115.0F, 0.0F, 15, AbstractLargeMonster.TurnDirection.RIGHT, true);
         }

         if (this.tickCount >= 7 && this.tickCount <= 15) {
            this.leivekilth.setDeltaMovement(this.retreatVector.scale(0.10000000149011612D));
         }

         if (this.tickCount == 10) {
            AttackDefinition attackDefinition = (new AttackDefinition.Builder()).damage(1.0F).knockback(AbstractLargeMonster.KnockbackType.STANDARD, 1.0D).breakShield(200).stun(45).build();
            this.leivekilth.setActivePartAttack(attackDefinition);
            this.leivekilth.activateTailParts();
         }

         if (this.tickCount == 15) {
            this.leivekilth.level().playSound((Player)null, this.leivekilth.getX(), this.leivekilth.getY(), this.leivekilth.getZ(), (SoundEvent)ModSounds.LEIVEKILTH_GROWL.get(), this.leivekilth.getSoundSource(), 1.0F, 1.0F);
         }

         if (this.tickCount == 20) {
            this.leivekilth.startTrackingEntity(this.leivekilth.getTarget(), 30, 10.0F);
         }

         if (this.tickCount >= 20 && this.tickCount < 33) {
            this.leivekilth.clearActiveDamageParts();
            this.leivekilth.clearHitEntities();
            this.leivekilth.setDeltaMovement(this.leivekilth.getLookAngle().normalize().scale(0.4000000059604645D));
         }

         if (this.tickCount == 33) {
            this.leivekilth.spawnGroundEffects(new Vec3(0.0D, 0.0D, 4.0D), 10.0F, 10, 10, 5);
            this.leivekilth.spawnSmashedGroundEffect(new Vec3(0.0D, 0.0D, 4.0D), 5.0F, 240);
            this.leivekilth.level().playSound((Player)null, this.leivekilth.getX(), this.leivekilth.getY(), this.leivekilth.getZ(), (SoundEvent)ModSounds.GENERIC_LARGE_STOMP.get(), this.leivekilth.getSoundSource(), 2.0F, 1.0F);
            AttackDefinition attackDefinition = (new AttackDefinition.Builder()).damage(2.0F).knockback(AbstractLargeMonster.KnockbackType.UPWARD, 1.0D).ignoreShield().stun(45).build();
            this.leivekilth.dealDamageInOrientedBox(this.leivekilth.position(), new Vec3(0.0D, 0.0D, 4.0D), 10.0D, 10.0D, 10.0D, attackDefinition);
         }
      } else {
         if (this.tickCount == 1) {
            this.leivekilth.setTargetRotation(this.leivekilth.yBodyRot + 25.0F, 0.0F, 15, AbstractLargeMonster.TurnDirection.SHORTEST, true);
         }

         if (this.tickCount == 7) {
            this.retreatVector = this.leivekilth.getLookAngle().cross(new Vec3(0.0D, 1.0D, 0.0D)).normalize().scale(1.0D);
            this.leivekilth.setTargetRotation(this.leivekilth.yBodyRot - 115.0F, 0.0F, 15, AbstractLargeMonster.TurnDirection.LEFT, true);
         }

         if (this.tickCount >= 7 && this.tickCount <= 15) {
            this.leivekilth.setDeltaMovement(this.retreatVector.scale(0.10000000149011612D));
         }

         if (this.tickCount == 10) {
            AttackDefinition attackDefinition = (new AttackDefinition.Builder()).damage(1.0F).knockback(AbstractLargeMonster.KnockbackType.STANDARD, 1.0D).breakShield(200).stun(45).build();
            this.leivekilth.setActivePartAttack(attackDefinition);
            this.leivekilth.activateTailParts();
         }

         if (this.tickCount == 15) {
            this.leivekilth.level().playSound((Player)null, this.leivekilth.getX(), this.leivekilth.getY(), this.leivekilth.getZ(), (SoundEvent)ModSounds.LEIVEKILTH_GROWL.get(), this.leivekilth.getSoundSource(), 1.0F, 1.0F);
         }

         if (this.tickCount == 20) {
            this.leivekilth.startTrackingEntity(this.leivekilth.getTarget(), 30, 10.0F);
         }

         if (this.tickCount >= 20 && this.tickCount < 33) {
            this.leivekilth.clearActiveDamageParts();
            this.leivekilth.clearHitEntities();
            this.leivekilth.setDeltaMovement(this.leivekilth.getLookAngle().normalize().scale(0.4000000059604645D));
         }

         if (this.tickCount == 33) {
            this.leivekilth.spawnGroundEffects(new Vec3(0.0D, 0.0D, 4.0D), 10.0F, 10, 10, 5);
            this.leivekilth.spawnSmashedGroundEffect(new Vec3(0.0D, 0.0D, 4.0D), 6.0F, 240);
            this.leivekilth.level().playSound((Player)null, this.leivekilth.getX(), this.leivekilth.getY(), this.leivekilth.getZ(), (SoundEvent)ModSounds.GENERIC_LARGE_STOMP.get(), this.leivekilth.getSoundSource(), 2.0F, 1.0F);
            AttackDefinition attackDefinition = (new AttackDefinition.Builder()).damage(2.0F).knockback(AbstractLargeMonster.KnockbackType.UPWARD, 1.0D).ignoreShield().stun(45).build();
            this.leivekilth.dealDamageInOrientedBox(this.leivekilth.position(), new Vec3(0.0D, 0.0D, 4.0D), 10.0D, 10.0D, 10.0D, attackDefinition);
         }
      }

      if (this.tickCount >= 50) {
         this.isExecuting = false;
      }

   }
}
