package com.groid.cinematics.trophy.client;

import com.groid.cinematics.trophy.TrophyBlock;
import com.groid.cinematics.trophy.TrophyBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;

/** A placed solo trophy ({@code solo=true}, which the chunk does not draw: {@link TrophyBlock#getRenderShape}): the statue under its gold ({@link TrophyGold}). */
public class TrophyGlintRenderer implements BlockEntityRenderer<TrophyBlockEntity> {
    @Override
    public void render(TrophyBlockEntity be, float partial, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        var state = be.getBlockState();
        if (!state.getValue(TrophyBlock.SOLO)) return;
        pose.pushPose();
        pose.translate(0, 1 / 256F, 0);                     // a hair up: faces lying on the floor z-fought the block under it
        TrophyGold.draw(Minecraft.getInstance().getBlockRenderer().getBlockModel(state), state, pose, buffers, light, overlay);
        pose.popPose();
    }
}
