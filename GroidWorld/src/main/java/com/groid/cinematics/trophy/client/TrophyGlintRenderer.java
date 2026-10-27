package com.groid.cinematics.trophy.client;

import com.groid.cinematics.trophy.TrophyBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraftforge.client.model.data.ModelData;

/**
 * A placed solo trophy's gold ({@link TrophyGold}). The glint only draws where its own buffers already drew (equal depth), so the model
 * is drawn here again rather than relying on the chunk's copy. Quads are asked for by the model's own layer (cutout): an OBJ model hands
 * out none for any other.
 */
public class TrophyGlintRenderer implements BlockEntityRenderer<TrophyBlockEntity> {
    @Override
    public void render(TrophyBlockEntity be, float partial, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        if (com.groid.cinematics.trophy.Solo.of(be) == null) return;
        var state = be.getBlockState();
        var blocks = Minecraft.getInstance().getBlockRenderer();
        var model = blocks.getBlockModel(state);
        blocks.getModelRenderer().renderModel(pose.last(), buffers.getBuffer(Sheets.cutoutBlockSheet()), state, model, 1F, 1F, 1F, light, overlay,
                ModelData.EMPTY, RenderType.cutout());
        TrophyGold.draw(model, state, pose, buffers, light, overlay);
    }
}
