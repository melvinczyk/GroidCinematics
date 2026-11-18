package com.groid.cinematics.added.specialmobs.entity.spider;

import com.groid.cinematics.added.specialmobs.bestiary.BestiaryInfo;
import com.groid.cinematics.added.specialmobs.bestiary.MobFamily;
import com.groid.cinematics.added.specialmobs.bestiary.SpecialMob;
import com.groid.cinematics.added.specialmobs.entity.MobHelper;
import com.groid.cinematics.added.specialmobs.util.References;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

@SpecialMob
public class PaleSpiderEntity extends _SpecialSpiderEntity {
   @SpecialMob.SpeciesReference
   public static MobFamily.Species<PaleSpiderEntity> SPECIES;

   @SpecialMob.BestiaryInfoSupplier
   public static void getBestiaryInfo(BestiaryInfo.Builder bestiaryInfo) {
      bestiaryInfo.color(14603462).theme(BestiaryInfo.Theme.ICE).uniqueTextureWithEyes().addExperience(1).effectImmune(MobEffects.WEAKNESS).addToAttribute(Attributes.ARMOR, 15.0D);
   }



   @SpecialMob.Factory
   public static EntityType.EntityFactory<PaleSpiderEntity> getVariantFactory() {
      return PaleSpiderEntity::new;
   }

   @SpecialMob.SpeciesSupplier
   public MobFamily.Species<? extends PaleSpiderEntity> getSpecies() {
      return SPECIES;
   }

   public PaleSpiderEntity(EntityType<? extends _SpecialSpiderEntity> entityType, Level level) {
      super(entityType, level);
   }

   protected int getVariantSpitColor() {
      return MobEffects.WEAKNESS.getColor();
   }

   protected void onVariantAttack(LivingEntity target) {
      MobHelper.applyEffect(target, MobEffects.WEAKNESS);
      MobHelper.applyEffect(target, MobEffects.DIG_SLOWDOWN, 3);
   }
}
