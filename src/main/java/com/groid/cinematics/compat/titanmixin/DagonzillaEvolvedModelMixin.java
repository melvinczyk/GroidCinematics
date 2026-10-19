package com.groid.cinematics.compat.titanmixin;

import com.groid.cinematics.compat.benstitans.client.DagonRender;
import net.mcreator.benstitans.DagonzillaEvolvedModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Its walk cycle runs by distance walked, tuned for its own size: drawn larger, a step must take that much further. */
@Mixin(value = DagonzillaEvolvedModel.class, remap = false)
public abstract class DagonzillaEvolvedModelMixin {
    /** {@code m_6973_} is setupAnim in the game's own names. */
    @ModifyVariable(method = {"setupAnim(Lnet/mcreator/benstitans/DagonzillaEvolvedEntity;FFFFF)V", "m_6973_(Lnet/mcreator/benstitans/DagonzillaEvolvedEntity;FFFFF)V"},
            at = @At("HEAD"), argsOnly = true, ordinal = 0, remap = false, require = 0)
    private float groid$stride(float swing) {
        return swing / DagonRender.stretch();
    }
}
