package com.groid.cinematics.added.kotm.gumborah;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.world.entity.LivingEntity;

public final class GumKick {
   static final float LAUGH_CHANCE = 0.3F;
   static final Map<KingGumborahEntity, Integer> FORCE = new WeakHashMap();

   private GumKick() {
   }

   public static void afterKick(KingGumborahEntity var0, int var1, LivingEntity var2) {
      Integer var3;
      synchronized(FORCE) {
         var3 = (Integer)FORCE.remove(var0);
      }

      boolean var7 = var3 != null && var0.tickCount - var3 < 80;
      if (!var7) {
         if (var0.tickCount - var1 <= 10) {
            return;
         }

         if (var0.getRandom().nextFloat() >= 0.3F) {
            return;
         }
      }

      var0.laughRoar(var2);
   }

   public static boolean special(String var0) {
      return "kicklaugh".equals(var0) || GumToss.special(var0);
   }

   public static String dispatch(KingGumborahEntity var0, LivingEntity var1, String var2) {
      return "kicklaugh".equals(var2) ? command(var0, var1) : GumToss.dispatch(var0, var1, var2);
   }

   public static String[] moves(String[] var0) {
      String[] var1 = GumToss.moves(var0);
      String[] var2 = new String[var1.length + 1];
      System.arraycopy(var1, 0, var2, 0, var1.length);
      var2[var1.length] = "kicklaugh";
      return var2;
   }

   public static String[] desc(String[] var0) {
      String[] var1 = GumToss.desc(var0);
      String[] var2 = new String[var1.length + 1];
      System.arraycopy(var1, 0, var2, 0, var1.length);
      var2[var1.length] = "kicks, then lets out his laughing roar";
      return var2;
   }

   static String command(KingGumborahEntity var0, LivingEntity var1) {
      if (!var0.isAlive()) {
         return "is dead";
      } else if (var0.knockout > 0) {
         return "is knocked out";
      } else if (var0.deepSleep) {
         return "is asleep";
      } else if (var0.isFlying()) {
         return "can't kick while flying";
      } else if (EagleDrop.busy(var0)) {
         return "is busy with an Eagle Drop";
      } else if (GumToss.busy(var0)) {
         return "is in the middle of another move";
      } else {
         var0.awake = true;
         LivingEntity var2 = null;
         LivingEntity var3 = var0.getTarget();
         if (var3 != null && EagleVictim.ok(var0, var3, var1)) {
            var2 = var3;
         }

         if (var2 == null) {
            LivingEntity var4 = EagleVictim.pick(var0, var1);
            if (var4 != null && var4 != var1 && EagleVictim.ok(var0, var4, var1)) {
               var2 = var4;
            }
         }

         if (!var0.kick(var2)) {
            return "is in the middle of another move";
         } else {
            synchronized(FORCE) {
               FORCE.put(var0, var0.tickCount);
               return null;
            }
         }
      }
   }
}
