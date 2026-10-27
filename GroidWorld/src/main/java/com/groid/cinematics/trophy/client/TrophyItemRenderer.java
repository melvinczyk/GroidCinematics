package com.groid.cinematics.trophy.client;

import com.groid.cinematics.trophy.TrophyItem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.model.data.ModelData;

/** A trophy as an item (hand, inventory, worn, framed): its statue, and a solo one's gold over it ({@link TrophyGold}). */
public class TrophyItemRenderer extends BlockEntityWithoutLevelRenderer {
    public static final TrophyItemRenderer INSTANCE = new TrophyItemRenderer();

    private TrophyItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext ctx, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        if (!(stack.getItem() instanceof BlockItem item)) return;
        var state = item.getBlock().defaultBlockState();
        var blocks = Minecraft.getInstance().getBlockRenderer();
        var model = blocks.getBlockModel(state);
        blocks.getModelRenderer().renderModel(pose.last(), buffers.getBuffer(Sheets.cutoutBlockSheet()), state, model, 1F, 1F, 1F, light, overlay,
                ModelData.EMPTY, RenderType.cutout());
        if (TrophyItem.solo(stack) != null) TrophyGold.draw(model, state, pose, buffers, light, overlay);
    }
}
