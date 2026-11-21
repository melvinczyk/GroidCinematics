package com.groid.cinematics.added.archaion.client.renderers;

import com.groid.cinematics.added.archaion.Archaion;
import com.groid.cinematics.added.archaion.client.renderers.layer.ACEmissiveLayer;
import com.groid.cinematics.added.archaion.client.renderers.layer.WightChargedLayer;
import com.groid.cinematics.added.archaion.entities.Wight;
import net.minecraft.client.model.SkeletonModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.SkeletonRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;

public class WightRenderer
extends net.minecraft.client.renderer.entity.HumanoidMobRenderer<Wight, SkeletonModel<Wight>> {
    private static final ResourceLocation TEXTURE = Archaion.prefix("textures/entity/wight.png");
    private static final ResourceLocation GLOW_TEXTURE = Archaion.prefix("textures/entity/wight_eyes.png");

    public WightRenderer(EntityRendererProvider.Context context) {
        super(context, new SkeletonModel<Wight>(context.bakeLayer(ModelLayers.SKELETON)), 0.5f);
        this.addLayer(new net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer<>(this, new SkeletonModel<Wight>(context.bakeLayer(ModelLayers.SKELETON_INNER_ARMOR)), new SkeletonModel<Wight>(context.bakeLayer(ModelLayers.SKELETON_OUTER_ARMOR)), context.getModelManager()));
        this.addLayer(new ACEmissiveLayer<Wight, SkeletonModel<Wight>>((RenderLayerParent<Wight, SkeletonModel<Wight>>)this, new SkeletonModel<Wight>(context.bakeLayer(ModelLayers.SKELETON)), GLOW_TEXTURE, entity -> 1.0));
        this.addLayer((RenderLayer)new WightChargedLayer((RenderLayerParent<Wight, SkeletonModel<Wight>>)this, context.getModelSet()));
    }

    public ResourceLocation getTextureLocation(Wight entity) {
        return TEXTURE;
    }
}

