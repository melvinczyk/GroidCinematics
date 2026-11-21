/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraftforge.fml.ModLoadingContext
 *  net.minecraftforge.fml.config.IConfigSpec
 *  net.minecraftforge.fml.config.ModConfig$Type
 */
package com.groid.cinematics.added.bestiary.neo.fml;

import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.IConfigSpec;
import net.minecraftforge.fml.config.ModConfig;

public final class ModContainer {
    private final String id;

    public ModContainer(String id) {
        this.id = id;
    }

    public String getModId() {
        return this.id;
    }

    public void registerConfig(ModConfig.Type type, IConfigSpec<?> spec) {
        ModLoadingContext.get().registerConfig(type, spec);
    }

    public void registerConfig(ModConfig.Type type, IConfigSpec<?> spec, String fileName) {
        ModLoadingContext.get().registerConfig(type, spec, fileName);
    }

    public void registerExtensionPoint(Class<?> type, Object factory) {
    }
}

