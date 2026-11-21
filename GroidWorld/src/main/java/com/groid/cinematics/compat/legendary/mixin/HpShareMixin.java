package com.groid.cinematics.compat.legendary.mixin;

import com.groid.cinematics.compat.legendary.LegendaryScale;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The share of a victim's health a Legendary Monsters boss adds to a blow: kept, so only the written part of the blow follows its attack. */
@Mixin(targets = "net.miauczel.legendary_monsters.entity.AnimatedMonster.OriginClasses.IAnimatedBoss", remap = false)
public abstract class HpShareMixin {
    @Inject(method = "entityBasedHpDamage", at = @At("RETURN"), require = 0)
    private static void groid$noteShare(LivingEntity victim, float percent, CallbackInfoReturnable<Float> cir) {
        LegendaryScale.note(victim, cir.getReturnValueF());
    }
}
