package com.groid.cinematics.added.specialmobs.entity.creeper;

import com.groid.cinematics.added.specialmobs.lib.Cfg.ConfigManager;
import com.groid.cinematics.added.specialmobs.lib.NBTHelper;
import com.groid.cinematics.added.specialmobs.bestiary.BestiaryInfo;
import com.groid.cinematics.added.specialmobs.bestiary.MobFamily;
import com.groid.cinematics.added.specialmobs.bestiary.SpecialMob;
import com.groid.cinematics.added.specialmobs.config.species.SpeciesConfig;
import com.groid.cinematics.added.specialmobs.config.species.SplittingCreeperSpeciesConfig;
import com.groid.cinematics.added.specialmobs.util.ExplosionHelper;
import com.groid.cinematics.added.specialmobs.util.References;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraftforge.event.ForgeEventFactory;

@SpecialMob
public class SplittingCreeperEntity extends _SpecialCreeperEntity {
   @SpecialMob.SpeciesReference
   public static MobFamily.Species<SplittingCreeperEntity> SPECIES;
   private int extraBabies = this.getConfig().SPLITTING.extraBabies.next(this.random);

   @SpecialMob.BestiaryInfoSupplier
   public static void getBestiaryInfo(BestiaryInfo.Builder bestiaryInfo) {
      bestiaryInfo.color(6266146).weight(BestiaryInfo.DefaultWeight.LOW).uniqueTextureWithEyes().size(1.2F, 0.7F, 1.99F).addExperience(2).addToAttribute(Attributes.MAX_HEALTH, 20.0D);
   }

   @SpecialMob.ConfigSupplier
   public static SpeciesConfig createConfig(ConfigManager manager, MobFamily.Species<?> species) {
      return new SplittingCreeperSpeciesConfig(manager, species, false, false, true, 1, 3);
   }

   public SplittingCreeperSpeciesConfig getConfig() {
      return (SplittingCreeperSpeciesConfig)this.getSpecies().config;
   }



   @SpecialMob.Factory
   public static EntityType.EntityFactory<SplittingCreeperEntity> getVariantFactory() {
      return SplittingCreeperEntity::new;
   }

   @SpecialMob.SpeciesSupplier
   public MobFamily.Species<? extends SplittingCreeperEntity> getSpecies() {
      return SPECIES;
   }

   public SplittingCreeperEntity(EntityType<? extends _SpecialCreeperEntity> entityType, Level level) {
      super(entityType, level);
   }

   protected void makeVariantExplosion(float explosionPower) {
      ExplosionHelper.explode(this, explosionPower, false, false);
      if (this.level() instanceof ServerLevelAccessor) {
         int babiesToSpawn = this.extraBabies + (int)(explosionPower * explosionPower) / 2;
         SpawnGroupData groupData = null;

         for(int i = 0; i < babiesToSpawn; ++i) {
            groupData = this.spawnBaby(explosionPower / 3.0F, groupData);
         }

         this.spawnAnim();
         this.playSound(SoundEvents.EGG_THROW, 1.0F, 2.0F / (this.random.nextFloat() * 0.4F + 0.8F));
      }
   }

   @Nullable
   private SpawnGroupData spawnBaby(float speed, @Nullable SpawnGroupData groupData) {
      MiniCreeperEntity baby = (MiniCreeperEntity)((EntityType)MiniCreeperEntity.SPECIES.entityType.get()).create(this.level());
      if (baby == null) {
         return groupData;
      } else {
         baby.copyPosition(this);
         baby.yHeadRot = this.getYRot();
         baby.yBodyRot = this.getYRot();
         groupData = ForgeEventFactory.onFinalizeSpawn(baby, (ServerLevelAccessor)this.level(), this.level().getCurrentDifficultyAt(this.blockPosition()), MobSpawnType.MOB_SUMMONED, groupData, (CompoundTag)null);
         baby.copyChargedState(this);
         baby.setTarget(this.getTarget());
         baby.setDeltaMovement((this.random.nextDouble() - 0.5D) * (double)speed, 0.3D + 0.3D * this.random.nextDouble(), (this.random.nextDouble() - 0.5D) * (double)speed);
         baby.setOnGround(false);
         this.level().addFreshEntity(baby);
         return groupData;
      }
   }

   public void addVariantSaveData(CompoundTag saveTag) {
      saveTag.putByte("ExtraBabies", (byte)this.extraBabies);
   }

   public void readVariantSaveData(CompoundTag saveTag) {
      if (NBTHelper.containsNumber(saveTag, "ExtraBabies")) {
         this.extraBabies = saveTag.getByte("ExtraBabies");
      }

   }
}
