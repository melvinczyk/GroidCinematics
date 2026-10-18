package com.groid.cinematics.compat.roaring.armor.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import com.groid.cinematics.compat.roaring.armor.RoaringArmor;
import com.groid.cinematics.gear.armor.GroidArmorItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

public class KaizoArmorLayer extends GeoRenderLayer<GroidArmorItem> {
   private static final int MAX_AFTERIMAGES = 6;
   private static final float ALPHA_START = 0.32F;
   private static final float LIFETIME_TICKS = 10.0F;
   private static final double MIN_MOVE_DISTANCE = 0.08D;
   private static final double Y_OFFSET = 0.02D;
   private static final float PULSE_SPEED = 3.5F;
   private static final float PULSE_INTENSITY = 0.1F;
   private static final float BRIGHTNESS_MIN = 0.85F;
   private static final float BRIGHTNESS_MAX_BONUS = 0.05F;
   private static final float SCALE_DECAY = 0.0F;
   private static final float SCALE_MIN = 0.8F;
   private static final float MIN_ALPHA_THRESHOLD = 0.02F;
   private static final Map<UUID, KaizoArmorLayer.TrailState> TRAILS = new HashMap();
   private static final ResourceLocation ARMOR_TEXTURE = new ResourceLocation("groidcinematics", "textures/models/armor/kaizo.png");
   private static final ResourceLocation EMISSIVE_TEXTURE = new ResourceLocation("groidcinematics", "textures/models/armor/kaizo_glow.png");
   private final RoaringArmorRenderer renderer;

   public KaizoArmorLayer(RoaringArmorRenderer renderer) {
      super(renderer);
      this.renderer = renderer;
   }

   public void render(PoseStack poseStack, GroidArmorItem animatable, BakedGeoModel bakedModel, RenderType renderType, MultiBufferSource bufferSource, VertexConsumer buffer, float partialTick, int packedLight, int packedOverlay) {
      this.renderGlow(poseStack, animatable, bakedModel, bufferSource, partialTick);
      if (true) {
         this.renderAfterImages(poseStack, animatable, bakedModel, bufferSource, partialTick, packedLight, packedOverlay);
      }

   }

