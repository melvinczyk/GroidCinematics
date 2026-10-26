package com.groid.cinematics.wisp;

import com.groid.cine.scene.ActiveScene;
import com.groid.cine.scene.SceneSpec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * After Helvar is Entered: each player there gets a moment alone with their wisp (the user, 2026-10-26). It thanks them for killing him and
 * freeing every soul he kept, so they can rest; says goodbye and goes up into the dark... and comes straight back: it was never leaving.
 * <pre>
 *  arrive  it comes round in front of you, close
 *  did     "You did it. Helvar is gone."
 *  free    "Every soul he kept is free. They can finally rest."
 *  thank   "Thank you. For all of them."
 *  bye     "Goodbye, friend."
 *  leave   it rises away into the dark and is gone
 *  alone   you, alone, a long breath
 *  back    it drops back in front of you: "Do you really think I would leave you?"
 *  work    "We have a lot of work to do... and I'll be here for you, till the very end."
 * </pre>
 * The wisp itself is held by the server ({@link Wisp#hold}); the client films it ({@code client/WispFarewellScript}).
 */
public final class WispFarewell {
    public static final String KEY = "wisp_farewell";
    public static final int ARRIVE = 0, DID = 40, FREE = DID + 70, THANK = FREE + 100, BYE = THANK + 75, LEAVE = BYE + 50, GONE = LEAVE + 60,
            BACK = GONE + 80, REALLY = BACK + 16, WORK = REALLY + 85, END = WORK + 150;
    /** The lines, in order, with the tick each is said and how long it is shown. */
    public static final String[] LINES = {"did", "free", "thank", "bye", "really", "work"};
    public static final int[] AT = {DID, FREE, THANK, BYE, REALLY, WORK}, FOR = {64, 92, 66, 46, 78, 140};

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
        Vec3 away = eye.add(fwd.scale(9)).add(right.scale(-3)).add(0, 16, 0);
        Vec3 side = eye.add(right.scale(5)).add(fwd.scale(1.5)).add(0, 2.5, 0);
        ActiveScene s = SceneSpec.of(level, KEY, p.position(), yaw, END).players(List.of(p)).ticker((sc, t) -> {
            if (!w.isAlive()) return;
            Vec3 at;
            double bob = 0.08 * Math.sin(t * 0.12);
            if (t < LEAVE) at = from.lerp(near, ease(t / 30F)).add(0, bob, 0);
            else if (t < GONE) at = near.lerp(away, ease((t - LEAVE) / (float) (GONE - LEAVE - 10)));
            else if (t < BACK) at = away.add(0, 30, 0);                    // gone: out of sight, high above
            else at = side.lerp(near, ease((t - BACK) / 12F)).add(0, bob, 0);
            w.setInvisible(t >= GONE - 4 && t < BACK);
            w.hold(at);
            if (t == DID || t == BACK + 6) w.emote(Wisp.BOUNCE);
            if (t == BYE) w.emote(Wisp.DROOP);
            if (t == REALLY + 30) w.emote(Wisp.SPIN);
        }).onEnd(() -> {
            w.setInvisible(false);
            w.hold(null);
            w.stay(20 * 60);
        }).start();
        s.setSubject(w);
    }

    private static float ease(float k) {
        k = Mth.clamp(k, 0, 1);
        return k * k * (3 - 2 * k);
    }
}
