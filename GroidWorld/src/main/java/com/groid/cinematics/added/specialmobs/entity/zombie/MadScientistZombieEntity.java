package com.groid.cinematics.added.specialmobs.entity.zombie;

import com.groid.cinematics.added.specialmobs.lib.Cfg.ConfigManager;
import com.groid.cinematics.added.specialmobs.lib.NBTHelper;
import com.groid.cinematics.added.specialmobs.bestiary.BestiaryInfo;
import com.groid.cinematics.added.specialmobs.bestiary.MobFamily;
import com.groid.cinematics.added.specialmobs.bestiary.SpecialMob;
import com.groid.cinematics.added.specialmobs.config.species.MadScientistZombieSpeciesConfig;
import com.groid.cinematics.added.specialmobs.config.species.SpeciesConfig;
import com.groid.cinematics.added.specialmobs.core.register.SMItems;
import com.groid.cinematics.added.specialmobs.entity.MobHelper;
import com.groid.cinematics.added.specialmobs.entity.ai.AIHelper;
import com.groid.cinematics.added.specialmobs.entity.ai.IAmmoUser;
import com.groid.cinematics.added.specialmobs.entity.ai.goal.ChargeCreeperGoal;
import com.groid.cinematics.added.specialmobs.util.References;
import java.util.function.BiPredicate;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;

@SpecialMob
public class MadScientistZombieEntity extends _SpecialZombieEntity implements IAmmoUser {
   @SpecialMob.SpeciesReference
   public static MobFamily.Species<MadScientistZombieEntity> SPECIES;
   private static final BiPredicate<MadScientistZombieEntity, ? super Creeper> CHARGE_CREEPER_TARGET = (madman, creeper) -> creeper.isAlive() && !creeper.isPowered() && madman.getSensing().hasLineOfSight(creeper);
   private int chargeCount = this.getConfig().MAD_SCIENTIST.chargeCount.next(this.random);

   @SpecialMob.BestiaryInfoSupplier
   public static void getBestiaryInfo(BestiaryInfo.Builder bestiaryInfo) {
      bestiaryInfo.color(14603462).weight(BestiaryInfo.DefaultWeight.LOW).theme(BestiaryInfo.Theme.STORM).uniqueTextureBaseOnly().addExperience(2).disableRangedAttack();
   }

   @SpecialMob.ConfigSupplier
   public static SpeciesConfig createConfig(ConfigManager manager, MobFamily.Species<?> species) {
      return new MadScientistZombieSpeciesConfig(manager, species, 0.0D, 0.0D, 1, 3);
   }

   public MadScientistZombieSpeciesConfig getConfig() {
      return (MadScientistZombieSpeciesConfig)this.getSpecies().config;
   }



   @SpecialMob.Factory
   public static EntityType.EntityFactory<MadScientistZombieEntity> getVariantFactory() {
      return MadScientistZombieEntity::new;
   }

   @SpecialMob.SpeciesSupplier
   public MobFamily.Species<? extends MadScientistZombieEntity> getSpecies() {
      return SPECIES;
   }

   public MadScientistZombieEntity(EntityType<? extends _SpecialZombieEntity> entityType, Level level) {
      super(entityType, level);
   }

   protected void registerVariantGoals() {
      AIHelper.insertGoal(this.goalSelector, 2, new ChargeCreeperGoal(this, 1.25D, 20.0D, CHARGE_CREEPER_TARGET));
   }

   protected int getVariantAttackPriority() {
      return super.getVariantAttackPriority() + 1;
   }

   public void finalizeVariantSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, @Nullable MobSpawnType spawnType, @Nullable SpawnGroupData groupData) {
      this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack((ItemLike)SMItems.SYRINGE.get()));
      this.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
   }

   protected void onVariantAttack(LivingEntity target) {
      if (this.hasAmmo()) {
         MobHelper.applyEffect(target, MobEffects.POISON);
      }

   }

   public void aiStep() {
      super.aiStep();
      if (this.chargeCount <= 0 && this.getItemBySlot(EquipmentSlot.MAINHAND).getItem() == SMItems.SYRINGE.get()) {
         this.broadcastBreakEvent(EquipmentSlot.MAINHAND);
         this.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
      }

   }

   public boolean hasAmmo() {
      return this.chargeCount > 0;
   }

   public void consumeAmmo() {
      --this.chargeCount;
   }

   public void addVariantSaveData(CompoundTag saveTag) {
      saveTag.putByte("Ammo", (byte)this.chargeCount);
   }

   public void readVariantSaveData(CompoundTag saveTag) {
      if (NBTHelper.containsString(saveTag, "Ammo")) {
         this.chargeCount = saveTag.getByte("Ammo");
      }

   }
}
