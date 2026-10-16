package com.groid.cinematics.helvar.client;

import com.groid.cinematics.cinema.client.CineFx;

import com.groid.cinematics.GroidCinematics;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * The omen of a Pale Rider (see {@code helvar.host.RiderBoss#toll}, {@code helvar.army.SoulRiders}): the ground shakes hard, a flash of cold
 * light, and the world goes dark with falling ash and rising souls. It does not stay: the dark gathers over two seconds, holds for about a
 * fifth of the omen, and then thins and lifts, the ground rumbling once or twice more as it goes. A toll (a lesser {@code strength}) is the
 * same, shorter and not as dark.
 */
@Mod.EventBusSubscriber(modid = GroidCinematics.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class PaleOmenFx {
    private static final int RAMP = 40;
    private static int age = -1, life;
    private static float strength;

    private PaleOmenFx() {}

    public static void start(float s) {
        var mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;
        if (age >= 0 && s < strength * (1F - (float) age / life)) return;                  // a lesser omen does not cut a greater one short
        strength = Mth.clamp(s, 0.1F, 1F);
        life = (int) (70 + 290 * strength * strength);
        age = 0;
        CineFx.shake(mc.player.position(), 60F, 1.15F * strength, (int) (60 + 70 * strength));
        mc.level.playLocalSound(mc.player.getX(), mc.player.getY(), mc.player.getZ(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.AMBIENT, 0.9F * strength, 0.5F, false);
        mc.level.playLocalSound(mc.player.getX(), mc.player.getY(), mc.player.getZ(), SoundEvents.ENDER_DRAGON_GROWL, SoundSource.AMBIENT, 1.1F * strength, 0.4F, false);
    }

    /** 0..1: how dark, at {@code t} ticks in. */
    private static float level(float t) {
        if (age < 0) return 0F;
        float up = Mth.clamp(t / RAMP, 0F, 1F);
        up = up * up * (3F - 2F * up);
        float hold = life * 0.2F;
        float down = t <= hold ? 1F : Mth.clamp(1F - (t - hold) / (life - hold), 0F, 1F);
        down = down * down * (3F - 2F * down);
        float throb = t < hold ? 1F - 0.07F * (0.5F + 0.5F * Mth.sin(t * 0.35F)) : 1F;
        return up * down * throb * strength;
    }

    private static float amount(float pt) {
        return level(age + pt);
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END || age < 0) return;
        var mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) {
            age = -1;
            return;
        }
        if (mc.isPaused()) return;
        if (++age >= life) {
            age = -1;
            return;
        }
        var r = mc.level.random;
        var p = mc.player;
        float k = level(age);
        // the ground keeps stirring: a heartbeat while it is dark, a rumble as it begins to lift
        if (age < life * 0.2F && age % 22 == 0) mc.level.playLocalSound(p.getX(), p.getY(), p.getZ(), SoundEvents.WARDEN_HEARTBEAT, SoundSource.AMBIENT, 1.5F * strength, 0.55F, false);
        if (age == (int) (life * 0.24F) || age == (int) (life * 0.5F)) {
            CineFx.shake(p.position(), 60F, 0.55F * strength, 50);
            mc.level.playLocalSound(p.getX(), p.getY(), p.getZ(), SoundEvents.WITHER_AMBIENT, SoundSource.AMBIENT, 1.2F * strength, 0.4F, false);
        }
        if (k <= 0.02F) return;
        int ash = Math.round(22 * k);
        for (int i = 0; i < ash; i++) {
            double a = r.nextDouble() * Math.PI * 2, d = 1 + r.nextDouble() * 20;
            double x = p.getX() + Math.cos(a) * d, z = p.getZ() + Math.sin(a) * d, y = p.getY() + r.nextDouble() * 12 - 3;
            mc.level.addParticle(r.nextInt(3) == 0 ? ParticleTypes.WHITE_ASH : ParticleTypes.ASH, x, y, z, (r.nextDouble() - 0.5) * 0.04, -0.03 - r.nextDouble() * 0.04, (r.nextDouble() - 0.5) * 0.04);
        }
        int souls = Math.round(8 * k);
        for (int i = 0; i < souls; i++) {
            double a = r.nextDouble() * Math.PI * 2, d = 2 + r.nextDouble() * 22;
            mc.level.addParticle(ParticleTypes.SOUL, p.getX() + Math.cos(a) * d, p.getY() + r.nextDouble() * 9 - 3, p.getZ() + Math.sin(a) * d, 0, 0.03 + r.nextDouble() * 0.05, 0);
        }
        if (r.nextInt(2) == 0) {
            double a = r.nextDouble() * Math.PI * 2, d = 4 + r.nextDouble() * 18;
            mc.level.addParticle(ParticleTypes.SOUL_FIRE_FLAME, p.getX() + Math.cos(a) * d, p.getY() + r.nextDouble() * 3, p.getZ() + Math.sin(a) * d, 0, 0.03, 0);
        }
    }

    @SubscribeEvent
    public static void fogColor(ViewportEvent.ComputeFogColor e) {
        float k = amount((float) e.getPartialTick());
        if (k <= 0F) return;
        e.setRed(Mth.lerp(k * 0.95F, e.getRed(), 0.035F));
        e.setGreen(Mth.lerp(k * 0.95F, e.getGreen(), 0.035F));
        e.setBlue(Mth.lerp(k * 0.95F, e.getBlue(), 0.045F));
    }

    @SubscribeEvent
    public static void fog(ViewportEvent.RenderFog e) {
        float k = amount((float) e.getPartialTick());
        if (k <= 0F) return;
        e.setNearPlaneDistance(Mth.lerp(k, e.getNearPlaneDistance(), 0F));
        e.setFarPlaneDistance(Mth.lerp(k, e.getFarPlaneDistance(), Math.min(e.getFarPlaneDistance(), 26F)));
        e.setCanceled(true);
    }

    /** The light is taken off everything, and in the first half second the whole screen flashes cold. */
    @SubscribeEvent
    public static void wash(RenderGuiOverlayEvent.Pre e) {
        if (e.getOverlay() != VanillaGuiOverlay.VIGNETTE.type() || age < 0) return;
        float k = amount(e.getPartialTick());
        var g = e.getGuiGraphics();
        int w = e.getWindow().getGuiScaledWidth(), h = e.getWindow().getGuiScaledHeight();
        if (k > 0.01F) g.fill(0, 0, w, h, ((int) (k * 150) << 24) | 0x060607);
        float t = age + e.getPartialTick();
        if (t < 10F) g.fill(0, 0, w, h, ((int) ((1F - t / 10F) * 150 * strength) << 24) | 0xC8D6E0);
    }
}
