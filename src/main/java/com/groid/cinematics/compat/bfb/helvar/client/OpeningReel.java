package com.groid.cinematics.compat.bfb.helvar.client;

import com.groid.cinematics.cinema.client.CineScript;
import com.groid.cinematics.cinema.client.SceneCtx;
import com.groid.cinematics.cinema.client.Shot;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * One stretch of the opening, filmed from song time {@code s} (ticks from the start of the song, between ticks included). A reel draws only
 * what its cut at {@code s} shows, so every cut is a stage of its own.
 */
abstract class OpeningReel {
    final SceneCtx c;
    final Vec3 a, front, right;

    OpeningReel(SceneCtx c) {
        this.c = c;
        this.a = c.anchor;
        this.front = c.front;
        this.right = c.right;
    }

    /** The song ticks it films: from, to. */
    abstract float from();

    abstract float to();

    abstract Shot shot(float s);

    /** Once per song tick it covers (voices, embers). */
    void tick(int s) {}

    void render(float s, PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam) {}

    void hud(float s, GuiGraphics g, int w, int h) {}

    @Nullable
    CineScript.Fog fog(float s) {
        return null;
    }

    /** {@code anchor + front*f + right*r + up*u}. */
    Vec3 at(double f, double r, double u) {
        return c.at(f, r, u);
    }

    /** A point turned {@code deg} round the anchor from the front (positive toward the right), {@code dist} out, {@code u} up. */
    Vec3 round(double deg, double dist, double u) {
        double t = Math.toRadians(deg);
        return at(Math.cos(t) * dist, Math.sin(t) * dist, u);
    }

    /** As {@link #round} about {@code o} instead of the anchor. */
    Vec3 round(Vec3 o, double deg, double dist, double u) {
        double t = Math.toRadians(deg);
        return o.add(front.scale(Math.cos(t) * dist)).add(right.scale(Math.sin(t) * dist)).add(0, u, 0);
    }

    static Shot shot(Vec3 eye, Vec3 look, float fov, float roll) {
        return new Shot(eye, look, fov, roll, false).asExact();
    }

    static Shot shot(Vec3 eye, Vec3 look, float fov) {
        return shot(eye, look, fov, 0);
    }

    /** An exact shot kept off the walls (indoors: a crypt, a gate, his hall). */
    static Shot inside(Vec3 eye, Vec3 look, float fov, float roll) {
        return new Shot(eye, look, fov, roll, false, false, true);
    }

    /** Whether a living thing of the world is hidden while this reel plays (the world's mobs are; the cast is, when this reel says so). */
    boolean hides(float s, net.minecraft.world.entity.Entity e) {
        return !OpeningKit.onStage(e);
    }
}
