package com.groid.cinematics.added.monsterexpansion.effect;

import net.minecraft.core.particles.ParticleType;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import com.groid.cinematics.added.monsterexpansion.particles.ModParticles;
import com.groid.cinematics.added.monsterexpansion.particles.options.ColorParticleOptions;

public class FlareveinEffect extends MobEffect {
   public FlareveinEffect(MobEffectCategory category, int color) {
      super(category, color);
   }

   public void applyEffectTick(LivingEntity entity, int amplifier) {
      if (!entity.level().isClientSide()) {
         int tickDelay = 40 >> amplifier;
         if (tickDelay > 0 && entity.tickCount % tickDelay == 0) {
            entity.hurt(entity.damageSources().onFire(), 1.0F);
         }
      } else {
         RandomSource random = entity.getRandom();
         ColorParticleOptions options = new ColorParticleOptions((ParticleType)ModParticles.SMOKE.get(), 0.2F, 0.2F, 0.2F, 0.25F, -1);

         for(int i = 0; i < 2; ++i) {
            double x = entity.getX() + (random.nextDouble() - 0.5D) * (double)entity.getBbWidth();
            double y = entity.getY() + random.nextDouble() * (double)entity.getBbHeight();
            double z = entity.getZ() + (random.nextDouble() - 0.5D) * (double)entity.getBbWidth();
            entity.level().addParticle(options, x, y, z, 0.0D, 0.05D, 0.0D);
         }
      }

      super.applyEffectTick(entity, amplifier);
   }

   public boolean isDurationEffectTick(int duration, int amplifier) {
      return true;
   }
}
