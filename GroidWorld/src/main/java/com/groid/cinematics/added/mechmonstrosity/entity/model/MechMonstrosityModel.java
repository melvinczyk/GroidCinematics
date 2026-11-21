/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.resources.ResourceLocation
 *  software.bernie.geckolib.model.GeoModel
 */
package com.groid.cinematics.added.mechmonstrosity.entity.model;

import com.groid.cinematics.added.mechmonstrosity.entity.MechMonstrosityEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class MechMonstrosityModel
extends GeoModel<MechMonstrosityEntity> {
    public ResourceLocation getAnimationResource(MechMonstrosityEntity entity) {
        return new ResourceLocation("groidcinematics", "animations/mechmonstrosity/mechbehemoth.animation.json");
    }

    public ResourceLocation getModelResource(MechMonstrosityEntity entity) {
        return new ResourceLocation("groidcinematics", "geo/mechmonstrosity/mechbehemoth.geo.json");
    }

    public ResourceLocation getTextureResource(MechMonstrosityEntity entity) {
        return new ResourceLocation("groidcinematics", "textures/mechmonstrosity/entities/" + entity.getTexture() + ".png");
    }
}

