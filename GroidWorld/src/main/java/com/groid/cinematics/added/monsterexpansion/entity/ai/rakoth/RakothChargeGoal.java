package com.groid.cinematics.added.monsterexpansion.entity.ai.rakoth;

import java.util.EnumSet;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import com.groid.cinematics.added.monsterexpansion.entity.custom.AbstractLargeMonster;
import com.groid.cinematics.added.monsterexpansion.entity.custom.RakothEntity;
import com.groid.cinematics.added.monsterexpansion.sounds.ModSounds;
import com.groid.cinematics.added.monsterexpansion.util.AttackDefinition;

public class RakothChargeGoal extends Goal {
   private RakothEntity rakoth;
   private int tickCount = 0;
   private RakothChargeGoal.Phase currentPhase;
   private boolean isExecuting = false;

   public RakothChargeGoal(RakothEntity rakoth) {
      this.rakoth = rakoth;
      this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
   }

   public boolean canUse() {
      return this.rakoth.getTarget() != null && this.rakoth.getCurrentAbility() == RakothEntity.Ability.CHARGE;
   }

   public boolean canContinueToUse() {
      return this.isExecuting && this.rakoth.getCurrentAbility() == RakothEntity.Ability.CHARGE;
   }

   public void start() {
      this.tickCount = 0;
      this.isExecuting = true;
      this.currentPhase = RakothChargeGoal.Phase.CHARGE;
      this.rakoth.getNavigation().stop();
      this.rakoth.setDeltaMovement(Vec3.ZERO);
      this.rakoth.setRotationManual(true);
      this.rakoth.setChargeState(RakothEntity.ChargeState.CHARGE.ordinal());
      this.rakoth.startTrackingEntity(this.rakoth.getTarget(), 10, 10.0F);
   }

   public void stop() {
      this.isExecuting = false;
      this.currentPhase = null;
      this.rakoth.getNavigation().stop();
      this.rakoth.setDeltaMovement(Vec3.ZERO);
      if (this.rakoth.getCurrentAbility() == RakothEntity.Ability.CHARGE) {
         this.rakoth.setCurrentAbility(RakothEntity.Ability.NONE);
      }

      this.rakoth.setChargeState(RakothEntity.ChargeState.NONE.ordinal());
      this.rakoth.setRotationManual(false);
   }

   public void tick() {
      ++this.tickCount;
      switch (this.currentPhase) {
         case CHARGE:
            if (this.tickCount >= 10 && (this.tickCount + 5) % 10 == 0 && this.tickCount < 60) {
               this.rakoth.level().playSound((Player)null, this.rakoth.getX(), this.rakoth.getY(), this.rakoth.getZ(), (SoundEvent)ModSounds.RAKOTH_GALLOP.get(), this.rakoth.getSoundSource(), 1.0F, 1.0F);
            }

            if (this.tickCount == 10) {
               if (!this.rakoth.isEnraged()) {
                  this.rakoth.startTrackingEntity(this.rakoth.getTarget(), 100, 0.5F);
               } else {
                  this.rakoth.startTrackingEntity(this.rakoth.getTarget(), 100, 0.75F);
               }
            }

            if (this.tickCount >= 10 && this.tickCount <= 65) {
               Vec3 dir = this.rakoth.getLookAngle().normalize().scale(1.0D);
               this.rakoth.setScaledHorizontalDeltaMovement(dir);
               AttackDefinition attackDefinition = (new AttackDefinition.Builder()).damage(2.0F).knockback(AbstractLargeMonster.KnockbackType.FORWARD, 1.0D).breakShield(100).stun(15).build();
               this.rakoth.dealDamageInOrientedBox(this.rakoth.position(), new Vec3(0.0D, 0.0D, 4.0D), 5.0D, 8.0D, 8.0D, attackDefinition);
            }

            if ((this.tickCount == 18 || this.tickCount == 28 || this.tickCount == 38 || this.tickCount == 48) && (this.rakoth.getTargetRelativePosition(this.rakoth.getTarget()) == AbstractLargeMonster.RelativePosition.BACK || this.rakoth.getTargetRelativePosition(this.rakoth.getTarget()) == AbstractLargeMonster.RelativePosition.BACK_LEFT || this.rakoth.getTargetRelativePosition(this.rakoth.getTarget()) == AbstractLargeMonster.RelativePosition.BACK_RIGHT)) {
               this.tickCount = 0;
               this.rakoth.stopTracking();
               this.currentPhase = RakothChargeGoal.Phase.END;
               this.rakoth.setChargeState(RakothEntity.ChargeState.END.ordinal());
               this.rakoth.setScaledHorizontalDeltaMovement(this.rakoth.getLookAngle().normalize().scale(0.4000000059604645D));
            }

            if (this.tickCount >= 57) {
               this.tickCount = 0;
               this.rakoth.stopTracking();
               this.currentPhase = RakothChargeGoal.Phase.END;
               this.rakoth.setChargeState(RakothEntity.ChargeState.END.ordinal());
               this.rakoth.setScaledHorizontalDeltaMovement(this.rakoth.getLookAngle().normalize().scale(0.4000000059604645D));
            }
            break;
         case END:
            if (this.tickCount == 1) {
               this.rakoth.level().playSound((Player)null, this.rakoth.getX(), this.rakoth.getY(), this.rakoth.getZ(), (SoundEvent)ModSounds.GENERIC_DRAG.get(), this.rakoth.getSoundSource(), 1.3F, 0.9F);
            }

            if (this.tickCount <= 20) {
               float slideSpeed = 0.8F * (1.0F - (float)this.tickCount / 20.0F);
               this.rakoth.setScaledHorizontalDeltaMovement(this.rakoth.getLookAngle().normalize().scale((double)Math.max(slideSpeed, 0.0F)));
               this.rakoth.spawnGroundEffects(new Vec3(0.0D, 0.0D, 0.0D), 6.0F, 10, 5, 1);
            } else {
               this.rakoth.setDeltaMovement(Vec3.ZERO);
            }

            if (this.tickCount >= 20) {
               this.isExecuting = false;
            }
      }

   }

   private static enum Phase {
      CHARGE,
      END;

      private Phase() {
      }
   }
}
