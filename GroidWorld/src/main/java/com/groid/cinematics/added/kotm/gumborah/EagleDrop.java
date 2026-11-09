package com.groid.cinematics.added.kotm.gumborah;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.EntityMountEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;
import org.joml.Matrix4f;
import org.joml.Vector3f;

@EventBusSubscriber(
   modid = "groidcinematics",
   bus = Bus.FORGE
)
public final class EagleDrop {
   public static final int A_REACH = 100;
   public static final int A_HOLD = 101;
   public static final int A_RELEASE = 102;
   public static final String TAG = "GumEagleDrop";
   static final int TAKEOFF = 0;
   static final int APPROACH = 1;
   static final int LIFT = 2;
   static final int HOVER = 3;
   static final int AFTER = 4;
   static final Map<KingGumborahEntity, EagleDrop.St> ST = Collections.synchronizedMap(new WeakHashMap());
   static final Set<Entity> RELEASING = Collections.newSetFromMap(Collections.synchronizedMap(new WeakHashMap()));

   private EagleDrop() {
   }

   public static boolean eagle(int var0) {
      return var0 >= 100 && var0 <= 102;
   }

   public static String command(KingGumborahEntity var0, LivingEntity var1) {
      var1 = EagleVictim.pick(var0, var1);
      if (!var0.isAlive()) {
         return "is dead";
      } else {
         LivingEntity var2 = var0.getTarget();
         LivingEntity var3 = var2 != null && var2.isAlive() && !KingGumborahEntity.untouchable(var2) ? var2 : (var1 != null && !KingGumborahEntity.untouchable(var1) ? var1 : null);
         var0.awake = true;
         if (var3 == null) {
            return "has no one to grab";
         } else if (var3 != var0 && !(var3 instanceof KingGumborahEntity)) {
            if (ST.containsKey(var0)) {
               return "is already performing the Eagle Drop";
            } else if (var0.deepSleep) {
               return "is asleep";
            } else if (var0.knockout > 0) {
               return "is knocked out";
            } else if (var0.isVehicle()) {
               return "can't do the Eagle Drop while being ridden";
            } else {
               EagleDrop.St var4 = new EagleDrop.St();
               var4.victim = var3;
               var4.phase = 0;
               var4.start = var0.tickCount;
               var4.yaw = var0.getYRot();
               var0.scheduledTicks.clear();
               var0.scheduledJobs.clear();
               var0.startAction(0);
               var0.landing = false;
               ST.put(var0, var4);
               if (!var0.isFlying()) {
                  var0.takeOff();
               }

               return null;
            }
         } else {
            return "can't grab another King Gumborah";
         }
      }
   }

   public static String[] moves(String[] var0) {
      String[] var1 = (String[])Arrays.copyOf(var0, var0.length + 1);
      var1[var0.length] = "eagledrop";
      return var1;
   }

   public static String[] desc() {
      return new String[]{"lets out his alpha roar", "is knocked out", "kicks", "lets out his laughing roar", "roars while firing beams", "roars with his middle head while the side heads fire", "roars with his side heads while the middle head fires", "roars while one head bites", "roars while his left head bites", "roars while his right head bites", "roars while his middle head bites", "bites", "bites with his left head", "bites with his right head", "bites with his middle head", "fires the blue gravity beam (grab and throw)", "fires the red gravity beam", "fires the purple gravity beam (grab, throw and burn)", "fires all three gravity beams", "takes to the sky", "lands", "dances", "sits down / gets up", "goes to sleep", "wakes up", "stops", "performs the Eagle Drop"};
   }

   public static boolean busy(KingGumborahEntity var0) {
      return ST.containsKey(var0);
   }

   public static boolean flight(KingGumborahEntity var0) {
      EagleDrop.St var1 = (EagleDrop.St)ST.get(var0);
      if (var1 != null && var1.phase != 0) {
         var0.setYaw(var1.yaw);
         return true;
      } else {
         return false;
      }
   }

   static Vec3 fwd(float var0) {
      double var1 = Math.toRadians((double)var0);
      return new Vec3(-Math.sin(var1), 0.0D, Math.cos(var1));
   }

