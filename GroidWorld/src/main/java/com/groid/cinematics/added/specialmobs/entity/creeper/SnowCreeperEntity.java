package com.groid.cinematics.added.specialmobs.entity.creeper;

import com.groid.cinematics.added.specialmobs.lib.Cfg.ConfigManager;
import com.groid.cinematics.added.specialmobs.bestiary.BestiaryInfo;
import com.groid.cinematics.added.specialmobs.bestiary.MobFamily;
import com.groid.cinematics.added.specialmobs.bestiary.SpecialMob;
import com.groid.cinematics.added.specialmobs.block.MeltingIceBlock;
import com.groid.cinematics.added.specialmobs.config.species.SnowCreeperSpeciesConfig;
import com.groid.cinematics.added.specialmobs.config.species.SpeciesConfig;
import com.groid.cinematics.added.specialmobs.entity.MobHelper;
import com.groid.cinematics.added.specialmobs.entity.ai.AIHelper;
import com.groid.cinematics.added.specialmobs.entity.ai.FluidPathNavigator;
import com.groid.cinematics.added.specialmobs.entity.skeleton.StraySkeletonEntity;
import com.groid.cinematics.added.specialmobs.util.ExplosionHelper;
import com.groid.cinematics.added.specialmobs.util.References;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.Explosion.BlockInteraction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.fluids.FluidType;

@SpecialMob
public class SnowCreeperEntity extends _SpecialCreeperEntity {
   @SpecialMob.SpeciesReference
   public static MobFamily.Species<SnowCreeperEntity> SPECIES;

   @SpecialMob.BestiaryInfoSupplier
   public static void getBestiaryInfo(BestiaryInfo.Builder bestiaryInfo) {
      bestiaryInfo.color(15268088).weight(BestiaryInfo.DefaultWeight.LOW).theme(BestiaryInfo.Theme.ICE).uniqueTextureWithEyes().addExperience(2).effectImmune(MobEffects.MOVEMENT_SLOWDOWN).addToAttribute(Attributes.MAX_HEALTH, 10.0D);
   }

   @SpecialMob.ConfigSupplier
   public static SpeciesConfig createConfig(ConfigManager manager, MobFamily.Species<?> species) {
      return new SnowCreeperSpeciesConfig(manager, species, false, false, false, 0.33D);
   }

   public SnowCreeperSpeciesConfig getConfig() {
      return (SnowCreeperSpeciesConfig)this.getSpecies().config;
   }



   @SpecialMob.Factory
   public static EntityType.EntityFactory<SnowCreeperEntity> getVariantFactory() {
      return SnowCreeperEntity::new;
   }


   @SpecialMob.SpeciesSupplier
   public MobFamily.Species<? extends SnowCreeperEntity> getSpecies() {
      return SPECIES;
   }

   public SnowCreeperEntity(EntityType<? extends _SpecialCreeperEntity> entityType, Level level) {
      super(entityType, level);
      this.setPathfindingMalus(BlockPathTypes.WATER, BlockPathTypes.WALKABLE.getMalus());
   }

   protected void registerVariantGoals() {
      AIHelper.replaceWaterAvoidingRandomWalking(this, 0.8D);
   }

   protected PathNavigation createNavigation(Level level) {
      return new FluidPathNavigator(this, level, true, false);
   }

   public boolean canStandOnFluid(FluidState fluid) {
      return fluid.is(FluidTags.WATER);
   }

   public void tick() {
      super.tick();
      MobHelper.floatInFluid(this, 0.08D, (FluidType)ForgeMod.WATER_TYPE.get());
      MobHelper.hopOnFluid(this);
   }

   protected void onChangedBlock(BlockPos pos) {
      super.onChangedBlock(pos);
      MobHelper.updateFrostWalker(this, pos);
   }

   protected float getVariantExplosionPower(float radius) {
      return super.getVariantExplosionPower(radius) + 3.0F;
   }

   protected void makeVariantExplosion(float explosionPower) {
      Explosion.BlockInteraction explosionMode = ExplosionHelper.getMode(this);
      ExplosionHelper explosion = new ExplosionHelper(this, explosionMode == BlockInteraction.KEEP ? explosionPower : 2.0F, false, false);
      if (explosion.initializeExplosion()) {
         explosion.finalizeExplosion();
         int radius = (int)Math.floor((double)explosionPower);
         BlockPos center = BlockPos.containing(explosion.getPos());
         BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
         if (explosionMode != BlockInteraction.KEEP) {
            boolean snowGlobe = this.isUnderWater() || this.random.nextDouble() < this.getConfig().SNOW.snowGlobeChance.get();
            int radiusSq = radius * radius;
            int rMinusOneSq = (radius - 1) * (radius - 1);

            for(int y = -radius; y <= radius; ++y) {
               for(int x = -radius; x <= radius; ++x) {
                  for(int z = -radius; z <= radius; ++z) {
                     int distSq = x * x + y * y + z * z;
                     if (distSq <= radiusSq) {
                        pos.setWithOffset(center, x, y, z);
                        BlockState block = this.level().getBlockState(pos);
                        if (block.is(Blocks.FROSTED_ICE) || block.getBlock() == Blocks.WATER && block.getValue(LiquidBlock.LEVEL) == 0) {
                           BlockState blockAbove = this.level().getBlockState(pos.above());
                           if (!blockAbove.blocksMotion() && !blockAbove.getFluidState().is(FluidTags.WATER) && MobHelper.placeBlock(this, pos, MeltingIceBlock.getState(this.level(), pos))) {
                              MeltingIceBlock.scheduleFirstTick(this.level(), pos, this.random);
                           }
                        }

                        if (distSq > rMinusOneSq) {
                           if (snowGlobe) {
                              if (this.level().getBlockState(pos).canBeReplaced() && MobHelper.placeBlock(this, pos, MeltingIceBlock.getState(this.level(), pos))) {
                                 MeltingIceBlock.scheduleFirstTick(this.level(), pos, this.random);
                              }
                           } else if (y == 0) {
                              this.placePillar(pos, radius);
                           }
                        }
                     }
                  }
               }
            }
         }

         int strays = radius / 2;

         for(int count = 0; count < strays; ++count) {
            for(int attempt = 0; attempt < 8 && !this.trySpawnStray(center, radius); ++attempt) {
            }
         }

      }
   }

