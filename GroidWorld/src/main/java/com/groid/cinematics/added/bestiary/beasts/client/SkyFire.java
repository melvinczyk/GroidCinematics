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
 *  net.minecraft.client.resources.sounds.AbstractSoundInstance
 *  net.minecraft.client.resources.sounds.SoundInstance
 *  net.minecraft.client.resources.sounds.SoundInstance$Attenuation
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.Position
 *  net.minecraft.core.Vec3i
 *  net.minecraft.core.particles.ParticleOptions
 *  net.minecraft.core.particles.ParticleTypes
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.sounds.SoundEvent
 *  net.minecraft.sounds.SoundEvents
 *  net.minecraft.sounds.SoundSource
 *  net.minecraft.util.Mth
 *  net.minecraft.util.RandomSource
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.LightningBolt
 *  net.minecraft.world.level.biome.Biome
 *  net.minecraft.world.level.levelgen.Heightmap$Types
 *  net.minecraft.world.phys.Vec3
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.client.event.sound.PlaySoundEvent
 *  net.minecraftforge.event.entity.EntityJoinLevelEvent
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  org.joml.Matrix4f
 *  org.slf4j.LoggerFactory
 */
package com.groid.cinematics.added.bestiary.beasts.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.groid.cinematics.added.bestiary.beasts.Glow;
import com.groid.cinematics.added.bestiary.client.fx.FxRenderTypes;
import com.groid.cinematics.added.bestiary.neo.fml.common.EventBusSubscriber;
import com.groid.cinematics.added.bestiary.neo.neoforge.client.event.ClientTickEvent;
import com.groid.cinematics.added.bestiary.neo.neoforge.client.event.RenderLevelStageEvent;
import com.groid.cinematics.added.bestiary.v21.Vtx;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.resources.sounds.AbstractSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Position;
import net.minecraft.core.Vec3i;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.sound.PlaySoundEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.joml.Matrix4f;
import org.slf4j.LoggerFactory;

@EventBusSubscriber(modid="bestiary", value={Dist.CLIENT})
public final class SkyFire {
    public static final String[] COLOURS = new String[]{"white", "violet", "red", "green"};
    private static final float[][] CORE = new float[][]{{1.0f, 1.0f, 1.0f}, {0.97f, 0.9f, 1.0f}, {1.0f, 0.9f, 0.8f}, {0.9f, 1.0f, 0.92f}};
    private static final float[][] HALO = new float[][]{{0.55f, 0.62f, 1.0f}, {0.66f, 0.38f, 1.0f}, {1.0f, 0.4f, 0.25f}, {0.3f, 1.0f, 0.48f}};
    public static final int GROUND = 0;
    public static final int CLOUD = 1;
    public static final int CRAWL = 2;
    private static final List<Strike> STRIKES = new ArrayList<Strike>();
    private static final int MAX = 24;
    private static int quiet = 60;
    private static final double BLOCKS_PER_TICK = 17.15;
    private static final List<Pending> SOUNDS = new ArrayList<Pending>();
    private static final boolean PROF = Boolean.getBoolean("skyfire.prof");
    private static final boolean OFF = Boolean.getBoolean("skyfire.off");
    private static long profNs;
    private static int profFrames;

    private SkyFire() {
    }

    static float cloudY(ClientLevel l, double y) {
        float c = l.effects().getCloudHeight();
        return Float.isNaN(c) ? (float)y + 90.0f : Math.max(c, (float)y + 45.0f);
    }

    static int naturalColour(ClientLevel l, BlockPos at, RandomSource r) {
        float temp = ((Biome)l.getBiome(at).value()).getBaseTemperature();
        int roll = r.nextInt(100);
        if (temp > 1.5f) {
            return roll < 30 ? 2 : (roll < 36 ? 1 : 0);
        }
        if (temp < 0.15f) {
            return roll < 8 ? 3 : (roll < 14 ? 1 : 0);
        }
        return roll < 8 ? 1 : (roll < 12 ? 2 : (roll < 14 ? 3 : 0));
    }

