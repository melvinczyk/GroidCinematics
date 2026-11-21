package com.groid.cinematics.added.unnamed.potion;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.item.ItemStack;

public class TemperStateMobEffect extends MobEffect {
   public TemperStateMobEffect() {
      super(MobEffectCategory.BENEFICIAL, -5623589);
      this.addAttributeModifier(Attributes.MAX_HEALTH, "7ca63932-5401-3559-a629-da891a88d265", 10.0D, Operation.ADDITION);
      this.addAttributeModifier(Attributes.ARMOR, "a115b7d2-9b18-3b4d-9985-ec95b432def6", 10.0D, Operation.ADDITION);
      this.addAttributeModifier(Attributes.ATTACK_DAMAGE, "a2e4d621-d1b5-356c-905b-dc82c5b6b864", 2.0D, Operation.ADDITION);
      this.addAttributeModifier(Attributes.KNOCKBACK_RESISTANCE, "45908bde-ad7b-3160-9b44-b7655303b042", 0.01D, Operation.ADDITION);
   }

   public List<ItemStack> getCurativeItems() {
      return new ArrayList();
   }

   public boolean isDurationEffectTick(int duration, int amplifier) {
      return true;
   }
}
