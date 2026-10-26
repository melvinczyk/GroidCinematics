package com.groid.cine.fx;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.Util;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

import java.util.function.Function;

/**
 * Additive light for scene effects. None of them write depth (Papon's lesson: a glow that writes depth punches its shape out
 * of everything drawn behind it after it); all of them test it, so walls still hide them.
 */
public final class CineRenderTypes extends RenderType {
    private static final RenderType GLOW = create("groidcine_glow", DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS, 256, false, true,
            CompositeState.builder().setShaderState(RENDERTYPE_LIGHTNING_SHADER).setWriteMaskState(COLOR_WRITE).setCullState(NO_CULL)
                    .setTransparencyState(LIGHTNING_TRANSPARENCY).setOutputState(WEATHER_TARGET).createCompositeState(false));

    /** The same, never hidden by walls: for things that must read through the world (a flash at the heart of a pillar). */
    private static final RenderType GLOW_THROUGH = create("groidcine_glow_through", DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS, 256,
            false, true, CompositeState.builder().setShaderState(RENDERTYPE_LIGHTNING_SHADER).setWriteMaskState(COLOR_WRITE).setCullState(NO_CULL)
                    .setDepthTestState(NO_DEPTH_TEST).setTransparencyState(LIGHTNING_TRANSPARENCY).setOutputState(WEATHER_TARGET)
                    .createCompositeState(false));

    private static final Function<ResourceLocation, RenderType> TEXTURED = Util.memoize(tex -> create("groidcine_fire",
            DefaultVertexFormat.POSITION_COLOR_TEX, VertexFormat.Mode.QUADS, 1024, false, true,
            CompositeState.builder().setShaderState(POSITION_COLOR_TEX_SHADER).setTextureState(new TextureStateShard(tex, false, false))
                    .setWriteMaskState(COLOR_WRITE).setCullState(NO_CULL).setTransparencyState(LIGHTNING_TRANSPARENCY)
                    .setOutputState(WEATHER_TARGET).createCompositeState(false)));

    private static final Function<ResourceLocation, RenderType> PLAIN = Util.memoize(tex -> create("groidcine_plain",
            DefaultVertexFormat.POSITION_COLOR_TEX, VertexFormat.Mode.QUADS, 1024, false, true,
            CompositeState.builder().setShaderState(POSITION_COLOR_TEX_SHADER).setTextureState(new TextureStateShard(tex, false, false))
                    .setWriteMaskState(COLOR_WRITE).setCullState(NO_CULL).setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                    .createCompositeState(false)));

    /** Textured, opaque, depth-writing: solid ground and stone drawn into a veiled frame (a vision's own land), what stands on it stands on it. */
    private static final Function<ResourceLocation, RenderType> SOLID = Util.memoize(tex -> create("groidcine_solid",
            DefaultVertexFormat.POSITION_COLOR_TEX, VertexFormat.Mode.QUADS, 4096, false, false,
            CompositeState.builder().setShaderState(POSITION_COLOR_TEX_SHADER).setTextureState(new TextureStateShard(tex, false, false))
                    .setWriteMaskState(COLOR_DEPTH_WRITE).setCullState(NO_CULL).createCompositeState(false)));

    /** A veil over the whole frame, blended normally and never depth-tested: the world put out of sight (a memory's own space). */
    private static final RenderType VEIL = create("groidcine_veil", DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS, 256, false, false,
            CompositeState.builder().setShaderState(POSITION_COLOR_SHADER).setWriteMaskState(COLOR_WRITE).setCullState(NO_CULL)
                    .setDepthTestState(NO_DEPTH_TEST).setTransparencyState(TRANSLUCENT_TRANSPARENCY).createCompositeState(false));

    /** A solid floor drawn into a veiled frame: blended, depth-tested and depth-writing, so what stands on it stands on it. */
    private static final RenderType FLOOR = create("groidcine_floor", DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS, 256, false, false,
            CompositeState.builder().setShaderState(POSITION_COLOR_SHADER).setWriteMaskState(COLOR_DEPTH_WRITE).setCullState(NO_CULL)
                    .setTransparencyState(TRANSLUCENT_TRANSPARENCY).createCompositeState(false));

    /** Something solid hung in the sky: blended normally (so it can be dark as well as bright), depth-tested, never depth-writing. */
    private static final RenderType SKY = create("groidcine_sky", DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS, 1024, false, false,
            CompositeState.builder().setShaderState(POSITION_COLOR_SHADER).setWriteMaskState(COLOR_WRITE).setCullState(NO_CULL)
                    .setTransparencyState(TRANSLUCENT_TRANSPARENCY).createCompositeState(false));

    public static RenderType sky() {
        return SKY;
    }

    public static RenderType veil() {
        return VEIL;
    }

    public static RenderType floor() {
        return FLOOR;
    }

    private CineRenderTypes(String name, VertexFormat format, VertexFormat.Mode mode, int size, boolean crumbling, boolean sort,
                            Runnable setup, Runnable clear) {
        super(name, format, mode, size, crumbling, sort, setup, clear);
    }

    /** Additive, untextured (vertex colour only). */
    public static RenderType glow() {
        return GLOW;
    }

    public static RenderType glowThrough() {
        return GLOW_THROUGH;
    }

    /** Additive, textured: the texture's colour times the vertex colour, added. */
    public static RenderType additive(ResourceLocation texture) {
        return TEXTURED.apply(texture);
    }

    /** Textured and blended normally, not added: an item's icon as it is (vertex colour tints it, alpha fades it). */
    public static RenderType plain(ResourceLocation texture) {
        return PLAIN.apply(texture);
    }

    /** Textured, opaque and depth-writing (a vision's ground and rock); the texture repeats past uv 1. */
    public static RenderType solid(ResourceLocation texture) {
        return SOLID.apply(texture);
    }
}
