package com.groid.cinematics.compat.alexscaves.tremorzilla.client;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.compat.alexscaves.tremorzilla.TremorBeats;
import com.groid.cinematics.cinema.dev.AutoShot;

/**
 * Dev: AutoShot's Tremorzilla modes. {@code tremor}: the whole fight, on the ground. It is summoned on a stone floor at
 * 2000 -61 2000 and rises (filmed as a viewer), then the camera goes spectator and every move is played straight off
 * {@code /groid tremor move} at a stand-in (an iron golem it cannot hurt), framed from a spot that follows it; the turn to
 * ash, the Ultra scene (a viewer again), the Ultra moves, and the death and its blast from far out.
 */
public final class TremorShots {
    private static final int X = 2000, Y = 3, Z = 2000;
    /** The flat world's floor (1.20 superflat stands at -60). */
    private static final int G = -61;
    private static final String TZ = "@e[type=alexscaves:tremorzilla,limit=1]";

    private TremorShots() {}

    public static void plan() {
        setup();
        AutoShot.wait(30);
        TremorBeats.Wake w = new TremorBeats.Wake();
        AutoShot.shots("tremor_wake", 20, w.fissure + 30, w.breach + 10, w.breach + 34, w.breach + 60, w.risen - 6, w.risen + 4, w.roar + 16,
                w.roar + 46, w.charge + 16, w.beam + 10, w.blast + 4, w.blast + 30, w.beamEnd + 10, w.end - 10);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "summon alexscaves:tremorzilla " + X + ".5 " + (G + 1) + " " + Z + ".5");
            return true;
        });
        AutoShot.waitScene("tremor_wake");
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "gamemode spectator");
            AutoShot.cmd(p, "summon minecraft:iron_golem " + X + ".5 " + (G + 1) + " " + (Z + 30) + ".5 {NoAI:1b,Invulnerable:1b,PersistenceRequired:1b}");
            return true;
        });
        AutoShot.wait(20);
        int[] n = {0};
        // phase one: side-on and wide, then front three-quarter for the breath
        move(n, "tail", "~52 ~20 ~18", 6, 7);
        move(n, "stomp", "~-49 ~15 ~24", 6, 7);
        move(n, "roar", "~14 ~30 ~63", 6, 11);
        move(n, "rush", "~66 ~25 ~0", 6, 10);
        move(n, "beam", "~-63 ~35 ~42", 10, 18);
        // the turn to ash, in the world
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "groid tremor hp 60");
            return true;
        });
        film(n, "~45 ~25 ~50", 6, 18);
        AutoShot.wait(40);
        move(n, "grab", "~38 ~30 ~31", 6, 12);
        move(n, "beam", "~63 ~30 ~-28", 10, 18);
        // Ultra: a viewer for the scene
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "gamemode survival");
            AutoShot.cmd(p, "execute at " + TZ + " run tp @s ~ ~ ~50 180 5");
            return true;
        });
        AutoShot.wait(10);
        TremorBeats.Ultra u = new TremorBeats.Ultra();
        AutoShot.shots("tremor_ultra", 20, u.veins + 8, u.veins + 26, u.veins + 44, u.core + 20, u.pulse - 6, u.pulse + 4, u.pulse + 14,
                u.pulse + 26, u.roar + 12, u.beam - 10, u.beam + 10, u.beam + 40, u.end - 10);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "groid tremor hp 30");
            return true;
        });
        AutoShot.waitScene("tremor_ultra");
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "gamemode spectator");
            return true;
        });
        AutoShot.wait(30);
        move(n, "rush", "~-66 ~25 ~7", 6, 10);
        move(n, "roar", "~7 ~25 ~59", 6, 11);
        move(n, "grab", "~-38 ~30 ~31", 6, 12);
        move(n, "stomp", "~49 ~12 ~-21", 6, 7);
        // death: from far out, for the blast
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "execute at " + TZ + " run tp @s ~80 ~35 ~80 facing ~ ~25 ~");
            AutoShot.cmd(p, "groid tremor death");
            return true;
        });
        for (int i = 0; i < 34; i++) grabAfter(n, 8);
        GroidCinematics.LOG.info("[autoshot] tremor filmed");
    }

    /** The stone floor at 2000 -61 2000, noon, and the player in survival 50 blocks south of its middle. */
    private static void setup() {
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "gamerule doMobSpawning false");
            AutoShot.cmd(p, "gamemode creative");
            AutoShot.cmd(p, "time set noon");
            AutoShot.cmd(p, "gamerule doDaylightCycle false");
            AutoShot.cmd(p, "gamerule mobGriefing false");
            AutoShot.cmd(p, "gamerule sendCommandFeedback false");
            AutoShot.cmd(p, "execute in minecraft:overworld run tp @s " + X + " " + (G + 1) + " " + Z);
            return true;
        });
        AutoShot.wait(260);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "kill @e[type=!minecraft:player]");
            AutoShot.cmd(p, "fill " + (X - 48) + " " + G + " " + (Z - 48) + " " + (X + 48) + " " + G + " " + (Z + 48) + " minecraft:stone");
            AutoShot.cmd(p, "fill " + (X - 48) + " " + (G + 1) + " " + (Z - 48) + " " + (X + 48) + " " + (G + 40) + " " + (Z + 48) + " minecraft:air");
            AutoShot.cmd(p, "tp @s " + X + ".5 " + (G + 1) + " " + (Z + 50) + ".5 180 5");
            AutoShot.cmd(p, "gamemode survival");
            AutoShot.cmd(p, "effect give @s minecraft:resistance 100000 4 true");
            AutoShot.cmd(p, "effect give @s minecraft:regeneration 100000 4 true");
            return true;
        });
        AutoShot.wait(30);
    }

    /** Dev: AutoShot's {@code tremorawaken} mode: it is made to fall at once and the Drowned Father's scene is filmed. */
    public static void awakenPlan() {
        setup();
        TremorBeats.Awaken a = new TremorBeats.Awaken();
        AutoShot.shots("tremor_awaken", 2, 30, a.lit + 10, a.eye1 + 6, a.eye1 + 20, a.eye2 + 8, a.eye2 + 24, a.stare, a.title + 20, a.end - 40, a.end - 6);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "summon alexscaves:tremorzilla " + X + ".5 " + (G + 1) + " " + Z + ".5");
            return true;
        });
        AutoShot.waitScene("tremor_wake");
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "groid tremor death");
            return true;
        });
        AutoShot.wait(150);
        AutoShot.waitScene("tremor_awaken");
        GroidCinematics.LOG.info("[autoshot] tremor awaken filmed");
    }

    /** Dev: AutoShot's {@code dagon} mode: Dagonzilla (Ben's Titans) summoned on the floor and filmed from four sides, as a spectator. */
    public static void dagonPlan() {
        setup();
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "summon benstitans:dagonzilla " + X + ".5 " + (G + 1) + " " + Z + ".5");
            AutoShot.cmd(p, "gamemode spectator");
            return true;
        });
        AutoShot.wait(60);
        int[] n = {0};
        String dz = "@e[type=benstitans:dagonzilla,limit=1]";
        String[] at = {"~0 ~30 ~140", "~140 ~40 ~0", "~-100 ~20 ~-100", "~0 ~120 ~10", "~0 ~12 ~60"};
        for (String where : at) {
            AutoShot.step((mc, p) -> {
                AutoShot.cmd(p, "execute at " + dz + " run tp @s " + where + " facing ~ ~30 ~");
                return true;
            });
            AutoShot.wait(30);
            final String name = "dagon_" + String.format("%02d", n[0]++) + ".png";
            AutoShot.step((mc, p) -> {
                AutoShot.grab(mc, name);
                return true;
            });
        }
        GroidCinematics.LOG.info("[autoshot] dagon filmed");
    }

    /** One move, played now, framed from {@code at} (relative to it, aimed at its middle), a frame every {@code gap} ticks. */
    private static void move(int[] n, String move, String at, int gap, int count) {
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "groid tremor move " + move);
            return true;
        });
        film(n, at, gap, count);
        AutoShot.wait(40);
    }

    private static void film(int[] n, String at, int gap, int count) {
        for (int i = 0; i < count; i++) {
            AutoShot.step((mc, p) -> {
                AutoShot.cmd(p, "execute at " + TZ + " run tp @s " + at + " facing ~ ~22 ~");
                return true;
            });
            grabAfter(n, gap);
        }
    }

    private static void grabAfter(int[] n, int gap) {
        final String name = "tremor_" + String.format("%03d", n[0]++) + ".png";
        AutoShot.wait(gap);
        AutoShot.step((mc, p) -> {
            AutoShot.grab(mc, name);
            return true;
        });
    }

    /** Dev: AutoShot's {@code tremorwalk} mode: it walks at a player standing 60 blocks off, a frame every 10 ticks, for its steps. */
    public static void walkPlan() {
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
            AutoShot.cmd(p, "fill " + (X - 48) + " " + Y + " " + (Z - 48) + " " + (X + 48) + " " + Y + " " + (Z + 48) + " minecraft:stone");
            AutoShot.cmd(p, "tp @s " + X + ".5 " + (Y + 1) + " " + (Z + 40) + ".5 180 -5");
            AutoShot.cmd(p, "gamemode survival");
            AutoShot.cmd(p, "effect give @s minecraft:resistance 100000 4 true");
            AutoShot.cmd(p, "effect give @s minecraft:regeneration 100000 4 true");
            return true;
        });
        AutoShot.wait(30);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "summon alexscaves:tremorzilla " + X + ".5 " + (Y + 1) + " " + (Z - 30) + ".5");
            return true;
        });
        AutoShot.waitScene("tremor_wake");
        for (int i = 0; i < 30; i++) {
            final String name = "tremorwalk_" + String.format("%02d", i);
            AutoShot.wait(8);
            AutoShot.step((mc, p) -> {
                AutoShot.grab(mc, name);
                return true;
            });
        }
        GroidCinematics.LOG.info("[autoshot] tremor walk filmed");
    }

    /** Dev: AutoShot's {@code tremorside} mode: it walks past a creative player at its feet, seen from the side, with stands in its path. */
    public static void sidePlan() {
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
            AutoShot.cmd(p, "fill " + (X - 48) + " " + Y + " " + (Z - 48) + " " + (X + 48) + " " + Y + " " + (Z + 48) + " minecraft:stone");
            AutoShot.cmd(p, "tp @s " + (X + 46) + ".5 " + (Y + 1) + " " + (Z + 5) + ".5 90 -2");
            for (int dx = -9; dx <= 9; dx += 3) AutoShot.cmd(p, "summon minecraft:armor_stand " + (X + dx) + ".5 " + (Y + 1) + " " + (Z + 12) + ".5");
            AutoShot.cmd(p, "summon alexscaves:tremorzilla " + X + ".5 " + (Y + 1) + " " + (Z - 40) + ".5");
            return true;
        });
        AutoShot.waitScene("tremor_wake");
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "groid tremor walkto " + X + " " + (Z + 40));
            return true;
        });
        for (int i = 0; i < 70; i++) {
            final String name = "tremorside_" + String.format("%02d", i);
            AutoShot.wait(4);
            AutoShot.step((mc, p) -> {
                AutoShot.grab(mc, name);
                return true;
            });
        }
        GroidCinematics.LOG.info("[autoshot] tremor side filmed");
    }

}
