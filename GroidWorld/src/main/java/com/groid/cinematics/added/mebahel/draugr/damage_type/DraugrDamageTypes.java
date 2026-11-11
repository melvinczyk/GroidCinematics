package com.groid.cinematics.added.mebahel.draugr.damage_type;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.damagesource.DamageType;
import org.jetbrains.annotations.Nullable;

public final class DraugrDamageTypes {
   public static final ResourceKey<DamageType> MEBAHEL_DRAUGR_FIRE = ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("mebahelcreaturesdraugr", "mebahel_draugr_fire"));
   public static final ResourceKey<DamageType> MEBAHEL_DRAUGR_FROST = ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("mebahelcreaturesdraugr", "mebahel_draugr_frost"));

   private DraugrDamageTypes() {
   }

   private static Holder<DamageType> getEntry(Level world, ResourceKey<DamageType> key) {
      return world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(key);
   }

   public static DamageSource of(Level world, ResourceKey<DamageType> key) {
      return new DamageSource(getEntry(world, key));
   }

   public static DamageSource of(Level world, ResourceKey<DamageType> key, @Nullable Entity attacker) {
      return new DamageSource(getEntry(world, key), attacker);
   }

   public static DamageSource of(Level world, ResourceKey<DamageType> key, @Nullable Entity source, @Nullable Entity attacker) {
      return new DamageSource(getEntry(world, key), source, attacker);
   }

   public static DamageSource draugrFire(Level world, @Nullable Entity source, @Nullable Entity attacker) {
      return new DamageSource(getEntry(world, MEBAHEL_DRAUGR_FIRE), source, attacker);
   }

   public static DamageSource draugrFrost(Level world, @Nullable Entity source, @Nullable Entity attacker) {
      return new DamageSource(getEntry(world, MEBAHEL_DRAUGR_FROST), source, attacker);
   }
}
