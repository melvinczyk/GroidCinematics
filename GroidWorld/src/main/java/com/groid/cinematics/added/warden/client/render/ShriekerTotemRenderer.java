package com.groid.cinematics.added.warden.client.render;

import com.groid.cinematics.added.warden.entity.ShriekerTotem;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

public class ShriekerTotemRenderer extends GeoEntityRenderer<ShriekerTotem> {
   public ShriekerTotemRenderer(EntityRendererProvider.Context context) {
      super(context, new DefaultedEntityGeoModel(new ResourceLocation("groidcinematics", "wr/shrieker_totem")));
      this.shadowRadius = 0.6F;
      this.addRenderLayer(new AutoGlowingGeoLayer(this));
   }

   protected float getDeathMaxRotation(ShriekerTotem animatable) {
      return 0.0F;
   }
}
