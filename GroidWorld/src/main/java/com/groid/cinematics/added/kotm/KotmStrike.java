package com.groid.cinematics.added.kotm;

import java.util.function.BiConsumer;
import java.util.function.Consumer;

/**
 * GROID 0.206 (docs/KOTM_OVERHAUL.md "Round five"): one physical blow of a beast's body: a jaw, a fist, a tail, a foot, its whole bulk. What it hits is
 * a band round the body in the body's own frame: from bearing {@link #a0} to {@link #a1} (degrees, 0 straight ahead, positive to its right), from
 * {@link #r0} to {@link #r1} blocks out from its middle, from {@link #y0} to {@link #y1} above its feet. The band is live from the animation's contact
 * frame ({@link #contact} ticks in) for {@link #active} ticks; a {@link #sweep} band travels from a0 to a1 over those ticks (a tail coming round, an arm
 * raking across) instead of all being live at once. Each foe is struck once per blow.
 * <p>
 * How it aims: during the wind-up the body turns after the quarry at most {@link #track} degrees a tick, toward where the quarry will be at contact
 * (its pace read off its last steps); from contact on it is committed ({@link #trackActive}, usually 0): a heavy blow goes where it was aimed, so
 * stepping out of a telegraphed swing works and standing in it does not. {@link #step} moves the body forward that many blocks a tick from
 * {@link #stepFrom} for {@link #stepTicks} (it steps into its swing, a lunge, a charge), and the band moves with it.
 * <p>
 * Server only: the beast decides what is hit; the clients only see the animation and the effects.
 */
public final class KotmStrike {
    String anim;
    int length = 20, contact = 10, active = 2;
    float a0 = -35, a1 = 35;
    double r0 = 0, r1 = 6, y0 = -1, y1 = 4;
    boolean sweep;
    float damage = 10;
    double out = 0.8, up = 0.35;
    boolean pierce, rootIt = true, alongSweep;
    float track = 14, trackActive;
    double step;
    int stepFrom = -1, stepTicks;
    BiConsumer<KotmBeast, net.minecraft.world.entity.LivingEntity> onHit;
    Consumer<KotmBeast> onContact;
    String fx;
    float shake;

    public static KotmStrike of(String anim, int length, int contact) {
        KotmStrike s = new KotmStrike();
        s.anim = anim;
        s.length = length;
        s.contact = contact;
        return s;
    }

    /** The band: bearings {@code a0..a1} (0 ahead, + right), {@code r0..r1} out from the middle, {@code y0..y1} over the feet. */
    public KotmStrike band(float a0, float a1, double r0, double r1, double y0, double y1) {
        this.reversed = a0 > a1;
        this.a0 = Math.min(a0, a1);
        this.a1 = Math.max(a0, a1);
        this.r0 = r0;
        this.r1 = r1;
        this.y0 = y0;
        this.y1 = y1;
        return this;
    }

    boolean reversed;

    /** Live for {@code ticks} from contact; {@code sweep}: the band's bearing travels a0 to a1 (in the order given to {@link #band}) over them. */
    public KotmStrike live(int ticks, boolean sweep) {
        this.active = Math.max(1, ticks);
        this.sweep = sweep;
        return this;
    }

    public KotmStrike damage(float d) {
        this.damage = d;
        return this;
    }

    /** Thrown {@code out} along the ground and {@code up}; {@code along}: the way the sweep travels instead of straight away from the body. */
    public KotmStrike knock(double out, double up, boolean along) {
        this.out = out;
        this.up = up;
        this.alongSweep = along;
        return this;
    }

    /** Degrees a tick it turns after the quarry in the wind-up, and after contact (0: committed). */
    public KotmStrike track(float windup, float active) {
        this.track = windup;
        this.trackActive = active;
        return this;
    }

    /** It moves {@code perTick} blocks a tick forward for {@code ticks} from tick {@code from}. */
    public KotmStrike step(double perTick, int from, int ticks) {
        this.step = perTick;
        this.stepFrom = from;
        this.stepTicks = ticks;
        return this;
    }

