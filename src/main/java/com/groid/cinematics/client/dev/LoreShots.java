package com.groid.cinematics.client.dev;

import com.groid.cinematics.GroidCinematics;

/** Autoshot {@code lore}: Helvar's banner-bearer, his face, the ledger and a rogue soul rising, filmed in a flat world (run/screenshots/lore_*.png). */
final class LoreShots {
    private LoreShots() {}

    static void plan() {
        AutoShot.wait(100);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "gamerule doMobSpawning false");
            AutoShot.cmd(p, "gamerule doDaylightCycle false");
            AutoShot.cmd(p, "time set midnight");
            AutoShot.cmd(p, "gamemode survival");
            AutoShot.cmd(p, "effect give @s minecraft:resistance 100000 4 true");
            AutoShot.cmd(p, "tp @s 0.5 -60 0.5 0 5");
            return true;
        });
        AutoShot.wait(40);
        shot("lore_face0.png", "groidlore face", 0);
        shot("lore_face1.png", null, 12);
        AutoShot.wait(60);
        shot("lore_ledger0.png", "groidlore ledger", 50);
        shot("lore_ledger1.png", null, 80);
        AutoShot.wait(60);
        shot("lore_banner0.png", "groidlore banner", 50);
        shot("lore_banner1.png", null, 200);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "kill @e[type=!minecraft:player,type=!minecraft:item,distance=..40]");
            AutoShot.cmd(p, "tp @s 0.5 -60 0.5 0 5");
            return true;
        });
        AutoShot.wait(30);
        shot("lore_rogue0.png", "groidlore rogue", 40);
        shot("lore_rogue1.png", null, 40);
        shot("lore_rogue2.png", null, 50);
        shot("lore_rogue3.png", null, 80);
    }

    /** Runs the command (if any), waits, and takes the screenshot. */
    private static void shot(String name, String cmd, int after) {
        if (cmd != null) AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, cmd);
            return true;
        });
        AutoShot.wait(after);
        AutoShot.step((mc, p) -> {
            AutoShot.grab(mc, name);
            GroidCinematics.LOG.info("[autoshot] {}", name);
            return true;
        });
    }
}
