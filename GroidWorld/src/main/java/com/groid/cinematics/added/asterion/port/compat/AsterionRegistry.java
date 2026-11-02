package com.groid.cinematics.added.asterion.port.compat;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.RegisterEvent;

/** GROID: replaces Asterion's Fabric-style registry (Fabric API is not in the pack): the original's {@code register(registry, id, value)} calls queue the value, a RegisterEvent hands each to Forge. */
public final class AsterionRegistry {
    private record Pending(ResourceLocation id, Object value) {}

    private static final Map<ResourceKey<? extends Registry<?>>, List<Pending>> PENDING = new LinkedHashMap<>();

    private AsterionRegistry() {}

    public static <T> T register(Registry<? super T> registry, ResourceLocation id, T value) {
        PENDING.computeIfAbsent(registry.key(), k -> new ArrayList<>()).add(new Pending(id, value));
        return value;
    }

    public static <T> T register(Registry<? super T> registry, ResourceKey<?> key, T value) {
        return register(registry, key.location(), value);
    }

    public static void hook(IEventBus modBus) {
        modBus.addListener((RegisterEvent event) -> {
            List<Pending> list = PENDING.get(event.getRegistryKey());
            if (list == null) return;
            event.register((ResourceKey) event.getRegistryKey(), helper -> {
                for (Pending p : list) helper.register(p.id(), p.value());
            });
        });
    }
}
