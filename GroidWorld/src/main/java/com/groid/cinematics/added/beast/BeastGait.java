package com.groid.cinematics.added.beast;

import com.groid.cinematics.added.m3h.entity.*;
import com.groid.cinematics.added.unnamed.entity.*;
import java.util.IdentityHashMap;
import java.util.Map;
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

    /**
     * GROID 0.269: beasts whose generated gait and idle clips are off (prowl, trot, gallop, circle, back-step, strafe, turn, wade, limps, idle variants):
     * they move on the mod's own idle, walk and run only, restored by {@code tools/restore_base_clips.py}. The IK generator's gaits sank the body and
     * whipped the legs a full turn (docs/beasts/BASE_CLIPS.md); a beast leaves this set only when its generated gaits pass that doc's checks.
     */
    private static final java.util.Set<Gait> ORIGINAL_GAIT = java.util.Collections.newSetFromMap(new IdentityHashMap<>());

    /** Whether its generated gait clips (g_trot, g_prowl...) play: it has them and it is not on its originals only. */
    public static boolean generatedGait(Gait g) {
        return g != null && g.pre() != null && !ORIGINAL_GAIT.contains(g);
    }

    private static void originalGait(Class<?>... cs) {
        for (Class<?> c : cs) ORIGINAL_GAIT.add(GAITS.get(c));
    }

    private static void m3h(Class<?> c, double walk, double walkLen, double run, double runLen, double chase, boolean gen) {
        GAITS.put(c, new Gait("idle", "walk", walk, walkLen, run > 0 ? "run" : null, run, runLen, "death", chase, gen ? "" : null));
    }

    /**
     * GROID 0.269: its regenerated gaits (g_walk, g_run: tools/regen_beast.py, the fixed library, beast_fidelity 0 FAIL) on the mod's own idle and death.
     * Speeds are the ones each gait was generated for (blocks a second at BeastScale.K 1.0), set by character (docs/beasts/PITFALLS.md P19);
     * chase = run / 0.55 (chase() reads ~0.55x low).
     */
    private static void gen(Class<?> c, String p, double walk, double walkLen, double run, double runLen) {
        GAITS.put(c, new Gait(p + "idle", p + "g_walk", walk, walkLen, run > 0 ? p + "g_run" : null, run, runLen, p + "death", run > 0 ? run / 0.55 : walk * 2, p));
    }

    private static void um(Class<?> c, String n, double walk, double walkLen, String run, double runSpeed, double runLen, double chase) {
        String p = "animation." + n + ".";
        GAITS.put(c, new Gait(p + "idle", p + "walk", walk, walkLen, run == null ? null : p + run, runSpeed, runLen, null, chase, p));
    }

    static {
        // measured at 1.75x (tools/beast_gait.py), divided by 1.75 for BeastScale.K 1.0 (0.255; re-measure each beast as it is redone; the M3H gallops are noisy, the value is the hind and fore feet's agreement)
        // GROID 0.259: its own IK set (tools/arzuros_anims.py): a bear: walk 2.2 over 1.5 s, a lumbering 8 b/s lope over 0.55 s (not a cat's 13); chase 14.5 (reads ~0.55x low)
        m3h(ArzurosEntity.class, 0.63, 3.0, 2.86, 1.46, 14.5, true);
        // GROID 0.258: its own IK set (tools/barioth_anims.py): walk 3.0 over 1.5 s, a 13 b/s bounding sprint over 0.40 s; chase 23.5 as Nargacuga's (reads ~0.55x low)
        m3h(BariothEntity.class, 0.86, 2.5, 2.57, 1.0, 23.5, true);
        // GROID 0.262 (tools/basarios_anims.py): a heavy rock wyvern: walk 1.47 over 1.4 s, a lumbering 6.5 b/s run over 0.75 s; chase 11.7 (reads ~0.55x low)
        m3h(BasariosEntity.class, 0.74, 4.0, 2.86, 1.5, 11.7, true);
        m3h(BulldromeEntity.class, 2.51, 0.83, 0, 0, 6.0, false);
        m3h(BullfangoEntity.class, 1.66, 0.83, 0, 0, 5.5, false);
        // GROID 0.255: its own IK set (tools/nargacuga_anims.py), at its original size: walk 3.0 over 1.5 s, a 13 b/s bounding sprint over
        // 0.36 s (13: the stride its legs reach at this size); chase 23.5 asks chase() for a real ~13 (it reads 0.55x low: ANIMATION_STYLE 10.4)
        m3h(NargacugaEntity.class, 1.3, 3.0, 5.7, 0.7917, 23.5, true);
        m3h(RhenokaikaEntity.class, 0.8, 3.0, 3.14, 1.46, 5.0, true);
        // GROID 0.267 (tools/tetsucabraremaster_anims.py): a heavy toad: walk 1.8 over 1.38 s, a 6.8 b/s lope over 0.5 s; chase 12.2 (reads ~0.55x low)
        m3h(TetsucabraEntity.class, 1.71, 2.0, 3.14, 1.1667, 12.2, true);
        // GROID 0.268 (tools/uragaanremaster_anims.py): a huge volcano brute: walk 1.4 over 1.4 s, a 6.0 b/s lumber over 0.75 s; chase 10.8 (reads ~0.55x low)
        m3h(UragaanEntity.class, 0.8, 4.0, 1.6, 2.0, 10.8, true);
        m3h(ZamtriosEntity.class, 1.43, 1.67, 2.86, 1.0, 5.0, true);
        // GROID 0.264 (tools/blangongaremaster_anims.py): walk 2.6 over 1.4 s, a 10 b/s run over 0.5 s; chase 18 (reads ~0.55x low)
        m3h(BlangongaEntity.class, 0.75, 2.0, 3.7, 0.8333, 18.0, true);   // was measured at the generic set   // 0.255: measured at 1.75x, divided by 1.75 for BeastScale.K 1.0 (hind feet 1.3 walking, 6.0 running)
        // GROID 0.258: its own IK set (tools/khezu_anims.py): walk 2.0 over 1.8 s, an 11 b/s run over 0.56 s; chase 20 asks chase() for a real ~11 (ANIMATION_STYLE 10.4)
        m3h(KhezuEntity.class, 1.69, 2.5833, 0, 0, 20.0, true);   // the mod's Khezu has no run
        // GROID 0.269: the eight re-rigged beasts move on the mod's own idle, walk and run again (tools/restore_base_clips.py); the speeds above are
        // those clips' (tools/beast_gait.py at K 1.0, as 0.255 measured them); chase (the character speed) unchanged. docs/beasts/BASE_CLIPS.md
        // GROID 0.269: every re-rigged beast regenerated with the fixed library (0 FAIL on tools/beast_fidelity.py) moves on its OWN tuned gaits again, under
        // new names (the mod's walk/run stay untouched beside them), at character speeds: a bear lumbers, the cats and the T-rex types are fast, Uragaan
        // walks slowly and rolls (UragaanRoll), the boars and Rhenokaika charge. Measured: the speed each gait was generated at, its clip length.
        gen(ArzurosEntity.class, "", 1.8, 0.9574, 6.5, 0.5463);
        gen(BariothEntity.class, "", 3.0, 0.8515, 13.0, 0.4);
        gen(BasariosEntity.class, "", 1.3, 1.4, 5.0, 0.7299);
        gen(BlangongaEntity.class, "", 2.4, 0.7659, 10.0, 0.4167);
        gen(KhezuEntity.class, "", 1.5, 1.5819, 4.5, 0.7);
        gen(NargacugaEntity.class, "", 3.0, 1.2387, 13.0, 0.36);
        gen(TetsucabraEntity.class, "", 1.8, 1.3729, 7.0, 0.4801);
        gen(UragaanEntity.class, "", 1.1, 1.8, 3.5, 0.8);
        gen(ZamtriosEntity.class, "", 1.6, 1.5, 6.0, 0.6);
        gen(RhenokaikaEntity.class, "", 1.6, 1.3801, 8.0, 0.5);
        gen(BulldromeEntity.class, "", 2.0, 1.0014, 9.0, 0.4);
        gen(BullfangoEntity.class, "", 2.2, 0.6069, 9.0, 0.2882);
        GAITS.put(DeepSeaSomnacanthEntity.class, new Gait("idle", "swim", 0, 1.5, null, 0, 0, "death", 0, null));   // a swimmer like the Plesioth
        GAITS.put(PlesiothEntity.class, new Gait("idle", "swim", 0, 3.0, null, 0, 0, "death", 0, null));   // a swimmer: its own predicate and move control
        um(AnjanathEntity.class, "anjanath", 1.8, 2.0, "sprint", 4.91, 1.0, 6.0);
        // GROID 0.270 (tools/um_base.py + tools/<beast>_anims.py, 0 FAIL on tools/beast_fidelity.py): re-rigged like Zinogre, their own gaits g_walk/g_run
        // at character speeds (a brute and the mud fish lumber, the lizard lopes, the Great Girros darts); the mod's idle, walk and run stay beside them
        gen(BarrothEntity.class, "animation.barroth.", 1.6, 1.6, 7.0, 0.8);
        gen(JadeBarrothEntity.class, "animation.barroth.", 1.73, 1.6, 7.58, 0.8);   // the same clips, drawn 1.3 not 1.2
        gen(GreatGirrosEntity.class, "animation.great_girros.", 2.8, 1.0812, 11.0, 0.5);
        gen(GreatJagrasEntity.class, "animation.great_jagras.", 2.2, 1.4, 8.0, 0.5);
        gen(JyuratodusEntity.class, "animation.jyuratodus.", 1.6, 1.6, 6.5, 0.8);
        um(RathalosEntity.class, "rathalos", 2.46, 2.0, "sprint", 4.91, 1.0, 6.0);
        // GROID 0.256: its own IK set (tools/zinogre_anims.py) at its drawn 1.4: walk 2.2 over 1.4 s, a 13 b/s rotary gallop over 0.42 s; chase
        // 23.5 asks chase() for a real ~13 (it reads 0.55x low: ANIMATION_STYLE 10.4). Stygian is drawn 1.45: the same clips cover 1.036x the ground
        // GROID 0.269: regenerated with the fixed library (its body sat 3.5-9 px low): g_walk / g_run, the UM's own idle back, a death into its own sleep pose
        gen(ZinogreEntity.class, "animation.zinogre.", 2.2, 1.4, 13.0, 0.42);
        gen(StygianZinogreEntity.class, "animation.zinogre.", 2.28, 1.4, 13.46, 0.42);
        // MHEF and Dinosauria (added/mhef): their own walk and run, the generated trot, turns, steps and idles (prefix "")
        // GROID 0.252: its own IK walk and run on the re-rigged model (tools/anjanath_anims.py measures them: walk 2.5, run 7.25 blocks a second)
        GAITS.put(com.groid.cinematics.added.mhef.MhefAnjanath.class, new Gait("idle", "walk", 1.43, 2.4, "run", 7.43, 0.75, "death", 23.5, ""));
        // ^ run: its 13 b/s sprint (players at 1.5x speed sprint ~8.4 b/s). chase 23.5: chase() over-reads the ground physics; measured in game
        //   (2026-11-14) a requested 13 gave 7.2 b/s (0.55x), so 23.5 asks for a real 13. TODO: recalibrate GROUND for every beast and test them all.
        // GROID 0.258: its own IK set (tools/rathalos_anims.py): walk 2.4 b/s over 1.9 s, a 12 b/s sprint over 0.62 s; chase 21.7 asks chase() for a real
        // ~12 (it reads 0.55x low: ANIMATION_STYLE 10.4). In a fight its own aggro idle and walk (FIGHT_LOOKS): the wings carried low and wide
        GAITS.put(com.groid.cinematics.added.mhef.MhefRathalos.class, new Gait("idle_normal", "walk_normal", 2.4, 1.9, "run", 12.0, 0.62, "death", 21.7, ""));
        FIGHT_LOOKS.put(com.groid.cinematics.added.mhef.MhefRathalos.class, new String[] {"idle_aggro", "walk_aggro"});
        GAITS.put(com.groid.cinematics.added.mhef.DinoTorvosaurus.class, new Gait("misc.idle", "move.walk", 2.63, 2.0, "move.run", 8.34, 0.75, "death", 8.0, ""));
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

    /** GROID: its fight look's clip (its own aggro idle or walk) if it has one and is fighting, else {@code calm} ({@code i}: 0 idle, 1 walk). */
    public static String fightLook(Mob e, String calm, int i) {
        return look(e, calm, i);
    }

    /** GROID (client): how its body moves, smoothed: ahead and aside (blocks a tick, + its right), turning (degrees a tick, + clockwise). */
    public static double[] motion(Entity e) {
        double[] st = state(e);
        return new double[] {st[0], st[1], st[2]};
    }

    /** GROID: the loop that stands in for its legs (flight, swimming), or null. */
    public static String ownLoop(Entity e) {
        if (e instanceof OwnLoop o) return o.ownLoop();
        if (e instanceof com.groid.cinematics.added.kotm.KotmBeast kb) return kb.ownLoopPlaying();
        return null;
    }

    public static Gait of(Entity e) {
        return e == null ? null : GAITS.get(e.getClass());
    }

    /** The generated clips' natural speeds, as a share of its walk's (tools/gen_beast_anims.py: their strides and cadences against the walk's). */
    private static final double TROT_K = 1.8, STRAFE_K = 0.6, BACK_K = 0.7, TURN_K = 0.5;
    /**
     * GROID: the slowest a stepping clip plays. It was 0.4: a body easing up from a stop (a beast coming out of a move at 1-2 blocks a second on a 6
     * block-a-second walk) stepped at 2.5 and its planted feet slid under it (20 GLIDE ticks in a 40 s Anjanath fight, all slow circling).
     */
    static final double MIN_RATE = 0.2;
    /** GROID: ticks for bones no controller drives to ease back to rest (BeastParts.BeastPartsHolder#getBoneResetTime). */
    public static final double BONE_RESET = 5;
    /** GROID: the blend between two moving loops that do not share one stride (its own walk and a generated trot): short, so the legs never freeze mid-step. */
    static final int LOOP_BLEND = 3;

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

    /** GROID: the speed modifier that carries {@code mob} at {@code bps} blocks a second on flat ground. */
    public static double speedFor(Mob mob, double bps) {
        double attr = mob.getAttributeValue(Attributes.MOVEMENT_SPEED);
        return attr <= 0 ? 1.0 : Math.sqrt(bps / 20.0 / GROUND) / attr;
    }

    public static double walkSpeed(Entity e) {
        Gait g = of(e);
        return g == null ? 3.0 : g.walkSpeed();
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
    private static final Map<Entity, double[]> STATE = BeastMaps.weak();

    private static double[] state(Entity e) {
        return STATE.computeIfAbsent(e, k -> new double[14]);
    }

    /** Last clip named by {@link #current}, per entity (server and client each their own), to restart its clock on a change. */
    private static final Map<Entity, String> CLIP = BeastMaps.weak();
    /** Dev: log each movement clip change on the client ({@code /groid beast gaitlog}). */
    public static volatile boolean LOG;
    private static final Map<Entity, String> VIS = BeastMaps.weak();

    /**
     * GROID (the Hunt): the movement clip it is on and how far into it (seconds, as a string), on either side, so the hit zones step with the legs:
     * the gait's clip (walk, trot, strafe, turn, the idles) or the Hunt's loop (limping, lying on its side, asleep). Null with no gait.
     */
    public static String[] current(Mob e) {
        Gait g = of(e);
        if (g == null) return null;
        double[] st = state(e);
        return new String[] {clipName(e, g, st), Double.toString(st[10])};
    }

    /** Each tick, both sides: how its body moves, and the clip that fits (the client plays it; the server's copy places the zones). */
    public static void tick(LivingEvent.LivingTickEvent event) {
        LivingEntity e = event.getEntity();
        Gait g = of(e);
        if (g == null) return;
        double[] st = state(e);
        double dx = 0, dz = 0, dyaw = 0;
        if (st[7] != 0) {
            dx = e.getX() - st[4];
            dz = e.getZ() - st[5];
            dyaw = Mth.wrapDegrees(e.getYRot() - st[6]);   // GROID: the synced yaw (the client's own body yaw wobbles as it eases toward it)
        }
        if (dx * dx + dz * dz > 16) dx = dz = 0;   // a teleport
        st[4] = e.getX();
        st[5] = e.getZ();
        st[6] = e.getYRot();
        st[7] = 1;
        Vec3 f = BeastBody.forward(e);
        double ahead = dx * f.x + dz * f.z, right = dx * -f.z + dz * f.x;   // (-z, x) of the facing is its right hand in Minecraft's frame
        st[0] += (ahead - st[0]) * 0.35;
        st[1] += (right - st[1]) * 0.35;
        st[2] += (dyaw - st[2]) * 0.35;
        // GROID: no hold on a gear: one stepping clip to the next carries its stride with no blend (Controller), so it changes the tick the body
        // does; a hold kept a clip the body had already left (a back-step clip on a body going forward: its rate pinned, a glide)
        st[3] = choose(g, st, (int) st[3]);
        if (e instanceof Mob hm) st[12] = huntCode(hm, g, st, (int) st[12]);
        if ((int) st[3] == IDLE && e.tickCount >= st[9]) {   // a new idle now and then: it never stands like a statue
            st[8] = e.getRandom().nextInt(4);
            st[9] = e.tickCount + 50 + e.getRandom().nextInt(70);
        }
        if (e instanceof Mob m) {   // the clip's own clock (zones): restarted on a new clip, advanced at its play rate
            String c = clipName(m, g, st);
            if (!c.equals(CLIP.get(e))) {
                if (LOG && e.level().isClientSide())
                    org.apache.logging.log4j.LogManager.getLogger("gait").info(String.format(java.util.Locale.ROOT, "[gait] %d t%d %s -> %s %.1fb/s turn %.1f rate %.2f proc %s",
                            e.getId(), e.tickCount, CLIP.get(e), c.substring(c.lastIndexOf('.') + 1), Math.sqrt(st[0] * st[0] + st[1] * st[1]) * 20.0, st[2], rate(e), BeastParts.playing(e)));
                CLIP.put(e, c);
                st[10] = 0;
            }
            st[10] += rate(e) / 20.0;
            if (LOG && e.level().isClientSide()) {   // dev: what is on screen (the move if one plays, else the gait), each change
                String vis = "empty".equals(BeastParts.playing(e)) ? c : BeastParts.playing(e);
                if (!vis.equals(VIS.get(e))) {
                    VIS.put(e, vis);
                    org.apache.logging.log4j.LogManager.getLogger("gait").info("[visclip] " + e.getId() + " t" + e.tickCount + " " + vis.substring(vis.lastIndexOf('.') + 1));
                }
            }
            if (LOG && e.level().isClientSide()) org.apache.logging.log4j.LogManager.getLogger("gait").info("[pose] " + e.getId() + " t" + e.tickCount + " " + BeastPose.describe(m) + " action " + BeastAnim.current(m));
            if (LOG && e.level().isClientSide() && "empty".equals(BeastParts.playing(e))) {   // dev: every tick the legs show, and whether they keep up
                double bps = Math.sqrt(st[0] * st[0] + st[1] * st[1]) * 20.0, r = rate(e);
                boolean glide = bps > 0.8 && (r >= 2.39 || r <= MIN_RATE + 0.01 || c.endsWith("idle") || c.contains("g_idle"));
                double mv = Math.toDegrees(Math.atan2(-(e.getX() - st[4] + 1e-9), e.getZ() - st[5] + 1e-9));
                org.apache.logging.log4j.LogManager.getLogger("gait").info(String.format(java.util.Locale.ROOT, "[gaittick] %d %s %.1f %.2f%s yRot %.0f body %.0f head %.0f st0 %.3f st1 %.3f", e.getId(),
                        c.substring(c.lastIndexOf('.') + 1), bps, r, glide ? " GLIDE" : "", Mth.wrapDegrees(e.getYRot()), Mth.wrapDegrees(e.yBodyRot), Mth.wrapDegrees(e.getYHeadRot()), st[0], st[1]));
            }
        }
    }

    private static int choose(Gait g, double[] st, int now) {
        double bps = Math.sqrt(st[0] * st[0] + st[1] * st[1]) * 20.0;
        if (bps < (now == IDLE || now >= TURN_L ? 0.6 : 0.35)) {
            if (Math.abs(st[2]) > (now >= TURN_L ? 0.6 : 1.2) && generatedGait(g)) return st[2] > 0 ? TURN_R : TURN_L;
            return IDLE;
        }
        if (generatedGait(g)) {
            if (Math.abs(st[1]) > Math.max(Math.abs(st[0]) * (now == STRAFE_L || now == STRAFE_R ? 0.5 : 0.8), 0.012)) return st[1] > 0 ? STRAFE_R : STRAFE_L;
            if (st[0] < -0.012) return BACKSTEP;
        }
        // ahead: walk, trot, run by speed (each split the geometric mean of the two clips' speeds, with 10% each way of hysteresis)
        double walk = g.walkSpeed(), trot = generatedGait(g) ? walk * TROT_K : 0, run = g.run() != null ? g.runSpeed() : 0;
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
        String hd = e.isDeadOrDying() && g.death() == null ? Hunt.death(e) : null;   // GROID: the Hunt's death, held (a beast with its own keeps it)
        if (hd != null) return event.setAndContinue(RawAnimation.begin().thenPlayAndHold(hd));
        if (e.isDeadOrDying() && g.death() != null) return event.setAndContinue(RawAnimation.begin().thenPlay(g.death()));
        return loop(event, clipName(e, g, state(e)));
    }

    private static String clipName(Mob e, Gait g, double[] st) {
        int gear = (int) st[3];
        String h = Hunt.loop(e, gear == WALK || gear == TROT || gear == RUN || gear == STRAFE_L || gear == STRAFE_R || gear == BACKSTEP, gear == RUN || gear == TROT);
        if (h != null && !(!generatedGait(g) && (h.contains("g_limp") || h.endsWith("g_bleed_idle") || h.endsWith("g_exhausted")))) return h;   // GROID: limping, lying on its side, asleep, hurt (no generated limp on its originals)
        String hg = huntGait(e, g, st);
        if (hg != null) return hg;   // GROID: prowling, circling, galloping
        String p = g.pre();
        return switch ((int) st[3]) {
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
                String v = !generatedGait(g) ? null : set[(int) st[8] % set.length];   // GROID 0.269: no generated idles on its originals
                yield v == null ? look(e, g.idle(), 0) : p + v;
            }
        };
    }

    /** For the test log, client side: the clip it is on, its rate, its smoothed speed in blocks a second. */
    public static String describe(Entity e) {
        Gait g = of(e);
        if (g == null) return "-";
        double[] st = state(e);
        String[] names = {"idle", "walk", "run", "trot", "strafeL", "strafeR", "back", "turnL", "turnR"};
        return String.format(java.util.Locale.ROOT, "%s@%.2f(%.1fb/s %.1fdeg/t)", names[(int) st[3]], rate(e), Math.sqrt(st[0] * st[0] + st[1] * st[1]) * 20.0, st[2]);
    }

    /** GROID (the Hunt): its fight gaits' natural speeds as a share of its walk (tools/hunt_anims.py builds them to these; tools/beast_gait.py measures). */
    static final double PROWL_K = 0.6, CIRCLE_K = 1.0, GALLOP_K = 2.9;

    /**
     * A Hunt beast's fight gaits, both sides: stalking its quarry at a walk (prowl), walking an arc round it (circle, by how fast it turns as it walks),
     * running flat out (gallop, past its trot). Null: the gait's own clip.
     */
    private static String huntGait(Mob e, Gait g, double[] st) {
        if (!Hunt.enabled(e) || !generatedGait(g)) return null;
        return switch ((int) st[12]) {
            case 1 -> g.pre() + "g_prowl";
            case 2 -> g.pre() + "g_circle_l";
            case 3 -> g.pre() + "g_circle_r";
            case 4 -> g.pre() + "g_gallop";
            default -> null;
        };
    }

    /** Which fight gait (0 none, 1 prowl, 2 circle left, 3 circle right, 4 gallop), with room either side of each threshold and a 10-tick hold. */
    private static int huntCode(Mob e, Gait g, double[] st, int now) {
        if (!Hunt.enabled(e) || !generatedGait(g)) return 0;
        int gear = (int) st[3];
        double bps = Math.sqrt(st[0] * st[0] + st[1] * st[1]) * 20.0, walk = g.walkSpeed(), turn = st[2];
        boolean fight = e.isAggressive() || e.getTarget() != null;
        double gallopAt = walk * (TROT_K + GALLOP_K) / 2;
        int want;
        if ((gear == RUN || gear == TROT) && bps > gallopAt * (now == 4 ? 0.85 : 1.1)) want = 4;
        else if (gear == WALK && fight && Math.abs(turn) > (now == 2 || now == 3 ? 0.6 : 1.4)) want = turn > 0 ? 3 : 2;
        else if (gear == WALK && fight && bps < walk * (now == 1 ? 0.95 : 0.75)) want = 1;
        else want = 0;
        return want;   // (thresholds with room either side; no hold, as above)
    }

    /** The movement clip's play rate: body speed over the clip's own. */
    public static double rate(Object animatable) {
        if (!(animatable instanceof Entity e)) return 1.0;
        Gait g = of(e);
        if (g == null || g.walkSpeed() <= 0) return 1.0;
        if (e instanceof Mob hm && Hunt.enabled(hm)) {   // GROID: the fight gaits play at body speed over their own
            String hg = huntGait(hm, g, state(e));
            if (hg != null) {
                double[] s = state(e);
                double bps = Math.sqrt(s[0] * s[0] + s[1] * s[1]) * 20.0;
                double k = hg.endsWith("g_gallop") ? GALLOP_K : hg.endsWith("g_prowl") ? PROWL_K : CIRCLE_K;
                return Mth.clamp(bps / (g.walkSpeed() * k), MIN_RATE, 2.4);
            }
        }
        if (e instanceof OwnLoop o && o.ownLoop() != null) return 1.0;
        if (e instanceof com.groid.cinematics.added.kotm.KotmBeast kb && kb.ownLoopPlaying() != null) return 1.0;
        double[] st = state(e);
        double walk = g.walkSpeed(), r;
        Hunt.State hs = Hunt.peek(e);
        if (hs != null && e instanceof Mob m && Hunt.loop(m, true, false) != null) {   // GROID: a Hunt loop: a limp steps at its own pace, lying and sleeping at 1
            int gear = (int) st[3];
            boolean moving = gear == WALK || gear == TROT || gear == RUN || gear == STRAFE_L || gear == STRAFE_R || gear == BACKSTEP;
            if (hs.act == Hunt.Act.DOWN || hs.act == Hunt.Act.SLEEP || hs.act == Hunt.Act.BED || !moving || hs.limp == 0) return 1.0;
            return Mth.clamp(Math.sqrt(st[0] * st[0] + st[1] * st[1]) * 20.0 / (walk * (gear == RUN || gear == TROT ? 1.6 : 0.8)), MIN_RATE, 2.4);
        }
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
        return Mth.clamp(r, MIN_RATE, 2.4);
    }

    /**
     * The movement controller: plays at {@link #rate}, integrated tick by tick. GeckoLib's own handler returns {@code rate x (tick - offset)}, so a rate
     * that changes mid-loop moved the whole pose by the change times the time since the loop began (a beast speeding up jerked forward, slowing down ran
     * its legs backward).
     */
    public static final class Controller<T extends GeoAnimatable> extends AnimationController<T> {
        private double last = Double.NaN, acc;
        private final int baseTransition;
        /** GROID: how far through its stride the current loop is (0-1), and the stride to carry into the next clip (-1: none). */
        private double phase, carry = -1;
        private String playing, carryTo;

        public Controller(T animatable, String name, int transition, AnimationStateHandler<T> handler) {
            super(animatable, name, transition, handler);
            this.baseTransition = transition;
            this.setAnimationSpeedHandler(BeastGait::rate);
        }

        /**
         * GROID: from one stepping loop to another (walk-family clips of the generated set: trot, strafe, back, turn, prowl, circle, gallop, the
         * limps) the feet carry on where they were: no blend (the legs froze through it) and the new clip starts at the same point of the stride
         * (all are built on one stride, tools/gen_beast_anims.g_gait). Any other change blends as before.
         */
        @Override
        public void setAnimation(RawAnimation raw) {
            String next = raw == null || raw.getAnimationStages().isEmpty() ? null : raw.getAnimationStages().get(0).animationName();
            if (next != null && !next.equals(this.playing)) {
                boolean stride = stride(this.playing) && stride(next);
                this.transitionLength = stride ? 0 : moving(this.playing) && moving(next) ? Math.min(LOOP_BLEND, this.baseTransition) : this.baseTransition;
                this.carry = stride ? this.phase : -1;
                this.carryTo = stride ? next : null;
                this.playing = next;
            }
            super.setAnimation(raw);
        }

        static boolean stride(String n) {
            if (n == null) return false;
            int i = n.lastIndexOf("g_");
            if (i < 0) return false;
            String c = n.substring(i);
            return c.equals("g_trot") || c.startsWith("g_strafe") || c.equals("g_back") || c.startsWith("g_turn") || c.equals("g_prowl")
                    || c.startsWith("g_circle") || c.equals("g_gallop") || c.startsWith("g_limp");
        }

        /** A loop the feet travel on: the stepping set, or the beast's own walk, run, sprint or swim. */
        static boolean moving(String n) {
            if (n == null) return false;
            if (stride(n)) return true;
            String c = n.substring(n.lastIndexOf('.') + 1).toLowerCase(java.util.Locale.ROOT);
            if (c.startsWith("g_")) c = c.substring(2);   // GROID 0.269: the regenerated g_walk / g_run / g_sprint are the beast's walk and run
            return c.startsWith("walk") || c.startsWith("run") || c.startsWith("sprint") || c.startsWith("swim") || c.startsWith("charge_running");
        }

        @Override
        protected double adjustTick(double tick) {
            if (this.shouldResetTick) {
                if (this.getAnimationState() != State.STOPPED) this.tickOffset = tick;
                this.shouldResetTick = false;
                this.last = tick;
                this.acc = 0;
                if (this.carry >= 0 && this.currentAnimation != null && this.currentAnimation.animation().name().equals(this.carryTo)) {
                    this.acc = this.carry * this.currentAnimation.animation().length();   // the stride carried on
                    this.carry = -1;
                }
                return this.acc;
            }
            double dt = Double.isNaN(this.last) ? 0 : Math.max(0, tick - this.last);
            this.last = tick;
            this.acc += dt * this.animationSpeedModifier.apply(this.animatable);
            if (this.currentAnimation != null && this.getAnimationState() == State.RUNNING) {
                double len = this.currentAnimation.animation().length();
                if (len > 0) this.phase = (this.acc / len) % 1.0;
            }
            return this.acc;
        }
    }
}