   public static Vec3 grip(KingGumborahEntity var0) {
      BakedModel var1 = KingGumborahEntity.model();
      Matrix4f[] var2 = var0.serverPose();
      int var3 = var1.bone("left_knee");
      int var4 = var1.bone("right_knee");
      if (var3 >= 0 && var4 >= 0 && var2 != null) {
         Vector3f var5 = var2[var3].transformPosition(new Vector3f(-27.0F, 1.0F, -20.0F));
         Vector3f var6 = var2[var4].transformPosition(new Vector3f(27.0F, 1.0F, -20.0F));
         return var0.modelToWorld(var5.add(var6).mul(0.5F), var0.getYRot());
      } else {
         return var0.position();
      }
   }

   public static boolean position(KingGumborahEntity var0, Entity var1, Entity.MoveFunction var2) {
      if (!var0.hasPassenger(var1)) {
         return false;
      } else {
         if (var1 instanceof Player && !eagle(var0.action())) {
            EagleDrop.St var3 = var0.level().isClientSide ? null : (EagleDrop.St)ST.get(var0);
            if (var3 == null || var3.victim != var1) {
               return false;
            }
         }

         try {
            Vec3 var10 = grip(var0);
            float var4 = var0.getYRot();
            Vec3 var5 = fwd(var4);
            double var6 = (double)var1.getBbWidth() * 0.25D;
            var2.accept(var1, var10.x + var5.x * var6, var10.y - (double)var1.getBbHeight() * 0.82D, var10.z + var5.z * var6);
            var4 = EagleFace.yaw(var4, var0);
            var1.setYRot(var4);
            if (var1 instanceof LivingEntity) {
               LivingEntity var8 = (LivingEntity)var1;
               var8.yBodyRot = var4;
               var8.yHeadRot = var4;
            }

            EagleFace.olds(var1, var4);
            var1.fallDistance = 0.0F;
            return true;
         } catch (RuntimeException var9) {
            return false;
         }
      }
   }

   public static BakedModel.Layer[] layers(BakedModel.Layer[] var0, KingGumborahEntity var1, BakedModel var2, float var3) {
      int var4 = var1.action();
      if (eagle(var4) && !var1.isDeadOrDying()) {
         float var5 = Math.max(0.0F, var1.actionTime(var3));
         BakedModel.Anim var6 = var2.anim("eagle_reach");
         BakedModel.Anim var7 = var2.anim("eagle_hold");
         BakedModel.Anim var8 = var2.anim("eagle_release");
         ArrayList var9 = new ArrayList(Arrays.asList(var0));
         if (var4 == 100 && var6 != null) {
            var9.add(new BakedModel.Layer(var6, Math.min(var5, (float)var6.ticks), Math.min(1.0F, var5 / 5.0F), false));
         } else if (var4 == 101) {
            if (var6 != null) {
               var9.add(new BakedModel.Layer(var6, (float)var6.ticks, 1.0F, false));
            }

            if (var7 != null) {
               var9.add(new BakedModel.Layer(var7, BakedModel.animTime(var7, var5), Math.min(1.0F, var5 / 6.0F), false));
            }
         } else if (var4 == 102) {
            if (var7 != null) {
               var9.add(new BakedModel.Layer(var7, 0.0F, 1.0F, false));
            }

            if (var8 != null) {
               var9.add(new BakedModel.Layer(var8, Math.min(var5, (float)var8.ticks), Math.min(1.0F, var5 / 2.0F), false));
            }
         }

         return (BakedModel.Layer[])var9.toArray(new BakedModel.Layer[0]);
      } else {
         return var0;
      }
   }

   public static void tick(KingGumborahEntity var0) {
      EagleDrop.St var1 = (EagleDrop.St)ST.get(var0);
      if (var1 != null) {
         try {
            run(var0, var1);
         } catch (RuntimeException var4) {
            end(var0, var1);
         }

      } else {
         if (var0.tickCount % 20 == 0 && var0.isVehicle()) {
            for(Object var3 : new ArrayList(var0.getPassengers())) {
               if (!(var3 instanceof Player) || !false) {
                  drop((Entity)var3);
               }
            }
         }

      }
   }

   public static Vec3 dismount(KingGumborahEntity var0, LivingEntity var1) {
      return RELEASING.contains(var1) ? var1.position() : null;
   }

   static void drop(Entity var0) {
      RELEASING.add(var0);

      try {
         var0.stopRiding();
      } finally {
         RELEASING.remove(var0);
      }

   }

