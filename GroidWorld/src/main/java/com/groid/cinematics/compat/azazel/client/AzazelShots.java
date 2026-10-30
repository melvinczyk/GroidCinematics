package com.groid.cinematics.compat.azazel.client;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.compat.azazel.AzazelBeats;
import com.groid.cinematics.cinema.dev.AutoShot;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Dev: AutoShot's {@code azazel*} modes. The Chariot lives in the Lair of the Nether Mansion (Cult of Azazel's {@code mansion_boss}),
 * so that is where it is filmed: the real structure, placed in the Nether, the rite built on its nave floor, and the last block of it
 * placed by a player (the mod's own trigger), so the scene is proven on the mod's own way in.
 * <ul>
 * <li>Every mode but the scout and the ledger begins as a player does: the rite raises Paimon (his Summoning), he is felled, and his Ash
 *     runs into the Descent; only then is there a Chariot. ({@code azazelpaimon} films those three.)</li>
 * <li>{@code azazel}: all of it, in order: the rite; the Descent; the Mind Broken; the ledger; a bare re-form (what Entity
 *     Respawner makes) and the Descent again; the spawn command; a second death.</li>
 * <li>{@code azazeldescent}: the rite and its Descent only. {@code azazelfall}: the rite, the Descent, the death.</li>
 * <li>{@code azazeldeath}: only the Mind Broken (a Chariot made with the director silenced, then a last blow). {@code azazelphase}: the rite, the Descent, both phases.</li>
 * <li>{@code azazelscout}: the Lair from a few places.</li>
 * <li>{@code azazeltrial}: the rite, the Descent, the Mask Cracks and his trial: the player chained, let down, their gem copy, then the copy cut down.</li>
 * </ul>
 */
public final class AzazelShots {
    private AzazelShots() {}

    static final int X = 3000, Y = 40, Z = 3000;
    /** The rite's socle, in the middle of the Lair's great hall, the upper cathedral (world coordinates; y is found on the floor). */
    private static final int RX = X + 10, RZ = Z + 24;
    private static int floor = Integer.MIN_VALUE;
    /** The Lair as the mansion's jigsaw builds it round its boss hall: template, then its corner from the hall's ({@code mansion_boss}'s jigsaws). */
    private static final String[][] LAIR = {{"mansion_boss", "0", "0", "0"}, {"mansion_cave", "-48", "0", "0"}, {"mansion_entercity", "48", "0", "0"},
            {"mansion_city4", "0", "0", "-48"}, {"mansion_city1", "0", "0", "48"}, {"mansion_churchtop2", "0", "48", "0"}};

    public static void plan() {
        String mode = AutoShot.mode();
        if (mode.equals("azazelscout")) {
            scout();
            return;
        }
        if (mode.equals("azazelledger")) {
            ledger();
            return;
        }
        arrive();
        if (mode.equals("azazelfx")) {
            fx();
            return;
        }
        // Paimon always comes first: the dev world is new each run (no paimon_ash), and while he stands any Chariot coming into the world
        // (the rite, an egg, /summon) is answered by him instead. So every mode raises and fells him, and his Ash runs into the Descent.
        boolean filmPaimon = mode.equals("azazelpaimon");
        paimon(filmPaimon);
        if (mode.equals("azazeltrial")) {
            trial();
            return;
        }
        if (mode.equals("azazeldeath")) {
            // the death alone, for tuning it: a Chariot made with the director silenced, then a last blow
            AutoShot.step((mc, p) -> {
                AutoShot.cmd(p, "groid azazel purge");
                return true;
            });
            AutoShot.wait(20);
            quietChariot();
            death(1);
            return;
        }
        if (filmPaimon) {
            // the way a player meets them, filmed: Paimon's Summoning, his Ash, the Descent; then the Chariot's death
            death(1);
            return;
        }
        boolean all = mode.equals("azazel");
        if (mode.equals("azazelfight")) {
            fight();
            return;
        }
        if (mode.equals("azazeledicts")) {
            edicts();
            return;
        }

        if (all || mode.equals("azazelfall") || mode.equals("azazelphase")) {
            phases();
        }
        if (all || mode.equals("azazelfall")) {
            death(1);
        }
        if (all) {
            // what Entity Respawner makes: a bare Chariot where the last one stood
            reform();
            descent(2);
            // an egg or a command
            summonAgain();
            descent(3);
            death(2);
        }
    }

    // ------------------------------------------------------------------ azazelfx: his attacks, watched from the side

    private static int fxMoves;

    /**
     * Dev audit of his attacks ({@code -Pautoshot=azazelfx}), as {@code helvarfx}: no Paimon (his ledger flag set: he is ash) and no scene (the
     * director silenced while a bare Chariot is made), his own choosing off; each attack forced at its phase with the player stood where it wants
     * them (survival, a deep well of health refilled before each), and the frames taken in third person from behind the player, framing him. The pack's level and attribute datapacks are in the world, so the log's
     * {@code [azazel] hit} lines are the real numbers. Frames: {@code run/screenshots/az_fx_<n>_p<phase>_<move>_<tick>.png}.
     */
    private static void fx() {
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "gamerule sendCommandFeedback false");
            AutoShot.cmd(p, "groid azazel ledger set paimon_ash");
            AutoShot.cmd(p, "groid azazel auto off");
            AutoShot.cmd(p, "wisp off");
            return true;
        });
        AutoShot.wait(5);
        quietChariot();
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "groid azazel quiet on");            // no scene comes for him while filming (his phase scenes too)
            AutoShot.cmd(p, "groid azazel aggro");
            AutoShot.cmd(p, "attribute @s minecraft:generic.max_health base set 1024");
            AutoShot.cmd(p, "effect give @s minecraft:night_vision 100000 0 true");
            AutoShot.cmd(p, "effect give @s minecraft:fire_resistance 100000 0 true");
            AutoShot.cmd(p, "effect give @s minecraft:resistance 100000 3 true");
            AutoShot.cmd(p, "effect give @s minecraft:regeneration 100000 4 true");
            AutoShot.cmd(p, "gamemode creative");                // his own attacks wait for the first move
            for (var a : com.groid.cinematics.compat.azazel.AzazelDirector.near(p, 80))
                GroidCinematics.LOG.info("[azazelfx] Chariot health {} attack {} armor {}", a.getMaxHealth(),
                        a.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE), a.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR));
            return true;
        });
        // the Sky Wheel's first Mansion search blocks the server for a while in this world: let it pass before filming
        serverWait(300);
        // his edicts
        fxMove("edict", 0, 14, 12, 10, 30, 44, 46, 52, 70, 90);
        fxMove("halo", 2, 10, 13, 20, 36, 45, 54, 63, 80, 100);
        fxMove("sun", 2, 9, 16, 20, 45, 60, 80, 100, 104, 108, 120);
        fxMove("pillar", 2, 12, 16, 20, 50, 61, 64, 68, 75, 90);
        // the moves redrawn on Paimon's meshes
        fxMove("apotheosis", 2, 12, 16, 40, 90, 111, 114, 125);
        fxMove("rush", 2, 12, 12, 10, 24, 28, 32, 38, 46);
        fxMove("cleave", 2, 6, 10, 10, 18, 20, 30, 50);
        fxMove("rain", 2, 9, 12, 10, 25, 31, 36, 50);
        fxMove("wake", 2, 8, 12, 10, 26, 30, 34, 40);
        fxMove("gaze", 2, 12, 12, 20, 30, 40, 50, 60);
        fxMove("quake", 2, 10, 12, 10, 22, 25, 28, 34);
        fxMove("smite", 2, 9, 10, 15, 25, 32, 45, 70);
        fxMove("judgment", 2, 9, 10, 15, 25, 30, 45, 60);
        fxMove("condense", 1, 6, 10, 30, 55, 61, 66);
        fxMove("gale", 2, 6, 10, 10, 22, 24, 30);
        fxMove("kneel", 0, 8, 10, 20, 33, 36, 44);
        fxMove("volley", 2, 9, 12, 10, 30, 40, 60);
        fxMove("arsenal", 2, 8, 12, 10, 25, 40, 60);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "groid azazel quiet off");
            mc.options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON);
            GroidCinematics.LOG.info("[azazelfx] done");
            mc.stop();
            return true;
        });
    }

    /** One attack: him back on his spot, the player {@code ahead} blocks before him and a little off his line ({@code side}), a frame at each tick. */
    private static void fxMove(String m, int phase, double ahead, double side, int... shots) {
        int n = ++fxMoves;
        AutoShot.step((mc, p) -> {
            if (mc.player != null && mc.player.isDeadOrDying()) {
                mc.player.respawn();
                return false;
            }
            if (!p.isAlive()) return false;
            p.setHealth(p.getMaxHealth());
            p.removeAllEffects();
            AutoShot.cmd(p, "effect give @s minecraft:night_vision 100000 0 true");
            AutoShot.cmd(p, "effect give @s minecraft:fire_resistance 100000 0 true");
            // his blows are the pack's (hundreds): Resistance IV keeps the player through the film; the log keeps what each asked
            AutoShot.cmd(p, "effect give @s minecraft:resistance 100000 3 true");
            AutoShot.cmd(p, "effect give @s minecraft:regeneration 100000 4 true");
            AutoShot.cmd(p, "attribute @s minecraft:generic.max_health base set 1024");
            AutoShot.cmd(p, "gamemode survival");
            double hx = RX + 0.5, hz = RZ + 0.5, hy = floor;
            cmd(p, String.format("tp @e[type=netherman:azazel] %.2f %.2f %.2f 0 0", hx, hy, hz));
            // the player a little off his line (so the camera behind them sees past them), facing him; the view is third person behind the player
            Vec3 stand = new Vec3(hx + side * 0.15, hy, hz + ahead);
            cmd(p, String.format("tp @s %.2f %.2f %.2f facing %.2f %.2f %.2f", stand.x, hy, stand.z, hx, hy + 1, hz));
            mc.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_BACK);
            return true;
        });
        serverWait(4);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "groid azazel aggro");
            AutoShot.cmd(p, "groid azazel move " + m + " " + phase);
            GroidCinematics.LOG.info("[azazelfx] {} p{}", m, phase);
            return true;
        });
        int t = 0;
        // timed on the server's ticks (a stall there pauses the film, never puts it out of step)
        for (int k : shots) {
            serverWait(k - t);
            t = k;
            AutoShot.step((mc, p) -> {
                AutoShot.grab(mc, String.format("az_fx_%02d_p%d_%s_%03d.png", n, phase, m, k));
                return true;
            });
        }
        serverWait(40);
        AutoShot.step((mc, p) -> {
            GroidCinematics.LOG.info("[azazelfx] after {}: player health {}/{}", m, p.getHealth(), p.getMaxHealth());
            return true;
        });
    }

    /** His edicts and the moves redrawn on Paimon's meshes, each with frames on its warning, its strike and after (`az_edict_p<phase>_<move>_<tick>.png`). */
    private static void edicts() {
        fightSetup();
        Object[][] shots = {
                {"edict", 0, new int[]{20, 40, 46, 70}}, {"edict", 2, new int[]{30, 45, 60}},
                {"halo", 2, new int[]{30, 52, 75, 100}}, {"sun", 2, new int[]{30, 70, 102, 108}},
                {"pillar", 2, new int[]{40, 63, 70, 85}}, {"apotheosis", 2, new int[]{60, 112, 118}},
                {"rain", 2, new int[]{15, 31, 45}}, {"rush", 2, new int[]{18, 28, 40}}, {"cleave", 2, new int[]{12, 19, 34}},
                {"wake", 2, new int[]{20, 30, 38}}, {"gaze", 2, new int[]{20, 36, 50}}, {"quake", 2, new int[]{15, 25, 34}},
                {"smite", 2, new int[]{22, 32, 60}}, {"judgment", 2, new int[]{20, 30, 52}}, {"condense", 1, new int[]{40, 61, 70}},
                {"gale", 2, new int[]{15, 23, 30}}, {"kneel", 0, new int[]{20, 35, 45}}};
        for (Object[] sh : shots) forceMove("az_edict", (String) sh[0], (int) sh[1], (int[]) sh[2], 40);
    }

    private static void fightSetup() {
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "groid azazel auto off");
            AutoShot.cmd(p, "groid azazel aggro");
            // no Resistance: the damage of every move is read from the log; a big health pool and regeneration keep the test going
            cmd(p, "effect clear @s minecraft:resistance");
            cmd(p, "attribute @s minecraft:generic.max_health base set 400");
            cmd(p, "effect give @s minecraft:instant_health 5 20 true");
            // two gems set in the chestplate as Apotheosis keeps them (affix_data.gems), for "You wear my work" to call back (stand-ins: no Apotheosis here)
            cmd(p, "item replace entity @s armor.chest with minecraft:diamond_chestplate{affix_data:{gems:[{id:\"minecraft:emerald\",Count:1b,tag:{affix_data:{rarity:\"apotheosis:epic\"}}},{id:\"minecraft:amethyst_shard\",Count:1b}]}}");
            cmd(p, vantage());
            return true;
        });
        AutoShot.wait(60);
    }

    /** One move forced at {@code phase}, frames {@code prefix_p<phase>_<move>_<tick>.png} at the ticks {@code at}, the state logged after. */
    private static void forceMove(String prefix, String mv, int phase, int[] at, int tail) {
        AutoShot.step((mc, p) -> {
            cmd(p, vantage());
            AutoShot.cmd(p, "groid azazel aggro");      // the mod drops him out of his fight now and then: our scheduled blows go with it
            AutoShot.cmd(p, "groid azazel move " + mv + " " + phase);
            return true;
        });
        int last = 0;
        for (int t : at) {
            AutoShot.wait(t - last - 2);
            last = t;
            final int tt = t;
            AutoShot.step((mc, p) -> {
                cmd(p, vantage());
                return true;
            });
            AutoShot.wait(2);
            AutoShot.step((mc, p) -> {
                AutoShot.grab(mc, prefix + "_p" + phase + "_" + mv + "_" + tt + ".png");
                return true;
            });
        }
        AutoShot.wait(tail);
        AutoShot.step((mc, p) -> {
            for (var a : com.groid.cinematics.compat.azazel.AzazelDirector.near(p, 80)) {
                GroidCinematics.LOG.info("[autoshot] after {} p{}: chariot health {}/{} state {} aggro {} mercy {} player health {} at {}", mv, phase, a.getHealth(), a.getMaxHealth(),
                        a.getEntityData().get(com.benji.netherman.entity.AzazelEntity.ATTACK_STATE), a.getEntityData().get(com.benji.netherman.entity.AzazelEntity.IS_AGGRO),
                        a.getEntityData().get(com.benji.netherman.entity.AzazelEntity.MERCY_TICK), p.getHealth(), p.position());
            }
            cmd(p, "effect give @s minecraft:instant_health 5 20 true");
            return true;
        });
    }

    /** Every move of the fight, forced one at a time (the Chariot aggro, his own choosing off), three frames each, the state in the log. */
    private static void fight() {
        fightSetup();
        String[] moves = com.groid.cinematics.compat.azazel.AzazelFight.NAMES;
        int[] at = {20, 48, 80};
        for (int ph = 0; ph <= 2; ph += 1) {
            final int phase = ph;
            for (String mv : moves) {
                if (mv.equals("tithe")) continue;
                boolean wrath = java.util.List.of("quake", "gaze", "volley", "reclaim", "arsenal", "congregation", "mirrors").contains(mv);
                if (wrath && (phase == 0 && !mv.equals("quake") && !mv.equals("volley") || mv.equals("mirrors") && phase < 2)) continue;
                if (!wrath && phase > 0 && !(java.util.List.of("halo", "sun", "edict", "pillar").contains(mv) || mv.equals("rush") || mv.equals("smite") || mv.equals("cleave") || mv.equals("blades") || mv.equals("chains") || mv.equals("rain")
                        || (phase == 2 && mv.equals("apotheosis")))) continue;
                if (phase == 0 && mv.equals("apotheosis")) continue;
                boolean edict = java.util.List.of("halo", "sun", "edict", "pillar").contains(mv);
                if (edict && (mv.equals("halo") && phase < 1 || mv.equals("sun") && phase < 2 || mv.equals("pillar") && phase < 2)) continue;
                forceMove("az_fight", mv, phase, edict ? new int[]{30, 60, 100} : at, mv.equals("apotheosis") || edict ? 100 : 60);
            }
        }
        // a called-back gem struck breaks; a mirror struck shatters
        AutoShot.step((mc, p) -> {
            cmd(p, vantage());
            AutoShot.cmd(p, "groid azazel move reclaim 2");
            return true;
        });
        AutoShot.wait(60);
        AutoShot.step((mc, p) -> {
            p.getServer().execute(() -> {
                var level = p.serverLevel();
                GroidCinematics.LOG.info("[autoshot] while the gems circle: player attack {} armor {} weakness {}", p.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE),
                        p.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR), p.hasEffect(net.minecraft.world.effect.MobEffects.WEAKNESS));
                for (var box : level.getEntitiesOfClass(net.minecraft.world.entity.Interaction.class, p.getBoundingBox().inflate(80))) p.attack(box);
                for (var m : level.getEntitiesOfClass(com.groid.cinematics.compat.azazel.MirrorChariot.class, p.getBoundingBox().inflate(80))) {
                    m.hurt(p.damageSources().playerAttack(p), 10F);
                    GroidCinematics.LOG.info("[autoshot] struck a mirror: removed {}", m.isRemoved());
                }
            });
            return true;
        });
        AutoShot.wait(20);
        AutoShot.step((mc, p) -> {
            GroidCinematics.LOG.info("[autoshot] after the gems broke: player attack {} armor {} weakness {}", p.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE),
                    p.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR), p.hasEffect(net.minecraft.world.effect.MobEffects.WEAKNESS));
            AutoShot.grab(mc, "az_fight_gems_broken.png");
            return true;
        });
    }

    /** Where the fight is filmed from: over the nave, behind and above the rite (read when the step runs: the floor is only known then). */
    private static String vantage() {
        return "tp @s " + RX + ".5 " + (floor + 9) + " " + (RZ + 20) + ".5 180 32";
    }

    /** The Mask Cracks and the trial that follows it, the player geared so the copy has something to copy. */
    private static void trial() {
        // the Chariot stands now (Paimon felled, the Descent played: plan)
        portrait();
        serverWait(20);
        AutoShot.step((mc, p) -> {
            com.groid.cinematics.compat.azazel.GemCopy.trace = true;
            gear(p);
            cmd(p, "attribute @s minecraft:generic.max_health base set 200");
            cmd(p, "effect give @s minecraft:instant_health 5 20 true");
            cmd(p, "effect give @s minecraft:strength 600 0");
            // Resistance V on the player: its copy must still have IV (amplifier 3), never theirs
            cmd(p, "effect give @s minecraft:resistance 600 4");
            // as the rite gives the other modes: the Lair's lava does not end the run
            cmd(p, "effect give @s minecraft:fire_resistance 100000 0 true");
            AutoShot.cmd(p, "groid azazel aggro");
            standSafe(p, RX + 0.5, floor, RZ + 8.5);
            return true;
        });
        serverWait(40);
        AutoShot.step((mc, p) -> {
            trialProbe(p, "before");
            AutoShot.cmd(p, "groid azazel trial");
            return true;
        });
        int[] at = {20, 45, 75, 100};
        int last = 0;
        for (int t : at) {
            serverWait(t - last);
            last = t;
            final int tt = t;
            AutoShot.step((mc, p) -> {
                // chained: from behind them, toward him (them and their chains); then facing their copy
                boolean held = tt == 45 || tt == 75;
                mc.options.setCameraType(held || tt >= 140 ? net.minecraft.client.CameraType.THIRD_PERSON_BACK : net.minecraft.client.CameraType.FIRST_PERSON);
                if (held) faceCentre(mc);
                if (tt >= 100) lookAtCopy(mc);
                AutoShot.grab(mc, "az_trial_" + tt + ".png");
                trialProbe(p, "t" + tt);
                return true;
            });
        }
        // he cannot be hurt while it runs: a player's blow and a big one, his health read before and after
        AutoShot.step((mc, p) -> {
            p.getServer().execute(() -> {
                for (var a : com.groid.cinematics.compat.azazel.AzazelDirector.near(p, 80)) {
                    float before = a.getHealth();
                    p.attack(a);
                    a.invulnerableTime = 0;
                    a.hurt(p.damageSources().playerAttack(p), 500F);
                    GroidCinematics.LOG.info("[autoshot] trial: the Chariot struck mid-duel, health {} -> {} ({})", before, a.getHealth(), a.getHealth() == before ? "untouched" : "HURT");
                }
            });
            return true;
        });
        duelFrames("az_trial_duel", 60);
        chaseSpeed();
        duelFrames("az_trial_duel_b", 30);
        // nothing but its own player hurts it
        AutoShot.step((mc, p) -> {
            cmd(p, "damage @e[type=groidcinematics:gem_copy,limit=1] 50 minecraft:generic");
            return true;
        });
        serverWait(5);
        AutoShot.step((mc, p) -> {
            trialProbe(p, "after a blow from nothing");
            cmd(p, "damage @e[type=groidcinematics:gem_copy,limit=1] 50 minecraft:player_attack by @s");
            return true;
        });
        serverWait(5);
        AutoShot.step((mc, p) -> {
            trialProbe(p, "after its own player's blow");
            cmd(p, "kill @e[type=groidcinematics:gem_copy]");     // (a blow could land on its raised shield)
            return true;
        });
        serverWait(4);
        AutoShot.step((mc, p) -> {
            AutoShot.grab(mc, "az_trial_shatter.png");
            return true;
        });
        serverWait(30);
        AutoShot.step((mc, p) -> {
            mc.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_BACK);
            faceCentre(mc);
            AutoShot.grab(mc, "az_trial_rechained.png");
            trialProbe(p, "rechained");
            return true;
        });
        serverWait(80);
        AutoShot.step((mc, p) -> {
            mc.options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON);
            AutoShot.grab(mc, "az_trial_over.png");
            trialProbe(p, "over");
            return true;
        });
        serverWait(100);
        AutoShot.step((mc, p) -> {
            // the second time with nothing but a bow: the copy draws and looses
            cmd(p, "clear @s");
            cmd(p, "item replace entity @s weapon.mainhand with minecraft:bow");
            cmd(p, "item replace entity @s hotbar.5 with minecraft:arrow 32");
            cmd(p, "item replace entity @s armor.chest with minecraft:diamond_chestplate");
            // two of the Nether's own by the arena's middle: the trial must hold them in chains too, and let them go after
            cmd(p, "summon minecraft:wither_skeleton " + (RX + 4) + " " + floor + " " + (RZ - 4) + " {Tags:[\"groid_trial_mob\"]}");
            cmd(p, "summon minecraft:blaze " + (RX - 4) + " " + (floor + 2) + " " + (RZ - 4) + " {Tags:[\"groid_trial_mob\"]}");
            return true;
        });
        serverWait(5);
        AutoShot.step((mc, p) -> {
            trialProbe(p, "fight again");
            // the Mask Cracks: its scene, then the trial on its own
            p.getServer().execute(() -> {
                for (var a : com.groid.cinematics.compat.azazel.AzazelDirector.near(p, 80)) {
                    a.setHealth(a.getMaxHealth() * 0.49F);
                    a.hurt(p.damageSources().playerAttack(p), 1F);    // the mod changes phase on a blow, not on health alone
                }
            });
            return true;
        });
        AutoShot.waitScene(AzazelBeats.PHASE[0]);
        serverWait(1);
        serverWait(60);
        duelFrames("az_trial_bow", 40);
        AutoShot.step((mc, p) -> {
            mc.options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON);
            lookAtCopy(mc);
            AutoShot.grab(mc, "az_trial_phase_60.png");
            trialProbe(p, "after the Mask Cracks");
            return true;
        });
        serverWait(60);
        AutoShot.step((mc, p) -> {
            lookAtCopy(mc);
            AutoShot.grab(mc, "az_trial_phase_120.png");
            trialProbe(p, "after the Mask Cracks +3s");
            cmd(p, "kill @e[type=groidcinematics:gem_copy]");
            return true;
        });
        serverWait(140);
        AutoShot.step((mc, p) -> {
            trialProbe(p, "phase trial over");
            p.getServer().execute(() -> {
                for (var m : p.serverLevel().getEntitiesOfClass(net.minecraft.world.entity.Mob.class, p.getBoundingBox().inflate(80), m -> m.getTags().contains("groid_trial_mob")))
                    GroidCinematics.LOG.info("[autoshot] after the trial: {} at {} noAI {} invulnerable {}", m.getType().getDescriptionId(), m.position(), m.isNoAi(), m.isInvulnerable());
            });
            return true;
        });
    }

    /**
     * The player's gear for the trial, so the copy has something to choose and wear: a netherite pickaxe in hand (it must not take that),
     * an iron sword and a fully awakened Simply Swords Tempest in the hotbar (it should take the Tempest, the hardest hitting), a shield,
     * armour, and two Cataclysm curios (Blazing Grips on the hands, Sturdy Boots on the feet).
     */
    private static void gear(net.minecraft.server.level.ServerPlayer p) {
        cmd(p, "clear @s");
        cmd(p, "item replace entity @s armor.head with minecraft:diamond_helmet");
        cmd(p, "item replace entity @s armor.chest with minecraft:diamond_chestplate");
        cmd(p, "item replace entity @s armor.legs with minecraft:iron_leggings");
        cmd(p, "item replace entity @s armor.feet with minecraft:diamond_boots");
        cmd(p, "item replace entity @s weapon.mainhand with minecraft:netherite_pickaxe");
        cmd(p, "item replace entity @s hotbar.2 with minecraft:iron_sword");
        cmd(p, "item replace entity @s weapon.offhand with minecraft:shield");
        cmd(p, "curios replace hands 0 @s with cataclysm:blazing_grips");
        cmd(p, "curios replace feet 0 @s with cataclysm:sturdy_boots");
        p.getServer().execute(() -> {
            var tempest = net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(new net.minecraft.resources.ResourceLocation("simplyswords", "tempest"));
            if (tempest == null || tempest == Items.AIR) {
                GroidCinematics.LOG.warn("[autoshot] no Simply Swords Tempest in this run");
                return;
            }
            ItemStack awake = new ItemStack(tempest);
            try {
                awake = (ItemStack) Class.forName("net.sweenus.simplyswords.api.AwakeningApi").getMethod("initializeFullyAwakened", ItemStack.class).invoke(null, awake);
            } catch (ReflectiveOperationException e) {
                GroidCinematics.LOG.warn("[autoshot] the Tempest could not be awakened: {}", e.toString());
            }
            p.getInventory().setItem(4, awake);
            var best = com.groid.cinematics.compat.azazel.CloneWeapons.best(p);
            for (int i : new int[]{0, 2, 4})
                GroidCinematics.LOG.info("[autoshot] trial gear: hotbar {} {}{}", i, p.getInventory().getItem(i), best == p.getInventory().getItem(i) ? " (the best)" : "");
        });
    }

    /** {@code p} put on the arena's floor nearest ({@code x}, {@code y}, {@code z}) where a body stands safely (never a trap hive over the lava). */
    private static void standSafe(net.minecraft.server.level.ServerPlayer p, double x, double y, double z) {
        p.getServer().execute(() -> {
            var level = p.serverLevel();
            Vec3 at = com.groid.cinematics.compat.azazel.AzazelTrial.near(level, new Vec3(x, y, z), 8, v -> true);
            if (at == null) {
                GroidCinematics.LOG.warn("[autoshot] no safe floor near {} {} {}", x, y, z);
                return;
            }
            p.teleportTo(level, at.x, at.y, at.z, p.getYRot(), p.getXRot());
            GroidCinematics.LOG.info("[autoshot] stood on {} at {}", level.getBlockState(BlockPos.containing(at).below()).getBlock(), at);
        });
    }

    /**
     * {@code n} frames of the duel, one every 3 server ticks, from behind the player looking at their copy (the Wisp sent off, so it is not
     * in the way). The player stands still and takes every blow: knocked off the floor, they are set on firm ground again.
     */
    private static void duelFrames(String name, int n) {
        for (int i = 0; i < n; i++) {
            final int k = i;
            serverWait(3);
            AutoShot.step((mc, p) -> {
                if (k % 10 == 0) cmd(p, "kill @e[type=groidcinematics:wisp]");
                if (p.getY() < floor - 1.5 || p.isInLava()) standSafe(p, RX + 0.5, floor, RZ + 6.5);
                mc.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_BACK);
                lookAtCopy(mc);
                AutoShot.grab(mc, String.format("%s_%02d.png", name, k));
                if (k % 10 == 0) trialProbe(p, name + " " + k);
                return true;
            });
        }
    }

    /** The gem copy alone, posed: one in the player's gear, one bare (its gem-dust skin), side by side three blocks ahead, the Wisp sent off. */
    private static void portrait() {
        AutoShot.step((mc, p) -> {
            cmd(p, "kill @e[type=groidcinematics:wisp]");
            gear(p);
            cmd(p, "tp @s " + (RX + 0.5) + " " + (Y + 29) + " " + (RZ + 6.5) + " 180 0");      // on the arena floor, looking at its middle
            standSafe(p, RX + 0.5, Y + 29, RZ + 6.5);
            return true;
        });
        serverWait(40);
        AutoShot.step((mc, p) -> {
            p.getServer().execute(() -> {
                var level = p.serverLevel();
                Vec3 fwd = Vec3.directionFromRotation(0, p.getYRot()), side = new Vec3(-fwd.z, 0, fwd.x);
                for (int i = 0; i < 2; i++) {
                    Vec3 at = new Vec3(RX + 0.5, p.getY(), RZ + 0.5).add(side.scale(i == 0 ? -1.0 : 1.0));
                    var c = com.groid.cinematics.compat.azazel.GemCopy.make(level, p, at);
                    if (c == null) continue;
                    c.setNoAi(true);
                    c.setInvulnerable(true);
                    c.addTag("groid_portrait");
                    if (i == 1) for (var slot : net.minecraft.world.entity.EquipmentSlot.values()) c.setItemSlot(slot, net.minecraft.world.item.ItemStack.EMPTY);
                    level.addFreshEntity(c);
                    GroidCinematics.LOG.info("[autoshot] portrait copy {}: at {} head {} chest {} legs {} feet {} main {} off {} | curios {} | attack damage {} speed {} armor {} (player: {} {} {})", i, c.position(), c.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.HEAD),
                            c.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.CHEST), c.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.LEGS), c.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.FEET),
                            c.getMainHandItem(), c.getOffhandItem(), curios(c), c.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE),
                            c.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_SPEED), c.getArmorValue(),
                            p.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE), p.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_SPEED), p.getArmorValue());
                }
                for (var e : level.getEntities((net.minecraft.world.entity.Entity) null, p.getBoundingBox().inflate(8), e -> !(e instanceof net.minecraft.server.level.ServerPlayer)))
                    GroidCinematics.LOG.info("[autoshot] portrait near: {} at {}", e.getType(), e.position());
            });
            return true;
        });
        serverWait(30);
        AutoShot.step((mc, p) -> {
            mc.options.hideGui = true;
            mc.options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON);
            mc.player.setXRot(8);
            AutoShot.grab(mc, "az_trial_copy.png");
            return true;
        });
        serverWait(5);
        AutoShot.step((mc, p) -> {
            mc.player.setXRot(0);
            mc.options.fov().set(30);
            AutoShot.grab(mc, "az_trial_copy_close.png");
            return true;
        });
        // its weapon's combo, close up: each attack played where it stands, a frame every 2 ticks through it
        for (int n = 0; n < 3; n++) {
            final int a = n;
            serverWait(5);
            AutoShot.step((mc, p) -> {
                p.getServer().execute(() -> {
                    for (var c : p.serverLevel().getEntitiesOfClass(com.groid.cinematics.compat.azazel.GemCopy.class, p.getBoundingBox().inflate(12)))
                        if (c.getTags().contains("groid_portrait") && !c.getMainHandItem().isEmpty())
                            GroidCinematics.LOG.info("[autoshot] portrait copy swings {} ({})", c.showSwing(a), c.getMainHandItem());
                });
                return true;
            });
            for (int f = 0; f < 7; f++) {
                final int ff = f;
                serverWait(2);
                AutoShot.step((mc, p) -> {
                    AutoShot.grab(mc, "az_trial_swing_" + a + "_" + ff + ".png");
                    return true;
                });
            }
        }
        serverWait(5);
        AutoShot.step((mc, p) -> {
            mc.options.fov().set(70);
            cmd(p, "kill @e[tag=groid_portrait]");
            return true;
        });
    }

    /** The copy's speed: the player is put 14 blocks off it, then where it is every 5 server ticks for 2 s, logged in blocks a second. */
    private static void chaseSpeed() {
        final double[] last = {Double.NaN, 0, 0};
        final int[] n = {0}, since = {-1};
        AutoShot.step((mc, p) -> {
            p.getServer().execute(() -> {
                var cs = p.serverLevel().getEntitiesOfClass(com.groid.cinematics.compat.azazel.GemCopy.class, p.getBoundingBox().inflate(40));
                if (cs.isEmpty()) return;
                var c = cs.get(0);
                if (n[0] == 0) {
                    Vec3 away = p.position().subtract(c.position()).multiply(1, 0, 1).normalize();
                    Vec3 to = c.position().add(away.scale(14));
                    p.teleportTo(to.x, p.getY(), to.z);
                }
            });
            return true;
        });
        AutoShot.step((mc, p) -> {
            int now = p.getServer().getTickCount();
            if (since[0] < 0) since[0] = now;
            if (now < since[0]) return false;
            since[0] = now + 5;
            p.getServer().execute(() -> {
                var cs = p.serverLevel().getEntitiesOfClass(com.groid.cinematics.compat.azazel.GemCopy.class, p.getBoundingBox().inflate(40));
                if (cs.isEmpty()) return;
                var c = cs.get(0);
                Vec3 at = c.position();
                var nav = c.getNavigation();
                var path = nav.getPath();
                if (!Double.isNaN(last[0]))
                    GroidCinematics.LOG.info("[autoshot] trial chase: {} blocks/s, {} from its player | at {} player {} target {} navDone {} path {} reach {} goals {} ground {} motion {}", String.format("%.2f", Math.hypot(at.x - last[0], at.z - last[2]) * 4),
                            String.format("%.1f", at.distanceTo(p.position())), at, p.position(), c.getTarget() == null ? null : c.getTarget().getName().getString(), nav.isDone(),
                            path == null ? null : path.getNodeCount() + "/" + path.canReach(), c.getAttributeValue(net.minecraftforge.common.ForgeMod.ENTITY_REACH.get()),
                            c.goalSelector.getRunningGoals().map(g -> g.getGoal().getClass().getSimpleName()).toList(), c.onGround(), c.getDeltaMovement());
                last[0] = at.x;
                last[1] = at.y;
                last[2] = at.z;
            });
            return ++n[0] > 8;
        });
    }

    /** Looking in at the middle of the arena, a little down (a chained player, filmed from behind). */
    private static void faceCentre(net.minecraft.client.Minecraft mc) {
        if (mc.player == null) return;
        mc.player.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, new Vec3(RX + 0.5, Y + 29, RZ + 0.5));
    }

    /** The camera turned on the gem copy, if one is in sight (the client's own view: a server-side turn does not reach it). */
    private static void lookAtCopy(net.minecraft.client.Minecraft mc) {
        if (mc.player == null || mc.level == null) return;
        var cs = mc.level.getEntitiesOfClass(com.groid.cinematics.compat.azazel.GemCopy.class, mc.player.getBoundingBox().inflate(40));
        if (!cs.isEmpty()) mc.player.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, cs.get(0).position().add(0, 1.2, 0));
    }

    /** Waits {@code ticks} of the server's own clock (the client's runs on while the server is busy generating, so a client wait films a frozen world). */
    private static void serverWait(int ticks) {
        final int[] until = {-1};
        AutoShot.step((mc, p) -> {
            int now = p.getServer().getTickCount();
            if (until[0] < 0) until[0] = now + ticks;
            if (now < until[0]) return false;
            until[0] = -1;
            return true;
        });
    }

    /** What {@code e} wears in its curio slots. */
    private static String curios(net.minecraft.world.entity.LivingEntity e) {
        StringBuilder b = new StringBuilder();
        top.theillusivec4.curios.api.CuriosApi.getCuriosInventory(e).ifPresent(inv -> inv.getCurios().forEach((id, h) -> {
            for (int i = 0; i < h.getStacks().getSlots(); i++) if (!h.getStacks().getStackInSlot(i).isEmpty()) b.append(id).append('=').append(h.getStacks().getStackInSlot(i)).append(' ');
        }));
        return b.length() == 0 ? "none" : b.toString().trim();
    }

    private static void trialProbe(net.minecraft.server.level.ServerPlayer p, String when) {
        p.getServer().execute(() -> {
            for (var a : com.groid.cinematics.compat.azazel.AzazelDirector.near(p, 80)) {
                GroidCinematics.LOG.info("[autoshot] trial {}: chariot at {} invulnerable {} trial {} state {} | player at {} hp {}/{} armor {} levitating {}", when, a.position(), a.isInvulnerable(),
                        com.groid.cinematics.compat.azazel.AzazelTrial.running(a), a.getEntityData().get(com.benji.netherman.entity.AzazelEntity.ATTACK_STATE), p.position(),
                        p.getHealth(), p.getMaxHealth(), p.getArmorValue(), p.hasEffect(net.minecraft.world.effect.MobEffects.LEVITATION));
            }
            for (var c : p.serverLevel().getEntitiesOfClass(com.groid.cinematics.compat.azazel.GemCopy.class, p.getBoundingBox().inflate(80))) {
                GroidCinematics.LOG.info("[autoshot] trial {}: copy at {} on {} speed {} hp {}/{} armor {} damage {} resistance {} target {} main {} off {} curios {} sprinting {} using {} | player on {}", when, c.position(),
                        c.level().getBlockState(c.blockPosition().below()).getBlock(), c.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED), c.getHealth(), c.getMaxHealth(), c.getArmorValue(),
                        c.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE), c.getEffect(net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE),
                        c.getTarget() == null ? null : c.getTarget().getName().getString(), c.getMainHandItem(), c.getOffhandItem(), curios(c), c.isSprinting(), c.getUseItem(),
                        p.level().getBlockState(p.blockPosition().below()).getBlock());
            }
        });
    }

    private static void cmd(net.minecraft.server.level.ServerPlayer p, String c) {
        AutoShot.cmd(p, "execute in minecraft:the_nether run " + c);
    }

    // ------------------------------------------------------------------ the Lair

    private static void arrive() {
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "gamerule doMobSpawning false");
            AutoShot.cmd(p, "gamerule doDaylightCycle false");
            AutoShot.cmd(p, "gamerule screenShake false");
            AutoShot.cmd(p, AutoShot.mode().equals("azazeltrial") ? "gamemode spectator" : "gamemode creative");
            AutoShot.cmd(p, "execute in minecraft:the_nether run tp @s " + (X + 24) + " " + (Y + 60) + " " + (Z + 24) + " 0 90");
            // a template only places into loaded chunks: on a slow start the player's own may not be in yet (the whole Lair: its four sides)
            cmd(p, "forceload add " + (X - 48) + " " + (Z - 48) + " " + (X + 95) + " " + (Z + 95));
            return true;
        });
        AutoShot.wait(100);
        AutoShot.step((mc, p) -> {
            // every boss left from an earlier run goes first; the structure's own people are placed with it
            AutoShot.cmd(p, "groid azazel purge");
            cmd(p, "kill @e[type=netherman:azazel_human]");
            // the Lair is not one piece: the mansion's jigsaw sets the cave, two quarters of the city, the way in from the city and the
            // church's top round the boss's hall, joined at its walls and roof (their jigsaws face each other: no rotation)
            for (String[] piece : LAIR) cmd(p, "place template netherman:" + piece[0] + " " + (X + Integer.parseInt(piece[1])) + " " + (Y + Integer.parseInt(piece[2])) + " " + (Z + Integer.parseInt(piece[3])));
            return true;
        });
        AutoShot.wait(160);
        AutoShot.step((mc, p) -> {
            // the joints' jigsaw blocks become what the mansion's jigsaw would have left (air)
            p.getServer().execute(() -> {
                var level = p.serverLevel();
                int n = 0;
                for (String[] piece : LAIR) {
                    int ox = X + Integer.parseInt(piece[1]), oy = Y + Integer.parseInt(piece[2]), oz = Z + Integer.parseInt(piece[3]);
                    for (BlockPos b : BlockPos.betweenClosed(ox, oy, oz, ox + 47, oy + 47, oz + 47))
                        if (level.getBlockState(b).is(Blocks.JIGSAW)) {
                            level.setBlock(b, Blocks.AIR.defaultBlockState(), 2);
                            n++;
                        }
                }
                GroidCinematics.LOG.info("[autoshot] the Lair placed: {} pieces, {} jigsaw blocks cleared", LAIR.length, n);
            });
            return true;
        });
        AutoShot.wait(20);
        // the floor of the nave under the rite: the hall's own (mansion_boss's floor is its layer 28), not scanned for (with the whole Lair a
        // client-side scan can run before every piece has reached it, and found a block 5 up: the rite built there was never answered)
        AutoShot.step((mc, p) -> {
            floor = Y + 29;
            var under = p.serverLevel().getBlockState(new BlockPos(RX, floor - 1, RZ));
            GroidCinematics.LOG.info("[autoshot] the nave floor at {} {} {} ({})", RX, floor, RZ, under.getBlock());
            return !under.isAir();
        });
    }

    /** The rite built (gold N/E/S/W, ancient debris on the corners, the Blackstone Socle in the middle), the last debris left for a player. */
    private static void rite() {
        AutoShot.step((mc, p) -> {
            cmd(p, "tp @s " + RX + ".5 " + (floor + 1) + " " + (RZ + 11) + ".5 180 8");
            cmd(p, "fill " + (RX - 1) + " " + floor + " " + (RZ - 1) + " " + (RX + 1) + " " + (floor + 3) + " " + (RZ + 1) + " minecraft:air");
            cmd(p, "setblock " + RX + " " + floor + " " + RZ + " netherman:nether_spawner");
            cmd(p, "setblock " + RX + " " + floor + " " + (RZ - 1) + " minecraft:gold_block");
            cmd(p, "setblock " + RX + " " + floor + " " + (RZ + 1) + " minecraft:gold_block");
            cmd(p, "setblock " + (RX - 1) + " " + floor + " " + RZ + " minecraft:gold_block");
            cmd(p, "setblock " + (RX + 1) + " " + floor + " " + RZ + " minecraft:gold_block");
            cmd(p, "setblock " + (RX - 1) + " " + floor + " " + (RZ - 1) + " minecraft:ancient_debris");
            cmd(p, "setblock " + (RX + 1) + " " + floor + " " + (RZ - 1) + " minecraft:ancient_debris");
            cmd(p, "setblock " + (RX - 1) + " " + floor + " " + (RZ + 1) + " minecraft:ancient_debris");
            cmd(p, "gamemode survival");
            cmd(p, "effect give @s minecraft:resistance 100000 4 true");
            cmd(p, "effect give @s minecraft:fire_resistance 100000 0 true");
            cmd(p, "effect give @s minecraft:regeneration 100000 4 true");
            return true;
        });
        AutoShot.wait(60);
        AutoShot.step((mc, p) -> {
            AutoShot.grab(mc, "az_rite_built.png");
            return true;
        });
    }

    /** The player puts the last ancient debris down, as the mod's trigger wants (any block placed beside the socle). */
    private static void placeLast(net.minecraft.server.level.ServerPlayer p) {
        var level = p.serverLevel();
        var pos = new BlockPos(RX + 1, floor, RZ + 1);
        var on = pos.below();
        level.getServer().execute(() -> {
            p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.ANCIENT_DEBRIS, 1));
            // sneaking: the floor under it may be a block that answers a click (then nothing is placed)
            p.setShiftKeyDown(true);
            var hit = new BlockHitResult(Vec3.atCenterOf(on).add(0, 0.5, 0), Direction.UP, on, false);
            var res = p.gameMode.useItemOn(p, level, p.getItemInHand(InteractionHand.MAIN_HAND), InteractionHand.MAIN_HAND, hit);
            p.setShiftKeyDown(false);
            GroidCinematics.LOG.info("[autoshot] the player places the last block of the rite: {} -> {} (floor block {}, mode {}, held {})", res, level.getBlockState(pos).getBlock(),
                    level.getBlockState(on).getBlock(), p.gameMode.getGameModeForPlayer(), p.getItemInHand(InteractionHand.MAIN_HAND));
        });
    }

    // ------------------------------------------------------------------ scenes

    private static void descent(int n) {
        AzazelBeats.Descent b = new AzazelBeats.Descent();
        AutoShot.shots(AzazelBeats.DESCENT, 6, 60, b.rite + 50, b.column + 60, b.descend + 40, b.unfurl + 10, b.unfurl + 20, b.unfurl + 40, b.kneel + 20,
                b.notKneel + 40, b.builders + 40, b.builders + 70, b.knight + 40, b.knight + 100, b.work + 30, b.showcase + 20, b.showcase + 60, b.blow - 6, b.blow + 4, b.title + 30, b.release - 10);
        if (n == 1) {
            AutoShot.step((mc, p) -> {
                placeLast(p);
                return true;
            });
        }
        if (n > 1) {
            // the shots are named by the scene's tick, so a repeat is proven by two frames of its own
            AutoShot.wait(b.unfurl + 40);
            AutoShot.step((mc, p) -> {
                AutoShot.grab(mc, "az_descent_" + n + "_a.png");
                return true;
            });
            AutoShot.wait(100);
            AutoShot.step((mc, p) -> {
                AutoShot.grab(mc, "az_descent_" + n + "_b.png");
                return true;
            });
        }
        AutoShot.wait(20);
        AutoShot.waitScene(AzazelBeats.DESCENT);
        AutoShot.wait(40);
        AutoShot.step((mc, p) -> {
            var list = com.groid.cinematics.compat.azazel.AzazelDirector.near(p, 80);
            for (var a : list) {
                GroidCinematics.LOG.info("[autoshot] after descent {}: chariot {} state {} invisible {} aggro {} pos {}", n, a.getId(),
                        a.getEntityData().get(com.benji.netherman.entity.AzazelEntity.ATTACK_STATE), a.isInvisible(),
                        a.getEntityData().get(com.benji.netherman.entity.AzazelEntity.IS_AGGRO), a.position());
            }
            if (list.isEmpty()) GroidCinematics.LOG.warn("[autoshot] after descent {}: NO chariot", n);
            AutoShot.grab(mc, "az_after_descent_" + n + ".png");
            return true;
        });
    }

    /**
     * {@code azazelpaimon}: in the Lair, with Paimon standing (the flags cleared), the rite raises him with his Summoning; he is felled (as a player's last blow) and
     * his Ash runs into the Chariot's Descent.
     */
    private static void paimon(boolean film) {
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "groid azazel ledger clear paimon_ash");
            AutoShot.cmd(p, "groid azazel ledger clear chariot_dead");
            cmd(p, "kill @e[type=groidcinematics:paimon]");
            return true;
        });
        rite();
        if (film) {
            var door = new com.groid.cinematics.openhand.paimon.PaimonBeats.Door();
            int[] at = new int[24];
            for (int i = 0; i < at.length; i++) at[i] = 20 + i * (door.end - 30) / at.length;
            AutoShot.shots(com.groid.cinematics.openhand.paimon.PaimonScenes.DOOR, at);
            var ash = new com.groid.cinematics.openhand.paimon.PaimonBeats.Ash();
            AutoShot.shots(com.groid.cinematics.openhand.paimon.PaimonScenes.ASH, 4, ash.fall + 10, ash.crack + 10, ash.crack + 40, ash.door + 10, ash.door + 40, ash.burst - 4,
                    ash.burst + 2, ash.burst + 10, ash.burst + 30, ash.burst + 60, ash.come + 10, ash.end - 4);
        }
        AzazelBeats.Descent b = new AzazelBeats.Descent();
        if (film) AutoShot.shots(AzazelBeats.DESCENT, 60, b.unfurl + 40, b.kneel + 20, b.notKneel + 40, b.guardian + 10, b.guardian + 50, b.builders + 40, b.knight + 40,
                b.knight2 + 20, b.knight2 + 60, b.work + 30, b.showcase + 20, b.blow + 4, b.title + 30);
        else AutoShot.shots(AzazelBeats.DESCENT, 60, b.unfurl + 40, b.title + 30);
        AutoShot.step((mc, p) -> {
            placeLast(p);
            return true;
        });
        starts(com.groid.cinematics.openhand.paimon.PaimonScenes.DOOR);
        paimons("door began");
        AutoShot.waitScene(com.groid.cinematics.openhand.paimon.PaimonScenes.DOOR);
        AutoShot.wait(60);
        paimons("before the fell");
        AutoShot.step((mc, p) -> {
            cmd(p, "tp @s " + RX + ".5 " + (floor + 1) + " " + (RZ + 9) + ".5 180 8");
            cmd(p, "groid paimon fell");
            return true;
        });
        starts(com.groid.cinematics.openhand.paimon.PaimonScenes.ASH);
        AutoShot.waitScene(com.groid.cinematics.openhand.paimon.PaimonScenes.ASH);
        paimons("ash over");
        starts(AzazelBeats.DESCENT);
        AutoShot.waitScene(AzazelBeats.DESCENT);
        AutoShot.wait(40);
        paimons("descent over");
        AutoShot.step((mc, p) -> {
            var list = com.groid.cinematics.compat.azazel.AzazelDirector.near(p, 80);
            GroidCinematics.LOG.info("[autoshot] after paimon and the descent: {} chariot(s)", list.size());
            AutoShot.grab(mc, "az_after_paimon_descent.png");
            return true;
        });
    }

    /** Every Paimon within 96, as the server has him: which he is, his state, whether he lives and shows. */
    private static void paimons(String when) {
        AutoShot.step((mc, p) -> {
            p.getServer().execute(() -> {
                var all = p.serverLevel().getEntitiesOfClass(com.groid.cinematics.openhand.paimon.wop.entity.PaimonEntity.class, p.getBoundingBox().inflate(96));
                GroidCinematics.LOG.info("[autoshot] paimon {}: {} of him", when, all.size());
                for (var m : all) GroidCinematics.LOG.info("[autoshot] paimon {}: id {} true {} state {} alive {} invisible {} gem {} death {} at {} age {}", when, m.getId(), m.isTruePaimon(),
                        m.state(), m.isAlive(), m.isInvisible(), m.gemForm(), m.deathCutscene(), m.position(), m.tickCount + " health " + m.getHealth());
            });
            return true;
        });
    }

    /** Waits until a scene has begun (a placed Lair can lag the server for a long while), at most a minute. */
    private static void starts(String key) {
        int[] since = {-1};
        AutoShot.step((mc, p) -> {
            if (since[0] < 0) since[0] = AutoShot.now();
            boolean on = com.groid.cine.client.ClientScenes.running(key);
            if (on || AutoShot.now() - since[0] > 1200) GroidCinematics.LOG.info("[autoshot] scene {} {}", key, on ? "began" : "never began");
            return on || AutoShot.now() - since[0] > 1200;
        });
    }

    /** Hurt to half health and then to a quarter, as a fight would: the mod marks each, and each is a scene. */
    private static void phases() {
        for (int ph = 1; ph <= 2; ph++) {
            final int phase = ph;
            AzazelBeats.Phase b = new AzazelBeats.Phase(ph);
            AutoShot.shots(AzazelBeats.PHASE[ph - 1], 4, 10, b.crack + 6, b.crack + 24, b.a + 30, b.b + 30, b.blow - 4, b.blow + 6, b.release - 6);
            AutoShot.step((mc, p) -> {
                p.getServer().execute(() -> {
                    for (var a : com.groid.cinematics.compat.azazel.AzazelDirector.near(p, 80)) {
                        a.setHealth(a.getMaxHealth() * (phase == 1 ? 0.49F : 0.24F));
                        GroidCinematics.LOG.info("[autoshot] chariot hurt to {}/{} for phase {}", a.getHealth(), a.getMaxHealth(), phase);
                    }
                });
                return true;
            });
            AutoShot.wait(30);
            AutoShot.step((mc, p) -> {
                for (var a : com.groid.cinematics.compat.azazel.AzazelDirector.near(p, 80)) {
                    GroidCinematics.LOG.info("[autoshot] phase {} probe: health {}/{} phase {} state {} mercy {} aggro {} age {} noai {} invisible {}", phase, a.getHealth(), a.getMaxHealth(),
                            a.getEntityData().get(com.benji.netherman.entity.AzazelEntity.PHASE_STATE), a.getEntityData().get(com.benji.netherman.entity.AzazelEntity.ATTACK_STATE),
                            a.getEntityData().get(com.benji.netherman.entity.AzazelEntity.MERCY_TICK), a.getEntityData().get(com.benji.netherman.entity.AzazelEntity.IS_AGGRO), a.tickCount, a.isNoAi(), a.isInvisible());
                }
                return true;
            });
            AutoShot.waitScene(AzazelBeats.PHASE[ph - 1]);
            AutoShot.wait(40);
            AutoShot.step((mc, p) -> {
                for (var a : com.groid.cinematics.compat.azazel.AzazelDirector.near(p, 80)) {
                    GroidCinematics.LOG.info("[autoshot] after phase {}: state {} phase {} aggro {} invisible {}", phase, a.getEntityData().get(com.benji.netherman.entity.AzazelEntity.ATTACK_STATE),
                            a.getEntityData().get(com.benji.netherman.entity.AzazelEntity.PHASE_STATE), a.getEntityData().get(com.benji.netherman.entity.AzazelEntity.IS_AGGRO), a.isInvisible());
                }
                AutoShot.grab(mc, "az_after_phase_" + phase + ".png");
                return true;
            });
        }
    }

    private static void death(int n) {
        AzazelBeats.Fall b = new AzazelBeats.Fall();
        AutoShot.shots(AzazelBeats.FALL, 4, 20, 60, 100, b.no + 30, b.root + 60, b.root + 120, b.took + 70, b.took + 120, b.dust + 40, b.dust + 90, b.shatter + 26,
                b.absorb + 20, b.unleash + 20, b.unleash + 60, b.ladder + 90, b.tiers + 30, b.ugems + 40, b.mem + 40, b.mem + 90, b.myth + 40, b.myth + 100, b.ember + 50, b.whisper + 40, b.title + 30, b.release - 10);
        AutoShot.step((mc, p) -> {
            // a last blow: the mod's own health hook takes it from there (the data route is how the dragon's death is tested too)
            cmd(p, "data merge entity @e[type=netherman:azazel,limit=1] {Health:1f}");
            return true;
        });
        AutoShot.wait(5);
        AutoShot.step((mc, p) -> {
            // and a blow, as a player's (at 1 health alone the death does not always come)
            if (!com.groid.cine.client.ClientScenes.running(AzazelBeats.FALL))
                cmd(p, "damage @e[type=netherman:azazel,limit=1] 20 minecraft:player_attack by @s");
            return true;
        });
        starts(AzazelBeats.FALL);
        AutoShot.waitScene(AzazelBeats.FALL);
        AutoShot.wait(60);
        AutoShot.step((mc, p) -> {
            var list = com.groid.cinematics.compat.azazel.AzazelDirector.near(p, 80);
            GroidCinematics.LOG.info("[autoshot] after death {}: {} chariot(s) left; ledger flag cmd follows", n, list.size());
            cmd(p, "groid azazel ledger get");
            AutoShot.grab(mc, "az_after_death_" + n + ".png");
            return true;
        });
    }

    /**
     * The ledger as data reads it: a test pack in the world ({@code run/saves/azazel_flat/datapacks/groid_test}: a loot table and a recipe
     * gated behind {@code groidcinematics:ledger}) before the flag, after it, and after a {@code /reload}.
     */
    private static void ledger() {
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "gamemode survival");
            AutoShot.cmd(p, "groid azazel ledger clear chariot_dead");
            AutoShot.cmd(p, "clear @s");
            AutoShot.cmd(p, "loot give @s loot groid:gated");
            return true;
        });
        AutoShot.wait(10);
        AutoShot.step((mc, p) -> {
            GroidCinematics.LOG.info("[autoshot] ledger test: flag unset: gated loot gave {} diamond(s), recipe present: {}", p.getInventory().countItem(Items.DIAMOND),
                    p.getServer().getRecipeManager().byKey(new net.minecraft.resources.ResourceLocation("groid", "gated")).isPresent());
            AutoShot.cmd(p, "groid azazel ledger set chariot_dead");
            AutoShot.cmd(p, "loot give @s loot groid:gated");
            return true;
        });
        AutoShot.wait(10);
        AutoShot.step((mc, p) -> {
            GroidCinematics.LOG.info("[autoshot] ledger test: flag set: gated loot gave {} diamond(s) in all, recipe present (before /reload): {}", p.getInventory().countItem(Items.DIAMOND),
                    p.getServer().getRecipeManager().byKey(new net.minecraft.resources.ResourceLocation("groid", "gated")).isPresent());
            AutoShot.cmd(p, "scoreboard players get chariot_dead groid_ledger");
            AutoShot.cmd(p, "reload");
            return true;
        });
        AutoShot.wait(120);
        AutoShot.step((mc, p) -> {
            GroidCinematics.LOG.info("[autoshot] ledger test: after /reload: recipe present: {}",
                    p.getServer().getRecipeManager().byKey(new net.minecraft.resources.ResourceLocation("groid", "gated")).isPresent());
            AutoShot.cmd(p, "groid azazel ledger clear chariot_dead");
            return true;
        });
        AutoShot.wait(10);
    }

    private static void quietChariot() {
        AutoShot.step((mc, p) -> {
            cmd(p, "tp @s " + RX + ".5 " + (floor + 1) + " " + (RZ + 11) + ".5 180 8");
            cmd(p, "gamemode survival");
            AutoShot.cmd(p, "groid azazel quiet on");
            cmd(p, "summon netherman:azazel " + RX + ".5 " + floor + " " + RZ + ".5");
            return true;
        });
        AutoShot.wait(50);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "groid azazel quiet off");
            return true;
        });
        AutoShot.wait(10);
    }

    /** What Entity Respawner makes: a bare Chariot (no state of the old one) where the last stood. */
    private static void reform() {
        AutoShot.step((mc, p) -> {
            cmd(p, "tp @s " + RX + ".5 " + (floor + 1) + " " + (RZ + 11) + ".5 180 8");
            cmd(p, "summon netherman:azazel " + RX + ".5 " + floor + " " + RZ + ".5");
            return true;
        });
    }

    private static void summonAgain() {
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "groid azazel purge");
            return true;
        });
        AutoShot.wait(20);
        AutoShot.step((mc, p) -> {
            cmd(p, "groid azazel descend");
            return true;
        });
    }

    // ------------------------------------------------------------------ scouting

    /** Places the Lair as it stands in the Nether and films it from a few places. */
    private static void scout() {
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "gamerule doMobSpawning false");
            AutoShot.cmd(p, AutoShot.mode().equals("azazeltrial") ? "gamemode spectator" : "gamemode creative");
            AutoShot.cmd(p, "execute in minecraft:the_nether run tp @s " + (X + 24) + " " + (Y + 60) + " " + (Z + 24) + " 0 90");
            return true;
        });
        AutoShot.wait(100);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "execute in minecraft:the_nether run place template netherman:mansion_boss " + X + " " + Y + " " + Z);
            return true;
        });
        AutoShot.wait(100);
        int[][] spots = {{24, 30, 8, 0, 10}, {10, 30, 24, 270, 10}, {24, 32, 40, 180, 10}, {15, 30, 24, 90, 5}};
        for (int i = 0; i < spots.length; i++) {
            final int[] s = spots[i];
            final int n = i;
            AutoShot.step((mc, p) -> {
                AutoShot.cmd(p, "execute in minecraft:the_nether run tp @s " + (X + s[0]) + " " + (Y + s[1]) + " " + (Z + s[2]) + " " + s[3] + " " + s[4]);
                return true;
            });
            AutoShot.wait(30);
            AutoShot.step((mc, p) -> {
                AutoShot.grab(mc, "az_scout_" + n + ".png");
                return true;
            });
        }
    }
}
