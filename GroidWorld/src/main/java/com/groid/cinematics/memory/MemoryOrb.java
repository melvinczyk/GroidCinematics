package com.groid.cinematics.memory;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import com.groid.cinematics.memory.delve.Facet;
import com.groid.cinematics.memory.delve.Pact;
import com.groid.cinematics.memory.delve.Rating;

import java.util.List;

/**
 * A memory orb: one per {@link OrbTier}, and an <b>Unquiet</b> version of each (a harder memory with a richer reward). Using one, whatever the orb, brings the player
 * into the Memory Hall ({@link Hall#enter}), never straight into a dungeon: there it is laid on an altar, a memory boss's or a dungeon's, and spent the moment that
 * fight or delve begins, win or lose (docs/delve/MEMORY_HALL.md). If the Hall cannot open, the orb is kept.
 */
public final class MemoryOrb extends Item {
    public final OrbTier tier;
    public final boolean unquiet;

    MemoryOrb(OrbTier tier, boolean unquiet, Properties props) {
        super(props);
        this.tier = tier;
        this.unquiet = unquiet;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player p, InteractionHand hand) {
        ItemStack stack = p.getItemInHand(hand);
        if (level.isClientSide || !(p instanceof ServerPlayer sp)) return InteractionResultHolder.consume(stack);
        if (sp.isShiftKeyDown()) {                                          // sneak-use: cycle the Pact, up to the highest earned
            int max = com.groid.cinematics.memory.delve.Remembrance.of(sp.server, sp.getUUID()).pact;
            int next = Pact.of(stack) >= max ? 0 : Pact.of(stack) + 1;
            Pact.set(stack, next);
            sp.displayClientMessage(Component.literal(next == 0 ? "Difficulty 0" : "Difficulty " + next + ": " + Pact.NAMES[next])
                    .withStyle(Style.EMPTY.withColor(next == 0 ? 0xAAAAAA : 0xC9A0DC)), true);
            if (max == 0) sp.displayClientMessage(Component.literal("Clear a run first."), true);
            return InteractionResultHolder.success(stack);
        }
        if (!MemoryRealm.enter(sp, tier, unquiet, false, MemoryRealm.Kind.TRIAL, Pact.of(stack), stack)) return InteractionResultHolder.fail(stack);   // TRIAL: the Memory Hall, for every orb
        if (!sp.getAbilities().instabuild && !Hall.in(sp)) stack.shrink(1);     // the Memory Hall keeps the orb: it is laid on an altar and spent when the fight or delve begins
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return unquiet;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tip, TooltipFlag flag) {
        tip.add(Component.literal("Use: enter the Memory Hall").withStyle(Style.EMPTY.withColor(0xAAAAAA)));
        tip.add(Component.literal("Rewards: " + tier.id.substring(0, 1).toUpperCase() + tier.id.substring(1)).withStyle(Style.EMPTY.withColor(tier.color)));
        int pact = Pact.of(stack);
        if (pact > 0) {
            tip.add(Component.literal("Difficulty " + pact + " (rewards x" + String.format(java.util.Locale.ROOT, "%.1f", Pact.spoilsMult(pact)) + "):").withStyle(Style.EMPTY.withColor(0xC9A0DC)));
            for (int i = 1; i <= pact; i++) tip.add(Component.literal("  " + Pact.NAMES[i] + ": " + Pact.DESC[i]).withStyle(Style.EMPTY.withColor(0x9A7AAA)));
        }
        int found = Rating.found(stack), rating = Rating.of(tier, found);
        if (found > 0) {
            tip.add(Component.literal("Found " + found + " blocks out. Rating " + rating + (rating > 0 ? ": +" + Math.round(Rating.FRAGMENTS * rating * 100) + "% Fragments, +" + Math.round(Rating.REWARDS * rating * 100) + "% rewards, tougher foes" : " (find them further out for more)"))
                    .withStyle(Style.EMPTY.withColor(0xE0C060)));
        } else tip.add(Component.literal("Rating 0 (orbs found further out rate higher)").withStyle(Style.EMPTY.withColor(0x998040)));
        Facet facet = Facet.of(stack);
        if (facet != null) {
            tip.add(Component.literal(facet.label + ": " + (facet == Facet.KEYED ? "opens " + Facet.setName(Facet.set(stack)) + "." : facet.desc)).withStyle(Style.EMPTY.withColor(0x7FD0E8)));
        }
        tip.add(Component.literal("Sneak-use: difficulty").withStyle(Style.EMPTY.withColor(0x777777)));
        if (unquiet) {
            tip.add(Component.literal("Unquiet: harder, double rewards").withStyle(Style.EMPTY.withColor(0xC9A0DC)));
            tip.add(Component.literal("  a beast gem on top; a delve keeps all its Fragments").withStyle(Style.EMPTY.withColor(0x9A7AAA)));
        }
        tip.add(Component.literal("Spent when the fight or delve begins, win or lose").withStyle(Style.EMPTY.withColor(0x777777)));
    }
}
