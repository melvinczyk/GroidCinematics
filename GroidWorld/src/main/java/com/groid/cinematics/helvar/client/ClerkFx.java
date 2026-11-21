package com.groid.cinematics.helvar.client;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.compat.bfb.helvar.client.HelvarFx;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/** The Soul Clerk's ledger: the same one, open in the air beside it, and the last name written in it is yours: NOT YET ENTERED, or ENTERED once he has taken your soul (see {@code helvar.clone.Ledger}). */
@Mod.EventBusSubscriber(modid = GroidCinematics.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class ClerkFx {
    private static final Map<LivingEntity, List<HelvarFx.Entry>> PAGES = new WeakHashMap<>();

    private static boolean entered;

    private ClerkFx() {}

    /** Your name is written in the ledger (or struck out of it): the Clerks' pages are redrawn. */
    public static void setEntered(boolean on) {
        entered = on;
        PAGES.clear();
    }

    @SubscribeEvent
    public static void render(RenderLevelStageEvent e) {
        var mc = Minecraft.getInstance();
        if (e.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || mc.level == null || mc.player == null) return;
        var buffers = mc.renderBuffers().bufferSource();
        Vec3 cam = e.getCamera().getPosition();
        float pt = e.getPartialTick();
        boolean any = false;
        var marked = com.groid.cinematics.core.client.ClientEntities.marked();
        for (int mi = 0; mi < marked.size(); mi++) {
            LivingEntity le = marked.get(mi);
            if (!le.isAlive() || com.groid.cinematics.core.client.ClientEntities.mark(mi) != 5 || le.distanceToSqr(cam) > 56 * 56) continue;
            List<HelvarFx.Entry> page = PAGES.computeIfAbsent(le, k -> List.of(
                    new HelvarFx.Entry("A farmer of the river village", "KEPT", 4, 0x5FA9B8, false, false),
                    new HelvarFx.Entry("Captain Cornelia's crew, eleven", "KEPT", 8, 0x5FA9B8, false, false),
                    new HelvarFx.Entry("The Champion of the Lich Prison", "MINE", 12, 0x5FA9B8, false, false),
                    entered ? new HelvarFx.Entry(mc.player.getName().getString(), "ENTERED", 34, 0xE05050, false, true)
                            : new HelvarFx.Entry(mc.player.getName().getString(), "NOT YET ENTERED", 34, 0xFFFFFF, false, true)));
            Vec3 pos = new Vec3(Mth.lerp(pt, le.xOld, le.getX()), Mth.lerp(pt, le.yOld, le.getY()), Mth.lerp(pt, le.zOld, le.getZ()));
            Vec3 to = cam.subtract(pos);
            Vec3 front = new Vec3(to.x, 0, to.z);
            front = front.lengthSqr() < 0.01 ? new Vec3(0, 0, 1) : front.normalize();
            Vec3 right = new Vec3(front.z, 0, -front.x);
            float t = le.tickCount + pt, open = HelvarFx.smooth(HelvarFx.ramp(t, 0, 20));
            HelvarFx.ledger(e.getPoseStack(), buffers, cam, pos.add(right.scale(1.7)).add(0, le.getBbHeight() + 1.4 + Math.sin(t * 0.07) * 0.08, 0), front, open, 1F, page, t, 0.6F);
            any = true;
        }
        if (any) buffers.endBatch();
    }
}
