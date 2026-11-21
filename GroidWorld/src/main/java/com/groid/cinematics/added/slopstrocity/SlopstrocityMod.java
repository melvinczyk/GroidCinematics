package com.groid.cinematics.added.slopstrocity;

import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;

import java.util.Locale;

/**
 * GROID: the standalone mod's {@code @Mod} class is gone; only its constants stay so the ported code keeps working. Registration is {@link SlopstrocityBoot}.
 * Ported from "Slopstrocity" (NeoForge 1.21.1, MIT) by Meme Man, LaDiamond and Boxknight; see docs/notices/NOTICE-slopstrocity.txt.
 */
public class SlopstrocityMod {
    /** GROID: the boss lives in Groid World's namespace. */
    public static final String MOD_ID = "groidcinematics";
    public static final Logger LOGGER = LogUtils.getLogger();

    private SlopstrocityMod() {}

    public static ResourceLocation prefix(String path) {
        return new ResourceLocation(MOD_ID, path.toLowerCase(Locale.ROOT));
    }
}
