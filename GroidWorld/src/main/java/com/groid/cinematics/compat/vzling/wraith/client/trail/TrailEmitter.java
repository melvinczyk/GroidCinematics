package com.groid.cinematics.compat.vzling.wraith.client.trail;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.entity.Entity;

public interface TrailEmitter<T extends Entity> {
    void tick(T var1, Trail var2);

    default void frame(T entity, Trail trail, float partialTicks) {
    }

    int getLight(T var1);

    RenderType getRenderType(T var1, Trail var2);

    default boolean shouldRemove(T entity, Trail trail) {
        return entity.isRemoved();
    }

    default Object key() {
        return this.getClass();
    }
}
