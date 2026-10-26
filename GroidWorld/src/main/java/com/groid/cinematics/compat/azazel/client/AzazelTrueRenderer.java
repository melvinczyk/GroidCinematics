package com.groid.cinematics.compat.azazel.client;

import com.benji.netherman.client.layer.GlowmaskLayer;
import com.benji.netherman.entity.AzazelHumanEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

/**
 * The mod's True Azazel renderer (its model, shadow and glowing layer, as {@code AzazelHumanRenderer} builds them) on our model, so a scene
 * can act him ({@link AzazelTrueModel}). It draws nothing for one the director is holding (it is invisible to the server then, and a
 * GeckoLib renderer draws an invisible body as a ghost): a client-only copy of him is what is on screen through a scene.
 */
public final class AzazelTrueRenderer extends GeoEntityRenderer<AzazelHumanEntity> {
    public AzazelTrueRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new AzazelTrueModel());
        this.shadowRadius = 1.5F;
        addRenderLayer(new GlowmaskLayer<>(this, new ResourceLocation("netherman", "textures/entity/azazel_human_emissive.png")));
    }

    @Override
    public void render(AzazelHumanEntity entity, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        if (entity.isInvisible()) return;
        super.render(entity, yaw, partial, pose, buffers, light);
    }
}
