package com.groid.cinematics.added.monsterexpansion.entity.client;

import com.groid.cinematics.added.monsterexpansion.MonsterExpansion;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Pose;
import com.groid.cinematics.added.monsterexpansion.entity.custom.SkrytheEntity;
import com.groid.cinematics.added.monsterexpansion.entity.layers.MonsterModelLayers;
import org.jetbrains.annotations.Nullable;

public class SkrytheRenderer extends MobRenderer<SkrytheEntity, SkrytheModel<SkrytheEntity>> {
   private static final ResourceLocation BASE_TEXTURE = MonsterExpansion.id("textures/entity/skrythe.png");
   private static final ResourceLocation ENRAGED_TEXTURE = MonsterExpansion.id("textures/entity/skrythe_enraged.png");

   public SkrytheRenderer(EntityRendererProvider.Context pContext) {
      super(pContext, new SkrytheModel(pContext.bakeLayer(MonsterModelLayers.SKRYTHE_LAYER)), 2.0F);
      this.addLayer(new SkrytheEnrageLayer(this));
      this.addLayer(new SkrytheTailCutLayer(this));
   }

   protected @Nullable RenderType getRenderType(SkrytheEntity pLivingEntity, boolean pBodyVisible, boolean pTranslucent, boolean pGlowing) {
      return super.getRenderType(pLivingEntity, pBodyVisible, pTranslucent, pGlowing);
   }

   public ResourceLocation getTextureLocation(SkrytheEntity skrytheEntity) {
      return BASE_TEXTURE;
   }

   protected void setupRotations(SkrytheEntity pEntityLiving, PoseStack pPoseStack, float pAgeInTicks, float pRotationYaw, float pPartialTicks) {
      if (this.isShaking(pEntityLiving)) {
         pRotationYaw += (float)(Math.cos((double)pEntityLiving.tickCount * 3.25D) * 3.141592653589793D * 0.4000000059604645D);
      }

      if (!pEntityLiving.hasPose(Pose.SLEEPING)) {
         pPoseStack.mulPose(Axis.YP.rotationDegrees(180.0F - pRotationYaw));
      }

      if (pEntityLiving.isAutoSpinAttack()) {
         pPoseStack.mulPose(Axis.XP.rotationDegrees(-90.0F - pEntityLiving.getXRot()));
         pPoseStack.mulPose(Axis.YP.rotationDegrees(((float)pEntityLiving.tickCount + pPartialTicks) * -75.0F));
      } else if (pEntityLiving.hasPose(Pose.SLEEPING)) {
         Direction direction = pEntityLiving.getBedOrientation();
         float f1 = direction != null ? sleepDirectionToRotation(direction) : pRotationYaw;
         pPoseStack.mulPose(Axis.YP.rotationDegrees(f1));
         pPoseStack.mulPose(Axis.ZP.rotationDegrees(this.getFlipDegrees(pEntityLiving)));
         pPoseStack.mulPose(Axis.YP.rotationDegrees(270.0F));
      } else if (isEntityUpsideDown(pEntityLiving)) {
         pPoseStack.translate(0.0F, pEntityLiving.getBbHeight() + 0.1F, 0.0F);
         pPoseStack.mulPose(Axis.ZP.rotationDegrees(180.0F));
      }

   }

   private static float sleepDirectionToRotation(Direction pDirection) {
      float var10000;
      switch (pDirection) {
         case SOUTH:
            var10000 = 90.0F;
            break;
         case WEST:
            var10000 = 0.0F;
            break;
         case NORTH:
            var10000 = 270.0F;
            break;
         case EAST:
            var10000 = 180.0F;
            break;
         default:
            var10000 = 0.0F;
      }

      return var10000;
   }

   protected void scale(SkrytheEntity entity, PoseStack pPoseStack, float partialTickTime) {
      float s = entity.getEntityScale();
      pPoseStack.scale(s, s, s);
   }
}
