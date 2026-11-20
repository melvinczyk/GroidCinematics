package com.groid.cinematics.added.antarchy.client.renderer;

import com.groid.cinematics.added.antarchy.client.model.SpitBugModel;
import com.groid.cinematics.added.antarchy.entity.SpitBugEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class SpitBugRenderer extends GeoEntityRenderer<SpitBugEntity> {
   public SpitBugRenderer(EntityRendererProvider.Context context) {
      super(context, new SpitBugModel());
      this.addRenderLayer(new com.groid.cinematics.added.beast.HuntWounds<>(this));   // GROID: the Hunt's wounds, where it was hurt
      this.shadowRadius = 1.6F;
      this.withScale(0.85F);
   }
}
