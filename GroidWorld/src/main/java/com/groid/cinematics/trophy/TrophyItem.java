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

/** A trophy in hand; a solo one ({@link Solo}) is drawn gilded in its boss's last phase and names its soloist. */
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

    /** "★ Soloed by <name> in <time>", for ours and other mods' trophies alike. */
    public static void tooltip(ItemStack stack, List<Component> lines) {
        Solo s = Solo.of(stack);
        if (s == null) return;
        lines.add(Component.literal("★ Soloed by " + s.name()).withStyle(ChatFormatting.GOLD));
        if (s.ms() >= 0) lines.add(Component.literal("in " + SoloBoard.time(s.ms())).withStyle(ChatFormatting.GRAY));
    }
}
