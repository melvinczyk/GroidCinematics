package com.groid.cinematics.cinema.dev;

import com.groid.cinematics.GroidCinematics;

/**
 * Autoshot {@code lore}, in a flat world of its own (run/screenshots/lore_*.png): Helvar's face; a banner-bearer with its five spectral
 * summons (front, side, back) and its soul drawn into the ledger when it falls; Helvar at a Sanctum's candle (lit, held, lost); and a rogue
 * envoy rising, standing, hunting, and written into the ledger.
 */
final class LoreShots {
    private LoreShots() {}

    private static void clear() {
        AutoShot.wait(10);
        cmd("kill @e[type=!minecraft:player,distance=..200]", "tp @s 0.5 -60 0.5 0 5");
        AutoShot.wait(30);
    }

    /**
     * Autoshot {@code huntlaser}: the Alpha's eye laser from three sides (it stands south-east, west and north of the player, who looks 25 degrees off it
     * each time), a fresh Alpha each, frames every few ticks through the charge and the burst: the beam must run from its eyes to the player, whichever
     * way round, and the burst must open as its shot sound does (the log has each tick's [autoshot] line). The player's life before and after, and each
     * pulse, are in the log.
     */
    static void huntLaserPlan() {
        AutoShot.wait(100);
        String alpha = "@e[type=groidcinematics:annihilation_alpha,limit=1]";
        // the Mark raises Sky Lances, Seeker Drones and Watchers too: they are cleared, so only the Alpha's laser is seen and felt
        String[] others = {"kill @e[type=groidcinematics:sky_lance]", "kill @e[type=groidcinematics:seeker_drone]", "kill @e[type=legendary_monsters:wandering_eye]"};
        cmd("gamerule sendCommandFeedback false", "gamerule doMobSpawning false", "gamerule doDaylightCycle false", "time set noon", "gamemode survival",
                "attribute @s minecraft:generic.max_health base set 1000", "effect give @s minecraft:instant_health 1 20 true", "tp @s 0.5 -60 0.5 0 0",
                "kill @e[type=!minecraft:player,type=!minecraft:item,distance=..500]", "groid hunt gate open", "wisp off");
        // where the Alpha stands, and the yaw the player looks along (a quarter turn off it, so the beam crosses the view)
        String[][] sides = {{"12.5 -60 21", "-8"}, {"-14.5 -60 0.5", "65"}, {"0.5 -60 -22", "155"}};
        for (int side = 0; side < sides.length; side++) {
            String look = "tp @s 0.5 -60 0.5 " + sides[side][1] + " 4";
            cmd("groid hunt mark 4", "effect give @s minecraft:instant_health 1 20 true", "tp @s 0.5 -60 0.5 0 0");
            AutoShot.wait(20);
            cmd("groid hunt alpha", "effect give @s minecraft:slowness 30 255 true");
            AutoShot.wait(60);                                          // awake (it comes out of its rift asleep for a moment)
            cmd(others);
            cmd("effect clear @s minecraft:darkness", "tp " + alpha + " " + sides[side][0] + " 180 0", "groid hunt laser", look,
                    "gamerule sendCommandFeedback true", "data get entity @s Health", "gamerule sendCommandFeedback false");
            for (int i = 0; i < 12; i++) {
                AutoShot.wait(4);
                cmd(others);
                shot("laser_" + side + "_" + (i < 10 ? "0" : "") + i + ".png", look, 0);
            }
            AutoShot.wait(10);
            cmd("gamerule sendCommandFeedback true", "data get entity @s Health", "gamerule sendCommandFeedback false", "groid hunt leave", "effect clear @s");
            AutoShot.wait(40);
        }
        cmd("groid hunt mark 0", "attribute @s minecraft:generic.max_health base set 20");
    }

