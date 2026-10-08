package com.groid.cinematics.cataclysm.remnant.client;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.cataclysm.remnant.RemnantBeats;
import com.groid.cinematics.client.dev.AutoShot;

/**
 * Dev: AutoShot's {@code remnant} mode (and {@code remnantscout}, which only looks round the chamber). The Cursed Pyramid is built
 * high above the world (2000 130 2000, clear of the terrain), the player put before the sleeping Remnant, the necklace given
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
            AutoShot.cmd(p, "forceload add " + (X - 80) + " " + (Z - 80) + " " + (X + 80) + " " + (Z + 80));
            return true;
        });
        AutoShot.wait(140);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "kill @e[type=!minecraft:player]");
            AutoShot.cmd(p, "groidcine remnant pyramid");
            return true;
        });
        AutoShot.wait(60);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "effect give @s minecraft:night_vision 100000 0 true");
            return true;
        });
        AutoShot.wait(20);
        if (scout) {
            String[] views = {"2036 112 2018", "2032 112 2030", "2040 121 2022", "2044 112 2024", "2040 111 2040", "2030 111 2036"};
            for (int i = 0; i < views.length; i++) {
                final int k = i;
                AutoShot.step((mc, p) -> {
                    AutoShot.cmd(p, "tp @s " + views[k] + " facing 2044 112 2033");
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
        AutoShot.shots(RemnantBeats.WAKE, 30, 100, 175, 215, 260, 320, 380, 430, 480, 515, b.power + 4, b.power + 30, b.power + 60, b.release - 4, b.end - 6);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "gamemode survival");
            AutoShot.cmd(p, "effect give @s minecraft:resistance 100000 4 true");
            AutoShot.cmd(p, "groidcine remnant wake");
            return true;
        });
        AutoShot.waitScene(RemnantBeats.WAKE);
        AutoShot.wait(40);
        GroidCinematics.LOG.info("[autoshot] remnant filmed");
    }
}
