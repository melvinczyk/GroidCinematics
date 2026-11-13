package com.groid.cinematics;

import static org.junit.jupiter.api.Assertions.assertTrue;

import com.groid.cinematics.added.antarchy.brain.Rig;
import java.util.Map;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

/**
 * The Queen's body blows must reach a player beside her (docs/GEMFED_OVERHAUL.md, the Queen; the King's lesson, docs/MOB_ART.md pitfall 8):
 * each striking limb's tip, posed by the server's own rig at the renderer's scale 2, must come within reach of the ground (or sweep wide, for
 * the tail and the wings) inside the window QueenKit gates and hits on.
 */
class QueenReachTest {
    private static final Rig QUEEN = Rig.of("geo/antarchy/queen.geo.json", "animations/antarchy/queen.animation.json");

    /** Lowest point of the tip in [from, to] s: {y, x, z, t}; widest sideways: {|x| max}. */
    static double[] low(String clip, String bone, double x, double y, double z, double from, double to) {
        double[] best = {Double.MAX_VALUE, 0, 0, 0, 0};
        for (double t = from; t <= to + 1e-6; t += 0.025) {
            Vec3 p = QUEEN.pose(Vec3.ZERO, 0, 2.0, Rig.layers("idle", 0.0, clip, t), Map.of()).point(bone, x, y, z);
            if (p.y < best[0]) best = new double[] {p.y, p.x, p.z, t, best[4]};
            best[4] = Math.max(best[4], Math.abs(p.x));
        }
        return best;
    }

    private static double[] say(String clip, String bone, double x, double y, double z, double from, double to) {
        double[] l = low(clip, bone, x, y, z, from, to);
        System.out.printf("%s %s: lowest %.1f at (%.1f, %.1f) %.3f s, widest %.1f%n", clip, bone, l[0], l[1], l[2], l[3], l[4]);
        return l;
    }

    @Test
    void headsReachTheGround() {
        assertTrue(say("void_maw", "head", 0, 92, -219, 0.75, 1.0)[0] < 2.5, "void_maw: the black head does not reach the ground");
        assertTrue(say("blink_strike", "R_head", -21, 82, -219, 0.2, 0.4)[0] < 2.5, "blink_strike: the frost-side head does not reach the ground");
        assertTrue(say("blink_strike", "head", 0, 92, -219, 0.4, 0.6)[0] < 2.5, "blink_strike: the crown head does not reach the ground");
    }

    @Test
    void tailAndWingsSweepLowAndWide() {
        double[] tail = say("tidal_lock", "Tail4", 0, 90, 275, 0.6, 1.05);
        assertTrue(tail[0] < 3.5 && tail[4] > 12, "tidal_lock: the tail tip must sweep low (" + tail[0] + ") and wide (" + tail[4] + ")");
        double[] shear = say("wing_shear", "L_wing3", 227, 95, 6, 0.4, 0.7);
        assertTrue(shear[0] < 3.0, "wing_shear: the blade wing only gets down to " + shear[0]);
        double[] beat = say("gravity_downbeat", "L_wing3", 227, 95, 6, 0.5, 0.75);
        assertTrue(beat[0] < 4.0, "gravity_downbeat: the wings only come down to " + beat[0]);
    }
}
