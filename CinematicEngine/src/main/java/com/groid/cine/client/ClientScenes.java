package com.groid.cine.client;

import com.groid.cine.CinematicEngine;
import com.groid.cine.net.CineNet;
import net.minecraft.client.Minecraft;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import java.util.function.Supplier;

/** The scene on this client's screen (one at a time: a newer one replaces it) and the scripts that film each kind. */
public final class ClientScenes {
    private static final Map<String, Supplier<CineScript>> SCRIPTS = new HashMap<>();
    /** Scene keys a mod wants played in silence (besides scripts that say so themselves, {@link CineScript#hushWorld}). */
    private static final List<Predicate<String>> HUSHED = new ArrayList<>();
    /** Ticks a scene may overrun its length before it is put away without a Stop (a lost packet must not hold you forever). */
    private static final int OVERRUN = 40;

    @Nullable private static SceneCtx ctx;
    @Nullable private static CineScript script;

    private ClientScenes() {}

    public static void register(String key, Supplier<CineScript> script) {
        SCRIPTS.put(key, script);
    }

    /** Scenes whose key passes {@code keys} silence the world's own sounds while they play. */
    public static void hush(Predicate<String> keys) {
        HUSHED.add(keys);
    }

    /** The scene playing now silences the world. */
    public static boolean hushed() {
        if (ctx == null || script == null) return false;
        if (script.hushWorld(ctx)) return true;
        for (Predicate<String> p : HUSHED) if (p.test(ctx.key)) return true;
        return false;
    }

    /** The scene playing now has music of its own ({@link CineScript#keepsMusic}). */
    static boolean keepsMusic() {
        return ctx != null && script != null && script.keepsMusic(ctx);
    }

    /** There is a scene, and its viewers may skip it ({@link CineScript#skippable}). */
    static boolean skippable() {
        return ctx != null && script != null && script.skippable(ctx);
    }

    /** The keys of every registered script, sorted (for commands and the overlay). */
    public static List<String> keys() {
        List<String> k = new ArrayList<>(SCRIPTS.keySet());
        k.sort(null);
        return k;
    }

    @Nullable
    public static SceneCtx ctx() {
        return ctx;
    }

    @Nullable
    public static CineScript script() {
        return script;
    }

    public static boolean running() {
        return ctx != null;
    }

    public static boolean running(String key) {
        return ctx != null && ctx.key.equals(key);
    }

    public static void start(CineNet.Start m) {
        Supplier<CineScript> make = SCRIPTS.get(m.key());
        if (make == null) {
            CinematicEngine.LOG.warn("[cine] no script for scene '{}'", m.key());
            return;
        }
        if (ctx != null) finish();
        ctx = new SceneCtx(m);
        script = make.get();
        try {
            script.preload(ctx, CinePreload.INSTANCE);
        } catch (Throwable e) {
            CinematicEngine.LOG.error("[cine] '{}' could not name what it plays", m.key(), e);
        }
        FrameTimes.started();
        hideNightVision();
        CineDebug.started(ctx);
        CinematicEngine.LOG.info("[cine] watching '{}' from tick {}", m.key(), ctx.t());
    }

    /** A scene of this kind is about to be shown (its boss is near, its door is opening): what it plays and shows is made ready now ({@link CineScript#preload}). */
    public static void prepare(String key) {
        Supplier<CineScript> make = SCRIPTS.get(key);
        if (make == null) return;
        try {
            make.get().preload(null, CinePreload.INSTANCE);
        } catch (Throwable e) {
            CinematicEngine.LOG.error("[cine] '{}' could not be made ready", key, e);
        }
    }

    public static void stop(int id) {
        if (ctx != null && ctx.id == id) finish();
    }

    /** The server moved or held the scene's clock: cues run on from the new tick (a seek forward catches up at most two seconds of them). */
    public static void clock(int id, int tick, boolean paused, boolean sync) {
        if (ctx == null || ctx.id != id) return;
        if (sync) {
            ctx.sync(tick);
            return;
        }
        if (tick < ctx.t()) ctx.lastTick = tick - 1;
        ctx.set(tick, paused);
        CineDebug.note((paused ? "held at " : "running from ") + tick);
    }

    public static void subject(int id, int entity) {
        if (ctx != null && ctx.id == id) ctx.subjectId = entity;
    }

    /** The local player's night vision, set aside while a scene plays: it lifts the whole lightmap and washes the graded scenes out. */
    @Nullable private static net.minecraft.world.effect.MobEffectInstance nightVision;

    private static void hideNightVision() {
        var p = Minecraft.getInstance().player;
        if (p == null) return;
        var fx = p.getEffect(net.minecraft.world.effect.MobEffects.NIGHT_VISION);
        if (fx == null) return;
        if (nightVision == null) nightVision = new net.minecraft.world.effect.MobEffectInstance(fx);
        p.removeEffectNoUpdate(net.minecraft.world.effect.MobEffects.NIGHT_VISION);
    }

    private static void restoreNightVision() {
        var fx = nightVision;
        nightVision = null;
        var p = Minecraft.getInstance().player;
        if (fx != null && p != null && !p.hasEffect(net.minecraft.world.effect.MobEffects.NIGHT_VISION)) p.forceAddEffect(fx, null);
    }

    private static void finish() {
        if (ctx != null && script != null) {
            FrameTimes.ended(ctx);
            try {
                script.end(ctx);
            } catch (Throwable e) {
                CinematicEngine.LOG.error("[cine] '{}' end failed", ctx.key, e);
            }
        }
        ctx = null;
        script = null;
        CineSound.stopRamps();
        CineHud.clearCaptions();
        restoreNightVision();
    }

    /** The longest hang whose cues are all still given, in ticks: a fade back from black must not be lost with it. */
    private static final int HANG = 200;

    /** Client tick: the script's cues for every scene tick since the last (caught up after a seek, at most two seconds' worth; after a hang, all of them). */
    static void tick() {
        Minecraft mc = Minecraft.getInstance();
        if (ctx == null) return;
        if (mc.level == null || mc.player == null) {
            finish();
            return;
        }
        ctx.advance();
        int lost = GameClock.lost();
        if (lost > 0 && !ctx.paused()) {
            CinematicEngine.LOG.info("[cine] '{}': the game hung at tick {}; {} ticks made up", ctx.key, ctx.t(), lost);
            ctx.lost(lost);
        }
        hideNightVision();
        int now = ctx.t();
        if (now > ctx.duration + OVERRUN) {
            finish();
            return;
        }
        if (ctx.lastTick == Integer.MIN_VALUE) ctx.lastTick = now - 1;
        int from = Math.max(ctx.lastTick + 1, now - (lost > 0 ? HANG : 40));
        try {
            for (int t = from; t <= now; t++) {
                CineSound.late(lost > 0 ? now - t : GameClock.late());
                script.tick(ctx, t);
            }
        } catch (Throwable e) {
            CinematicEngine.LOG.error("[cine] '{}' failed at tick {}; leaving it", ctx.key, now, e);
            finish();
            return;
        } finally {
            CineSound.late(0);
        }
        ctx.lastTick = now;
    }
}
