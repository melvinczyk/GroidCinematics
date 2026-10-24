package com.groid.cinematics.cinema.mixin;

import com.groid.cinematics.cinema.client.ClientScenes;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Set dressing a scene always shows ({@link com.groid.cinematics.cinema.client.CineVisible}) is drawn at any distance. A scene that keeps the stage to its own actors ({@code CineScript.hideMobs}): no living thing of the world is drawn, whatever renders it
 * (GeckoLib bodies never raise Forge's living-render event). The actors are drawn by their renderers directly and never come through here.
 * shouldRender, {@code m_114397_}.
 */
@Mixin(EntityRenderDispatcher.class)
public abstract class HideMobsMixin {
    @Inject(method = {"m_114397_(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/client/renderer/culling/Frustum;DDD)Z",
            "shouldRender(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/client/renderer/culling/Frustum;DDD)Z"},
            at = @At("HEAD"), cancellable = true, remap = false, require = 1)
    private void groid$hideMobs(Entity entity, Frustum frustum, double x, double y, double z, CallbackInfoReturnable<Boolean> cir) {
        var c = ClientScenes.ctx();
        var s = ClientScenes.script();
        if (c == null || s == null) return;
        if (entity instanceof LivingEntity && s.hides(c, entity)) {
            if (entity == Minecraft.getInstance().player && s.showSelf(c)) return;
            cir.setReturnValue(false);
            return;
        }
        // the scene's set dressing: drawn however far or wherever (CineVisible)
        if (com.groid.cinematics.cinema.client.CineVisible.forced(entity)) cir.setReturnValue(true);
    }
}
