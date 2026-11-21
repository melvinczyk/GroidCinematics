package com.groid.cinematics.added.archaion.client.renderers;

import com.groid.cinematics.added.archaion.Archaion;
import com.groid.cinematics.added.archaion.client.models.DeepslateSentinelModel;
import com.groid.cinematics.added.archaion.client.renderers.layer.DeepslateSentinelChargedLayer;
import com.groid.cinematics.added.archaion.entities.DeepslateSentinel;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;

public class DeepslateSentinelRenderer
extends MobRenderer<DeepslateSentinel, DeepslateSentinelModel> {
    private static final ResourceLocation TEXTURE_LOCATION = Archaion.prefix("textures/entity/deepslate_sentinel.png");

    public DeepslateSentinelRenderer(EntityRendererProvider.Context context) {
        super(context, new DeepslateSentinelModel(context.bakeLayer(DeepslateSentinelModel.LAYER_LOCATION)), 0.5f);
        this.addLayer((RenderLayer)new DeepslateSentinelChargedLayer((RenderLayerParent<DeepslateSentinel, DeepslateSentinelModel>)this, context.getModelSet()));
    }

    public ResourceLocation getTextureLocation(DeepslateSentinel entity) {
        return TEXTURE_LOCATION;
    }
}

