package com.groid.cinematics.compat.roaring.kaizo.mixin;

import com.groid.cinematics.compat.roaring.kaizo.KaizoPhase;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** While the Knight's second phase is running something of its own (the change, the Ultra Penumbra), the Roaring mod's tick leaves it alone. */
@Mixin(targets = "net.mcreator.roaring.procedures.RoaringKnightOnEntityTickUpdateProcedure", remap = false)
public final class TickProcedureMixin {
    @Inject(method = "execute", at = @At("HEAD"), cancellable = true)
    private static void groid$phaseTwoOwnsTheTick(Entity entity, CallbackInfo ci) {
        if (KaizoPhase.suppressesRoaringCombat(entity)) ci.cancel();
    }
}
