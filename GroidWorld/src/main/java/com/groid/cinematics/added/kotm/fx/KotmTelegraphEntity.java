package com.groid.cinematics.added.kotm.fx;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

/**
 * GROID: the warning on the ground before a beast's blow lands there: a ring (or a lane) that fills from the middle out over its life, so a player
 * who watches the ground can get out in time. It does nothing itself; the beast strikes when it is full.
 * Synced: A = radius (or lane length), B = lane width (0 for a ring), C = lane yaw.
 */
public class KotmTelegraphEntity extends KotmFxEntity {
    public KotmTelegraphEntity(EntityType<?> type, Level level) {
        super(type, level);
    }

    void circle(float r) {
        entityData.set(A, r);
        entityData.set(B, 0F);
    }

    void lane(float yaw, float len, float width) {
        entityData.set(A, len);
        entityData.set(B, width);
        entityData.set(C, yaw);
    }

    public boolean isLane() {
        return b() > 0;
    }

    @Override
    protected void serverTick() {}
}
