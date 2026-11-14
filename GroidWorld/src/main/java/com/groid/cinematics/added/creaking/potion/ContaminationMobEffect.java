package com.groid.cinematics.added.creaking.potion;

import com.groid.cinematics.added.creaking.procedures.ContaminationOnEffectActiveTickProcedure;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

public class ContaminationMobEffect extends MobEffect {
   public ContaminationMobEffect() {
      super(MobEffectCategory.HARMFUL, -15660010);
   }

   public void applyEffectTick(LivingEntity entity, int amplifier) {
      ContaminationOnEffectActiveTickProcedure.execute(entity.level(), entity.getX(), entity.getY(), entity.getZ(), entity);
   }

   public boolean isDurationEffectTick(int duration, int amplifier) {
      return true;
   }
}
