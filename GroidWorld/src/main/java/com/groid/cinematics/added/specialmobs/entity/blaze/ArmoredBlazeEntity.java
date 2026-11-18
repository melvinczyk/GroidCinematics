package com.groid.cinematics.added.specialmobs.entity.blaze;

import com.groid.cinematics.added.specialmobs.core.register.SMTags;
import com.groid.cinematics.added.specialmobs.lib.Cfg.ConfigManager;
import com.groid.cinematics.added.specialmobs.lib.NBTHelper;
import com.groid.cinematics.added.specialmobs.bestiary.BestiaryInfo;
import com.groid.cinematics.added.specialmobs.bestiary.MobFamily;
import com.groid.cinematics.added.specialmobs.bestiary.SpecialMob;
import com.groid.cinematics.added.specialmobs.config.species.ArmoredBlazeSpeciesConfig;
import com.groid.cinematics.added.specialmobs.config.species.SpeciesConfig;
import com.groid.cinematics.added.specialmobs.util.References;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

public class ArmoredBlazeEntity extends _SpecialBlazeEntity {
   @SpecialMob.SpeciesReference
   public static MobFamily.Species<ArmoredBlazeEntity> SPECIES;
   public static final EntityDataAccessor<Integer> ARMOR_LEVEL = SynchedEntityData.defineId(ArmoredBlazeEntity.class, EntityDataSerializers.INT);

   @SpecialMob.BestiaryInfoSupplier
   public static void getBestiaryInfo(BestiaryInfo.Builder bestiaryInfo) {
      bestiaryInfo.color(15066597).weight(BestiaryInfo.DefaultWeight.LOW).uniqueTextureBaseOnly().addExperience(4).fireballAttack(0.0D, 80, 120, 40.0D).addToAttribute(Attributes.MAX_HEALTH, 15.0D);
   }

   @SpecialMob.ConfigSupplier
   public static SpeciesConfig createConfig(ConfigManager manager, MobFamily.Species<?> species) {
      return new ArmoredBlazeSpeciesConfig(manager, species, 5, 10, 5, 7);
   }



   @SpecialMob.Factory
   public static EntityType.EntityFactory<ArmoredBlazeEntity> getVariantFactory() {
      return ArmoredBlazeEntity::new;
   }

   @SpecialMob.SpeciesSupplier
   public MobFamily.Species<? extends ArmoredBlazeEntity> getSpecies() {
      return SPECIES;
   }

   public ArmoredBlazeEntity(EntityType<? extends _SpecialBlazeEntity> entityType, Level level) {
      super(entityType, level);
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(ARMOR_LEVEL, this.getConfig().ARMORED.armor.next(this.random));
   }

   public ArmoredBlazeSpeciesConfig getConfig() {
      return (ArmoredBlazeSpeciesConfig)this.getSpecies().config;
   }

   public boolean hasArmor() {
      return this.entityData.get(ARMOR_LEVEL) > 0;
   }

   public boolean hurt(DamageSource source, float amount) {
      if (this.entityData.get(ARMOR_LEVEL) > 0) {
         if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return super.hurt(source, amount);
         } else {
            if (!source.is(SMTags.DamageTypes.IS_MAGIC) && !source.is(DamageTypeTags.IS_PROJECTILE) && amount >= 2.0F) {
               int newArmorLevel = this.entityData.get(ARMOR_LEVEL) - 1;
               this.entityData.set(ARMOR_LEVEL, newArmorLevel);
               if (newArmorLevel <= 0) {
                  if (!this.level().isClientSide) {
                     ((ServerLevel)this.level()).sendParticles(new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Items.IRON_HELMET)), this.getX() + 0.5D, this.getY() + 0.5D, this.getZ() + 0.5D, 5, 0.0D, 0.0D, 0.0D, 0.2D);
                     this.playSound(SoundEvents.ITEM_BREAK);
                  }
               } else {
                  this.playSound(SoundEvents.ANVIL_PLACE, 0.8F, 0.8F + this.level().random.nextFloat() * 0.4F);
               }
            }

            Entity attacker = source.getDirectEntity();
            if (attacker instanceof LivingEntity) {
               LivingEntity livingEntity = (LivingEntity)attacker;
               livingEntity.knockback(0.5D, this.getX() - attacker.getX(), this.getZ() - attacker.getZ());
            }

            return false;
         }
      } else {
         return super.hurt(source, amount);
      }
   }

   public void addVariantSaveData(CompoundTag saveTag) {
      saveTag.putInt("Ammo", this.entityData.get(ARMOR_LEVEL));
   }

   public void readVariantSaveData(CompoundTag saveTag) {
      if (NBTHelper.containsNumber(saveTag, "Ammo")) {
         this.entityData.set(ARMOR_LEVEL, saveTag.getInt("Ammo"));
      }

   }
}
