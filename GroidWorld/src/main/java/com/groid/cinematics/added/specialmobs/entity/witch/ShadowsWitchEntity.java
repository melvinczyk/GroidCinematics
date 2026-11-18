package com.groid.cinematics.added.specialmobs.entity.witch;

import com.groid.cinematics.added.specialmobs.bestiary.BestiaryInfo;
import com.groid.cinematics.added.specialmobs.bestiary.MobFamily;
import com.groid.cinematics.added.specialmobs.bestiary.SpecialMob;
import com.groid.cinematics.added.specialmobs.entity.MobHelper;
import com.groid.cinematics.added.specialmobs.util.References;
import java.util.Arrays;
import java.util.Collection;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.Level;

@SpecialMob
public class ShadowsWitchEntity extends _SpecialWitchEntity {
   @SpecialMob.SpeciesReference
   public static MobFamily.Species<ShadowsWitchEntity> SPECIES;
   private static final Collection<MobEffectInstance> POTION_SHADOWS = Arrays.asList(new MobEffectInstance(MobEffects.BLINDNESS, 300, 0), new MobEffectInstance(MobEffects.WITHER, 200, 0));

   @SpecialMob.BestiaryInfoSupplier
   public static void getBestiaryInfo(BestiaryInfo.Builder bestiaryInfo) {
      bestiaryInfo.color(0).theme(BestiaryInfo.Theme.FOREST).uniqueTextureWithEyes().addExperience(2).effectImmune(MobEffects.BLINDNESS, MobEffects.WITHER);
   }



   @SpecialMob.Factory
   public static EntityType.EntityFactory<ShadowsWitchEntity> getVariantFactory() {
      return ShadowsWitchEntity::new;
   }

   @SpecialMob.SpeciesSupplier
   public MobFamily.Species<? extends ShadowsWitchEntity> getSpecies() {
      return SPECIES;
   }

   public ShadowsWitchEntity(EntityType<? extends _SpecialWitchEntity> entityType, Level level) {
      super(entityType, level);
   }

   protected ItemStack pickVariantThrownPotion(ItemStack originalPotion, LivingEntity target, float damageMulti, float distance) {
      return !(target.getHealth() >= 4.0F) || target.hasEffect(MobEffects.BLINDNESS) && target.hasEffect(MobEffects.WITHER) ? originalPotion : this.makeSplashPotion(POTION_SHADOWS);
   }

   public void aiStep() {
      LivingEntity target = this.getTarget();
      if (!this.level().isClientSide() && this.isAlive() && target != null && target.hasEffect(MobEffects.BLINDNESS) && this.random.nextInt(10) == 0) {
         MobHelper.removeNightVision(target);
      }

      super.aiStep();
   }
}
