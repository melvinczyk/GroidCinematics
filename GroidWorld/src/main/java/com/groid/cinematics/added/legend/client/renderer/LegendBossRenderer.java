package com.groid.cinematics.added.legend.client.renderer;

import com.groid.cinematics.added.legend.entity.boss.LegendBoss;
import java.util.function.Function;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class LegendBossRenderer<T extends LegendBoss> extends MobRenderer<T, HumanoidModel<T>> {
   private final Function<T, ResourceLocation> textureFunction;

   public LegendBossRenderer(EntityRendererProvider.Context context, ResourceLocation texture) {
      this(context, (Function<T, ResourceLocation>)((entity) -> texture));
   }

   public LegendBossRenderer(EntityRendererProvider.Context context, Function<T, ResourceLocation> textureFunction) {
      super(context, new HumanoidModel(context.bakeLayer(ModelLayers.PLAYER)), 0.7F);
      this.textureFunction = textureFunction;
   }

   public ResourceLocation getTextureLocation(T entity) {
      return (ResourceLocation)this.textureFunction.apply(entity);
   }
}
