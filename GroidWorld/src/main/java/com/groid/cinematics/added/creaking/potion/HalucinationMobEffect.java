package com.groid.cinematics.added.creaking.potion;

import com.groid.cinematics.added.creaking.procedures.HalucinationEffectExpiresProcedure;
import com.groid.cinematics.added.creaking.procedures.HalucinationEffectStartedappliedProcedure;
import com.groid.cinematics.added.creaking.procedures.HalucinationOnEffectActiveTickProcedure;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeMap;

public class HalucinationMobEffect extends MobEffect {
   public HalucinationMobEffect() {
      super(MobEffectCategory.HARMFUL, -1);
   }

   public void addAttributeModifiers(LivingEntity entity, AttributeMap attributeMap, int amplifier) {
      HalucinationEffectStartedappliedProcedure.execute(entity.level(), entity);
   }

   public void applyEffectTick(LivingEntity entity, int amplifier) {
      HalucinationOnEffectActiveTickProcedure.execute(entity.level(), entity.getX(), entity.getY(), entity.getZ(), entity);
   }

   public void removeAttributeModifiers(LivingEntity entity, AttributeMap attributeMap, int amplifier) {
      super.removeAttributeModifiers(entity, attributeMap, amplifier);
      HalucinationEffectExpiresProcedure.execute(entity.level());
   }

   public boolean isDurationEffectTick(int duration, int amplifier) {
      return true;
   }
}
