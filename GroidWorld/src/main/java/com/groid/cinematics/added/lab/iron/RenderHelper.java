package com.groid.cinematics.added.lab.iron;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

/** GROID: stand-in for Iron's render helpers the lab's renderers use. */
public final class RenderHelper {
    private RenderHelper() {}

    public static int colorf(float r, float g, float b) {
        return 0xFF000000 | ((int) (r * 255) & 255) << 16 | ((int) (g * 255) & 255) << 8 | ((int) (b * 255) & 255);
    }

    public static final class CustomerRenderType {
        private CustomerRenderType() {}

        public static RenderType magic(ResourceLocation texture) { return RenderType.beaconBeam(texture, true); }
    }
}
