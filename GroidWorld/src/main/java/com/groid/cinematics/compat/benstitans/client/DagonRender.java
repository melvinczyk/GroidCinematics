package com.groid.cinematics.compat.benstitans.client;

import com.groid.cinematics.compat.benstitans.DagonBoss;
import com.groid.cinematics.core.titan.client.TitanClient;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/**
 * Draws Dagonzilla {@link DagonBoss#scale()} times larger, to match its collision, its walk cycle stretched to match (the
 * model's own mixin reads {@link #stretch}), and fallen to its knees when it is down.
 */
public final class DagonRender {
    /** The one being drawn now (its model's walk is stretched for it). */
    private static LivingEntity drawing;

    private DagonRender() {}

    /** How far its walk cycle is stretched: its size on its feet, its own pace swimming. */
    public static float stretch() {
        LivingEntity e = drawing;
        if (e == null) return 1F;
        return Mth.lerp(e.getSwimAmount(1F), DagonBoss.scale(), 1.3F);
    }

    @SubscribeEvent
    public static void pre(RenderLivingEvent.Pre<?, ?> event) {
        if (!DagonBoss.isDagon(event.getEntity())) return;
        drawing = event.getEntity();
        float s = DagonBoss.scale();
        event.getPoseStack().pushPose();
        TitanClient.pose(event.getPoseStack(), event.getEntity(), event.getPartialTick());
        event.getPoseStack().scale(s, s, s);
    }

    @SubscribeEvent
    public static void post(RenderLivingEvent.Post<?, ?> event) {
        if (!DagonBoss.isDagon(event.getEntity())) return;
        event.getPoseStack().popPose();
        drawing = null;
    }
}
