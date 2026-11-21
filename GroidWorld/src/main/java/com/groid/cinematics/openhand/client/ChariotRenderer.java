package com.groid.cinematics.openhand.client;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.openhand.caravan.CaravanChariot;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

/**
 * The caravan's wagon. With Trotting Wagons installed it is that mod's Royal Wagon: its model and clip are read from the mod (not copied: it is All Rights Reserved)
 * and drawn with a texture {@link WagonTexture} makes from its own at run time (blackened wood, gold fittings). Without it, our own cart (entity/hand/chariot).
 */
public final class ChariotRenderer extends GeoEntityRenderer<CaravanChariot> {
    private static final ResourceLocation OWN_GEO = GroidCinematics.id("geo/entity/hand/chariot.geo.json"), OWN_TEX = GroidCinematics.id("textures/entity/hand/chariot.png"),
            OWN_ANIM = GroidCinematics.id("animations/entity/hand/chariot.animation.json"),
            WAGON_GEO = new ResourceLocation("trotting_wagons", "geo/entity/royal_wagon.geo.json"),
            WAGON_ANIM = new ResourceLocation("trotting_wagons", "animations/entity/royal_wagon.animation.json");

    public ChariotRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new GeoModel<>() {
            @Override
            public ResourceLocation getModelResource(CaravanChariot c) {
                return CaravanChariot.royal() ? WAGON_GEO : OWN_GEO;
            }

            @Override
            public ResourceLocation getTextureResource(CaravanChariot c) {
                return CaravanChariot.royal() ? WagonTexture.get() : OWN_TEX;
            }

            @Override
            public ResourceLocation getAnimationResource(CaravanChariot c) {
                return CaravanChariot.royal() ? WAGON_ANIM : OWN_ANIM;
            }
        });
        shadowRadius = 1.8F;
    }

    @Override
    protected float getDeathMaxRotation(CaravanChariot animatable) {
        return 0F;
    }
}
