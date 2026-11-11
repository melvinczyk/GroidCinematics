package com.groid.cinematics.added.beast;

import com.groid.cinematics.added.m3h.entity.*;
import com.groid.cinematics.added.unnamed.entity.*;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingEvent;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;

/**
 * GROID: how a ported beast (M3H, Unnamed Monster) moves its legs: they move as its body does, and its feet stay planted.
 * <p>
 * Each walk and run clip carries the beast at one ground speed: the speed its planted foot slides back under it, measured from the clip and the model at
 * the drawn size ({@code tools/beast_gait.py}; Anjanath walks at 3.2 blocks a second, sprints at 8.6). The originals played the run clip whenever the
 * beast was aggressive, at its one speed, whatever the body did: at 1.75x size the feet ran past the ground (Anjanath's sprint at 1.8x its body,
 * Zinogre's at 4x), or the body glided on (the M3H beasts chased at 9-21 blocks a second on 5 block-a-second clips).
 * <ul>
 * <li>{@link #tick} (client): how its body really moves, against the way it faces: ahead, aside, back, and how fast it turns. Its own last position:
 * the game resets {@code xo} to the current position just before each entity's tick, so {@code x - xo} read there is always 0 (0.199's first cut read
 * it, and every beast walked on its idle).</li>
 * <li>{@link #movement}: the "movement" controller's clip: idle (its own, or one of the living idles of {@code tools/gen_beast_anims.py}: looking round,
 * sniffing, shaking, calm; breathing hard, pawing, lashing its tail, in a fight), turning on the spot, a back-step, a sidestep, walk, trot or run.</li>
 * <li>{@link #rate}: that clip plays at body speed over clip speed (0.4-2.4), through {@link Controller}, which integrates the rate tick by tick:
 * GeckoLib's own speed handler multiplies the whole elapsed time, so a changing speed jerked the pose back and forth.</li>
 * <li>{@link #chase}: the fight goal's speed modifier that moves the body at its {@link Gait#chase} speed (blocks a second).</li>
 * <li>{@link #stride}: blocks between footfalls (half a cycle of the clip it is on), for {@link BeastFeel}.</li>
 * </ul>
 */
public final class BeastGait {
    private BeastGait() {}

    /**
     * {@code walkSpeed}/{@code runSpeed}: blocks a second the clip carries it; 0: the clip does not walk (a swim), played at 1. {@code run} may be null.
     * {@code pre}: the prefix of its generated clips ({@code g_trot}...), null with none.
     */
    public record Gait(String idle, String walk, double walkSpeed, double walkLen, String run, double runSpeed, double runLen, String death, double chase, String pre) {}

    private static final Map<Class<?>, Gait> GAITS = new IdentityHashMap<>();
    /** A beast's own idle and walk for when it is in a fight (null: its calm one), where its model has them (Rathalos' aggro stance). */
    private static final Map<Class<?>, String[]> FIGHT_LOOKS = new IdentityHashMap<>();

    private static void m3h(Class<?> c, double walk, double walkLen, double run, double runLen, double chase, boolean gen) {
        GAITS.put(c, new Gait("idle", "walk", walk, walkLen, run > 0 ? "run" : null, run, runLen, "death", chase, gen ? "" : null));
    }

    private static void um(Class<?> c, String n, double walk, double walkLen, String run, double runSpeed, double runLen, double chase) {
        String p = "animation." + n + ".";
        GAITS.put(c, new Gait(p + "idle", p + "walk", walk, walkLen, run == null ? null : p + run, runSpeed, runLen, null, chase, p));
    }

