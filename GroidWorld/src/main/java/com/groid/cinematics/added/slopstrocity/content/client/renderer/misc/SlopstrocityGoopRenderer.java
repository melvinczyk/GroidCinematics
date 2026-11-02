package com.groid.cinematics.added.slopstrocity.content.client.renderer.misc;

import com.groid.cinematics.added.slopstrocity.SlopstrocityMod;
import com.groid.cinematics.added.slopstrocity.content.client.model.misc.SlopstrocityGoopModel;
import com.groid.cinematics.added.slopstrocity.content.client.renderer.base.AnimatedEntityRenderer;
import com.groid.cinematics.added.slopstrocity.content.entity.misc.SlopstrocityGoop;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public class SlopstrocityGoopRenderer
extends AnimatedEntityRenderer<SlopstrocityGoop, SlopstrocityGoopModel> {
    private static final ResourceLocation TEXTURE_LOCATION = SlopstrocityMod.prefix("textures/slopstrocity/entity/misc/slopstrocity_goop/slopstrocity_goop.png");

    public SlopstrocityGoopRenderer(EntityRendererProvider.Context pContext) {
        super(pContext, new SlopstrocityGoopModel(pContext.bakeLayer(SlopstrocityGoopModel.LAYER_LOCATION)));
    }

    @Override
    public float getYRenderOffset(SlopstrocityGoop owner) {
        return 1.51f;
    }

    @Override
    public float getAlpha(SlopstrocityGoop owner, boolean isTranslucent) {
        boolean pendingDisappearance = owner.tickCount >= owner.getLifetime() - 80;
        return pendingDisappearance ? Math.max(0.0f, (float)(owner.getLifetime() - owner.tickCount) / 80.0f) : Math.min(1.0f, (float)owner.tickCount / 40.0f);
    }

    @NotNull
    public ResourceLocation getTextureLocation(SlopstrocityGoop owner) {
        return TEXTURE_LOCATION;
    }
}

