package com.groid.cine.perform;

import net.minecraft.world.phys.Vec3;

/**
 * Two-bone inverse kinematics (an arm to a prop, a foot to the ground) with BBS2's soft reach: past {@code length - soft} the reach eases
 * off exponentially, so a limb stretched toward a target slows into straight and never snaps there. The elbow or knee bends toward
 * {@code pole}. Pure geometry: world points in, world points out.
 */
public final class Ik {
    private Ik() {}

    /** The joint (elbow, knee) and the end (hand, foot) actually reached. */
    public record Reach(Vec3 joint, Vec3 end) {}

    public static Reach solve(Vec3 root, Vec3 target, double upper, double lower, Vec3 pole, double soft) {
        Vec3 d = target.subtract(root);
        double dist = d.length(), total = upper + lower;
        if (dist < 1e-6) return new Reach(root.add(0, -upper, 0), root);
        Vec3 dir = d.scale(1 / dist);
        double reach = dist;
        double da = total - soft;
        if (soft > 0 && dist > da) reach = total - soft * Math.exp(-(dist - da) / soft);
        reach = Math.min(reach, total * 0.9999);
        reach = Math.max(reach, Math.abs(upper - lower) + 1e-4);
        Vec3 end = root.add(dir.scale(reach));
        // the law of cosines: how far along the line the joint sits, and how far off it toward the pole
        double a = (upper * upper - lower * lower + reach * reach) / (2 * reach);
        double h = Math.sqrt(Math.max(0, upper * upper - a * a));
        Vec3 p = pole.subtract(root);
        Vec3 side = p.subtract(dir.scale(p.dot(dir)));
        if (side.lengthSqr() < 1e-8) side = Math.abs(dir.y) < 0.9 ? new Vec3(0, 1, 0).cross(dir) : new Vec3(1, 0, 0).cross(dir);
        side = side.normalize();
        return new Reach(root.add(dir.scale(a)).add(side.scale(h)), end);
    }

    /** Fades a solved point in from where the animation had it ({@code weight} 0..1, e.g. an {@link Envelope}). */
    public static Vec3 blend(Vec3 animated, Vec3 solved, float weight) {
        return animated.lerp(solved, Math.max(0F, Math.min(1F, weight)));
    }
}