    static {
        // measured at BeastScale.K (tools/beast_gait.py; the M3H gallops are noisy, the value is the hind and fore feet's agreement)
        m3h(ArzurosEntity.class, 1.1, 3.0, 5.0, 1.46, 5.0, true);
        m3h(BariothEntity.class, 1.5, 2.5, 4.5, 1.0, 6.5, true);
        m3h(BasariosEntity.class, 1.3, 4.0, 5.0, 1.5, 4.0, true);
        m3h(BulldromeEntity.class, 4.4, 0.83, 0, 0, 6.0, false);
        m3h(BullfangoEntity.class, 2.9, 0.83, 0, 0, 5.5, false);
        m3h(NargacugaEntity.class, 2.3, 3.0, 10.0, 0.79, 7.5, true);
        m3h(RhenokaikaEntity.class, 1.4, 3.0, 5.5, 1.46, 5.0, true);
        m3h(TetsucabraEntity.class, 3.0, 2.0, 5.5, 1.17, 5.5, true);
        m3h(UragaanEntity.class, 1.4, 4.0, 2.8, 2.0, 3.8, true);
        m3h(ZamtriosEntity.class, 2.5, 1.67, 5.0, 1.0, 5.0, true);
        GAITS.put(PlesiothEntity.class, new Gait("idle", "swim", 0, 3.0, null, 0, 0, "death", 0, null));   // a swimmer: its own predicate and move control
        um(AnjanathEntity.class, "anjanath", 3.15, 2.0, "sprint", 8.6, 1.0, 6.0);
        um(BarrothEntity.class, "barroth", 3.7, 2.0, "run", 7.8, 1.25, 5.5);
        um(JadeBarrothEntity.class, "barroth", 4.0, 2.0, "run", 8.45, 1.25, 5.5);   // the same clips, drawn 1.3 not 1.2
        um(GreatGirrosEntity.class, "great_girros", 2.3, 1.25, null, 0, 0, 5.0);
        um(GreatJagrasEntity.class, "great_jagras", 4.3, 1.25, "run", 7.2, 0.75, 5.5);
        um(JyuratodusEntity.class, "jyuratodus", 1.9, 1.5, "sprint", 3.8, 0.75, 4.5);
        um(RathalosEntity.class, "rathalos", 4.3, 2.0, "sprint", 8.6, 1.0, 6.0);
        um(ZinogreEntity.class, "zinogre", 3.1, 2.0, "sprint", 18.0, 0.5, 8.5);
        um(StygianZinogreEntity.class, "zinogre", 3.2, 2.0, "sprint", 18.6, 0.5, 9.0);
        // MHEF and Dinosauria (added/mhef): their own walk and run, the generated trot, turns, steps and idles (prefix "")
        GAITS.put(com.groid.cinematics.added.mhef.MhefAnjanath.class, new Gait("idle", "walk", 6.3, 4.0, null, 0, 0, "death", 6.5, ""));
        GAITS.put(com.groid.cinematics.added.mhef.MhefRathalos.class, new Gait("idle_normal", "walk_normal", 3.1, 3.0, "charge_running", 11.6, 1.5, "death", 6.0, ""));
        FIGHT_LOOKS.put(com.groid.cinematics.added.mhef.MhefRathalos.class, new String[] {"idle_aggro", "walk_aggro"});
        GAITS.put(com.groid.cinematics.added.mhef.DinoTorvosaurus.class, new Gait("misc.idle", "move.walk", 4.6, 2.0, "move.run", 14.6, 0.75, "death", 8.0, ""));
        FIGHT_LOOKS.put(com.groid.cinematics.added.mhef.DinoTorvosaurus.class, new String[] {"misc.idle.alt", null});
        // KOTM (added/kotm): their own walk, played at the body's speed (the originals glided at 2-4x their feet), and the generated trot, turns,
        // steps and idles (tools/gen_beast_anims.py; KotmBeast.movement)
        GAITS.put(com.groid.cinematics.added.kotm.caligan.CaliganEntity.class, new Gait("idle", "walking", 2.4, 3.0, null, 0, 0, null, 0, ""));
        GAITS.put(com.groid.cinematics.added.kotm.skewdan.SkewdanEntity.class, new Gait("idle", "walking", 1.2, 4.0, null, 0, 0, null, 0, ""));
        GAITS.put(com.groid.cinematics.added.kotm.titanoserpant.TitanoserpantEntity.class, new Gait("idle", "walk", 1.4, 3.0, null, 0, 0, null, 0, ""));
        // measured (tools/beast_gait.py at the renderer's scale); Kinghog, Anguirus, Nostarion and Dragan plant no foot the tool can follow: from
        // their run clips and size
        GAITS.put(com.groid.cinematics.added.kotm.grugantuar.GrugantuarEntity.class, new Gait("idle", "walk", 2.9, 1.5, "run", 6.75, 0.93, null, 0, ""));
        GAITS.put(com.groid.cinematics.added.kotm.grumpzilla.GrumpzillaEntity.class, new Gait("idle", "walk", 4.4, 2.0, "run", 13.5, 1.24, null, 0, ""));
        GAITS.put(com.groid.cinematics.added.kotm.kinghog.KinghogEntity.class, new Gait("idle", "walk2", 3.0, 1.0, "run", 6.8, 0.62, null, 0, ""));
        GAITS.put(com.groid.cinematics.added.kotm.anguirus.AnguirusEntity.class, new Gait("idle", "walk", 2.5, 2.0, "run", 6.0, 1.24, null, 0, ""));
        GAITS.put(com.groid.cinematics.added.kotm.nostarion.NostarionEntity.class, new Gait("idle", "walk", 3.0, 4.0, "run", 8.0, 2.48, null, 0, ""));
        GAITS.put(com.groid.cinematics.added.kotm.jetoxuwar.JetOxuwarEntity.class, new Gait("idle", "walk", 5.5, 2.0, "run", 12.1, 1.24, null, 0, ""));
        GAITS.put(com.groid.cinematics.added.kotm.dragan.DraganEntity.class, new Gait("idle", "walk", 3.5, 5.6, "run", 9.0, 3.47, null, 0, ""));
        GAITS.put(com.groid.cinematics.added.kotm.vissiyah.VissiyahEntity.class, new Gait("idle", "walk", 6.6, 2.0, "run", 15.2, 1.24, null, 0, ""));
        GAITS.put(com.groid.cinematics.added.kotm.anglopine.AnglopineEntity.class, new Gait("idle", "walk", 1.2, 2.0, "run", 3.0, 1.24, null, 0, ""));
        GAITS.put(com.groid.cinematics.added.kotm.titanosalmon.TitanosalmonEntity.class, new Gait("idle", "walk", 1.65, 4.8, "run", 4.0, 2.98, null, 0, ""));
    }


