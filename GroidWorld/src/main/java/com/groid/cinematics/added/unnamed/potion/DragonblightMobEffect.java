package com.groid.cinematics.added.unnamed.potion;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class DragonblightMobEffect extends MobEffect {
   public DragonblightMobEffect() {
      super(MobEffectCategory.HARMFUL, -12960578);
      this.addAttributeModifier(Attributes.ATTACK_DAMAGE, "622da77b-9f05-36ad-bbd6-364444ba58aa", -1.45D, Operation.ADDITION);
      this.addAttributeModifier(Attributes.MAX_HEALTH, "7945f735-5eb0-3582-aa71-4f81184c4a22", -4.0D, Operation.ADDITION);
   }

   public List<ItemStack> getCurativeItems() {
      ArrayList<ItemStack> cures = new ArrayList();
      cures.add(new ItemStack(Items.TOTEM_OF_UNDYING));
      return cures;
   }

   public boolean isDurationEffectTick(int duration, int amplifier) {
      return true;
   }
}
