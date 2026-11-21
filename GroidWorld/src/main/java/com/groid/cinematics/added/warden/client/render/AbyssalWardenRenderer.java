package com.groid.cinematics.added.warden.client.render;

import com.groid.cinematics.added.warden.entity.AbyssalWarden;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

public class AbyssalWardenRenderer extends GeoEntityRenderer<AbyssalWarden> {
   private static final RenderType BEAM = RenderType.entityTranslucentEmissive(new ResourceLocation("groidcinematics", "textures/entity/wr/soul_beam.png"));

   public AbyssalWardenRenderer(EntityRendererProvider.Context context) {
      super(context, new DefaultedEntityGeoModel(new ResourceLocation("groidcinematics", "wr/abyssal_warden"), true));
      this.shadowRadius = 1.1F;
      this.addRenderLayer(new AutoGlowingGeoLayer(this));
   }

   protected float getDeathMaxRotation(AbyssalWarden animatable) {
      return 0.0F;
   }

   public void render(AbyssalWarden boss, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
      super.render(boss, entityYaw, partialTick, poseStack, buffer, packedLight);
      float len = boss.getBeamLength();
      if (len > 0.1F) {
         this.renderBeam(boss, len, partialTick, poseStack, buffer);
      }

   }

   private void renderBeam(AbyssalWarden boss, float len, float partialTick, PoseStack poseStack, MultiBufferSource buffer) {
      Vec3 dir = AbyssalWarden.beamDirection(boss.getBeamYaw(), boss.getBeamPitch());
      Vec3 up = Math.abs(dir.y) > 0.95D ? new Vec3(1.0D, 0.0D, 0.0D) : new Vec3(0.0D, 1.0D, 0.0D);
      Vec3 right = dir.cross(up).normalize();
      Vec3 up2 = right.cross(dir).normalize();
      Vec3 start = (new Vec3(0.0D, 2.2D, 0.0D)).add(dir.scale(0.8D));
      float time = ((float)boss.tickCount + partialTick) * 0.15F;
      float pulse = 1.0F + 0.12F * (float)Math.sin((double)(((float)boss.tickCount + partialTick) * 0.9F));
      poseStack.pushPose();
      PoseStack.Pose pose = poseStack.last();
      VertexConsumer vc = buffer.getBuffer(BEAM);
      tube(vc, pose.pose(), pose.normal(), start, dir, right, up2, len, 0.22F * pulse, time, 255, 255, 255, 255);
      tube(vc, pose.pose(), pose.normal(), start, dir, right, up2, len, 0.55F * pulse, time * 0.6F, 90, 230, 235, 120);
      poseStack.popPose();
   }

   private static void tube(VertexConsumer vc, Matrix4f m, Matrix3f n, Vec3 start, Vec3 dir, Vec3 right, Vec3 up, float len, float r, float scroll, int cr, int cg, int cb, int ca) {
      Vec3 end = start.add(dir.scale((double)len));
      Vec3[] corners = new Vec3[]{right.add(up), right.subtract(up), right.scale(-1.0D).subtract(up), right.scale(-1.0D).add(up)};

      for(int i = 0; i < 4; ++i) {
         Vec3 a = corners[i].scale((double)r);
         Vec3 b = corners[(i + 1) % 4].scale((double)r);
         Vec3 normal = a.add(b).normalize();
         float v0 = -scroll;
         float v1 = len * 0.5F - scroll;
         put(vc, m, n, start.add(a), 0.0F, v0, normal, cr, cg, cb, ca);
         put(vc, m, n, end.add(a), 0.0F, v1, normal, cr, cg, cb, ca);
         put(vc, m, n, end.add(b), 1.0F, v1, normal, cr, cg, cb, ca);
         put(vc, m, n, start.add(b), 1.0F, v0, normal, cr, cg, cb, ca);
      }

   }

   private static void put(VertexConsumer vc, Matrix4f m, Matrix3f n, Vec3 p, float u, float v, Vec3 normal, int r, int g, int b, int a) {
      vc.vertex(m, (float)p.x, (float)p.y, (float)p.z).color(r, g, b, a).uv(u, v).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(15728880).normal(n, (float)normal.x, (float)normal.y, (float)normal.z).endVertex();
   }

   public boolean shouldRender(AbyssalWarden boss, Frustum frustum, double x, double y, double z) {
      return boss.getBeamLength() > 0.1F || super.shouldRender(boss, frustum, x, y, z);
   }
}
