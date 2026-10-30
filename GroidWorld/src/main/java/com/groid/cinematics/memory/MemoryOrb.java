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
        if (!MemoryRealm.enter(sp, tier, unquiet)) return InteractionResultHolder.fail(stack);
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
        if (unquiet) tip.add(Component.literal("Unquiet: a harder memory, a richer reward.").withStyle(Style.EMPTY.withColor(0xC9A0DC)));
        tip.add(Component.literal("Spent when the memory begins.").withStyle(Style.EMPTY.withColor(0x777777)));
    }
}
