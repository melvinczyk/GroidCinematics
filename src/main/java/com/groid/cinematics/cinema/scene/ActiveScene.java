package com.groid.cinematics.cinema.scene;

import com.groid.cinematics.core.net.CineNetwork;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/** A scene running on the server: its clock, who is watching, and the boss-specific hooks that hold the boss through it. */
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
    /** Viewers holding the skip key right now; when every viewer is, the scene is fast-forwarded to its end. */
    final Set<UUID> skipVotes = new HashSet<>();
    boolean skip;
    int lastReady = -1, lastTotal = -1;
    int lastVoteHash;
    public boolean stopped;
    @Nullable final Ticker ticker;
    @Nullable final Runnable onEnd;

    ActiveScene(int id, String key, ServerLevel level, Vec3 anchor, float yaw, int duration, @Nullable Ticker ticker, @Nullable Runnable onEnd) {
        this.id = id;
        this.key = key;
        this.level = level;
        this.anchor = anchor;
        this.yaw = yaw;
        this.start = level.getGameTime();
        this.seed = level.random.nextLong();
        this.duration = duration;
        this.ticker = ticker;
        this.onEnd = onEnd;
    }

    public int tick() {
        return (int) (level.getGameTime() - start);
    }

    public int duration() {
        return duration;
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
            if (viewers.contains(p.getUUID())) CineNetwork.send(p, new CineNetwork.Subject(id, subject));
        }
    }

    /** Ends the scene at the next tick (an abort, or the boss gone). */
    public void stop() {
        stopped = true;
    }

    public boolean watching(ServerPlayer p) {
        return viewers.contains(p.getUUID());
    }

    CineNetwork.Start startMessage() {
        return new CineNetwork.Start(id, key, subject, anchor, yaw, start, duration, seed, tick());
    }
}
