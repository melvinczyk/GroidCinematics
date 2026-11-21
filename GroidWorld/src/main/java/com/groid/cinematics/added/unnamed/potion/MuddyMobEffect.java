package com.groid.cinematics.added.unnamed.potion;

import java.util.ArrayList;
import java.util.List;
import com.groid.cinematics.added.unnamed.procedures.MuddyActiveProcedure;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class MuddyMobEffect extends MobEffect {
   public MuddyMobEffect() {
      super(MobEffectCategory.HARMFUL, -10075863);
      this.addAttributeModifier(Attributes.MOVEMENT_SPEED, "7f1f66b2-5e9a-3adf-ad9d-917a7cef3c3d", -0.02D, Operation.ADDITION);
      this.addAttributeModifier(Attributes.ATTACK_SPEED, "8b594799-8074-3c06-9c51-69edfc7a6bb8", -1.25D, Operation.ADDITION);
   }

   public List<ItemStack> getCurativeItems() {
      ArrayList<ItemStack> cures = new ArrayList();
      cures.add(new ItemStack(Items.MILK_BUCKET));
      cures.add(new ItemStack(Items.TOTEM_OF_UNDYING));
      cures.add(new ItemStack(Items.HONEY_BOTTLE));
      return cures;
   }

   public void applyEffectTick(LivingEntity entity, int amplifier) {
      MuddyActiveProcedure.execute(entity.level(), entity.getX(), entity.getY(), entity.getZ(), entity);
   }

   public boolean isDurationEffectTick(int duration, int amplifier) {
      return true;
   }
}
