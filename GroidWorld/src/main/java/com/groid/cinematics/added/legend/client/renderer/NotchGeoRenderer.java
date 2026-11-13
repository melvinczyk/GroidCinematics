package com.groid.cinematics.added.legend.client.renderer;

import com.groid.cinematics.added.legend.client.model.NotchGeoModel;
import com.groid.cinematics.added.legend.entity.boss.NotchEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

public class NotchGeoRenderer extends GeoEntityRenderer<NotchEntity> {
   public NotchGeoRenderer(EntityRendererProvider.Context context) {
      super(context, new NotchGeoModel());
      this.shadowRadius = 0.6F;
      this.addRenderLayer(new AutoGlowingGeoLayer(this));
   }
}
