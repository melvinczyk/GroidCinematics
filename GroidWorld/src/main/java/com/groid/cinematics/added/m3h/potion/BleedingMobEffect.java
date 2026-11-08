package com.groid.cinematics.added.m3h.potion;

import com.groid.cinematics.added.m3h.procedures.BleedingActiveTickConditionProcedure;
import com.groid.cinematics.added.m3h.procedures.BleedingOnEffectActiveTickProcedure;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

public class BleedingMobEffect extends MobEffect {
   public BleedingMobEffect() {
      super(MobEffectCategory.HARMFUL, -10614776);
   }

   public void applyEffectTick(LivingEntity entity, int amplifier) {
      BleedingOnEffectActiveTickProcedure.execute(entity.level(), entity);
   }

   public boolean isDurationEffectTick(int duration, int amplifier) {
      return BleedingActiveTickConditionProcedure.execute((double)amplifier, (double)duration);
   }
}
