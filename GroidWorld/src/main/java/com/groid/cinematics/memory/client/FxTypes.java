package com.groid.cinematics.memory.client;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.RenderType;

/**
 * Additive light for the Memory Hall's effects (the orb's halo and rings, the portal's glow). Vanilla's {@code RenderType.lightning()} writes depth, so every
 * soft disc hid whatever was drawn after it (particles, glass, other entities) and things phased in and out with the draw order. This one only adds colour:
 * no depth write, depth test kept so stone still hides it.
 */
final class FxTypes extends RenderType {
    private FxTypes(String n, VertexFormat f, VertexFormat.Mode m, int b, boolean a, boolean s, Runnable set, Runnable clear) {
        super(n, f, m, b, a, s, set, clear);
    }

    private static final RenderType GLOW = create("groidcinematics_hall_glow", DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS, 256, false, true,
            CompositeState.builder().setShaderState(RENDERTYPE_LIGHTNING_SHADER).setTransparencyState(LIGHTNING_TRANSPARENCY).setWriteMaskState(COLOR_WRITE)
                    .setCullState(NO_CULL).setLayeringState(NO_LAYERING).createCompositeState(false));

    static RenderType glow() {
        return GLOW;
    }
}
