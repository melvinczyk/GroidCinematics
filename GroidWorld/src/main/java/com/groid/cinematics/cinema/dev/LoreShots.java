package com.groid.cinematics.cinema.dev;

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
        shot("lore_face.png", "groid helvar face", 9);
        AutoShot.wait(50);

        // the bearer, held still in front of us, its five raised round it
        cmd("groid helvar banner");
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
        cmd("groid helvar candle place");
        AutoShot.wait(10);
        cmd("groid helvar candle lit");
        AutoShot.wait(16);
        shot("lore_candle_lit.png", null, 0);
        AutoShot.wait(100);
        cmd("groid helvar candle done");
        AutoShot.wait(16);
        shot("lore_candle_won.png", null, 0);
        AutoShot.wait(160);
        cmd("groid helvar candle place");
        AutoShot.wait(10);
        cmd("groid helvar candle lit");
        AutoShot.wait(30);
        cmd("groid helvar candle lost");
        AutoShot.wait(16);
        shot("lore_candle_lost.png", null, 0);
        AutoShot.wait(120);
        cmd("kill @e[type=!minecraft:player,type=!minecraft:item,distance=..60]", "setblock ~ ~ ~ minecraft:air", "tp @s 0.5 -60 0.5 0 5");
        AutoShot.wait(30);

        // the envoy
        cmd("groid helvar rogue");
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
                "effect give @s minecraft:resistance 100000 4 true", "tp @s 0.5 -60 0.5 0 8", "groid helvar heat 52");
        AutoShot.wait(30);
        cmd("groid wisp call muster");
        for (int i = 0; i < 9; i++) { AutoShot.wait(6); shot("wisp_rise" + i + ".png", null, 0); }
        AutoShot.wait(60);
        shot("wisp_greet1.png", null, 0);
        AutoShot.wait(150);
        shot("wisp_greet3.png", null, 0);
        AutoShot.wait(100);
        AutoShot.wait(24);
        shot("wisp_heat.png", null, 0);
        AutoShot.wait(140);
        cmd("groid helvar host unit standard");
        AutoShot.wait(100);
        shot("wisp_mark.png", null, 0);
        AutoShot.wait(100);
        cmd("kill @e[type=!minecraft:player,type=!minecraft:item,type=!groidcinematics:wisp,distance=..60]", "tp @s 0.5 -60 0.5 90 8");
        AutoShot.wait(30);
        shot("wisp_side.png", null, 0);
        AutoShot.wait(2300);          // its stay runs out: it says goodbye and shrinks away (config wispStaySeconds)
        shot("wisp_late.png", null, 0);
    }

    /** Autoshot {@code wispcall}: with no wisp out, it is called by name in plain chat ("wisp", "hey wisp", "wisp come", "hey wisp come"), also after it was killed (wispcall_*.png, wisp_test world). */
    static void wispCallPlan() {
        AutoShot.wait(100);
        cmd("gamerule doMobSpawning false", "gamerule doDaylightCycle false", "time set midnight", "gamemode survival", "kill @e[type=!minecraft:player]", "tp @s 0.5 -60 0.5 0 8");
        AutoShot.wait(40);
        String[] calls = {"wisp", "hey wisp", "wisp come", "hey wisp come"};
        for (int i = 0; i < calls.length; i++) {
            say(calls[i]);
            AutoShot.wait(60);
            cmd("data get entity @s Health", "execute as @e[type=groidcinematics:wisp] run say wisp-alive");
            shot("wispcall_" + i + "_out.png", null, 0);
            cmd("kill @e[type=groidcinematics:wisp]");
            AutoShot.wait(30);
        }
        say("wisp");                                                    // the mouth while it talks (comes and goes), then at rest (always there)
        AutoShot.wait(30);
        for (int i = 0; i < 6; i++) { AutoShot.wait(2); shot("wispcall_talk" + i + ".png", null, 0); }
        AutoShot.wait(260);
        shot("wispcall_rest.png", null, 0);
    }

    /**
     * Autoshot {@code eye} (eye_*.png, eye_test world): the Eye opening over a survival player (seam, lids, full, from other angles), the same under three blocks of roof, banners and
     * a footprint trail, the ledger at dawn, the dream, a Herald (read to its end, and another cut down), and the King stirring (spectator, in the Nether).
     */
    static void eyePlan() {
        AutoShot.wait(100);
        cmd("gamerule doMobSpawning false", "gamerule doDaylightCycle false", "time set midnight", "gamemode survival", "effect give @s minecraft:resistance 100000 4 true",
                "effect give @s minecraft:regeneration 100000 4 true", "tp @s 0.5 -60 0.5 0 -75", "groid regard on", "groid eye hounds 0", "groid eye banners 0", "groid helvar heat 0");
        AutoShot.wait(30);
        cmd("groid eye start");
        AutoShot.wait(25);
        shot("eye_1_seam.png", null, 0);
        AutoShot.wait(70);
        shot("eye_2_lids.png", null, 0);
        AutoShot.wait(70);
        shot("eye_3_half.png", null, 0);
        AutoShot.wait(80);
        shot("eye_4_wide.png", null, 0);
        AutoShot.wait(60);
        shot("eye_5_open.png", "tp @s 0.5 -60 0.5 0 -45", 10);
        shot("eye_6_horizon.png", "tp @s 0.5 -60 0.5 0 0", 10);
        shot("eye_7_up_left.png", "tp @s 0.5 -60 0.5 -60 -70", 10);
        cmd("groid eye status", "data get entity @s ForgeData.GroidRiderHeat");
        AutoShot.wait(6);
        shot("eye_8_status.png", null, 0);
        // under three blocks of roof: it cannot see
        cmd("setblock 0 -57 0 minecraft:stone", "setblock 0 -56 0 minecraft:stone", "setblock 0 -55 0 minecraft:stone", "tp @s 0.5 -60 0.5 0 0");
        AutoShot.wait(40);
        cmd("groid eye status");
        shot("eye_9_covered.png", null, 6);
        cmd("setblock 0 -55 0 minecraft:air");                                    // two blocks are not enough
        AutoShot.wait(30);
        cmd("groid eye status");
        shot("eye_10_one_block.png", null, 6);
        cmd("setblock 0 -57 0 minecraft:air", "setblock 0 -56 0 minecraft:glass", "setblock 0 -57 0 minecraft:glass");      // glass does not hide you
        AutoShot.wait(30);
        cmd("groid eye status");
        shot("eye_11_glass.png", null, 6);
        cmd("setblock 0 -57 0 minecraft:air", "setblock 0 -56 0 minecraft:air");
        // banners and the footprints
        cmd("groid eye banners 5", "groid eye hounds 5");
        for (int i = 0; i < 8; i++) {
            cmd("tp @s " + (0.5 + i * 2) + " -60 0.5 -90 12");
            AutoShot.wait(12);
        }
        AutoShot.wait(100);
        shot("eye_12_trail.png", "tp @s 16.5 -60 0.5 90 18", 20);
        shot("eye_13_banner.png", "tp @s 16.5 -60 0.5 0 8", 120);
        cmd("groid eye end", "kill @e[type=!minecraft:player,type=!minecraft:item]");
        AutoShot.wait(60);
        shot("eye_14_closed.png", "tp @s 0.5 -60 0.5 0 -75", 10);
        // the ledger at dawn, and the dream
        cmd("groid dawn");
        AutoShot.wait(120);
        shot("eye_15_dawn_a.png", "tp @s 0.5 -60 0.5 0 -80", 10);
        shot("eye_16_dawn_b.png", "tp @s 0.5 -60 0.5 90 -55", 10);
        AutoShot.wait(60);
        cmd("groid helvar dream");
        AutoShot.wait(50);
        shot("eye_17_dream_a.png", null, 0);
        AutoShot.wait(60);
        shot("eye_18_dream_b.png", null, 0);
        AutoShot.wait(40);
        shot("eye_19_dream_c.png", null, 0);
        AutoShot.wait(70);
        shot("eye_20_dream_d.png", null, 0);
        AutoShot.wait(80);
        // a Herald, left to read; another cut down
        cmd("time set midnight", "tp @s 0.5 -60 0.5 0 5", "groid helvar herald");
        AutoShot.wait(60);
        shot("eye_21_herald_far.png", null, 0);
        AutoShot.wait(280);
        shot("eye_22_herald_near.png", null, 0);
        AutoShot.wait(120);
        shot("eye_23_reading_a.png", null, 0);
        AutoShot.wait(130);
        shot("eye_24_reading_b.png", null, 0);
        AutoShot.wait(160);
        shot("eye_25_done.png", null, 0);
        cmd("groid helvar herald");
        AutoShot.wait(60);
        cmd("kill @e[name=\"Herald of Helvar\"]");
        AutoShot.wait(30);
        shot("eye_26_herald_cut_down.png", null, 0);
        // the King stirs
        cmd("gamemode spectator", "execute in minecraft:the_nether run tp @s 0.5 70 0.5 0 15", "groid king preview");
        AutoShot.wait(80);
        shot("eye_27_king_a.png", null, 0);
        AutoShot.wait(160);
        shot("eye_28_king_b.png", null, 0);
        AutoShot.wait(400);
        shot("eye_29_king_c.png", null, 0);
    }

    /** Autoshot {@code eyeacts}: what the Eye sends (banner-bearers, a scent-hound on the footprints) and a Herald walking in, read from the log. */
    static void eyeActsPlan() {
        AutoShot.wait(100);
        cmd("gamerule doMobSpawning false", "gamerule doDaylightCycle false", "time set midnight", "gamemode survival", "effect give @s minecraft:resistance 100000 4 true",
                "effect give @s minecraft:regeneration 100000 4 true", "tp @s 0.5 -60 0.5 0 -20", "groid regard on", "groid eye banners 8", "groid eye hounds 8", "groid helvar heat 0");
        AutoShot.wait(30);
        cmd("groid eye start");
        for (int i = 0; i < 14; i++) {
            cmd("tp @s " + (0.5 + i * 2.5) + " -60 0.5 -90 -5");
            AutoShot.wait(14);
        }
        for (int i = 0; i < 12; i++) {
            AutoShot.wait(60);
            cmd("execute as @e[type=!minecraft:player,distance=..120] run data get entity @s Pos");
        }
        shot("eyeacts_1.png", "tp @s 35.5 -60 0.5 90 0", 10);
        cmd("groid eye end", "kill @e[type=!minecraft:player,type=!minecraft:item]");
        AutoShot.wait(40);
        cmd("time set midnight", "tp @s 0.5 -60 0.5 0 5", "groid helvar herald");
        for (int i = 0; i < 16; i++) {
            AutoShot.wait(60);
            shot("eyeacts_herald_" + i + ".png", null, 0);
        }
        cmd("tp @s 0.5 -60 0.5 0 5");
        AutoShot.wait(100);
        cmd("kill @e[type=minecraft:item]");
        shot("eyeacts_edict.png", "groid helvar herald", 800);
        cmd("kill @e[name=\"Herald of Helvar\"]");
        AutoShot.wait(20);
        shot("eyeacts_drop.png", "data get entity @e[type=minecraft:item,limit=1] Item", 10);
    }

    private static void say(String msg) {
        AutoShot.step((mc, p) -> {
            AutoShot.chat(mc, msg);
            return true;
        });
    }

    /** Autoshot {@code wispcompanion}: memory, feelings, sorting, game knowledge, an offence, refusing and making up (wispcompanion_*.png; facts and inventories printed to chat). */
    static void wispCompanionPlan() {
        AutoShot.wait(100);
        cmd("gamerule doMobSpawning false", "gamerule doDaylightCycle false", "time set noon", "gamemode survival", "effect give @s minecraft:resistance 100000 4 true",
                "kill @e[type=!minecraft:player]", "tp @s 0.5 -60 0.5 facing 12 -60 0.5", "clear @s", "groid wisp reset", "wisp");
        AutoShot.wait(150);
        String[][] talk = {{"wisp my name is Nick", "01_name"}, {"whats my name", "02_recall_name"}, {"wisp I love you and you mean a lot to me", "03_love"},
                {"wisp i had a really bad day", "04_sad"}, {"wisp my favourite food is pizza", "05_fav"}, {"wisp what do you know about me", "06_know_me"}};
        for (String[] t : talk) {
            clearChat();
            say(t[0]);
            AutoShot.wait(70);
            shot("wispcompanion_" + t[1] + ".png", null, 0);
        }
        // a messy backpack
        cmd("item replace entity @s inventory.0 with minecraft:dirt 10", "item replace entity @s inventory.1 with minecraft:bread 3", "item replace entity @s inventory.2 with minecraft:dirt 20",
                "item replace entity @s inventory.5 with minecraft:iron_sword", "item replace entity @s inventory.7 with minecraft:cobblestone 12", "item replace entity @s inventory.9 with minecraft:bread 2",
                "item replace entity @s inventory.12 with minecraft:iron_helmet", "item replace entity @s inventory.20 with minecraft:dirt 5");
        AutoShot.wait(20);
        clearChat();
        say("wisp sort my inventory");
        AutoShot.wait(60);
        shot("wispcompanion_07_sort_inv.png", null, 0);
        cmd("data get entity @s Inventory");
        // a messy barrel of theirs, looked at
        cmd("setblock 3 -60 0 minecraft:air", "setblock 3 -60 0 minecraft:barrel{Items:[{Slot:2b,id:\"minecraft:dirt\",Count:7b},{Slot:5b,id:\"minecraft:apple\",Count:2b},{Slot:9b,id:\"minecraft:dirt\",Count:9b},{Slot:14b,id:\"minecraft:stone_sword\",Count:1b}]}",
                "groid wisp own 3 -60 0", "tp @s 1.5 -60 0.5 facing 3.5 -59.5 0.5");
        AutoShot.wait(20);
        clearChat();
        say("wisp sort this chest");
        AutoShot.wait(40);
        shot("wispcompanion_08_sort_chest.png", null, 0);
        cmd("data get block 3 -60 0 Items", "tp @s 0.5 -60 0.5 facing 12 -60 0.5");
        String[][] ask = {{"wisp what does a blaze drop", "09_blaze_drops"}, {"wisp what does mending do", "11_mending"},
                {"wisp how much health does the warden have", "13_warden"}, {"wisp what is slime used for", "14_slime"}};
        for (String[] t : ask) {
            clearChat();
            say(t[0]);
            AutoShot.wait(90);
            shot("wispcompanion_" + t[1] + ".png", null, 0);
        }
        // a delivery: floats before the giver with the gift, vanishes, blinks in before the receiver, is thanked, comes home
        clearChat();
        cmd("clear @s", "item replace entity @s weapon.mainhand with minecraft:diamond 3", "groid wisp give");
        AutoShot.wait(25);
        shot("wispcompanion_14b_give_send.png", null, 0);
        AutoShot.wait(70);
        shot("wispcompanion_14b_give.png", null, 0);
        say("thanks wisp");
        AutoShot.wait(40);
        shot("wispcompanion_14b_give_thanks.png", null, 0);
        AutoShot.wait(120);
        shot("wispcompanion_14b_give_home.png", null, 0);
        cmd("clear @s minecraft:diamond 0");
        AutoShot.wait(10);
        // an offence it sees, then pushed until it is done with them
        cmd("summon minecraft:villager 4 -60 3 {NoAI:1b}");
        AutoShot.wait(20);
        cmd("damage @e[type=minecraft:villager,limit=1,sort=nearest] 100 minecraft:player_attack by @s");
        clearChat();
        AutoShot.wait(50);
        shot("wispcompanion_15_villager.png", null, 0);
        for (int i = 0; i < 3; i++) {
            cmd("summon minecraft:villager 4 -60 3 {NoAI:1b}");
            AutoShot.wait(10);
            cmd("damage @e[type=minecraft:villager,limit=1,sort=nearest] 100 minecraft:player_attack by @s");
            AutoShot.wait(200);
        }
        clearChat();
        say("wisp you are useless");
        AutoShot.wait(120);
        shot("wispcompanion_16_fed_up.png", null, 0);
        clearChat();
        say("wisp sort my inventory");
        AutoShot.wait(60);
        shot("wispcompanion_17_refused.png", null, 0);
        clearChat();
        say("wisp i'm sorry, i didn't mean it");
        AutoShot.wait(80);
        shot("wispcompanion_18_sorry.png", null, 0);
        AutoShot.wait(60);
    }

    /**
     * Autoshot {@code wispsmart}: opinions (of them, of "it" after a mob came up, of a boss in front of them), the moment ("how are you" at night, "what
     * should I do"), sums and coordinates, two requests in one message, a gift said and a gift tossed, a chore learned and then offered, and its body close up
     * (wispsmart_*.png; every reading and reply is in the log as [wisp] heard / says).
     */
    static void wispSmartPlan() {
        AutoShot.wait(100);
        cmd("gamerule doMobSpawning false", "gamerule doDaylightCycle false", "time set noon", "gamemode survival", "effect give @s minecraft:resistance 100000 4 true",
                "kill @e[type=!minecraft:player]", "tp @s 0.5 -60 0.5 facing 12 -60 0.5", "clear @s", "groid wisp reset", "wisp");
        AutoShot.wait(150);
        String[][] talk = {{"wisp what do you think about me", "01_think_me"}, {"wisp am i annoying", "02_annoying"}, {"wisp do you trust me", "03_trust"},
                {"wisp what does a blaze drop", "04_blaze"}, {"wisp what do you think about it", "05_think_it"}, {"wisp is it dangerous", "06_dangerous"},
                {"wisp what is 64 times 9", "07_math"}, {"wisp how many stacks is 300 ender pearls", "08_stacks"}, {"wisp my nether coords", "09_nether"},
                {"wisp how far is 100 64 -300", "10_far"}, {"wisp what should i do", "11_advice"}, {"wisp do you like my base", "12_base"},
                {"wisp what do you think of this place", "13_here"}};
        for (String[] t : talk) {
            clearChat();
            say(t[0]);
            AutoShot.wait(80);
            shot("wispsmart_" + t[1] + ".png", null, 0);
        }
        // a boss in front of them: "what do you think about that"
        cmd("summon minecraft:wither 8 -58 0.5 {NoAI:1b,Invul:1000}");
        AutoShot.wait(40);
        clearChat();
        say("wisp what do you think about that");
        AutoShot.wait(80);
        shot("wispsmart_14_boss.png", null, 0);
        cmd("kill @e[type=minecraft:wither]", "time set midnight", "weather rain");
        AutoShot.wait(20);
        clearChat();
        say("wisp how are you");
        AutoShot.wait(80);
        shot("wispsmart_15_howru_night.png", null, 0);
        cmd("time set noon", "weather clear");
        // two requests in one
        clearChat();
        say("wisp turn red and then do a trick");
        AutoShot.wait(260);
        shot("wispsmart_16_two_requests.png", null, 0);
        say("wisp turn cyan");
        AutoShot.wait(60);
        // a gift said, and a gift tossed
        cmd("item replace entity @s weapon.mainhand with minecraft:cookie 3");
        clearChat();
        say("wisp here have a cookie");
        AutoShot.wait(70);
        shot("wispsmart_17_gift_said.png", null, 0);
        cmd("data get entity @s SelectedItem");
        // a chore learned: sorted three times here, then they walk off and come back with a messy backpack
        for (int i = 0; i < 3; i++) {
            cmd("clear @s", "item replace entity @s inventory.0 with minecraft:dirt 10", "item replace entity @s inventory.3 with minecraft:bread 3", "item replace entity @s inventory.6 with minecraft:dirt 20",
                    "item replace entity @s inventory.9 with minecraft:cobblestone 12", "item replace entity @s inventory.14 with minecraft:bread 2", "item replace entity @s inventory.20 with minecraft:dirt 5");
            clearChat();
            say("wisp sort my inventory");
            AutoShot.wait(90);
        }
        shot("wispsmart_18_learned.png", null, 0);
        cmd("tp @s 60.5 -60 0.5");
        AutoShot.wait(200);
        cmd("clear @s", "item replace entity @s inventory.0 with minecraft:dirt 10", "item replace entity @s inventory.3 with minecraft:bread 3", "item replace entity @s inventory.6 with minecraft:dirt 20",
                "item replace entity @s inventory.9 with minecraft:cobblestone 12", "item replace entity @s inventory.14 with minecraft:bread 2", "item replace entity @s inventory.20 with minecraft:dirt 5",
                "tp @s 0.5 -60 0.5 facing 12 -60 0.5");
        clearChat();
        AutoShot.wait(300);
        shot("wispsmart_19_offer.png", null, 0);
        say("yes");
        AutoShot.wait(70);
        shot("wispsmart_20_offer_yes.png", null, 0);
        cmd("data get entity @s Inventory");
        // its body, close up: the Nether Expansion wisp's idle, and what it sheds below
        cmd("time set midnight");
        clearChat();
        AutoShot.wait(200);
        cmd("tp @s 0.5 -60 0.5 0 10");
        AutoShot.step((mc, p) -> {                                         // it floats at their side, so it is seen over their shoulder, in third person
            mc.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_BACK);
            return true;
        });
        for (int i = 0; i < 4; i++) {
            AutoShot.wait(5);
            shot("wispsmart_21_body" + i + ".png", null, 0);
        }
        cmd("time set noon");
        AutoShot.wait(10);
        shot("wispsmart_22_body_day.png", null, 0);
        AutoShot.step((mc, p) -> {
            mc.options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON);
            return true;
        });
    }

    /**
     * Autoshot {@code wisplisten}: a real chat that went wrong, replayed (a swear, then "what can you do", "help", "sort my inventory", "put it back", "sticks are junk",
     * "wait nevermind"), then sorting by theme (enchanted books to the book chest, an ore to the ore chest), "where is the army", a thanks, and a treat (wisplisten_*.png;
     * readings and replies in the log as [wisp] heard / says, inventories and chests as data dumps).
     */
    static void wispListenPlan() {
        AutoShot.wait(100);
        cmd("gamerule doMobSpawning false", "gamerule doDaylightCycle false", "time set noon", "gamemode survival", "effect give @s minecraft:resistance 100000 4 true",
                "kill @e[type=!minecraft:player]", "tp @s 0.5 -60 0.5 facing 12 -60 0.5", "clear @s", "groid wisp reset");
        // their chests: books, ores, dirt (and nothing else of theirs nearby: older tests left storage here)
        cmd("fill -26 -60 -26 26 -57 26 minecraft:air");
        cmd("setblock 4 -60 3 minecraft:chest{Items:[{Slot:0b,id:\"minecraft:enchanted_book\",Count:1b,tag:{StoredEnchantments:[{id:\"minecraft:mending\",lvl:1s}]}},{Slot:1b,id:\"minecraft:enchanted_book\",Count:1b,tag:{StoredEnchantments:[{id:\"minecraft:unbreaking\",lvl:3s}]}}]}",
                "setblock 4 -60 -3 minecraft:chest{Items:[{Slot:0b,id:\"minecraft:iron_ore\",Count:12b},{Slot:1b,id:\"minecraft:gold_ore\",Count:5b},{Slot:2b,id:\"minecraft:coal_ore\",Count:9b},{Slot:3b,id:\"minecraft:diamond_ore\",Count:2b}]}",
                "setblock -4 -60 0 minecraft:chest{Items:[{Slot:0b,id:\"minecraft:dirt\",Count:30b}]}",
                "groid wisp own 4 -60 3", "groid wisp own 4 -60 -3", "groid wisp own -4 -60 0");
        String[][] talk = {{"wisp", "01_wisp"}, {"hey", "02_hey"}, {"fuck you", "03_rude"}, {"what can you do", "04_what"}, {"wisp help", "05_help"}, {"wisp help me", "06_help_me"}};
        for (String[] t : talk) {
            say(t[0]);
            AutoShot.wait(70);
            shot("wisplisten_" + t[1] + ".png", null, 0);
        }
        cmd("item replace entity @s inventory.0 with minecraft:enchanted_book{StoredEnchantments:[{id:\"minecraft:sharpness\",lvl:5s}]}", "item replace entity @s inventory.1 with minecraft:copper_ore 7",
                "item replace entity @s inventory.2 with minecraft:dirt 20", "item replace entity @s inventory.3 with minecraft:bread 4", "item replace entity @s inventory.4 with minecraft:diamond 3");
        clearChat();
        say("Yo wisp, sort my stuff");
        AutoShot.wait(60);
        shot("wisplisten_07_sort.png", null, 0);
        for (int i = 0; i < 4; i++) {
            AutoShot.wait(300);
            cmd("data get entity @s Inventory", "data get block -4 -60 0 Items", "execute if entity @e[type=minecraft:item] run say items-on-ground");
        }
        shot("wisplisten_08_sorted.png", null, 0);
        cmd("data get entity @s Inventory", "data get block 4 -60 3 Items", "data get block 4 -60 -3 Items", "data get block -4 -60 0 Items");
        clearChat();
        say("thanks");
        AutoShot.wait(60);
        clearChat();
        say("wisp get me 10 dirt");
        AutoShot.wait(300);
        cmd("data get entity @s Inventory");
        say("put it back");
        AutoShot.wait(300);
        shot("wisplisten_09_put_back.png", null, 0);
        cmd("data get entity @s Inventory", "data get block -4 -60 0 Items");
        cmd("give @s minecraft:stick 16");
        clearChat();
        say("wisp sticks are junk");
        AutoShot.wait(70);
        shot("wisplisten_10_junk.png", null, 0);
        say("wait nevermind");
        AutoShot.wait(70);
        shot("wisplisten_11_nevermind.png", null, 0);
        say("what is my junk");
        AutoShot.wait(70);
        shot("wisplisten_12_junklist.png", null, 0);
        clearChat();
        say("wisp where is the army");
        AutoShot.wait(80);
        shot("wisplisten_13_army.png", null, 0);
        cmd("item replace entity @s weapon.mainhand with minecraft:cookie 3");
        clearChat();
        say("wisp have a cookie");
        AutoShot.wait(60);
        shot("wisplisten_14_cookie.png", null, 0);
        AutoShot.wait(100);
        shot("wisplisten_15_dance.png", null, 0);
    }

    /**
     * Autoshot {@code wispheart}: its face and entrance when fond and when cold, a dance facing them, thanks asked of a neutral Wisp (every third job), a treat
     * hinted for and given, spam of "I love you" wearing thin, and a gift held up over its head (wispheart_*.png; replies in the log).
     */
    static void wispHeartPlan() {
        AutoShot.wait(100);
        cmd("gamerule doMobSpawning false", "gamerule doDaylightCycle false", "time set noon", "gamemode survival", "effect give @s minecraft:resistance 100000 4 true",
                "kill @e[type=!minecraft:player]", "fill -26 -60 -26 26 -57 26 minecraft:air", "tp @s 0.5 -60 0.5 facing 12 -60 0.5", "clear @s", "groid wisp reset", "groid wisp regard 70");
        cmd("wisp");
        for (int i = 0; i < 4; i++) {
            AutoShot.wait(5);
            shot("wispheart_01_fond_arrive" + i + ".png", null, 0);
        }
        AutoShot.wait(60);
        shot("wispheart_02_fond_face.png", null, 0);
        say("wisp go away");
        AutoShot.wait(120);
        cmd("groid wisp regard -50");
        say("wisp come back");
        for (int i = 0; i < 4; i++) {
            AutoShot.wait(6);
            shot("wispheart_03_cold_arrive" + i + ".png", null, 0);
        }
        AutoShot.wait(60);
        shot("wispheart_04_cold_face.png", null, 0);
        cmd("groid wisp regard 0");
        AutoShot.wait(60);
        say("wisp dance");
        AutoShot.wait(50);
        shot("wispheart_05_dance.png", null, 0);
        AutoShot.wait(120);
        // thanks: a neutral Wisp lets two go; the third unthanked job it mentions. Then one thanked.
        for (int i = 0; i < 4; i++) {
            say("wisp where is my bed");
            AutoShot.wait(20 * 6);
        }
        shot("wispheart_06_no_thanks.png", null, 0);
        say("thank you");
        AutoShot.wait(50);
        shot("wispheart_07_thanked.png", null, 0);
        // spam
        for (int i = 0; i < 5; i++) {
            say("wisp i love you");
            AutoShot.wait(30);
        }
        shot("wispheart_08_love_spam.png", null, 0);
        // a treat, held up over its head
        cmd("item replace entity @s weapon.mainhand with minecraft:cookie 3");
        say("wisp have a cookie");
        AutoShot.wait(30);
        shot("wispheart_09_cookie.png", null, 0);
    }

    /**
     * Autoshot {@code wispsmart2}: what's around (one kind, a boss, a threat report), junk (dropped from the inventory, then left on the ground when walked
     * over), what it can't know yet (the Obliterator before the End), /wisp spot, an alarm (a creeper), new dances, and a bored fidget (wispsmart2_*.png).
     */
    static void wispSmart2Plan() {
        AutoShot.wait(100);
        cmd("gamerule doMobSpawning false", "gamerule doDaylightCycle false", "time set noon", "gamemode survival", "effect give @s minecraft:resistance 100000 4 true",
                "kill @e[type=!minecraft:player]", "tp @s 0.5 -60 0.5 facing 12 -60 0.5", "clear @s", "groid wisp reset", "wisp");
        AutoShot.wait(150);
        cmd("summon minecraft:zombie 10 -60 4 {NoAI:1b}", "summon minecraft:zombie 12 -60 -3 {NoAI:1b}", "summon minecraft:skeleton -8 -60 6 {NoAI:1b}", "summon mutantmonsters:mutant_skeleton -12 -60 -6 {NoAI:1b}");
        AutoShot.wait(20);
        String[][] talk = {{"wisp is there a zombie around", "01_zombie"}, {"wisp any mutant skeletons?", "02_mutant"}, {"wisp how many zombies are near me", "03_count"},
                {"wisp what mobs are around", "04_all"}, {"wisp any creepers nearby", "05_none"}};
        for (String[] t : talk) {
            clearChat();
            say(t[0]);
            AutoShot.wait(80);
            shot("wispsmart2_" + t[1] + ".png", null, 0);
        }
        cmd("summon minecraft:wither 20 -57 0.5 {NoAI:1b,Invul:1000}");
        AutoShot.wait(20);
        clearChat();
        say("wisp is the wither around");
        AutoShot.wait(80);
        shot("wispsmart2_06_boss.png", null, 0);
        clearChat();
        say("wisp threat report");
        AutoShot.wait(80);
        shot("wispsmart2_07_threats.png", null, 0);
        cmd("kill @e[type=!minecraft:player,type=!groidcinematics:wisp]");
        // junk: dropped from the inventory, then not picked up off the ground
        cmd("clear @s", "give @s minecraft:rotten_flesh 12", "give @s minecraft:bread 3");
        AutoShot.wait(10);
        clearChat();
        say("wisp stop collecting rotten flesh");
        AutoShot.wait(80);
        shot("wispsmart2_08_junk.png", null, 0);
        cmd("data get entity @s Inventory");
        cmd("summon minecraft:item ~ ~ ~ {Item:{id:\"minecraft:rotten_flesh\",Count:5b},PickupDelay:0s}", "summon minecraft:item ~ ~ ~ {Item:{id:\"minecraft:bone\",Count:2b},PickupDelay:0s}");
        AutoShot.wait(40);
        cmd("data get entity @s Inventory", "execute if entity @e[type=minecraft:item,distance=..3] run say junk-still-on-ground");
        clearChat();
        say("wisp whats my junk list");
        AutoShot.wait(70);
        shot("wispsmart2_09_junklist.png", null, 0);
        clearChat();
        say("wisp rotten flesh isnt junk anymore");
        AutoShot.wait(60);
        shot("wispsmart2_10_unjunk.png", null, 0);
        // what it can't know yet
        clearChat();
        say("wisp whats the obliterator");
        AutoShot.wait(70);
        shot("wispsmart2_11_obliterator.png", null, 0);
        // its own spot, and an alarm
        cmd("wisp spot right", "wisp spot height 0.4");
        AutoShot.wait(60);
        shot("wispsmart2_12_spot.png", null, 0);
        cmd("wisp spot reset", "kill @e[type=minecraft:item]");
        clearChat();
        cmd("summon minecraft:creeper ^ ^ ^3 {NoAI:1b}");
        AutoShot.wait(30);
        for (int i = 0; i < 3; i++) {
            AutoShot.wait(4);
            shot("wispsmart2_13_alarm" + i + ".png", null, 0);
        }
        cmd("kill @e[type=minecraft:creeper]");
        AutoShot.wait(120);
        // new dances, and a bored fidget seen from behind
        clearChat();
        say("wisp do the disco");
        AutoShot.wait(60);
        shot("wispsmart2_14_disco.png", null, 0);
        AutoShot.wait(140);
        clearChat();
        say("wisp juggle");
        AutoShot.wait(70);
        shot("wispsmart2_15_juggle.png", null, 0);
        AutoShot.wait(150);
        AutoShot.step((mc, p) -> {
            mc.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_BACK);
            return true;
        });
        cmd("time set midnight");
        AutoShot.wait(20 * 100);                                           // bored: a fidget comes within 35-95 s of quiet
        shot("wispsmart2_16_idle.png", null, 0);
        AutoShot.step((mc, p) -> {
            mc.options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON);
            return true;
        });
    }

    private static void clearChat() {
        AutoShot.step((mc, p) -> {
            mc.gui.getChat().clearMessages(false);
            return true;
        });
    }

    /**
     * Autoshot {@code wispcontext}: corrections read against what came before ("I like you purple" / "no wait I mean blue", "actually green", "change back",
     * "make that 2"), a colour said in words the phrasebook lacks, and a sentence only the brain can place (wispcontext_*.png; its colour is printed to chat).
     */
    static void wispContextPlan() {
        AutoShot.wait(100);
        cmd("gamerule doMobSpawning false", "gamerule doDaylightCycle false", "time set noon", "gamemode survival", "effect give @s minecraft:resistance 100000 4 true",
                "kill @e[type=!minecraft:player]", "tp @s 0.5 -60 0.5 facing 12 -60 12", "groid wisp reset", "wisp", "wisp brain");
        AutoShot.wait(150);
        String[][] talk = {{"wisp I like you purple", "01_purple"}, {"no wait I mean blue", "02_blue"}, {"wisp turn red", "03_red"}, {"actually green", "04_green"},
                {"hmm what about white", "05_white"}, {"change back", "06_back"}, {"not green, yellow", "07_yellow"}, {"wisp could you glow a bit more purple", "08_glow_purple"}};
        for (String[] t : talk) {
            say(t[0]);
            AutoShot.wait(50);
            shot("wispcontext_" + t[1] + ".png", null, 0);
            cmd("data get entity @s ForgeData.GroidWispColor");
            AutoShot.wait(30);
        }
        cmd("setblock 4 -60 -4 minecraft:air", "setblock 4 -60 -4 minecraft:barrel{Items:[{Slot:0b,id:\"minecraft:diamond\",Count:20b}]}", "groid wisp own 4 -60 -4", "clear @s");
        AutoShot.wait(20);
        say("wisp bring me 5 diamonds");
        AutoShot.wait(10);
        say("make that 2");
        AutoShot.wait(40);
        shot("wispcontext_09_make_that_2.png", null, 0);
        AutoShot.wait(260);
        cmd("clear @s minecraft:diamond 0");
        AutoShot.wait(30);
        shot("wispcontext_10_count.png", null, 0);
        say("wisp is anything trying to kill me");                     // nothing in the phrasebook: the brain's reading, asked about or acted on
        AutoShot.wait(60);
        shot("wispcontext_11_brain.png", null, 0);
        say("yes");
        AutoShot.wait(60);
        shot("wispcontext_12_yes.png", null, 0);
        say("wisp put all my junk in the chests");                      // drastic: only ever asked about
        AutoShot.wait(60);
        shot("wispcontext_13_ask.png", null, 0);
        say("no");
        AutoShot.wait(80);
    }

    /** Autoshot {@code wisptalk}: it is talked to in plain chat (no command): a mob check, a fetch, a glow, "what is that", leaving and coming back, the banter of two wisps (wisptalk_*.png, wisp_test world). */
    static void wispTalkPlan() {
        AutoShot.wait(100);
        cmd("gamerule doMobSpawning false", "gamerule doDaylightCycle false", "time set midnight", "gamemode survival", "effect give @s minecraft:resistance 100000 4 true",
                "kill @e[type=!minecraft:player]", "tp @s 0.5 -60 0.5 facing 12 -60 12", "groid helvar heat 52", "wisp");
        AutoShot.wait(150);
        say("wisp is there a creeper near me");
        AutoShot.wait(60);
        shot("wisptalk_1_no.png", null, 0);
        cmd("summon minecraft:creeper 12 -60 12 {NoAI:1b}", "summon minecraft:zombie 9 -60 -9 {NoAI:1b}");
        AutoShot.wait(80);
        say("wisp any creepers around?");
        AutoShot.wait(60);
        shot("wisptalk_2_yes.png", null, 0);
        cmd("execute anchored eyes run tp @s 0.5 -60 0.5 facing entity @e[type=minecraft:creeper,limit=1] eyes");
        AutoShot.wait(50);
        say("wisp what is that");
        AutoShot.wait(60);
        shot("wisptalk_3_that.png", null, 0);
        say("wisp ping that");
        AutoShot.wait(60);
        shot("wisptalk_4_ping.png", null, 0);
        cmd("summon minecraft:item 10 -59 0 {Item:{id:\"minecraft:diamond\",Count:3b}}");
        AutoShot.wait(40);
        say("wisp grab that");
        for (int i = 0; i < 4; i++) { AutoShot.wait(30); shot("wisptalk_5_fetch" + i + ".png", null, 0); }
        AutoShot.wait(60);
        cmd("data get entity @s Inventory");
        AutoShot.wait(20);
        shot("wisptalk_6_got.png", null, 0);
        say("wisp make me glow");
        AutoShot.wait(70);
        cmd("data get entity @s ActiveEffects", "team list groid_wisp");
        AutoShot.wait(20);
        shot("wisptalk_7_glow.png", null, 0);
        say("wisp make me glow");
        AutoShot.wait(60);
        shot("wisptalk_8_glow_cd.png", null, 0);
        say("wisp heal me");
        AutoShot.wait(60);
        shot("wisptalk_9_heal.png", null, 0);
        cmd("tp @s 0.5 -60 0.5 facing 12 -60 12");
        cmd("effect clear @s", "kill @e[type=!minecraft:player,type=!groidcinematics:wisp]");
        AutoShot.wait(20 * 32);
        cmd("groid wisp banter");
        AutoShot.wait(100);
        shot("wisptalk_10_banter1.png", null, 0);
        AutoShot.wait(200);
        shot("wisptalk_11_banter2.png", null, 0);
        AutoShot.wait(200);
        shot("wisptalk_12_banter3.png", null, 0);
        // storage: a barrel it may not touch (not theirs), then theirs; a chest nobody has looted; and gathering off the ground
        cmd("setblock 4 -60 -4 minecraft:barrel{Items:[{Slot:0b,id:\"minecraft:cooked_beef\",Count:12b},{Slot:1b,id:\"minecraft:diamond_sword\",Count:1b}]}",
                "setblock 6 -60 5 minecraft:chest{Items:[{Slot:0b,id:\"minecraft:golden_apple\",Count:2b}],LootTable:\"minecraft:chests/simple_dungeon\"}", "kill @e[type=minecraft:zombie]");
        say("wisp grab my cooked beef");
        AutoShot.wait(60);
        shot("wisptalk_20_notmine.png", null, 0);
        cmd("groid wisp own 4 -60 -4", "groid wisp own 6 -60 5");
        say("wisp get my cooked beef from the barrel");
        for (int i = 0; i < 6; i++) { AutoShot.wait(40); shot("wisptalk_21_barrel" + i + ".png", null, 0); }
        AutoShot.wait(60);
        say("wisp get my golden apple");
        AutoShot.wait(60);
        shot("wisptalk_22_unlooted.png", null, 0);
        say("wisp get my sword");
        AutoShot.wait(60);
        shot("wisptalk_23_sword.png", null, 0);
        cmd("summon minecraft:item 7 -59 2 {Item:{id:\"minecraft:gold_nugget\",Count:5b}}", "summon minecraft:item 9 -59 -3 {Item:{id:\"minecraft:gold_nugget\",Count:7b}}", "summon minecraft:item 5 -59 6 {Item:{id:\"minecraft:gold_nugget\",Count:3b}}");
        AutoShot.wait(30);
        say("wisp can you help me pick up gold nuggets for a while");
        AutoShot.wait(60);
        shot("wisptalk_24_gather0.png", null, 0);
        AutoShot.wait(400);
        cmd("data get entity @s Inventory");
        AutoShot.wait(20);
        shot("wisptalk_25_gathered.png", null, 0);
        // trouble: shouted, then slang, then what it knows of them
        cmd("damage @s 15 minecraft:generic");
        AutoShot.wait(10);
        say("WISP!!!");
        AutoShot.wait(70);
        shot("wisptalk_26_shout.png", null, 0);
        cmd("groid wisp grave");
        say("wisp where did I die last");
        AutoShot.wait(80);
        shot("wisptalk_27_grave.png", null, 0);
        AutoShot.wait(200);
        say("wisp how am i doing");
        AutoShot.wait(70);
        shot("wisptalk_28_stats.png", null, 0);
        say("wisp where am i");
        AutoShot.wait(70);
        shot("wisptalk_29_where.png", null, 0);
        say("wisp how many times have I died");
        AutoShot.wait(70);
        shot("wisptalk_30_deaths.png", null, 0);
        say("see ya wisp");
        AutoShot.wait(140);
        shot("wisptalk_31_seeya.png", null, 0);
        say("shut up wisp");
        AutoShot.wait(140);
        shot("wisptalk_13_gone.png", null, 0);
        cmd("groid wisp call standard");                          // not urgent: nothing comes
        AutoShot.wait(80);
        shot("wisptalk_14_nothing.png", null, 0);
        say("wisp, come back");
        AutoShot.wait(110);
        shot("wisptalk_15_back.png", null, 0);
        say("wisp status");
        AutoShot.wait(70);
        shot("wisptalk_16_status.png", null, 0);
        say("leave wisp");
        AutoShot.wait(140);
        shot("wisptalk_17_left.png", null, 0);
    }

    /** Autoshot {@code wisptalk2}: the second round of talk: slang, a fetch of several things from a barrel, "which one?", collecting drops, places it remembers, a cure, and leaving that is not forever (wisptalk2_*.png). */
    static void wispTalk2Plan() {
        AutoShot.wait(100);
        cmd("gamerule doMobSpawning false", "gamerule doDaylightCycle false", "time set midnight", "gamemode survival", "effect give @s minecraft:resistance 100000 4 true",
                "kill @e[type=!minecraft:player]", "tp @s 0.5 -60 0.5 facing 12 -60 12", "wisp");
        AutoShot.wait(150);
        say("AYO WISP");
        AutoShot.wait(70);
        shot("wisptalk2_01_ayo.png", null, 0);
        say("lol");
        AutoShot.wait(60);
        say("wisp do you sleep");
        AutoShot.wait(70);
        shot("wisptalk2_02_chat.png", null, 0);
        // several things out of a barrel at once, no rest between
        cmd("setblock 4 -60 -4 minecraft:air", "setblock 4 -60 -4 minecraft:barrel{Items:[{Slot:0b,id:\"minecraft:diamond\",Count:10b},{Slot:1b,id:\"minecraft:nether_star\",Count:1b},{Slot:2b,id:\"minecraft:netherite_helmet\",Count:1b},{Slot:3b,id:\"minecraft:iron_sword\",Count:1b},{Slot:4b,id:\"minecraft:diamond_sword\",Count:1b}]}",
                "groid wisp own 4 -60 -4", "clear @s");
        AutoShot.wait(20);
        say("wisp grab em 6 diamonds, 1 nether star, and a netherite helmet");
        AutoShot.wait(60);
        shot("wisptalk2_03_order.png", null, 0);
        for (int i = 0; i < 6; i++) { AutoShot.wait(50); shot("wisptalk2_04_trip" + i + ".png", null, 0); }
        cmd("data get entity @s Inventory");
        AutoShot.wait(30);
        shot("wisptalk2_05_got.png", null, 0);
        say("wisp get 2 diamonds");                           // straight away again: no rest needed
        AutoShot.wait(60);
        shot("wisptalk2_06_again.png", null, 0);
        AutoShot.wait(200);
        say("wisp get my sword");
        AutoShot.wait(60);
        shot("wisptalk2_07_which.png", null, 0);
        say("the diamond one");
        AutoShot.wait(60);
        shot("wisptalk2_08_diamond.png", null, 0);
        AutoShot.wait(220);
        cmd("data get entity @s Inventory");
        AutoShot.wait(30);
        shot("wisptalk2_09_inv.png", null, 0);
        // drops: it works out what is meant
        cmd("summon minecraft:item 7 -59 2 {Item:{id:\"minecraft:rotten_flesh\",Count:5b}}", "summon minecraft:item 8 -59 2 {Item:{id:\"minecraft:bone\",Count:3b}}", "summon minecraft:item 5 -59 6 {Item:{id:\"minecraft:arrow\",Count:4b}}");
        AutoShot.wait(30);
        say("wisp grab these drops");
        AutoShot.wait(60);
        shot("wisptalk2_10_collect0.png", null, 0);
        AutoShot.wait(500);
        cmd("data get entity @s Inventory");
        AutoShot.wait(30);
        shot("wisptalk2_11_collected.png", null, 0);
        // places
        say("wisp remember this spot as camp");
        AutoShot.wait(70);
        shot("wisptalk2_12_remember.png", null, 0);
        cmd("tp @s 60.5 -60 40.5");
        AutoShot.wait(40);
        say("wisp where is camp");
        AutoShot.wait(80);
        shot("wisptalk2_13_where.png", null, 0);
        say("wisp what places do you remember");
        AutoShot.wait(80);
        shot("wisptalk2_14_list.png", null, 0);
        // cure
        cmd("effect give @s minecraft:poison 30 0 true");
        AutoShot.wait(20);
        say("wisp cure me");
        AutoShot.wait(100);
        cmd("data get entity @s ActiveEffects");
        AutoShot.wait(30);
        shot("wisptalk2_15_cure.png", null, 0);
        // on its own, while it is out: it cleans a poisoning without being asked, and patches them up when hurt
        cmd("effect give @s minecraft:poison 20 0 true");
        AutoShot.wait(120);
        cmd("data get entity @s ActiveEffects");
        AutoShot.wait(30);
        shot("wisptalk2_15b_auto_cure.png", null, 0);
        cmd("effect clear @s", "effect give @s minecraft:instant_health 1 10 true", "damage @s 11 minecraft:generic");
        AutoShot.wait(100);
        shot("wisptalk2_15c_auto_mend.png", null, 0);
        // leaving is not forever: it goes, stays gone, comes for a warning, and its mood is unchanged
        cmd("effect give @s minecraft:instant_health 1 10 true");
        AutoShot.wait(40);
        say("leave wisp");
        for (int i = 0; i < 8; i++) { AutoShot.wait(25); shot("wisptalk2_16_left" + i + ".png", null, 0); }
        AutoShot.wait(100);
        cmd("groid wisp call host");
        AutoShot.wait(110);
        shot("wisptalk2_17_warned.png", null, 0);
        say("leave wisp");
        AutoShot.wait(100);
        say("get my sword");                                  // asleep: no answer
        AutoShot.wait(80);
        shot("wisptalk2_17b_asleep.png", null, 0);
        say("wisp status");
        AutoShot.wait(70);
        shot("wisptalk2_18_status.png", null, 0);
    }

    /**
     * Autoshot {@code wispminiboss}: the world-aware scan, asked of the Wisp in chat (wispminiboss_*.png; each reading and reply is logged as
     * "[wisp] heard ... / says ..."). With none in range it says so off the pack's list; with several modded minibosses about it names the nearest
     * few with distance and compass and adds the pack's own record of the closest; the full-boss list is kept apart from the minibosses; the
     * miniboss roster count is read per player; a bare follow-up ("can you list them all") gets the whole list; and a misspelling ("whayts up") is
     * read as what was meant. World {@code wisp_test}, flat.
     */
    static void wispMinibossPlan() {
        AutoShot.wait(100);
        cmd("gamerule doMobSpawning false", "gamerule doDaylightCycle false", "time set midnight", "gamemode survival",
                "effect give @s minecraft:resistance 100000 4 true", "kill @e[type=!minecraft:player]",
                "tp @s 0.5 -60 0.5 facing 30 -60 30", "groid helvar heat 52", "wisp");
        AutoShot.wait(150);
        say("wisp where is the nearest miniboss near me");          // the pack's list: nothing in range yet
        AutoShot.wait(80);
        shot("wispminiboss_1_none.png", null, 0);
        cmd("summon cataclysm:amethyst_crab 12 -60 8 {NoAI:1b}",
                "summon cataclysm:kobolediator 22 -60 -14 {NoAI:1b}",
                "summon cataclysm:wadjet 34 -60 26 {NoAI:1b}",
                "summon minecraft:wither 40 -58 40 {NoAI:1b,Invulnerable:1b}");
        AutoShot.wait(80);
        say("wisp where are the nearest minibosses");               // up to three, with how far and which way
        AutoShot.wait(80);
        shot("wispminiboss_2_three.png", null, 0);
        say("wisp any minibosses in the area");
        AutoShot.wait(80);
        shot("wispminiboss_3_any.png", null, 0);
        say("wisp where are the nearest bosses");                   // the minibosses are not bosses: only the wither is
        AutoShot.wait(80);
        shot("wispminiboss_4_boss.png", null, 0);
        cmd("wisp resync");                                          // force the one-time merge from the pack's export, for the test world
        AutoShot.wait(20);
        say("wisp which minibosses are left");                       // the roster, per player (backfilled from the pack's own boss_kills.json export)
        AutoShot.wait(80);
        shot("wispminiboss_5_left.png", null, 0);
        say("wisp how many minibosses have we beaten");
        AutoShot.wait(80);
        shot("wispminiboss_6_killed.png", null, 0);
        say("can you list them all");                                // a follow-up with no name: the count's own list, whole, to their chat
        AutoShot.wait(80);
        shot("wispminiboss_7_list.png", null, 0);
        say("whayts up");                                            // a slip of the fingers: it reads it as "what's up"
        AutoShot.wait(80);
        shot("wispminiboss_8_typo.png", null, 0);
        cmd("wisp trace 10");                                        // the dev trace: what it read each message as, and what it said
        AutoShot.wait(30);
        shot("wispminiboss_9_trace.png", null, 0);
        cmd("kill @e[type=!minecraft:player]");
        AutoShot.wait(40);
    }

    /**
     * Autoshot {@code wispbattle} (wispbattle_*.png, wisp_test world): battle mode, done for real. A hostile close by makes the Wisp take it up on its
     * own (war face, the nearest one marked and called every few seconds, a line of banter between calls); it quick-swaps a named thing into the player's
     * hand; it answers where the blows have been coming from; it warns that a buff is nearly out; and it stands down when told. Every reading and reply
     * lands in the log as [wisp] tells.
     */
    static void wispBattlePlan() {
        AutoShot.wait(100);
        cmd("gamerule doMobSpawning false", "gamerule doDaylightCycle false", "time set midnight", "gamemode survival",
                "effect give @s minecraft:resistance 100000 0 true", "effect give @s minecraft:regeneration 100000 4 true", "kill @e[type=!minecraft:player]", "tp @s 0.5 -60 0.5 facing 12 -60 0.5",
                "clear @s", "groid wisp reset", "wisp");
        AutoShot.wait(160);
        clearChat();

        // a crowd stands around them, but they have not joined in: it stays a lantern (no auto-engage without a real fight)
        cmd("summon minecraft:zombie 4 -60 3 {NoAI:1b,PersistenceRequired:1b,Tags:[\"autoshot_foe\"]}",
                "summon minecraft:zombie -4 -60 3 {NoAI:1b,PersistenceRequired:1b,Tags:[\"autoshot_foe\"]}",
                "summon minecraft:zombie 3 -60 -4 {NoAI:1b,PersistenceRequired:1b,Tags:[\"autoshot_foe\"]}",
                "summon minecraft:zombie -3 -60 -4 {NoAI:1b,PersistenceRequired:1b,Tags:[\"autoshot_foe\"]}",
                "summon minecraft:zombie 4 -60 -2 {NoAI:1b,PersistenceRequired:1b,Tags:[\"autoshot_foe\"]}",
                "summon minecraft:zombie -4 -60 1 {NoAI:1b,PersistenceRequired:1b,Tags:[\"autoshot_foe\"]}",
                "summon minecraft:zombie 1 -60 4 {NoAI:1b,PersistenceRequired:1b,Tags:[\"autoshot_foe\"]}",
                "summon minecraft:zombie -2 -60 4 {NoAI:1b,PersistenceRequired:1b,Tags:[\"autoshot_foe\"]}",
                "summon minecraft:zombie 3 -60 2 {NoAI:1b,PersistenceRequired:1b,Tags:[\"autoshot_foe\"]}",
                "summon minecraft:zombie -3 -60 2 {NoAI:1b,PersistenceRequired:1b,Tags:[\"autoshot_foe\"]}");
        AutoShot.wait(60);
        shot("wispbattle_00_bystander.png", null, 0);

        // now they are in it -- a blow traded with a whole crowd -- and it takes battle mode up on its own
        cmd("damage @e[type=minecraft:zombie,limit=1,sort=nearest] 1 minecraft:player_attack by @s");
        AutoShot.wait(50);
        shot("wispbattle_01_auto_engage.png", null, 0);
        AutoShot.wait(120);                                    // past the first threat call (every 5 s)
        shot("wispbattle_02_threat_call.png", null, 0);
        cmd("tp @s 0.5 -60 0.5 facing entity @e[type=minecraft:zombie,limit=1] eyes");
        AutoShot.wait(30);
        shot("wispbattle_03_war_face.png", null, 0);
        for (int i = 0; i < 5; i++) {                          // the fight goes on (a blow every 5 s) past a banter line (every 24 s); a crowd that is merely there would not hold it
            AutoShot.wait(100);
            cmd("damage @e[type=minecraft:zombie,limit=1,sort=nearest] 1 minecraft:player_attack by @s");
        }
        AutoShot.wait(100);
        shot("wispbattle_04_banter.png", null, 0);
        cmd("kill @e[type=minecraft:zombie]");
        AutoShot.wait(320);                                    // the quiet holds 8 s + 4 s: it relaxes by itself
        shot("wispbattle_05_relax.png", null, 0);

        // asked to, with two of them about
        clearChat();
        say("wisp battlemode");
        AutoShot.wait(40);
        shot("wispbattle_06_manual_on.png", null, 0);
        cmd("summon minecraft:zombie 4 -60 3 {NoAI:1b,PersistenceRequired:1b,Tags:[\"autoshot_foe\"]}",
                "summon minecraft:skeleton -4 -60 3 {NoAI:1b,PersistenceRequired:1b,Tags:[\"autoshot_foe\"]}");
        AutoShot.wait(130);
        shot("wispbattle_07_calls.png", null, 0);

        // slips of its name and terse calls: "battel mood off" is battle mode off; "heel" / "mock that" in battle are heal and mark
        clearChat();
        say("wisp battel mood off");
        AutoShot.wait(40);
        shot("wispbattle_06b_slip_off.png", null, 0);
        say("wisp bottle mode");
        AutoShot.wait(40);
        shot("wispbattle_06c_slip_on.png", null, 0);
        clearChat();
        cmd("effect give @s minecraft:instant_damage 1 1 true", "tp @s 0.5 -60 0.5 facing entity @e[type=minecraft:zombie,limit=1] eyes");
        say("heel");
        AutoShot.wait(40);
        shot("wispbattle_06d_heal.png", null, 0);
        say("mock that");
        AutoShot.wait(40);
        shot("wispbattle_06e_mark.png", null, 0);

        // a lookout, not a porter: chores are turned down while the war face is on (the reply says so; no sort/fetch starts)
        clearChat();
        say("wisp sort my stuff");
        AutoShot.wait(40);
        shot("wispbattle_07b_refuse_sort.png", null, 0);
        clearChat();
        say("wisp bring me my sword");
        AutoShot.wait(40);
        shot("wispbattle_07c_refuse_fetch.png", null, 0);

        // quick-swap: a named thing into the hand -- and it only ever trades places, so every count comes back the same
        clearChat();
        cmd("clear @s", "item replace entity @s hotbar.0 with minecraft:bread 5", "item replace entity @s hotbar.4 with minecraft:iron_sword",
                "item replace entity @s inventory.12 with minecraft:ender_pearl 16");
        AutoShot.wait(20);
        say("wisp switch to my sword");
        AutoShot.wait(40);
        shot("wispbattle_08_swap_sword.png", null, 0);
        swapCheck("after sword", 5, 1, 16, net.minecraft.world.item.Items.IRON_SWORD);
        clearChat();
        say("wisp enderpearl");
        AutoShot.wait(40);
        shot("wispbattle_09_swap_pearl.png", null, 0);
        swapCheck("after pearl", 5, 1, 16, net.minecraft.world.item.Items.ENDER_PEARL);
        clearChat();
        say("wisp totem");
        AutoShot.wait(40);
        shot("wispbattle_10_swap_none.png", null, 0);

        // a totem goes to the off hand, traded in place: nothing spent, and the off-hand thing takes its slot
        clearChat();
        cmd("clear @s", "item replace entity @s hotbar.0 with minecraft:bread 5", "item replace entity @s hotbar.4 with minecraft:iron_sword",
                "item replace entity @s inventory.12 with minecraft:totem_of_undying");
        AutoShot.wait(20);
        say("wisp totem");
        AutoShot.wait(40);
        shot("wispbattle_10e_swap_totem.png", null, 0);
        swapCheckTotem("after totem", 5, 1, 1);

        // a wound is not enough: with a totem in the pack and battle mode on, it stays put until the blow would actually kill them
        clearChat();
        cmd("clear @s", "item replace entity @s hotbar.0 with minecraft:iron_sword",
                "item replace entity @s inventory.12 with minecraft:totem_of_undying 2", "effect clear @s",
                "effect give @s minecraft:instant_health 1 10 true");
        AutoShot.wait(20);
        cmd("damage @s 17 minecraft:mob_attack by @e[type=minecraft:zombie,limit=1,sort=nearest]");
        AutoShot.wait(20);
        autoSaveCheck("wounded, not lethal", 2);
        // ...and a killing blow fires it: spent from the pack where it sat, hands untouched, no swap and no word from them -- and they live
        cmd("damage @s 40 minecraft:mob_attack by @e[type=minecraft:zombie,limit=1,sort=nearest]");
        AutoShot.wait(10);
        shot("wispbattle_10h_totem_activated.png", null, 0);
        AutoShot.wait(30);
        shot("wispbattle_10f_saved.png", null, 0);
        autoSaveCheck("after auto-save", 1);
        aliveCheck("after lethal blow", 1);
        cmd("effect give @s minecraft:resistance 100000 0 true", "effect give @s minecraft:regeneration 100000 4 true");
        AutoShot.wait(10);
        // a bare thanks while the fight is still on only deflects: no job owed mid-fight, and the debt behind it waits
        clearChat();
        say("thanks");
        AutoShot.wait(40);
        shot("wispbattle_10g_battle_thanks_owed.png", null, 0);
        // stand it down and let the fight lapse: now a bare thanks must ask what for -- and the debt still waits
        clearChat();
        say("wisp battlemode off");
        AutoShot.wait(20 * 20);
        clearChat();
        say("thanks");
        AutoShot.wait(40);
        shot("wispbattle_10g_saved_what.png", null, 0);
        // naming the save is the thanks it was waiting for
        clearChat();
        say("thanks for saving my life");
        AutoShot.wait(40);
        shot("wispbattle_10i_saved_thanked.png", null, 0);
        clearChat();
        say("wisp battlemode");                                        // back to the job for the swaps below
        AutoShot.wait(40);

        // "sword" also reaches for a scythe (any hand weapon): proving the alias, and the counts still come back the same
        clearChat();
        cmd("clear @s", "item replace entity @s hotbar.0 with minecraft:bread 5",
                "item replace entity @s hotbar.4 with minecraft:iron_hoe{display:{Name:'{\"text\":\"Rusty Scythe\"}'}}",
                "item replace entity @s inventory.12 with minecraft:ender_pearl 16");
        AutoShot.wait(20);
        say("wisp sword");
        AutoShot.wait(40);
        shot("wispbattle_10b_swap_scythe.png", null, 0);
        swapCheckScythe("after sword->scythe", 5, 16);

        // in battle no name is needed: a bare "food" is taken as meant for it
        clearChat();
        cmd("clear @s", "item replace entity @s hotbar.0 with minecraft:iron_sword",
                "item replace entity @s hotbar.4 with minecraft:cooked_beef 8",
                "item replace entity @s inventory.12 with minecraft:ender_pearl 16");
        AutoShot.wait(20);
        say("food");
        AutoShot.wait(40);
        shot("wispbattle_10c_bare_food.png", null, 0);
        swapCheckBare("after bare food", 1, 8, 16, net.minecraft.world.item.Items.COOKED_BEEF);

        // a thank-you in battle: taken kindly, then back to the job
        clearChat();
        say("thanks");
        AutoShot.wait(40);
        shot("wispbattle_10d_battle_thanks.png", null, 0);

        // blows taken, and where they came from
        clearChat();
        cmd("damage @s 7 minecraft:mob_attack by @e[type=minecraft:zombie,limit=1,sort=nearest]",
                "damage @s 6 minecraft:mob_attack by @e[type=minecraft:skeleton,limit=1,sort=nearest]",
                "damage @s 5 minecraft:fall");
        AutoShot.wait(30);
        say("wisp what's been hitting me");
        AutoShot.wait(50);
        shot("wispbattle_11_wounds.png", null, 0);

        // a buff nearly out
        clearChat();
        cmd("effect give @s minecraft:speed 25 0 true");
        AutoShot.wait(240);
        shot("wispbattle_12_buff_fading.png", null, 0);

        // told to stand down, and asked how it stands
        clearChat();
        say("wisp battlemode off");
        AutoShot.wait(40);
        shot("wispbattle_13_off.png", null, 0);
        clearChat();
        say("wisp is battle mode on");
        AutoShot.wait(40);
        shot("wispbattle_14_status_off.png", null, 0);
        cmd("kill @e[type=minecraft:zombie]", "kill @e[type=minecraft:skeleton]");
        AutoShot.wait(20);
        clearChat();
        say("wisp battle status");
        AutoShot.wait(40);
        shot("wispbattle_15_status.png", null, 0);
        // and back on, then the other way off ("stand down" is the Wisp's own stop)
        clearChat();
        say("wisp battlemode");
        AutoShot.wait(40);
        shot("wispbattle_16_on_again.png", null, 0);
        clearChat();
        say("wisp stand down");
        AutoShot.wait(40);
        shot("wispbattle_17_stand_down.png", null, 0);

        // declared by hand with nothing about, it does not latch: after the quiet it stands itself down again
        clearChat();
        say("wisp battlemode");
        AutoShot.wait(40);
        shot("wispbattle_17b_manual_on_empty.png", null, 0);
        AutoShot.wait(20 * 70);                                                // past the minute it holds a quiet ready-up
        clearChat();
        say("wisp is battle mode on");
        AutoShot.wait(40);
        shot("wispbattle_17c_manual_auto_off.png", null, 0);

        // auto battle mode off: it takes itself out, and a crowd with blows traded will not bring the war face back -- but it asks
        clearChat();
        say("wisp battlemode");                                               // clears the stand-down hold
        AutoShot.wait(20);
        say("wisp stop auto battle mode");
        AutoShot.wait(30);
        shot("wispbattle_18_auto_off.png", null, 0);
        cmd("summon minecraft:zombie 4 -60 3 {NoAI:1b,PersistenceRequired:1b,Tags:[\"autoshot_foe\"]}",
                "summon minecraft:zombie -4 -60 3 {NoAI:1b,PersistenceRequired:1b,Tags:[\"autoshot_foe\"]}",
                "summon minecraft:zombie 3 -60 -4 {NoAI:1b,PersistenceRequired:1b,Tags:[\"autoshot_foe\"]}",
                "summon minecraft:zombie -3 -60 -4 {NoAI:1b,PersistenceRequired:1b,Tags:[\"autoshot_foe\"]}",
                "summon minecraft:zombie 4 -60 -2 {NoAI:1b,PersistenceRequired:1b,Tags:[\"autoshot_foe\"]}",
                "summon minecraft:zombie -4 -60 1 {NoAI:1b,PersistenceRequired:1b,Tags:[\"autoshot_foe\"]}",
                "summon minecraft:zombie 1 -60 4 {NoAI:1b,PersistenceRequired:1b,Tags:[\"autoshot_foe\"]}",
                "summon minecraft:zombie -2 -60 4 {NoAI:1b,PersistenceRequired:1b,Tags:[\"autoshot_foe\"]}",
                "summon minecraft:zombie 3 -60 2 {NoAI:1b,PersistenceRequired:1b,Tags:[\"autoshot_foe\"]}",
                "summon minecraft:zombie -3 -60 2 {NoAI:1b,PersistenceRequired:1b,Tags:[\"autoshot_foe\"]}");
        AutoShot.wait(50);
        shot("wispbattle_19_auto_off_no_engage.png", null, 0);
        AutoShot.wait(600);                                                   // past its first ask (half a minute off)
        cmd("damage @e[type=minecraft:zombie,limit=1,sort=nearest] 1 minecraft:player_attack by @s");   // in it again, so the swarm counts
        AutoShot.wait(20);
        shot("wispbattle_20_auto_ask.png", null, 0);
        clearChat();
        say("yes");
        AutoShot.wait(60);
        shot("wispbattle_21_auto_back_on.png", null, 0);
        cmd("kill @e[type=!minecraft:player,type=!minecraft:item,type=!groidcinematics:wisp,distance=..60]");
        AutoShot.wait(20);
        say("wisp battlemode off");                                           // stand down first: battle mode refuses chores, junk included
        AutoShot.wait(30);
        clearChat();
        say("wisp junk");                                                     // bare "junk": straight to the junk screen
        AutoShot.wait(40);
        shot("wispbattle_22_junk_menu.png", null, 0);
    }

    static void envoyPlan() {
        String envoy = "@e[name=\"Envoy of Helvar\",limit=1]";
        String heal = "effect give @s minecraft:instant_health 1 8 true";
        AutoShot.wait(100);
        cmd("gamerule doMobSpawning false", "gamerule doDaylightCycle false", "time set midnight", "gamemode survival", "difficulty hard",
                "tp @s 0.5 -60 0.5 0 5",
                "attribute @s minecraft:generic.max_health modifier add 11111111-1111-1111-1111-111111111111 testbonus 40 add");   // max health from some other source
        AutoShot.wait(30);
        cmd("attribute @s minecraft:generic.max_health get");
        AutoShot.wait(30);
        cmd("groid helvar rogue");
        for (int i = 0; i < 17; i++) { cmd(heal); AutoShot.wait(10); }
        // branded (max health 60 -> less), then a hundred blocks and more away: it comes back, the +40 stays. In creative so the envoy cannot interfere
        cmd("gamemode creative", "groid helvar brand", "attribute @s minecraft:generic.max_health get");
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
        cmd("groid helvar soulrider near");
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
            cmd("groid helvar host unit " + u);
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
        cmd("groid helvar host spawn 4");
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
            cmd("groid helvar host unit " + u);
            AutoShot.wait(24);
            shot("host_u" + i + "_" + u + "_rise.png", null, 0);
            AutoShot.wait(60);
            shot("host_u" + i + "_" + u + ".png", null, 0);
            AutoShot.wait(50);
            shot("host_u" + i + "_" + u + "_fight.png", null, 0);
            clear();
        }
        // three fall at once: one ledger, three souls into it
        cmd("groid helvar host unit legionary", "groid helvar host unit archer", "groid helvar host unit binder");
        AutoShot.wait(70);
        cmd("kill @e[type=groidcinematics:kept_legionary]", "kill @e[type=groidcinematics:kept_archer]", "kill @e[type=groidcinematics:scroll_binder]");
        AutoShot.wait(40);
        shot("host_l1_souls.png", null, 0);
        AutoShot.wait(50);
        shot("host_l2_written.png", null, 0);
        AutoShot.wait(120);
        clear();
        // the camp: planted, its banners risen; torn down; then the Standard
        cmd("groid helvar host camp");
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
    /**
     * Autoshot {@code houndwalk}: a survival player with no protection walks (4.4 blocks/s, then sprints at 5.6) straight away from a Soul Hound
     * for ten seconds. Health is read before and after in the log ("[autoshot] /data get ..." then the chat line): a hound that cannot be outwalked
     * leaves it lower.
     */
    static void houndWalkPlan() {
        AutoShot.wait(100);
        cmd("gamerule doMobSpawning false", "gamerule doDaylightCycle false", "time set noon", "gamemode survival", "difficulty normal",
                "effect clear @s", "tp @s 0.5 -60 0.5 0 5", "kill @e[type=groidcinematics:soul_hound]");
        AutoShot.wait(60);
        cmd("effect give @s minecraft:instant_health 1 10 true");
        AutoShot.wait(20);
        cmd("tp @s 0.5 -60 0.5 0 5", "data get entity @s Health", "groid helvar hound");
        for (int i = 0; i < 120; i++) {                                                   // a step is about two ticks: 0.44 a step is 4.4 blocks a second
            AutoShot.wait(1);
            cmd("tp @s ^ ^ ^" + (i < 60 ? "0.44" : "0.56"));
            if (i % 20 == 19) cmd("data get entity @s Health");
        }
        cmd("kill @e[type=groidcinematics:soul_hound]");
    }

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
        cmd("groid helvar hound");
        for (int i = 0; i < 6; i++) {
            AutoShot.wait(7);
            shot("hound_run_" + i + ".png", "tp @s 0.5 -60 0.5 facing entity @e[type=groidcinematics:soul_hound,limit=1] eyes", 0);
        }
        cmd("kill @e[type=groidcinematics:soul_hound]", "time set midnight", "tp @s 0.5 -60 0.5 0 5");
        AutoShot.wait(30);
        cmd("groid fetching start");
        AutoShot.wait(220);
        shot("hound_5_dark.png", null, 0);
        AutoShot.wait(100);
        shot("hound_6_pack.png", "tp @s 0.5 -60 0.5 facing entity @e[type=groidcinematics:soul_hound,limit=1,sort=nearest] eyes", 0);
        cmd("groid fetching end");
    }

    /** Autoshot {@code hunt}: the Sky Lance and the Seeker Drone held still and seen from four sides, then the Hunt live at Mark 3 (a lance rises, charges, fires). */
    static void huntPlan() {
        AutoShot.wait(100);
        String lance = "@e[type=groidcinematics:sky_lance,limit=1,sort=nearest]", drone = "@e[type=groidcinematics:seeker_drone,limit=1,sort=nearest]";
        cmd("gamerule sendCommandFeedback false", "gamerule doMobSpawning false", "gamerule doDaylightCycle false", "time set noon", "gamemode creative",
                "effect give @s minecraft:resistance 100000 4 true", "tp @s 0.5 -60 0.5 0 5");
        cmd("kill @e[type=!minecraft:player,type=!minecraft:item,distance=..500]");
        AutoShot.wait(30);
        cmd("summon groidcinematics:sky_lance 0.5 -60 12.5 {NoAI:1b,Rotation:[0f,0f]}", "summon groidcinematics:seeker_drone 7.5 -58 6.5 {NoAI:1b,Rotation:[0f,0f]}");
        AutoShot.wait(60);
        shot("hunt_1_lance_front.png", "tp @s 0.5 -57 4.5 facing entity " + lance + " eyes", 0);
        cmd("tp @s 7.5 -57 14.5 facing entity " + lance + " eyes");
        AutoShot.wait(15);
        shot("hunt_2_lance_side.png", null, 0);
        cmd("tp @s 0.5 -55 17 facing entity " + lance + " eyes");
        AutoShot.wait(15);
        shot("hunt_3_lance_head.png", "tp @s 4 -56 4 facing 0.5 -56 12.5", 0);
        cmd("tp @s 7.5 -58 3 facing entity " + drone + " eyes");
        AutoShot.wait(15);
        shot("hunt_4_drone_front.png", null, 0);
        cmd("tp @s 11 -57.5 8 facing entity " + drone + " eyes");
        AutoShot.wait(15);
        shot("hunt_5_drone_side.png", null, 0);
        cmd("kill @e[type=groidcinematics:sky_lance]", "kill @e[type=groidcinematics:seeker_drone]", "gamemode survival", "effect give @s minecraft:resistance 100000 4 true",
                "effect give @s minecraft:regeneration 100000 4 true", "tp @s 0.5 -60 0.5 0 5");
        AutoShot.wait(20);
        cmd("groid hunt mark 4");
        AutoShot.wait(60);
        shot("hunt_6_mark3.png", "tp @s 0.5 -60 0.5 facing entity " + lance + " eyes", 0);
        for (int i = 0; i < 6; i++) {
            AutoShot.wait(14);
            shot("hunt_live_" + i + ".png", "tp @s 0.5 -60 0.5 facing entity " + lance + " eyes", 0);
        }
        AutoShot.wait(60);
        shot("hunt_7_drone_live.png", "tp @s 0.5 -60 0.5 facing entity " + drone + " eyes", 0);
        for (int i = 0; i < 14; i++) {                                  // its scan is 3 s every 14 s: catch it
            AutoShot.wait(20);
            shot("hunt_scan_" + i + ".png", "tp @s -5 -59 -5 facing entity " + drone + " eyes", 0);
        }
        cmd("groid hunt mark 0", "kill @e[type=groidcinematics:sky_lance]", "kill @e[type=groidcinematics:seeker_drone]");
    }

    /** Autoshot {@code huntalpha}: the Hunt Alpha held still beside a plain Pursuer, from the front, the side and close; then the Alpha's own teleport out. */
    static void huntAlphaPlan() {
        AutoShot.wait(100);
        String hound = "@e[type=legendary_monsters:annihilation_pursuer";
        String alphaSel = "@e[type=groidcinematics:annihilation_alpha,limit=1]";
        cmd("gamerule sendCommandFeedback false", "gamerule doMobSpawning false", "gamerule doDaylightCycle false", "time set noon", "gamemode creative",
                "tp @s 0.5 -60 0.5 0 5", "kill @e[type=!minecraft:player,type=!minecraft:item,distance=..500]", "groid hunt gate open", "groid hunt mark 4");
        AutoShot.wait(20);
        cmd("groid hunt alpha", "groid hunt pursuer");
        AutoShot.wait(10);
        cmd("execute as @e[type=legendary_monsters:annihilation_pursuer] run data merge entity @s {NoAI:1b}", "execute as @e[type=groidcinematics:annihilation_alpha] run data merge entity @s {NoAI:1b}",
                "tp " + alphaSel + " -3 -60 12 180 0", "tp " + hound + "] 4 -60 12 180 0");
        cmd("effect clear @s", "wisp off");
        // its stats against the plain hound's, in the log ([CHAT]): life, pace, and the same 10-point blow from each onto a pig of 100 life
        String alpha = "@e[type=groidcinematics:annihilation_alpha,limit=1]", plain = "@e[type=legendary_monsters:annihilation_pursuer,limit=1]";
        String pig = "{NoAI:1b,Attributes:[{Name:\"minecraft:generic.max_health\",Base:100d}],Health:100f,Tags:[\"%s\"]}";
        cmd("gamerule sendCommandFeedback true", "summon pig 0.5 -60 40 " + pig.formatted("by_alpha"), "summon pig 3.5 -60 40 " + pig.formatted("by_plain"));
        for (String w : new String[]{alpha, plain}) {
            cmd("attribute " + w + " minecraft:generic.max_health get", "attribute " + w + " minecraft:generic.movement_speed get", "data get entity " + w + " Health");
        }
        // and through absorption hearts: 20 of them (a 10 blow from the Alpha is 15, all taken by them) and 4 (15: 4 by them, 11 by its life)
        cmd("summon pig 6.5 -60 40 " + pig.formatted("abs_20"), "summon pig 9.5 -60 40 " + pig.formatted("abs_4"),
                "effect give @e[tag=abs_20] minecraft:absorption 60 4 true", "effect give @e[tag=abs_4] minecraft:absorption 60 0 true");
        AutoShot.wait(2);
        cmd("damage @e[tag=by_alpha,limit=1] 10 minecraft:mob_attack by " + alpha, "damage @e[tag=by_plain,limit=1] 10 minecraft:mob_attack by " + plain,
                "damage @e[tag=abs_20,limit=1] 10 minecraft:mob_attack by " + alpha, "damage @e[tag=abs_4,limit=1] 10 minecraft:mob_attack by " + alpha);
        AutoShot.wait(2);
        cmd("data get entity @e[tag=by_alpha,limit=1] Health", "data get entity @e[tag=by_plain,limit=1] Health",
                "data get entity @e[tag=abs_20,limit=1] Health", "data get entity @e[tag=abs_20,limit=1] AbsorptionAmount",
                "data get entity @e[tag=abs_4,limit=1] Health", "data get entity @e[tag=abs_4,limit=1] AbsorptionAmount", "kill @e[type=minecraft:pig]",
                "gamerule sendCommandFeedback false");
        AutoShot.wait(60);
        shot("alpha_0_pair.png", "tp @s 0.5 -58 -2 0 8", 0);
        shot("alpha_1_side.png", "tp @s 14 -58 12 90 8", 0);
        shot("alpha_2_close.png", "tp @s -3 -57 6 0 12", 0);
        shot("alpha_3_back.png", "tp @s 0.5 -58 24 180 8", 0);
        cmd("groid hunt mark 3");                                   // the Alpha (the hunter) goes, with its own teleport
        for (int i = 0; i < 6; i++) {
            AutoShot.wait(3);
            shot("alpha_leave_" + i + ".png", "tp @s 0.5 -58 -2 0 8", 0);
        }
        cmd("groid hunt mark 0", "kill " + hound + "]");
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

    /** Autoshot {@code huntpack}: the hound sent at Mark 4 (its rift, its steps toward you), made the Alpha at Mark 7, close up beside a plain one, then gone with its own teleport at Mark 3. */
    static void huntPackPlan() {
        AutoShot.wait(100);
        String hound = "@e[type=legendary_monsters:annihilation_pursuer,limit=1,sort=nearest]";
        cmd("gamerule sendCommandFeedback false", "gamerule doMobSpawning false", "gamerule doDaylightCycle false", "time set noon", "gamemode survival",
                "effect give @s minecraft:regeneration 100000 4 true", "attribute @s minecraft:generic.max_health base set 1000",
                "effect give @s minecraft:instant_health 1 8 true", "tp @s 0.5 -60 0.5 0 5");         // its hits go through resistance: a deep well of life instead
        cmd("kill @e[type=!minecraft:player,type=!minecraft:item,distance=..500]", "groid hunt gate open", "groid hunt mark 0");
        AutoShot.wait(40);
        cmd("groid hunt mark 4");                                   // armed 5 s out: it comes from 70 to 110 blocks off, then steps in
        for (int i = 0; i < 16; i++) {
            AutoShot.wait(i < 4 ? 40 : 30);
            shot("pack_come_" + i + ".png", "tp @s 0.5 -60 0.5 facing entity " + hound + " eyes", 0);
        }
        cmd("effect give @s minecraft:instant_health 1 4 true", "groid hunt mark 7");
        AutoShot.wait(30);
        shot("pack_crown.png", "tp @s 0.5 -60 0.5 facing entity " + hound + " eyes", 0);
        cmd("groid hunt pursuer", "effect give @s minecraft:slowness 3 255 true");
        AutoShot.wait(20);
        for (int i = 0; i < 4; i++) {
            cmd("effect give @s minecraft:instant_health 1 4 true", "execute as @e[type=legendary_monsters:annihilation_pursuer] at @s run tp @s ~ ~ ~ facing entity @p");
            shot("pack_alpha_" + i + ".png", "tp @s 0.5 -55 -12 facing entity " + hound + " eyes", 0);
            AutoShot.wait(30);
        }
        cmd("kill @e[type=legendary_monsters:annihilation_pursuer]", "groid hunt mark 3");
        AutoShot.wait(20);
        for (int i = 0; i < 8; i++) {
            AutoShot.wait(4);
            shot("pack_leave_" + i + ".png", "tp @s 0.5 -60 0.5 facing entity " + hound + " eyes", 0);
        }
        AutoShot.wait(60);
        cmd("groid hunt mark 0", "attribute @s minecraft:generic.max_health base set 20");
    }

    /** Autoshot {@code palerider}: the Pale Rider is sent (the omen: shake, dark, ash, then lifting), then seen close up. */
    static void paleRiderPlan() {
        AutoShot.wait(100);
        String heal = "effect give @s minecraft:instant_health 1 4 true";
        cmd("gamerule sendCommandFeedback false", "gamerule doMobSpawning false", "gamerule doDaylightCycle false", "time set midnight", "gamemode survival",
                "effect give @s minecraft:resistance 100000 4 true", "effect give @s minecraft:regeneration 100000 4 true", "tp @s 0.5 -60 0.5 0 5");
        cmd("kill @e[type=!minecraft:player,type=!minecraft:item,distance=..500]", "effect give @s minecraft:instant_health 5 4 true");          // riders left in the saved test world
        AutoShot.wait(30);
        shot("pale_0_before.png", null, 0);
        cmd("groid helvar palerider near");
        int[] waits = {4, 14, 30, 60, 60, 60, 80, 80, 80, 60};
        for (int i = 0; i < waits.length; i++) {
            AutoShot.wait(waits[i]);
            shot("pale_omen_" + (i + 1) + ".png", null, 0);
        }
        String face = "tp @s 0.5 -60 0.5 facing entity @e[type=groidcinematics:soul_rider,limit=1] eyes";
        for (int i = 0; i < 4; i++) {
            cmd(face, heal);
            AutoShot.wait(30);
            shot("pale_rider_" + i + ".png", null, 0);
        }
    }

    /** A Soul Rider and then its knight, fought by a player who cannot die: shots every few seconds to see the new moves (absorption is given and should be burned off). */
    static void riderFightPlan() {
        AutoShot.wait(100);
        String heal = "effect give @s minecraft:instant_health 1 4 true";
        cmd("gamerule sendCommandFeedback false", "gamerule doMobSpawning false", "gamerule doDaylightCycle false", "time set midnight", "gamemode survival",
                "effect give @s minecraft:resistance 100000 4 true", "effect give @s minecraft:regeneration 100000 4 true", "tp @s 0.5 -60 0.5 0 5");
        AutoShot.wait(20);
        cmd("effect give @s minecraft:absorption 100000 4 true", "groid helvar soulrider near");
        String face = "tp @s 0.5 -60 0.5 facing entity @e[type=groidcinematics:soul_rider,limit=1] eyes";
        for (int i = 0; i < 16; i++) {
            cmd(face, heal);
            AutoShot.wait(40);
            cmd(heal, "effect give @s minecraft:absorption 100000 4 true");
            AutoShot.wait(20);
            shot("riderfight_" + i + ".png", null, 0);
        }
        cmd("kill @e[type=groidcinematics:soul_rider]", "tp @s 0.5 -60 0.5 0 5", heal);
        AutoShot.wait(20);
        cmd("groid helvar knight");
        String kface = "tp @s 0.5 -60 0.5 facing entity @e[type=groidcinematics:soul_rider_knight,limit=1] eyes";
        for (int i = 0; i < 16; i++) {
            cmd(kface, heal);
            AutoShot.wait(40);
            cmd(heal, "effect give @s minecraft:absorption 100000 4 true");
            AutoShot.wait(20);
            shot("knightfight_" + i + ".png", null, 0);
        }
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
        cmd("effect clear @s", "groid helvar host unit charred");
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
        cmd("groid helvar clone hunt");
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
        cmd("groid helvar clone enter");
        AutoShot.wait(10);
        cmd("groid helvar clone call");
        AutoShot.wait(150);
        shot("clone_6_battle.png", null, 0);
        AutoShot.wait(20);
    }

    /** How many of a thing the player carries, pack, hotbar and offhand together. */
    private static int carried(net.minecraft.world.entity.player.Player p, net.minecraft.world.item.Item it) {
        int n = 0;
        var inv = p.getInventory();
        for (var s : inv.items) if (s.is(it)) n += s.getCount();
        for (var s : inv.offhand) if (s.is(it)) n += s.getCount();
        return n;
    }

    /** Logs the counts and whether the named thing is in hand: the swap is proven to trade places, never spend or drop a stack. */
    private static void swapCheck(String what, int bread, int sword, int pearl, net.minecraft.world.item.Item inHand) {
        AutoShot.step((mc, p) -> {
            var inv = p.getInventory();
            int b = carried(p, net.minecraft.world.item.Items.BREAD), s = carried(p, net.minecraft.world.item.Items.IRON_SWORD),
                    e = carried(p, net.minecraft.world.item.Items.ENDER_PEARL);
            boolean ok = b == bread && s == sword && e == pearl && inv.getSelected().is(inHand);
            GroidCinematics.LOG.info("[swapcheck] {}: bread={}/{} sword={}/{} pearl={}/{} hand={} selected={} -> {}",
                    what, b, bread, s, sword, e, pearl, inv.getSelected().getHoverName().getString(), inv.selected, ok ? "PASS" : "FAIL");
            return true;
        });
    }

    /** As {@link #swapCheck}, but for a renamed weapon: "sword" must have found the thing whose name says scythe, nothing spent. */
    private static void swapCheckScythe(String what, int bread, int pearl) {
        AutoShot.step((mc, p) -> {
            var inv = p.getInventory();
            int b = carried(p, net.minecraft.world.item.Items.BREAD), s = carried(p, net.minecraft.world.item.Items.IRON_HOE),
                    e = carried(p, net.minecraft.world.item.Items.ENDER_PEARL);
            String hand = inv.getSelected().getHoverName().getString();
            boolean ok = b == bread && s == 1 && e == pearl && hand.toLowerCase(java.util.Locale.ROOT).contains("scythe");
            GroidCinematics.LOG.info("[swapcheck] {}: bread={}/{} scythe={}/1 pearl={}/{} hand={} -> {}",
                    what, b, bread, s, e, pearl, hand, ok ? "PASS" : "FAIL");
            return true;
        });
    }

    /** As {@link #swapCheck}, for a bare in-battle command: the named counts must survive and the thing be in hand. */
    private static void swapCheckBare(String what, int sword, int beef, int pearl, net.minecraft.world.item.Item inHand) {
        AutoShot.step((mc, p) -> {
            var inv = p.getInventory();
            int s = carried(p, net.minecraft.world.item.Items.IRON_SWORD), b = carried(p, net.minecraft.world.item.Items.COOKED_BEEF),
                    e = carried(p, net.minecraft.world.item.Items.ENDER_PEARL);
            boolean ok = s == sword && b == beef && e == pearl && inv.getSelected().is(inHand);
            GroidCinematics.LOG.info("[swapcheck] {}: sword={}/{} beef={}/{} pearl={}/{} hand={} -> {}",
                    what, s, sword, b, beef, e, pearl, inv.getSelected().getHoverName().getString(), ok ? "PASS" : "FAIL");
            return true;
        });
    }

    /** As {@link #swapCheck}, for the totem: it must reach the off hand, traded in place, with the counts intact. */
    private static void swapCheckTotem(String what, int bread, int sword, int totem) {
        AutoShot.step((mc, p) -> {
            var inv = p.getInventory();
            int b = carried(p, net.minecraft.world.item.Items.BREAD), s = carried(p, net.minecraft.world.item.Items.IRON_SWORD),
                    t = carried(p, net.minecraft.world.item.Items.TOTEM_OF_UNDYING);
            boolean ok = b == bread && s == sword && t == totem && inv.offhand.get(0).is(net.minecraft.world.item.Items.TOTEM_OF_UNDYING);
            GroidCinematics.LOG.info("[swapcheck] {}: bread={}/{} sword={}/{} totem={}/{} offhand={} -> {}",
                    what, b, bread, s, sword, t, totem, inv.offhand.get(0).getHoverName().getString(), ok ? "PASS" : "FAIL");
            return true;
        });
    }

    /** The auto-fire: with battle mode on, a totem is spent from the pack on a killing blow -- the counts come down by one, and nothing reaches the off hand. */
    private static void autoSaveCheck(String what, int totem) {
        AutoShot.step((mc, p) -> {
            var inv = p.getInventory();
            int t = carried(p, net.minecraft.world.item.Items.TOTEM_OF_UNDYING);
            boolean ok = t == totem && !inv.offhand.get(0).is(net.minecraft.world.item.Items.TOTEM_OF_UNDYING);
            GroidCinematics.LOG.info("[swapcheck] {}: totem={}/{} offhand={} -> {}", what, t, totem, inv.offhand.get(0).getHoverName().getString(), ok ? "PASS" : "FAIL");
            return true;
        });
    }

    /** A lethal blow the pack's own totem must have caught: they are alive, and one totem is spent. */
    private static void aliveCheck(String what, int totem) {
        AutoShot.step((mc, p) -> {
            int t = carried(p, net.minecraft.world.item.Items.TOTEM_OF_UNDYING);
            boolean alive = p.isAlive() && p.getHealth() > 0F;
            boolean ok = alive && t == totem;
            GroidCinematics.LOG.info("[swapcheck] {}: alive={} health={}/{} totem={}/{} -> {}", what, alive, Math.round(p.getHealth()), Math.round(p.getMaxHealth()), t, totem, ok ? "PASS" : "FAIL");
            return true;
        });
    }

    /** Autoshot {@code harbingerarmor}: every armor set worn (front, back, side; leggings alone for the first), the smithing recipes, the Harbinger's drops. */
    static void harbingerArmorPlan() {
        AutoShot.wait(100);
        cmd("gamerule doMobSpawning false", "gamerule doDaylightCycle false", "time set 6000", "gamemode creative", "tp @s 0.5 -60 0.5 180 10");
        AutoShot.wait(40);
        String[] sets = System.getenv("ARMOR_SETS") != null ? System.getenv("ARMOR_SETS").split(",") : new String[] {"harbinger", "roaring", "paladin", "helvar"};
        for (String set : sets) {
            // a helmet-only set (the Fairkeepers' heads) has no other pieces: the slots stay bare
            cmd("item replace entity @s armor.chest with minecraft:air", "item replace entity @s armor.legs with minecraft:air",
                    "item replace entity @s armor.feet with minecraft:air");
            cmd("item replace entity @s armor.head with groidcinematics:" + set + "_helmet",
                    "item replace entity @s armor.chest with groidcinematics:" + set + "_chestplate",
                    "item replace entity @s armor.legs with groidcinematics:" + set + "_leggings",
                    "item replace entity @s armor.feet with groidcinematics:" + set + "_boots");
            AutoShot.step((mc, p) -> {
                mc.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_FRONT);
                return true;
            });
            shot("harmor_" + set + "_1_front.png", "tp @s 0.5 -60 0.5 180 10", 30);
            AutoShot.step((mc, p) -> {
                mc.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_BACK);
                return true;
            });
            shot("harmor_" + set + "_2_back.png", null, 20);
            shot("harmor_" + set + "_3_side.png", "tp @s 0.5 -60 0.5 90 10", 30);
            AutoShot.step((mc, p) -> {  // first person: the sleeve over the bare hand
                mc.options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON);
                return true;
            });
            shot("harmor_" + set + "_6_hand.png", "tp @s 0.5 -60 0.5 180 30", 20);
            AutoShot.step((mc, p) -> {
                mc.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_BACK);
                return true;
            });
            if (set.equals("helvar")) {  // walking off: the cape should lift behind him
                cmd("tp @s 0.5 -60 0.5 180 10");
                AutoShot.wait(20);
                int[] n = {0};
                AutoShot.step((mc, p) -> {
                    p.teleportTo(p.getX(), p.getY(), p.getZ() - 0.3);
                    if (++n[0] == 10) AutoShot.grab(mc, "harmor_" + set + "_5_walk.png");
                    return n[0] >= 10;
                });
            }
            if (set.equals("harbinger")) {
                cmd("item replace entity @s armor.head with minecraft:air", "item replace entity @s armor.chest with minecraft:air", "item replace entity @s armor.feet with minecraft:air");
                AutoShot.step((mc, p) -> {
                    mc.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_FRONT);
                    return true;
                });
                shot("harmor_" + set + "_4_legs_only.png", "tp @s 0.5 -60 0.5 180 10", 30);
            }
        }
        AutoShot.step((mc, p) -> {   // every set's smithing recipes (its template + netherite armor + its ingot), and the Paladin's colour-change recipe
            var level = p.serverLevel();
            var rm = level.getRecipeManager();
            var reg = net.minecraftforge.registries.ForgeRegistries.ITEMS;
            boolean orb = reg.containsKey(new net.minecraft.resources.ResourceLocation("apotheosis", "mythic_material"));
            if (!orb) GroidCinematics.LOG.info("[autoshot] smithing recipes need Apotheosis's Godforged Pearl, which is not in this client: not checked here");
            for (var set : orb ? com.groid.cinematics.gear.armor.GroidArmors.SETS : java.util.List.<com.groid.cinematics.gear.armor.ArmorSet>of()) {
                var template = reg.getValue(new net.minecraft.resources.ResourceLocation("groidcinematics", set.id() + "_upgrade_smithing_template"));
                if (!set.template() || template == null || template == net.minecraft.world.item.Items.AIR) continue;
                for (String part : set.helmetOnly() ? new String[] {"helmet"} : new String[] {"helmet", "chestplate", "leggings", "boots"}) {
                    var in = new net.minecraft.world.SimpleContainer(new net.minecraft.world.item.ItemStack(template),
                            new net.minecraft.world.item.ItemStack(reg.getValue(new net.minecraft.resources.ResourceLocation("minecraft", "netherite_" + part))),
                            new net.minecraft.world.item.ItemStack(reg.getValue(new net.minecraft.resources.ResourceLocation("apotheosis", "mythic_material"))));
                    var r = rm.getRecipeFor(net.minecraft.world.item.crafting.RecipeType.SMITHING, in, level);
                    GroidCinematics.LOG.info("[autoshot] smithing {} {} -> {}", set.id(), part, r.map(x -> x.assemble(in, level.registryAccess())).orElse(null));
                }
            }
            for (String from : new String[] {"paladin", "orion", "holy"}) {   // each look turns into the next, its enchantment and damage kept
                var grid = new net.minecraft.world.inventory.TransientCraftingContainer(new net.minecraft.world.inventory.AbstractContainerMenu(null, -1) {
                    @Override public net.minecraft.world.item.ItemStack quickMoveStack(net.minecraft.world.entity.player.Player pl, int i) { return net.minecraft.world.item.ItemStack.EMPTY; }
                    @Override public boolean stillValid(net.minecraft.world.entity.player.Player pl) { return true; }
                }, 3, 3);
                var piece = new net.minecraft.world.item.ItemStack(reg.getValue(new net.minecraft.resources.ResourceLocation("groidcinematics", from + "_chestplate")));
                piece.enchant(net.minecraft.world.item.enchantment.Enchantments.ALL_DAMAGE_PROTECTION, 4);
                piece.setDamageValue(17);
                grid.setItem(4, piece);
                var r = rm.getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING, grid, level);
                var out = r.map(x -> x.assemble(grid, level.registryAccess())).orElse(null);
                GroidCinematics.LOG.info("[autoshot] variant {}_chestplate -> {} tag {}", from, out, out == null ? null : out.getTag());
            }
            return true;
        });
        AutoShot.step((mc, p) -> {   // moves as a share of the wearer's real hit: blows of 25 recorded, then a move written 8 (100%) and one written 18 (225%)
            var level = p.serverLevel();
            var z = net.minecraft.world.entity.EntityType.ZOMBIE.create(level);
            z.moveTo(p.getX(), p.getY(), p.getZ() + 6);
            z.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(100000);
            z.setHealth(100000F);
            level.addFreshEntity(z);
            var atk = p.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE);
            double was = atk.getBaseValue();
            p.getPersistentData().remove("GroidPowerHits");
            GroidCinematics.LOG.info("[autoshot] power scaling: no blows yet, attack stat {} -> real hit {}", atk.getValue(), com.groid.cinematics.gear.armor.power.Powers.realHit(p));
            for (float blow : new float[] {25F, 25F, 26F, 90F}) {   // three ordinary blows and a critical: the middle one counts
                z.invulnerableTime = 0;
                z.hurt(p.damageSources().playerAttack(p), blow);
            }
            GroidCinematics.LOG.info("[autoshot] power scaling: blows 25, 25, 26, 90 -> real hit {} (x{} of a move)", com.groid.cinematics.gear.armor.power.Powers.realHit(p),
                    com.groid.cinematics.gear.armor.power.Powers.scale(p));
            for (float written : new float[] {8F, 18F, 4F}) {
                float before = z.getHealth();
                com.groid.cinematics.gear.armor.power.Powers.hit(p, z, written, p.position(), 0, 0);
                GroidCinematics.LOG.info("[autoshot] power scaling: a move written {} ({}% of a real hit) did {}", written, Math.round(written / 8F * 100), before - z.getHealth());
            }
            atk.setBaseValue(was);
            p.getPersistentData().remove("GroidPowerHits");
            z.discard();
            return true;
        });
        // the Possessed Paladin falls (summoned awake, the director quiet): his template and, sometimes, a piece
        cmd("groid paladin quiet on", "summon legendary_monsters:posessed_paladin 0.5 -60 12.5 {ForgeData:{GroidCineWoken:1b}}");
        AutoShot.wait(60);
        cmd("damage @e[type=legendary_monsters:posessed_paladin,limit=1] 100000 minecraft:generic_kill");
        AutoShot.wait(400);
        AutoShot.step((mc, p) -> {
            for (var e : p.serverLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, p.getBoundingBox().inflate(80)))
                GroidCinematics.LOG.info("[autoshot] paladin drop: {}", e.getItem());
            return true;
        });
        cmd("kill @e[type=item]");
        if (java.util.Arrays.asList(sets).contains("ouros")) {  // the Fairkeepers fall, ten of each: each drops only its own head
            for (int i = 0; i < 10; i++)
                cmd("summon dungeonnowloading:fairkeeper_ouros " + (i * 10 - 45) + ".5 -60 20.5", "summon dungeonnowloading:fairkeeper_boros " + (i * 10 - 45) + ".5 -60 40.5");
            AutoShot.wait(80);
            cmd("kill @e[type=dungeonnowloading:fairkeeper_ouros]", "kill @e[type=dungeonnowloading:fairkeeper_boros]");
            AutoShot.wait(300);
            AutoShot.step((mc, p) -> {
                for (var e : p.serverLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, p.getBoundingBox().inflate(80)))
                    GroidCinematics.LOG.info("[autoshot] fairkeeper drop: {} at z {}", e.getItem(), (int) e.getZ());
                return true;
            });
            return;
        }
        // the Harbinger falls (a real kill: Health:0 never calls die(), so no loot): what lies in the ash
        cmd("summon cataclysm:the_harbinger 0.5 -60 12.5");
        AutoShot.wait(80);
        cmd("damage @e[type=cataclysm:the_harbinger,limit=1] 100000 minecraft:generic_kill");
        AutoShot.wait(700);
        AutoShot.step((mc, p) -> {
            for (var e : p.serverLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, p.getBoundingBox().inflate(80)))
                GroidCinematics.LOG.info("[autoshot] drop: {}", e.getItem());
            return true;
        });
        shot("harmor_4_drops.png", null, 0);
    }

    /**
     * Autoshot {@code armormoves}: the Possessed Paladin's armor in each of its three looks casts its primary and third moves at a ring of sturdy zombies,
     * the wearer having landed blows of 25: what each move did (damage, knockback), what it threw (red or blue), and what the move file says.
     */
    static void armorMovesPlan() {
        AutoShot.wait(100);
        cmd("gamerule doMobSpawning false", "gamemode survival", "tp @s 0.5 -60 0.5 180 10", "effect give @s minecraft:resistance 100000 4 true");
        AutoShot.wait(40);
        cmd("groid moves set armor.orion.third 200", "groid moves list armor.orion");   // changed in game: Orion's shields at 200% (the others stay at 80)
        for (String look : new String[] {"paladin", "orion", "holy"}) {
            cmd("kill @e[type=minecraft:zombie]", "kill @e[type=!minecraft:player,type=!minecraft:zombie]",
                    "item replace entity @s armor.head with groidcinematics:" + look + "_helmet", "item replace entity @s armor.chest with groidcinematics:" + look + "_chestplate",
                    "item replace entity @s armor.legs with groidcinematics:" + look + "_leggings", "item replace entity @s armor.feet with groidcinematics:" + look + "_boots");
            AutoShot.wait(20);
            for (int slot : new int[] {2, 0}) {   // third (the shields), then primary
                String name = slot == 2 ? "third" : "primary";
                double[][] where = new double[4][3];
                net.minecraft.world.entity.LivingEntity[] ring = new net.minecraft.world.entity.LivingEntity[4];
                AutoShot.step((mc, p) -> {
                    var level = p.serverLevel();
                    com.groid.cinematics.gear.armor.power.Powers.cooldown(p, 0, 0);
                    com.groid.cinematics.gear.armor.power.Powers.cooldown(p, 1, 0);
                    com.groid.cinematics.gear.armor.power.Powers.cooldown(p, 2, 0);
                    p.getPersistentData().remove("GroidPowerHits");
                    var dummy = net.minecraft.world.entity.EntityType.ZOMBIE.create(level);
                    dummy.moveTo(0.5, -60, 12.5);
                    dummy.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(1000000);
                    dummy.setHealth(1000000F);
                    level.addFreshEntity(dummy);
                    for (int i = 0; i < 3; i++) {
                        dummy.invulnerableTime = 0;
                        dummy.hurt(p.damageSources().playerAttack(p), 25F);
                    }
                    dummy.discard();
                    for (int i = 0; i < 4; i++) {   // one close, one a little further, two beyond, in front of the wearer
                        var z = net.minecraft.world.entity.EntityType.ZOMBIE.create(level);
                        double d = new double[] {2.5, 4.5, 7, 9}[i];
                        z.moveTo(0.5 + (i % 2 == 0 ? 0.6 : -0.6), -60, 0.5 - d);
                        z.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED).setBaseValue(0);   // it can be thrown but does not walk
                        z.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(1000000);
                        z.setHealth(1000000F);
                        level.addFreshEntity(z);
                        ring[i] = z;
                        where[i] = new double[] {z.getX(), z.getY(), z.getZ()};
                    }
                    p.teleportTo(0.5, -60, 0.5);
                    p.setYRot(0F);
                    GroidCinematics.LOG.info("[autoshot] moves {}/{}: real hit {}, move file says {}%", look, name, com.groid.cinematics.gear.armor.power.Powers.realHit(p),
                            com.groid.cinematics.gear.armor.power.MoveDamage.percent("armor." + look + "." + name));
                    com.groid.cinematics.gear.armor.power.Powers.key(p, slot);
                    return true;
                });
                AutoShot.wait(90);
                AutoShot.step((mc, p) -> {
                    StringBuilder sb = new StringBuilder();
                    for (int i = 0; i < 4; i++) {
                        var z = ring[i];
                        double moved = Math.hypot(z.getX() - where[i][0], z.getZ() - where[i][2]);
                        sb.append(String.format(" [z%d lost %.0f, knocked %.1f]", i, 1000000F - z.getHealth(), moved));
                    }
                    var near = p.serverLevel().getEntities((net.minecraft.world.entity.Entity) null, p.getBoundingBox().inflate(40), e -> e.getPersistentData().contains("GroidPowerOf"));
                    java.util.Map<String, Integer> seen = new java.util.TreeMap<>();
                    for (var e : near) seen.merge(e.getType().builtInRegistryHolder().key().location().getPath() + (e.getPersistentData().contains("GroidPowerMove") ? "" : "?"), 1, Integer::sum);
                    GroidCinematics.LOG.info("[autoshot] moves {}/{} did:{}  it threw {}", look, name, sb, seen);
                    return true;
                });
                AutoShot.wait(40);
                shot("moves_" + look + "_" + name + ".png", null, 0);
            }
        }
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
     * Autoshot {@code callingmobs} (the cult's bodies close up: Occultore, Seeping, Weaver, the Hierophant) and {@code calling} (the whole Calling: the altar drawn, the rite,
     * the Hierophant stepping out, seals broken, the ground widening, then unmade). Frames go to run/screenshots/calling_*.png.
     */
    /**
     * Autoshot {@code paimonbody} (the True Paimon and an Echo close up, still and in a few clips) and {@code paimon} (that, then the True Paimon fighting a villager
     * in a pen: every working, the second phase, the ash, the third; then a Calling left alone, which raises an Echo). Frames in run/screenshots/paimon_*.png.
     */
    static void paimonPlan(boolean bodyOnly) {
        AutoShot.wait(100);
        cmd("gamerule sendCommandFeedback false", "gamerule doMobSpawning false", "gamerule doDaylightCycle false", "time set noon", "gamemode creative",
                "effect give @s minecraft:resistance 100000 4 true", "tp @s 0.5 -60 0.5 0 5", "groid age on", "kill @e[type=!player]");
        AutoShot.wait(40);
        // the bodies
        cmd("summon groidcinematics:paimon 0.5 -60 12.5 {NoAI:1b,TruePaimon:1b,Rotation:[180f,0f]}");
        AutoShot.wait(60);
        shot("paimon_true_front.png", "tp @s 0.5 -56.5 3.5 facing entity @e[type=groidcinematics:paimon,limit=1] eyes", 10);
        shot("paimon_true_side.png", "tp @s 8.5 -57 9.5 facing entity @e[type=groidcinematics:paimon,limit=1] eyes", 10);
        shot("paimon_true_back.png", "tp @s 0.5 -56.5 21.5 facing entity @e[type=groidcinematics:paimon,limit=1] eyes", 10);
        cmd("kill @e[type=!player]", "summon groidcinematics:paimon_echo 0.5 -60 12.5 {NoAI:1b,Rotation:[180f,0f]}");
        AutoShot.wait(60);
        shot("paimon_echo_front.png", "tp @s 0.5 -57 5.5 facing entity @e[type=groidcinematics:paimon_echo,limit=1] eyes", 10);
        cmd("kill @e[type=!player]");
        if (bodyOnly) return;
        // the fight: the True Paimon against you (survival, unhurt by resistance), each of his twelve workings in turn, three frames of each
        cmd("fill -24 -61 -24 24 -61 24 minecraft:polished_blackstone", "gamemode survival", "effect give @s minecraft:resistance 100000 4 true",
                "effect give @s minecraft:regeneration 100000 4 true", "effect give @s minecraft:fire_resistance 100000 0 true",
                "setblock 0 -60 -13 minecraft:water", "tp @s 0.5 -60 -12.5 0 10", "groid paimon true");   // standing in water: his fire never covers the frame
        AutoShot.wait(140);
        shot("paimon_fight_0_risen.png", null, 0);
        String[][] moves = {{"severing_steps", "60"}, {"throne_grasp", "50"}, {"royal_cleave_chain", "70"}, {"heavenbreaker_rush", "100"}, {"seraphic_comet", "130"}, {"crimson_horizon", "150"},
                {"funeral_constellation", "110"}, {"heavenfall_arsenal", "110"}, {"imperial_halo_barrage", "140"}, {"black_sun_collapse", "200"},
                {"throne_breaker".replace("throne_breaker", "thronebreaker"), "200"}, {"phantom_procession", "140"}, {"kneel", "200"}, {"final_sentence", "200"}};
        for (String[] m : moves) {
            int len = Integer.parseInt(m[1]);
            cmd("tp @s 0.5 -60 -12.5 facing entity @e[type=groidcinematics:paimon,limit=1] eyes", "groid paimon move " + m[0]);
            shot("paimon_m_" + m[0] + "_1.png", null, len / 5);
            shot("paimon_m_" + m[0] + "_2.png", null, len / 4);
            shot("paimon_m_" + m[0] + "_3.png", null, len / 4);
            AutoShot.wait(len / 3);
        }
        cmd("gamemode creative", "kill @e[type=!player]", "groid paimon status");
        AutoShot.wait(20);
        // an altar left alone: at full strength it raises an Echo, not the Hierophant
        cmd("fill -15 -61 -15 15 -61 15 minecraft:grass_block", "tp @s 0.5 -60 0.5 0 5", "groid paimon ash", "groid altar start");
        AutoShot.wait(60);
        AutoShot.wait(720);                                              // the whole Gathering, so every seal and Believer stands (the dev skip would leave them out)
        shot("paimon_echo_altar.png", "tp @s 26.5 -50 18.5 facing 8.5 -58 0.5", 20);
        cmd("groid altar call");
        AutoShot.wait(140);
        shot("paimon_echo_called.png", "tp @s 24.5 -53 0.5 facing 8.5 -57 0.5", 40);
        shot("paimon_echo_close.png", "tp @s 16.5 -56 4.5 facing entity @e[type=groidcinematics:paimon_echo,limit=1] eyes", 40);
        cmd("groid paimon status", "groid altar status");
        AutoShot.wait(20);
        cmd("groid altar end");
        AutoShot.wait(40);
    }

    /**
     * Autoshot {@code ageopen}: the age's signs once Helvar is gone (restored from Open Hand 2 and 3): an altar with its statues, a
     * Pilgrim walking to it, a caravan on the march and broken, the dawn bells (logged), and the Chariot's wheel in the sky.
     */
    static void ageOpenPlan() {
        AutoShot.wait(100);
        cmd("gamerule sendCommandFeedback false", "gamerule doMobSpawning false", "gamerule doDaylightCycle false", "time set noon", "gamemode creative",
                "effect give @s minecraft:resistance 100000 4 true", "tp @s 0.5 -60 0.5 0 5", "kill @e[type=!player]", "groid age on",
                "fill -40 -61 -40 40 -61 40 minecraft:grass_block");
        AutoShot.wait(40);
        // the altar: statues
        cmd("tp @s 0.5 -60 0.5 0 5", "groid altar start");
        AutoShot.wait(760);
        shot("age_altar_wide.png", "tp @s 26.5 -50 18.5 facing 8.5 -56 0.5", 20);
        shot("age_altar_statue.png", "tp @s 8.5 -51 14.5 facing 8.5 -51.5 0.5", 20);
        cmd("groid pilgrim");
        AutoShot.wait(100);
        shot("age_pilgrim.png", "tp @s 0.5 -50 -30.5 facing 8.5 -58 0.5", 20);
        // the dawn bells, while the altar stands (loud near it)
        cmd("time set 23990", "gamerule doDaylightCycle true");
        AutoShot.wait(200);
        cmd("gamerule doDaylightCycle false", "time set noon", "groid altar end");
        AutoShot.wait(60);
        // a caravan
        cmd("tp @s 0.5 -60 0.5 0 5", "groid caravan start");
        AutoShot.wait(140);
        shot("age_caravan_portal.png", "tp @s 0.5 -52 -6.5 facing 0.5 -59 10.5", 10);
        AutoShot.wait(200);
        shot("age_caravan_march.png", "tp @s -6.5 -54 12.5 facing 0.5 -59 10.5", 10);
        shot("age_caravan_close.png", "tp @s 0.5 -56 4.5 facing entity @e[type=netherman:believer_villager,limit=1] eyes", 10);
        cmd("kill @e[type=netherman:believer_villager]");
        AutoShot.wait(30);
        shot("age_caravan_broken.png", null, 10);
        cmd("groid caravan status", "groid caravan end", "kill @e[type=!player]");
        AutoShot.wait(20);
        // the sky wheel, 200 east, four Apex left (straight to the server, as the dev wheel)
        cmd("time set midnight", "tp @s 0.5 -55 0.5 -90 -12");
        AutoShot.wait(40);
        AutoShot.step((mc, p) -> {
            var server = mc.getSingleplayerServer();
            if (server != null) server.execute(() -> {
                var sp = server.getPlayerList().getPlayer(p.getUUID());
                if (sp != null) com.groid.cinematics.compat.azazel.SkyWheel.force(sp, new com.groid.cinematics.compat.azazel.SkyWheel.Show(true, (int) sp.getX() + 200, (int) sp.getZ(), 4, true));
            });
            return true;
        });
        AutoShot.wait(40);
        shot("age_wheel.png", null, 10);
    }

    /**
     * Autoshot {@code caravanwalk}: a caravan's march judged for smoothness. A fixed camera beside the road, a frame every 3 ticks for six seconds once everyone
     * is out of the portal ({@code age_walk_*}), and each second how far the walkers are from their places ({@code /groid caravan status}, in the log).
     */
    static void caravanWalkPlan() {
        AutoShot.wait(100);
        cmd("gamerule sendCommandFeedback false", "gamerule doMobSpawning false", "gamerule doDaylightCycle false", "time set noon", "gamemode creative",
                "effect give @s minecraft:resistance 100000 4 true", "tp @s 0.5 -60 0.5 0 5", "kill @e[type=!player]", "groid age on",
                "fill -40 -61 -40 40 -61 40 minecraft:grass_block");
        AutoShot.wait(40);
        // the road runs east to west along z=10, from x=25 to x=-25
        cmd("tp @s 0.5 -60 0.5 0 5", "groid caravan start", "gamemode spectator");
        for (int i = 0; i < 8; i++) {
            AutoShot.wait(20);
            cmd("groid caravan status");
        }
        cmd("tp @s 0.5 -55 -8.5 facing 0.5 -59 10.5");
        for (int i = 0; i < 40; i++) {
            final String name = "age_walk_" + String.format("%02d", i) + ".png";
            shot(name, null, 3);
            if (i % 7 == 6) cmd("groid caravan status");
        }
        cmd("groid caravan end", "kill @e[type=!player]");
        AutoShot.wait(20);
    }

    /** Autoshot {@code paimonscenes}: his three scenes (door, rebirth, ash), four frames each, then his newest workings (Starfall Chain; Crown Breaker on a pillar). */
    static void paimonScenesPlan() {
        AutoShot.wait(100);
        cmd("gamerule sendCommandFeedback false", "gamerule doMobSpawning false", "gamerule doDaylightCycle false", "time set noon", "gamemode creative",
                "effect give @s minecraft:resistance 100000 4 true", "tp @s 0.5 -60 0.5 0 5", "kill @e[type=!player]",
                "fill -24 -61 -24 24 -61 24 minecraft:polished_blackstone");
        AutoShot.wait(40);
        int[][] lengths = {{com.groid.cinematics.openhand.paimon.PaimonScenes.doorLength()}, {com.groid.cinematics.openhand.paimon.PaimonScenes.rebirthLength()},
                {com.groid.cinematics.openhand.paimon.PaimonScenes.ashLength()}};
        String[] scenes = {"door", "rebirth", "ash"};
        for (int i = 0; i < scenes.length; i++) {
            int len = lengths[i][0];
            cmd("kill @e[type=!player]", "tp @s 0.5 -60 0.5 0 5", "groid paimon scene " + scenes[i]);
            shot("paimon_scene_" + scenes[i] + "_1.png", null, len / 8);
            shot("paimon_scene_" + scenes[i] + "_2.png", null, len / 4);
            shot("paimon_scene_" + scenes[i] + "_3.png", null, len / 4);
            shot("paimon_scene_" + scenes[i] + "_4.png", null, len / 4);
            AutoShot.wait(len / 8 + 20);
        }
        // the new workings: against you in survival (unhurt), Starfall from the ground, Crown Breaker on a pillar
        cmd("kill @e[type=!player]", "gamemode survival", "effect give @s minecraft:fire_resistance 100000 0 true", "tp @s 0.5 -60 -12.5 0 10", "groid paimon true");
        AutoShot.wait(140);
        cmd("groid paimon phase 2", "groid paimon move starfall_chain");
        shot("paimon_m_starfall_chain_1.png", null, 20);
        shot("paimon_m_starfall_chain_2.png", null, 25);
        shot("paimon_m_starfall_chain_3.png", null, 25);
        AutoShot.wait(60);
        cmd("fill 0 -60 -13 0 -55 -13 minecraft:stone", "tp @s 0.5 -54 -12.5 0 20", "groid paimon move crown_breaker");
        shot("paimon_m_crown_breaker_1.png", null, 10);
        shot("paimon_m_crown_breaker_2.png", null, 10);
        shot("paimon_m_crown_breaker_3.png", null, 12);
        AutoShot.wait(40);
        cmd("gamemode creative", "kill @e[type=!player]");
        AutoShot.wait(20);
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

    /** Each row: the working, the tick of the first frame (its wind-up drawn), the tick of the second (it lands), and the wait after. Camera off to the side. */
    private static void film(String[][] plan, String prefix) {
        for (String[] w : plan) {
            int first = Integer.parseInt(w[1]), second = Integer.parseInt(w[2]), after = Integer.parseInt(w[3]);
            cmd("tp @s 24.5 -50 -12.5 facing 0.5 -58 0.5", "groid paimon move " + w[0]);
            shot(prefix + w[0] + "_a.png", null, first);                // shot() waits, then grabs
            shot(prefix + w[0] + "_b.png", null, second - first);
            AutoShot.wait(after);
        }
    }

    /**
     * Autoshot {@code ladder}: the altar's ladder (docs/AGE_OF_THE_OPEN_HAND.md 9.2). The Called Thing and the Lord of Gehinnom close up; then each called by a whole rite
     * (its rung forced) and fought in survival, resistance keeping the camera standing: its rise, its workings, the ward, the altar broken open, its death and the
     * altar unmade. Frames in run/screenshots/ladder_*.png.
     */
    static void ladderPlan() {
        AutoShot.wait(100);
        cmd("gamerule sendCommandFeedback false", "gamerule doMobSpawning false", "gamerule doDaylightCycle false", "time set noon", "gamemode creative",
                "effect give @s minecraft:resistance 100000 4 true", "tp @s 0.5 -60 0.5 0 5", "groid age on", "kill @e[type=!player]",
                "fill -30 -61 -30 30 -61 30 minecraft:grass_block");
        AutoShot.wait(40);
        String[] kinds = {"called_thing", "lord_of_gehinnom"};
        for (String k : kinds) {
            String at = "@e[type=groidcinematics:" + k + ",limit=1]";
            cmd("kill @e[type=!player]", "summon groidcinematics:" + k + " 0.5 -60 9.5 {NoAI:1b,Rotation:[180f,0f]}");
            AutoShot.wait(60);
            shot("ladder_" + k + "_front.png", "tp @s 0.5 -57.5 0.5 facing entity " + at + " eyes", 10);
            shot("ladder_" + k + "_side.png", "tp @s 8.5 -57.5 4.5 facing entity " + at + " eyes", 10);
            shot("ladder_" + k + "_back.png", "tp @s -3.5 -57 18.5 facing entity " + at + " eyes", 10);
        }
        for (String k : kinds) {
            String at = "@e[type=groidcinematics:" + k + ",limit=1]";
            cmd("kill @e[type=!player]", "gamemode creative", "tp @s 0.5 -60 0.5 0 5", "groid altar start");
            AutoShot.wait(20);
            cmd("groid altar rung " + (k.equals("lord_of_gehinnom") ? "lord" : k));
            AutoShot.wait(740);                                          // the whole Gathering, so the seals and the congregation stand
            cmd("groid altar call");
            AutoShot.wait(62);
            shot("ladder_" + k + "_1_rise.png", "tp @s 22.5 -55 0.5 facing 8.5 -57 0.5", 6);
            shot("ladder_" + k + "_2_risen.png", null, 40);
            // the fight: the escorts cleared so the frame is its own; the camera stands in water (fire never covers the frame) and turns to it each frame;
            // every working forced in turn (its awakening before the workings it only has then), three frames of each
            cmd("kill @e[type=groidcinematics:occultore]", "kill @e[type=groidcinematics:seeping]", "kill @e[type=groidcinematics:weaver]",
                    "kill @e[type=groidcinematics:gilded_occultore]", "kill @e[type=netherman:guardian]", "setblock 21 -59 6 minecraft:water",
                    "gamemode survival", "effect give @s minecraft:resistance 100000 4 true", "effect give @s minecraft:regeneration 100000 4 true",
                    "effect give @s minecraft:fire_resistance 100000 0 true");
            String[] moves = k.equals("called_thing")
                    ? new String[]{"flaying", "rake", "rush", "steps", "through", "hook", "spin", "horizon", "unbinding", "phantoms", "pounce"}
                    : new String[]{"brand", "fall", "backhand", "charge", "splitter", "stomp", "muster", "opens", "kneel", "grasp", "starfall", "chains"};
            for (String m : moves) {
                String face = "tp @s 21.5 -59 6.5 facing entity " + at + " feet";
                cmd(face, "groid altar move " + m);
                shot("ladder_" + k + "_3_" + m + "_1.png", face, 8);
                shot("ladder_" + k + "_3_" + m + "_2.png", face, 10);
                shot("ladder_" + k + "_3_" + m + "_3.png", face, 12);
                AutoShot.wait(50);
            }
            cmd("gamemode creative", "groid altar seal");
            AutoShot.wait(20);
            shot("ladder_" + k + "_4_ward.png", "tp @s 18.5 -56 4.5 facing entity " + at + " eyes", 10);
            cmd("groid altar seal", "groid altar seal", "groid altar seal");
            AutoShot.wait(60);
            shot("ladder_" + k + "_5_open.png", "tp @s 24.5 -54 0.5 facing entity " + at + " eyes", 10);
            cmd("groid altar status", "kill " + at);
            shot("ladder_" + k + "_6_death_a.png", null, 12);
            shot("ladder_" + k + "_6_death_b.png", null, 18);
            AutoShot.wait(260);
            shot("ladder_" + k + "_7_unmade.png", "tp @s 30.5 -50 0.5 facing 8.5 -58 0.5", 20);
            cmd("groid altar end");
            AutoShot.wait(40);
        }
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

    static void callingPlan(boolean mobsOnly) {
        AutoShot.wait(100);
        cmd("gamerule sendCommandFeedback false", "gamerule doMobSpawning false", "gamerule doDaylightCycle false", "time set noon", "gamemode creative",
                "effect give @s minecraft:resistance 100000 4 true", "tp @s 0.5 -60 0.5 0 5", "groid age on");
        AutoShot.wait(40);
        String[] kinds = {"occultore", "seeping", "weaver", "gilded_occultore", "believer", "bell_ringer"};
        double[] back = {7, 7, 8, 8, 4, 11};                                  // how far the camera stands off each (the Bell-Ringer is over four blocks tall)
        for (int i = 0; i < kinds.length; i++) {
            cmd("kill @e[type=!player]", "summon groidcinematics:" + kinds[i] + " 0.5 -60 9.5 {NoAI:1b,Rotation:[180f,0f]}");
            AutoShot.wait(60);
            shot("calling_mob_" + kinds[i] + "_front.png", "tp @s 0.5 -58.4 " + (9.5 - back[i]) + " facing entity @e[type=groidcinematics:" + kinds[i] + ",limit=1] eyes", 10);
            shot("calling_mob_" + kinds[i] + "_side.png", "tp @s " + (0.5 + back[i] * 0.8) + " -58.6 " + (9.5 - back[i] * 0.6) + " facing entity @e[type=groidcinematics:" + kinds[i] + ",limit=1] eyes", 10);
        }
        cmd("kill @e[type=!player]", "summon groidcinematics:hierophant 0.5 -60 9.5 {NoAI:1b,Rotation:[180f,0f]}");
        AutoShot.wait(40);
        shot("calling_mob_hierophant_front.png", "tp @s 0.5 -56.0 -3.5 facing entity @e[type=groidcinematics:hierophant,limit=1] eyes", 10);
        shot("calling_mob_hierophant_back.png", "tp @s 0.5 -56.5 24.5 facing entity @e[type=groidcinematics:hierophant,limit=1] eyes", 10);
        shot("calling_mob_hierophant_side.png", "tp @s 14.5 -56.5 9.5 facing entity @e[type=groidcinematics:hierophant,limit=1] eyes", 10);
        cmd("kill @e[type=!player]");
        if (mobsOnly) return;
        // the Calling
        cmd("tp @s 0.5 -60 0.5 0 5", "groid altar start");
        AutoShot.wait(60);
        shot("calling_1_circle.png", "tp @s 30.5 -48 14.5 facing 8.5 -59 0.5", 180);
        shot("calling_2_altar.png", null, 200);
        shot("calling_2b_congregation.png", "tp @s 8.5 -56.5 15.5 facing 8.5 -57 -6.5", 40);
        shot("calling_3_seals.png", "tp @s 26.5 -50 18.5 facing 8.5 -58 0.5", 160);
        shot("calling_3b_above.png", "tp @s 8.5 -36 14.5 facing 8.5 -60 0.5", 20);
        shot("calling_4_rite.png", "tp @s 22.5 -55.5 9.5 facing 8.5 -57 -2.5", 140);
        shot("calling_4b_bell.png", "tp @s 13.5 -57 -0.5 facing 8.5 -56 -6.5", 30);
        cmd("groid altar call");
        AutoShot.wait(120);
        shot("calling_5_called.png", "tp @s 24.5 -53 0.5 facing 8.5 -57 0.5", 40);
        shot("calling_6_hierophant.png", "tp @s 17.5 -56 6.5 facing 8.5 -55 0.5", 60);
        shot("calling_6b_gilded.png", "tp @s 22.5 -55 -12.5 facing entity @e[type=groidcinematics:gilded_occultore,limit=1] eyes", 10);
        cmd("groid altar seal");
        AutoShot.wait(30);
        shot("calling_7_seal_broken.png", "tp @s 22.5 -55 8.5 facing 8.5 -57 0.5", 20);
        cmd("groid altar seal", "groid altar seal", "groid altar seal");
        AutoShot.wait(80);
        shot("calling_8_open.png", "tp @s 18.5 -56 0.5 facing 8.5 -58 0.5", 20);
        cmd("groid altar grow 40");
        AutoShot.wait(260);
        shot("calling_9_grown.png", "tp @s 52.5 -35 0.5 facing 8.5 -58 0.5", 30);
        shot("calling_10_grown_wide.png", "tp @s 30.5 -57.4 18.5 facing 8.5 -58 0.5", 30);
        cmd("kill @e[type=groidcinematics:hierophant]");
        AutoShot.wait(60);
        cmd("groid altar status");
        AutoShot.wait(300);
        shot("calling_11_restored.png", "tp @s 30.5 -50 0.5 facing 8.5 -58 0.5", 20);
        cmd("groid altar status");
        AutoShot.wait(20);
    }
}
