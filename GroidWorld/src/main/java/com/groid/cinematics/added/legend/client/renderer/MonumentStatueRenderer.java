package com.groid.cinematics.added.legend.client.renderer;

import com.groid.cinematics.added.legend.client.model.MonumentStatueGeoModel;
import com.groid.cinematics.added.legend.entity.MonumentStatueEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class MonumentStatueRenderer extends GeoEntityRenderer<MonumentStatueEntity> {
   private static final float ORBIT_RADIUS = 1.1F;
   private static final float ORBIT_HEIGHT = 1.3F;

   public MonumentStatueRenderer(EntityRendererProvider.Context context) {
      super(context, new MonumentStatueGeoModel());
      this.shadowRadius = 0.0F;
      this.withScale(1.5F);
   }

   public void render(MonumentStatueEntity statue, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
      if (!statue.isAwake()) {
         super.render(statue, entityYaw, partialTick, poseStack, bufferSource, packedLight);
         this.renderOffering(statue, partialTick, poseStack, bufferSource, packedLight);
      }
   }

   protected void applyRotations(MonumentStatueEntity statue, PoseStack poseStack, float ageInTicks, float rotationYaw, float partialTick) {
      super.applyRotations(statue, poseStack, ageInTicks, Mth.rotLerp(partialTick, statue.yRotO, statue.getYRot()), partialTick);
   }

   private void renderOffering(MonumentStatueEntity statue, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
      CompoundTag offered = statue.offeredTag();
      if (!offered.isEmpty()) {
         List<ItemStack> stacks = new ArrayList();

         for(String key : offered.getAllKeys()) {
            int count = offered.getInt(key);
            ResourceLocation id = ResourceLocation.tryParse(key);
            if (count > 0 && id != null && BuiltInRegistries.ITEM.get(id) != Items.AIR) {
               stacks.add(new ItemStack((ItemLike)BuiltInRegistries.ITEM.get(id), count));
            }
         }

         float time = (float)statue.tickCount + partialTick;

         for(int i = 0; i < stacks.size(); ++i) {
            float angle = time * 2.0F + (float)i * 360.0F / (float)stacks.size();
            double a = Math.toRadians((double)angle);
            poseStack.pushPose();
            poseStack.translate(Math.cos(a) * (double)1.1F, (double)1.3F + Math.sin((double)(time * 0.08F + (float)i)) * (double)0.08F, Math.sin(a) * (double)1.1F);
            poseStack.mulPose(Axis.YP.rotationDegrees(-angle - 90.0F));
            poseStack.scale(0.7F, 0.7F, 0.7F);
            Minecraft.getInstance().getItemRenderer().renderStatic((ItemStack)stacks.get(i), ItemDisplayContext.GROUND, packedLight, OverlayTexture.NO_OVERLAY, poseStack, bufferSource, statue.level(), statue.getId() * 31 + i);
            poseStack.popPose();
         }

      }
   }
}
