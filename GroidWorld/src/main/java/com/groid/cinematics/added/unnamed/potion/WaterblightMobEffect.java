package com.groid.cinematics.added.unnamed.potion;

import java.util.ArrayList;
import java.util.List;
import com.groid.cinematics.added.unnamed.procedures.WaterblightActiveProcedure;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class WaterblightMobEffect extends MobEffect {
   public WaterblightMobEffect() {
      super(MobEffectCategory.NEUTRAL, -12365195);
   }

   public List<ItemStack> getCurativeItems() {
      ArrayList<ItemStack> cures = new ArrayList();
      cures.add(new ItemStack(Items.TOTEM_OF_UNDYING));
      return cures;
   }

   public void applyEffectTick(LivingEntity entity, int amplifier) {
      WaterblightActiveProcedure.execute(entity);
   }

   public boolean isDurationEffectTick(int duration, int amplifier) {
      return true;
   }
}
