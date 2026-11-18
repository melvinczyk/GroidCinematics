package com.groid.cinematics.added.specialmobs.entity.zombie;

import com.groid.cinematics.added.specialmobs.bestiary.BestiaryInfo;
import com.groid.cinematics.added.specialmobs.bestiary.MobFamily;
import com.groid.cinematics.added.specialmobs.bestiary.SpecialMob;
import com.groid.cinematics.added.specialmobs.entity.MobHelper;
import com.groid.cinematics.added.specialmobs.util.References;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

@SpecialMob
public class BruteZombieEntity extends _SpecialZombieEntity {
   @SpecialMob.SpeciesReference
   public static MobFamily.Species<BruteZombieEntity> SPECIES;

   @SpecialMob.BestiaryInfoSupplier
   public static void getBestiaryInfo(BestiaryInfo.Builder bestiaryInfo) {
      bestiaryInfo.color(16775294).uniqueTextureBaseOnly().size(1.2F, 0.7F, 2.35F).addExperience(2).addToAttribute(Attributes.MAX_HEALTH, 10.0D).addToAttribute(Attributes.ARMOR, 10.0D);
   }



   @SpecialMob.Factory
   public static EntityType.EntityFactory<BruteZombieEntity> getVariantFactory() {
      return BruteZombieEntity::new;
   }

   @SpecialMob.SpeciesSupplier
   public MobFamily.Species<? extends BruteZombieEntity> getSpecies() {
      return SPECIES;
   }

   public BruteZombieEntity(EntityType<? extends _SpecialZombieEntity> entityType, Level level) {
      super(entityType, level);
   }


   protected void onVariantAttack(LivingEntity target) {
      MobHelper.causeLifeLoss(target, 2.0F);
      MobHelper.knockback(this, target, 2.0F, 1.0F);
   }

   protected AbstractArrow getVariantArrow(AbstractArrow arrow, ItemStack arrowItem, float damageMulti) {
      return MobHelper.tipArrow(arrow, MobEffects.HARM);
   }
}
