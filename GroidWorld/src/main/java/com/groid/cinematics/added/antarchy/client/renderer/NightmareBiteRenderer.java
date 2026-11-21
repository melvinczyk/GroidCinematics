package com.groid.cinematics.added.antarchy.client.renderer;

import com.groid.cinematics.added.antarchy.client.model.NightmareBiteModel;
import com.groid.cinematics.added.antarchy.entity.nightmare.NightmareBiteEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class NightmareBiteRenderer extends GeoEntityRenderer<NightmareBiteEntity> {
   public NightmareBiteRenderer(EntityRendererProvider.Context context) {
      super(context, new NightmareBiteModel());
      this.shadowRadius = 0.0F;
   }
}
