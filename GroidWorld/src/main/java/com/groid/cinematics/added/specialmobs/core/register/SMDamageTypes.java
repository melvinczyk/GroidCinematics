package com.groid.cinematics.added.specialmobs.core.register;

import javax.annotation.Nullable;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

/** GROID: the sticky magma cube's grab is groidcinematics:sm_grab (data/groidcinematics/damage_type/sm_grab.json; bypasses armor and effects, as the original's tags said). */
public class SMDamageTypes {
   public static final ResourceKey<DamageType> GRAB = register("grab");

   public static DamageSource of(Level level, ResourceKey<DamageType> key) {
      return new DamageSource(level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(key));
   }

   public static DamageSource of(Level level, @Nullable Entity entity, ResourceKey<DamageType> key) {
      return new DamageSource(level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(key), entity);
   }

   private static ResourceKey<DamageType> register(String name) {
      return ResourceKey.create(Registries.DAMAGE_TYPE, ResourceLocation.fromNamespaceAndPath("groidcinematics", "sm_" + name));
   }

   public static void bootstrap(BootstapContext<DamageType> context) {
      context.register(GRAB, new DamageType("groidcinematics.sm_grab", 0.1F));
   }
}
