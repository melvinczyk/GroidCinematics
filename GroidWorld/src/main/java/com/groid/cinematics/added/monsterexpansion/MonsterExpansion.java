package com.groid.cinematics.added.monsterexpansion;

import net.minecraft.resources.ResourceLocation;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * GROID: stands in for the original mod class of Monster Expansion by Saksolm (ported with the author's permission; docs/notices/NOTICE-monsterexpansion.txt).
 * Everything the original registered under its own modid is registered under ours; its resource folders sit one level deeper
 * ({@code textures/monsterexpansion/...}, as tools/port_mod_assets.py puts them), which {@link #id} knows.
 */
public final class MonsterExpansion {
    /** Our namespace; the original's was "monsterexpansion". */
    public static final String NS = "groidcinematics";
    public static final String SUB = "monsterexpansion";
    public static final Logger LOGGER = LogManager.getLogger("monsterexpansion");
    public static final boolean DEBUG_MODE = false;

    private MonsterExpansion() {}

    /** The original's {@code new ResourceLocation("monsterexpansion", path)}: a file under a resource root moves into our sub folder, a registry name just changes namespace. */
    public static ResourceLocation id(String path) {
        int slash = path.indexOf('/');
        if (slash > 0) {
            String root = path.substring(0, slash);
            switch (root) {
                case "textures", "geo", "models", "animations", "particles" -> {
                    return new ResourceLocation(NS, root + "/" + SUB + "/" + path.substring(slash + 1));
                }
                default -> {
                }
            }
        }
        return new ResourceLocation(NS, path);
    }
}
