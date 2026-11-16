package com.groid.cinematics.added.lab.iron;

import net.minecraft.resources.ResourceLocation;

/** GROID: Iron's fireball textures the lab's renderers borrowed, as vanilla ones (magma block, the fire frames). */
public final class IronsSpellbooks {
    private IronsSpellbooks() {}

    public static ResourceLocation id(String path) {
        if (path.contains("magma")) return new ResourceLocation("minecraft", "textures/block/magma.png");
        if (path.contains("fire_")) return new ResourceLocation("minecraft", "textures/block/fire_" + (path.contains("fire_1") || path.contains("fire_3") ? 1 : 0) + ".png");
        return new ResourceLocation("minecraft", "textures/block/fire_0.png");
    }
}
