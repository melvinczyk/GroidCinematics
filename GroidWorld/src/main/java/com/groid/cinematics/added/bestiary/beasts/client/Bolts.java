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
 *  net.minecraft.util.RandomSource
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
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.joml.Matrix4f;

@EventBusSubscriber(modid="bestiary", value={Dist.CLIENT})
public final class Bolts {
    private static final List<Bolt> BOLTS = new ArrayList<Bolt>();
    private static final List<Rift> RIFTS = new ArrayList<Rift>();

    private Bolts() {
    }

    public static void add(Vec3 from, Vec3 to, float width) {
        if (BOLTS.size() > 200) {
            return;
        }
        Bolt b = new Bolt();
        b.from = from;
        b.to = to;
        b.width = width;
        b.seed = RandomSource.create().nextLong();
        b.life = 7;
        Bolts.shape(b);
        BOLTS.add(b);
    }

    private static void shape(Bolt b) {
        RandomSource r = RandomSource.create((long)(b.seed + (long)(b.age / 2)));
        b.paths.clear();
        Vec3[] main = Bolts.jag(b.from, b.to, r, 0.16);
        b.paths.add(main);
        int forks = b.from.distanceTo(b.to) < 2.5 ? 0 : 1 + r.nextInt(2);
        for (int f = 0; f < forks && main.length > 4; ++f) {
            Vec3 start = main[1 + r.nextInt(main.length - 3)];
            Vec3 d = b.to.subtract(b.from);
            Vec3 end = start.add(d.scale(0.25 + r.nextDouble() * 0.2)).add(r.nextGaussian() * 0.6, r.nextGaussian() * 0.6, r.nextGaussian() * 0.6);
            b.paths.add(Bolts.jag(start, end, r, 0.2));
        }
    }

    private static Vec3[] jag(Vec3 a, Vec3 b, RandomSource r, double rough) {
        ArrayList<Vec3> pts = new ArrayList<Vec3>(List.of(a, b));
        double off = a.distanceTo(b) * rough;
        for (int pass = 0; pass < 4 && pts.size() < 40; ++pass) {
            ArrayList<Vec3> next = new ArrayList<Vec3>();
            for (int i = 0; i < pts.size() - 1; ++i) {
                Vec3 p = (Vec3)pts.get(i);
                Vec3 q = (Vec3)pts.get(i + 1);
                next.add(p);
                next.add(p.lerp(q, 0.5).add(r.nextGaussian() * off, r.nextGaussian() * off, r.nextGaussian() * off));
            }
            next.add((Vec3)pts.get(pts.size() - 1));
            pts = next;
            off *= 0.55;
        }
        return pts.toArray(new Vec3[0]);
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post e) {
        if (Minecraft.getInstance().level == null) {
            BOLTS.clear();
            return;
        }
        if (Minecraft.getInstance().isPaused()) {
            return;
        }
        BOLTS.removeIf(b -> {
            ++b.age;
            if (b.age % 2 == 0) {
                Bolts.shape(b);
            }
            return b.age >= b.life;
        });
    }

    @SubscribeEvent
    public static void render(RenderLevelStageEvent e) {
        if (e.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || BOLTS.isEmpty()) {
            return;
        }
        Vec3 cam = e.getCamera().getPosition();
        MultiBufferSource.BufferSource buf = Minecraft.getInstance().renderBuffers().bufferSource();
        VertexConsumer vc = buf.getBuffer(RenderType.lightning());
        Matrix4f m = new PoseStack().last().pose();
        float[][] layers = new float[][]{{2.6f, 0.3f, 0.45f, 1.0f, 0.22f}, {1.5f, 0.55f, 0.72f, 1.0f, 0.45f}, {0.55f, 0.95f, 0.97f, 1.0f, 1.0f}};
        for (Bolt b : BOLTS) {
            float fade = b.age < b.life - 3 ? 1.0f : (float)(b.life - b.age) / 3.0f;
            for (int p = 0; p < b.paths.size(); ++p) {
                Vec3[] pts = b.paths.get(p);
                float w0 = b.width * 0.08f * (p == 0 ? 1.0f : 0.6f);
                for (float[] L : layers) {
                    for (int i = 0; i < pts.length - 1; ++i) {
                        float taper = 1.0f - 0.5f * (float)i / (float)pts.length;
                        Bolts.ribbon(vc, m, pts[i].subtract(cam), pts[i + 1].subtract(cam), w0 * L[0] * taper, L[1], L[2], L[3], L[4] * fade);
                    }
                }
            }
        }
        buf.endBatch(RenderType.lightning());
    }

