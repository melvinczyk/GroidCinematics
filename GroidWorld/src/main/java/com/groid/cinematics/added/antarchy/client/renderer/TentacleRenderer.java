package com.groid.cinematics.added.antarchy.client.renderer;

import com.groid.cinematics.added.antarchy.client.model.TentacleModel;
import com.groid.cinematics.added.antarchy.entity.kraken.TentacleEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class TentacleRenderer extends GeoEntityRenderer<TentacleEntity> {
   public TentacleRenderer(EntityRendererProvider.Context context) {
      super(context, new TentacleModel());
      this.shadowRadius = 0.0F;
   }
}
