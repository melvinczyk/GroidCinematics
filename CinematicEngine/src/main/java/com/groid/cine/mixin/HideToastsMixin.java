package com.groid.cine.mixin;

import com.groid.cine.client.CineCamera;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.toasts.ToastComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * No toasts over a shot ("Advancement Made!", "New Recipes Unlocked!"): they are drawn outside the GUI overlays the scene hides. Held back, not
 * lost: a toast starts its time when first drawn, so it comes up once the scene is over. render, {@code m_94920_}.
 */
@Mixin(ToastComponent.class)
public abstract class HideToastsMixin {
    @Inject(method = {"m_94920_(Lnet/minecraft/client/gui/GuiGraphics;)V", "render(Lnet/minecraft/client/gui/GuiGraphics;)V"},
            at = @At("HEAD"), cancellable = true, remap = false, require = 1)
    private void cine$holdToasts(GuiGraphics g, CallbackInfo ci) {
        if (CineCamera.isActive()) ci.cancel();
    }
}
