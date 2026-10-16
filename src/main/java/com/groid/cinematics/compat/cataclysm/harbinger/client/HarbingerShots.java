package com.groid.cinematics.compat.cataclysm.harbinger.client;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.compat.cataclysm.harbinger.HarbingerBeats;
import com.groid.cinematics.cinema.dev.AutoShot;

/** Dev: AutoShot's {@code harbinger} mode. A floor high above the world (2000 200 2000), clear of whatever generated below, one dormant Harbinger on it, a star offered, Boot filmed. */
public final class HarbingerShots {
    private static final int X = 2000, Y = 200, Z = 2000;

    private HarbingerShots() {}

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
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "kill @e[type=minecraft:item]");
            AutoShot.cmd(p, "summon cataclysm:the_harbinger " + X + ".5 " + (Y + 1) + " " + Z + ".5");
            AutoShot.cmd(p, "tp @s " + X + ".5 " + (Y + 1) + " " + (Z + 9) + ".5 180 8");
            return true;
        });
        AutoShot.wait(80);
        HarbingerBeats.Boot b = new HarbingerBeats.Boot();
        AutoShot.shots("harbinger_boot", 4, 40, b.start + 14, b.start + 34, b.insert + 2, b.insert + 30, b.log + 40, b.scan + 6, b.scan + 20, b.lock + 6, b.lock + 30,
                b.annihilate + 6, b.annihilate + 22, b.glitch + 6, b.glitch + 30, b.glitch + 55, b.surge + 20, b.power + 2, b.power + 20, b.power + 34, b.title + 14, b.end - 6);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "groid boss harbinger boot");
            return true;
        });
        AutoShot.waitScene("harbinger_boot");
        AutoShot.wait(40);
        GroidCinematics.LOG.info("[autoshot] harbinger boot filmed");
    }
}
