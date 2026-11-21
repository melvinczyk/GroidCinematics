package com.groid.cinematics.added.slopstrocity.content.client.renderer.boss;

import com.groid.cinematics.added.slopstrocity.SlopstrocityMod;
import com.groid.cinematics.added.slopstrocity.content.client.model.boss.SlopstrocityModel;
import com.groid.cinematics.added.slopstrocity.content.entity.boss.Slopstrocity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public class SlopstrocityRenderer
extends MobRenderer<Slopstrocity, SlopstrocityModel> {
    private static final ResourceLocation TEXTURE_LOCATION = SlopstrocityMod.prefix("textures/slopstrocity/entity/slopstrocity/slopstrocity.png");

    public SlopstrocityRenderer(EntityRendererProvider.Context context) {
        super(context, new SlopstrocityModel(context.bakeLayer(SlopstrocityModel.LAYER_LOCATION)), 0.7f);
        this.shadowStrength = 0.85f;
    }

    @NotNull
    public ResourceLocation getTextureLocation(Slopstrocity slopstrocity) {
        return TEXTURE_LOCATION;
    }
}

