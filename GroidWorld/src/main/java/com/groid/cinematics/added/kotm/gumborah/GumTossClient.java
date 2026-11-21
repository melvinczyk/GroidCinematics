package com.groid.cinematics.added.kotm.gumborah;

import com.mojang.blaze3d.vertex.PoseStack;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.EventPriority;
import org.joml.Quaternionf;

public final class GumTossClient {
   private static final Map<LivingEntity, GumTossClient.Tumble> TUMBLES = new WeakHashMap<>();
   private static final Map SEEN = new WeakHashMap();
   private static final Set PUSHED = Collections.newSetFromMap(new IdentityHashMap());
   private static boolean broken;
   private static final Map YELL = new HashMap();

   private GumTossClient() {
   }

   static void hook() {
      GumKnockClient.hook();
      MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, false, RenderLivingEvent.Pre.class, GumTossClient::pre);
      MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, true, RenderLivingEvent.Post.class, GumTossClient::post);
   }

   static void tick(KingGumborahEntity var0) {
      if (!broken) {
         try {
            Iterator var1 = TUMBLES.entrySet().iterator();

            while(var1.hasNext()) {
               Map.Entry var2 = (Map.Entry)var1.next();
               LivingEntity var3 = (LivingEntity)var2.getKey();
               Tumble var4 = (Tumble)var2.getValue();
               float var5 = (float)(var3.tickCount - var4.start);
               if (var4.landedAt < 0.0F && var5 > 4.0F && var3.onGround()) {
                  var4.landedAt = var5;
                  var4.rollAtLand = air(var4, var5);
               }
            }

            TUMBLES.entrySet().removeIf((var0x) -> {
               return !((LivingEntity)var0x.getKey()).isAlive() || ((LivingEntity)var0x.getKey()).isRemoved() || ((LivingEntity)var0x.getKey()).tickCount - ((Tumble)var0x.getValue()).start > 120 || ((Tumble)var0x.getValue()).landedAt >= 0.0F && (float)(((LivingEntity)var0x.getKey()).tickCount - ((Tumble)var0x.getValue()).start) > ((Tumble)var0x.getValue()).landedAt + 30.0F;
            });
            if (var0.action() != 19) {
               return;
            }

            float var7 = var0.actionTime(0.0F);
            if (var7 < 41.0F || var7 > 45.0F) {
               return;
            }

            Integer var8 = (Integer)SEEN.get(var0);
            int var9 = var0.tickCount - (int)var7;
            if (var8 != null && Math.abs(var8 - var9) <= 2) {
               return;
            }

            LivingEntity var10 = find(var0);
            if (var10 == null) {
               return;
            }

            SEEN.put(var0, var9);
            Tumble var11 = new Tumble();
            var11.start = var10.tickCount;
            var11.yaw = var0.getYRot();
            var11.side = (var10.getId() & 1) == 0 ? 1 : -1;
            TUMBLES.put(var10, var11);
            GumKnockClient.tossed(var10, var0);
            yell(var10);
         } catch (LinkageError | RuntimeException var6) {
            broken = true;
         }

      }
   }

   private static LivingEntity find(KingGumborahEntity var0) {
      Vec3 var1 = GumToss.mouths(var0);
      LivingEntity var2 = null;
      double var3 = Double.MAX_VALUE;
      AABB var5 = new AABB(var1.x - 30.0, var1.y - 30.0, var1.z - 30.0, var1.x + 30.0, var1.y + 30.0, var1.z + 30.0);
      Iterator var6 = var0.level().getEntitiesOfClass(LivingEntity.class, var5).iterator();

      while(var6.hasNext()) {
         Object var7 = var6.next();
         LivingEntity var8 = (LivingEntity)var7;
         if (var8 != var0 && !(var8 instanceof KingGumborahEntity) && !(var8 instanceof Player) && var8.isAlive() && !(var8.getY() < var0.getY() + 1.0)) {
            double var9 = var8.getX();
            double var11 = var8.getY() + (double)var8.getBbHeight() * 0.55;
            double var13 = var8.getZ();
            double var15 = var9 - var1.x;
            double var17 = var11 - var1.y;
            double var19 = var13 - var1.z;
            double var21 = Math.sqrt(var15 * var15 + var17 * var17 + var19 * var19) - (double)var8.getBbWidth() * 0.5 - (double)var8.getBbHeight() * 0.3;
            if (!(var21 > 6.0) && var21 < var3) {
               var3 = var21;
               var2 = var8;
            }
         }
      }

      return var2;
   }

   static boolean zilla(Object var0) {
      for(Class var1 = var0.getClass(); var1 != null && var1 != Object.class; var1 = var1.getSuperclass()) {
         if (var1.getSimpleName().contains("Dagonzilla")) {
            return true;
         }
      }

      return false;
   }

   private static Method[] yellApi(String var0) {
      if (YELL.containsKey(var0)) {
         return (Method[])YELL.get(var0);
      } else {
         Method[] var1 = null;

         try {
            Class var2 = Class.forName(var0 + ".ZillaYell");
            Class var3 = Class.forName(var0 + ".YellTime");
            var1 = new Method[]{var2.getMethod("check", LivingEntity.class, Integer.TYPE, Float.TYPE), var3.getMethod("at", Object.class, Integer.TYPE)};
         } catch (LinkageError | RuntimeException | ReflectiveOperationException var4) {
            var1 = null;
         }

         YELL.put(var0, var1);
         return var1;
      }
   }

   private static void yell(LivingEntity var0) {
      if (zilla(var0)) {
         String var1 = var0.getClass().getName().startsWith("com.spacedagonzilla") ? "com.spacedagonzilla.crawl" : "net.mcreator.benstitans.crawl";
         String var2 = var1.startsWith("com.") ? "net.mcreator.benstitans.crawl" : "com.spacedagonzilla.crawl";
         Method[] var3 = yellApi(var1);
         if (var3 == null) {
            var3 = yellApi(var2);
         }

         if (var3 != null) {
            try {
               byte var4 = 30;
               int var5 = (Integer)var3[1].invoke((Object)null, var0, Integer.valueOf(var4));
               if (var5 < 0) {
                  var5 = 19;
               }

               var3[0].invoke((Object)null, var0, Integer.valueOf(var4), (float)var5);
            } catch (RuntimeException | ReflectiveOperationException var6) {
            }

         }
      }
   }

   static float sm(float var0) {
      var0 = Math.max(0.0F, Math.min(1.0F, var0));
      return var0 * var0 * (3.0F - 2.0F * var0);
   }

   static float air(Tumble var0, float var1) {
      return (float)var0.side * 90.0F * sm(var1 / 8.0F);
   }

   static float roll(Tumble var0, float var1) {
      if (!(var0.landedAt < 0.0F) && !(var1 < var0.landedAt)) {
         float var2 = var1 - var0.landedAt;
         return var2 < 8.0F ? var0.rollAtLand : var0.rollAtLand * (1.0F - sm((var2 - 8.0F) / 14.0F));
      } else {
         return air(var0, var1);
      }
   }

   static void pre(RenderLivingEvent.Pre var0) {
      if (!GumKnockClient.skip(var0)) {
         if (!broken) {
            try {
               LivingEntity var1 = var0.getEntity();
               Tumble var2 = (Tumble)TUMBLES.get(var1);
               if (var2 == null) {
                  return;
               }

               float var3 = var0.getPartialTick();
               float var4 = (float)(var1.tickCount - var2.start) + var3;
               float var5 = roll(var2, var4);
               if (Math.abs(var5) < 0.01F) {
                  return;
               }

               float var6 = var1.getBbHeight() * 0.5F;
               double var7 = Math.toRadians((double)var2.yaw);
               PoseStack var9 = var0.getPoseStack();
               var9.pushPose();
               var9.translate(0.0F, var6, 0.0F);
               var9.mulPose((new Quaternionf()).rotationAxis((float)Math.toRadians((double)var5), (float)(-Math.sin(var7)), 0.0F, (float)Math.cos(var7)));
               var9.translate(0.0F, -var6, 0.0F);
               PUSHED.add(var1);
            } catch (LinkageError | RuntimeException var10) {
               broken = true;
            }

         }
      }
   }

   static void post(RenderLivingEvent.Post var0) {
      try {
         LivingEntity var1 = var0.getEntity();
         if (PUSHED.remove(var1)) {
            var0.getPoseStack().popPose();
         }
      } catch (LinkageError | RuntimeException var2) {
         broken = true;
      }

   }

   static final class Tumble {
      int start;
      float yaw;
      int side;
      float landedAt = -1.0F;
      float rollAtLand;
   }
}
