package com.groid.cinematics.added.antarchy.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;

public final class ParalyzedMobEffect extends MobEffect {
   public ParalyzedMobEffect() {
      super(MobEffectCategory.HARMFUL, 8421504);
   }

   public void applyEffectTick(LivingEntity entity, int amplifier) {
      if (!entity.level().isClientSide()) {
         entity.setDeltaMovement(Vec3.ZERO);
         entity.hasImpulse = true;
         entity.stopUsingItem();
         entity.setSprinting(false);
         entity.setYRot(entity.yRotO);
         entity.setXRot(entity.xRotO);
         entity.yHeadRot = entity.yHeadRotO;
         entity.yBodyRot = entity.yBodyRotO;
         if (entity instanceof Mob) {
            Mob mob = (Mob)entity;
            mob.getNavigation().stop();
         }
      }

   }

   public boolean isDurationEffectTick(int duration, int amplifier) {
      return true;
   }
}
