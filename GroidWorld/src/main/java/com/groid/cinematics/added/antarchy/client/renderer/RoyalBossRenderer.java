package com.groid.cinematics.added.antarchy.client.renderer;

import com.groid.cinematics.added.antarchy.client.model.RoyalBossModel;
import com.groid.cinematics.added.antarchy.effect.RoyalEffectHooks;
import com.groid.cinematics.added.antarchy.entity.royal.KingEntity;
import com.groid.cinematics.added.antarchy.entity.royal.QueenEntity;
import com.groid.cinematics.added.antarchy.entity.royal.RoyalBossEntity;
import com.groid.cinematics.added.antarchy.entity.royal.RoyalHead;
import com.groid.cinematics.added.antarchy.entity.royal.beam.RoyalBeamElement;
import com.groid.cinematics.added.antarchy.glimmerecho.GlimmerEchoes;
import com.groid.cinematics.added.antarchy.lib.beam.client.BeamRenderTypes;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.core.object.Color;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

public class RoyalBossRenderer extends GeoEntityRenderer<RoyalBossEntity> {
   private static final ResourceLocation QUEEN_PURPLE_BEAM_OUTER = new ResourceLocation("groidcinematics", "textures/antarchy/entity/queen/queen_purple_beam_outer.png");
   private static final ResourceLocation QUEEN_PURPLE_BEAM_INNER = new ResourceLocation("groidcinematics", "textures/antarchy/entity/queen/queen_purple_beam_inner.png");
   private static final ResourceLocation QUEEN_PURPLE_BEAM_END_1 = new ResourceLocation("groidcinematics", "textures/antarchy/entity/queen/queen_purple_beam_end_1.png");
   private static final ResourceLocation QUEEN_PURPLE_BEAM_END_2 = new ResourceLocation("groidcinematics", "textures/antarchy/entity/queen/queen_purple_beam_end_2.png");
   private static final ResourceLocation QUEEN_RED_BEAM_OUTER = new ResourceLocation("groidcinematics", "textures/antarchy/entity/queen/queen_red_beam_outer.png");
   private static final ResourceLocation QUEEN_RED_BEAM_INNER = new ResourceLocation("groidcinematics", "textures/antarchy/entity/queen/queen_red_beam_inner.png");
   private static final ResourceLocation QUEEN_RED_BEAM_END_1 = new ResourceLocation("groidcinematics", "textures/antarchy/entity/queen/queen_red_beam_end_1.png");
   private static final ResourceLocation QUEEN_RED_BEAM_END_2 = new ResourceLocation("groidcinematics", "textures/antarchy/entity/queen/queen_red_beam_end_2.png");
   private static final ResourceLocation QUEEN_BLACK_BEAM_OUTER = new ResourceLocation("groidcinematics", "textures/antarchy/entity/queen/queen_black_beam_outer.png");
   private static final ResourceLocation QUEEN_BLACK_BEAM_INNER = new ResourceLocation("groidcinematics", "textures/antarchy/entity/queen/queen_black_beam_inner.png");
   private static final ResourceLocation QUEEN_BLACK_BEAM_END_1 = new ResourceLocation("groidcinematics", "textures/antarchy/entity/queen/queen_black_beam_end_1.png");
   private static final ResourceLocation QUEEN_BLACK_BEAM_END_2 = new ResourceLocation("groidcinematics", "textures/antarchy/entity/queen/queen_black_beam_end_2.png");
   private static final ResourceLocation KING_FIRE_BEAM_OUTER = new ResourceLocation("groidcinematics", "textures/antarchy/entity/king/fire_beam_outer.png");
   private static final ResourceLocation KING_FIRE_BEAM_INNER = new ResourceLocation("groidcinematics", "textures/antarchy/entity/king/fire_beam_inner.png");
   private static final ResourceLocation KING_FIRE_BEAM_END_1 = new ResourceLocation("groidcinematics", "textures/antarchy/entity/king/fire_beam_end_1.png");
   private static final ResourceLocation KING_FIRE_BEAM_END_2 = new ResourceLocation("groidcinematics", "textures/antarchy/entity/king/fire_beam_end_2.png");
   private static final ResourceLocation KING_LIGHTNING_BEAM_OUTER = new ResourceLocation("groidcinematics", "textures/antarchy/entity/king/lightning_beam_outer.png");
   private static final ResourceLocation KING_LIGHTNING_BEAM_INNER = new ResourceLocation("groidcinematics", "textures/antarchy/entity/king/lightning_beam_inner.png");
   private static final ResourceLocation KING_LIGHTNING_BEAM_END_1 = new ResourceLocation("groidcinematics", "textures/antarchy/entity/king/lightning_beam_end_1.png");
   private static final ResourceLocation KING_LIGHTNING_BEAM_END_2 = new ResourceLocation("groidcinematics", "textures/antarchy/entity/king/lightning_beam_end_2.png");
   private static final ResourceLocation KING_ICE_BEAM_OUTER = new ResourceLocation("groidcinematics", "textures/antarchy/entity/king/ice_beam_outer.png");
   private static final ResourceLocation KING_ICE_BEAM_INNER = new ResourceLocation("groidcinematics", "textures/antarchy/entity/king/ice_beam_inner.png");
   private static final ResourceLocation KING_ICE_BEAM_END_1 = new ResourceLocation("groidcinematics", "textures/antarchy/entity/king/ice_beam_end_1.png");
   private static final ResourceLocation KING_ICE_BEAM_END_2 = new ResourceLocation("groidcinematics", "textures/antarchy/entity/king/ice_beam_end_2.png");
   private static final ResourceLocation GLIMMER_KING_TEXTURE = GlimmerEchoRendering.texture("king");
   private static final ResourceLocation GLIMMER_QUEEN_TEXTURE = GlimmerEchoRendering.texture("queen");
   private static final ResourceLocation[] GLIMMER_QUEEN_PURPLE_BEAM = glimmerBeam("queen_purple");
   private static final ResourceLocation[] GLIMMER_QUEEN_RED_BEAM = glimmerBeam("queen_red");
   private static final ResourceLocation[] GLIMMER_QUEEN_BLACK_BEAM = glimmerBeam("queen_black");
   private static final ResourceLocation[] GLIMMER_KING_FIRE_BEAM = glimmerBeam("king_fire");
   private static final ResourceLocation[] GLIMMER_KING_LIGHTNING_BEAM = glimmerBeam("king_lightning");
   private static final ResourceLocation[] GLIMMER_KING_ICE_BEAM = glimmerBeam("king_ice");
   private static final float GLIMMER_ALPHA = 0.78F;
   private static final Color NORMAL_RENDER_COLOR = Color.ofRGBA(255, 255, 255, 255);
   private static final int[] QUEEN_AFTERIMAGE_COLORS = new int[]{1728012143, 1308577120, 872364882, 536815940};
   private static final int[] KING_AFTERIMAGE_COLORS = new int[]{1728043366, 1308608845, 872396078, 536841236};
   private static final float BEAM_OUTER_RADIUS = 1.75F;
   private static final float BEAM_INNER_RADIUS = 1.5F;

