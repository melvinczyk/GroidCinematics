package com.groid.cinematics.added.slopstrocity.network.s2c;

import com.groid.cinematics.added.slopstrocity.SlopstrocityMod;
import com.groid.cinematics.added.slopstrocity.api.vfx.ScreenShakeEffect;
import com.groid.cinematics.added.slopstrocity.content.entity.base.WrappedAnimatable;
import it.unimi.dsi.fastutil.ints.IntObjectImmutablePair;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

/**
 * GROID: client-only bodies of the s2c payload handlers. Kept out of the payload classes because reading {@code Minecraft.level} (a ClientLevel)
 * makes the verifier load a client class, which crashes a dedicated server when the payload is registered.
 */
final class SlopClientHandlers {
    private SlopClientHandlers() {}

    static void play(AnimationPlayPayload payload) {
        Level curLevel = Minecraft.getInstance().level;
        if (curLevel == null) return;
        Entity potentialOwner = curLevel.getEntity(payload.ownerEntityId());
        if (potentialOwner instanceof WrappedAnimatable wrappedAnimatable) {
            IntObjectImmutablePair<AnimationState> targetAnim = wrappedAnimatable.getCachedAnimationStates().get(payload.animationName());
            if (targetAnim != null && targetAnim.right() != null) {
                wrappedAnimatable.playAnimation(payload.animationName(), payload.forcePose());
            } else {
                SlopstrocityMod.LOGGER.warn("Attempted to play unknown animation: {}", payload.animationName());
            }
        } else {
            SlopstrocityMod.LOGGER.warn("Attempted to play animation for unknown entity: {}", payload.ownerEntityId());
        }
    }

    static void stop(AnimationStopPayload payload) {
        Level curLevel = Minecraft.getInstance().level;
        if (curLevel == null) return;
        Entity potentialOwner = curLevel.getEntity(payload.ownerEntityId());
        if (potentialOwner instanceof WrappedAnimatable wrappedAnimatable) {
            IntObjectImmutablePair<AnimationState> targetAnim = wrappedAnimatable.getCachedAnimationStates().get(payload.animationName());
            if (targetAnim != null && targetAnim.right() != null) {
                wrappedAnimatable.stopAnimation(payload.animationName());
            } else {
                SlopstrocityMod.LOGGER.warn("Attempted to stop unknown animation: {}", payload.animationName());
            }
        } else {
            SlopstrocityMod.LOGGER.warn("Attempted to stop animation for unknown entity: {}", payload.ownerEntityId());
        }
    }

    static void shake(ScreenShakePayload p) {
        new ScreenShakeEffect(p.originPos(), p.range(), p.magnitude(), p.duration(), p.fadeOut()).enqueue(Minecraft.getInstance().level);
    }
}
