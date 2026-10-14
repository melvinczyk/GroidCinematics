package com.groid.cinematics.legendary.paladin.client;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.client.dev.AutoShot;
import com.groid.cinematics.legendary.paladin.PaladinBeats;
import net.minecraft.server.level.ServerPlayer;

/**
 * Dev: AutoShot's {@code paladin*} modes. The Possessed Paladin's arena is wherever he sleeps — a sealed crypt, built by commands in
 * the superflat (deepslate room, no light of its own: the scenes light it), so that is where he is filmed:
 * <ul>
 * <li>{@code paladin}: the full run on one Paladin — the Cursed Oath (a sleeping summon, woken by the join), Orion (his phase by
 *     command), Released (killed).</li>
 * <li>{@code paladinwake}: the Cursed Oath alone (the sleeping summon).</li>
 * <li>{@code paladinshort}: the stinger (a Paladin summoned already awake).</li>
 * <li>{@code paladinphase}: Orion alone (a quiet awake summon, then the phase by command).</li>
 * <li>{@code paladindeath}: Released alone (a quiet awake summon, then killed).</li>
 * </ul>
 */
public final class PaladinShots {
    /** The crypt: floor level y 5 (the floor blocks fill y 4), sealed at y 17, the sleeper at the middle. */
    static final int X = 6000, Z = 6000;
    static final double CX = X + 0.5, CZ = Z + 0.5;

    private PaladinShots() {}

    private static void cmd(ServerPlayer p, String c) {
        AutoShot.cmd(p, c);
    }

    public static void plan() {
        String mode = AutoShot.mode();
        arrive();
        switch (mode) {
            case "paladinwake" -> wake();
            case "paladinshort" -> shortWake();
            case "paladinphase" -> {
                quietSummon();
                phase();
            }
            case "paladindeath" -> {
                quietSummon();
                death();
            }
            default -> {
                wake();
                phase();
                death();
            }
        }
        AutoShot.step((mc, p) -> {
            GroidCinematics.LOG.info("[autoshot] paladin filmed");
            return true;
        });
    }

    /** The crypt: gamerules, the room built around the spot, the player inside it in the dark. */
    private static void arrive() {
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "gamerule doMobSpawning false");
            AutoShot.cmd(p, "gamerule doDaylightCycle false");
            AutoShot.cmd(p, "gamerule screenShake false");
            AutoShot.cmd(p, "gamemode creative");
            AutoShot.cmd(p, "groidcine paladin quiet off");
            // hovering over the future crypt: the fills happen with the chunks loaded
            AutoShot.cmd(p, "tp @s " + X + " 20 " + Z + " 180 90");
            return true;
        });
        AutoShot.wait(30);
        AutoShot.step((mc, p) -> {
            cmd(p, "forceload add " + (X - 16) + " " + (Z - 16) + " " + (X + 16) + " " + (Z + 16));
            // a solid deepslate box, then the inside carved out of it: a sealed crypt with no light in it
            cmd(p, "fill " + (X - 16) + " 4 " + (Z - 16) + " " + (X + 16) + " 17 " + (Z + 16) + " minecraft:deepslate_bricks");
            cmd(p, "fill " + (X - 15) + " 5 " + (Z - 15) + " " + (X + 15) + " 16 " + (Z + 15) + " minecraft:air");
            // pilasters against the four walls, so the wide shots have depth
            cmd(p, "fill " + (X - 15) + " 5 " + (Z - 1) + " " + (X - 15) + " 16 " + (Z + 1) + " minecraft:polished_deepslate");
            cmd(p, "fill " + (X + 15) + " 5 " + (Z - 1) + " " + (X + 15) + " 16 " + (Z + 1) + " minecraft:polished_deepslate");
            cmd(p, "fill " + (X - 1) + " 5 " + (Z - 15) + " " + (X + 1) + " 16 " + (Z - 15) + " minecraft:polished_deepslate");
            cmd(p, "fill " + (X - 1) + " 5 " + (Z + 15) + " " + (X + 1) + " 16 " + (Z + 15) + " minecraft:polished_deepslate");
            return true;
        });
        AutoShot.wait(60);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "tp @s " + CX + " 5 " + (CZ + 12) + " 180 10");
            return true;
        });
        AutoShot.wait(40);
        AutoShot.step((mc, p) -> {
            AutoShot.grab(mc, "paladin_crypt.png");
            return true;
        });
        AutoShot.wait(10);
    }

    /** A sleeping summon: the join wakes him (the Cursed Oath). */
    private static void wake() {
        PaladinBeats.Wake b = new PaladinBeats.Wake();
        AutoShot.shots(PaladinBeats.WAKE,
                0, 60, b.gate + 30, b.memory + 20, b.kingdom + 60, b.warden + 24, b.helvar + 10, b.helvar + 60, b.theft + 12,
                b.theft + 60, b.theft + 120, b.charge + 20, b.sealed + 6, b.verdict + 20, b.curse + 40, b.back + 20, b.slain + 10,
                b.seal + 16, b.plea + 40, b.rise + 40, b.rise + 120, b.shadow + 18, b.title + 30, b.release - 20);
        AutoShot.step((mc, p) -> {
            cmd(p, "summon legendary_monsters:posessed_paladin " + CX + " 5 " + CZ + " {is_Sleep:1b}");
            return true;
        });
        AutoShot.waitScene(PaladinBeats.WAKE);
        AutoShot.wait(60);
    }

    /** An awake summon: the short stinger (the mod's own join, not the arena's sleeper). */
    private static void shortWake() {
        AutoShot.shots(PaladinBeats.WAKE_SHORT, 0, 14, 30, 60, 100, 130, 160);
        AutoShot.step((mc, p) -> {
            cmd(p, "summon legendary_monsters:posessed_paladin " + CX + " 5 " + CZ);
            return true;
        });
        AutoShot.waitScene(PaladinBeats.WAKE_SHORT);
        AutoShot.wait(60);
    }

    /** An awake Paladin with the director off: for the phase and the death to start from the command alone. */
    private static void quietSummon() {
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "groidcine paladin quiet on");
            cmd(p, "summon legendary_monsters:posessed_paladin " + CX + " 5 " + CZ);
            return true;
        });
        AutoShot.wait(80);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "groidcine paladin quiet off");
            return true;
        });
        AutoShot.wait(20);
    }

    private static void phase() {
        PaladinBeats.Phase b = new PaladinBeats.Phase();
        AutoShot.shots(PaladinBeats.PHASE2,
                0, b.stamp + 6, b.flicker + 12, b.mine + 6, b.king + 8, b.morph - 2, b.morph + 30, b.morph + 90, b.morph + 150,
                b.now + 6, b.orion + 6, b.cut + 12, b.cut + 40, b.release - 20);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "groidcine paladin phase");
            return true;
        });
        AutoShot.waitScene(PaladinBeats.PHASE2);
        AutoShot.wait(60);
    }

    private static void death() {
        PaladinBeats.Death b = new PaladinBeats.Death();
        AutoShot.shots(PaladinBeats.DEATH,
                0, 40, b.iAm + 4, b.free + 8, b.thanks + 30, b.thanks + 80, b.knights + 30, b.march + 20, b.rest + 30,
                b.kneel + 30, b.name + 20, b.rise + 8, b.rise + 44, b.title + 8, b.title + 44, b.release - 20);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "groidcine paladin death");
            return true;
        });
        AutoShot.waitScene(PaladinBeats.DEATH);
        AutoShot.wait(80);
    }
}
