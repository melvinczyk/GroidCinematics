package com.groid.cinematics.added.lab.iron;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

/** GROID: Groid World's own stand-in for an Iron's Spellbooks class of the same name (tools/port_lab.py): Travel Optics' lab fights without Iron's. */
public final class DamageSources {
    private DamageSources() {}

    public static Holder<DamageType> getHolderFromResource(Entity entity, ResourceKey<DamageType> key) {
        return entity.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(key);
    }

    public static boolean applyDamage(Entity target, float amount, DamageSource source) {
        if (target instanceof LivingEntity living && source.getEntity() instanceof LivingEntity attacker && attacker.isAlliedTo(living)) return false;
        return target.hurt(source, amount);
    }

    /** Iron's skipped the knockback of its next hit; ours keeps vanilla knockback. */
    public static void ignoreNextKnockback(LivingEntity entity) {}
}
