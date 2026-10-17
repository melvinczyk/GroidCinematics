package com.groid.cinematics.compat.alexscaves.tremorzilla.client;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.compat.alexscaves.tremorzilla.TremorBeats;
import com.groid.cinematics.cinema.dev.AutoShot;

/** Dev: AutoShot's {@code tremor} mode. A stone floor at 2000 3 2000, one Tremorzilla summoned on it: it rises, goes Ultra, falls. */
public final class TremorShots {
    private static final int X = 2000, Y = 3, Z = 2000;

    private TremorShots() {}

    public static void plan() {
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
            AutoShot.cmd(p, "fill " + (X - 48) + " " + (Y + 1) + " " + (Z - 48) + " " + (X + 48) + " " + (Y + 40) + " " + (Z + 48) + " minecraft:air");
            AutoShot.cmd(p, "tp @s " + X + ".5 " + (Y + 1) + " " + (Z + 45) + ".5 180 5");
            AutoShot.cmd(p, "gamemode survival");
            AutoShot.cmd(p, "effect give @s minecraft:resistance 100000 4 true");
            return true;
        });
        AutoShot.wait(30);
        TremorBeats.Wake w = new TremorBeats.Wake();
        AutoShot.shots("tremor_wake", 30, 66, w.reveal + 4, w.roar + 14, w.roar + 40, w.charge + 14, w.beam + 14, w.beam + 40, w.title + 30, w.end - 6);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "summon alexscaves:tremorzilla " + X + ".5 " + (Y + 1) + " " + Z + ".5");
            return true;
        });
        AutoShot.waitScene("tremor_wake");
        AutoShot.wait(60);
        TremorBeats.Ash a = new TremorBeats.Ash();
        AutoShot.shots("tremor_ash", 20, a.charge + 20, a.crack + 4, a.crack + 28, a.turn - 40, a.turn - 22, a.turn - 8, a.turn + 4, a.roar + 6, a.roar + 30, a.beam + 14, a.beam + 40, a.end - 6);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "execute at @e[type=alexscaves:tremorzilla,limit=1] run tp @s ~ ~ ~45 180 5");
            AutoShot.cmd(p, "groid tremor hp 60");
            return true;
        });
        AutoShot.wait(15);
        AutoShot.waitScene("tremor_ash");
        AutoShot.wait(60);
        TremorBeats.Ultra u = new TremorBeats.Ultra();
        AutoShot.shots("tremor_ultra", 40, u.flicker + 10, u.flicker + 30, u.turn - 18, u.turn - 6, u.turn + 4, u.turn + 9, u.roar + 12, u.beam + 14, u.beam + 40, u.end - 10);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "execute at @e[type=alexscaves:tremorzilla,limit=1] run tp @s ~ ~ ~45 180 5");
            AutoShot.cmd(p, "groid tremor ultra");
            return true;
        });
        AutoShot.waitScene("tremor_ultra");
        AutoShot.wait(40);
        // no death scene: it stands there going critical for 300 ticks, then the blast
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "execute at @e[type=alexscaves:tremorzilla,limit=1] run tp @s ~ ~ ~90 180 -12");
            return true;
        });
        AutoShot.wait(10);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "groid tremor death");
            return true;
        });
        int[] melt = {30, 100, 160, 230, 280, 296, 304, 316, 340, 380};
        int at = 0;
        for (int i = 0; i < melt.length; i++) {
            AutoShot.wait(melt[i] - at);
            at = melt[i];
            String name = String.format("cine_tremor_melt_%02d_t%03d.png", i, melt[i]);
            AutoShot.step((mc, p) -> {
                AutoShot.grab(mc, name);
                return true;
            });
        }
        GroidCinematics.LOG.info("[autoshot] tremor filmed");
    }

    /** Dev: AutoShot's {@code tremorfight} mode: it rises, then each phase and each move, a frame every 20 ticks. */
    public static void fightPlan() {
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
            AutoShot.cmd(p, "fill " + (X - 48) + " " + (Y + 1) + " " + (Z - 48) + " " + (X + 48) + " " + (Y + 40) + " " + (Z + 48) + " minecraft:air");
            AutoShot.cmd(p, "tp @s " + X + ".5 " + (Y + 1) + " " + (Z + 45) + ".5 180 5");
            AutoShot.cmd(p, "gamemode survival");
            AutoShot.cmd(p, "effect give @s minecraft:resistance 100000 4 true");
            AutoShot.cmd(p, "effect give @s minecraft:regeneration 100000 4 true");
            return true;
        });
        AutoShot.wait(30);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "summon alexscaves:tremorzilla " + X + ".5 " + (Y + 1) + " " + Z + ".5");
            return true;
        });
        AutoShot.waitScene("tremor_wake");
        AutoShot.wait(40);
        int[] n = {0};
        String[] phase1 = {"tail", "stomp", "rush"};
        for (String mv : phase1) frames(n, "groid tremor move " + mv, 6);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "groid tremor hp 60");
            return true;
        });
        AutoShot.wait(80);
        for (String mv : new String[]{"grab", "beam", "stomp"}) frames(n, "groid tremor move " + mv, 8);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "groid tremor hp 30");
            return true;
        });
        AutoShot.waitScene("tremor_ultra");
        AutoShot.wait(40);
        for (String mv : new String[]{"rush", "grab", "beam"}) frames(n, "groid tremor move " + mv, 8);
        GroidCinematics.LOG.info("[autoshot] tremor fight filmed");
    }


    /**
     * Dev: AutoShot's {@code tremoratomic} mode: the charge cycle. A creative player (it targets no one) hits the armor, then
     * the lit tail spines of a charge to break it, then a survival player behind a stone wall takes the blast.
     */
    public static void atomicPlan() {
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
            AutoShot.cmd(p, "fill " + (X - 60) + " " + Y + " " + (Z - 60) + " " + (X + 60) + " " + Y + " " + (Z + 60) + " minecraft:stone");
            AutoShot.cmd(p, "fill " + (X - 60) + " " + (Y + 1) + " " + (Z - 60) + " " + (X + 60) + " " + (Y + 40) + " " + (Z + 60) + " minecraft:air");
            AutoShot.cmd(p, "tp @s " + (X + 45) + ".5 " + (Y + 1) + " " + Z + ".5 90 8");
            AutoShot.cmd(p, "summon alexscaves:tremorzilla " + X + ".5 " + (Y + 1) + " " + Z + ".5");
            return true;
        });
        AutoShot.waitScene("tremor_wake");
        AutoShot.wait(40);
        int[] n = {0};
        // the armor: a hard hit anywhere
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "execute as @e[type=alexscaves:tremorzilla,limit=1] at @s run tp @p ~ ~ ~ facing entity @s eyes");
            AutoShot.cmd(p, "tp @s " + (X + 12) + ".5 " + (Y + 1) + " " + Z + ".5");
            AutoShot.cmd(p, "damage @e[type=alexscaves:tremorzilla,limit=1] 100 minecraft:player_attack by @s");
            return true;
        });
        AutoShot.wait(20);
        // a charge: frames while it lights, then hit the tail spines
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "tp @s " + (X + 45) + ".5 " + (Y + 1) + " " + Z + ".5 90 8");
            AutoShot.cmd(p, "groid tremor move atomic");
            return true;
        });
        shotRun("tremoratomic", n, 12, 5);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "execute as @e[type=alexscaves:tremorzilla,limit=1] at @s run tp @p ^ ^3 ^-10 facing entity @s eyes");
            return true;
        });
        AutoShot.wait(4);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "damage @e[type=alexscaves:tremorzilla,limit=1] 30 minecraft:player_attack by @s");
            return true;
        });
        AutoShot.wait(4);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "damage @e[type=alexscaves:tremorzilla,limit=1] 30 minecraft:player_attack by @s");
            return true;
        });
        shotRun("tremoratomic", n, 8, 6);
        AutoShot.wait(100);
        // the blast: a survival player behind a wall
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "fill " + (X + 30) + " " + (Y + 1) + " " + (Z - 6) + " " + (X + 33) + " " + (Y + 12) + " " + (Z + 6) + " minecraft:stone");
            AutoShot.cmd(p, "tp @s " + (X + 40) + ".5 " + (Y + 1) + " " + Z + ".5 90 8");
            AutoShot.cmd(p, "gamemode survival");
            AutoShot.cmd(p, "effect give @s minecraft:resistance 100000 4 true");
            AutoShot.cmd(p, "groid tremor move atomic");
            return true;
        });
        shotRun("tremoratomic", n, 14, 12);
        AutoShot.wait(60);
        GroidCinematics.LOG.info("[autoshot] tremor atomic filmed");
    }

    private static void frames(int[] n, String cmd, int count) {
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, cmd);
            return true;
        });
        for (int i = 0; i < count; i++) {
            final String name = "tremorfight_" + String.format("%02d", n[0]++);
            AutoShot.wait(20);
            AutoShot.step((mc, p) -> {
                AutoShot.grab(mc, name);
                return true;
            });
        }
        AutoShot.wait(60);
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

    /** Dev: AutoShot's {@code tremormoves} mode: a rush into a wall (the stagger), then a grab and its blast, a frame every 5 ticks. */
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
            AutoShot.cmd(p, "fill " + (X - 48) + " " + Y + " " + (Z - 48) + " " + (X + 48) + " " + Y + " " + (Z + 48) + " minecraft:stone");
            AutoShot.cmd(p, "fill " + (X - 30) + " " + (Y + 1) + " " + (Z + 14) + " " + (X + 30) + " " + (Y + 40) + " " + (Z + 16) + " minecraft:bedrock");
            AutoShot.cmd(p, "tp @s " + X + ".5 " + (Y + 41) + " " + (Z + 15) + ".5 180 12");
            AutoShot.cmd(p, "gamemode survival");
            AutoShot.cmd(p, "effect give @s minecraft:resistance 100000 4 true");
            AutoShot.cmd(p, "effect give @s minecraft:regeneration 100000 4 true");
            AutoShot.cmd(p, "summon alexscaves:tremorzilla " + X + ".5 " + (Y + 1) + " " + (Z - 30) + ".5");
            return true;
        });
        AutoShot.waitScene("tremor_wake");
        int[] n = {0};
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "groid tremor hp 60");
            AutoShot.cmd(p, "groid tremor move rush");
            return true;
        });
        shotRun("tremormoves", n, 5, 22);
        AutoShot.wait(60);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "fill " + (X - 30) + " " + (Y + 1) + " " + (Z + 14) + " " + (X + 30) + " " + (Y + 40) + " " + (Z + 16) + " minecraft:air");
            AutoShot.cmd(p, "execute at @e[type=alexscaves:tremorzilla,limit=1] run tp @s ~ ~ ~12 0 0");
            AutoShot.cmd(p, "groid tremor move grab");
            return true;
        });
        shotRun("tremormoves", n, 5, 24);
        GroidCinematics.LOG.info("[autoshot] tremor moves filmed");
    }

    private static void shotRun(String key, int[] n, int gap, int count) {
        for (int i = 0; i < count; i++) {
            final String name = key + "_" + String.format("%02d", n[0]++);
            AutoShot.wait(gap);
            AutoShot.step((mc, p) -> {
                AutoShot.grab(mc, name);
                return true;
            });
        }
    }
}
