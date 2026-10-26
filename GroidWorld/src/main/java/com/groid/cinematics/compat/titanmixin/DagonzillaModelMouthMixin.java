package com.groid.cinematics.compat.titanmixin;

import com.groid.cinematics.compat.benstitans.DagonBoss;
import net.mcreator.benstitans.DagonzillaEvolvedModel;
import net.mcreator.benstitans.DagonzillaModel;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Its jaw as drawn: the renderer draws the beam (and the model places the mouth's sparks) from the model's own mouth after the body
 * is drawn, when our scaling of it ({@code client.DagonRender}) has already been undone, so the beam came out about its legs.
 * The mouth is scaled out to where the larger body has it.
 */
@Mixin(value = {DagonzillaModel.class, DagonzillaEvolvedModel.class}, remap = false)
public abstract class DagonzillaModelMouthMixin {
    @Inject(method = "getMouthPosition", at = @At("RETURN"), cancellable = true, remap = false, require = 0)
    private void groid$mouth(Vec3 offset, CallbackInfoReturnable<Vec3> cir) {
        cir.setReturnValue(cir.getReturnValue().scale(DagonBoss.scale()));
    }
}
