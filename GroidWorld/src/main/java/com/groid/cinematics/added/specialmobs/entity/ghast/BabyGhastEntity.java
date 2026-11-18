package com.groid.cinematics.added.specialmobs.entity.ghast;

import com.groid.cinematics.added.specialmobs.bestiary.BestiaryInfo;
import com.groid.cinematics.added.specialmobs.bestiary.MobFamily;
import com.groid.cinematics.added.specialmobs.bestiary.SpecialMob;
import com.groid.cinematics.added.specialmobs.util.References;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

@SpecialMob
public class BabyGhastEntity extends _SpecialGhastEntity {
   @SpecialMob.SpeciesReference
   public static MobFamily.Species<BabyGhastEntity> SPECIES;

   @SpecialMob.BestiaryInfoSupplier
   public static void getBestiaryInfo(BestiaryInfo.Builder bestiaryInfo) {
      bestiaryInfo.color(16761035).modBaseTexture("textures/entity/ghast/base_ghast.png").modAnimationTexture("textures/entity/ghast/base_ghast_anim.png").weight(BestiaryInfo.DefaultWeight.DISABLED).size(0.25F, 1.0F, 1.0F).experience(1).disableRangedAttack().addToAttribute(Attributes.ATTACK_DAMAGE, -1.0D);
   }



   @SpecialMob.Factory
   public static EntityType.EntityFactory<BabyGhastEntity> getVariantFactory() {
      return BabyGhastEntity::new;
   }

   @SpecialMob.SpeciesSupplier
   public MobFamily.Species<? extends BabyGhastEntity> getSpecies() {
      return SPECIES;
   }

   public BabyGhastEntity(EntityType<? extends _SpecialGhastEntity> entityType, Level level) {
      super(entityType, level);
   }

   protected SoundEvent getAmbientSound() {
      return null;
   }
}
