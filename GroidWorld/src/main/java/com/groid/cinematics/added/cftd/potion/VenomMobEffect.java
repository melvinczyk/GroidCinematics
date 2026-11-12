package com.groid.cinematics.added.cftd.potion;

import java.util.ArrayList;
import java.util.List;
import com.groid.cinematics.added.cftd.procedures.VenomPriNalozhieniiEffiektaProcedure;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeMap;

public class VenomMobEffect extends MobEffect {
   public VenomMobEffect() {
      super(MobEffectCategory.BENEFICIAL, -16773603);
   }

   public List getCurativeItems() {
      return new ArrayList();
   }

   public void addAttributeModifiers(LivingEntity entity, AttributeMap attributeMap, int amplifier) {
      super.addAttributeModifiers(entity, attributeMap, amplifier);
      VenomPriNalozhieniiEffiektaProcedure.execute(entity);
   }

   public boolean isDurationEffectTick(int duration, int amplifier) {
      return true;
   }
}
