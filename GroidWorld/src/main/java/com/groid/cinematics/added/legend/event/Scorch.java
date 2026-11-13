package com.groid.cinematics.added.legend.event;

import com.groid.cinematics.added.legend.LbEffects;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public final class Scorch {
   public static final int MAX_TICKS = 200;
   public static final ResourceKey<DamageType> DAMAGE = ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("groidcinematics", "lb_scorch"));

   private Scorch() {
   }

   public static void add(LivingEntity victim, int ticks) {
      MobEffectInstance scorch = victim.getEffect((MobEffect)LbEffects.SCORCH.get());
      int left = scorch == null ? 0 : scorch.getDuration();
      apply(victim, Math.min(left + ticks, 200));
      victim.level().playSound((Player)null, victim.blockPosition(), SoundEvents.LAVA_EXTINGUISH, SoundSource.HOSTILE, 0.6F, 0.7F + victim.getRandom().nextFloat() * 0.2F);
   }

   public static void keep(LivingEntity victim, int ticks) {
      MobEffectInstance scorch = victim.getEffect((MobEffect)LbEffects.SCORCH.get());
      if (scorch == null || scorch.getDuration() < ticks) {
         apply(victim, ticks);
      }

   }

   public static void blaze(LivingEntity victim, int amplifier, int ticks) {
      victim.addEffect(new MobEffectInstance((MobEffect)LbEffects.SCORCH.get(), ticks, amplifier, false, false, true));
   }

   private static void apply(LivingEntity victim, int ticks) {
      victim.addEffect(new MobEffectInstance((MobEffect)LbEffects.SCORCH.get(), ticks, 0, false, false, true));
   }

   public static DamageSource source(Level level) {
      return new DamageSource(level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(DAMAGE));
   }
}
