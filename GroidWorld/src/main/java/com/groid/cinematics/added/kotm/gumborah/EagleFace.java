package com.groid.cinematics.added.kotm.gumborah;

import net.minecraft.world.entity.player.Player;
import java.util.Iterator;
import java.lang.reflect.Field;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;

public final class EagleFace {
   static final int BIT = 64;
   static EntityDataAccessor<Byte> flags;
   static boolean broken;

   private EagleFace() {
   }

   static EntityDataAccessor<Byte> acc() throws ReflectiveOperationException {
      if (flags == null) {
         Field var0 = Mob.class.getDeclaredField("DATA_MOB_FLAGS_ID");
         var0.setAccessible(true);
         flags = (EntityDataAccessor)var0.get((Object)null);
      }

      return flags;
   }

   static boolean flipped(KingGumborahEntity var0) {
      if (broken) {
         return false;
      } else {
         try {
            return (var0.getEntityData().get(acc()) & 64) != 0;
         } catch (Throwable var2) {
            broken = true;
            return false;
         }
      }
   }

   public static void roll(KingGumborahEntity var0) {
      if (!broken) {
         try {
            boolean var1 = var0.getRandom().nextBoolean();
            byte var2 = var0.getEntityData().get(acc());
            byte var3 = (byte)(var1 ? var2 | 64 : var2 & -65);
            if (var3 != var2) {
               var0.getEntityData().set(acc(), var3);
            }
         } catch (Throwable var4) {
            broken = true;
         }

      }
   }

   public static float yaw(float var0, KingGumborahEntity var1) {
      return flipped(var1) ? var0 + 180.0F : var0;
   }

   public static void olds(Entity var0, float var1) {
      if (Math.abs(wrap(var1 - var0.yRotO)) > 60.0F) {
         var0.yRotO = var1;
      }

      if (var0 instanceof LivingEntity var2) {
         if (Math.abs(wrap(var1 - var2.yBodyRotO)) > 60.0F) {
            var2.yBodyRotO = var1;
         }

         if (Math.abs(wrap(var1 - var2.yHeadRotO)) > 60.0F) {
            var2.yHeadRotO = var1;
         }
      }

   }

   static float wrap(float var0) {
      var0 %= 360.0F;
      if (var0 >= 180.0F) {
         var0 -= 360.0F;
      }

      if (var0 < -180.0F) {
         var0 += 360.0F;
      }

      return var0;
   }

   public static boolean flies(String var0, String var1) {
      return var0.startsWith(var1) && !var0.contains("Galactic");
   }

   public static boolean riderSits(Entity var0) {
      Iterator var1 = var0.getPassengers().iterator();

      Object var2;
      do {
         if (!var1.hasNext()) {
            return true;
         }

         var2 = var1.next();
      } while(var2 instanceof Player);

      return false;
   }
}
