package com.groid.cinematics.added.kotm.gumborah;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.eventbus.api.EventPriority;

public final class GumKnock {
   public static final String TAG = "GumKnock";
   static final int TOSS = 0;
   static final int EAGLE = 1;
   static final int FALL = 14;
   static final int LIE = 40;
   static final int DIP = 3;
   static final int RISE = 9;
   private static final Map<LivingEntity, GumKnock.K> ACTIVE = new WeakHashMap();
   private static boolean hooked;
   private static final Map<Class<?>, Boolean> KIND = new HashMap();

   private GumKnock() {
   }

   static int duration(int var0) {
      return (var0 == 1 ? 14 : 0) + 40 + 3 + 9;
   }

   public static boolean zilla(Object var0) {
      if (var0 instanceof LivingEntity && !(var0 instanceof Player)) {
         Class var1 = var0.getClass();
         Boolean var2 = (Boolean)KIND.get(var1);
         if (var2 != null) {
            return var2;
         } else {
            boolean var3 = false;
            String var4 = var1.getName().toLowerCase(Locale.ROOT);
            if (!var4.contains("ghost") && !var4.contains("grim") && !var4.contains("kiryu") && !var4.contains("mecha") && !var4.contains("part")) {
               for(Class var5 = var1; var5 != null && var5 != Object.class && !var3; var5 = var5.getSuperclass()) {
                  String var6 = var5.getSimpleName().toLowerCase(Locale.ROOT);
                  var3 = var6.contains("dagon") || var6.contains("zilla") || var6.contains("jira");
               }
            }

            synchronized(KIND) {
               KIND.put(var1, var3);
               return var3;
            }
         }
      } else {
         return false;
      }
   }

   public static void tossed(LivingEntity var0) {
      start(var0, 0);
   }

   public static void dropped(LivingEntity var0) {
      start(var0, 1);
   }

   static void start(LivingEntity var0, int var1) {
      try {
         if (var0 == null || var0.level().isClientSide || !zilla(var0)) {
            return;
         }

         hook();
         GumKnock.K var2 = (GumKnock.K)ACTIVE.get(var0);
         if (var2 != null && var2.frozen) {
            unfreeze(var0, var2);
         }

         ACTIVE.put(var0, new GumKnock.K(var1, var0.level().getGameTime()));
         var0.getPersistentData().putLong("GumKnock", var0.level().getGameTime());
      } catch (LinkageError | RuntimeException var3) {
      }

   }

   private static void hook() {
      if (!hooked) {
         hooked = true;
         MinecraftForge.EVENT_BUS.addListener(EventPriority.NORMAL, false, TickEvent.LevelTickEvent.class, GumKnock::onTick);
      }
   }

   static void onTick(TickEvent.LevelTickEvent var0) {
      if (var0.phase == Phase.END && !var0.level.isClientSide && !ACTIVE.isEmpty()) {
         try {
            Iterator var1 = ACTIVE.entrySet().iterator();

            while(var1.hasNext()) {
               Map.Entry var2 = (Map.Entry)var1.next();
               LivingEntity var3 = (LivingEntity)var2.getKey();
               GumKnock.K var4 = (GumKnock.K)var2.getValue();
               if (var3 == null) {
                  var1.remove();
               } else if (var3.level() == var0.level) {
                  long var5 = var0.level.getGameTime();
                  if (var3.isAlive() && !var3.isRemoved()) {
                     if (var4.landedAt < 0L) {
                        if (var5 - var4.thrownAt > 200L) {
                           finish(var3, var4);
                           var1.remove();
                           continue;
                        }

                        if (var5 - var4.thrownAt <= 3L || !var3.onGround() || var3.getVehicle() != null) {
                           continue;
                        }

                        var4.landedAt = var5;
                        if (var3 instanceof Mob) {
                           Mob var7 = (Mob)var3;
                           var4.hadNoAi = var7.isNoAi();
                           var7.setNoAi(true);
                           var4.frozen = true;
                        }
                     }

                     long var11 = var5 - var4.landedAt;
                     if (var11 >= (long)duration(var4.kind)) {
                        finish(var3, var4);
                        var1.remove();
                     } else {
                        if (var3.getPose() != Pose.LONG_JUMPING) {
                           var3.setPose(Pose.LONG_JUMPING);
                        }

                        if (var3 instanceof Mob) {
                           ((Mob)var3).getNavigation().stop();
                        }

                        Vec3 var9 = var3.getDeltaMovement();
                        var3.setDeltaMovement(new Vec3(var9.x * 0.3D, Math.min(var9.y, 0.0D), var9.z * 0.3D));
                     }
                  } else {
                     finish(var3, var4);
                     var1.remove();
                  }
               }
            }
         } catch (LinkageError | RuntimeException var10) {
         }

      }
   }

   private static void unfreeze(LivingEntity var0, GumKnock.K var1) {
      if (var1.frozen && var0 instanceof Mob) {
         ((Mob)var0).setNoAi(var1.hadNoAi);
      }

      var1.frozen = false;
   }

   private static void finish(LivingEntity var0, GumKnock.K var1) {
      try {
         unfreeze(var0, var1);
         if (var0.getPose() == Pose.LONG_JUMPING) {
            var0.setPose(Pose.STANDING);
         }

         var0.getPersistentData().remove("GumKnock");
      } catch (LinkageError | RuntimeException var3) {
      }

   }

   static final class K {
      final int kind;
      long thrownAt;
      long landedAt = -1L;
      boolean hadNoAi;
      boolean frozen;

      K(int var1, long var2) {
         this.kind = var1;
         this.thrownAt = var2;
      }
   }
}
