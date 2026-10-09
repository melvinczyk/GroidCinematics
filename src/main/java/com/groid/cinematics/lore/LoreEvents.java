package com.groid.cinematics.lore;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Items;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.List;

/** Small server-side touches: the Eye of Ender is not quite alone, and trophies carry an inscription. */
public final class LoreEvents {
    private static final List<String> EYE = List.of(
            "You feel watched.",
            "The eye is warm. It should not be.",
            "For a moment the ground holds its breath.",
            "Something far below turns to look.",
            "It points. Something else points back.",
            "The air is attentive.");
    private static final java.util.Map<java.util.UUID, Long> TROPHY_COOLDOWN = new java.util.HashMap<>();

    private LoreEvents() {}

    @SubscribeEvent
    public static void eye(PlayerInteractEvent.RightClickItem e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || e.getHand() != InteractionHand.MAIN_HAND) return;
        if (!e.getItemStack().is(Items.ENDER_EYE)) return;
        if (p.getRandom().nextInt(3) != 0) return;
        p.displayClientMessage(Component.literal(EYE.get(p.getRandom().nextInt(EYE.size())))
                .withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC), true);
    }

    @SubscribeEvent
    public static void trophy(PlayerInteractEvent.RightClickBlock e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || e.getHand() != InteractionHand.MAIN_HAND || p.isShiftKeyDown()) return;
        var id = ForgeRegistries.BLOCKS.getKey(e.getLevel().getBlockState(e.getPos()).getBlock());
        if (id == null || !id.getPath().endsWith("_trophy")) return;
        var lines = LoreData.tooltip(id.toString());
        if (lines.isEmpty()) return;
        long now = p.level().getGameTime();
        if (now - TROPHY_COOLDOWN.getOrDefault(p.getUUID(), -100L) < 40) return;
        TROPHY_COOLDOWN.put(p.getUUID(), now);
        for (String s : lines) p.displayClientMessage(Component.literal(s).withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC), false);
    }
}
