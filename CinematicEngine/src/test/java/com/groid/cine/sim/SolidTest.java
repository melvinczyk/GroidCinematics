package com.groid.cine.sim;

import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** The boxes a sight line meets, against the plain way of finding them: the same boxes in the same order, and so the same answer. */
class SolidTest {
    private static final int CELL = 4;

    private static boolean in(Solid.Box b, int x, int y, int z) {
        return x >= cell(b.x0()) && x <= cell(b.x1() - 1e-6) && y >= cell(b.y0()) && y <= cell(b.y1() - 1e-6) && z >= cell(b.z0()) && z <= cell(b.z1() - 1e-6);
    }

    private static int cell(double v) { return Math.floorDiv((int) Math.floor(v), CELL); }

    private static Set<Solid.Box> plain(List<Solid.Box> boxes, Vec3 a, Vec3 b) {
        Set<Solid.Box> out = new LinkedHashSet<>();
        int n = Math.max(1, (int) Math.ceil(a.distanceTo(b) / (CELL / 2.0)));
        for (int i = 0; i <= n; i++) {
            Vec3 p = a.lerp(b, i / (double) n);
            for (int x = cell(p.x) - 1; x <= cell(p.x) + 1; x++) for (int y = cell(p.y) - 1; y <= cell(p.y) + 1; y++) for (int z = cell(p.z) - 1; z <= cell(p.z) + 1; z++)
                for (Solid.Box o : boxes) if (in(o, x, y, z)) out.add(o);
        }
        return out;
    }

    @Test
    void theSameBoxesInTheSameOrder() {
        Random r = new Random(7);
        Solid s = new Solid();
        List<Solid.Box> all = new ArrayList<>();
        for (int i = 0; i < 400; i++) {
            double x = r.nextInt(60) - 30, y = r.nextInt(16) - 4, z = r.nextInt(60) - 30;
            Solid.Box b = new Solid.Box("b" + i, x, y, z, x + 0.5 + r.nextInt(9), y + 0.5 + r.nextInt(4), z + 0.5 + r.nextInt(9), r.nextInt(5) == 0);
            all.add(b);
            s.add(b);
        }
        for (int i = 0; i < 2000; i++) {
            Vec3 a = new Vec3(r.nextDouble() * 70 - 35, r.nextDouble() * 18 - 4, r.nextDouble() * 70 - 35);
            Vec3 b = i % 10 == 0 ? a : new Vec3(r.nextDouble() * 70 - 35, r.nextDouble() * 18 - 4, r.nextDouble() * 70 - 35);
            assertEquals(new ArrayList<>(plain(all, a, b)), new ArrayList<>(s.near(a, b)));
        }
    }
}
