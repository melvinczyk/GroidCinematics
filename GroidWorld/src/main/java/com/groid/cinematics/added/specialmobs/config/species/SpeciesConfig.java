package com.groid.cinematics.added.specialmobs.config.species;

import com.groid.cinematics.added.specialmobs.bestiary.BestiaryInfo;
import com.groid.cinematics.added.specialmobs.bestiary.MobFamily;
import com.groid.cinematics.added.specialmobs.lib.Cfg.AttributeList;
import com.groid.cinematics.added.specialmobs.lib.Cfg.BooleanField;
import com.groid.cinematics.added.specialmobs.lib.Cfg.ConfigManager;
import com.groid.cinematics.added.specialmobs.lib.Cfg.DoubleField;
import com.groid.cinematics.added.specialmobs.lib.Cfg.IntField;
import com.groid.cinematics.added.specialmobs.lib.Cfg.RegistryEntryList;
import com.groid.cinematics.added.specialmobs.lib.Cfg.Value;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.level.block.Block;

/** GROID: a species' config: its bestiary info's values, fixed (no natural spawn chance: nothing spawns these naturally). */
public class SpeciesConfig {
   public final SpeciesConfig.General GENERAL;

   public SpeciesConfig(ConfigManager manager, MobFamily.Species<?> species) {
      this.GENERAL = new SpeciesConfig.General(species.bestiaryInfo);
   }

   public static class General {
      public final DoubleField randomScaling = new DoubleField(-1.0D);
      public final AttributeList attributeChanges;
      public final IntField experience;
      public final IntField healTime;
      public final DoubleField fallDamageMultiplier;
      public final BooleanField isImmuneToFire;
      public final BooleanField isImmuneToBurning;
      public final BooleanField canBreatheInWater;
      public final BooleanField ignoreWaterPush;
      public final BooleanField isDamagedByWater;
      public final BooleanField allowLeashing;
      public final BooleanField ignorePressurePlates;
      public final Value<RegistryEntryList<Block>> immuneToStickyBlocks;
      public final Value<RegistryEntryList<MobEffect>> immuneToPotions;
      public final DoubleField rangedAttackDamage;
      public final DoubleField rangedAttackSpread;
      public final DoubleField rangedWalkSpeed;
      public final IntField rangedAttackCooldown;
      public final IntField rangedAttackMaxCooldown;
      public final DoubleField rangedAttackMaxRange;

      General(BestiaryInfo info) {
         this.attributeChanges = info.defaultAttributes;
         this.experience = new IntField(info.experience);
         this.healTime = new IntField(info.healTime);
         this.fallDamageMultiplier = new DoubleField(info.fallDamageMultiplier);
         this.isImmuneToFire = new BooleanField(info.isImmuneToFire);
         this.isImmuneToBurning = new BooleanField(info.isImmuneToBurning);
         this.canBreatheInWater = new BooleanField(info.canBreatheInWater);
         this.ignoreWaterPush = new BooleanField(info.ignoreWaterPush);
         this.isDamagedByWater = new BooleanField(info.isDamagedByWater);
         this.allowLeashing = new BooleanField(info.allowLeashing);
         this.ignorePressurePlates = new BooleanField(info.ignorePressurePlates);
         this.immuneToStickyBlocks = new Value<>(info.immuneToStickyBlocks);
         this.immuneToPotions = new Value<>(info.immuneToPotions);
         // a stat the species does not have stays null, as in the original (SpecialMobData reads null as -1)
         this.rangedAttackDamage = info.rangedAttackDamage < 0.0D ? null : new DoubleField(info.rangedAttackDamage);
         this.rangedAttackSpread = info.rangedAttackSpread < 0.0D ? null : new DoubleField(info.rangedAttackSpread);
         this.rangedWalkSpeed = info.rangedWalkSpeed < 0.0D ? null : new DoubleField(info.rangedWalkSpeed);
         this.rangedAttackCooldown = info.rangedAttackCooldown < 0 ? null : new IntField(info.rangedAttackCooldown);
         this.rangedAttackMaxCooldown = info.rangedAttackMaxCooldown < 0 ? null : new IntField(info.rangedAttackMaxCooldown);
         this.rangedAttackMaxRange = info.rangedAttackMaxRange < 0.0D ? null : new DoubleField(info.rangedAttackMaxRange);
      }
   }
}
