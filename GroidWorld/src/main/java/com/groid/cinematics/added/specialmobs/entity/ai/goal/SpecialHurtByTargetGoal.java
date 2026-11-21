package com.groid.cinematics.added.specialmobs.entity.ai.goal;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.phys.AABB;

public class SpecialHurtByTargetGoal extends HurtByTargetGoal {
   private final Class<? extends Mob> parentClass;
   private Class<?>[] toIgnoreAlert;

   public SpecialHurtByTargetGoal(PathfinderMob entity, Class<? extends Mob> parent, Class<?>... ignoreEntities) {
      super(entity, ignoreEntities);
      this.parentClass = parent;
   }

   public SpecialHurtByTargetGoal setAlertOthers(Class<?>... except) {
      this.toIgnoreAlert = except;
      super.setAlertOthers(except);
      return this;
   }

   protected void alertOthers() {
      LivingEntity target = this.mob.getLastHurtByMob();
      if (target != null) {
         double range = this.getFollowDistance();
         AABB boundingBox = AABB.unitCubeFromLowerCorner(this.mob.position()).inflate(range, 10.0D, range);

         for(Mob entity : this.mob.level().getEntitiesOfClass(this.parentClass, boundingBox)) {
            if (this.mob != entity && entity.getTarget() == null && (!(this.mob instanceof TamableAnimal) || ((TamableAnimal)this.mob).getOwner() == ((TamableAnimal)entity).getOwner()) && !entity.isAlliedTo(target) && this.shouldAlert(entity)) {
               this.alertOther(entity, target);
            }
         }

      }
   }

   private boolean shouldAlert(Mob entity) {
      if (this.toIgnoreAlert == null) {
         return true;
      } else {
         for(Class<?> ignoreClass : this.toIgnoreAlert) {
            if (ignoreClass.isAssignableFrom(entity.getClass())) {
               return false;
            }
         }

         return true;
      }
   }
}
