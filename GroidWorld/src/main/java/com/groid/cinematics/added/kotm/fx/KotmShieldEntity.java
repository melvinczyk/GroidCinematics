package com.groid.cinematics.added.kotm.fx;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

/**
 * GROID: a shield dome round its owner, following it: while it stands the owner takes no harm (KotmBeast.shielded); when it ends it bursts outward
 * as a shockwave. Synced: A = radius.
 */
public class KotmShieldEntity extends KotmFxEntity {
    private float burst;

    public KotmShieldEntity(EntityType<?> type, Level level) {
        super(type, level);
    }

    void set(float radius, float burst) {
        entityData.set(A, radius);
        this.burst = burst;
    }

    public float radius() {
        return a();
    }

    @Override
    protected boolean ownerBound() {
        return true;
    }

    @Override
    protected void serverTick() {
        if (owner == null) return;
        setPos(owner.getX(), owner.getY() + owner.getBbHeight() * 0.45, owner.getZ());
        if (tickCount == life() - 1 && burst > 0) {
            KotmFx.blast(owner, position(), radius() * 1.1, burst, false, palette());
            KotmFx.wave(owner, owner.position(), radius() * 3, 1.0, 2.6, burst * 0.6F, palette());
        }
    }
}
