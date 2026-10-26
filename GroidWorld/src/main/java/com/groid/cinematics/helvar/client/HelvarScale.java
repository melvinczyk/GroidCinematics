package com.groid.cinematics.helvar.client;

import com.groid.cinematics.GroidCinematics;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** The planted Standard is drawn larger than the knight who carried it (the host's other bodies are sized by their own models). */
@Mod.EventBusSubscriber(modid = GroidCinematics.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class HelvarScale {
    private HelvarScale() {}

    private static float size(int mark) {
        return mark == 6 ? 1.25F : 1F;
    }

    @SubscribeEvent
    public static void pre(RenderLivingEvent.Pre<?, ?> e) {
        float k = size(HelvarBannerRender.mark(e.getEntity()));
        if (k == 1F) return;
        e.getPoseStack().pushPose();
        e.getPoseStack().scale(k, k, k);
    }

    @SubscribeEvent
    public static void post(RenderLivingEvent.Post<?, ?> e) {
        if (size(HelvarBannerRender.mark(e.getEntity())) != 1F) e.getPoseStack().popPose();
    }
}
