package com.groid.cinematics.added.specialmobs.entity.ai;

import javax.annotation.Nullable;
import net.minecraft.world.level.block.state.BlockState;

public interface INinja {
   boolean isCrouchingTiger();

   void setCrouchingTiger(boolean var1);

   @Nullable
   BlockState getHiddenDragon();

   void setHiddenDragon(@Nullable BlockState var1);
}
