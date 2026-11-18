package com.groid.cinematics.added.specialmobs.entity.ai.goal;

import com.groid.cinematics.added.specialmobs.entity.ghast._SpecialGhastEntity;
import java.util.EnumSet;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;

public class SpecialGhastLookAroundGoal extends Goal {
   private final _SpecialGhastEntity ghast;

   public SpecialGhastLookAroundGoal(_SpecialGhastEntity entity) {
      this.ghast = entity;
      this.setFlags(EnumSet.of(Flag.LOOK));
   }

   public boolean canUse() {
      return true;
   }

   public void tick() {
      LivingEntity target = this.ghast.getTarget();
      if (target != null) {
         float range = this.ghast.getSpecialData().getRangedAttackMaxRange() > 0.0F ? this.ghast.getSpecialData().getRangedAttackMaxRange() : 16.0F;
         if (target.distanceToSqr(this.ghast) < (double)(range * range)) {
            this.setFacing(target.getX() - this.ghast.getX(), target.getZ() - this.ghast.getZ());
            return;
         }
      }

      this.setFacing(this.ghast.getDeltaMovement().x, this.ghast.getDeltaMovement().z);
   }

   public boolean requiresUpdateEveryTick() {
      return true;
   }

   private void setFacing(double x, double z) {
      this.ghast.setYRot((float)Mth.atan2(x, z) * -180.0F / (float)Math.PI);
      this.ghast.yBodyRot = this.ghast.getYRot();
   }
}
