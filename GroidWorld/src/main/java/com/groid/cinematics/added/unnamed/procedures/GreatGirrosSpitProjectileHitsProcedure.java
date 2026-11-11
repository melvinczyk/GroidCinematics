package com.groid.cinematics.added.unnamed.procedures;

import com.groid.cinematics.added.unnamed.UmMobEffects;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

public class GreatGirrosSpitProjectileHitsProcedure {
   public static void execute(Entity entity) {
      if (entity != null) {
         if (entity instanceof LivingEntity) {
            LivingEntity _entity = (LivingEntity)entity;
            if (!_entity.level().isClientSide()) {
               _entity.addEffect(new MobEffectInstance((MobEffect)UmMobEffects.PARALYSIS.get(), 60, 0));
            }
         }

      }
   }
}