    /**
     * Autoshot {@code huntalphahead}: the Alpha's head hardware through real attacks. A fresh Alpha 5 blocks off fights the player (a deep well of life,
     * held still) while the camera, the player's own, looks at its head from the front for 4 seconds, every 3 ticks: its slashes, stomps and grabs open
     * and swing the head, and every part of the hardware must stay on it.
     */
    static void huntAlphaHeadPlan() {
        AutoShot.wait(100);
        String alpha = "@e[type=groidcinematics:annihilation_alpha,limit=1]";
        String[] others = {"kill @e[type=groidcinematics:sky_lance]", "kill @e[type=groidcinematics:seeker_drone]", "kill @e[type=legendary_monsters:wandering_eye]"};
        cmd("gamerule sendCommandFeedback false", "gamerule doMobSpawning false", "gamerule doDaylightCycle false", "time set noon", "gamemode survival",
                "attribute @s minecraft:generic.max_health base set 1000", "effect give @s minecraft:instant_health 1 20 true", "effect give @s minecraft:resistance 600 4 true",
                "tp @s 0.5 -60 0.5 0 0", "kill @e[type=!minecraft:player,type=!minecraft:item,distance=..500]", "groid hunt gate open", "wisp off", "groid hunt mark 4");
        AutoShot.wait(20);
        cmd("groid hunt alpha");
        AutoShot.wait(60);
        cmd(others);
        cmd("effect give @s minecraft:slowness 30 255 true", "effect clear @s minecraft:darkness", "tp " + alpha + " 0.5 -60 6 180 0", "tp @s 0.5 -60 0.5 0 -22");
        for (int i = 0; i < 40; i++) {
            AutoShot.wait(3);
            cmd(others);
            shot("head_" + (i < 10 ? "0" : "") + i + ".png", "tp @s 0.5 -60 0.5 facing entity " + alpha + " eyes", 0);
        }
        cmd("groid hunt mark 0", "groid hunt leave", "attribute @s minecraft:generic.max_health base set 20", "effect clear @s");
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

    /**
     * Autoshot {@code paimonrise}: the True Paimon's first fall into his Apotheosis (sixteen frames through it), then his second shape against you in survival
     * (unhurt): standing, and his three new workings (Shardfall, the Thousand-Facet Cut, Apotheosis Nova).
     */
    static void paimonRisePlan() {
        AutoShot.wait(100);
        cmd("gamerule sendCommandFeedback false", "gamerule doMobSpawning false", "gamerule doDaylightCycle false", "time set midnight", "gamemode creative",
                "effect give @s minecraft:resistance 100000 4 true", "effect give @s minecraft:regeneration 100000 4 true", "effect give @s minecraft:fire_resistance 100000 0 true",
                "tp @s 0.5 -60 -10.5 0 5", "kill @e[type=!player]", "fill -30 -61 -30 30 -61 30 minecraft:polished_blackstone");
        AutoShot.wait(40);
        cmd("groid paimon true");
        AutoShot.wait(160);
        cmd("gamemode survival", "groid paimon rise");                   // he fights only those who can be struck
        int len = com.groid.cinematics.openhand.paimon.PaimonScenes.apotheosisLength() + 54;
        for (int i = 1; i <= 20; i++) shot("paimon_rise_" + (i < 10 ? "0" : "") + i + ".png", null, len / 21);
        AutoShot.wait(len / 21 + 30);
        cmd("tp @s 0.5 -60 -14.5 0 5", "effect give @s minecraft:resistance 100000 4 true", "effect give @s minecraft:fire_resistance 100000 0 true");
        AutoShot.step((mc, p) -> {                                       // from behind you: him and his workings in front
            mc.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_BACK);
            return true;
        });
        shot("paimon_gem_stand.png", null, 30);
        String[] moves = {"shardfall", "facet_cut", "apotheosis_nova"};
        int[] wait = {14, 16, 30};
        for (int m = 0; m < moves.length; m++) {
            cmd("tp @s 0.5 -60 -14.5 0 5", "groid paimon move " + moves[m]);
            for (int i = 1; i <= 3; i++) shot("paimon_m_" + moves[m] + "_" + i + ".png", null, wait[m]);
            AutoShot.wait(50);
        }
        AutoShot.step((mc, p) -> {
            mc.options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON);
            return true;
        });
        cmd("groid paimon fell");                                        // his death in his second shape: the Ash, in gem dust
        int ash = com.groid.cinematics.openhand.paimon.PaimonScenes.ashLength();
        for (int i = 1; i <= 8; i++) shot("paimon_rise_ash_" + i + ".png", null, ash / 9);
        AutoShot.wait(ash / 9 + 20);
        cmd("gamemode creative", "kill @e[type=!player]");
        AutoShot.wait(20);
    }

    /**
     * Autoshot {@code paimongate}: the Chariot called while Paimon stands raises him instead, with his Summoning (twenty frames through it); he is felled, his
     * Ash runs into the Chariot's Descent (ten frames through his Ash, six through the Descent).
     */
    static void paimonGatePlan() {
        AutoShot.wait(100);
        cmd("gamerule sendCommandFeedback false", "gamerule doMobSpawning false", "gamerule doDaylightCycle false", "time set midnight", "gamemode creative",
                "effect give @s minecraft:resistance 100000 4 true", "tp @s 0.5 -60 0.5 0 5", "kill @e[type=!player]",
                "fill -24 -61 -24 24 -61 24 minecraft:polished_blackstone", "fill -24 -60 26 24 -50 26 minecraft:blackstone_bricks",
                "groid azazel ledger clear paimon_ash", "groid azazel ledger clear chariot_dead");
        AutoShot.wait(40);
        int len = com.groid.cinematics.openhand.paimon.PaimonScenes.doorLength();
        cmd("groid azazel descend");
        for (int i = 1; i <= 20; i++) shot("paimon_gate_door_" + (i < 10 ? "0" : "") + i + ".png", null, i == 1 ? 20 : len / 20);
        AutoShot.wait(60);
        cmd("gamemode survival", "tp @s 0.5 -60 -6.5 0 5", "groid paimon fell");
        int ash = com.groid.cinematics.openhand.paimon.PaimonScenes.ashLength();
        for (int i = 1; i <= 10; i++) shot("paimon_gate_ash_" + (i < 10 ? "0" : "") + i + ".png", null, ash / 10);
        for (int i = 1; i <= 6; i++) shot("paimon_gate_chariot_" + i + ".png", null, i == 1 ? 30 : 150);
        cmd("groid paimon status");
        cmd("kill @e[type=!player]", "groid azazel ledger clear paimon_ash");
        AutoShot.wait(20);
    }

    /**
     * Autoshot {@code holycult} (needs HolyHell): the cult's HolyHell bodies close up, then an altar's veil and its four Veilkeepers, a Zealot taking a cow, the Seraph's
     * gaze, the veil broken, what the altar called shelled at half its life, and a raid on a bed. Frames in run/screenshots/holycult_*.png.
     */
    static void holyCultPlan() {
        AutoShot.wait(100);
        cmd("gamerule sendCommandFeedback false", "gamerule doMobSpawning false", "gamerule doDaylightCycle false", "time set noon", "gamemode creative",
                "effect give @s minecraft:resistance 100000 4 true", "effect give @s minecraft:regeneration 100000 4 true", "effect give @s minecraft:fire_resistance 100000 0 true",
                "tp @s 0.5 -60 0.5 0 5", "groid age on", "kill @e[type=!player]");
        AutoShot.wait(40);
        String[] kinds = {"seraph", "zealot", "offering", "veilkeeper", "penitent"};
        double[] back = {9, 6, 4, 5, 6};
        for (int i = 0; i < kinds.length; i++) {
            cmd("kill @e[type=!player]", "summon groidcinematics:" + kinds[i] + " 0.5 -59 9.5 {NoAI:1b,Rotation:[180f,0f]}");
            AutoShot.wait(60);
            shot("holycult_mob_" + kinds[i] + "_front.png", "tp @s 0.5 -57.5 " + (9.5 - back[i]) + " facing entity @e[type=groidcinematics:" + kinds[i] + ",limit=1] eyes", 10);
            shot("holycult_mob_" + kinds[i] + "_side.png", "tp @s " + (0.5 + back[i] * 0.8) + " -57.5 " + (9.5 - back[i] * 0.6) + " facing entity @e[type=groidcinematics:" + kinds[i] + ",limit=1] eyes", 10);
        }
        cmd("kill @e[type=!player]", "tp @s 0.5 -60 0.5 0 5", "groid altar start");
        AutoShot.wait(780);                                              // the whole Gathering: the veil rises at 25 s
        shot("holycult_veil_wide.png", "tp @s 44.5 -42 34.5 facing 8.5 -56 0.5", 30);
        shot("holycult_veil_post.png", "tp @s 31.5 -52 24.5 facing 23.5 -55 15.5", 20);
        cmd("groid altar veil");
        // the land: cows to take, and someone for the cult to hunt
        cmd("setblock 8 -60 -35 minecraft:water", "gamemode survival", "tp @s 8.5 -60 -34.5 0 0");   // standing in water: the Seraph's fire never covers the frame
        for (int i = 0; i < 8; i++) cmd("summon minecraft:cow " + (-30 + i * 8) + " -60 " + (40 + (i % 3) * 4));
        AutoShot.wait(400);
        cmd("kill @e[type=groidcinematics:wisp]");
        cmd("kill @e[type=groidcinematics:seeping]");                     // their ink blinds: not in these frames
        for (int i = 1; i <= 3; i++) {
            cmd("effect clear @s minecraft:blindness");
            shot("holycult_seraph_gaze_" + i + ".png", "tp @s 8.5 -60 -34.5 facing entity @e[type=groidcinematics:seraph,limit=1] eyes", 22);
        }
        cmd("gamemode creative", "kill @e[type=groidcinematics:wisp]");
        shot("holycult_land.png", "tp @s 8.5 -30 -60.5 facing 8.5 -58 20.5", 20);
        shot("holycult_zealot.png", "execute at @e[type=groidcinematics:zealot,limit=1,sort=random] run tp @s ~5 ~3 ~5 facing entity @e[type=groidcinematics:zealot,limit=1,sort=nearest] eyes", 10);
        cmd("groid altar veil", "groid altar status");
        // the veil broken: Penitents, then their Veilkeepers
        cmd("kill @e[type=groidcinematics:penitent]");
        AutoShot.wait(20);
        cmd("kill @e[type=groidcinematics:veilkeeper]");
        shot("holycult_veil_down.png", "tp @s 44.5 -42 34.5 facing 8.5 -56 0.5", 40);
        cmd("groid altar veil");
        // called: the Lord, brought to half life: the Veilkeepers come back and shell it
        cmd("gamemode creative", "groid altar sacrifice", "groid altar sacrifice", "groid altar rung lord", "groid altar call");
        AutoShot.wait(160);
        cmd("tp @s 30.5 -50 20.5", "groid altar halve");
        AutoShot.wait(60);
        shot("holycult_shell.png", "tp @s 30.5 -50 20.5 facing entity @e[type=groidcinematics:lord_of_gehinnom,limit=1] eyes", 20);
        cmd("groid altar veil", "groid altar status");
        // a raid on a bed 140 blocks off
        cmd("spawnpoint @s 8 -60 -140", "setblock 8 -60 -137 minecraft:water", "tp @s 8.5 -60 -136.5 0 0", "gamemode survival");
        AutoShot.wait(60);
        cmd("groid altar raid");
        AutoShot.wait(160);
        cmd("gamemode creative", "kill @e[type=groidcinematics:wisp]");
        shot("holycult_raid.png", "tp @s 8.5 -50 -150.5 facing 8.5 -58 -110.5", 10);
        cmd("gamemode creative", "groid altar end");
        AutoShot.wait(80);
        cmd("groid altar veil");
        AutoShot.wait(20);
    }

}
