package com.groid.cinematics.added.archaion.client.renderers.layer;

import com.groid.cinematics.added.archaion.Archaion;
import com.groid.cinematics.added.archaion.client.models.BraveModel;
import com.groid.cinematics.added.archaion.entities.Brave;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EnergySwirlLayer;
import net.minecraft.resources.ResourceLocation;

public class BraveChargedLayer
extends EnergySwirlLayer<Brave, BraveModel> {
    private static final ResourceLocation POWER_LOCATION = Archaion.prefix("textures/entity/brave_charged.png");
    private final BraveModel model;

    public BraveChargedLayer(RenderLayerParent<Brave, BraveModel> renderer, EntityModelSet modelSet) {
        super(renderer);
        this.model = new BraveModel(modelSet.bakeLayer(BraveModel.CHARGED_LAYER_LOCATION));
    }

    protected float xOffset(float t) {
        return t * 0.01f;
    }

    protected ResourceLocation getTextureLocation() {
        return POWER_LOCATION;
    }

    protected BraveModel model() {
        return this.model;
    }
}

