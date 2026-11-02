package com.groid.cinematics.added.asterion.port.legacy;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;

/** GROID: Asterion's Fabric damage event as a plain listener list (nothing of Asterion's listens to it in the port). */
public final class DamageEvents {
    public static final List<AfterDamage> LISTENERS = new ArrayList<>();

    @FunctionalInterface
    public interface AfterDamage {
        void afterDamage(LivingEntity entity, DamageSource source, float baseDamage, float damageTaken, boolean blocked);
    }
}