   public RoyalBossRenderer(EntityRendererProvider.Context context) {
      super(context, new RoyalBossModel());
      this.shadowRadius = 8.0F;
      this.addRenderLayer(new RoyalBossRenderer.RoyalAfterimageLayer(this));
      this.addRenderLayer(new TemporalContractionGeoLayer(this));
      this.addRenderLayer(new RoyalBossRenderer.RoyalGlimmerEmissiveLayer(this));
   }

   private static ResourceLocation[] glimmerBeam(String name) {
      return new ResourceLocation[]{GlimmerEchoRendering.texture(name + "_beam_outer"), GlimmerEchoRendering.texture(name + "_beam_inner"), GlimmerEchoRendering.texture(name + "_beam_end_1"), GlimmerEchoRendering.texture(name + "_beam_end_2")};
   }

   public ResourceLocation getTextureLocation(RoyalBossEntity animatable) {
      return GlimmerEchoRendering.textureLocation(animatable, animatable instanceof QueenEntity ? GLIMMER_QUEEN_TEXTURE : GLIMMER_KING_TEXTURE, super.getTextureLocation(animatable));
   }

   public RenderType getRenderType(RoyalBossEntity animatable, ResourceLocation texture, @Nullable MultiBufferSource bufferSource, float partialTick) {
      return GlimmerEchoRendering.renderType(animatable, texture, RenderType.entityCutoutNoCull(texture));
   }