   static void end(KingGumborahEntity var0, EagleDrop.St var1) {
      ST.remove(var0);
      var0.noPhysics = false;
      if (var1.victim != null && var1.victim.getVehicle() == var0) {
         drop(var1.victim);
      }

      if (eagle(var0.action())) {
         var0.startAction(0);
      }

   }

   static boolean gone(KingGumborahEntity var0, LivingEntity var1) {
      return var1 == null || !var1.isAlive() || var1.level() != var0.level();
   }

   static void steer(KingGumborahEntity var0, Vec3 var1, double var2) {
      Vec3 var4 = var0.getDeltaMovement();
      var0.setDeltaMovement(var4.add(var1.subtract(var4).scale(var2)));
   }

   static void run(KingGumborahEntity var0, EagleDrop.St var1) {
      EagleTakeoff.guard(var0, var1);
      LivingEntity var2 = var1.victim;
      ++var1.t;
      if (var0.isAlive() && var0.knockout <= 0 && var0.tickCount - var1.start <= 1500) {
         switch (var1.phase) {
            case 0:
               EagleTakeoff.phase0(var0, var1);
               return;
            case 1:
               if (gone(var0, var2)) {
                  end(var0, var1);
                  return;
               } else {
                  var0.noPhysics = true;
                  var0.setNoGravity(true);
                  var0.landing = false;
                  var0.flightUntil = var0.tickCount + 400;
                  Vec3 var24 = var0.position();
                  double var4 = var2.getX() - var24.x;
                  double var6 = var2.getZ() - var24.z;
                  if (var4 * var4 + var6 * var6 > 0.25D) {
                     var1.yaw = (float)(Math.atan2(var6, var4) * 180.0D / Math.PI) - 90.0F;
                  }

                  var0.setYaw(var1.yaw);
                  Vec3 var8 = grip(var0).subtract(var24);
                  Vec3 var9 = fwd(var1.yaw);
                  double var10 = (double)var2.getBbWidth() * 0.25D;
                  Vec3 var12 = (new Vec3(var2.getX() - var9.x * var10, var2.getY() + (double)var2.getBbHeight() * 0.82D, var2.getZ() - var9.z * var10)).subtract(var8);
                  Vec3 var13 = var12.subtract(var24);
                  double var14 = var13.length();
                  if (var14 < 34.0D && var0.action() != 100) {
                     var0.startAction(100);
                     var0.play("alpha_roar", 8.0F);
                  }

                  if (var0.tickCount % 14 == 0) {
                     var0.play("wing_flap", 8.0F);
                  }

                  double var16 = Math.max(2.4D, (double)var2.getBbWidth() * 0.4D);
                  if (!EagleFix.force(var0, var1, var12) && !(var14 < var16) && (var1.t <= 24 || !(var14 < var16 + 5.0D))) {
                     Vec3 var18 = var14 > 8.0D ? var12.add(0.0D, Math.min(16.0D, var14 * 0.35D), 0.0D) : var12;
                     Vec3 var19 = var18.subtract(var24);
                     double var20 = var19.length();
                     double var22 = Math.min(1.9D, 0.35D + var14 * 0.07D);
                     steer(var0, var20 < 1.0E-4D ? Vec3.ZERO : var19.scale(var22 / var20), 0.3D);
                     if (var1.t > 500) {
                        end(var0, var1);
                     }

                     return;
                  } else {
                     grab(var0, var1, var2);
                     return;
                  }
               }
            case 2:
               if (!gone(var0, var2) && var2.getVehicle() == var0) {
                  double var3 = Math.min(0.85D, 0.15D + (double)var1.t * 0.035D);
                  Vec3 var5 = fwd(var1.yaw);
                  steer(var0, new Vec3(var5.x * 0.2D, var3, var5.z * 0.2D), 0.25D);
                  if (var0.tickCount % 12 == 0) {
                     var0.play("wing_flap", 10.0F);
                  }

                  if (var0.getY() >= var1.topY || var1.t > 280) {
                     var1.phase = 3;
                     var1.t = 0;
                  }

                  return;
               }

               release(var0, var1, var2, false);
               return;
            case 3:
               if (!gone(var0, var2) && var2.getVehicle() == var0) {
                  steer(var0, new Vec3(0.0D, 0.02D, 0.0D), 0.2D);
                  if (var1.t == 4) {
                     var0.play("laugh_roar", 12.0F);
                  }

                  if (var1.t >= 18) {
                     release(var0, var1, var2, true);
                  }

                  return;
               }

               release(var0, var1, var2, false);
               return;
            case 4:
               var0.noPhysics = false;
               if (var1.t >= 16) {
                  ST.remove(var0);
                  if (var0.action() == 102) {
                     var0.startAction(0);
                  }
               }

               return;
            default:
         }
      } else {
         end(var0, var1);
      }
   }

