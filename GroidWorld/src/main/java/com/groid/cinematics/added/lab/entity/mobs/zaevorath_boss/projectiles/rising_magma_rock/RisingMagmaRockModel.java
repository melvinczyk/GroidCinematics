/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.resources.ResourceLocation
 *  software.bernie.geckolib.model.GeoModel
 */
package com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.projectiles.rising_magma_rock;

import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.projectiles.rising_magma_rock.RisingMagmaRockEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class RisingMagmaRockModel
extends GeoModel<RisingMagmaRockEntity> {
    public static final ResourceLocation MODEL_RESOURCE = new ResourceLocation("traveloptics", "geo/rising_magma_rock.geo.json");
    public static final ResourceLocation TEXTURE_RESOURCE = new ResourceLocation("traveloptics", "textures/entity/rising_magma_rocks/rising_magma_rock.png");
    public static final ResourceLocation ACID_TEXTURE_RESOURCE = new ResourceLocation("traveloptics", "textures/entity/rising_magma_rocks/rising_acid_rock.png");
    public static final ResourceLocation ANIMATION_RESOURCE = new ResourceLocation("traveloptics", "animations/rising_magma_rock.animation.json");

    public ResourceLocation getModelResource(RisingMagmaRockEntity object) {
        return MODEL_RESOURCE;
    }

    public ResourceLocation getTextureResource(RisingMagmaRockEntity object) {
        return object.getElement() == 0 ? ACID_TEXTURE_RESOURCE : TEXTURE_RESOURCE;
    }

    public ResourceLocation getAnimationResource(RisingMagmaRockEntity animatable) {
        return ANIMATION_RESOURCE;
    }
}

