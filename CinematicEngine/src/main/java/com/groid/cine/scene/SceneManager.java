package com.groid.cine.scene;

import com.groid.cine.CinematicEngine;
import com.groid.cine.EngineConfig;
import com.groid.cine.net.CineNet;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.function.DoubleSupplier;
import java.util.function.Function;

/**
 * The server's scenes. Starting one sends it to everyone in its audience ({@link SceneSpec.Audience}); players who come into it later are sent
 * it too, from where it is (they join it mid-way). Viewers out of reach are ferried to it if it asks ({@link Ferry}). Viewers are frozen by their
 * client, so the server keeps them from harm until it ends. A scene ends on its own clock or when its director stops it; the director's
 * {@code onEnd} always runs, the server shutting down included, so a boss held still is always let go. Operators can pause, step and seek a
 * scene's clock ({@link #pause}, {@link #step}, {@link #seek}).
 */
@Mod.EventBusSubscriber(modid = CinematicEngine.MOD_ID)
public final class SceneManager {
    private static final List<ActiveScene> SCENES = new ArrayList<>();
    private static final List<java.util.function.Predicate<ActiveScene>> QUIET = new ArrayList<>();

    /**
     * A mod's say over scenes that are never to be shown (a boss summoned by command): a scene {@code quiet} is true for is not shown to anyone
     * and runs to its end at once, as a skip does (its cues run, its {@code onEnd} runs), so what it holds is let go in the right state.
     */
    public static void quiet(java.util.function.Predicate<ActiveScene> quiet) {
        QUIET.add(quiet);
    }
    private static int nextId = 1;
    /** How far from a viewer mobs are held still while a scene plays. */
    private static final double FREEZE_RANGE = 64;
    /** Marks a mob this class holds, so one left held by a crash is let go when it loads. */
    private static final String FROZEN_TAG = "cine_frozen";
    /** The mobs held still now (their AI off), let go when no scene's viewer is near. */
    private static final Set<UUID> FROZEN = new HashSet<>();
    /** The NEARBY audience's reach when a scene names none: the engine's setting, unless a mod supplies its own. */
    private static DoubleSupplier defaultRange = EngineConfig.RANGE::get;

    /** A mod's followers of a player: those who watch every scene that player watches (none unless a mod names them). */
    private static Function<ServerPlayer, Collection<ServerPlayer>> followers = p -> List.of();

    private SceneManager() {}

    /**
     * Players who see what another sees (Groid World's battle view: those looking through {@code p}'s eyes): they watch every scene {@code p}
     * watches, joining it mid-way, from wherever they are (never ferried), and vote on its skip as any viewer does. A mod that ends such a
     * following calls {@link #drop}.
     */
    public static void followers(Function<ServerPlayer, Collection<ServerPlayer>> f) {
        followers = f;
    }

    /** {@code p} stops watching their scene now (a follower who has stopped following): it is put away on their screen, and they go home if ferried. */
    public static void drop(ServerPlayer p) {
        for (ActiveScene s : SCENES) {
            if (!s.viewers.remove(p.getUUID())) continue;
            s.skipVotes.remove(p.getUUID());
            CineNet.send(p, new CineNet.Stop(s.id));
            if (s.ferried.remove(p.getUUID())) Ferry.home(p);
        }
    }

    /** A mod's own setting for how near a scene's viewers must be (Groid World keeps its {@code scenes.range}). */
    public static void defaultRange(DoubleSupplier range) {
        defaultRange = range;
    }

    /** A scene for the players near {@code anchor} (see {@link SceneSpec} for any other audience). */
    public static ActiveScene start(ServerLevel level, String key, Vec3 anchor, float yaw, int duration,
                                    @Nullable ActiveScene.Ticker ticker, @Nullable Runnable onEnd) {
        return start(SceneSpec.of(level, key, anchor, yaw, duration).ticker(ticker).onEnd(onEnd));
    }

    /** Chunks held ready for a scene, by their middle; each lets go of itself after a while. */
    private static final net.minecraft.server.level.TicketType<net.minecraft.world.level.ChunkPos> SET =
            net.minecraft.server.level.TicketType.create("cinematicengine_set", java.util.Comparator.comparingLong(net.minecraft.world.level.ChunkPos::toLong), 400);

    /**
     * Loads the chunks within {@code radius} of {@code middle} in the background and holds them twenty seconds: called a few seconds before a scene is
     * shown somewhere nobody is, its first shots are of the place and not of a hole being filled in. {@link SceneSpec#prepare} does it for a scene's own.
     */
    public static void prepare(ServerLevel level, Vec3 middle, int radius) {
        var at = new net.minecraft.world.level.ChunkPos(net.minecraft.core.BlockPos.containing(middle));
        level.getChunkSource().addRegionTicket(SET, at, Math.min(radius, level.getServer().getPlayerList().getViewDistance()), at);
    }

