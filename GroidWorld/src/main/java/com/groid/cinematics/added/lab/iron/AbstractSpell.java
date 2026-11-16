package com.groid.cinematics.added.lab.iron;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;

/** GROID: a "spell" here only names the damage its attack deals (LabSpells): nothing is cast. */
public class AbstractSpell {
    private final ResourceKey<DamageType> type;

    public AbstractSpell(ResourceKey<DamageType> type) { this.type = type; }

    public SpellDamageSource getDamageSource(Entity projectile, Entity attacker) {
        return new SpellDamageSource(projectile.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(type), projectile, attacker);
    }

    public SpellDamageSource getDamageSource(Entity attacker) { return getDamageSource(attacker, attacker); }
}
