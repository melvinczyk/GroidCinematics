package com.groid.cinematics.compat.cataclysm.maledictus.client;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.compat.cataclysm.maledictus.MaledictusBeats;
import com.groid.cinematics.cinema.dev.AutoShot;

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
        int d2 = b.dead + MaledictusBeats.Rise.DEAD_2, d3 = b.dead + MaledictusBeats.Rise.DEAD_3;
        AutoShot.shots(MaledictusBeats.RISE, 4, b.cold + 30, b.scratch + 40, b.scratch + 70, b.helvar + 2, b.helvar + 14, b.helvar + 30, b.scan + 6, b.scan + 30, b.settle + 2,
                b.notyou + 6, b.walk + 30, b.dead + 12, b.dead + 40, d2 + 12, d3 + 12, b.away + 10, b.away + 60, b.atStone - 20, b.atStone + 10, b.spin + 4, b.spin + 16, b.spin + 40,
                b.spin + 90, b.rise - 6, b.rise + 22, b.point + 6, b.point + 30, b.leap + 6, b.land + 3, b.land + 22, b.witness + 10, b.witness + 40, b.title - 20, b.title + 16, b.end - 8);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "groid boss maledictus prison");
            return true;
        });
        AutoShot.wait(10);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "gamemode survival");
            AutoShot.cmd(p, "effect give @s minecraft:resistance 100000 4 true");
            return true;
        });
        // 1. the Cursed Tombstone: the full Rising, then his death
        AutoShot.waitScene(MaledictusBeats.RISE);
        AutoShot.wait(30);
        MaledictusBeats.Death d = new MaledictusBeats.Death();
        AutoShot.shots(MaledictusBeats.DEATH, 6, d.end1 + 6, d.end2 + 6, d.title + 4, d.title + 30, d.release + 6);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "groid boss maledictus death");
            return true;
        });
        AutoShot.waitScene(MaledictusBeats.DEATH);
        // he leaves a tombstone behind: 2. Cataclysm's Boss Respawner in its place (the short Rising), and his death again
        AutoShot.wait(80);
        MaledictusBeats.Rise s = new MaledictusBeats.Rise(false);
        AutoShot.shots(MaledictusBeats.RISE_SHORT, 4, s.helvar + 6, s.settle + 4, s.walk + 40, s.dead + 40, s.atStone, s.spin + 20, s.rise + 40, s.land + 6, s.title + 16);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "groid boss maledictus respawner");
            return true;
        });
        AutoShot.waitScene(MaledictusBeats.RISE_SHORT);
        AutoShot.wait(30);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "groid boss maledictus death");
            return true;
        });
        AutoShot.waitScene(MaledictusBeats.DEATH);
        // 3. the tombstone again, lit again: the full Rising a second time (the log says whether it played)
        AutoShot.wait(80);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "groid boss maledictus relight");
            return true;
        });
        AutoShot.waitScene(MaledictusBeats.RISE);
        AutoShot.wait(30);
        GroidCinematics.LOG.info("[autoshot] maledictus filmed");
    }

    /**
     * Dev: a performance on its own in a flat world, from a fixed camera ({@code maledictuscard}: the rig's axes one bone at a time;
     * {@code maledictusrise}, {@code maledictusdeath}: the scene's performance run at 8x). Frames land in run/screenshots; make a
     * contact sheet of them with {@code python tools/sheet.py}.
     */
    public static void posePlan(String mode) {
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "gamerule doMobSpawning false");
            AutoShot.cmd(p, "gamemode creative");
            AutoShot.cmd(p, "time set noon");
            AutoShot.cmd(p, "gamerule doDaylightCycle false");
            AutoShot.cmd(p, "execute in minecraft:overworld run tp @s " + X + " 0 " + Z);
            return true;
        });
        AutoShot.wait(100);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "forceload add " + (X - 40) + " " + (Z - 40) + " " + (X + 40) + " " + (Z + 40));
            return true;
        });
        AutoShot.wait(80);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "execute in minecraft:overworld positioned " + X + " 0 " + (Z - 9) + " positioned over world_surface run tp @s ~ ~ ~ 0 20");
            AutoShot.cmd(p, "execute in minecraft:overworld positioned " + X + " 0 " + Z + " positioned over world_surface run summon cataclysm:maledictus ~ ~ ~ {NoAI:1b,Invulnerable:1b,PersistenceRequired:1b,Tags:[\"nocine\"]}");
            return true;
        });
        AutoShot.wait(40);
        int[] shots;
        int ticks;
        if (mode.equals("maledictuscard")) {
            MaledictusPreview.perf = MaledictusActing.card();
            MaledictusPreview.rate = 1F;
            MaledictusPreview.views = 3;
            MaledictusPreview.lookY = 1.5;
            MaledictusPreview.dist = 8;
            ticks = 15 * 45 + 20;
            shots = new int[15 * 3];
            for (int k = 0; k < 15; k++) for (int v = 0; v < 3; v++) shots[k * 3 + v] = 45 * k + 21 + v;
        } else {
            boolean death = mode.equals("maledictusdeath");
            int end;
            if (death) {
                MaledictusBeats.Death d = new MaledictusBeats.Death();
                MaledictusPreview.perf = MaledictusActing.death(d);
                end = d.end;
            } else {
                MaledictusBeats.Rise b = new MaledictusBeats.Rise(true);
                MaledictusPreview.perf = MaledictusActing.rise(b, true);
                end = b.end;
            }
            MaledictusPreview.rate = 8F;
            MaledictusPreview.views = 2;
            MaledictusPreview.lookY = 1.4;
            MaledictusPreview.dist = 6.2;
            MaledictusPreview.fov = 46;
            ticks = end / 8 + 10;
            int n = ticks / 4;
            shots = new int[n * 2];
            for (int i = 0; i < n; i++) {
                shots[2 * i] = 4 * i + 2;       // even ticks: the 3/4 view
                shots[2 * i + 1] = 4 * i + 3;   // the next: the side
            }
        }
        AutoShot.shots(MaledictusPreview.KEY, shots);
        int dur = ticks;
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "groid boss maledictus pose " + dur);
            return true;
        });
        AutoShot.waitScene(MaledictusPreview.KEY);
        AutoShot.wait(20);
        GroidCinematics.LOG.info("[autoshot] {} filmed", mode);
    }
}
