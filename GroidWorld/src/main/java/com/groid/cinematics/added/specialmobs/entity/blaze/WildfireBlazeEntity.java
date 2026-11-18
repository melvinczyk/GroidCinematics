package com.groid.cinematics.added.specialmobs.entity.blaze;

import com.groid.cinematics.added.specialmobs.lib.Cfg.ConfigManager;
import com.groid.cinematics.added.specialmobs.lib.LevelEventHelper;
import com.groid.cinematics.added.specialmobs.lib.NBTHelper;
import com.groid.cinematics.added.specialmobs.bestiary.BestiaryInfo;
import com.groid.cinematics.added.specialmobs.bestiary.MobFamily;
import com.groid.cinematics.added.specialmobs.bestiary.SpecialMob;
import com.groid.cinematics.added.specialmobs.config.species.SpeciesConfig;
import com.groid.cinematics.added.specialmobs.config.species.WildfireBlazeSpeciesConfig;
import com.groid.cinematics.added.specialmobs.util.References;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraftforge.event.ForgeEventFactory;

@SpecialMob
public class WildfireBlazeEntity extends _SpecialBlazeEntity {
   @SpecialMob.SpeciesReference
   public static MobFamily.Species<WildfireBlazeEntity> SPECIES;
   private int babies = this.getConfig().WILDFIRE.babies.next(this.random);
   private int summons = this.getConfig().WILDFIRE.summons.next(this.random);

   @SpecialMob.BestiaryInfoSupplier
   public static void getBestiaryInfo(BestiaryInfo.Builder bestiaryInfo) {
      bestiaryInfo.color(16051762).uniqueTextureBaseOnly().size(1.5F, 0.9F, 2.7F).addExperience(2).regen(40).fireballAttack(0.1D, 30, 50, 20.0D).addToAttribute(Attributes.MAX_HEALTH, 20.0D);
   }

   @SpecialMob.ConfigSupplier
   public static SpeciesConfig createConfig(ConfigManager manager, MobFamily.Species<?> species) {
      return new WildfireBlazeSpeciesConfig(manager, species, 1, 0, 3, 6, 4, 10);
   }



   @SpecialMob.Factory
   public static EntityType.EntityFactory<WildfireBlazeEntity> getVariantFactory() {
      return WildfireBlazeEntity::new;
   }

   @SpecialMob.SpeciesSupplier
   public MobFamily.Species<? extends WildfireBlazeEntity> getSpecies() {
      return SPECIES;
   }

   public WildfireBlazeEntity(EntityType<? extends _SpecialBlazeEntity> entityType, Level level) {
      super(entityType, level);
   }

   public WildfireBlazeSpeciesConfig getConfig() {
      return (WildfireBlazeSpeciesConfig)this.getSpecies().config;
   }

   protected void onVariantAttack(LivingEntity target) {
      target.setSecondsOnFire(8);
   }

   public void performRangedAttack(LivingEntity target, float damageMulti) {
      if (!this.level().isClientSide() && this.summons > 0 && this.random.nextInt(2) == 0) {
         --this.summons;
         double vX = target.getX() - this.getX();
         double vZ = target.getZ() - this.getZ();
         double vH = Math.sqrt(vX * vX + vZ * vZ);
         this.spawnBaby(vX / vH * 0.8D + this.getDeltaMovement().x * 0.2D, vZ / vH * 0.8D + this.getDeltaMovement().z * 0.2D, (SpawnGroupData)null);
         this.spawnAnim();
         LevelEventHelper.BLAZE_SHOOT.play(this);
      } else {
         super.performRangedAttack(target, damageMulti);
      }

   }

   public void remove(Entity.RemovalReason removalReason) {
      if (this.isDeadOrDying() && !this.isRemoved() && this.level() instanceof ServerLevelAccessor) {
         SpawnGroupData groupData = null;

         for(int i = 0; i < this.babies; ++i) {
            groupData = this.spawnBaby((this.random.nextDouble() - 0.5D) * 0.3D, (this.random.nextDouble() - 0.5D) * 0.3D, groupData);
         }

         this.spawnAnim();
         LevelEventHelper.BLAZE_SHOOT.play(this);
      }

      super.remove(removalReason);
   }

   @Nullable
   private SpawnGroupData spawnBaby(double vX, double vZ, @Nullable SpawnGroupData groupData) {
      CinderBlazeEntity baby = (CinderBlazeEntity)((EntityType)CinderBlazeEntity.SPECIES.entityType.get()).create(this.level());
      if (baby == null) {
         return groupData;
      } else {
         baby.copyPosition(this);
         baby.yHeadRot = this.getYRot();
         baby.yBodyRot = this.getYRot();
         groupData = ForgeEventFactory.onFinalizeSpawn(baby, (ServerLevelAccessor)this.level(), this.level().getCurrentDifficultyAt(this.blockPosition()), MobSpawnType.MOB_SUMMONED, groupData, (CompoundTag)null);
         baby.setTarget(this.getTarget());
         baby.setDeltaMovement(vX, 0.0D, vZ);
         baby.setOnGround(false);
         this.level().addFreshEntity(baby);
         return groupData;
      }
   }

   public void addVariantSaveData(CompoundTag saveTag) {
      saveTag.putByte("Babies", (byte)this.babies);
      saveTag.putByte("Summons", (byte)this.summons);
   }

   public void readVariantSaveData(CompoundTag saveTag) {
      if (NBTHelper.containsNumber(saveTag, "Babies")) {
         this.babies = saveTag.getByte("Babies");
      }

      if (NBTHelper.containsNumber(saveTag, "Summons")) {
         this.summons = saveTag.getByte("Summons");
      }

   }
}
