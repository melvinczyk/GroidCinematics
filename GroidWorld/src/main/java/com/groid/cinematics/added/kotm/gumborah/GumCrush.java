package com.groid.cinematics.added.kotm.gumborah;

import net.minecraft.world.phys.AABB;
import java.util.Iterator;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.registries.ForgeRegistries;

public final class GumCrush {
   public static final int ACTION = 20;
   static final int ROAR_END = 22;
   static final int CLIMB_END = 42;
   static final int DIVE_START = 46;
   static final int IMPACT = 54;
   static final int END = 80;
   private static final Map<KingGumborahEntity, GumCrush.St> STATES = new WeakHashMap();

   private GumCrush() {
   }

   static boolean active(KingGumborahEntity var0) {
      return STATES.containsKey(var0);
   }

   public static String command(KingGumborahEntity var0, LivingEntity var1) {
      try {
         if (!var0.isAlive()) {
            return "is dead";
         } else if (var0.knockout > 0) {
            return "is knocked out";
         } else if (var0.isFlying()) {
            return "has to land first";
         } else if (EagleDrop.busy(var0)) {
            return "is busy with an Eagle Drop";
         } else if (GumToss.busy(var0)) {
            return "is busy";
         } else if (var0.isVehicle()) {
            return "can't do that while being ridden";
         } else {
            LivingEntity var2 = null;
            LivingEntity var3 = var0.getTarget();
            if (var3 != null && var3.isAlive() && EagleVictim.ok(var0, var3, var1)) {
               var2 = var3;
            }

            if (var2 == null) {
               LivingEntity var4 = EagleVictim.pick(var0, var1);
               if (var4 != null && var4 != var1 && EagleVictim.ok(var0, var4, var1)) {
                  var2 = var4;
               }
            }

            if (var2 == null) {
               return "has nobody to crush";
            } else {
               double var10 = var2.getX() - var0.getX();
               double var6 = var2.getZ() - var0.getZ();
               if (var10 * var10 + var6 * var6 > 5184.0D) {
                  return "is too far away to crush that";
               } else {
                  GumCrush.St var8 = new GumCrush.St();
                  var8.victim = var2;
                  var8.sx = var0.getX();
                  var8.sy = var0.getY();
                  var8.sz = var0.getZ();
                  var8.yaw = GumToss.yawTo(var0, var2);
                  STATES.put(var0, var8);
                  var0.getNavigation().stop();
                  var0.setYaw(var8.yaw);
                  var0.speedLockUntil = var0.tickCount + 80 + 2;
                  var0.startAction(20);
                  return null;
               }
            }
         }
      } catch (LinkageError | RuntimeException var9) {
         return "couldn't crush (" + var9 + ")";
      }
   }

   static float ease(float var0) {
      var0 = Math.max(0.0F, Math.min(1.0F, var0));
      return var0 * var0 * (3.0F - 2.0F * var0);
   }

   public static void tick(KingGumborahEntity var0) {
      GumCrush.St var1 = (GumCrush.St)STATES.get(var0);
      if (var1 != null) {
         try {
            if (!var0.isAlive() || var0.knockout > 0 || var0.action() != 20) {
               stop(var0, var1);
               return;
            }

            int var2 = (int)var0.actionTime(0.0F);
            if (var2 < var1.lastT) {
               stop(var0, var1);
               return;
            }

            var1.lastT = var2;
            LivingEntity var3 = var1.victim;
            boolean var4 = var3 != null && var3.isAlive() && var3.level() == var0.level();
            var0.getNavigation().stop();
            var0.fallDistance = 0.0F;
            if (var4 && var2 < 54) {
               var1.yaw = GumToss.approach(var1.yaw, GumToss.yawTo(var0, var3), var2 < 46 ? 8.0F : 20.0F);
            }

            var0.setYaw(var1.yaw);
            if (var2 == 3) {
               var0.play("kick_roar", 6.0F);
            }

            if (var2 < 22) {
               var0.setDeltaMovement(new Vec3(0.0D, var0.getDeltaMovement().y, 0.0D));
               return;
            }

            if (var2 < 42) {
               if (var2 == 22) {
                  var0.setNoGravity(true);
                  var1.sx = var0.getX();
                  var1.sy = var0.getY();
                  var1.sz = var0.getZ();
               }

               if (var2 == 24 || var2 == 30 || var2 == 36) {
                  var0.play("wing_flap", 5.0F);
               }

               double var11 = var1.sy + 26.0D;
               if (var4) {
                  var11 = Math.max(var11, var3.getY() + (double)var3.getBbHeight() + 16.0D);
               }

               float var7 = (float)(var2 - 22) / 20.0F;
               double var8 = (double)(1.0F - (1.0F - var7) * (1.0F - var7));
               place(var0, var1.sx, var1.sy + (var11 - var1.sy) * var8, var1.sz);
               if (var2 == 22) {
                  dust(var0, 26, 3.5D);
               }

               var1.ax = var1.sx;
               var1.ay = var11;
               var1.az = var1.sz;
               return;
            }

            if (var2 < 46) {
               place(var0, var1.ax, var1.ay, var1.az);
               aim(var1, var0, var3, var4);
               return;
            }

            if (var2 < 54) {
               aim(var1, var0, var3, var4);
               float var5 = (float)(var2 - 46 + 1) / 8.0F;
               double var6 = (double)(var5 * var5);
               place(var0, var1.ax + (var1.tx - var1.ax) * var6, var1.ay + (var1.ty - var1.ay) * var6, var1.az + (var1.tz - var1.az) * var6);
               if (var2 == 46) {
                  var0.play("beam_throw", 6.0F);
               }

               return;
            }

            if (!var1.hit) {
               var1.hit = true;
               place(var0, var1.tx, var1.ty, var1.tz);
               var0.setNoGravity(false);
               impact(var0, var1, var3, var4);
            }

            if (var2 >= 80) {
               stop(var0, var1);
            }
         } catch (LinkageError | RuntimeException var10) {
            stop(var0, var1);
         }

      }
   }

