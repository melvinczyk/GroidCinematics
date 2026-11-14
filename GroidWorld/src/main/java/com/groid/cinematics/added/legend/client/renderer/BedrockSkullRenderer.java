package com.groid.cinematics.added.legend.client.renderer;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.WitherSkullRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.projectile.WitherSkull;

public class BedrockSkullRenderer extends WitherSkullRenderer {
   private static final ResourceLocation TEXTURE = new ResourceLocation("groidcinematics", "textures/lb/entity/bedrock_skull.png");
   private static final ResourceLocation TEXTURE_CHARGED = new ResourceLocation("groidcinematics", "textures/lb/entity/bedrock_skull_charged.png");

   public BedrockSkullRenderer(EntityRendererProvider.Context context) {
      super(context);
   }

   public ResourceLocation getTextureLocation(WitherSkull skull) {
      return skull.isDangerous() ? TEXTURE_CHARGED : TEXTURE;
   }
}
