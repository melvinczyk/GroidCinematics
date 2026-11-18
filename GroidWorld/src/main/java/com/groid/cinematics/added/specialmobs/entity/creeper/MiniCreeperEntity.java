package com.groid.cinematics.added.specialmobs.entity.creeper;

import com.groid.cinematics.added.specialmobs.bestiary.BestiaryInfo;
import com.groid.cinematics.added.specialmobs.bestiary.MobFamily;
import com.groid.cinematics.added.specialmobs.bestiary.SpecialMob;
import com.groid.cinematics.added.specialmobs.util.References;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;

@SpecialMob
public class MiniCreeperEntity extends _SpecialCreeperEntity {
   @SpecialMob.SpeciesReference
   public static MobFamily.Species<MiniCreeperEntity> SPECIES;

   @SpecialMob.BestiaryInfoSupplier
   public static void getBestiaryInfo(BestiaryInfo.Builder bestiaryInfo) {
      bestiaryInfo.color(16761035).weight(BestiaryInfo.DefaultWeight.LOW).modBaseTexture("textures/entity/creeper/base_creeper.png").size(0.5F, 0.5F, 0.9F).multiplyAttribute(Attributes.MOVEMENT_SPEED, 1.3D);
   }



   @SpecialMob.Factory
   public static EntityType.EntityFactory<MiniCreeperEntity> getVariantFactory() {
      return MiniCreeperEntity::new;
   }

   @SpecialMob.SpeciesSupplier
   public MobFamily.Species<? extends MiniCreeperEntity> getSpecies() {
      return SPECIES;
   }

   public MiniCreeperEntity(EntityType<? extends _SpecialCreeperEntity> entityType, Level level) {
      super(entityType, level);
   }

   protected float getVariantExplosionPower(float radius) {
      return super.getVariantExplosionPower(radius / 2.0F);
   }
}