    public static ActiveScene start(SceneSpec spec) {
        ActiveScene s = new ActiveScene(nextId++, spec);
        SCENES.add(s);
        for (var q : QUIET) {
            if (!q.test(s)) continue;
            s.skip = true;                                            // never shown: nobody is admitted, the next tick runs it out
            CinematicEngine.LOG.info("[cine] scene {} '{}' at {} is quiet: run out unseen", s.id, s.key, s.anchor);
            return s;
        }
        CinematicEngine.LOG.info("[cine] scene {} '{}' at {} in {} for {} ticks ({})", s.id, s.key, s.anchor, s.level.dimension().location(), s.duration(),
                spec.audience.name().toLowerCase());
        // those already here watch from the first tick; anyone to be ferried is moved after the levels have ticked
        admit(s, false);
        return s;
    }

    public static List<ActiveScene> active() {
        return SCENES;
    }

    @Nullable
    public static ActiveScene byId(int id) {
        for (ActiveScene s : SCENES) if (s.id == id) return s;
        return null;
    }

    /** A scene whose key starts with {@code prefix} is playing (the opening keeps the boss directors out of its way). */
    public static boolean anyActive(String prefix) {
        for (ActiveScene s : SCENES) if (!s.stopped && s.key.startsWith(prefix)) return true;
        return false;
    }

    @Nullable
    public static ActiveScene find(String key, Vec3 near, double within) {
        for (ActiveScene s : SCENES) {
            if (!s.stopped && s.key.equals(key) && s.anchor.distanceToSqr(near) <= within * within) return s;
        }
        return null;
    }

    public static boolean watching(ServerPlayer p) {
        for (ActiveScene s : SCENES) if (!s.stopped && s.level == p.level() && s.watching(p)) return true;
        return false;
    }

    @Nullable
    private static ActiveScene watched(ServerPlayer p) {
        for (ActiveScene s : SCENES) if (!s.stopped && s.watching(p)) return s;
        return null;
    }

    /** Puts {@code p} in scene {@code s}'s audience now (an operator's {@code view}), ferrying them if they are out of reach. */
    public static boolean join(ServerPlayer p, ActiveScene s) {
        if (s.stopped || s.watching(p) || watched(p) != null) return false;
        s.spec.listed.add(p.getUUID());
        if (far(p, s)) {
            if (!Ferry.send(p, s)) return false;
            s.ferried.add(p.getUUID());
        }
        s.viewers.add(p.getUUID());
        CineNet.send(p, s.startMessage());
        return true;
    }

    /** {@code p} leaves whatever scene they watch (logging out): out of its audience, and home if they were ferried. */
    static void leave(ServerPlayer p) {
        for (ActiveScene s : SCENES) {
            if (!s.viewers.remove(p.getUUID())) continue;
            s.skipVotes.remove(p.getUUID());
            s.ferried.remove(p.getUUID());
        }
    }

    private static boolean far(ServerPlayer p, ActiveScene s) {
        if (p.level() != s.level) return true;
        double beyond = EngineConfig.FERRY_BEYOND.get();
        return p.position().distanceToSqr(s.viewPoint()) > beyond * beyond;
    }

    private static boolean wanted(ServerPlayer p, ActiveScene s) {
        SceneSpec spec = s.spec;
        return switch (spec.audience) {
            case NEARBY -> {
                double r = spec.range > 0 ? spec.range : defaultRange.getAsDouble();
                yield p.level() == s.level && p.position().distanceToSqr(s.anchor) <= r * r;
            }
            case LEVEL -> p.level() == s.level;
            case SERVER -> true;
            case LISTED -> spec.listed.contains(p.getUUID());
        };
    }

