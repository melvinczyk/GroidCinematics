package com.groid.cinematics.cinema.dev;

import com.groid.cinematics.GroidCinematics;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Dev test for the ported bosses ({@code -Pautoshot=ported}, docs/THIRD_PARTY.md): on a flat world each one is summoned in front of a survival player
 * who cannot die, left to fight for a while (frames {@code ported_<boss>_a|b}), its health logged, then removed; then each ported arena is placed
 * and framed. Read it with {@code grep porttest run/logs/latest.log}.
 */
final class PortShots {
    /** id, summon command (relative to the player), frame name, extra ticks before the first frame (the Devourer's summon ritual runs 410). */
    private static final String[][] BOSSES = {
            {"groidcinematics:infinity_golem", "summon groidcinematics:infinity_golem 0.5 -60 4.5", "golem"},
            {"groidcinematics:nightlord", "groid soulslike nightlord spawn", "nightlord"},
            {"groidcinematics:melkor", "groid soulslike melkor spawn", "melkor"},
            {"groidcinematics:slopstrocity", "summon groidcinematics:slopstrocity 0.5 -60 6.5", "slopstrocity"},
            {"groidcinematics:abyssal_corrupter", "summon groidcinematics:abyssal_corrupter 0.5 -60 4.5", "abyssal"},
            {"groidcinematics:devourer_head", "groid devourer summon", "devourer", "460"},
    };
    /** The Cinder bosses ({@code -Pautoshot=portedcinder}): Souls Like Bosses 1.1.2, with their arenas below. */
    private static final String[][] CINDER = {
            {"groidcinematics:abyss_watcher", "groid soulslike abyss_watcher spawn", "abyss_watcher"},
            {"groidcinematics:soul_of_cinder", "groid soulslike soul_of_cinder spawn", "soul_of_cinder"},
            {"groidcinematics:lothric", "groid soulslike lothric spawn", "lothric"},
            {"groidcinematics:time_eraser", "groid soulslike time_eraser spawn", "time_eraser"},
    };
    /** The second batch ({@code -Pautoshot=portednew}): the Ancient Wraith (needs vzling), and the post-Azazel null mobs. */
    private static final String[][] NEW = {
            {"groidcinematics:ancient_wraith", "execute positioned ~ ~ ~14 run groid wraith summon", "wraith"},
            {"groidcinematics:latcher", "execute positioned ~ ~ ~8 run groid null summon latcher 3", "latcher"},
            {"groidcinematics:winged", "execute positioned ~ ~ ~8 run groid null summon winged 3", "winged"},
            {"groidcinematics:whettled", "execute positioned ~ ~ ~8 run groid null summon whettled 3", "whettled"},
    };

    /** {@code -Pautoshot=portedarch}: Archaion's mobs one at a time, the Last of Deepslate awake, then the Ancient Keep laid out. */
    private static final String[][] ARCH = {
            {"groidcinematics:last_of_deepslate", "execute positioned ~ ~ ~22 run groid archaion summon lod", "arch_lod", "200"},
            {"groidcinematics:deepslate_sentinel", "execute positioned ~ ~ ~12 run groid archaion summon sentinel", "arch_sentinel"},
            {"groidcinematics:haunter", "execute positioned ~ ~ ~8 run groid archaion summon haunter", "arch_haunter"},
            {"groidcinematics:brave", "execute positioned ~ ~ ~8 run groid archaion summon brave", "arch_brave"},
            {"groidcinematics:grimoray", "execute positioned ~ ~2 ~8 run groid archaion summon grimoray", "arch_grimoray"},
            {"groidcinematics:wight", "execute positioned ~ ~ ~7 run groid archaion summon wight", "arch_wight"},
            {"groidcinematics:slated", "execute positioned ~ ~ ~7 run groid archaion summon slated", "arch_slated"},
    };

