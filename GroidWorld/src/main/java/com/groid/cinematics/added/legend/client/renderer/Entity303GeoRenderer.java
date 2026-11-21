package com.groid.cinematics.added.legend.client.renderer;

import com.groid.cinematics.added.legend.client.model.Entity303GeoModel;
import com.groid.cinematics.added.legend.entity.Entity303MinionEntity;
import com.groid.cinematics.added.legend.entity.boss.Entity303Entity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.function.Function;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.GeoRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;
import software.bernie.geckolib.renderer.layer.BlockAndItemGeoLayer;

public class Entity303GeoRenderer<T extends LivingEntity & GeoEntity> extends GeoEntityRenderer<T> {
   private static final String RIGHT_HAND_ITEM_BONE = "right_item";

   private Entity303GeoRenderer(EntityRendererProvider.Context context, Function<T, ResourceLocation> texture, boolean glowingEyes, float shadow) {
      super(context, new Entity303GeoModel(texture));
      this.shadowRadius = shadow;
      if (glowingEyes) {
         this.addRenderLayer(new AutoGlowingGeoLayer(this));
      }

      this.addRenderLayer(new BlockAndItemGeoLayer<T>(this) {
         protected ItemStack getStackForBone(GeoBone bone, T animatable) {
            return "right_item".equals(bone.getName()) ? animatable.getMainHandItem() : null;
         }

         protected ItemDisplayContext getTransformTypeForStack(GeoBone bone, ItemStack stack, T animatable) {
            return ItemDisplayContext.THIRD_PERSON_RIGHT_HAND;
         }

         protected void renderStackForBone(PoseStack poseStack, GeoBone bone, ItemStack stack, T animatable, MultiBufferSource bufferSource, float partialTick, int packedLight, int packedOverlay) {
            poseStack.mulPose(Axis.XP.rotationDegrees(-90.0F));
            super.renderStackForBone(poseStack, bone, stack, animatable, bufferSource, partialTick, packedLight, packedOverlay);
         }
      });
   }

   public static Entity303GeoRenderer<Entity303Entity> boss(EntityRendererProvider.Context context) {
      return new Entity303GeoRenderer<>(context, Entity303Entity::getPhaseTexture, true, 0.7F);
   }

   public static Entity303GeoRenderer<Entity303MinionEntity> clone(EntityRendererProvider.Context context) {
      return new Entity303GeoRenderer<>(context, Entity303MinionEntity::getTexture, false, 0.0F);
   }

   public static Entity303GeoRenderer<Entity303MinionEntity> mini(EntityRendererProvider.Context context) {
      Entity303GeoRenderer<Entity303MinionEntity> renderer = new Entity303GeoRenderer<>(context, Entity303MinionEntity::getTexture, true, 0.3F);
      renderer.withScale(0.5F);
      return renderer;
   }
}
