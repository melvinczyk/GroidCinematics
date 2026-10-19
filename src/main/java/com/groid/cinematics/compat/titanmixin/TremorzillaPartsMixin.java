package com.groid.cinematics.compat.titanmixin;

import com.github.alexmodguy.alexscaves.server.entity.living.TremorzillaEntity;
import com.groid.cinematics.compat.alexscaves.tremorzilla.TremorBoss;
import com.groid.cinematics.core.titan.TitanParts;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Alex's Caves hangs the boss Tremorzilla's tail parts at its own size: moved out to the boss's. */
@Mixin(value = TremorzillaEntity.class, remap = false)
public abstract class TremorzillaPartsMixin {
    @Inject(method = "tickMultipart", at = @At("TAIL"), remap = false, require = 0)
    private void groid$scaleTail(CallbackInfo ci) {
        TremorzillaEntity self = (TremorzillaEntity) (Object) this;
        if (!TremorBoss.isBoss(self)) return;
        TitanParts.rescale(self.position().add(0, self.getBbHeight() * 0.5F - self.getLegSolverBodyOffset(), 0), self.getParts(), TremorBoss.scale());
    }
}
