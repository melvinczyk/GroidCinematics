package com.groid.cinematics.added.kotm.client;

import com.groid.cinematics.added.kotm.KotmBeast;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.model.data.EntityModelData;

/**
 * GROID: a ported KOTM model: files under {@code geo/kotm/<modkey>/}, {@code animations/kotm/<modkey>/}, {@code textures/kotm/<modkey>/entities/}. The head bone, if named, follows the
 * look as the originals' did.
 */
public class KotmModel<T extends KotmBeast> extends GeoModel<T> {
    private final ResourceLocation geo;
    private final ResourceLocation animation;
    private final String modkey;
    private final String headBone;

    public KotmModel(String modkey, String name, String headBone) {
        this(modkey, name, name, headBone);
    }

    public KotmModel(String modkey, String geoName, String animationName, String headBone) {
        this.modkey = modkey;
        this.geo = new ResourceLocation("groidcinematics", "geo/kotm/" + modkey + "/" + geoName + ".geo.json");
        this.animation = new ResourceLocation("groidcinematics", "animations/kotm/" + modkey + "/" + animationName + ".animation.json");
        this.headBone = headBone;
    }

    /** A texture of this mob's mod. */
    public static ResourceLocation texture(String modkey, String name) {
        return new ResourceLocation("groidcinematics", "textures/kotm/" + modkey + "/entities/" + name + ".png");
    }

    @Override
    public ResourceLocation getModelResource(T animatable) {
        return geo;
    }

    @Override
    public ResourceLocation getTextureResource(T animatable) {
        return texture(modkey, animatable.getTexture());
    }

    @Override
    public ResourceLocation getAnimationResource(T animatable) {
        return animation;
    }

    @Override
    public void setCustomAnimations(T animatable, long instanceId, AnimationState<T> state) {
        if (headBone == null) return;
        CoreGeoBone head = getAnimationProcessor().getBone(headBone);
        if (head != null) {
            EntityModelData d = state.getData(DataTickets.ENTITY_MODEL_DATA);
            head.setRotX(d.headPitch() * ((float) Math.PI / 180F));
            head.setRotY(d.netHeadYaw() * ((float) Math.PI / 180F));
        }
    }
}
