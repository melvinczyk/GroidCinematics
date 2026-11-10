package com.groid.cinematics.added.antarchy.entity;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class CavarynBurrowingMobBehavior {
   private static final int MAX_UPWARD_SEARCH = 8;

   private CavarynBurrowingMobBehavior() {
   }

   public static void moveOutOfBlocks(Mob mob) {
      Level box$t = mob.level();
      if (box$t instanceof ServerLevel level) {
         if (mob.isAlive()) {
            AABB box = mob.getBoundingBox();
            if (level.noCollision(mob, box)) {
               return;
            }

            double startY = mob.getY();

            for(int offset = 1; offset <= 8; ++offset) {
               double candidateY = Math.floor(startY) + (double)offset;
               AABB candidateBox = box.move(0.0D, candidateY - startY, 0.0D);
               if (level.noCollision(mob, candidateBox)) {
                  mob.setPos(mob.getX(), candidateY, mob.getZ());
                  Vec3 motion = mob.getDeltaMovement();
                  mob.setDeltaMovement(motion.x, Math.max(0.0D, motion.y), motion.z);
                  mob.fallDistance = 0.0F;
                  mob.getNavigation().stop();
                  return;
               }
            }

            return;
         }
      }

   }
}
