package com.groid.cinematics.added.specialmobs.entity.enderman;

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
public class BlindingEndermanEntity extends _SpecialEndermanEntity {
   @SpecialMob.SpeciesReference
   public static MobFamily.Species<BlindingEndermanEntity> SPECIES;

   @SpecialMob.BestiaryInfoSupplier
   public static void getBestiaryInfo(BestiaryInfo.Builder bestiaryInfo) {
      bestiaryInfo.color(16777215).theme(BestiaryInfo.Theme.FOREST).uniqueTextureWithEyes().addExperience(1).effectImmune(MobEffects.BLINDNESS);
   }



   @SpecialMob.Factory
   public static EntityType.EntityFactory<BlindingEndermanEntity> getVariantFactory() {
      return BlindingEndermanEntity::new;
   }

   @SpecialMob.SpeciesSupplier
   public MobFamily.Species<? extends BlindingEndermanEntity> getSpecies() {
      return SPECIES;
   }

   public BlindingEndermanEntity(EntityType<? extends _SpecialEndermanEntity> entityType, Level level) {
      super(entityType, level);
   }

   public void aiStep() {
      super.aiStep();
      LivingEntity target = this.getTarget();
      if (target != null && this.distanceToSqr(target) < 100.0D) {
         MobHelper.applyDurationEffect(target, MobEffects.BLINDNESS, 50);
         MobHelper.removeNightVision(target);
      }

   }
}
