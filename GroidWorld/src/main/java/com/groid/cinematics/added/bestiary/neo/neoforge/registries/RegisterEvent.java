/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.resources.ResourceLocation
 */
package com.groid.cinematics.added.bestiary.neo.neoforge.registries;

import com.groid.cinematics.added.bestiary.neo.bus.api.Event;
import java.util.Set;
import net.minecraft.resources.ResourceLocation;

public class RegisterEvent
extends Event {
    public Aliases getRegistry() {
        return new Aliases();
    }

    public static final class Aliases {
        public Set<ResourceLocation> keySet() {
            return Set.of();
        }

        public void addAlias(ResourceLocation from, ResourceLocation to) {
        }
    }
}

