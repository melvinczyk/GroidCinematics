package com.groid.cinematics.added.unnamed.potion;

import java.util.ArrayList;
import java.util.List;
import com.groid.cinematics.added.unnamed.procedures.ParalysisParticlesProcedure;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.common.ForgeMod;

public class ParalysisMobEffect extends MobEffect {
   public ParalysisMobEffect() {
      super(MobEffectCategory.HARMFUL, -142773);
      this.addAttributeModifier(Attributes.MOVEMENT_SPEED, "260e8172-4da2-3777-82a2-395195fefbb2", -0.45D, Operation.ADDITION);
      this.addAttributeModifier((Attribute)ForgeMod.STEP_HEIGHT_ADDITION.get(), "ac24cb96-2d59-3a4b-ab42-5d9cdf3041c7", -0.085D, Operation.ADDITION);
   }

   public List<ItemStack> getCurativeItems() {
      ArrayList<ItemStack> cures = new ArrayList();
      cures.add(new ItemStack(Items.TOTEM_OF_UNDYING));
      return cures;
   }

   public void applyEffectTick(LivingEntity entity, int amplifier) {
      ParalysisParticlesProcedure.execute(entity.level(), entity.getX(), entity.getY(), entity.getZ(), entity);
   }

   public boolean isDurationEffectTick(int duration, int amplifier) {
      return true;
   }
}
