package com.groid.cinematics.added.monsterexpansion.entity.ai.skrythe;

import java.util.EnumSet;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import com.groid.cinematics.added.monsterexpansion.entity.custom.SkrytheEntity;
import com.groid.cinematics.added.monsterexpansion.sounds.ModSounds;

public class SkrytheRightFlinchGoal extends Goal {
   private SkrytheEntity skrythe;
   private int tickCount = 0;
   private boolean isExecuting = false;

   public SkrytheRightFlinchGoal(SkrytheEntity skrythe) {
      this.skrythe = skrythe;
      this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
   }

   public boolean canUse() {
      return this.skrythe.getCurrentStaggerState() == SkrytheEntity.StaggerState.RIGHT_FLINCH;
   }

   public boolean canContinueToUse() {
      return this.isExecuting && this.skrythe.getCurrentStaggerState() == SkrytheEntity.StaggerState.RIGHT_FLINCH;
   }

   public void start() {
      this.tickCount = 0;
      this.isExecuting = true;
      this.skrythe.setCurrentAbility(SkrytheEntity.Ability.STAGGER);
      this.skrythe.setDeltaMovement(Vec3.ZERO);
      this.skrythe.getNavigation().stop();
   }

   public void stop() {
      this.isExecuting = false;
      if (this.skrythe.getCurrentStaggerState() == SkrytheEntity.StaggerState.RIGHT_FLINCH) {
         this.skrythe.setCurrentAbility(SkrytheEntity.Ability.NONE);
      }

      if (this.skrythe.getCurrentStaggerState() == SkrytheEntity.StaggerState.RIGHT_FLINCH) {
         this.skrythe.setCurrentStaggerState(SkrytheEntity.StaggerState.NONE);
      }

   }

   public void tick() {
      ++this.tickCount;
      this.skrythe.setCurrentAbility(SkrytheEntity.Ability.STAGGER);
      if (this.tickCount == 1) {
         this.skrythe.level().playSound((Player)null, this.skrythe.getX(), this.skrythe.getY(), this.skrythe.getZ(), (SoundEvent)ModSounds.SKRYTHE_WING_BREAK.get(), this.skrythe.getSoundSource(), 2.0F, 1.0F);
      }

      if (this.tickCount <= 8) {
         Vec3 retreatVector = this.skrythe.getLookAngle().cross(new Vec3(0.0D, 1.0D, 0.0D)).scale(0.3D);
         this.skrythe.setDeltaMovement(retreatVector.x, 0.0D, retreatVector.z);
      }

      if (this.tickCount > 20) {
         this.isExecuting = false;
      }

   }
}
