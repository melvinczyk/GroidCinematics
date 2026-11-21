package com.groid.cinematics.compat.titanmixin;

import com.groid.cinematics.compat.benstitans.DagonBoss;
import com.groid.cinematics.core.titan.TitanParts;
import net.mcreator.benstitans.DagonzillaEvolvedEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Ben's Titans hangs Dagonzilla's tail parts at its own size: moved out to the size it is drawn at. */
@Mixin(value = DagonzillaEvolvedEntity.class, remap = false)
public abstract class DagonzillaEvolvedPartsMixin {
    @Inject(method = "tickMultipart", at = @At("TAIL"), remap = false, require = 0)
    private void groid$scaleTail(CallbackInfo ci) {
        DagonzillaEvolvedEntity self = (DagonzillaEvolvedEntity) (Object) this;
        float legs = self.getLegSolverBodyOffset() * (1F - self.getSwimAmount(1F));
        TitanParts.rescale(self.position().add(0, self.getBbHeight() * 0.5F - legs, 0), self.getParts(), DagonBoss.scale());
    }
}
