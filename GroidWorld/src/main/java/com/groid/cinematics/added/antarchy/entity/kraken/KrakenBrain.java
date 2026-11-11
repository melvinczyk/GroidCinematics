package com.groid.cinematics.added.antarchy.entity.kraken;

import com.groid.cinematics.added.antarchy.brain.Mind;
import com.groid.cinematics.added.antarchy.brain.Rig;
import com.groid.cinematics.added.antarchy.brain.TargetRead;
import com.groid.cinematics.added.antarchy.damage.AntarchyDamageSources;
import com.groid.cinematics.added.antarchy.fx.AntarchyProp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * GROID: the Kraken's mind and its new moves (docs/ANTARCHY_OVERHAUL.md, the Kraken). The brain picks every move by its fit to the read of the target
 * (its arms' real reach from {@link Rig}, the target's range, cover, water, habits); the hits of the arm moves land where the limbs are on the clip's
 * own frames. New: Reel (the right arm drives out on the target and hauls it to the beak), Undertow (its tentacles come up out of the ground round the
 * target, one where it habitually dodges, and stay as pillars), Stormrods (the storm arcs between risen tentacles), Maelstrom, Ink pall, Uproot. Server
 * side; the entity keeps the states, animations and the original moves' bookkeeping.
 */
final class KrakenBrain {
    static final int LAG = 4;              // the main controller's blend into a clip: the clip's frame t plays at action tick LAG + 20 t
    static final double SCALE = 1.5;       // KrakenRenderer.withScale

    // attack states beyond the original five (KrakenEntity: 1 grab, 2/3 swing left/right, 4 slam, 5 breach)
    static final int REEL = 6, UNDERTOW = 7, STORMRODS = 8, MAELSTROM = 9, INK = 10, UPROOT = 11, FLINCH = 12;

    private record Pt(String bone, double x, double y, double z) {}

    private static final List<Pt> LEFT_ARM = List.of(new Pt("l_shoulder", 31, 40, -12.5), new Pt("l_arm", 31, -10, -12.5), new Pt("l_arm2", 30.6, -58, -12.5),
            new Pt("l_arm3", 30.4, -106, -12.5), new Pt("l_arm4", 30, -154, -12.5), new Pt("l_hand2", 29.7, -224, -12.5), new Pt("l_hand_tip", 29, -260, -12.5));
    private static final List<Pt> RIGHT_ARM = List.of(new Pt("r_shoulder", -31, 40, -12.5), new Pt("r_arm", -31, -10, -12.5), new Pt("r_arm2", -30.6, -58, -12.5),
            new Pt("r_arm3", -30.4, -106, -12.5), new Pt("r_arm4", -30, -154, -12.5), new Pt("r_hand2", -29.7, -224, -12.5), new Pt("r_hand_tip", -29, -260, -12.5));
    private static final Pt GRAB_POINT = new Pt("l_hand2", 22, -223.5, -12.5);
    private static final Pt REEL_POINT = new Pt("r_hand2", -22, -223.5, -12.5);
    private static final Pt MOUTH = new Pt("mouth", 0, 24, -46);

    private final KrakenEntity k;
    final TargetRead read;
    final Mind mind;
    private final Rig rig = Rig.of("geo/antarchy/kraken.geo.json", "animations/antarchy/kraken.animation.json");
    private final Map<String, List<Vec3[]>> reach = new HashMap<>();
    private final Set<Integer> hit = new HashSet<>();
    private float aimYaw = Float.NaN;
    private int exposed, flinchCooldown;
    private @Nullable String forced;

    // the risen tentacles, eruptions waiting to come up, the ink and the whirlpool
    private record Rod(AntarchyProp tentacle, AntarchyProp rupture, Vec3 foot, int sinkAt) {}

    private record Pending(Vec3 at, int erupt, boolean grip) {}

    private final List<Rod> rods = new ArrayList<>();
    private final List<Pending> pending = new ArrayList<>();
    private @Nullable Vec3 cloud;
    private int cloudUntil;
    private @Nullable Vec3 pool;
    private int gripId = -1, gripUntil;
    private @Nullable Vec3 gripAt;
    private @Nullable AntarchyProp gripRod;
    private int reeledId = -1;
    private boolean reelMissed;
    private final List<AntarchyProp> arcs = new ArrayList<>();
    private final List<Vec3[]> liveArcs = new ArrayList<>();

