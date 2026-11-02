package com.groid.cinematics.added.archaion.client.renderers;

import com.groid.cinematics.added.archaion.Archaion;
import com.groid.cinematics.added.archaion.client.renderers.layer.ACEmissiveLayer;
import com.groid.cinematics.added.archaion.client.renderers.layer.SlatedChargedLayer;
import com.groid.cinematics.added.archaion.entities.Slated;
import net.minecraft.client.model.ZombieModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.AbstractZombieRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;

public class SlatedRenderer
extends AbstractZombieRenderer<Slated, ZombieModel<Slated>> {
    private static final ResourceLocation TEXTURE = Archaion.prefix("textures/entity/slated.png");
    private static final ResourceLocation GLOW_TEXTURE = Archaion.prefix("textures/entity/slated_glow.png");

    public SlatedRenderer(EntityRendererProvider.Context context) {
        super(context, new ZombieModel<Slated>(context.bakeLayer(ModelLayers.ZOMBIE)), new ZombieModel<Slated>(context.bakeLayer(ModelLayers.ZOMBIE_INNER_ARMOR)), new ZombieModel<Slated>(context.bakeLayer(ModelLayers.ZOMBIE_OUTER_ARMOR)));
        this.addLayer(new ACEmissiveLayer<Slated, ZombieModel<Slated>>((RenderLayerParent<Slated, ZombieModel<Slated>>)this, new ZombieModel<Slated>(context.bakeLayer(ModelLayers.ZOMBIE)), GLOW_TEXTURE, entity -> 1.0));
        this.addLayer((RenderLayer)new SlatedChargedLayer((RenderLayerParent<Slated, ZombieModel<Slated>>)this, context.getModelSet()));
    }

    public ResourceLocation getTextureLocation(Slated entity) {
        return TEXTURE;
    }
}

