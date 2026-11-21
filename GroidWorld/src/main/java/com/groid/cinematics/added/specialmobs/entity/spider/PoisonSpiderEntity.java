package com.groid.cinematics.added.specialmobs.entity.spider;

import com.groid.cinematics.added.specialmobs.bestiary.BestiaryInfo;
import com.groid.cinematics.added.specialmobs.bestiary.MobFamily;
import com.groid.cinematics.added.specialmobs.bestiary.SpecialMob;
import com.groid.cinematics.added.specialmobs.entity.MobHelper;
import com.groid.cinematics.added.specialmobs.util.References;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

@SpecialMob
public class PoisonSpiderEntity extends _SpecialSpiderEntity {
   @SpecialMob.SpeciesReference
   public static MobFamily.Species<PoisonSpiderEntity> SPECIES;

   @SpecialMob.BestiaryInfoSupplier
   public static void getBestiaryInfo(BestiaryInfo.Builder bestiaryInfo) {
      bestiaryInfo.color(803406).theme(BestiaryInfo.Theme.FOREST).modBaseTexture("textures/entity/cave_spider/base_cave_spider.png").modEyesTexture("textures/entity/cave_spider/base_cave_spider_eyes.png").addExperience(1);
   }



   @SpecialMob.Factory
   public static EntityType.EntityFactory<PoisonSpiderEntity> getVariantFactory() {
      return PoisonSpiderEntity::new;
   }

   @SpecialMob.SpeciesSupplier
   public MobFamily.Species<? extends PoisonSpiderEntity> getSpecies() {
      return SPECIES;
   }

   public PoisonSpiderEntity(EntityType<? extends _SpecialSpiderEntity> entityType, Level level) {
      super(entityType, level);
   }

   protected void onVariantAttack(LivingEntity target) {
      MobHelper.applyEffect(target, MobEffects.POISON);
   }
}
