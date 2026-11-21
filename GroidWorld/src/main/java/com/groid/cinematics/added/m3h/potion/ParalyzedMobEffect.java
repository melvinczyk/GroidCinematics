package com.groid.cinematics.added.m3h.potion;

import com.groid.cinematics.added.m3h.procedures.ParalyzedOnEffectActiveTickProcedure;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

public class ParalyzedMobEffect extends MobEffect {
   public ParalyzedMobEffect() {
      super(MobEffectCategory.HARMFUL, -7079425);
   }

   public void applyEffectTick(LivingEntity entity, int amplifier) {
      ParalyzedOnEffectActiveTickProcedure.execute(entity);
   }

   public boolean isDurationEffectTick(int duration, int amplifier) {
      return true;
   }
}
