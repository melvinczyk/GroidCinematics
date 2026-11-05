package com.groid.cinematics.added.monsterexpansion.entity.util;

import net.minecraft.world.item.ItemStack;

public class DamageTypes {
   public DamageTypes() {
   }

   public static enum AilmentType {
      POISON,
      PARALYSIS,
      SLEEP,
      BLAST;

      private AilmentType() {
      }
   }

   public static enum ElementType {
      NONE,
      ICE,
      FIRE;

      private ElementType() {
      }
   }

   public interface IAilmentWeapon {
      DamageTypes.AilmentType getAilmentType(ItemStack var1);

      float getAilmentBuildup(ItemStack var1);
   }

   public interface IElementalWeapon {
      DamageTypes.ElementType getElementType(ItemStack var1);

      float getElementalDamage(ItemStack var1);
   }

   public interface IWeaponType {
      DamageTypes.WeaponType getWeaponType(ItemStack var1);
   }

   public static enum WeaponType {
      SLASHING,
      BLUNT,
      PIERCING;

      private WeaponType() {
      }
   }
}
