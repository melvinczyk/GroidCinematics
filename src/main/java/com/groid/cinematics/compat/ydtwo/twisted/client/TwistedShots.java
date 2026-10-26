package com.groid.cinematics.compat.ydtwo.twisted.client;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.cinema.dev.AutoShot;
import com.groid.cinematics.compat.ydtwo.twisted.TwistedBeats;

/**
 * Dev: AutoShot's {@code twisted} mode, on the titans' flat world (a stone floor at 2000 -61 2000, noon): the Twisted Warden summoned 28
 * blocks off the player (survival, so it hunts them), its intro filmed, then each of our moves and the reach of its own skills, the player
 * put back 24 blocks from it, looking at it, for every one.
 */
public final class TwistedShots {
    private static final int X = 2000, Z = 2000, G = -61;
    private static final String TW = "@e[type=ydtwo:twisted_warden,limit=1]";

    private TwistedShots() {}

    private static void put() {
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "execute at " + TW + " run tp @s ~ ~ ~24 facing ~ ~8 ~");
            AutoShot.cmd(p, "effect give @s minecraft:instant_health 1 4 true");
            return true;
        });
        AutoShot.wait(8);
    }

    private static void move(String name, int... ticks) {
        put();
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "groid twisted move " + name);
            return true;
        });
        int last = 0;
        for (int k = 0; k < ticks.length; k++) {
            AutoShot.wait(ticks[k] - last);
            last = ticks[k];
            String file = "twisted_move_" + name + "_" + (char) ('a' + k) + ".png";
            AutoShot.step((mc, p) -> {
                AutoShot.grab(mc, file);
                return true;
            });
        }
        AutoShot.wait(60);
    }

    public static void plan() {
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "gamerule doMobSpawning false");
            AutoShot.cmd(p, "gamemode creative");
            AutoShot.cmd(p, "time set noon");
            AutoShot.cmd(p, "gamerule doDaylightCycle false");
            AutoShot.cmd(p, "gamerule mobGriefing false");
            AutoShot.cmd(p, "execute in minecraft:overworld run tp @s " + X + " " + (G + 1) + " " + Z);
            return true;
        });
        AutoShot.wait(260);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "kill @e[type=!minecraft:player]");
            AutoShot.cmd(p, "fill " + (X - 48) + " " + G + " " + (Z - 48) + " " + (X + 48) + " " + G + " " + (Z + 48) + " minecraft:stone");
            AutoShot.cmd(p, "fill " + (X - 48) + " " + (G + 1) + " " + (Z - 48) + " " + (X + 48) + " " + (G + 40) + " " + (Z + 48) + " minecraft:air");
            AutoShot.cmd(p, "tp @s " + X + ".5 " + (G + 1) + " " + (Z + 28) + ".5 180 5");
            AutoShot.cmd(p, "gamemode survival");
            AutoShot.cmd(p, "effect give @s minecraft:resistance 100000 4 true");
            AutoShot.cmd(p, "effect give @s minecraft:regeneration 100000 4 true");
            return true;
        });
        AutoShot.wait(30);
        TwistedBeats.Wake b = new TwistedBeats.Wake();
        AutoShot.shots(TwistedBeats.WAKE, 6, b.trembles + 10, b.cracks + 6, b.cracks + 24, b.souls + 6, b.souls + 20, b.heave + 10, b.burst - 2, b.burst + 6, b.burst + 20,
                b.release + 8, b.hand + 14, b.body + 10, b.body + 30, b.stood - 6, b.stood + 6, b.title + 24, b.end - 6);
        AutoShot.step((mc, p) -> {
            mc.options.hideGui = true;
            AutoShot.cmd(p, "summon ydtwo:twisted_warden " + X + ".5 " + (G + 1) + " " + Z + ".5");
            return true;
        });
        AutoShot.waitScene(TwistedBeats.WAKE);
        AutoShot.wait(80);
        move("pounce", 6, 16, 28, 38);
        move("rampage", 6, 16, 26, 38, 46);
        move("shriek", 10, 22, 30, 44);
        move("quake", 10, 24, 40, 52);
        move("lash", 8, 20, 30, 40);
        move("barrage", 10, 26, 36, 46);
        move("pull", 10, 24, 38, 50);
        GroidCinematics.LOG.info("[autoshot] twisted filmed");
    }
}
