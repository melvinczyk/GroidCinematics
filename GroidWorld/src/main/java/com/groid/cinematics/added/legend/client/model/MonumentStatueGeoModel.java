package com.groid.cinematics.added.legend.client.model;

import com.groid.cinematics.added.legend.entity.MonumentStatueEntity;
import com.groid.cinematics.added.legend.monument.Legend;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;

public class MonumentStatueGeoModel extends GeoModel<MonumentStatueEntity> {
   private static final ResourceLocation ANIMATIONS = new ResourceLocation("groidcinematics", "animations/lb/monument_statue.animation.json");
   private static final Map<Legend, ResourceLocation> MODELS = new EnumMap(Legend.class);
   private static final Map<Legend, ResourceLocation> STONE = new EnumMap(Legend.class);
   private static final Map<Legend, ResourceLocation> GILDED = new EnumMap(Legend.class);
   private static final String[] HIDDEN = new String[]{"halo_gap_2", "halo_gap_7", "halo_orb_0", "halo_orb_1", "halo_orb_2", "halo_orb_3", "halo_orb_4", "halo_orb_5", "halo_slash", "steed"};
   private static final String[] SHOWN = new String[]{"crown"};

   private static Legend legendOf(MonumentStatueEntity statue) {
      Legend legend = statue.legend();
      return legend != null ? legend : Legend.HEROBRINE;
   }

   public ResourceLocation getModelResource(MonumentStatueEntity statue) {
      return (ResourceLocation)MODELS.get(legendOf(statue));
   }

   public ResourceLocation getTextureResource(MonumentStatueEntity statue) {
      Legend legend = legendOf(statue);
      return false ? (ResourceLocation)GILDED.get(legend) : (ResourceLocation)STONE.get(legend);
   }

   public ResourceLocation getAnimationResource(MonumentStatueEntity statue) {
      return ANIMATIONS;
   }

   public void setCustomAnimations(MonumentStatueEntity statue, long instanceId, AnimationState<MonumentStatueEntity> state) {
      super.setCustomAnimations(statue, instanceId, state);

      for(String name : HIDDEN) {
         this.setHidden(name, true);
      }

      for(String name : SHOWN) {
         this.setHidden(name, false);
      }

   }

   private void setHidden(String name, boolean hidden) {
      CoreGeoBone bone = this.getAnimationProcessor().getBone(name);
      if (bone != null) {
         bone.setHidden(hidden);
      }

   }

   static {
      for(Legend legend : Legend.values()) {
         MODELS.put(legend, new ResourceLocation("groidcinematics", "geo/lb/" + legend.id() + ".geo.json"));
         STONE.put(legend, new ResourceLocation("groidcinematics", "textures/lb/entity/statue/" + legend.id() + ".png"));
         GILDED.put(legend, new ResourceLocation("groidcinematics", "textures/lb/entity/statue/" + legend.id() + "_restored.png"));
      }

   }
}
