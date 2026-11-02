package com.groid.cinematics.added.slopstrocity.content.entity.base;

import it.unimi.dsi.fastutil.ints.IntObjectImmutablePair;
import java.util.Map;
import net.minecraft.world.entity.AnimationState;

public interface WrappedAnimatable {
    public void playAnimation(String var1, boolean var2);

    public void stopAnimation(String var1);

    default public void playAnimation(String animationStateName) {
        this.playAnimation(animationStateName, false);
    }

    public void playAnimation(AnimationState var1, boolean var2);

    public void stopAnimation(AnimationState var1);

    default public void playAnimation(AnimationState animationState) {
        this.playAnimation(animationState, false);
    }

    default public AnimationState wrapState(String animationName) {
        return this.wrapState(animationName, -1);
    }

    public AnimationState wrapState(String var1, int var2);

    public Map<String, IntObjectImmutablePair<AnimationState>> getCachedAnimationStates();

    default public boolean requiresServerAnimationTicking() {
        return true;
    }
}

