package com.groid.cinematics.compat.alexscaves.tremorzilla.client;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.compat.alexscaves.tremorzilla.TremorBeats;
import com.groid.cinematics.cinema.dev.AutoShot;

/**
 * Dev: AutoShot's Tremorzilla modes. {@code tremor}: its scenes on land, filmed as a viewer: it rises (walks in), the Ultra scene, its
 * death, the Drowned Father's eyes, then the meltdown and the blast from far out. {@code tremorsea}: the sea scene, in a basin of water
 * built on the flat world. {@code tremormoves}: every move played off {@code /groid tremor move} at a stand-in, from spots that follow it.
 */
public final class TremorShots {
    private static final int X = 2000, Y = 3, Z = 2000;
    /** The flat world's floor (1.20 superflat stands at -60). */
    private static final int G = -61;
    private static final String TZ = "@e[type=alexscaves:tremorzilla,limit=1]";

    private TremorShots() {}

    private static int[] every(int from, int to, int gap) {
        int n = Math.max(1, (to - from) / gap + 1);
        int[] a = new int[n];
        for (int i = 0; i < n; i++) a[i] = from + i * gap;
        return a;
    }

    /**
     * Dev: AutoShot's {@code dagonhard} mode: Dagonzilla's moves of ours. The rake in its first form, half health (it evolves where it
     * stands: the dark, the rings), then the eruption, the hunt and the Evolved rake, at an iron golem 60 blocks off.
     */
    /**
     * {@code dagonpace}: a real fight on the flat, each form in turn, the player (unhurtable, survival) standing off at 40 blocks: the
     * log says each beam of its own and each move of ours ({@code [dagon]}), so how often it breathes can be counted.
     */
    public static void dagonPacePlan() {
        setup();
        for (String id : new String[]{"benstitans:dagonzilla", "benstitans:dagonzillaevolved"}) {
            AutoShot.step((mc, p) -> {
                GroidCinematics.LOG.info("[autoshot] dagon pace {}", id);
                AutoShot.cmd(p, "kill @e[type=#groidcinematics:dagonzillas]");
                AutoShot.cmd(p, "summon " + id + " " + X + ".5 " + (G + 1) + " " + Z + ".5 {Rotation:[0f,0f]}");
                AutoShot.cmd(p, "gamemode survival");
                AutoShot.cmd(p, "effect give @s minecraft:resistance 100000 255 true");
                AutoShot.cmd(p, "effect give @s minecraft:regeneration 100000 255 true");
                return true;
            });
            for (int i = 0; i < 15; i++) {
                AutoShot.step((mc, p) -> {
                    AutoShot.cmd(p, "tp @s " + X + ".5 " + (G + 1) + " " + (Z + 40) + ".5 180 0");
                    return true;
                });
                AutoShot.wait(100);
            }
        }
    }

    public static void dagonHardPlan() {
        setup();
        String dz = "@e[type=#groidcinematics:dagonzillas,limit=1]";
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "summon benstitans:dagonzilla " + X + ".5 " + (G + 1) + " " + Z + ".5 {Rotation:[0f,0f]}");
            AutoShot.cmd(p, "gamemode spectator");
            AutoShot.cmd(p, "summon minecraft:iron_golem " + X + ".5 " + (G + 1) + " " + (Z + 60) + ".5 {NoAI:1b,Invulnerable:1b,PersistenceRequired:1b}");
            return true;
        });
        AutoShot.wait(60);
        int[] n = {0};
        // its drawn body, then its hitboxes on it (F3+B): side on, then from behind for the tail
        dagonFilm(n, dz, "~70 ~20 ~-10", 4, 1, "~ ~20 ~-10");
        dagonFilm(n, dz, "~45 ~50 ~-80", 4, 1, "~ ~15 ~-20");
        hitboxes(true);
        dagonFilm(n, dz, "~70 ~20 ~-10", 4, 1, "~ ~20 ~-10");
        dagonFilm(n, dz, "~45 ~50 ~-80", 4, 1, "~ ~15 ~-20");
        // the beam from its jaw, side on
        dagonMove(n, dz, "rake", "~110 ~40 ~25", 6, 10, "~ ~35 ~25");
        hitboxes(false);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "groid dagon hp 49");
            return true;
        });
        dagonFilm(n, dz, "~120 ~80 ~150", 6, 12, "~ ~20 ~30");
        AutoShot.wait(60);
        hitboxes(true);
        dagonFilm(n, dz, "~100 ~30 ~0", 10, 2, "~ ~30 ~");
        dagonFilm(n, dz, "~45 ~60 ~-90", 10, 2, "~ ~20 ~-20");
        hitboxes(false);
        dagonMove(n, dz, "erupt", "~-75 ~35 ~55", 5, 20, "~ ~5 ~25");
        dagonMove(n, dz, "hunt", "~75 ~40 ~55", 6, 16, "~ ~5 ~30");
        dagonMove(n, dz, "rake", "~110 ~40 ~25", 6, 12, "~ ~35 ~25");
        GroidCinematics.LOG.info("[autoshot] dagon hard filmed");
    }

    private static void hitboxes(boolean on) {
        AutoShot.step((mc, p) -> {
            mc.getEntityRenderDispatcher().setRenderHitBoxes(on);
            mc.gui.getChat().clearMessages(false);
            return true;
        });
    }

    private static void dagonMove(int[] n, String dz, String move, String at, int gap, int count, String look) {
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "groid dagon move " + move);
            return true;
        });
        dagonFilm(n, dz, at, gap, count, look);
        AutoShot.wait(40);
    }

    /** Frames from {@code at} (relative to it), looking at {@code look} (relative to it too). */
    private static void dagonFilm(int[] n, String dz, String at, int gap, int count, String look) {
        for (int i = 0; i < count; i++) {
            AutoShot.step((mc, p) -> {
                AutoShot.cmd(p, "execute at " + dz + " run tp @s " + at + " facing " + look);
                return true;
            });
            final String name = "dagon_" + String.format("%03d", n[0]++) + ".png";
            AutoShot.wait(gap);
            AutoShot.step((mc, p) -> {
                AutoShot.grab(mc, name);
                return true;
            });
        }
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

}
