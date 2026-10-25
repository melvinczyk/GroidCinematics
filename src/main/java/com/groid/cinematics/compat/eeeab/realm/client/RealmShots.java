package com.groid.cinematics.compat.eeeab.realm.client;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.cinema.dev.AutoShot;
import com.groid.cinematics.compat.eeeab.realm.RealmBeats;

/**
 * Dev: AutoShot's {@code realm} mode. A deepslate floor at 0 -61 0 in its own superflat world, one dormant Realm Warden on it (its ruin's kind), woken by
 * command, the Warden Wakes filmed; then each of our moves once (frames of the telegraphs and hits).
 */
public final class RealmShots {
    private static final int X = 0, Y = -61, Z = 0;

    private RealmShots() {}

    public static void plan() {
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
            AutoShot.cmd(p, "kill @e[type=!minecraft:player]");
            AutoShot.cmd(p, "fill " + (X - 24) + " " + Y + " " + (Z - 24) + " " + (X + 24) + " " + Y + " " + (Z + 24) + " minecraft:polished_deepslate");
            AutoShot.cmd(p, "fill " + (X - 24) + " " + (Y + 1) + " " + (Z - 24) + " " + (X + 24) + " " + (Y + 14) + " " + (Z + 24) + " minecraft:air");
            return true;
        });
        AutoShot.wait(30);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "summon eeeabsmobs:realm_warden " + X + ".5 " + (Y + 1) + " " + Z + ".5 {isAlwaysActive:0b,isActive:0b}");
            AutoShot.cmd(p, "tp @s " + X + ".5 " + (Y + 1) + " " + (Z + 18) + ".5 180 5");
            AutoShot.cmd(p, "gamemode survival");
            AutoShot.cmd(p, "effect give @s minecraft:resistance 100000 4 true");
            AutoShot.cmd(p, "effect give @s minecraft:regeneration 100000 4 true");
            return true;
        });
        AutoShot.wait(40);
        RealmBeats.Wake b = new RealmBeats.Wake();
        AutoShot.shots("realm_wake", 4, 10, b.spark + 2, b.spark + 24, b.lines + 20, b.arcs - 6, b.arcs + 14, b.booster - 4, b.booster + 9, b.booster + 24,
                b.booster + 40, b.eyes + 4, b.eyes + 24, b.release + 4, b.release + 30, b.fistL + 1, b.fistR + 2, b.fists + 2, b.fists + 12, b.title + 20, b.end - 6);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "groid realm wake");
            return true;
        });
        AutoShot.waitScene("realm_wake");
        AutoShot.wait(60);
        // each move once: it put back in the middle, the player 14 blocks off watching, frames at that move's beats
        String[] moves = {"lance", "overcharge", "mark", "rush", "rain"};
        int[][] at = {{10, 22, 30}, {20, 45, 52}, {20, 60, 72}, {14, 32, 44}, {12, 30, 48}};
        for (int i = 0; i < moves.length; i++) {
            String mv = moves[i];
            AutoShot.step((mc, p) -> {
                AutoShot.cmd(p, "tp @e[type=eeeabsmobs:realm_warden] " + X + ".5 " + (Y + 1) + " " + Z + ".5 0 0");
                AutoShot.cmd(p, "tp @s " + X + ".5 " + (Y + 1) + " " + (Z + 14) + ".5 180 20");
                return true;
            });
            AutoShot.wait(2);
            AutoShot.step((mc, p) -> {
                AutoShot.cmd(p, "groid realm move " + mv);
                return true;
            });
            int last = 0;
            for (int k = 0; k < 3; k++) {
                AutoShot.wait(at[i][k] - last);
                last = at[i][k];
                String name = "realm_move_" + (i + 1) + mv + "_" + (char) ('a' + k) + ".png";
                AutoShot.step((mc, p) -> {
                    AutoShot.grab(mc, name);
                    return true;
                });
            }
            AutoShot.wait(70);
        }
        GroidCinematics.LOG.info("[autoshot] realm filmed");
    }
}
