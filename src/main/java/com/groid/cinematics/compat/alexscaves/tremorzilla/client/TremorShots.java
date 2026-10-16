package com.groid.cinematics.compat.alexscaves.tremorzilla.client;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.compat.alexscaves.tremorzilla.TremorBeats;
import com.groid.cinematics.cinema.dev.AutoShot;

/** Dev: AutoShot's {@code tremor} mode. A stone floor at 2000 3 2000, one Tremorzilla summoned on it: it rises, goes Ultra, falls. */
public final class TremorShots {
    private static final int X = 2000, Y = 3, Z = 2000;

    private TremorShots() {}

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
            AutoShot.cmd(p, "fill " + (X - 48) + " " + Y + " " + (Z - 48) + " " + (X + 48) + " " + Y + " " + (Z + 48) + " minecraft:stone");
            AutoShot.cmd(p, "fill " + (X - 48) + " " + (Y + 1) + " " + (Z - 48) + " " + (X + 48) + " " + (Y + 40) + " " + (Z + 48) + " minecraft:air");
            AutoShot.cmd(p, "tp @s " + X + ".5 " + (Y + 1) + " " + (Z + 45) + ".5 180 5");
            AutoShot.cmd(p, "gamemode survival");
            AutoShot.cmd(p, "effect give @s minecraft:resistance 100000 4 true");
            return true;
        });
        AutoShot.wait(30);
        TremorBeats.Wake w = new TremorBeats.Wake();
        AutoShot.shots("tremor_wake", 30, 66, w.reveal + 4, w.roar + 14, w.roar + 40, w.charge + 14, w.beam + 12, w.beam + 40, w.title + 30, w.end - 6);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "summon alexscaves:tremorzilla " + X + ".5 " + (Y + 1) + " " + Z + ".5");
            return true;
        });
        AutoShot.waitScene("tremor_wake");
        AutoShot.wait(60);
        TremorBeats.Ultra u = new TremorBeats.Ultra();
        AutoShot.shots("tremor_ultra", 40, u.flicker + 10, u.flicker + 36, u.turn + 4, u.turn + 9, u.roar + 12, u.beam + 10, u.beam + 40, u.end - 10);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "groid boss tremor ultra");
            return true;
        });
        AutoShot.waitScene("tremor_ultra");
        AutoShot.wait(40);
        TremorBeats.Death d = new TremorBeats.Death();
        AutoShot.shots("tremor_fall", 14, d.roar + 14, d.beam + 10, d.beam + 36, d.core + 40, d.melt - 6, d.melt + 6, d.melt + 40, d.end - 10);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "groid boss tremor death");
            return true;
        });
        AutoShot.waitScene("tremor_fall");
        AutoShot.wait(40);
        GroidCinematics.LOG.info("[autoshot] tremor filmed");
    }
}
