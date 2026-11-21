package com.groid.cinematics.added.specialmobs.entity.skeleton;

import com.groid.cinematics.added.specialmobs.bestiary.BestiaryInfo;
import com.groid.cinematics.added.specialmobs.bestiary.MobFamily;
import com.groid.cinematics.added.specialmobs.bestiary.SpecialMob;
import com.groid.cinematics.added.specialmobs.entity.MobHelper;
import com.groid.cinematics.added.specialmobs.util.References;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.monster.Stray;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;

@SpecialMob
public class StraySkeletonEntity extends _SpecialSkeletonEntity {
   @SpecialMob.SpeciesReference
   public static MobFamily.Species<StraySkeletonEntity> SPECIES;

   @SpecialMob.BestiaryInfoSupplier
   public static void getBestiaryInfo(BestiaryInfo.Builder bestiaryInfo) {
      bestiaryInfo.color(14543594).weight(BestiaryInfo.DefaultWeight.LOW).theme(BestiaryInfo.Theme.ICE).modBaseTexture("textures/entity/skeleton/base_stray.png").modOverlayTexture("textures/entity/skeleton/base_stray_overlay.png").addExperience(1);
   }

   @SpecialMob.AttributeSupplier
   public static AttributeSupplier.Builder createAttributes() {
      return Stray.createAttributes();
   }






   @SpecialMob.Factory
   public static EntityType.EntityFactory<StraySkeletonEntity> getVariantFactory() {
      return StraySkeletonEntity::new;
   }

   @SpecialMob.SpeciesSupplier
   public MobFamily.Species<? extends StraySkeletonEntity> getSpecies() {
      return SPECIES;
   }

   public StraySkeletonEntity(EntityType<? extends _SpecialSkeletonEntity> entityType, Level level) {
      super(entityType, level);
   }

   protected void onVariantAttack(LivingEntity target) {
      MobHelper.applyEffect(target, MobEffects.MOVEMENT_SLOWDOWN, 2.0F);
   }

   protected AbstractArrow getVariantArrow(AbstractArrow arrow, ItemStack arrowItem, float damageMulti) {
      return MobHelper.tipArrow(arrow, MobEffects.MOVEMENT_SLOWDOWN, 2.0F);
   }

   protected SoundEvent getAmbientSound() {
      return SoundEvents.STRAY_AMBIENT;
   }

   protected SoundEvent getHurtSound(DamageSource source) {
      return SoundEvents.STRAY_HURT;
   }

   protected SoundEvent getDeathSound() {
      return SoundEvents.STRAY_DEATH;
   }

   protected SoundEvent getStepSound() {
      return SoundEvents.STRAY_STEP;
   }
}
