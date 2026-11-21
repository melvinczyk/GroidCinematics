package com.groid.cinematics.view.mixin;

import com.groid.cinematics.view.client.ViewClient;
import com.groid.cinematics.view.client.ViewHands;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Battle view in the point of view: the viewed player's arms and held items in place of the viewer's (who, as a spectator, has none drawn).
 * renderItemInHand, {@code m_109120_}.
 */
@Mixin(GameRenderer.class)
public abstract class ViewHandsMixin {
    @Inject(method = {"m_109120_", "renderItemInHand"}, at = @At("HEAD"), cancellable = true, remap = false, require = 1)
    private void groid$viewedHands(PoseStack pose, Camera camera, float partial, CallbackInfo ci) {
        if (!ViewClient.drawsHands()) return;
        ViewHands.renderInHand(pose, partial);
        ci.cancel();
    }
}
