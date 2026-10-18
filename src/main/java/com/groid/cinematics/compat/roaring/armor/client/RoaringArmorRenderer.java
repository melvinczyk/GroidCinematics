package com.groid.cinematics.compat.roaring.armor.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import com.groid.cinematics.compat.roaring.armor.RoaringArmor;
import com.groid.cinematics.gear.armor.ArmorSet;
import com.groid.cinematics.gear.armor.GroidArmorItem;
import com.groid.cinematics.gear.armor.client.GroidArmorRenderer;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.model.DefaultedItemGeoModel;
import software.bernie.geckolib.renderer.GeoArmorRenderer;

public class RoaringArmorRenderer extends GroidArmorRenderer {
   private static final float TORSO_TO_HIP = 12.0F;
   private BakedGeoModel currentBakedModel;
   private boolean articulatedPoseApplied;
   private boolean edgeHaloOnly;
   private boolean innerSurfaceGlowOnly;

   public RoaringArmorRenderer(ArmorSet set) {
      super(set);
      this.getRenderLayers().clear();
      if (set.id().equals("kaizo")) {
         this.addRenderLayer(new KaizoArmorLayer(this));
      } else {
         this.addRenderLayer(new RoaringArmorLayer(this));
      }
   }

   public Entity getArmorEntity() {
      return this.currentEntity;
   }

   public void setEdgeHaloOnly(boolean edgeHaloOnly) {
      this.edgeHaloOnly = edgeHaloOnly;
   }

   public void setInnerSurfaceGlowOnly(boolean innerSurfaceGlowOnly) {
      this.innerSurfaceGlowOnly = innerSurfaceGlowOnly;
   }

   public void preRender(PoseStack poseStack, GroidArmorItem animatable, BakedGeoModel model, MultiBufferSource bufferSource, VertexConsumer buffer, boolean isReRender, float partialTick, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
      super.preRender(poseStack, animatable, model, bufferSource, buffer, isReRender, partialTick, packedLight, packedOverlay, red, green, blue, alpha);
      this.currentBakedModel = model;
      this.articulatedPoseApplied = false;

   }

   public void renderRecursively(PoseStack poseStack, GroidArmorItem animatable, GeoBone bone, RenderType renderType, MultiBufferSource bufferSource, VertexConsumer buffer, boolean isReRender, float partialTick, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
      if (!this.edgeHaloOnly || !"armorVisor".equals(bone.getName()) && !"armorBodyInner".equals(bone.getName())) {
         if (!this.articulatedPoseApplied && this.currentBakedModel != null) {
            this.articulatedPoseApplied = true;
            this.applyArticulatedLegPose(this.currentBakedModel, partialTick);
         }

         super.renderRecursively(poseStack, animatable, bone, renderType, bufferSource, buffer, isReRender, partialTick, packedLight, packedOverlay, red, green, blue, alpha);
      }
   }

   public void renderCubesOfBone(PoseStack poseStack, GeoBone bone, VertexConsumer buffer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
      if (!this.innerSurfaceGlowOnly || "armorHead".equals(bone.getName()) || "armorVisor".equals(bone.getName()) || "armorBodyInner".equals(bone.getName())) {
         super.renderCubesOfBone(poseStack, bone, buffer, packedLight, packedOverlay, red, green, blue, alpha);
      }
   }

   public GeoBone getRightBootBone() {
      return (GeoBone)this.getGeoModel().getBone("rightBootHip").orElse(super.getRightBootBone());
   }

   public GeoBone getLeftBootBone() {
      return (GeoBone)this.getGeoModel().getBone("leftBootHip").orElse(super.getLeftBootBone());
   }

