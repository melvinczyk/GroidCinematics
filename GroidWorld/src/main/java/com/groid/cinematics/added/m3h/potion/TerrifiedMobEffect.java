package com.groid.cinematics.added.m3h.potion;

import com.groid.cinematics.added.m3h.procedures.TerrifiedOnEffectActiveTickProcedure;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

public class TerrifiedMobEffect extends MobEffect {
   public TerrifiedMobEffect() {
      super(MobEffectCategory.HARMFUL, -5570560);
   }

   public void applyEffectTick(LivingEntity entity, int amplifier) {
      TerrifiedOnEffectActiveTickProcedure.execute(entity.level(), entity);
   }

   public boolean isDurationEffectTick(int duration, int amplifier) {
      return true;
   }
}
