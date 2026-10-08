package com.groid.cinematics.legendary.obliterator.client;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.client.dev.AutoShot;

/** Dev: AutoShot's {@code obliterator*} modes. A black floor at 2000 100 2000 in a flat world. */
public final class ObliteratorShots {
    public static final int X = 2000, Y = 100, Z = 2000;

    private ObliteratorShots() {}

    private static void build() {
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "gamerule doMobSpawning false");
            AutoShot.cmd(p, "gamemode creative");
            AutoShot.cmd(p, "effect give @s minecraft:night_vision 100000 0 true");
            mc.options.hideGui = true;
            AutoShot.cmd(p, "time set midnight");
            AutoShot.cmd(p, "gamerule doDaylightCycle false");
            AutoShot.cmd(p, "execute in minecraft:overworld run tp @s " + X + " " + (Y + 3) + " " + Z);
            return true;
        });
        AutoShot.wait(100);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "forceload add " + (X - 60) + " " + (Z - 60) + " " + (X + 60) + " " + (Z + 60));
            return true;
        });
        AutoShot.wait(160);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "groidcine obliterator clear");
            AutoShot.cmd(p, "kill @e[type=!minecraft:player]");
            for (int x = X - 40; x <= X + 40; x += 8) {
                AutoShot.cmd(p, "fill " + x + " " + Y + " " + (Z - 40) + " " + Math.min(x + 7, X + 40) + " " + Y + " " + (Z + 40) + " minecraft:gray_concrete");
            }
            return true;
        });
        AutoShot.wait(60);
    }

    public static void plan() {
        build();
        if (AutoShot.mode().equals("obliteratorlook")) {
            AutoShot.step((mc, p) -> {
                AutoShot.cmd(p, "summon legendary_monsters:the_obliterator " + X + ".5 " + (Y + 1) + " " + Z + ".5 {NoAI:1b,Invulnerable:1b,Rotation:[180f,0f]}");
                AutoShot.cmd(p, "gamemode spectator");
                return true;
            });
            AutoShot.wait(60);
            int[][] at = {{0, 3, 16}, {0, 3, 9}, {12, 4, 10}, {-10, 2, 0}, {0, 14, 12}, {0, 3, -14}};
            for (int i = 0; i < at.length; i++) {
                final int[] a = at[i];
                final int n = i;
                AutoShot.step((mc, p) -> {
                    AutoShot.cmd(p, "tp @s " + (X + a[0]) + ".5 " + (Y + a[1]) + " " + (Z + a[2]) + ".5 facing " + X + " " + (Y + 3) + " " + Z);
                    return true;
                });
                AutoShot.wait(30);
                AutoShot.step((mc, p) -> {
                    AutoShot.grab(mc, "cine_obl_look_" + n + ".png");
                    return true;
                });
                AutoShot.wait(10);
            }
            return;
        }
        if (AutoShot.mode().equals("obliteratoranims")) {
            AutoShot.step((mc, p) -> {
                AutoShot.cmd(p, "summon legendary_monsters:the_obliterator " + X + ".5 " + (Y + 1) + " " + Z + ".5 {NoAI:1b,Invulnerable:1b,Rotation:[180f,0f]}");
                AutoShot.cmd(p, "gamemode spectator");
                AutoShot.cmd(p, "tp @s " + X + ".5 " + (Y + 4) + " " + (Z + 13) + ".5 facing " + X + " " + (Y + 3) + " " + Z);
                return true;
            });
            AutoShot.wait(60);
            int[] states = {1, 2, 48, 53, 60};
            for (int s : states) {
                AutoShot.step((mc, p) -> {
                    AutoShot.cmd(p, "groidcine obliterator state " + s);
                    return true;
                });
                for (int k = 0; k < 8; k++) {
                    AutoShot.wait(k == 0 ? 4 : 12);
                    final int n = k;
                    AutoShot.step((mc, p) -> {
                        AutoShot.grab(mc, "cine_obl_s" + s + "_" + n + ".png");
                        return true;
                    });
                }
                AutoShot.wait(40);
                AutoShot.step((mc, p) -> {
                    AutoShot.cmd(p, "groidcine obliterator state 0");
                    return true;
                });
                AutoShot.wait(20);
            }
            return;
        }
    }
}
