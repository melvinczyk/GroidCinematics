package com.groid.cinematics.added.legend.effect;

import com.groid.cinematics.added.legend.event.Scorch;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.level.Level;

public class ScorchMobEffect extends MobEffect {
   private static final int TICKS_PER_DAMAGE = 20;
   private static final float DAMAGE = 1.0F;

   public ScorchMobEffect() {
      super(MobEffectCategory.HARMFUL, 16738842);
      this.addAttributeModifier(Attributes.ARMOR, "5c1e7a2b-3f4d-4b8e-9a61-0b1ac0c4e5d7", -0.2D, Operation.MULTIPLY_TOTAL);
   }

   public boolean isDurationEffectTick(int duration, int amplifier) {
      return true;
   }

   public void applyEffectTick(LivingEntity entity, int amplifier) {
      Level var4 = entity.level();
      if (var4 instanceof ServerLevel level) {
         if (entity.tickCount % 3 == 0) {
            level.sendParticles(ParticleTypes.FALLING_LAVA, entity.getX(), entity.getY() + (double)entity.getBbHeight() * 0.6D, entity.getZ(), 1, (double)entity.getBbWidth() * 0.4D, (double)entity.getBbHeight() * 0.3D, (double)entity.getBbWidth() * 0.4D, 0.0D);
         }

         if (entity.tickCount % 6 == 0) {
            level.sendParticles(ParticleTypes.SMOKE, entity.getX(), entity.getY() + (double)entity.getBbHeight() * 0.7D, entity.getZ(), 2, (double)entity.getBbWidth() * 0.4D, (double)entity.getBbHeight() * 0.3D, (double)entity.getBbWidth() * 0.4D, 0.01D);
         }

         if (entity.tickCount % 20 == 0) {
            entity.hurt(Scorch.source(level), 1.0F * (float)(amplifier + 1));
         }

      }
   }
}
