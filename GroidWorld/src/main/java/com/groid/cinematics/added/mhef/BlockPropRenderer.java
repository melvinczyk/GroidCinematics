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
    /** GROID 0.265 (owner: "why are the spikes volcano themed... think of a completely new spike"): ice crystals and rock stalagmites, not a magma column. */
    private static final BlockState[] ICE = {Blocks.BLUE_ICE.defaultBlockState(), Blocks.PACKED_ICE.defaultBlockState(), Blocks.BLUE_ICE.defaultBlockState(),
            Blocks.PACKED_ICE.defaultBlockState(), Blocks.BLUE_ICE.defaultBlockState(), Blocks.ICE.defaultBlockState(), Blocks.ICE.defaultBlockState()};
    private static final BlockState[] STONE = {Blocks.DEEPSLATE.defaultBlockState(), Blocks.COBBLED_DEEPSLATE.defaultBlockState(), Blocks.TUFF.defaultBlockState(),
            Blocks.DEEPSLATE.defaultBlockState(), Blocks.COBBLED_DEEPSLATE.defaultBlockState(), Blocks.DEEPSLATE.defaultBlockState(), Blocks.TUFF.defaultBlockState()};
    private static final BlockState[] MUD = {Blocks.MUD.defaultBlockState(), Blocks.PACKED_MUD.defaultBlockState(), Blocks.MUD.defaultBlockState(), Blocks.MUD.defaultBlockState(),
            Blocks.PACKED_MUD.defaultBlockState(), Blocks.MUD.defaultBlockState(), Blocks.MUD.defaultBlockState()};
    /** GROID 0.269: a water geyser: churning water-glass, lighter at the crest. */
    private static final BlockState[] WATER = {Blocks.BLUE_STAINED_GLASS.defaultBlockState(), Blocks.LIGHT_BLUE_STAINED_GLASS.defaultBlockState(), Blocks.LIGHT_BLUE_STAINED_GLASS.defaultBlockState(),
            Blocks.BLUE_STAINED_GLASS.defaultBlockState(), Blocks.WHITE_STAINED_GLASS.defaultBlockState(), Blocks.LIGHT_BLUE_STAINED_GLASS.defaultBlockState(), Blocks.WHITE_STAINED_GLASS.defaultBlockState()};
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
        if (e.mode() == BlockProp.PILLAR && !e.block().is(Blocks.MAGMA_BLOCK)) {   // ice crystals or rock stalagmites: a tall tapering spike with leaning satellites
            boolean water = e.block().is(Blocks.LIGHT_BLUE_STAINED_GLASS), ice = e.block().is(Blocks.PACKED_ICE) || water, mud = e.block().is(Blocks.MUD);
            RandomSource r = RandomSource.create(e.getId() * 7919L);
            float up = e.risen(age);
            pose.pushPose();
            pose.translate(0, -(1 - up) * (ice ? 6.2 : mud ? 3.4 : 4.4) * s, 0);   // out of the ground
            BlockState[] mats = water ? WATER : ice ? ICE : mud ? MUD : STONE;
            this.spike(pose, buffers, light, mats, s * (ice ? 0.95F : mud ? 1.7F : 1.25F), s * (ice ? 5.2F : mud ? 3.0F : 3.6F), (r.nextFloat() - 0.5F) * 10F, (r.nextFloat() - 0.5F) * 10F, r);
            int sat = ice ? 3 : mud ? 4 : 2;
            for (int i = 0; i < sat; i++) {   // the cluster: smaller spikes round the base, leaning out
                float a = (i + r.nextFloat() * 0.6F) * 6.2832F / sat;
                float k = 0.42F + r.nextFloat() * 0.25F;
                pose.pushPose();
                pose.translate(Math.cos(a) * s * 0.62F, -0.05F, Math.sin(a) * s * 0.62F);
                pose.mulPose(Axis.YP.rotationDegrees(-a * 57.2958F));
                pose.mulPose(Axis.ZP.rotationDegrees(-(ice ? 24F : 16F) - r.nextFloat() * 10F));
                this.spike(pose, buffers, light, mats, s * (ice ? 0.95F : mud ? 1.7F : 1.25F) * k, s * (ice ? 5.2F : mud ? 3.0F : 3.6F) * (k + 0.1F), 0, 0, r);
                pose.popPose();
            }
            pose.popPose();
            return;
        }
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

    /** One spike: layers of the block, each narrower than the one below and a quarter turn off, so the stack reads as one pointed crystal or stalagmite, leaning by (lx, lz) degrees. */
    private void spike(PoseStack pose, MultiBufferSource buffers, int light, BlockState[] mats, float base, float height, float lx, float lz, RandomSource r) {
        int n = 8;
        pose.pushPose();
        pose.mulPose(Axis.XP.rotationDegrees(lx));
        pose.mulPose(Axis.ZP.rotationDegrees(lz));
        float y = 0;
        for (int i = 0; i < n; i++) {
            float t = i / (float) (n - 1);
            float w = base * (1F - t * 0.9F);   // a point at the top
            float ch = height / n * (1.35F - 0.6F * t);
            pose.pushPose();
            pose.translate(0, y, 0);
            pose.mulPose(Axis.YP.rotationDegrees(i * 31F + 12F));
            pose.scale(w, ch, w);
            pose.translate(-0.5, 0, -0.5);
            this.blocks.renderSingleBlock(mats[i % mats.length], pose, buffers, light, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, null);
            pose.popPose();
            y += ch * 0.86F;
        }
        pose.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(BlockProp e) {
        return InventoryMenu.BLOCK_ATLAS;
    }
}
