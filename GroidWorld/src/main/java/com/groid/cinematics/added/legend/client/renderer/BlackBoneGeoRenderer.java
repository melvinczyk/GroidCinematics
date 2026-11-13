package com.groid.cinematics.added.legend.client.renderer;

import com.groid.cinematics.added.legend.client.model.BlackBoneGeoModel;
import com.groid.cinematics.added.legend.entity.boss.BlackBoneEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

public class BlackBoneGeoRenderer extends GeoEntityRenderer<BlackBoneEntity> {
   private static final int LEAST_LIGHT = 7;
   private static final int SPAWN_HIDDEN_TICKS = 5;

   public BlackBoneGeoRenderer(EntityRendererProvider.Context context) {
      super(context, new BlackBoneGeoModel());
      this.shadowRadius = 0.9F;
      this.withScale(1.12F);
      this.addRenderLayer(new AutoGlowingGeoLayer(this));
   }

   public void render(BlackBoneEntity entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
      if (!entity.isInvisible() || !entity.isDeadOrDying()) {
         if (entity.tickCount >= 5) {
            int light = Math.max(LightTexture.block(packedLight), 7);
            super.render(entity, entityYaw, partialTick, poseStack, bufferSource, LightTexture.pack(light, LightTexture.sky(packedLight)));
         }
      }
   }
}
