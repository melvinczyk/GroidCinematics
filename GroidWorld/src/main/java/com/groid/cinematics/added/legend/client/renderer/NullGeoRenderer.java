package com.groid.cinematics.added.legend.client.renderer;

import com.groid.cinematics.added.legend.client.model.NullGeoModel;
import com.groid.cinematics.added.legend.entity.boss.NullEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

public class NullGeoRenderer extends GeoEntityRenderer<NullEntity> {
   public NullGeoRenderer(EntityRendererProvider.Context context) {
      super(context, new NullGeoModel());
      this.shadowRadius = 0.5F;
      this.addRenderLayer(new AutoGlowingGeoLayer(this));
   }

   public void render(NullEntity entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
      if (!entity.isInvisible()) {
         super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
      }
   }
}
