package com.groid.cinematics.added.specialmobs.entity.spider;

import com.groid.cinematics.added.specialmobs.bestiary.BestiaryInfo;
import com.groid.cinematics.added.specialmobs.bestiary.MobFamily;
import com.groid.cinematics.added.specialmobs.bestiary.SpecialMob;
import com.groid.cinematics.added.specialmobs.util.References;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

@SpecialMob
public class BabySpiderEntity extends _SpecialSpiderEntity {
   @SpecialMob.SpeciesReference
   public static MobFamily.Species<BabySpiderEntity> SPECIES;

   @SpecialMob.BestiaryInfoSupplier
   public static void getBestiaryInfo(BestiaryInfo.Builder bestiaryInfo) {
      bestiaryInfo.color(16761035).weight(BestiaryInfo.DefaultWeight.DISABLED).modBaseTexture("textures/entity/spider/base_spider.png").modEyesTexture("textures/entity/spider/base_spider_eyes.png").size(0.4F, 0.6F, 0.4F).experience(1).disableRangedAttack().multiplyAttribute(Attributes.MAX_HEALTH, 0.25D).addToAttribute(Attributes.ATTACK_DAMAGE, -1.0D).multiplyAttribute(Attributes.MOVEMENT_SPEED, 1.3D);
   }



   @SpecialMob.Factory
   public static EntityType.EntityFactory<BabySpiderEntity> getVariantFactory() {
      return BabySpiderEntity::new;
   }

   @SpecialMob.SpeciesSupplier
   public MobFamily.Species<? extends BabySpiderEntity> getSpecies() {
      return SPECIES;
   }

   public BabySpiderEntity(EntityType<? extends _SpecialSpiderEntity> entityType, Level level) {
      super(entityType, level);
   }
}
