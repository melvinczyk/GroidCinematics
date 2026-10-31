package com.groid.cinematics.wisp.client;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.wisp.Wisp;
import com.groid.cinematics.core.net.CineNetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** A Wisp is not pickable (so health-bar mods, which list what the crosshair is on, never show it); right-clicking it is found here, along the player's look, where it is drawn. */
@Mod.EventBusSubscriber(modid = GroidCinematics.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class WispClicks {
    private static final double REACH = 3.5;

    private WispClicks() {}

    @SubscribeEvent
    public static void use(InputEvent.InteractionKeyMappingTriggered e) {
        Minecraft mc = Minecraft.getInstance();
        if (!e.isUseItem() || e.getHand() != InteractionHand.MAIN_HAND || mc.player == null || mc.level == null || mc.screen != null) return;
        Vec3 eye = mc.player.getEyePosition(1F), end = eye.add(mc.player.getViewVector(1F).scale(REACH));
        double limit = mc.hitResult != null && mc.hitResult.getType() == HitResult.Type.BLOCK ? mc.hitResult.getLocation().distanceTo(eye) : REACH;
        Wisp hit = null;
        double best = limit;
        for (Wisp w : com.groid.cinematics.core.client.ClientEntities.of(Wisp.class)) {
            if (w.leaving() || w.isInvisible() || w.alarmed()) continue;
            Vec3 d = w.orbitShift(1F);
            var box = w.getBoundingBox().inflate(0.15);
            if (d != null) box = box.move(d);
            var at = box.clip(eye, end);
            if (at.isEmpty()) continue;
            double dist = at.get().distanceTo(eye);
            if (dist < best) {
                best = dist;
                hit = w;
            }
        }
        if (hit == null) return;
        e.setCanceled(true);
        e.setSwingHand(false);
        CineNetwork.CHANNEL.sendToServer(new CineNetwork.WispClick(hit.getId()));
    }
}
