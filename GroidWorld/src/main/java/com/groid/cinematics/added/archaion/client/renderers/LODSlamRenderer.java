package com.groid.cinematics.added.archaion.client.renderers;

import com.groid.cinematics.added.archaion.entities.projectile.LODSlamEffect;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public class LODSlamRenderer
extends EntityRenderer<LODSlamEffect> {
    public LODSlamRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    public ResourceLocation getTextureLocation(LODSlamEffect entity) {
        return null;
    }

    public boolean shouldRender(LODSlamEffect entity, Frustum culler, double camX, double camY, double camZ) {
        return false;
    }
}

