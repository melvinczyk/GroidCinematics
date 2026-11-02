package com.groid.cinematics.added.slopstrocity.content.client.renderer.base;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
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
import net.minecraft.world.entity.projectile.Projectile;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public abstract class AnimatedProjectileRenderer<P extends Projectile, EM extends EntityModel<P>>
extends EntityRenderer<P>
implements RenderLayerParent<P, EM> {
    protected final EM parentModel;
    protected final ObjectArrayList<RenderLayer<P, EM>> renderLayers = new ObjectArrayList();

    protected AnimatedProjectileRenderer(EntityRendererProvider.Context pContext, EM parentModel) {
        super(pContext);
        this.parentModel = parentModel;
    }

    public void render(P pEntity, float pEntityYaw, float pPartialTick, PoseStack pPoseStack, MultiBufferSource pBuffer, int pPackedLight) {
        pPoseStack.pushPose();
        pPoseStack.scale(-1.0f, -1.0f, 1.0f);
        float wrappedYawRot = Mth.lerp((float)pPartialTick, (float)((Projectile)pEntity).yRotO, (float)pEntity.getYRot());
        float pitchRot = Mth.lerp((float)pPartialTick, (float)((Projectile)pEntity).xRotO, (float)pEntity.getXRot());
        float offsetAge = (float)((Projectile)pEntity).tickCount + pPartialTick;
        this.parentModel.setupAnim(pEntity, 0.0f, 0.0f, offsetAge, wrappedYawRot, pitchRot);
        pPoseStack.translate(0.0, (double)(-this.getYRenderOffset(pEntity)), 0.0);
        this.applyModelRotation(pEntity, pPartialTick, pPoseStack, wrappedYawRot, pitchRot);
        boolean isVisible = this.isVisible(pEntity);
        boolean isTranslucent = this.isTranslucent(pEntity);
        boolean isGlowing = this.isGlowing(pEntity);
        RenderType curRenderType = this.getRenderType(pEntity, isVisible, isTranslucent, isGlowing);
        if (curRenderType != null) {
            VertexConsumer resultVertex = pBuffer.getBuffer(curRenderType);
            this.parentModel.renderToBuffer(pPoseStack, resultVertex, pPackedLight, this.getOverlayTextureCoords(pEntity), (float)this.getRed(pEntity, isTranslucent), (float)this.getGreen(pEntity, isTranslucent), (float)this.getBlue(pEntity, isTranslucent), (float)this.getAlpha(pEntity, isTranslucent))   /* GROID: 1.20.1's float colour */;
        }
        if (!this.renderLayers.isEmpty()) {
            this.renderLayers.forEach(curLayer -> curLayer.render(pPoseStack, pBuffer, pPackedLight, pEntity, 0.0f, 0.0f, pPartialTick, offsetAge, wrappedYawRot, pitchRot));
        }
        pPoseStack.popPose();
        this.baseRender(pEntity, pEntityYaw, pPartialTick, pPoseStack, pBuffer, pPackedLight);
    }

    public void baseRender(P pEntity, float pEntityYaw, float pPartialTick, PoseStack pPoseStack, MultiBufferSource pBuffer, int pPackedLight) {
        super.render(pEntity, pEntityYaw, pPartialTick, pPoseStack, pBuffer, pPackedLight);
    }

    public boolean shouldRotateTowardsMovementByDefault(P ownerProjectile) {
        return true;
    }

    protected void applyModelRotation(P pEntity, float pPartialTick, PoseStack pPoseStack, float wrappedYawRot, float pitchRot) {
        if (this.shouldRotateTowardsMovementByDefault(pEntity)) {
            pPoseStack.mulPose(Axis.YP.rotationDegrees(wrappedYawRot));
            pPoseStack.mulPose(Axis.ZP.rotationDegrees(pitchRot));
        }
    }

    public float getYRenderOffset(P ownerProjectile) {
        return 1.55f;
    }

    public int getPackedColor(P owner, boolean isTranslucent) {
        return FastColor.ARGB32.color((int)(this.getAlpha(owner, isTranslucent) * 255.0), (int)(this.getRed(owner, isTranslucent) * 255.0), (int)(this.getGreen(owner, isTranslucent) * 255.0), (int)(this.getBlue(owner, isTranslucent) * 255.0));
    }

    public float getAlpha(P owner, boolean isTranslucent) {
        return isTranslucent ? 0.15f : 1.0f;
    }

    public float getRed(P owner, boolean isTranslucent) {
        return 1.0f;
    }

    public float getGreen(P owner, boolean isTranslucent) {
        return 1.0f;
    }

    public float getBlue(P owner, boolean isTranslucent) {
        return 1.0f;
    }

    public int getOverlayTextureCoords(P owner) {
        return OverlayTexture.NO_OVERLAY;
    }

    public boolean isVisible(P owner) {
        return !owner.isInvisible();
    }

    public boolean isTranslucent(P owner) {
        return !this.isVisible(owner) && !owner.isInvisibleTo((Player)Minecraft.getInstance().player);
    }

    public boolean isGlowing(P owner) {
        return Minecraft.getInstance().shouldEntityAppearGlowing(owner);
    }

    @Nullable
    protected RenderType getRenderType(P owner, boolean isVisible, boolean isTranslucent, boolean isGlowing) {
        ResourceLocation parentTexLoc = this.getTextureLocation(owner);
        return isTranslucent ? RenderType.itemEntityTranslucentCull((ResourceLocation)parentTexLoc) : (isVisible ? this.parentModel.renderType(parentTexLoc) : (isGlowing ? RenderType.outline((ResourceLocation)parentTexLoc) : null));
    }

    public void addRenderLayer(RenderLayer<P, EM> layer) {
        this.renderLayers.add(layer);
    }

    @NotNull
    public EM getModel() {
        return this.parentModel;
    }
}

