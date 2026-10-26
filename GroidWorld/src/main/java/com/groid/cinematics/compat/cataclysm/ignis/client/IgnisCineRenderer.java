package com.groid.cinematics.compat.cataclysm.ignis.client;

import com.github.L_Ender.cataclysm.client.render.entity.Ignis_Renderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

/**
 * Cataclysm's Ignis renderer with our posable model in place of its own (its layers draw whatever model the renderer has, so
 * they pose with him) and our scene layer on top. Registered after Cataclysm's own, replacing it.
 */
public final class IgnisCineRenderer extends Ignis_Renderer {
    public IgnisCineRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        this.model = new IgnisPoseModel();
        addLayer(new IgnisCineLayer(this));
    }
}
