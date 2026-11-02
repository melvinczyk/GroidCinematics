package com.groid.cinematics.compat.vzling.wraith.client.renderer;

import com.groid.cinematics.compat.vzling.wraith.client.model.SoulSkeletonModel;
import com.groid.cinematics.compat.vzling.wraith.config.AnkaMobsConfig;
import com.groid.cinematics.compat.vzling.wraith.entity.SoulSkeletonEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;

@OnlyIn(Dist.CLIENT)
public class SoulSkeletonRenderer<T extends SoulSkeletonEntity> extends MobRenderer<T, SoulSkeletonModel<T>> {
    public SoulSkeletonRenderer(EntityRendererProvider.Context context) {
        super(context, new SoulSkeletonModel(context.bakeLayer(SoulSkeletonModel.LAYER_LOCATION)), 0.5F);
        this.addLayer(new ItemInHandLayer(this, context.getItemInHandRenderer()));
        SkeletonArmorLayer.addCustomArmorLayers(this, context, SoulSkeletonModel.LAYER_LOCATION_I, SoulSkeletonModel.LAYER_LOCATION_O);
    }

    public void render(T entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        if (entity.hasSpawnProcess() && !entity.isSpawned()) {
            entity.playAnimationIfStopped(entity.SPAWN);
        }

        super.render(entity, entityYaw, partialTicks, poseStack, bufferSource, packedLight);
    }

    public @NotNull ResourceLocation getTextureLocation(@NotNull T entity) {
        return AnkaMobsConfig.LEGACY_MODEL.get() ? ResourceLocation.withDefaultNamespace("textures/entity/skeleton/skeleton.png") : ResourceLocation.fromNamespaceAndPath("groidcinematics", "textures/anka/soul_skeleton.png");
    }
}
