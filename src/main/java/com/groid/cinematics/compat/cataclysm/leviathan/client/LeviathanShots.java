package com.groid.cinematics.compat.cataclysm.leviathan.client;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.compat.cataclysm.leviathan.LeviathanBeats;
import com.groid.cinematics.cinema.dev.AutoShot;

/**
 * Dev: AutoShot's {@code leviathan} mode. A drowned hall at 2000 100 2000: a cube of sea 89 wide and 44 deep in a shell of dark
 * prismarine, ringed by pillars, an Altar of Abyss on a dais at its floor. {@code leviathanlook} only summons one and looks at it
 * from a few places (its size, its model).
 */
public final class LeviathanShots {
    public static final int X = 2000, Y = 100, Z = 2000, R = 44, H = 44;

    private LeviathanShots() {}

    /** The drowned hall: a solid shell, the sea inside, pillars, the altar's dais. */
    private static void build() {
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
            AutoShot.cmd(p, "forceload add " + (X - 60) + " " + (Z - 60) + " " + (X + 60) + " " + (Z + 60));
            return true;
        });
        AutoShot.wait(160);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "groid boss leviathan clear");
            AutoShot.cmd(p, "kill @e[type=!minecraft:player,type=!cataclysm:the_leviathan]");
            // the shell, in slices (a fill is capped at 32768 blocks)
            for (int x = X - R - 2; x <= X + R + 2; x += 7) {
                AutoShot.cmd(p, "fill " + x + " " + (Y - 3) + " " + (Z - R - 2) + " " + Math.min(x + 6, X + R + 2) + " " + (Y + H + 2) + " " + (Z + R + 2) + " minecraft:dark_prismarine");
            }
            return true;
        });
        AutoShot.wait(80);
        AutoShot.step((mc, p) -> {
            // the sea
            for (int x = X - R; x <= X + R; x += 5) {
                AutoShot.cmd(p, "fill " + x + " " + (Y + 1) + " " + (Z - R) + " " + Math.min(x + 4, X + R) + " " + (Y + H) + " " + (Z + R) + " minecraft:water");
            }
            return true;
        });
        AutoShot.wait(80);
        AutoShot.step((mc, p) -> {
            // the floor, a ring of pillars crowned with sea lanterns, the dais and the altar
            AutoShot.cmd(p, "fill " + (X - R) + " " + Y + " " + (Z - R) + " " + (X + R) + " " + Y + " " + (Z + R) + " minecraft:prismarine_bricks");
            for (int i = 0; i < 12; i++) {
                int px = X + (int) Math.round(Math.cos(Math.PI * 2 * i / 12) * 28), pz = Z + (int) Math.round(Math.sin(Math.PI * 2 * i / 12) * 28);
                AutoShot.cmd(p, "fill " + px + " " + (Y + 1) + " " + pz + " " + (px + 1) + " " + (Y + 18) + " " + (pz + 1) + " minecraft:prismarine_bricks");
                AutoShot.cmd(p, "setblock " + px + " " + (Y + 19) + " " + pz + " minecraft:sea_lantern");
            }
            AutoShot.cmd(p, "fill " + (X - 5) + " " + (Y + 1) + " " + (Z - 5) + " " + (X + 5) + " " + (Y + 1) + " " + (Z + 5) + " minecraft:dark_prismarine");
            AutoShot.cmd(p, "setblock " + X + " " + (Y + 2) + " " + Z + " cataclysm:altar_of_abyss");
            return true;
        });
        AutoShot.wait(60);
    }

    public static void plan() {
        build();
        if (AutoShot.mode().equals("leviathananims")) {
            AutoShot.step((mc, p) -> {
                AutoShot.cmd(p, "summon cataclysm:the_leviathan " + X + ".5 " + (Y + 14) + " " + Z + ".5 {NoAI:1b,Invulnerable:1b,NoGravity:1b,Rotation:[180f,0f]}");
                AutoShot.cmd(p, "gamemode spectator");
                AutoShot.cmd(p, "tp @s " + (X + 24) + ".5 " + (Y + 14) + " " + Z + ".5 facing " + X + " " + (Y + 14) + " " + Z);
                return true;
            });
            AutoShot.wait(60);
            String[] names = {"stun", "phase2", "dimension", "tail", "bite", "blast", "hold", "death"};
            for (String name : names) {
                AutoShot.step((mc, p) -> {
                    AutoShot.cmd(p, "groid boss leviathan anim " + name);
                    return true;
                });
                for (int k = 0; k < 4; k++) {
                    AutoShot.wait(k == 0 ? 6 : 22);
                    final int n = k;
                    AutoShot.step((mc, p) -> {
                        AutoShot.grab(mc, "cine_anim_" + name + "_" + n + ".png");
                        return true;
                    });
                }
                AutoShot.wait(60);
            }
            return;
        }
        if (AutoShot.mode().equals("leviathanlook")) {
            AutoShot.step((mc, p) -> {
                AutoShot.cmd(p, "summon cataclysm:the_leviathan " + X + ".5 " + (Y + 12) + " " + Z + ".5 {NoAI:1b,Invulnerable:1b}");
                AutoShot.cmd(p, "tp @s " + X + ".5 " + (Y + 12) + " " + (Z + 50) + ".5 180 0");
                return true;
            });
            AutoShot.wait(60);
            int[][] at = {{0, 0, 40}, {0, 0, 24}, {30, 6, 30}, {-26, 4, 0}, {0, 20, 22}, {0, -8, 14}};
            for (int i = 0; i < at.length; i++) {
                final int[] a = at[i];
                final int n = i;
                AutoShot.step((mc, p) -> {
                    AutoShot.cmd(p, "tp @s " + (X + a[0]) + ".5 " + (Y + 12 + a[1]) + " " + (Z + a[2]) + ".5 facing " + X + " " + (Y + 12) + " " + Z);
                    return true;
                });
                AutoShot.wait(30);
                AutoShot.step((mc, p) -> {
                    AutoShot.grab(mc, "cine_leviathan_look_" + n + ".png");
                    return true;
                });
                AutoShot.wait(10);
            }
            GroidCinematics.LOG.info("[autoshot] leviathan looked at");
            return;
        }
        // stood on the dais south of the altar, looking at it; held up by the scene, unhurt
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "tp @s " + X + ".5 " + (Y + 2) + " " + (Z + 9) + ".5 180 5");
            AutoShot.cmd(p, "gamemode survival");
            AutoShot.cmd(p, "effect give @s minecraft:resistance 100000 4 true");
            AutoShot.cmd(p, "effect give @s minecraft:water_breathing 100000 0 true");
            AutoShot.cmd(p, "effect give @s minecraft:night_vision 100000 0 true");
            return true;
        });
        AutoShot.wait(40);
        LeviathanBeats.Wake w = new LeviathanBeats.Wake(true);
        AutoShot.shots(LeviathanBeats.WAKE, 4, w.seals + 30, w.clerk + 30, w.sealdie + 20, w.sealdie + 44, w.tides + 30, w.tides + 80, w.shatter + 2, w.shatter + 14,
                w.rift + 30, w.emerge - 6, w.emerge + 20, w.emerge + 50, w.sea + 20, w.sea + 60, w.arrive, w.kneel + 4, w.kneel + 24, w.kneel + 50, w.title + 10, w.end - 6);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "groid boss leviathan wake");
            return true;
        });
        AutoShot.waitScene(LeviathanBeats.WAKE);
        AutoShot.wait(80);
        LeviathanBeats.Phase ph = new LeviathanBeats.Phase();
        AutoShot.shots(LeviathanBeats.PHASE2, 4, ph.doors + 4, ph.doors + 24, ph.line + 30, ph.release + 4, ph.release + 40, ph.title + 6, ph.end - 6);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "groid boss leviathan phase2");
            return true;
        });
        AutoShot.waitScene(LeviathanBeats.PHASE2);
        AutoShot.wait(80);
        LeviathanBeats.Death de = new LeviathanBeats.Death();
        AutoShot.shots(LeviathanBeats.DEATH, 6, 40, de.line + 20, de.line + 90, de.clear + 4, de.title + 10, de.release + 20, de.end - 6);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "groid boss leviathan death");
            return true;
        });
        AutoShot.waitScene(LeviathanBeats.DEATH);
        AutoShot.wait(60);
        GroidCinematics.LOG.info("[autoshot] leviathan filmed");
    }
}
