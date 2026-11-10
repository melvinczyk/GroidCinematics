package com.groid.cinematics.added.soulslike.cinder;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;

public final class CinderGreatswordItem extends SwordItem {
   private static final float ATTACK_SPEED = -2.4F;
   private final boolean firelink;

   public CinderGreatswordItem(boolean firelink) {
      super(Tiers.NETHERITE, 4, -2.4F, (new Item.Properties()).fireResistant());
      this.firelink = firelink;
   }

   public int getMaxDamage(ItemStack stack) {
      return (this.firelink ? CinderConfig.FIRELINK_DURABILITY : CinderConfig.FARRON_DURABILITY).get();
   }

   public Multimap<Attribute, AttributeModifier> getAttributeModifiers(EquipmentSlot slot, ItemStack stack) {
      if (slot != EquipmentSlot.MAINHAND) {
         return super.getAttributeModifiers(slot, stack);
      } else {
         double damage = (this.firelink ? CinderConfig.FIRELINK_DAMAGE : CinderConfig.FARRON_DAMAGE).get();
         return ImmutableMultimap.<Attribute, AttributeModifier>builder().put(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_UUID, "Weapon modifier", damage - 1.0D, Operation.ADDITION)).put(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_UUID, "Weapon modifier", (double)-2.4F, Operation.ADDITION)).build();
      }
   }

   public Component getName(ItemStack stack) {
      return Component.translatable(this.getDescriptionId(stack)).withStyle(this.firelink ? ChatFormatting.YELLOW : ChatFormatting.DARK_GRAY);
   }
}
