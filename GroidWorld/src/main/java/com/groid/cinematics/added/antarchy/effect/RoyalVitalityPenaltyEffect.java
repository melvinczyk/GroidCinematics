package com.groid.cinematics.added.antarchy.effect;

import java.nio.charset.StandardCharsets;
import java.util.UUID;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;

public final class RoyalVitalityPenaltyEffect extends MobEffect {
   public static final ResourceLocation MODIFIER_ID = com.groid.cinematics.added.antarchy.AntarchyPort.id("royal_vitality_penalty");
   private static final UUID MODIFIER_UUID = UUID.nameUUIDFromBytes(MODIFIER_ID.toString().getBytes(StandardCharsets.UTF_8));

   public RoyalVitalityPenaltyEffect() {
      super(MobEffectCategory.HARMFUL, 14198059);
   }

   public void addAttributeModifiers(LivingEntity entity, AttributeMap attributeMap, int amplifier) {
      AttributeInstance maxHealth = attributeMap.getInstance(Attributes.MAX_HEALTH);
      if (maxHealth != null) {
         maxHealth.removeModifier(MODIFIER_UUID);
         maxHealth.addTransientModifier(new AttributeModifier(MODIFIER_UUID, MODIFIER_ID.toString(), -0.5D, Operation.MULTIPLY_TOTAL));
         if (entity.getHealth() > entity.getMaxHealth()) {
            entity.setHealth(entity.getMaxHealth());
         }

      }
   }

   public void removeAttributeModifiers(LivingEntity entity, AttributeMap attributeMap, int amplifier) {
      AttributeInstance maxHealth = attributeMap.getInstance(Attributes.MAX_HEALTH);
      if (maxHealth != null) {
         maxHealth.removeModifier(MODIFIER_UUID);
      }
   }
}
