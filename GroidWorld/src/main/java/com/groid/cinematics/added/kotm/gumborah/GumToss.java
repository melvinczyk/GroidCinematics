package com.groid.cinematics.added.kotm.gumborah;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

public final class GumToss {
   public static final int ACTION = 19;
   static final int GRAB_T = 19;
   static final int RELEASE_T = 42;
   static final int LAUGH_T = 61;
   static final int END_T = 64;
   private static final Map<KingGumborahEntity, GumToss.St> STATES = new WeakHashMap();
   private static boolean clientHooked;
   private static Field lastHurt;
   private static boolean lastHurtBroken;

   private GumToss() {
   }

   public static String[] acts(String[] var0) {
      String[] var1 = var0.length > 20 ? var0 : new String[21];
      if (var1 != var0) {
         System.arraycopy(var0, 0, var1, 0, var0.length);
      }

      var1[19] = "toss";
      var1[20] = "crush";
      return var1;
   }

   public static String[] moves(String[] var0) {
      String[] var1 = new String[var0.length + 2];
      System.arraycopy(var0, 0, var1, 0, var0.length);
      var1[var0.length] = "toss";
      var1[var0.length + 1] = "crush";
      return var1;
   }

   public static String[] desc(String[] var0) {
      String[] var1 = new String[var0.length + 2];
      System.arraycopy(var0, 0, var1, 0, var0.length);
      var1[var0.length] = "grabs a mob with all three heads and tosses it";
      var1[var0.length + 1] = "roars, soars up and crashes down on a mob";
      return var1;
   }

   public static boolean special(String var0) {
      return "eagledrop".equals(var0) || "toss".equals(var0) || "crush".equals(var0);
   }

   public static String dispatch(KingGumborahEntity var0, LivingEntity var1, String var2) {
      if ("toss".equals(var2)) {
         return command(var0, var1);
      } else {
         return "crush".equals(var2) ? GumCrush.command(var0, var1) : EagleDrop.command(var0, var1);
      }
   }

   static boolean busy(KingGumborahEntity var0) {
      if (!var0.modelLocked() && !GumCrush.active(var0)) {
         GumToss.St var1 = (GumToss.St)STATES.get(var0);
         return var1 != null && var1.victim != null;
      } else {
         return true;
      }
   }

   public static String command(KingGumborahEntity var0, LivingEntity var1) {
      try {
         if (!var0.isAlive()) {
            return "is dead";
         } else if (var0.knockout > 0) {
            return "is knocked out";
         } else if (var0.isFlying()) {
            return "can't toss while flying";
         } else if (EagleDrop.busy(var0)) {
            return "is busy with an Eagle Drop";
         } else if (busy(var0)) {
            return "is busy";
         } else {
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

            if (var2 == null) {
               return "has nobody to toss";
            } else if (!var2.isPassenger() && !var0.hasPassenger(var2)) {
               GumToss.St var6 = new GumToss.St();
               var6.victim = var2;
               var6.approachUntil = var0.tickCount + 200;
               STATES.put(var0, var6);
               if (inRange(var0, var2)) {
                  begin(var0, var6);
               }

               return null;
            } else {
               return "can't grab that mob";
            }
         }
      } catch (LinkageError | RuntimeException var5) {
         return "couldn't toss (" + var5 + ")";
      }
   }

   static double reach(KingGumborahEntity var0, LivingEntity var1) {
      return 9.0D + (double)var1.getBbWidth() * 0.5D + 3.0D;
   }

   static boolean inRange(KingGumborahEntity var0, LivingEntity var1) {
      double var2 = var1.getX() - var0.getX();
      double var4 = var1.getZ() - var0.getZ();
      return Math.sqrt(var2 * var2 + var4 * var4) <= reach(var0, var1) && Math.abs(var1.getY() - var0.getY()) < 14.0D;
   }

   static float yawTo(KingGumborahEntity var0, LivingEntity var1) {
      double var2 = var1.getX() - var0.getX();
      double var4 = var1.getZ() - var0.getZ();
      return (float)Math.toDegrees(Math.atan2(var4, var2)) - 90.0F;
   }

