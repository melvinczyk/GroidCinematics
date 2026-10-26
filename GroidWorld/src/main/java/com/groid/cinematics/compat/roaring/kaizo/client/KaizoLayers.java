package com.groid.cinematics.compat.roaring.kaizo.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.mcreator.roaring.entity.RoaringKnightEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** The second phase's layers on the Roaring Knight's renderer: the blue glow, the rainbow trail, the two doubles of the Rapid Cut. */
public final class KaizoLayers {
   static final ResourceLocation BLUE_EMISSIVE = new ResourceLocation("roaring", "textures/entities/kaizo_knight_emissive.png");

   private KaizoLayers() {
   }

   /** Whether the Rapid Cut is on: the Knight itself is not drawn, its two doubles are. */
   public static boolean hidesKnight(RoaringKnightEntity entity) {
      return rapid(entity);
   }

   /** The first phase's layers show only in the first; the second phase's (and its trail) only in the second. */
   public static void install(GeoEntityRenderer<RoaringKnightEntity> renderer) {
      List<GeoRenderLayer<RoaringKnightEntity>> first = new ArrayList<>(renderer.getRenderLayers());
      renderer.getRenderLayers().clear();
      for (GeoRenderLayer<RoaringKnightEntity> layer : first) {
         renderer.addRenderLayer(new Gate(layer, false));
      }
      renderer.addRenderLayer(new Gate(new RainbowAfterImageLayer(renderer), true));
      renderer.addRenderLayer(new Gate(new BlueEmissiveLayer(renderer), true));
      renderer.addRenderLayer(new Gate(new WhiteGlowLayer(renderer), true));
      renderer.addRenderLayer(new Gate(new RapidCloneLayer(renderer), true));
   }

   /** The Rapid Cut leans into its blows (the Knight in its second phase), and the parry holds a hand up. */
   public static void pose(RoaringKnightEntity entity, BakedGeoModel model, float partialTick) {
      KaizoClient.View v = KaizoClient.view(entity);
      if (v == null || !v.phaseTwo()) {
         return;
      }
      if (v.rapidVisualActive()) {
         float time = v.rapidAnimationTime(partialTick);
         float sweep = (float) Math.sin((double) (time * 0.42F));
         float recoil = (float) Math.sin((double) (time * 0.84F));
         add(model, "all", recoil * 0.045F, sweep * 0.22F, sweep * 0.08F);
         add(model, "body", -recoil * 0.08F, sweep * 0.12F, -sweep * 0.05F);
         add(model, "right_arm", -0.28F - recoil * 0.34F, 0.0F, sweep * 0.18F);
         add(model, "left_arm", -0.18F + recoil * 0.24F, 0.0F, -sweep * 0.15F);
         add(model, "right_leg", recoil * 0.12F, 0.0F, -sweep * 0.04F);
         add(model, "left_leg", -recoil * 0.12F, 0.0F, sweep * 0.04F);
      }
      if (v.parrying()) {
         hold(model, "right_arm", 82.0F, -8.0F, -12.0F);
         hold(model, "right_arm2", 22.0F, 0.0F, 0.0F);
      }
   }

   private static void add(BakedGeoModel model, String name, float x, float y, float z) {
      model.getBone(name).ifPresent(bone -> {
         bone.setRotX(bone.getRotX() + x);
         bone.setRotY(bone.getRotY() + y);
         bone.setRotZ(bone.getRotZ() + z);
      });
   }

   private static void hold(BakedGeoModel model, String name, float x, float y, float z) {
      model.getBone(name).ifPresent(bone -> {
         bone.setRotX(x * ((float) Math.PI / 180F));
         bone.setRotY(y * ((float) Math.PI / 180F));
         bone.setRotZ(z * ((float) Math.PI / 180F));
      });
   }

   /** Draws its layer only in the first phase ({@code phaseTwo} false) or only in the second. */
   private static final class Gate extends GeoRenderLayer<RoaringKnightEntity> {
      private final GeoRenderLayer<RoaringKnightEntity> inner;
      private final boolean phaseTwo;

