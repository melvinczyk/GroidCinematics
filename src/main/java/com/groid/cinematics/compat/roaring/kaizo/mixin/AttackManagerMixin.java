package com.groid.cinematics.compat.roaring.kaizo.mixin;

import com.groid.cinematics.compat.roaring.kaizo.KaizoPhase;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The Roaring mod's attack manager waits while the Knight is to change, changing, or in the Ultra Penumbra; and calls no star wave in the second phase. */
@Mixin(targets = "net.mcreator.roaring.procedures.RoaringKnightAttackManagerProcedure", remap = false)
public final class AttackManagerMixin {
    @Inject(method = "execute", at = @At("HEAD"), cancellable = true)
    private static void groid$waitForPhaseChange(Entity entity, CallbackInfo ci) {
        if (KaizoPhase.blocksNewAttacks(entity)) ci.cancel();
    }

    @Redirect(method = "execute", at = @At(value = "INVOKE", target = "Lnet/mcreator/roaring/procedures/RoaringKnightAttackManagerProcedure;startStarWavePrep(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/server/level/ServerLevel;Ljava/lang/String;)V"))
    private static void groid$noStarWaveInPhaseTwo(Entity entity, ServerLevel level, String completionFlag) {
        entity.getPersistentData().putBoolean(completionFlag, true);
        if (KaizoPhase.isPhaseTwo(entity)) {
            entity.getPersistentData().putBoolean("preparingStarWave", false);
            entity.getPersistentData().putInt("starWavePrepTimer", 0);
        } else {
            entity.getPersistentData().putBoolean("preparingStarWave", true);
            entity.getPersistentData().putInt("starWavePrepTimer", 0);
            level.playSound(null, entity.blockPosition(), SoundEvent.createVariableRangeEvent(new ResourceLocation("roaring", "entity.knight.draw_strong_power")), SoundSource.HOSTILE, 2.5F, 1.0F);
        }
    }
}
