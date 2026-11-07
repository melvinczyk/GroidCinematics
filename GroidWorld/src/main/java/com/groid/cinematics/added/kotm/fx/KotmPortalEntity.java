package com.groid.cinematics.added.kotm.fx;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

/**
 * GROID: a gate (Ben's Titans' titan portal): a standing disc of swirling light a beast steps out of or into; it opens, holds and closes over its life.
 * Synced: A = size (diameter), B = 1 for the blue one.
 */
public class KotmPortalEntity extends KotmFxEntity {
    public KotmPortalEntity(EntityType<?> type, Level level) {
        super(type, level);
    }

    void set(float size, boolean blue) {
        entityData.set(A, size);
        entityData.set(B, blue ? 1F : 0F);
    }

    public float size() {
        return a();
    }

    public boolean blue() {
        return b() > 0.5F;
    }

    /** How open it is, 0..1. */
    public float open(float pt) {
        float t = tickCount + pt;
        return Mth.clamp(t / 8F, 0, 1) * Mth.clamp((life() - t) / 8F, 0, 1);
    }

    @Override
    protected void serverTick() {}
}
