package com.groid.cinematics.added.specialmobs.entity.cavespider;

import com.groid.cinematics.added.specialmobs.lib.Cfg.ConfigManager;
import com.groid.cinematics.added.specialmobs.lib.NBTHelper;
import com.groid.cinematics.added.specialmobs.bestiary.BestiaryInfo;
import com.groid.cinematics.added.specialmobs.bestiary.MobFamily;
import com.groid.cinematics.added.specialmobs.bestiary.SpecialMob;
import com.groid.cinematics.added.specialmobs.config.species.SpeciesConfig;
import com.groid.cinematics.added.specialmobs.config.species.WebSpiderSpeciesConfig;
import com.groid.cinematics.added.specialmobs.entity.MobHelper;
import com.groid.cinematics.added.specialmobs.util.References;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

@SpecialMob
public class WebCaveSpiderEntity extends _SpecialCaveSpiderEntity {
   @SpecialMob.SpeciesReference
   public static MobFamily.Species<WebCaveSpiderEntity> SPECIES;
   private int webCount = this.getConfig().WEB.webCount.next(this.random);

   @SpecialMob.BestiaryInfoSupplier
   public static void getBestiaryInfo(BestiaryInfo.Builder bestiaryInfo) {
      bestiaryInfo.color(15198183).weight(BestiaryInfo.DefaultWeight.LOW).theme(BestiaryInfo.Theme.FOREST).uniqueTextureWithEyes().addExperience(2).spitAttackMultiplied(0.1D, 1.0D, 2.0F, 1.0D).addToAttribute(Attributes.MAX_HEALTH, 4.0D).multiplyAttribute(Attributes.MOVEMENT_SPEED, 1.2D);
   }

   @SpecialMob.ConfigSupplier
   public static SpeciesConfig createConfig(ConfigManager manager, MobFamily.Species<?> species) {
      return new WebSpiderSpeciesConfig(manager, species, 0.01D, 2, 6);
   }

   public WebSpiderSpeciesConfig getConfig() {
      return (WebSpiderSpeciesConfig)this.getSpecies().config;
   }



   @SpecialMob.Factory
   public static EntityType.EntityFactory<WebCaveSpiderEntity> getVariantFactory() {
      return WebCaveSpiderEntity::new;
   }

   @SpecialMob.SpeciesSupplier
   public MobFamily.Species<? extends WebCaveSpiderEntity> getSpecies() {
      return SPECIES;
   }

   public WebCaveSpiderEntity(EntityType<? extends _SpecialCaveSpiderEntity> entityType, Level level) {
      super(entityType, level);
   }

   protected int getVariantSpitColor() {
      return 16777215;
   }

   protected void onVariantAttack(LivingEntity target) {
      if (!this.level().isClientSide() && this.webCount > 0 && !(target instanceof Spider)) {
         BlockPos pos = target.blockPosition();
         if (!this.tryPlaceWeb(pos) && target.getBbHeight() > 1.0F) {
            this.tryPlaceWeb(pos.above());
         }
      }

   }

   protected void dropCustomDeathLoot(DamageSource source, int looting, boolean killedByPlayer) {
      super.dropCustomDeathLoot(source, looting, killedByPlayer);
      this.tryPlaceWeb(this.blockPosition());
   }

   private boolean tryPlaceWeb(BlockPos pos) {
      if (this.level().getBlockState(pos).canBeReplaced() && MobHelper.placeBlock(this, pos, Blocks.COBWEB.defaultBlockState())) {
         --this.webCount;
         return true;
      } else {
         return false;
      }
   }

   public void addVariantSaveData(CompoundTag saveTag) {
      saveTag.putByte("Ammo", (byte)this.webCount);
   }

   public void readVariantSaveData(CompoundTag saveTag) {
      if (NBTHelper.containsNumber(saveTag, "Ammo")) {
         this.webCount = saveTag.getByte("Ammo");
      }

   }
}
