package com.groid.cinematics.compat.alexscaves.lux.client;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.compat.alexscaves.lux.LuxBeats;
import com.groid.cinematics.cinema.dev.AutoShot;

/** Dev: AutoShot's {@code lux} mode. A basalt floor at 2000 3 2000, one Luxtructosaurus on it: the wake, the rage, the fall filmed. */
public final class LuxShots {
    private static final int X = 2000, Y = 3, Z = 2000;

    private LuxShots() {}

    public static void plan() {
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "gamerule doMobSpawning false");
            AutoShot.cmd(p, "gamemode creative");
            AutoShot.cmd(p, "time set noon");
            AutoShot.cmd(p, "gamerule doDaylightCycle false");
            AutoShot.cmd(p, "execute in minecraft:overworld run tp @s " + X + " " + (Y + 1) + " " + Z);
            return true;
        });
        AutoShot.wait(100);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "kill @e[type=!minecraft:player]");
            AutoShot.cmd(p, "fill " + (X - 48) + " " + Y + " " + (Z - 48) + " " + (X + 48) + " " + Y + " " + (Z + 48) + " minecraft:basalt");
            AutoShot.cmd(p, "fill " + (X - 48) + " " + (Y + 1) + " " + (Z - 48) + " " + (X + 48) + " " + (Y + 40) + " " + (Z + 48) + " minecraft:air");
            return true;
        });
        AutoShot.wait(30);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "summon alexscaves:luxtructosaurus " + X + ".5 " + (Y + 1) + " " + Z + ".5");
            AutoShot.cmd(p, "tp @s " + X + ".5 " + (Y + 1) + " " + (Z + 30) + ".5 180 5");
            AutoShot.cmd(p, "gamemode survival");
            AutoShot.cmd(p, "effect give @s minecraft:resistance 100000 4 true");
            return true;
        });
        AutoShot.wait(120);
        LuxBeats.Wake w = new LuxBeats.Wake();
        AutoShot.shots("lux_wake", 4, w.fall + 14, w.fall + 30, w.hit - 4, w.hit + 3, w.hit + 30, w.cracks + 30, w.erupt + 4, w.erupt + 16, w.erupt + 32, w.erupt + 44,
                w.release + 4, w.release + 24, w.release + 44, w.release + 64, w.release + 90, w.roar - 4, w.roar + 4, w.roar + 14, w.roar + 30, w.roar + 60,
                w.title + 20, w.end - 6);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "groid boss lux wake");
            return true;
        });
        AutoShot.waitScene("lux_wake");
        AutoShot.wait(60);
        LuxBeats.Rage r = new LuxBeats.Rage();
        AutoShot.shots("lux_rage", 4, 20, r.release - 14, r.release + 4, r.release + 18, r.release + 34, r.release + 60, r.end - 6);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "groid boss lux rage");
            return true;
        });
        AutoShot.waitScene("lux_rage");
        AutoShot.wait(40);
        LuxBeats.Death d = new LuxBeats.Death();
        AutoShot.shots("lux_fall", 4, 30, 60, 100, d.soul + 4, d.soul + 30, d.end - 6);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "groid boss lux death");
            return true;
        });
        AutoShot.waitScene("lux_fall");
        AutoShot.wait(40);
        GroidCinematics.LOG.info("[autoshot] lux filmed");
    }

    /** The fight itself: summon it, sit through the wake, then a frame every 25 ticks of it using its moves on the player. */
    public static void fightPlan() {
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "gamerule doMobSpawning false");
            AutoShot.cmd(p, "gamemode creative");
            AutoShot.cmd(p, "time set noon");
            AutoShot.cmd(p, "gamerule doDaylightCycle false");
            AutoShot.cmd(p, "execute in minecraft:overworld run tp @s " + X + " " + (Y + 1) + " " + Z);
            return true;
        });
        AutoShot.wait(100);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "kill @e[type=!minecraft:player]");
            AutoShot.cmd(p, "fill " + (X - 48) + " " + Y + " " + (Z - 48) + " " + (X + 48) + " " + Y + " " + (Z + 48) + " minecraft:basalt");
            AutoShot.cmd(p, "fill " + (X - 48) + " " + (Y + 1) + " " + (Z - 48) + " " + (X + 48) + " " + (Y + 40) + " " + (Z + 48) + " minecraft:air");
            return true;
        });
        AutoShot.wait(30);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "summon alexscaves:luxtructosaurus " + X + ".5 " + (Y + 1) + " " + Z + ".5");
            AutoShot.cmd(p, "tp @s " + X + ".5 " + (Y + 1) + " " + (Z + 22) + ".5 180 8");
            AutoShot.cmd(p, "gamemode survival");
            AutoShot.cmd(p, "effect give @s minecraft:regeneration 100000 4 true");
            AutoShot.cmd(p, "effect give @s minecraft:resistance 100000 2 true");
            return true;
        });
        AutoShot.waitScene("lux_wake");
        AutoShot.wait(60);
        for (int i = 0; i < 48; i++) {
            final String name = "luxfight_" + String.format("%02d", i);
            AutoShot.step((mc, p) -> {
                AutoShot.grab(mc, name);
                return true;
            });
            AutoShot.wait(25);
        }
        GroidCinematics.LOG.info("[autoshot] lux fight filmed");
    }
}
