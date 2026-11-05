package com.groid.cinematics.added.monsterexpansion.entity.ai.skrythe;

import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;
import com.groid.cinematics.added.monsterexpansion.entity.custom.AbstractLargeMonster;
import com.groid.cinematics.added.monsterexpansion.entity.custom.SkrytheEntity;
import com.groid.cinematics.added.monsterexpansion.network.ModNetwork;
import com.groid.cinematics.added.monsterexpansion.network.ScreenShakePacket;
import com.groid.cinematics.added.monsterexpansion.sounds.ModSounds;
import com.groid.cinematics.added.monsterexpansion.util.AttackDefinition;

public class SkrytheChargeGoal extends Goal {
   private final SkrytheEntity skrythe;
   private int tickCount = 0;
   private SkrytheChargeGoal.Phase currentPhase;
   private Vec3 chargeDestination;
   private boolean isExecuting = false;

   public SkrytheChargeGoal(SkrytheEntity skrythe) {
      this.skrythe = skrythe;
      this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
   }

   public boolean canUse() {
      return this.skrythe.getTarget() != null && this.skrythe.getCurrentAbility() == SkrytheEntity.Ability.CHARGE;
   }

   public boolean canContinueToUse() {
      return this.isExecuting && this.skrythe.getCurrentAbility() == SkrytheEntity.Ability.CHARGE;
   }

   public void start() {
      this.tickCount = 0;
      this.skrythe.setChargeState(SkrytheEntity.ChargeState.STARTUP.ordinal());
      this.currentPhase = SkrytheChargeGoal.Phase.STARTUP;
      this.isExecuting = true;
      this.skrythe.getNavigation().stop();
      this.skrythe.resetPartOffsets();
   }

   public void stop() {
      this.currentPhase = null;
      this.isExecuting = false;
      this.skrythe.setChargeState(SkrytheEntity.ChargeState.NONE.ordinal());
      if (this.skrythe.getCurrentAbility() == SkrytheEntity.Ability.CHARGE) {
         this.skrythe.setCurrentAbility(SkrytheEntity.Ability.NONE);
      }

      this.skrythe.getNavigation().stop();
      this.skrythe.resetPartOffsets();
   }

   public void tick() {
      ++this.tickCount;
      switch (this.currentPhase) {
         case STARTUP:
            this.skrythe.addPartOffset(this.skrythe.getHeadPart(), new Vec3(0.0D, 0.3D, 0.0D));
            if (this.tickCount >= 7) {
               this.chargeDestination = this.skrythe.getPredictedTargetPosition(this.skrythe.getTarget(), 30);
               Path path = this.skrythe.getNavigation().createPath(BlockPos.containing(this.chargeDestination), 0);
               if (path != null && !path.isDone()) {
                  this.skrythe.getNavigation().moveTo(path, 1.5D);
                  this.currentPhase = SkrytheChargeGoal.Phase.CHARGING;
                  this.skrythe.setChargeState(SkrytheEntity.ChargeState.CHARGING.ordinal());
                  this.tickCount = 0;
               } else {
                  this.isExecuting = false;
               }
            }
            break;
         case CHARGING:
            if (this.skrythe.getNavigation().isDone() || this.tickCount > 100) {
               this.currentPhase = SkrytheChargeGoal.Phase.SLAM;
               this.skrythe.setChargeState(SkrytheEntity.ChargeState.SLAM.ordinal());
               this.tickCount = 0;
            }
            break;
         case SLAM:
            if (this.tickCount == 5) {
               this.skrythe.level().playSound((Player)null, this.skrythe.getX(), this.skrythe.getY(), this.skrythe.getZ(), (SoundEvent)ModSounds.GENERIC_LARGE_STOMP.get(), this.skrythe.getSoundSource(), 2.0F, 1.0F);
               ModNetwork.sendToClientsTracking(new ScreenShakePacket(20, 5.0F), this.skrythe);
               this.skrythe.spawnGroundEffects(new Vec3(3.0D, 0.0D, 6.0D), 5.0F, 40, 30, 5);
               this.skrythe.spawnGroundEffects(new Vec3(-3.0D, 0.0D, 6.0D), 5.0F, 40, 30, 5);
               this.skrythe.spawnSmashedGroundEffect(new Vec3(0.0D, 0.0D, 6.0D), 3.0F, 240);
               AttackDefinition attackDefinition = (new AttackDefinition.Builder()).damage(3.0F).knockback(AbstractLargeMonster.KnockbackType.UPWARD, 2.0D).ignoreShield().stun(55).build();
               this.skrythe.dealDamageInOrientedBox(this.skrythe.position(), new Vec3(0.0D, 0.0D, 6.0D), 12.0D, 8.0D, 12.0D, attackDefinition);
            }

            if (this.tickCount >= 15) {
               this.currentPhase = null;
               this.isExecuting = false;
            }
      }

   }

   private static enum Phase {
      STARTUP,
      CHARGING,
      SLAM;

      private Phase() {
      }
   }
}
