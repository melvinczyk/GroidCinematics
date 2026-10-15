package com.groid.cinematics.alexscaves.tremorzilla.client;

import com.github.alexmodguy.alexscaves.server.entity.living.TremorzillaEntity;
import com.groid.cinematics.alexscaves.tremorzilla.TremorBoss;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.client.event.RenderNameTagEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/**
 * The boss Tremorzilla drawn {@link TremorBoss#scale()} times larger. Its beam is drawn inside its own render, in the
 * scaled pose, so its end is pulled in by the same factor for the draw (and put back after): it leaves the big mouth and
 * lands where the beam really is. The addon's name for it ({@value TremorBoss#NAME}) is never shown.
 */
public final class TremorRender {
    private static Vec3 savedEnd, savedPrevEnd;

    private TremorRender() {}

    @SubscribeEvent
    public static void pre(RenderLivingEvent.Pre<?, ?> e) {
        if (!(e.getEntity() instanceof TremorzillaEntity m) || !TremorBoss.isBoss(m)) return;
        float k = TremorBoss.scale();
        e.getPoseStack().pushPose();
        e.getPoseStack().scale(k, k, k);
        Vec3 at = m.getPosition(e.getPartialTick());
        savedEnd = m.clientBeamEndPosition;
        savedPrevEnd = m.prevClientBeamEndPosition;
        if (savedEnd != null) m.clientBeamEndPosition = at.add(savedEnd.subtract(at).scale(1F / k));
        if (savedPrevEnd != null) m.prevClientBeamEndPosition = at.add(savedPrevEnd.subtract(at).scale(1F / k));
    }

    @SubscribeEvent
    public static void post(RenderLivingEvent.Post<?, ?> e) {
        if (!(e.getEntity() instanceof TremorzillaEntity m) || !TremorBoss.isBoss(m)) return;
        e.getPoseStack().popPose();
        m.clientBeamEndPosition = savedEnd;
        m.prevClientBeamEndPosition = savedPrevEnd;
        savedEnd = savedPrevEnd = null;
    }

    @SubscribeEvent
    public static void nameTag(RenderNameTagEvent e) {
        if (TremorBoss.isBoss(e.getEntity())) e.setResult(Event.Result.DENY);
    }
}
