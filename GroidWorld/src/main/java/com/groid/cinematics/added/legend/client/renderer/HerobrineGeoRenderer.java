package com.groid.cinematics.added.legend.client.renderer;

import com.groid.cinematics.added.legend.client.fx.HerobrineGhosts;
import com.groid.cinematics.added.legend.client.model.HerobrineGeoModel;
import com.groid.cinematics.added.legend.entity.boss.HerobrineEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.armortrim.ArmorTrim;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.GeoRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;
import software.bernie.geckolib.renderer.layer.BlockAndItemGeoLayer;
import software.bernie.geckolib.renderer.layer.ItemArmorGeoLayer;

public class HerobrineGeoRenderer extends GeoEntityRenderer<HerobrineEntity> {
   private static final String RIGHT_HAND_ITEM_BONE = "right_item";

   public HerobrineGeoRenderer(EntityRendererProvider.Context context) {
      super(context, new HerobrineGeoModel());
      this.shadowRadius = 0.7F;
      this.addRenderLayer(new AutoGlowingGeoLayer(this));
      this.addRenderLayer(new ItemArmorGeoLayer<HerobrineEntity>(this) {
         protected @Nullable ItemStack getArmorItemForBone(GeoBone bone, HerobrineEntity animatable) {
            EquipmentSlot slot = HerobrineGeoRenderer.slotFor(bone.getName());
            if (slot == null) {
               return null;
            } else {
               ItemStack stack = animatable.getItemBySlot(slot);
               return stack.isEmpty() ? null : stack;
            }
         }

         protected EquipmentSlot getEquipmentSlotForBone(GeoBone bone, ItemStack stack, HerobrineEntity animatable) {
            EquipmentSlot slot = HerobrineGeoRenderer.slotFor(bone.getName());
            return slot != null ? slot : EquipmentSlot.CHEST;
         }

         protected ModelPart getModelPartForBone(GeoBone bone, EquipmentSlot slot, ItemStack stack, HerobrineEntity animatable, HumanoidModel<?> baseModel) {
            ModelPart var10000;
            switch (bone.getName()) {
               case "armor_head":
                  var10000 = baseModel.head;
                  break;
               case "armor_right_arm":
                  var10000 = baseModel.rightArm;
                  break;
               case "armor_left_arm":
                  var10000 = baseModel.leftArm;
                  break;
               case "armor_right_leg":
               case "armor_right_boot":
                  var10000 = baseModel.rightLeg;
                  break;
               case "armor_left_leg":
               case "armor_left_boot":
                  var10000 = baseModel.leftLeg;
                  break;
               default:
                  var10000 = baseModel.body;
            }

            return var10000;
         }

         protected <I extends Item & GeoItem> void renderVanillaArmorPiece(PoseStack poseStack, HerobrineEntity animatable, GeoBone bone, EquipmentSlot slot, ItemStack armorStack, ModelPart modelPart, MultiBufferSource bufferSource, float partialTick, int packedLight, int packedOverlay) {
            super.renderVanillaArmorPiece(poseStack, animatable, bone, slot, armorStack, modelPart, bufferSource, partialTick, packedLight, packedOverlay);
            Item var12 = armorStack.getItem();
            if (var12 instanceof ArmorItem armorItem) {
               ArmorTrim.getTrim(animatable.level().registryAccess(), armorStack).ifPresent((trim) -> {
                  TextureAtlasSprite sprite = Minecraft.getInstance().getModelManager().getAtlas(Sheets.ARMOR_TRIMS_SHEET).getSprite(slot == EquipmentSlot.LEGS ? trim.innerTexture(armorItem.getMaterial()) : trim.outerTexture(armorItem.getMaterial()));
                  VertexConsumer buffer = sprite.wrap(bufferSource.getBuffer(Sheets.armorTrimsSheet()));
                  modelPart.render(poseStack, buffer, packedLight, OverlayTexture.NO_OVERLAY);
               });
            }
         }
      });
      this.addRenderLayer(new BlockAndItemGeoLayer<HerobrineEntity>(this) {
         protected ItemStack getStackForBone(GeoBone bone, HerobrineEntity animatable) {
            return "right_item".equals(bone.getName()) ? animatable.getMainHandItem() : null;
         }

         protected ItemDisplayContext getTransformTypeForStack(GeoBone bone, ItemStack stack, HerobrineEntity animatable) {
            return ItemDisplayContext.THIRD_PERSON_RIGHT_HAND;
         }

         protected void renderStackForBone(PoseStack poseStack, GeoBone bone, ItemStack stack, HerobrineEntity animatable, MultiBufferSource bufferSource, float partialTick, int packedLight, int packedOverlay) {
            poseStack.mulPose(Axis.XP.rotationDegrees(-90.0F));
            super.renderStackForBone(poseStack, bone, stack, animatable, bufferSource, partialTick, packedLight, packedOverlay);
         }
      });
   }

   public void render(HerobrineEntity entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
      super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
      if (HerobrineGhosts.any(entity)) {
         ResourceLocation skin = this.getTextureLocation(entity);
         RenderType body = RenderType.entityTranslucentCull(skin);
         RenderType glow = RenderType.eyes(skin);
         RenderType eyes = RenderType.entityTranslucentEmissive(new ResourceLocation(skin.getNamespace(), skin.getPath().replace(".png", "_glowmask.png")));
         BakedGeoModel model = this.getGeoModel().getBakedModel(this.getGeoModel().getModelResource(entity));
         Vec3 origin = entity.getPosition(partialTick);
         HerobrineGhosts.forEach(entity, partialTick, (at, tint, alpha) -> {
            poseStack.pushPose();
            poseStack.translate(at.x - origin.x, at.y - origin.y, at.z - origin.z);
            this.reRender(model, poseStack, bufferSource, entity, body, bufferSource.getBuffer(body), partialTick, 15728880, OverlayTexture.NO_OVERLAY, tint[0], tint[1], tint[2], alpha);
            this.reRender(model, poseStack, bufferSource, entity, glow, bufferSource.getBuffer(glow), partialTick, 15728880, OverlayTexture.NO_OVERLAY, tint[0] * alpha, tint[1] * alpha, tint[2] * alpha, 1.0F);
            this.reRender(model, poseStack, bufferSource, entity, eyes, bufferSource.getBuffer(eyes), partialTick, 15728880, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, alpha);
            poseStack.popPose();
         });
      }
   }

   public boolean shouldRender(HerobrineEntity entity, Frustum frustum, double camX, double camY, double camZ) {
      return HerobrineGhosts.any(entity) || super.shouldRender(entity, frustum, camX, camY, camZ);
   }

   private static @Nullable EquipmentSlot slotFor(String boneName) {
      EquipmentSlot var10000;
      switch (boneName) {
         case "armor_head":
            var10000 = EquipmentSlot.HEAD;
            break;
         case "armor_body":
         case "armor_right_arm":
         case "armor_left_arm":
            var10000 = EquipmentSlot.CHEST;
            break;
         case "armor_right_leg":
         case "armor_left_leg":
            var10000 = EquipmentSlot.LEGS;
            break;
         case "armor_right_boot":
         case "armor_left_boot":
            var10000 = EquipmentSlot.FEET;
            break;
         default:
            var10000 = null;
      }

      return var10000;
   }
}
