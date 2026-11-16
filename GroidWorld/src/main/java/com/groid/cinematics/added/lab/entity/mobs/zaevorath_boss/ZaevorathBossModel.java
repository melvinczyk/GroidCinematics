/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.util.Mth
 *  software.bernie.geckolib.constant.DataTickets
 *  software.bernie.geckolib.core.animatable.model.CoreGeoBone
 *  software.bernie.geckolib.core.animation.AnimationState
 *  software.bernie.geckolib.model.GeoModel
 *  software.bernie.geckolib.model.data.EntityModelData
 */
package com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss;

import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.ZaevorathBossEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.model.data.EntityModelData;

public class ZaevorathBossModel
extends GeoModel<ZaevorathBossEntity> {
    public static final ResourceLocation MODEL = ResourceLocation.fromNamespaceAndPath((String)"traveloptics", (String)"geo/zaevorath.geo.json");
    public static final ResourceLocation ANIMATION = ResourceLocation.fromNamespaceAndPath((String)"traveloptics", (String)"animations/zaevorath.animation.json");
    private static final ResourceLocation TEXTURE_NATURE = ResourceLocation.fromNamespaceAndPath((String)"traveloptics", (String)"textures/entity/zaevorath/zaevorath_nature.png");
    private static final ResourceLocation TEXTURE_FIRE = ResourceLocation.fromNamespaceAndPath((String)"traveloptics", (String)"textures/entity/zaevorath/zaevorath_fire.png");
    private static final ResourceLocation TEXTURE_AQUA = ResourceLocation.fromNamespaceAndPath((String)"traveloptics", (String)"textures/entity/zaevorath/zaevorath_aqua.png");
    private static final ResourceLocation TEXTURE_LUNAR = ResourceLocation.fromNamespaceAndPath((String)"traveloptics", (String)"textures/entity/zaevorath/zaevorath_lunar.png");
    private static final ResourceLocation TEXTURE_LUNAR_DEATH = ResourceLocation.fromNamespaceAndPath((String)"traveloptics", (String)"textures/entity/zaevorath/zaevorath_lunar_death.png");
    private static final float HEAD_ROTATION_SPEED = 0.15f;
    private float prevHeadRotX = 0.0f;
    private float prevHeadRotY = 0.0f;

    public ResourceLocation getModelResource(ZaevorathBossEntity object) {
        return MODEL;
    }

    public ResourceLocation getTextureResource(ZaevorathBossEntity object) {
        if (object.isLunarDeathTexture()) {
            return TEXTURE_LUNAR_DEATH;
        }
        if (object.isLunarColor()) {
            return TEXTURE_LUNAR;
        }
        return switch (object.getShieldElement()) {
            default -> throw new IncompatibleClassChangeError();
            case NATURE -> TEXTURE_NATURE;
            case FIRE -> TEXTURE_FIRE;
            case AQUA -> TEXTURE_AQUA;
        };
    }

    public ResourceLocation getAnimationResource(ZaevorathBossEntity animatable) {
        return ANIMATION;
    }

    public void setCustomAnimations(ZaevorathBossEntity animatable, long instanceId, AnimationState<ZaevorathBossEntity> animationState) {
        CoreGeoBone head = this.getAnimationProcessor().getBone("Head");
        if (head != null && animatable.shouldAlwaysAnimateHead()) {
            EntityModelData entityData = (EntityModelData)animationState.getData(DataTickets.ENTITY_MODEL_DATA);
            float targetRotX = entityData.headPitch() * ((float)Math.PI / 180);
            float targetRotY = entityData.netHeadYaw() * ((float)Math.PI / 180);
            this.prevHeadRotX = Mth.lerp((float)0.15f, (float)this.prevHeadRotX, (float)targetRotX);
            this.prevHeadRotY = Mth.lerp((float)0.15f, (float)this.prevHeadRotY, (float)targetRotY);
            head.setRotX(this.prevHeadRotX);
            head.setRotY(this.prevHeadRotY);
        } else {
            this.prevHeadRotX = 0.0f;
            this.prevHeadRotY = 0.0f;
        }
    }
}

