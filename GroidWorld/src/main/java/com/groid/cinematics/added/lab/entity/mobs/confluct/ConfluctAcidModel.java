/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.resources.ResourceLocation
 *  software.bernie.geckolib.core.animation.AnimationState
 *  software.bernie.geckolib.model.GeoModel
 */
package com.groid.cinematics.added.lab.entity.mobs.confluct;

import com.groid.cinematics.added.lab.entity.mobs.confluct.ConfluctAcidEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;

public class ConfluctAcidModel
extends GeoModel<ConfluctAcidEntity> {
    public static final ResourceLocation MODEL = ResourceLocation.fromNamespaceAndPath((String)"traveloptics", (String)"geo/confluct.geo.json");
    public static final ResourceLocation ANIMATION = ResourceLocation.fromNamespaceAndPath((String)"traveloptics", (String)"animations/cube_slime.animation.json");
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath((String)"traveloptics", (String)"textures/entity/confluct/confluct_base.png");

    public ResourceLocation getModelResource(ConfluctAcidEntity object) {
        return MODEL;
    }

    public ResourceLocation getTextureResource(ConfluctAcidEntity object) {
        return TEXTURE;
    }

    public ResourceLocation getAnimationResource(ConfluctAcidEntity animatable) {
        return ANIMATION;
    }

    public void setCustomAnimations(ConfluctAcidEntity animatable, long instanceId, AnimationState<ConfluctAcidEntity> animationState) {
    }
}

