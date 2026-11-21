package com.groid.cinematics.added.legend.effect;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

public class SoulBurnMobEffect extends MobEffect {
   private static final int[] TICKS_PER_DAMAGE = new int[]{40, 25, 15};

   public SoulBurnMobEffect() {
      super(MobEffectCategory.HARMFUL, 3526872);
   }

   public boolean isDurationEffectTick(int duration, int amplifier) {
      return true;
   }

   public void applyEffectTick(LivingEntity entity, int amplifier) {
      Level _pm1 = entity.level();
      if (_pm1 instanceof ServerLevel level) {
         if (entity.tickCount % 4 == 0) {
            level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, entity.getX(), entity.getY() + (double)entity.getBbHeight() * 0.5D, entity.getZ(), 1 + amplifier, (double)entity.getBbWidth() * 0.5D, (double)entity.getBbHeight() * 0.35D, (double)entity.getBbWidth() * 0.5D, 0.01D);
         }

         int interval = TICKS_PER_DAMAGE[Math.min(amplifier, TICKS_PER_DAMAGE.length - 1)];
         if (entity.tickCount % interval == 0 && entity.getHealth() > 1.0F) {
            entity.hurt(entity.damageSources().magic(), 1.0F);
         }

      }
   }
}