    /** Everyone in the scene's audience not yet watching it is sent it; {@code ferry}: those out of reach are moved to it now too. */
    private static void admit(ActiveScene s, boolean ferry) {
        MinecraftServer server = s.level.getServer();
        for (ServerPlayer p : new ArrayList<>(server.getPlayerList().getPlayers())) {
            // spectators watch too, as anyone else does; they are never ferried
            if (s.viewers.contains(p.getUUID()) || Ferry.away(p) || !wanted(p, s)) continue;
            if (far(p, s)) {
                if (p.isSpectator()) continue;
                // out of reach: watched only by a ferrying scene, only once the levels have ticked, and never out of another scene
                if (!s.spec.ferry || !EngineConfig.FERRY.get() || !ferry || watched(p) != null) continue;
                if (!Ferry.send(p, s)) continue;
                s.ferried.add(p.getUUID());
            }
            s.viewers.add(p.getUUID());
            CineNet.send(p, s.startMessage());
        }
        // and those following a viewer, from where it is
        for (UUID id : new ArrayList<>(s.viewers)) {
            ServerPlayer v = server.getPlayerList().getPlayer(id);
            if (v == null) continue;
            for (ServerPlayer f : followers.apply(v)) {
                if (s.viewers.contains(f.getUUID()) || watched(f) != null) continue;
                s.viewers.add(f.getUUID());
                CineNet.send(f, s.startMessage());
            }
        }
    }

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level) || SCENES.isEmpty()) return;
        for (ActiveScene s : new ArrayList<>(SCENES)) {
            if (s.level != level) continue;
            if (s.paused && s.stepLeft <= 0 && !s.stopped && !s.skip) {
                s.hold();
                continue;
            }
            int t = s.tick();
            if (!s.stopped && s.ticker != null) {
                try {
                    s.ticker.tick(s, t);
                } catch (Throwable e) {
                    CinematicEngine.LOG.error("[cine] scene '{}' failed at tick {}; ending it", s.key, t, e);
                    s.stopped = true;
                }
            }
            if (s.stepLeft > 0 && --s.stepLeft == 0) clock(s);
            // every second, the server's tick: a client that ran ahead of a lagging server slows down to it
            else if (t % 20 == 0 && !s.paused) {
                for (ServerPlayer p : s.level.players()) {
                    if (s.viewers.contains(p.getUUID())) CineNet.send(p, new CineNet.Clock(s.id, t, false, true));
                }
            }
            if (!s.stopped) checkSkip(s);
            if (s.skip && !s.stopped) fastForward(s, t + 1);
            if (s.stopped || s.skip || t >= s.duration()) end(s);
        }
        if (level.getGameTime() % 5 == 0) freeze(level);
    }

    /**
     * Mobs near a scene's viewers stand still and drop their targets while it plays, so nothing is aggroed on the watchers (or loud) when they
     * are let go. Mobs that already have no AI (the scene's own cast, a boss held by its mod) are left as they are.
     */
    private static void freeze(ServerLevel level) {
        Set<UUID> hold = new HashSet<>();
        for (ActiveScene s : SCENES) {
            if (s.level != level || s.stopped || s.skip) continue;
            Entity subject = s.subject();
            for (ServerPlayer p : level.players()) {
                if (!s.viewers.contains(p.getUUID())) continue;
                for (Mob m : level.getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(FREEZE_RANGE))) {
                    if (m == subject || !m.isAlive()) continue;
                    if (!FROZEN.contains(m.getUUID())) {
                        if (m.isNoAi()) continue;
                        m.setNoAi(true);
                        m.addTag(FROZEN_TAG);
                        FROZEN.add(m.getUUID());
                    }
                    m.setTarget(null);
                    hold.add(m.getUUID());
                }
            }
        }
        for (UUID id : new ArrayList<>(FROZEN)) {
            if (hold.contains(id)) continue;
            Entity e = level.getEntity(id);
            if (e == null) {                                      // in another level, or gone: forgotten once no scene is left
                if (SCENES.isEmpty()) FROZEN.remove(id);
                continue;
            }
            FROZEN.remove(id);
            if (e instanceof Mob m && m.getTags().remove(FROZEN_TAG)) m.setNoAi(false);
        }
    }

    /** A mob saved while held (a crash mid-scene) wakes when it loads, unless a scene near it holds it again. */
    @SubscribeEvent
    public static void onJoin(net.minecraftforge.event.entity.EntityJoinLevelEvent e) {
        if (e.getLevel().isClientSide || !(e.getEntity() instanceof Mob m) || !m.getTags().contains(FROZEN_TAG) || FROZEN.contains(m.getUUID())) return;
        m.removeTag(FROZEN_TAG);
        m.setNoAi(false);
    }

    /** Joining: every five ticks, after the levels (a ferry moves a player between levels, never in the middle of one's tick). */
    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || SCENES.isEmpty() || event.getServer().getTickCount() % 5 != 0) return;
        for (ActiveScene s : new ArrayList<>(SCENES)) if (!s.stopped) admit(s, true);
    }

    /** The drop key is the skip key during a scene: a viewer drops nothing (backstop for a drop that slips past the client). */
    @SubscribeEvent
    public static void noDrops(net.minecraftforge.event.entity.item.ItemTossEvent e) {
        if (!(e.getPlayer() instanceof ServerPlayer p)) return;
        for (ActiveScene s : SCENES) {
            if (!s.stopped && s.watching(p)) {
                e.setCanceled(true);
                return;
            }
        }
    }

    /** A viewer starts or stops holding the skip key. */
    public static void vote(ServerPlayer p, int id, boolean on) {
        for (ActiveScene s : SCENES) {
            if (s.id != id || s.stopped || !s.watching(p)) continue;
            if (on) s.skipVotes.add(p.getUUID());
            else s.skipVotes.remove(p.getUUID());
            return;
        }
    }

    // ------------------------------------------------------------------ an operator's hold on the clock

    /** Holds (true) or lets go of (false) the scene's clock, on the server and on every viewer's screen. */
    public static void pause(ActiveScene s, boolean on) {
        s.paused = on;
        s.stepLeft = 0;
        clock(s);
    }

    /** A paused scene runs on {@code ticks} ticks, then holds again. */
    public static void step(ActiveScene s, int ticks) {
        if (!s.paused) pause(s, true);
        s.stepLeft = Math.max(1, ticks);
        for (ServerPlayer p : s.level.players()) {
            if (s.viewers.contains(p.getUUID())) CineNet.send(p, new CineNet.Clock(s.id, s.tick(), false, false));
        }
    }

    /**
     * Jumps the scene ahead to {@code tick}: the director's cues between run at once (as a skip runs them), the viewers' clocks are moved.
     * Only forward: what the server did (a boss spawned, a block placed) cannot be undone.
     */
    public static boolean seek(ActiveScene s, int tick) {
        int now = s.tick();
        if (tick <= now) return false;
        tick = Math.min(tick, s.duration());
        if (s.ticker != null) {
            try {
                for (int u = now + 1; u < tick && !s.stopped; u++) s.ticker.tick(s, u);
            } catch (Throwable e) {
                CinematicEngine.LOG.error("[cine] scene '{}' failed seeking; ending it", s.key, e);
                s.stopped = true;
            }
        }
        s.jump(tick - now);
        clock(s);
        return true;
    }

    private static void clock(ActiveScene s) {
        boolean held = s.paused && s.stepLeft <= 0;
        for (ServerPlayer p : s.level.players()) {
            if (s.viewers.contains(p.getUUID())) CineNet.send(p, new CineNet.Clock(s.id, s.tick(), held, false));
        }
    }

    /** Everyone still here holding the key skips; the count is told to the viewers when it changes. */
    private static void checkSkip(ActiveScene s) {
        int ready = 0, total = 0;
        List<UUID> voters = new ArrayList<>();
        for (ServerPlayer p : s.level.players()) {
            if (!s.viewers.contains(p.getUUID())) continue;
            total++;
            if (s.skipVotes.contains(p.getUUID())) {
                ready++;
                voters.add(p.getUUID());
            }
        }
        if (total > 0 && ready == total) {
            s.skip = true;
            return;
        }
        int hash = voters.hashCode();
        if (ready == s.lastReady && total == s.lastTotal && hash == s.lastVoteHash) return;
        s.lastReady = ready;
        s.lastTotal = total;
        s.lastVoteHash = hash;
        for (ServerPlayer p : s.level.players()) {
            if (s.viewers.contains(p.getUUID())) CineNet.send(p, new CineNet.SkipVotes(s.id, voters, total));
        }
    }

    /** The rest of the director's cues run at once (a boss is spawned, held, released as it would have been), then the scene ends as if it had run out. */
    private static void fastForward(ActiveScene s, int from) {
        CinematicEngine.LOG.info("[cine] scene {} '{}' skipped at tick {}", s.id, s.key, from - 1);
        if (s.ticker == null) return;
        try {
            for (int u = from; u <= s.duration() && !s.stopped; u++) s.ticker.tick(s, u);
        } catch (Throwable e) {
            CinematicEngine.LOG.error("[cine] scene '{}' failed skipping; ending it", s.key, e);
        }
    }

    private static void end(ActiveScene s) {
        SCENES.remove(s);
        s.stopped = true;
        freeze(s.level);
        for (ServerPlayer p : new ArrayList<>(s.level.players())) {
            if (s.viewers.contains(p.getUUID())) CineNet.send(p, new CineNet.Stop(s.id));
        }
        // the stop first, then home: the scene is put away on their screen before their level changes under it
        for (ServerPlayer p : new ArrayList<>(s.level.getServer().getPlayerList().getPlayers())) {
            if (s.ferried.contains(p.getUUID())) Ferry.home(p);
        }
        if (s.onEnd != null) {
            try {
                s.onEnd.run();
            } catch (Throwable e) {
                CinematicEngine.LOG.error("[cine] scene '{}' end hook failed", s.key, e);
            }
        }
        CinematicEngine.LOG.info("[cine] scene {} '{}' over at tick {}", s.id, s.key, s.tick());
    }

    /** No harm to anyone watching: they cannot move or answer back. */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onAttack(LivingAttackEvent event) {
        if (!SCENES.isEmpty() && event.getEntity() instanceof ServerPlayer p && watching(p)) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onStopping(ServerStoppingEvent event) {
        for (ActiveScene s : new ArrayList<>(SCENES)) end(s);
    }
}
