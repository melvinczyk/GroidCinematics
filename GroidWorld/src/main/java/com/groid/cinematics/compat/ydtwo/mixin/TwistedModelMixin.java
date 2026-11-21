package com.groid.cinematics.compat.ydtwo.mixin;

import com.groid.cinematics.compat.ydtwo.twisted.client.TwistedPose;
import com.yd2.client.model.boss.TwistedWardenModel;
import com.yd2.entity.boss.TwistedWardenEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Our moves' clips (made in Blockbench) laid over the pose its own model just set. {@code m_6973_} is setupAnim in the game's own names. */
@Mixin(value = TwistedWardenModel.class, remap = false)
public abstract class TwistedModelMixin {
    @Inject(method = {"setupAnim(Lcom/yd2/entity/boss/TwistedWardenEntity;FFFFF)V", "m_6973_(Lcom/yd2/entity/boss/TwistedWardenEntity;FFFFF)V"},
            at = @At("TAIL"), remap = false, require = 0)
    private void groid$clips(TwistedWardenEntity e, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, CallbackInfo ci) {
        TwistedPose.apply((TwistedWardenModel) (Object) this, e, ageInTicks);
    }
}
