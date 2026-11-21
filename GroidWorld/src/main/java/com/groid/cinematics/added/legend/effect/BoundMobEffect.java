package com.groid.cinematics.added.legend.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public class BoundMobEffect extends MobEffect {
   public BoundMobEffect() {
      super(MobEffectCategory.HARMFUL, 9180180);
   }

   public boolean isDurationEffectTick(int duration, int amplifier) {
      return true;
   }

   public void applyEffectTick(LivingEntity entity, int amplifier) {
      if (entity instanceof Player) {
         Vec3 motion = entity.getDeltaMovement();
         entity.setDeltaMovement(0.0D, motion.y, 0.0D);
         entity.hurtMarked = true;
      }
   }
}
