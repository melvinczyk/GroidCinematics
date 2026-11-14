/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.renderer.MultiBufferSource
 *  net.minecraft.client.renderer.RenderType
 *  net.minecraft.client.renderer.block.BlockRenderDispatcher
 *  net.minecraft.client.renderer.entity.DisplayRenderer$BlockDisplayRenderer
 *  net.minecraft.client.renderer.entity.EntityRendererProvider$Context
 *  net.minecraft.client.renderer.texture.OverlayTexture
 *  net.minecraft.client.resources.model.BakedModel
 *  net.minecraft.util.RandomSource
 *  net.minecraft.world.entity.Display$BlockDisplay
 *  net.minecraft.world.entity.Display$BlockDisplay$BlockRenderState
 *  net.minecraft.world.level.BlockAndTintGetter
 *  net.minecraft.world.level.block.RenderShape
 *  net.minecraft.world.level.block.state.BlockState
 *  net.minecraftforge.client.RenderTypeHelper
 *  net.minecraftforge.client.model.data.ModelData
 */
package com.groid.cinematics.added.bestiary.ability.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.DisplayRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Display;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.RenderTypeHelper;
import net.minecraftforge.client.model.data.ModelData;

public final class PowerBlockRenderer
extends DisplayRenderer.BlockDisplayRenderer {
    public PowerBlockRenderer(EntityRendererProvider.Context c) {
        super(c);
    }

    public void renderInner(Display.BlockDisplay e, Display.BlockDisplay.BlockRenderState s, PoseStack pose, MultiBufferSource buf, int light, float partial) {
        BlockState st = s.blockState();
        if (st.getRenderShape() != RenderShape.MODEL) {
            super.renderInner(e, s, pose, buf, light, partial);
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        BlockRenderDispatcher dispatcher = mc.getBlockRenderer();
        BakedModel model = dispatcher.getBlockModel(st);
        int c = mc.getBlockColors().getColor(st, (BlockAndTintGetter)e.level(), e.blockPosition(), 0);
        float r = (float)(c >> 16 & 0xFF) / 255.0f;
        float g = (float)(c >> 8 & 0xFF) / 255.0f;
        float b = (float)(c & 0xFF) / 255.0f;
        for (RenderType rt : model.getRenderTypes(st, RandomSource.create((long)42L), ModelData.EMPTY)) {
            dispatcher.getModelRenderer().renderModel(pose.last(), buf.getBuffer(RenderTypeHelper.getEntityRenderType((RenderType)rt, (boolean)false)), st, model, r, g, b, light, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, rt);
        }
    }
}