    private static void ribbon(VertexConsumer vc, Matrix4f m, Vec3 a, Vec3 b, float w, float r, float g, float bl, float al) {
        Vec3 d = b.subtract(a);
        Vec3 side = d.cross(a.add(b).scale(0.5)).normalize().scale((double)w);
        if (!Double.isFinite(side.x)) {
            return;
        }
        Vtx.of(vc).addVertex(m, (float)(a.x - side.x), (float)(a.y - side.y), (float)(a.z - side.z)).setColor(r, g, bl, al).end();
        Vtx.of(vc).addVertex(m, (float)(a.x + side.x), (float)(a.y + side.y), (float)(a.z + side.z)).setColor(r, g, bl, al).end();
        Vtx.of(vc).addVertex(m, (float)(b.x + side.x), (float)(b.y + side.y), (float)(b.z + side.z)).setColor(r, g, bl, al).end();
        Vtx.of(vc).addVertex(m, (float)(b.x - side.x), (float)(b.y - side.y), (float)(b.z - side.z)).setColor(r, g, bl, al).end();
        Vtx.of(vc).addVertex(m, (float)(b.x - side.x), (float)(b.y - side.y), (float)(b.z - side.z)).setColor(r, g, bl, al).end();
        Vtx.of(vc).addVertex(m, (float)(b.x + side.x), (float)(b.y + side.y), (float)(b.z + side.z)).setColor(r, g, bl, al).end();
        Vtx.of(vc).addVertex(m, (float)(a.x + side.x), (float)(a.y + side.y), (float)(a.z + side.z)).setColor(r, g, bl, al).end();
        Vtx.of(vc).addVertex(m, (float)(a.x - side.x), (float)(a.y - side.y), (float)(a.z - side.z)).setColor(r, g, bl, al).end();
    }

    @SubscribeEvent
    public static void tickRifts(ClientTickEvent.Post e) {
        if (Minecraft.getInstance().level == null) {
            RIFTS.clear();
            return;
        }
        if (!Minecraft.getInstance().isPaused()) {
            RIFTS.removeIf(r -> ++r.age >= r.life);
        }
    }