    KrakenBrain(KrakenEntity kraken) {
        this.k = kraken;
        this.read = new TargetRead(kraken);
        this.mind = new Mind(kraken.getRandom(), 1.4);
        mind.runs(2, 4);
        mind.add("swing_left", r -> limbFit("swing_left", LEFT_ARM, 0.45, 0.95, 3.2) ? 5 : 0, r -> start(2, r)).cooldown(26).then("swing_right", 0.45);
        mind.add("swing_right", r -> limbFit("swing_right", RIGHT_ARM, 0.45, 0.95, 3.2) ? 5 : 0, r -> start(3, r)).cooldown(26).then("swing_left", 0.45);
        mind.add("grab", r -> limbFit("grab", LEFT_ARM, 0.45, 0.95, 3.0) ? 4 + (r.shielding() ? 4 : 0) + (r.standingStill() ? 2 : 0) : 0, r -> start(1, r)).cooldown(100);
        mind.add("slam", r -> limbFit("attack", LEFT_ARM, 0.85, 1.2, 4.5) || limbFit("attack", RIGHT_ARM, 0.85, 1.2, 4.5) ? 3 : 0, r -> start(4, r)).cooldown(50);
        mind.add("breach", r -> r.edge() >= 14 && r.edge() <= 32 && (k.kiteTicks() >= 40 || r.fleeing() || r.ranged()) && k.breachLaneClear() ? 7 : 0,
                r -> start(5, r)).cooldown(160);
        mind.add("reel", r -> r.edge() >= 10 && r.edge() <= 34 && Math.abs(r.height() - 20) < 30 && k.clearStrike(r.target())
                ? 2 + (r.ranged() ? 5 : 0) + (r.fleeing() ? 4 : 0) + (r.aloft() ? 4 : 0) : 0, r -> start(REEL, r)).cooldown(120).then("swing_left", 0.3);
        mind.add("undertow", r -> r.distance() <= 46 && !r.aloft() && !r.covered()
                ? 4 + (r.habit() != TargetRead.Dodge.STILL ? 3 : 0) + (r.edge() > 12 ? 2 : 0) : 0, r -> start(UNDERTOW, r)).cooldown(110).then("stormrods", 0.55);
        mind.add("stormrods", r -> rodsNear(r.target(), 30) >= 2 ? 3 + rodsNear(r.target(), 30) : 0, r -> start(STORMRODS, r)).cooldown(200);
        mind.add("maelstrom", r -> poolSpot(r.target()) != null && (r.swimming() || r.target().getVehicle() instanceof Boat) ? 7 : 0, r -> start(MAELSTROM, r))
                .cooldown(300).then("slam", 0.5);
        mind.add("ink", r -> r.distance() >= 8 && r.distance() <= 32 && k.clearStrike(r.target()) ? 2 + (r.ranged() ? 3 : 0) + (r.shielding() ? 2 : 0) : 0,
                r -> start(INK, r)).cooldown(320);
        mind.add("uproot", r -> r.covered() && r.distance() <= 42 ? 9 : 0, r -> start(UPROOT, r)).cooldown(140);
    }

    private void start(int state, TargetRead r) {
        if (r.target() != null) k.startAttack(state, r.target());
    }

    // ---- every server tick

    void tick(@Nullable LivingEntity target) {
        read.tick(target);
        mind.tick();
        if (exposed > 0) exposed--;
        if (flinchCooldown > 0) flinchCooldown--;
        if (k.level() instanceof ServerLevel level) {
            tickPending(level);
            tickRods(level);
            tickGrip(level);
            tickCloud(level);
            tickArcs(level);
            if (Mind.devRig && k.tickCount % 2 == 0) showRig(level);
        }
    }

    /** Dev: the server's idea of both arms now, as end rods (they should sit on the arms the client draws). */
    private void showRig(ServerLevel level) {
        int st = k.getAttackState();
        String clip = switch (st) { case 1 -> "grab"; case 2 -> "swing_left"; case 3 -> "swing_right"; case 4, 5 -> "attack"; case REEL -> "reel"; default -> null; };
        int elapsed = clip == null ? 0 : actionLength(st) - k.actionTicksLeft();
        if (st == 1) elapsed = 64 + LAG - k.actionTicksLeft();
        Map<String, double[]> extra = st == REEL ? reelExtra() : Map.of();
        Rig.Pose p = rig.pose(k, k.yBodyRot, SCALE, clip == null ? Rig.layers("idle", k.tickCount / 20.0) : Rig.layers("idle", k.tickCount / 20.0, clip, (elapsed - LAG) / 20.0), extra);
        for (List<Pt> limb : List.of(LEFT_ARM, RIGHT_ARM))
            for (Pt pt : limb) {
                Vec3 v = p.point(pt.bone, pt.x, pt.y, pt.z);
                level.sendParticles(ParticleTypes.END_ROD, v.x, v.y, v.z, 1, 0, 0, 0, 0);
            }
    }

    /** Picks and starts the next move; false if nothing fits now. */
    boolean act(LivingEntity target) {
        mind.temperature(k.isPhaseTwo() ? 1.9 : 1.4);
        String f = forced;
        forced = null;
        boolean acted = mind.act(read, f) != null;
        if (!acted && Mind.devRig && k.tickCount % 20 == 0)
            org.slf4j.LoggerFactory.getLogger("antarchy-brain").info("[antbrain] kraken idle: intent {}, dist {}, edge {}, height {}, covered {}, aloft {}",
                    mind.intent(), (int) read.distance(), (int) read.edge(), (int) read.height(), read.covered(), read.aloft());
        return acted;
    }

    boolean force(String name) {
        if (!mind.names().contains(name) || k.getTarget() == null) return false;
        k.cancelForForce();
        forced = name;
        return act(k.getTarget());
    }

    Set<String> moveNames() { return mind.names(); }

    Mind.Intent intent() { return mind.intent(); }

    /** The body yaw the current move wants (its limb's path through the target), NaN for none. */
    float aimYaw() { return aimYaw; }

    boolean exposed() { return exposed > 0; }

    int actionLength(int state) {
        return switch (state) {
            case REEL -> 36 + LAG;
            case UNDERTOW, UPROOT -> 36 + LAG;
            case STORMRODS -> 52;
            case MAELSTROM -> 90;
            case INK -> 32 + LAG;
            case FLINCH -> 18;
            default -> 40;
        };
    }

    int animFor(int state) {
        return switch (state) {
            case REEL -> 7;
            case UNDERTOW, UPROOT -> 8;
            case STORMRODS -> 1;
            case MAELSTROM -> 9;
            case INK -> 10;
            case FLINCH -> 11;
            default -> 0;
        };
    }