    static Strike ground(ClientLevel l, Vec3 g, long seed, int colour) {
        int i;
        RandomSource r = RandomSource.create((long)seed);
        Strike s = new Strike();
        s.kind = 0;
        s.colour = colour;
        s.ground = g;
        float cy = SkyFire.cloudY(l, g.y);
        double h = (double)cy - g.y;
        s.top = new Vec3(g.x + r.nextGaussian() * h * 0.18, (double)(cy + 2.0f), g.z + r.nextGaussian() * h * 0.18);
        Path main = SkyFire.walk(s.top, g, r, 2.6, 0.55, true);
        double floor = l.getHeight(Heightmap.Types.MOTION_BLOCKING, Mth.floor((double)g.x), Mth.floor((double)g.z));
        if (floor < g.y - 4.0) {
            Path on = SkyFire.walk(g, new Vec3(g.x + r.nextGaussian() * 4.0, floor, g.z + r.nextGaussian() * 4.0), r, 2.6, 0.55, true);
            Path both = new Path();
            both.pts = (Vec3[])Stream.concat(Arrays.stream(main.pts), Arrays.stream(on.pts).skip(1L)).toArray(Vec3[]::new);
            both.arrive = new float[both.pts.length];
            for (i = 0; i < both.pts.length; ++i) {
                both.arrive[i] = i < main.pts.length ? main.arrive[i] * 0.7f : 0.7f + 0.3f * on.arrive[i - main.pts.length + 1];
            }
            main = both;
            g = s.ground = main.pts[main.pts.length - 1];
        }
        main.w = 1.6f;
        s.paths.add(main);
        int n = 6 + r.nextInt(9);
        for (int i2 = 0; i2 < n; ++i2) {
            SkyFire.branch(s, main, r, 0.05f, 0.85f, 1, h);
        }
        s.leader = 3.0f;
        int more = r.nextInt(10) < 2 ? 0 : 1 + r.nextInt(4);
        s.strokes = new float[1 + more];
        s.strokes[0] = s.leader;
        for (i = 1; i < s.strokes.length; ++i) {
            s.strokes[i] = s.strokes[i - 1] + 1.2f + r.nextFloat() * 2.2f;
        }
        float last = s.strokes[s.strokes.length - 1];
        s.glowEnd = r.nextInt(10) < 3 ? last + 3.0f + r.nextFloat() * 4.0f : last;
        Disc d = new Disc();
        d.at = new Vec3(s.top.x, (double)cy - 0.4, s.top.z);
        d.r = (float)(20.0 + h * 0.25);
        d.t0 = s.leader;
        d.dur = last - s.leader + 2.0f;
        s.discs.add(d);
        Disc lit = new Disc();
        lit.at = g.add(0.0, 0.15, 0.0);
        lit.r = 16.0f;
        lit.t0 = s.leader;
        lit.dur = d.dur;
        s.discs.add(lit);
        s.life = (int)Math.ceil(Math.max(s.glowEnd, last) + 5.0f);
        return s;
    }

    private static void branch(Strike s, Path from, RandomSource r, float lo, float hi, int depth, double h) {
        int i = (int)((lo + r.nextFloat() * (hi - lo)) * (float)(from.pts.length - 1));
        Vec3 start = from.pts[i];
        double len = h * (0.12 + r.nextDouble() * 0.22) / (double)depth;
        double a = r.nextDouble() * Math.PI * 2.0;
        double down = Math.toRadians(25.0 + r.nextDouble() * 40.0);
        Vec3 dir = new Vec3(Math.cos(a) * Math.sin(down), -Math.cos(down), Math.sin(a) * Math.sin(down));
        Path b = SkyFire.walk(start, start.add(dir.scale(len)), r, 1.8, 0.7, false);
        float t0 = from.arrive[i];
        for (int k = 0; k < b.arrive.length; ++k) {
            b.arrive[k] = t0 + b.arrive[k] * (float)(len / h);
        }
        b.w = 0.45f / (float)depth;
        b.depth = depth;
        s.paths.add(b);
        if (depth < 3) {
            int sub = r.nextInt(3);
            for (int k = 0; k < sub; ++k) {
                SkyFire.branch(s, b, r, 0.2f, 0.8f, depth + 1, h);
            }
        }
    }

