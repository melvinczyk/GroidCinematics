package com.groid.cinematics.compat.vzling.wraith.entity.lib;

import net.minecraft.world.entity.LivingEntity;

/** GROID: their squash was a render mixin on every living thing; it is off by default there and not ported here, so this does nothing. */
public interface LivingEntitySquashAccessor {
    void setSquashTicks(int ticks);

    static LivingEntitySquashAccessor of(LivingEntity entity) {
        return ticks -> {};
    }
}
