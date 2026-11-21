package com.groid.cinematics.added.specialmobs.entity.zombie;

import com.groid.cinematics.added.specialmobs.bestiary.BestiaryInfo;
import com.groid.cinematics.added.specialmobs.bestiary.MobFamily;
import com.groid.cinematics.added.specialmobs.bestiary.SpecialMob;
import com.groid.cinematics.added.specialmobs.util.References;
import java.util.List;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

@SpecialMob
public class FireZombieEntity extends _SpecialZombieEntity {
   @SpecialMob.SpeciesReference
   public static MobFamily.Species<FireZombieEntity> SPECIES;

   @SpecialMob.BestiaryInfoSupplier
   public static void getBestiaryInfo(BestiaryInfo.Builder bestiaryInfo) {
      bestiaryInfo.color(14424576).theme(BestiaryInfo.Theme.FIRE).uniqueTextureWithEyes().addExperience(1).fireImmune().waterSensitive();
   }




   @SpecialMob.Factory
   public static EntityType.EntityFactory<FireZombieEntity> getVariantFactory() {
      return FireZombieEntity::new;
   }

   @SpecialMob.SpeciesSupplier
   public MobFamily.Species<? extends FireZombieEntity> getSpecies() {
      return SPECIES;
   }

   public FireZombieEntity(EntityType<? extends _SpecialZombieEntity> entityType, Level level) {
      super(entityType, level);
   }

   protected void onVariantAttack(LivingEntity target) {
      target.setSecondsOnFire(10);
   }

   protected AbstractArrow getVariantArrow(AbstractArrow arrow, ItemStack arrowItem, float damageMulti) {
      arrow.setSecondsOnFire(100);
      return arrow;
   }

   protected SoundEvent getAmbientSound() {
      return SoundEvents.HUSK_AMBIENT;
   }

   protected SoundEvent getHurtSound(DamageSource source) {
      return SoundEvents.HUSK_HURT;
   }

   protected SoundEvent getDeathSound() {
      return SoundEvents.HUSK_DEATH;
   }

   protected SoundEvent getStepSound() {
      return SoundEvents.HUSK_STEP;
   }
}
