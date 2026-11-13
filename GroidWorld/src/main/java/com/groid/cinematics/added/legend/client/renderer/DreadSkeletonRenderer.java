package com.groid.cinematics.added.legend.client.renderer;

import net.minecraft.client.model.SkeletonModel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.SkeletonRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.AbstractSkeleton;

public class DreadSkeletonRenderer extends SkeletonRenderer {
   private static final RenderType EYES = RenderType.eyes(new ResourceLocation("groidcinematics", "textures/lb/entity/dread_skeleton_eyes.png"));

   public DreadSkeletonRenderer(EntityRendererProvider.Context context) {
      super(context);
      this.addLayer(new EyesLayer<AbstractSkeleton, SkeletonModel<AbstractSkeleton>>(this) {
         public RenderType renderType() {
            return DreadSkeletonRenderer.EYES;
         }
      });
   }
}
