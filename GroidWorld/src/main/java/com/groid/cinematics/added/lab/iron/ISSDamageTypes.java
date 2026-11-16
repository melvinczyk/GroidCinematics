package com.groid.cinematics.added.lab.iron;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageType;

/** GROID: the lab's elemental damage, Groid World's own types (data/groidcinematics/damage_type/lab_*.json). */
public final class ISSDamageTypes {
    public static final ResourceKey<DamageType> FIRE_MAGIC = key("lab_fire_magic");
    public static final ResourceKey<DamageType> NATURE_MAGIC = key("lab_nature_magic");
    public static final ResourceKey<DamageType> LIGHTNING_MAGIC = key("lab_lightning_magic");

    private ISSDamageTypes() {}

    static ResourceKey<DamageType> key(String n) { return ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("groidcinematics", n)); }
}
