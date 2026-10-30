package com.groid.cinematics.compat.azazel;

import com.benji.netherman.entity.AzazelEntity;
import com.groid.cinematics.openhand.paimon.wop.WopBoot;
import com.groid.cinematics.openhand.paimon.wop.network.PaimonFxS2C;
import com.groid.cinematics.openhand.paimon.wop.network.PaimonNetwork;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * The Divine Chariot casting on Paimon's meshes: his ported workings' shapes and shader ({@code PaimonEntropyRenderer}), drawn in Azazel's
 * gold because the caster is not Paimon (the renderer's {@code gold}). Nothing new is drawn: a blade, a sun, a pillar, a crescent are Paimon's,
 * placed and timed by us. The client keys each shape by Paimon's working ({@code MoveId}'s ordinal) and its cue; the constants below name the
 * ones the Chariot uses. Paimon is registered only with GeckoLib ({@link WopBoot#active}); without it nothing is sent and the fight keeps
 * its own gold ({@link AzazelFx}).
 */
final class AzazelPaimonFx {
    /** Paimon's workings, by what the client draws for them. */
    static final int CLEAVE = 0, OBELISK = 1, COMET = 2, SUN = 4, HORIZON = 5, HALO = 6, EDICT = 7, THRONE = 8, PROCESSION = 9;
    /** Cues: the warning, the strike, the impact (shockwave, shards, a shake of the camera), a moving body, a held form, a running ring. */
    static final int TELL = 0, ACTIVE = 1, IMPACT = 2, FOLLOW = 3, SPECIAL = 4, WAVE = 5;
    /** Seeds the client reads for a special form: the sun gathering, the sun falling, its detonation; the towering pillar. */
    static final int SUN_GATHER = 9100, SUN_FALL = 9200, SUN_BURST = 9300, PILLAR = 7200;

    private record Fx(int move, int cue, float radius, int duration, int seed, long start) {}

    private static final Map<AzazelEntity, Map<Integer, Fx>> LIVE = new WeakHashMap<>();
    private static int serial;

    private AzazelPaimonFx() {}

    static boolean on() {
        return WopBoot.active;
    }

    /** Casts one shape for {@code duration} ticks; its id (to move it), or -1. */
    static int cast(AzazelEntity a, int move, int cue, Vec3 from, Vec3 to, float radius, int duration, int seed) {
        if (!on()) return -1;
        long now = a.level().getGameTime();
        Map<Integer, Fx> live = LIVE.computeIfAbsent(a, k -> new HashMap<>());
        live.values().removeIf(f -> now - f.start > f.duration);
        int id = ++serial;
        Fx f = new Fx(move, cue, Math.min(96F, radius), Math.max(1, Math.min(2200, duration)), seed, now);
        live.put(id, f);
        send(a, id, 0, f, from, to, 0);
        return id;
    }

    /** A shape cast at {@code at} pointing at {@code to} (impacts and held forms read no direction). */
    static int at(AzazelEntity a, int move, int cue, Vec3 at, float radius, int duration, int seed) {
        return cast(a, move, cue, at, at.add(0, 0.01, 0), radius, duration, seed);
    }

    /** Moves a live shape (a blade in flight, a beam that turns): sent at once, its age kept. */
    static void move(AzazelEntity a, int id, Vec3 from, Vec3 to) {
        Map<Integer, Fx> live = LIVE.get(a);
        Fx f = live == null ? null : live.get(id);
        if (f == null) return;
        int age = (int) (a.level().getGameTime() - f.start);
        if (age > f.duration) {
            live.remove(id);
            return;
        }
        send(a, id, 0, f, from, to, age);
    }

    static void remove(AzazelEntity a, int id) {
        Map<Integer, Fx> live = LIVE.get(a);
        Fx f = live == null ? null : live.remove(id);
        if (f != null) send(a, id, 1, f, a.position(), a.position(), 0);
    }

    /** Everything of his on Paimon's meshes gone (his fight over, or a scene taking him). */
    static void clear(AzazelEntity a) {
        Map<Integer, Fx> live = LIVE.remove(a);
        if (live == null || live.isEmpty() || !on()) return;
        send(a, 0, 2, new Fx(0, 0, 0, 1, 0, 0), a.position(), a.position(), 0);
    }

    private static void send(AzazelEntity a, int id, int op, Fx f, Vec3 from, Vec3 to, int age) {
        PaimonNetwork.tracking(a, new PaimonFxS2C(a.level().dimension().location(), a.getId(), a.getUUID(), id, op, f.move, f.cue, from, to,
                f.radius, Math.min(age, f.duration), f.duration, f.seed));
    }
}
