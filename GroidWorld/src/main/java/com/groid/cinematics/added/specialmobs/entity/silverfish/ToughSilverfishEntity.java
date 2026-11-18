package com.groid.cinematics.added.specialmobs.entity.silverfish;

import com.groid.cinematics.added.specialmobs.bestiary.BestiaryInfo;
import com.groid.cinematics.added.specialmobs.bestiary.MobFamily;
import com.groid.cinematics.added.specialmobs.bestiary.SpecialMob;
import com.groid.cinematics.added.specialmobs.util.References;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

@SpecialMob
public class ToughSilverfishEntity extends _SpecialSilverfishEntity {
   @SpecialMob.SpeciesReference
   public static MobFamily.Species<ToughSilverfishEntity> SPECIES;

   @SpecialMob.BestiaryInfoSupplier
   public static void getBestiaryInfo(BestiaryInfo.Builder bestiaryInfo) {
      bestiaryInfo.color(14487054).weight(BestiaryInfo.DefaultWeight.LOW).uniqueTextureWithEyes().size(1.5F, 0.6F, 0.45F).addExperience(2).addToAttribute(Attributes.MAX_HEALTH, 16.0D).addToAttribute(Attributes.ARMOR, 15.0D).addToAttribute(Attributes.ATTACK_DAMAGE, 2.0D).addToRangedDamage(1.0D).multiplyAttribute(Attributes.MOVEMENT_SPEED, 0.7D);
   }



   @SpecialMob.Factory
   public static EntityType.EntityFactory<ToughSilverfishEntity> getVariantFactory() {
      return ToughSilverfishEntity::new;
   }

   @SpecialMob.SpeciesSupplier
   public MobFamily.Species<? extends ToughSilverfishEntity> getSpecies() {
      return SPECIES;
   }

   public ToughSilverfishEntity(EntityType<? extends _SpecialSilverfishEntity> entityType, Level level) {
      super(entityType, level);
   }

   protected int getVariantSpitColor() {
      return 2563645;
   }
}
