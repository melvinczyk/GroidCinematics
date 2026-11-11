package com.groid.cinematics.added.mebahel.dwarven.block.entity.custom;

import com.groid.cinematics.added.mebahel.dwarven.block.entity.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import software.bernie.geckolib.animatable.GeoBlockEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;
import software.bernie.geckolib.util.RenderUtils;

public class DwemerSpiderBlockEntity extends BlockEntity implements GeoBlockEntity {
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
   public int age = 0;

   public DwemerSpiderBlockEntity(BlockPos pos, BlockState state) {
      super(ModBlockEntities.DWEMER_SPIDER_BLOCK_ENTITY, pos, state);
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }

   public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
   }

   public double getTick(Object blockEntity) {
      return RenderUtils.getCurrentTick();
   }
}