   static void grab(KingGumborahEntity var0, EagleDrop.St var1, LivingEntity var2) {
      EagleFace.roll(var0);
      if (var2.isPassenger()) {
         var2.stopRiding();
      }

      if (var2.isVehicle()) {
         var2.ejectPassengers();
      }

      if (!var2.startRiding(var0, true)) {
         end(var0, var1);
      } else {
         var0.setDeltaMovement(Vec3.ZERO);
         var2.setYRot(var1.yaw);
         float var3 = (float)Math.min(40.0D, 5.0D + (double)var2.getMaxHealth() * 0.015D);
         var2.invulnerableTime = 0;
         var2.hurt(var0.damageSources().mobAttack(var0), var3);
         var0.play("bite", 8.0F);
         if (var2.isAlive() && !var2.isDeadOrDying()) {
            ServerLevel var4 = (ServerLevel)var0.level();
            int var5 = var4.getHeight(Types.MOTION_BLOCKING, (int)Math.floor(var0.getX()), (int)Math.floor(var0.getZ()));
            var1.topY = Math.min(Math.max(var0.getY(), (double)var5) + 105.0D, (double)var4.getMaxBuildHeight() - 22.0D);
            var0.startAction(101);
            var1.phase = 2;
            var1.t = 0;
         } else {
            drop(var2);
            var0.startAction(102);
            var1.phase = 4;
            var1.t = 0;
         }
      }
   }

   static void release(KingGumborahEntity var0, EagleDrop.St var1, LivingEntity var2, boolean var3) {
      if (var2 != null && var2.getVehicle() == var0) {
         drop(var2);
      }

      if (var3 && var2 != null && var2.isAlive()) {
         Vec3 var4 = fwd(var1.yaw);
         var2.setDeltaMovement(new Vec3(var4.x * 0.9D, -0.25D, var4.z * 0.9D));
         var2.hurtMarked = true;
         var2.fallDistance = 0.0F;
         if (EagleFace.flies(var2.getClass().getName(), "com.spacedagonzilla.")) {
            flyAway(var2);
         } else {
            GumKnock.dropped(var2);
            var2.getPersistentData().putInt("GumEagleDrop", var0.getId());
            var2.getPersistentData().putLong("GumEagleDropT", var0.level().getGameTime());
            var2.getPersistentData().putFloat("GumEagleDropYaw", var1.yaw);
         }
      }

      var0.noPhysics = false;
      var0.landing = false;
      var0.flightUntil = var0.tickCount + 160;
      var0.startAction(102);
      var1.phase = 4;
      var1.t = 0;
   }

   static void flyAway(LivingEntity var0) {
      try {
         Class var1 = Class.forName("com.spacedagonzilla.crawl.FlyRoam", true, var0.getClass().getClassLoader());
         var1.getMethod("start", LivingEntity.class, Integer.TYPE).invoke((Object)null, var0, 240);
      } catch (Throwable var2) {
      }

   }

   @SubscribeEvent
   public static void onMount(EntityMountEvent var0) {
      if (var0.isDismounting()) {
         Entity var1 = var0.getEntityBeingMounted();
         Entity var2 = var0.getEntityMounting();
         if (var1 instanceof KingGumborahEntity && var2 != null && !var2.level().isClientSide) {
            EagleDrop.St var3 = (EagleDrop.St)ST.get(var1);
            if (var3 != null && var3.victim == var2 && !RELEASING.contains(var2) && var1.isAlive() && var2.isAlive()) {
               var0.setCanceled(true);
            }

         }
      }
   }

   static final class St {
      LivingEntity victim;
      int phase;
      int t;
      int start;
      double topY;
      float yaw;
   }
}
