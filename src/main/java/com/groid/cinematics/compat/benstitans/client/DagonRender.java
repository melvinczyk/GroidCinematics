package com.groid.cinematics.compat.benstitans.client;

import com.groid.cinematics.compat.benstitans.DagonBoss;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/** Draws Dagonzilla {@link DagonBoss#scale()} times larger, to match its collision. */
public final class DagonRender {
    private DagonRender() {}

    @SubscribeEvent
    public static void pre(RenderLivingEvent.Pre<?, ?> event) {
        if (!DagonBoss.isDagon(event.getEntity())) return;
        float s = DagonBoss.scale();
        event.getPoseStack().pushPose();
        event.getPoseStack().scale(s, s, s);
    }

    @SubscribeEvent
    public static void post(RenderLivingEvent.Post<?, ?> event) {
        if (DagonBoss.isDagon(event.getEntity())) event.getPoseStack().popPose();
    }
}
