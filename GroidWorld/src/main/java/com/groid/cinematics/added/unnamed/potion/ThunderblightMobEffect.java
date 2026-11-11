package com.groid.cinematics.added.unnamed.potion;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class ThunderblightMobEffect extends MobEffect {
   public ThunderblightMobEffect() {
      super(MobEffectCategory.HARMFUL, -256);
      this.addAttributeModifier(Attributes.ARMOR, "38c5a5c4-3cea-393a-a2d5-95cb556ad783", -10.0D, Operation.ADDITION);
      this.addAttributeModifier(Attributes.KNOCKBACK_RESISTANCE, "e7379e4c-dc14-324b-8eb6-adde1fdb5f93", -0.15D, Operation.ADDITION);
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
