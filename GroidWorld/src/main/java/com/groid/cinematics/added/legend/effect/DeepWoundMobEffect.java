package com.groid.cinematics.added.legend.effect;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.item.ItemStack;

public class DeepWoundMobEffect extends MobEffect {
   public DeepWoundMobEffect() {
      super(MobEffectCategory.HARMFUL, 9048096);
   }

   public List<ItemStack> getCurativeItems() {
      return new ArrayList();
   }
}