   static void begin(KingGumborahEntity var0, GumToss.St var1) {
      var1.acting = true;
      var1.yaw = yawTo(var0, var1.victim);
      var1.lastT = -1;
      var0.getNavigation().stop();
      var0.setYaw(var1.yaw);
      var0.speedLockUntil = var0.tickCount + 64 + 2;
      var0.startAction(19);
   }

   public static void tick(KingGumborahEntity var0) {
      try {
         if (var0.level().isClientSide) {
            if (!clientHooked) {
               clientHooked = true;
               GumTossClient.hook();
            }

            GumTossClient.tick(var0);
            return;
         }

         GumCrush.tick(var0);
         GumToss.St var1 = (GumToss.St)STATES.get(var0);
         if (var1 == null) {
            return;
         }

         serverTick(var0, var1);
      } catch (LinkageError | RuntimeException var2) {
         STATES.remove(var0);
      }

   }

   private static void drop(KingGumborahEntity var0) {
      STATES.remove(var0);
   }

   private static void serverTick(KingGumborahEntity var0, GumToss.St var1) {
      LivingEntity var2 = var1.victim;
      if (var0.isAlive() && var0.knockout <= 0 && !var0.isFlying()) {
         if (!var1.acting) {
            if (var2 != null && var2.isAlive() && var0.tickCount <= var1.approachUntil) {
               if (inRange(var0, var2) && !var0.modelLocked()) {
                  begin(var0, var1);
               } else {
                  var0.getNavigation().moveTo(var2, 1.0D);
               }
            } else {
               drop(var0);
            }
         } else if (var0.action() != 19) {
            drop(var0);
         } else {
            int var3 = (int)var0.actionTime(0.0F);
            if (var3 < var1.lastT) {
               drop(var0);
            } else {
               var1.lastT = var3;
               var0.setYaw(var1.yaw);
               if (var3 < 42) {
                  var0.getNavigation().stop();
                  var0.setDeltaMovement(new Vec3(0.0D, var0.getDeltaMovement().y, 0.0D));
               }

               if (var3 == 6) {
                  var0.play("bite_windup", 5.0F);
               }

               if (var3 < 19 && var2 != null && var2.isAlive()) {
                  var1.yaw = approach(var1.yaw, yawTo(var0, var2), 6.0F);
               }

               if (!var1.grabbed && !var1.released && var3 >= 19) {
                  var1.grabbed = true;
                  if (var2 != null && var2.isAlive() && !var2.isPassenger()) {
                     Vec3 var4 = mouths(var0);
                     double var5 = var2.getX() - var4.x;
                     double var7 = var2.getZ() - var4.z;
                     double var9 = Math.sqrt(var5 * var5 + var7 * var7);
                     double var11 = var2.getY() + (double)var2.getBbHeight();
                     double var13 = var2.getY();
                     double var15 = var4.y > var11 ? var4.y - var11 : (var4.y < var13 ? var13 - var4.y : 0.0D);
                     if (var9 <= 7.0D + (double)var2.getBbWidth() * 0.5D && var15 <= 9.0D) {
                        var0.play("bite", 6.0F);
                        hit(var0, var2, 1.0F);
                        if (!var2.isAlive()) {
                           var1.victim = null;
                        }
                     } else {
                        var1.victim = null;
                     }
                  } else {
                     var1.victim = null;
                  }

                  var2 = var1.victim;
                  if (var2 == null) {
                     var0.play("bite", 4.0F);
                  }
               }

               if (var1.grabbed && !var1.released && var2 != null) {
                  if (!var2.isAlive()) {
                     var1.victim = null;
                     var2 = null;
                  } else if (var3 < 42) {
                     hold(var0, var1, var2);
                  }
               }

               if (!var1.released && var3 >= 42) {
                  var1.released = true;
                  if (var2 != null && var2.isAlive()) {
                     double var17 = Math.toRadians((double)var1.yaw);
                     double var6 = -Math.sin(var17);
                     double var8 = Math.cos(var17);
                     double var10 = 2.4D;
                     var2.setDeltaMovement(new Vec3(var6 * var10, 0.95D, var8 * var10));
                     GumKnock.tossed(var2);
                     var2.hurtMarked = true;
                     var2.hasImpulse = true;
                     var2.fallDistance = 0.0F;
                     var0.play("beam_throw", 6.0F);
                     hit(var0, var2, 0.8F);
                  }
               }

               if (!var1.laughed && var3 >= 61) {
                  var1.laughed = true;
                  if (var1.victim != null && quietLately(var0)) {
                     LivingEntity var18 = var1.victim.isAlive() ? var1.victim : null;
                     if (!var0.laughRoar(var18)) {
                        var0.startAction(0);
                     }
                  } else {
                     var0.startAction(0);
                  }

                  drop(var0);
               } else {
                  if (var3 > 74) {
                     var0.startAction(0);
                     drop(var0);
                  }

               }
            }
         }
      } else {
         drop(var0);
      }
   }