   private void placePillar(BlockPos pos, int radius) {
      BlockPos.MutableBlockPos currentPos = pos.mutable();
      if (this.shouldReplace(currentPos)) {
         this.findGroundBelow(currentPos, radius);
      } else if (this.findGroundAbove(currentPos, radius)) {
         return;
      }

      int maxY = Math.min(currentPos.getY() + 4, this.level().getMaxBuildHeight() - 2);
      int height = -2;
      if (pos.getY() > currentPos.getY()) {
         height -= (pos.getY() - currentPos.getY()) / 2;
      }

      while(currentPos.getY() < maxY && this.shouldReplace(currentPos)) {
         if (MobHelper.placeBlock(this, currentPos, MeltingIceBlock.getState(this.level(), currentPos))) {
            MeltingIceBlock.scheduleFirstTick(this.level(), currentPos, this.random);
         }

         currentPos.move(0, 1, 0);
         ++height;
         if (height >= 0 && this.random.nextBoolean()) {
            break;
         }
      }

   }

   private void findGroundBelow(BlockPos.MutableBlockPos currentPos, int radius) {
      int yI = currentPos.getY();
      int minY = Math.max(yI - radius, 0);

      while(currentPos.getY() > minY) {
         currentPos.move(0, -1, 0);
         if (!this.shouldReplace(currentPos)) {
            currentPos.move(0, 1, 0);
            return;
         }
      }

      currentPos.setY(yI);
   }

   private boolean findGroundAbove(BlockPos.MutableBlockPos currentPos, int radius) {
      int yI = currentPos.getY();
      int maxY = Math.min(yI + radius, this.level().getMaxBuildHeight() - 2);

      while(currentPos.getY() < maxY) {
         currentPos.move(0, 1, 0);
         if (this.shouldReplace(currentPos)) {
            return false;
         }
      }

      return true;
   }

   private boolean shouldReplace(BlockPos pos) {
      BlockState stateAtPos = this.level().getBlockState(pos);
      return (stateAtPos.canBeReplaced() || stateAtPos.is(BlockTags.LEAVES)) && !stateAtPos.getFluidState().is(FluidTags.WATER);
   }

   private boolean trySpawnStray(BlockPos center, int radius) {
      if (!(this.level() instanceof ServerLevelAccessor)) {
         return false;
      } else {
         StraySkeletonEntity stray = (StraySkeletonEntity)((EntityType)StraySkeletonEntity.SPECIES.entityType.get()).create(this.level());
         if (stray == null) {
            return false;
         } else {
            float angle = this.random.nextFloat() * 2.0F * (float)Math.PI;
            float distance = this.random.nextFloat() * (float)(radius - 1);
            BlockPos.MutableBlockPos currentPos = center.mutable().move(Mth.floor(Mth.cos(angle) * distance), 0, Mth.floor(Mth.sin(angle) * distance));
            if (this.shouldReplace(currentPos)) {
               this.findGroundBelow(currentPos, radius);
            } else if (this.findGroundAbove(currentPos, radius)) {
               stray.discard();
               return false;
            }

            stray.moveTo(currentPos, angle * 180.0F / (float)Math.PI + 180.0F, 0.0F);

            while(!this.level().noCollision(stray.getBoundingBox())) {
               if (currentPos.getY() > center.getY() + radius) {
                  stray.discard();
                  return false;
               }

               currentPos.move(0, 1, 0);
               stray.moveTo(currentPos, stray.getYRot(), stray.getXRot());
            }

            stray.setTarget(this.getTarget());
            ForgeEventFactory.onFinalizeSpawn(stray, (ServerLevelAccessor)this.level(), this.level().getCurrentDifficultyAt(this.blockPosition()), MobSpawnType.MOB_SUMMONED, (SpawnGroupData)null, (CompoundTag)null);
            this.level().addFreshEntity(stray);
            stray.spawnAnim();
            return true;
         }
      }
   }

   public void readVariantSaveData(CompoundTag saveTag) {
      this.setPathfindingMalus(BlockPathTypes.WATER, BlockPathTypes.WALKABLE.getMalus());
   }
}
