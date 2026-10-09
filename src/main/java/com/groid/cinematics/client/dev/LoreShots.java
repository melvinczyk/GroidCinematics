package com.groid.cinematics.client.dev;

import com.groid.cinematics.GroidCinematics;

/**
 * Autoshot {@code lore}, in a flat world of its own (run/screenshots/lore_*.png): Helvar's face; a banner-bearer with its five spectral
 * summons (front, side, back) and its soul drawn into the ledger when it falls; Helvar at a Sanctum's candle (lit, held, lost); and a rogue
 * envoy rising, standing, hunting, and written into the ledger.
 */
final class LoreShots {
    private LoreShots() {}

    static void plan() {
        AutoShot.wait(100);
        cmd("gamerule doMobSpawning false", "gamerule doDaylightCycle false", "time set midnight", "gamemode survival",
                "effect give @s minecraft:resistance 100000 4 true", "effect give @s minecraft:regeneration 100000 4 true", "tp @s 0.5 -60 0.5 0 5");
        AutoShot.wait(40);
        shot("lore_face.png", "groidlore face", 9);
        AutoShot.wait(50);

        // the bearer, held still in front of us, its five raised round it
        cmd("groidlore banner");
        AutoShot.wait(8);
        cmd("data merge entity @e[type=minecraft:zombie,limit=1] {NoAI:1b}");
        AutoShot.wait(90);
        shot("lore_banner_front.png", null, 0);
        cmd("tp @s 6.5 -60 5.5 90 6");
        AutoShot.wait(15);
        shot("lore_banner_side.png", null, 0);
        cmd("tp @s 0.5 -60 11.5 180 6");
        AutoShot.wait(15);
        shot("lore_banner_back.png", null, 0);
        cmd("kill @e[type=minecraft:zombie]");           // the bearer only: its own five puff away with it
        AutoShot.wait(16);
        shot("lore_ledger_open.png", null, 0);
        AutoShot.wait(36);
        shot("lore_ledger_soul.png", null, 0);
        AutoShot.wait(24);
        shot("lore_ledger_flare.png", null, 0);
        AutoShot.wait(36);
        shot("lore_ledger_written.png", null, 0);
        AutoShot.wait(120);
        cmd("kill @e[type=!minecraft:player,type=!minecraft:item,distance=..60]", "tp @s 0.5 -60 0.5 0 5");
        AutoShot.wait(20);

        // a Sanctum's Treacherous Candle: relit, held, lost
        cmd("groidlore candle place");
        AutoShot.wait(10);
        cmd("groidlore candle lit");
        AutoShot.wait(16);
        shot("lore_candle_lit.png", null, 0);
        AutoShot.wait(100);
        cmd("groidlore candle done");
        AutoShot.wait(16);
        shot("lore_candle_won.png", null, 0);
        AutoShot.wait(160);
        cmd("groidlore candle place");
        AutoShot.wait(10);
        cmd("groidlore candle lit");
        AutoShot.wait(30);
        cmd("groidlore candle lost");
        AutoShot.wait(16);
        shot("lore_candle_lost.png", null, 0);
        AutoShot.wait(120);
        cmd("kill @e[type=!minecraft:player,type=!minecraft:item,distance=..60]", "setblock ~ ~ ~ minecraft:air", "tp @s 0.5 -60 0.5 0 5");
        AutoShot.wait(30);

        // the envoy
        cmd("groidlore rogue");
        AutoShot.wait(25);
        shot("lore_rogue_1_seal.png", null, 0);
        AutoShot.wait(24);
        shot("lore_rogue_2_quake.png", null, 0);
        AutoShot.wait(26);
        shot("lore_rogue_3_emerge.png", null, 0);
        AutoShot.wait(26);
        shot("lore_rogue_4_pillar.png", null, 0);
        AutoShot.wait(30);
        shot("lore_rogue_5_stands.png", null, 0);
        AutoShot.wait(22);
        shot("lore_rogue_6_wave.png", null, 0);
        AutoShot.wait(40);
        shot("lore_rogue_7_hunt.png", null, 0);
        cmd("kill @e[type=!minecraft:player,type=!minecraft:item,distance=..60]");
        AutoShot.wait(46);
        shot("lore_rogue_8_ledger.png", null, 0);
        AutoShot.wait(30);
        shot("lore_rogue_9_written.png", null, 0);
    }

    private static void cmd(String... cmds) {
        AutoShot.step((mc, p) -> {
            for (String c : cmds) AutoShot.cmd(p, c);
            return true;
        });
    }

    /** Runs the command (if any), waits, and takes the screenshot. */
    private static void shot(String name, String command, int after) {
        if (command != null) cmd(command);
        if (after > 0) AutoShot.wait(after);
        AutoShot.step((mc, p) -> {
            AutoShot.grab(mc, name);
            GroidCinematics.LOG.info("[autoshot] {}", name);
            return true;
        });
    }
}
