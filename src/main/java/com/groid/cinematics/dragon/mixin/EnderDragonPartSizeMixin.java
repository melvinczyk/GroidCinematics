package com.groid.cinematics.dragon.mixin;

import com.groid.cinematics.dragon.DragonParts;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.boss.EnderDragonPart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The dragon's hit parts sized for the bbv body. {@code m_6972_} is getDimensions in the game's build. */
@Mixin(EnderDragonPart.class)
public abstract class EnderDragonPartSizeMixin {
    @Inject(method = {"m_6972_", "getDimensions"}, at = @At("RETURN"), cancellable = true, remap = false, require = 1)
    private void groid$bigger(Pose pose, CallbackInfoReturnable<EntityDimensions> cir) {
        cir.setReturnValue(DragonParts.size((EnderDragonPart) (Object) this, cir.getReturnValue()));
    }
}
