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

public class SkrytheTailSlamGoal extends Goal {
   private final SkrytheEntity skrythe;
   private int tickCount = 0;
   private boolean isAbilityEnraged = false;
   private boolean isExecuting = false;

   public SkrytheTailSlamGoal(SkrytheEntity skrythe) {
      this.skrythe = skrythe;
      this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
   }

   public boolean canUse() {
      return this.skrythe.getTarget() != null && this.skrythe.getCurrentAbility() == SkrytheEntity.Ability.TAIL_SLAM;
   }

   public boolean canContinueToUse() {
      return this.isExecuting && this.skrythe.getCurrentAbility() == SkrytheEntity.Ability.TAIL_SLAM;
   }

   public void start() {
      this.tickCount = 0;
      this.isExecuting = true;
      this.skrythe.getNavigation().stop();
      this.isAbilityEnraged = this.skrythe.isAbilityEnraged();
      this.skrythe.setRotationManual(true);
   }

   public void stop() {
      this.isExecuting = false;
      if (this.skrythe.getCurrentAbility() == SkrytheEntity.Ability.TAIL_SLAM) {
         this.skrythe.setRotationManual(false);
         this.skrythe.setCurrentAbility(SkrytheEntity.Ability.NONE);
      }

   }

   public void tick() {
      ++this.tickCount;
      if (this.tickCount == 4) {
         this.skrythe.setTargetRotation(this.skrythe.getPredictedAngle(20) + 180.0F, 0.0F, 25, AbstractLargeMonster.TurnDirection.SHORTEST, true);
      }

      if (this.tickCount == 1) {
         this.skrythe.level().playSound((Player)null, this.skrythe.getX(), this.skrythe.getY(), this.skrythe.getZ(), (SoundEvent)ModSounds.SKRYTHE_TAIL_SLAM.get(), this.skrythe.getSoundSource(), 1.0F, 1.0F);
      }

      if (this.tickCount == 15) {
         this.skrythe.level().playSound((Player)null, this.skrythe.getX(), this.skrythe.getY(), this.skrythe.getZ(), (SoundEvent)ModSounds.GENERIC_LARGE_STOMP.get(), this.skrythe.getSoundSource(), 2.0F, 1.0F);
         AttackDefinition attackDefinition = (new AttackDefinition.Builder()).damage(2.0F).knockback(AbstractLargeMonster.KnockbackType.STANDARD, 4.0D).breakShield(100).stun(35).build();
         if (!this.skrythe.isTailCut()) {
            this.skrythe.dealDamageInOrientedBox(this.skrythe.position(), new Vec3(0.0D, 0.0D, -5.0D), 6.0D, 10.0D, 10.0D, attackDefinition);
            this.skrythe.spawnSmashedGroundEffect(new Vec3(0.0D, 0.0D, -1.0D), 1.0F, 240);
            this.skrythe.spawnSmashedGroundEffect(new Vec3(0.0D, 0.0D, -4.0D), 1.0F, 240);
            this.skrythe.spawnSmashedGroundEffect(new Vec3(0.0D, 0.0D, -7.0D), 1.0F, 240);
            this.skrythe.spawnSmashedGroundEffect(new Vec3(0.0D, 0.0D, -10.0D), 3.0F, 240);
            this.skrythe.spawnGroundEffects(new Vec3(0.0D, 0.0D, -1.0D), 2.0F, 10, 10, 1);
            this.skrythe.spawnGroundEffects(new Vec3(0.0D, 0.0D, -4.0D), 2.0F, 10, 10, 1);
            this.skrythe.spawnGroundEffects(new Vec3(0.0D, 0.0D, -7.0D), 2.0F, 10, 10, 1);
            this.skrythe.spawnGroundEffects(new Vec3(0.0D, 0.0D, -10.0D), 2.0F, 10, 10, 1);
            this.skrythe.dealDamageInOrientedBox(this.skrythe.position(), new Vec3(0.0D, 0.0D, -10.0D), 8.0D, 10.0D, 8.0D, attackDefinition);
         } else {
            this.skrythe.dealDamageInOrientedBox(this.skrythe.position(), new Vec3(0.0D, 0.0D, -3.0D), 6.0D, 10.0D, 6.0D, attackDefinition);
            this.skrythe.spawnSmashedGroundEffect(new Vec3(0.0D, 0.0D, -1.0D), 1.0F, 240);
            this.skrythe.spawnSmashedGroundEffect(new Vec3(0.0D, 0.0D, -4.0D), 1.0F, 240);
            this.skrythe.spawnGroundEffects(new Vec3(0.0D, 0.0D, -1.0D), 2.0F, 10, 10, 1);
            this.skrythe.spawnGroundEffects(new Vec3(0.0D, 0.0D, -4.0D), 2.0F, 10, 10, 1);
         }
      }

      if (this.tickCount > 25) {
         this.isExecuting = false;
      }

   }
}
