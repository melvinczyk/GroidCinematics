package com.groid.cinematics.added.lab.iron;
import java.util.function.Supplier;
import net.minecraft.world.entity.EntityType;

/** GROID: Iron's root and black hole never exist here; their keys stand for nothing that spawns. */
public final class EntityRegistry {
    public static final Supplier<EntityType<?>> ROOT = () -> EntityType.MARKER;
    public static final Supplier<EntityType<?>> BLACK_HOLE = () -> EntityType.MARKER;

    private EntityRegistry() {}
}
