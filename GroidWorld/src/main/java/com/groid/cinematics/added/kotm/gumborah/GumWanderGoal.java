package com.groid.cinematics.added.kotm.gumborah;

import java.util.EnumSet;
import java.util.UUID;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.player.Player;

public final class GumWanderGoal extends Goal {
   final KingGumborahEntity g;
   double tx;
   double tz;
   int timeout;
   int stuck;
   double lx;
   double lz;

   public GumWanderGoal(KingGumborahEntity var1) {
      this.g = var1;
      this.setFlags(EnumSet.of(Flag.MOVE));
   }

   static Player owner(KingGumborahEntity var0) {
      UUID var1 = null;
      return var1 == null ? null : var0.level().getPlayerByUUID(var1);
   }

   static boolean idle(KingGumborahEntity var0) {
      if (var0.level().isClientSide) {
         return false;
      } else {
         LivingEntity var1 = var0.getTarget();
         if (var1 != null && var1.isAlive()) {
            return false;
         } else if (!var0.deepSleep && !var0.isSitting() && var0.knockout <= 0 && !var0.fleeing() && !var0.isFlying() && !var0.landing) {
            if (var0.action() == 0 && !var0.isVehicle() && var0.tickCount >= var0.speedLockUntil) {
               if (EagleDrop.busy(var0)) {
                  return false;
               } else if (false) {
                  if (false) {
                     return false;
                  } else {
                     Player var2 = owner(var0);
                     return var2 != null && var2.level() == var0.level() && var0.distanceTo(var2) < 12.0F;
                  }
               } else {
                  return true;
               }
            } else {
               return false;
            }
         } else {
            return false;
         }
      }
   }

   public boolean canUse() {
      if (!idle(this.g)) {
         return false;
      } else {
         boolean var1 = false;
         if (this.g.getRandom().nextInt(var1 ? 50 : 40) != 0) {
            return false;
         } else {
            double var2 = this.g.getX();
            double var4 = this.g.getZ();
            double var6 = 10.0D;
            double var8 = 16.0D;
            if (var1) {
               Player var10 = owner(this.g);
               if (var10 == null) {
                  return false;
               }

               var2 = var10.getX();
               var4 = var10.getZ();
               var6 = 5.0D;
               var8 = 9.0D;
            }

            double var14 = this.g.getRandom().nextDouble() * Math.PI * 2.0D;
            double var12 = var6 + this.g.getRandom().nextDouble() * var8;
            this.tx = var2 + Math.cos(var14) * var12;
            this.tz = var4 + Math.sin(var14) * var12;
            this.timeout = 300;
            this.stuck = 0;
            this.lx = this.g.getX();
            this.lz = this.g.getZ();
            return true;
         }
      }
   }

   public boolean canContinueToUse() {
      double var1 = this.g.getX() - this.tx;
      double var3 = this.g.getZ() - this.tz;
      return idle(this.g) && this.timeout > 0 && this.stuck < 40 && var1 * var1 + var3 * var3 > 6.25D;
   }

   public void tick() {
      --this.timeout;
      double var1 = this.g.getX() - this.lx;
      double var3 = this.g.getZ() - this.lz;
      this.stuck = var1 * var1 + var3 * var3 < 1.0E-4D ? this.stuck + 1 : 0;
      this.lx = this.g.getX();
      this.lz = this.g.getZ();
      this.g.getMoveControl().setWantedPosition(this.tx, this.g.getY(), this.tz, false ? 0.55D : 0.6D);
   }
}
