package com.groid.cinematics.cataclysm.maledictus.client;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.cataclysm.maledictus.MaledictusBeats;
import com.groid.cinematics.client.dev.AutoShot;

/** Dev: AutoShot's {@code maledictus} mode. A snowy floor at 2000 100 2000, a Cursed Tombstone lit on it (the real summon), the Rising filmed, then his death. */
public final class MaledictusShots {
    private static final int X = 2000, Y = 100, Z = 2000;

    private MaledictusShots() {}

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
            AutoShot.cmd(p, "forceload add " + (X - 80) + " " + (Z - 80) + " " + (X + 80) + " " + (Z + 80));
            return true;
        });
        AutoShot.wait(120);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "gamemode creative");
            AutoShot.cmd(p, "execute in minecraft:overworld positioned " + X + " 0 " + Z + " positioned over world_surface run tp @s ~ ~ ~");
            return true;
        });
        AutoShot.wait(60);
        MaledictusBeats.Rise b = new MaledictusBeats.Rise(true);
        AutoShot.shots(MaledictusBeats.RISE, 4, b.cold + 30, b.scratch + 40, b.scratch + 70, b.helvar + 2, b.helvar + 12, b.helvar + 30, b.emerge + 14, b.emerge + 50, b.notyou + 14,
                b.dead + 40, b.debt + 40, b.descend + 30, b.land + 4, b.land + 24, b.rise + 30, b.come + 14, b.come + 40, b.title + 16, b.end - 8);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "groidcine maledictus prison");
            return true;
        });
        AutoShot.wait(10);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "gamemode survival");
            AutoShot.cmd(p, "effect give @s minecraft:resistance 100000 4 true");
            return true;
        });
        AutoShot.waitScene(MaledictusBeats.RISE);
        AutoShot.wait(30);
        MaledictusBeats.Death d = new MaledictusBeats.Death();
        AutoShot.shots(MaledictusBeats.DEATH, 6, d.end1 + 6, d.end2 + 6, d.title + 4, d.title + 30, d.release + 6);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "groidcine maledictus death");
            return true;
        });
        AutoShot.waitScene(MaledictusBeats.DEATH);
        AutoShot.wait(30);
        GroidCinematics.LOG.info("[autoshot] maledictus filmed");
    }
}