    private static String look(Mob e, String calm, int i) {
        String[] f = e.isAggressive() ? FIGHT_LOOKS.get(e.getClass()) : null;
        return f != null && f[i] != null ? f[i] : calm;
    }

    public static Gait of(Entity e) {
        return e == null ? null : GAITS.get(e.getClass());
    }

    /** The generated clips' natural speeds, as a share of its walk's (tools/gen_beast_anims.py: their strides and cadences against the walk's). */
    private static final double TROT_K = 1.8, STRAFE_K = 0.6, BACK_K = 0.7, TURN_K = 0.5;

    // ------------------------------------------------------------------------------------------------------------------------ server

    /** Mob ground speed is 2.2 x 0.98 x s^2 blocks a tick for an input speed s (vanilla friction on a normal block). */
    private static final double GROUND = 2.2 * 0.98;

    /** The speed modifier that carries {@code mob} at its chase speed, or {@code fallback} if it has no gait. */
    public static double chase(Mob mob, double fallback) {
        Gait g = of(mob);
        if (g == null || g.chase() <= 0) return fallback;
        double attr = mob.getAttributeBaseValue(Attributes.MOVEMENT_SPEED);
        if (attr <= 0) return fallback;
        return Math.sqrt(g.chase() / 20.0 / GROUND) / attr;
    }

    /** Blocks walked between two footfalls on the clip that fits {@code bps} blocks a second; 0 with no gait. */
    public static double stride(Entity e, double bps) {
        Gait g = of(e);
        if (g == null || g.walkSpeed() <= 0) return 0;
        boolean run = g.run() != null && bps > Math.sqrt(g.walkSpeed() * g.runSpeed());
        return run ? g.runSpeed() * g.runLen() / 2.0 : g.walkSpeed() * g.walkLen() / 2.0;
    }

    // ------------------------------------------------------------------------------------------------------------------------ client

    static final int IDLE = 0, WALK = 1, RUN = 2, TROT = 3, STRAFE_L = 4, STRAFE_R = 5, BACKSTEP = 6, TURN_L = 7, TURN_R = 8;
    private static final String[] CALM = {null, "g_idle_look", "g_idle_sniff", "g_idle_shake"}, FIGHT = {null, "g_idle_breathe", "g_idle_paw", "g_idle_lash"};

    /**
     * Per beast, client: [0] ahead, [1] aside (blocks a tick, + its right), [2] turn (degrees a tick, + clockwise), all smoothed; [3] the clip state;
     * [4] [5] its last x and z, [6] its last body yaw, [7] whether those are set; [8] its idle variant, [9] the tick it is chosen again.
     */
    private static final Map<Entity, double[]> STATE = new WeakHashMap<>();

    private static double[] state(Entity e) {
        return STATE.computeIfAbsent(e, k -> new double[10]);
    }

