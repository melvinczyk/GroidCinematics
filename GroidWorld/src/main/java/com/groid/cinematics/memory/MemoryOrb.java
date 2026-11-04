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

import java.util.List;

/**
 * A memory orb: one per {@link OrbTier}, and an <b>Unquiet</b> version of each (a harder memory with a richer reward). Using one spends it
 * and sends the player into a memory ({@link MemoryRealm#enter}); if the memory cannot start, the orb is kept.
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
            sp.displayClientMessage(Component.literal(next == 0 ? "No pact." : "Pact " + next + ": " + Pact.NAMES[next] + " (" + Pact.DESC[next] + ")")
                    .withStyle(Style.EMPTY.withColor(next == 0 ? 0xAAAAAA : 0xC9A0DC)), true);
            if (max == 0) sp.displayClientMessage(Component.literal("Clear a delve to open the first Pact."), false);
            return InteractionResultHolder.success(stack);
        }
        if (!MemoryRealm.enter(sp, tier, unquiet, false, null, Pact.of(stack), stack)) return InteractionResultHolder.fail(stack);
        if (!sp.getAbilities().instabuild) stack.shrink(1);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return unquiet;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tip, TooltipFlag flag) {
        tip.add(Component.literal("Use to enter a memory.").withStyle(Style.EMPTY.withColor(0xAAAAAA)));
        tip.add(Component.literal("Pays " + tier.id.substring(0, 1).toUpperCase() + tier.id.substring(1) + " rewards.").withStyle(Style.EMPTY.withColor(tier.color)));
        int pact = Pact.of(stack);
        if (pact > 0) {
            tip.add(Component.literal("Pact " + pact + " (spoils x" + String.format(java.util.Locale.ROOT, "%.1f", Pact.spoilsMult(pact)) + "):").withStyle(Style.EMPTY.withColor(0xC9A0DC)));
            for (int i = 1; i <= pact; i++) tip.add(Component.literal("  " + Pact.NAMES[i] + ": " + Pact.DESC[i]).withStyle(Style.EMPTY.withColor(0x9A7AAA)));
        }
        Facet facet = Facet.of(stack);
        if (facet != null) {
            tip.add(Component.literal(facet.label + ": " + (facet == Facet.KEYED ? "opens " + Facet.setName(Facet.set(stack)) + "." : facet.desc)).withStyle(Style.EMPTY.withColor(0x7FD0E8)));
            tip.add(Component.literal("Always opens a delve.").withStyle(Style.EMPTY.withColor(0x777777)));
        } else if (pact > 0) tip.add(Component.literal("A Pact: it will open a delve.").withStyle(Style.EMPTY.withColor(0x777777)));
        tip.add(Component.literal("An anvil and 8 gem dust: a new facet.").withStyle(Style.EMPTY.withColor(0x777777)));
        tip.add(Component.literal("Sneak-use to set a Pact.").withStyle(Style.EMPTY.withColor(0x777777)));
        if (unquiet) tip.add(Component.literal("Unquiet: a harder memory, a richer reward.").withStyle(Style.EMPTY.withColor(0xC9A0DC)));
        tip.add(Component.literal("Spent when the memory begins.").withStyle(Style.EMPTY.withColor(0x777777)));
    }
}
