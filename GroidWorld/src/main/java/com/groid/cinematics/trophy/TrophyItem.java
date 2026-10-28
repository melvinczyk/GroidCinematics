package com.groid.cinematics.trophy;

import com.groid.cinematics.solo.SoloBoard;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

import java.util.List;

/** A trophy in hand; a gold one (its owner has soloed its boss, or it carries a {@link Solo}) is drawn gilded in its boss's last phase and names its soloist. */
public class TrophyItem extends BlockItem {
    public TrophyItem(Block block, Properties props) {
        super(block, props);
    }

    /** Drawn by the mod (its item model is builtin/entity), so a solo trophy can be gilded. */
    @Override
    public void initializeClient(java.util.function.Consumer<net.minecraftforge.client.extensions.common.IClientItemExtensions> consumer) {
        consumer.accept(new net.minecraftforge.client.extensions.common.IClientItemExtensions() {
            @Override
            public net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer getCustomRenderer() {
                return com.groid.cinematics.trophy.client.TrophyItemRenderer.INSTANCE;
            }
        });
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> lines, TooltipFlag flag) {
        tooltip(stack, lines);
    }

    /**
     * "★ Soloed by <name> in <time>" once its owner has soloed its boss (their fastest, live: {@code client/TrophyTier}), else
     * "Earned by <owner>"; for ours and other mods' trophies alike. Tooltips are drawn on the client only.
     */
    public static void tooltip(ItemStack stack, List<Component> lines) {
        var gold = com.groid.cinematics.trophy.client.TrophyTier.of(stack);
        if (gold != null) {
            lines.add(Component.literal("★ Soloed by " + gold.name()).withStyle(ChatFormatting.GOLD));
            if (gold.ms() >= 0) lines.add(Component.literal("in " + SoloBoard.time(gold.ms())).withStyle(ChatFormatting.GRAY));
            return;
        }
        Owner owner = Owner.of(stack);
        if (owner != null) lines.add(Component.literal("Earned by " + owner.name()).withStyle(ChatFormatting.GRAY));
    }
}
