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
   }

   public void render(PaimonEntity boss, float yaw, float partial, PoseStack poses, MultiBufferSource buffers, int light) {
      if (!boss.fireball()) {
         light = PaimonLook.light(boss, light);   // GROID: lit in our scenes
         super.render(boss, yaw, partial, poses, buffers, light);
         this.renderAshShapes(boss, yaw, partial, poses, buffers, light);   // GROID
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
      for (PaimonLook.Shape s : PaimonLook.shapes(boss, partial)) {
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
