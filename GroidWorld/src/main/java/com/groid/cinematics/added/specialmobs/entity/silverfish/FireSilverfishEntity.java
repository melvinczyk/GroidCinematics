package com.groid.cinematics.added.specialmobs.entity.silverfish;

import com.groid.cinematics.added.specialmobs.bestiary.BestiaryInfo;
import com.groid.cinematics.added.specialmobs.bestiary.MobFamily;
import com.groid.cinematics.added.specialmobs.bestiary.SpecialMob;
import com.groid.cinematics.added.specialmobs.util.References;
import java.util.List;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Silverfish;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

@SpecialMob
public class FireSilverfishEntity extends _SpecialSilverfishEntity {
   @SpecialMob.SpeciesReference
   public static MobFamily.Species<FireSilverfishEntity> SPECIES;
   private byte auraCooldown = 20;

   @SpecialMob.BestiaryInfoSupplier
   public static void getBestiaryInfo(BestiaryInfo.Builder bestiaryInfo) {
      bestiaryInfo.color(14656027).weight(BestiaryInfo.DefaultWeight.LOW).theme(BestiaryInfo.Theme.FIRE).uniqueTextureWithEyes().addExperience(2).fireImmune();
   }




   @SpecialMob.Factory
   public static EntityType.EntityFactory<FireSilverfishEntity> getVariantFactory() {
      return FireSilverfishEntity::new;
   }

   @SpecialMob.SpeciesSupplier
   public MobFamily.Species<? extends FireSilverfishEntity> getSpecies() {
      return SPECIES;
   }

   public FireSilverfishEntity(EntityType<? extends _SpecialSilverfishEntity> entityType, Level level) {
      super(entityType, level);
   }

   protected int getVariantSpitColor() {
      return 14656027;
   }

   protected void onVariantAttack(LivingEntity target) {
      target.setSecondsOnFire(5);
   }

   public void aiStep() {
      super.aiStep();
      if (this.auraCooldown-- <= 0) {
         this.auraCooldown = 30;
         this.pulseAura();
      }

   }

   private void pulseAura() {
      for(Silverfish cutie : this.level().getEntitiesOfClass(Silverfish.class, this.getBoundingBox().inflate(7.0D))) {
         if (cutie.isAlive() && !cutie.fireImmune()) {
            cutie.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 35 + this.random.nextInt(16), 0, true, true));
         }
      }

   }
}
