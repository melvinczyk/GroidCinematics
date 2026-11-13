package com.groid.cinematics;

import static org.junit.jupiter.api.Assertions.assertTrue;

import com.groid.cinematics.added.antarchy.brain.Rig;
import java.util.Map;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

/**
 * The King's melee clips must reach a player standing on the ground (docs/GEMFED_OVERHAUL.md, the King). Filmed 2026-11-12: his heads ride about
 * 11 blocks up; bite_combo and head_sweep were gated and timed on the wrong head (one cocked back or lifted out of the way), so their reach check never passed and the brain never picked them. Each striking
 * head's tip (the points KingBrain's reach uses, at the renderer's scale 2) must come down near the ground ahead of him inside the clip's
 * contact window.
 */
class KingReachTest {
    private static final Rig KING = Rig.of("geo/antarchy/king.geo.json", "animations/antarchy/king.animation.json");

    /** Lowest the head's tip gets in [from, to] s, and how far ahead of the King's centre it is there. */
    private static double[] low(String clip, String head, double x, double y, double from, double to) {
        double best = Double.MAX_VALUE, fwd = 0, at = 0;
        for (double t = from; t <= to + 1e-6; t += 0.025) {
            Vec3 p = KING.pose(Vec3.ZERO, 0, 2.0, Rig.layers("idle", 0.0, clip, t), Map.of()).point(head, x, y + 4, -219);
            if (p.y < best) {
                best = p.y;
                fwd = p.z;
                at = t;
            }
        }
        return new double[] {best, fwd, at};
    }

    private static void reaches(String clip, String head, double x, double y, double from, double to) {
        double[] l = low(clip, head, x, y, from, to);
        System.out.printf("%s %s: lowest %.1f, %.1f ahead at %.3f s%n", clip, head, l[0], l[1], l[2]);
        assertTrue(l[0] < 2.5, clip + ": " + head + " only gets down to " + l[0] + " blocks over the ground");
        assertTrue(Math.abs(l[1]) > 12, clip + ": " + head + " strikes under his own body (" + l[1] + " ahead)");
    }

    @Test
    void biteComboHeadsReachTheGround() {
        reaches("bite_combo", "L_head", 21, 78, 0.3, 0.5);       // the windows KingKit gates and hits on
        reaches("bite_combo", "R_head", -21, 78, 0.7, 0.9);
        reaches("bite_combo", "head", 0, 87, 1.15, 1.35);
    }

    @Test
    void headSweepReachesTheGround() {
        reaches("head_sweep", "head", 0, 87, 0.4, 0.65);
    }
}
