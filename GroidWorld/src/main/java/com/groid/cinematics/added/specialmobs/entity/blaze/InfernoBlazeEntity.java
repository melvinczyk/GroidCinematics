package com.groid.cinematics.added.specialmobs.entity.blaze;

import com.groid.cinematics.added.specialmobs.lib.Cfg.ConfigManager;
import com.groid.cinematics.added.specialmobs.bestiary.BestiaryInfo;
import com.groid.cinematics.added.specialmobs.bestiary.MobFamily;
import com.groid.cinematics.added.specialmobs.bestiary.SpecialMob;
import com.groid.cinematics.added.specialmobs.config.species.BlazeSpeciesConfig;
import com.groid.cinematics.added.specialmobs.config.species.SpeciesConfig;
import com.groid.cinematics.added.specialmobs.entity.MobHelper;
import com.groid.cinematics.added.specialmobs.util.References;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

@SpecialMob
public class InfernoBlazeEntity extends _SpecialBlazeEntity {
   @SpecialMob.SpeciesReference
   public static MobFamily.Species<InfernoBlazeEntity> SPECIES;

   @SpecialMob.BestiaryInfoSupplier
   public static void getBestiaryInfo(BestiaryInfo.Builder bestiaryInfo) {
      bestiaryInfo.color(15814400).uniqueTextureBaseOnly().addExperience(2).fireballAttack(3.0D, 80, 100, 20.0D).addToAttribute(Attributes.MAX_HEALTH, 10.0D);
   }

   @SpecialMob.ConfigSupplier
   public static SpeciesConfig createConfig(ConfigManager manager, MobFamily.Species<?> species) {
      return new BlazeSpeciesConfig(manager, species, 12, 2);
   }



   @SpecialMob.Factory
   public static EntityType.EntityFactory<InfernoBlazeEntity> getVariantFactory() {
      return InfernoBlazeEntity::new;
   }

   @SpecialMob.SpeciesSupplier
   public MobFamily.Species<? extends InfernoBlazeEntity> getSpecies() {
      return SPECIES;
   }

   public InfernoBlazeEntity(EntityType<? extends _SpecialBlazeEntity> entityType, Level level) {
      super(entityType, level);
   }

   protected void onVariantAttack(LivingEntity target) {
      MobHelper.causeLifeLoss(target, 2.0F);
   }
}
