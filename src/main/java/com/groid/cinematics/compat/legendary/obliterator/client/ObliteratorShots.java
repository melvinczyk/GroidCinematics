package com.groid.cinematics.compat.legendary.obliterator.client;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.cinema.dev.AutoShot;
import com.groid.cinematics.compat.legendary.obliterator.ObliteratorBeats;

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
            AutoShot.cmd(p, "groid boss obliterator clear");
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

    /** Dev: the End far out, the real Space Station placed, and a look at its roof and machine from several sides. */
    private static void stationLook() {
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "gamerule doMobSpawning false");
            AutoShot.cmd(p, "gamemode spectator");
            AutoShot.cmd(p, "effect give @s minecraft:night_vision 100000 0 true");
            AutoShot.cmd(p, "execute in minecraft:the_end run tp @s 3000 100 3000");
            return true;
        });
        AutoShot.wait(120);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "forceload add 2850 2850 3150 3150");
            return true;
        });
        AutoShot.wait(200);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "groid boss obliterator station");
            return true;
        });
        AutoShot.wait(400);
        int[][] at = {{0, 6, 14}, {14, 4, 0}, {0, 30, 40}, {-12, 3, -12}, {0, 70, 1}, {0, -14, 12}};
        for (int i = 0; i < at.length; i++) {
            final int[] a = at[i];
            final int n = i;
            AutoShot.step((mc, p) -> {
                AutoShot.cmd(p, "groid boss obliterator look " + a[0] + " " + a[1] + " " + a[2]);
                return true;
            });
            AutoShot.wait(50);
            AutoShot.step((mc, p) -> {
                AutoShot.grab(mc, "cine_station_" + n + ".png");
                return true;
            });
            AutoShot.wait(10);
        }
    }

    /** The End far out, the real Space Station placed (the structure's own mobs killed), the player in its hall facing the real machine. */
    private static void stationBuild() {
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "gamerule doMobSpawning false");
            AutoShot.cmd(p, "gamemode spectator");
            AutoShot.cmd(p, "effect give @s minecraft:night_vision 100000 0 true");
            AutoShot.cmd(p, "execute in minecraft:the_end run tp @s 3000 100 3000");
            return true;
        });
        AutoShot.wait(120);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "forceload add 2850 2850 3150 3150");
            return true;
        });
        AutoShot.wait(200);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "groid boss obliterator station");
            return true;
        });
        AutoShot.wait(300);
        AutoShot.step((mc, p) -> {
            // every other mob and boss out of the way before anything is filmed (the station's own guards, drifters, pursuers, eyes)
            AutoShot.cmd(p, "groid boss obliterator clear");
            AutoShot.cmd(p, "kill @e[type=!minecraft:player]");
            AutoShot.cmd(p, "gamemode creative");
            AutoShot.cmd(p, "groid boss obliterator look 0 0 8");
            return true;
        });
        AutoShot.wait(60);
    }

    /** Dev: the Door through the real path (the crystal used on the real machine), filmed. */
    private static void stationDoor() {
        stationBuild();
        ObliteratorBeats.Wake w = new ObliteratorBeats.Wake(true);
        int[] at = {4, w.beam + 10, w.eye + 50, w.hounds + 30, w.door + 10, w.spawn + 20, w.build + 20, w.stand - 12, w.stand + 14, w.stand + 24, w.stand + 38, w.stand + 50, w.stand + 70,
                w.ignis + 12, w.ignis + 50, w.ignis + 90, w.ignis + 130, w.ignis + 170, w.roar + 10, w.roar + 50, w.name + 40, w.doom - 4, w.doom + 12, w.doom + 40, w.title + 10, w.end - 6};
        int n = at.length;
        AutoShot.shots(ObliteratorBeats.WAKE, java.util.Arrays.copyOf(at, n));
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "groid boss obliterator crystal");
            return true;
        });
        AutoShot.waitScene(ObliteratorBeats.WAKE);
        AutoShot.wait(60);
    }

    /** Dev: the real End, its real Dragon killed (as a player kills it), then a second Dragon put there and killed: the scene must play both times. */
    private static void freed() {
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "gamerule doMobSpawning false");
            AutoShot.cmd(p, "gamemode creative");
            mc.options.hideGui = true;
            AutoShot.cmd(p, "execute in minecraft:the_end run tp @s 0 70 30 180 0");
            return true;
        });
        AutoShot.wait(500);
        AutoShot.step((mc, p) -> {
            GroidCinematics.LOG.info("[autoshot] the End is ready; the Dragon is {}", p.serverLevel().getEntities(net.minecraft.world.entity.EntityType.ENDER_DRAGON, e -> true).size());
            return true;
        });
        ObliteratorBeats.Freed f = new ObliteratorBeats.Freed();
        AutoShot.shots(ObliteratorBeats.FREED, 4, 40, f.climb - 10, f.climb + 50, f.voidAt + 8, f.seal + 26, f.dead + 40, f.crack + 20, f.open + 30, f.thanks + 40, f.shatter + 6, f.shatter + 24,
                f.rule + 10, f.rule + 70, f.rule + 140, f.scout + 6, f.scout + 30, f.scout + 56, f.arrive + 6, f.arrive + 30, f.stare + 20, f.see + 8, f.skyLook + 20, f.skyLook + 56, f.pov + 8, f.pov + 34, f.weak + 30, f.lock + 8, f.mark + 24, f.hound + 12, f.hound + 36, f.face + 16, f.face + 36,
                f.ignite + 3, f.ignite + 20, f.wake + 20, f.wake + 38, f.quarry + 12, f.quarry + 44, f.order - 22, f.order + 24, f.hunt + 10, f.hunt + 34, f.hunt + 50, f.hunt + 64, f.hunt + 74, f.hunt + 84, f.home + 20, f.release + 6, f.end - 6);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "data merge entity @e[type=minecraft:ender_dragon,limit=1,sort=nearest] {Health:0f}");
            return true;
        });
        AutoShot.waitScene(ObliteratorBeats.FREED);
        AutoShot.wait(300);
        // a second Dragon, summoned: a new fight, a new jailer
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "summon minecraft:ender_dragon 0 90 0");
            return true;
        });
        AutoShot.wait(80);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "data merge entity @e[type=minecraft:ender_dragon,limit=1,sort=nearest] {Health:0f}");
            return true;
        });
        AutoShot.waitScene(ObliteratorBeats.FREED);
        AutoShot.wait(120);
        GroidCinematics.LOG.info("[autoshot] obliterator freed filmed twice");
    }

    public static void plan() {
        if (AutoShot.mode().equals("obliteratorfreed")) {
            freed();
            return;
        }
        if (AutoShot.mode().equals("obliteratorstationlook")) {
            stationLook();
            return;
        }
        if (AutoShot.mode().equals("obliteratorstationdoor")) {
            stationDoor();
            return;
        }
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
                    AutoShot.cmd(p, "groid boss obliterator state " + s);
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
                    AutoShot.cmd(p, "groid boss obliterator state 0");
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
                AutoShot.cmd(p, "groid boss obliterator death");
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
            AutoShot.cmd(p, "groid boss obliterator wake");
            return true;
        });
        AutoShot.waitScene(ObliteratorBeats.WAKE);
        AutoShot.wait(60);
        ObliteratorBeats.Phase2 p2 = new ObliteratorBeats.Phase2();
        AutoShot.shots(ObliteratorBeats.PHASE2, 4, 4, p2.portals + 14, p2.hounds + 8, 44, p2.title + 6, p2.end - 6);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "groid boss obliterator p2");
            return true;
        });
        AutoShot.waitScene(ObliteratorBeats.PHASE2);
        AutoShot.wait(60);
        ObliteratorBeats.Phase3 p3 = new ObliteratorBeats.Phase3();
        AutoShot.shots(ObliteratorBeats.PHASE3, 4, 4, p3.dark + 24, 52, p3.title - 6, p3.ring + 8, p3.ring + 24, p3.end - 6);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "groid boss obliterator p3");
            return true;
        });
        AutoShot.waitScene(ObliteratorBeats.PHASE3);
        AutoShot.wait(60);
        ObliteratorBeats.Death de = new ObliteratorBeats.Death();
        AutoShot.shots(ObliteratorBeats.DEATH, 4, 10, 44, de.eye + 6, de.eye + 40, de.drain + 10, de.close + 8, de.black - 4, de.title + 6, de.title + 40, de.end - 6);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "groid boss obliterator death");
            return true;
        });
        AutoShot.waitScene(ObliteratorBeats.DEATH);
        AutoShot.wait(60);
        GroidCinematics.LOG.info("[autoshot] obliterator filmed");
    }
}
