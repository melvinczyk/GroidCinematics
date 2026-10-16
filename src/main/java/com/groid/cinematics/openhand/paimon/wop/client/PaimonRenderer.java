// Ported 1:1 from "Cult of Azazel: Wrath of Paimon" by wal_bos (MIT, see NOTICE-paimon.txt); decompiled and remapped to official names. Changes are marked GROID.
package com.groid.cinematics.openhand.paimon.wop.client;

import com.groid.cinematics.openhand.paimon.wop.client.fx.PaimonGhostModelClient;
import com.groid.cinematics.openhand.paimon.wop.client.ui.PaimonDialogueClient;
import com.groid.cinematics.openhand.paimon.wop.entity.PaimonEntity;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public final class PaimonRenderer extends GeoEntityRenderer<PaimonEntity> {
   public PaimonRenderer(EntityRendererProvider.Context context) {
      super(context, new PaimonModel());
      this.withScale(1.75F);
      this.shadowRadius = 0.65F;
   }

   public void render(PaimonEntity boss, float yaw, float partial, PoseStack poses, MultiBufferSource buffers, int light) {
      if (!boss.fireball()) {
         super.render(boss, yaw, partial, poses, buffers, light);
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

   protected float getDeathMaxRotation(PaimonEntity boss) {
      return 0.0F;
   }

   public boolean shouldRender(PaimonEntity boss, Frustum frustum, double x, double y, double z) {
      return boss.distanceToSqr(x, y, z) < 16384.0D && frustum.isVisible(boss.getBoundingBox().inflate(4.2D, 1.5D, 4.2D));
   }
}
