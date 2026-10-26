package com.groid.cinematics.compat.roaring.kaizo.mixin;

import com.groid.cinematics.compat.roaring.kaizo.KaizoPhase;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The Roaring mod's boss music is the first phase's; the second has its own (played by the client, see KaizoClient). */
@Mixin(targets = "net.mcreator.roaring.procedures.RoaringKnightMusicHandlerProcedure", remap = false)
public final class MusicMixin {
    @Inject(method = "execute", at = @At("HEAD"), cancellable = true)
    private static void groid$phaseTwoHasItsOwnMusic(Entity entity, CallbackInfo ci) {
        if (KaizoPhase.isPhaseTwo(entity)) ci.cancel();
    }
}
