package com.groid.cinematics.compat.cataclysm.remnant.client;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.compat.cataclysm.remnant.RemnantBeats;
import com.groid.cinematics.cinema.dev.AutoShot;

/**
 * Dev: AutoShot's {@code remnant} mode (and {@code remnantscout}, which only looks round the chamber). The Cursed Pyramid is built
 * on the superflat test world (2000 61 2000), the player put before the sleeping Remnant, the necklace given
 * (the real trigger), and The Dry One filmed.
 */
public final class RemnantShots {
    private static final int X = 2000, Y = 100, Z = 2000;

    private RemnantShots() {}

    public static void plan(boolean scout) {
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "gamerule doMobSpawning false");
            AutoShot.cmd(p, "gamemode creative");
            AutoShot.cmd(p, "time set midnight");
            AutoShot.cmd(p, "gamerule doDaylightCycle false");
            AutoShot.cmd(p, "execute in minecraft:overworld run tp @s " + X + " " + (Y + 1) + " " + Z);
            return true;
        });
        AutoShot.wait(100);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "forceload add " + (X - 72) + " " + (Z - 72) + " " + (X + 72) + " " + (Z + 72));
            return true;
        });
        AutoShot.wait(140);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "kill @e[type=!minecraft:player]");
            AutoShot.cmd(p, "groid boss remnant pyramid");
            return true;
        });
        AutoShot.wait(60);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "effect give @s minecraft:night_vision 100000 0 true");
            return true;
        });
        AutoShot.wait(20);
        if (scout) {
            int[][] spots = {{8, 3, 0}, {0, 3, 8}, {-8, 3, 0}, {0, 3, -8}, {0, 13, 1}, {4, 1, 4}, {12, 6, 0}, {0, 6, 12}};
            for (int i = 0; i < spots.length; i++) {
                final int k = i;
                AutoShot.step((mc, p) -> {
                    String at = "@e[type=cataclysm:ancient_remnant,limit=1]";
                    AutoShot.cmd(p, "execute at " + at + " run tp @s ~" + spots[k][0] + " ~" + spots[k][1] + " ~" + spots[k][2] + " facing entity " + at + " feet");
                    return true;
                });
                AutoShot.wait(24);
                AutoShot.step((mc, p) -> {
                    AutoShot.grab(mc, "remnant_scout_" + k);
                    return true;
                });
                AutoShot.wait(6);
            }
            return;
        }
        RemnantBeats.Wake b = new RemnantBeats.Wake();
        AutoShot.shots(RemnantBeats.WAKE, 25, 70, 125, 160, 190, 215, 240, 262, 285, 330, 380, 420, 450, 478, b.power + 4, b.power + 30, b.power + 60, b.release - 4, b.end - 6);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "gamemode survival");
            AutoShot.cmd(p, "effect give @s minecraft:resistance 100000 4 true");
            AutoShot.cmd(p, "groid boss remnant wake");
            return true;
        });
        AutoShot.waitScene(RemnantBeats.WAKE);
        AutoShot.wait(40);
        GroidCinematics.LOG.info("[autoshot] remnant filmed");
    }
}
