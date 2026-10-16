package com.groid.cinematics.compat.cataclysm.monstrosity.client;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.compat.cataclysm.monstrosity.MonstrosityBeats;
import com.groid.cinematics.cinema.dev.AutoShot;

/** Dev: AutoShot's {@code monstrosity} mode. A stone floor at 2000 100 2000, one Monstrosity on it, woken, the Charter filmed. */
public final class MonstrosityShots {
    private static final int X = 2000, Y = 100, Z = 2000;

    private MonstrosityShots() {}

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
            AutoShot.cmd(p, "kill @e[type=minecraft:item]");
            AutoShot.cmd(p, "fill " + (X - 30) + " " + Y + " " + (Z - 30) + " " + (X + 30) + " " + Y + " " + (Z + 30) + " minecraft:blackstone");
            AutoShot.cmd(p, "fill " + (X - 30) + " " + (Y + 1) + " " + (Z - 30) + " " + (X + 30) + " " + (Y + 30) + " " + (Z + 30) + " minecraft:air");
            return true;
        });
        AutoShot.wait(30);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "kill @e[type=minecraft:item]");
            return true;
        });
        AutoShot.wait(10);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "summon cataclysm:netherite_monstrosity " + X + ".5 " + (Y + 1) + " " + Z + ".5 {NoAI:1b}");
            AutoShot.cmd(p, "tp @s " + X + ".5 " + (Y + 1) + " " + (Z + 14) + ".5 180 5");
            AutoShot.cmd(p, "gamemode survival");
            AutoShot.cmd(p, "effect give @s minecraft:resistance 100000 4 true");
            return true;
        });
        AutoShot.wait(40);
        MonstrosityBeats.Charter b = new MonstrosityBeats.Charter();
        AutoShot.shots("monstrosity_charter", 4, b.crane + 30, b.script + 30, b.tug + 20, b.rewrite + 6, b.rewrite + 24, b.sense + 8, b.voice + 20, b.voice + 80,
                b.release + 2, b.release + 8, b.release + 16, b.release + 30, b.title + 10, b.end - 6);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "groid boss monstrosity wake");
            return true;
        });
        AutoShot.waitScene("monstrosity_charter");
        AutoShot.wait(40);
        GroidCinematics.LOG.info("[autoshot] monstrosity charter filmed");
    }
}