    /** Each tick, client side: how its body moves, and the clip that fits. */
    public static void tick(LivingEvent.LivingTickEvent event) {
        LivingEntity e = event.getEntity();
        if (!e.level().isClientSide()) return;
        Gait g = of(e);
        if (g == null) return;
        double[] st = state(e);
        double dx = 0, dz = 0, dyaw = 0;
        if (st[7] != 0) {
            dx = e.getX() - st[4];
            dz = e.getZ() - st[5];
            dyaw = Mth.wrapDegrees(e.yBodyRot - st[6]);
        }
        if (dx * dx + dz * dz > 16) dx = dz = 0;   // a teleport
        st[4] = e.getX();
        st[5] = e.getZ();
        st[6] = e.yBodyRot;
        st[7] = 1;
        Vec3 f = BeastBody.forward(e);
        double ahead = dx * f.x + dz * f.z, right = dx * -f.z + dz * f.x;   // (-z, x) of the facing is its right hand in Minecraft's frame
        st[0] += (ahead - st[0]) * 0.35;
        st[1] += (right - st[1]) * 0.35;
        st[2] += (dyaw - st[2]) * 0.35;
        st[3] = choose(g, st, (int) st[3]);
        if ((int) st[3] == IDLE && e.tickCount >= st[9]) {   // a new idle now and then: it never stands like a statue
            st[8] = e.getRandom().nextInt(4);
            st[9] = e.tickCount + 50 + e.getRandom().nextInt(70);
        }
    }

    private static int choose(Gait g, double[] st, int now) {
        double bps = Math.sqrt(st[0] * st[0] + st[1] * st[1]) * 20.0;
        if (bps < (now == IDLE || now >= TURN_L ? 0.6 : 0.35)) {
            if (Math.abs(st[2]) > (now >= TURN_L ? 0.6 : 1.2) && g.pre() != null) return st[2] > 0 ? TURN_R : TURN_L;
            return IDLE;
        }
        if (g.pre() != null) {
            if (Math.abs(st[1]) > Math.max(Math.abs(st[0]) * (now == STRAFE_L || now == STRAFE_R ? 0.5 : 0.8), 0.012)) return st[1] > 0 ? STRAFE_R : STRAFE_L;
            if (st[0] < -0.012) return BACKSTEP;
        }
        // ahead: walk, trot, run by speed (each split the geometric mean of the two clips' speeds, with 10% each way of hysteresis)
        double walk = g.walkSpeed(), trot = g.pre() != null ? walk * TROT_K : 0, run = g.run() != null ? g.runSpeed() : 0;
        int gear = now == WALK || now == TROT || now == RUN ? now : WALK;
        double up = gear == WALK ? 1.1 : 0.9;
        if (trot > 0 && run > trot) {
            double a = Math.sqrt(walk * trot), b = Math.sqrt(trot * run);
            if (gear == WALK && bps > a * 1.1) gear = TROT;
            if (gear == TROT && bps < a * 0.9) gear = WALK;
            if (gear == TROT && bps > b * 1.1) gear = RUN;
            if (gear == RUN && bps < b * 0.9) gear = TROT;
            if (gear == WALK && bps > b * 1.1) gear = RUN;
        } else if (run > 0) {
            double a = Math.sqrt(walk * run);
            gear = gear == TROT ? WALK : gear;
            if (gear == WALK && bps > a * 1.1) gear = RUN;
            if (gear == RUN && bps < a * 0.9) gear = WALK;
        } else if (trot > 0) {
            double a = Math.sqrt(walk * trot);
            gear = gear == RUN ? TROT : gear;
            if (gear == WALK && bps > a * up) gear = TROT;
            if (gear == TROT && bps < a * 0.9) gear = WALK;
        } else gear = WALK;
        return gear;
    }

    private static final Map<String, RawAnimation> LOOPS = new java.util.concurrent.ConcurrentHashMap<>();

    private static PlayState loop(AnimationState<?> event, String clip) {
        return event.setAndContinue(LOOPS.computeIfAbsent(clip, c -> RawAnimation.begin().thenLoop(c)));
    }

    /** A beast with loops of its own (flight, swimming) that stand in for the gait while it returns one: played at its own speed. */
    public interface OwnLoop {
        String ownLoop();
    }

    /** The "movement" controller of a beast with a gait: nothing while a move plays, else its clip for how it moves. */
    public static PlayState movement(Mob e, AnimationState<?> event) {
        if (!"empty".equals(BeastParts.playing(e))) return PlayState.STOP;
        return gait(e, event);
    }

