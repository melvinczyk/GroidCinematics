package com.groid.cinematics.lore.helvar.wisp;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

import java.util.ArrayList;
import java.util.List;

/** Small things it can tell a player about themselves: how long they have been here, how full their pack is, what the item in their hand is. */
final class WispExtras {
    private WispExtras() {}

    static List<String> days(ServerLevel level, ServerPlayer p) {
        long age = level.getGameTime() / 24000L, day = level.getDayTime() / 24000L + 1;
        long t = level.getDayTime() % 24000L;
        String part = t < 6000 ? "morning" : t < 12000 ? "afternoon" : t < 13000 ? "dusk" : t < 23000 ? "night" : "dawn";
        return List.of("It's day " + WispText.k(String.valueOf(day)) + ", " + part + ". This world is " + age + " day" + (age == 1 ? "" : "s") + " old.");
    }

    static List<String> packSpace(ServerLevel level, ServerPlayer p) {
        int free = 0, nearly = 0;
        var inv = p.getInventory().items;
        for (int i = 0; i < 36; i++) {
            ItemStack s = inv.get(i);
            if (s.isEmpty()) free++;
            else if (s.isStackable() && s.getCount() >= s.getMaxStackSize() * 0.9) nearly++;
        }
        String line = free == 0 ? "Your pack is " + WispText.k("full") + "." : "You have " + WispText.k(free + " free slot" + (free == 1 ? "" : "s")) + " of 36.";
        if (nearly > 0 && free < 12) line += " " + nearly + " stack" + (nearly == 1 ? " is" : "s are") + " nearly full.";
        List<String> out = new ArrayList<>();
        out.add(line);
        int chest = WispStash.nearestChest(level, p);
        if (free < 8 && chest >= 0) out.add("Your nearest chest is " + chest + " blocks away. 'Put my stuff away' and I'll carry it over.");
        return out;
    }

    static List<String> itemInfo(ServerPlayer p) {
        ItemStack s = p.getMainHandItem().isEmpty() ? p.getOffhandItem() : p.getMainHandItem();
        if (s.isEmpty()) return List.of("Your hands are empty. Hold something and ask again.");
        List<String> bits = new ArrayList<>();
        bits.add(WispText.k(s.getHoverName().getString()) + (s.getCount() > 1 ? " x" + s.getCount() : "") + ", " + s.getRarity().name().toLowerCase() + ".");
        if (s.isDamageableItem()) bits.add("Durability " + (s.getMaxDamage() - s.getDamageValue()) + " of " + s.getMaxDamage() + ".");
        var ench = EnchantmentHelper.getEnchantments(s);
        if (s.getItem() instanceof EnchantedBookItem) ench = EnchantmentHelper.deserializeEnchantments(EnchantedBookItem.getEnchantments(s));
        if (!ench.isEmpty()) {
            List<String> e = new ArrayList<>();
            ench.forEach((k, v) -> e.add(k.getFullname(v).getString()));
            bits.add("Enchanted: " + String.join(", ", e) + ".");
        }
        var mods = s.getAttributeModifiers(EquipmentSlot.MAINHAND);
        double dmg = 0;
        for (var m : mods.get(Attributes.ATTACK_DAMAGE)) dmg += m.getAmount();
        if (dmg > 0) bits.add("About " + String.format("%.1f", dmg + 1) + " damage a hit.");
        else if (s.isEdible() && s.getFoodProperties(p) != null) bits.add("Food: " + s.getFoodProperties(p).getNutrition() + " hunger.");
        if (bits.size() == 1) bits.add("Nothing remarkable about it that I can see.");
        return bits;
    }
}
