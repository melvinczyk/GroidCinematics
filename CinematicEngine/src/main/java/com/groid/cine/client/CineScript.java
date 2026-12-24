package com.groid.cine.client;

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

    /**
     * The camera at this exact frame ({@code partial} between ticks), or null to use {@link #shot}. A script that answers places the camera every
     * frame from its own path (as ReplayMod's camera paths do), so a fast spiral or whip is as smooth as the frame rate, never stepped at 20 a second.
     */
    @Nullable
    default Shot frameShot(SceneCtx c, float partial) {
        return null;
    }

    /** The world's own mobs (and other players) are not drawn while this is true: the scene's client-only actors are the only bodies on the stage. */
    default boolean hideMobs(SceneCtx c) {
        return false;
    }

    /** Whether this living thing of the world is hidden now ({@link #hideMobs} for all of them, unless a scene keeps some: its staged cast). */
    default boolean hides(SceneCtx c, net.minecraft.world.entity.Entity e) {
        return hideMobs(c);
    }

    /**
     * Names what the scene plays and shows, so that nothing is read from disk on its cue: called once as it starts ({@code c} is null when it is only
     * being made ready ahead, {@link ClientScenes#prepare}). A {@link Storyboard} names its own lines.
     */
    default void preload(@Nullable SceneCtx c, CinePreload p) {}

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

    /** The world's own sounds (ambience, weather, mobs, footsteps) are silenced through the scene: only its own are heard. */
    default boolean hushWorld(SceneCtx c) {
        return false;
    }

    /** The music playing is the scene's own (a band on its stage, a boss's song): it is not silenced. Without this no music plays under a scene. */
    default boolean keepsMusic(SceneCtx c) {
        return false;
    }

    /** Whether viewers may vote to skip it; false for a scene a client runs by itself from what it sees (no server scene to skip). */
    default boolean skippable(SceneCtx c) {
        return true;
    }

    /** A free, exact shot goes just where the script says, even against a wall (the author has placed it and seen it): the camera is not drawn off blocks. */
    default boolean untouched(SceneCtx c) {
        return false;
    }

    /** What the shot playing now is called, for the scene overlay ({@code /groid scene debug}); null if the script does not say. */
    @Nullable
    default String shotName(SceneCtx c) {
        return null;
    }

    /**
     * The camera at scene time {@code time}, worked out without side effects, so the director's view can draw where the camera is going; null if
     * the script cannot say ({@link Storyboard} always can).
     */
    @Nullable
    default Shot preview(SceneCtx c, float time) {
        return null;
    }

    /** The scene is over (on time or not): undo anything held on this side. */
    default void end(SceneCtx c) {}

    /**
     * {@code k}: 0 the world's own fog, 1 fully this one: closing in to {@code far} blocks, in colour r g b; {@code near} where it begins
     * (below 0: a tenth of {@code far}), so a subject can stand clear just in front of a wall of dark.
     */
    record Fog(float k, float far, float r, float g, float b, float near) {
        public Fog(float k, float far, float r, float g, float b) {
            this(k, far, r, g, b, -1);
        }
    }
}