    /** Its clip for how it moves, for a beast that knows itself whether a move is playing (the KOTM beasts). */
    public static PlayState gait(Mob e, AnimationState<?> event) {
        Gait g = of(e);
        if (g == null) return PlayState.STOP;
        if (e.isDeadOrDying() && g.death() != null) return event.setAndContinue(RawAnimation.begin().thenPlay(g.death()));
        double[] st = state(e);
        String p = g.pre();
        return loop(event, switch ((int) st[3]) {
            case RUN -> g.run() != null ? g.run() : g.walk();
            case TROT -> p + "g_trot";
            case STRAFE_L -> p + "g_strafe_l";
            case STRAFE_R -> p + "g_strafe_r";
            case BACKSTEP -> p + "g_back";
            case TURN_L -> p + "g_turn_l";
            case TURN_R -> p + "g_turn_r";
            case WALK -> look(e, g.walk(), 1);
            default -> {
                String[] set = e.isAggressive() ? FIGHT : CALM;
                String v = p == null ? null : set[(int) st[8] % set.length];
                yield v == null ? look(e, g.idle(), 0) : p + v;
            }
        });
    }

    /** For the test log, client side: the clip it is on, its rate, its smoothed speed in blocks a second. */
    public static String describe(Entity e) {
        Gait g = of(e);
        if (g == null) return "-";
        double[] st = state(e);
        String[] names = {"idle", "walk", "run", "trot", "strafeL", "strafeR", "back", "turnL", "turnR"};
        return String.format(java.util.Locale.ROOT, "%s@%.2f(%.1fb/s %.1fdeg/t)", names[(int) st[3]], rate(e), Math.sqrt(st[0] * st[0] + st[1] * st[1]) * 20.0, st[2]);
    }

    /** The movement clip's play rate: body speed over the clip's own. */
    public static double rate(Object animatable) {
        if (!(animatable instanceof Entity e)) return 1.0;
        Gait g = of(e);
        if (g == null || g.walkSpeed() <= 0) return 1.0;
        if (e instanceof OwnLoop o && o.ownLoop() != null) return 1.0;
        if (e instanceof com.groid.cinematics.added.kotm.KotmBeast kb && kb.ownLoopPlaying() != null) return 1.0;
        double[] st = state(e);
        double walk = g.walkSpeed(), r;
        switch ((int) st[3]) {
            case WALK -> r = st[0] * 20.0 / walk;
            case TROT -> r = st[0] * 20.0 / (walk * TROT_K);
            case RUN -> r = st[0] * 20.0 / (g.run() != null ? g.runSpeed() : walk);
            case STRAFE_L, STRAFE_R -> r = Math.abs(st[1]) * 20.0 / (walk * STRAFE_K);
            case BACKSTEP -> r = -st[0] * 20.0 / (walk * BACK_K);
            case TURN_L, TURN_R -> {
                BeastBody.Profile p = BeastBody.of(e);
                r = Math.abs(st[2]) * Mth.DEG_TO_RAD * (p == null ? 1.0 : p.radius() * 0.8) * 20.0 / (walk * TURN_K);
            }
            default -> r = 1.0;
        }
        return Mth.clamp(r, 0.4, 2.4);
    }

    /**
     * The movement controller: plays at {@link #rate}, integrated tick by tick. GeckoLib's own handler returns {@code rate x (tick - offset)}, so a rate
     * that changes mid-loop moved the whole pose by the change times the time since the loop began (a beast speeding up jerked forward, slowing down ran
     * its legs backward).
     */
    public static final class Controller<T extends GeoAnimatable> extends AnimationController<T> {
        private double last = Double.NaN, acc;

        public Controller(T animatable, String name, int transition, AnimationStateHandler<T> handler) {
            super(animatable, name, transition, handler);
            this.setAnimationSpeedHandler(BeastGait::rate);
        }

        @Override
        protected double adjustTick(double tick) {
            if (this.shouldResetTick) {
                if (this.getAnimationState() != State.STOPPED) this.tickOffset = tick;
                this.shouldResetTick = false;
                this.last = tick;
                this.acc = 0;
                return 0;
            }
            double dt = Double.isNaN(this.last) ? 0 : Math.max(0, tick - this.last);
            this.last = tick;
            this.acc += dt * this.animationSpeedModifier.apply(this.animatable);
            return this.acc;
        }
    }
}
