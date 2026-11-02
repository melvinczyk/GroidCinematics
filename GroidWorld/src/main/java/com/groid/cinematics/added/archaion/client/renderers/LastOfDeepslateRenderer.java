package com.groid.cinematics.added.archaion.client.renderers;

import com.groid.cinematics.added.archaion.Archaion;
import com.groid.cinematics.added.archaion.client.models.LastOfDeepslateModel;
import com.groid.cinematics.added.archaion.client.renderers.layer.ACEmissiveLayer;
import com.groid.cinematics.added.archaion.client.renderers.layer.LastOfDeepslateChargedLayer;
import com.groid.cinematics.added.archaion.entities.LastOfDeepslate;
import com.groid.cinematics.added.archaion.entities.ai.SleepingState;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class LastOfDeepslateRenderer
extends MobRenderer<LastOfDeepslate, LastOfDeepslateModel> {
    private static final ResourceLocation TEXTURE = Archaion.prefix("textures/entity/last_of_deepslate.png");
    private static final ResourceLocation GLOW_TEXTURE = Archaion.prefix("textures/entity/last_of_deepslate_glow.png");
    private static final ResourceLocation TEXTURE_P1 = Archaion.prefix("textures/entity/last_of_deepslate_p1.png");
    private static final ResourceLocation GLOW_TEXTURE_P1 = Archaion.prefix("textures/entity/last_of_deepslate_glow_p1.png");
    private static final ResourceLocation TEXTURE_P2 = Archaion.prefix("textures/entity/last_of_deepslate_p2.png");
    private static final ResourceLocation GLOW_TEXTURE_P2 = Archaion.prefix("textures/entity/last_of_deepslate_glow_p2.png");

    public LastOfDeepslateRenderer(EntityRendererProvider.Context context) {
        super(context, new LastOfDeepslateModel(context.bakeLayer(LastOfDeepslateModel.LAYER_LOCATION)), 5.0f);
        this.addLayer(new ACEmissiveLayer<LastOfDeepslate, LastOfDeepslateModel>((RenderLayerParent<LastOfDeepslate, LastOfDeepslateModel>)this, new LastOfDeepslateModel(context.bakeLayer(LastOfDeepslateModel.LAYER_LOCATION)), entity -> switch (entity.getPhase()) {
            case 2 -> GLOW_TEXTURE_P2;
            case 1 -> GLOW_TEXTURE_P1;
            default -> GLOW_TEXTURE;
        }, entity -> entity.getSleepingState() == SleepingState.SLEEPING ? 0.0 : (double)Mth.clamp((float)(1.0f + Mth.sin((float)((float)entity.tickCount * 0.25f))), (float)0.0f, (float)1.0f)));
        this.addLayer((RenderLayer)new LastOfDeepslateChargedLayer((RenderLayerParent<LastOfDeepslate, LastOfDeepslateModel>)this, context.getModelSet()));
    }

    protected float getFlipDegrees(LastOfDeepslate entity) {
        return 0.0f;
    }

    public ResourceLocation getTextureLocation(LastOfDeepslate entity) {
        return switch (entity.getPhase()) {
            case 2 -> TEXTURE_P2;
            case 1 -> TEXTURE_P1;
            default -> TEXTURE;
        };
    }

    protected int getBlockLightLevel(LastOfDeepslate entity, BlockPos blockPos) {
        return entity.getSleepingState() == SleepingState.SLEEPING ? 5 : 10;
    }
}

