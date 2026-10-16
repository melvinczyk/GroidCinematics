package com.groid.cinematics.compat.eeeab.immortal.client;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.cinema.dev.AutoShot;
import com.groid.cinematics.compat.eeeab.immortal.ImmortalBeats;

/** Dev: AutoShot's {@code immortal} mode. A stone-brick floor at 2000 100 2000, one Immortal on it, woken, the Ward Wakes filmed; then stage two and death. */
public final class ImmortalShots {
    private static final int X = 2000, Y = 100, Z = 2000;

    private ImmortalShots() {}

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
            AutoShot.cmd(p, "fill " + (X - 20) + " " + Y + " " + (Z - 20) + " " + (X + 20) + " " + Y + " " + (Z + 20) + " minecraft:stone_bricks");
            AutoShot.cmd(p, "fill " + (X - 20) + " " + (Y + 1) + " " + (Z - 20) + " " + (X + 20) + " " + (Y + 12) + " " + (Z + 20) + " minecraft:air");
            return true;
        });
        AutoShot.wait(30);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "summon eeeabsmobs:immortal " + X + ".5 " + (Y + 1) + " " + Z + ".5");
            AutoShot.cmd(p, "tp @s " + X + ".5 " + (Y + 1) + " " + (Z + 18) + ".5 180 5");
            AutoShot.cmd(p, "gamemode survival");
            AutoShot.cmd(p, "effect give @s minecraft:resistance 100000 4 true");
            return true;
        });
        AutoShot.wait(40);
        ImmortalBeats.Wake b = new ImmortalBeats.Wake();
        AutoShot.shots("immortal_wake", 4, b.circle + 30, b.veins + 20, b.ranks + 6, b.ranks + 34, b.script + 30, b.core + 20, b.core + 40, b.release - 4,
                b.release + 12, b.release + 50, b.release + 80, b.strike1 - 8, b.strike1 + 2, b.strike1 + 10, b.g2 + 6, b.strike2 + 2, b.strike2 + 12,
                b.g3 + 10, b.burst - 6, b.burst + 3, b.burst + 14, b.title + 10, b.end - 6);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "groid boss immortal wake");
            return true;
        });
        AutoShot.waitScene("immortal_wake");
        AutoShot.wait(60);
        ImmortalBeats.Stage st = new ImmortalBeats.Stage();
        AutoShot.shots("immortal_stage", 4, st.ranks + 8, st.release - 4, st.release + 8, st.release + 30);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "groid boss immortal stage");
            return true;
        });
        AutoShot.waitScene("immortal_stage");
        AutoShot.wait(40);
        ImmortalBeats.Death dt = new ImmortalBeats.Death();
        AutoShot.shots("immortal_death", 4, dt.ranks + 10, dt.circle + 10, dt.script + 24, dt.end - 6);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "groid boss immortal death");
            return true;
        });
        AutoShot.waitScene("immortal_death");
        AutoShot.wait(40);
        GroidCinematics.LOG.info("[autoshot] immortal filmed");
    }
}