    private static Path walk(Vec3 a, Vec3 b, RandomSource r, double step, double wander, boolean exact) {
        Vec3 to;
        double left;
        ArrayList<Vec3> pts = new ArrayList<Vec3>();
        pts.add(a);
        Vec3 p = a;
        Vec3 prev = b.subtract(a).normalize();
        double total = a.distanceTo(b);
        for (int guard = 0; guard < 400 && !((left = (to = b.subtract(p)).length()) < step * 1.5); ++guard) {
            Vec3 jitter = new Vec3(r.nextGaussian(), r.nextGaussian(), r.nextGaussian()).scale(wander);
            Vec3 d = to.normalize().scale(0.55).add(prev.scale(0.45)).add(jitter).normalize();
            double st = step * (0.5 + r.nextDouble());
            p = p.add(d.scale(st));
            prev = d;
            pts.add(p);
        }
        pts.add(exact ? b : p.add(b.subtract(p).scale(0.5)));
        ArrayList<Vec3> fine = new ArrayList<Vec3>();
        for (int i = 0; i < pts.size() - 1; ++i) {
            Vec3 x = (Vec3)pts.get(i);
            Vec3 y = (Vec3)pts.get(i + 1);
            fine.add(x);
            double o = x.distanceTo(y) * 0.18;
            fine.add(x.lerp(y, 0.5).add(r.nextGaussian() * o, r.nextGaussian() * o, r.nextGaussian() * o));
        }
        fine.add((Vec3)pts.get(pts.size() - 1));
        Path path = new Path();
        path.pts = fine.toArray(new Vec3[0]);
        path.arrive = new float[path.pts.length];
        double run = 0.0;
        for (int i = 1; i < path.pts.length; ++i) {
            path.arrive[i] = (float)Math.min(1.0, (run += path.pts[i].distanceTo(path.pts[i - 1])) / Math.max(1.0, total));
        }
        return path;
    }

    static Strike cloud(ClientLevel l, Vec3 at, long seed, int colour) {
        RandomSource r = RandomSource.create((long)seed);
        Strike s = new Strike();
        s.kind = 1;
        s.colour = colour;
        float cy = SkyFire.cloudY(l, at.y);
        s.top = new Vec3(at.x, (double)cy, at.z);
        int n = 3 + r.nextInt(4);
        float t = 0.0f;
        for (int i = 0; i < n; ++i) {
            Disc d = new Disc();
            d.at = new Vec3(at.x + r.nextGaussian() * 30.0, (double)cy - 0.4, at.z + r.nextGaussian() * 30.0);
            d.r = 18.0f + r.nextFloat() * 40.0f;
            d.t0 = t;
            d.dur = 1.5f + r.nextFloat() * 3.0f;
            t += r.nextFloat() * 2.5f;
            s.discs.add(d);
        }
        s.strokes = new float[0];
        s.life = (int)t + 8;
        return s;
    }

    static Strike crawl(ClientLevel l, Vec3 at, long seed, int colour) {
        int i;
        RandomSource r = RandomSource.create((long)seed);
        Strike s = new Strike();
        s.kind = 2;
        s.colour = colour;
        float cy = SkyFire.cloudY(l, at.y);
        double len = 120.0 + r.nextDouble() * 140.0;
        double a = r.nextDouble() * Math.PI * 2.0;
        Vec3 o = new Vec3(at.x, (double)(cy - 3.0f) - r.nextDouble() * 6.0, at.z);
        Vec3 end = o.add(Math.cos(a) * len, -r.nextDouble() * 8.0, Math.sin(a) * len);
        s.top = o;
        Path main = SkyFire.walk(o, end, r, 4.0, 0.5, true);
        SkyFire.flatten(main, o.y);
        main.w = 0.8f;
        s.paths.add(main);
        int n = 10 + r.nextInt(10);
        for (i = 0; i < n; ++i) {
            SkyFire.sideBranch(s, main, r, 1, len);
        }
        s.leader = 9.0f;
        s.strokes = new float[]{s.leader, s.leader + 2.0f + r.nextFloat() * 3.0f};
        s.glowEnd = s.strokes[1] + 2.0f;
        for (i = 0; i < 4; ++i) {
            Disc d = new Disc();
            Vec3 p = main.pts[(int)((double)main.pts.length * ((double)i + 0.5) / 4.0)];
            d.at = new Vec3(p.x, (double)cy - 0.4, p.z);
            d.r = 25.0f + r.nextFloat() * 20.0f;
            d.t0 = s.leader * ((float)i + 0.5f) / 4.0f;
            d.dur = s.glowEnd - d.t0;
            s.discs.add(d);
        }
        s.life = (int)s.glowEnd + 6;
        return s;
    }

