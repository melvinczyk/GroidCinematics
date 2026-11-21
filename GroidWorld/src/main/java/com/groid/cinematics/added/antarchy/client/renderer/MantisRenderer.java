package com.groid.cinematics.added.antarchy.client.renderer;

import com.groid.cinematics.added.antarchy.client.model.MantisModel;
import com.groid.cinematics.added.antarchy.entity.MantisEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.core.object.Color;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class MantisRenderer extends GeoEntityRenderer<MantisEntity> {
   private static final ResourceLocation GLIMMER_TEXTURE = GlimmerEchoRendering.texture("mantis");

   public MantisRenderer(EntityRendererProvider.Context context) {
      super(context, new MantisModel());
      this.addRenderLayer(new com.groid.cinematics.added.beast.HuntWounds<>(this));   // GROID: the Hunt's wounds, where it was hurt
      this.shadowRadius = 1.0F;
      this.withScale(1.25F);
      this.addRenderLayer(new GlimmerEchoRendering.EmissiveLayer(this, GlimmerEchoRendering.emissiveTexture("mantis")));
   }

   public ResourceLocation getTextureLocation(MantisEntity animatable) {
      return GlimmerEchoRendering.textureLocation(animatable, GLIMMER_TEXTURE, super.getTextureLocation(animatable));
   }

   public RenderType getRenderType(MantisEntity animatable, ResourceLocation texture, @Nullable MultiBufferSource bufferSource, float partialTick) {
      return GlimmerEchoRendering.renderType(animatable, texture, super.getRenderType(animatable, texture, bufferSource, partialTick));
   }

   public Color getRenderColor(MantisEntity animatable, float partialTick, int packedLight) {
      return GlimmerEchoRendering.renderColor(animatable, super.getRenderColor(animatable, partialTick, packedLight));
   }
}
