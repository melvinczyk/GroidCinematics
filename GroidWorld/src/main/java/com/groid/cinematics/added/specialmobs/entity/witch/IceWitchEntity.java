package com.groid.cinematics.added.specialmobs.entity.witch;

import com.groid.cinematics.added.specialmobs.bestiary.BestiaryInfo;
import com.groid.cinematics.added.specialmobs.bestiary.MobFamily;
import com.groid.cinematics.added.specialmobs.bestiary.SpecialMob;
import com.groid.cinematics.added.specialmobs.block.MeltingIceBlock;
import com.groid.cinematics.added.specialmobs.entity.MobHelper;
import com.groid.cinematics.added.specialmobs.entity.ai.AIHelper;
import com.groid.cinematics.added.specialmobs.entity.ai.FluidPathNavigator;
import com.groid.cinematics.added.specialmobs.util.References;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.fluids.FluidType;

@SpecialMob
public class IceWitchEntity extends _SpecialWitchEntity {
   @SpecialMob.SpeciesReference
   public static MobFamily.Species<IceWitchEntity> SPECIES;
   private int wallDelay;

   @SpecialMob.BestiaryInfoSupplier
   public static void getBestiaryInfo(BestiaryInfo.Builder bestiaryInfo) {
      bestiaryInfo.color(14543594).weight(BestiaryInfo.DefaultWeight.LOW).theme(BestiaryInfo.Theme.ICE).uniqueTextureBaseOnly().addExperience(2).effectImmune(MobEffects.MOVEMENT_SLOWDOWN).addToAttribute(Attributes.ARMOR, 10.0D).multiplyAttribute(Attributes.MOVEMENT_SPEED, 0.8D);
   }



   @SpecialMob.Factory
   public static EntityType.EntityFactory<IceWitchEntity> getVariantFactory() {
      return IceWitchEntity::new;
   }


   @SpecialMob.SpeciesSupplier
   public MobFamily.Species<? extends IceWitchEntity> getSpecies() {
      return SPECIES;
   }

   public IceWitchEntity(EntityType<? extends _SpecialWitchEntity> entityType, Level level) {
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

   protected ItemStack pickVariantThrownPotion(ItemStack originalPotion, LivingEntity target, float damageMulti, float distance) {
      return !target.hasEffect(MobEffects.MOVEMENT_SLOWDOWN) ? this.makeSplashPotion(Potions.STRONG_SLOWNESS) : originalPotion;
   }

   public void aiStep() {
      LivingEntity target = this.getTarget();
      if (!this.level().isClientSide() && this.isAlive() && this.wallDelay-- <= 0 && target != null && this.random.nextInt(20) == 0) {
         double distanceSq = target.distanceToSqr(this);
         if (distanceSq > 100.0D && distanceSq < 196.0D && target.hasEffect(MobEffects.MOVEMENT_SLOWDOWN) && this.hasLineOfSight(target)) {
            this.wallDelay = 200;
            Vec3 targetVec = target.position().subtract(this.position());
            if (target.isUnderWater()) {
               this.buildIceSheet(target.blockPosition().mutable().move(0, (int)Math.ceil((double)target.getBbHeight()) + 1, 0), 3);
            } else {
               this.buildIceWall(target.blockPosition().mutable(), Direction.getNearest(targetVec.x, 0.0D, targetVec.z));
            }
         }
      }

      super.aiStep();
   }

   private void buildIceSheet(BlockPos.MutableBlockPos currentPos, int maxDiff) {
      int yI = currentPos.getY();
      int maxY = Math.min(yI + maxDiff, this.level().getMaxBuildHeight() - 2);

      while(currentPos.getY() < maxY && this.level().isWaterAt(currentPos)) {
         currentPos.move(0, 1, 0);
      }

      currentPos.move(0, -1, 0);
      BlockPos center = currentPos.immutable();
      int radius = 5;
      int radiusSq = 25;

      for(int x = -5; x <= 5; ++x) {
         for(int z = -5; z <= 5; ++z) {
            int distSq = x * x + z * z;
            if (distSq <= 25) {
               currentPos.setWithOffset(center, x, 0, z);
               if (this.shouldReplace(currentPos) && MobHelper.placeBlock(this, currentPos, MeltingIceBlock.getState(this.level(), currentPos))) {
                  MeltingIceBlock.scheduleFirstTick(this.level(), currentPos, this.random);
               }
            }
         }
      }

      this.playSpellSound(center);
   }

   private void buildIceWall(BlockPos.MutableBlockPos currentPos, Direction forward) {
      Direction transverse = forward.getClockWise();
      currentPos.move(forward, 2);
      BlockPos center = currentPos.immutable();

      for(int tv = -4; tv < 4; ++tv) {
         currentPos.set(center).move(transverse, tv);
         this.placePillar(currentPos, 4);
      }

      this.playSpellSound(center);
   }

   private void placePillar(BlockPos pos, int maxDiff) {
      BlockPos.MutableBlockPos currentPos = pos.mutable();
      if (this.shouldReplace(currentPos)) {
         this.findGroundBelow(currentPos, maxDiff);
      } else if (this.findGroundAbove(currentPos, maxDiff)) {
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

   private void findGroundBelow(BlockPos.MutableBlockPos currentPos, int maxDiff) {
      int yI = currentPos.getY();
      int minY = Math.max(yI - maxDiff, 0);

      while(currentPos.getY() > minY) {
         currentPos.move(0, -1, 0);
         if (!this.shouldReplace(currentPos)) {
            currentPos.move(0, 1, 0);
            return;
         }
      }

      currentPos.setY(yI);
   }

   private boolean findGroundAbove(BlockPos.MutableBlockPos currentPos, int maxDiff) {
      int yI = currentPos.getY();
      int maxY = Math.min(yI + maxDiff, this.level().getMaxBuildHeight() - 2);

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
      return stateAtPos.canBeReplaced() || stateAtPos.is(BlockTags.LEAVES) || stateAtPos.is(Blocks.FROSTED_ICE);
   }

   private void playSpellSound(BlockPos pos) {
      if (!this.isSilent()) {
         this.level().playSound((Player)null, (double)pos.getX() + 0.5D, (double)pos.getY() + 0.5D, (double)pos.getZ() + 0.5D, SoundEvents.GLASS_BREAK, this.getSoundSource(), 0.4F, 1.0F / (this.random.nextFloat() * 0.4F + 0.8F));
      }

   }

   public void readVariantSaveData(CompoundTag saveTag) {
      this.setPathfindingMalus(BlockPathTypes.WATER, BlockPathTypes.WALKABLE.getMalus());
   }
}
