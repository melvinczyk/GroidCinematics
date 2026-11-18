package com.groid.cinematics.added.specialmobs.entity.silverfish;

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
public class BlindingSilverfishEntity extends _SpecialSilverfishEntity {
   @SpecialMob.SpeciesReference
   public static MobFamily.Species<BlindingSilverfishEntity> SPECIES;

   @SpecialMob.BestiaryInfoSupplier
   public static void getBestiaryInfo(BestiaryInfo.Builder bestiaryInfo) {
      bestiaryInfo.color(0).theme(BestiaryInfo.Theme.FOREST).uniqueTextureBaseOnly().addExperience(1);
   }



   @SpecialMob.Factory
   public static EntityType.EntityFactory<BlindingSilverfishEntity> getVariantFactory() {
      return BlindingSilverfishEntity::new;
   }

   @SpecialMob.SpeciesSupplier
   public MobFamily.Species<? extends BlindingSilverfishEntity> getSpecies() {
      return SPECIES;
   }

   public BlindingSilverfishEntity(EntityType<? extends _SpecialSilverfishEntity> entityType, Level level) {
      super(entityType, level);
   }

   protected int getVariantSpitColor() {
      return MobEffects.BLINDNESS.getColor();
   }

   protected void onVariantAttack(LivingEntity target) {
      MobHelper.applyEffect(target, MobEffects.BLINDNESS);
      MobHelper.removeNightVision(target);
   }
}