   static float approach(float var0, float var1, float var2) {
      float var3;
      for(var3 = var1 - var0; var3 > 180.0F; var3 -= 360.0F) {
      }

      while(var3 < -180.0F) {
         var3 += 360.0F;
      }

      if (var3 > var2) {
         var3 = var2;
      }

      if (var3 < -var2) {
         var3 = -var2;
      }

      return var0 + var3;
   }

   static Vec3 mouths(KingGumborahEntity var0) {
      Matrix4f[] var1 = var0.serverPose();
      double var2 = 0.0D;
      double var4 = 0.0D;
      double var6 = 0.0D;

      for(int var8 = 0; var8 < 3; ++var8) {
         Vec3 var9 = var0.mouthWorld(var1, var8);
         var2 += var9.x;
         var4 += var9.y;
         var6 += var9.z;
      }

      return new Vec3(var2 / 3.0D, var4 / 3.0D, var6 / 3.0D);
   }

   private static void hold(KingGumborahEntity var0, GumToss.St var1, LivingEntity var2) {
      Vec3 var3 = mouths(var0);
      double var4 = Math.toRadians((double)var1.yaw);
      double var6 = -Math.sin(var4);
      double var8 = Math.cos(var4);
      double var10 = (double)var2.getBbWidth() * 0.3D;
      double var12 = var3.x + var6 * var10;
      double var14 = var3.y - (double)var2.getBbHeight() * 0.55D;
      double var16 = var3.z + var8 * var10;
      var14 = Math.max(var14, var0.getY());
      ++var1.holdTicks;
      double var18 = var1.holdTicks >= 4 ? 1.0D : (double)var1.holdTicks / 4.0D;
      double var20 = var2.getX() + (var12 - var2.getX()) * var18;
      double var22 = var2.getY() + (var14 - var2.getY()) * var18;
      double var24 = var2.getZ() + (var16 - var2.getZ()) * var18;
      if (var2 instanceof Mob var26) {
         var26.getNavigation().stop();
      }

      var2.setDeltaMovement(Vec3.ZERO);
      var2.fallDistance = 0.0F;
      if (var2 instanceof Player) {
         var2.teleportTo(var20, var22, var24);
      } else {
         var2.setPos(var20, var22, var24);
      }

   }

   private static void hit(KingGumborahEntity var0, LivingEntity var1, float var2) {
      try {
         if (var1 instanceof Player && false) {
            return;
         }

         double var3 = var0.getAttributeValue(KingGumborahEntity.attr("generic.attack_damage")) * (double)var2;
         var1.hurt(var0.damageSources().mobAttack(var0), (float)var3);
      } catch (RuntimeException var5) {
      }

   }

   private static boolean quietLately(KingGumborahEntity var0) {
      if (lastHurtBroken) {
         return true;
      } else {
         try {
            if (lastHurt == null) {
               lastHurt = KingGumborahEntity.class.getDeclaredField("lastHurtTick");
               lastHurt.setAccessible(true);
            }

            return var0.tickCount - lastHurt.getInt(var0) > 10;
         } catch (RuntimeException | ReflectiveOperationException var2) {
            lastHurtBroken = true;
            return true;
         }
      }
   }

   static final class St {
      LivingEntity victim;
      boolean acting;
      int approachUntil;
      int lastT = -1;
      boolean grabbed;
      boolean released;
      boolean laughed;
      float yaw;
      int holdTicks;
   }
}
