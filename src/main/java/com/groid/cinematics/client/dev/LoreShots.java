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

    /** Autoshot {@code envoy}: the rogue envoy fought for real: workings, the three reckonings (each struck down with the player's own blows), its wards. */
    /** Autoshot {@code wisp}: it spirals up out of the ground, speaks, is clicked (heat), marks a Standard-Bearer, and takes its leave (wisp_*.png, wisp_test world). */
    static void wispPlan() {
        AutoShot.wait(100);
        cmd("gamerule doMobSpawning false", "gamerule doDaylightCycle false", "time set midnight", "gamemode survival",
                "effect give @s minecraft:resistance 100000 4 true", "tp @s 0.5 -60 0.5 0 8", "groidlore heat 52");
        AutoShot.wait(30);
        cmd("groidlore wisp muster");
        for (int i = 0; i < 9; i++) { AutoShot.wait(6); shot("wisp_rise" + i + ".png", null, 0); }
        AutoShot.wait(60);
        shot("wisp_greet1.png", null, 0);
        AutoShot.wait(150);
        shot("wisp_greet3.png", null, 0);
        AutoShot.wait(100);
        cmd("groidlore wispread");
        AutoShot.wait(24);
        shot("wisp_heat.png", null, 0);
        AutoShot.wait(140);
        cmd("groidlore host unit standard");
        AutoShot.wait(100);
        shot("wisp_mark.png", null, 0);
        AutoShot.wait(100);
        cmd("kill @e[type=!minecraft:player,type=!minecraft:item,type=!groidcinematics:wisp,distance=..60]", "tp @s 0.5 -60 0.5 90 8");
        AutoShot.wait(30);
        shot("wisp_side.png", null, 0);
        AutoShot.wait(2300);          // its stay runs out: it says goodbye and shrinks away (config wispStaySeconds)
        shot("wisp_late.png", null, 0);
    }

    /** Autoshot {@code wisptalk}: ask it things (/wisp ask), send it away (it then only comes for something urgent, and briefly), call it back by name (wisptalk_*.png, wisp_test world). */
    static void wispTalkPlan() {
        AutoShot.wait(100);
        cmd("gamerule doMobSpawning false", "gamerule doDaylightCycle false", "time set midnight", "gamemode survival", "effect give @s minecraft:resistance 100000 4 true",
                "tp @s 0.5 -60 0.5 0 8", "groidlore heat 52", "give @s minecraft:diamond_pickaxe",
                "setblock 5 -60 0 minecraft:chest{LootTable:\"minecraft:chests/simple_dungeon\"}", "setblock 0 -64 6 minecraft:spawner", "wisp status");
        AutoShot.wait(30);
        shot("wisptalk_status.png", null, 0);
        cmd("wisp");
        AutoShot.wait(110);
        shot("wisptalk_1_greet.png", null, 0);
        cmd("wisp ask hello");
        AutoShot.wait(70);
        shot("wisptalk_2_hello.png", null, 0);
        cmd("wisp ask what is a binder");
        AutoShot.wait(70);
        shot("wisptalk_3_binder.png", null, 0);
        AutoShot.wait(170);
        shot("wisptalk_3_binder2.png", null, 0);
        cmd("wisp ask is there anything around me");
        AutoShot.wait(70);
        shot("wisptalk_4_around.png", null, 0);
        AutoShot.wait(140);
        shot("wisptalk_4_around2.png", null, 0);
        cmd("wisp ask wisp whats the time");
        AutoShot.wait(70);
        shot("wisptalk_5_time.png", null, 0);
        cmd("wisp ask what is this");
        AutoShot.wait(70);
        shot("wisptalk_6_held.png", null, 0);
        cmd("wisp ask where is the nearest village");
        AutoShot.wait(70);
        shot("wisptalk_7_village.png", null, 0);
        cmd("wisp ask wisp hlep");
        AutoShot.wait(70);
        shot("wisptalk_8_typo.png", null, 0);
        cmd("wisp ask go away");
        AutoShot.wait(120);
        shot("wisptalk_9_gone.png", null, 0);
        cmd("groidlore wisp standard", "wisp status");           // not urgent: nothing comes
        AutoShot.wait(100);
        shot("wisptalk_10_quiet_nothing.png", null, 0);
        cmd("groidlore wisp rider");                               // urgent: it comes, says it, goes
        AutoShot.wait(120);
        shot("wisptalk_11_urgent.png", null, 0);
        AutoShot.wait(400);
        shot("wisptalk_12_urgent_left.png", null, 0);
        cmd("wisp ask wisp hello", "wisp status");                  // called by name: it comes back
        AutoShot.wait(110);
        shot("wisptalk_13_back.png", null, 0);
    }

    static void envoyPlan() {
        String envoy = "@e[name=\"Envoy of Helvar\",limit=1]";
        String heal = "effect give @s minecraft:instant_health 1 30 true";
        AutoShot.wait(100);
        cmd("gamerule doMobSpawning false", "gamerule doDaylightCycle false", "time set midnight", "gamemode survival", "difficulty hard",
                "tp @s 0.5 -60 0.5 0 5",
                "attribute @s minecraft:generic.max_health modifier add 11111111-1111-1111-1111-111111111111 testbonus 40 add");   // max health from some other source
        AutoShot.wait(30);
        cmd("attribute @s minecraft:generic.max_health get");
        AutoShot.wait(30);
        cmd("groidlore rogue");
        for (int i = 0; i < 17; i++) { cmd(heal); AutoShot.wait(10); }
        // branded (max health 60 -> less), then a hundred blocks and more away: it comes back, the +40 stays. In creative so the envoy cannot interfere
        cmd("gamemode creative", "groidlore brand", "attribute @s minecraft:generic.max_health get");
        AutoShot.wait(30);
        cmd("tp @s 600 -60 600 0 5");
        AutoShot.wait(60);
        cmd("attribute @s minecraft:generic.max_health get");
        AutoShot.wait(30);
        cmd("tp @s 0.5 -60 0.5 0 5", "gamemode survival", heal);
        AutoShot.wait(40);
        String face = "tp @s 0.5 -60 0.5 facing entity " + envoy + " eyes";
        for (int i = 0; i < 8; i++) {                    // it fights: workings land on us
            cmd(face, heal);
            AutoShot.wait(10);
            for (int j = 0; j < 5; j++) { cmd(heal); AutoShot.wait(8); }
            shot("envoy_a" + i + ".png", null, 0);
        }
        for (int stage = 0; stage < 4; stage++) {        // three reckonings: struck down to each
            for (int i = 0; i < 5; i++) {
                cmd(face, heal, "damage " + envoy + " 400 minecraft:player_attack by @s");
                AutoShot.wait(12);
            }
            shot("envoy_r" + stage + "_ward.png", null, 0);
            for (int i = 0; i < 5; i++) { cmd(heal); AutoShot.wait(10); }
            shot("envoy_r" + stage + "_ward2.png", null, 0);
            cmd("kill @e[type=!minecraft:player,type=!minecraft:item,type=!groidcinematics:soul_fx,type=!groidcinematics:soul_tentacle,name=!\"Envoy of Helvar\",distance=..60]");
            for (int i = 0; i < 4; i++) { cmd(heal); AutoShot.wait(10); }
            shot("envoy_r" + stage + "_open.png", null, 0);
            for (int i = 0; i < 8; i++) { cmd(heal); AutoShot.wait(10); }
        }
        cmd("kill " + envoy);
        AutoShot.wait(140);
        cmd("attribute @s minecraft:generic.max_health get");
        AutoShot.wait(30);
        shot("envoy_end.png", null, 0);
        // a Soul Rider sent for us: the same grand rising
        cmd("kill @e[type=!minecraft:player,type=!minecraft:item,distance=..200]", "tp @s 0.5 -60 0.5 0 5", heal);
        AutoShot.wait(30);
        cmd("groidlore soulriderclose");
        AutoShot.step((mc, p) -> { mc.options.hideGui = true; return true; });          // the shots show the rising, not the test commands
        AutoShot.wait(12);
        String rider = "tp @s 0.5 -60 0.5 facing entity @e[type=groidcinematics:soul_rider,limit=1] eyes";
        for (int i = 0; i < 9; i++) {
            cmd(rider, heal);
            AutoShot.wait(i < 2 ? 30 : 24);
            shot("rider_" + i + ".png", null, 0);
        }
    }

    /**
     * Autoshot {@code host}: the host on the march and upon you; each of its units rising and at work; several falling at once into one
     * ledger; a camp planted, its War Banners torn down, and its Standard falling.
     */
    /** Autoshot {@code hostfx}: one unit at a time, many frames each, to see its workings (grasps, draws, zones). */
    static void fxPlan() {
        AutoShot.wait(100);
        cmd("gamerule doMobSpawning false", "gamerule doDaylightCycle false", "time set 13000", "gamemode survival",
                "effect give @s minecraft:resistance 100000 4 true", "effect give @s minecraft:regeneration 100000 4 true", "tp @s 0.5 -60 0.5 0 5");
        AutoShot.wait(40);
        String[] units = {"binder", "mutant", "charred", "revenant", "mknight", "ossuary"};
        for (String u : units) {
            cmd("groidlore host unit " + u);
            AutoShot.wait(70);
            shot("fx_" + u + "_a.png", null, 0);
            for (int i = 0; i < 8; i++) {
                AutoShot.wait(i < 2 ? 70 : 28);
                shot("fx_" + u + "_" + (char) ('b' + i) + ".png", null, 0);
            }
            clear();
        }
    }

    static void hostPlan() {
        AutoShot.wait(100);
        cmd("gamerule doMobSpawning false", "gamerule doDaylightCycle false", "time set 13000", "gamemode survival",
                "effect give @s minecraft:resistance 100000 4 true", "effect give @s minecraft:regeneration 100000 4 true", "tp @s 0.5 -60 0.5 0 5");
        AutoShot.wait(40);
        // the host sighted: a column on the horizon, coming
        cmd("groidlore host spawn 4");
        AutoShot.wait(60);
        shot("host_1_horizon.png", null, 0);
        AutoShot.wait(220);
        shot("host_2_marching.png", null, 0);
        AutoShot.wait(260);
        shot("host_3_closing.png", null, 0);
        AutoShot.wait(200);
        shot("host_4_upon.png", null, 0);
        clear();
        // each of them: rising, then at work
        String[] units = {"legionary", "archer", "cav", "drummer", "binder", "clerk", "standard", "ossuary", "mutant", "charred", "revenant", "mknight"};
        for (int i = 0; i < units.length; i++) {
            String u = units[i];
            cmd("groidlore host unit " + u);
            AutoShot.wait(24);
            shot("host_u" + i + "_" + u + "_rise.png", null, 0);
            AutoShot.wait(60);
            shot("host_u" + i + "_" + u + ".png", null, 0);
            AutoShot.wait(50);
            shot("host_u" + i + "_" + u + "_fight.png", null, 0);
            clear();
        }
        // three fall at once: one ledger, three souls into it
        cmd("groidlore host unit legionary", "groidlore host unit archer", "groidlore host unit binder");
        AutoShot.wait(70);
        cmd("kill @e[type=groidcinematics:kept_legionary]", "kill @e[type=groidcinematics:kept_archer]", "kill @e[type=groidcinematics:scroll_binder]");
        AutoShot.wait(40);
        shot("host_l1_souls.png", null, 0);
        AutoShot.wait(50);
        shot("host_l2_written.png", null, 0);
        AutoShot.wait(120);
        clear();
        // the camp: planted, its banners risen; torn down; then the Standard
        cmd("groidlore host camp");
        AutoShot.wait(70);
        shot("host_c1_planted.png", null, 0);
        cmd("tp @s 0.5 -52 -6.5 0 30");
        AutoShot.wait(20);
        shot("host_c2_high.png", null, 0);
        cmd("tp @s 0.5 -60 0.5 0 5");
        AutoShot.wait(10);
        cmd("kill @e[type=groidcinematics:war_banner]");
        AutoShot.wait(24);
        shot("host_c3_banners_fall.png", null, 0);
        AutoShot.wait(50);
        shot("host_c4_open.png", null, 0);
        cmd("kill @e[type=groidcinematics:standard_bearer]");
        AutoShot.wait(30);
        shot("host_c5_falls.png", null, 0);
        AutoShot.wait(80);
        shot("host_c6_released.png", null, 0);
    }

    private static void clear() {
        AutoShot.wait(10);
        cmd("kill @e[type=!minecraft:player,distance=..200]", "tp @s 0.5 -60 0.5 0 5");
        AutoShot.wait(30);
    }

    /** The Entered: enter ourselves geared, the clone hunts us (rise, standing, fighting), is cut down, and the name is struck out. */
    /** Autoshot {@code hound}: the Soul Hound close up (front, side, 3/4, mid-pounce), then the Fetching: the dark falling and the pack running. */
    static void houndPlan() {
        AutoShot.wait(100);
        cmd("gamerule sendCommandFeedback false", "gamerule doMobSpawning false", "gamerule doDaylightCycle false", "time set noon", "gamemode creative",
                "effect give @s minecraft:resistance 100000 4 true", "tp @s 0.5 -60 0.5 0 5");
        AutoShot.wait(30);
        cmd("summon groidcinematics:soul_hound 0.5 -60 8.5 {NoAI:1b,Rotation:[0f,0f]}");
        AutoShot.wait(30);
        shot("hound_1_front.png", "tp @s 0.5 -58.6 3.5 facing entity @e[type=groidcinematics:soul_hound,limit=1] eyes", 0);
        cmd("tp @s 6.5 -58.6 10.5 facing entity @e[type=groidcinematics:soul_hound,limit=1] eyes");
        AutoShot.wait(15);
        shot("hound_2_side.png", null, 0);
        cmd("tp @s 3.5 -58.2 4.5 facing entity @e[type=groidcinematics:soul_hound,limit=1] eyes");
        AutoShot.wait(15);
        shot("hound_3_quarter.png", null, 0);
        cmd("tp @s 0.5 -58.6 14.5 facing entity @e[type=groidcinematics:soul_hound,limit=1] eyes");
        AutoShot.wait(15);
        shot("hound_4_back.png", null, 0);
        cmd("kill @e[type=groidcinematics:soul_hound]", "gamemode survival", "effect give @s minecraft:resistance 100000 4 true", "tp @s 0.5 -60 0.5 0 5");
        AutoShot.wait(20);
        cmd("groidlore hound");
        for (int i = 0; i < 6; i++) {
            AutoShot.wait(7);
            shot("hound_run_" + i + ".png", "tp @s 0.5 -60 0.5 facing entity @e[type=groidcinematics:soul_hound,limit=1] eyes", 0);
        }
        cmd("kill @e[type=groidcinematics:soul_hound]", "time set midnight", "tp @s 0.5 -60 0.5 0 5");
        AutoShot.wait(30);
        cmd("groidlore fetching start");
        AutoShot.wait(220);
        shot("hound_5_dark.png", null, 0);
        AutoShot.wait(100);
        shot("hound_6_pack.png", "tp @s 0.5 -60 0.5 facing entity @e[type=groidcinematics:soul_hound,limit=1,sort=nearest] eyes", 0);
        cmd("groidlore fetching end");
    }

    static void clonePlan() {
        AutoShot.wait(100);
        cmd("gamerule doMobSpawning false", "gamerule doDaylightCycle false", "time set midnight", "gamemode survival",
                "effect give @s minecraft:resistance 100000 4 true", "effect give @s minecraft:regeneration 100000 4 true", "tp @s 0.5 -60 0.5 0 5");
        AutoShot.wait(20);
        cmd("item replace entity @s armor.head with minecraft:netherite_helmet", "item replace entity @s armor.chest with minecraft:netherite_chestplate",
                "item replace entity @s armor.legs with minecraft:diamond_leggings", "item replace entity @s armor.feet with minecraft:netherite_boots",
                "item replace entity @s weapon.mainhand with minecraft:netherite_sword{Enchantments:[{id:\"minecraft:sharpness\",lvl:5}]}",
                "item replace entity @s weapon.offhand with minecraft:shield", "give @s minecraft:golden_apple 3");
        AutoShot.wait(10);
        // the real thing: one of his, a soul-drink that kills; we respawn bare and the ledger holds who we were
        cmd("effect clear @s", "groidlore host unit charred");
        AutoShot.wait(10);
        cmd("damage @s 1000 minecraft:indirect_magic by @e[type=!minecraft:player,distance=..25,limit=1,sort=nearest]");
        AutoShot.wait(30);
        AutoShot.step((mc, p) -> {
            if (mc.player != null && mc.player.isDeadOrDying()) mc.player.respawn();
            mc.setScreen(null);
            return true;
        });
        AutoShot.wait(30);
        cmd("kill @e[type=!minecraft:player,type=!minecraft:item]", "gamemode survival", "effect give @s minecraft:resistance 100000 4 true", "tp @s 0.5 -60 0.5 0 5");
        AutoShot.wait(20);
        cmd("groidlore clone hunt");
        AutoShot.wait(30);
        shot("clone_1_seal.png", null, 0);
        AutoShot.wait(100);
        shot("clone_2_emerge.png", null, 0);
        AutoShot.wait(60);
        cmd("tp @s 0.5 -60 0.5 facing entity @e[type=groidcinematics:soul_clone,limit=1] eyes");
        AutoShot.wait(40);
        shot("clone_3_stands.png", "tp @s 0.5 -60 0.5 facing entity @e[type=groidcinematics:soul_clone,limit=1] eyes", 0);
        AutoShot.wait(50);
        shot("clone_4_fights.png", "tp @s 0.5 -60 0.5 facing entity @e[type=groidcinematics:soul_clone,limit=1] eyes", 0);
        AutoShot.wait(60);
        shot("clone_5_fights.png", "tp @s 0.5 -60 0.5 facing entity @e[type=groidcinematics:soul_clone,limit=1] eyes", 0);
        cmd("kill @e[type=groidcinematics:soul_clone]");
        AutoShot.wait(30);
        cmd("groidlore clone enter");
        AutoShot.wait(10);
        cmd("groidlore clone call");
        AutoShot.wait(150);
        shot("clone_6_battle.png", null, 0);
        AutoShot.wait(20);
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
