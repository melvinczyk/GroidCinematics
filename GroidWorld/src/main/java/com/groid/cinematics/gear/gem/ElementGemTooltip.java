package com.groid.cinematics.gear.gem;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/** The element gems' ability, told on the gem itself (the stats are the fork's own tooltip). */
public final class ElementGemTooltip {
    private ElementGemTooltip() {}

    @SubscribeEvent
    public static void tip(ItemTooltipEvent e) {
        CompoundTag t = e.getItemStack().getTag();
        if (t == null || !t.getString("gem").startsWith(ElementGems.PREFIX)) return;
        GemElement el = GemElement.of(t.getString("gem").substring(ElementGems.PREFIX.length()));
        if (el == null) return;
        Style c = Style.EMPTY.withColor(el.tint);
        e.getToolTip().add(Component.literal(el.ability).withStyle(c).append(Component.literal(" (an aura, and a move that goes off by itself)").withStyle(ChatFormatting.GRAY)));
        e.getToolTip().add(Component.literal("Every " + el.cooldown + " s while a foe is near; epic, mythic and ancient hit 20% harder and rest 10% less each step.").withStyle(ChatFormatting.GRAY));
        e.getToolTip().add(Component.literal("Each further " + el.id() + " gem you wear shortens the rest and widens its reach.").withStyle(ChatFormatting.DARK_GRAY));
    }
}
