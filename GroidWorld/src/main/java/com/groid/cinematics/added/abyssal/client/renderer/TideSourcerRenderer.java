package com.groid.cinematics.added.abyssal.client.renderer;

import com.groid.cinematics.added.abyssal.client.model.TideSourcerModel;
import com.groid.cinematics.added.abyssal.entity.custom.TideSourcerEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class TideSourcerRenderer
extends GeoEntityRenderer<TideSourcerEntity> {
    public TideSourcerRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, (GeoModel)new TideSourcerModel());
        this.shadowRadius = 0.8f;
    }
}

