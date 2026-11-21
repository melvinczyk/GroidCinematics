package com.groid.cinematics.added.unnamed.potion;

import java.util.ArrayList;
import java.util.List;
import com.groid.cinematics.added.unnamed.procedures.SnowmanActiveProcedure;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class SnowmanMobEffect extends MobEffect {
   public SnowmanMobEffect() {
      super(MobEffectCategory.HARMFUL, -4722697);
      this.addAttributeModifier(Attributes.MOVEMENT_SPEED, "b911c015-5a39-32fc-8369-6a8537dd35e1", -0.04D, Operation.ADDITION);
      this.addAttributeModifier(Attributes.ATTACK_SPEED, "393f9cb8-bbcf-3682-b55e-5432b5f43a83", -1.0D, Operation.ADDITION);
      this.addAttributeModifier(Attributes.KNOCKBACK_RESISTANCE, "fb0b5eeb-1752-3a19-aa92-1d1fe92133e5", -0.15D, Operation.ADDITION);
   }

   public List<ItemStack> getCurativeItems() {
      ArrayList<ItemStack> cures = new ArrayList();
      cures.add(new ItemStack(Items.MILK_BUCKET));
      cures.add(new ItemStack(Items.TOTEM_OF_UNDYING));
      cures.add(new ItemStack(Items.HONEY_BOTTLE));
      return cures;
   }

   public void applyEffectTick(LivingEntity entity, int amplifier) {
      SnowmanActiveProcedure.execute(entity.level(), entity.getX(), entity.getY(), entity.getZ(), entity);
   }

   public boolean isDurationEffectTick(int duration, int amplifier) {
      return true;
   }
}
