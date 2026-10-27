package com.groid.cinematics.trophy;

import com.groid.cinematics.solo.SoloBoard;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

import java.util.List;

/** A trophy in hand; a solo one (BlockEntityTag Soloist, SoloMs, which it keeps when placed and broken) is gilded and names its soloist. */
public class TrophyItem extends BlockItem {
    public TrophyItem(Block block, Properties props) {
        super(block, props);
    }

    /** The solo name and time a trophy carries, or null for an ordinary one. */
    public static CompoundTag solo(ItemStack stack) {
        CompoundTag t = BlockItem.getBlockEntityData(stack);
        return t != null && !t.getString("Soloist").isEmpty() ? t : null;
    }

    /** Drawn by the mod (its item model is builtin/entity), so a solo trophy glints gold rather than the enchantment purple. */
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
        CompoundTag t = solo(stack);
        if (t == null) return;
        lines.add(Component.literal("★ Soloed by " + t.getString("Soloist")).withStyle(ChatFormatting.GOLD));
        if (t.contains("SoloMs")) lines.add(Component.literal("in " + SoloBoard.time(t.getLong("SoloMs"))).withStyle(ChatFormatting.GRAY));
    }
}
