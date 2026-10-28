package com.groid.cinematics.boss;

import java.util.ArrayList;
import java.util.List;

/**
 * Who a fight counts for. One place for the rules the pack's scripts, the badge board and the website each used to keep their own copy of.
 * <ul>
 * <li>A <b>fighter</b> took at least {@link #FLOOR} of the boss's health off it (the finisher always is one): a single tap does not make a party.</li>
 * <li>A fighter is <b>credited</b> with the kill when they dealt the most, or their share is at least half of an even split
 * ({@link #EVEN} &times; 100 / fighters percent: 25% of a pair, 10% of five). Any other fighter <b>assisted</b>.</li>
 * <li>A <b>solo</b> is the finisher dealing at least {@link #SOLO} of the fight's damage.</li>
 * </ul>
 * A share is a player's damage over all the health the boss lost in the fight, theirs, everyone else's and the world's.
 */
public final class BossRules {
    public static final double FLOOR = 0.05, EVEN = 0.5, SOLO = 0.95;
    /** Tier labels and colours, by tier (0 = miniboss), the same the badges and the website use. */
    public static final String[] LABEL = {"Mini Boss", "Lesser Boss", "Greater Boss", "Elite Boss", "Apex Boss", "Mythic Boss"};
    public static final int[] COLOR = {0xCD7F32, 0x8A97A8, 0xEEBA62, 0x6FE0EE, 0xE6484B, 0xB23CFF};
    /** A boss's weight in the score, by tier, earned by holding its record (fastest solo): a Mythic record outranks a pile of minibosses. */
    public static final int[] WEIGHT = {1, 4, 9, 16, 25, 36};

    private BossRules() {}

    public static double total(Fight f) {
        return f.playerDamage() + f.env;
    }

    public static double share(Fight f, Fight.Hit h) {
        double t = total(f);
        return t > 0 ? Math.min(1, h.damage / t) : 0;
    }

    /** The fighters, most damage first. */
    public static List<Fight.Hit> fighters(Fight f) {
        double floor = f.maxHealth * FLOOR;
        List<Fight.Hit> out = new ArrayList<>();
        for (Fight.Hit h : f.ranked()) if (h.damage >= floor || h.name.equals(f.finisher)) out.add(h);
        return out;
    }

    /** Whether the fighter in {@code place} (of {@code n}, most damage first) with this share is credited with the kill. */
    public static boolean credited(int place, int n, double share) {
        return place == 0 || Math.rint(share * 100) >= EVEN * 100 / Math.max(1, n);
    }

    /** The fighters credited with this kill, most damage first; none for an abandoned fight. */
    public static List<Fight.Hit> credited(Fight f) {
        List<Fight.Hit> fs = fighters(f), out = new ArrayList<>();
        if (!f.killed) return out;
        for (int i = 0; i < fs.size(); i++) if (credited(i, fs.size(), share(f, fs.get(i)))) out.add(fs.get(i));
        return out;
    }

    public static boolean solo(Fight f) {
        if (!f.killed || f.finisher == null) return false;
        for (Fight.Hit h : f.hits) if (h.name.equals(f.finisher)) return share(f, h) >= SOLO;
        return false;
    }
}