    /** {@code -Pautoshot=portedast}: Asterion's arena laid out, a ruin beside it, then the Minotaur's fight (frames at the gate, mid fight and late). */
    private static void asterion() {
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "gamerule doMobSpawning false");
            AutoShot.cmd(p, "gamerule doDaylightCycle false");
            AutoShot.cmd(p, "time set noon");
            AutoShot.cmd(p, "gamemode survival");
            AutoShot.cmd(p, "effect give @s resistance infinite 255 true");
            AutoShot.cmd(p, "effect give @s regeneration infinite 255 true");
            AutoShot.cmd(p, "forceload add -64 -64 64 64");
            return true;
        });
        AutoShot.wait(60);
        AutoShot.step((mc, p) -> { log("arena"); AutoShot.cmd(p, "groid asterion arena"); return true; });
        AutoShot.wait(400);
        AutoShot.step((mc, p) -> { AutoShot.cmd(p, "tp @s 0.5 75 70.5 180 35"); return true; });
        AutoShot.wait(80);
        AutoShot.step((mc, p) -> { AutoShot.grab(mc, "ported_ast_arena.png"); return true; });
        AutoShot.step((mc, p) -> { AutoShot.cmd(p, "tp @s 0.5 56 -5 180 8"); return true; });
        AutoShot.wait(60);
        AutoShot.step((mc, p) -> { AutoShot.grab(mc, "ported_ast_inside.png"); log("fight"); AutoShot.cmd(p, "groid asterion fight"); return true; });
        AutoShot.wait(260);
        AutoShot.step((mc, p) -> { hp(p, "groidcinematics:asterion_minotaur", "gate"); AutoShot.grab(mc, "ported_ast_fight_a.png"); return true; });
        AutoShot.wait(400);
        AutoShot.step((mc, p) -> { hp(p, "groidcinematics:asterion_minotaur", "mid"); AutoShot.grab(mc, "ported_ast_fight_b.png"); return true; });
        AutoShot.wait(400);
        AutoShot.step((mc, p) -> { hp(p, "groidcinematics:asterion_minotaur", "late"); AutoShot.grab(mc, "ported_ast_fight_c.png"); return true; });
    }

    /** {@code -Pautoshot=portedmech}: the Mech Monstrosity alone (it fights for a good while: a long second frame). */
    private static final String[][] MECH = {
            {"groidcinematics:mech_monstrosity", "execute positioned ~ ~ ~14 run groid mechmonstrosity summon", "mech"},
    };

    /** {@code -Pautoshot=portedshow}: each new body stood still ({@code NoAI}) in front of the camera for a clean frame: id, distance ahead, height, pitch. */
    private static final String[][] SHOW = {
            {"ancient_wraith", "9", "0", "5"}, {"soul_skeleton", "4", "0", "10"},
            {"latcher", "5", "1", "5"}, {"winged", "5", "1", "5"}, {"whettled", "5", "1", "5"},
    };

    /** {@code -Pautoshot=portedme}: the four ported Monster Expansion mobs, one after another (a long second and third frame: they fight). */
    /** {@code -Pautoshot=portedmem}: the memory bosses ported from Lu's More Bosses and Call From The Depth (added/morebosses, added/cftd): each summoned 20 blocks ahead, a frame early and a frame late. */
    private static final String[][] MEM = {
            {"groidcinematics:mb_copper_monstrosity", "execute positioned ~ ~ ~20 run groid mb summon copper_monstrosity", "mb_copper", "100"},
            {"groidcinematics:cf_agonysoul", "execute positioned ~ ~ ~16 run groid cf summon agony_soul", "cf_agony", "100"},
            {"groidcinematics:cf_injured_ancient_guard", "execute positioned ~ ~ ~16 run groid cf summon marble_guardian", "cf_marble", "100"},
            {"groidcinematics:cf_deepdarkestspawn", "execute positioned ~ ~ ~20 run groid cf summon deep_darkest_spawn", "cf_spawn1", "100"},
            {"groidcinematics:cf_deepdarkestspwansecondphase", "execute positioned ~ ~ ~20 run groid cf summon deep_darkest_spawn_two", "cf_spawn2", "100"},
    };

    private static final String[][] ME = {
            {"groidcinematics:skrythe", "execute positioned ~ ~ ~22 run groid monsterexpansion summon skrythe", "me_skrythe", "300"},
            {"groidcinematics:rhyza", "execute positioned ~ ~ ~16 run groid monsterexpansion summon rhyza", "me_rhyza", "300"},
            {"groidcinematics:rakoth", "execute positioned ~ ~ ~18 run groid monsterexpansion summon rakoth", "me_rakoth", "300"},
            {"groidcinematics:leivekilth", "execute positioned ~ ~ ~26 run groid monsterexpansion summon leivekilth", "me_leivekilth", "300"},
    };

    /** {@code -Pautoshot=portedant}: the twelve Antarchy Beasts, one after another (a long second frame: they fight). */
    private static final String[][] ANT = {
            {"groidcinematics:antarchy_basilisk", "execute positioned ~ ~ ~14 run groid antarchy summon basilisk", "ant_basilisk", "100"},
            {"groidcinematics:antarchy_hercules_beetle", "execute positioned ~ ~ ~14 run groid antarchy summon hercules_beetle", "ant_hercules", "100"},
            {"groidcinematics:antarchy_mantis", "execute positioned ~ ~ ~12 run groid antarchy summon mantis", "ant_mantis", "100"},
            {"groidcinematics:antarchy_manticore", "execute positioned ~ ~ ~10 run groid antarchy summon manticore", "ant_manticore", "100"},
            {"groidcinematics:antarchy_spit_bug", "execute positioned ~ ~ ~12 run groid antarchy summon spit_bug", "ant_spitbug", "100"},
            {"groidcinematics:antarchy_springbug", "execute positioned ~ ~ ~14 run groid antarchy summon springbug", "ant_springbug", "100"},
            {"groidcinematics:antarchy_stratoshark", "execute positioned ~ ~3 ~12 run groid antarchy summon stratoshark", "ant_stratoshark", "100"},
            {"groidcinematics:antarchy_emperor_scorpion", "execute positioned ~ ~ ~16 run groid antarchy summon emperor_scorpion", "ant_emperor", "100"},
            {"groidcinematics:antarchy_nightmare", "execute positioned ~ ~ ~16 run groid antarchy summon nightmare", "ant_nightmare", "100"},
            {"groidcinematics:antarchy_kraken", "execute positioned ~ ~ ~40 run groid antarchy summon kraken", "ant_kraken", "100"},
            {"groidcinematics:antarchy_king", "execute positioned ~ ~ ~45 run groid antarchy summon king", "ant_king", "100"},
            {"groidcinematics:antarchy_queen", "execute positioned ~ ~ ~45 run groid antarchy summon queen", "ant_queen", "100"},
    };

    /** {@code -Pautoshot=portedkotm}: the KOTM mobs, one after another, each move forced in turn with a frame: type, summon, label, wait, moves ("" for none), frames per move at 10 ticks. */
    private static final String[][] KOTM = {
            {"groidcinematics:kotm_grugantuar", "execute positioned ~ ~ ~14 run groid kotm summon grugantuar", "kotm_grugantuar", "20", "smash,uppercut,push,sweep,launch,drive,jump,block,beam"},
            {"groidcinematics:kotm_dragan", "execute positioned ~ ~ ~16 run groid kotm summon dragan", "kotm_dragan", "20", "swipe,impale,buzzsaw,whirl,laser,roar,charge"},
            {"groidcinematics:kotm_nectra", "execute positioned ~ ~ ~14 run groid kotm summon nectra", "kotm_nectra", "20", "scratch,sting,spin,cloud,roar"},
            {"groidcinematics:kotm_anglopine", "execute positioned ~ ~ ~16 run groid kotm summon anglopine", "kotm_anglopine", "20", "burst,flurry,roll,roar"},
            {"groidcinematics:kotm_titanosalmon", "execute positioned ~ ~ ~18 run groid kotm summon titanosalmon", "kotm_titanosalmon", "20", "lash,gust,slam"},
            {"groidcinematics:kotm_anguirus", "execute positioned ~ ~ ~14 run groid kotm summon anguirus", "kotm_anguirus", "20", "wake,stomp,bash,pit,pits"},
            {"groidcinematics:kotm_fish_nectra", "execute positioned ~ ~ ~14 run groid kotm summon fish_nectra", "kotm_fish_nectra", "20", "hex,sting,double,rays"},
            {"groidcinematics:kotm_kinghog", "execute positioned ~ ~ ~20 run groid kotm summon kinghog", "kotm_kinghog", "20", "swing,roar,fling,ferral,bellow,beat,punch,charge"},
            {"groidcinematics:kotm_nostarion", "execute positioned ~ ~ ~18 run groid kotm summon nostarion", "kotm_nostarion", "20", "gore,roar,ability,bellow,punch,fly,gift"},
            {"groidcinematics:kotm_grumpzilla", "execute positioned ~ ~ ~22 run groid kotm summon grumpzilla", "kotm_grumpzilla", "20", "smash,crush,shove,roar,atomic,sprint"},
            {"groidcinematics:kotm_lucimus", "execute positioned ~ ~ ~20 run groid kotm summon lucimus", "kotm_lucimus", "20", "bite,shove,burst,stars"},
            {"groidcinematics:kotm_jet_oxuwar", "execute positioned ~ ~ ~14 run groid kotm summon jet_oxuwar", "kotm_jet_oxuwar", "20", "kick,flurry,launch,punch,battle_cry"},
            {"groidcinematics:kotm_vissiyah_phase_one", "execute positioned ~ ~ ~8 run groid kotm summon vissiyah_phase_one", "kotm_vissiyah_phase_one", "20", ""},
            {"groidcinematics:kotm_vissiyah_phase_two", "execute positioned ~ ~ ~10 run groid kotm summon vissiyah_phase_two", "kotm_vissiyah_phase_two", "20", ""},
            {"groidcinematics:kotm_vissiyah_phase_three", "execute positioned ~ ~ ~12 run groid kotm summon vissiyah_phase_three", "kotm_vissiyah_phase_three", "20", "evolve"},
            {"groidcinematics:kotm_vissiyah", "execute positioned ~ ~ ~24 run groid kotm summon vissiyah", "kotm_vissiyah", "20", "sweep,slam,skyblasts,beam,quake"},
            {"groidcinematics:kotm_king_gumborah", "execute positioned ~ ~ ~28 run groid kotm summon king_gumborah", "kotm_king_gumborah", "20", ""},
    };

    /**
     * {@code -Pautoshot=kotmfx}: the KOTM beasts' new attacks (the combat brain's, KotmBeast.registerAttacks), each forced in turn with three frames as it
     * plays out, mobGriefing on (the ground thrown up is part of it), chat off. Set {@code -Dkotm.only=grumpzilla,vissiyah} to film a few.
     */
    private static final String[][] KOTMFX = {
            {"groidcinematics:kotm_grugantuar", "execute positioned ~ ~ ~18 run groid kotm summon grugantuar", "fx_grugantuar", "20", "tesla_burst,homing_missiles,grab_slam,energy_shield"},
            {"groidcinematics:kotm_grumpzilla", "execute positioned ~ ~ ~30 run groid kotm summon grumpzilla", "fx_grumpzilla", "20", "atomic_sweep,sculk_fissure,marching_quake,grab_crush"},
            {"groidcinematics:kotm_vissiyah", "execute positioned ~ ~ ~32 run groid kotm summon vissiyah", "fx_vissiyah", "20", "strafing_run,tail_spines,spine_recall,wing_buffet"},
            {"groidcinematics:kotm_jet_oxuwar", "execute positioned ~ ~ ~18 run groid kotm summon jet_oxuwar", "fx_jet_oxuwar", "20", "rocket_fist,gun_run,sentry,lightning_rod"},
            {"groidcinematics:kotm_kinghog", "execute positioned ~ ~ ~22 run groid kotm summon kinghog", "fx_kinghog", "20", "bull_rush,grab_throw,magma_fissure,marching_fists"},
            {"groidcinematics:kotm_dragan", "execute positioned ~ ~ ~20 run groid kotm summon dragan", "fx_dragan", "20", "string_impale,saw_disc,saber_boomerang,parry"},
            {"groidcinematics:kotm_anglopine", "execute positioned ~ ~ ~18 run groid kotm summon anglopine", "fx_anglopine", "20", "roll,quill_call,lure,burrow"},
            {"groidcinematics:kotm_titanosalmon", "execute positioned ~ ~ ~20 run groid kotm summon titanosalmon", "fx_titanosalmon", "20", "flood,breach,tail_slap,spawn"},
            {"groidcinematics:kotm_nostarion", "execute positioned ~ ~ ~20 run groid kotm summon nostarion", "fx_nostarion", "20", "sapling,antler_toss,root_snare,petal_drift"},
            {"groidcinematics:kotm_anguirus", "execute positioned ~ ~ ~16 run groid kotm summon anguirus", "fx_anguirus", "20", "spoil,sniff_and_dig,back_spines,pit"},
            {"groidcinematics:kotm_fish_nectra", "execute positioned ~ ~ ~16 run groid kotm summon fish_nectra", "fx_fish_nectra", "20", "sigils,antenna_rays,mirror,hex"},
            {"groidcinematics:kotm_nectra", "execute positioned ~ ~ ~16 run groid kotm summon nectra", "fx_nectra", "20", "drone_ring,drone_column,comb_cell,sting_dive"},
            {"groidcinematics:kotm_lucimus", "execute positioned ~ ~ ~24 run groid kotm summon lucimus", "fx_lucimus", "20", "constellation,tentacles,gate,eclipse"},
            {"groidcinematics:kotm_caligan", "execute positioned ~ ~ ~30 run groid kotm summon caligan", "fx_caligan", "90", "claw,slash,double_slash,buzz_saw,twister,flying_saw,lazer,shotgun,roar"},
            {"groidcinematics:kotm_skewdan", "execute positioned ~ ~ ~20 run groid kotm summon skewdan", "fx_skewdan", "20", "claw,swipe,rend,wing_sweep,fire_breath,roar_slam"},
            {"groidcinematics:kotm_titanoserpant", "execute positioned ~ ~ ~18 run groid kotm summon titanoserpant", "fx_titanoserpant", "60", "bite,claw,tail_whip,spin,sonar,roar_shove"},
            {"groidcinematics:kotm_king_gumborah", "execute positioned ~ ~ ~34 run groid kotm summon king_gumborah", "fx_king_gumborah", "60", "lightning_storm,gum_wall,toss,crush,eagledrop,kicklaugh"},
    };

    private static String[][] kotmfx() {
        String only = System.getProperty("kotm.only", "");
        if (only.isEmpty()) return KOTMFX;
        java.util.List<String> want = java.util.List.of(only.split(","));
        return java.util.Arrays.stream(KOTMFX).filter(b -> want.contains(b[2].substring(3))).toArray(String[][]::new);
    }

    private PortShots() {}

    /** {@code -Pkotmcam}: kotmall films a stand-in husk taking each move, from high up to one side, instead of the player from behind. */
    private static final boolean CAM = Boolean.getBoolean("kotm.cam");

    /** Each named move of the mob in front, with a frame just after its wind-up; the player is healed and put back between. */
    private static void kotmMoves(String[] b) {
        if (AutoShot.mode().equals("kotmall")) { kotmAll(b); return; }
        if (AutoShot.mode().equals("kotmfx")) {
            AutoShot.step((mc, p) -> { AutoShot.cmd(p, "gamerule mobGriefing true"); AutoShot.cmd(p, "gamerule sendCommandFeedback false");
                AutoShot.cmd(p, "effect give @s fire_resistance infinite 0 true"); mc.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_BACK); return true; });
            for (String move : b[4].isEmpty() ? new String[0] : b[4].split(",")) {
                AutoShot.step((mc, p) -> { AutoShot.cmd(p, "tp @s 0.5 -60 -14.5 0 0"); AutoShot.cmd(p, "groid kotm move " + move); log("move " + b[2] + " " + move); return true; });
                for (int f : move.contains("arc") || move.contains("lightning") || move.contains("storm") || move.contains("tesla") ? new int[]{12, 6, 8} : new int[]{10, 16, 22}) {
                    AutoShot.wait(f);
                    String n = "kfx_" + b[2].substring(3) + "_" + move + "_" + f;
                    AutoShot.step((mc, p) -> { AutoShot.grab(mc, n + ".png"); return true; });
                }
                AutoShot.wait(move.contains("breath") || move.contains("beam") || move.contains("laser") || move.contains("sweep") || move.contains("shield") || move.contains("guard") || move.equals("cataclysm") ? 90 : 50);
                AutoShot.step((mc, p) -> { AutoShot.cmd(p, "effect give @s instant_health 1 10 true"); hp(p, b[0], "3s"); return true; });
            }
            return;
        }
        AutoShot.step((mc, p) -> { AutoShot.cmd(p, "gamerule mobGriefing false"); return true; });
        for (String move : b[4].isEmpty() ? new String[0] : b[4].split(",")) {
            AutoShot.step((mc, p) -> { AutoShot.cmd(p, "tp @s 0.5 -60 -14.5 0 10"); AutoShot.cmd(p, "groid kotm move " + move); return true; });
            AutoShot.wait(14);
            AutoShot.step((mc, p) -> { log("move " + b[2] + " " + move); AutoShot.grab(mc, "ported_" + b[2] + "_m_" + move + ".png"); return true; });
            AutoShot.wait(move.equals("beam") ? 130 : 50);
            AutoShot.step((mc, p) -> { hp(p, b[0], "3s"); return true; });
        }
    }

    /**
     * {@code -Pautoshot=kotmall}: every move the beast has (its {@code moveNames()}: the original's, the brain's, the signatures), read off the live
     * entity and forced in turn, third person behind the player, six frames each, then a heal and the beast put back. Frames
     * {@code kall_<beast>_<move>_<n>.png}; {@code -Dkotm.only=} narrows the beasts as for kotmfx.
     */
    private static void kotmAll(String[] b) {
        AutoShot.step((mc, p) -> { AutoShot.cmd(p, "gamerule mobGriefing true"); AutoShot.cmd(p, "gamerule sendCommandFeedback false");
            com.groid.cinematics.added.kotm.KotmBeast.brainOff = true;          // only the forced moves: the beasts' own picking would muddy the frames
            AutoShot.cmd(p, "gamerule doInsomnia false"); AutoShot.cmd(p, "kill @e[type=phantom]");      // phantoms flew into every frame
            AutoShot.cmd(p, "effect give @s fire_resistance infinite 0 true");
            mc.options.setCameraType(CAM ? net.minecraft.client.CameraType.FIRST_PERSON : net.minecraft.client.CameraType.THIRD_PERSON_BACK); return true; });
        // King Gumborah's own moves are long (the eagle drop climbs, swoops, grabs and drops) and refuse while another plays: filmed longer, asked till it takes them
        boolean gum = b[0].endsWith("king_gumborah");
        int[] frames = gum ? new int[] {10, 30, 55, 85, 120, 170} : new int[] {8, 18, 30, 46, 70, 96};     // the last two for the long ones (a vent, the Annihilator at 88)
        int span = gum ? 230 : 130;
        int[] st = {0, -1, 0};              // move index, tick in move, tries
        java.util.List<String> list = new java.util.ArrayList<>();
        AutoShot.step((mc, p) -> {
            if (st[1] == -1 && list.isEmpty()) {
                var beast = p.serverLevel().getEntitiesOfClass(com.groid.cinematics.added.kotm.KotmBeast.class, p.getBoundingBox().inflate(96)).stream().findFirst();
                if (beast.isPresent()) list.addAll(beast.get().moveNames());
                else if (!b[4].isEmpty()) list.addAll(java.util.List.of(b[4].split(",")));
                String only = System.getProperty("kotm.moves", "");          // -Pkotmmoves=a,b: only these of each beast's moves
                if (!only.isEmpty()) list.retainAll(java.util.List.of(only.split(",")));
                log("kotmall " + b[2] + " moves " + list);
                if (list.isEmpty()) return true;
            }
            if (st[0] >= list.size()) return true;
            String move = list.get(st[0]);
            if (st[1] == -1) {
                if (!CAM) AutoShot.cmd(p, "tp @s 0.5 -60 -14.5 0 8");
                if (gum) {
                    if (st[2]++ % 10 != 0) return false;     // asked every half second
                    // on the server's thread (this runs on the client's): the mod's own way to force a move, stop what it is doing and come down first;
                    // no commander, so the grabs may take the player (they never take the one who asks)
                    String err = p.getServer().submit(() -> {
                        var g = p.serverLevel().getEntitiesOfClass(com.groid.cinematics.added.kotm.gumborah.KingGumborahEntity.class, p.getBoundingBox().inflate(128)).stream().findFirst().orElse(null);
                        if (g == null) return "gone";
                        g.command("stop", null);
                        if (g.isFlying()) g.command("land", null);
                        return g.command(move, null);
                    }).join();
                    if (err != null && st[2] < 400) {        // busy or still flying: again, for 20 s at most
                        if (st[2] == 1) log("move " + b[2] + " " + move + " waits: " + err);
                        return false;
                    }
                    st[2] = 0;
                    log("move " + b[2] + " " + move + (err == null ? "" : " refused: " + err));
                } else {
                    if (CAM) {                     // -Pkotmcam: a stand-in takes the move and the camera watches from above
                        AutoShot.cmd(p, "gamemode spectator");          // hangs where it is put, and no beast's foe
                        AutoShot.cmd(p, "tp @s -13.5 -47 -32.5 -30 24");
                        p.getServer().submit(() -> {
                            var lvl = p.serverLevel();
                            lvl.getEntitiesOfClass(net.minecraft.world.entity.monster.Husk.class, p.getBoundingBox().inflate(200)).forEach(net.minecraft.world.entity.Entity::discard);
                            var d = net.minecraft.world.entity.EntityType.HUSK.create(lvl);
                            if (d == null) return;
                            d.setNoAi(true);
                            d.setPersistenceRequired();
                            var hp = d.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH);
                            if (hp != null) hp.setBaseValue(1000);
                            d.setHealth(1000);
                            d.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE, -1, 3, false, false));
                            d.moveTo(0.5, -60, -14.5, 0, 0);
                            lvl.addFreshEntity(d);
                            lvl.getEntitiesOfClass(com.groid.cinematics.added.kotm.KotmBeast.class, p.getBoundingBox().inflate(200)).forEach(k -> k.setTarget(d));
                        }).join();
                    }
                    AutoShot.cmd(p, "groid kotm move " + move);
                    log("move " + b[2] + " " + move);
                }
                st[1] = 0;
                return false;
            }
            st[1]++;
            for (int i = 0; i < frames.length; i++)
                if (st[1] == frames[i]) AutoShot.grab(mc, "kall_" + b[2] + "_" + move + "_" + (i + 1) + ".png");
            if (st[1] >= span) {
                AutoShot.cmd(p, "effect give @s instant_health 1 10 true");
                hp(p, b[0], move);
                AutoShot.cmd(p, "execute as @e[type=" + b[0] + "] run tp @s 0.5 -60 " + (-14.5 + Double.parseDouble(b[1].replaceAll(".*~ ~ ~(\\d+).*", "$1"))) + " 180 0");
                st[0]++;
                st[1] = -1;
            }
            return false;
        });
        if (gum) {                          // then a minute of it fighting on its own: the log names what it picks ([gumtest])
            int[] t = {0};
            AutoShot.step((mc, p) -> {
                if (t[0] == 0) {
                    log("kotmall " + b[2] + " free fight");
                    AutoShot.cmd(p, "gamemode survival");          // a creative player is nobody's target
                    AutoShot.cmd(p, "effect give @s resistance infinite 255 true");
                    AutoShot.cmd(p, "tp @s 0.5 -60 -14.5 0 8");
                }
                if (t[0] % 40 == 0) AutoShot.cmd(p, "effect give @s instant_health 1 10 true");
                if (t[0] % 100 == 0) {
                    int at = t[0];
                    p.getServer().execute(() -> p.serverLevel().getEntitiesOfClass(com.groid.cinematics.added.kotm.gumborah.KingGumborahEntity.class, p.getBoundingBox().inflate(128)).stream().findFirst()
                            .ifPresent(g -> log(String.format("free %d: target=%s flying=%s dist=%.1f action=%d", at, g.getTarget() == null ? "none" : g.getTarget().getType().toShortString(), g.isFlying(), g.distanceTo(p), g.action()))));
                }
                if (t[0] % 300 == 150) AutoShot.grab(mc, "kall_" + b[2] + "_free_" + (t[0] / 300 + 1) + ".png");
                return ++t[0] >= 1200;
            });
        }
        AutoShot.step((mc, p) -> { AutoShot.cmd(p, "kill @e[type=" + b[0] + "]"); AutoShot.cmd(p, "kill @e[type=!player]"); return true; });
        AutoShot.wait(20);
    }

    static void show() {
        AutoShot.wait(100);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "gamerule doMobSpawning false");
            AutoShot.cmd(p, "gamerule doDaylightCycle false");
            AutoShot.cmd(p, "time set noon");
            AutoShot.cmd(p, "gamemode survival");
            AutoShot.cmd(p, "effect give @s resistance infinite 255 true");
            AutoShot.cmd(p, "effect give @s regeneration infinite 255 true");
            AutoShot.cmd(p, "effect give @s levitation infinite 255 true");   // amplifier 255 holds the camera still in the air
            return true;
        });
        for (String[] b : SHOW) {
            AutoShot.step((mc, p) -> {
                AutoShot.cmd(p, "kill @e[type=!player]");
                AutoShot.cmd(p, "tp @s 0.5 -60 -14.5 0 " + b[3]);
                AutoShot.cmd(p, "summon groidcinematics:" + b[0] + " 0.5 " + (-60 + Integer.parseInt(b[2])) + " " + (-14.5 + Integer.parseInt(b[1])) + " {NoAI:1b,Rotation:[180f,0f]}");
                return true;
            });
            AutoShot.wait(50);
            AutoShot.step((mc, p) -> {                                  // some move off at once: the camera follows
                String e = "@e[type=groidcinematics:" + b[0] + ",limit=1,sort=nearest]";
                AutoShot.cmd(p, "execute at " + e + " run tp @s ~ ~" + (Integer.parseInt(b[2]) + 2) + " ~-" + b[1] + " facing entity " + e);
                return true;
            });
            AutoShot.wait(15);
            AutoShot.step((mc, p) -> { log("show " + b[0]); AutoShot.grab(mc, "show_" + b[0] + ".png"); return true; });
        }
    }

    private static void log(String s) {
        GroidCinematics.LOG.info("[porttest] {}", s);
    }

    /** Every Mech Monstrosity attack in turn ({@code groid mechmonstrosity attack <name>}): a frame near the start and one near the end, the boss's and the player's health logged. */
    private static final String[] MECH_ATTACKS = {"laser", "gatling", "tesla", "salvo", "emp", "a01", "a02", "a03", "a04", "a05", "a06", "a09", "a12", "a13", "a16", "a17"};

    private static boolean hitLog;

    private static void mech() {
        if (!hitLog) {
            hitLog = true;
            net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.entity.living.LivingAttackEvent e) -> {
                if (e.getEntity() instanceof net.minecraft.world.entity.player.Player && e.getSource().getEntity() != null)
                    log("hit " + ForgeRegistries.ENTITY_TYPES.getKey(e.getSource().getDirectEntity().getType()) + " -> player " + e.getAmount() + " (" + e.getSource().getMsgId() + ")");
            });
        }
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "gamerule sendCommandFeedback false");
            AutoShot.cmd(p, "gamerule logAdminCommands false");
            AutoShot.cmd(p, "summon villager 0.5 -60 -6.5 {NoAI:1b,Tags:[\"mechtarget\"],Health:100000f,Attributes:[{Name:\"generic.max_health\",Base:100000d}]}");     // the boss's target, so the camera can stand to the side
            AutoShot.cmd(p, "gamemode spectator");
            return true;
        });
        AutoShot.step((mc, p) -> { AutoShot.cmd(p, "tp @s 0.5 -60 -4.5 0 8"); AutoShot.cmd(p, "execute positioned ~ ~ ~14 run groid mechmonstrosity summon"); return true; });
        AutoShot.wait(60);
        if (System.getenv("MECH_FIGHT") != null) {                // the boss on its own for a while: it must find the player, walk up, and pick its moves
            AutoShot.step((mc, p) -> { AutoShot.cmd(p, "tp @s 26 -57.5 5 90 4"); return true; });
            for (int i = 0; i < 12; i++) {
                int n = i;
                AutoShot.wait(200);
                AutoShot.step((mc, p) -> { AutoShot.grab(mc, "mechfight_" + n + ".png"); hp(p, "groidcinematics:mech_monstrosity", "fight" + n); log("player hp " + p.getHealth()); return true; });
            }
            AutoShot.step((mc, p) -> { AutoShot.cmd(p, "groid mechmonstrosity cleanup"); return true; });
            return;
        }
        String env = System.getenv("MECH_ATTACKS");
        for (String a : env != null && !env.isEmpty() ? env.split(",") : MECH_ATTACKS) {
            AutoShot.step((mc, p) -> {
                AutoShot.cmd(p, "tp @s 26 -57.5 5 90 4");
                AutoShot.cmd(p, "execute as @e[type=groidcinematics:mech_monstrosity] run tp @s 0.5 -60 16.5 180 0");
                AutoShot.cmd(p, "groid mechmonstrosity attack " + a);
                log("attack " + a);
                return true;
            });
            int at = 0;
            for (int f = 1; f <= 4; f++) {
                int when = 20 + (f - 1) * 25;
                AutoShot.wait(when - at);
                at = when;
                int n = f;
                AutoShot.step((mc, p) -> { AutoShot.grab(mc, "mech_" + a + "_" + n + ".png"); return true; });
            }
            AutoShot.step((mc, p) -> { hp(p, "groidcinematics:mech_monstrosity", a); log("player " + a + ": " + p.getHealth() + " mech entities: " + mechCount(p)); return true; });
            AutoShot.wait(110);
        }
        AutoShot.step((mc, p) -> { AutoShot.cmd(p, "groid mechmonstrosity cleanup"); return true; });
    }

    private static int mechCount(net.minecraft.server.level.ServerPlayer p) {
        int n = 0;
        for (var level : p.getServer().getAllLevels())
            for (var e : level.getAllEntities()) if (e.getType().toString().contains("mech_")) n++;
        return n;
    }

    private static void hp(net.minecraft.server.level.ServerPlayer p, String id, String when) {
        p.getServer().execute(() -> {
            int n = 0;
            StringBuilder sb = new StringBuilder(id + " " + when + ":");
            for (var level : p.getServer().getAllLevels())
                for (var e : level.getAllEntities())
                    if (e instanceof LivingEntity l && id.equals(String.valueOf(ForgeRegistries.ENTITY_TYPES.getKey(l.getType())))) {
                        n++;
                        sb.append(String.format(" %.0f/%.0f%s", l.getHealth(), l.getMaxHealth(), l.isAlive() ? "" : " dead"));
                    }
            log(sb.append(n == 0 ? " NONE" : "").toString());
        });
    }

    /**
     * {@code -Pautoshot=antkraken|antking|antqueen} (docs/ANTARCHY_OVERHAUL.md): the boss over a pool, every move of its brain forced in turn (the
     * boss's own picking held off), third person behind the player, six frames each with the server's rig points shown as end rods; then a free
     * fight of 40 s, a frame every two seconds, the brain's picks in the log ({@code [antbrain]}). {@code -Dant.only=reel,undertow} narrows the moves.
     */
    private static void antBoss(String boss) {
        String type = "groidcinematics:antarchy_" + boss;
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "gamerule mobGriefing " + !(boss.equals("king") || boss.equals("queen")));     // their fireballs set the grass alight: the field burns and the moves cannot be read
            AutoShot.cmd(p, "effect give @s fire_resistance infinite 0 true");
            AutoShot.cmd(p, "gamerule sendCommandFeedback false");
            AutoShot.cmd(p, "tp @s 0.5 -60 4.5 0 10");                          // load the arena's chunks before filling it
            com.groid.cinematics.added.antarchy.brain.Mind.devHold = true;
            com.groid.cinematics.added.antarchy.brain.Mind.devRig = true;
            mc.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_BACK);
            return true;
        });
        AutoShot.wait(60);
        AutoShot.step((mc, p) -> {
            if (boss.equals("kraken")) {
                AutoShot.cmd(p, "fill -40 -63 14 40 -61 70 water");
                AutoShot.cmd(p, "fill -5 -60 -19 5 -57 -13 oak_planks hollow");      // a hut: the Uproot's answer to cover
            }
            AutoShot.cmd(p, "execute positioned 0.5 -60 34 run groid antarchy summon " + boss);
            if (boss.equals("stratoshark"))     // a pack: roles, the spiral
                for (int i = 0; i < 3; i++) AutoShot.cmd(p, "execute positioned " + (i * 4 - 4) + ".5 -54 30 run groid antarchy summon stratoshark");
            log("summon " + boss);
            return true;
        });
        AutoShot.wait(140);                   // the aggro roar
        String only = System.getProperty("ant.only", "");
        String[] moves = !only.isEmpty() ? only.split(",") : switch (boss) {
            case "kraken" -> new String[] {"swing_left", "swing_right", "grab", "slam", "reel", "undertow", "stormrods", "ink", "breach", "maelstrom", "uproot"};
            case "king" -> new String[] {"bite_combo", "head_sweep", "wing_buffet", "tail_hammer", "gilded_scales", "regal_cross", "succession_wall", "triune_sweep", "sovereign_dive", "coronation",
                    "pincer", "tail_flail_l", "tail_flail_r", "pin", "steam_rupture", "rampart", "ground_charge"};
            case "queen" -> new String[] {"void_maw", "gravity_downbeat", "tidal_lock", "wing_shear", "blink_strike", "event_horizon", "twelve_hours", "rewind",
                    "hour_falls", "echo_volley", "heavy_light", "orbit", "reversal"};
            case "nightmare" -> new String[] {"bite", "tail_spike", "eclipse", "swoop", "hag_ride", "night_terror"};
            case "basilisk" -> new String[] {"gaze", "bite", "strike", "coil", "shed"};
            case "emperor_scorpion" -> new String[] {"snap", "sting", "venom", "pin", "tail_sweep", "burrow"};
            case "hercules_beetle" -> new String[] {"bite", "horn_lift", "gale", "drop", "charge"};
            case "stratoshark" -> new String[] {"snap", "halo_throw", "breach", "dive", "feeding_spiral"};
            case "mantis" -> new String[] {"strike", "feint", "catch", "display"};
            case "manticore" -> new String[] {"bite", "sting", "quill_volley", "pounce"};
            case "springbug" -> new String[] {"ricochet", "stomp", "haul"};
            case "spit_bug" -> new String[] {"spit", "spray", "lob"};
            default -> new String[0];
        };
        for (String move : moves) {
            boolean swim = move.equals("maelstrom"), hut = move.equals("uproot"), under = move.equals("gravity_downbeat"), headReach = move.equals("void_maw") || move.equals("wing_shear"), tailReach = move.equals("tidal_lock"), close = move.equals("coil") || move.equals("tail_hammer") || move.equals("tail_spike") || move.equals("tail_sweep"), front = move.equals("pin") || move.equals("bite_combo") || move.equals("head_sweep") || move.equals("wing_buffet") || move.equals("stomp") || move.equals("spray") || move.equals("bite") || move.equals("sting") || move.equals("horn_lift") || move.equals("catch") || move.equals("feint") || move.equals("display") || move.equals("strike");     // close: 3 blocks behind it
            AutoShot.step((mc, p) -> {
                // within its reach (12 blocks off its centre on the shore), in the pool, or in the hut
                AutoShot.cmd(p, hut ? "tp @s 0.5 -60 -16 0 10" : swim ? "tp @s 0.5 -61.5 18 0 10"
                        : under || headReach || tailReach ? "execute as @e[type=" + type + ",limit=1,sort=nearest] at @s rotated ~ 0 positioned ^ ^ ^" + (under ? "1" : headReach ? "18" : "-31") + " run tp @p ~ -60 ~"
                        : close ? "execute as @e[type=" + type + ",limit=1,sort=nearest] at @s rotated ~ 0 positioned ^ ^ ^-3 run tp @p ~ -60 ~"
                        : front ? "execute as @e[type=" + type + ",limit=1,sort=nearest] at @s rotated ~ 0 positioned ^ ^ ^4 run tp @p ~ -60 ~"
                        : "execute at @e[type=" + type + ",limit=1,sort=nearest] positioned ~4 -60 ~-9 run tp @s ~ ~ ~");     // off its shoulder, ten blocks: in frame, inside a basilisk's gaze
                AutoShot.cmd(p, "execute as @s at @s run tp @s ~ ~ ~ facing entity @e[type=" + type + ",limit=1,sort=nearest] feet");
                if (!move.equals("gaze")) AutoShot.cmd(p, "execute as @s at @s run tp @s ~ ~ ~ ~-25 ~");     // the boss off to one side of the player, not behind it
                AutoShot.cmd(p, "groid antarchy move " + move);
                log("move " + boss + " " + move);
                return true;
            });
            for (int f : new int[] {8, 16, 24, 34, 48, 70}) {
                AutoShot.wait(f == 8 ? 8 : f - (f == 16 ? 8 : f == 24 ? 16 : f == 34 ? 24 : f == 48 ? 34 : 48));
                String n = "ant_" + boss + "_" + move + "_" + f;
                AutoShot.step((mc, p) -> { mc.gui.getChat().clearMessages(false); AutoShot.grab(mc, n + ".png"); return true; });
            }
            AutoShot.wait(40);
            AutoShot.step((mc, p) -> { AutoShot.cmd(p, "effect give @s instant_health 1 10 true"); hp(p, type, "3s"); return true; });
        }
        // the forced moves drag the fight down the field: start the free fight 12 blocks off the boss, not back at spawn (out of its follow range)
        AutoShot.step((mc, p) -> { com.groid.cinematics.added.antarchy.brain.Mind.devHold = false;
            AutoShot.cmd(p, "execute at @e[type=" + type + ",limit=1,sort=nearest] positioned ~ -60 ~-12 run tp @s ~ ~ ~"); log("free fight " + boss); return true; });
        for (int i = 0; i < 20; i++) {
            int n = i;
            AutoShot.wait(40);
            AutoShot.step((mc, p) -> {
                // a sidestep every frame, left twice then right (a dodging habit for its memory to learn), facing the boss
                AutoShot.cmd(p, "execute as @s at @s run tp @s ^" + (n % 3 == 2 ? "-3" : "3") + " ^ ^");
                AutoShot.cmd(p, "execute as @s at @s run tp @s ~ ~ ~ facing entity @e[type=" + type + ",limit=1,sort=nearest] feet");
                mc.gui.getChat().clearMessages(false);
                AutoShot.grab(mc, "ant_" + boss + "_free_" + n + ".png");
                hp(p, type, "f" + n);
                return true;
            });
        }
        AutoShot.step((mc, p) -> { com.groid.cinematics.added.antarchy.brain.Mind.devRig = false; return true; });
    }

    /** The Draugr Barrow's own (docs/proposals/DUNGEON_ROSTER_EXPANSION.md): each fights the player for 12 s with two Draugr beside it (the Jarl's
     *  wall, the Völva's bond and the chest's mending need them), a frame every 0.75 s; the Herald is set just under half health to take its head off. */
    private static void draugr() {
        String[][] mobs = {{"draugr_jarl", "summon groidcinematics:draugr_jarl ~ ~ ~8", "summon groidcinematics:mb_draugr ~-3 ~ ~10", "summon groidcinematics:mb_draugr ~3 ~ ~10"},
                {"wraith_lord", "summon groidcinematics:wraith_lord ~ ~ ~8"},
                {"frost_volva", "summon groidcinematics:frost_volva ~ ~ ~12", "summon groidcinematics:mb_draugr ~-2 ~ ~7"},
                {"skull_herald", "summon groidcinematics:skull_herald ~ ~ ~7", "summon groidcinematics:mb_skeleton_warrior ~4 ~ ~12"},
                {"cairnbearer", "summon groidcinematics:cairnbearer ~ ~ ~7", "summon groidcinematics:mb_draugr ~-3 ~ ~9"}};
        for (String[] m : mobs) {
            AutoShot.step((mc, p) -> { AutoShot.cmd(p, "tp @s 0.5 -60 -14.5 0 10"); return true; });
            AutoShot.wait(20);
            AutoShot.step((mc, p) -> { log("summon " + m[0]); for (int i = 1; i < m.length; i++) AutoShot.cmd(p, m[i]); return true; });
            for (int f = 0; f < 16; f++) {
                int n = f;
                AutoShot.wait(15);
                AutoShot.step((mc, p) -> {
                    if (n == 8 && m[0].equals("skull_herald")) AutoShot.cmd(p, "execute store result entity @e[type=groidcinematics:skull_herald,limit=1] Health float 0.45 run attribute @e[type=groidcinematics:skull_herald,limit=1] minecraft:generic.max_health get");     // to just under half, whatever the pack made its health
                    if (n == 15 && m[0].equals("skull_herald") && mc.getSingleplayerServer() != null) {
                        var lvl = mc.getSingleplayerServer().overworld();
                        long heads = 0, headless = 0;
                        for (var e : lvl.getAllEntities()) {
                            if (e instanceof com.groid.cinematics.memory.delve.draugr.HeraldHead) heads++;
                            if (e instanceof com.groid.cinematics.memory.delve.draugr.SkullHerald h && h.headless()) headless++;
                        }
                        log("skull_herald: " + headless + " headless, " + heads + " heads flying");
                    }
                    mc.gui.getChat().clearMessages(false);
                    AutoShot.grab(mc, "draugr_" + m[0] + "_" + (n < 10 ? "0" : "") + n + ".png");
                    return true;
                });
            }
            AutoShot.step((mc, p) -> { AutoShot.cmd(p, "kill @e[type=!player]"); return true; });
            AutoShot.wait(40);
        }
    }

    /** The Dwemer constructs (docs/delve/DWEMER.md): each fights the player for 12 s, a frame every 0.75 s; then a Roller with a Ballista behind it walls up. */
    private static void dwemer() {
        String[][] mobs = {{"sphere_prime", "summon groidcinematics:sphere_prime ~ ~ ~7"}, {"spider_queen", "summon groidcinematics:spider_queen ~ ~ ~8"},
                {"steam_ballista", "summon groidcinematics:steam_ballista ~ ~ ~12"}, {"arbiter", "summon groidcinematics:arbiter ~ ~ ~8"},
                {"brass_roller", "summon groidcinematics:brass_roller ~ ~ ~6 {Size:3}"},
                {"roller_wall", "summon groidcinematics:steam_ballista ~ ~ ~16", "summon groidcinematics:brass_roller ~2 ~ ~8 {Size:3}"}};
        for (String[] m : mobs) {
            AutoShot.step((mc, p) -> { AutoShot.cmd(p, "tp @s 0.5 -60 -14.5 0 10"); return true; });
            AutoShot.wait(20);
            AutoShot.step((mc, p) -> { log("summon " + m[0]); for (int i = 1; i < m.length; i++) AutoShot.cmd(p, m[i]); return true; });
            for (int f = 0; f < 16; f++) {
                int n = f;
                AutoShot.wait(15);
                AutoShot.step((mc, p) -> { AutoShot.grab(mc, "dwemer_" + m[0] + "_" + (n < 10 ? "0" : "") + n + ".png"); return true; });
            }
            AutoShot.step((mc, p) -> { AutoShot.cmd(p, "kill @e[type=!player]"); return true; });
            AutoShot.wait(40);
        }
    }

    static void plan() {
        AutoShot.wait(100);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "gamerule doMobSpawning false");
            AutoShot.cmd(p, "gamerule doDaylightCycle false");
            AutoShot.cmd(p, "time set noon");
            AutoShot.cmd(p, "gamemode survival");
            AutoShot.cmd(p, "effect give @s resistance infinite 255 true");
            AutoShot.cmd(p, "effect give @s regeneration infinite 255 true");
            AutoShot.cmd(p, "effect give @s saturation infinite 255 true");
            return true;
        });
        String mode = AutoShot.mode();
        if (mode.startsWith("ant") && !mode.equals("portedant")) { antBoss(mode.substring(3)); return; }
        if (mode.equals("portedmech")) mech();
        if (mode.equals("portedast")) asterion();
        if (mode.equals("dwemer")) { dwemer(); return; }
        if (mode.equals("draugr")) { draugr(); return; }
        for (String[] b : mode.equals("portedcinder") ? CINDER : mode.equals("portedarenas") || mode.equals("portedmech") || mode.equals("portedast") ? new String[0][] : mode.equals("portedme") ? ME : mode.equals("portedmem") ? MEM : mode.equals("portedant") ? ANT : mode.equals("portedkotm") ? KOTM : mode.equals("kotmfx") || mode.equals("kotmall") ? kotmfx() : mode.equals("portedarch") ? ARCH : mode.equals("portednew") ? NEW : BOSSES) {
            AutoShot.step((mc, p) -> { AutoShot.cmd(p, "tp @s 0.5 -60 -14.5 0 10"); return true; });
            AutoShot.wait(20);
            AutoShot.step((mc, p) -> { log("summon " + b[2]); AutoShot.cmd(p, b[1]); if (b[2].equals("arch_lod")) AutoShot.cmd(p, "groid archaion wake"); return true; });
            AutoShot.wait(5);
            AutoShot.step((mc, p) -> { AutoShot.cmd(p, "tp @s 0.5 -60 -14.5 0 10"); return true; });
            AutoShot.wait(55 + (b.length > 3 ? Integer.parseInt(b[3]) : 0));
            AutoShot.step((mc, p) -> { hp(p, b[0], "3s"); AutoShot.grab(mc, "ported_" + b[2] + "_a.png"); return true; });
            if (b.length > 4) kotmMoves(b);
            if (mode.equals("portedme")) AutoShot.step((mc, p) -> { AutoShot.cmd(p, "damage @e[type=" + b[0] + ",limit=1] 80 minecraft:player_attack by @p"); return true; });   // a hit from the player: the weak-point system answers
            AutoShot.wait(200);
            AutoShot.step((mc, p) -> { hp(p, b[0], "13s"); AutoShot.grab(mc, "ported_" + b[2] + "_b.png"); return true; });
            AutoShot.step((mc, p) -> {
                AutoShot.cmd(p, "kill @e[type=!player]");
                return true;
            });
            AutoShot.wait(60);
        }
        String[][] arenas = mode.equals("portedcinder") ? new String[][] {{"groid soulslike arena catacombs", "catacombs"}, {"groid soulslike arena kiln", "kiln"}, {"groid soulslike arena lothric", "lothric_castle"}} : mode.equals("portedast") || mode.equals("portedme") || mode.equals("portedmem") || mode.equals("portedkotm") || mode.equals("kotmfx") || mode.equals("kotmall") ? new String[0][] : mode.equals("portedarch") ? new String[][] {{"groid archaion keep", "archkeep"}} : mode.equals("portednew") || mode.equals("portedmech") ? new String[0][] : new String[][] {{"groid slopstrocity arena", "slop"}, {"groid soulslike arena keep", "keep"}, {"groid soulslike arena tree", "tree"}};
        int x = 400;
        for (String[] a : arenas) {
            int ax = x;
            AutoShot.step((mc, p) -> {
                AutoShot.cmd(p, "gamemode spectator");
                AutoShot.cmd(p, "time set noon");
                AutoShot.cmd(p, "forceload add " + (ax - 96) + " -96 " + (ax + 96) + " 96");     // the placement needs its chunks loaded
                AutoShot.cmd(p, "tp @s " + ax + " -50 0");
                return true;
            });
            AutoShot.wait(200);
            AutoShot.step((mc, p) -> { log("arena " + a[1]); AutoShot.cmd(p, a[0]); return true; });
            AutoShot.wait(400);
            boolean tree = a[1].equals("tree");                                                       // the Tree's crown is 210 across: frame it from afar
            AutoShot.step((mc, p) -> { AutoShot.cmd(p, tree ? "tp @s " + (ax + 120) + " 60 " + 120 + " 135 25" : "tp @s " + (ax - 45) + " -20 -45 -45 25"); return true; });
            AutoShot.wait(tree ? 300 : 120);
            AutoShot.step((mc, p) -> { AutoShot.grab(mc, "ported_arena_" + a[1] + ".png"); return true; });
            x += 400;
        }
    }
}
