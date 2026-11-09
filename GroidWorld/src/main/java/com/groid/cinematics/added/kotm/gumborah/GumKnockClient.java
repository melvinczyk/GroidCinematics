package com.groid.cinematics.added.kotm.gumborah;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.EventPriority;
import org.joml.Quaternionf;

public final class GumKnockClient {
   private static final Map<LivingEntity, GumKnockClient.T> TOSS = new WeakHashMap();
   private static final Map<LivingEntity, GumKnockClient.S> ST = new WeakHashMap();
   private static final Set<LivingEntity> PUSHED = Collections.newSetFromMap(new IdentityHashMap());
   private static boolean hooked;
   private static boolean broken;

   private GumKnockClient() {
   }

   static void hook() {
      if (!hooked) {
         hooked = true;
         MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, false, RenderLivingEvent.Pre.class, GumKnockClient::pre);
         MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, true, RenderLivingEvent.Post.class, GumKnockClient::post);
      }
   }

   public static void tossed(LivingEntity var0, KingGumborahEntity var1) {
      try {
         if (!GumKnock.zilla(var0)) {
            return;
         }

         GumKnockClient.T var2 = new GumKnockClient.T();
         var2.start = var0.tickCount;
         var2.yaw = var1.getYRot();
         TOSS.put(var0, var2);
         ST.remove(var0);
      } catch (LinkageError | RuntimeException var3) {
      }

   }

   static int side(LivingEntity var0) {
      return (var0.getId() & 1) == 0 ? 1 : -1;
   }

   static float sm(float var0) {
      var0 = Math.max(0.0F, Math.min(1.0F, var0));
      return var0 * var0 * (3.0F - 2.0F * var0);
   }

   static float easeIn(float var0) {
      var0 = Math.max(0.0F, Math.min(1.0F, var0));
      return var0 * var0 * var0;
   }

   static float easeOut(float var0) {
      var0 = Math.max(0.0F, Math.min(1.0F, var0));
      float var1 = 1.0F - var0;
      return 1.0F - var1 * var1 * var1;
   }

   public static boolean owns(LivingEntity var0) {
      return GumKnock.zilla(var0);
   }

   public static boolean skip(RenderLivingEvent.Pre var0) {
      try {
         return !broken && owns(var0.getEntity());
      } catch (LinkageError | RuntimeException var2) {
         return false;
      }
   }

   static void pre(RenderLivingEvent.Pre var0) {
      if (!broken) {
         try {
            LivingEntity var1 = var0.getEntity();
            if (!GumKnock.zilla(var1)) {
               return;
            }

            float var2 = var0.getPartialTick();
            float var3 = (float)var1.tickCount + var2;
            boolean var4 = var1.getPose() == Pose.LONG_JUMPING;
            GumKnockClient.T var5 = (GumKnockClient.T)TOSS.get(var1);
            GumKnockClient.S var6 = (GumKnockClient.S)ST.get(var1);
            if (var4 && (var6 == null || var6.done)) {
               var6 = new GumKnockClient.S();
               var6.landTick = (float)var1.tickCount;
               var6.side = side(var1);
               if (var5 != null && var3 - (float)var5.start < 200.0F) {
                  var6.kind = 0;
                  var6.yaw = var5.yaw;
                  var6.rollAtLand = (float)var6.side * 90.0F * sm((float)(var1.tickCount - var5.start) / 8.0F);
               } else {
                  var6.kind = 1;
                  var6.yaw = var1.yBodyRot;
                  var6.rollAtLand = 0.0F;
               }

               TOSS.remove(var1);
               ST.put(var1, var6);
            }

            float var8 = 0.0F;
            float var10 = var1.getBbHeight();
            float var7;
            float var9;
            if (var6 != null && !var6.done) {
               float var16 = var3 - var6.landTick;
               float var12 = var6.kind == 1 ? 14.0F * Math.abs((float)var6.side * 90.0F - var6.rollAtLand) / 90.0F : 0.0F;
               float var13 = (float)var6.side * 90.0F;
               if (var16 < var12) {
                  var7 = var6.rollAtLand + (var13 - var6.rollAtLand) * easeIn(var16 / var12);
               } else if (var16 < var12 + 40.0F) {
                  var7 = var13;
               } else if (var16 < var12 + 40.0F + 3.0F) {
                  float var14 = (var16 - var12 - 40.0F) / 3.0F;
                  var7 = (float)var6.side * (90.0F + 4.0F * sm(var14));
                  var8 = -0.03F * var10 * sm(var14);
               } else {
                  float var19 = (var16 - var12 - 40.0F - 3.0F) / 9.0F;
                  if (var19 >= 1.0F || !var4 && var19 > 0.95F) {
                     var6.done = true;
                     return;
                  }

                  var7 = (float)var6.side * 94.0F * (1.0F - easeOut(var19));
                  var8 = 0.14F * var10 * (float)Math.sin(Math.PI * (double)Math.min(1.0F, var19));
               }

               if (!var4 && var16 < var12 + 40.0F) {
                  var6.done = true;
                  return;
               }

               var9 = var6.yaw;
            } else {
               if (var5 == null) {
                  return;
               }

               float var11 = var3 - (float)var5.start;
               if (var11 > 200.0F) {
                  TOSS.remove(var1);
                  return;
               }

               var7 = (float)side(var1) * 90.0F * sm(var11 / 8.0F);
               var9 = var5.yaw;
            }

            if (Math.abs(var7) < 0.01F && Math.abs(var8) < 0.001F) {
               return;
            }

            float var17 = Math.min(var1.getBbWidth(), var10) * 0.5F;
            double var18 = Math.toRadians((double)var9);
            PoseStack var20 = var0.getPoseStack();
            var20.pushPose();
            var20.translate(0.0F, var17 + var8, 0.0F);
            var20.mulPose((new Quaternionf()).rotationAxis((float)Math.toRadians((double)var7), (float)(-Math.sin(var18)), 0.0F, (float)Math.cos(var18)));
            var20.translate(0.0F, -var17, 0.0F);
            PUSHED.add(var1);
         } catch (LinkageError | RuntimeException var15) {
            broken = true;
         }

      }
   }

   static void post(RenderLivingEvent.Post var0) {
      try {
         if (PUSHED.remove(var0.getEntity())) {
            var0.getPoseStack().popPose();
         }
      } catch (LinkageError | RuntimeException var2) {
         broken = true;
      }

   }

   static final class S {
      float landTick = -1.0F;
      float rollAtLand;
      float yaw;
      int side;
      int kind;
      boolean done;
   }

   static final class T {
      int start;
      float yaw;
   }
}
