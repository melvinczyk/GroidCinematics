package com.groid.cinematics.added.slopstrocity.content.client.model.base;

import java.util.Objects;
import java.util.function.Function;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.KeyframeAnimations;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

public abstract class WrappedHierarchicalModel<E extends Entity>
extends HierarchicalModel<E> {
    /** GROID: HierarchicalModel's own scratch vector is private on 1.20.1. */
    private static final Vector3f ANIMATION_VECTOR_CACHE = new Vector3f();

    public WrappedHierarchicalModel(Function<ResourceLocation, RenderType> pRenderType) {
        super(pRenderType);
    }

    public WrappedHierarchicalModel() {
        super(RenderType::entityCutoutNoCull);
    }

    public void setupAnim(E pEntity, float pLimbSwing, float pLimbSwingAmount, float pAgeInTicks, float pNetHeadYaw, float pHeadPitch) {
        this.root().getAllParts().forEach(ModelPart::resetPose);
        this.applyHeadRotation(pNetHeadYaw, pHeadPitch);
    }

    protected void animate(AnimationState pAnimationState, AnimationDefinition pAnimationDefinition, float pAgeInTicks, float pSpeed) {
        this.animate(pAnimationState, pAnimationDefinition, pAnimationState.getAccumulatedTime(), 1.0f, pAgeInTicks, pSpeed);
    }

    protected void animate(AnimationState animState, AnimationDefinition animDefinition, long animTimeMilli, float interpolationScale, float tickAge, float animSpeedMultiplier) {
        animState.updateTime(tickAge, animSpeedMultiplier);
        animState.ifStarted(curAnimState -> KeyframeAnimations.animate((HierarchicalModel)this, (AnimationDefinition)animDefinition, (long)animTimeMilli, (float)interpolationScale, ANIMATION_VECTOR_CACHE));
    }

    protected void applyHeadRotation(float pNetHeadYaw, float pHeadPitch) {
        if (this.head() != null) {
            Objects.requireNonNull(this.head()).yRot = pNetHeadYaw * ((float)Math.PI / 180);
            Objects.requireNonNull(this.head()).xRot = pHeadPitch * ((float)Math.PI / 180);
        }
    }

    @Nullable
    public abstract ModelPart head();
}

