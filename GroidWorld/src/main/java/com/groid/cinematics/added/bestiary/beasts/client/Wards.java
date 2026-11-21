/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  com.mojang.blaze3d.vertex.VertexConsumer
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.multiplayer.ClientLevel
 *  net.minecraft.client.particle.Particle
 *  net.minecraft.client.particle.ParticleProvider
 *  net.minecraft.client.renderer.MultiBufferSource$BufferSource
 *  net.minecraft.client.renderer.RenderType
 *  net.minecraft.core.BlockPos
 *  net.minecraft.util.Mth
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.phys.Vec3
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  org.joml.Matrix4f
 */
package com.groid.cinematics.added.bestiary.beasts.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.groid.cinematics.added.bestiary.beasts.Glow;
import com.groid.cinematics.added.bestiary.neo.fml.common.EventBusSubscriber;
import com.groid.cinematics.added.bestiary.neo.neoforge.client.event.ClientTickEvent;
import com.groid.cinematics.added.bestiary.neo.neoforge.client.event.RenderLevelStageEvent;
import com.groid.cinematics.added.bestiary.v21.Vtx;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.joml.Matrix4f;

@EventBusSubscriber(modid="bestiary", value={Dist.CLIENT})
public final class Wards {
    private static final Map<Long, Ward> WARDS = new HashMap<Long, Ward>();

    private Wards() {
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post e) {
        if (Minecraft.getInstance().level == null) {
            WARDS.clear();
            return;
        }
        if (Minecraft.getInstance().isPaused()) {
            return;
        }
        WARDS.values().removeIf(w -> {
            ++w.age;
            return --w.life <= 0;
        });
    }

