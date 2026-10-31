// Ported 1:1 from "Cult of Azazel: Wrath of Paimon" by wal_bos (MIT, see NOTICE-paimon.txt); decompiled and remapped to official names. Changes are marked GROID.
package com.groid.cinematics.openhand.paimon.wop.client.fx.movement;

import com.groid.cinematics.openhand.paimon.wop.finish.client.FinishRenderBuffers;
import com.groid.cinematics.openhand.paimon.wop.entity.PaimonEntity;
import com.mojang.blaze3d.platform.GlStateManager.DestFactor;
import com.mojang.blaze3d.platform.GlStateManager.SourceFactor;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent.Stage;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import org.joml.Matrix4f;

// GROID: registered by WopBoot (only with GeckoLib), not by this annotation
public final class PaimonTeleportCubeVfxClient {
   private static final Map<UUID, PaimonTeleportCubeVfxClient.Track> TRACKS = new HashMap();
   private static final List<PaimonTeleportCubeVfxClient.Cast> CASTS = new ArrayList();
   private static final int FRAGMENTS = 84;
   private static final float LIFE_TICKS = 16.0F;
   private static final int BLACK = 525834;
   private static final int CRIMSON = 14032693;
   private static final int RED_HOT = 16730706;
   private static final int GOLD = 16760133;
   private static final int WHITE = 16774100;
   private static final int HOT_GOLD = 16770971;
   private static final List<PaimonTeleportCubeVfxClient.Cast> EXTERNAL = new ArrayList();

   private PaimonTeleportCubeVfxClient() {
   }

   @SubscribeEvent
   public static void clientTick(TickEvent.ClientTickEvent event) {
      if (event.phase == Phase.END) {
         tick();
      }
   }

   @SubscribeEvent
   public static void renderEvent(RenderLevelStageEvent event) {
      if (event.getStage() == Stage.AFTER_PARTICLES) {
         render(event);
      }
   }

   public static void tick() {
      Minecraft mc = Minecraft.getInstance();
      if (mc.level == null) {
         clear();
      } else {
         Set<UUID> seen = new HashSet();

         for(Entity entity : com.groid.cinematics.core.client.ClientEntities.of(PaimonEntity.class)) {
            if (entity instanceof PaimonEntity) {
               PaimonEntity boss = (PaimonEntity)entity;
               UUID id = boss.getUUID();
               seen.add(id);
               Vec3 now = boss.position();
               PaimonTeleportCubeVfxClient.Track track = (PaimonTeleportCubeVfxClient.Track)TRACKS.computeIfAbsent(id, (ignored) -> new PaimonTeleportCubeVfxClient.Track(now, boss.tickCount));
               if (track.initialized) {
                  double jump = now.distanceTo(track.position);
                  int dt = Math.max(1, boss.tickCount - track.tick);
                  if (boss.state().fighting() && dt <= 2 && jump >= 1.75D && jump <= 180.0D) {
                     long seed = boss.getUUID().getMostSignificantBits() ^ boss.getUUID().getLeastSignificantBits() ^ (long)boss.tickCount * -7046029254386353131L;
                     CASTS.add(new PaimonTeleportCubeVfxClient.Cast(id, track.position, now, boss.getBbWidth(), boss.getBbHeight(), boss.getYRot(), seed, Util.getMillis()));

                     while(CASTS.size() > 8) {
                        CASTS.remove(0);
                     }
                  }
               }

               track.position = now;
               track.tick = boss.tickCount;
               track.initialized = true;
            }
         }

         TRACKS.keySet().removeIf((idx) -> !seen.contains(idx));
         long nowMs = Util.getMillis();
         CASTS.removeIf((cast) -> cast.age(nowMs) > 18.0F);
      }
   }

   public static boolean shouldHideModel(PaimonEntity boss) {
      long now = Util.getMillis();

      for(PaimonTeleportCubeVfxClient.Cast cast : CASTS) {
         if (cast.owner.equals(boss.getUUID())) {
            float age = cast.age(now);
            if (age >= 0.2F && age < 8.2F) {
               return true;
            }
         }
      }

      return false;
   }

