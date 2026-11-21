package com.groid.cinematics.added.monsterexpansion.entity.ai.skrythe;

import java.util.EnumSet;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import com.groid.cinematics.added.monsterexpansion.entity.custom.AbstractLargeMonster;
import com.groid.cinematics.added.monsterexpansion.entity.custom.SkrytheEntity;
import com.groid.cinematics.added.monsterexpansion.network.ModNetwork;
import com.groid.cinematics.added.monsterexpansion.network.ScreenShakePacket;
import com.groid.cinematics.added.monsterexpansion.sounds.ModSounds;
import com.groid.cinematics.added.monsterexpansion.util.AttackDefinition;

public class SkrytheStompGoal extends Goal {
   private SkrytheEntity skrythe;
   private int tickCount = 0;
   private boolean isExecuting = false;
   private final int JUMP_HEIGHT = 2;
   private SkrytheStompGoal.Phase currentPhase;

   public SkrytheStompGoal(SkrytheEntity skrythe) {
      this.skrythe = skrythe;
      this.setFlags(EnumSet.of(Flag.MOVE, Flag.JUMP, Flag.LOOK));
   }

   public boolean canUse() {
      return this.skrythe.getTarget() != null && this.skrythe.getCurrentAbility() == SkrytheEntity.Ability.STOMP;
   }

   public boolean canContinueToUse() {
      return this.isExecuting && this.skrythe.getCurrentAbility() == SkrytheEntity.Ability.STOMP;
   }

   public void start() {
      this.tickCount = 0;
      this.isExecuting = true;
      this.currentPhase = SkrytheStompGoal.Phase.STARTUP;
      this.skrythe.getNavigation().stop();
      this.skrythe.setRotationManual(true);
      this.skrythe.setStompState(SkrytheEntity.StompState.STARTUP.ordinal());
   }

   public void stop() {
      this.isExecuting = false;
      this.skrythe.setStompState(SkrytheEntity.StompState.NONE.ordinal());
      if (this.skrythe.getCurrentAbility() == SkrytheEntity.Ability.STOMP) {
         this.skrythe.setRotationManual(false);
         this.skrythe.setCurrentAbility(SkrytheEntity.Ability.NONE);
      }

      this.currentPhase = null;
   }

   public void tick() {
      ++this.tickCount;
      switch (this.currentPhase) {
         case STARTUP:
            if (this.tickCount == 7) {
               this.skrythe.setDeltaMovement(this.skrythe.getDeltaMovement().add(0.0D, 2.0D, 0.0D));
            }

            if (this.tickCount >= 20) {
               this.tickCount = 0;
               this.currentPhase = SkrytheStompGoal.Phase.AIRBORNE;
               this.skrythe.setStompState(SkrytheEntity.StompState.AIRBORNE.ordinal());
               float targetYaw = this.skrythe.getPredictedAngle(1);
               this.skrythe.setTargetRotation(targetYaw, 0.0F, 10, AbstractLargeMonster.TurnDirection.SHORTEST, true);
            }
            break;
         case AIRBORNE:
            if (this.skrythe.onGround() && this.tickCount >= 10) {
               this.tickCount = 0;
               this.currentPhase = SkrytheStompGoal.Phase.SLAM;
               this.skrythe.setStompState(SkrytheEntity.StompState.SLAM.ordinal());
            }
            break;
         case SLAM:
            this.skrythe.setRotationManual(false);
            if (this.tickCount == 5) {
               this.skrythe.level().playSound((Player)null, this.skrythe.getX(), this.skrythe.getY(), this.skrythe.getZ(), (SoundEvent)ModSounds.GENERIC_LARGE_STOMP.get(), this.skrythe.getSoundSource(), 2.0F, 1.0F);
               ModNetwork.sendToClientsTracking(new ScreenShakePacket(20, 5.0F), this.skrythe);
               this.skrythe.spawnGroundEffects(new Vec3(0.0D, 0.0D, 5.0D), 10.0F, 80, 80, 20);
               this.skrythe.spawnSmashedGroundEffect(new Vec3(0.0D, 0.0D, 5.0D), 3.0F, 240);
               AttackDefinition attackDefinition = (new AttackDefinition.Builder()).damage(3.0F).knockback(AbstractLargeMonster.KnockbackType.UPWARD, 5.0D).ignoreShield().stun(55).build();
               this.skrythe.dealDamageInOrientedBox(this.skrythe.position(), new Vec3(0.0D, 0.0D, 5.0D), 20.0D, 8.0D, 20.0D, attackDefinition);
            }

            if (this.tickCount >= 18) {
               this.isExecuting = false;
            }
      }

   }

   private static enum Phase {
      STARTUP,
      AIRBORNE,
      SLAM;

      private Phase() {
      }
   }
}
