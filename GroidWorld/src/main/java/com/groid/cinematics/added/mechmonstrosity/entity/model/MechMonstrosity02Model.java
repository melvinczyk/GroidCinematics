/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.resources.ResourceLocation
 *  software.bernie.geckolib.model.GeoModel
 */
package com.groid.cinematics.added.mechmonstrosity.entity.model;

import com.groid.cinematics.added.mechmonstrosity.entity.MechMonstrosity02Entity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class MechMonstrosity02Model
extends GeoModel<MechMonstrosity02Entity> {
    public ResourceLocation getAnimationResource(MechMonstrosity02Entity entity) {
        return new ResourceLocation("groidcinematics", "animations/mechmonstrosity/mb02.animation.json");
    }

    public ResourceLocation getModelResource(MechMonstrosity02Entity entity) {
        return new ResourceLocation("groidcinematics", "geo/mechmonstrosity/mb02.geo.json");
    }

    public ResourceLocation getTextureResource(MechMonstrosity02Entity entity) {
        return new ResourceLocation("groidcinematics", "textures/mechmonstrosity/entities/" + entity.getTexture() + ".png");
    }
}

