package com.groid.cinematics.gear.armor.power;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;

import java.util.List;

/** The lines a piece of a powered set adds to its tooltip: what the set does and on which keys (they follow the player's own bindings). */
public final class PowerTips {
    private static final String[] KEYS = {"key.groidcinematics.power_primary", "key.groidcinematics.power_ultimate", "key.groidcinematics.power_third", "key.groidcinematics.power_fourth"};

    private PowerTips() {}

    public static void append(String set, boolean headOnly, List<Component> tip) {
        append(set, set, headOnly, tip);
    }

    /** {@code look} is the set's own name where it is another set's colours (Orion's, the Paladin of Justice's), which names its own moves. */
    public static void append(String set, String look, boolean headOnly, List<Component> tip) {
        ArmorPower power = Powers.get(set);
        if (power == null) return;
        String p = "power.groidcinematics." + (net.minecraft.locale.Language.getInstance().has("power.groidcinematics." + look + ".1") ? look : set);
        tip.add(Component.translatable(headOnly ? "power.groidcinematics.worn" : "power.groidcinematics.full_set").withStyle(ChatFormatting.GOLD));
        for (int s = 0; s < Powers.SLOTS; s++)
            if (power.has(s) && net.minecraft.locale.Language.getInstance().has(p + "." + (s + 1)))
                tip.add(Component.translatable("power.groidcinematics.line", Component.keybind(KEYS[s]), Component.translatable(p + "." + (s + 1))).withStyle(ChatFormatting.GRAY));
        if (net.minecraft.locale.Language.getInstance().has(p + ".passive")) tip.add(Component.translatable(p + ".passive").withStyle(ChatFormatting.DARK_AQUA));
    }

    /** Client, Forge bus: another mod's own armor (the Enforcer's) says what its set does too. */
    public static void foreign(ItemTooltipEvent e) {
        ItemStack stack = e.getItemStack();
        String set = Powers.foreignSet(stack.getItem());
        if (set != null) append(set, false, e.getToolTip());
    }
}
