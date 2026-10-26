package com.groid.cinematics.compat.legendary.obliterator.client;

import net.miauczel.legendary_monsters.entity.client.ModModelLayers;
import net.miauczel.legendary_monsters.entity.client.Render.TheObliteratorRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

/** The mod's Obliterator renderer with our posable model in place of its own (its layers draw whatever model the renderer has). Registered after the mod's own. */
public final class ObliteratorCineRenderer extends TheObliteratorRenderer {
    public ObliteratorCineRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        this.model = new ObliteratorPoseModel(ctx.bakeLayer(ModModelLayers.THE_OBLITERATOR_LAYER));
    }
}
