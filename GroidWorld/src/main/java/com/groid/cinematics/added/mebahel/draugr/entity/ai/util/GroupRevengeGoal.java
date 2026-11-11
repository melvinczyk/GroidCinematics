package com.groid.cinematics.added.mebahel.draugr.entity.ai.util;

import java.util.EnumSet;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.entity.ai.goal.Goal.Flag;

public class GroupRevengeGoal extends HurtByTargetGoal {
   private final Class<?>[] helperTypes;

   public GroupRevengeGoal(PathfinderMob mob, Class<?>... helperTypes) {
      super(mob, new Class[0]);
      this.helperTypes = helperTypes;
      this.setFlags(EnumSet.of(Flag.TARGET));
   }

   protected void alertOthers() {
      Mob mob = this.mob;
      LivingEntity attacker = mob.getLastHurtByMob();
      if (attacker != null) {
         if (!this.isHelperType(attacker)) {
            double range = 10.0D;
            AABB box = AABB.unitCubeFromLowerCorner(mob.position()).inflate(range, range, range);

            for(Mob ally : mob.level().getEntitiesOfClass(Mob.class, box, (mobEntity) -> {
               if (mobEntity == mob) {
                  return false;
               } else if (mobEntity.isAggressive()) {
                  return false;
               } else if (!mobEntity.isAlive()) {
                  return false;
               } else {
                  return !(mobEntity instanceof PathfinderMob) ? false : this.isHelperType(mobEntity);
               }
            })) {
               this.alertOther(ally, attacker);
            }

         }
      }
   }

   private boolean isHelperType(LivingEntity entity) {
      for(Class<?> helper : this.helperTypes) {
         if (helper.isInstance(entity)) {
            return true;
         }
      }

      return false;
   }

   protected void alertOther(Mob mob, LivingEntity target) {
      mob.setTarget(target);
   }
}
