package com.groid.cinematics.cinema.mixin;

import com.groid.cinematics.cinema.fx.ActorPose;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A scene actor's held pose ({@link ActorPose}) laid over the humanoid model once its own animation is set up (setupAnim, {@code m_6973_}). */
@Mixin(HumanoidModel.class)
public abstract class HumanoidPoseMixin {
    @Inject(method = {"m_6973_(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V"},
            at = @At("TAIL"), remap = false, require = 1)
    private void groid$actorPose(LivingEntity entity, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch, CallbackInfo ci) {
        ActorPose.apply((HumanoidModel<?>) (Object) this, entity);
    }
}
