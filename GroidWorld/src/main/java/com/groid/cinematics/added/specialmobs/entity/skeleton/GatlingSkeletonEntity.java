package com.groid.cinematics.added.specialmobs.entity.skeleton;

import com.groid.cinematics.added.specialmobs.lib.Cfg.ConfigManager;
import com.groid.cinematics.added.specialmobs.bestiary.BestiaryInfo;
import com.groid.cinematics.added.specialmobs.bestiary.MobFamily;
import com.groid.cinematics.added.specialmobs.bestiary.SpecialMob;
import com.groid.cinematics.added.specialmobs.config.species.SkeletonSpeciesConfig;
import com.groid.cinematics.added.specialmobs.config.species.SpeciesConfig;
import com.groid.cinematics.added.specialmobs.util.References;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

@SpecialMob
public class GatlingSkeletonEntity extends _SpecialSkeletonEntity {
   @SpecialMob.SpeciesReference
   public static MobFamily.Species<GatlingSkeletonEntity> SPECIES;

   @SpecialMob.BestiaryInfoSupplier
   public static void getBestiaryInfo(BestiaryInfo.Builder bestiaryInfo) {
      bestiaryInfo.color(16776971).modBaseTexture("textures/entity/skeleton/base_skeleton.png").uniqueOverlayTexture().addExperience(2).multiplyRangedSpread(2.0D).multiplyRangedWalkSpeed(0.3D).rangedCooldown(1).addToAttribute(Attributes.MAX_HEALTH, 10.0D).addToAttribute(Attributes.ATTACK_DAMAGE, 2.0D);
   }

   @SpecialMob.ConfigSupplier
   public static SpeciesConfig createConfig(ConfigManager manager, MobFamily.Species<?> species) {
      return new SkeletonSpeciesConfig(manager, species, 1.0D, 0.05D);
   }



   @SpecialMob.Factory
   public static EntityType.EntityFactory<GatlingSkeletonEntity> getVariantFactory() {
      return GatlingSkeletonEntity::new;
   }

   @SpecialMob.SpeciesSupplier
   public MobFamily.Species<? extends GatlingSkeletonEntity> getSpecies() {
      return SPECIES;
   }

   public GatlingSkeletonEntity(EntityType<? extends _SpecialSkeletonEntity> entityType, Level level) {
      super(entityType, level);
   }
}
