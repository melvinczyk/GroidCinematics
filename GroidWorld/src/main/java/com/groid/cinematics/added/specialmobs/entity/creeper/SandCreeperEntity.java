package com.groid.cinematics.added.specialmobs.entity.creeper;

import com.groid.cinematics.added.specialmobs.bestiary.BestiaryInfo;
import com.groid.cinematics.added.specialmobs.bestiary.MobFamily;
import com.groid.cinematics.added.specialmobs.bestiary.SpecialMob;
import com.groid.cinematics.added.specialmobs.util.ExplosionHelper;
import com.groid.cinematics.added.specialmobs.util.References;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.Explosion.BlockInteraction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BucketPickup;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.LevelData;
import net.minecraft.world.level.storage.ServerLevelData;

@SpecialMob
public class SandCreeperEntity extends _SpecialCreeperEntity {
   @SpecialMob.SpeciesReference
   public static MobFamily.Species<SandCreeperEntity> SPECIES;

   @SpecialMob.BestiaryInfoSupplier
   public static void getBestiaryInfo(BestiaryInfo.Builder bestiaryInfo) {
      bestiaryInfo.color(15130028).theme(BestiaryInfo.Theme.DESERT).uniqueTextureBaseOnly().addExperience(1).addToAttribute(Attributes.ARMOR, 2.0D).multiplyAttribute(Attributes.MOVEMENT_SPEED, 1.2D);
   }



   @SpecialMob.Factory
   public static EntityType.EntityFactory<SandCreeperEntity> getVariantFactory() {
      return SandCreeperEntity::new;
   }

   @SpecialMob.SpeciesSupplier
   public MobFamily.Species<? extends SandCreeperEntity> getSpecies() {
      return SPECIES;
   }

   public SandCreeperEntity(EntityType<? extends _SpecialCreeperEntity> entityType, Level level) {
      super(entityType, level);
   }

   protected void makeVariantExplosion(float explosionPower) {
      Explosion.BlockInteraction explosionMode = ExplosionHelper.getMode(this);
      if (explosionMode != BlockInteraction.KEEP) {
         int radius = (int)Math.floor((double)explosionPower) + 2;
         BlockPos center = BlockPos.containing(this.position());

         for(int y = -radius; y <= radius; ++y) {
            for(int x = -radius; x <= radius; ++x) {
               for(int z = -radius; z <= radius; ++z) {
                  if (x * x + y * y + z * z <= radius * radius) {
                     this.clearWater(center.offset(x, y, z));
                  }
               }
            }
         }
      }

      ExplosionHelper explosion = new ExplosionHelper(this, explosionPower, explosionMode, false);
      if (explosion.initializeExplosion()) {
         explosion.finalizeExplosion();
         if (this.isPowered()) {
            LevelData var10 = this.level().getLevelData();
            if (var10 instanceof ServerLevelData) {
               ServerLevelData serverData = (ServerLevelData)var10;
               serverData.setClearWeatherTime(this.random.nextInt(12000) + 3600);
               serverData.setRainTime(0);
               serverData.setRaining(false);
               serverData.setThunderTime(0);
               serverData.setThundering(false);
            }
         }

      }
   }

   private void clearWater(BlockPos pos) {
      if (this.level().getFluidState(pos).is(FluidTags.WATER)) {
         BlockState block = this.level().getBlockState(pos);
         Block var4 = block.getBlock();
         if (var4 instanceof BucketPickup) {
            BucketPickup bucketPickup = (BucketPickup)var4;
            if (bucketPickup.pickupBlock(this.level(), pos, block) != ItemStack.EMPTY) {
               return;
            }
         }

         if (block.getBlock() instanceof LiquidBlock) {
            this.level().setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
         } else {
            if (block.is(BlockTags.REPLACEABLE)) {
               BlockEntity blockEntity = block.hasBlockEntity() ? this.level().getExistingBlockEntity(pos) : null;
               Block.dropResources(block, this.level(), pos, blockEntity);
               this.level().setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
            }

         }
      }
   }

   protected void modifyVariantLingeringCloudEffects(List<MobEffectInstance> potions) {
      potions.add(new MobEffectInstance(MobEffects.HUNGER, 600));
   }

   protected void modifyVariantLingeringCloud(AreaEffectCloud potionCloud) {
      int duration = 40;
      float minRadius = 0.5F;
      float maxRadius = (this.getVariantExplosionPower((float)this.explosionRadius()) + 1.0F) * 3.0F;
      potionCloud.setDuration(40);
      potionCloud.setRadius(0.5F);
      potionCloud.setRadiusPerTick((maxRadius - 0.5F) / 40.0F);
      potionCloud.setRadiusOnUse(0.0F);
   }
}