   static void aim(GumCrush.St var0, KingGumborahEntity var1, LivingEntity var2, boolean var3) {
      if (var3) {
         var0.tx = var2.getX();
         var0.ty = var2.getY();
         var0.tz = var2.getZ();
      } else if (var0.tx == 0.0D && var0.ty == 0.0D && var0.tz == 0.0D) {
         var0.tx = var0.ax;
         var0.ty = var0.sy;
         var0.tz = var0.az;
      }

   }

   static void place(KingGumborahEntity var0, double var1, double var3, double var5) {
      Vec3 var7 = var0.position();
      var0.setDeltaMovement(new Vec3(var1 - var7.x, var3 - var7.y, var5 - var7.z));
      var0.setPos(var1, var3, var5);
      var0.hasImpulse = true;
   }

   static void stop(KingGumborahEntity var0, GumCrush.St var1) {
      STATES.remove(var0);

      try {
         var0.setNoGravity(false);
         var0.fallDistance = 0.0F;
      } catch (LinkageError | RuntimeException var3) {
      }

   }

   static void impact(KingGumborahEntity var0, St var1, LivingEntity var2, boolean var3) {
      if (var0.level() instanceof ServerLevel) {
         ServerLevel var4 = (ServerLevel)var0.level();
         double var5 = var1.tx;
         double var7 = var1.ty;
         double var9 = var1.tz;
         var0.play("land", 8.0F);
         sound(var4, var5, var7, var9, "entity.generic.explode", 6.0F, 0.55F);
         sound(var4, var5, var7, var9, "entity.dragon_fireball.explode", 4.0F, 0.6F);
         float var11 = 1.0F;

         try {
            var11 = (float)var0.getAttributeValue(KingGumborahEntity.attr("generic.attack_damage"));
         } catch (RuntimeException var26) {
         }

         if (var3 && !owner(var0, var2)) {
            var2.hurt(var0.damageSources().mobAttack(var0), var11 * 3.0F);
            var2.setDeltaMovement(var2.getDeltaMovement().add(0.0, -0.6, 0.0));
            var2.hurtMarked = true;
         }

         double var12 = 10.0 + (double)var0.getBbWidth() * 0.5;
         Iterator var14 = var4.getEntitiesOfClass(LivingEntity.class, new AABB(var5 - var12, var7 - 3.0, var9 - var12, var5 + var12, var7 + 8.0, var9 + var12)).iterator();

         while(true) {
            LivingEntity var16;
            do {
               do {
                  do {
                     do {
                        do {
                           do {
                              if (!var14.hasNext()) {
                                 dust(var0, 60, 7.0);
                                 particles(var4, "explosion_emitter", var5, var7 + 1.0, var9, 1, 0.0, 0.0);
                                 particles(var4, "explosion", var5, var7 + 1.0, var9, 12, 4.0, 0.0);
                                 particles(var4, "large_smoke", var5, var7 + 1.0, var9, 60, 5.0, 0.08);
                                 crater(var4, var0, var5, var7, var9);
                                 return;
                              }

                              Object var15 = var14.next();
                              var16 = (LivingEntity)var15;
                           } while(var16 == var0);
                        } while(var16 == var2);
                     } while(!var16.isAlive());
                  } while(owner(var0, var16));
               } while(var16 instanceof KingGumborahEntity);
            } while(var16 instanceof Player && ((Player)var16).isCreative());

            double var17 = var16.getX() - var5;
            double var19 = var16.getZ() - var9;
            double var21 = Math.sqrt(var17 * var17 + var19 * var19);
            if (!(var21 > var12)) {
               float var23 = (float)(1.0 - var21 / var12);
               var16.hurt(var0.damageSources().mobAttack(var0), var11 * (0.5F + 0.9F * var23));
               double var24 = Math.max(0.5, var21);
               var16.setDeltaMovement(var16.getDeltaMovement().add(var17 / var24 * 1.4 * (double)var23, 0.5 + 0.5 * (double)var23, var19 / var24 * 1.4 * (double)var23));
               var16.hurtMarked = true;
            }
         }
      }
   }

