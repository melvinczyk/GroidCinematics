package com.groid.cinematics.helvar.client;

import com.groid.cinematics.cinema.client.CineFx;

import com.groid.cinematics.GroidCinematics;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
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
 * The King stirs (see {@code helvar.eye.KingStirs}): the whole Nether shakes, ash falls thick as snow, a slow red pulse comes and goes in the sky, and something very
 * large breathes under the floor. It builds over three seconds, holds, and settles. Only a sign: nothing wakes.
 */
@Mod.EventBusSubscriber(modid = GroidCinematics.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class KingStirFx {
    private static int age = -1, life;

    private KingStirFx() {}

    public static void start(int ticks) {
        age = 0;
        life = Math.max(100, ticks);
    }

    private static float level(float t) {
        if (age < 0) return 0F;
        float up = Mth.clamp(t / 60F, 0F, 1F), down = Mth.clamp((life - t) / 200F, 0F, 1F);
        up = up * up * (3F - 2F * up);
        down = down * down * (3F - 2F * down);
        return up * down;
    }

    private static float amount(float pt) {
        var mc = Minecraft.getInstance();
        return mc.level != null && mc.level.dimension() == Level.NETHER ? level(age + pt) : 0F;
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
        if (mc.level.dimension() != Level.NETHER) return;
        var p = mc.player;
        var r = mc.level.random;
        float k = level(age);
        if (age == 1) {
            CineFx.shake(p.position(), 90F, 1.0F, 60);
            mc.level.playLocalSound(p.getX(), p.getY(), p.getZ(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.AMBIENT, 1.1F, 0.3F, false);
        }
        if (age % 14 == 0) CineFx.shake(p.position(), 90F, 0.12F + 0.55F * k, 22);
        if (age % 80 == 30) {
            mc.level.playLocalSound(p.getX(), p.getY(), p.getZ(), SoundEvents.ENDER_DRAGON_GROWL, SoundSource.AMBIENT, 0.9F * k, 0.28F, false);
            CineFx.shake(p.position(), 90F, 0.85F * k, 40);
        }
        if (age % 47 == 11) mc.level.playLocalSound(p.getX() + r.nextInt(24) - 12, p.getY(), p.getZ() + r.nextInt(24) - 12, SoundEvents.GENERIC_EXPLODE, SoundSource.AMBIENT, 0.6F * k, 0.25F, false);
        if (age % 40 == 0) mc.level.playLocalSound(p.getX(), p.getY(), p.getZ(), SoundEvents.WARDEN_HEARTBEAT, SoundSource.AMBIENT, 1.4F * k, 0.4F, false);
        int ash = Math.round(34 * k);
        for (int i = 0; i < ash; i++) {
            double a = r.nextDouble() * Math.PI * 2, d = 1 + r.nextDouble() * 24;
            mc.level.addParticle(r.nextInt(4) == 0 ? ParticleTypes.WHITE_ASH : ParticleTypes.ASH, p.getX() + Math.cos(a) * d, p.getY() + 2 + r.nextDouble() * 14, p.getZ() + Math.sin(a) * d,
                    (r.nextDouble() - 0.5) * 0.05, -0.04 - r.nextDouble() * 0.05, (r.nextDouble() - 0.5) * 0.05);
        }
        if (r.nextInt(3) == 0) {
            double a = r.nextDouble() * Math.PI * 2, d = 3 + r.nextDouble() * 18;
            mc.level.addParticle(ParticleTypes.LAVA, p.getX() + Math.cos(a) * d, p.getY() + r.nextDouble() * 3, p.getZ() + Math.sin(a) * d, 0, 0, 0);
        }
    }

    @SubscribeEvent
    public static void fogColor(ViewportEvent.ComputeFogColor e) {
        float k = amount((float) e.getPartialTick());
        if (k <= 0.01F) return;
        float pulse = 0.5F + 0.5F * Mth.sin((age + (float) e.getPartialTick()) * (Mth.TWO_PI / 80F));
        e.setRed(Mth.lerp(k * (0.35F + 0.25F * pulse), e.getRed(), 0.42F));
        e.setGreen(Mth.lerp(k * 0.5F, e.getGreen(), 0.03F));
        e.setBlue(Mth.lerp(k * 0.5F, e.getBlue(), 0.02F));
    }

    /** The red pulse: a slow wash over the whole picture, once every four seconds or so. */
    @SubscribeEvent
    public static void pulse(RenderGuiOverlayEvent.Pre e) {
        if (e.getOverlay() != VanillaGuiOverlay.VIGNETTE.type()) return;
        float pt = e.getPartialTick(), k = amount(pt);
        if (k <= 0.01F) return;
        float beat = 0.5F + 0.5F * Mth.sin((age + pt) * (Mth.TWO_PI / 80F) - 1.2F);
        int a = (int) (k * (24 + 90 * beat * beat));
        e.getGuiGraphics().fill(0, 0, e.getWindow().getGuiScaledWidth(), e.getWindow().getGuiScaledHeight(), (a << 24) | 0x8A1204);
    }
}
