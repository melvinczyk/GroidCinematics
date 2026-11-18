package com.groid.cinematics.farland.client;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.farland.FarMath;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * The client side of the far border: the server says where it is ({@code CineNetwork.FarBorder}); everything else follows the player's own position, so it is smooth.
 * Holds the state, the particles along the wall, the crossing pulse, and the camera's shake. The wall itself is {@link FarVeil}, the warped screen {@link FarWarp}.
 */
@Mod.EventBusSubscriber(modid = GroidCinematics.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class FarClient {
    /** Blocks from the origin on the square norm, 0: this level has no border. */
    static volatile int dist;
    static volatile int ramp;
    /** A flash of warp when the border is crossed, 1 at the crossing, fading. */
    static float pulse;
    private static boolean wasInside, known;
    private static final double REACH = 56;

    private FarClient() {}

    public static void set(int d, int r) {
        dist = d;
        ramp = r;
        known = false;
    }

    @SubscribeEvent
    public static void out(ClientPlayerNetworkEvent.LoggingOut e) {
        dist = 0;
        pulse = 0;
        known = false;
    }

    /** The warp's strength at {@code p}: 0 far from the wall, 1 on it, falling away to a faint ripple deep inside. */
    static float warp(Vec3 p) {
        int d = dist;
        if (d <= 0) return 0;
        double depth = FarMath.depth(p.x, p.z, d);
        double w;
        if (depth < 0) {
            double s = Mth.clamp(1 + depth / 220.0, 0, 1);                                         // 220 blocks out: it begins
            w = s * s * (3 - 2 * s);
        } else {
            double s = Mth.clamp(depth / 160.0, 0, 1);
            w = 0.14 + 0.86 * (1 - s * s * (3 - 2 * s));
        }
        return (float) w;
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent e) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        if (e.phase != TickEvent.Phase.END || p == null || mc.level == null || mc.isPaused()) return;
        pulse = Math.max(0, pulse - 0.028F);
        int d = dist;
        if (d <= 0) {
            known = false;
            return;
        }
        double depth = FarMath.depth(p.getX(), p.getZ(), d);
        boolean inside = depth >= 0;
        if (known && inside != wasInside) {
            pulse = 1F;
            mc.level.playLocalSound(p.getX(), p.getY(), p.getZ(), SoundEvents.PORTAL_TRAVEL, SoundSource.AMBIENT, 0.35F, inside ? 0.55F : 0.8F, false);
            mc.level.playLocalSound(p.getX(), p.getY(), p.getZ(), SoundEvents.BEACON_DEACTIVATE, SoundSource.AMBIENT, 0.8F, inside ? 0.5F : 0.7F, false);
        }
        wasInside = inside;
        known = true;
        RandomSource r = mc.level.random;
        // each wall's plane within reach: motes rising along it, drawn into it, and the odd arc of light
        double px = p.getX(), py = p.getY(), pz = p.getZ();
        for (int axis = 0; axis < 2; axis++) {
            double along = axis == 0 ? px : pz, across = axis == 0 ? pz : px;
            for (int sign = -1; sign <= 1; sign += 2) {
                double wall = sign * (double) d, gap = Math.abs(along - wall);
                if (gap > REACH || Math.abs(across) > d + REACH) continue;
                double near = 1 - gap / REACH;
                int n = 1 + (int) Math.round(near * near * 7 + (r.nextFloat() < near ? 1 : 0));
                for (int i = 0; i < n; i++) {
                    double wx = wall + (r.nextDouble() - 0.5) * 2.5;
                    double wy = py + (r.nextDouble() - 0.35) * 40;
                    double wz = across + (r.nextDouble() - 0.5) * 2 * REACH;
                    double cx = axis == 0 ? wx : wz, cz = axis == 0 ? wz : wx;
                    double vy = 0.02 + r.nextDouble() * 0.06, vs = (r.nextDouble() - 0.5) * 0.03;
                    double vx = axis == 0 ? -sign * 0.01 : vs, vz = axis == 0 ? vs : -sign * 0.01;
                    float k = r.nextFloat();
                    ParticleOptions t = k < 0.38F ? ParticleTypes.WITCH : k < 0.62F ? ParticleTypes.DRAGON_BREATH : k < 0.80F ? ParticleTypes.END_ROD
                            : k < 0.92F ? ParticleTypes.REVERSE_PORTAL : ParticleTypes.ELECTRIC_SPARK;
                    if (t == ParticleTypes.REVERSE_PORTAL || t == ParticleTypes.ELECTRIC_SPARK) {
                        vx = axis == 0 ? sign * 0.12 : (r.nextDouble() - 0.5) * 0.1;                // drawn into the wall
                        vz = axis == 0 ? (r.nextDouble() - 0.5) * 0.1 : sign * 0.12;
                    }
                    mc.level.addParticle(t, true, cx, wy, cz, vx, vy, vz);
                }
                if (gap < 24 && r.nextInt(70) == 0)
                    mc.level.playLocalSound(axis == 0 ? wall : across, py, axis == 0 ? across : wall, SoundEvents.PORTAL_AMBIENT, SoundSource.AMBIENT, 0.4F, 0.5F + r.nextFloat() * 0.3F, false);
            }
        }
    }

    @SubscribeEvent
    public static void angles(ViewportEvent.ComputeCameraAngles e) {
        float w = Math.min(1.4F, warp(e.getCamera().getPosition()) + pulse * 0.5F);
        if (w <= 0.02F) return;
        float t = (System.nanoTime() / 1_000_000L % 100000L) / 1000F;
        e.setRoll(e.getRoll() + w * (Mth.sin(t * 1.7F) * 2.2F + Mth.sin(t * 4.1F) * 0.8F));
        e.setPitch(e.getPitch() + w * Mth.sin(t * 2.3F) * 0.6F);
        e.setYaw(e.getYaw() + w * Mth.sin(t * 1.9F + 1F) * 0.5F);
    }

    @SubscribeEvent
    public static void fov(ViewportEvent.ComputeFov e) {
        float w = Math.min(1.4F, warp(e.getCamera().getPosition()) + pulse * 0.5F);
        if (w <= 0.02F) return;
        float t = (System.nanoTime() / 1_000_000L % 100000L) / 1000F;
        e.setFOV(e.getFOV() * (1F + w * (0.05F * Mth.sin(t * 1.1F) + pulse * 0.12F)));
    }
}
