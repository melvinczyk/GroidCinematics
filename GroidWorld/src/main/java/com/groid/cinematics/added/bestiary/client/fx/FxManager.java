/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Camera
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.multiplayer.ClientLevel
 *  net.minecraft.client.renderer.MultiBufferSource$BufferSource
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.BlockPos$MutableBlockPos
 *  net.minecraft.core.particles.ParticleOptions
 *  net.minecraft.sounds.SoundEvent
 *  net.minecraft.sounds.SoundSource
 *  net.minecraft.util.Mth
 *  net.minecraft.util.RandomSource
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.level.block.Block
 *  net.minecraft.world.level.block.state.BlockState
 *  net.minecraft.world.level.levelgen.Heightmap$Types
 *  net.minecraft.world.phys.Vec3
 */
package com.groid.cinematics.added.bestiary.client.fx;

import com.groid.cinematics.added.bestiary.SkarrnSounds;
import com.groid.cinematics.added.bestiary.block.SkarrnBlocks;
import com.groid.cinematics.added.bestiary.client.fx.AshFlakeParticle;
import com.groid.cinematics.added.bestiary.client.fx.FxDraw;
import com.groid.cinematics.added.bestiary.client.fx.FxRenderTypes;
import com.groid.cinematics.added.bestiary.client.fx.Shapes;
import com.groid.cinematics.added.bestiary.client.render.SkarrnRenderer;
import com.groid.cinematics.added.bestiary.entity.SkarrnAction;
import com.groid.cinematics.added.bestiary.entity.SkarrnEntity;
import com.groid.cinematics.added.bestiary.fx.FxPayload;
import com.groid.cinematics.added.bestiary.fx.SkarrnParticles;
import com.groid.cinematics.added.bestiary.neo.neoforge.client.event.ClientTickEvent;
import com.groid.cinematics.added.bestiary.neo.neoforge.client.event.RenderLevelStageEvent;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

public final class FxManager {
    static final float[] CORE = new float[]{0.93f, 0.97f, 1.0f};
    static final float[] MID = new float[]{0.5f, 0.78f, 1.0f};
    static final float[] HALO = new float[]{0.22f, 0.45f, 1.0f};
    static final float[] WARN = new float[]{0.3f, 0.72f, 1.0f};
    static final float[] HOT = new float[]{1.0f, 0.86f, 0.55f};
    static final float[] EMBER = new float[]{1.0f, 0.38f, 0.07f};
    static final float[] DIM = new float[]{0.55f, 0.1f, 0.02f};
    private static final List<Fx> ACTIVE = new ArrayList<Fx>();
    private static final List<Fx> PENDING = new ArrayList<Fx>();
    private static ClientLevel lastLevel;
    private static final Map<Integer, Long> LAST_HEARD;

    private FxManager() {
    }

