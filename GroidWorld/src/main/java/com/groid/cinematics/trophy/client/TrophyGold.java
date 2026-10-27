package com.groid.cinematics.trophy.client;

import com.groid.cinematics.GroidCinematics;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.model.data.ModelData;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.List;

/**
 * A solo trophy's gold, over a model already drawn by the same buffers: a gold sheen added over every face (at a slight depth
 * offset, brighter on top than on the sides), then a gold glint sweeping across it (textures/misc/trophy_gold_glint.png, which tools/gen_trophies.py draws;
 * the glint's UVs come from the statue's own positions, since a quad's atlas UVs span only a few pixels of the glint).
 */
public final class TrophyGold extends RenderType {
    private static final float STRIPES = 1.2F;
    private static final RenderType GILD = create("groidcinematics_trophy_gild", DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS, 256, false, false,
            CompositeState.builder().setShaderState(RENDERTYPE_LIGHTNING_SHADER).setTransparencyState(LIGHTNING_TRANSPARENCY).setCullState(NO_CULL)
                    .setLayeringState(POLYGON_OFFSET_LAYERING).setWriteMaskState(COLOR_WRITE).createCompositeState(false));
    private static final RenderType GLINT = create("groidcinematics_trophy_gold_glint", DefaultVertexFormat.POSITION_TEX, VertexFormat.Mode.QUADS, 256, false, false,
            CompositeState.builder().setShaderState(RENDERTYPE_ENTITY_GLINT_DIRECT_SHADER).setTextureState(new TextureStateShard(GroidCinematics.id("textures/misc/trophy_gold_glint.png"), true, false))
                    .setWriteMaskState(COLOR_WRITE).setCullState(NO_CULL).setDepthTestState(EQUAL_DEPTH_TEST).setTransparencyState(GLINT_TRANSPARENCY)
                    .setTexturingState(ENTITY_GLINT_TEXTURING).createCompositeState(false));

    private TrophyGold(String name, VertexFormat format, VertexFormat.Mode mode, int size, boolean crumbling, boolean sort, Runnable setup, Runnable clear) {
        super(name, format, mode, size, crumbling, sort, setup, clear);
    }

    private static List<BakedQuad> quads(BakedModel model, BlockState state) {
        List<BakedQuad> out = new ArrayList<>();
        RandomSource rand = RandomSource.create();
        for (Direction side : new Direction[]{Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST, null}) {
            rand.setSeed(42L);
            out.addAll(model.getQuads(state, side, rand, ModelData.EMPTY, RenderType.cutout()));
        }
        return out;
    }

    public static void draw(BakedModel model, BlockState state, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        List<BakedQuad> quads = quads(model, state);
        Matrix4f m = pose.last().pose();
        VertexConsumer gild = buffers.getBuffer(GILD);
        for (BakedQuad q : quads) {
            int[] v = q.getVertices();
            int stride = v.length / 4;
            float shade = q.getDirection() == Direction.UP ? 1F : q.getDirection() == Direction.DOWN ? 0.5F : 0.75F;   // keeps the faces apart
            for (int i = 0; i < 4; i++)
                gild.vertex(m, Float.intBitsToFloat(v[i * stride]), Float.intBitsToFloat(v[i * stride + 1]), Float.intBitsToFloat(v[i * stride + 2]))
                        .color(1F, 0.7F, 0.12F, 0.42F * shade).endVertex();
        }
        VertexConsumer glint = buffers.getBuffer(GLINT);
        for (BakedQuad q : quads) {
            int[] v = q.getVertices();
            int stride = v.length / 4;
            for (int i = 0; i < 4; i++) {
                float x = Float.intBitsToFloat(v[i * stride]), y = Float.intBitsToFloat(v[i * stride + 1]), z = Float.intBitsToFloat(v[i * stride + 2]);
                glint.vertex(m, x, y, z).uv((x + z) * STRIPES, y * STRIPES).endVertex();
            }
        }
    }
}
