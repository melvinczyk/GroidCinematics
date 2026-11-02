package com.groid.cinematics.added.slopstrocity.content.client.renderer.base;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.function.BiPredicate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.FastColor;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

public class BasicOverlayRenderLayer<E extends Entity, EM extends EntityModel<E>>
extends RenderLayer<E, EM> {
    protected final RenderType renderType;
    @Nullable
    protected BiPredicate<E, Float> extraRenderConditions;

    public BasicOverlayRenderLayer(RenderLayerParent<E, EM> pRenderer, RenderType renderType) {
        super(pRenderer);
        this.renderType = renderType;
    }

    public BasicOverlayRenderLayer<E, EM> setExtraRenderConditions(BiPredicate<E, Float> extraRenderConditions) {
        this.extraRenderConditions = extraRenderConditions;
        return this;
    }

    public void render(PoseStack pPoseStack, MultiBufferSource pBuffer, int pPackedLight, E pLivingEntity, float pLimbSwing, float pLimbSwingAmount, float pPartialTick, float pAgeInTicks, float pNetHeadYaw, float pHeadPitch) {
        boolean isVisible = this.isVisible(pLivingEntity);
        boolean isTranslucent = this.isTranslucent(pLivingEntity);
        if ((isVisible || isTranslucent) && this.renderType != null && (this.extraRenderConditions == null || this.extraRenderConditions.test(pLivingEntity, Float.valueOf(pPartialTick)))) {
            VertexConsumer overlayRenderVertexBuffer = pBuffer.getBuffer(this.renderType);
            this.getParentModel().renderToBuffer(pPoseStack, overlayRenderVertexBuffer, pPackedLight, OverlayTexture.NO_OVERLAY, (float)this.getRed(pLivingEntity, isTranslucent), (float)this.getGreen(pLivingEntity, isTranslucent), (float)this.getBlue(pLivingEntity, isTranslucent), (float)this.getAlpha(pLivingEntity, isTranslucent))   /* GROID: 1.20.1's float colour */;
        }
    }

    public int getPackedColor(E owner, boolean isTranslucent) {
        return FastColor.ARGB32.color((int)(this.getAlpha(owner, isTranslucent) * 255.0), (int)(this.getRed(owner, isTranslucent) * 255.0), (int)(this.getGreen(owner, isTranslucent) * 255.0), (int)(this.getBlue(owner, isTranslucent) * 255.0));
    }

    public float getRed(E owner, boolean isTranslucent) {
        return 1.0f;
    }

    public float getGreen(E owner, boolean isTranslucent) {
        return 1.0f;
    }

    public float getBlue(E owner, boolean isTranslucent) {
        return 1.0f;
    }

    public float getAlpha(E owner, boolean isTranslucent) {
        return 1.0f;
    }

    public boolean isVisible(E owner) {
        return !owner.isInvisible();
    }

    public boolean isTranslucent(E owner) {
        return !this.isVisible(owner) && !owner.isInvisibleTo((Player)Minecraft.getInstance().player);
    }
}

