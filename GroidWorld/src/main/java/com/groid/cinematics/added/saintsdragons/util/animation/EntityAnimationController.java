package com.groid.cinematics.added.saintsdragons.util.animation;

import java.util.Map;
import net.minecraft.world.entity.LivingEntity;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.core.animatable.model.CoreGeoModel;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationProcessor;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.AnimationController.State;
import software.bernie.geckolib.core.keyframe.BoneAnimation;
import software.bernie.geckolib.core.state.BoneSnapshot;

public class EntityAnimationController<T extends LivingEntity & TickingGeoEntity> extends AnimationController<T> {
    private int lastPlaybackTick = Integer.MIN_VALUE;
    private Object animationResource;
    private boolean needsRenderSnapshots;

    public EntityAnimationController(T entity, String name, int transitionTicks, AnimationController.AnimationStateHandler<T> predicate) {
        super(entity, name, transitionTicks, predicate);
    }

    public final void tickPlayback(CoreGeoModel<T> model, AnimationState<T> state, Object resource) {
        if (((LivingEntity)this.animatable).level().isClientSide && this.lastPlaybackTick != ((LivingEntity)this.animatable).tickCount) {
            this.lastPlaybackTick = ((LivingEntity)this.animatable).tickCount;
            if (this.animationResource != null && this.animationResource != resource) {
                this.forceAnimationReset();
            }

            this.animationResource = resource;
            AnimationProcessor.QueuedAnimation previousAnimation = this.currentAnimation;
            this.isJustStarting = false;
            super.process(model, state.withController(this), Map.of(), Map.of(), state.animationTick, false);
            if (this.currentAnimation != previousAnimation) {
                this.needsRenderSnapshots = true;
            }

            this.onPlaybackTick(model, state);
        }
    }

    protected void onPlaybackTick(CoreGeoModel<T> model, AnimationState<T> state) {
    }

    public void process(CoreGeoModel<T> model, AnimationState<T> state, Map<String, CoreGeoBone> bones, Map<String, BoneSnapshot> snapshots, double seekTime, boolean crashWhenCantFindBone) {
        if (this.lastPlaybackTick != Integer.MIN_VALUE) {
            this.isJustStarting = false;
        }

        if (this.needsRenderSnapshots) {
            this.needsRenderSnapshots = false;
            if (this.animationState == State.TRANSITIONING && this.currentAnimation != null) {
                this.boneSnapshots.clear();

                for(BoneAnimation track : this.currentAnimation.animation().boneAnimations()) {
                    BoneSnapshot snapshot = (BoneSnapshot)snapshots.get(track.boneName());
                    if (snapshot != null) {
                        this.boneSnapshots.put(track.boneName(), BoneSnapshot.copy(snapshot));
                    }
                }
            }
        }

        super.process(model, state, bones, snapshots, seekTime, crashWhenCantFindBone);
    }
}
