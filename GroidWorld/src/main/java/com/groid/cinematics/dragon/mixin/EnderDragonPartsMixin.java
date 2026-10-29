package com.groid.cinematics.dragon.mixin;

import com.groid.cinematics.dragon.DragonBrain;
import com.groid.cinematics.dragon.DragonParts;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.boss.EnderDragonPart;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * After the dragon's own tick (which places its hit parts for the game's dragon): onto the bbv body. {@code m_8107_} is aiStep in the game's build.
 * While we fly it, every part takes a blow as the head does (the game cuts a blow anywhere else to a quarter, and on the bbv body the head is
 * 8 blocks up), and its parts never break blocks (they reach the ground now, so players on foot can hit it).
 */
@Mixin(EnderDragon.class)
public abstract class EnderDragonPartsMixin {
    @Inject(method = {"m_8107_", "aiStep"}, at = @At("TAIL"), remap = false, require = 1)
    private void groid$fitParts(CallbackInfo ci) {
        DragonParts.fit((EnderDragon) (Object) this);
    }

    /** {@code m_31120_}: hurt(part, source, amount). */
    @Inject(method = {"m_31120_", "hurt(Lnet/minecraft/world/entity/boss/EnderDragonPart;Lnet/minecraft/world/damagesource/DamageSource;F)Z"},
            at = @At("HEAD"), cancellable = true, remap = false, require = 1)
    private void groid$allHead(EnderDragonPart part, DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        EnderDragon self = (EnderDragon) (Object) this;
        if (part != self.head && !self.level().isClientSide && DragonBrain.of(self) != null) cir.setReturnValue(self.hurt(self.head, source, amount));
    }

    /** {@code m_31139_}: checkWalls, the game dragon's block breaking. */
    @Inject(method = {"m_31139_", "checkWalls"}, at = @At("HEAD"), cancellable = true, remap = false, require = 1)
    private void groid$noBreaking(AABB box, CallbackInfoReturnable<Boolean> cir) {
        EnderDragon self = (EnderDragon) (Object) this;
        if (!self.level().isClientSide && DragonBrain.of(self) != null) cir.setReturnValue(false);
    }
}