   private void renderGlow(PoseStack poseStack, GroidArmorItem animatable, BakedGeoModel bakedModel, MultiBufferSource bufferSource, float partialTick) {
      this.renderer.setEdgeHaloOnly(false);
      this.renderer.setInnerSurfaceGlowOnly(true);

      try {
         RenderType glowType = RenderType.entityCutoutNoCullZOffset(EMISSIVE_TEXTURE);
         VertexConsumer glowBuffer = bufferSource.getBuffer(glowType);
         this.getRenderer().reRender(bakedModel, poseStack, bufferSource, animatable, glowType, glowBuffer, partialTick, 15728880, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
      } finally {
         this.renderer.setInnerSurfaceGlowOnly(false);
      }

      this.renderEdgeHalo(poseStack, animatable, bakedModel, bufferSource, partialTick);
   }

   private void renderEdgeHalo(PoseStack poseStack, GroidArmorItem animatable, BakedGeoModel bakedModel, MultiBufferSource bufferSource, float partialTick) {
      try {
         this.renderer.setEdgeHaloOnly(true);
         RenderType haloType = RenderType.entityTranslucentEmissive(EMISSIVE_TEXTURE);
         VertexConsumer haloBuffer = bufferSource.getBuffer(haloType);
         this.renderScaledGlow(poseStack, animatable, bakedModel, bufferSource, haloType, haloBuffer, partialTick, 1.004F, 1.0F);
         this.renderScaledGlow(poseStack, animatable, bakedModel, bufferSource, haloType, haloBuffer, partialTick, 1.018F, 0.92F);
         this.renderScaledGlow(poseStack, animatable, bakedModel, bufferSource, haloType, haloBuffer, partialTick, 1.04F, 0.62F);
         this.renderScaledGlow(poseStack, animatable, bakedModel, bufferSource, haloType, haloBuffer, partialTick, 1.075F, 0.36F);
         this.renderScaledGlow(poseStack, animatable, bakedModel, bufferSource, haloType, haloBuffer, partialTick, 1.12F, 0.18F);
      } finally {
         this.renderer.setEdgeHaloOnly(false);
      }

   }

   private void renderScaledGlow(PoseStack poseStack, GroidArmorItem animatable, BakedGeoModel bakedModel, MultiBufferSource bufferSource, RenderType renderType, VertexConsumer buffer, float partialTick, float scale, float alpha) {
      poseStack.pushPose();
      poseStack.scale(scale, scale, scale);
      this.getRenderer().reRender(bakedModel, poseStack, bufferSource, animatable, renderType, buffer, partialTick, 15728880, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, alpha);
      poseStack.popPose();
   }

   private void renderAfterImages(PoseStack poseStack, GroidArmorItem animatable, BakedGeoModel bakedModel, MultiBufferSource bufferSource, float partialTick, int packedLight, int packedOverlay) {
      if (Minecraft.getInstance().screen == null) {
         Entity entity = this.renderer.getArmorEntity();
         if (entity != null && hasFullRoaringKnightSet(entity)) {
            KaizoArmorLayer.TrailState trail = updateTrail(entity, partialTick);
            if (!trail.samples.isEmpty()) {
               Vec3 current = entity.getPosition(partialTick);
               RenderType trailType = RenderType.entityTranslucentEmissive(ARMOR_TEXTURE);
               VertexConsumer trailBuffer = bufferSource.getBuffer(trailType);
               int rendered = 0;

               for(KaizoArmorLayer.TrailSample sample : trail.samples) {
                  float age = Math.max(0.0F, (float)entity.tickCount + partialTick - (float)sample.tick);
                  float life = Mth.clamp(age / 10.0F, 0.0F, 1.0F);
                  float fade = 1.0F - life;
                  fade *= fade;
                  float alpha = 0.32F * fade;
                  if (!(alpha <= 0.02F)) {
                     float scale = Math.max(0.8F, 1.0F - 0.0F * (float)rendered);
                     float pulse = 0.85F + 0.1F * (float)Math.sin((double)((age + (float)rendered * 0.6F) * 3.5F));
                     float brightness = Math.min(1.0F, pulse + 0.05F);
                     float hue = Mth.frac((float)sample.tick * 0.035F + (float)rendered * 0.14F);
                     float[] rgb = hsv(hue, 0.82F, 1.0F);
                     float red = rgb[0] * brightness;
                     float green = rgb[1] * brightness;
                     float blue = rgb[2] * brightness;
                     Vec3 delta = toArmorLocalDelta(sample.position.subtract(current), entity, partialTick);
                     poseStack.pushPose();
                     poseStack.translate(delta.x, delta.y, delta.z);
                     poseStack.scale(scale, scale, scale);
                     this.getRenderer().reRender(bakedModel, poseStack, bufferSource, animatable, trailType, trailBuffer, partialTick, packedLight, packedOverlay, red, green, blue, alpha);
                     poseStack.popPose();
                     ++rendered;
                     if (rendered >= 6) {
                        break;
                     }
                  }
               }

            }
         } else {
            if (entity != null) {
               TRAILS.remove(entity.getUUID());
            }

         }
      }
   }

   private static KaizoArmorLayer.TrailState updateTrail(Entity entity, float partialTick) {
      KaizoArmorLayer.TrailState trail = (KaizoArmorLayer.TrailState)TRAILS.computeIfAbsent(entity.getUUID(), (ignored) -> new KaizoArmorLayer.TrailState());
      if (trail.lastTick == entity.tickCount) {
         return trail;
      } else {
         Vec3 current = entity.getPosition(partialTick);
         trail.samples.removeIf((sample) -> (float)(entity.tickCount - sample.tick) > 10.0F);
         if (trail.lastSpawnPosition == null) {
            trail.samples.addLast(new KaizoArmorLayer.TrailSample(current.add(0.0D, 0.02D, 0.0D), entity.tickCount));
            trail.lastSpawnPosition = current;
         } else if (current.distanceTo(trail.lastSpawnPosition) >= 0.08D) {
            trail.samples.addLast(new KaizoArmorLayer.TrailSample(current.add(0.0D, 0.02D, 0.0D), entity.tickCount));
            trail.lastSpawnPosition = current;

            while(trail.samples.size() > 6) {
               trail.samples.pollFirst();
            }
         }

         trail.lastTick = entity.tickCount;
         TRAILS.entrySet().removeIf((entry) -> ((KaizoArmorLayer.TrailState)entry.getValue()).lastTick + 80 < entity.tickCount);
         return trail;
      }
   }

   private static Vec3 toArmorLocalDelta(Vec3 worldDelta, Entity entity, float partialTick) {
      float bodyYaw = getBodyYaw(entity, partialTick);
      Vec3 horizontalDelta = worldDelta.yRot((bodyYaw - 180.0F) * ((float)Math.PI / 180F));
      Vec3 local = new Vec3(-horizontalDelta.x, -horizontalDelta.y, horizontalDelta.z);
      if (entity instanceof AbstractClientPlayer player) {
         if (player.isFallFlying()) {
            float flyingTicks = (float)player.getFallFlyingTicks() + partialTick;
            float flightFactor = Mth.clamp(flyingTicks * flyingTicks / 100.0F, 0.0F, 1.0F);
            float flightPitch = flightFactor * (-90.0F - player.getXRot());
            Vec3 flightSpace = (new Vec3(-local.x, -local.y, local.z)).xRot(flightPitch * ((float)Math.PI / 180F));
            Vec3 view = player.getViewVector(partialTick);
            Vec3 motion = player.getDeltaMovementLerped(partialTick);
            double motionHorizontal = motion.horizontalDistanceSqr();
            double viewHorizontal = view.horizontalDistanceSqr();
            if (motionHorizontal > 1.0E-7D && viewHorizontal > 1.0E-7D) {
               double cosine = (motion.x * view.x + motion.z * view.z) / Math.sqrt(motionHorizontal * viewHorizontal);
               cosine = Mth.clamp(cosine, -1.0D, 1.0D);
               double cross = motion.x * view.z - motion.z * view.x;
               float flightYaw = (float)(Math.signum(cross) * Math.acos(cosine));
               flightSpace = flightSpace.yRot(-flightYaw);
            }

            local = new Vec3(-flightSpace.x, -flightSpace.y, flightSpace.z);
         }
      }

      return local;
   }

   private static float getBodyYaw(Entity entity, float partialTick) {
      if (entity instanceof LivingEntity livingEntity) {
         return Mth.rotLerp(partialTick, livingEntity.yBodyRotO, livingEntity.yBodyRot);
      } else {
         return Mth.rotLerp(partialTick, entity.yRotO, entity.getYRot());
      }
   }

   private static boolean hasFullRoaringKnightSet(Entity entity) {
      if (!(entity instanceof LivingEntity livingEntity)) {
         return false;
      } else {
         return RoaringArmor.hasFullKaizoSet(livingEntity);
      }
   }

   private static float[] hsv(float hue, float saturation, float value) {
      float h = hue * 6.0F;
      int sector = (int)Math.floor((double)h);
      float f = h - (float)sector;
      float p = value * (1.0F - saturation);
      float q = value * (1.0F - saturation * f);
      float t = value * (1.0F - saturation * (1.0F - f));
      float[] var10000;
      switch (sector % 6) {
         case 0:
            var10000 = new float[]{value, t, p};
            break;
         case 1:
            var10000 = new float[]{q, value, p};
            break;
         case 2:
            var10000 = new float[]{p, value, t};
            break;
         case 3:
            var10000 = new float[]{p, q, value};
            break;
         case 4:
            var10000 = new float[]{t, p, value};
            break;
         default:
            var10000 = new float[]{value, p, q};
      }

      return var10000;
   }

   private static record TrailSample(Vec3 position, int tick) {
   }

   private static class TrailState {
      private final Deque<KaizoArmorLayer.TrailSample> samples = new ArrayDeque();
      private Vec3 lastSpawnPosition;
      private int lastTick = -1;
   }
}
