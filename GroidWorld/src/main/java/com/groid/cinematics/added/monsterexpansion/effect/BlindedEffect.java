package com.groid.cinematics.added.monsterexpansion.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;

public class BlindedEffect extends MobEffect {
   public BlindedEffect(MobEffectCategory category, int color) {
      super(category, color);
   }

   public void applyEffectTick(LivingEntity entity, int amplifier) {
      if (entity instanceof Mob mob) {
         if (mob.getTarget() != null) {
            mob.setTarget((LivingEntity)null);
         }
      }

   }

   public boolean isDurationEffectTick(int duration, int amplifier) {
      return true;
   }
}
