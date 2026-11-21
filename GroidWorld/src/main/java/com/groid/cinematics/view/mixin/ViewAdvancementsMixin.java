package com.groid.cinematics.view.mixin;

import com.groid.cinematics.view.BattleView;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Predicate;

/**
 * Battle view: a viewer's parked body is carried along with the one they view, so the places they pass (locations, dimensions, structures) would
 * count for the viewer's advancements. No criterion counts for a player while they view, nor on their way home. trigger, {@code m_66234_}.
 */
@Mixin(SimpleCriterionTrigger.class)
public abstract class ViewAdvancementsMixin {
    @Inject(method = {"m_66234_", "trigger"}, at = @At("HEAD"), cancellable = true, remap = false, require = 1)
    private void groid$notWhileViewing(ServerPlayer player, Predicate<?> test, CallbackInfo ci) {
        if (BattleView.quiet(player)) ci.cancel();
    }
}
