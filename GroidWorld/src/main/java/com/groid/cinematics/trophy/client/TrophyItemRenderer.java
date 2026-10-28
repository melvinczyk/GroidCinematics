package com.groid.cinematics.trophy.client;

import com.groid.cinematics.trophy.Solo;
import com.groid.cinematics.trophy.TrophyBlock;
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

/** A trophy as an item (hand, inventory, worn, framed): its statue; a solo one in its boss's last phase, gilded ({@link TrophyGold}). */
public class TrophyItemRenderer extends BlockEntityWithoutLevelRenderer {
    public static final TrophyItemRenderer INSTANCE = new TrophyItemRenderer();

    private TrophyItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext ctx, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        if (!(stack.getItem() instanceof BlockItem item)) return;
        boolean solo = Solo.of(stack) != null;
        var state = item.getBlock().defaultBlockState().setValue(TrophyBlock.SOLO, solo);
        var blocks = Minecraft.getInstance().getBlockRenderer();
        var model = blocks.getBlockModel(state);
        if (solo) TrophyGold.draw(model, state, pose, buffers, light, overlay);
        else blocks.getModelRenderer().renderModel(pose.last(), buffers.getBuffer(Sheets.cutoutBlockSheet()), state, model, 1F, 1F, 1F, light, overlay,
                ModelData.EMPTY, RenderType.cutout());
    }
}
