package com.groid.cinematics.added.specialmobs.client.renderer.entity.species;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.groid.cinematics.added.specialmobs.client.renderer.entity.family.SpecialEndermanRenderer;
import com.groid.cinematics.added.specialmobs.entity.enderman.RunicEndermanEntity;
import net.minecraft.client.model.EndermanModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

public class RunicEndermanRenderer extends SpecialEndermanRenderer {
   public static final ResourceLocation BEAM_TEXTURE_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/end_crystal/end_crystal_beam.png");
   private static final RenderType BEAM = RenderType.entitySmoothCutout(BEAM_TEXTURE_LOCATION);

   public RunicEndermanRenderer(EntityRendererProvider.Context context) {
      super(context);
   }

   public void render(EnderMan entity, float rotation, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
      RunicEndermanEntity.BeamState beamState = ((RunicEndermanEntity)entity).getBeamState();
      if (beamState != RunicEndermanEntity.BeamState.OFF) {
         poseStack.pushPose();
         Vec3 beamVec = entity.getViewVector(partialTicks).scale(32.0D);
         Vec3 beamStartPos = entity.getEyePosition(partialTicks);
         Vec3 beamEndPos = beamStartPos.add(beamVec);
         HitResult blockRayTrace = entity.level().clip(new ClipContext(beamStartPos, beamEndPos, Block.COLLIDER, Fluid.NONE, entity));
         if (blockRayTrace.getType() != Type.MISS) {
            beamVec = blockRayTrace.getLocation().subtract(beamStartPos);
         }

         this.renderBeamAttack(beamState, entity.getEyeHeight(), (float)beamVec.x, (float)beamVec.y, (float)beamVec.z, partialTicks, entity.tickCount, poseStack, buffer, packedLight);
         poseStack.popPose();
      }

      super.render(entity, rotation, partialTicks, poseStack, buffer, packedLight);
   }

   protected boolean isBodyVisible(EnderMan entity) {
      RunicEndermanEntity.BeamState beamState = ((RunicEndermanEntity)entity).getBeamState();
      if (beamState != RunicEndermanEntity.BeamState.OFF) {
         float zRot = beamState == RunicEndermanEntity.BeamState.DAMAGING ? 0.25F : 0.6F;
         EndermanModel<EnderMan> model = (EndermanModel)this.getModel();
         model.leftArm.xRot = -0.6F;
         model.rightArm.xRot = -0.6F;
         model.leftArm.zRot = -zRot;
         model.rightArm.zRot = zRot;
      }

      return super.isBodyVisible(entity);
   }

   private void renderBeamAttack(RunicEndermanEntity.BeamState beamState, float offsetY, float dX, float dY, float dZ, float partialTicks, int tickCount, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
      poseStack.pushPose();
      float dH = Mth.sqrt(dX * dX + dZ * dZ);
      float length = Mth.sqrt(dX * dX + dY * dY + dZ * dZ);
      poseStack.translate(0.0D, (double)offsetY, 0.0D);
      poseStack.mulPose(Axis.YP.rotation((float)(-Math.atan2((double)dZ, (double)dX)) - ((float)Math.PI / 2F)));
      poseStack.mulPose(Axis.XP.rotation((float)(-Math.atan2((double)dH, (double)dY)) - ((float)Math.PI / 2F)));
      VertexConsumer vertexConsumer = buffer.getBuffer(BEAM);
      PoseStack.Pose lastPose = poseStack.last();
      Matrix4f pose = lastPose.pose();
      Matrix3f normal = lastPose.normal();
      int c1;
      int c2;
      float endScale;
      float v1;
      if (beamState == RunicEndermanEntity.BeamState.DAMAGING) {
         c1 = 0;
         c2 = 255;
         endScale = 1.0F;
         v1 = ((float)tickCount + partialTicks) * -0.01F;
      } else {
         c1 = 100;
         c2 = 100;
         endScale = 0.2F;
         v1 = ((float)tickCount + partialTicks) * 0.006F;
      }

      float v2 = length / 32.0F + v1;
      float u1 = 0.0F;
      float x1 = 0.0F;
      float y1 = 0.75F;
      int resolution = 8;

      for(int n = 1; n <= 8; ++n) {
         float u2 = (float)n / 8.0F;
         float angle = u2 * (float)Math.PI * 2.0F;
         float x2 = Mth.sin(angle) * 0.75F;
         float y2 = Mth.cos(angle) * 0.75F;
         vertexConsumer.vertex(pose, x1 * 0.2F, y1 * 0.2F, 0.0F).color(c1, c1, c1, 255).uv(u1, v1).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(packedLight).normal(normal, 0.0F, -1.0F, 0.0F).endVertex();
         vertexConsumer.vertex(pose, x1 * endScale, y1 * endScale, length).color(c2, 100, c2, 255).uv(u1, v2).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(packedLight).normal(normal, 0.0F, -1.0F, 0.0F).endVertex();
         vertexConsumer.vertex(pose, x2 * endScale, y2 * endScale, length).color(c2, 100, c2, 255).uv(u2, v2).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(packedLight).normal(normal, 0.0F, -1.0F, 0.0F).endVertex();
         vertexConsumer.vertex(pose, x2 * 0.2F, y2 * 0.2F, 0.0F).color(c1, c1, c1, 255).uv(u2, v1).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(packedLight).normal(normal, 0.0F, -1.0F, 0.0F).endVertex();
         x1 = x2;
         y1 = y2;
         u1 = u2;
      }

      poseStack.popPose();
   }
}
