package com.groid.cinematics.added.kotm.gumborah;

import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.AABB;
import java.util.Iterator;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public final class EagleVictim {
   private EagleVictim() {
   }

   static boolean ok(KingGumborahEntity var0, Entity var1, LivingEntity var2) {
      if (var1 instanceof LivingEntity && var1 != var0 && var1 != var2 && var1.isAlive()) {
         if (var1 instanceof KingGumborahEntity) {
            return false;
         } else if (KingGumborahEntity.untouchable(var1)) {
            return false;
         } else if (var1 instanceof Player && false) {
            return false;
         } else {
            return !var0.hasPassenger(var1);
         }
      } else {
         return false;
      }
   }

   public static LivingEntity pick(KingGumborahEntity var0, LivingEntity var1) {
      try {
         LivingEntity var2 = var0.getTarget();
         if (var2 != null && var2.isAlive() && !KingGumborahEntity.untouchable(var2) && var2 != var0 && !(var2 instanceof KingGumborahEntity)) {
            return var1;
         }

         if (var1 instanceof Player) {
            Vec3 var3 = var1.getEyePosition();
            Vec3 var4 = var1.getViewVector(1.0F);
            LivingEntity var5 = null;
            double var6 = Double.MAX_VALUE;
            AABB var8 = new AABB(var3.x - 96.0, var3.y - 96.0, var3.z - 96.0, var3.x + 96.0, var3.y + 96.0, var3.z + 96.0);
            Iterator var9 = var0.level().getEntitiesOfClass(LivingEntity.class, var8).iterator();

            while(var9.hasNext()) {
               Object var10 = var9.next();
               LivingEntity var11 = (LivingEntity)var10;
               if (ok(var0, var11, var1)) {
                  Vec3 var12 = new Vec3(var11.getX(), var11.getY() + (double)var11.getBbHeight() * 0.5, var11.getZ());
                  Vec3 var13 = var12.subtract(var3);
                  double var14 = var13.length();
                  if (!(var14 < 0.5) && !(var14 > 96.0)) {
                     double var16 = var13.dot(var4) / var14;
                     double var18 = Math.max(1.0, (double)var11.getBbWidth() * 0.5 + 1.0);
                     double var20 = Math.sqrt(Math.max(0.0, 1.0 - var16 * var16)) * var14;
                     if (!(var16 <= 0.0) && !(var20 > var18)) {
                        double var22 = var14 + var20 * 4.0;
                        if (var22 < var6) {
                           var6 = var22;
                           var5 = var11;
                        }
                     }
                  }
               }
            }

            if (var5 != null) {
               return var5;
            }
         }

         LivingEntity var25 = null;
         double var26 = Double.MAX_VALUE;
         AABB var27 = var0.getBoundingBox().inflate(48.0);
         Iterator var7 = var0.level().getEntitiesOfClass(LivingEntity.class, var27).iterator();

         while(var7.hasNext()) {
            Object var28 = var7.next();
            LivingEntity var29 = (LivingEntity)var28;
            if (ok(var0, var29, var1) && !(var29 instanceof Player)) {
               double var30 = var29.distanceToSqr(var0);
               if (var30 < var26) {
                  var26 = var30;
                  var25 = var29;
               }
            }
         }

         if (var25 != null) {
            return var25;
         }
      } catch (RuntimeException var24) {
      }

      return var1;
   }
}
