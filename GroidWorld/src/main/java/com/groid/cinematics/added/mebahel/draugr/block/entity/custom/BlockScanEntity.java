package com.groid.cinematics.added.mebahel.draugr.block.entity.custom;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.registries.BuiltInRegistries;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animatable.instance.SingletonAnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;

public class BlockScanEntity extends Entity implements GeoAnimatable {
   private final AnimatableInstanceCache factory = new SingletonAnimatableInstanceCache(this);
   private BlockState blockState;
   private boolean blockStateSet = false;
   private int timerTodespawn = 0;

   public BlockScanEntity(EntityType<?> type, Level world) {
      super(type, world);
      this.blockState = Blocks.STONE.defaultBlockState();
   }

   public void setBlockState(BlockState blockState) {
      this.blockState = blockState;
   }

   public void tick() {
      super.tick();
      ++this.timerTodespawn;
      if (!this.blockStateSet) {
         int upOrDown = Math.random() < 0.5D ? 1 : 2;
         BlockPos posBelow;
         if (upOrDown == 1) {
            posBelow = this.blockPosition().above();
         } else {
            posBelow = this.blockPosition();
         }

         this.blockState = this.level().getBlockState(posBelow);
         this.blockStateSet = true;
      }

      if (this.timerTodespawn <= 6) {
         this.setPos(this.getX(), this.getY() + 0.08D, this.getZ());
      } else {
         double shakeX = (this.random.nextDouble() - 0.5D) * 0.02D;
         double shakeZ = (this.random.nextDouble() - 0.5D) * 0.02D;
         this.setPos(this.getX() + shakeX, this.getY() - 0.03D, this.getZ() + shakeZ);
      }

      if (this.timerTodespawn >= 30) {
         this.discard();
         this.timerTodespawn = 0;
      }

   }

   public BlockState getBlockState() {
      return this.blockState;
   }

   protected void defineSynchedData() {
   }

   protected void readAdditionalSaveData(CompoundTag nbt) {
      this.blockState = NbtUtils.readBlockState(BuiltInRegistries.BLOCK.asLookup(), nbt.getCompound("BlockState"));
   }

   protected void addAdditionalSaveData(CompoundTag nbt) {
      nbt.put("BlockState", NbtUtils.writeBlockState(this.blockState));
   }

   public void registerControllers(AnimatableManager.ControllerRegistrar controllerRegistrar) {
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.factory;
   }

   public double getTick(Object o) {
      return 0.0D;
   }
}
