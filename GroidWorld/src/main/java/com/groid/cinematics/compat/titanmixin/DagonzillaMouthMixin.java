package com.groid.cinematics.compat.titanmixin;

import com.groid.cinematics.compat.benstitans.DagonBoss;
import net.mcreator.benstitans.DagonzillaEntity;
import net.mcreator.benstitans.DagonzillaEvolvedEntity;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Where its beam leaves it (its damage, the line it is aimed along): Ben's Titans puts the jaw 7.5 blocks up and 2.5 ahead at its
 * own size, which left the beam coming out about its legs once it is drawn {@link DagonBoss#scale()} times larger. Scaled with it.
 */
@Mixin(value = {DagonzillaEntity.class, DagonzillaEvolvedEntity.class}, remap = false)
public abstract class DagonzillaMouthMixin {
    @Inject(method = "getBeamShootFrom", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private void groid$mouth(float partial, CallbackInfoReturnable<Vec3> cir) {
        LivingEntity self = (LivingEntity) (Object) this;
        float k = DagonBoss.scale();
        Vec3 ahead = Vec3.directionFromRotation(0, Mth.lerp(partial, self.yBodyRotO, self.yBodyRot));
        cir.setReturnValue(self.getPosition(partial).add(0, 7.5 * k, 0).add(ahead.scale(2.5 * k)));
    }
}
