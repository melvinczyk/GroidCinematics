package com.groid.cinematics.memory.delve;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;

import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/**
 * What synergies count: tags on boons and relics (data) and on the gear a player holds. Gear tags are derived, never listed per item, so a weapon from any mod joins
 * the synergies: attack speed (fast / heavy), a bow (ranged) and keywords in its Apotheosis affixes.
 */
public final class Tags {
    private Tags() {}

    /** Keywords found in an item's Apotheosis affix ids, and the tag each gives. */
    private static final String[][] AFFIX = {
            {"infernal", "fire"}, {"festive", "fire"}, {"glacial", "ice"}, {"venomous", "bleed"}, {"lacerating", "bleed"}, {"bloodletting", "bleed"}, {"caustic", "bleed"},
            {"vampiric", "sustain"}, {"revitalizing", "sustain"}, {"bolstering", "sustain"}, {"thunderstruck", "storm"}, {"psychic", "storm"},
            {"violent", "fast"}, {"graceful", "fast"}, {"elusive", "fast"}, {"nimble", "fast"}, {"windswept", "fast"},
            {"executing", "heavy"}, {"cleaving", "heavy"}, {"giant_slaying", "heavy"}, {"annihilating", "heavy"}, {"decimating", "heavy"}, {"berserking", "heavy"},
            {"stalwart", "guard"}, {"ironforged", "guard"}, {"steel_touched", "guard"}, {"blockading", "guard"}, {"runed", "guard"}, {"dwarven", "guard"}, {"elastic", "guard"},
            {"piercing", "crit"}, {"intricate", "crit"}, {"murderous", "crit"}, {"fortunate", "loot"}, {"lucky", "loot"},
    };

    /** The tags of one item: weapon speed, a bow, and its affixes. */
    public static Set<String> of(ItemStack s) {
        Set<String> t = new LinkedHashSet<>();
        if (s.isEmpty()) return t;
        t.addAll(CurioPool.tags(s));
        if (s.getItem() instanceof BowItem || s.getItem() instanceof CrossbowItem) t.add("ranged");
        double speed = 0;
        boolean weapon = false;
        for (AttributeModifier m : s.getAttributeModifiers(EquipmentSlot.MAINHAND).get(Attributes.ATTACK_SPEED)) {
            speed += m.getAmount();
            weapon = true;
        }
        if (weapon) {
            speed += 4.0;
            if (speed >= 1.8) t.add("fast");
            else if (speed <= 1.0) t.add("heavy");
        }
        var tag = s.getTag();
        if (tag != null && tag.contains("affix_data")) {
            String a = tag.getCompound("affix_data").toString().toLowerCase(java.util.Locale.ROOT);
            for (String[] k : AFFIX) if (a.contains(k[0])) t.add(k[1]);
        }
        return t;
    }

    /** Every tag the player holds, and how many items or stacks carry it: boons and relics (by stacks) plus the gear in hand and worn. */
    public static Map<String, Integer> count(ServerPlayer p, Build b) {
        Map<String, Integer> n = new HashMap<>();
        for (Map.Entry<String, Integer> e : b.stacks.entrySet()) {
            Boon x = DelveData.boon(e.getKey());
            if (x != null) for (String t : x.tags()) n.merge(t, e.getValue(), Integer::sum);
        }
        for (EquipmentSlot s : EquipmentSlot.values())
            if (s != EquipmentSlot.OFFHAND || p.getOffhandItem().getItem() instanceof net.minecraft.world.item.ShieldItem)
                for (String t : of(p.getItemBySlot(s))) n.merge(t, 1, Integer::sum);
        for (ItemStack c : CurioPool.worn(p)) for (String t : of(c)) n.merge(t, 1, Integer::sum);
        return n;
    }

    /** A cheap fingerprint of the gear tags, to see when a swap changes what synergies count. */
    public static int signature(ServerPlayer p) {
        int h = 0;
        for (EquipmentSlot s : EquipmentSlot.values()) h = h * 31 + of(p.getItemBySlot(s)).hashCode();
        for (ItemStack c : CurioPool.worn(p)) h = h * 31 + of(c).hashCode();
        return h;
    }
}
