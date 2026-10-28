package com.groid.cinematics.compat.twilight.mixin;

import com.groid.cinematics.trophy.Solo;
import com.groid.cinematics.trophy.client.TrophyGold;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import twilightforest.block.entity.TrophyBlockEntity;
import twilightforest.client.renderer.tileentity.TrophyTileEntityRenderer;

/** A placed solo Twilight Forest trophy: drawn, then again under the gold glint (trophy/client/TrophyGold). */
@Mixin(value = TrophyTileEntityRenderer.class, remap = false)
public abstract class TfTrophyRendererMixin {
    @Unique
    private static boolean groid$gilding;

    @Inject(method = "render(Ltwilightforest/block/entity/TrophyBlockEntity;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;II)V",
            at = @At("HEAD"), cancellable = true, require = 0)
    private void groid$gild(TrophyBlockEntity be, float partial, PoseStack pose, MultiBufferSource buffers, int light, int overlay, CallbackInfo ci) {
        if (groid$gilding || Solo.of(be) == null) return;
        groid$gilding = true;
        try {
            TrophyTileEntityRenderer self = (TrophyTileEntityRenderer) (Object) this;
            self.render(be, partial, pose, buffers, light, overlay);
            self.render(be, partial, pose, TrophyGold.glintOnly(buffers), light, overlay);
            self.render(be, partial, pose, TrophyGold.glintOnly(buffers), light, overlay);      // three times, as ours
            self.render(be, partial, pose, TrophyGold.glintOnly(buffers), light, overlay);
        } finally {
            groid$gilding = false;
        }
        ci.cancel();
    }
}
