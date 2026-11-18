package com.groid.cinematics.added.specialmobs.client.renderer.entity.species;

import com.groid.cinematics.added.specialmobs.client.renderer.entity.family.SpecialSlimeRenderer;
import com.groid.cinematics.added.specialmobs.client.renderer.entity.layers.SpecialMobTintedLayer;
import com.groid.cinematics.added.specialmobs.entity.slime.PotionSlimeEntity;
import net.minecraft.client.model.SlimeModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.world.entity.monster.Slime;

public class PotionSlimeRenderer extends SpecialSlimeRenderer {
   public PotionSlimeRenderer(EntityRendererProvider.Context context) {
      super(context);
      this.addLayer(new PotionSlimeRenderer.PotionSlimeLayer(this));
   }

   private static class PotionSlimeLayer extends SpecialMobTintedLayer<Slime, SlimeModel<Slime>> {
      public PotionSlimeLayer(RenderLayerParent<Slime, SlimeModel<Slime>> renderer) {
         super(renderer);
      }

      protected int getColor(Slime entity) {
         return ((PotionSlimeEntity)entity).getPotionColor();
      }
   }
}
