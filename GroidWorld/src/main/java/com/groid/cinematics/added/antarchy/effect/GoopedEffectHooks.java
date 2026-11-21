package com.groid.cinematics.added.antarchy.effect;

import javax.annotation.Nullable;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;

/** GROID: the original looked its Gooped effect up by key; ours is registered here. */
public final class GoopedEffectHooks {

    private GoopedEffectHooks() {}

    public static @Nullable Holder<MobEffect> holder() {
        return AntarchyEffects.GOOPED.getHolder().orElse(null);
    }
}
