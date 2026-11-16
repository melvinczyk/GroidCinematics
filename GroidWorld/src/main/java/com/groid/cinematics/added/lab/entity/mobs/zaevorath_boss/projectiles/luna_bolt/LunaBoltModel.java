/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.resources.ResourceLocation
 *  software.bernie.geckolib.model.GeoModel
 */
package com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.projectiles.luna_bolt;

import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.projectiles.luna_bolt.LunaBoltEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class LunaBoltModel
extends GeoModel<LunaBoltEntity> {
    public static final ResourceLocation MODEL_RESOURCE = new ResourceLocation("traveloptics", "geo/catalytic_bolt.geo.json");
    public static final ResourceLocation TEXTURE_RESOURCE = new ResourceLocation("traveloptics", "textures/entity/moon_bolt/moon_bolt.png");
    public static final ResourceLocation ANIMATION_RESOURCE = new ResourceLocation("traveloptics", "animations/catalytic_bolt.animation.json");

    public ResourceLocation getModelResource(LunaBoltEntity object) {
        return MODEL_RESOURCE;
    }

    public ResourceLocation getTextureResource(LunaBoltEntity object) {
        return TEXTURE_RESOURCE;
    }

    public ResourceLocation getAnimationResource(LunaBoltEntity animatable) {
        return ANIMATION_RESOURCE;
    }
}

