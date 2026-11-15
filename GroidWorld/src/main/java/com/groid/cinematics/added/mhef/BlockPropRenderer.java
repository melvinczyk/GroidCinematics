package com.groid.cinematics.added.mhef;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.model.data.ModelData;

/**
 * GROID 0.254: {@link BlockProp}s drawn with the game's own block models. Debris and embers: their one block, tumbling. A pillar: a rough column of
 * magma, basalt and blackstone chunks (its shape seeded by its id, so every client draws the same one), rising out of the ground; the magma glows.
 */
public class BlockPropRenderer extends EntityRenderer<BlockProp> {
    private static final BlockState[] ROCK = {Blocks.MAGMA_BLOCK.defaultBlockState(), Blocks.BASALT.defaultBlockState(), Blocks.BLACKSTONE.defaultBlockState(),
            Blocks.MAGMA_BLOCK.defaultBlockState(), Blocks.POLISHED_BASALT.defaultBlockState(), Blocks.MAGMA_BLOCK.defaultBlockState()};
    private final BlockRenderDispatcher blocks;

    public BlockPropRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        this.blocks = ctx.getBlockRenderDispatcher();
        this.shadowRadius = 0.3F;
    }

    @Override
    public void render(BlockProp e, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        float age = e.tickCount + partial;
        float s = e.size();
        if (e.mode() == BlockProp.PILLAR) {
            RandomSource r = RandomSource.create(e.getId() * 7919L);
            float up = e.risen(age);
            int n = 4 + r.nextInt(2);
            float h = 0;
            pose.pushPose();
            pose.translate(0, -(1 - up) * 4.2 * s, 0);   // out of the ground
            for (int i = 0; i < n; i++) {
                float cs = s * (1.25F - i * 0.17F) * (0.85F + r.nextFloat() * 0.3F);
                BlockState st = ROCK[r.nextInt(ROCK.length)];
                pose.pushPose();
                pose.translate((r.nextFloat() - 0.5F) * 0.3F * s, h, (r.nextFloat() - 0.5F) * 0.3F * s);
                pose.mulPose(Axis.YP.rotationDegrees(r.nextFloat() * 90F));
                pose.mulPose(Axis.XP.rotationDegrees((r.nextFloat() - 0.5F) * 18F));
                pose.mulPose(Axis.ZP.rotationDegrees((r.nextFloat() - 0.5F) * 18F));
                pose.scale(cs, cs, cs);
                pose.translate(-0.5, 0, -0.5);
                int lt = st.is(Blocks.MAGMA_BLOCK) ? LightTexture.FULL_BRIGHT : light;
                this.blocks.renderSingleBlock(st, pose, buffers, lt, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, null);
                pose.popPose();
                h += cs * 0.82F;
            }
            pose.popPose();
            return;
        }
        if (e.mode() == BlockProp.FLAME) {   // GROID 0.258: burning ground: a cluster of the game's own fire, flickering, dying down at the end
            RandomSource r = RandomSource.create(e.getId() * 7919L);
            float fade = Math.min(1F, Math.min(age / 4F, (e.life() - age) / 15F));
            int n = 2 + (int) (s * 3);
            for (int i = 0; i < n; i++) {
                float a = r.nextFloat() * 6.283F, d = r.nextFloat() * s * 0.85F;
                float fs = Math.max(0.05F, fade * (0.7F + r.nextFloat() * 0.6F) * (1F + 0.12F * (float) Math.sin(age * 0.7F + i)));
                pose.pushPose();
                pose.translate(Math.cos(a) * d, 0, Math.sin(a) * d);
                pose.scale(fs, fs * (1.1F + r.nextFloat() * 0.5F), fs);
                pose.translate(-0.5, 0, -0.5);
                this.blocks.renderSingleBlock(Blocks.FIRE.defaultBlockState(), pose, buffers, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, null);
                pose.popPose();
            }
            return;
        }
        if (e.mode() == BlockProp.JET) {   // a mass of fire: a magma core inside fire, turning as it flies
            pose.pushPose();
            pose.translate(0, s * 0.5, 0);
            pose.mulPose(Axis.YP.rotationDegrees(age * 40F + e.getId() * 37));
            for (int i = 0; i < 2; i++) {
                float k = i == 0 ? s * 0.55F : s * 1.15F;
                pose.pushPose();
                pose.scale(k, k, k);
                pose.translate(-0.5, -0.5, -0.5);
                this.blocks.renderSingleBlock(i == 0 ? Blocks.MAGMA_BLOCK.defaultBlockState() : Blocks.FIRE.defaultBlockState(), pose, buffers, LightTexture.FULL_BRIGHT,
                        OverlayTexture.NO_OVERLAY, ModelData.EMPTY, null);
                pose.popPose();
            }
            pose.popPose();
            return;
        }
        BlockState st = e.block();
        pose.pushPose();
        pose.translate(0, s * 0.5, 0);
        pose.mulPose(Axis.YP.rotationDegrees(age * 23F + e.getId() * 37));
        pose.mulPose(Axis.XP.rotationDegrees(age * 31F));
        pose.scale(s, s, s);
        pose.translate(-0.5, -0.5, -0.5);
        int lt = st.is(Blocks.MAGMA_BLOCK) ? LightTexture.FULL_BRIGHT : light;
        this.blocks.renderSingleBlock(st, pose, buffers, lt, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, null);
        pose.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(BlockProp e) {
        return InventoryMenu.BLOCK_ATLAS;
    }
}
