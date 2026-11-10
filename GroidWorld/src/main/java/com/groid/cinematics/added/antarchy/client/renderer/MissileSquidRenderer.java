package com.groid.cinematics.added.antarchy.client.renderer;

import com.groid.cinematics.added.antarchy.client.model.MissileSquidModel;
import com.groid.cinematics.added.antarchy.entity.MissileSquidEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.core.object.Color;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class MissileSquidRenderer extends GeoEntityRenderer<MissileSquidEntity> {
   private static final ResourceLocation GLIMMER_TEXTURE = GlimmerEchoRendering.texture("missile_squid");

   public MissileSquidRenderer(EntityRendererProvider.Context context) {
      super(context, new MissileSquidModel());
      this.shadowRadius = 1.3F;
      this.addRenderLayer(new GlimmerEchoRendering.EmissiveLayer(this, GlimmerEchoRendering.emissiveTexture("missile_squid")));
   }

   public Vec3 getRenderOffset(MissileSquidEntity entity, float partialTick) {
      return new Vec3(0.0D, -2.0D, 0.0D);
   }

   public ResourceLocation getTextureLocation(MissileSquidEntity animatable) {
      return GlimmerEchoRendering.textureLocation(animatable, GLIMMER_TEXTURE, super.getTextureLocation(animatable));
   }

   public RenderType getRenderType(MissileSquidEntity animatable, ResourceLocation texture, @Nullable MultiBufferSource bufferSource, float partialTick) {
      return GlimmerEchoRendering.renderType(animatable, texture, super.getRenderType(animatable, texture, bufferSource, partialTick));
   }

   public Color getRenderColor(MissileSquidEntity animatable, float partialTick, int packedLight) {
      return GlimmerEchoRendering.renderColor(animatable, super.getRenderColor(animatable, partialTick, packedLight));
   }
}
