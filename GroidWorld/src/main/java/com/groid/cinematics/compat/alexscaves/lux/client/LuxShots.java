package com.groid.cinematics.compat.alexscaves.lux.client;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.compat.alexscaves.lux.LuxBeats;
import com.groid.cinematics.cinema.dev.AutoShot;

/** Dev: AutoShot's {@code lux} mode. A basalt floor at 2000 3 2000, one Luxtructosaurus on it: the wake, the rage, the fall filmed. */
public final class LuxShots {
    private static final int X = 2000, Y = 3, Z = 2000;

    private LuxShots() {}

    /** Each new move in turn, on its own: the boss put back in the middle and the player in front of it, a frame every 8 ticks through the move. */
    public static void movesPlan() {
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
            AutoShot.cmd(p, "fill " + (X - 40) + " " + Y + " " + (Z - 40) + " " + (X + 40) + " " + Y + " " + (Z + 40) + " minecraft:basalt");
            for (int y = Y + 1; y <= Y + 30; y += 4)                                       // /fill takes 32768 blocks at most
                AutoShot.cmd(p, "fill " + (X - 40) + " " + y + " " + (Z - 40) + " " + (X + 40) + " " + (y + 3) + " " + (Z + 40) + " minecraft:air");
            return true;
        });
        AutoShot.wait(30);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "summon alexscaves:luxtructosaurus " + X + ".5 " + (Y + 1) + " " + Z + ".5");
            return true;
        });
        AutoShot.waitScene("lux_wake");
        AutoShot.wait(60);
        // name, how far in front of it the player stands, frames (one every 8 ticks)
        String[][] moves = {{"meteors", "18", "13"}, {"tail_sweep", "16", "9"}, {"kick", "18", "8"}, {"geysers", "18", "12"}, {"flood", "14", "20"},
                {"leap", "26", "10"}, {"rock_throw", "18", "8"}, {"magma_wave", "18", "10"}, {"spit", "18", "11"}, {"roar_slam", "14", "8"}};
        for (String[] mv : moves) {
            final String move = mv[0];
            final int ahead = Integer.parseInt(mv[1]);
            AutoShot.step((mc, p) -> {
                AutoShot.cmd(p, "gamemode survival");
                AutoShot.cmd(p, "attribute @s minecraft:generic.max_health base set 4000");
                AutoShot.cmd(p, "effect give @s minecraft:instant_health 1 10 true");
                AutoShot.cmd(p, "tp @e[type=alexscaves:luxtructosaurus,limit=1] " + X + ".5 " + (Y + 1) + " " + Z + ".5 0 0");
                AutoShot.cmd(p, "tp @s " + X + ".5 " + (Y + 1) + " " + (Z + ahead) + ".5 180 12");
                return true;
            });
            AutoShot.wait(10);
            AutoShot.step((mc, p) -> {
                AutoShot.cmd(p, "groid lux move " + move);
                return true;
            });
            for (int i = 0; i < Integer.parseInt(mv[2]); i++) {
                final String name = "luxmove_" + move + "_" + String.format("%02d", i);
                AutoShot.wait(i == 0 ? 6 : 8);
                AutoShot.step((mc, p) -> {
                    AutoShot.grab(mc, name);
                    return true;
                });
            }
            AutoShot.wait(80);
        }
        GroidCinematics.LOG.info("[autoshot] lux moves filmed");
    }

    /** Close up: the player stands at its foot and does nothing; it should swat or stomp, and a stomp stuns. */
    public static void reactPlan() {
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
            AutoShot.cmd(p, "fill " + (X - 40) + " " + Y + " " + (Z - 40) + " " + (X + 40) + " " + Y + " " + (Z + 40) + " minecraft:basalt");
            for (int y = Y + 1; y <= Y + 30; y += 4)
                AutoShot.cmd(p, "fill " + (X - 40) + " " + y + " " + (Z - 40) + " " + (X + 40) + " " + (y + 3) + " " + (Z + 40) + " minecraft:air");
            return true;
        });
        AutoShot.wait(30);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "summon alexscaves:luxtructosaurus " + X + ".5 " + (Y + 1) + " " + Z + ".5");
            return true;
        });
        AutoShot.waitScene("lux_wake");
        AutoShot.wait(60);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "gamemode survival");
            AutoShot.cmd(p, "attribute @s minecraft:generic.max_health base set 4000");
            AutoShot.cmd(p, "effect give @s minecraft:instant_health 1 10 true");
            AutoShot.cmd(p, "tp @s " + X + ".5 " + (Y + 1) + " " + (Z + 9) + ".5 180 10");
            return true;
        });
        for (int i = 0; i < 16; i++) {
            final String name = "luxreact_" + String.format("%02d", i);
            AutoShot.wait(12);
            AutoShot.step((mc, p) -> {
                AutoShot.grab(mc, name);
                return true;
            });
        }
        GroidCinematics.LOG.info("[autoshot] lux react filmed");
    }
}
