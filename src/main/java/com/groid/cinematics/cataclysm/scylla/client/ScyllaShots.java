package com.groid.cinematics.cataclysm.scylla.client;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.cataclysm.scylla.ScyllaBeats;
import com.groid.cinematics.client.dev.AutoShot;

/**
 * Dev: AutoShot's {@code scylla} mode. A prismarine dais ringed by shallow sea at 2000 100 2000, one Scylla on it, woken, put
 * through both phase changes and killed, each scene filmed.
 */
public final class ScyllaShots {
    private static final int X = 2000, Y = 100, Z = 2000;

    private ScyllaShots() {}

    public static void plan() {
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "gamerule doMobSpawning false");
            AutoShot.cmd(p, "gamemode creative");
            AutoShot.cmd(p, "time set midnight");
            AutoShot.cmd(p, "gamerule doDaylightCycle false");
            AutoShot.cmd(p, "execute in minecraft:overworld run tp @s " + X + " " + (Y + 3) + " " + Z);
            return true;
        });
        AutoShot.wait(100);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "kill @e[type=!minecraft:player]");
            AutoShot.cmd(p, "fill " + (X - 40) + " " + (Y - 4) + " " + (Z - 40) + " " + (X + 40) + " " + Y + " " + (Z + 40) + " minecraft:prismarine_bricks");
            AutoShot.cmd(p, "fill " + (X - 40) + " " + (Y + 1) + " " + (Z - 40) + " " + (X + 40) + " " + (Y + 40) + " " + (Z + 40) + " minecraft:air");
            return true;
        });
        AutoShot.wait(40);
        AutoShot.step((mc, p) -> {
            // the sea: a shallow layer over everything but the dais
            AutoShot.cmd(p, "fill " + (X - 40) + " " + (Y + 1) + " " + (Z - 40) + " " + (X + 40) + " " + (Y + 1) + " " + (Z + 40) + " minecraft:water");
            AutoShot.cmd(p, "fill " + (X - 9) + " " + (Y + 1) + " " + (Z - 9) + " " + (X + 9) + " " + (Y + 1) + " " + (Z + 9) + " minecraft:dark_prismarine");
            AutoShot.cmd(p, "fill " + (X - 9) + " " + (Y + 2) + " " + (Z - 9) + " " + (X + 9) + " " + (Y + 2) + " " + (Z + 9) + " minecraft:air");
            AutoShot.cmd(p, "kill @e[type=minecraft:item]");
            return true;
        });
        AutoShot.wait(40);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "summon cataclysm:scylla " + X + ".5 " + (Y + 2) + " " + Z + ".5");
            AutoShot.cmd(p, "tp @s " + X + ".5 " + (Y + 2) + " " + (Z + 14) + ".5 180 5");
            return true;
        });
        AutoShot.wait(60);
        ScyllaBeats.Wake w = new ScyllaBeats.Wake();
        AutoShot.shots(ScyllaBeats.WAKE, 4, w.whisper + 60, w.log + 60, w.tide + 4, w.helvar + 40, w.paid + 30, w.captain + 40, w.sunk + 12, w.sunk + 50,
                w.rise + 20, w.stir + 10, w.stir + 50, w.stir + 85, w.stir + 115, w.release + 2, w.release + 10, w.release + 24, w.release + 40, w.title + 10, w.end - 6);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "groidcine scylla wake");
            return true;
        });
        AutoShot.waitScene(ScyllaBeats.WAKE);
        AutoShot.wait(80);
        ScyllaBeats.Tide t = new ScyllaBeats.Tide();
        AutoShot.shots(ScyllaBeats.TIDE, 4, t.one + 20, t.two + 4, t.two + 30, t.release + 4, t.release + 20, t.title + 8, t.end - 6);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "groidcine scylla tide");
            return true;
        });
        AutoShot.waitScene(ScyllaBeats.TIDE);
        AutoShot.wait(80);
        ScyllaBeats.Deep d = new ScyllaBeats.Deep();
        AutoShot.shots(ScyllaBeats.DEEP, 4, d.no + 20, d.crack + 20, d.hold + 10, d.release + 4, d.release + 24, d.title + 8, d.end - 6);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "groidcine scylla deep");
            return true;
        });
        AutoShot.waitScene(ScyllaBeats.DEEP);
        AutoShot.wait(80);
        ScyllaBeats.Death e = new ScyllaBeats.Death();
        AutoShot.shots(ScyllaBeats.DEATH, 6, 40, e.ledger + 20, e.ledger + 60, e.sea + 10, e.sea + 60, e.title + 10, e.release + 20, e.end - 6);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "groidcine scylla death");
            return true;
        });
        AutoShot.waitScene(ScyllaBeats.DEATH);
        AutoShot.wait(40);
        GroidCinematics.LOG.info("[autoshot] scylla filmed");
    }
}
