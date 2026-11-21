package com.groid.cinematics.wisp;

import com.groid.cine.scene.ActiveScene;
import com.groid.cine.scene.SceneSpec;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * After Helvar is Entered: each player there gets a moment alone with their wisp (the user, 2026-10-26). It thanks them for killing him and
 * freeing every soul he kept, so they can rest; says goodbye, as if for ever, and goes up into the dark... and comes straight back, happy,
 * dances round them, and stays.
 * <pre>
 *  arrive  it comes round in front of you, close
 *  did     "You did it. Helvar is gone."
 *  free    "Every soul he kept is free. They can finally rest."
 *  thank   "Thank you. For all of them."
 *  bye     its sad face: "Goodbye, friend."
 *  leave   it rises slowly; halfway up it stops and looks back at you; then it goes on up into the dark, fading, and is gone
 *  alone   you, alone, a long silence
 *  back    it pops back in front of you, its happy face: "...Do you really think I would leave you?"
 *  dance   round and round you, hopping, twirling, a flip, notes and a little tune
 *  work    "We have a lot of work to do. And I'll be here for you, till the very end."
 * </pre>
 * The wisp itself is held by the server ({@link Wisp#hold}); the client films it ({@code client/WispFarewellScript}).
 */
public final class WispFarewell {
    public static final String KEY = "wisp_farewell";
    public static final int ARRIVE = 0, DID = 40, FREE = DID + 75, THANK = FREE + 105, BYE = THANK + 85, LEAVE = BYE + 70, LOOK = LEAVE + 45,
            ONWARD = LOOK + 40, GONE = ONWARD + 60, BACK = GONE + 130, REALLY = BACK + 16, DANCE = REALLY + 70, WORK = DANCE + 130, END = WORK + 150;
    /** The lines, in order, with the tick each is said and how long it is shown. */
    public static final String[] LINES = {"did", "free", "thank", "bye", "really", "work"};
    public static final int[] AT = {DID, FREE, THANK, BYE, REALLY, WORK}, FOR = {64, 92, 66, 60, 70, 140};
    /** Its tune as it dances: semitones over F#, one every {@link #NOTE} ticks. */
    public static final int[] TUNE = {0, 4, 7, 12, 11, 7, 4, 7, 9, 12, 16, 12, 9, 7, 4, 0};
    public static final int NOTE = 8;

    private WispFarewell() {}

    /** Every player within {@code range} of {@code at} who is alive and playing, each in a scene of their own. */
    public static void startNear(ServerLevel level, Vec3 at, double range) {
        for (ServerPlayer p : level.players())
            if (p.isAlive() && !p.isSpectator() && p.position().distanceTo(at) < range) start(p);
    }

    public static void start(ServerPlayer p) {
        if (!(p.level() instanceof ServerLevel level)) return;
        Wisp w = Wisps.summonQuick(level, p);
        if (w == null) return;
        float yaw = p.getYRot();
        Vec3 fwd = Vec3.directionFromRotation(0, yaw), right = Vec3.directionFromRotation(0, yaw + 90);
        Vec3 eye = p.getEyePosition();
        Vec3 near = eye.add(fwd.scale(2.2)).add(0, -0.15, 0);
        Vec3 from = w.position();
        Vec3 half = eye.add(fwd.scale(3.5)).add(right.scale(-1)).add(0, 4, 0);
        Vec3 away = eye.add(fwd.scale(9)).add(right.scale(-3)).add(0, 18, 0);
        Vec3 center = eye.add(0, -0.3, 0);
        ActiveScene s = SceneSpec.of(level, KEY, p.position(), yaw, END).players(List.of(p)).ticker((sc, t) -> {
            if (!w.isAlive()) return;
            Vec3 at;
            double bob = 0.08 * Math.sin(t * 0.12);
            if (t < LEAVE) at = from.lerp(near, ease(t / 30F)).add(0, bob, 0);
            else if (t < LOOK) at = near.lerp(half, ease((t - LEAVE) / (float) (LOOK - LEAVE)));
            else if (t < ONWARD) at = half.add(0, 0.05 * Math.sin(t * 0.1), 0);                // it stops, and looks back at you
            else if (t < GONE) at = half.lerp(away, ease((t - ONWARD) / (float) (GONE - ONWARD - 6)));
            else if (t < BACK) at = away.add(0, 30, 0);                                       // gone: out of sight, high above
            else if (t < DANCE) at = near.add(right.scale(0.6)).add(0, 1.4, 0).lerp(near, ease((t - BACK) / 8F)).add(0, 0.15 * Math.abs(Math.sin(t * 0.3)), 0);
            else if (t < WORK) at = dance(center, fwd, right, t - DANCE).lerp(near, ease((t - (WORK - 14)) / 14F));
            else at = near.add(0, bob + 0.1 * Math.abs(Math.sin(t * 0.25)), 0);
            w.setInvisible(t >= GONE - 2 && t < BACK);
            w.hold(at);
            if (t == ARRIVE + 1) w.showFace(0);
            if (t == BYE - 10) w.showFace(-1);
            if (t == BACK) w.showFace(1);
            if (t == DID) w.emote(Wisp.NOD);
            if (t == BYE + 20) w.emote(Wisp.DROOP);
            if (t == LOOK + 8) w.emote(Wisp.LOOK);
            if (t == BACK + 2) w.emote(Wisp.BOUNCE);
            // the dance: a hop on every other note, a twirl, a flip at the top, a spin to finish
            int d = t - DANCE;
            if (d >= 0 && t < WORK) {
                if (d % (NOTE * 2) == 0) w.emote(d == NOTE * 8 ? Wisp.FLIP : d % (NOTE * 4) == 0 ? Wisp.TWIRL : Wisp.HOP);
                if (d % NOTE == 0) level.sendParticles(ParticleTypes.NOTE, w.getX(), w.getY() + 0.6, w.getZ(), 1, 0.2, 0.1, 0.2, (TUNE[(d / NOTE) % TUNE.length] % 24) / 24.0);
                if (d % 4 == 0) level.sendParticles(ParticleTypes.HAPPY_VILLAGER, w.getX(), w.getY() + 0.3, w.getZ(), 1, 0.2, 0.2, 0.2, 0.0);
            }
            if (t == WORK - 4) w.emote(Wisp.SPIN);
            if (t == REALLY + 26) level.sendParticles(ParticleTypes.HEART, w.getX(), w.getY() + 0.7, w.getZ(), 3, 0.3, 0.2, 0.3, 0.0);
            if (t == WORK + 70) level.sendParticles(ParticleTypes.HEART, w.getX(), w.getY() + 0.7, w.getZ(), 2, 0.3, 0.2, 0.3, 0.0);
        }).onEnd(() -> {
            w.setInvisible(false);
            w.hold(null);
            w.stay(20 * 60);
        }).start();
        s.setSubject(w);
    }

    /** Where it is {@code d} ticks into its dance: round and round you, bouncing, swinging out wide and in close. */
    static Vec3 dance(Vec3 center, Vec3 fwd, Vec3 right, int d) {
        double a = d * 0.11 + Math.PI / 2;                                     // starts in front of you
        double r = 1.7 + 0.35 * Math.sin(d * 0.07);
        double hop = 0.35 * Math.abs(Math.sin(Math.PI * d / (NOTE * 2.0)));
        Vec3 round = fwd.scale(Math.sin(a) * r).add(right.scale(Math.cos(a) * r));
        return center.add(round).add(0, 0.2 + hop, 0);
    }

    private static float ease(float k) {
        k = Mth.clamp(k, 0, 1);
        return k * k * (3 - 2 * k);
    }
}
