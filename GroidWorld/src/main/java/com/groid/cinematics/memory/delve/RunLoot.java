package com.groid.cinematics.memory.delve;

import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

/**
 * What a run's rewards offer, by source: rarity ceilings by floor, and the three cards (two pieces of gear and a relic) of a pick, take one or skip.
 * Tiers and rarities rise with the floor; mythic never comes from here (it is the final boss's).
 */
public final class RunLoot {
    private RunLoot() {}

    public static final String[] RARITY = {"common", "uncommon", "rare", "epic", "mythic"};
    public static final int[] PRICE = {20, 40, 85, 160, 320};

    /** Where a pick comes from: {@code bump} lifts its rarity a step. */
    public enum Source {
        VAULT(1), GUARDIAN(1), ELITE(1), SHOP(0);

        final int bump;

        Source(int bump) {
            this.bump = bump;
        }
    }

    /** One choice: a piece of gear or a relic ({@code relic} set); {@code price} what it sells for. */
    public record Card(ItemStack stack, @Nullable Boon relic, int price) {}

    /** The rarity index (into {@link #RARITY}) at {@code floor} (0 based): rises with the floor, a lucky quarter one step higher, never mythic; floor 1 tops at rare, later floors at epic. */
    public static int rarity(int floor, int bump, RandomSource r) {
        return Math.min(floor >= 2 ? 3 : 2, 1 + floor + bump + (r.nextInt(4) == 0 ? 1 : 0));
    }

    /** A piece of gear of {@code kind} ("melee", "ranged", "armor") made into Apotheosis loot, its tier and rarity by floor. */
    public static ItemStack gear(String kind, int floor, int bump, RandomSource r) {
        int tier = Math.min(4, 1 + floor + (r.nextInt(3) == 0 ? 1 : 0));
        return GearPool.affix(GearPool.roll(kind, tier, r), RARITY[rarity(floor, bump, r)], r);
    }

    /** What a piece costs: by its Apotheosis rarity (the colour of its name), uncommon-priced when it has none. */
    public static int priceOf(ItemStack s) {
        net.minecraft.nbt.CompoundTag tag = s.getTag();
        String r = tag != null && tag.contains("affix_data") ? tag.getCompound("affix_data").getString("rarity") : "";
        for (int i = RARITY.length - 1; i >= 0; i--) if (r.endsWith(RARITY[i])) return PRICE[i];
        return PRICE[1];
    }

    /** A relic the build can still take, drawn by rarity weight ({@code bump}: rarer ones likelier, as in a rare room); null when it has them all. */
    @Nullable
    public static Boon relic(Build b, int bump, RandomSource r) {
        List<Boon> pool = new ArrayList<>();
        for (Boon x : DelveData.relics()) if (b.stack(x) < x.max()) pool.add(x);
        int total = 0;
        for (Boon x : pool) total += relicWeight(x, bump);
        if (total <= 0) return null;
        int n = r.nextInt(total);
        for (Boon x : pool) if ((n -= relicWeight(x, bump)) < 0) return x;
        return null;
    }

    private static int relicWeight(Boon x, int bump) {
        return bump > 0 && x.rarity() != Boon.Rarity.COMMON ? x.rarity().weight * 2 : x.rarity().weight;
    }

    /** The three cards of a pick: a weapon (a bow now and then), a piece of armour and a relic; fewer when a pool is empty. */
    public static List<Card> pick(Source s, int floor, Build b, RandomSource r) {
        List<Card> out = new ArrayList<>();
        ItemStack w = gear(r.nextInt(4) == 0 ? "ranged" : "melee", floor, s.bump, r);
        if (!w.isEmpty()) out.add(new Card(w, null, priceOf(w)));
        ItemStack a = gear("armor", floor, s.bump, r);
        if (!a.isEmpty()) out.add(new Card(a, null, priceOf(a)));
        Boon rel = relic(b, s.bump, r);
        if (rel != null) out.add(new Card(DelveItems.rune("relic"), rel, 0));
        return out;
    }
}
