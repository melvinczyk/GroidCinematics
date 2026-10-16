package com.groid.cinematics.cinema.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * One scene's client half. Everything is worked out from the scene's clock ({@link SceneCtx#t()}), so every viewer sees the
 * same frame at the same moment and a player who walks in mid-way sees the scene from where it is.
 */
public interface CineScript {
    /** The camera this tick; null leaves the camera with the player (the scene runs on, the player sees it themselves). */
    @Nullable
    Shot shot(SceneCtx c);

    /** Once per scene tick, in order (ticks missed to lag are caught up): cues for sounds, particles, flashes, shakes. */
    default void tick(SceneCtx c, int t) {}

    /** World-space effects, drawn after particles, camera-relative ({@code cam} is the camera's position). */
    default void render(SceneCtx c, PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float partial) {}

    /** Over the letterbox: title cards and the like. */
    default void hud(SceneCtx c, GuiGraphics g, int w, int h, float partial) {}

    /** The world's fog through the scene, or null to leave it alone. */
    @Nullable
    default Fog fog(SceneCtx c, float partial) {
        return null;
    }

    /** Whether the player's own body is drawn (over-the-shoulder shots want it; most do not). */
    default boolean showSelf(SceneCtx c) {
        return false;
    }

    /** The scene is over (on time or not): undo anything held on this side. */
    default void end(SceneCtx c) {}

    /**
     * {@code k}: 0 the world's own fog, 1 fully this one: closing in to {@code far} blocks, in colour r g b.
     */
    record Fog(float k, float far, float r, float g, float b) {}
}
