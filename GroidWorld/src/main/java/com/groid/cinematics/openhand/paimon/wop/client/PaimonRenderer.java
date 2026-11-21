// Ported 1:1 from "Cult of Azazel: Wrath of Paimon" by wal_bos (MIT, see NOTICE-paimon.txt); decompiled and remapped to official names. Changes are marked GROID.
package com.groid.cinematics.openhand.paimon.wop.client;

import com.groid.cinematics.openhand.paimon.client.PaimonLook;
import com.groid.cinematics.openhand.paimon.wop.client.fx.PaimonGhostModelClient;
import com.groid.cinematics.openhand.paimon.wop.client.ui.PaimonDialogueClient;
import com.groid.cinematics.openhand.paimon.wop.entity.PaimonEntity;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.core.object.Color;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public final class PaimonRenderer extends GeoEntityRenderer<PaimonEntity> {
   public PaimonRenderer(EntityRendererProvider.Context context) {
      this(context, new PaimonModel());
   }

   public PaimonRenderer(EntityRendererProvider.Context context, PaimonModel model) {
      super(context, model);
      this.withScale(1.75F);
      this.shadowRadius = 0.65F;
      this.addRenderLayer(new GemGlow(this));   // GROID: his second shape's cracks of light
   }

   /** GROID: in his second shape, he is drawn larger. */
   public static final float GEM_SCALE = 1.14F;

   /** GROID: the cracks of gem light in his second shape ({@code paimon_gem_glowmask.png}), drawn lit; only on his own body in it. */
   private static final class GemGlow extends software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer<PaimonEntity> {
      GemGlow(PaimonRenderer renderer) {
         super(renderer);
      }

      @Override
      public void render(PoseStack poses, PaimonEntity boss, software.bernie.geckolib.cache.object.BakedGeoModel model, net.minecraft.client.renderer.RenderType type, MultiBufferSource buffers, com.mojang.blaze3d.vertex.VertexConsumer buffer, float partial, int light, int overlay) {
         if (PaimonGhostModelClient.renderingGhost() || PaimonLook.drawingShape() || !PaimonLook.gem(boss, partial)) return;
         float[] look = PaimonLook.color(boss, partial);
         if (look != null && look[3] < 0.6F) return;                    // dissolved (a scene): his light goes with him
         super.render(poses, boss, model, type, buffers, buffer, partial, light, overlay);
      }
   }

   public void render(PaimonEntity boss, float yaw, float partial, PoseStack poses, MultiBufferSource buffers, int light) {
      if (!boss.fireball()) {
         light = PaimonLook.light(boss, light);   // GROID: lit in our scenes
         boolean gem = PaimonLook.gem(boss, partial);
         if (gem) {                                // GROID: his second shape: larger
            poses.pushPose();
            poses.scale(GEM_SCALE, GEM_SCALE, GEM_SCALE);
         }
         super.render(boss, yaw, partial, poses, buffers, light);
         this.renderAshShapes(boss, yaw, partial, poses, buffers, light);   // GROID
         if (gem) poses.popPose();
      }

      if (!PaimonGhostModelClient.renderingGhost()) {
         this.renderSpectralCopies(boss, partial, poses, buffers);
         PaimonDialogueClient.worldBubble(boss, poses, buffers);
      }

   }

   private void renderSpectralCopies(PaimonEntity boss, float partial, PoseStack poses, MultiBufferSource buffers) {
      List<PaimonGhostModelClient.GhostRender> ghosts = PaimonGhostModelClient.rendersFor(boss, partial);
      if (!ghosts.isEmpty()) {
         PaimonGhostModelClient.beginGhostRender();

         try {
            for(PaimonGhostModelClient.GhostRender ghost : ghosts) {
               poses.pushPose();

               try {
                  poses.translate(ghost.offset().x, ghost.offset().y, ghost.offset().z);
                  poses.scale(ghost.scale(), ghost.scale(), ghost.scale());
                  RenderSystem.enableBlend();
                  RenderSystem.setShaderColor(ghost.red(), ghost.green(), ghost.blue(), ghost.alpha());
                  super.render(boss, ghost.yaw(), partial, poses, buffers, 15728880);
               } finally {
                  RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
                  RenderSystem.disableBlend();
                  poses.popPose();
               }
            }
         } finally {
            PaimonGhostModelClient.endGhostRender();
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
         }

      }
   }

   /** GROID: the colour our scenes want him in (PaimonLook): soot and unseen as the ash gathers, coming apart as he dies. */
   @Override
   public Color getRenderColor(PaimonEntity boss, float partial, int light) {
      float[] c = PaimonLook.color(boss, partial);
      return c == null ? super.getRenderColor(boss, partial, light) : Color.ofRGBA(c[0], c[1], c[2], c[3]);
   }

   /** GROID: shapes of him in the ash, drawn about him in his own pose (PaimonLook). */
   private void renderAshShapes(PaimonEntity boss, float yaw, float partial, PoseStack poses, MultiBufferSource buffers, int light) {
      List<PaimonLook.Shape> shapes = PaimonLook.shapes(boss, partial);
      if (shapes.isEmpty() && boss.gemForm() && !boss.deathCutscene()) {   // his second shape in the fight: a shell of gem light about him, pulsing
         float t = boss.tickCount + partial, pulse = 0.5F + 0.5F * net.minecraft.util.Mth.sin(t * 0.18F);
         shapes = List.of(new PaimonLook.Shape(net.minecraft.world.phys.Vec3.ZERO, 0, 1.035F + 0.02F * pulse, 0.54F, 0.51F, 0.95F, 0.16F + 0.1F * pulse));   // gem dust's periwinkle
      }
      for (PaimonLook.Shape s : shapes) {
         if (s.a() <= 0.01F) continue;
         poses.pushPose();
         try {
            poses.translate(s.offset().x, s.offset().y, s.offset().z);
            poses.mulPose(com.mojang.math.Axis.YP.rotationDegrees(-s.yaw()));
            poses.scale(s.scale(), s.scale(), s.scale());
            PaimonLook.drawing(s);
            super.render(boss, yaw, partial, poses, buffers, light);
         } finally {
            PaimonLook.drawing(null);
            poses.popPose();
         }
      }
   }

   protected float getDeathMaxRotation(PaimonEntity boss) {
      return 0.0F;
   }

   public boolean shouldRender(PaimonEntity boss, Frustum frustum, double x, double y, double z) {
      return boss.distanceToSqr(x, y, z) < 16384.0D && frustum.isVisible(boss.getBoundingBox().inflate(4.2D, 1.5D, 4.2D));
   }
}
