package com.groid.cinematics.added.antarchy;

import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;

/** GROID: the original's main class as its ported code names it: ids ({@code antarchy:x} becomes {@code groidcinematics:antarchy_x}) and the logger. */
public final class AntarchyPort {
    public static final Logger LOGGER = LogUtils.getLogger();

    private AntarchyPort() {}

    public static ResourceLocation id(String path) {
        return new ResourceLocation("groidcinematics", "antarchy_" + path.replace('/', '_'));
    }
}
