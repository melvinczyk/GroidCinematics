package com.groid.cinematics.view.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.PlayerItemInHandLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

/**
 * Player Animator (only class-loaded when it is installed): while the viewed player plays an animation that draws its whole body in first person
 * (Better Combat's swings, the armor powers), Player Animator draws that body for whatever entity the camera is on, the viewer's view included; the
 * game's own hands are then hidden for the local player, so {@link ViewHands} hides the viewed one's as well and the swing is seen as it is. Player
 * Animator draws only the held items of that body for the local player (no armor, cape or elytra round the camera); for the viewed one that is
 * done here, around its render ({@link ViewClient}'s render events).
 */
final class ViewAnims {
    private static final boolean LOADED = ModList.get().isLoaded("playeranimator");

    private static final Field LAYERS = ObfuscationReflectionHelper.findField(LivingEntityRenderer.class, "f_115291_");
    /** The renderer whose layers are cut down for this draw, and its full list to put back. */
    private static LivingEntityRenderer<?, ?> cut;
    private static List<Object> full;

    private ViewAnims() {}

    /** Before an entity is drawn: the viewed one's body in the point of view keeps only its held items, as the local player's does. */
    @SuppressWarnings("unchecked")
    static void pre(RenderLivingEvent.Pre<?, ?> e) {
        Minecraft mc = Minecraft.getInstance();
        if (cut != null || e.getEntity() != mc.getCameraEntity() || e.getEntity() != ViewClient.viewed() || !mc.options.getCameraType().isFirstPerson()
                || !drawsBody(e.getEntity())) return;
        try {
            List<Object> layers = (List<Object>) LAYERS.get(e.getRenderer());
            full = new ArrayList<>(layers);
            layers.removeIf(l -> l instanceof RenderLayer<?, ?> && !(l instanceof PlayerItemInHandLayer<?, ?>));
            cut = e.getRenderer();
        } catch (ReflectiveOperationException | RuntimeException ex) {
            cut = null;
        }
    }

    /** After it is drawn: its layers back. */
    @SuppressWarnings("unchecked")
    static void post() {
        if (cut == null) return;
        try {
            List<Object> layers = (List<Object>) LAYERS.get(cut);
            layers.clear();
            layers.addAll(full);
        } catch (ReflectiveOperationException ignored) {
        }
        cut = null;
        full = null;
    }

    /** Whether Player Animator draws {@code t}'s body in the point of view this frame. */
    static boolean drawsBody(LivingEntity t) {
        if (!LOADED || !(t instanceof AbstractClientPlayer)) return false;
        try {
            return Impl.drawsBody(t);
        } catch (Throwable ignored) {
            // an animation library that changed under us: the vanilla hands, as before
            return false;
        }
    }

    private static final class Impl {
        static boolean drawsBody(LivingEntity t) {
            return t instanceof dev.kosmx.playerAnim.impl.IAnimatedPlayer a
                    && a.playerAnimator_getAnimation().getFirstPersonMode() == dev.kosmx.playerAnim.api.firstPerson.FirstPersonMode.THIRD_PERSON_MODEL;
        }
    }
}