    /** Called when any attack starts. */
    void onStart(int state, LivingEntity target) {
        hit.clear();
        aimYaw = Float.NaN;
        reeledId = -1;
        reelMissed = false;
        switch (state) {
            case 1 -> { aimLimb("grab", LEFT_ARM, 0.45, 0.95); read.tell(k.position()); }
            case 2 -> aimLimb("swing_left", LEFT_ARM, 0.45, 0.95);
            case 3 -> aimLimb("swing_right", RIGHT_ARM, 0.45, 0.95);
            case 4 -> { if (!aimLimb("attack", LEFT_ARM, 0.85, 1.2)) aimLimb("attack", RIGHT_ARM, 0.85, 1.2); }
            case REEL -> {
                k.setReelAim(reelAim(target));
                read.tell(k.position());
                k.playSound(SoundEvents.TRIDENT_RIPTIDE_3, 3F, 0.5F);
            }
            case UNDERTOW -> {
                read.tell(k.position());
                k.playSound(SoundEvents.ELDER_GUARDIAN_CURSE, 2.5F, 0.55F);
            }
            case UPROOT -> k.playSound(SoundEvents.ELDER_GUARDIAN_CURSE, 2.5F, 0.45F);
            case STORMRODS -> k.playSound(SoundEvents.BEACON_POWER_SELECT, 3F, 0.5F);
            case MAELSTROM -> {
                pool = poolSpot(target);
                if (pool != null && k.level() instanceof ServerLevel level)
                    AntarchyProp.spawn(level, "kraken_maelstrom", pool, 0, 0, 2.2F, 90, k).play("form>~churn").seeThrough()
                            .end(p -> AntarchyProp.spawn(level, "kraken_maelstrom", p.position(), 0, 0, 2.2F, 12, k).play("collapse").seeThrough());
                k.playSound(SoundEvents.CONDUIT_ACTIVATE, 3F, 0.5F);
            }
            case INK -> k.playSound(SoundEvents.SQUID_SQUIRT, 3F, 0.4F);
            default -> {}
        }
    }

    /** Called every tick of an attack the entity does not run itself; {@code elapsed} from 0. Returns false when it is done. */
    void tickAttack(int state, int elapsed, LivingEntity target) {
        if (!(k.level() instanceof ServerLevel level)) return;
        switch (state) {
            case REEL -> tickReel(level, elapsed, target);
            case UNDERTOW -> {
                if (elapsed == LAG + 15) {
                    for (Vec3 s : undertowSpots(target)) pending.add(new Pending(s, k.tickCount + 12, true));
                    shake(level, 0.6F);
                }
            }
            case UPROOT -> {
                if (elapsed == LAG + 15) {
                    Vec3 t = target.position();
                    Vec3 toK = k.position().subtract(t).multiply(1, 0, 1);
                    Vec3 at = toK.lengthSqr() < 1e-4 ? t : t.add(toK.normalize().scale(1.8));
                    pending.add(new Pending(ground(level, at.x, at.z, t.y), k.tickCount + 10, false));
                    uprootAt = k.tickCount + 10;
                    uprootTarget = target.getId();
                }
            }
            case STORMRODS -> tickStormrods(level, elapsed);
            case MAELSTROM -> tickMaelstrom(level, elapsed);
            case INK -> {
                if (elapsed == LAG + 15) spit(level, target);
            }
            default -> {}
        }
    }

    // ---- the arm moves: fit by the limb's real reach, hits on its frames

    /** The limb's points through the contact window, body at the origin facing yaw 0, sampled every tick. */
    private List<Vec3[]> table(String clip, List<Pt> limb, double from, double to) {
        return reach.computeIfAbsent(clip + "|" + (limb == LEFT_ARM ? "L" : "R") + "|" + from, key -> {
            List<Vec3[]> out = new ArrayList<>();
            for (double t = from; t <= to + 1e-6; t += 0.05) {
                Rig.Pose p = rig.pose(Vec3.ZERO, 0, SCALE, Rig.layers("idle", 0.0, clip, t), Map.of());
                Vec3[] pts = new Vec3[limb.size()];
                for (int i = 0; i < pts.length; i++) pts[i] = p.point(limb.get(i).bone, limb.get(i).x, limb.get(i).y, limb.get(i).z);
                out.add(pts);
            }
            return out;
        });
    }

    /**
     * The smallest turn (degrees) that brings the limb's path through the target, or NaN if none does. The arms sweep 10 to 14 blocks off the
     * Kraken's side, not in front of it, so the body has to swing round into the blow: up to {@link #MAX_TURN} either way, which its 9 degrees a
     * tick covers within the windup (in-game, 2026-11-10: limited to 35 degrees, the swings never fit a target it faced and it hardly used its arms).
     */
    private double bestTurn(String clip, List<Pt> limb, double from, double to, double radius) {
        LivingEntity t = read.target();
        if (t == null) return Double.NaN;
        List<Vec3[]> tab = table(clip, limb, from, to);
        Vec3 rel = t.getBoundingBox().getCenter().subtract(k.position());
        double r = radius + t.getBbWidth() / 2;
        for (int a = 0; a <= MAX_TURN; a += 10)
            for (int turn : a == 0 ? new int[] {0} : new int[] {a, -a}) {
                // the body at yaw (current + turn): bring the target into the yaw-0 frame
                double yaw = Math.toRadians(k.yBodyRot + turn);
                Vec3 local = rotY(rel, -yaw);         // the world turned by the renderer's 180 - yaw, back into the table's yaw-0 frame
                if (minDist(tab, local) <= r) return turn;
            }
        return Double.NaN;
    }

    private static final int MAX_TURN = 120;

    private boolean limbFit(String clip, List<Pt> limb, double from, double to, double radius) {
        return !Double.isNaN(bestTurn(clip, limb, from, to, radius));
    }

    private boolean aimLimb(String clip, List<Pt> limb, double from, double to) {
        double turn = bestTurn(clip, limb, from, to, 4.0);
        if (Double.isNaN(turn)) return false;
        aimYaw = k.yBodyRot + (float) turn;
        return true;
    }

