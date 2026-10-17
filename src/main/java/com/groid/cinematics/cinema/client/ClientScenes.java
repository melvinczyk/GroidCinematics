package com.groid.cinematics.cinema.client;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.core.net.CineNetwork;
import net.minecraft.client.Minecraft;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

/** The scene on this client's screen (one at a time: a newer one replaces it) and the scripts that film each kind. */
public final class ClientScenes {
    private static final Map<String, Supplier<CineScript>> SCRIPTS = new HashMap<>();
    /** Ticks a scene may overrun its length before it is put away without a Stop (a lost packet must not hold you forever). */
    private static final int OVERRUN = 40;

    @Nullable private static SceneCtx ctx;
    @Nullable private static CineScript script;

    private ClientScenes() {}

    public static void register(String key, Supplier<CineScript> script) {
        SCRIPTS.put(key, script);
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

    public static void start(CineNetwork.Start m) {
        Supplier<CineScript> make = SCRIPTS.get(m.key());
        if (make == null) {
            GroidCinematics.LOG.warn("[cine] no script for scene '{}'", m.key());
            return;
        }
        if (ctx != null) finish();
        ctx = new SceneCtx(m);
        script = make.get();
        hideNightVision();
        GroidCinematics.LOG.info("[cine] watching '{}' from tick {}", m.key(), ctx.t());
    }

    public static void stop(int id) {
        if (ctx != null && ctx.id == id) finish();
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
            try {
                script.end(ctx);
            } catch (Throwable e) {
                GroidCinematics.LOG.error("[cine] '{}' end failed", ctx.key, e);
            }
        }
        ctx = null;
        script = null;
        restoreNightVision();
    }

    /** Client tick: the script's cues for every scene tick since the last (caught up after lag, at most two seconds' worth). */
    static void tick() {
        Minecraft mc = Minecraft.getInstance();
        if (ctx == null) return;
        if (mc.level == null || mc.player == null) {
            finish();
            return;
        }
        ctx.advance();
        hideNightVision();
        int now = ctx.t();
        if (now > ctx.duration + OVERRUN) {
            finish();
            return;
        }
        if (ctx.lastTick == Integer.MIN_VALUE) ctx.lastTick = now - 1;
        int from = Math.max(ctx.lastTick + 1, now - 40);
        try {
            for (int t = from; t <= now; t++) script.tick(ctx, t);
        } catch (Throwable e) {
            GroidCinematics.LOG.error("[cine] '{}' failed at tick {}; leaving it", ctx.key, now, e);
            finish();
            return;
        }
        ctx.lastTick = now;
    }
}
