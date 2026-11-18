package com.groid.cinematics.added.specialmobs.entity.enderman;

import com.groid.cinematics.added.specialmobs.bestiary.BestiaryInfo;
import com.groid.cinematics.added.specialmobs.bestiary.MobFamily;
import com.groid.cinematics.added.specialmobs.bestiary.SpecialMob;
import com.groid.cinematics.added.specialmobs.util.ExplosionHelper;
import com.groid.cinematics.added.specialmobs.util.References;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

@SpecialMob
public class LightningEndermanEntity extends _SpecialEndermanEntity {
   @SpecialMob.SpeciesReference
   public static MobFamily.Species<LightningEndermanEntity> SPECIES;

   @SpecialMob.BestiaryInfoSupplier
   public static void getBestiaryInfo(BestiaryInfo.Builder bestiaryInfo) {
      bestiaryInfo.color(4961461).theme(BestiaryInfo.Theme.STORM).uniqueTextureWithEyes().addExperience(2).fireImmune().waterInsensitive();
   }



   @SpecialMob.Factory
   public static EntityType.EntityFactory<LightningEndermanEntity> getVariantFactory() {
      return LightningEndermanEntity::new;
   }

   @SpecialMob.SpeciesSupplier
   public MobFamily.Species<? extends LightningEndermanEntity> getSpecies() {
      return SPECIES;
   }

   public LightningEndermanEntity(EntityType<? extends _SpecialEndermanEntity> entityType, Level level) {
      super(entityType, level);
   }

   protected void onVariantAttack(LivingEntity target) {
      ExplosionHelper.spawnLightning(this.level(), target.getX(), target.getY(), target.getZ());

      for(int i = 0; i < 64 && !this.teleport(); ++i) {
      }

   }

   public void thunderHit(ServerLevel level, LightningBolt lightningBolt) {
   }
}