      Gate(GeoRenderLayer<RoaringKnightEntity> inner, boolean phaseTwo) {
         super(inner.getRenderer());
         this.inner = inner;
         this.phaseTwo = phaseTwo;
      }

      private boolean on(RoaringKnightEntity entity) {
         return KaizoClient.isPhaseTwo(entity) == phaseTwo;
      }

      @Override
      public void render(PoseStack pose, RoaringKnightEntity entity, BakedGeoModel model, RenderType type, MultiBufferSource buffers, VertexConsumer buffer,
                         float partialTick, int light, int overlay) {
         if (on(entity)) {
            inner.render(pose, entity, model, type, buffers, buffer, partialTick, light, overlay);
         }
      }

      @Override
      public void renderForBone(PoseStack pose, RoaringKnightEntity entity, GeoBone bone, RenderType type, MultiBufferSource buffers, VertexConsumer buffer,
                                float partialTick, int light, int overlay) {
         if (on(entity)) {
            inner.renderForBone(pose, entity, bone, type, buffers, buffer, partialTick, light, overlay);
         }
      }
   }


   static KaizoClient.View view(RoaringKnightEntity entity) {
      return KaizoClient.view(entity);
   }

   static boolean rapid(RoaringKnightEntity entity) {
      KaizoClient.View v = KaizoClient.view(entity);
      return v != null && v.rapidVisualActive();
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

   /** Near death the Knight is white: the Roaring mod's powered skin and its glow. */
   static final class WhiteGlowLayer extends GeoRenderLayer<RoaringKnightEntity> {
      private static final ResourceLocation GLOW = new ResourceLocation("roaring", "textures/entities/roaring_knight_power_glow.png");

      WhiteGlowLayer(GeoEntityRenderer<RoaringKnightEntity> renderer) {
         super(renderer);
      }

      @Override
      public void render(PoseStack pose, RoaringKnightEntity entity, BakedGeoModel model, RenderType renderType, MultiBufferSource buffers, VertexConsumer buffer, float partialTick, int packedLight, int packedOverlay) {
         if (!white(entity) || rapid(entity)) {
            return;
         }
         RenderType glow = RenderType.eyes(GLOW);
         this.getRenderer().reRender(model, pose, buffers, entity, glow, buffers.getBuffer(glow), partialTick, 15728880, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
      }
   }

   static boolean white(RoaringKnightEntity entity) {
      return "roaring_knight_power".equals(entity.getTexture());
   }

   static final class BlueEmissiveLayer extends GeoRenderLayer<RoaringKnightEntity> {
      BlueEmissiveLayer(GeoEntityRenderer<RoaringKnightEntity> renderer) {
         super(renderer);
      }

      public void render(PoseStack pose, RoaringKnightEntity entity, BakedGeoModel model, RenderType renderType, MultiBufferSource buffers, VertexConsumer buffer, float partialTick, int packedLight, int packedOverlay) {
         if (!rapid(entity) && !white(entity)) {
            RenderType glow = RenderType.entityTranslucentEmissive(BLUE_EMISSIVE);
            this.getRenderer().reRender(model, pose, buffers, entity, glow, buffers.getBuffer(glow), partialTick, 15728880, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
         }
      }
   }

   static final class RainbowAfterImageLayer extends GeoRenderLayer<RoaringKnightEntity> {
      private static final int MAX_AFTERIMAGES = 6;
      private static final float LIFETIME_TICKS = 10.0F;
      private static final double MIN_MOVE_DISTANCE = 0.08D;
      private final Map<UUID, Deque<RainbowAfterImageLayer.AfterImage>> ghostsByEntity = new HashMap();
      private final Map<UUID, Vec3> lastSpawnPosition = new HashMap();
      private final Map<UUID, Integer> lastProcessedTick = new HashMap();

      RainbowAfterImageLayer(GeoEntityRenderer<RoaringKnightEntity> renderer) {
         super(renderer);
      }

      public void render(PoseStack pose, RoaringKnightEntity entity, BakedGeoModel model, RenderType renderType, MultiBufferSource buffers, VertexConsumer buffer, float partialTick, int packedLight, int packedOverlay) {
         if (entity.isAlive() && !entity.isRemoved()) {
            if (rapid(entity)) {
               this.cleanup(entity);
            } else {
               UUID key = entity.getUUID();
               int currentTick = entity.tickCount;
               double x = Mth.lerp((double)partialTick, entity.xo, entity.getX());
               double y = Mth.lerp((double)partialTick, entity.yo, entity.getY());
               double z = Mth.lerp((double)partialTick, entity.zo, entity.getZ());
               Vec3 interpolated = new Vec3(x, y, z);
               float yaw = Mth.rotLerp(partialTick, entity.yRotO, entity.getYRot());
               Deque<RainbowAfterImageLayer.AfterImage> ghosts = (Deque)this.ghostsByEntity.computeIfAbsent(key, (ignored) -> new ArrayDeque());
               Integer processed = (Integer)this.lastProcessedTick.get(key);
               if (processed == null || processed != currentTick) {
                  this.lastProcessedTick.put(key, currentTick);
                  Vec3 last = (Vec3)this.lastSpawnPosition.get(key);
                  if (last == null || interpolated.distanceTo(last) >= 0.08D) {
                     ghosts.addLast(new RainbowAfterImageLayer.AfterImage(interpolated.add(0.0D, 0.02D, 0.0D), yaw, currentTick));
                     this.lastSpawnPosition.put(key, interpolated);

                     while(ghosts.size() > 6) {
                        ghosts.pollFirst();
                     }
                  }
               }

               if (!ghosts.isEmpty()) {
                  ResourceLocation texture = this.getRenderer().getTextureLocation(entity);
                  RenderType trail = RenderType.entityTranslucent(texture);
                  float now = (float)currentTick + partialTick;
                  List<RainbowAfterImageLayer.AfterImage> expired = new ArrayList();
                  int index = 0;

                  for(RainbowAfterImageLayer.AfterImage ghost : ghosts) {
                     float age = Math.max(0.0F, now - (float)ghost.spawnTick);
                     float fade = 1.0F - Mth.clamp(age / 10.0F, 0.0F, 1.0F);
                     float alpha = 0.32F * fade * fade;
                     if (alpha <= 0.02F) {
                        expired.add(ghost);
                     } else {
                        float pulse = 0.85F + 0.1F * Mth.sin((age + (float)index * 0.6F) * 3.5F);
                        float hue = Mth.frac((float)ghost.spawnTick * 0.035F + (float)index * 0.14F);
                        float[] rgb = KaizoLayers.hsv(hue, 0.82F, 1.0F);
                        pose.pushPose();
                        pose.translate(ghost.position.x - x, ghost.position.y - y, ghost.position.z - z);
                        this.getRenderer().reRender(model, pose, buffers, entity, trail, buffers.getBuffer(trail), partialTick, packedLight, OverlayTexture.NO_OVERLAY, rgb[0] * pulse, rgb[1] * pulse, rgb[2] * pulse, alpha);
                        pose.popPose();
                        ++index;
                     }
                  }

                  ghosts.removeAll(expired);
               }
            }
         } else {
            this.cleanup(entity);
         }
      }

      private void cleanup(RoaringKnightEntity entity) {
         UUID key = entity.getUUID();
         this.ghostsByEntity.remove(key);
         this.lastSpawnPosition.remove(key);
         this.lastProcessedTick.remove(key);
      }

      private static record AfterImage(Vec3 position, float yaw, int spawnTick) {
      }
   }

   static final class RapidCloneLayer extends GeoRenderLayer<RoaringKnightEntity> {
      RapidCloneLayer(GeoEntityRenderer<RoaringKnightEntity> renderer) {
         super(renderer);
      }

      public void render(PoseStack pose, RoaringKnightEntity entity, BakedGeoModel model, RenderType renderType, MultiBufferSource buffers, VertexConsumer buffer, float partialTick, int packedLight, int packedOverlay) {
         if (rapid(entity)) {
            ResourceLocation texture = this.getRenderer().getTextureLocation(entity);
            RenderType clone = RenderType.entityTranslucentEmissive(texture);
            RenderType glow = RenderType.entityTranslucentEmissive(BLUE_EMISSIVE);
            float separation = view(entity).rapidSeparation(partialTick);
            float pulse = 0.42F + Mth.sin(((float)entity.tickCount + partialTick) * 0.45F) * 0.08F;
            float time = view(entity).rapidAnimationTime(partialTick);
            float cycle = Mth.frac(time / 24.0F);
            float strike = Mth.sin(cycle * (float)Math.PI);
            float recoil = Mth.sin(cycle * ((float)Math.PI * 2F));

            for(int side : new int[]{-1, 1}) {
               List<RapidCloneLayer.BonePose> originalPose = capturePose(model);
               pose.pushPose();

               try {
                  pose.translate((double)side * 2.25D * (double)separation, 0.1D * (double)strike, (double)side * 0.45D * (double)separation - 0.52D * (double)strike);
                  pose.mulPose(Axis.YP.rotationDegrees((float)side * (12.0F * separation + 24.0F * strike)));
                  pose.mulPose(Axis.ZP.rotationDegrees((float)side * 7.0F * recoil));
                  applyAttackPose(model, side, strike, recoil);
                  this.getRenderer().reRender(model, pose, buffers, entity, clone, buffers.getBuffer(clone), partialTick, 15728880, OverlayTexture.NO_OVERLAY, 0.63F, 0.72F, 1.0F, pulse);
                  this.getRenderer().reRender(model, pose, buffers, entity, glow, buffers.getBuffer(glow), partialTick, 15728880, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, Math.min(1.0F, pulse + 0.28F));
               } finally {
                  restorePose(originalPose);
                  pose.popPose();
               }
            }

         }
      }

      private static List<RapidCloneLayer.BonePose> capturePose(BakedGeoModel model) {
         List<RapidCloneLayer.BonePose> result = new ArrayList();

         for(String name : new String[]{"all", "body", "right_arm", "right_arm2", "left_arm", "left_arm2", "Weapom", "Weapom2"}) {
            model.getBone(name).ifPresent((bone) -> result.add(new RapidCloneLayer.BonePose(bone, bone.getRotX(), bone.getRotY(), bone.getRotZ())));
         }

         return result;
      }

      private static void applyAttackPose(BakedGeoModel model, int side, float strike, float recoil) {
         rotate(model, "all", -0.1F * strike, (float)side * (0.16F + 0.4F * strike), (float)side * 0.13F * recoil);
         rotate(model, "body", -0.18F * strike, (float)side * 0.3F * strike, (float)(-side) * 0.11F * recoil);
         rotate(model, "right_arm", -0.65F - 1.15F * strike, (float)side * 0.18F * strike, 0.42F * recoil);
         rotate(model, "right_arm2", -0.35F - 0.62F * strike, 0.0F, 0.2F * recoil);
         rotate(model, "left_arm", -0.32F + 0.7F * strike, (float)(-side) * 0.16F * strike, -0.3F * recoil);
         rotate(model, "left_arm2", 0.22F * strike, 0.0F, -0.18F * recoil);
         rotate(model, "Weapom", -0.52F * strike, (float)side * 0.38F * strike, (float)(-side) * 0.24F * strike);
         rotate(model, "Weapom2", -0.52F * strike, (float)(-side) * 0.38F * strike, (float)side * 0.24F * strike);
      }

      private static void rotate(BakedGeoModel model, String name, float x, float y, float z) {
         model.getBone(name).ifPresent((bone) -> {
            bone.setRotX(bone.getRotX() + x);
            bone.setRotY(bone.getRotY() + y);
            bone.setRotZ(bone.getRotZ() + z);
         });
      }

      private static void restorePose(List<RapidCloneLayer.BonePose> poses) {
         for(RapidCloneLayer.BonePose pose : poses) {
            pose.bone().setRotX(pose.x());
            pose.bone().setRotY(pose.y());
            pose.bone().setRotZ(pose.z());
         }

      }

      private static record BonePose(GeoBone bone, float x, float y, float z) {
      }
   }
}
