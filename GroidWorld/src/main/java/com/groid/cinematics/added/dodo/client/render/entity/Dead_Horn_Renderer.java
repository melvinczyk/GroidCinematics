package com.groid.cinematics.added.dodo.client.render.entity;

import com.groid.cinematics.added.dodo.client.model.CMModelLayers;
import com.groid.cinematics.added.dodo.client.model.entity.Dead_Horn_Model;
import com.groid.cinematics.added.dodo.entity.InternalAnimationMonster.IABossMonsters.Dead_Horn_Entity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class Dead_Horn_Renderer extends MobRenderer<Dead_Horn_Entity, Dead_Horn_Model> {
   private final RandomSource rnd = RandomSource.create();
   private static final ResourceLocation DEAD_HORN_TEXTURES = new ResourceLocation("dodosmobs", "textures/entity/dead_horn.png");

   public Dead_Horn_Renderer(EntityRendererProvider.Context renderManagerIn) {
      super(renderManagerIn, new Dead_Horn_Model(renderManagerIn.bakeLayer(CMModelLayers.DEAD_HORN_MODEL)), 1.25F);
      this.addLayer(new DeadRiderLayer(this));
   }

   public ResourceLocation getTextureLocation(Dead_Horn_Entity entity) {
      return DEAD_HORN_TEXTURES;
   }

   protected float getFlipDegrees(Dead_Horn_Entity entity) {
      return 0.0F;
   }

   protected void scale(Dead_Horn_Entity entitylivingbaseIn, PoseStack matrixStackIn, float partialTickTime) {
      matrixStackIn.scale(1.0F, 1.0F, 1.0F);
   }
}
