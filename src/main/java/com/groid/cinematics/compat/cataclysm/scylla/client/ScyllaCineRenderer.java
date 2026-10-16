package com.groid.cinematics.compat.cataclysm.scylla.client;

import com.github.L_Ender.cataclysm.client.model.CMModelLayers;
import com.github.L_Ender.cataclysm.client.render.entity.Scylla_Renderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

/** Cataclysm's Scylla renderer with our posable model in place of its own (its layers draw whatever model the renderer has). Registered after Cataclysm's own. */
public final class ScyllaCineRenderer extends Scylla_Renderer {
    public ScyllaCineRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        this.model = new ScyllaPoseModel(ctx.bakeLayer(CMModelLayers.SCYLLA_MODEL));
    }
}
