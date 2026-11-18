package com.groid.cinematics.added.specialmobs.entity.witherskeleton;

import com.groid.cinematics.added.specialmobs.lib.Cfg.ConfigManager;
import com.groid.cinematics.added.specialmobs.bestiary.BestiaryInfo;
import com.groid.cinematics.added.specialmobs.bestiary.MobFamily;
import com.groid.cinematics.added.specialmobs.bestiary.SpecialMob;
import com.groid.cinematics.added.specialmobs.config.species.SkeletonSpeciesConfig;
import com.groid.cinematics.added.specialmobs.config.species.SpeciesConfig;
import com.groid.cinematics.added.specialmobs.util.References;
import javax.annotation.Nullable;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;

@SpecialMob
public class KnightWitherSkeletonEntity extends _SpecialWitherSkeletonEntity {
   @SpecialMob.SpeciesReference
   public static MobFamily.Species<KnightWitherSkeletonEntity> SPECIES;

   @SpecialMob.BestiaryInfoSupplier
   public static void getBestiaryInfo(BestiaryInfo.Builder bestiaryInfo) {
      bestiaryInfo.color(14540253).modBaseTexture("textures/entity/wither_skeleton/base_wither_skeleton.png").addExperience(2).multiplyRangedSpread(1.2D).addToAttribute(Attributes.MAX_HEALTH, 10.0D).addToAttribute(Attributes.ARMOR, 10.0D).addToAttribute(Attributes.ATTACK_DAMAGE, 4.0D).addToRangedDamage(4.0D).multiplyAttribute(Attributes.MOVEMENT_SPEED, 0.8D);
   }

   @SpecialMob.ConfigSupplier
   public static SpeciesConfig createConfig(ConfigManager manager, MobFamily.Species<?> species) {
      return new SkeletonSpeciesConfig(manager, species, 0.05D, 1.0D);
   }



   @SpecialMob.Factory
   public static EntityType.EntityFactory<KnightWitherSkeletonEntity> getVariantFactory() {
      return KnightWitherSkeletonEntity::new;
   }

   @SpecialMob.SpeciesSupplier
   public MobFamily.Species<? extends KnightWitherSkeletonEntity> getSpecies() {
      return SPECIES;
   }

   public KnightWitherSkeletonEntity(EntityType<? extends _SpecialWitherSkeletonEntity> entityType, Level level) {
      super(entityType, level);
   }

   public void finalizeVariantSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, @Nullable MobSpawnType spawnType, @Nullable SpawnGroupData groupData) {
      if (this.getItemBySlot(EquipmentSlot.MAINHAND).getItem() == Items.STONE_SWORD) {
         this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_SWORD));
      }

      this.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.CHAINMAIL_HELMET));
      this.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.CHAINMAIL_CHESTPLATE));
      this.setItemSlot(EquipmentSlot.LEGS, new ItemStack(Items.CHAINMAIL_LEGGINGS));
      this.setItemSlot(EquipmentSlot.FEET, new ItemStack(Items.CHAINMAIL_BOOTS));
   }
}
