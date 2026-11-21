package com.groid.cinematics.added.antarchy.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import javax.annotation.Nullable;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.core.object.Color;
import software.bernie.geckolib.renderer.GeoRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

/** GROID: the glimmer variants' look; nothing is a glimmer echo here (GlimmerEchoes), so every entity renders as normal and the emissive layer draws nothing. */
public final class GlimmerEchoRendering {
   private GlimmerEchoRendering() {
   }

   public static ResourceLocation texture(String name) {
      return new ResourceLocation("groidcinematics", "textures/antarchy/entity/" + name + ".png");
   }

   public static ResourceLocation emissiveTexture(String name) {
      return texture(name);
   }

   public static ResourceLocation textureLocation(Entity entity, ResourceLocation glimmer, ResourceLocation normal) {
      return normal;
   }

   public static RenderType renderType(Entity entity, ResourceLocation texture, RenderType normal) {
      return normal;
   }

   public static Color renderColor(Entity entity, Color normal) {
      return normal;
   }

   public static final class EmissiveLayer<T extends Entity & GeoAnimatable> extends GeoRenderLayer<T> {
      public EmissiveLayer(GeoRenderer<T> renderer, ResourceLocation emissiveTexture) {
         super(renderer);
      }

      public void render(PoseStack poseStack, T animatable, BakedGeoModel bakedModel, @Nullable RenderType renderType, MultiBufferSource bufferSource, @Nullable VertexConsumer buffer, float partialTick, int packedLight, int packedOverlay) {
      }
   }
}
