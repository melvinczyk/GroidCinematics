package com.groid.cinematics.added.kotm.gumborah;

public final class EagleTakeoff {
   private EagleTakeoff() {
   }

   public static void phase0(KingGumborahEntity var0, EagleDrop.St var1) {
      if (EagleDrop.gone(var0, var1.victim)) {
         EagleDrop.end(var0, var1);
      } else {
         var0.landing = false;
         if (var0.flightUntil < var0.tickCount + 200) {
            var0.flightUntil = var0.tickCount + 400;
         }

         int var2 = var0.action();
         if (var0.isFlying()) {
            if (var2 != 9 || !(var0.actionTime(0.0F) < 30.0F) || var1.t >= 50) {
               if (var2 == 10) {
                  var0.startAction(0);
               }

               var1.phase = 1;
               var1.t = 0;
            }
         } else if (var2 == 9) {
            if (var1.t > 50) {
               var0.setFlying(true);
            }

         } else {
            var0.scheduledTicks.clear();
            var0.scheduledJobs.clear();
            var0.startAction(0);
            if (!var0.takeOff()) {
               var0.setFlying(true);
            }

         }
      }
   }

   public static void guard(KingGumborahEntity var0, EagleDrop.St var1) {
      if (var1.phase >= 1 && var1.phase <= 3) {
         var0.landing = false;
         if (var0.action() == 10) {
            var0.startAction(0);
         }

         if (!var0.isFlying()) {
            var0.setFlying(true);
         }

      }
   }
}