   private static void renderCasts(RenderLevelStageEvent event, List<PaimonTeleportCubeVfxClient.Cast> casts) {
      if (!casts.isEmpty()) {
         Minecraft mc = Minecraft.getInstance();
         if (mc.level != null && mc.player != null) {
            long now = Util.getMillis();
            Vec3 camera = event.getCamera().getPosition();
            Matrix4f matrix = event.getPoseStack().last().pose();
            RenderSystem.enableBlend();
            RenderSystem.disableCull();
            RenderSystem.enableDepthTest();
            RenderSystem.depthMask(false);
            RenderSystem.blendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE, SourceFactor.ONE, DestFactor.ONE_MINUS_SRC_ALPHA);
            RenderSystem.setShader(GameRenderer::getPositionColorShader);
            BufferBuilder buffer = FinishRenderBuffers.get("com.groid.cinematics.openhand.paimon.wop.client.fx.movement.PaimonTeleportCubeVfxClient");
            buffer.begin(Mode.TRIANGLES, DefaultVertexFormat.POSITION_COLOR);
            boolean wrote = false;

            for(PaimonTeleportCubeVfxClient.Cast cast : casts) {
               float age = cast.age(now);
               if (!(age < 0.0F) && !(age > 17.0F) && (!(camera.distanceToSqr(cast.from) > 176400.0D) || !(camera.distanceToSqr(cast.to) > 176400.0D))) {
                  wrote |= drawCast(buffer, matrix, camera, cast, age);
               }
            }

            if (wrote) {
               BufferUploader.drawWithShader(buffer.end());
            } else {
               buffer.end().release();
            }

            RenderSystem.depthMask(true);
            RenderSystem.enableCull();
            RenderSystem.defaultBlendFunc();
            RenderSystem.disableBlend();
         }
      }
   }

   private static boolean drawCast(BufferBuilder buffer, Matrix4f matrix, Vec3 camera, PaimonTeleportCubeVfxClient.Cast cast, float age) {
      float dissolve = smooth(Mth.clamp(age / 3.3F, 0.0F, 1.0F));
      float travel = smooth(Mth.clamp((age - 1.8F) / 7.2F, 0.0F, 1.0F));
      float reform = smooth(Mth.clamp((age - 7.0F) / 5.0F, 0.0F, 1.0F));
      float fade = 1.0F - smooth(Mth.clamp((age - 12.0F) / 4.0F, 0.0F, 1.0F));
      Vec3 path = cast.to.subtract(cast.from);
      Vec3 forward = path.lengthSqr() < 1.0E-6D ? new Vec3(0.0D, 0.0D, 1.0D) : path.normalize();
      Vec3 side = forward.cross(new Vec3(0.0D, 1.0D, 0.0D));
      if (side.lengthSqr() < 1.0E-5D) {
         side = new Vec3(1.0D, 0.0D, 0.0D);
      }

      side = side.normalize();
      boolean wrote = false;
      if (age < 7.0F) {
         float a = (1.0F - age / 7.0F) * 0.74F;
         wrote |= ring(buffer, matrix, camera, cast.from.add(0.0D, 0.08D, 0.0D), 0.8D + (double)age * 0.58D, 0.055D, 14032693, a);
         wrote |= ring(buffer, matrix, camera, cast.from.add(0.0D, 0.11D, 0.0D), 0.45D + (double)age * 0.42D, 0.028D, 16760133, a * 0.88F);
      }

      if (age > 5.0F) {
         float local = age - 5.0F;
         float a = Mth.clamp(local / 2.0F, 0.0F, 1.0F) * fade;
         wrote |= ring(buffer, matrix, camera, cast.to.add(0.0D, 0.1D, 0.0D), 3.3D - Math.min(2.7D, (double)local * 0.45D), 0.05D, 16760133, a * 0.85F);
         wrote |= ring(buffer, matrix, camera, cast.to.add(0.0D, 0.13D, 0.0D), 2.5D - Math.min(2.0D, (double)local * 0.34D), 0.025D, 16770971, a * 0.42F);
      }

      for(int i = 0; i < 84; ++i) {
         Vec3 local = silhouetteLocal(i, cast.width, cast.height, cast.seed);
         float h0 = hash(cast.seed, i * 17 + 11);
         float h1 = hash(cast.seed, i * 29 + 71);
         float h2 = hash(cast.seed, i * 43 + 109);
         Vec3 fromLocal = rotateYaw(local, cast.yaw);
         Vec3 toLocal = rotateYaw(local, cast.yaw + (h0 - 0.5F) * 18.0F);
         float offsetTravel = smooth(Mth.clamp((travel - h0 * 0.16F) / 0.84F, 0.0F, 1.0F));
         Vec3 start = cast.from.add(fromLocal);
         Vec3 end = cast.to.add(toLocal.scale(0.92D + (double)reform * 0.08D));
         double arc = Math.sin((double)offsetTravel * Math.PI) * (0.45D + path.length() * (0.025D + (double)h1 * 0.02D));
         double lateral = Math.sin((double)offsetTravel * Math.PI) * ((double)h2 - 0.5D) * (1.2D + path.length() * 0.035D);
         Vec3 p = start.lerp(end, (double)offsetTravel).add(side.scale(lateral)).add(0.0D, arc, 0.0D);
         if (travel < 0.08F) {
            p = p.add(((double)h0 - 0.5D) * (double)dissolve * 0.65D, ((double)h1 - 0.5D) * (double)dissolve * 0.55D, ((double)h2 - 0.5D) * (double)dissolve * 0.65D);
         }

         float fragmentFade = fade;
         if (age < 1.0F) {
            fragmentFade = fade * age;
         }

         float size = (0.085F + h2 * 0.075F) * (0.92F + 0.16F * (float)Math.sin((double)(age * 0.85F + (float)i)));
         int color = palette(i, h0);
         wrote |= glowCube(buffer, matrix, camera, p, (double)size, color, fragmentFade, i);
         if (i % 4 == 0 && offsetTravel > 0.06F && offsetTravel < 0.97F) {
            Vec3 tail = p.subtract(forward.scale(0.45D + (double)h1 * 0.75D));
            wrote |= ribbon(buffer, matrix, camera, tail, p, 0.02D + (double)size * 0.14D, i % 8 == 0 ? 16770971 : 16760133, fragmentFade * 0.62F);
         }
      }

      if (age > 2.0F && age < 10.0F) {
         float a = (float)Math.sin((double)((age - 2.0F) / 8.0F) * Math.PI);
         Vec3 mid = cast.from.lerp(cast.to, (double)travel).add(0.0D, (double)cast.height * 0.54D, 0.0D);
         wrote |= ribbon(buffer, matrix, camera, mid.subtract(side.scale(1.5D)), mid.add(side.scale(1.5D)), 0.028D, 16774100, a * 0.62F);
         wrote |= ribbon(buffer, matrix, camera, mid.subtract(side.scale(1.8D)), mid.add(side.scale(1.8D)), 0.065D, 14032693, a * 0.18F);
      }

      return wrote;
   }

   private static Vec3 silhouetteLocal(int index, float width, float height, long seed) {
      float h0 = hash(seed, index * 31 + 1);
      float h1 = hash(seed, index * 31 + 2);
      float h2 = hash(seed, index * 31 + 3);
      double x;
      double y;
      double z;
      if (index < 24) {
         x = ((double)h0 - 0.5D) * (double)width * 0.78D;
         y = (double)height * (0.34D + (double)h1 * 0.38D);
         z = ((double)h2 - 0.5D) * (double)width * 0.55D;
      } else if (index < 38) {
         double angle = (double)h0 * Math.PI * 2.0D;
         double r = (double)width * (0.16D + (double)h1 * 0.26D);
         x = Math.cos(angle) * r;
         y = (double)height * (0.73D + (double)h2 * 0.2D);
         z = Math.sin(angle) * r;
      } else if (index < 52) {
         boolean left = (index & 1) == 0;
         x = (double)((float)(left ? -1 : 1) * width) * (0.38D + (double)h0 * 0.42D);
         y = (double)height * (0.42D + (double)h1 * 0.28D);
         z = ((double)h2 - 0.5D) * (double)width * 0.45D;
      } else if (index < 66) {
         boolean left = (index & 1) == 0;
         x = (double)((float)(left ? -1 : 1) * width) * (0.1D + (double)h0 * 0.2D);
         y = (double)height * (0.04D + (double)h1 * 0.34D);
         z = ((double)h2 - 0.5D) * (double)width * 0.4D;
      } else {
         boolean left = (index & 1) == 0;
         double span = (double)width * (0.72D + (double)h0 * 0.95D);
         x = (double)(left ? -1 : 1) * span;
         y = (double)height * (0.46D + (double)h1 * 0.38D);
         z = ((double)h2 - 0.5D) * (double)width * 0.85D - (double)width * 0.15D;
      }

      return new Vec3(x, y, z);
   }

   private static Vec3 rotateYaw(Vec3 local, float degrees) {
      double a = Math.toRadians((double)(-degrees));
      double c = Math.cos(a);
      double s = Math.sin(a);
      return new Vec3(local.x * c - local.z * s, local.y, local.x * s + local.z * c);
   }

   private static boolean glowCube(BufferBuilder b, Matrix4f m, Vec3 cam, Vec3 p, double size, int color, float alpha, int index) {
      if (alpha <= 0.002F) {
         return false;
      } else {
         double halo = size * 1.85D;
         cube(b, m, cam, p, halo, color, alpha * 0.055F);
         cube(b, m, cam, p, size, 525834, alpha * 0.88F);
         cube(b, m, cam, p.add(0.0D, size * 0.08D, 0.0D), size * 0.76D, color, alpha * 0.78F);
         if (index % 7 == 0) {
            cube(b, m, cam, p.add(0.0D, size * 0.16D, 0.0D), size * 0.34D, 16774100, alpha * 0.92F);
         }

         return true;
      }
   }

   private static int palette(int i, float h) {
      if (i % 17 == 0) {
         return 16770971;
      } else if (i % 13 == 0) {
         return 16730706;
      } else if (i % 5 == 0) {
         return 16760133;
      } else if (i % 3 == 0) {
         return 16730706;
      } else {
         return h > 0.62F ? 14032693 : 16760133;
      }
   }

   private static boolean ring(BufferBuilder b, Matrix4f m, Vec3 cam, Vec3 center, double radius, double width, int color, float alpha) {
      if (!(radius <= 0.02D) && !(alpha <= 0.002F)) {
         int segments = 48;
         double inner = Math.max(0.0D, radius - width);
         double outer = radius + width;

         for(int i = 0; i < segments; ++i) {
            double a0 = (double)i * Math.PI * 2.0D / (double)segments;
            double a1 = (double)(i + 1) * Math.PI * 2.0D / (double)segments;
            Vec3 p0 = center.add(Math.cos(a0) * inner, 0.0D, Math.sin(a0) * inner);
            Vec3 p1 = center.add(Math.cos(a0) * outer, 0.0D, Math.sin(a0) * outer);
            Vec3 p2 = center.add(Math.cos(a1) * outer, 0.0D, Math.sin(a1) * outer);
            Vec3 p3 = center.add(Math.cos(a1) * inner, 0.0D, Math.sin(a1) * inner);
            quad(b, m, cam, p0, p1, p2, p3, color, alpha);
         }

         return true;
      } else {
         return false;
      }
   }

   private static boolean ribbon(BufferBuilder b, Matrix4f m, Vec3 cam, Vec3 from, Vec3 to, double halfWidth, int color, float alpha) {
      Vec3 axis = to.subtract(from);
      if (!(axis.lengthSqr() < 1.0E-8D) && !(alpha <= 0.002F)) {
         Vec3 view = cam.subtract(from.add(to).scale(0.5D));
         Vec3 side = axis.cross(view);
         if (side.lengthSqr() < 1.0E-8D) {
            side = new Vec3(1.0D, 0.0D, 0.0D);
         }

         side = side.normalize().scale(halfWidth);
         quad(b, m, cam, from.subtract(side), from.add(side), to.add(side), to.subtract(side), color, alpha);
         return true;
      } else {
         return false;
      }
   }

   private static void cube(BufferBuilder b, Matrix4f m, Vec3 cam, Vec3 p, double s, int color, float alpha) {
      Vec3 p000 = p.add(-s, -s, -s);
      Vec3 p001 = p.add(-s, -s, s);
      Vec3 p010 = p.add(-s, s, -s);
      Vec3 p011 = p.add(-s, s, s);
      Vec3 p100 = p.add(s, -s, -s);
      Vec3 p101 = p.add(s, -s, s);
      Vec3 p110 = p.add(s, s, -s);
      Vec3 p111 = p.add(s, s, s);
      quad(b, m, cam, p001, p101, p111, p011, color, alpha);
      quad(b, m, cam, p100, p000, p010, p110, color, alpha);
      quad(b, m, cam, p000, p001, p011, p010, color, alpha);
      quad(b, m, cam, p101, p100, p110, p111, color, alpha);
      quad(b, m, cam, p010, p011, p111, p110, color, alpha);
      quad(b, m, cam, p000, p100, p101, p001, color, alpha);
   }

   private static void quad(BufferBuilder b, Matrix4f m, Vec3 cam, Vec3 a, Vec3 c, Vec3 d, Vec3 e, int color, float alpha) {
      vertex(b, m, cam, a, color, alpha);
      vertex(b, m, cam, c, color, alpha);
      vertex(b, m, cam, d, color, alpha);
      vertex(b, m, cam, a, color, alpha);
      vertex(b, m, cam, d, color, alpha);
      vertex(b, m, cam, e, color, alpha);
   }

   private static void vertex(BufferBuilder b, Matrix4f m, Vec3 cam, Vec3 p, int color, float alpha) {
      if (gem) color = com.groid.cinematics.openhand.paimon.client.PaimonLook.gemRgb(color);   // GROID
      b.vertex(m, (float)(p.x - cam.x), (float)(p.y - cam.y), (float)(p.z - cam.z)).color(color >> 16 & 255, color >> 8 & 255, color & 255, (int)(Mth.clamp(alpha, 0.0F, 1.0F) * 255.0F)).endVertex();
   }

   private static float smooth(float x) {
      x = Mth.clamp(x, 0.0F, 1.0F);
      return x * x * (3.0F - 2.0F * x);
   }

   private static float hash(long seed, int n) {
      long x = seed ^ (long)n * -7046029254386353131L;
      x ^= x >>> 30;
      x *= -4658895280553007687L;
      x ^= x >>> 27;
      x *= -7723592293110705685L;
      x ^= x >>> 31;
      return (float)(x & 16777215L) / 1.6777215E7F;
   }

   public static void clear() {
      TRACKS.clear();
      CASTS.clear();
   }

   public static void externalTeleport(UUID owner, Vec3 from, Vec3 to, float width, float height, float yaw) {
      EXTERNAL.add(new PaimonTeleportCubeVfxClient.Cast(owner, from, to, width, height, yaw, owner.getLeastSignificantBits() ^ Util.getMillis(), Util.getMillis()));

      while(EXTERNAL.size() > 8) {
         EXTERNAL.remove(0);
      }

   }

   public static void clearExternal() {
      EXTERNAL.clear();
   }

   /** GROID: this frame, whether his second shape is near (his blinks are then drawn in gem dust). */
   private static boolean gem;

   public static void render(RenderLevelStageEvent event) {
      gem = com.groid.cinematics.openhand.paimon.client.PaimonLook.gemNear();
      renderCasts(event, CASTS);
   }

   public static void renderExternal(RenderLevelStageEvent event) {
      gem = com.groid.cinematics.openhand.paimon.client.PaimonLook.gemNear();
      EXTERNAL.removeIf((cast) -> cast.age(Util.getMillis()) > 18.0F);
      renderCasts(event, EXTERNAL);
   }

   private static record Cast(UUID owner, Vec3 from, Vec3 to, float width, float height, float yaw, long seed, long created) {
      float age(long now) {
         return Math.max(0.0F, (float)(now - this.created) / 50.0F);
      }
   }

   private static final class Track {
      private Vec3 position;
      private int tick;
      private boolean initialized;

      private Track(Vec3 position, int tick) {
         this.position = position;
         this.tick = tick;
      }
   }
}
