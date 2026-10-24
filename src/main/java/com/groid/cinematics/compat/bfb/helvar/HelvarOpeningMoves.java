package com.groid.cinematics.compat.bfb.helvar;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * The four's fights in their introductions ({@link HelvarOpening}), shared by the server (which foes stand where, when each one falls:
 * {@link HelvarOpeningStage}) and the client (which swing plays when, where the player stands: {@code client/OpeningFour}). Each player
 * fights with their own weapon's own attacks, as Better Combat plays them (the weapon's {@code weapon_attributes}: Simply Swords' Tempest,
 * Shadowsting and Awakened Lichblade). Times are ticks into the player's slot; places are blocks {@code ahead} of the stage (away from the
 * operator, the way the player fights) and to its {@code side} (right positive).
 */
public final class HelvarOpeningMoves {
    private HelvarOpeningMoves() {}

    /** One attack: its animation from {@code at}, played {@code rate} times as fast; {@code hit}: when it lands on {@code foes}, throwing them {@code lift} up.
     * {@code thrown}: the weapon leaves the hand (the Tempest's throw) and flies through them. {@code sound}: its swing sound (the weapon's own). */
    public record Move(float at, String anim, float rate, float hit, int[] foes, double lift, boolean thrown, String sound, float pitch) {}

    /** The player's ground at {@code at} (between keys they move; a key right after another, under two ticks, is a blink). */
    public record Key(float at, double ahead, double side) {}

    public record Foe(String type, double ahead, double side) {}

    /** {@code pose}: the weapon's held pose (Better Combat's, null: none); {@code block}: the shield raised from .. to (none: equal). */
    public record Plan(@Nullable String pose, Key[] path, Move[] moves, Foe[] foes, float blockFrom, float blockTo) {}

    /** When the foes are let go at the player. */
    public static final float RELEASE = 20;

    private static final String LEGIONARY = "groidcinematics:kept_legionary", CHARRED = "groidcinematics:charred_knight",
            ZOMBIE = "groidcinematics:soul_zombie", WITHER = "minecraft:wither_skeleton";
    private static final String CHAKRAM_IDLE = "simplyswords:pose_chakram_idle", GREATSWORD = "simplyswords:pose_greatsword";

    private static Move m(float at, String anim, float rate, float hit, double lift, String sound, float pitch, int... foes) {
        return new Move(at, anim, rate, hit, foes, lift, false, "simplyswords:" + sound, pitch);
    }

    private static Move thrown(float at, String anim, float rate, float hit, double lift, String sound, float pitch, int... foes) {
        return new Move(at, anim, rate, hit, foes, lift, true, "simplyswords:" + sound, pitch);
    }

    private static Key k(float at, double ahead, double side) {
        return new Key(at, ahead, side);
    }

    private static Foe f(String type, double ahead, double side) {
        return new Foe(type, ahead, side);
    }

    /** Zerobarbecue117 (Tempest, frostbitten shield; the Nether): the chakram thrown through the two far ones, then spun through the rest. */
    private static final Plan ZERO = new Plan(CHAKRAM_IDLE,
            new Key[]{k(0, 0, 0), k(52, 0.6, 0), k(64, 1.5, 0), k(84, 1.8, 0)},
            new Move[]{thrown(38, "simplyswords:one_handed_chakram_throw_left", 1.2F, 47, 0.5, "elemental_sword_water_attack_01", 1.5F, 0, 1),
                    m(52, "simplyswords:chakram_spin", 1.25F, 59, 0.7, "elemental_sword_water_attack_02", 1.4F, 2, 3),
                    m(65, "simplyswords:chakram_spin_long_grounded", 1.3F, 73, 0.9, "elemental_sword_water_attack_03", 1.5F, 4, 5)},
            new Foe[]{f(CHARRED, 10, -2.5), f(WITHER, 11, 2.5), f(LEGIONARY, 5, -3.5), f(CHARRED, 5.5, 3.5), f(WITHER, 2.5, -5), f(LEGIONARY, 3, 5)},
            0, 0);

    /** mysteriousmex21 (Tempest, shield; the Overworld): a blow taken on the shield, the counter spin, the chakram thrown down their line. */
    private static final Plan MEX = new Plan(CHAKRAM_IDLE,
            new Key[]{k(0, 0, 0), k(46, 0, 0), k(56, 1.8, 0), k(70, 2.4, 0), k(84, 2.4, 0)},
            new Move[]{m(45, "simplyswords:chakram_spin", 1.4F, 50, 0.6, "elemental_sword_water_attack_02", 1.4F, 0, 4),
                    thrown(54, "simplyswords:one_handed_throw_chakram_right", 1.3F, 62, 0.5, "elemental_sword_water_attack_01", 1.5F, 1, 3, 2),
                    m(70, "simplyswords:chakram_spin_long", 1.3F, 78, 1.1, "elemental_sword_water_attack_03", 1.5F, 5)},
            new Foe[]{f(LEGIONARY, 2.2, 1.2), f(ZOMBIE, 6, -2.5), f(CHARRED, 7, 2.5), f(LEGIONARY, 9, 0), f(ZOMBIE, 2.5, -3.5), f(CHARRED, -3, 3)},
            34, 45);

