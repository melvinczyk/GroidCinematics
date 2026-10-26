package com.groid.cine.client;

import com.groid.cine.CinematicEngine;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.HashSet;
import java.util.Set;
import java.util.function.Function;

/**
 * The pack's two entity cullers, kept off the bosses we film (Papon's CullingCompat, generalised). Entity Culling (tr7zw)
 * hides entities it thinks the camera cannot see, from async raycasts, and with tick culling stops ticking them on the
 * client: after every cut a boss went missing for frames and his client-side animation clock stopped. Sodium Extras
 * ("Embeddium++") drops entities past its distance checks whatever their renderer says. Both are told about every type a
 * scene films ({@link #protect}), by reflection: nothing happens without the mods.
 */
public final class CullingCompat {
    private static final Set<ResourceLocation> TYPES = new HashSet<>();
    private static boolean done, broken, setsBroken, extrasDone;
    private static int ticks;

    private CullingCompat() {}

    /** Keep this entity type (a filmed boss) out of both cullers. Call during client setup. */
    public static void protect(ResourceLocation type) {
        TYPES.add(type);
    }

    private static boolean subject(Entity e) {
        SceneCtx c = ClientScenes.ctx();
        return c != null && c.subjectId == e.getId();
    }

    private static boolean ours(EntityType<?> t) {
        var key = ForgeRegistries.ENTITY_TYPES.getKey(t);
        return key != null && TYPES.contains(key);
    }

    @SuppressWarnings("unchecked")
    static void tick() {
        if (++ticks % 100 != 1) return;
        if (!extrasDone) distanceWhitelist();
        if (broken || !ModList.get().isLoaded("entityculling")) return;
        try {
            Class<?> base = Class.forName("dev.tr7zw.entityculling.EntityCullingModBase");
            Object inst = base.getField("instance").get(null);
            if (inst == null) return;
            if (!done) {
                // the registered types, and whatever a running scene is about (its subject), registered or not
                Function<Entity, Boolean> filmed = e -> ours(e.getType()) || subject(e);
                base.getMethod("addDynamicEntityWhitelist", Function.class).invoke(inst, filmed);
                done = true;
                CinematicEngine.LOG.info("[cine] Entity Culling: filmed bosses whitelisted");
            }
            if (setsBroken) return;
            try {
                for (String f : new String[]{"entityWhitelist", "tickCullWhitelists"}) {
                    Set<EntityType<?>> set = (Set<EntityType<?>>) base.getField(f).get(inst);
                    if (set == null) continue;
                    for (EntityType<?> t : ForgeRegistries.ENTITY_TYPES.getValues()) if (ours(t)) set.add(t);
                }
            } catch (Throwable e) {
                setsBroken = true;          // an unmodifiable set: the dynamic whitelist has to do
            }
        } catch (Throwable e) {
            broken = true;
            CinematicEngine.LOG.warn("[cine] could not whitelist filmed bosses in Entity Culling: {}", e.toString());
        }
    }

    private static void distanceWhitelist() {
        extrasDone = true;
        int n = 0;
        try {
            for (EntityType<?> t : ForgeRegistries.ENTITY_TYPES.getValues()) if (ours(t)) n += allow(t);
        } catch (Throwable e) {
            CinematicEngine.LOG.warn("[cine] could not whitelist filmed bosses in Sodium Extras' distance culling: {}", e.toString());
            return;
        }
        if (n > 0) CinematicEngine.LOG.info("[cine] Sodium Extras: {} filmed types exempt from its distance culling", n);
    }

    /** Sets the culler's "checked" and "whitelisted" flags on a type (fields its mixin added; none without the mod). */
    private static int allow(Object type) throws IllegalAccessException {
        java.lang.reflect.Field checked = null, white = null;
        for (Class<?> c = type.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            for (java.lang.reflect.Field f : c.getDeclaredFields()) {
                if (f.getType() != boolean.class) continue;
                String name = f.getName();
                if (name.endsWith("$checked")) checked = f;
                else if (name.endsWith("$whitelisted")) white = f;
            }
        }
        if (checked == null || white == null) return 0;
        white.setAccessible(true);
        checked.setAccessible(true);
        white.setBoolean(type, true);
        checked.setBoolean(type, true);
        return 1;
    }
}