    @SubscribeEvent
    public static void render(RenderLevelStageEvent e) {
        if (e.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || WARDS.isEmpty()) {
            return;
        }
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }
        Vec3 cam = e.getCamera().getPosition();
        float pt = e.getPartialTick().getGameTimeDeltaPartialTick(false);
        MultiBufferSource.BufferSource buf = Minecraft.getInstance().renderBuffers().bufferSource();
        VertexConsumer vc = buf.getBuffer(RenderType.lightning());
        Matrix4f m = new PoseStack().last().pose();
        for (Ward w : WARDS.values()) {
            float t = (float)w.age + pt;
            float fade = Math.min(1.0f, (float)w.life / 4.0f) * Math.min(1.0f, t / 6.0f);
            float r = (float)(w.colour >> 16 & 0xFF) / 255.0f;
            float g = (float)(w.colour >> 8 & 0xFF) / 255.0f;
            float b = (float)(w.colour & 0xFF) / 255.0f;
            Vec3 top = w.at.add(0.0, 0.9, 0.0);
            Wards.sigil(vc, m, top.subtract(cam), t, r, g, b, fade);
            Entity x = level.getEntity(w.id);
            if (x == null) continue;
            Vec3 to = x.getPosition(pt).add(0.0, (double)x.getBbHeight() * 0.6, 0.0);
            Wards.band(vc, m, top.subtract(cam), to.subtract(cam), t, r, g, b, fade);
        }
        buf.endBatch(RenderType.lightning());
    }

    private static void sigil(VertexConsumer vc, Matrix4f m, Vec3 c, float t, float r, float g, float b, float a) {
        for (int ring = 0; ring < 2; ++ring) {
            double rad = ring == 0 ? 0.75 : 0.5;
            double spin = (ring == 0 ? 1.0 : -1.6) * (double)t * 0.05;
            double tilt = ring == 0 ? 0.25 : -0.35;
            double y = ring == 0 ? 0.0 : 0.18;
            int n = ring == 0 ? 9 : 6;
            for (int k = 0; k < n; ++k) {
                double a0 = spin + (double)k * Math.PI * 2.0 / (double)n;
                double a1 = a0 + Math.PI * 2 / (double)n * 0.62;
                Vec3 prev = null;
                for (int s = 0; s <= 4; ++s) {
                    double ang = Mth.lerp((double)((double)s / 4.0), (double)a0, (double)a1);
                    Vec3 p = c.add(Math.cos(ang) * rad, y + Math.sin(ang) * rad * tilt, Math.sin(ang) * rad);
                    if (prev != null) {
                        Wards.layered(vc, m, prev, p, 0.035f, r, g, b, a);
                    }
                    prev = p;
                }
            }
        }
        for (int i = 0; i < 3; ++i) {
            float s = 0.18f + (float)i * 0.12f + 0.03f * Mth.sin((float)(t * 0.3f));
            Vec3 d = c.normalize();
            Vec3 u = new Vec3(0.0, 1.0, 0.0).cross(d).normalize().scale((double)s);
            Vec3 v = d.cross(u).normalize().scale((double)s);
            Wards.quad(vc, m, c.subtract(u).subtract(v), c.add(u).subtract(v), c.add(u).add(v), c.subtract(u).add(v), Wards.mix(r, 1.0f, 0.5f), Wards.mix(g, 1.0f, 0.5f), Wards.mix(b, 1.0f, 0.5f), 0.22f * a);
        }
    }

    private static void band(VertexConsumer vc, Matrix4f m, Vec3 a, Vec3 z, float t, float r, float g, float b, float al) {
        int i;
        Vec3 d = z.subtract(a);
        double len = d.length();
        if (len < 0.5) {
            return;
        }
        Vec3 dir = d.scale(1.0 / len);
        Vec3 u = dir.cross(new Vec3(0.0, 1.0, 0.0));
        if (u.lengthSqr() < 1.0E-4) {
            u = dir.cross(new Vec3(1.0, 0.0, 0.0));
        }
        u = u.normalize();
        Vec3 v = dir.cross(u).normalize();
        int n = Math.max(8, (int)(len * 3.0));
        double sag = Math.min(1.2, len * 0.06);
        Vec3[] core = new Vec3[n + 1];
        for (i = 0; i <= n; ++i) {
            double s = (double)i / (double)n;
            core[i] = a.add(d.scale(s)).add(0.0, -Math.sin(s * Math.PI) * sag, 0.0);
        }
        for (i = 0; i < n; ++i) {
            Wards.ribbon(vc, m, core[i], core[i + 1], 0.09f, r, g, b, 0.25f * al);
            Wards.ribbon(vc, m, core[i], core[i + 1], 0.03f, Wards.mix(r, 1.0f, 0.6f), Wards.mix(g, 1.0f, 0.6f), Wards.mix(b, 1.0f, 0.6f), 0.9f * al);
        }
        for (int strand = 0; strand < 2; ++strand) {
            Vec3 prev = null;
            for (int i2 = 0; i2 <= n; ++i2) {
                double s = (double)i2 / (double)n;
                double ang = s * len * 2.2 - (double)t * 0.35 + (double)strand * Math.PI;
                double rad = 0.16 * Math.sin(s * Math.PI) + 0.04;
                Vec3 p = core[i2].add(u.scale(Math.cos(ang) * rad)).add(v.scale(Math.sin(ang) * rad));
                if (prev != null) {
                    Wards.ribbon(vc, m, prev, p, 0.025f, r, g, b, 0.75f * al);
                }
                prev = p;
            }
        }
        for (int k = 0; k < 3; ++k) {
            double s = ((double)t * 0.04 + (double)k / 3.0) % 1.0;
            int i3 = (int)(s * (double)n);
            Vec3 p = core[Math.min(n, i3)];
            Vec3 q = core[Math.min(n, i3 + 1)];
            Wards.ribbon(vc, m, p, q, 0.13f, Wards.mix(r, 1.0f, 0.7f), Wards.mix(g, 1.0f, 0.7f), Wards.mix(b, 1.0f, 0.7f), 0.8f * al);
        }
    }

    private static float mix(float a, float b, float k) {
        return a + (b - a) * k;
    }

    private static void layered(VertexConsumer vc, Matrix4f m, Vec3 a, Vec3 b, float w, float r, float g, float bl, float al) {
        Wards.ribbon(vc, m, a, b, w * 2.4f, r, g, bl, 0.25f * al);
        Wards.ribbon(vc, m, a, b, w * 0.8f, Wards.mix(r, 1.0f, 0.6f), Wards.mix(g, 1.0f, 0.6f), Wards.mix(bl, 1.0f, 0.6f), 0.9f * al);
    }

    private static void ribbon(VertexConsumer vc, Matrix4f m, Vec3 a, Vec3 b, float w, float r, float g, float bl, float al) {
        Vec3 side = b.subtract(a).cross(a.add(b).scale(0.5)).normalize().scale((double)w);
        if (!Double.isFinite(side.x)) {
            return;
        }
        Wards.quad(vc, m, a.subtract(side), a.add(side), b.add(side), b.subtract(side), r, g, bl, al);
    }

    private static void quad(VertexConsumer vc, Matrix4f m, Vec3 p0, Vec3 p1, Vec3 p2, Vec3 p3, float r, float g, float b, float a) {
        for (Vec3 p : new Vec3[]{p0, p1, p2, p3, p3, p2, p1, p0}) {
            Vtx.of(vc).addVertex(m, (float)p.x, (float)p.y, (float)p.z).setColor(r, g, b, a).end();
        }
    }

    private static final class Ward {
        Vec3 at;
        int id;
        int colour;
        int life;
        int age;

        private Ward() {
        }
    }

    public record Provider() implements ParticleProvider<Glow>
    {
        public Particle createParticle(Glow o, ClientLevel level, double x, double y, double z, double vx, double vy, double vz) {
            long key = BlockPos.containing((double)x, (double)y, (double)z).asLong();
            Ward w = WARDS.computeIfAbsent(key, k -> new Ward());
            w.at = new Vec3(x, y, z);
            w.id = (int)o.size();
            w.colour = o.colour();
            w.life = 12;
            return null;
        }
    }
}

