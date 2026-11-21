package com.groid.cinematics.added.specialmobs.core.register;

import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * GROID: Crust's Vulnerability effect (the desert spiders' bite, potion slimes), which Special Mobs took from Crust: groidcinematics:sm_vulnerability,
 * each level +25% damage taken (not starvation, not damage that bypasses effects), as Crust's hurt handler did.
 */
public class SMEffects {
   public static final DeferredRegister<MobEffect> REGISTRY = DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, "groidcinematics");
   public static final RegistryObject<MobEffect> VULNERABILITY = REGISTRY.register("sm_vulnerability", () -> new MobEffect(MobEffectCategory.HARMFUL, 0x96848D) {});

   public static void onLivingHurt(LivingHurtEvent event) {
      if (event.getEntity() == null || !VULNERABILITY.isPresent()) return;
      MobEffectInstance v = event.getEntity().getEffect(VULNERABILITY.get());
      if (v == null || event.getSource().is(DamageTypeTags.BYPASSES_EFFECTS) || event.getSource().is(DamageTypes.STARVE)) return;
      event.setAmount(Math.max(event.getAmount() * (1.0F + 0.25F * (v.getAmplifier() + 1)), 0.0F));
   }
}