   static boolean owner(KingGumborahEntity var0, LivingEntity var1) {
      try {
         return false;
      } catch (LinkageError | RuntimeException var3) {
         return false;
      }
   }

   static void crater(ServerLevel var0, KingGumborahEntity var1, double var2, double var4, double var6) {
      boolean var8;
      try {
         var8 = ForgeEventFactory.getMobGriefingEvent(var0, var1);
      } catch (LinkageError | RuntimeException var22) {
         var8 = false;
      }

      if (var8) {
         double var9 = 4.5D + (double)var1.getBbWidth() * 0.15D;
         int var11 = (int)Math.ceil(var9);
         BlockPos var12 = BlockPos.containing(var2, var4 - 0.5D, var6);
         int var13 = 0;

         for(int var14 = -var11; var14 <= var11; ++var14) {
            for(int var15 = -var11; var15 <= var11; ++var15) {
               for(int var16 = -2; var16 <= 3; ++var16) {
                  double var17 = (double)(var14 * var14 + var15 * var15) / (var9 * var9) + (var16 < 0 ? (double)(var16 * var16) / 6.25D : (double)(var16 * var16) / 16.0D);
                  if (!(var17 > 1.0D) && (!(var17 > 0.7D) || !(var1.getRandom().nextFloat() < 0.45F))) {
                     BlockPos var19 = var12.offset(var14, var16, var15);
                     BlockState var20 = var0.getBlockState(var19);
                     if (!var20.isAir()) {
                        float var21 = var20.getDestroySpeed((BlockGetter)var0, var19);
                        if (!(var21 < 0.0F) && !(var21 >= 30.0F)) {
                           var0.destroyBlock(var19, var1.getRandom().nextFloat() < 0.12F);
                           ++var13;
                           if (var13 > 260) {
                              return;
                           }
                        }
                     }
                  }
               }
            }
         }

      }
   }

   static void dust(KingGumborahEntity var0, int var1, double var2) {
      if (var0.level() instanceof ServerLevel) {
         ServerLevel var4 = (ServerLevel)var0.level();
         ParticleOptions var5 = particle("cloud");
         ParticleOptions var6 = particle("campfire_cosy_smoke");
         double var7 = var0.getX();
         double var9 = var0.getY() + 0.3D;
         double var11 = var0.getZ();

         for(int var13 = 0; var13 < var1; ++var13) {
            double var14 = (double)var13 * ((Math.PI * 2D) / (double)var1);
            double var16 = var7 + Math.cos(var14) * var2;
            double var18 = var11 + Math.sin(var14) * var2;
            if (var5 != null) {
               var4.sendParticles(var5, var16, var9, var18, 1, 0.3D, 0.1D, 0.3D, 0.0D);
            }

            if (var6 != null && var13 % 3 == 0) {
               var4.sendParticles(var6, var16, var9, var18, 1, 0.4D, 0.1D, 0.4D, 0.02D);
            }
         }

      }
   }

   static void particles(ServerLevel var0, String var1, double var2, double var4, double var6, int var8, double var9, double var11) {
      ParticleOptions var13 = particle(var1);
      if (var13 != null) {
         var0.sendParticles(var13, var2, var4, var6, var8, var9, var9 * 0.4D, var9, var11);
      }

   }

   static ParticleOptions particle(String var0) {
      try {
         Object var1 = ForgeRegistries.PARTICLE_TYPES.getValue(new ResourceLocation("minecraft", var0));
         return var1 instanceof ParticleOptions ? (ParticleOptions)var1 : null;
      } catch (LinkageError | RuntimeException var2) {
         return null;
      }
   }

   static void sound(ServerLevel var0, double var1, double var3, double var5, String var7, float var8, float var9) {
      try {
         SoundEvent var10 = (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation(var7));
         if (var10 != null) {
            var0.playSound((Player)null, var1, var3, var5, var10, SoundSource.HOSTILE, var8, var9);
         }
      } catch (LinkageError | RuntimeException var11) {
      }

   }

   static final class St {
      LivingEntity victim;
      double sx;
      double sy;
      double sz;
      double ax;
      double ay;
      double az;
      double tx;
      double ty;
      double tz;
      float yaw;
      int lastT = -1;
      boolean hit;
   }
}
