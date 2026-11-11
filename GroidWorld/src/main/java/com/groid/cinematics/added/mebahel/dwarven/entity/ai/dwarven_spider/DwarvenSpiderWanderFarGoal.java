package com.groid.cinematics.added.mebahel.dwarven.entity.ai.dwarven_spider;

import com.groid.cinematics.added.mebahel.dwarven.entity.custom.DwemerEntity;
import com.groid.cinematics.added.mebahel.dwarven.entity.custom.DwemerSpiderEntity;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import org.jetbrains.annotations.Nullable;

public class DwarvenSpiderWanderFarGoal extends RandomStrollGoal {
   protected final float probability;
   public DwemerEntity mob;

   public DwarvenSpiderWanderFarGoal(DwemerEntity mob, double speed, float probability) {
      super(mob, speed);
      this.mob = mob;
      this.probability = probability;
   }

   public boolean canContinueToUse() {
      return !this.mob.getNavigation().isDone() && !this.mob.isVehicle() && !this.mob.getEntityData().get(DwemerSpiderEntity.IS_MINING);
   }

   protected @Nullable Vec3 getPosition() {
      if (this.mob.isInWaterOrBubble()) {
         Vec3 vec3d = LandRandomPos.getPos(this.mob, 15, 7);
         return vec3d == null ? super.getPosition() : vec3d;
      } else {
         return this.mob.getRandom().nextFloat() >= this.probability ? LandRandomPos.getPos(this.mob, 10, 7) : super.getPosition();
      }
   }

   public boolean canUse() {
      if (!this.mob.isVehicle() && !this.mob.getEntityData().get(DwemerSpiderEntity.IS_MINING)) {
         if (!this.forceTrigger && this.mob.getRandom().nextInt(reducedTickDelay(this.interval)) != 0) {
            return false;
         } else {
            Vec3 vec3d = this.getPosition();
            if (vec3d == null) {
               return false;
            } else {
               this.wantedX = vec3d.x;
               this.wantedY = vec3d.y;
               this.wantedZ = vec3d.z;
               this.forceTrigger = false;
               return true;
            }
         }
      } else {
         return false;
      }
   }
}
