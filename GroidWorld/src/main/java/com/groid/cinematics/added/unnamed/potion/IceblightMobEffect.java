package com.groid.cinematics.added.unnamed.potion;

import java.util.ArrayList;
import java.util.List;
import com.groid.cinematics.added.unnamed.procedures.IceblightActiveProcedure;
import com.groid.cinematics.added.unnamed.procedures.IceblightEffectEndsProcedure;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class IceblightMobEffect extends MobEffect {
   public IceblightMobEffect() {
      super(MobEffectCategory.NEUTRAL, -9372929);
   }

   public List<ItemStack> getCurativeItems() {
      ArrayList<ItemStack> cures = new ArrayList();
      cures.add(new ItemStack(Items.TOTEM_OF_UNDYING));
      return cures;
   }

   public void applyEffectTick(LivingEntity entity, int amplifier) {
      IceblightActiveProcedure.execute(entity);
   }

   public void removeAttributeModifiers(LivingEntity entity, AttributeMap attributeMap, int amplifier) {
      super.removeAttributeModifiers(entity, attributeMap, amplifier);
      IceblightEffectEndsProcedure.execute(entity);
   }

   public boolean isDurationEffectTick(int duration, int amplifier) {
      return true;
   }
}
