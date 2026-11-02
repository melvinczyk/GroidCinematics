package com.groid.cinematics.added.asterion.block;

import com.groid.cinematics.added.asterion.Asterion;
import com.groid.cinematics.added.asterion.port.legacy.BlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import software.bernie.geckolib.animatable.GeoBlockEntity;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

public final class SkeletonBlockEntity
extends BlockEntity
implements GeoBlockEntity {
    private AnimatableInstanceCache animationCache;

    public SkeletonBlockEntity(BlockPos pos, BlockState state) {
        super(Asterion.SKELETON_BLOCK_ENTITY, pos, state);
    }

    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
    }

    public AnimatableInstanceCache getAnimatableInstanceCache() {
        if (this.animationCache == null) {
            this.animationCache = GeckoLibUtil.createInstanceCache((GeoAnimatable)this);
        }
        return this.animationCache;
    }
}