   private void applyArticulatedLegPose(BakedGeoModel model, float partialTick) {
      GeoBone rightLowerLeg = (GeoBone)model.getBone("armorRightLowerLeg").orElse(null);
      GeoBone leftLowerLeg = (GeoBone)model.getBone("armorLeftLowerLeg").orElse(null);
      GeoBone rightBootKnee = (GeoBone)model.getBone("rightBootKnee").orElse(null);
      GeoBone leftBootKnee = (GeoBone)model.getBone("leftBootKnee").orElse(null);
      GeoBone rightLowerArm = (GeoBone)model.getBone("armorRightLowerArm").orElse(null);
      GeoBone leftLowerArm = (GeoBone)model.getBone("armorLeftLowerArm").orElse(null);
      resetKnee(rightLowerLeg);
      resetKnee(leftLowerLeg);
      resetKnee(rightBootKnee);
      resetKnee(leftBootKnee);
      resetKnee(rightLowerArm);
      resetKnee(leftLowerArm);
      Entity wearer = this.currentEntity;
      if (wearer instanceof AbstractClientPlayer player) {
         if (RoaringArmor.hasFullSet(player)) {
            GeoBone body = this.getBodyBone();
            float bodyX = body == null ? 0.0F : body.getRotX();
            float hipY = (body == null ? 0.0F : body.getPosY()) + 12.0F * (1.0F - Mth.cos(bodyX));
            float hipZ = (body == null ? 0.0F : body.getPosZ()) - 12.0F * Mth.sin(bodyX);
            anchorLeg(this.getRightLegBone(), 0.1F, hipY, hipZ);
            anchorLeg(this.getLeftLegBone(), -0.1F, hipY, hipZ);
            anchorLeg(this.getRightBootBone(), 0.1F, hipY, hipZ);
            anchorLeg(this.getLeftBootBone(), -0.1F, hipY, hipZ);
            RoaringStance.Stance stance = RoaringStance.getTrackedStance(player);
            float rightHipY = 0.0F;
            float leftHipY = 0.0F;
            float rightHipZ = 0.0F;
            float leftHipZ = 0.0F;
            float rightHipX;
            float leftHipX;
            float rightKnee;
            float leftKnee;
            switch (stance) {
               case IDLE:
               case MAIN_HAND_ACTION:
               case OFF_HAND_ACTION:
               case BOTH_HANDS_ACTION:
               case PARRY:
                  float time = (float)player.tickCount + partialTick;
                  float idleWave = (1.0F - Mth.cos(time * ((float)Math.PI * 2F) / 60.0F)) * 0.5F;
                  rightHipX = Mth.lerp(idleWave, 50.0F, 49.75742F) * ((float)Math.PI / 180F);
                  rightHipY = Mth.lerp(idleWave, 0.0F, 5.73853F) * ((float)Math.PI / 180F);
                  rightHipZ = Mth.lerp(idleWave, 0.0F, 4.83711F) * ((float)Math.PI / 180F);
                  rightKnee = Mth.lerp(idleWave, -122.5F, -115.0F) * ((float)Math.PI / 180F);
                  leftHipX = Mth.lerp(idleWave, 0.0F, 7.5F) * ((float)Math.PI / 180F);
                  leftHipY = 0.0F;
                  leftHipZ = 0.0F;
                  leftKnee = Mth.lerp(idleWave, 0.0F, -22.5F) * ((float)Math.PI / 180F);
                  break;
               case CROUCH:
                  rightHipX = 1.7453293F;
                  leftHipX = 1.7453293F;
                  rightHipY = 0.0F;
                  leftHipY = 0.0F;
                  rightHipZ = 0.0F;
                  leftHipZ = 0.0F;
                  rightKnee = -2.3125613F;
                  leftKnee = -2.3125613F;
                  break;
               case NONE:
                  return;
               default:
                  throw new IllegalStateException("Unexpected Roaring Knight stance: " + stance);
            }

            applyHip(this.getRightLegBone(), rightHipX, rightHipY, rightHipZ);
            applyHip(this.getLeftLegBone(), leftHipX, leftHipY, leftHipZ);
            applyHip(this.getRightBootBone(), rightHipX, rightHipY, rightHipZ);
            applyHip(this.getLeftBootBone(), leftHipX, leftHipY, leftHipZ);
            applyKnee(rightLowerLeg, rightKnee);
            applyKnee(leftLowerLeg, leftKnee);
            applyKnee(rightBootKnee, rightKnee);
            applyKnee(leftBootKnee, leftKnee);
            if (stance == RoaringStance.Stance.CROUCH) {
               GeoBone offHandForearm = player.getMainArm() == HumanoidArm.RIGHT ? leftLowerArm : rightLowerArm;
               applyKnee(offHandForearm, 1.6144296F);
            }

            return;
         }
      }

   }

   private static void anchorLeg(GeoBone bone, float x, float y, float z) {
      if (bone != null) {
         bone.setPosX(x);
         bone.setPosY(y);
         bone.setPosZ(z);
      }

   }

   private static void applyHip(GeoBone bone, float x, float y, float z) {
      if (bone != null) {
         bone.updateRotation(x, y, z);
      }

   }

   private static void applyKnee(GeoBone bone, float x) {
      if (bone != null) {
         bone.updateRotation(x, 0.0F, 0.0F);
      }

   }

   private static void resetKnee(GeoBone bone) {
      if (bone != null) {
         bone.updateRotation(0.0F, 0.0F, 0.0F);
      }

   }
}
