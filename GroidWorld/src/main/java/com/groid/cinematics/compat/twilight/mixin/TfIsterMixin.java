package com.groid.cinematics.compat.twilight.mixin;

import com.groid.cinematics.trophy.Solo;
import com.groid.cinematics.trophy.Trophies;
import com.groid.cinematics.trophy.client.TrophyGold;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import twilightforest.client.ISTER;

/** A solo Twilight Forest trophy as an item: drawn, then the gold glint over it. */
@Mixin(value = ISTER.class, remap = false)
public abstract class TfIsterMixin {
    @Unique
    private static boolean groid$gilding;

    @Inject(method = {"renderByItem", "m_108829_"}, at = @At("HEAD"), cancellable = true, require = 0)
    private void groid$gild(ItemStack stack, ItemDisplayContext ctx, PoseStack pose, MultiBufferSource buffers, int light, int overlay, CallbackInfo ci) {
        if (groid$gilding || Trophies.ofItem(stack.getItem()) == null || Solo.of(stack) == null) return;
        groid$gilding = true;
        try {
            ISTER self = (ISTER) (Object) this;
            pose.pushPose();
            self.renderByItem(stack, ctx, pose, buffers, light, overlay);
            pose.popPose();
            pose.pushPose();
            self.renderByItem(stack, ctx, pose, TrophyGold.glintOnly(buffers), light, overlay);
            self.renderByItem(stack, ctx, pose, TrophyGold.glintOnly(buffers), light, overlay);      // three times, as ours
            self.renderByItem(stack, ctx, pose, TrophyGold.glintOnly(buffers), light, overlay);
            pose.popPose();
        } finally {
            groid$gilding = false;
        }
        ci.cancel();
    }
}