    /** Ignores the grace after the last blow (a crushing weight, a second fang). */
    public KotmStrike pierce() {
        this.pierce = true;
        return this;
    }

    /** Not rooted for the whole move (it keeps its legs: a swing on the run). */
    public KotmStrike free() {
        this.rootIt = false;
        return this;
    }

    public KotmStrike onHit(BiConsumer<KotmBeast, net.minecraft.world.entity.LivingEntity> f) {
        this.onHit = f;
        return this;
    }

    public KotmStrike onContact(Consumer<KotmBeast> f) {
        this.onContact = f;
        return this;
    }

    /** Its effect at contact (vfx/kotm/&lt;beast&gt;/&lt;name&gt;) at the band's middle, and a shake of that strength. */
    public KotmStrike impact(String fx, float shake) {
        this.fx = fx;
        this.shake = shake;
        return this;
    }

    public String anim() {
        return anim;
    }

    public int length() {
        return length;
    }

    /** How far from the body's edge the blow reaches (for the brain's pick), for a body {@code halfWidth} wide. */
    public double reachFromEdge(double halfWidth) {
        return Math.max(0.5, r1 + Math.max(0, stepTicks) * Math.max(0, step) - halfWidth - 0.4);
    }

    /** The band's bearing window at active tick {@code i} (0-based): the whole band, or this tick's slice of a sweep. */
    public float[] window(int i) {
        if (!sweep) return new float[] {a0, a1};
        float from = reversed ? a1 : a0, to = reversed ? a0 : a1, span = (to - from) / active;
        float s0 = from + span * i, s1 = from + span * (i + 1);
        // a slice overlaps the next a little so a quarry on the seam is not skipped
        float pad = Math.abs(span) * 0.25F;
        return new float[] {Math.min(s0, s1) - pad, Math.max(s0, s1) + pad};
    }

    // ---- the geometry (pure, tested by KotmStrikeTest) --------------------------------------------------------------------------------------

    /** Degrees off {@code yaw} (Minecraft's: 0 faces +z, 90 faces -x) to the point {@code dx, dz} away: 0 ahead, positive to the right. */
    public static double bearing(double yaw, double dx, double dz) {
        double want = Math.toDegrees(Math.atan2(dz, dx)) - 90.0;
        return wrap(want - yaw);
    }

    public static double wrap(double deg) {
        double d = deg % 360.0;
        if (d >= 180.0) d -= 360.0;
        if (d < -180.0) d += 360.0;
        return d;
    }

    /**
     * Whether a body of half width {@code tHalf} standing at {@code dx, dz} from the beast's middle, spanning {@code tMin..tMax} in height over the
     * beast's feet, is in a band ({@code b0..b1} degrees off {@code yaw}, {@code r0..r1} out, {@code y0..y1} up). The quarry's own width counts: its edge
     * in reach is in reach, at any bearing its width covers.
     */
    public static boolean inBand(double yaw, double dx, double dz, double tHalf, double tMin, double tMax, double b0, double b1, double r0, double r1, double y0, double y1) {
        if (tMax < y0 || tMin > y1) return false;
        double dist = Math.sqrt(dx * dx + dz * dz);
        if (dist - tHalf > r1 || dist + tHalf < r0) return false;
        if (b1 - b0 >= 359.0 || dist <= tHalf + 0.25) return r0 <= tHalf + 0.25 || b1 - b0 >= 359.0;
        double tol = Math.toDegrees(Math.atan2(tHalf, Math.max(0.5, dist)));
        double b = bearing(yaw, dx, dz);
        // -180 and 180 are the same bearing (dead behind): a band reaching either takes it, and a band given past 180 wraps
        for (double w : new double[] {b, b + 360, b - 360}) if (w >= b0 - tol && w <= b1 + tol) return true;
        return false;
    }
}