    private static void sideBranch(Strike s, Path from, RandomSource r, int depth, double total) {
        int k;
        int i = 1 + r.nextInt(from.pts.length - 2);
        Vec3 start = from.pts[i];
        Vec3 along = from.pts[Math.min(from.pts.length - 1, i + 1)].subtract(start).normalize();
        double len = total * (0.08 + r.nextDouble() * 0.18) / (double)depth;
        double turn = (double)(r.nextBoolean() ? 1 : -1) * Math.toRadians(30.0 + r.nextDouble() * 50.0);
        Vec3 dir = new Vec3(along.x * Math.cos(turn) - along.z * Math.sin(turn), -0.05 - r.nextDouble() * 0.15, along.x * Math.sin(turn) + along.z * Math.cos(turn)).normalize();
        Path b = SkyFire.walk(start, start.add(dir.scale(len)), r, 3.0, 0.55, false);
        SkyFire.flatten(b, start.y);
        float t0 = from.arrive[i];
        for (k = 0; k < b.arrive.length; ++k) {
            b.arrive[k] = t0 + b.arrive[k] * (float)(len / total);
        }
        b.w = 0.5f / (float)depth;
        b.depth = depth;
        s.paths.add(b);
        if (depth < 3) {
            for (k = r.nextInt(3); k > 0; --k) {
                SkyFire.sideBranch(s, b, r, depth + 1, total);
            }
        }
    }

    private static void flatten(Path p, double y) {
        for (int i = 0; i < p.pts.length; ++i) {
            p.pts[i] = new Vec3(p.pts[i].x, y + (p.pts[i].y - y) * 0.25, p.pts[i].z);
        }
    }