    /** Vectors from the Rig's world frame (renderer: turned by 180 - yaw) into the yaw-0 frame. */
    private static Vec3 rotY(Vec3 v, double angle) {
        double c = Math.cos(angle), s = Math.sin(angle);
        return new Vec3(v.x * c - v.z * s, v.y, v.x * s + v.z * c);
    }

    private static double minDist(List<Vec3[]> tab, Vec3 p) {
        double best = Double.MAX_VALUE;
        for (Vec3[] pts : tab)
            for (int i = 0; i + 1 < pts.length; i++) best = Math.min(best, segDist(p, pts[i], pts[i + 1]));
        return best;
    }

    static double segDist(Vec3 p, Vec3 a, Vec3 b) {
        Vec3 ab = b.subtract(a);
        double len = ab.lengthSqr();
        double u = len < 1e-9 ? 0 : Mth.clamp(p.subtract(a).dot(ab) / len, 0, 1);
        return p.distanceTo(a.add(ab.scale(u)));
    }

    /** The limb now (clip at elapsed - LAG), in the world. */
    private Vec3[] limbNow(String clip, List<Pt> limb, int elapsed, Map<String, double[]> extra) {
        Rig.Pose p = rig.pose(k.position(), k.yBodyRot, SCALE, Rig.layers("idle", k.tickCount / 20.0, clip, (elapsed - LAG) / 20.0), extra);
        Vec3[] pts = new Vec3[limb.size()];
        for (int i = 0; i < pts.length; i++) pts[i] = p.point(limb.get(i).bone, limb.get(i).x, limb.get(i).y, limb.get(i).z);
        return pts;
    }

    Vec3 pointNow(String clip, Pt pt, int elapsed, Map<String, double[]> extra) {
        return rig.pose(k.position(), k.yBodyRot, SCALE, Rig.layers("idle", k.tickCount / 20.0, clip, (elapsed - LAG) / 20.0), extra).point(pt.bone, pt.x, pt.y, pt.z);
    }

    Vec3 grabAnchor(int elapsed) {
        return pointNow("grab", GRAB_POINT, elapsed, Map.of());
    }

    /** Sweeps the limb this tick: every foe within {@code radius} of it is struck once per move. */
    List<LivingEntity> sweep(String clip, List<Pt> limb, int elapsed, double radius, Map<String, double[]> extra) {
        List<LivingEntity> out = new ArrayList<>();
        if (!(k.level() instanceof ServerLevel level)) return out;
        Vec3[] pts = limbNow(clip, limb, elapsed, extra);
        AABB box = new AABB(pts[0], pts[0]);
        for (Vec3 v : pts) box = box.minmax(new AABB(v, v));
        for (LivingEntity v : level.getEntitiesOfClass(LivingEntity.class, box.inflate(radius + 2), k::isStrikeCandidate)) {
            if (hit.contains(v.getId())) continue;
            Vec3 c = v.getBoundingBox().getCenter();
            double r = radius + v.getBbWidth() / 2 + v.getBbHeight() / 4;
            for (int i = 0; i + 1 < pts.length; i++)
                if (segDist(c, pts[i], pts[i + 1]) <= r) {
                    hit.add(v.getId());
                    out.add(v);
                    break;
                }
        }
        return out;
    }

    List<LivingEntity> swingHits(boolean right, int elapsed) {
        if (elapsed < LAG + 9 || elapsed > LAG + 19) return List.of();
        return sweep(right ? "swing_right" : "swing_left", right ? RIGHT_ARM : LEFT_ARM, elapsed, 2.2, Map.of());
    }

    List<LivingEntity> slamHits(int elapsed) {
        if (elapsed < LAG + 17 || elapsed > LAG + 24) return List.of();
        List<LivingEntity> out = new ArrayList<>(sweep("attack", LEFT_ARM, elapsed, 3.0, Map.of()));
        out.addAll(sweep("attack", RIGHT_ARM, elapsed, 3.0, Map.of()));
        return out;
    }

    /** Where the slam's hands come down now (for its splash). */
    Vec3[] slamHands(int elapsed) {
        Vec3[] l = limbNow("attack", LEFT_ARM, elapsed, Map.of()), r = limbNow("attack", RIGHT_ARM, elapsed, Map.of());
        return new Vec3[] {l[l.length - 2], r[r.length - 2]};
    }

    /** The grab's hand passes through the target in its capture window. */
    boolean grabReaches(LivingEntity target, int elapsed) {
        if (elapsed < LAG + 8 || elapsed > LAG + 19) return false;
        Vec3[] pts = limbNow("grab", LEFT_ARM, elapsed, Map.of());
        Vec3 c = target.getBoundingBox().getCenter();
        for (int i = pts.length - 3; i + 1 < pts.length; i++)
            if (segDist(c, pts[i], pts[i + 1]) <= 3.2 + target.getBbWidth() / 2) return true;
        return false;
    }

    // ---- Reel

    private float reelAim(LivingEntity target) {
        Rig.Pose p = rig.pose(k, k.yBodyRot, SCALE, Rig.layers("idle", k.tickCount / 20.0), Map.of());
        Vec3 sh = p.pivot("r_shoulder");
        double dy = target.getY(0.5) - sh.y;
        double d = Math.sqrt(Math.pow(target.getX() - sh.x, 2) + Math.pow(target.getZ() - sh.z, 2));
        return (float) Mth.clamp(Math.toDegrees(Math.atan2(-dy, Math.max(1, d))), -50, 70);
    }

    private Map<String, double[]> reelExtra() {
        return Map.of("r_shoulder", new double[] {k.reelAim(), 0, 0});
    }

