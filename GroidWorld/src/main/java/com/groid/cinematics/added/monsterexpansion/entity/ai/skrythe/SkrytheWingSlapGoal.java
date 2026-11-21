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

public class SkrytheWingSlapGoal extends Goal {
   private final SkrytheEntity skrythe;
   private int tickCount = 0;
   private boolean isExecuting = false;

   public SkrytheWingSlapGoal(SkrytheEntity skrythe) {
      this.skrythe = skrythe;
      this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
   }

   public boolean canUse() {
      return this.skrythe.getTarget() != null && this.skrythe.getCurrentAbility() == SkrytheEntity.Ability.WING_SLAP;
   }

   public boolean canContinueToUse() {
      return this.isExecuting && this.skrythe.getCurrentAbility() == SkrytheEntity.Ability.WING_SLAP;
   }

   public void start() {
      this.tickCount = 0;
      this.isExecuting = true;
      this.skrythe.getNavigation().stop();
      this.skrythe.setRotationManual(true);
   }

   public void stop() {
      this.isExecuting = false;
      if (this.skrythe.getCurrentAbility() == SkrytheEntity.Ability.WING_SLAP) {
         this.skrythe.setCurrentAbility(SkrytheEntity.Ability.NONE);
         this.skrythe.setRotationManual(false);
      }

   }

   public void tick() {
      ++this.tickCount;
      if (this.tickCount < 7) {
         Vec3 retreatVector = this.skrythe.getLookAngle().cross(new Vec3(0.0D, -1.0D, 0.0D)).scale(0.25D);
         this.skrythe.setDeltaMovement(retreatVector);
      }

      if (this.tickCount == 7) {
         this.skrythe.setTargetRotation(this.skrythe.yBodyRot + 90.0F, 0.0F, 25, AbstractLargeMonster.TurnDirection.SHORTEST, true);
      }

      if (this.tickCount == 7) {
         this.skrythe.level().playSound((Player)null, this.skrythe.getX(), this.skrythe.getY(), this.skrythe.getZ(), (SoundEvent)ModSounds.SKRYTHE_LEFT_KICK.get(), this.skrythe.getSoundSource(), 1.0F, 1.0F);
      }

      if (this.tickCount > 10 && this.tickCount < 15) {
         AttackDefinition attackDefinition = (new AttackDefinition.Builder()).damage(2.0F).knockback(AbstractLargeMonster.KnockbackType.STANDARD, 1.0D).breakShield(100).stun(35).build();
         this.skrythe.dealDamageInOrientedBox(this.skrythe.position(), new Vec3(5.0D, 0.0D, 5.0D), 7.0D, 10.0D, 7.0D, attackDefinition);
      }

      if (this.tickCount > 23) {
         this.isExecuting = false;
      }

   }
}