    @SubscribeEvent
    public static void joined(EntityJoinLevelEvent e) {
        LightningBolt b;
        block3: {
            block2: {
                Entity entity;
                if (!e.getLevel().isClientSide() || !((entity = e.getEntity()) instanceof LightningBolt)) break block2;
                b = (LightningBolt)entity;
                if (STRIKES.size() < 24) break block3;
            }
            return;
        }
        ClientLevel l = (ClientLevel)e.getLevel();
        Strike s = SkyFire.ground(l, b.position(), b.getUUID().getLeastSignificantBits(), -1);
        s.bolt = b;
        STRIKES.add(s);
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post e) {
        int c;
        Minecraft mc = Minecraft.getInstance();
        ClientLevel l = mc.level;
        if (l == null) {
            STRIKES.clear();
            SOUNDS.clear();
            return;
        }
        if (mc.isPaused()) {
            return;
        }
        for (Strike s2 : STRIKES) {
            if (s2.colour < 0) {
                Object name = s2.bolt.getCustomName() == null ? "" : s2.bolt.getCustomName().getString();
                c = ((String)name).startsWith("skyfire:") ? Math.max(0, Arrays.asList(COLOURS).indexOf(((String)name).substring(8))) : -1;
                s2.colour = c >= 0 ? c : SkyFire.naturalColour(l, BlockPos.containing((Position)s2.ground), RandomSource.create((long)s2.bolt.getUUID().getMostSignificantBits()));
                s2.bolt = null;
            }
            for (float t : s2.strokes) {
                if (s2.age != Math.round(t)) continue;
                l.setSkyFlashTime(2);
                if (s2.kind == 0) {
                    SkyFire.sparks(l, s2, t == s2.strokes[0]);
                }
                if (t != s2.strokes[0]) continue;
                SkyFire.thunder(mc, s2);
            }
            if (s2.kind != 1 || s2.age != 1) continue;
            SkyFire.thunder(mc, s2);
        }
        STRIKES.removeIf(s -> ++s.age > s.life);
        SOUNDS.removeIf(q -> {
            if (--q.ticks > 0) {
                return false;
            }
            mc.getSoundManager().play((SoundInstance)q.sound);
            return true;
        });
        if (l.isThundering() && mc.player != null && --quiet <= 0) {
            RandomSource r = l.getRandom();
            quiet = 40 + r.nextInt(120);
            Vec3 p = mc.player.position().add(r.nextGaussian() * 120.0, 0.0, r.nextGaussian() * 120.0);
            BlockPos top = l.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, BlockPos.containing((Position)p));
            c = SkyFire.naturalColour(l, top, r);
            STRIKES.add(r.nextInt(5) == 0 ? SkyFire.crawl(l, Vec3.atCenterOf((Vec3i)top), r.nextLong(), c) : SkyFire.cloud(l, Vec3.atCenterOf((Vec3i)top), r.nextLong(), c));
        }
    }

    private static void thunder(Minecraft mc, Strike s) {
        Vec3 ear = mc.gameRenderer.getMainCamera().getPosition();
        ArrayList<Vec3> pts = new ArrayList<Vec3>();
        if (s.paths.isEmpty()) {
            for (Disc d : s.discs) {
                pts.add(d.at);
            }
        } else {
            for (Vec3 p2 : s.paths.get((int)0).pts) {
                pts.add(p2);
            }
        }
        pts.sort(Comparator.comparingDouble(p -> p.distanceToSqr(ear)));
        Vec3 near = (Vec3)pts.get(0);
        Vec3 far = (Vec3)pts.get(pts.size() - 1);
        double d0 = near.distanceTo(ear);
        double d1 = far.distanceTo(ear);
        RandomSource r = RandomSource.create();
        boolean cloud = s.kind != 0;
        float loud = (float)Mth.clamp((double)(60.0 / (d0 + 40.0)), (double)0.12, (double)1.0) * (cloud ? 0.55f : 1.0f);
        float pitch = (float)Mth.clamp((double)(1.05 - d0 / 500.0), (double)0.55, (double)1.0);
        int delay = (int)Math.round(d0 / 17.15);
        if (PROF) {
            LoggerFactory.getLogger((String)"SkyFire").info("thunder: kind {} near {} far {} -> heard after {} ticks, volume {}, pitch {}", new Object[]{s.kind, (int)d0, (int)d1, delay, Float.valueOf(loud), Float.valueOf(pitch)});
        }
        if (!cloud && d0 < 48.0) {
            SkyFire.queue(SoundEvents.LIGHTNING_BOLT_IMPACT, near, Math.min(1.0f, loud * 1.4f), 0.85f + r.nextFloat() * 0.25f, delay);
            SkyFire.queue(SoundEvents.LIGHTNING_BOLT_IMPACT, near, loud * 0.8f, 1.3f + r.nextFloat() * 0.2f, delay + 1);
        }
        SkyFire.queue(SoundEvents.LIGHTNING_BOLT_THUNDER, near, loud, pitch * (0.9f + r.nextFloat() * 0.15f), delay + (d0 < 48.0 ? 2 : 0));
        int rolls = (int)Mth.clamp((double)((d1 - d0) / 40.0), (double)1.0, (double)3.0);
        for (int i = 1; i <= rolls; ++i) {
            Vec3 p3 = (Vec3)pts.get(Math.min(pts.size() - 1, pts.size() * i / (rolls + 1) + pts.size() / (2 * (rolls + 1))));
            double d = p3.distanceTo(ear);
            SkyFire.queue(SoundEvents.LIGHTNING_BOLT_THUNDER, p3, loud * (0.55f - 0.1f * (float)i), pitch * (0.8f - 0.06f * (float)i), (int)Math.round(d / 17.15) + 4 * i);
        }
    }

    private static void queue(SoundEvent e, Vec3 at, float volume, float pitch, int ticks) {
        if (SOUNDS.size() < 64) {
            SOUNDS.add(new Pending(new Thunder(e, at, volume, pitch), Math.max(1, ticks)));
        }
    }

    @SubscribeEvent
    public static void sound(PlaySoundEvent e) {
        SoundInstance snd = e.getOriginalSound();
        if (snd == null || snd instanceof Thunder) {
            return;
        }
        ResourceLocation id = snd.getLocation();
        if (id.equals(SoundEvents.LIGHTNING_BOLT_THUNDER.getLocation()) || id.equals(SoundEvents.LIGHTNING_BOLT_IMPACT.getLocation())) {
            e.setSound(null);
        }
    }

    private static void sparks(ClientLevel l, Strike s, boolean first) {
        int i;
        RandomSource r = l.getRandom();
        Vec3 g = s.ground;
        int n = first ? 40 : 12;
        for (i = 0; i < n; ++i) {
            l.addParticle((ParticleOptions)ParticleTypes.ELECTRIC_SPARK, true, g.x, g.y + 0.2, g.z, r.nextGaussian() * 0.6, 0.3 + r.nextDouble() * 0.6, r.nextGaussian() * 0.6);
        }
        for (i = 0; i < (first ? 10 : 3); ++i) {
            l.addParticle((ParticleOptions)ParticleTypes.LARGE_SMOKE, true, g.x + r.nextGaussian() * 0.6, g.y + 0.3, g.z + r.nextGaussian() * 0.6, r.nextGaussian() * 0.02, 0.06 + r.nextDouble() * 0.05, r.nextGaussian() * 0.02);
        }
        if (!first) {
            return;
        }
        Vec3[] pts = s.paths.get((int)0).pts;
        for (int i2 = pts.length * 2 / 3; i2 < pts.length; i2 += 2) {
            l.addParticle((ParticleOptions)ParticleTypes.ELECTRIC_SPARK, true, pts[i2].x, pts[i2].y, pts[i2].z, r.nextGaussian() * 0.15, r.nextGaussian() * 0.15, r.nextGaussian() * 0.15);
        }
    }

    @SubscribeEvent
    public static void render(RenderLevelStageEvent e) {
        if (e.getStage() != RenderLevelStageEvent.Stage.AFTER_WEATHER || STRIKES.isEmpty() || OFF) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        long t0 = System.nanoTime();
        Vec3 cam = e.getCamera().getPosition();
        float pt = mc.level != null ? e.getPartialTick().getGameTimeDeltaPartialTick(false) : 0.0f;
        MultiBufferSource.BufferSource buf = mc.renderBuffers().bufferSource();
        VertexConsumer vc = buf.getBuffer(FxRenderTypes.GLOW);
        Matrix4f m = new PoseStack().last().pose();
        for (Strike s : STRIKES) {
            if (s.colour < 0) continue;
            float t = (float)s.age + pt;
            float[] core = CORE[s.colour];
            float[] halo = HALO[s.colour];
            double dist = s.top.lerp(s.ground == null ? s.top : s.ground, 0.5).distanceTo(cam);
            float far = (float)Math.max(1.0, dist / 70.0);
            float main = SkyFire.mainLight(s, t);
            for (Path p : s.paths) {
                int j;
                float lead;
                boolean isMain = p.depth == 0;
                float lit = isMain ? main : SkyFire.branchLight(s, t);
                float f = lead = s.leader <= 0.0f ? 1.0f : t / s.leader;
                if (lead >= 1.0f && lit <= 0.01f) continue;
                int n = p.pts.length;
                int st = far > 1.5f && n > 8 ? 2 : 1;
                Vec3[] rel = new Vec3[n];
                for (int i = 0; i < n; i += st) {
                    rel[i] = p.pts[i].subtract(cam);
                }
                rel[n - 1] = p.pts[n - 1].subtract(cam);
                boolean haze = p.depth < 2;
                for (int i = 0; i < n - 1 && !(p.arrive[j = Math.min(n - 1, i + st)] > lead); i += st) {
                    float taper = isMain ? 1.0f : 1.0f - 0.6f * (float)i / (float)n;
                    float w = p.w * taper * far;
                    Vec3 a = rel[i];
                    Vec3 b = rel[j];
                    Vec3 pa = rel[Math.max(0, i - st)];
                    Vec3 nb = rel[Math.min(n - 1, j + st)];
                    if (pa == null) {
                        pa = a;
                    }
                    if (nb == null) {
                        nb = rel[n - 1];
                    }
                    if (lead < 1.0f) {
                        float tip = Math.max(0.0f, 1.0f - (lead - p.arrive[j]) * 8.0f);
                        float al = s.kind == 2 ? 0.35f + 0.65f * tip : 0.12f + 0.6f * tip;
                        SkyFire.layers(vc, m, pa, a, b, nb, w * 0.6f, core, halo, al, haze);
                    }
                    if (!(lit > 0.01f)) continue;
                    SkyFire.layers(vc, m, pa, a, b, nb, w * (0.6f + 0.6f * Math.min(1.0f, lit)), core, halo, Math.min(1.0f, lit), haze);
                }
            }
            for (Disc d : s.discs) {
                float k = SkyFire.discLight(s, d, t);
                if (!(k > 0.01f)) continue;
                SkyFire.disc(vc, m, d.at.subtract(cam), d.r, halo, core, k);
            }
        }
        buf.endBatch(FxRenderTypes.GLOW);
        if (PROF) {
            profNs += System.nanoTime() - t0;
            if (++profFrames == 200) {
                LoggerFactory.getLogger((String)"SkyFire").info("skyfire: {} strikes, {} us/frame, fps {}", new Object[]{STRIKES.size(), profNs / 200L / 1000L, mc.getFps()});
                profNs = 0L;
                profFrames = 0;
            }
        }
    }

    private static float mainLight(Strike s, float t) {
        float l = 0.0f;
        for (int i = 0; i < s.strokes.length; ++i) {
            float dt = t - s.strokes[i];
            if (!(dt >= 0.0f)) continue;
            l += (i == 0 ? 1.4f : 1.0f) * (float)Math.exp(-dt / 0.8f);
        }
        if (s.strokes.length > 0 && t > s.strokes[0] && t < s.glowEnd) {
            l += 0.22f;
        }
        return l;
    }

    private static float branchLight(Strike s, float t) {
        if (s.strokes.length == 0) {
            return 0.0f;
        }
        float dt = t - s.strokes[0];
        return dt < 0.0f ? 0.0f : 0.85f * (float)Math.exp(-dt / 1.1f) + (s.kind == 2 ? SkyFire.mainLight(s, t) * 0.4f : 0.0f);
    }

    private static float discLight(Strike s, Disc d, float t) {
        float dt = t - d.t0;
        if (dt < 0.0f || dt > d.dur + 3.0f) {
            return 0.0f;
        }
        if (s.kind == 1) {
            float flick = 0.55f + 0.45f * Mth.sin((float)(dt * 5.3f + d.r));
            return (dt < d.dur ? 1.0f : 1.0f - (dt - d.dur) / 3.0f) * flick * 0.75f;
        }
        return Math.min(1.0f, SkyFire.mainLight(s, t) * 0.6f + (s.kind == 2 ? 0.2f : 0.0f)) * 0.7f;
    }

    private static void layers(VertexConsumer vc, Matrix4f m, Vec3 pa, Vec3 a, Vec3 b, Vec3 nb, float w, float[] core, float[] halo, float al, boolean haze) {
        Vec3 sa = SkyFire.side(b.subtract(pa), a);
        Vec3 sb = SkyFire.side(nb.subtract(a), b);
        if (sa == null || sb == null) {
            return;
        }
        if (haze) {
            SkyFire.strip(vc, m, a, b, sa, sb, w * 4.0f, halo, 0.1f * al, true);
        }
        SkyFire.strip(vc, m, a, b, sa, sb, w * 1.4f, halo, 0.5f * al, true);
        SkyFire.strip(vc, m, a, b, sa, sb, w * 0.16f, core, al, false);
    }

    private static Vec3 side(Vec3 along, Vec3 at) {
        Vec3 n = along.cross(at).normalize();
        return Double.isFinite(n.x) && n.lengthSqr() > 0.5 ? n : null;
    }

    private static void strip(VertexConsumer vc, Matrix4f m, Vec3 a, Vec3 b, Vec3 sa, Vec3 sb, float w, float[] c, float al, boolean soft) {
        float edge = soft ? 0.0f : al;
        for (int k = -1; k <= 1; k += 2) {
            Vec3 ao = a.add(sa.scale((double)((float)k * w)));
            Vec3 bo = b.add(sb.scale((double)((float)k * w)));
            Vtx.of(vc).addVertex(m, (float)a.x, (float)a.y, (float)a.z).setColor(c[0], c[1], c[2], al).end();
            Vtx.of(vc).addVertex(m, (float)ao.x, (float)ao.y, (float)ao.z).setColor(c[0], c[1], c[2], edge).end();
            Vtx.of(vc).addVertex(m, (float)bo.x, (float)bo.y, (float)bo.z).setColor(c[0], c[1], c[2], edge).end();
            Vtx.of(vc).addVertex(m, (float)b.x, (float)b.y, (float)b.z).setColor(c[0], c[1], c[2], al).end();
        }
    }

    private static void disc(VertexConsumer vc, Matrix4f m, Vec3 c, float rad, float[] halo, float[] core, float k) {
        int n = 32;
        float[] rs = new float[]{0.0f, 0.2f, 0.5f, 1.0f};
        float[] ks = new float[]{k, k * 0.75f, k * 0.35f, 0.0f};
        float[][] cols = new float[][]{{(halo[0] + core[0]) / 2.0f, (halo[1] + core[1]) / 2.0f, (halo[2] + core[2]) / 2.0f}, halo, halo, halo};
        float y = (float)c.y;
        for (int ring = 0; ring < 3; ++ring) {
            for (int i = 0; i < n; ++i) {
                double a0 = (double)i * Math.PI * 2.0 / (double)n;
                double a1 = (double)(i + 1) * Math.PI * 2.0 / (double)n;
                float r0 = rs[ring] * rad;
                float r1 = rs[ring + 1] * rad;
                float[] c0 = cols[ring];
                float[] c1 = cols[ring + 1];
                Vtx.of(vc).addVertex(m, (float)(c.x + Math.cos(a0) * (double)r0), y, (float)(c.z + Math.sin(a0) * (double)r0)).setColor(c0[0], c0[1], c0[2], ks[ring]).end();
                Vtx.of(vc).addVertex(m, (float)(c.x + Math.cos(a0) * (double)r1), y, (float)(c.z + Math.sin(a0) * (double)r1)).setColor(c1[0], c1[1], c1[2], ks[ring + 1]).end();
                Vtx.of(vc).addVertex(m, (float)(c.x + Math.cos(a1) * (double)r1), y, (float)(c.z + Math.sin(a1) * (double)r1)).setColor(c1[0], c1[1], c1[2], ks[ring + 1]).end();
                Vtx.of(vc).addVertex(m, (float)(c.x + Math.cos(a1) * (double)r0), y, (float)(c.z + Math.sin(a1) * (double)r0)).setColor(c0[0], c0[1], c0[2], ks[ring]).end();
            }
        }
    }

    private static final class Strike {
        int kind;
        int colour;
        int age;
        Vec3 top;
        Vec3 ground;
        LightningBolt bolt;
        final List<Path> paths = new ArrayList<Path>();
        final List<Disc> discs = new ArrayList<Disc>();
        float leader;
        float[] strokes;
        float glowEnd;
        int life;

        private Strike() {
        }
    }

    private static final class Path {
        Vec3[] pts;
        float[] arrive;
        float w;
        int depth;

        private Path() {
        }
    }

    private static final class Disc {
        Vec3 at;
        float r;
        float t0;
        float dur;

        private Disc() {
        }
    }

    private static final class Pending {
        final Thunder sound;
        int ticks;

        Pending(Thunder s, int t) {
            this.sound = s;
            this.ticks = t;
        }
    }

    static final class Thunder
    extends AbstractSoundInstance {
        Thunder(SoundEvent e, Vec3 at, float volume, float pitch) {
            super(e, SoundSource.WEATHER, RandomSource.create());
            this.x = at.x;
            this.y = at.y;
            this.z = at.z;
            this.volume = volume;
            this.pitch = pitch;
            this.attenuation = SoundInstance.Attenuation.NONE;
        }
    }

    public record Provider() implements ParticleProvider<Glow>
    {
        public Particle createParticle(Glow o, ClientLevel level, double x, double y, double z, double vx, double vy, double vz) {
            int c = Mth.clamp((int)o.colour(), (int)0, (int)3);
            long seed = level.getRandom().nextLong();
            Vec3 at = new Vec3(x + vx, y + vy, z + vz);
            if (STRIKES.size() < 24) {
                STRIKES.add(Math.round(o.size()) == 2 ? SkyFire.crawl(level, at, seed, c) : SkyFire.cloud(level, at, seed, c));
            }
            return null;
        }
    }
}