   public Color getRenderColor(RoyalBossEntity animatable, float partialTick, int packedLight) {
      boolean glimmer = GlimmerEchoes.isGlimmerEcho(animatable);
      if (!animatable.isRoyalAccelerated()) {
         return GlimmerEchoRendering.renderColor(animatable, NORMAL_RENDER_COLOR);
      } else {
         float pulse = 0.5F + 0.5F * (float)Math.sin((double)(((float)animatable.tickCount + partialTick) * 0.4F));
         int green = 60 + Math.round(60.0F * pulse);
         return glimmer ? Color.ofRGBA(1.0F, (float)green / 255.0F, (float)green / 255.0F, 0.78F) : Color.ofRGBA(255, green, green, 255);
      }
   }

   public void preRender(PoseStack poseStack, RoyalBossEntity animatable, BakedGeoModel model, @Nullable MultiBufferSource bufferSource, @Nullable VertexConsumer buffer, boolean isReRender, float partialTick, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
      super.preRender(poseStack, animatable, model, bufferSource, buffer, isReRender, partialTick, packedLight, packedOverlay, red, green, blue, alpha);
      if (!isReRender && !isReRender) {
         poseStack.scale(2.0F, 2.0F, 2.0F);
      }

      this.shadowRadius = 16.0F;
   }

   public void render(RoyalBossEntity entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
      super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);

