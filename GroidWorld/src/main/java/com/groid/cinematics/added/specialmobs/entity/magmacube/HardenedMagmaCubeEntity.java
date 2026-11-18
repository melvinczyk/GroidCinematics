package com.groid.cinematics.added.specialmobs.entity.magmacube;

import com.groid.cinematics.added.specialmobs.bestiary.BestiaryInfo;
import com.groid.cinematics.added.specialmobs.bestiary.MobFamily;
import com.groid.cinematics.added.specialmobs.bestiary.SpecialMob;
import com.groid.cinematics.added.specialmobs.entity.MobHelper;
import com.groid.cinematics.added.specialmobs.entity.ai.goal.SpecialLeapAtTargetGoal;
import com.groid.cinematics.added.specialmobs.util.References;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

@SpecialMob
public class HardenedMagmaCubeEntity extends _SpecialMagmaCubeEntity {
   @SpecialMob.SpeciesReference
   public static MobFamily.Species<HardenedMagmaCubeEntity> SPECIES;

   @SpecialMob.BestiaryInfoSupplier
   public static void getBestiaryInfo(BestiaryInfo.Builder bestiaryInfo) {
      bestiaryInfo.color(14644857).weight(BestiaryInfo.DefaultWeight.LOW).uniqueTextureBaseOnly().size(1.5F, 3.06F, 3.06F).addExperience(2).addToAttribute(Attributes.MAX_HEALTH, 8.0D).addToAttribute(Attributes.ARMOR, 16.0D).addToAttribute(Attributes.ATTACK_DAMAGE, 1.0D);
   }



   @SpecialMob.Factory
   public static EntityType.EntityFactory<HardenedMagmaCubeEntity> getVariantFactory() {
      return HardenedMagmaCubeEntity::new;
   }

   @SpecialMob.SpeciesSupplier
   public MobFamily.Species<? extends HardenedMagmaCubeEntity> getSpecies() {
      return SPECIES;
   }

   public HardenedMagmaCubeEntity(EntityType<? extends _SpecialMagmaCubeEntity> entityType, Level level) {
      super(entityType, level);
   }

   protected void registerVariantGoals() {
      this.goalSelector.addGoal(0, new SpecialLeapAtTargetGoal(this, 5, 0.0F, 5.0F, 1.16F, 1.0F));
   }

   protected void onVariantAttack(LivingEntity target) {
      MobHelper.knockback(this, 0.2D, target, (float)this.getSize(), 0.5F, 0.5D);
   }
}
