package com.groid.cinematics.trophy.client;

import com.groid.cinematics.trophy.TrophyBlock;
import com.groid.cinematics.trophy.TrophyBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;

/**
 * A placed trophy, which the chunk does not draw ({@link TrophyBlock#getRenderShape}): plain, or gold once its owner has soloed its
 * boss ({@link TrophyTier}): the boss's last phase under its glint ({@link TrophyGold}).
 */
public class TrophyRenderer implements BlockEntityRenderer<TrophyBlockEntity> {
    @Override
    public void render(TrophyBlockEntity be, float partial, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        boolean gold = TrophyTier.of(be) != null;
        var state = be.getBlockState().setValue(TrophyBlock.SOLO, gold);
        var model = Minecraft.getInstance().getBlockRenderer().getBlockModel(state);
        pose.pushPose();
        pose.translate(0, 1 / 256F, 0);                     // a hair up: faces lying on the floor z-fought the block under it
        if (gold) TrophyGold.draw(model, state, pose, buffers, light, overlay);
        else TrophyGold.statue(model, state, pose, buffers, light, overlay);
        pose.popPose();
    }
}
