package com.groid.cinematics.added.m3h.potion;

import com.groid.cinematics.added.m3h.procedures.StunEffectExpiresProcedure;
import com.groid.cinematics.added.m3h.procedures.StunEffectStartedappliedProcedure;
import com.groid.cinematics.added.m3h.procedures.StunOnEffectActiveTickProcedure;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeMap;

public class StunMobEffect extends MobEffect {
   public StunMobEffect() {
      super(MobEffectCategory.HARMFUL, -11776);
   }

   public void addAttributeModifiers(LivingEntity entity, AttributeMap attributeMap, int amplifier) {
      super.addAttributeModifiers(entity, attributeMap, amplifier);
      StunEffectStartedappliedProcedure.execute(entity.level(), entity.getX(), entity.getY(), entity.getZ());
   }

   public void applyEffectTick(LivingEntity entity, int amplifier) {
      StunOnEffectActiveTickProcedure.execute(entity.level(), entity.getX(), entity.getY(), entity.getZ(), entity);
   }

   public void removeAttributeModifiers(LivingEntity entity, AttributeMap attributeMap, int amplifier) {
      super.removeAttributeModifiers(entity, attributeMap, amplifier);
      StunEffectExpiresProcedure.execute(entity);
   }

   public boolean isDurationEffectTick(int duration, int amplifier) {
      return true;
   }
}