    private void tickReel(ServerLevel level, int elapsed, LivingEntity target) {
        if (elapsed < LAG + 9) k.setReelAim(Mth.approach(k.reelAim(), reelAim(target), 6));
        if (elapsed == LAG + 9) {
            // turn so the driven arm's line runs through the target
            Vec3 hand = pointNow("reel", REEL_POINT, LAG + 13, reelExtra());
            double have = Math.atan2(hand.z - k.getZ(), hand.x - k.getX()), want = Math.atan2(target.getZ() - k.getZ(), target.getX() - k.getX());
            aimYaw = k.yBodyRot + (float) Mth.wrapDegrees(Math.toDegrees(want - have));
        }
        if (elapsed >= LAG + 10 && elapsed <= LAG + 17 && reeledId < 0) {
            for (LivingEntity v : sweep("reel", RIGHT_ARM, elapsed, 1.9, reelExtra())) {
                v.hurt(AntarchyDamageSources.krakenMauling(level, k), dmg(0.45F));
                if (reeledId < 0 && k.canGrab(v)) {
                    reeledId = v.getId();
                    v.stopRiding();
                    k.playSound(SoundEvents.TRIDENT_HIT, 3F, 0.5F);
                }
            }
            if (elapsed == LAG + 12) read.resolve();
        }
        if (elapsed == LAG + 18 && reeledId < 0 && !reelMissed) {
            reelMissed = true;           // the arm hangs out over nothing: an opening
            exposed = 50;
            mind.recover(30);
            k.playSound(SoundEvents.ELDER_GUARDIAN_FLOP, 2.5F, 0.6F);
        }
        if (reeledId >= 0 && level.getEntity(reeledId) instanceof LivingEntity v && v.isAlive()) {
            if (elapsed < LAG + 29) {
                hold(v, pointNow("reel", REEL_POINT, elapsed, reelExtra()));
            } else if (elapsed == LAG + 29) {
                v.hurt(AntarchyDamageSources.krakenMauling(level, k), dmg(1.3F));
                k.knockAwayPublic(v, 1.2, 0.5);
                k.playSound(SoundEvents.RAVAGER_ATTACK, 3F, 0.5F);
                level.sendParticles(ParticleTypes.SPLASH, v.getX(), v.getY() + 1, v.getZ(), 30, 1, 1, 1, 0.2);
                reeledId = -1;
            }
        }
    }

    static void hold(LivingEntity v, Vec3 anchor) {
        Vec3 to = anchor.subtract(v.position()).subtract(0, v.getBbHeight() / 2, 0);
        Vec3 pull = to.scale(0.5);
        if (pull.lengthSqr() > 4) pull = pull.normalize().scale(2);
        v.setDeltaMovement(pull);
        v.resetFallDistance();
        if (to.lengthSqr() > 49) {
            Vec3 a = anchor.subtract(0, v.getBbHeight() / 2, 0);
            if (v instanceof ServerPlayer sp) sp.connection.teleport(a.x, a.y, a.z, v.getYRot(), v.getXRot());
            else v.moveTo(a.x, a.y, a.z, v.getYRot(), v.getXRot());
        }
        v.hurtMarked = true;
    }

    // ---- Undertow: tentacles out of the ground

    private List<Vec3> undertowSpots(LivingEntity target) {
        ServerLevel level = (ServerLevel) k.level();
        List<Vec3> out = new ArrayList<>();
        Vec3 main = read.aim(k.position(), 12, 4.5);
        out.add(main);
        Vec3 line = main.subtract(k.position()).multiply(1, 0, 1);
        Vec3 f = line.lengthSqr() < 1e-4 ? new Vec3(0, 0, 1) : line.normalize();
        Vec3 r = new Vec3(-f.z, 0, f.x);
        double side = k.getRandom().nextBoolean() ? 1 : -1;
        TargetRead.Dodge habit = read.habit();
        if (habit == TargetRead.Dodge.LEFT) side = -1;
        if (habit == TargetRead.Dodge.RIGHT) side = 1;
        out.add(main.add(r.scale(side * 4.5)));
        out.add(read.blindSide(4.0));
        if (k.isPhaseTwo() || k.isGlimmerEcho()) out.add(main.add(r.scale(-side * 4.5)).add(f.scale(2)));
        List<Vec3> grounded = new ArrayList<>();
        for (Vec3 v : out) grounded.add(ground(level, v.x, v.z, target.getY()));
        return grounded;
    }

