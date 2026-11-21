package com.groid.cinematics.added.soulslike.nightlord.client;

import com.groid.cinematics.added.soulslike.nightlord.entity.effect.EffectEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class EffectModel
extends GeoModel<EffectEntity> {
    private static String stem(EffectEntity e) {
        return switch (e.variant()) {
            case 1 -> "lightning_strike";
            case 2 -> "fire_wave";
            default -> "lightning_shockwave";
        };
    }

    public ResourceLocation getModelResource(EffectEntity e) {
        return com.groid.cinematics.added.soulslike.SoulsLikeBoot.res("geo/effect/" + EffectModel.stem(e) + ".geo.json");
    }

    public ResourceLocation getTextureResource(EffectEntity e) {
        String folder = switch (e.variant()) {
            case 1 -> "lightning/strike";
            case 2 -> "fire_wave";
            default -> e.isImpact() ? "lightning/impact" : "lightning/warn";
        };
        return com.groid.cinematics.added.soulslike.SoulsLikeBoot.res(String.format("textures/entity/%s/%02d.png", folder, e.frame()));
    }

    public ResourceLocation getAnimationResource(EffectEntity e) {
        return com.groid.cinematics.added.soulslike.SoulsLikeBoot.res("animations/effect/" + EffectModel.stem(e) + ".animation.json");
    }
}

