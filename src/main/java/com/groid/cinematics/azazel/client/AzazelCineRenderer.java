package com.groid.cinematics.azazel.client;

import com.benji.netherman.client.renderer.AzazelRenderer;
import com.benji.netherman.entity.AzazelEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

/**
 * The mod's Chariot renderer, drawing nothing for a Chariot the director is holding (it is invisible to the server then, and a
 * GeckoLib renderer draws an invisible body as a ghost, translucent): while it waits for someone to watch, and through its
 * scenes, where a client-only copy of it, posed and put wherever the scene's clock says, is what is on screen.
 */
public final class AzazelCineRenderer extends AzazelRenderer {
    public AzazelCineRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
    }

    @Override
    public void render(AzazelEntity entity, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        if (entity.isInvisible()) return;
        super.render(entity, yaw, partial, pose, buffers, light);
    }
}
