package com.groid.cinematics.added.asterion.block;

import com.groid.cinematics.added.asterion.Asterion;
import com.groid.cinematics.added.asterion.block.LabyrinthVineBlock;
import com.groid.cinematics.added.asterion.port.legacy.BlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import software.bernie.geckolib.animatable.GeoBlockEntity;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

public final class LabyrinthVineBlockEntity
extends BlockEntity
implements GeoBlockEntity {
    private AnimatableInstanceCache animationCache;

    public LabyrinthVineBlockEntity(BlockPos pos, BlockState state) {
        super(Asterion.LABYRINTH_VINE_BLOCK_ENTITY, pos, state);
    }

    public boolean isEnd() {
        return (Boolean)this.getBlockState().getValue((Property)LabyrinthVineBlock.END);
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

