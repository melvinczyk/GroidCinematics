package com.groid.cinematics.added.antarchy.client.renderer;

import com.groid.cinematics.added.antarchy.entity.SpitBugProjectileEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;

public class SpitBugProjectileRenderer extends EntityRenderer<SpitBugProjectileEntity> {
   private static final ResourceLocation PROJECTILE_TEXTURE = new ResourceLocation("textures/entity/enderdragon/dragon_fireball.png");

   public SpitBugProjectileRenderer(EntityRendererProvider.Context context) {
      super(context);
   }

   protected int getBlockLightLevel(SpitBugProjectileEntity entity, BlockPos pos) {
      return 15;
   }

   /** GROID: modelled now (docs/ANTARCHY_OVERHAUL.md): the entity keeps a spit_glob prop in flight and a spit_puddle where it lies; no flat sprite. */
   public void render(SpitBugProjectileEntity entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
      super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
   }

   public ResourceLocation getTextureLocation(SpitBugProjectileEntity entity) {
      return PROJECTILE_TEXTURE;
   }
}
