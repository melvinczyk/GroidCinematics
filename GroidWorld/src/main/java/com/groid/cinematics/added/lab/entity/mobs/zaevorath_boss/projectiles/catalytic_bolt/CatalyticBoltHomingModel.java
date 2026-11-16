/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.resources.ResourceLocation
 *  software.bernie.geckolib.model.GeoModel
 */
package com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.projectiles.catalytic_bolt;

import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.projectiles.catalytic_bolt.CatalyticBoltHomingEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class CatalyticBoltHomingModel
extends GeoModel<CatalyticBoltHomingEntity> {
    public static final ResourceLocation modelResource = new ResourceLocation("traveloptics", "geo/catalytic_bolt.geo.json");
    public static final ResourceLocation animationResource = new ResourceLocation("traveloptics", "animations/catalytic_bolt.animation.json");
    private static final ResourceLocation TEXTURE_ACID = new ResourceLocation("traveloptics", "textures/entity/catalytic_bolt/catalytic_bolt_nature.png");
    private static final ResourceLocation TEXTURE_FIRE = new ResourceLocation("traveloptics", "textures/entity/catalytic_bolt/catalytic_bolt_fire.png");
    private static final ResourceLocation TEXTURE_AQUA = new ResourceLocation("traveloptics", "textures/entity/catalytic_bolt/catalytic_bolt_aqua.png");

    public ResourceLocation getModelResource(CatalyticBoltHomingEntity object) {
        return modelResource;
    }

    public ResourceLocation getTextureResource(CatalyticBoltHomingEntity object) {
        return switch (object.getElement()) {
            case 1 -> TEXTURE_FIRE;
            case 2 -> TEXTURE_AQUA;
            default -> TEXTURE_ACID;
        };
    }

    public ResourceLocation getAnimationResource(CatalyticBoltHomingEntity animatable) {
        return animationResource;
    }
}