    @SubscribeEvent
    public static void renderRifts(RenderLevelStageEvent e) {
        if (e.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || RIFTS.isEmpty()) {
            return;
        }
        Vec3 cam = e.getCamera().getPosition();
        float pt = e.getPartialTick().getGameTimeDeltaPartialTick(false);
        MultiBufferSource.BufferSource buf = Minecraft.getInstance().renderBuffers().bufferSource();
        VertexConsumer vc = buf.getBuffer(RenderType.lightning());
        Matrix4f m = new PoseStack().last().pose();
        for (Rift r : RIFTS) {
            Vec3 p;
            float t = (float)r.age + pt;
            float open = Math.min(1.0f, t / 6.0f) * Math.min(1.0f, ((float)r.life - t) / 6.0f);
            if (open <= 0.0f) continue;
            Vec3 c = r.at.subtract(cam);
            Vec3 dir = c.normalize();
            Vec3 right = new Vec3(0.0, 1.0, 0.0).cross(dir).normalize();
            Vec3 up = dir.cross(right).normalize();
            double rx = 0.95 * (double)open;
            double ry = 1.45 * (double)open;
            BiFunction<Double, Double, Vec3> at = (a, k) -> c.add(right.scale(Math.cos(a) * rx * k)).add(up.scale(Math.sin(a) * ry * k));
            float[][] glow = new float[][]{{1.0f, 0.1f, 0.18f, 0.75f, 0.35f}, {0.8f, 0.15f, 0.3f, 0.9f, 0.3f}, {0.55f, 0.3f, 0.5f, 1.0f, 0.3f}, {0.3f, 0.5f, 0.7f, 1.0f, 0.18f}};
            int n = 28;
            for (float[] g : glow) {
                for (int i = 0; i < n; ++i) {
                    double a0 = (double)i * Math.PI * 2.0 / (double)n + (double)t * 0.05;
                    double a1 = (double)(i + 1) * Math.PI * 2.0 / (double)n + (double)t * 0.05;
                    p = at.apply(a0, Double.valueOf(g[0]));
                    Vec3 q = at.apply(a1, Double.valueOf(g[0]));
                    Bolts.tri(vc, m, c, p, q, g[1], g[2], g[3], g[4] * open);
                }
            }
            RandomSource rnd = RandomSource.create((long)(r.seed + (long)(r.age / 2)));
            Vec3 prev = null;
            Vec3 first = null;
            for (int i = 0; i <= 36; ++i) {
                Vec3 p2;
                double a2 = (double)i * Math.PI * 2.0 / 36.0;
                Vec3 vec3 = p2 = i == 36 ? first : at.apply(a2, 1.0 + rnd.nextGaussian() * 0.06);
                if (prev != null) {
                    Bolts.layered(vc, m, prev, p2, 0.07f * open, 1.0f);
                }
                if (first == null) {
                    first = p2;
                }
                prev = p2;
            }
            for (int arm = 0; arm < 3; ++arm) {
                prev = null;
                for (int i = 0; i <= 14; ++i) {
                    double k2 = 1.0 - (double)i / 14.0 * 0.9;
                    double a3 = (double)arm * Math.PI * 2.0 / 3.0 - (double)t * 0.22 + (1.0 - k2) * 3.2 + rnd.nextGaussian() * 0.08;
                    p = at.apply(a3, k2);
                    if (prev != null) {
                        Bolts.layered(vc, m, prev, p, 0.045f * open * (float)k2, 0.85f);
                    }
                    prev = p;
                }
            }
        }
        buf.endBatch(RenderType.lightning());
    }

    private static void layered(VertexConsumer vc, Matrix4f m, Vec3 a, Vec3 b, float w, float al) {
        Bolts.ribbon(vc, m, a, b, w * 2.6f, 0.3f, 0.45f, 1.0f, 0.22f * al);
        Bolts.ribbon(vc, m, a, b, w * 1.5f, 0.55f, 0.72f, 1.0f, 0.45f * al);
        Bolts.ribbon(vc, m, a, b, w * 0.55f, 0.95f, 0.97f, 1.0f, al);
    }

    private static void tri(VertexConsumer vc, Matrix4f m, Vec3 c, Vec3 p, Vec3 q, float r, float g, float b, float a) {
        Vec3[][] vec3ArrayArray = new Vec3[][]{{c, p, q, q}, {c, q, p, p}};
        int n = vec3ArrayArray.length;
        for (int i = 0; i < n; ++i) {
            Vec3[] w;
            for (Vec3 v : w = vec3ArrayArray[i]) {
                Vtx.of(vc).addVertex(m, (float)v.x, (float)v.y, (float)v.z).setColor(r, g, b, a).end();
            }
        }
    }

    private static final class Bolt {
        Vec3 from;
        Vec3 to;
        long seed;
        int age;
        int life;
        float width;
        List<Vec3[]> paths = new ArrayList<Vec3[]>();

        private Bolt() {
        }
    }

    private static final class Rift {
        Vec3 at;
        int age;
        int life;
        long seed;

        private Rift() {
        }
    }

    public record Provider() implements ParticleProvider<Glow>
    {
        public Particle createParticle(Glow o, ClientLevel level, double x, double y, double z, double vx, double vy, double vz) {
            Bolts.add(new Vec3(x, y, z), new Vec3(x + vx, y + vy, z + vz), Math.max(0.3f, o.size()));
            return null;
        }
    }

    public record RiftProvider() implements ParticleProvider<Glow>
    {
        public Particle createParticle(Glow o, ClientLevel level, double x, double y, double z, double vx, double vy, double vz) {
            Rift r = new Rift();
            r.at = new Vec3(x, y, z);
            r.life = Math.max(10, o.colour());
            r.seed = level.getRandom().nextLong();
            RIFTS.add(r);
            return null;
        }
    }
}

