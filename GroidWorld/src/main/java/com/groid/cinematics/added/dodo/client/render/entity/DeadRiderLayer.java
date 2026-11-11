package com.groid.cinematics.added.dodo.client.render.entity;

import com.groid.cinematics.added.dodo.client.model.entity.Dead_Horn_Model;
import com.groid.cinematics.added.dodo.entity.InternalAnimationMonster.IABossMonsters.Dead_Horn_Entity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector4f;

public class DeadRiderLayer extends RenderLayer<Dead_Horn_Entity, Dead_Horn_Model> {
   public DeadRiderLayer(Dead_Horn_Renderer render) {
      super(render);
   }

   public void render(PoseStack poseStack, MultiBufferSource bufferIn, int packedLightIn, Dead_Horn_Entity entity, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
      float bodyYaw = entity.yBodyRotO + (entity.yBodyRot - entity.yBodyRotO) * partialTicks;
      if (entity.isVehicle()) {
         Vec3 offset = new Vec3(0.0D, 0.0D, 0.0D);
         Vec3 ridePos = this.getRiderPosition(offset);

         for(Entity passenger : entity.getPassengers()) {
            if (passenger != Minecraft.getInstance().player || !Minecraft.getInstance().options.getCameraType().isFirstPerson()) {
               poseStack.pushPose();
               poseStack.translate(ridePos.x, ridePos.y - (double)0.65F + (double)passenger.getBbHeight(), ridePos.z);
               poseStack.mulPose(Axis.XN.rotationDegrees(180.0F));
               poseStack.mulPose(Axis.YN.rotationDegrees(360.0F - bodyYaw));
               com.groid.cinematics.added.dodo.DodoClient.releaseRenderingEntity(passenger.getUUID());
               renderPassenger(passenger, 0.0D, 0.0D, 0.0D, 0.0F, partialTicks, poseStack, bufferIn, packedLightIn);
               com.groid.cinematics.added.dodo.DodoClient.blockRenderingEntity(passenger.getUUID());
               poseStack.popPose();
            }
         }
      }

   }

   public Vec3 getRiderPosition(Vec3 offsetIn) {
      PoseStack translationStack = new PoseStack();
      translationStack.pushPose();
      ((Dead_Horn_Model)this.getParentModel()).translateToHead(translationStack);
      Vector4f armOffsetVec = new Vector4f((float)offsetIn.x, (float)offsetIn.y, (float)offsetIn.z, 1.0F);
      armOffsetVec.mul(translationStack.last().pose());
      Vec3 vec3 = new Vec3((double)armOffsetVec.x(), (double)armOffsetVec.y(), (double)armOffsetVec.z());
      translationStack.popPose();
      return vec3;
   }

   public static <E extends Entity> void renderPassenger(E entityIn, double x, double y, double z, float yaw, float partialTicks, PoseStack matrixStack, MultiBufferSource bufferIn, int packedLight) {
      EntityRenderer<? super E> render = null;
      EntityRenderDispatcher manager = Minecraft.getInstance().getEntityRenderDispatcher();

      try {
         render = manager.getRenderer(entityIn);
         if (render != null) {
            try {
               render.render(entityIn, yaw, partialTicks, matrixStack, bufferIn, packedLight);
            } catch (Throwable var18) {
               throw new ReportedException(CrashReport.forThrowable(var18, "Rendering entity in world"));
            }
         }

      } catch (Throwable var19) {
         CrashReport crashreport = CrashReport.forThrowable(var19, "Rendering entity in world");
         CrashReportCategory crashreportcategory = crashreport.addCategory("Entity being rendered");
         entityIn.fillCrashReportCategory(crashreportcategory);
         CrashReportCategory crashreportcategory1 = crashreport.addCategory("Renderer details");
         crashreportcategory1.setDetail("Assigned renderer", render);
         crashreportcategory1.setDetail("Rotation", yaw);
         crashreportcategory1.setDetail("Delta", partialTicks);
         throw new ReportedException(crashreport);
      }
   }
}
