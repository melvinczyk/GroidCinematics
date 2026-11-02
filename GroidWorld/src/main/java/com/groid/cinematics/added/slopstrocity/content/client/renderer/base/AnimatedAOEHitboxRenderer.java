package com.groid.cinematics.added.slopstrocity.content.client.renderer.base;

import com.mojang.blaze3d.vertex.PoseStack;
import com.groid.cinematics.added.slopstrocity.content.client.renderer.base.AnimatedEntityRenderer;
import com.groid.cinematics.added.slopstrocity.content.entity.base.AnimatableAOEEntity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

public abstract class AnimatedAOEHitboxRenderer<AAOEE extends AnimatableAOEEntity, AAOEEM extends EntityModel<AAOEE>>
extends AnimatedEntityRenderer<AAOEE, AAOEEM> {
    protected AnimatedAOEHitboxRenderer(EntityRendererProvider.Context pContext, AAOEEM parentModel) {
        super(pContext, parentModel);
    }

    @Override
    public void render(AAOEE pEntity, float pEntityYaw, float pPartialTick, PoseStack pPoseStack, MultiBufferSource pBuffer, int pPackedLight) {
        if (this.scaleByHitbox(pEntity)) {
            pPoseStack.scale(this.getXScale(pEntity), this.getYScale(pEntity), this.getZScale(pEntity));
        }
        super.render(pEntity, pEntityYaw, pPartialTick, pPoseStack, pBuffer, pPackedLight);
    }

    public float getXScale(AAOEE owner) {
        return ((AnimatableAOEEntity)owner).getRadius();
    }

    public float getYScale(AAOEE owner) {
        return ((AnimatableAOEEntity)owner).getRadius();
    }

    public float getZScale(AAOEE owner) {
        return ((AnimatableAOEEntity)owner).getRadius();
    }

    public boolean scaleByHitbox(AAOEE owner) {
        return false;
    }
}

