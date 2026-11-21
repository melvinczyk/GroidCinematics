package com.groid.cinematics.compat.ydtwo.mixin;

import com.groid.cinematics.compat.ydtwo.twisted.TwistedDirector;
import com.yd2.entity.boss.TwistedWardenEntity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A dormant Twisted Warden calls {@code beginIntroFrom} every tick someone is in range: the director holds it for its scene first. */
@Mixin(value = TwistedWardenEntity.class, remap = false)
public abstract class TwistedIntroMixin {
    @Inject(method = "beginIntroFrom(Lnet/minecraft/world/entity/LivingEntity;)V", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private void groid$introScene(LivingEntity from, CallbackInfo ci) {
        if (TwistedDirector.holdIntro((TwistedWardenEntity) (Object) this, from)) ci.cancel();
    }
}
