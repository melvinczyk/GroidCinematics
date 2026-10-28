package com.groid.cinematics.compat.twilight.mixin;

import com.groid.cinematics.trophy.Solo;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import twilightforest.block.entity.TrophyBlockEntity;

/** A placed solo Twilight Forest trophy sheds gold as ours do (its ticker runs on the client too). */
@Mixin(value = TrophyBlockEntity.class, remap = false)
public abstract class TfTrophyTickMixin {
    @Unique
    private static final float[] GROID$BOX = {4, 0, 4, 12, 8, 12};

    @Inject(method = "tick", at = @At("HEAD"), require = 0)
    private static void groid$gold(Level level, BlockPos pos, BlockState state, TrophyBlockEntity be, CallbackInfo ci) {
        if (level.isClientSide && Solo.of(be) != null) com.groid.cinematics.trophy.client.TrophyFx.gold(level, pos, GROID$BOX);
    }
}