    /** The ground (or the water's surface) under x, z near height y. */
    static Vec3 ground(ServerLevel level, double x, double z, double nearY) {
        BlockPos.MutableBlockPos m = BlockPos.containing(x, nearY + 3, z).mutable();
        for (int i = 0; i < 14; i++) {
            BlockState s = level.getBlockState(m);
            if (!s.isAir() || !level.getFluidState(m).isEmpty()) return new Vec3(x, m.getY() + 1, z);
            m.move(0, -1, 0);
        }
        return new Vec3(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING, Mth.floor(x), Mth.floor(z)), z);
    }

    private void tickPending(ServerLevel level) {
        for (Iterator<Pending> it = pending.iterator(); it.hasNext(); ) {
            Pending p = it.next();
            int left = p.erupt - k.tickCount;
            if (left > 0) {
                // the telegraph: the ground shudders and spits where it will open
                BlockState s = level.getBlockState(BlockPos.containing(p.at.x, p.at.y - 1, p.at.z));
                if (!s.isAir()) level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, s), p.at.x, p.at.y + 0.1, p.at.z, 6, 0.9, 0.05, 0.9, 0.15);
                else level.sendParticles(ParticleTypes.BUBBLE_COLUMN_UP, p.at.x, p.at.y, p.at.z, 6, 0.9, 0.1, 0.9, 0.1);
                if (left % 4 == 0) level.playSound(null, p.at.x, p.at.y, p.at.z, SoundEvents.ROOTED_DIRT_BREAK, SoundSource.HOSTILE, 1.4F, 0.5F);
                continue;
            }
            it.remove();
            erupt(level, p);
        }
    }

    private void erupt(ServerLevel level, Pending p) {
        float yaw = k.getRandom().nextFloat() * 360;
        LivingEntity t = read.target();
        if (t != null) {
            Vec3 d = t.position().subtract(p.at);
            if (d.horizontalDistanceSqr() > 0.01) yaw = (float) Math.toDegrees(Math.atan2(-d.x, d.z));
        }
        AntarchyProp rupture = AntarchyProp.spawn(level, "kraken_rupture", p.at, yaw, 0, 1.0F, 150, k).play("burst");
        AntarchyProp tent = AntarchyProp.spawn(level, "kraken_tentacle", p.at.subtract(0, 0.4, 0), yaw, 0, 0.6F, 150, k).play("erupt>hold");
        rods.add(new Rod(tent, rupture, p.at, k.tickCount + 130));
        level.playSound(null, p.at.x, p.at.y, p.at.z, SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 1.2F, 0.5F);
        level.playSound(null, p.at.x, p.at.y, p.at.z, SoundEvents.ELDER_GUARDIAN_FLOP, SoundSource.HOSTILE, 2F, 0.5F);
        BlockState s = level.getBlockState(BlockPos.containing(p.at.x, p.at.y - 1, p.at.z));
        if (!s.isAir()) level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, s), p.at.x, p.at.y + 0.5, p.at.z, 50, 1.2, 0.8, 1.2, 0.4);
        if (level.getFluidState(BlockPos.containing(p.at.x, p.at.y - 1, p.at.z)).is(FluidTags.WATER))
            level.sendParticles(ParticleTypes.SPLASH, p.at.x, p.at.y + 0.5, p.at.z, 60, 1.2, 1.5, 1.2, 0.3);
        for (LivingEntity v : level.getEntitiesOfClass(LivingEntity.class, new AABB(p.at, p.at).inflate(2.2, 3, 2.2), k::isStrikeCandidate)) {
            double h = Math.sqrt(v.distanceToSqr(p.at.x, v.getY(), p.at.z));
            if (h > 1.9 + v.getBbWidth() / 2) continue;
            v.hurt(AntarchyDamageSources.krakenMauling(level, k), dmg(0.8F));
            v.setDeltaMovement(v.getDeltaMovement().add(0, 0.9, 0));
            v.hurtMarked = true;
            if (p.grip && h <= 1.3 && gripId < 0 && k.canGrab(v)) {
                gripId = v.getId();
                gripUntil = k.tickCount + 28;
                gripAt = p.at.add(0, 2.2, 0);
                gripRod = tent;
                tent.play("grip>~gripped");
            }
        }
        if (uprootAt == k.tickCount && uprootTarget >= 0) {
            uprootTent = tent;
        }
        read.resolve();
    }

    private void tickGrip(ServerLevel level) {
        if (gripId < 0) return;
        Entity e = level.getEntity(gripId);
        if (!(e instanceof LivingEntity v) || !v.isAlive() || k.tickCount >= gripUntil || gripAt == null) {
            if (e instanceof LivingEntity v && v.isAlive() && gripRod != null) {
                gripRod.play("lash>~hold");
                Vec3 dir = new Vec3(-Math.sin(Math.toRadians(gripRod.getYRot())), 0, Math.cos(Math.toRadians(gripRod.getYRot())));
                v.setDeltaMovement(dir.scale(1.6).add(0, 0.7, 0));
                v.hurtMarked = true;
            }
            gripId = -1;
            gripRod = null;
            return;
        }
        hold(v, gripAt.add(0, v.getBbHeight() / 2, 0));
        if ((gripUntil - k.tickCount) % 6 == 0) v.hurt(AntarchyDamageSources.krakenMauling(level, k), dmg(0.15F));
    }

    private void tickRods(ServerLevel level) {
        for (Iterator<Rod> it = rods.iterator(); it.hasNext(); ) {
            Rod r = it.next();
            if (r.tentacle.isRemoved()) {
                it.remove();
                continue;
            }
            if (k.tickCount == r.sinkAt) {
                r.tentacle.play("sink");
                r.rupture.play("close");
            }
            // a risen tentacle is a wall: whoever presses against it is struck aside
            if (k.tickCount % 10 == 0 && k.tickCount < r.sinkAt)
                for (LivingEntity v : level.getEntitiesOfClass(LivingEntity.class, new AABB(r.foot, r.foot).inflate(1.4, 0, 1.4).expandTowards(0, 9, 0), k::isStrikeCandidate)) {
                    if (v.getId() == gripId) continue;
                    v.hurt(AntarchyDamageSources.krakenMauling(level, k), dmg(0.2F));
                    Vec3 away = v.position().subtract(r.foot).multiply(1, 0, 1);
                    if (away.lengthSqr() < 1e-4) away = new Vec3(1, 0, 0);
                    v.setDeltaMovement(away.normalize().scale(0.9).add(0, 0.35, 0));
                    v.hurtMarked = true;
                }
        }
        // Uproot: the tentacle beside the hidden target lashes and tears the roof off
        if (uprootTent != null && k.tickCount == uprootAt + 12) uprootTent.play("lash>~hold");
        if (uprootTent != null && k.tickCount == uprootAt + 19) {
            tearRoof(level);
            uprootTent = null;
            uprootTarget = -1;
        }
    }

    private int rodsNear(@Nullable LivingEntity t, double r) {
        if (t == null) return 0;
        int n = 0;
        for (Rod rod : rods) if (k.tickCount < rod.sinkAt - 30 && rod.foot.distanceToSqr(t.position()) < r * r) n++;
        return n;
    }

    // ---- Uproot

    private int uprootAt = -1, uprootTarget = -1;
    private @Nullable AntarchyProp uprootTent;

    private void tearRoof(ServerLevel level) {
        if (!(level.getEntity(uprootTarget) instanceof LivingEntity t)) return;
        level.playSound(null, t.getX(), t.getY(), t.getZ(), SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, SoundSource.HOSTILE, 3F, 0.5F);
        if (t.distanceTo(uprootTent != null ? uprootTent : k) < 4) t.hurt(AntarchyDamageSources.krakenMauling(level, k), dmg(0.6F));
        if (!level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) return;
        BlockPos base = t.blockPosition();
        int torn = 0;
        for (int y = 2; y <= 8 && torn < 48; y++)
            for (int x = -2; x <= 2; x++)
                for (int z = -2; z <= 2; z++) {
                    if (x * x + z * z > 6) continue;
                    BlockPos p = base.offset(x, y, z);
                    BlockState s = level.getBlockState(p);
                    float hard = s.getDestroySpeed(level, p);
                    if (s.isAir() || hard < 0 || hard > 30 || level.getBlockEntity(p) != null || !s.getFluidState().isEmpty()) continue;
                    FallingBlockEntity fb = FallingBlockEntity.fall(level, p, s);
                    fb.setDeltaMovement(x * 0.18 + (k.getRandom().nextDouble() - 0.5) * 0.3, 0.6 + k.getRandom().nextDouble() * 0.5, z * 0.18);
                    fb.dropItem = true;
                    torn++;
                }
        shake(level, 0.8F);
    }

    // ---- Stormrods

    private void tickStormrods(ServerLevel level, int elapsed) {
        List<Rod> live = new ArrayList<>();
        for (Rod r : rods) if (!r.tentacle.isRemoved() && k.tickCount < r.sinkAt - 4) live.add(r);
        if (elapsed == 2 || elapsed == 26) {
            boolean charge = elapsed == 2;
            int n = 0;
            for (int i = 0; i < live.size() && n < 6; i++)
                for (int j = i + 1; j < live.size() && n < 6; j++) {
                    Vec3 a = live.get(i).foot, b = live.get(j).foot;
                    if (a.distanceTo(b) > 16) continue;
                    for (double h : new double[] {0.9, 3.2}) {
                        Vec3 from = a.add(0, h, 0), to = b.add(0, h, 0);
                        AntarchyProp arc = AntarchyProp.spawn(level, "kraken_arc", from, 0, 0, charge ? 0.35F : 1.3F, charge ? 24 : 24, k).play("~crackle");
                        arc.spanTo(to);
                        arcs.add(arc);
                        if (!charge) liveArcs.add(new Vec3[] {from, to});
                    }
                    n++;
                }
            if (!charge) {
                for (Rod r : live) {
                    k.boltAt(level, r.foot.add(0, 6, 0));
                    for (LivingEntity v : level.getEntitiesOfClass(LivingEntity.class, new AABB(r.foot, r.foot).inflate(2.5, 8, 2.5), k::isStrikeCandidate))
                        v.hurt(AntarchyDamageSources.krakenLightning(level, k), dmg(0.5F));
                }
                arcsUntil = k.tickCount + 24;
                level.playSound(null, k.getX(), k.getY(), k.getZ(), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.HOSTILE, 6F, 0.7F);
            } else {
                for (Rod r : live) level.sendParticles(ParticleTypes.ELECTRIC_SPARK, r.foot.x, r.foot.y + 5, r.foot.z, 30, 0.6, 4, 0.6, 0.1);
            }
        }
    }

    private int arcsUntil;

    private void tickArcs(ServerLevel level) {
        arcs.removeIf(Entity::isRemoved);
        if (k.tickCount >= arcsUntil) {
            liveArcs.clear();
            return;
        }
        if (k.tickCount % 4 != 0) return;
        for (Vec3[] a : liveArcs) {
            AABB box = new AABB(a[0], a[1]).inflate(1.5);
            for (LivingEntity v : level.getEntitiesOfClass(LivingEntity.class, box, k::isStrikeCandidate))
                if (segDist(v.getBoundingBox().getCenter(), a[0], a[1]) <= 1.2 + v.getBbWidth() / 2) {
                    v.hurt(AntarchyDamageSources.krakenLightning(level, k), dmg(0.22F));
                    v.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 2));
                }
        }
    }

    // ---- Maelstrom

    @Nullable
    private Vec3 poolSpot(@Nullable LivingEntity t) {
        if (t == null || !(k.level() instanceof ServerLevel level)) return null;
        BlockPos at = t.blockPosition();
        int top = level.getHeight(Heightmap.Types.WORLD_SURFACE, at.getX(), at.getZ());
        if (!level.getFluidState(new BlockPos(at.getX(), top - 1, at.getZ())).is(FluidTags.WATER)) return null;
        if (Math.abs(t.getY() - top) > 6) return null;
        Vec3 toK = k.position().subtract(t.position()).multiply(1, 0, 1);
        Vec3 c = t.position().add(toK.lengthSqr() < 1e-4 ? Vec3.ZERO : toK.normalize().scale(2.5));
        return new Vec3(c.x, top - 0.2, c.z);
    }

    private void tickMaelstrom(ServerLevel level, int elapsed) {
        if (pool == null) return;
        if (elapsed < 12) return;
        for (Entity e : level.getEntities(k, new AABB(pool, pool).inflate(16, 5, 16), e -> !(e instanceof AntarchyProp) && !e.isSpectator()
                && !(e instanceof net.minecraft.world.entity.player.Player p && p.isCreative()))) {
            if (e instanceof LivingEntity l && !k.isStrikeCandidate(l)) continue;
            Vec3 d = pool.subtract(e.position()).multiply(1, 0, 1);
            double dist = d.length();
            if (dist > 16) continue;
            Vec3 in = dist < 1e-3 ? Vec3.ZERO : d.scale(1 / dist);
            Vec3 around = new Vec3(-in.z, 0, in.x);
            double pull = 0.035 + 0.06 * (1 - dist / 16);
            Entity mover = e.getVehicle() != null ? e.getVehicle() : e;
            mover.setDeltaMovement(mover.getDeltaMovement().add(in.scale(pull)).add(around.scale(0.05)).add(0, dist < 3 ? -0.06 : 0, 0));
            mover.hurtMarked = true;
            if (dist < 3.2 && e instanceof LivingEntity l && elapsed % 10 == 0) {
                l.hurt(AntarchyDamageSources.krakenMauling(level, k), dmg(0.45F));
                l.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 3));
            }
        }
        if (elapsed % 3 == 0) level.sendParticles(ParticleTypes.SPLASH, pool.x, pool.y + 0.4, pool.z, 20, 6, 0.2, 6, 0.1);
        if (elapsed % 20 == 0) level.playSound(null, pool.x, pool.y, pool.z, SoundEvents.AMBIENT_UNDERWATER_LOOP_ADDITIONS_ULTRA_RARE, SoundSource.HOSTILE, 3F, 0.6F);
        if (elapsed >= 88) pool = null;
    }

    // ---- Ink pall

    private void spit(ServerLevel level, LivingEntity target) {
        Vec3 mouth = pointNow("spew", MOUTH, LAG + 15, Map.of());
        Vec3 aim = read.aim(mouth, 14, 3);
        int flight = 16;
        double g = 0.06;
        Vec3 v = new Vec3((aim.x - mouth.x) / flight, (aim.y - mouth.y) / flight + 0.5 * g * flight, (aim.z - mouth.z) / flight);
        AntarchyProp glob = AntarchyProp.spawn(level, "kraken_ink_glob", mouth, 0, 0, 2.2F, 60, k).play("~wobble");
        glob.setDeltaMovement(v);
        glob.tick(p -> {
            Vec3 m = p.getDeltaMovement().add(0, -g, 0);
            p.setDeltaMovement(m);
            p.face((float) Math.toDegrees(Math.atan2(-m.x, m.z)), (float) -Math.toDegrees(Math.atan2(m.y, m.horizontalDistance())));
            level.sendParticles(ParticleTypes.SQUID_INK, p.getX(), p.getY(), p.getZ(), 2, 0.2, 0.2, 0.2, 0.01);
            boolean landed = !level.getBlockState(BlockPos.containing(p.position().add(m))).isAir()
                    || !level.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(1.2), k::isStrikeCandidate).isEmpty();
            if (landed) {
                burstInk(level, p.position());
                p.discard();
            }
        });
        glob.end(p -> burstInk(level, p.position()));
    }

    private void burstInk(ServerLevel level, Vec3 at) {
        Vec3 c = ground(level, at.x, at.z, at.y);
        AntarchyProp.spawn(level, "kraken_ink", c, k.getRandom().nextFloat() * 360, 0, 1.15F, 150, k).play("spread>~churn").fade(30);
        level.sendParticles(ParticleTypes.SQUID_INK, c.x, c.y + 1, c.z, 120, 3, 1.2, 3, 0.05);
        level.playSound(null, c.x, c.y, c.z, SoundEvents.SLIME_SQUISH, SoundSource.HOSTILE, 3F, 0.5F);
        cloud = c;
        cloudUntil = k.tickCount + 140;
        // out of the ink, from the side its eyes are not on
        LivingEntity t = read.target();
        if (t != null && t.distanceToSqr(c) < 100) pending.add(new Pending(ground(level, read.blindSide(3.5).x, read.blindSide(3.5).z, t.getY()), k.tickCount + 26, true));
    }

    private void tickCloud(ServerLevel level) {
        if (cloud == null) return;
        if (k.tickCount >= cloudUntil) {
            cloud = null;
            return;
        }
        if (k.tickCount % 10 != 0) return;
        for (LivingEntity v : level.getEntitiesOfClass(LivingEntity.class, new AABB(cloud, cloud).inflate(7, 4, 7), k::isStrikeCandidate))
            if (v.distanceToSqr(cloud) < 6.8 * 6.8) {
                v.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 50, 0));
                v.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 0));
            }
    }

    // ---- reactions

    /** Called after it takes damage. True if the hit made it flinch (the entity starts the flinch). */
    boolean onHurt(net.minecraft.world.damagesource.DamageSource source, float dealt) {
        read.hurtBy(source, dealt);
        if (flinchCooldown <= 0 && dealt >= k.getMaxHealth() * 0.03F && k.getAttackState() == 0) {
            flinchCooldown = 240;
            return true;
        }
        return false;
    }

    /** Its grab was broken: it recoils, the head open. */
    void broken() {
        exposed = 50;
        mind.recover(25);
    }

    float dmg(float k1) {
        return (float) k.getAttributeValue(Attributes.ATTACK_DAMAGE) * k1 * k.glimmerEchoDamageMultiplier();
    }

    private void shake(ServerLevel level, float strength) {
        level.playSound(null, k.getX(), k.getY(), k.getZ(), SoundEvents.WARDEN_EMERGE, SoundSource.HOSTILE, 3F * strength, 0.5F);
    }

    void clear() {
        for (Rod r : rods) {
            r.tentacle.discard();
            r.rupture.discard();
        }
        rods.clear();
        pending.clear();
        arcs.forEach(Entity::discard);
        arcs.clear();
        liveArcs.clear();
        cloud = null;
        pool = null;
        gripId = -1;
    }

    void cancel() {
        reeledId = -1;
        aimYaw = Float.NaN;
    }

    /** Forget a target's grip when it leaves (dies, logs out). */
    boolean holding(LivingEntity e) {
        return e.getId() == gripId || e.getId() == reeledId;
    }
}
