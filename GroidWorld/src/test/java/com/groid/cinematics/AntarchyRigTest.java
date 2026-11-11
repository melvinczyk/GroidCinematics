package com.groid.cinematics;

import static org.junit.jupiter.api.Assertions.assertTrue;

import com.groid.cinematics.added.antarchy.brain.Rig;
import java.util.Map;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

/**
 * The server's pose of the Kraken (added/antarchy/brain/Rig, docs/ANTARCHY_OVERHAUL.md) against Blockbench's own (bb_mcp: the clip previewed,
 * the hand group's world position). Blockbench's view space is GeckoLib's (x mirrored), so a Blockbench point b is at (-b.x, b.y, -b.z) * 1.5 / 16
 * from a Kraken facing yaw 0. GeckoLib's spline differs from Blockbench's between keys (metres where a channel swings hard), so the cases sit on keyframes.
 */
class AntarchyRigTest {
    private static final Rig KRAKEN = Rig.of("geo/antarchy/kraken.geo.json", "animations/antarchy/kraken.animation.json");

    private static void near(String bone, String clip, double t, double bx, double by, double bz) {
        Vec3 got = KRAKEN.pose(Vec3.ZERO, 0, 1.5, Rig.layers(clip, t), Map.of()).pivot(bone);
        Vec3 want = new Vec3(-bx, by, -bz).scale(1.5 / 16);
        assertTrue(got.distanceTo(want) < 0.5, bone + " in " + clip + "@" + t + ": got " + got + ", Blockbench " + want);
    }

    @Test
    void handsWhereBlockbenchPutsThem() {
        near("l_hand2", "idle", 0.0, -101.633, 25.975, -6.975);
        near("r_hand2", "idle", 0.0, 101.633, 25.975, -6.975);
        near("r_hand2", "swing_left", 0.6, 29.75, -203, -12.5);
        near("l_hand2", "swing_left", 0.375, -58.599, 101.493, 201.811);
        near("l_hand2", "swing_left", 0.8333, -27.708, 148.83, -254.003);
        near("r_hand2", "reel", 0.55, -62.293, 246.623, -495.891);
    }
}
