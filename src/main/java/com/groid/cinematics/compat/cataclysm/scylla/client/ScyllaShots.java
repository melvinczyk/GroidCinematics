package com.groid.cinematics.compat.cataclysm.scylla.client;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.cinema.dev.AutoShot;

/** Dev: AutoShot's {@code scylla*} modes, in her own structure (the Acropolis, placed whole in a fresh superflat world at 2000 62 2000). */
public final class ScyllaShots {
    private static final int X = 2000, Y = 62, Z = 2000;

    private ScyllaShots() {}

    public static void plan() {
        if (AutoShot.mode().equals("scyllareal")) {
            // her structure as the world generates it (a normal world, not the flat one): where it is, and what is round it
            AutoShot.step((mc, p) -> {
                AutoShot.cmd(p, "gamerule doMobSpawning false");
                AutoShot.cmd(p, "gamemode spectator");
                AutoShot.cmd(p, "time set midnight");
                AutoShot.cmd(p, "groid boss scylla find");
                return true;
            });
            // the search blocks the server a good while: wait for the teleport it ends with
            AutoShot.step((mc, p) -> p.getY() > 100);
            AutoShot.wait(400);
            AutoShot.step((mc, p) -> {
                AutoShot.cmd(p, "groid boss scylla seek");
                return true;
            });
            AutoShot.wait(80);
            AutoShot.step((mc, p) -> {
                AutoShot.cmd(p, "groid boss scylla seek");
                return true;
            });
            AutoShot.wait(60);
            AutoShot.step((mc, p) -> {
                AutoShot.grab(mc, "scylla_real_0.png");
                return true;
            });
            AutoShot.wait(10);
            return;
        }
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
            AutoShot.cmd(p, "forceload add " + (X - 128) + " " + (Z - 128) + " " + (X + 128) + " " + (Z + 128));
            return true;
        });
        AutoShot.wait(200);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "kill @e[type=!minecraft:player]");
            AutoShot.cmd(p, "groid boss scylla acropolis" + (AutoShot.mode().endsWith("wet") ? " wet" : ""));
            return true;
        });
        AutoShot.wait(80);
        if (AutoShot.mode().startsWith("scyllalab")) {
            // the pose lab: she stands held in her hall, and the game idles until run/lab/quit appears (see ScyllaLabScript)
            AutoShot.step((mc, p) -> {
                AutoShot.cmd(p, "effect give @s minecraft:night_vision 100000 0 true");
                AutoShot.cmd(p, "tp @s " + X + " " + (Y + 183) + " " + (Z + 56));
                AutoShot.cmd(p, "groid boss scylla lab");
                return true;
            });
            AutoShot.step((mc, p) -> java.nio.file.Files.exists(java.nio.file.Path.of("lab", "quit")));
            return;
        }
        if (AutoShot.mode().equals("scyllascout")) {
            int[][] spots = {{0, 4, 14}, {14, 4, 0}, {0, 4, -14}, {-14, 4, 0}, {0, 22, 1}, {0, 12, 30}, {30, 12, 0}, {-30, 12, 0}};
            for (int i = 0; i < spots.length; i++) {
                final int k = i;
                AutoShot.step((mc, p) -> {
                    String at = "@e[type=cataclysm:scylla,limit=1]";
                    AutoShot.cmd(p, "gamemode spectator");
                    AutoShot.cmd(p, "execute at " + at + " run tp @s ~" + spots[k][0] + " ~" + spots[k][1] + " ~" + spots[k][2] + " facing entity " + at + " feet");
                    return true;
                });
                AutoShot.wait(30);
                AutoShot.step((mc, p) -> {
                    AutoShot.grab(mc, "scylla_scout_" + k);
                    return true;
                });
                AutoShot.wait(6);
            }
            return;
        }
        GroidCinematics.LOG.info("[autoshot] scylla filmed");
    }
}
