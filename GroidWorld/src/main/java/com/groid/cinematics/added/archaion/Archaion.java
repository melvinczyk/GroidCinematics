package com.groid.cinematics.added.archaion;

import com.mojang.logging.LogUtils;
import java.util.Locale;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;

/** GROID: Archaion's constants. Everything is registered under its own modid-style name space ("archaion") for the registries, and its resources sit under groidcinematics. */
public class Archaion {
    public static final String MODID = "archaion";
    public static final Logger LOGGER = LogUtils.getLogger();

    /** The ported registry name (entity, sound, block) in our namespace. */
    public static ResourceLocation prefix(String path) {
        String p = path.toLowerCase(Locale.ROOT);
        // the resource copier (tools/port_mod_assets.py) keeps a port's textures, models and sounds in a sub folder
        if (p.startsWith("textures/block/") || p.startsWith("textures/item/") || p.startsWith("textures/mob_effect/")) { /* atlas and effect paths are handled by the copier */ }
        else if (p.startsWith("textures/")) p = "textures/archaion/" + p.substring("textures/".length());
        return new ResourceLocation("groidcinematics", p);
    }
}
