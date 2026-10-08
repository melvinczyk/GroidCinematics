package com.groid.cinematics.roaring.client;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.client.dev.AutoShot;
import com.groid.cinematics.roaring.RoaringBeats;

/** Dev: AutoShot's {@code roaring} mode. A floor high above the world (2000 200 2000), a Knight summoned on it, Aura filmed. */
public final class RoaringShots {
    private static final int X = 2000, Y = 200, Z = 2000;

    private RoaringShots() {}

    public static void plan() {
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
            AutoShot.cmd(p, "kill @e[type=!minecraft:player]");
            AutoShot.cmd(p, "fill " + (X - 30) + " " + Y + " " + (Z - 30) + " " + (X + 30) + " " + Y + " " + (Z + 30) + " minecraft:polished_blackstone");
            AutoShot.cmd(p, "fill " + (X - 30) + " " + (Y + 1) + " " + (Z - 30) + " " + (X + 30) + " " + (Y + 30) + " " + (Z + 30) + " minecraft:air");
            return true;
        });
        AutoShot.wait(30);
        RoaringBeats.Aura b = new RoaringBeats.Aura();
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "tp @s " + X + ".5 " + (Y + 1) + " " + (Z + 9) + ".5 180 8");
            AutoShot.cmd(p, "summon roaring:roaring_knight " + X + ".5 " + (Y + 1) + " " + Z + ".5");
            return true;
        });
        AutoShot.shots("roaring_aura", 4, 20, 14, 30, b.orbit + 10, b.orbit + 40, b.face - 6, b.face + 20, b.burst - 6, b.burst + 2, b.burst + 10, b.title + 10, b.release + 6);
        AutoShot.waitScene("roaring_aura");
        AutoShot.wait(40);
        GroidCinematics.LOG.info("[autoshot] roaring aura filmed");
    }
}
