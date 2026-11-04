package com.groid.cinematics.memory.delve;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;
import java.util.List;

/**
 * What an orb's run is like beyond its tier and Pact (docs/delve/OVERHAUL.md section 6): stated on the tooltip, read by {@link Delve} and the payout. A third of found orbs carry one; an orb and
 * eight gem dust at an anvil roll a new one. A Keyed orb names one room set ({@code groid_facet_set}).
 */
public enum Facet {
    WARLIKE("Warlike", "One more elite a floor. Spoils +20%.", 1.2),
    MERCANTILE("Mercantile", "A shop and a forge every floor. Fragments +25%. Rooms pay plain boons.", 1.0),
    RELIQUARY("Reliquary", "Begin with a relic pick. Relic rooms are likelier. No shrines.", 1.0),
    HALLOWED("Hallowed", "One more rest a floor, one more flask. Spoils -25%.", 0.75),
    HAUNTED("Haunted", "A Nemesis door on floors 2 and 3.", 1.0),
    DUST_VEINED("Dust-veined", "The payout: gem dust x2, material x0.75.", 1.0),
    DEEP_VEINED("Deep-veined", "The payout: material x1.4, no gem dust.", 1.0),
    SIGIL_MARKED("Sigil-marked", "The payout: sigil rolls x3.", 1.0),
    KEYED("Keyed", "Opens one room set.", 1.0);

    private static final String TAG = "groid_facet", SET = "groid_facet_set";
    /** Chance a found orb has a facet; and of those, the rare Keyed. */
    public static final double FOUND = 1 / 3.0, KEYED_SHARE = 0.12;

    public final String label, desc;
    public final double spoils;

    Facet(String label, String desc, double spoils) {
        this.label = label;
        this.desc = desc;
        this.spoils = spoils;
    }

    /** What a facet does to a category of the payout: {@code cat} material, dust or sigil. Pure. */
    public double payout(String cat) {
        return switch (this) {
            case DUST_VEINED -> cat.equals("dust") ? 2 : cat.equals("material") ? 0.75 : 1;
            case DEEP_VEINED -> cat.equals("material") ? 1.4 : cat.equals("dust") ? 0 : 1;
            default -> 1;
        };
    }

    /** How many times a sigil entry is rolled. */
    public int sigilRolls() {
        return this == SIGIL_MARKED ? 3 : 1;
    }

    @Nullable
    public static Facet of(ItemStack orb) {
        CompoundTag t = orb.getTag();
        if (t == null || !t.contains(TAG)) return null;
        try {
            return valueOf(t.getString(TAG));
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    /** The room set a Keyed orb names ("" none). */
    public static String set(ItemStack orb) {
        CompoundTag t = orb.getTag();
        return t == null ? "" : t.getString(SET);
    }

    public static void put(ItemStack orb, @Nullable Facet f, String set) {
        CompoundTag t = orb.getOrCreateTag();
        t.remove(TAG);
        t.remove(SET);
        if (f != null) t.putString(TAG, f.name());
        if (f == KEYED) t.putString(SET, set);
    }

    /** A facet drawn at random, never null; Keyed at its rare share when a room set can be named. */
    public static Facet draw(RandomSource r, boolean canKey) {
        if (canKey && r.nextDouble() < KEYED_SHARE) return KEYED;
        return values()[r.nextInt(KEYED.ordinal())];
    }

    /** Rolls onto a new orb: a third of them get one. */
    public static void roll(ItemStack orb, RandomSource r) {
        if (r.nextDouble() < FOUND) attune(orb, r);
    }

    /** Puts a fresh facet on {@code orb}, whatever it had. */
    public static void attune(ItemStack orb, RandomSource r) {
        List<Theme> sets = DelveData.themes();
        Facet f = draw(r, !sets.isEmpty());
        put(orb, f, f == KEYED ? sets.get(r.nextInt(sets.size())).id() : "");
    }

    /** The name of the room set a Keyed orb opens, for its tooltip. */
    public static String setName(String id) {
        for (Theme t : DelveData.themes()) if (t.id().equals(id)) return t.name();
        return id;
    }
}
