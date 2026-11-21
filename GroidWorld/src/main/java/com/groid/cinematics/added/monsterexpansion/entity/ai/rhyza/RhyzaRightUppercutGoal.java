package com.groid.cinematics.added.monsterexpansion.entity.ai.rhyza;

import java.util.EnumSet;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.phys.Vec3;
import com.groid.cinematics.added.monsterexpansion.effect.ModEffects;
import com.groid.cinematics.added.monsterexpansion.entity.custom.AbstractLargeMonster;
import com.groid.cinematics.added.monsterexpansion.entity.custom.RhyzaEntity;
import com.groid.cinematics.added.monsterexpansion.util.AttackDefinition;

public class RhyzaRightUppercutGoal extends Goal {
   private RhyzaEntity rhyza;
   private int tickCount = 0;
   private boolean isExecuting = false;

   public RhyzaRightUppercutGoal(RhyzaEntity rhyza) {
      this.rhyza = rhyza;
      this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
   }

   public boolean canUse() {
      return this.rhyza.getTarget() != null && this.rhyza.getCurrentAbility() == RhyzaEntity.Ability.RIGHT_UPPERCUT;
   }

   public boolean canContinueToUse() {
      return this.isExecuting && this.rhyza.getCurrentAbility() == RhyzaEntity.Ability.RIGHT_UPPERCUT;
   }

   public void start() {
      this.tickCount = 0;
      this.isExecuting = true;
      this.rhyza.getNavigation().stop();
      this.rhyza.setDeltaMovement(Vec3.ZERO);
      this.rhyza.setRotationManual(true);
      this.rhyza.startTrackingEntity(this.rhyza.getTarget(), 50, 5.0F);
   }

   public void stop() {
      this.isExecuting = false;
      this.rhyza.setDeltaMovement(Vec3.ZERO);
      if (this.rhyza.getCurrentAbility() == RhyzaEntity.Ability.RIGHT_UPPERCUT) {
         this.rhyza.setCurrentAbility(RhyzaEntity.Ability.NONE);
         this.rhyza.setRotationManual(false);
      }

   }

   public void tick() {
      ++this.tickCount;
      if (this.tickCount >= 5 && this.tickCount <= 26) {
         this.rhyza.spawnGroundEffects(this.rhyza.right_claw.position(), Vec3.ZERO, 1.0F, 2, 0, 0);
      }

      if (this.tickCount >= 5 && this.tickCount <= 26) {
         this.rhyza.setDeltaMovement(this.rhyza.getLookAngle().normalize().scale(0.3499999940395355D));
      }

      if (this.tickCount >= 26 && this.tickCount <= 27) {
         this.rhyza.setDeltaMovement(this.rhyza.getLookAngle().normalize().scale(1.0D));
      }

      if (this.tickCount >= 26 && this.tickCount <= 27) {
         AttackDefinition attackDefinition = (new AttackDefinition.Builder()).damage(2.0F).knockback(AbstractLargeMonster.KnockbackType.UPWARD, 0.5D).ignoreShield().stun(35).addEffect(new MobEffectInstance((MobEffect)ModEffects.BLEEDING.get(), 200), 0.2F).build();
         this.rhyza.dealDamageInOrientedBox(this.rhyza.position(), new Vec3(1.0D, 4.0D, 2.0D), 4.0D, 16.0D, 6.0D, attackDefinition);
      }

      if (this.tickCount == 29) {
         this.isExecuting = false;
      }

   }
}
