/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.resources.ResourceLocation
 *  software.bernie.geckolib.model.GeoModel
 */
package com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.projectiles.zaevorath_head;

import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.projectiles.zaevorath_head.ZaevorathHeadEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class ZaevorathHeadModel
extends GeoModel<ZaevorathHeadEntity> {
    private static final ResourceLocation MODEL = ResourceLocation.fromNamespaceAndPath((String)"traveloptics", (String)"geo/zaevorath_head.geo.json");
    private static final ResourceLocation ANIMATION = ResourceLocation.fromNamespaceAndPath((String)"traveloptics", (String)"animations/zaevorath_head.animation.json");
    private static final ResourceLocation TEXTURE_NATURE = ResourceLocation.fromNamespaceAndPath((String)"traveloptics", (String)"textures/entity/zaevorath/zaevorath_nature.png");
    private static final ResourceLocation TEXTURE_FIRE = ResourceLocation.fromNamespaceAndPath((String)"traveloptics", (String)"textures/entity/zaevorath/zaevorath_fire.png");
    private static final ResourceLocation TEXTURE_AQUA = ResourceLocation.fromNamespaceAndPath((String)"traveloptics", (String)"textures/entity/zaevorath/zaevorath_aqua.png");

    public ResourceLocation getModelResource(ZaevorathHeadEntity object) {
        return MODEL;
    }

    public ResourceLocation getTextureResource(ZaevorathHeadEntity object) {
        return switch (object.getElement()) {
            case 1 -> TEXTURE_FIRE;
            case 2 -> TEXTURE_AQUA;
            default -> TEXTURE_NATURE;
        };
    }

    public ResourceLocation getAnimationResource(ZaevorathHeadEntity animatable) {
        return ANIMATION;
    }
}

