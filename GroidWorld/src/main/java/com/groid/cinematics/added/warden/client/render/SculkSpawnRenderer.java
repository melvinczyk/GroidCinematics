package com.groid.cinematics.added.warden.client.render;

import com.groid.cinematics.added.warden.entity.SculkSpawn;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

public class SculkSpawnRenderer extends GeoEntityRenderer<SculkSpawn> {
   public SculkSpawnRenderer(EntityRendererProvider.Context context) {
      super(context, new DefaultedEntityGeoModel(new ResourceLocation("groidcinematics", "wr/sculk_spawn"), true));
      this.shadowRadius = 0.5F;
      this.addRenderLayer(new AutoGlowingGeoLayer(this));
   }

   protected float getDeathMaxRotation(SculkSpawn animatable) {
      return 0.0F;
   }
}
