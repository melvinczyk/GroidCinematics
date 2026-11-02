package com.groid.cinematics.added.archaion.client.renderers;

import com.groid.cinematics.added.archaion.Archaion;
import com.groid.cinematics.added.archaion.client.models.BraveModel;
import com.groid.cinematics.added.archaion.client.renderers.layer.ACEmissiveLayer;
import com.groid.cinematics.added.archaion.client.renderers.layer.BraveChargedLayer;
import com.groid.cinematics.added.archaion.entities.Brave;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class BraveRenderer
extends MobRenderer<Brave, BraveModel> {
    private static final ResourceLocation TEXTURE_LOCATION = Archaion.prefix("textures/entity/brave.png");
    private static final ResourceLocation GLOW_TEXTURE = Archaion.prefix("textures/entity/brave_glow.png");

    public BraveRenderer(EntityRendererProvider.Context context) {
        super(context, new BraveModel(context.bakeLayer(BraveModel.LAYER_LOCATION)), 0.5f);
        this.addLayer(new ACEmissiveLayer<Brave, BraveModel>((RenderLayerParent<Brave, BraveModel>)this, new BraveModel(context.bakeLayer(BraveModel.LAYER_LOCATION)), GLOW_TEXTURE, entity -> Mth.clamp((float)(1.0f + Mth.sin((float)((float)entity.tickCount * 0.3f))), (float)0.0f, (float)1.0f)));
        this.addLayer((RenderLayer)new BraveChargedLayer((RenderLayerParent<Brave, BraveModel>)this, context.getModelSet()));
    }

    public ResourceLocation getTextureLocation(Brave entity) {
        return TEXTURE_LOCATION;
    }
}

