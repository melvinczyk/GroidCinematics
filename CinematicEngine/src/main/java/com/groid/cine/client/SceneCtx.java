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
    /** The scene's time now, counted in client ticks from when it was first seen (fractional while it runs slow to let the server catch up). */
    private double clock;
    /** How far the clock moves each client tick: 1, or less while this client is ahead of a lagging server ({@link #sync}). */
    private double rate = 1;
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
        return (int) Math.floor(clock);
    }

    /**
     * Client tick: the scene's clock moves on by one. It is not read off the world's game time, which the server resets every second:
     * with the server behind, that rewound the scene a second at a time and replayed its cues and sounds over themselves.
     */
    void advance() {
        if (!paused) clock += rate;
    }

    /** {@code ticks} the game never ran (it hung longer than it makes up for): the scene is where it would be now. */
    void lost(int ticks) {
        if (paused) return;
        clock += ticks;
        // the server's clock came in with the hang's first tick and hurried the others: that much of it is made up already
        if (rate > 1) {
            clock -= GameClock.MOST * (rate - 1);
            rate = 1;
        }
    }

    /** The server moved the clock (a seek, a step, a pause). */
    void set(int tick, boolean held) {
        clock = tick;
        rate = 1;
        paused = held;
    }

    /**
     * The server's tick for the scene, sent every second: a client half a second or more ahead of a badly lagging server runs at half speed until
     * it is level again (smoothly, never rewound: its cues are not played twice), so the scene on screen keeps pace with what the server does in
     * it (the boss released, the next scene begun). One a little behind (a game that cannot keep twenty ticks a second) runs a tenth faster until it is
     * level: too little to see. It is never jumped forward from here; a hang is made up at once, on this side ({@link #lost}).
     */
    void sync(int serverTick) {
        if (paused) return;
        double drift = clock - serverTick;
        if (drift > 10) rate = 0.5;
        else if (drift < -3) rate = 1.1;
        else if (rate < 1 ? drift <= 0.5 : drift >= -0.5) rate = 1;
    }

    /** True while the clock runs slow to let the server catch up. */
    public boolean slowed() {
        return rate < 1;
    }

    public boolean paused() {
        return paused;
    }

    /** The scene's time now, in ticks, between ticks included. */
    public float time(float partial) {
        return paused ? (float) clock : (float) (clock + partial * rate);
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
