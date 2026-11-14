/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.world.phys.AABB
 *  net.minecraft.world.phys.Vec3
 */
package com.groid.cinematics.added.exomech;

import com.groid.cinematics.added.exomech.WrathGeometry;
import com.groid.cinematics.added.exomech.WrathRules;
import java.util.function.BiPredicate;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class WrathSweep {
    public static Vec3 blade(double angle, double radius) {
        double[] q = WrathGeometry.blade(angle, radius);
        return new Vec3(q[0], q[1], q[2]);
    }

    public static boolean hits(AABB target, Vec3 oldCenter, Vec3 center, int tick, BiPredicate<Vec3, Vec3> visible) {
        if (!new AABB(oldCenter, center).inflate(12.32).intersects(target)) {
            return false;
        }
        AABB box = target.inflate(0.32);
        int steps = Math.max(1, (int)Math.ceil((center.distanceTo(oldCenter) + 9.84) / 0.24));
        for (int step = 0; step <= steps; ++step) {
            double u = (double)step / (double)steps;
            Vec3 origin = oldCenter.lerp(center, u);
            for (int blade = 0; blade < 4; ++blade) {
                Vec3 hit;
                double angle = WrathRules.cycloneAngle((double)(tick - 1) + u) + (double)blade * Math.PI * 0.5;
                Vec3 from = origin.add(WrathSweep.blade(angle, 2.2));
                Vec3 to = origin.add(WrathSweep.blade(angle, 12.0));
                if (!box.contains(from) && !box.contains(to) && box.clip(from, to).isEmpty() || !visible.test(origin, hit = box.clip(from, to).orElse(from))) continue;
                return true;
            }
        }
        return false;
    }

    private WrathSweep() {
    }
}

