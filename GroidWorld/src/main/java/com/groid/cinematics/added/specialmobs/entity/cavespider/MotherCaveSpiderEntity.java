package com.groid.cinematics.added.specialmobs.entity.cavespider;

import com.groid.cinematics.added.specialmobs.lib.Cfg.ConfigManager;
import com.groid.cinematics.added.specialmobs.lib.NBTHelper;
import com.groid.cinematics.added.specialmobs.bestiary.BestiaryInfo;
import com.groid.cinematics.added.specialmobs.bestiary.MobFamily;
import com.groid.cinematics.added.specialmobs.bestiary.SpecialMob;
import com.groid.cinematics.added.specialmobs.config.species.MotherSpiderSpeciesConfig;
import com.groid.cinematics.added.specialmobs.config.species.SpeciesConfig;
import com.groid.cinematics.added.specialmobs.util.References;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraftforge.event.ForgeEventFactory;

@SpecialMob
public class MotherCaveSpiderEntity extends _SpecialCaveSpiderEntity {
   @SpecialMob.SpeciesReference
   public static MobFamily.Species<MotherCaveSpiderEntity> SPECIES;
   private int babies = this.getConfig().MOTHER.babies.next(this.random);
   private int extraBabies = this.getConfig().MOTHER.extraBabies.next(this.random);

   @SpecialMob.BestiaryInfoSupplier
   public static void getBestiaryInfo(BestiaryInfo.Builder bestiaryInfo) {
      bestiaryInfo.color(11731123).uniqueTextureWithEyes().size(0.8F, 0.9F, 0.6F).addExperience(1).regen(30).addToAttribute(Attributes.MAX_HEALTH, 16.0D).addToAttribute(Attributes.ARMOR, 6.0D).addToAttribute(Attributes.ATTACK_DAMAGE, 3.0D).addToRangedDamage(1.5D);
   }

   @SpecialMob.ConfigSupplier
   public static SpeciesConfig createConfig(ConfigManager manager, MobFamily.Species<?> species) {
      return new MotherSpiderSpeciesConfig(manager, species, 0.05D, 2, 4, 2, 4);
   }

   public MotherSpiderSpeciesConfig getConfig() {
      return (MotherSpiderSpeciesConfig)this.getSpecies().config;
   }



   @SpecialMob.Factory
   public static EntityType.EntityFactory<MotherCaveSpiderEntity> getVariantFactory() {
      return MotherCaveSpiderEntity::new;
   }

   @SpecialMob.SpeciesSupplier
   public MobFamily.Species<? extends MotherCaveSpiderEntity> getSpecies() {
      return SPECIES;
   }

   public MotherCaveSpiderEntity(EntityType<? extends _SpecialCaveSpiderEntity> entityType, Level level) {
      super(entityType, level);
   }

   public boolean hurt(DamageSource source, float amount) {
      if (super.hurt(source, amount)) {
         if (this.extraBabies > 0 && amount > 1.0F && this.level() instanceof ServerLevelAccessor && this.random.nextFloat() < 0.33F) {
            --this.extraBabies;
            this.spawnBaby(0.66F, (SpawnGroupData)null);
            this.spawnAnim();
            this.playSound(SoundEvents.EGG_THROW, 1.0F, 2.0F / (this.random.nextFloat() * 0.4F + 0.8F));
         }

         return true;
      } else {
         return false;
      }
   }

   public void remove(Entity.RemovalReason removalReason) {
      if (this.isDeadOrDying() && !this.isRemoved() && this.level() instanceof ServerLevelAccessor) {
         int babiesToSpawn = this.babies + this.extraBabies;
         SpawnGroupData groupData = null;

         for(int i = 0; i < babiesToSpawn; ++i) {
            groupData = this.spawnBaby(0.33F, groupData);
         }

         this.spawnAnim();
         this.playSound(SoundEvents.EGG_THROW, 1.0F, 2.0F / (this.random.nextFloat() * 0.4F + 0.8F));
      }

      super.remove(removalReason);
   }

   @Nullable
   private SpawnGroupData spawnBaby(float speed, @Nullable SpawnGroupData groupData) {
      BabyCaveSpiderEntity baby = (BabyCaveSpiderEntity)((EntityType)BabyCaveSpiderEntity.SPECIES.entityType.get()).create(this.level());
      if (baby == null) {
         return groupData;
      } else {
         baby.copyPosition(this);
         baby.yHeadRot = this.getYRot();
         baby.yBodyRot = this.getYRot();
         groupData = ForgeEventFactory.onFinalizeSpawn(baby, (ServerLevelAccessor)this.level(), this.level().getCurrentDifficultyAt(this.blockPosition()), MobSpawnType.MOB_SUMMONED, groupData, (CompoundTag)null);
         baby.setTarget(this.getTarget());
         baby.setDeltaMovement((this.random.nextDouble() - 0.5D) * (double)speed, 0.2D + 0.5D * this.random.nextDouble(), (this.random.nextDouble() - 0.5D) * (double)speed);
         baby.setOnGround(false);
         this.level().addFreshEntity(baby);
         return groupData;
      }
   }

   public void addVariantSaveData(CompoundTag saveTag) {
      saveTag.putByte("Babies", (byte)this.babies);
      saveTag.putByte("ExtraBabies", (byte)this.extraBabies);
   }

   public void readVariantSaveData(CompoundTag saveTag) {
      if (NBTHelper.containsNumber(saveTag, "Babies")) {
         this.babies = saveTag.getByte("Babies");
      }

      if (NBTHelper.containsNumber(saveTag, "ExtraBabies")) {
         this.extraBabies = saveTag.getByte("ExtraBabies");
      }

   }
}
