package com.groid.cine.client;

import com.groid.cine.net.CineNet;
import net.minecraft.client.Minecraft;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/** A scene as this client knows it: the message it was started with, its clock, and its boss once he exists. */
public final class SceneCtx {
    public final int id;
    public final String key;
    /** The point the scene is staged round. */
    public final Vec3 anchor;
    /** The scene's front: horizontal, from the anchor towards whoever the scene faces. */
    public final Vec3 front;
    /** Its right (front turned a quarter clockwise seen from above). */
    public final Vec3 right;
    public final float yaw;
    public final long start;
    public final int duration;
    public final long seed;
    int subjectId;
    /** The scene's tick on this client when it was first seen (a scene joined late starts there). */
    int lastTick = Integer.MIN_VALUE;
    /** The scene's tick now, counted in client ticks from when it was first seen. */
    private int clock = Integer.MIN_VALUE;
    /** The clock is held (an operator paused the scene): no ticks pass, no cues run, the frame stands still. */
    boolean paused;

    SceneCtx(CineNet.Start m) {
        id = m.id();
        key = m.key();
        anchor = m.anchor();
        yaw = m.yaw();
        front = Vec3.directionFromRotation(0, m.yaw());
        right = new Vec3(-front.z, 0, front.x);
        start = m.start();
        duration = m.duration();
        seed = m.seed();
        subjectId = m.subject();
        // where the server says the scene is now: the clock runs on from there in client ticks
        clock = m.elapsed();
        paused = m.paused();
    }

    public Minecraft mc() {
        return Minecraft.getInstance();
    }

    /** The scene's tick now (0 at its start). */
    public int t() {
        if (clock == Integer.MIN_VALUE) {
            // (only for a context made without the server's tick)
            var level = Minecraft.getInstance().level;
            if (level == null) return 0;
            clock = (int) (level.getGameTime() - start);
        }
        return clock;
    }

    /**
     * Client tick: the scene's clock moves on by one. It is not read off the world's game time, which the server resets every second:
     * with the server behind, that rewound the scene a second at a time and replayed its cues and sounds over themselves.
     */
    void advance() {
        if (clock != Integer.MIN_VALUE && !paused) clock++;
    }

    /** The server moved the clock (a seek, a step, a pause). */
    void set(int tick, boolean held) {
        clock = tick;
        paused = held;
    }

    public boolean paused() {
        return paused;
    }

    /** The scene's time now, in ticks, between ticks included. */
    public float time(float partial) {
        return paused ? t() : t() + partial;
    }

    @Nullable
    public Entity subject() {
        var level = Minecraft.getInstance().level;
        return level == null || subjectId < 0 ? null : level.getEntity(subjectId);
    }

    /** A random source that gives every viewer the same numbers for the same {@code salt}. */
    public RandomSource random(long salt) {
        return RandomSource.create(seed * 31 + salt);
    }

    /** {@code anchor + front*f + right*r + up*u}. */
    public Vec3 at(double f, double r, double u) {
        return anchor.add(front.scale(f)).add(right.scale(r)).add(0, u, 0);
    }
}