    public static void spawn(FxPayload p) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }
        switch (p.kind()) {
            case 0: {
                Entity entity;
                Vec3 from = p.a();
                float scale = p.f1() > 0.0f ? p.f1() : 1.0f;
                BoltFx bolt = null;
                if (p.owner() >= 0 && (entity = level.getEntity(p.owner())) instanceof SkarrnEntity) {
                    Vec3[] tips;
                    SkarrnEntity s = (SkarrnEntity)entity;
                    boolean stump = p.f2() > 0.0f;
                    Vec3[] vec3Array = tips = stump ? s.antlerStumps : s.antlerTips;
                    if (tips != null && tips.length > 0) {
                        int idx = Math.floorMod(p.seed(), tips.length);
                        bolt = new BoltFx(tips[idx], p.b(), p.seed(), scale).anchor(s, idx, stump, false);
                    }
                }
                FxManager.add(bolt != null ? bolt : new BoltFx(from, p.b(), p.seed(), scale));
                if (!(scale >= 0.9f)) break;
                FxManager.add(new ResidualFx(p.b(), 1.8f, 16));
                break;
            }
            case 1: {
                FxManager.add(new WarnFx(level, p.a(), p.f1(), (int)p.f2(), p.seed()));
                break;
            }
            case 2: {
                FxManager.add(new ScorchFx(level, p.a(), p.f1(), p.seed()));
                FxManager.kickAsh(level, p.a(), p.f1() * 0.8f, 1.4f);
                break;
            }
            case 3: {
                FxManager.add(new FlashFx(p.a(), p.f1(), p.seed()));
                FxManager.kickAsh(level, p.a(), Math.max(1.5f, p.f1()), 1.8f);
                break;
            }
            case 4: {
                FxManager.add(new CrackFx(level, p.a(), p.b(), p.f1(), p.seed()));
                FxManager.kickAsh(level, p.a().add(p.b()).scale(0.5), (float)p.a().distanceTo(p.b()) * 0.4f, 1.0f);
                break;
            }
            case 5: {
                FxManager.add(new WaveFx(p.a(), p.f1(), p.f2(), p.seed()));
                FxManager.kickAsh(level, p.a(), 2.5f, 2.2f);
                break;
            }
            case 7: {
                FxManager.add(new BurstFx(p.a(), p.f1(), p.seed()));
                FxManager.add(new FlashFx(p.a().subtract(0.0, 0.3, 0.0), p.f1() * 0.8f, p.seed()));
                FxManager.kickAsh(level, p.a(), p.f1(), 2.0f);
                break;
            }
        }
    }

    static void add(Fx fx) {
        if (ACTIVE.size() + PENDING.size() < 600) {
            PENDING.add(fx);
        }
    }

    public static void onTick(ClientTickEvent.Post e) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != lastLevel) {
            ACTIVE.clear();
            PENDING.clear();
            lastLevel = mc.level;
        }
        if (mc.level == null || mc.isPaused()) {
            return;
        }
        Iterator<Fx> it = ACTIVE.iterator();
        while (it.hasNext()) {
            Fx fx = it.next();
            if (fx.age >= fx.life) {
                it.remove();
                continue;
            }
            fx.tick(mc.level.random);
            ++fx.age;
        }
        FxManager.antlerArcs(mc);
        ACTIVE.addAll(PENDING);
        PENDING.clear();
    }

    public static void onRender(RenderLevelStageEvent e) {
        if (e.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) {
            return;
        }
        ACTIVE.addAll(PENDING);
        PENDING.clear();
        if (ACTIVE.isEmpty()) {
            return;
        }
        Camera cam = e.getCamera();
        Vec3 cp = cam.getPosition();
        float pt = e.getPartialTick().getGameTimeDeltaPartialTick(false);
        MultiBufferSource.BufferSource buf = Minecraft.getInstance().renderBuffers().bufferSource();
        FxDraw d = new FxDraw(buf.getBuffer(FxRenderTypes.GLOW), e.getPoseStack().last().pose(), cp, cp, cam.getLeftVector(), cam.getUpVector());
        for (Fx fx : ACTIVE) {
            fx.render(d, (float)fx.age + pt);
        }
        buf.endBatch(FxRenderTypes.GLOW);
    }

    private static void antlerArcs(Minecraft mc) {
        if (mc.player == null) {
            return;
        }
        for (Entity en : mc.level.entitiesForRendering()) {
            float rate;
            SkarrnEntity s;
            if (!(en instanceof SkarrnEntity) || (s = (SkarrnEntity)en).distanceToSqr((Entity)mc.player) > 6400.0) continue;
            FxManager.glassCrackle(mc, s);
            FxManager.hoofArcs(mc, s, s.getRandom());
            if (s.tickCount - s.antlerTipsTick > 5) continue;
            RandomSource r = s.getRandom();
            FxManager.stumpLeak(mc, s, r);
            Vec3[] tips = s.antlerTips;
            if (tips == null || tips.length < 2) continue;
            SkarrnAction a = s.action();
            float t = s.clipTime(s.actionStart(), 0.0f);
            switch (a) {
                case CAST: {
                    if (t < 1.1f) {
                        rate = 1.6f;
                        break;
                    }
                    rate = 0.4f;
                    break;
                }
                case FLING: {
                    rate = 0.9f;
                    break;
                }
                case CHARGE_WINDUP: {
                    rate = 0.35f;
                    break;
                }
                case CHARGE: {
                    rate = 0.4f;
                    break;
                }
                case STAGGER: {
                    rate = 0.7f;
                    break;
                }
                case DISCHARGE: {
                    rate = 2.5f;
                    break;
                }
                default: {
                    rate = 0.0f;
                }
            }
            while (rate > 0.0f && r.nextFloat() < rate) {
                Vec3 q;
                rate -= 1.0f;
                Vec3 p = tips[r.nextInt(tips.length)];
                Vec3 vec3 = q = r.nextFloat() < 0.6f ? tips[r.nextInt(tips.length)] : p.add(r.nextGaussian() * 0.9, r.nextGaussian() * 0.6 + 0.3, r.nextGaussian() * 0.9);
                if (p.distanceToSqr(q) < 0.04) continue;
                FxManager.add(new BoltFx(p, q, r.nextInt(), 0.45f).anchor(s, FxManager.indexOf(tips, p), false, true));
                FxManager.hear(mc, s, p, false, 0.7f);
            }
        }
    }

    private static void hoofArcs(Minecraft mc, SkarrnEntity s, RandomSource r) {
        float rate;
        if (s.isDeadOrDying() || s.isInvisible()) {
            return;
        }
        switch (s.action()) {
            case CHARGE: {
                rate = 0.55f;
                break;
            }
            case CHARGE_WINDUP: {
                rate = 0.2f;
                break;
            }
            case CHARGE_STOP: {
                rate = 0.3f;
                break;
            }
            case STAGGER: {
                rate = 0.15f;
                break;
            }
            default: {
                rate = 0.0f;
            }
        }
        if (rate <= 0.0f) {
            return;
        }
        ClientLevel level = mc.level;
        while (rate > 0.0f && r.nextFloat() < rate) {
            rate -= 1.0f;
            int leg = r.nextInt(4);
            Vec3 f = s.hoofPos(leg);
            double gy = level == null ? f.y : FxManager.groundY(level, f.x, f.z, f.y);
            Vec3 p = new Vec3(f.x + r.nextGaussian() * 0.09, gy + 0.25 + r.nextDouble() * 0.4, f.z + r.nextGaussian() * 0.09);
            Vec3 q = new Vec3(f.x + r.nextGaussian() * 0.16, gy + r.nextDouble() * 0.16, f.z + r.nextGaussian() * 0.16);
            if (r.nextInt(7) == 0) {
                double a = r.nextDouble() * 6.2831854820251465;
                double reach = 0.5 + r.nextDouble() * 0.5;
                q = new Vec3(f.x + Math.cos(a) * reach, gy + 0.04, f.z + Math.sin(a) * reach);
                FxManager.add(new ResidualFx(q, 0.45f, 9));
            }
            FxManager.add(new BoltFx(p, q, r.nextInt(), 0.3f));
            if (r.nextInt(4) == 0) {
                FxManager.hear(mc, s, p, true, 0.4f);
            }
            if (level == null || r.nextInt(2) != 0) continue;
            FxManager.kickAsh(level, q, 0.5f, 0.7f);
        }
    }

    private static void stumpLeak(Minecraft mc, SkarrnEntity s, RandomSource r) {
        Vec3[] stumps = s.antlerStumps;
        if (stumps == null || stumps.length == 0 || s.isDeadOrDying()) {
            return;
        }
        for (float leak = (stumps.length > 1 ? 0.7f : 0.55f) * (float)stumps.length; r.nextFloat() < leak; leak -= 1.0f) {
            int i = r.nextInt(stumps.length);
            Vec3 p = stumps[i];
            boolean big = r.nextFloat() < 0.15f;
            double reach = big ? 1.6 + r.nextDouble() : 0.5 + r.nextDouble() * 0.6;
            Vec3 q = p.add(r.nextGaussian() * reach * 0.6, (0.3 + r.nextDouble()) * reach, r.nextGaussian() * reach * 0.6);
            FxManager.add(new BoltFx(p, q, r.nextInt(), big ? 0.55f : 0.4f).anchor(s, i, true, true));
            FxManager.hear(mc, s, p, !big, big ? 0.9f : 0.45f);
        }
    }

    private static void glassCrackle(Minecraft mc, SkarrnEntity s) {
        if (s.isInvisible() || SkarrnRenderer.life(s) <= 0.3f) {
            return;
        }
        for (int side = 0; side < 2; ++side) {
            float k;
            if ((s.broken() & (side == 0 ? 1 : 2)) != 0 || (k = SkarrnRenderer.strikeStart(s, side, s.tickCount - 1, s.tickCount)) < 0.0f) continue;
            Vec3 at = s.mouth(0.9, 4.4);
            Vec3[] tips = s.antlerTips;
            if (tips != null && tips.length > 0) {
                at = tips[mc.level.random.nextInt(tips.length)];
            }
            mc.level.playLocalSound(at.x, at.y, at.z, SkarrnSounds.ZAP.get(), SoundSource.HOSTILE, 0.35f * Math.min(k, 1.6f), 1.05f + 0.3f * mc.level.random.nextFloat(), false);
        }
    }

    private static void hear(Minecraft mc, SkarrnEntity s, Vec3 p, boolean small, float vol) {
        long now = mc.level.getGameTime();
        Long last = LAST_HEARD.get(s.getId());
        if (last != null && now - last < 2L) {
            return;
        }
        LAST_HEARD.put(s.getId(), now);
        if (LAST_HEARD.size() > 64) {
            LAST_HEARD.clear();
        }
        SoundEvent ev = small ? SkarrnSounds.SPARK.get() : SkarrnSounds.ZAP.get();
        mc.level.playLocalSound(p.x, p.y, p.z, ev, SoundSource.HOSTILE, vol, 0.9f + 0.4f * mc.level.random.nextFloat(), false);
    }

    private static int indexOf(Vec3[] arr, Vec3 v) {
        for (int i = 0; i < arr.length; ++i) {
            if (arr[i] != v) continue;
            return i;
        }
        return -1;
    }

    static double groundY(ClientLevel level, double x, double z, double y) {
        int h = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mth.floor((double)x), Mth.floor((double)z));
        return Math.abs((double)h - y) < 4.0 ? (double)h : y;
    }

    static void kickAsh(ClientLevel level, Vec3 c, float radius, float power) {
        RandomSource rnd = level.random;
        int n = (int)Mth.clamp((float)(6.0f * power * radius), (float)3.0f, (float)26.0f);
        BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
        for (int i = 0; i < n && AshFlakeParticle.room(); ++i) {
            double a = rnd.nextDouble() * 6.2831854820251465;
            double r = (double)radius * Math.sqrt(rnd.nextDouble());
            double x = c.x + Math.cos(a) * r;
            double z = c.z + Math.sin(a) * r;
            double y = FxManager.groundY(level, x, z, c.y);
            m.set(Mth.floor((double)x), Mth.floor((double)y) - 1, Mth.floor((double)z));
            if (!FxManager.dusty(level.getBlockState((BlockPos)m))) continue;
            double out = (0.04 + rnd.nextDouble() * 0.09) * (double)power;
            level.addParticle(rnd.nextInt(3) == 0 ? (ParticleOptions)SkarrnParticles.ASH_FLAKE.get() : (ParticleOptions)SkarrnParticles.ASH_PUFF.get(), x, y + 0.1 + rnd.nextDouble() * 0.4, z, Math.cos(a) * out, (0.06 + rnd.nextDouble() * 0.2) * (double)power, Math.sin(a) * out);
        }
    }

    static boolean dusty(BlockState st) {
        return st.is((Block)SkarrnBlocks.ASH.get()) || st.is((Block)SkarrnBlocks.ASH_LAYER.get()) || st.is((Block)SkarrnBlocks.SCORCHED_EARTH.get()) || st.is((Block)SkarrnBlocks.CHARCOAL_BLOCK.get()) || st.is((Block)SkarrnBlocks.EMBERS.get());
    }

    static float hash(int a, int b) {
        int h = a * -1640531535 + b * -2048144789;
        h ^= h >>> 15;
        h *= 739982445;
        h ^= h >>> 12;
        return (float)(h >>> 8) / 1.6777216E7f;
    }

    static float key(float t, float ... kv) {
        if (t <= kv[0]) {
            return kv[1];
        }
        for (int i = 2; i < kv.length; i += 2) {
            if (!(t <= kv[i])) continue;
            float u = (t - kv[i - 2]) / (kv[i] - kv[i - 2]);
            u = u * u * (3.0f - 2.0f * u);
            return kv[i - 1] + (kv[i + 1] - kv[i - 1]) * u;
        }
        return kv[kv.length - 1];
    }

    static void arc(Vec3 a, Vec3 b, RandomSource r, float scale) {
        if (a.distanceToSqr(b) > 0.01) {
            FxManager.add(new BoltFx(a, b, r.nextInt(), scale));
        }
    }

    static {
        LAST_HEARD = new HashMap<Integer, Long>();
    }

    static final class BoltFx
    extends Fx {
        final Vec3 a;
        final Vec3 b;
        final int seed;
        final float scale;
        List<Shapes.Seg> segs;
        int shape = -1;
        SkarrnEntity anchor;
        int anchorIdx = -1;
        boolean anchorStump;
        boolean rigid;

        BoltFx anchor(SkarrnEntity s, int idx, boolean stump, boolean rigid) {
            this.anchor = s;
            this.anchorIdx = idx;
            this.anchorStump = stump;
            this.rigid = rigid;
            return this;
        }

        private Vec3 drift() {
            Vec3[] arr;
            if (this.anchor == null || this.anchorIdx < 0 || this.anchor.isRemoved()) {
                return Vec3.ZERO;
            }
            Vec3[] vec3Array = arr = this.anchorStump ? this.anchor.antlerStumps : this.anchor.antlerTips;
            if (arr == null || this.anchorIdx >= arr.length) {
                return Vec3.ZERO;
            }
            return arr[this.anchorIdx].subtract(this.a);
        }

        private Vec3 shift(Vec3 p, Vec3 d, double len) {
            if (this.rigid) {
                return p.add(d);
            }
            double w = Mth.clamp((double)(p.distanceTo(this.b) / len), (double)0.0, (double)1.0);
            return p.add(d.scale(w));
        }

        BoltFx(Vec3 a, Vec3 b, int seed, float scale) {
            this.a = a;
            this.b = b;
            this.seed = seed;
            this.scale = scale;
            this.life = scale < 0.6f ? 3 : (scale < 0.9f ? 7 : 14);
        }

        @Override
        void render(FxDraw d, float t) {
            int want;
            want = t < 3.5f ? 0 : t < 7.5f ? 1 : 2;
            if (want != this.shape) {
                this.shape = want;
                this.segs = Shapes.bolt(this.a, this.b, (long)this.seed + (long)want * 7919L, this.scale < 1.0f ? 0.28f : 0.2f);
            }
            float k = this.scale < 0.6f ? FxManager.key(t, 0.0f, 1.0f, 1.0f, 0.8f, 3.0f, 0.0f) : (this.scale < 0.9f ? FxManager.key(t, 0.0f, 1.0f, 1.5f, 0.6f, 3.0f, 0.9f, 7.0f, 0.0f) : FxManager.key(t, 0.0f, 1.0f, 1.0f, 0.55f, 2.5f, 0.25f, 3.5f, 1.0f, 4.5f, 0.5f, 6.8f, 0.2f, 7.5f, 0.8f, 9.0f, 0.35f, 14.0f, 0.0f));
            k *= 0.85f + 0.15f * FxManager.hash(this.seed, (int)(t * 3.0f));
            float s = this.scale;
            Vec3 dr = this.drift();
            boolean moved = dr.lengthSqr() > 1.0E-6;
            double len = Math.max(0.01, this.a.distanceTo(this.b));
            for (Shapes.Seg g : this.segs) {
                float ws = g.depth() == 0 ? 1.0f : (g.depth() == 1 ? 0.55f : 0.32f);
                float ks = k * (g.depth() == 0 ? 1.0f : 0.7f);
                Vec3 pa = moved ? this.shift(g.a(), dr, len) : g.a();
                Vec3 pb = moved ? this.shift(g.b(), dr, len) : g.b();
                d.ribbon(pa, pb, 0.9f * ws * s, HALO, 0.12f * ks);
                d.ribbon(pa, pb, 0.26f * ws * s, MID, 0.45f * ks);
                d.ribbon(pa, pb, 0.075f * ws * s, CORE, 0.95f * ks);
            }
        }
    }

    static abstract class Fx {
        int age;
        int life;

        Fx() {
        }

        void tick(RandomSource r) {
        }

        abstract void render(FxDraw var1, float var2);
    }

    static final class ResidualFx
    extends Fx {
        final Vec3 c;
        final float r;

        ResidualFx(Vec3 c, float r, int life) {
            this.c = c;
            this.r = r;
            this.life = life;
        }

        @Override
        void tick(RandomSource rnd) {
            for (float rate = 1.6f * (1.0f - (float)this.age / (float)this.life); rnd.nextFloat() < rate; rate -= 1.0f) {
                double a = rnd.nextDouble() * 6.2831854820251465;
                double d = rnd.nextDouble() * (double)this.r;
                Vec3 p = this.c.add(Math.cos(a) * d, 0.05, Math.sin(a) * d);
                Vec3 q = p.add(rnd.nextGaussian() * 0.8, 0.1 + rnd.nextDouble() * 0.6, rnd.nextGaussian() * 0.8);
                FxManager.arc(p, q, rnd, 0.4f);
            }
        }

        @Override
        void render(FxDraw d, float t) {
        }
    }

    static final class WarnFx
    extends GroundFx {
        final Vec3 c;
        final float radius;
        final int dur;
        final int seed;

        WarnFx(ClientLevel level, Vec3 c, float radius, int dur, int seed) {
            super(level, c, Shapes.lichtenberg(seed, radius, 7), true);
            this.c = c;
            this.radius = radius;
            this.dur = Math.max(1, dur);
            this.seed = seed;
            this.life = this.dur + 1;
        }

        @Override
        void tick(RandomSource r) {
            float q = Mth.clamp((float)((float)this.age / (float)this.dur), (float)0.0f, (float)1.0f);
            float reach = (float)Math.pow(q, 0.7);
            float rate = 0.4f + 2.6f * q * q;
            for (int tries = 0; tries < 8 && r.nextFloat() < rate; ++tries) {
                rate -= 1.0f;
                int i = r.nextInt(this.segs.size());
                Shapes.Seg s = (Shapes.Seg)this.segs.get(i);
                if (s.t1() > reach) continue;
                Vec3 p = new Vec3(s.b().x, this.yb[i] + 0.02, s.b().z);
                Vec3 o = r.nextFloat() < 0.5f ? p.add(r.nextGaussian() * 0.6, 0.15 + r.nextDouble() * 0.5 * (double)(0.5f + q), r.nextGaussian() * 0.6) : new Vec3(this.c.x + r.nextGaussian() * (double)this.radius * 0.4, this.c.y + 0.1, this.c.z + r.nextGaussian() * (double)this.radius * 0.4);
                FxManager.arc(p, o, r, 0.35f + 0.2f * q);
            }
        }

        @Override
        void render(FxDraw d, float t) {
            float q = Mth.clamp((float)(t / (float)this.dur), (float)0.0f, (float)1.0f);
            float reach = (float)Math.pow(q, 0.7);
            float pulse = 0.6f + 0.4f * Mth.sin((float)(t * (0.5f + 1.6f * q * q)));
            float k = (0.35f + 0.65f * q) * pulse;
            for (int i = 0; i < this.segs.size(); ++i) {
                Shapes.Seg s = (Shapes.Seg)this.segs.get(i);
                if (s.t0() > reach) continue;
                double f = s.t1() <= reach ? 1.0 : (double)((reach - s.t0()) / (s.t1() - s.t0()));
                float w = 1.0f - 0.18f * (float)s.depth();
                this.seg(d, i, f, 0.3f * w, HALO, 0.18f * k);
                this.seg(d, i, f, 0.07f * w, WARN, 0.8f * k);
            }
            int n = 56;
            ClientLevel lv = Minecraft.getInstance().level;
            for (int i = 0; i < n; i += 2) {
                double a0 = ((double)i + (double)t * 0.15) / (double)n * 6.2831854820251465;
                double a1 = ((double)(i + 1) + (double)t * 0.15) / (double)n * 6.2831854820251465;
                double x0 = this.c.x + Math.cos(a0) * (double)this.radius;
                double z0 = this.c.z + Math.sin(a0) * (double)this.radius;
                double x1 = this.c.x + Math.cos(a1) * (double)this.radius;
                double z1 = this.c.z + Math.sin(a1) * (double)this.radius;
                double y0 = lv == null ? this.c.y + 0.04 : FxManager.groundY(lv, x0, z0, this.c.y) + 0.04;
                double y1 = lv == null ? this.c.y + 0.04 : FxManager.groundY(lv, x1, z1, this.c.y) + 0.04;
                d.ground(x0, y0, z0, x1, y1, z1, 0.08f, WARN, 0.55f * k);
            }
        }
    }

    static final class ScorchFx
    extends GroundFx {
        final int seed;

        ScorchFx(ClientLevel level, Vec3 c, float radius, int seed) {
            super(level, c, Shapes.lichtenberg(seed, radius, 6), true);
            this.seed = seed;
            this.life = 110;
        }

        @Override
        void render(FxDraw d, float t) {
            float hot = FxManager.key(t, 0.0f, 1.0f, 5.0f, 0.0f);
            for (int i = 0; i < this.segs.size(); ++i) {
                Shapes.Seg s = (Shapes.Seg)this.segs.get(i);
                float cool = Mth.clamp((float)((t - 4.0f) / (float)(this.life - 4) * (1.0f + 0.6f * s.t0()) * (1.0f + 0.25f * (float)s.depth())), (float)0.0f, (float)1.0f);
                if (cool >= 1.0f) continue;
                float fl = 0.7f + 0.3f * FxManager.hash(this.seed + i, (int)(t / 2.0f));
                float k = (1.0f - cool) * (1.0f - cool) * fl;
                float w = 1.3f - 0.22f * (float)s.depth();
                float[] col = cool < 0.35f ? EMBER : DIM;
                this.seg(d, i, 1.0, 0.35f * w, col, 0.22f * k);
                this.seg(d, i, 1.0, 0.09f * w, hot > 0.0f ? CORE : HOT, hot > 0.0f ? Math.max(hot, 0.8f * k) : 0.8f * k);
                if (!(hot > 0.0f)) continue;
                this.seg(d, i, 1.0, 0.2f * w, MID, 0.6f * hot);
            }
        }
    }

    static final class FlashFx
    extends Fx {
        final Vec3 p;
        final float size;
        final int seed;

        FlashFx(Vec3 p, float size, int seed) {
            this.p = p.add(0.0, 0.3, 0.0);
            this.size = size;
            this.seed = seed;
            this.life = 7;
        }

        @Override
        void render(FxDraw d, float t) {
            float k = FxManager.key(t, 0.0f, 1.0f, 1.5f, 0.7f, 7.0f, 0.0f);
            float grow = 0.7f + 0.5f * Math.min(1.0f, t / 3.0f);
            d.glow(this.p, this.size * 1.4f * grow, HALO, 0.35f * k, this.seed);
            d.glow(this.p, this.size * 0.6f * grow, MID, 0.7f * k, (float)this.seed + 0.4f);
            for (int i = 0; i < 6; ++i) {
                float ang = FxManager.hash(this.seed, i) * ((float)Math.PI * 2);
                float len = this.size * (1.2f + 1.6f * FxManager.hash(this.seed, i + 11)) * grow;
                d.spike(this.p, ang, len, 0.12f * this.size, CORE, 0.9f * k);
            }
        }
    }

    static final class CrackFx
    extends GroundFx {
        final float speed;
        final int seed;

        CrackFx(ClientLevel level, Vec3 a, Vec3 b, float speed, int seed) {
            super(level, a, Shapes.crack(a, b, seed), false);
            this.speed = Math.max(0.05f, speed);
            this.seed = seed;
            this.life = (int)(a.distanceTo(b) / (double)this.speed) + 90;
        }

        @Override
        void tick(RandomSource r) {
            float front = (float)this.age * this.speed;
            for (int n = 0; n < 3; ++n) {
                int i = r.nextInt(this.segs.size());
                Shapes.Seg s = (Shapes.Seg)this.segs.get(i);
                float since = (float)this.age - s.t0() / this.speed;
                if (s.t0() > front || since > 25.0f || r.nextFloat() > 0.7f - since / 40.0f) continue;
                Vec3 p = new Vec3(s.b().x, this.yb[i], s.b().z);
                FxManager.arc(p, p.add(r.nextGaussian() * 0.5, 0.3 + r.nextDouble() * 0.9, r.nextGaussian() * 0.5), r, 0.4f);
            }
        }

        @Override
        void render(FxDraw d, float t) {
            float front = t * this.speed;
            for (int i = 0; i < this.segs.size(); ++i) {
                Shapes.Seg s = (Shapes.Seg)this.segs.get(i);
                if (s.t0() > front) continue;
                double f = s.t1() <= front ? 1.0 : (double)((front - s.t0()) / (s.t1() - s.t0()));
                float since = t - s.t0() / this.speed;
                float cool = Mth.clamp((float)((since - 6.0f) / 80.0f * (1.0f + 0.4f * (float)s.depth())), (float)0.0f, (float)1.0f);
                if (cool >= 1.0f) continue;
                float hot = FxManager.key(since, 0.0f, 1.0f, 6.0f, 0.0f);
                float fl = 0.75f + 0.25f * FxManager.hash(this.seed + i, (int)(t / 2.0f));
                float k = (1.0f - cool) * fl;
                float w = s.depth() == 0 ? 1.0f : 0.5f - 0.1f * (float)s.depth();
                this.seg(d, i, f, 0.7f * w, EMBER, 0.25f * k);
                this.seg(d, i, f, 0.22f * w, cool < 0.4f ? EMBER : DIM, 0.6f * k);
                this.seg(d, i, f, 0.08f * w, hot > 0.0f ? CORE : HOT, hot > 0.0f ? 1.0f : 0.9f * k * (1.0f - cool));
            }
        }
    }

    static final class WaveFx
    extends Fx {
        final Vec3 c;
        final float max;
        final float speed;
        final int seed;

        WaveFx(Vec3 c, float max, float speed, int seed) {
            this.c = c;
            this.max = max;
            this.speed = speed;
            this.seed = seed;
            this.life = (int)(max / speed) + 8;
        }

        private double rad(double ang, float r, float t) {
            double j = Math.sin(ang * 7.0 + (double)this.seed) * 0.5 + Math.sin(ang * 13.0 + (double)this.seed * 0.37 + (double)t * 0.4) * 0.3 + Math.sin(ang * 23.0 - (double)t * 0.7) * 0.2;
            return (double)r + j * 0.18 * (double)Math.min(1.0f, r / 2.0f);
        }

        @Override
        void tick(RandomSource rnd) {
            float r = Math.min(this.max, 1.2f + this.speed * (float)this.age);
            if (r >= this.max && (float)this.age > (this.max - 1.2f) / this.speed + 3.0f) {
                return;
            }
            int n = 4 + (int)(r * 1.2f);
            for (int i = 0; i < n; ++i) {
                double a = rnd.nextDouble() * 6.2831854820251465;
                double da = 1.3 / (double)Math.max(1.0f, r);
                double r0 = this.rad(a, r, this.age);
                double r1 = this.rad(a + da, r, this.age);
                Vec3 p = new Vec3(this.c.x + Math.cos(a) * r0, this.c.y + 0.1, this.c.z + Math.sin(a) * r0);
                Vec3 q = new Vec3(this.c.x + Math.cos(a + da) * r1, this.c.y + 0.15 + rnd.nextDouble() * 0.6, this.c.z + Math.sin(a + da) * r1);
                FxManager.arc(p, q, rnd, 0.5f);
            }
        }

        @Override
        void render(FxDraw d, float t) {
            float fade;
            float r = Math.min(this.max, 1.2f + this.speed * t);
            float f = fade = r >= this.max ? Math.max(0.0f, 1.0f - (t - (this.max - 1.2f) / this.speed) / 8.0f) : 1.0f - 0.45f * r / this.max;
            if (fade <= 0.0f) {
                return;
            }
            int n = 96;
            ClientLevel lv = Minecraft.getInstance().level;
            for (int i = 0; i < n; ++i) {
                double a0 = (double)i / (double)n * 6.2831854820251465;
                double a1 = (double)(i + 1) / (double)n * 6.2831854820251465;
                double r0 = this.rad(a0, r, t);
                double r1 = this.rad(a1, r, t);
                double x0 = this.c.x + Math.cos(a0) * r0;
                double z0 = this.c.z + Math.sin(a0) * r0;
                double x1 = this.c.x + Math.cos(a1) * r1;
                double z1 = this.c.z + Math.sin(a1) * r1;
                double y0 = lv == null ? this.c.y + 0.05 : FxManager.groundY(lv, x0, z0, this.c.y) + 0.05;
                double y1 = lv == null ? this.c.y + 0.05 : FxManager.groundY(lv, x1, z1, this.c.y) + 0.05;
                d.ground(x0, y0, z0, x1, y1, z1, 0.9f, HALO, 0.2f * fade);
                d.ground(x0, y0, z0, x1, y1, z1, 0.14f, CORE, 0.5f * fade);
                d.wall(x0, z0, x1, z1, Math.min(y0, y1), 0.9, MID, 0.3f * fade);
                double ri = Math.max(0.3, (double)r - 0.7);
                double xi0 = this.c.x + Math.cos(a0) * ri;
                double zi0 = this.c.z + Math.sin(a0) * ri;
                double xi1 = this.c.x + Math.cos(a1) * ri;
                double zi1 = this.c.z + Math.sin(a1) * ri;
                d.ground(xi0, (lv == null ? this.c.y : FxManager.groundY(lv, xi0, zi0, this.c.y)) + 0.04, zi0, xi1, (lv == null ? this.c.y : FxManager.groundY(lv, xi1, zi1, this.c.y)) + 0.04, zi1, 0.9f, EMBER, 0.2f * fade);
            }
        }
    }

    static final class BurstFx
    extends Fx {
        final Vec3 c;
        final float r;
        final int seed;

        BurstFx(Vec3 c, float r, int seed) {
            this.c = c;
            this.r = r;
            this.seed = seed;
            this.life = 9;
        }

        private Vec3 onSphere(RandomSource rnd, double scale) {
            double u = rnd.nextDouble() * 2.0 - 1.0;
            double th = rnd.nextDouble() * 6.2831854820251465;
            double s = Math.sqrt(1.0 - u * u);
            return this.c.add(s * Math.cos(th) * scale, u * scale, s * Math.sin(th) * scale);
        }

        @Override
        void tick(RandomSource rnd) {
            int i;
            if (this.age > 5) {
                return;
            }
            int out = this.age == 0 ? 9 : 3;
            for (i = 0; i < out; ++i) {
                FxManager.arc(this.c, this.onSphere(rnd, (double)this.r * (0.8 + 0.2 * rnd.nextDouble())), rnd, 0.7f);
            }
            for (i = 0; i < 3; ++i) {
                Vec3 a = this.onSphere(rnd, this.r);
                Vec3 b = this.c.add(a.subtract(this.c).add(rnd.nextGaussian() * (double)this.r * 0.5, rnd.nextGaussian() * (double)this.r * 0.5, rnd.nextGaussian() * (double)this.r * 0.5).normalize().scale((double)this.r));
                FxManager.arc(a, b, rnd, 0.45f);
            }
        }

        @Override
        void render(FxDraw d, float t) {
            float k = FxManager.key(t, 0.0f, 1.0f, 1.0f, 0.9f, 4.0f, 0.4f, 9.0f, 0.0f);
            float grow = 0.6f + 0.4f * Math.min(1.0f, t / 2.0f);
            d.glow(this.c, this.r * 1.1f * grow, HALO, 0.3f * k, this.seed);
            d.glow(this.c, this.r * 0.5f * grow, MID, 0.6f * k, (float)this.seed + 0.5f);
            d.glow(this.c, this.r * 0.2f, CORE, 0.9f * k, (float)this.seed + 1.0f);
            for (int g = 0; g < 3; ++g) {
                double ax = FxManager.hash(this.seed, g * 3) * ((float)Math.PI * 2);
                double ay = FxManager.hash(this.seed, g * 3 + 1) * ((float)Math.PI * 2);
                Vec3 u = new Vec3(Math.cos(ax), 0.0, Math.sin(ax));
                Vec3 n = new Vec3(Math.cos(ay) * Math.sin(ax + 1.2), Math.sin(ay), Math.cos(ay) * Math.cos(ax + 1.2));
                Vec3 v = n.cross(u);
                if (v.lengthSqr() < 1.0E-4) continue;
                v = v.normalize();
                u = v.cross(n.normalize()).normalize();
                double rr = this.r * grow;
                Vec3 prev = null;
                for (int i = 0; i <= 28; ++i) {
                    double a = (double)i / 28.0 * 6.2831854820251465;
                    Vec3 p = this.c.add(u.scale(Math.cos(a) * rr)).add(v.scale(Math.sin(a) * rr));
                    if (prev != null) {
                        d.ribbon(prev, p, 0.35f, HALO, 0.12f * k);
                        d.ribbon(prev, p, 0.07f, CORE, 0.5f * k);
                    }
                    prev = p;
                }
            }
        }
    }

    static abstract class GroundFx
    extends Fx {
        final List<Shapes.Seg> segs;
        final double[] ya;
        final double[] yb;

        GroundFx(ClientLevel level, Vec3 c, List<Shapes.Seg> local, boolean offset) {
            this.segs = new ArrayList<Shapes.Seg>(local.size());
            this.ya = new double[local.size()];
            this.yb = new double[local.size()];
            for (int i = 0; i < local.size(); ++i) {
                Shapes.Seg s = local.get(i);
                Vec3 a = offset ? c.add(s.a()) : s.a();
                Vec3 b = offset ? c.add(s.b()) : s.b();
                this.segs.add(new Shapes.Seg(a, b, s.depth(), s.t0(), s.t1()));
                this.ya[i] = FxManager.groundY(level, a.x, a.z, c.y) + 0.03;
                this.yb[i] = FxManager.groundY(level, b.x, b.z, c.y) + 0.03;
            }
        }

        void seg(FxDraw d, int i, double f, float w, float[] c, float alpha) {
            Shapes.Seg s = this.segs.get(i);
            double bx = s.a().x + (s.b().x - s.a().x) * f;
            double bz = s.a().z + (s.b().z - s.a().z) * f;
            double by = this.ya[i] + (this.yb[i] - this.ya[i]) * f;
            d.ground(s.a().x, this.ya[i], s.a().z, bx, by, bz, w, c, alpha);
        }
    }
}

