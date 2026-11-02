package com.groid.cinematics.added.asterion.port.legacy;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

/** GROID: Asterion's 1.21-shaped builder over Forge's own: same calls, vanilla's {@link EntityType.Builder} underneath. */
public final class EntityTypeBuilder<T extends Entity> {
    private final EntityType.Builder<T> delegate;

    private EntityTypeBuilder(MobCategory category, EntityType.EntityFactory<T> factory) {
        this.delegate = EntityType.Builder.of(factory, category);
    }

    public static <T extends Entity> EntityTypeBuilder<T> of(EntityType.EntityFactory<T> factory, MobCategory category) { return new EntityTypeBuilder<T>(category, factory); }
    public EntityTypeBuilder<T> sized(float width, float height) { delegate.sized(width, height); return this; }
    public EntityTypeBuilder<T> clientTrackingRange(int chunks) { delegate.clientTrackingRange(chunks); return this; }
    public EntityTypeBuilder<T> updateInterval(int ticks) { delegate.updateInterval(ticks); return this; }
    public EntityTypeBuilder<T> fireImmune() { delegate.fireImmune(); return this; }
    public EntityTypeBuilder<T> noSave() { delegate.noSave(); return this; }
    public EntityTypeBuilder<T> noSummon() { delegate.noSummon(); return this; }
    public EntityTypeBuilder<T> canSpawnFarFromPlayer() { delegate.canSpawnFarFromPlayer(); return this; }
    public EntityType<T> build(String id) { return delegate.build(id); }
}
