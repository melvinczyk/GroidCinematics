package com.groid.cinematics.legendary.obliterator.client;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.client.dev.AutoShot;
import com.groid.cinematics.legendary.obliterator.ObliteratorBeats;

/** Dev: AutoShot's {@code obliterator*} modes. A black floor at 2000 100 2000 in a flat world. */
public final class ObliteratorShots {
    public static final int X = 2000, Y = 100, Z = 2000;

    private ObliteratorShots() {}

    private static void build() {
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "gamerule doMobSpawning false");
            AutoShot.cmd(p, "gamemode creative");
            mc.options.hideGui = !AutoShot.mode().equals("obliterator");
            if (!AutoShot.mode().equals("obliterator")) AutoShot.cmd(p, "effect give @s minecraft:night_vision 100000 0 true");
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
            // a station's floor: a dais and a ring of pillars, so the scenes have something to stand in
            AutoShot.cmd(p, "fill " + (X - 8) + " " + Y + " " + (Z - 8) + " " + (X + 8) + " " + Y + " " + (Z + 8) + " minecraft:purpur_block");
            for (int i = 0; i < 10; i++) {
                int px = X + (int) Math.round(Math.cos(Math.PI * 2 * i / 10) * 14), pz = Z + (int) Math.round(Math.sin(Math.PI * 2 * i / 10) * 14);
                AutoShot.cmd(p, "fill " + px + " " + (Y + 1) + " " + pz + " " + px + " " + (Y + 9) + " " + pz + " minecraft:purpur_pillar");
                AutoShot.cmd(p, "setblock " + px + " " + (Y + 10) + " " + pz + " minecraft:end_rod");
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
        if (AutoShot.mode().equals("obliteratordeath")) {
            AutoShot.step((mc, p) -> {
                AutoShot.cmd(p, "summon legendary_monsters:the_obliterator " + X + ".5 " + (Y + 1) + " " + Z + ".5 {Rotation:[0f,0f]}");
                AutoShot.cmd(p, "tp @s " + X + ".5 " + (Y + 1) + " " + (Z + 14) + ".5 180 5");
                AutoShot.cmd(p, "gamemode creative");
                return true;
            });
            AutoShot.wait(60);
            ObliteratorBeats.Death de = new ObliteratorBeats.Death();
            AutoShot.shots(ObliteratorBeats.DEATH, 4, 10, 44, de.eye + 6, de.eye + 40, de.drain + 10, de.close + 8, de.black - 4, de.title + 6, de.title + 40, de.end - 6);
            AutoShot.step((mc, p) -> {
                AutoShot.cmd(p, "groidcine obliterator death");
                return true;
            });
            AutoShot.waitScene(ObliteratorBeats.DEATH);
            AutoShot.wait(60);
            return;
        }
        // the scenes, in order: the machine and the crystal (the real summon), then its forms and its end, by command
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "tp @s " + X + ".5 " + (Y + 1) + " " + (Z + 7) + ".5 180 5");
            AutoShot.cmd(p, "gamemode creative");
            return true;
        });
        AutoShot.wait(40);
        ObliteratorBeats.Wake w = new ObliteratorBeats.Wake(true);
        AutoShot.shots(ObliteratorBeats.WAKE, 4, 6, w.eye + 30, w.eye + 70, w.hounds + 10, w.hounds + 40, w.door - 6, w.door + 12, w.spawn + 6, w.spawn + 40, w.build + 4, w.build + 24,
                w.build + 44, w.stand + 4, w.stand + 30, w.doom + 8, w.doom + 30, w.title + 10, w.end - 6);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "groidcine obliterator wake");
            return true;
        });
        AutoShot.waitScene(ObliteratorBeats.WAKE);
        AutoShot.wait(60);
        ObliteratorBeats.Phase2 p2 = new ObliteratorBeats.Phase2();
        AutoShot.shots(ObliteratorBeats.PHASE2, 4, 4, p2.portals + 14, p2.hounds + 8, 44, p2.title + 6, p2.end - 6);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "groidcine obliterator p2");
            return true;
        });
        AutoShot.waitScene(ObliteratorBeats.PHASE2);
        AutoShot.wait(60);
        ObliteratorBeats.Phase3 p3 = new ObliteratorBeats.Phase3();
        AutoShot.shots(ObliteratorBeats.PHASE3, 4, 4, p3.dark + 24, 52, p3.title - 6, p3.ring + 8, p3.ring + 24, p3.end - 6);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "groidcine obliterator p3");
            return true;
        });
        AutoShot.waitScene(ObliteratorBeats.PHASE3);
        AutoShot.wait(60);
        ObliteratorBeats.Death de = new ObliteratorBeats.Death();
        AutoShot.shots(ObliteratorBeats.DEATH, 4, 10, 44, de.eye + 6, de.eye + 40, de.drain + 10, de.close + 8, de.black - 4, de.title + 6, de.title + 40, de.end - 6);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "groidcine obliterator death");
            return true;
        });
        AutoShot.waitScene(ObliteratorBeats.DEATH);
        AutoShot.wait(60);
        GroidCinematics.LOG.info("[autoshot] obliterator filmed");
    }
}
