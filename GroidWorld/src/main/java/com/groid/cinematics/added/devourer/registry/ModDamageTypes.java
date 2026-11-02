package com.groid.cinematics.added.devourer.registry;

import javax.annotation.Nullable;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

public final class ModDamageTypes {
    public static final ResourceKey<DamageType> LASER = ResourceKey.create((ResourceKey)Registries.DAMAGE_TYPE, (ResourceLocation)new ResourceLocation("groidcinematics", "devourer/laser"));
    public static final ResourceKey<DamageType> DEVOUR = ResourceKey.create((ResourceKey)Registries.DAMAGE_TYPE, (ResourceLocation)new ResourceLocation("groidcinematics", "devourer/devour"));
    public static final ResourceKey<DamageType> FIREBALL = ResourceKey.create((ResourceKey)Registries.DAMAGE_TYPE, (ResourceLocation)new ResourceLocation("groidcinematics", "devourer/fireball"));

    private ModDamageTypes() {
    }

    public static DamageSource fireball(Level level, @Nullable Entity attacker) {
        Holder.Reference type = level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(FIREBALL);
        return new DamageSource((Holder)type, attacker);
    }

    public static DamageSource devour(Level level, @Nullable Entity attacker) {
        Holder.Reference type = level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(DEVOUR);
        return new DamageSource((Holder)type, attacker);
    }

    public static DamageSource laser(Level level, @Nullable Entity attacker) {
        Holder.Reference type = level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(LASER);
        return new DamageSource((Holder)type, attacker);
    }
}

