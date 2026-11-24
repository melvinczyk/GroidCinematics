package com.groid.cinematics.memory;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Ashes (docs/proposals/MEMORY_SMITH.md): the Memory Hall bosses' currency, spent at the Hall's smith ({@link SmithShop}). Every win pays, by the orb's
 * tier; each repeat of one boss pays less ({@link #REPEAT} a win, floor {@link #FLOOR}), and that boss cools back toward full pay over game time
 * ({@link #COOL_TICKS} a step). A first win, an Ascended win and an Unquiet orb pay more. Numbers are placeholders.
 */
public final class Ashes extends SavedData {
    public static final int[] BASE = {20, 35, 55};                      // Artifact, Heirloom, Esoteric
    public static final double REPEAT = 0.75, FLOOR = 0.25, FIRST = 2.0, ASCENDED = 1.5, UNQUIET = 2.0;
    public static final long COOL_TICKS = 24000;                        // one in-game day takes one repeat off

    static final class Acct {
        int ashes;
        int best = -1;                                                  // the highest orb tier won with (OrbTier ordinal), -1 none: the forge's ceiling
        final Map<String, double[]> heat = new HashMap<>();             // boss -> {heat, game time of the last win}
    }

    final Map<UUID, Acct> accts = new HashMap<>();

    static Ashes get(MinecraftServer s) {
        return s.overworld().getDataStorage().computeIfAbsent(Ashes::load, Ashes::new, "groidcinematics_memory_ashes");
    }

    private static Acct of(MinecraftServer s, UUID p) {
        return get(s).accts.computeIfAbsent(p, k -> new Acct());
    }

    public static int balance(MinecraftServer s, UUID p) {
        return of(s, p).ashes;
    }

    public static void add(MinecraftServer s, UUID p, int n) {
        Acct a = of(s, p);
        a.ashes = Math.max(0, a.ashes + n);
        get(s).setDirty();
    }

    /** Takes {@code n} Ashes if the player has them. */
    public static boolean spend(MinecraftServer s, UUID p, int n) {
        Acct a = of(s, p);
        if (a.ashes < n) return false;
        a.ashes -= n;
        get(s).setDirty();
        return true;
    }

    /** The highest orb tier {@code p} has won with (0 Artifact .. 2 Esoteric), -1 before a first win. */
    public static int best(MinecraftServer s, UUID p) {
        return of(s, p).best;
    }

    /** Pure: the rarity index (0 common .. 4 mythic) the smith's forge takes gear to for a best orb tier: uncommon before any win, then rare, epic, mythic. */
    public static int ceiling(int best) {
        return best < 0 ? 1 : Math.min(4, 2 + best);
    }

    /** Pure: the share of full pay after {@code heat} recent wins. */
    static double mult(double heat) {
        return Math.max(FLOOR, Math.pow(REPEAT, heat));
    }

    /** Pure: the heat left after {@code ticks} of cooling. */
    static double cooled(double heat, long ticks) {
        return Math.max(0, heat - Math.max(0, ticks) / (double) COOL_TICKS);
    }

    /** A win: pays and records it; returns the Ashes paid. */
    static int win(MinecraftServer s, UUID p, ResourceLocation boss, OrbTier tier, boolean first, boolean ascended, boolean unquiet) {
        Acct a = of(s, p);
        long now = s.overworld().getGameTime();
        double[] h = a.heat.computeIfAbsent(boss.toString(), k -> new double[]{0, now});
        double heat = cooled(h[0], now - (long) h[1]);
        int paid = (int) Math.round(BASE[tier.ordinal()] * mult(heat) * (first ? FIRST : 1) * (ascended ? ASCENDED : 1) * (unquiet ? UNQUIET : 1));
        a.best = Math.max(a.best, tier.ordinal());
        h[0] = heat + 1;
        h[1] = now;
        a.ashes += paid;
        get(s).setDirty();
        return paid;
    }

    static Ashes load(CompoundTag t) {
        Ashes m = new Ashes();
        for (String k : t.getAllKeys()) {
            try {
                CompoundTag c = t.getCompound(k);
                Acct a = new Acct();
                a.ashes = c.getInt("ashes");
                a.best = c.contains("best") ? c.getInt("best") : -1;
                CompoundTag hs = c.getCompound("heat");
                for (String b : hs.getAllKeys()) {
                    CompoundTag e = hs.getCompound(b);
                    a.heat.put(b, new double[]{e.getDouble("h"), e.getLong("t")});
                }
                m.accts.put(UUID.fromString(k), a);
            } catch (IllegalArgumentException ignored) {}
        }
        return m;
    }

    @Override
    public CompoundTag save(CompoundTag t) {
        accts.forEach((k, a) -> {
            CompoundTag c = new CompoundTag();
            c.putInt("ashes", a.ashes);
            c.putInt("best", a.best);
            CompoundTag hs = new CompoundTag();
            a.heat.forEach((b, h) -> {
                CompoundTag e = new CompoundTag();
                e.putDouble("h", h[0]);
                e.putLong("t", (long) h[1]);
                hs.put(b, e);
            });
            c.put("heat", hs);
            t.put(k.toString(), c);
        });
        return t;
    }
}
