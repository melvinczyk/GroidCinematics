package com.groid.cinematics.added.m3h.potion;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

public class GuardCrushMobEffect extends MobEffect {
   public GuardCrushMobEffect() {
      super(MobEffectCategory.HARMFUL, -12632257);
   }

   public List getCurativeItems() {
      return new ArrayList();
   }

   public boolean isDurationEffectTick(int duration, int amplifier) {
      return true;
   }
}
