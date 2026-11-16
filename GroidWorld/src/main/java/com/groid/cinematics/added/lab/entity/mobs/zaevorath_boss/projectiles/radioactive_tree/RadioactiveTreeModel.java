/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.resources.ResourceLocation
 *  software.bernie.geckolib.model.GeoModel
 */
package com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.projectiles.radioactive_tree;

import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.projectiles.radioactive_tree.RadioactiveTreeEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class RadioactiveTreeModel
extends GeoModel<RadioactiveTreeEntity> {
    private static final ResourceLocation MODEL = ResourceLocation.fromNamespaceAndPath((String)"traveloptics", (String)"geo/radioactive_tree.geo.json");
    private static final ResourceLocation ANIMATION = ResourceLocation.fromNamespaceAndPath((String)"traveloptics", (String)"animations/radioactive_tree.animation.json");
    private static final ResourceLocation TEXTURE_BASE = ResourceLocation.fromNamespaceAndPath((String)"traveloptics", (String)"textures/entity/radioactive_tree/radioactive_tree_base.png");

    public ResourceLocation getModelResource(RadioactiveTreeEntity object) {
        return MODEL;
    }

    public ResourceLocation getTextureResource(RadioactiveTreeEntity object) {
        return TEXTURE_BASE;
    }

    public ResourceLocation getAnimationResource(RadioactiveTreeEntity animatable) {
        return ANIMATION;
    }
}

