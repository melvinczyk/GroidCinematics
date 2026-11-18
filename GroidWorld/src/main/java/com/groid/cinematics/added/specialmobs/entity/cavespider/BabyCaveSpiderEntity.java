package com.groid.cinematics.added.specialmobs.entity.cavespider;

import com.groid.cinematics.added.specialmobs.bestiary.BestiaryInfo;
import com.groid.cinematics.added.specialmobs.bestiary.MobFamily;
import com.groid.cinematics.added.specialmobs.bestiary.SpecialMob;
import com.groid.cinematics.added.specialmobs.util.References;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

@SpecialMob
public class BabyCaveSpiderEntity extends _SpecialCaveSpiderEntity {
   @SpecialMob.SpeciesReference
   public static MobFamily.Species<BabyCaveSpiderEntity> SPECIES;

   @SpecialMob.BestiaryInfoSupplier
   public static void getBestiaryInfo(BestiaryInfo.Builder bestiaryInfo) {
      bestiaryInfo.color(16761035).weight(BestiaryInfo.DefaultWeight.DISABLED).modBaseTexture("textures/entity/cave_spider/base_cave_spider.png").modEyesTexture("textures/entity/cave_spider/base_cave_spider_eyes.png").size(0.4F, 0.6F, 0.4F).experience(1).disableRangedAttack().multiplyAttribute(Attributes.MAX_HEALTH, 0.33D).addToAttribute(Attributes.ATTACK_DAMAGE, -1.0D).multiplyAttribute(Attributes.MOVEMENT_SPEED, 1.3D);
   }



   @SpecialMob.Factory
   public static EntityType.EntityFactory<BabyCaveSpiderEntity> getVariantFactory() {
      return BabyCaveSpiderEntity::new;
   }

   @SpecialMob.SpeciesSupplier
   public MobFamily.Species<? extends BabyCaveSpiderEntity> getSpecies() {
      return SPECIES;
   }

   public BabyCaveSpiderEntity(EntityType<? extends _SpecialCaveSpiderEntity> entityType, Level level) {
      super(entityType, level);
   }

   protected float getStandingEyeHeight(Pose pose, EntityDimensions size) {
      return super.getStandingEyeHeight(pose, size) * 0.8F;
   }
}
