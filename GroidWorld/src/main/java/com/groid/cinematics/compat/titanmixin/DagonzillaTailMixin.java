package com.groid.cinematics.compat.titanmixin;

import com.groid.cinematics.compat.benstitans.DagonBoss;
import net.mcreator.benstitans.DagonzillaEvolvedPartEntity;
import net.mcreator.benstitans.DagonzillaPartEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/**
 * The drawn tail's bend: Ben's Titans angles each tail bone from its part to the one before, the first from a joint 4 blocks below
 * the body's middle at its own size. Our tail parts hang at {@link DagonBoss#scale()} times that (DagonzillaPartsMixin), but the
 * joint stayed 4 blocks down, high over the first part, so the drawn tail plunged into the ground behind its legs while its
 * hitboxes lay out along the ground. The joint is dropped by the same scale, and the drawn tail lies along its hitboxes.
 */
@Mixin(value = {DagonzillaPartEntity.class, DagonzillaEvolvedPartEntity.class}, remap = false)
public abstract class DagonzillaTailMixin {
    @ModifyConstant(method = "calculateAnimationAngle", constant = @Constant(floatValue = -4.0F), remap = false, require = 0)
    private float groid$joint(float drop) {
        return drop * DagonBoss.scale();
    }
}
