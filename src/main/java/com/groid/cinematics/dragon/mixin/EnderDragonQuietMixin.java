package com.groid.cinematics.dragon.mixin;

import com.groid.cinematics.dragon.DragonSounds;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The game's dragon sounds off: its flap at every wingbeat ({@code m_142043_}, onFlap) and its random growl (aiStep, {@code m_8107_}, while its
 * growl timer runs out). The bbv body flaps slowly and its sounds come from the server, on its own beats.
 */
@Mixin(EnderDragon.class)
public abstract class EnderDragonQuietMixin {
    @Inject(method = {"m_142043_", "onFlap"}, at = @At("HEAD"), cancellable = true, remap = false, require = 1)
    private void groid$noFlap(CallbackInfo ci) {
        ci.cancel();
    }

    @Inject(method = {"m_8107_", "aiStep"}, at = @At("HEAD"), remap = false, require = 1)
    private void groid$noGrowl(CallbackInfo ci) {
        EnderDragon self = (EnderDragon) (Object) this;
        if (self.level().isClientSide) DragonSounds.holdGrowl(self);
    }
}
