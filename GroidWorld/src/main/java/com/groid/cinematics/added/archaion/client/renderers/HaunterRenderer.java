package com.groid.cinematics.added.archaion.client.renderers;

import com.groid.cinematics.added.archaion.Archaion;
import com.groid.cinematics.added.archaion.client.models.HaunterModel;
import com.groid.cinematics.added.archaion.client.renderers.layer.ACEmissiveLayer;
import com.groid.cinematics.added.archaion.client.renderers.layer.HaunterChargedLayer;
import com.groid.cinematics.added.archaion.entities.Haunter;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class HaunterRenderer
extends MobRenderer<Haunter, HaunterModel> {
    private static final ResourceLocation TEXTURE = Archaion.prefix("textures/entity/haunter.png");

    public HaunterRenderer(EntityRendererProvider.Context context) {
        super(context, new HaunterModel(context.bakeLayer(HaunterModel.LAYER_LOCATION)), 0.4f);
        this.addLayer(new ACEmissiveLayer<Haunter, HaunterModel>((RenderLayerParent<Haunter, HaunterModel>)this, new HaunterModel(context.bakeLayer(HaunterModel.LAYER_LOCATION)), TEXTURE, haunter -> 1.0));
        this.addLayer((RenderLayer)new HaunterChargedLayer((RenderLayerParent<Haunter, HaunterModel>)this, context.getModelSet()));
    }

    public ResourceLocation getTextureLocation(Haunter entity) {
        return TEXTURE;
    }

    protected float getWhiteOverlayProgress(Haunter entity, float partialTicks) {
        float value = 0.75f + Mth.sin((float)((float)entity.tickCount * 1.0f)) * 0.25f;
        return entity.isSwelling() ? Mth.clamp((float)value, (float)0.5f, (float)1.0f) : 0.0f;
    }
}

