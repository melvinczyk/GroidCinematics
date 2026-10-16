package com.groid.cinematics.compat.azazel.client;

import com.benji.netherman.client.layer.GlowmaskLayer;
import com.benji.netherman.entity.AzazelEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

/**
 * The mod's Chariot renderer (its model, shadow and glowing layer, as {@code AzazelRenderer} builds them) on our model, so a scene can
 * act him ({@link AzazelCineModel}). It draws nothing for a Chariot the director is holding (it is invisible to the server then, and a
 * GeckoLib renderer draws an invisible body as a ghost, translucent): while it waits for someone to watch, and through its scenes,
 * where a client-only copy of it, posed and put wherever the scene's clock says, is what is on screen.
 */
public final class AzazelCineRenderer extends GeoEntityRenderer<AzazelEntity> {
    public AzazelCineRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new AzazelCineModel());
        this.shadowRadius = 1.5F;
        addRenderLayer(new GlowmaskLayer<>(this, new ResourceLocation("netherman", "textures/entity/azazel_emissive.png")));
    }

    @Override
    public void render(AzazelEntity entity, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        if (entity.isInvisible()) return;
        super.render(entity, yaw, partial, pose, buffers, light);
    }
}
