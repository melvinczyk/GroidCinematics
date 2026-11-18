package com.groid.cinematics.added.specialmobs.entity.creeper;

import com.groid.cinematics.added.specialmobs.bestiary.BestiaryInfo;
import com.groid.cinematics.added.specialmobs.bestiary.MobFamily;
import com.groid.cinematics.added.specialmobs.bestiary.SpecialMob;
import com.groid.cinematics.added.specialmobs.util.ExplosionHelper;
import com.groid.cinematics.added.specialmobs.util.References;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.LevelData;
import net.minecraft.world.level.storage.ServerLevelData;

@SpecialMob
public class LightningCreeperEntity extends _SpecialCreeperEntity {
   @SpecialMob.SpeciesReference
   public static MobFamily.Species<LightningCreeperEntity> SPECIES;

   @SpecialMob.BestiaryInfoSupplier
   public static void getBestiaryInfo(BestiaryInfo.Builder bestiaryInfo) {
      bestiaryInfo.color(4824238).theme(BestiaryInfo.Theme.STORM).uniqueTextureBaseOnly().addExperience(1).fireImmune();
   }



   @SpecialMob.Factory
   public static EntityType.EntityFactory<LightningCreeperEntity> getVariantFactory() {
      return LightningCreeperEntity::new;
   }

   @SpecialMob.SpeciesSupplier
   public MobFamily.Species<? extends LightningCreeperEntity> getSpecies() {
      return SPECIES;
   }

   public LightningCreeperEntity(EntityType<? extends _SpecialCreeperEntity> entityType, Level level) {
      super(entityType, level);
   }

   protected float getVariantExplosionPower(float radius) {
      return !this.isSupercharged() && !this.isPowered() ? radius / 3.0F : super.getVariantExplosionPower(radius);
   }

   protected void makeVariantExplosion(float explosionPower) {
      super.makeVariantExplosion(explosionPower);
      if (!this.level().isClientSide()) {
         ExplosionHelper.spawnLightning(this.level(), this.getX(), this.getY(), this.getZ());
         if (explosionPower >= 2.0F) {
            int radius = (int)Math.floor((double)explosionPower);

            for(int x = -radius; x <= radius; ++x) {
               for(int z = -radius; z <= radius; ++z) {
                  if ((x != 0 || z != 0) && x * x + z * z <= radius * radius && this.random.nextFloat() < 0.3F) {
                     ExplosionHelper.spawnLightning(this.level(), this.getX() + (double)x, this.getY(), this.getZ() + (double)z);
                  }
               }
            }
         }
      }

      if (this.isPowered()) {
         LevelData var6 = this.level().getLevelData();
         if (var6 instanceof ServerLevelData) {
            ServerLevelData serverData = (ServerLevelData)var6;
            int duration = this.random.nextInt(12000) + 3600;
            if (!serverData.isThundering() || serverData.getThunderTime() < duration) {
               serverData.setThunderTime(duration);
               serverData.setThundering(true);
            }

            duration += 1200;
            if (!serverData.isRaining() || serverData.getRainTime() < duration) {
               serverData.setRainTime(duration);
               serverData.setRaining(true);
            }
         }
      }

   }
}
