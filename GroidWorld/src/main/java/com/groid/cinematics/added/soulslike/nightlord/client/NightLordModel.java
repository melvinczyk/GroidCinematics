package com.groid.cinematics.added.soulslike.nightlord.client;

import com.groid.cinematics.added.soulslike.nightlord.entity.NightLordEntity;
import com.groid.cinematics.added.soulslike.nightlord.entity.TeleportVisual;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class NightLordModel
extends GeoModel<NightLordEntity> {
    private static final ResourceLocation MODEL = NightLordModel.path("geo/night_lord.geo.json");
    private static final ResourceLocation ANIMATIONS = NightLordModel.path("animations/night_lord.animation.json");
    private static final Map<TeleportVisual, ResourceLocation> BY_VISUAL = new EnumMap<TeleportVisual, ResourceLocation>(Map.of(TeleportVisual.LIGHT_CIRCLE, NightLordModel.entity("night_lord_light_circle"), TeleportVisual.TELEPORT_LIGHT_CIRCLE, NightLordModel.entity("night_lord_teleport_light_circle"), TeleportVisual.LIGHTNING_SPEAR, NightLordModel.entity("night_lord_lightning_spear"), TeleportVisual.FIRE_ORB, NightLordModel.entity("night_lord_fire_orb"), TeleportVisual.POISON_ORB, NightLordModel.entity("night_lord_poison_orb"), TeleportVisual.SLOWNESS_ORB, NightLordModel.entity("night_lord_slowness_orb"), TeleportVisual.WEAKNESS_ORB, NightLordModel.entity("night_lord_weakness_orb"), TeleportVisual.LIGHT_ORB, NightLordModel.entity("night_lord_light_orb"), TeleportVisual.NONE, NightLordModel.entity("night_lord")));
    private static final ResourceLocation[][] BY_SET = NightLordModel.buildSets();

    private static ResourceLocation[][] buildSets() {
        String[] folders = new String[]{null, "lightning_spear", "lightning_smash"};
        ResourceLocation[][] out = new ResourceLocation[folders.length][];
        for (int set = 1; set < folders.length; ++set) {
            out[set] = new ResourceLocation[15];
            for (int frame = 0; frame < 15; ++frame) {
                out[set][frame] = NightLordModel.path(String.format("textures/entity/%s/%02d.png", folders[set], frame));
            }
        }
        return out;
    }

    private static ResourceLocation entity(String name) {
        return NightLordModel.path("textures/entity/" + name + ".png");
    }

    private static ResourceLocation path(String path) {
        return com.groid.cinematics.added.soulslike.SoulsLikeBoot.res(path);
    }

    public ResourceLocation getModelResource(NightLordEntity animatable) {
        return MODEL;
    }

    public ResourceLocation getTextureResource(NightLordEntity animatable) {
        int set = animatable.textureSet();
        if (set > 0 && set < BY_SET.length) {
            ResourceLocation[] frames = BY_SET[set];
            return frames[Math.floorMod(animatable.textureFrame(), frames.length)];
        }
        return BY_VISUAL.getOrDefault(animatable.getTeleportVisual(), BY_VISUAL.get(TeleportVisual.NONE));
    }

    public ResourceLocation getAnimationResource(NightLordEntity animatable) {
        return ANIMATIONS;
    }
}

