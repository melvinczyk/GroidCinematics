package com.groid.cinematics.added.specialmobs.entity.spider;

import com.groid.cinematics.added.specialmobs.bestiary.BestiaryInfo;
import com.groid.cinematics.added.specialmobs.bestiary.MobFamily;
import com.groid.cinematics.added.specialmobs.bestiary.SpecialMob;
import com.groid.cinematics.added.specialmobs.entity.ai.goal.SpecialLeapAtTargetGoal;
import com.groid.cinematics.added.specialmobs.util.References;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

@SpecialMob
public class FlyingSpiderEntity extends _SpecialSpiderEntity {
   @SpecialMob.SpeciesReference
   public static MobFamily.Species<FlyingSpiderEntity> SPECIES;

   @SpecialMob.BestiaryInfoSupplier
   public static void getBestiaryInfo(BestiaryInfo.Builder bestiaryInfo) {
      bestiaryInfo.color(6523058).theme(BestiaryInfo.Theme.MOUNTAIN).uniqueTextureWithEyes().addExperience(2).fallImmune().disableRangedAttack().multiplyAttribute(Attributes.MOVEMENT_SPEED, 1.2D);
   }



   @SpecialMob.Factory
   public static EntityType.EntityFactory<FlyingSpiderEntity> getVariantFactory() {
      return FlyingSpiderEntity::new;
   }

   @SpecialMob.SpeciesSupplier
   public MobFamily.Species<? extends FlyingSpiderEntity> getSpecies() {
      return SPECIES;
   }

   public FlyingSpiderEntity(EntityType<? extends _SpecialSpiderEntity> entityType, Level level) {
      super(entityType, level);
   }

   protected void registerVariantGoals() {
      this.goalSelector.addGoal(3, new SpecialLeapAtTargetGoal(this, 10, 6.0F, 12.0F, 2.0F, 2.0F));
   }
}
