package com.groid.cinematics.added.dodo.client.model;

import com.groid.cinematics.added.dodo.client.model.entity.Dead_Horn_Model;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.EntityRenderersEvent;

/** GROID: the Dead Horn's model layer (the original's CMModelLayers, cut to it). */
public class CMModelLayers {
   public static final ModelLayerLocation DEAD_HORN_MODEL = new ModelLayerLocation(new ResourceLocation("groidcinematics", "dodo_dead_horn"), "main");

   public static void register(EntityRenderersEvent.RegisterLayerDefinitions event) {
      event.registerLayerDefinition(DEAD_HORN_MODEL, Dead_Horn_Model::createBodyLayer);
   }
}
