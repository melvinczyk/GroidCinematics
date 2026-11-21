package com.groid.cinematics.helvar.client;

import com.groid.cinematics.GroidCinematics;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * The Fetching, as the player sees it (see {@code helvar.army.Fetching}): the world goes dark over about five seconds (the fog closes in
 * and turns black-green, the light is taken off everything), and the air fills with rising souls. Nothing is written on the screen. It lifts
 * the same way, and only ever in the Overworld.
 */
@Mod.EventBusSubscriber(modid = GroidCinematics.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class FetchingFx {
    private static boolean on;
    private static float dark, lastDark;

    private FetchingFx() {}

    public static void set(boolean now) {
        on = now;
    }

    private static float amount(float pt) {
        var mc = Minecraft.getInstance();
        if (mc.level == null || mc.level.dimension() != Level.OVERWORLD) return 0F;
        return Mth.lerp(pt, lastDark, dark);
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        var mc = Minecraft.getInstance();
        if (mc.level == null) {
            dark = lastDark = 0F;
            return;
        }
        lastDark = dark;
        dark = Mth.clamp(dark + (on ? 0.01F : -0.008F), 0F, 1F);
        float k = amount(1F);
        if (k <= 0.01F || mc.player == null || mc.isPaused()) return;
        // souls rise out of the ground all round you
        var r = mc.level.random;
        int n = Math.round(9 * k);
        for (int i = 0; i < n; i++) {
            double a = r.nextDouble() * Math.PI * 2, d = 2 + r.nextDouble() * 22;
            double x = mc.player.getX() + Math.cos(a) * d, z = mc.player.getZ() + Math.sin(a) * d;
            double y = mc.player.getY() + r.nextDouble() * 9 - 3;
            mc.level.addParticle(ParticleTypes.SOUL, x, y, z, 0, 0.03 + r.nextDouble() * 0.04, 0);
        }
        if (r.nextInt(3) == 0) {
            double a = r.nextDouble() * Math.PI * 2, d = 4 + r.nextDouble() * 18;
            mc.level.addParticle(ParticleTypes.SOUL_FIRE_FLAME, mc.player.getX() + Math.cos(a) * d, mc.player.getY() + r.nextDouble() * 3, mc.player.getZ() + Math.sin(a) * d, 0, 0.02, 0);
        }
    }

    @SubscribeEvent
    public static void fogColor(ViewportEvent.ComputeFogColor e) {
        float k = amount((float) e.getPartialTick());
        if (k <= 0F) return;
        e.setRed(Mth.lerp(k * 0.92F, e.getRed(), 0.012F));
        e.setGreen(Mth.lerp(k * 0.92F, e.getGreen(), 0.04F));
        e.setBlue(Mth.lerp(k * 0.92F, e.getBlue(), 0.05F));
    }

    @SubscribeEvent
    public static void fog(ViewportEvent.RenderFog e) {
        float k = amount((float) e.getPartialTick());
        if (k <= 0F) return;
        float far = Mth.lerp(k, e.getFarPlaneDistance(), Math.min(e.getFarPlaneDistance(), 34F));
        e.setNearPlaneDistance(Mth.lerp(k, e.getNearPlaneDistance(), 0F));
        e.setFarPlaneDistance(far);
        e.setCanceled(true);
    }

    /** Takes the light off everything: a dark teal wash over the world, under the hotbar and the rest of the HUD. */
    @SubscribeEvent
    public static void wash(RenderGuiOverlayEvent.Pre e) {
        if (e.getOverlay() != VanillaGuiOverlay.VIGNETTE.type()) return;
        float k = amount(e.getPartialTick());
        if (k <= 0.01F) return;
        int a = (int) (k * 96);
        e.getGuiGraphics().fill(0, 0, e.getWindow().getGuiScaledWidth(), e.getWindow().getGuiScaledHeight(), (a << 24) | 0x020C0E);
    }
}
