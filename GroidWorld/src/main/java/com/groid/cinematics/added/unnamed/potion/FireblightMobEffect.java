package com.groid.cinematics.added.unnamed.potion;

import java.util.ArrayList;
import java.util.List;
import com.groid.cinematics.added.unnamed.procedures.FireblightActiveProcedure;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class FireblightMobEffect extends MobEffect {
   public FireblightMobEffect() {
      super(MobEffectCategory.HARMFUL, -2471926);
   }

   public List<ItemStack> getCurativeItems() {
      ArrayList<ItemStack> cures = new ArrayList();
      cures.add(new ItemStack(Items.TOTEM_OF_UNDYING));
      return cures;
   }

   public void applyEffectTick(LivingEntity entity, int amplifier) {
      FireblightActiveProcedure.execute(entity);
   }

   public boolean isDurationEffectTick(int duration, int amplifier) {
      return true;
   }
}
