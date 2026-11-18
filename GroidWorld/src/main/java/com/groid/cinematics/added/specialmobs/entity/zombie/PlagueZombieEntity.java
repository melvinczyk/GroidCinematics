package com.groid.cinematics.added.specialmobs.entity.zombie;

import com.groid.cinematics.added.specialmobs.bestiary.BestiaryInfo;
import com.groid.cinematics.added.specialmobs.bestiary.MobFamily;
import com.groid.cinematics.added.specialmobs.bestiary.SpecialMob;
import com.groid.cinematics.added.specialmobs.entity.MobHelper;
import com.groid.cinematics.added.specialmobs.util.References;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

@SpecialMob
public class PlagueZombieEntity extends _SpecialZombieEntity {
   @SpecialMob.SpeciesReference
   public static MobFamily.Species<PlagueZombieEntity> SPECIES;

   @SpecialMob.BestiaryInfoSupplier
   public static void getBestiaryInfo(BestiaryInfo.Builder bestiaryInfo) {
      bestiaryInfo.color(9087032).theme(BestiaryInfo.Theme.FOREST).uniqueTextureBaseOnly().addExperience(1).multiplyAttribute(Attributes.MOVEMENT_SPEED, 1.1D);
   }



   @SpecialMob.Factory
   public static EntityType.EntityFactory<PlagueZombieEntity> getVariantFactory() {
      return PlagueZombieEntity::new;
   }

   @SpecialMob.SpeciesSupplier
   public MobFamily.Species<? extends PlagueZombieEntity> getSpecies() {
      return SPECIES;
   }

   public PlagueZombieEntity(EntityType<? extends _SpecialZombieEntity> entityType, Level level) {
      super(entityType, level);
   }


   protected void onVariantAttack(LivingEntity target) {
      MobHelper.applyPlagueEffect(target, this.random);
   }

   protected AbstractArrow getVariantArrow(AbstractArrow arrow, ItemStack arrowItem, float damageMulti) {
      return MobHelper.tipPlagueArrow(arrow, this.random);
   }
}
