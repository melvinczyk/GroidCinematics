package com.groid.cinematics.cataclysm.maledictus.client;

import com.github.L_Ender.cataclysm.client.model.CMModelLayers;
import com.github.L_Ender.cataclysm.client.render.entity.Maledictus_Renderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

/** Cataclysm's Maledictus renderer with our posable model in place of its own (its layers draw whatever model the renderer has). Registered after Cataclysm's own. */
public final class MaledictusCineRenderer extends Maledictus_Renderer {
    public MaledictusCineRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        this.model = new MaledictusPoseModel(ctx.bakeLayer(CMModelLayers.MALEDICTUS_MODEL));
    }
}
