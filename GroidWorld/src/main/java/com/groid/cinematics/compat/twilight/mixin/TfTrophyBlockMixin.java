package com.groid.cinematics.compat.twilight.mixin;

import com.groid.cinematics.trophy.Trophies;
import com.groid.cinematics.trophy.TrophyStats;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import twilightforest.block.AbstractTrophyBlock;

/** Right-clicking a Twilight Forest trophy shows its boss's stats as ours do (its own sound still plays). */
@Mixin(value = AbstractTrophyBlock.class, remap = false)
public abstract class TfTrophyBlockMixin {
    @Inject(method = {"use", "m_6227_"}, at = @At("HEAD"), require = 0)
    private void groid$stats(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit, CallbackInfoReturnable<InteractionResult> cir) {
        if (level.isClientSide || hand != InteractionHand.MAIN_HAND || player.isShiftKeyDown() || !(player instanceof ServerPlayer sp)) return;
        Trophies.Row row = Trophies.ofItem(state.getBlock().asItem());
        if (row != null) TrophyStats.send(sp, row.boss());
    }
}
