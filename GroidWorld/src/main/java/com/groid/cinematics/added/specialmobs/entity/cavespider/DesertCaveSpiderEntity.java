package com.groid.cinematics.added.specialmobs.entity.cavespider;

import com.groid.cinematics.added.specialmobs.core.register.SMEffects;
import com.groid.cinematics.added.specialmobs.bestiary.BestiaryInfo;
import com.groid.cinematics.added.specialmobs.bestiary.MobFamily;
import com.groid.cinematics.added.specialmobs.bestiary.SpecialMob;
import com.groid.cinematics.added.specialmobs.config.Config;
import com.groid.cinematics.added.specialmobs.entity.MobHelper;
import com.groid.cinematics.added.specialmobs.util.References;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

@SpecialMob
public class DesertCaveSpiderEntity extends _SpecialCaveSpiderEntity {
   @SpecialMob.SpeciesReference
   public static MobFamily.Species<DesertCaveSpiderEntity> SPECIES;

   @SpecialMob.BestiaryInfoSupplier
   public static void getBestiaryInfo(BestiaryInfo.Builder bestiaryInfo) {
      bestiaryInfo.color(15130028).theme(BestiaryInfo.Theme.DESERT).uniqueTextureWithEyes().size(0.6F, 0.7F, 0.5F).addExperience(2).effectImmune(MobEffects.MOVEMENT_SLOWDOWN, SMEffects.VULNERABILITY).addToAttribute(Attributes.MAX_HEALTH, 4.0D);
   }



   @SpecialMob.Factory
   public static EntityType.EntityFactory<DesertCaveSpiderEntity> getVariantFactory() {
      return DesertCaveSpiderEntity::new;
   }

   @SpecialMob.SpeciesSupplier
   public MobFamily.Species<? extends DesertCaveSpiderEntity> getSpecies() {
      return SPECIES;
   }

   public DesertCaveSpiderEntity(EntityType<? extends _SpecialCaveSpiderEntity> entityType, Level level) {
      super(entityType, level);
   }

   protected int getVariantSpitColor() {
      return MobEffects.BLINDNESS.getColor();
   }

   protected void onVariantAttack(LivingEntity target) {
      if (Config.MAIN.GENERAL.enableNausea.get()) {
         MobHelper.applyEffect(target, MobEffects.CONFUSION);
      }

      MobHelper.applyEffect(target, MobEffects.BLINDNESS);
      MobHelper.removeNightVision(target);
      MobHelper.applyEffect(target, MobEffects.MOVEMENT_SLOWDOWN, 2);
      MobHelper.applyEffect(target, (MobEffect)SMEffects.VULNERABILITY.get());
   }
}
