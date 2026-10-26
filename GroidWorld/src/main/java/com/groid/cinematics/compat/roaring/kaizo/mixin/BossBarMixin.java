package com.groid.cinematics.compat.roaring.kaizo.mixin;

import com.groid.cinematics.compat.roaring.kaizo.client.KaizoClient;
import com.groid.cinematics.compat.roaring.kaizo.client.KaizoBossBar;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.UUID;

/** The second phase's boss bar (see KaizoBossBar) is drawn in place of the Roaring mod's. */
@Mixin(targets = "net.mcreator.roaring.client.boss.RoaringKnightBossBar", remap = false)
public final class BossBarMixin {
    @Inject(method = "update", at = @At("HEAD"), cancellable = true)
    private static void groid$phaseTwoBar(UUID id, String name, float progress, CallbackInfo ci) {
        if (!RenderSystem.isOnRenderThread()) {
            // the Roaring mod calls this from the server thread in a single player world: its own copy of the call does the same on the client
            ci.cancel();
            return;
        }
        if (KaizoClient.phaseTwoByUuid(id)) {
            KaizoBossBar.update(id, name, progress);
            ci.cancel();
        }
    }

    @Inject(method = "remove", at = @At("HEAD"))
    private static void groid$barGone(UUID id, CallbackInfo ci) {
        if (RenderSystem.isOnRenderThread()) KaizoBossBar.remove(id);
        else Minecraft.getInstance().execute(() -> KaizoBossBar.remove(id));
    }
}
