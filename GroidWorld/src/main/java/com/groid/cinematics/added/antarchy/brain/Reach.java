package com.groid.cinematics.added.antarchy.brain;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * GROID: a boss's limbs as the {@link Rig} poses them (docs/ANTARCHY_OVERHAUL.md, the brain): whether a clip's limb passes through the target (and
 * the turn of the body that makes it), and the foes a limb sweeps through on a tick. A limb is a chain of points (bone + file pixels); hits are
 * capsules along it. {@code lag}: the controller's blend before the clip's frame 0.
 */
public final class Reach {
    public record Pt(String bone, double x, double y, double z) {}

    private final Mob boss;
    private final Rig rig;
    private final double scale;
    private final int lag;
    private final String idle;
    private final Map<String, List<Vec3[]>> tables = new HashMap<>();
    private final Set<Integer> struck = new HashSet<>();

    public Reach(Mob boss, Rig rig, double scale, int lag, String idleClip) {
        this.boss = boss;
        this.rig = rig;
        this.scale = scale;
        this.lag = lag;
        this.idle = idleClip;
    }

    public Rig rig() { return rig; }

    /** A new move: everyone may be struck again. */
    public void reset() { struck.clear(); }

    private List<Vec3[]> table(String clip, List<Pt> limb, double from, double to) {
        return tables.computeIfAbsent(clip + "|" + System.identityHashCode(limb) + "|" + from + "|" + to, k -> {
            List<Vec3[]> out = new ArrayList<>();
            for (double t = from; t <= to + 1e-6; t += 0.05) {
                Rig.Pose p = rig.pose(Vec3.ZERO, 0, scale, Rig.layers(idle, 0.0, clip, t), Map.of());
                Vec3[] pts = new Vec3[limb.size()];
                for (int i = 0; i < pts.length; i++) pts[i] = p.point(limb.get(i).bone, limb.get(i).x, limb.get(i).y, limb.get(i).z);
                out.add(pts);
            }
            return out;
        });
    }

    /** The turn of the body (degrees, within ±maxTurn) that brings the limb's path in the window [from, to] s through the target, NaN if none. */
    public double bestTurn(LivingEntity target, String clip, List<Pt> limb, double from, double to, double radius, int maxTurn) {
        return bestTurn(target, clip, limb, from, to, radius, maxTurn, 0);
    }

    /** As {@link #bestTurn(LivingEntity, String, List, double, double, double, int)}, with the boss {@code drop} blocks lower by then (a flyer stooping into the blow). */
    public double bestTurn(LivingEntity target, String clip, List<Pt> limb, double from, double to, double radius, int maxTurn, double drop) {
        List<Vec3[]> tab = table(clip, limb, from, to);
        Vec3 rel = target.getBoundingBox().getCenter().subtract(boss.position()).add(0, drop, 0);
        double r = radius + target.getBbWidth() / 2;
        double best = Double.NaN;
        for (int turn = 0; turn <= maxTurn; turn += 5)
            for (int sgn : turn == 0 ? new int[] {1} : new int[] {1, -1}) {
                double yaw = Math.toRadians(boss.yBodyRot + turn * sgn);
                double c = Math.cos(-yaw), s = Math.sin(-yaw);
                Vec3 local = new Vec3(rel.x * c - rel.z * s, rel.y, rel.x * s + rel.z * c);
                if (minDist(tab, local) <= r) return turn * sgn;
            }
        return best;
    }

    /** The limb now: clip at {@code (elapsed - lag) / 20} s over the idle. */
    public Vec3[] now(String clip, List<Pt> limb, int elapsed, Map<String, double[]> extra) {
        Rig.Pose p = rig.pose(boss.position(), boss.yBodyRot, scale, Rig.layers(idle, boss.tickCount / 20.0, clip, (elapsed - lag) / 20.0), extra);
        Vec3[] pts = new Vec3[limb.size()];
        for (int i = 0; i < pts.length; i++) pts[i] = p.point(limb.get(i).bone, limb.get(i).x, limb.get(i).y, limb.get(i).z);
        return pts;
    }

    /** Foes within {@code radius} of the limb this tick, each once per move. */
    public List<LivingEntity> sweep(String clip, List<Pt> limb, int elapsed, double radius, Predicate<LivingEntity> foe) {
        Vec3[] pts = now(clip, limb, elapsed, Map.of());
        AABB box = new AABB(pts[0], pts[0]);
        for (Vec3 v : pts) box = box.minmax(new AABB(v, v));
        List<LivingEntity> out = new ArrayList<>();
        for (LivingEntity v : boss.level().getEntitiesOfClass(LivingEntity.class, box.inflate(radius + 2), foe)) {
            if (struck.contains(v.getId())) continue;
            Vec3 c = v.getBoundingBox().getCenter();
            double r = radius + v.getBbWidth() / 2 + v.getBbHeight() / 4;
            for (int i = 0; i + 1 < pts.length; i++)
                if (segDist(c, pts[i], pts[i + 1]) <= r) {
                    struck.add(v.getId());
                    out.add(v);
                    break;
                }
        }
        return out;
    }

    private static double minDist(List<Vec3[]> tab, Vec3 p) {
        double best = Double.MAX_VALUE;
        for (Vec3[] pts : tab)
            for (int i = 0; i + 1 < pts.length; i++) best = Math.min(best, segDist(p, pts[i], pts[i + 1]));
        return best;
    }

    public static double segDist(Vec3 p, Vec3 a, Vec3 b) {
        Vec3 ab = b.subtract(a);
        double len = ab.lengthSqr();
        double u = len < 1e-9 ? 0 : Mth.clamp(p.subtract(a).dot(ab) / len, 0, 1);
        return p.distanceTo(a.add(ab.scale(u)));
    }
}
