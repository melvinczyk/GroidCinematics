package com.groid.cinematics.added.specialmobs.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.groid.cinematics.added.specialmobs.entity.creeper._SpecialCreeperEntity;
import com.groid.cinematics.added.specialmobs.util.References;
import net.minecraft.client.model.CreeperModel;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EnergySwirlLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.Creeper;

public class SpecialCreeperChargeLayer<T extends HierarchicalModel<Creeper>> extends EnergySwirlLayer<Creeper, T> {
   private static final ResourceLocation[] CHARGED = new ResourceLocation[]{References.getEntityTexture("creeper", "creeper_armor"), References.getEntityTexture("creeper", "super_charged")};
   private final CreeperModel<Creeper> model;

   public SpecialCreeperChargeLayer(RenderLayerParent<Creeper, T> renderer, EntityModelSet modelSet) {
      super(renderer);
      this.model = new CreeperModel(modelSet.bakeLayer(ModelLayers.CREEPER_ARMOR));
   }

   public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Creeper creeper, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
      if (creeper.isPowered() || ((_SpecialCreeperEntity)creeper).isSupercharged()) {
         float tickAndPartial = (float)creeper.tickCount + partialTicks;
         float textureOffset = tickAndPartial * 0.01F;
         this.model.prepareMobModel(creeper, limbSwing, limbSwingAmount, partialTicks);
         ((HierarchicalModel)this.getParentModel()).copyPropertiesTo(this.model);
         VertexConsumer vertexConsumer = buffer.getBuffer(RenderType.energySwirl(this.getTextureLocation(creeper), textureOffset, textureOffset));
         this.model.setupAnim(creeper, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
         this.model.renderToBuffer(poseStack, vertexConsumer, packedLight, OverlayTexture.NO_OVERLAY, 0.5F, 0.5F, 0.5F, 1.0F);
      }

   }

   protected ResourceLocation getTextureLocation(Creeper creeper) {
      return ((_SpecialCreeperEntity)creeper).isSupercharged() ? CHARGED[1] : CHARGED[0];
   }

   protected float xOffset(float f) {
      return f * 0.01F;
   }

   protected ResourceLocation getTextureLocation() {
      return CHARGED[0];
   }

   protected EntityModel<Creeper> model() {
      return this.model;
   }
}
