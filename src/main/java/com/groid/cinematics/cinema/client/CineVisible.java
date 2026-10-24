package com.groid.cinematics.cinema.client;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Predicate;

/**
 * Set dressing a scene must always show: entity types drawn whenever a scene they belong to is playing, whatever the distance or the frustum
 * (a small prop at the far end of a wide shot is otherwise culled). A scene that hides the world's mobs still hides them
 * ({@link CineScript#hideMobs}); such a scene draws its own copy. Registered by each boss's client setup.
 */
public final class CineVisible {
    private static final Map<ResourceLocation, Predicate<String>> TYPES = new HashMap<>();

    private CineVisible() {}

    /** {@code type} is always drawn while a scene whose key passes {@code scenes} plays. */
    public static void always(ResourceLocation type, Predicate<String> scenes) {
        TYPES.put(type, scenes);
    }

    /** True if {@code e} must be drawn now. */
    public static boolean forced(Entity e) {
        if (TYPES.isEmpty()) return false;
        SceneCtx c = ClientScenes.ctx();
        if (c == null) return false;
        Predicate<String> p = TYPES.get(ForgeRegistries.ENTITY_TYPES.getKey(e.getType()));
        return p != null && p.test(c.key);
    }
}
