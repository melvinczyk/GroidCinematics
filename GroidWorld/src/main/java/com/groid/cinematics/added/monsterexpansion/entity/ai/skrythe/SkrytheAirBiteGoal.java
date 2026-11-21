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

public class SkrytheAirBiteGoal extends Goal {
   private final SkrytheEntity skrythe;
   private int tickCount = 0;
   private Vec3 direction = Vec3.ZERO;
   private boolean isExecuting = false;

   public SkrytheAirBiteGoal(SkrytheEntity skrythe) {
      this.skrythe = skrythe;
      this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
   }

   public boolean canUse() {
      return this.skrythe.getTarget() != null && this.skrythe.getCurrentAbility() == SkrytheEntity.Ability.AIR_BITE;
   }

   public boolean canContinueToUse() {
      return this.isExecuting && this.skrythe.getCurrentAbility() == SkrytheEntity.Ability.AIR_BITE;
   }

   public void start() {
      this.tickCount = 0;
      this.isExecuting = true;
      this.skrythe.getNavigation().stop();
      this.skrythe.level().playSound((Player)null, this.skrythe.getX(), this.skrythe.getY(), this.skrythe.getZ(), (SoundEvent)ModSounds.SKRYTHE_AIR_BITE.get(), this.skrythe.getSoundSource(), 1.5F, 1.0F);
      if (this.skrythe.getTarget() != null) {
         this.direction = this.skrythe.getTarget().position().subtract(this.skrythe.position());
         this.skrythe.getMoveControl().setWantedPosition(this.skrythe.getTarget().getX(), this.skrythe.getY(), this.skrythe.getTarget().getZ(), 1.0D);
      } else {
         this.direction = this.skrythe.getLookAngle();
      }

   }

   public void stop() {
      this.isExecuting = false;
      if (this.skrythe.getCurrentAbility() == SkrytheEntity.Ability.AIR_BITE) {
         this.skrythe.setCurrentAbility(SkrytheEntity.Ability.NONE);
      }

      this.skrythe.getMoveControl().setWantedPosition(this.skrythe.getX(), this.skrythe.getY(), this.skrythe.getZ(), 0.0D);
   }

   public void tick() {
      ++this.tickCount;
      if (this.tickCount >= 3 && this.tickCount <= 7) {
         this.skrythe.addPartOffset(this.skrythe.getHeadPart(), new Vec3(0.0D, -0.8D, 0.0D));
      }

      if (this.tickCount == 7 && this.skrythe.getTarget() != null) {
         Vec3 horizontalDir = (new Vec3(this.direction.x(), 0.0D, this.direction.z())).normalize();
         double lungeStrength = 1.5D;
         this.skrythe.setDeltaMovement(horizontalDir.x * lungeStrength, this.skrythe.getDeltaMovement().y, horizontalDir.z * lungeStrength);
      }

      if (this.tickCount > 7 && this.tickCount <= 15) {
         AttackDefinition attackDefinition = (new AttackDefinition.Builder()).damage(2.0F).knockback(AbstractLargeMonster.KnockbackType.FORWARD, 2.0D).breakShield(100).stun(35).build();
         this.skrythe.dealDamageInOrientedBox(this.skrythe.position(), Vec3.ZERO, 6.0D, 8.0D, 8.0D, attackDefinition);
      }

      if (this.tickCount == 16) {
         AttackDefinition attackDefinition = (new AttackDefinition.Builder()).damage(2.0F).knockback(AbstractLargeMonster.KnockbackType.FORWARD, 2.0D).breakShield(100).build();
         this.skrythe.dealDamageInOrientedBox(this.skrythe.position(), new Vec3(0.0D, 0.0D, 6.0D), 6.0D, 8.0D, 8.0D, attackDefinition);
      }

      if (this.tickCount >= 25) {
         this.isExecuting = false;
      }

   }
}
