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
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent.Stage;
import org.joml.Matrix4f;

public final class PaimonArenaAuroraVfxClient {
   private static final Map<UUID, PaimonArenaAuroraVfxClient.Arena> ARENAS = new HashMap();
   private static final int BLACK_RED = 1507849;
   private static final int DEEP_RED = 6358547;
   private static final int CRIMSON = 13897777;
   private static final int RED = 16724304;
   private static final int GOLD = 16761672;
   private static final int HOT_GOLD = 16770443;
   private static final int WHITE = 16775388;
   private static final int MAGENTA = 16725719;
   private static final int CYAN = 4450815;
   private static final int VIOLET = 9980415;

   private PaimonArenaAuroraVfxClient() {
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
               if (boss.state().fighting()) {
                  UUID id = boss.getUUID();
                  seen.add(id);
                  PaimonArenaAuroraVfxClient.Arena arena = (PaimonArenaAuroraVfxClient.Arena)ARENAS.computeIfAbsent(id, (ignored) -> new PaimonArenaAuroraVfxClient.Arena(boss.arenaCenter(), id.getMostSignificantBits() ^ id.getLeastSignificantBits()));
                  arena.anchor = boss.arenaCenter();
                  arena.phaseTwo = boss.secondPhase();
                  arena.unseen = 0;
               }
            }
         }

         for(Map.Entry<UUID, PaimonArenaAuroraVfxClient.Arena> entry : ARENAS.entrySet()) {
            if (!seen.contains(entry.getKey())) {
               ++((PaimonArenaAuroraVfxClient.Arena)entry.getValue()).unseen;
            }
         }

         ARENAS.entrySet().removeIf((entryx) -> ((PaimonArenaAuroraVfxClient.Arena)entryx.getValue()).unseen > 30);

         while(ARENAS.size() > 3) {
            ARENAS.remove(ARENAS.keySet().iterator().next());
         }

      }
   }

   public static void render(RenderLevelStageEvent event) {
      if (event.getStage() == Stage.AFTER_PARTICLES && !ARENAS.isEmpty()) {
         gem = com.groid.cinematics.openhand.paimon.client.PaimonLook.gemNear();   // GROID
         Minecraft mc = Minecraft.getInstance();
         if (mc.level != null && mc.player != null) {
            Vec3 camera = event.getCamera().getPosition();
            Matrix4f matrix = event.getPoseStack().last().pose();
            double time = (double)((float)mc.level.getGameTime() + event.getPartialTick()) * 0.045D;
            RenderSystem.enableBlend();
            RenderSystem.disableCull();
            RenderSystem.enableDepthTest();
            RenderSystem.depthMask(false);
            RenderSystem.blendFunc(SourceFactor.SRC_ALPHA, DestFactor.ONE);
            RenderSystem.setShader(GameRenderer::getPositionColorShader);
            BufferBuilder b = FinishRenderBuffers.get("com.groid.cinematics.openhand.paimon.wop.client.fx.movement.PaimonArenaAuroraVfxClient");
            b.begin(Mode.TRIANGLES, DefaultVertexFormat.POSITION_COLOR);

            for(PaimonArenaAuroraVfxClient.Arena arena : ARENAS.values()) {
               if (!(camera.distanceToSqr(arena.anchor) > 67600.0D)) {
                  draw(b, matrix, camera, arena, time);
               }
            }

            BufferUploader.drawWithShader(b.end());
            RenderSystem.depthMask(true);
            RenderSystem.enableCull();
            RenderSystem.defaultBlendFunc();
            RenderSystem.disableBlend();
         }
      }
   }

   private static void draw(BufferBuilder b, Matrix4f matrix, Vec3 camera, PaimonArenaAuroraVfxClient.Arena arena, double time) {
      Vec3 center = arena.anchor;
      boolean phaseTwo = arena.phaseTwo;
      int ribbonCount = phaseTwo ? 28 : 20;

      for(int r = 0; r < ribbonCount; ++r) {
         double h0 = hash(arena.seed, 100 + r * 5);
         double h1 = hash(arena.seed, 200 + r * 7);
         double h2 = hash(arena.seed, 300 + r * 11);
         double baseAngle = h0 * Math.PI * 2.0D + time * (0.01D + h2 * 0.012D) * (r % 2 == 0 ? 1.0D : -1.0D);
         double baseRadius = 27.0D + h1 * 45.0D;
         double floor = 15.0D + h2 * 13.0D;
         double arch = 16.0D + h1 * 22.0D;
         Vec3 previous = null;
         int segments = 28;

         for(int i = 0; i <= segments; ++i) {
            double f = (double)i / (double)segments;
            double angle = baseAngle + (f - 0.5D) * (1.1D + h0 * 0.95D) + Math.sin(f * Math.PI * 2.0D + time * 0.6D + (double)r) * 0.16D;
            double radius = baseRadius + Math.sin(f * Math.PI + time * 0.28D + (double)r) * (2.0D + h2 * 3.0D);
            double y = floor + Math.sin(f * Math.PI) * arch + Math.sin(f * Math.PI * 4.0D + time * 0.85D + (double)r) * 1.1D;
            Vec3 point = center.add(Math.cos(angle) * radius, y, Math.sin(angle) * radius);
            if (previous != null) {
               int color;
               if (phaseTwo && r % 7 == 0) {
                  color = 4450815;
               } else if (phaseTwo && r % 5 == 0) {
                  color = 16725719;
               } else if (r % 3 == 0) {
                  color = 16761672;
               } else {
                  color = 13897777;
               }

               float alpha = phaseTwo ? 0.15F : 0.095F;
               ribbon(b, matrix, camera, previous, point, phaseTwo ? 0.25D : 0.18D, color, alpha);
               ribbon(b, matrix, camera, previous.add(0.0D, 0.04D, 0.0D), point.add(0.0D, 0.04D, 0.0D), 0.035D, r % 4 == 0 ? 16775388 : 16770443, alpha * 0.62F);
            }

            previous = point;
         }
      }

      int towers = phaseTwo ? 30 : 22;

      for(int i = 0; i < towers; ++i) {
         double a = (double)i * Math.PI * 2.0D / (double)towers + time * 0.004D;
         double radius = 67.0D + (double)(i % 3) * 5.0D;
         Vec3 floor = center.add(Math.cos(a) * radius, 0.1D, Math.sin(a) * radius);
         double height = 16.0D + (double)(i % 5) * 4.0D + (phaseTwo ? 11.0D : 0.0D);
         pillar(b, matrix, camera, floor, height, 0.085D, 1507849, 0.24F);
         pillar(b, matrix, camera, floor, height + 1.6D, 0.026D, phaseTwo && i % 6 == 0 ? 4450815 : (i % 4 == 0 ? 16775388 : 16761672), phaseTwo ? 0.42F : 0.3F);
      }

      Vec3 sky = center.add(0.0D, phaseTwo ? 48.0D : 39.0D, 0.0D);
      ringPlane(b, matrix, camera, sky, new Vec3(1.0D, 0.0D, 0.0D), new Vec3(0.0D, 0.0D, 1.0D), phaseTwo ? 31.0D : 25.0D, 0.13D, 36, 16761672, phaseTwo ? 0.32F : 0.21F);
      ringPlane(b, matrix, camera, sky.add(0.0D, 2.2D, 0.0D), new Vec3(1.0D, 0.0D, 0.0D), new Vec3(0.0D, 0.0D, 1.0D), phaseTwo ? 21.0D : 16.0D, 0.055D, 32, phaseTwo ? 16725719 : 13897777, phaseTwo ? 0.27F : 0.16F);

      for(int i = 0; i < 12; ++i) {
         double a = (double)i * Math.PI * 2.0D / 12.0D - time * 0.011D;
         Vec3 inner = sky.add(Math.cos(a) * 11.0D, 0.0D, Math.sin(a) * 11.0D);
         Vec3 outer = sky.add(Math.cos(a) * (phaseTwo ? 31.0D : 25.0D), (double)(i % 3) * 1.8D, Math.sin(a) * (phaseTwo ? 31.0D : 25.0D));
         ribbon(b, matrix, camera, inner, outer, 0.045D, i % 3 == 0 ? 16775388 : (i % 2 == 0 ? 16761672 : 16724304), phaseTwo ? 0.3F : 0.2F);
      }

   }

   /** GROID: this frame, whether his second shape is near (the sky's lines are then gem dust). */
   private static boolean gem;

   private static void vertex(BufferBuilder b, Matrix4f m, Vec3 camera, Vec3 p, int rgb, float alpha) {
      if (gem) rgb = com.groid.cinematics.openhand.paimon.client.PaimonLook.gemRgb(rgb);   // GROID
      int a = Math.max(0, Math.min(255, (int)(alpha * 255.0F)));
      b.vertex(m, (float)(p.x - camera.x), (float)(p.y - camera.y), (float)(p.z - camera.z)).color(rgb >> 16 & 255, rgb >> 8 & 255, rgb & 255, a).endVertex();
   }

   private static void triangle(BufferBuilder b, Matrix4f m, Vec3 camera, Vec3 a, Vec3 c, Vec3 d, int rgb, float alpha) {
      vertex(b, m, camera, a, rgb, alpha);
      vertex(b, m, camera, c, rgb, alpha);
      vertex(b, m, camera, d, rgb, alpha);
   }

   private static void quad(BufferBuilder b, Matrix4f m, Vec3 camera, Vec3 a, Vec3 c, Vec3 d, Vec3 e, int rgb, float alpha) {
      triangle(b, m, camera, a, c, d, rgb, alpha);
      triangle(b, m, camera, a, d, e, rgb, alpha);
   }

   private static void ribbon(BufferBuilder b, Matrix4f m, Vec3 camera, Vec3 from, Vec3 to, double width, int rgb, float alpha) {
      Vec3 axis = to.subtract(from);
      if (!(axis.lengthSqr() < 1.0E-8D)) {
         Vec3 right = axis.cross(camera.subtract(from.add(to).scale(0.5D)));
         if (right.lengthSqr() < 1.0E-8D) {
            right = new Vec3(-axis.z, 0.0D, axis.x);
         }

         if (right.lengthSqr() < 1.0E-8D) {
            right = new Vec3(1.0D, 0.0D, 0.0D);
         }

         right = right.normalize().scale(width);
         quad(b, m, camera, from.subtract(right), from.add(right), to.add(right), to.subtract(right), rgb, alpha);
      }
   }

   private static void ringPlane(BufferBuilder b, Matrix4f m, Vec3 camera, Vec3 center, Vec3 u, Vec3 w, double radius, double width, int segments, int rgb, float alpha) {
      Vec3 uu = u.normalize();
      Vec3 ww = w.normalize();
      int seg = Math.min(36, Math.max(8, segments));

      for(int i = 0; i < seg; ++i) {
         double a = (double)i * Math.PI * 2.0D / (double)seg;
         double z = (double)(i + 1) * Math.PI * 2.0D / (double)seg;
         Vec3 i0 = center.add(uu.scale(Math.cos(a) * (radius - width))).add(ww.scale(Math.sin(a) * (radius - width)));
         Vec3 o0 = center.add(uu.scale(Math.cos(a) * (radius + width))).add(ww.scale(Math.sin(a) * (radius + width)));
         Vec3 i1 = center.add(uu.scale(Math.cos(z) * (radius - width))).add(ww.scale(Math.sin(z) * (radius - width)));
         Vec3 o1 = center.add(uu.scale(Math.cos(z) * (radius + width))).add(ww.scale(Math.sin(z) * (radius + width)));
         quad(b, m, camera, i0, o0, o1, i1, rgb, alpha);
      }

   }

   private static void pillar(BufferBuilder b, Matrix4f m, Vec3 camera, Vec3 floor, double height, double width, int rgb, float alpha) {
      Vec3 x = new Vec3(width, 0.0D, 0.0D);
      Vec3 z = new Vec3(0.0D, 0.0D, width);
      Vec3 top = floor.add(0.0D, height, 0.0D);
      quad(b, m, camera, floor.subtract(x), floor.add(x), top.add(x), top.subtract(x), rgb, alpha);
      quad(b, m, camera, floor.subtract(z), floor.add(z), top.add(z), top.subtract(z), rgb, alpha);
   }

   private static double hash(long seed, int index) {
      long x = seed ^ (long)index * -7046029254386353131L;
      x ^= x >>> 33;
      x *= -49064778989728563L;
      x ^= x >>> 33;
      return (double)(x & Long.MAX_VALUE) / (double)Long.MAX_VALUE;
   }

   public static void clear() {
      ARENAS.clear();
   }

   private static final class Arena {
      private Vec3 anchor;
      private final long seed;
      private boolean phaseTwo;
      private int unseen;

      private Arena(Vec3 anchor, long seed) {
         this.anchor = anchor;
         this.seed = seed;
      }
   }
}