    /** blindhustler (Awakened Lichblade; the Nether): the blade's whole combo, walking through them: right, left, right, the spin, the stab. */
    private static final Plan BLIND = new Plan(GREATSWORD,
            new Key[]{k(0, 0, 0), k(38, 0, 0), k(42, 0.8, 0), k(48, 1.8, 0), k(56, 3, 0.2), k(64, 4, 0), k(73, 4.6, 0), k(78, 6.5, 0), k(84, 6.8, 0)},
            new Move[]{m(38, "bettercombat:two_handed_slash_horizontal_right", 1.6F, 43, 0.3, "dark_sword_attack_03", 0.9F, 0),
                    m(46, "bettercombat:two_handed_slash_horizontal_left", 1.6F, 51, 0.3, "dark_sword_attack_03", 0.8F, 1),
                    m(54, "bettercombat:two_handed_slash_horizontal_right", 1.6F, 59, 0.3, "dark_sword_attack_03", 0.9F, 2),
                    m(62, "bettercombat:two_handed_spin", 1.4F, 69, 1.0, "dark_sword_attack_01", 0.7F, 3, 4),
                    m(73, "bettercombat:two_handed_stab_left", 1.3F, 79, 0.4, "dark_sword_attack_02", 0.9F, 5)},
            new Foe[]{f(CHARRED, 2.6, 1.4), f(WITHER, 3.8, -1.6), f(LEGIONARY, 5, 1.8), f(CHARRED, 6.2, -2), f(WITHER, 6.6, 2.2), f(CHARRED, 9, 0)},
            0, 0);

    /** melvin0czyk (Shadowsting, brimsteel shield; the Overworld): a cut, then a shadow's blinks from one to the next, a stab at each. */
    private static final Plan MELVIN = new Plan(null,
            new Key[]{k(0, 0, 0), k(44, 0, 0), k(45.5F, 4.2, -2.6), k(53, 4.2, -2.6), k(54.5F, 5.4, 2.4), k(62, 5.4, 2.4), k(63.5F, 8, 0), k(84, 8, 0)},
            new Move[]{m(38, "bettercombat:one_handed_slash_horizontal_left", 1.7F, 43, 0.4, "elemental_sword_sci-fi_attack_01", 1.6F, 0, 5),
                    m(46, "bettercombat:one_handed_stab", 1.8F, 50, 0.3, "elemental_sword_sci-fi_attack_02", 1.8F, 1),
                    m(55, "bettercombat:one_handed_stab", 1.8F, 59, 0.3, "elemental_sword_sci-fi_attack_02", 1.9F, 2, 4),
                    m(64, "bettercombat:one_handed_stab", 1.2F, 70, 0.7, "elemental_sword_sci-fi_attack_03", 1.8F, 3)},
            new Foe[]{f(LEGIONARY, 2.5, 0.5), f(ZOMBIE, 5, -3.5), f(CHARRED, 6, 3.5), f(LEGIONARY, 9, 0), f(ZOMBIE, 5.5, 2), f(CHARRED, 2.2, -1.8)},
            0, 0);

    /** The plan of player {@code who} (0 zero, 1 mex, 2 blind, 3 melvin). */
    public static Plan plan(int who) {
        return switch (who) {
            case 1 -> MEX;
            case 2 -> BLIND;
            case 3 -> MELVIN;
            default -> ZERO;
        };
    }

    /** Where the player stands at {@code u} (ahead, side). */
    public static double[] place(Plan p, float u) {
        Key[] ks = p.path;
        if (u <= ks[0].at) return new double[]{ks[0].ahead, ks[0].side};
        for (int i = 0; i + 1 < ks.length; i++) {
            Key a = ks[i], b = ks[i + 1];
            if (u > b.at) continue;
            float k = (u - a.at) / Math.max(0.01F, b.at - a.at);
            k = k * k * (3 - 2 * k);
            return new double[]{Mth.lerp(k, a.ahead, b.ahead), Mth.lerp(k, a.side, b.side)};
        }
        Key z = ks[ks.length - 1];
        return new double[]{z.ahead, z.side};
    }

    /** The point {@code ahead, side} of a stage at {@code a} whose front (toward the operator) is {@code front}. */
    public static Vec3 at(Vec3 a, Vec3 front, double ahead, double side) {
        Vec3 right = new Vec3(-front.z, 0, front.x);
        return a.subtract(front.scale(ahead)).add(right.scale(side));
    }

    /** The attack playing at {@code u} (from its start until the next starts or 30 ticks of its own pass), or null. */
    @Nullable
    public static Move moveAt(Plan p, float u) {
        Move cur = null;
        for (Move m : p.moves) if (u >= m.at) cur = m;
        if (cur == null || (u - cur.at) * cur.rate > 30) return null;
        return cur;
    }

    /** True if a blink (a jump in the path under two ticks) is under way at {@code u}. */
    public static boolean blinking(Plan p, float u) {
        for (int i = 0; i + 1 < p.path.length; i++) {
            Key a = p.path[i], b = p.path[i + 1];
            if (b.at - a.at < 2 && u >= a.at - 1 && u <= b.at + 1) return true;
        }
        return false;
    }
}
