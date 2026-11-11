package com.groid.cinematics.added.mebahel.dwarven.block.entity.custom;

import com.groid.cinematics.added.mebahel.dwarven.block.entity.ModBlockEntities;
import com.groid.cinematics.added.mebahel.dwarven.sound.ModSounds;
import com.groid.cinematics.added.mebahel.dwarven.util.ClientSoundBridge;
import net.minecraft.world.level.Level;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.animatable.GeoBlockEntity;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.animation.Animation.LoopType;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;
import software.bernie.geckolib.util.RenderUtils;

public class DwemerMetalPipeGearBlockEntity extends BlockEntity implements GeoBlockEntity {
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
   private boolean soundStarted = false;

   public DwemerMetalPipeGearBlockEntity(BlockPos pos, BlockState state) {
      super(ModBlockEntities.DWARVEN_METAL_PIPE_GEAR, pos, state);
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }

   public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
      controllers.add(new AnimationController[]{new AnimationController(this, "controller", 0, this::predicate)});
   }

   private <T extends GeoAnimatable> PlayState predicate(AnimationState<T> state) {
      state.getController().setAnimation(RawAnimation.begin().then("idle", LoopType.LOOP));
      return PlayState.CONTINUE;
   }

   public static void clientTick(Level world, BlockPos pos, BlockState state, DwemerMetalPipeGearBlockEntity be) {
      if (world.isClientSide) {
         if (!be.soundStarted) {
            be.soundStarted = true;
            ResourceLocation soundId = ModSounds.DWARVEN_GEAR_MULTIPLE.getLocation();
            float volume = 0.3F;
            float pitch = 1.15F;
            ClientSoundBridge.startLoopingBlockSound(world.dimension(), pos, soundId, volume, pitch);
         }

      }
   }

   public void setRemoved() {
      super.setRemoved();
      if (this.level != null && this.level.isClientSide) {
         ClientSoundBridge.stopLoopingBlockSound(this.level.dimension(), this.worldPosition);
      }

   }

   public double getTick(Object blockEntity) {
      return RenderUtils.getCurrentTick();
   }
}
