/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.resources.ResourceLocation
 *  software.bernie.geckolib.model.GeoModel
 */
package com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.projectiles.waning_moon;

import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.projectiles.waning_moon.WaningMoonEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class WaningMoonModel
extends GeoModel<WaningMoonEntity> {
    public static final ResourceLocation MODEL_RESOURCE = ResourceLocation.fromNamespaceAndPath((String)"traveloptics", (String)"geo/waning_moon.geo.json");
    public static final ResourceLocation TEXTURE_RESOURCE = ResourceLocation.fromNamespaceAndPath((String)"traveloptics", (String)"textures/entity/waning_moon/waning_moon.png");
    public static final ResourceLocation ANIMATION_RESOURCE = ResourceLocation.fromNamespaceAndPath((String)"traveloptics", (String)"animations/waning_moon.animation.json");

    public ResourceLocation getModelResource(WaningMoonEntity object) {
        return MODEL_RESOURCE;
    }

    public ResourceLocation getTextureResource(WaningMoonEntity object) {
        return TEXTURE_RESOURCE;
    }

    public ResourceLocation getAnimationResource(WaningMoonEntity animatable) {
        return ANIMATION_RESOURCE;
    }
}

