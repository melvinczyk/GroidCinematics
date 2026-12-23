package com.groid.cine.scene;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * Everything about a scene before it starts: what (its key), where (level, anchor, front), how long, its server hooks, and who watches it.
 *
 * <pre>
 * SceneSpec.of(nether, "ignis_intro", altar, yaw, 600).ticker(beats::tick).onEnd(release).start();             // the players near it
 * SceneSpec.of(nether, "helvar_rises", hall, 0, 400).audience(Audience.SERVER).ferry(true).start();           // everyone, wherever they are
 * SceneSpec.of(end, "vision", pillar, 90, 200).players(List.of(p)).viewPoint(pillar.add(0, 30, 0)).start();     // one player, taken there
 * </pre>
 */
public final class SceneSpec {
    /** Who is shown a scene. */
    public enum Audience {
        /** Players in the scene's level within its range of the anchor (the default; walking into range later joins mid-way). */
        NEARBY,
        /** Every player in the scene's level. */
        LEVEL,
        /** Every player on the server, in any dimension (those elsewhere are ferried, if the scene ferries). */
        SERVER,
        /** Only the players named ({@link #players}). */
        LISTED
    }

    final ServerLevel level;
    final String key;
    final Vec3 anchor;
    final float yaw;
    final int duration;
    @Nullable ActiveScene.Ticker ticker;
    @Nullable Runnable onEnd;
    Audience audience = Audience.NEARBY;
    /** Blocks; 0 = the engine's range (or the one a mod set, {@link SceneManager#defaultRange}). */
    double range;
    /** Viewers out of reach (another level, or farther than the engine's ferry distance) are moved to it and back. */
    boolean ferry;
    @Nullable Vec3 viewPoint;
    final Set<UUID> listed = new HashSet<>();

    private SceneSpec(ServerLevel level, String key, Vec3 anchor, float yaw, int duration) {
        this.level = level;
        this.key = key;
        this.anchor = anchor;
        this.yaw = yaw;
        this.duration = duration;
    }

    public static SceneSpec of(ServerLevel level, String key, Vec3 anchor, float yaw, int duration) {
        return new SceneSpec(level, key, anchor, yaw, duration);
    }

    /** Called every server tick of the scene (spawn the boss, hold him, release him on cue). */
    public SceneSpec ticker(@Nullable ActiveScene.Ticker t) {
        ticker = t;
        return this;
    }

    /** Always runs once when the scene ends, however it ends (on time, stopped, skipped, the server stopping). */
    public SceneSpec onEnd(@Nullable Runnable r) {
        onEnd = r;
        return this;
    }

    public SceneSpec audience(Audience a) {
        audience = a;
        if (a == Audience.SERVER || a == Audience.LISTED) ferry = true;
        return this;
    }

    /** The NEARBY audience's reach, in blocks. */
    public SceneSpec range(double blocks) {
        range = blocks;
        return this;
    }

    /** Viewers out of reach are moved to the scene as unseen ghosts and put back after (on by default for SERVER and LISTED audiences). */
    public SceneSpec ferry(boolean on) {
        ferry = on;
        return this;
    }

    /** Where ferried viewers' bodies wait through the scene (default: just over the anchor). Pick a point near the camera's shots: chunks load round it. */
    public SceneSpec viewPoint(Vec3 p) {
        viewPoint = p;
        return this;
    }

    /** Exactly these players watch (the audience becomes LISTED, and ferrying is on). */
    public SceneSpec players(Collection<ServerPlayer> players) {
        for (ServerPlayer p : players) listed.add(p.getUUID());
        audience = Audience.LISTED;
        ferry = true;
        return this;
    }

    /** Has the server load the scene's place now, round its anchor and its view point, without starting it: call it a few seconds before {@link #start}. */
    public SceneSpec prepare() {
        SceneManager.prepare(level, anchor, 8);
        if (viewPoint != null) SceneManager.prepare(level, viewPoint, 8);
        return this;
    }

    public ActiveScene start() {
        return SceneManager.start(this);
    }
}
