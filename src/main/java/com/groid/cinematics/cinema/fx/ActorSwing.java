package com.groid.cinematics.cinema.fx;

import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraftforge.fml.ModList;
import org.jetbrains.annotations.Nullable;

/**
 * A player actor's weapon work: a Player Animator animation (Better Combat's own swings, {@code bettercombat:two_handed_slash_horizontal_right}
 * and the rest) held at an exact tick, so a scene's clock drives it. Nothing without Player Animator.
 */
public final class ActorSwing {
    private ActorSwing() {}

    /** {@code anim} at {@code ticks} into it on {@code p} for its next draw (null: none). */
    public static void set(AbstractClientPlayer p, @Nullable String anim, float ticks) {
        if (!ModList.get().isLoaded("playeranimator")) return;
        try {
            Impl.set(p, anim, ticks);
        } catch (Throwable ignored) {
            // an animation library that changed under us: the actor swings with the vanilla arm instead
        }
    }

    private static final class Impl {
        private static final java.util.Map<AbstractClientPlayer, dev.kosmx.playerAnim.api.layered.ModifierLayer<dev.kosmx.playerAnim.api.layered.IAnimation>> LAYERS =
                new java.util.WeakHashMap<>();

        static void set(AbstractClientPlayer p, @Nullable String anim, float ticks) {
            var layer = LAYERS.computeIfAbsent(p, k -> {
                var l = new dev.kosmx.playerAnim.api.layered.ModifierLayer<dev.kosmx.playerAnim.api.layered.IAnimation>();
                dev.kosmx.playerAnim.minecraftApi.PlayerAnimationAccess.getPlayerAnimLayer(k).addAnimLayer(2000, l);
                return l;
            });
            if (anim == null) {
                layer.setAnimation(null);
                return;
            }
            var data = dev.kosmx.playerAnim.minecraftApi.PlayerAnimationRegistry.getAnimation(new net.minecraft.resources.ResourceLocation(anim));
            if (data == null) {
                layer.setAnimation(null);
                return;
            }
            layer.setAnimation(new dev.kosmx.playerAnim.api.layered.KeyframeAnimationPlayer(data, Math.max(0, (int) Math.floor(ticks))));
        }
    }
}
