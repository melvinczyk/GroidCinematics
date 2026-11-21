package com.groid.cinematics.memory.delve;

import com.groid.cinematics.core.net.CineNetwork.PickCard;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/** What a pick screen shows for a piece of gear, a relic or a boon: its name, rarity colour and tier, what it does and the tags synergies count. */
public final class PickCards {
    private PickCards() {}

    /** Colours by tier: common, uncommon, rare, epic, legendary or mythic. */
    public static final int[] COLOR = {0xB8B8B8, 0x5FD35F, 0x4FA8FF, 0xB560FF, 0xFFA030};
    private static final String[] NAME = {"Common", "Uncommon", "Rare", "Epic", "Mythic"};

    /** The tier of Apotheosis loot (index into {@link RunLoot#RARITY}), 1 (uncommon) when it has none. */
    static int tierOf(ItemStack s) {
        CompoundTag tag = s.getTag();
        String r = tag != null && tag.contains("affix_data") ? tag.getCompound("affix_data").getString("rarity") : "";
        for (int i = RunLoot.RARITY.length - 1; i >= 0; i--) if (r.endsWith(RunLoot.RARITY[i])) return i;
        return r.endsWith("ancient") ? 4 : 1;
    }

    public static PickCard gear(ItemStack s, String note) {
        int t = tierOf(s);
        String kind = s.getAttributeModifiers(net.minecraft.world.entity.EquipmentSlot.MAINHAND).containsKey(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE) ? "Weapon" : "Armour";
        return new PickCard("gear", s, s.getHoverName().getString(), COLOR[t], t, NAME[t] + " " + kind, "", List.of(), note);
    }

    /** A piece at the blacksmith: its name in its rarity's colour, the rarity it is now, and what the smith asks (a curio card: no comparison with what you wear). */
    public static PickCard smith(ItemStack s, String text) {
        int t = Math.max(0, Smith.rarity(s));
        return new PickCard("curio", s, s.getHoverName().getString(), COLOR[t], t, "", (Smith.rarity(s) < 0 ? "Plain" : NAME[t]) + ". " + text, List.of(), "");
    }

    /** A boon; {@code owned} how many the build holds. */
    public static PickCard boon(Boon b, int owned, ItemStack icon) {
        int t = switch (b.rarity()) {
            case COMMON -> 0;
            case RARE -> 2;
            case EPIC -> 3;
            default -> 4;
        };
        Integer c = ChatFormatting.getByName(b.rarity().color).getColor();
        return new PickCard("boon", icon, b.name(), c == null ? COLOR[t] : c, t, "", b.desc(), List.of(), "");
    }

    /** A curio from the pack's accessory mods: shown by its own tooltip, tagged for synergies, worn in its slot when taken. */
    public static PickCard curio(ItemStack s, int tier) {
        int t = Math.max(0, Math.min(4, tier));
        return new PickCard("curio", s, s.getHoverName().getString(), COLOR[t], t, "", "", List.of(), "");
    }
}
