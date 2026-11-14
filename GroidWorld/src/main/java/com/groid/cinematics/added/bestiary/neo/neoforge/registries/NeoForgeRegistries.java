/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.core.Registry
 *  net.minecraft.resources.ResourceKey
 *  net.minecraft.resources.ResourceLocation
 */
package com.groid.cinematics.added.bestiary.neo.neoforge.registries;

import com.groid.cinematics.added.bestiary.neo.neoforge.attachment.AttachmentType;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

public final class NeoForgeRegistries {
    public static final ResourceKey<Registry<AttachmentType<?>>> ATTACHMENT_TYPES = ResourceKey.createRegistryKey((ResourceLocation)new ResourceLocation("neoforge", "attachment_types"));

    private NeoForgeRegistries() {
    }

    public static final class Keys {
        public static final ResourceKey<Registry<AttachmentType<?>>> ATTACHMENT_TYPES = NeoForgeRegistries.ATTACHMENT_TYPES;
    }
}

