package com.groid.cinematics.trophy.client;

import com.groid.cinematics.GroidCinematics;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.model.data.ModelData;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.List;

/**
 * A solo trophy's gold: the enchantment glint, in gold (textures/misc/trophy_gold_glint.png, the glint's own pattern recoloured by
 * tools/gen_trophies.py), over a model already drawn by the same buffers. It is laid on the way an entity model's glint is (Twilight
 * Forest's trophies, armor): by the model's texture coordinates, 0..1 over its whole texture, so the glint follows the statue's own
 * surface and leaves its texture alone. A baked quad's atlas UVs are put back to that, by its sprite.
 */
public final class TrophyGold extends RenderType {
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

    /** Another mod's trophy (an entity model drawn by its own renderer): drawn again into these buffers, the gold glint lies over it. */
    public static MultiBufferSource glintOnly(MultiBufferSource src) {
        return type -> src.getBuffer(GLINT);
    }

    public static void draw(BakedModel model, BlockState state, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        List<BakedQuad> quads = quads(model, state);
        Matrix4f m = pose.last().pose();
        VertexConsumer glint = buffers.getBuffer(GLINT);
        for (int pass = 0; pass < 3; pass++) for (BakedQuad q : quads) {                              // three times: the glint adds, so it builds
            int[] v = q.getVertices();
            int stride = v.length / 4;
            TextureAtlasSprite sp = q.getSprite();
            float w = sp.getU1() - sp.getU0(), h = sp.getV1() - sp.getV0();
            for (int i = 0; i < 4; i++) {
                float x = Float.intBitsToFloat(v[i * stride]), y = Float.intBitsToFloat(v[i * stride + 1]), z = Float.intBitsToFloat(v[i * stride + 2]);
                float u = (Float.intBitsToFloat(v[i * stride + 4]) - sp.getU0()) / w, t = (Float.intBitsToFloat(v[i * stride + 5]) - sp.getV0()) / h;
                glint.vertex(m, x, y, z).uv(u, t).endVertex();
            }
        }
    }
}