      for(RoyalHead.Slot slot : RoyalHead.Slot.values()) {
         if (entity.isFiringRoyalBeam(slot) && entity.getRoyalBeamEndPosition(slot) != null) {
            this.renderBeam(entity, slot, partialTick, poseStack, bufferSource);
         }
      }

   }

   private void renderBeam(RoyalBossEntity entity, RoyalHead.Slot beamHead, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource) {
      Vec3 end = entity.getRoyalBeamEndPosition(beamHead);
      if (end != null) {
         double x = Mth.lerp((double)partialTick, entity.xo, entity.getX());
         double y = Mth.lerp((double)partialTick, entity.yo, entity.getY());
         double z = Mth.lerp((double)partialTick, entity.zo, entity.getZ());
         Vec3 trackedAnchor = ((RoyalBossModel)this.getGeoModel()).getTrackedBeamAnchor(beamHead);
         Vec3 start = (trackedAnchor != null ? trackedAnchor : entity.getRoyalBeamShootFrom(beamHead, partialTick)).subtract(x, y, z);
         Vec3 finish = end.subtract(x, y, z);
         Vec3 axis = finish.subtract(start);
         double length = axis.length();
         if (!(length < 0.05D)) {
            Vec3 dir = axis.scale(1.0D / length);
            ResourceLocation outer = QUEEN_PURPLE_BEAM_OUTER;
            ResourceLocation inner = QUEEN_PURPLE_BEAM_INNER;
            ResourceLocation endFirst = QUEEN_PURPLE_BEAM_END_1;
            ResourceLocation endSecond = QUEEN_PURPLE_BEAM_END_2;
            ResourceLocation[] glimmerBeam = GLIMMER_QUEEN_PURPLE_BEAM;
            if (entity instanceof KingEntity) {
               RoyalBeamElement kingElement = entity.getRoyalBeamElement(beamHead);
               ResourceLocation[] var10000;
               switch (kingElement) {
                  case FIRE:
                     var10000 = GLIMMER_KING_FIRE_BEAM;
                     break;
                  case ICE:
                     var10000 = GLIMMER_KING_ICE_BEAM;
                     break;
                  default:
                     var10000 = GLIMMER_KING_LIGHTNING_BEAM;
               }

               glimmerBeam = var10000;
               switch (kingElement) {
                  case FIRE:
                     outer = KING_FIRE_BEAM_OUTER;
                     inner = KING_FIRE_BEAM_INNER;
                     endFirst = KING_FIRE_BEAM_END_1;
                     endSecond = KING_FIRE_BEAM_END_2;
                     break;
                  case ICE:
                     outer = KING_ICE_BEAM_OUTER;
                     inner = KING_ICE_BEAM_INNER;
                     endFirst = KING_ICE_BEAM_END_1;
                     endSecond = KING_ICE_BEAM_END_2;
                     break;
                  case LIGHTNING:
                     outer = KING_LIGHTNING_BEAM_OUTER;
                     inner = KING_LIGHTNING_BEAM_INNER;
                     endFirst = KING_LIGHTNING_BEAM_END_1;
                     endSecond = KING_LIGHTNING_BEAM_END_2;
                  case GENERIC:
               }
            } else {
               RoyalBeamElement queenElement = entity.getRoyalBeamElement(beamHead);
               ResourceLocation[] var38;
               switch (queenElement) {
                  case QUEEN_RED:
                     var38 = GLIMMER_QUEEN_RED_BEAM;
                     break;
                  case QUEEN_BLACK:
                     var38 = GLIMMER_QUEEN_BLACK_BEAM;
                     break;
                  default:
                     var38 = GLIMMER_QUEEN_PURPLE_BEAM;
               }

               glimmerBeam = var38;
               switch (queenElement) {
                  case QUEEN_RED:
                     outer = QUEEN_RED_BEAM_OUTER;
                     inner = QUEEN_RED_BEAM_INNER;
                     endFirst = QUEEN_RED_BEAM_END_1;
                     endSecond = QUEEN_RED_BEAM_END_2;
                     break;
                  case QUEEN_BLACK:
                     outer = QUEEN_BLACK_BEAM_OUTER;
                     inner = QUEEN_BLACK_BEAM_INNER;
                     endFirst = QUEEN_BLACK_BEAM_END_1;
                     endSecond = QUEEN_BLACK_BEAM_END_2;
               }
            }

            if (GlimmerEchoes.isGlimmerEcho(entity)) {
               outer = glimmerBeam[0];
               inner = glimmerBeam[1];
               endFirst = glimmerBeam[2];
               endSecond = glimmerBeam[3];
            }

            float time = (float)entity.tickCount + partialTick;
            float outerV = -time * 0.25F;
            float innerV = -time * 0.25F * 0.5F;
            float yaw = (float)Math.atan2(dir.z, dir.x);
            float pitch = (float)Math.acos(dir.y);
            poseStack.pushPose();
            poseStack.translate(start.x, start.y, start.z);
            poseStack.mulPose(Axis.YP.rotation((float)((Math.PI / 2D) - (double)yaw)));
            poseStack.mulPose(Axis.XP.rotation((float)((-Math.PI / 2D) + (double)pitch)));
            poseStack.mulPose(Axis.ZP.rotationDegrees(45.0F));
            Matrix4f pose = poseStack.last().pose();
            VertexConsumer innerBuffer = bufferSource.getBuffer(BeamRenderTypes.beam(inner));
            drawLocalBeam(innerBuffer, pose, length, 1.5F, 4, innerV, 0.5F);
            VertexConsumer outerBuffer = bufferSource.getBuffer(BeamRenderTypes.beam(outer));
            drawLocalBeam(outerBuffer, pose, length, 1.75F, 8, outerV, 0.15F);
            ResourceLocation endTexture = entity.tickCount / 2 % 2 == 0 ? endFirst : endSecond;
            VertexConsumer endBuffer = bufferSource.getBuffer(BeamRenderTypes.beam(endTexture));
            drawBeamImpact(endBuffer, pose, (float)length - 1.5F, 1.5F);
            poseStack.popPose();
         }
      }
   }

   private static void drawLocalBeam(VertexConsumer vertices, Matrix4f pose, double length, float radius, int sections, float scroll, float uvLengthScale) {
      float endV = scroll + (float)length * uvLengthScale;
      float previousX = -radius;
      float previousY = 0.0F;
      float previousU = 0.0F;

      for(int i = 0; i <= sections; ++i) {
         float angle = (float)(Math.PI + (Math.PI * 2D) * (double)i / (double)sections);
         float currentX = Mth.cos(angle) * radius;
         float currentY = Mth.sin(angle) * radius;
         Vec3 previousStart = new Vec3((double)previousX * 0.55D, (double)previousY * 0.55D, 0.0D);
         Vec3 previousEnd = new Vec3((double)previousX, (double)previousY, length);
         Vec3 currentEnd = new Vec3((double)currentX, (double)currentY, length);
         Vec3 currentStart = new Vec3((double)currentX * 0.55D, (double)currentY * 0.55D, 0.0D);
         emitBeamQuad(vertices, pose, previousStart, previousEnd, currentEnd, currentStart, previousU, scroll, (float)i + 1.0F, endV, 255);
         previousX = currentX;
         previousY = currentY;
         previousU = (float)i + 1.0F;
      }

   }

   private static void emitBeamQuad(VertexConsumer vertices, Matrix4f pose, Vec3 a, Vec3 b, Vec3 c, Vec3 d, float minU, float minV, float maxU, float maxV, int endAlpha) {
      beamVertex(vertices, pose, a, minU, minV, 255);
      beamVertex(vertices, pose, b, maxU, minV, endAlpha);
      beamVertex(vertices, pose, c, maxU, maxV, endAlpha);
      beamVertex(vertices, pose, d, minU, maxV, 255);
   }

   static void drawBeamImpact(VertexConsumer vertices, Matrix4f pose, float z, float size) {
      PoseStack endpoint = new PoseStack();
      endpoint.last().pose().set(pose);
      endpoint.translate(0.0D, 0.0D, (double)z);
      endpoint.mulPose(Axis.ZP.rotationDegrees(45.0F));
      endpoint.mulPose(Axis.XP.rotationDegrees(90.0F));
      endpoint.scale(size / 16.0F, size / 16.0F, size / 16.0F);
      endpoint.translate(0.0D, 24.0D, 0.0D);
      Matrix4f modelPose = endpoint.last().pose();
      emitQuadUv(vertices, modelPose, new Vec3(-11.0D, 0.0D, -11.0D), new Vec3(11.0D, 0.0D, -11.0D), new Vec3(11.0D, 0.0D, 11.0D), new Vec3(-11.0D, 0.0D, 11.0D), 0.0F, 0.0F, 0.171875F, 0.171875F);
      endpoint.pushPose();
      endpoint.translate(0.0D, 0.0D, -11.0D);
      endpoint.mulPose(Axis.XP.rotation(0.3927F));
      drawModelPlane(vertices, endpoint.last().pose(), -12, -24, 0, 24, 24, 3, 38);
      endpoint.popPose();
      endpoint.pushPose();
      endpoint.translate(0.0D, 0.0D, -11.0D);
      endpoint.mulPose(Axis.XP.rotation(0.7854F));
      drawModelPlane(vertices, endpoint.last().pose(), -15, -16, 0, 30, 16, 0, 22);
      endpoint.popPose();
      endpoint.pushPose();
      endpoint.translate(0.0D, 0.0D, 11.0D);
      endpoint.mulPose(Axis.XP.rotation(-0.3927F));
      drawModelPlane(vertices, endpoint.last().pose(), -12, -24, 0, 24, 24, 3, 38);
      endpoint.popPose();
      endpoint.pushPose();
      endpoint.translate(0.0D, 0.0D, 11.0D);
      endpoint.mulPose(Axis.XP.rotation(-0.7854F));
      drawModelPlane(vertices, endpoint.last().pose(), -15, -16, 0, 30, 16, 0, 22);
      endpoint.popPose();
      endpoint.pushPose();
      endpoint.translate(11.0D, 0.0D, 0.0D);
      endpoint.mulPose(Axis.ZP.rotation(0.3927F));
      drawModelPlane(vertices, endpoint.last().pose(), 0, -24, -13, 24, 24, 3, 14);
      endpoint.popPose();
      endpoint.pushPose();
      endpoint.translate(11.0D, 0.0D, 0.0D);
      endpoint.mulPose(Axis.ZP.rotation(0.7854F));
      drawModelPlane(vertices, endpoint.last().pose(), 0, -16, -15, 16, 30, 0, -8);
      endpoint.popPose();
      endpoint.pushPose();
      endpoint.translate(-11.0D, 0.0D, 0.0D);
      endpoint.mulPose(Axis.ZP.rotation(-0.3927F));
      drawModelPlane(vertices, endpoint.last().pose(), 0, -24, -12, 24, 24, 3, 14);
      endpoint.popPose();
      endpoint.pushPose();
      endpoint.translate(-11.0D, 0.0D, 0.0D);
      endpoint.mulPose(Axis.ZP.rotation(-0.7854F));
      drawModelPlane(vertices, endpoint.last().pose(), 0, -16, -15, 16, 30, 0, -8);
      endpoint.popPose();
   }

   private static void drawModelPlane(VertexConsumer vertices, Matrix4f pose, int x, int y, int z, int width, int height, int u, int v) {
      emitQuadUv(vertices, pose, new Vec3((double)(x + width), (double)y, (double)z), new Vec3((double)x, (double)y, (double)z), new Vec3((double)x, (double)(y + height), (double)z), new Vec3((double)(x + width), (double)(y + height), (double)z), (float)(u + width) / 128.0F, (float)v / 128.0F, (float)u / 128.0F, (float)(v + height) / 128.0F);
   }

   private static void emitQuadUv(VertexConsumer vertices, Matrix4f pose, Vec3 a, Vec3 b, Vec3 c, Vec3 d, float minU, float minV, float maxU, float maxV) {
      vertex(vertices, pose, a, minU, minV);
      vertex(vertices, pose, b, maxU, minV);
      vertex(vertices, pose, c, maxU, maxV);
      vertex(vertices, pose, d, minU, maxV);
   }

   private static void vertex(VertexConsumer vertices, Matrix4f pose, Vec3 pos, float u, float v) {
      vertices.vertex(pose, (float)pos.x, (float)pos.y, (float)pos.z).color(1.0F, 1.0F, 1.0F, 1.0F).uv(u, v).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(240).normal(0.0F, 1.0F, 0.0F).endVertex();
   }

   private static void beamVertex(VertexConsumer vertices, Matrix4f pose, Vec3 pos, float u, float v, int alpha) {
      vertices.vertex(pose, (float)pos.x, (float)pos.y, (float)pos.z).color(1.0F, 1.0F, 1.0F, (float)alpha / 255.0F).uv(u, v).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(240).normal(0.0F, -1.0F, 0.0F).endVertex();
   }

   private static final class RoyalAfterimageLayer extends GeoRenderLayer<RoyalBossEntity> {
      private RoyalAfterimageLayer(RoyalBossRenderer renderer) {
         super(renderer);
      }

      public void render(PoseStack poseStack, RoyalBossEntity animatable, BakedGeoModel bakedModel, @Nullable RenderType renderType, MultiBufferSource bufferSource, @Nullable VertexConsumer buffer, float partialTick, int packedLight, int packedOverlay) {
         if (animatable.isRoyalAccelerated() || RoyalEffectHooks.contractedHolder() != null && animatable.hasEffect(RoyalEffectHooks.contractedHolder())) {
            Vec3 movement = animatable.getDeltaMovement();
            if (!(movement.lengthSqr() < 1.0E-5D)) {
               RenderType afterimageType = RenderType.entityTranslucent(this.getRenderer().getTextureLocation(animatable));
               VertexConsumer afterimageBuffer = bufferSource.getBuffer(afterimageType);
               int[] colors = animatable instanceof QueenEntity ? RoyalBossRenderer.QUEEN_AFTERIMAGE_COLORS : RoyalBossRenderer.KING_AFTERIMAGE_COLORS;

               for(int i = colors.length - 1; i >= 0; --i) {
                  poseStack.pushPose();
                  Vec3 offset = movement.scale((double)(-(i + 1)) * 3.0D / 2.0D);
                  poseStack.translate(offset.x, offset.y, offset.z);
                  this.getRenderer().reRender(bakedModel, poseStack, bufferSource, animatable, afterimageType, afterimageBuffer, partialTick, 15728880, OverlayTexture.NO_OVERLAY, (float)(colors[i] >> 16 & 255) / 255.0F, (float)(colors[i] >> 8 & 255) / 255.0F, (float)(colors[i] & 255) / 255.0F, (float)(colors[i] >>> 24 & 255) / 255.0F);
                  poseStack.popPose();
               }

            }
         }
      }
   }

   private static final class RoyalGlimmerEmissiveLayer extends GeoRenderLayer<RoyalBossEntity> {
      private final GlimmerEchoRendering.EmissiveLayer<RoyalBossEntity> king;
      private final GlimmerEchoRendering.EmissiveLayer<RoyalBossEntity> queen;

      private RoyalGlimmerEmissiveLayer(RoyalBossRenderer renderer) {
         super(renderer);
         this.king = new GlimmerEchoRendering.EmissiveLayer(renderer, GlimmerEchoRendering.emissiveTexture("king"));
         this.queen = new GlimmerEchoRendering.EmissiveLayer(renderer, GlimmerEchoRendering.emissiveTexture("queen"));
      }

      public void render(PoseStack poseStack, RoyalBossEntity animatable, BakedGeoModel bakedModel, @Nullable RenderType renderType, MultiBufferSource bufferSource, @Nullable VertexConsumer buffer, float partialTick, int packedLight, int packedOverlay) {
         (animatable instanceof QueenEntity ? this.queen : this.king).render(poseStack, animatable, bakedModel, renderType, bufferSource, buffer, partialTick, packedLight, packedOverlay);
      }
   }
}
