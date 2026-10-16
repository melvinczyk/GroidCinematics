package com.groid.cinematics.helvar.client;

import com.groid.cinematics.cinema.client.CineFx;

import com.groid.cinematics.GroidCinematics;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FogType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

/**
 * The Eye Opens, as the player sees it (see {@code helvar.eye.Eye}): the sky goes dark, dark blue, the fog closes in and the world dims, the ground shakes with
 * rumbling that does not stop, and over the whole sky Helvar's closed eye (the seal on his banners) opens: an eye as wide as the sky, a cold blue sclera streaked with
 * pale veins, a ringed iris, a slit of a pupil. It is drawn in the sky after the sky and moves with the player (it is always over the one who looks). Unseen (under cover) it
 * searches, the iris wandering; seen, it locks on, the pupil narrows to a slit, a heartbeat starts and soul-lights gather round the player. Nothing is said.
 * The eye itself is geometry, not a texture: a lens of rings and strips that the lids open (clamping the iris to them) over about fourteen seconds.
 */
@Mod.EventBusSubscriber(modid = GroidCinematics.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class EyeFx {
    private static final int OPEN_TICKS = 20 * 14, CLOSE_TICKS = 20 * 6;
    /** The eye lies flat in the sky: this wide (half), this high over the viewer, and its lids this tall (half, as a fraction of the width). */
    private static final float W = 190F, H0 = 55F, LIDH = 0.5F;
    private static final float SKY_R = 0.003F, SKY_G = 0.008F, SKY_B = 0.05F;
    private static final int N = 72;

    private static int state, age;
    private static float open, openO, seen, seenO;

    private EyeFx() {}

    public static void set(int s) {
        state = s;
    }

    private static boolean here() {
        var mc = Minecraft.getInstance();
        return mc.level != null && mc.level.dimension() == Level.OVERWORLD;
    }

    private static float amount(float pt) {
        return here() ? Mth.lerp(pt, openO, open) : 0F;
    }

    private static float gaze(float pt) {
        return here() ? Mth.lerp(pt, seenO, seen) : 0F;
    }

    private static float ease(float x) {
        x = Mth.clamp(x, 0F, 1F);
        return x * x * (3F - 2F * x);
    }

    // ------------------------------------------------------------------ the clock: shaking, rumbling, souls

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        var mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) {
            state = 0;
            open = openO = seen = seenO = 0F;
            return;
        }
        if (mc.isPaused()) return;
        boolean was = open > 0.01F;
        openO = open;
        seenO = seen;
        open = Mth.clamp(open + (state > 0 ? 1F / OPEN_TICKS : -1F / CLOSE_TICKS), 0F, 1F);
        seen = Mth.clamp(seen + (state == 2 ? 0.04F : -0.03F), 0F, 1F);
        if (!here() || open <= 0.005F) {
            age = 0;
            return;
        }
        var p = mc.player;
        var r = mc.level.random;
        if (!was) {                                                                // the first breath of it: a boom, a flash, the world lurching
            CineFx.shake(p.position(), 90F, 0.7F, 120);
            CineFx.flash(0x6C9CFF, 0.55F, 0.035F);
            mc.level.playLocalSound(p.getX(), p.getY(), p.getZ(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.AMBIENT, 1.2F, 0.35F, false);
            mc.level.playLocalSound(p.getX(), p.getY(), p.getZ(), SoundEvents.ENDER_DRAGON_GROWL, SoundSource.AMBIENT, 1.3F, 0.38F, false);
        }
        age++;
        float opening = 1F - open;
        if (age % 36 == 0) CineFx.shake(p.position(), 90F, 0.12F + 0.32F * opening * (state > 0 ? 1F : 0F) + 0.05F * seen, 50);     // a constant tremor, worse as it opens
        if (age % 78 == 17) {
            mc.level.playLocalSound(p.getX(), p.getY(), p.getZ(), SoundEvents.ENDER_DRAGON_GROWL, SoundSource.AMBIENT, 0.55F * open, 0.3F + r.nextFloat() * 0.15F, false);
            CineFx.shake(p.position(), 90F, 0.28F, 40);
        }
        if (age % 53 == 9) mc.level.playLocalSound(p.getX() + r.nextInt(30) - 15, p.getY(), p.getZ() + r.nextInt(30) - 15, SoundEvents.GENERIC_EXPLODE, SoundSource.AMBIENT, 0.55F * open, 0.28F + r.nextFloat() * 0.1F, false);
        if (age % 130 == 40) mc.level.playLocalSound(p.getX(), p.getY(), p.getZ(), SoundEvents.WITHER_AMBIENT, SoundSource.AMBIENT, 0.8F * open, 0.3F, false);
        if (state == 2 && seen > 0.05F) {
            if (age % 24 == 0) mc.level.playLocalSound(p.getX(), p.getY(), p.getZ(), SoundEvents.WARDEN_HEARTBEAT, SoundSource.AMBIENT, 1.6F, 0.6F, false);
            int n = Math.round(6 * seen);                                          // the souls he is reading gather round the one he sees
            for (int i = 0; i < n; i++) {
                double a = r.nextDouble() * Math.PI * 2, d = 0.5 + r.nextDouble() * 2.4;
                mc.level.addParticle(ParticleTypes.SOUL, p.getX() + Math.cos(a) * d, p.getY() + r.nextDouble() * 2.2, p.getZ() + Math.sin(a) * d, 0, 0.04 + r.nextDouble() * 0.05, 0);
            }
            if (r.nextInt(2) == 0) {
                double a = r.nextDouble() * Math.PI * 2, d = 1 + r.nextDouble() * 3;
                mc.level.addParticle(ParticleTypes.SOUL_FIRE_FLAME, p.getX() + Math.cos(a) * d, p.getY() + 0.2, p.getZ() + Math.sin(a) * d, 0, 0.05, 0);
            }
        }
        if (open > 0.3F && r.nextInt(3) == 0) {                                    // a faint rain of ash-blue motes in the dark
            double a = r.nextDouble() * Math.PI * 2, d = 4 + r.nextDouble() * 16;
            mc.level.addParticle(ParticleTypes.SOUL, p.getX() + Math.cos(a) * d, p.getY() + r.nextDouble() * 8 - 2, p.getZ() + Math.sin(a) * d, 0, 0.02 + r.nextDouble() * 0.03, 0);
        }
    }

    // ------------------------------------------------------------------ the fog, the dark

    @SubscribeEvent
    public static void fogColor(ViewportEvent.ComputeFogColor e) {
        float k = amount((float) e.getPartialTick());
        if (k <= 0.005F) return;
        e.setRed(Mth.lerp(k * 0.96F, e.getRed(), SKY_R * 1.8F));
        e.setGreen(Mth.lerp(k * 0.96F, e.getGreen(), SKY_G * 1.8F));
        e.setBlue(Mth.lerp(k * 0.96F, e.getBlue(), SKY_B * 1.5F));
    }

    @SubscribeEvent
    public static void fog(ViewportEvent.RenderFog e) {
        float k = amount((float) e.getPartialTick());
        if (k <= 0.005F || e.getCamera().getFluidInCamera() != FogType.NONE) return;
        float g = gaze((float) e.getPartialTick());
        float far = Mth.lerp(k, e.getFarPlaneDistance(), Math.min(e.getFarPlaneDistance(), 46F - 12F * g));
        e.setNearPlaneDistance(Mth.lerp(k, e.getNearPlaneDistance(), 0F));
        e.setFarPlaneDistance(far);
        e.setCanceled(true);
    }

    /** The light is taken off everything; a cold light falls from above on the one it sees, in time with the heartbeat. */
    @SubscribeEvent
    public static void wash(RenderGuiOverlayEvent.Pre e) {
        if (e.getOverlay() != VanillaGuiOverlay.VIGNETTE.type()) return;
        float pt = e.getPartialTick(), k = amount(pt), g = gaze(pt);
        if (k <= 0.01F) return;
        var gg = e.getGuiGraphics();
        int w = e.getWindow().getGuiScaledWidth(), h = e.getWindow().getGuiScaledHeight();
        gg.fill(0, 0, w, h, ((int) (k * (112 + 40 * g)) << 24) | 0x01030E);
        if (g > 0.02F) {
            float beat = 0.5F + 0.5F * Mth.sin((age + pt) * (Mth.TWO_PI / 24F));
            int a = (int) (g * (26 + 34 * beat));
            gg.fillGradient(0, 0, w, (int) (h * 0.6F), (a << 24) | 0x7AA8FF, 0x007AA8FF);
        }
    }

    // ------------------------------------------------------------------ the sky and the eye

    private static BufferBuilder bb;
    private static Matrix4f mat;
    private static float ca = 1F, sa;

    private static void vx(float u, float v, float r, float g, float b, float a) {
        float x = W * (u * ca - v * sa), z = W * (u * sa + v * ca);
        bb.vertex(mat, x, H0, z).color(r, g, b, a).endVertex();
    }

    private static float shapeK(float u) {
        float c = Mth.clamp(u, -1F, 1F);
        return (float) Math.pow(Math.max(0F, 1F - c * c), 0.9);
    }

    private static float top(float u, float lid) {
        return LIDH * lid * shapeK(u);
    }

    private static float bot(float u, float lid) {
        return -LIDH * 0.78F * lid * shapeK(u);
    }

    /** The lens's outline at angle index i. */
    private static float bu(int i) {
        return Mth.cos(i * Mth.TWO_PI / N);
    }

    private static float bv(int i, float lid) {
        float th = i * Mth.TWO_PI / N, u = Mth.cos(th);
        return Mth.sin(th) >= 0F ? top(u, lid) : bot(u, lid);
    }

    private interface Emit {
        void at(int seg, int ring);
    }

    private static void strips(int rings, int segs, Emit f) {
        for (int k = 0; k < rings; k++)
            for (int i = 0; i < segs; i++) {
                f.at(i, k);
                f.at(i + 1, k);
                f.at(i + 1, k + 1);
                f.at(i, k + 1);
            }
    }

    private static void begin() {
        bb = Tesselator.getInstance().getBuilder();
        bb.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
    }

    private static void end() {
        Tesselator.getInstance().end();
    }

    @SubscribeEvent
    public static void sky(RenderLevelStageEvent e) {
        if (e.getStage() != RenderLevelStageEvent.Stage.AFTER_SKY) return;
        float pt = e.getPartialTick(), k = amount(pt);
        if (k <= 0.005F) return;
        float g = gaze(pt), t = age + pt;
        mat = e.getPoseStack().last().pose();
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        dome(Math.min(0.975F, k * 1.1F));
        float lid = ease((k - 0.12F) / 0.88F) * (1F - 0.07F * Mth.sin(t * 0.37F) * (1F - ease(k)));        // the lids open, twitching as they go
        float ang = 0.3F + 0.3F * Mth.sin(t * 0.0021F);
        ca = Mth.cos(ang);
        sa = Mth.sin(ang);
        float pulse = 0.92F + 0.08F * Mth.sin(t * 0.11F), a = Math.min(1F, k * 1.6F);
        // where it looks: down at you. Unseen, the iris wanders the whole eye, searching; seen, it comes to rest on you
        float scanU = 0.42F * Mth.sin(t * 0.011F) + 0.09F * Mth.sin(t * 0.047F), scanV = 0.1F * Mth.sin(t * 0.017F);
        float lockU = 0.012F * Mth.sin(t * 0.31F), lockV = 0.01F * Mth.sin(t * 0.27F);
        float cu = Mth.lerp(g, scanU, lockU), cv = Mth.lerp(g, scanV, lockV);
        float bright = (0.85F + 0.4F * g) * pulse;
        if (lid > 0.01F) {
            halo(lid, a, 0.55F + 0.35F * g);
            rim(lid, a);
            sclera(lid, a, bright);
            veins(lid, a, cu, cv, t, g);
            iris(lid, a, cu, cv, t, bright, g);
            pupil(lid, a, cu, cv, g);
            glints(lid, a, cu, cv, t);
        } else seam(a, t);
        RenderSystem.defaultBlendFunc();
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
    }

    /** Dark, dark blue over everything the sky was. */
    private static void dome(float a) {
        float s = 80F;
        begin();
        float[][] cube = {
                {-s, s, -s, s, s, -s, s, s, s, -s, s, s, 1F}, {-s, -s, -s, -s, -s, s, s, -s, s, s, -s, -s, 0.5F},
                {-s, -s, -s, -s, s, -s, s, s, -s, s, -s, -s, 0.8F}, {-s, -s, s, s, -s, s, s, s, s, -s, s, s, 0.8F},
                {-s, -s, -s, -s, -s, s, -s, s, s, -s, s, -s, 0.8F}, {s, -s, -s, s, s, -s, s, s, s, s, -s, s, 0.8F}};
        for (float[] f : cube)
            for (int i = 0; i < 4; i++) bb.vertex(mat, f[i * 3], f[i * 3 + 1], f[i * 3 + 2]).color(SKY_R * f[12], SKY_G * f[12], Math.min(1F, SKY_B * f[12] * 1.1F), a).endVertex();
        end();
    }

    /** A cold light round the lids (added to the dark). */
    private static void halo(float lid, float a, float strength) {
        RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
        begin();
        strips(2, N, (i, ring) -> {
            float u = bu(i), v = bv(i, lid), sgn = Mth.sin(i * Mth.TWO_PI / N) >= 0F ? 1F : -1F;
            if (ring == 0) vx(u, v, 0.16F, 0.4F, 1F, 0.5F * a * strength * Math.min(1F, lid * 3F));
            else if (ring == 1) vx(u * 1.04F, v + sgn * (0.12F + 0.1F * LIDH) * shapeK(u) * 1.6F, 0.1F, 0.28F, 0.9F, 0.2F * a * strength * Math.min(1F, lid * 3F));
            else vx(u * 1.12F, v + sgn * 0.5F * (float) Math.sqrt(shapeK(u)), 0.03F, 0.1F, 0.5F, 0F);
        });
        end();
        RenderSystem.defaultBlendFunc();
    }

    /** The shadow of the eyelids' folds, dark against the glow. */
    private static void rim(float lid, float a) {
        begin();
        strips(1, N, (i, ring) -> {
            float u = bu(i), v = bv(i, lid), sgn = Mth.sin(i * Mth.TWO_PI / N) >= 0F ? 1F : -1F;
            if (ring == 0) vx(u, v, 0.0F, 0.004F, 0.03F, 0.97F * a);
            else vx(u * 1.03F, v + sgn * 0.09F * shapeK(u), 0.0F, 0.006F, 0.04F, 0F);
        });
        end();
    }

    private static void sclera(float lid, float a, float bright) {
        final int rings = 6;
        begin();
        strips(rings, N, (i, ring) -> {
            float r = (float) ring / rings, u = bu(i) * r, v = bv(i, lid) * r;
            float m = (float) Math.pow(r, 1.6F), c = 1F - m;                                // paler near the iris, deep blue at the lids
            float fib = 0.9F + 0.1F * Mth.sin(i * 1.7F + r * 9F);
            vx(u, v, (0.02F + 0.30F * c * c) * bright * fib, (0.05F + 0.46F * c * c) * bright * fib, (0.20F + 0.62F * c) * bright * fib, 0.97F * a);
        });
        end();
    }

    /** Pale veins running out from the iris to the lids. */
    private static void veins(float lid, float a, float cu, float cv, float t, float g) {
        RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
        begin();
        int count = 30;
        for (int n = 0; n < count; n++) {
            float th = (n + 0.37F * Mth.sin(n * 2.3F)) * Mth.TWO_PI / count;
            int bi = Math.floorMod(Math.round(th / Mth.TWO_PI * N), N);
            float eu = bu(bi) * 0.97F, ev = bv(bi, lid) * 0.97F, su = cu + Mth.cos(th) * 0.26F, sv = cv + Mth.sin(th) * 0.26F;
            int segs = 9;
            float lu = su, lv = sv;
            for (int s = 1; s <= segs; s++) {
                float f = (float) s / segs, wob = 0.014F * Mth.sin(f * 11F + n * 1.9F + t * 0.02F) * (1F - f * 0.5F);
                float nu = Mth.lerp(f, su, eu) - Mth.sin(th) * wob, nv = Mth.lerp(f, sv, ev) + Mth.cos(th) * wob;
                float w0 = 0.0042F * (1F - (f - 1F / segs)), w1 = 0.0042F * (1F - f), al = (0.34F + 0.2F * g) * a * (1F - (f - 1F / segs) * 0.85F), al1 = (0.34F + 0.2F * g) * a * (1F - f * 0.85F);
                vx(lu - w0, clampV(lu, lv, lid), 0.55F, 0.8F, 1F, al);
                vx(lu + w0, clampV(lu, lv, lid), 0.55F, 0.8F, 1F, al);
                vx(nu + w1, clampV(nu, nv, lid), 0.55F, 0.8F, 1F, al1);
                vx(nu - w1, clampV(nu, nv, lid), 0.55F, 0.8F, 1F, al1);
                lu = nu;
                lv = nv;
            }
        }
        end();
        RenderSystem.defaultBlendFunc();
    }

    private static float clampV(float u, float v, float lid) {
        return Mth.clamp(v, bot(u, lid), top(u, lid));
    }

    /** The iris: ringed, streaked, brighter toward the pupil; clipped by the lids. */
    private static void iris(float lid, float a, float cu, float cv, float t, float bright, float g) {
        final int segs = 72, rings = 7;
        final float ri = 0.24F * (1F + 0.06F * g);
        begin();
        strips(rings, segs, (i, ring) -> {
            float ph = i * Mth.TWO_PI / segs, r = (float) ring / rings;
            float u = cu + Mth.cos(ph) * ri * r, v = cv + Mth.sin(ph) * ri * r;
            float fib = 0.62F + 0.38F * (0.5F + 0.5F * Mth.sin(ph * 23F + 2F * Mth.sin(ph * 5F + t * 0.01F) + r * 6F)) + 0.12F * Mth.sin(ph * 61F + r * 17F);
            float rr, gg, b;
            if (r < 0.34F) {                                                              // by the pupil: nearly white
                float f = r / 0.34F;
                rr = Mth.lerp(f, 0.82F, 0.28F);
                gg = Mth.lerp(f, 0.97F, 0.78F);
                b = 1F;
            } else if (r < 0.86F) {
                float f = (r - 0.34F) / 0.52F;
                rr = Mth.lerp(f, 0.28F, 0.05F);
                gg = Mth.lerp(f, 0.78F, 0.42F);
                b = Mth.lerp(f, 1F, 0.86F);
            } else {                                                                      // the dark ring of the limbus
                float f = (r - 0.86F) / 0.14F;
                rr = Mth.lerp(f, 0.05F, 0.0F);
                gg = Mth.lerp(f, 0.42F, 0.05F);
                b = Mth.lerp(f, 0.86F, 0.24F);
            }
            float s = fib * bright;
            vx(u, clampV(u, v, lid), Math.min(1F, rr * s), Math.min(1F, gg * s), Math.min(1F, b * s), a);
        });
        end();
    }

    /** The pupil: a slit. Wider while it searches, a hair thin once it has found you. */
    private static void pupil(float lid, float a, float cu, float cv, float g) {
        final int segs = 40;
        float pw = Mth.lerp(g, 0.062F, 0.026F), ph = 0.24F * 0.92F;
        begin();
        strips(2, segs, (i, ring) -> {
            float p = i * Mth.TWO_PI / segs, s = ring == 0 ? 0F : ring == 1 ? 1F : 1.5F;
            float u = cu + Mth.cos(p) * pw * s, v = cv + Mth.sin(p) * ph * s;
            vx(u, clampV(u, v, lid), 0F, 0F, 0.005F, ring == 2 ? 0F : a);
        });
        end();
    }

    /** Soul-lights wheeling round the iris. */
    private static void glints(float lid, float a, float cu, float cv, float t) {
        RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
        begin();
        for (int n = 0; n < 16; n++) {
            float rad = 0.24F * (1.15F + 0.5F * ((n * 7) % 5) / 4F), sp = (n % 2 == 0 ? 1F : -1F) * (0.004F + 0.002F * (n % 3)), ph = n * 0.9F + t * sp;
            float u = cu + Mth.cos(ph) * rad, v = cv + Mth.sin(ph) * rad, sz = 0.011F + 0.005F * (n % 3);
            if (v > top(u, lid) || v < bot(u, lid)) continue;
            float al = (0.5F + 0.4F * Mth.sin(t * 0.13F + n)) * a;
            vx(u - sz, v - sz, 0.7F, 0.9F, 1F, al);
            vx(u + sz, v - sz, 0.7F, 0.9F, 1F, al);
            vx(u + sz, v + sz, 0.7F, 0.9F, 1F, al);
            vx(u - sz, v + sz, 0.7F, 0.9F, 1F, al);
        }
        end();
        RenderSystem.defaultBlendFunc();
    }

    /** The eye as it first begins: a seam of cold light in the dark, before the lids part. */
    private static void seam(float a, float t) {
        RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
        begin();
        float al = a * (0.3F + 0.2F * Mth.sin(t * 0.2F));
        for (int i = 0; i < N; i++) {
            float u0 = -1F + 2F * i / N, u1 = -1F + 2F * (i + 1) / N, h0 = 0.012F * shapeK(u0) + 0.001F, h1 = 0.012F * shapeK(u1) + 0.001F;
            vx(u0, -h0, 0.2F, 0.5F, 1F, 0F);
            vx(u1, -h1, 0.2F, 0.5F, 1F, 0F);
            vx(u1, 0F, 0.4F, 0.7F, 1F, al * shapeK(u1));
            vx(u0, 0F, 0.4F, 0.7F, 1F, al * shapeK(u0));
            vx(u0, 0F, 0.4F, 0.7F, 1F, al * shapeK(u0));
            vx(u1, 0F, 0.4F, 0.7F, 1F, al * shapeK(u1));
            vx(u1, h1, 0.2F, 0.5F, 1F, 0F);
            vx(u0, h0, 0.2F, 0.5F, 1F, 0F);
        }
        end();
        RenderSystem.defaultBlendFunc();
    }
}
