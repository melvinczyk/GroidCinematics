package com.groid.cinematics.added.soulslike.melkor.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.groid.cinematics.added.soulslike.melkor.client.MelkorModel;
import com.groid.cinematics.added.soulslike.melkor.entity.MelkorEntity;
import java.util.Set;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class MelkorRenderer
extends GeoEntityRenderer<MelkorEntity> {
    private static final int BODY_GLOW_FLOOR = 11;
    private static final Set<String> SPINNING_TRAIL_BONES = Set.of("spinning_trail_rotation", "trail_2", "trail_3", "trail_4", "trail_5");

    public MelkorRenderer(EntityRendererProvider.Context context) {
        super(context, (GeoModel)new MelkorModel());
        this.shadowRadius = 0.9f;
    }

    public void render(MelkorEntity entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        if (entity.hiddenFromView()) {
            return;
        }
        super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
    }

    public void renderRecursively(PoseStack poseStack, MelkorEntity animatable, GeoBone bone, RenderType renderType, MultiBufferSource bufferSource, VertexConsumer buffer, boolean isReRender, float partialTick, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
        int light;
        boolean trail = SPINNING_TRAIL_BONES.contains(bone.getName());
        int n = light = trail ? 0xF000F0 : LightTexture.pack((int)Math.max(LightTexture.block((int)packedLight), 11), (int)Math.max(LightTexture.sky((int)packedLight), 11));
        if (trail) {
            RenderType emissive;
            renderType = emissive = RenderType.entityTranslucentEmissive((ResourceLocation)this.getTextureLocation(animatable));
            buffer = bufferSource.getBuffer(emissive);
        }
        super.renderRecursively(poseStack, animatable, bone, renderType, bufferSource, buffer, isReRender, partialTick, light, packedOverlay, red, green, blue, alpha);
    }

    protected float getDeathMaxRotation(MelkorEntity animatable) {
        return 0.0f;
    }

    public int getPackedOverlay(MelkorEntity animatable, float u, float partialTick) {
        if (animatable.isDeadOrDying()) {
            return OverlayTexture.NO_OVERLAY;
        }
        return super.getPackedOverlay(animatable, u, partialTick);
    }
}

