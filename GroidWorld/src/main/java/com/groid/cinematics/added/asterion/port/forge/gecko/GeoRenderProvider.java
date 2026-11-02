package com.groid.cinematics.added.asterion.port.forge.gecko;

import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import software.bernie.geckolib.renderer.GeoItemRenderer;

public interface GeoRenderProvider
extends IClientItemExtensions {
    public GeoItemRenderer<?> getGeoItemRenderer();

    default public BlockEntityWithoutLevelRenderer getCustomRenderer() {
        return this.getGeoItemRenderer();
    }
}

