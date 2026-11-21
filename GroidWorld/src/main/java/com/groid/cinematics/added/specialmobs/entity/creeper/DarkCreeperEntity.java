package com.groid.cinematics.added.specialmobs.entity.creeper;

import com.groid.cinematics.added.specialmobs.bestiary.BestiaryInfo;
import com.groid.cinematics.added.specialmobs.bestiary.MobFamily;
import com.groid.cinematics.added.specialmobs.bestiary.SpecialMob;
import com.groid.cinematics.added.specialmobs.util.ExplosionHelper;
import com.groid.cinematics.added.specialmobs.util.References;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

@SpecialMob
public class DarkCreeperEntity extends _SpecialCreeperEntity {
   @SpecialMob.SpeciesReference
   public static MobFamily.Species<DarkCreeperEntity> SPECIES;

   @SpecialMob.BestiaryInfoSupplier
   public static void getBestiaryInfo(BestiaryInfo.Builder bestiaryInfo) {
      bestiaryInfo.color(16383802).uniqueTextureWithEyes().addExperience(1);
   }



   @SpecialMob.Factory
   public static EntityType.EntityFactory<DarkCreeperEntity> getVariantFactory() {
      return DarkCreeperEntity::new;
   }

   @SpecialMob.SpeciesSupplier
   public MobFamily.Species<? extends DarkCreeperEntity> getSpecies() {
      return SPECIES;
   }

   public DarkCreeperEntity(EntityType<? extends _SpecialCreeperEntity> entityType, Level level) {
      super(entityType, level);
   }

   protected float getVariantExplosionPower(float radius) {
      return super.getVariantExplosionPower(radius / 2.0F);
   }

   protected void makeVariantExplosion(float explosionPower) {
      ExplosionHelper explosion = new ExplosionHelper(this, explosionPower, true, false);
      if (explosion.initializeExplosion()) {
         BlockPos center = BlockPos.containing(explosion.getPos());
         int radius = this.explosionRadius() * 4 * (this.isPowered() ? 2 : 1);

         for(int y = -radius; y <= radius; ++y) {
            for(int x = -radius; x <= radius; ++x) {
               for(int z = -radius; z <= radius; ++z) {
                  if (x * x + y * y + z * z <= radius * radius) {
                     BlockPos pos = center.offset(x, y, z);
                     BlockState block = this.level().getBlockState(pos);
                     if (block.getLightEmission(this.level(), pos) > 1 && !explosion.getHitBlocks().contains(pos) && explosion.tryExplodeBlock(pos, block, (float)radius)) {
                        explosion.getHitBlocks().add(pos);
                     }
                  }
               }
            }
         }

         explosion.finalizeExplosion();
         if (this.isPowered()) {
            Level var11 = this.level();
            if (var11 instanceof ServerLevel) {
               ServerLevel serverLevel = (ServerLevel)var11;
               long time = serverLevel.getDayTime();
               int dayTime = (int)(time % 24000L);
               time += 13000L - (long)dayTime;
               if (dayTime > 13000) {
                  time += 24000L;
               }

               serverLevel.setDayTime(time);
            }
         }

      }
   }

   protected void modifyVariantLingeringCloudEffects(List<MobEffectInstance> potions) {
      potions.add(new MobEffectInstance(MobEffects.BLINDNESS, 100));
   }
}
