package com.groid.cinematics.cinema.fx;

import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraftforge.fml.ModList;
import org.jetbrains.annotations.Nullable;

/**
 * A player actor's weapon work: a Player Animator animation (Better Combat's own swings, {@code bettercombat:two_handed_slash_horizontal_right}
 * and the rest) held at an exact tick, so a scene's clock drives it. Better Combat keeps its swings in {@code attack_animations/}, which Player
 * Animator's registry never loads, so those are read here with its own parser. Nothing without Player Animator.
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
            var data = animation(anim);
            if (data == null) {
                layer.setAnimation(null);
                return;
            }
            layer.setAnimation(new dev.kosmx.playerAnim.api.layered.KeyframeAnimationPlayer(data, Math.max(0, (int) Math.floor(ticks))));
        }

        private static final java.util.Map<String, java.util.Optional<dev.kosmx.playerAnim.core.data.KeyframeAnimation>> LOADED = new java.util.HashMap<>();

        /** The animation {@code ns:name}: Player Animator's registry, else {@code assets/ns/attack_animations/name.json} (Better Combat's). */
        @Nullable
        private static dev.kosmx.playerAnim.core.data.KeyframeAnimation animation(String anim) {
            var id = new net.minecraft.resources.ResourceLocation(anim);
            var reg = dev.kosmx.playerAnim.minecraftApi.PlayerAnimationRegistry.getAnimation(id);
            if (reg != null) return reg;
            return LOADED.computeIfAbsent(anim, k -> {
                var file = new net.minecraft.resources.ResourceLocation(id.getNamespace(), "attack_animations/" + id.getPath() + ".json");
                try {
                    var res = net.minecraft.client.Minecraft.getInstance().getResourceManager().getResource(file);
                    if (res.isEmpty()) return java.util.Optional.empty();
                    try (var in = res.get().open()) {
                        var list = dev.kosmx.playerAnim.core.data.gson.AnimationSerializing.deserializeAnimation(in);
                        return list.isEmpty() ? java.util.Optional.empty() : java.util.Optional.of(list.get(0));
                    }
                } catch (Exception e) {
                    com.groid.cinematics.GroidCinematics.LOG.warn("[cine] could not read the animation {}: {}", file, e.toString());
                    return java.util.Optional.empty();
                }
            }).orElse(null);
        }
    }
}
