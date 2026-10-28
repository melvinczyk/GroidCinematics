package com.groid.cinematics.trophy.client;

import com.groid.cinematics.GroidCinematics;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.model.data.ModelData;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.List;

/**
 * A solo trophy's gold: the enchantment glint, in gold (textures/misc/trophy_gold_glint.png, the glint's own pattern recoloured by
 * tools/gen_trophies.py), drawn as Twilight Forest draws its trophies, so ours and theirs look alike.
 * <p>
 * The glint only lands where its model already wrote depth (equal depth test), so the model must be drawn first. A buffer source draws
 * its fixed buffers (the block sheets: {@code Sheets.cutoutBlockSheet}) last, after everything in its shared buffer, the glint included:
 * a statue drawn there came after its own glint, which then found no depth to lie on (none in a slot or a hand, the chunk's slightly
 * different copy when placed). So the statue goes into an entity type of the shared buffer, as Twilight Forest's model does, and asking
 * for the glint then draws it.
 * <p>
 * The glint is laid flat on each face by its position on the statue (the two axes across the way it faces), one even density over the
 * whole statue, about as broad as on Twilight Forest's. Not by the texture: a statue is hundreds of thin faces cut from its boss's
 * texture, and the glint squeezed into each one's sliver showed as streaks running every way.
 * <p>
 * Statue and glint cull back faces, as the chunk does: a statue's thin parts (wings, fins) are two faces back to back in one plane,
 * and drawn both they z-fought in fine stripes.
 */
public final class TrophyGold extends RenderType {
    /** Glint texture per block of statue. */
    private static final float SCALE = 0.4F;
    /** Times the glint is laid over (it adds): once, for ours and Twilight Forest's (three was a white-gold blaze). */
    public static final int PASSES = 1;
    private static final TextureStateShard GOLD = new TextureStateShard(GroidCinematics.id("textures/misc/trophy_gold_glint.png"), true, false);
    /** Another mod's entity model: no culling, as it is drawn (a mirrored part's faces are wound backwards). */
    private static final RenderType GLINT = create("groidcinematics_trophy_gold_glint", DefaultVertexFormat.POSITION_TEX, VertexFormat.Mode.QUADS, 256, false, false,
            CompositeState.builder().setShaderState(RENDERTYPE_ENTITY_GLINT_DIRECT_SHADER).setTextureState(GOLD)
                    .setWriteMaskState(COLOR_WRITE).setCullState(NO_CULL).setDepthTestState(EQUAL_DEPTH_TEST).setTransparencyState(GLINT_TRANSPARENCY)
                    .setTexturingState(ENTITY_GLINT_TEXTURING).createCompositeState(false));
    private static final RenderType STATUE_GLINT = create("groidcinematics_trophy_statue_glint", DefaultVertexFormat.POSITION_TEX, VertexFormat.Mode.QUADS, 256, false, false,
            CompositeState.builder().setShaderState(RENDERTYPE_ENTITY_GLINT_DIRECT_SHADER).setTextureState(GOLD)
                    .setWriteMaskState(COLOR_WRITE).setDepthTestState(EQUAL_DEPTH_TEST).setTransparencyState(GLINT_TRANSPARENCY)
                    .setTexturingState(ENTITY_GLINT_TEXTURING).createCompositeState(false));
    /** Our statue: the block atlas as an entity cutout, culled; not the block sheet itself, which is a fixed buffer (drawn after the glint). */
    private static final RenderType STATUE = create("groidcinematics_trophy_statue", DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 256, true, false,
            CompositeState.builder().setShaderState(RENDERTYPE_ENTITY_CUTOUT_SHADER).setTextureState(new TextureStateShard(InventoryMenu.BLOCK_ATLAS, false, false))
                    .setTransparencyState(NO_TRANSPARENCY).setLightmapState(LIGHTMAP).setOverlayState(OVERLAY).createCompositeState(true));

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

    /** The statue alone (a placed plain trophy). Quads are asked for by the model's own layer (cutout): an OBJ model hands out none for any other. */
    public static void statue(BakedModel model, BlockState state, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        Minecraft.getInstance().getBlockRenderer().getModelRenderer().renderModel(pose.last(), buffers.getBuffer(STATUE),
                state, model, 1F, 1F, 1F, light, overlay, ModelData.EMPTY, RenderType.cutout());
    }

    /** The statue, then its gold over it. */
    public static void draw(BakedModel model, BlockState state, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        statue(model, state, pose, buffers, light, overlay);
        List<BakedQuad> quads = quads(model, state);
        Matrix4f m = pose.last().pose();
        VertexConsumer glint = buffers.getBuffer(STATUE_GLINT);
        for (int pass = 0; pass < PASSES; pass++) for (BakedQuad q : quads) {
            int[] v = q.getVertices();
            int stride = v.length / 4;
            float[] p = new float[12];
            for (int i = 0; i < 4; i++) for (int k = 0; k < 3; k++) p[i * 3 + k] = Float.intBitsToFloat(v[i * stride + k]);
            int axis = facing(p);
            for (int i = 0; i < 4; i++) {
                float x = p[i * 3], y = p[i * 3 + 1], z = p[i * 3 + 2];
                float u = axis == 0 ? z : x, t = axis == 1 ? z : y;
                glint.vertex(m, x, y, z).uv(u * SCALE, t * SCALE).endVertex();
            }
        }
    }

    /** The axis a quad faces most (0 x, 1 y, 2 z), from its diagonals: the glint is laid flat on that face. */
    private static int facing(float[] p) {
        float ax = p[6] - p[0], ay = p[7] - p[1], az = p[8] - p[2], bx = p[9] - p[3], by = p[10] - p[4], bz = p[11] - p[5];
        float nx = Math.abs(ay * bz - az * by), ny = Math.abs(az * bx - ax * bz), nz = Math.abs(ax * by - ay * bx);
        return nx >= ny && nx >= nz ? 0 : ny >= nz ? 1 : 2;
    }
}
