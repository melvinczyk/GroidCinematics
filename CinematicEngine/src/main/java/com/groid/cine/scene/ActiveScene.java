package com.groid.cine.scene;

import com.groid.cine.net.CineNet;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/** A scene running on the server: its clock, who is watching (and who was ferried in to), and the hooks that hold the boss through it. */
public final class ActiveScene {
    /** Called every server tick of the scene with its tick (0 = the first). */
    public interface Ticker {
        void tick(ActiveScene scene, int t);
    }

    public final int id;
    public final String key;
    public final ServerLevel level;
    public final Vec3 anchor;
    public final float yaw;
    public final long start;
    public final long seed;
    private int duration;
    private int subject = -1;
    final Set<UUID> viewers = new HashSet<>();
    /** Viewers moved here from elsewhere for the scene ({@link Ferry}); they are put back when it ends or they leave it. */
    final Set<UUID> ferried = new HashSet<>();
    /** Viewers holding the skip key right now; when every viewer is, the scene is fast-forwarded to its end. */
    final Set<UUID> skipVotes = new HashSet<>();
    boolean skip;
    int lastReady = -1, lastTotal = -1;
    int lastVoteHash;
    public boolean stopped;
    @Nullable final Ticker ticker;
    @Nullable final Runnable onEnd;
    final SceneSpec spec;
    /** Ticks the clock has been held or moved by an operator (paused, seeked): the scene's tick is the level's time less this. */
    private long shift;
    boolean paused;
    /** Ticks left to run before pausing again (an operator's step). */
    int stepLeft;

    ActiveScene(int id, SceneSpec spec) {
        this.id = id;
        this.spec = spec;
        this.key = spec.key;
        this.level = spec.level;
        this.anchor = spec.anchor;
        this.yaw = spec.yaw;
        this.start = level.getGameTime();
        this.seed = level.random.nextLong();
        this.duration = spec.duration;
        this.ticker = spec.ticker;
        this.onEnd = spec.onEnd;
    }

    /** The scene's tick now (0 at its start), held while it is paused. */
    public int tick() {
        return (int) (level.getGameTime() - start - shift);
    }

    public int duration() {
        return duration;
    }

    public boolean paused() {
        return paused;
    }

    /** Where ferried viewers stand through the scene: the spec's view point, or a little over the anchor. */
    public Vec3 viewPoint() {
        return spec.viewPoint != null ? spec.viewPoint : anchor.add(0, 1.5, 0);
    }

    public int subjectId() {
        return subject;
    }

    @Nullable
    public Entity subject() {
        return subject < 0 ? null : level.getEntity(subject);
    }

    /** Names the boss (he may not exist when the scene starts); everyone watching is told. */
    public void setSubject(Entity e) {
        subject = e.getId();
        for (ServerPlayer p : level.players()) {
            if (viewers.contains(p.getUUID())) CineNet.send(p, new CineNet.Subject(id, subject));
        }
    }

    /** Ends the scene at the next tick (an abort, or the boss gone). */
    public void stop() {
        stopped = true;
    }

    public boolean watching(ServerPlayer p) {
        return viewers.contains(p.getUUID());
    }

    public boolean ferried(ServerPlayer p) {
        return ferried.contains(p.getUUID());
    }

    /** The clock held one more tick (paused): the level's time moved on, the scene's did not. */
    void hold() {
        shift++;
    }

    /** The clock moved on by {@code ticks} at once (a seek). */
    void jump(int ticks) {
        shift -= ticks;
    }

    CineNet.Start startMessage() {
        return new CineNet.Start(id, key, subject, anchor, yaw, start, duration, seed, tick(), paused);
    }
}
