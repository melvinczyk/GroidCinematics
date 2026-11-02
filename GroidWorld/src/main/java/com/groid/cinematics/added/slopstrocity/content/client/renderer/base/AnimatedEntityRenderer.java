package com.groid.cinematics.added.slopstrocity.content.client.renderer.base;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public abstract class AnimatedEntityRenderer<E extends Entity, EM extends EntityModel<E>>
extends EntityRenderer<E>
implements RenderLayerParent<E, EM> {
    private final EM parentModel;
    private final ObjectArrayList<RenderLayer<E, EM>> renderLayers = new ObjectArrayList();

    protected AnimatedEntityRenderer(EntityRendererProvider.Context pContext, EM parentModel) {
        super(pContext);
        this.parentModel = parentModel;
    }

    public void render(E pEntity, float pEntityYaw, float pPartialTick, PoseStack pPoseStack, MultiBufferSource pBuffer, int pPackedLight) {
        pPoseStack.pushPose();
        pPoseStack.scale(-1.0f, -1.0f, 1.0f);
        float yawRot = Mth.lerp((float)pPartialTick, (float)((Entity)pEntity).yRotO, (float)pEntity.getYRot());
        float pitchRot = Mth.lerp((float)pPartialTick, (float)((Entity)pEntity).xRotO, (float)pEntity.getXRot());
        float offsetAge = (float)((Entity)pEntity).tickCount + pPartialTick;
        this.parentModel.setupAnim(pEntity, 0.0f, 0.0f, offsetAge, yawRot, pitchRot);
        pPoseStack.translate(0.0, (double)(-this.getYRenderOffset(pEntity)), 0.0);
        this.applyModelRotation(pEntity, pPartialTick, pPoseStack, yawRot, pitchRot);
        boolean isVisible = this.isVisible(pEntity);
        boolean isTranslucent = this.isTranslucent(pEntity);
        boolean isGlowing = this.isGlowing(pEntity);
        RenderType curRenderType = this.getRenderType(pEntity, isVisible, isTranslucent, isGlowing);
        if (curRenderType != null) {
            VertexConsumer resultVertex = pBuffer.getBuffer(curRenderType);
            this.parentModel.renderToBuffer(pPoseStack, resultVertex, pPackedLight, this.getOverlayTextureCoords(pEntity), (float)this.getRed(pEntity, isTranslucent), (float)this.getGreen(pEntity, isTranslucent), (float)this.getBlue(pEntity, isTranslucent), (float)this.getAlpha(pEntity, isTranslucent))   /* GROID: 1.20.1's float colour */;
        }
        if (!this.renderLayers.isEmpty()) {
            this.renderLayers.forEach(curLayer -> curLayer.render(pPoseStack, pBuffer, pPackedLight, pEntity, 0.0f, 0.0f, pPartialTick, offsetAge, yawRot, pitchRot));
        }
        pPoseStack.popPose();
        this.baseRender(pEntity, pEntityYaw, pPartialTick, pPoseStack, pBuffer, pPackedLight);
    }

    public void baseRender(E pEntity, float pEntityYaw, float pPartialTick, PoseStack pPoseStack, MultiBufferSource pBuffer, int pPackedLight) {
        super.render(pEntity, pEntityYaw, pPartialTick, pPoseStack, pBuffer, pPackedLight);
    }

    public float getYRenderOffset(E owner) {
        return 1.6f;
    }

    protected void applyModelRotation(E pEntity, float pPartialTick, PoseStack pPoseStack, float wrappedYawRot, float pitchRot) {
    }

    public int getPackedColor(E owner, boolean isTranslucent) {
        return FastColor.ARGB32.color((int)(this.getAlpha(owner, isTranslucent) * 255.0), (int)(this.getRed(owner, isTranslucent) * 255.0), (int)(this.getGreen(owner, isTranslucent) * 255.0), (int)(this.getBlue(owner, isTranslucent) * 255.0));
    }

    public float getAlpha(E owner, boolean isTranslucent) {
        return isTranslucent ? 0.15f : 1.0f;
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

    public int getOverlayTextureCoords(E owner) {
        return OverlayTexture.NO_OVERLAY;
    }

    public boolean isVisible(E owner) {
        return !owner.isInvisible();
    }

    public boolean isTranslucent(E owner) {
        return !this.isVisible(owner) && !owner.isInvisibleTo((Player)Minecraft.getInstance().player);
    }

    public boolean isGlowing(E owner) {
        return Minecraft.getInstance().shouldEntityAppearGlowing(owner);
    }

    @Nullable
    protected RenderType getRenderType(E owner, boolean isVisible, boolean isTranslucent, boolean isGlowing) {
        ResourceLocation parentTexLoc = this.getTextureLocation(owner);
        return isTranslucent ? RenderType.itemEntityTranslucentCull((ResourceLocation)parentTexLoc) : (isVisible ? this.parentModel.renderType(parentTexLoc) : (isGlowing ? RenderType.outline((ResourceLocation)parentTexLoc) : null));
    }

    public void addRenderLayer(RenderLayer<E, EM> layer) {
        this.renderLayers.add(layer);
    }

    @NotNull
    public EM getModel() {
        return this.parentModel;
    }
}

