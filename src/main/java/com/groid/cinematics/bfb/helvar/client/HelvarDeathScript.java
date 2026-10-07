package com.groid.cinematics.bfb.helvar.client;

import com.groid.cinematics.bfb.helvar.HelvarBeats;
import com.groid.cinematics.client.CineFx;
import com.groid.cinematics.client.CineHud;
import com.groid.cinematics.client.CineScript;
import com.groid.cinematics.client.CineSound;
import com.groid.cinematics.client.SceneCtx;
import com.groid.cinematics.client.Shot;
import com.groid.cinematics.client.fx.CineRenderTypes;
import com.groid.cinematics.client.fx.Draw;
import com.groid.cinematics.client.fx.Ember;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import net.unusual.block_factorys_bosses.entity.boss.knight.UnderworldKnightEntity;
import org.jetbrains.annotations.Nullable;

import static com.groid.cinematics.bfb.helvar.client.HelvarFx.ramp;
import static com.groid.cinematics.bfb.helvar.client.HelvarFx.smooth;

/**
 * Entered: his death (beats: {@link HelvarBeats.Death}).
 * <pre>
 *  fall     his own last fall, held; the candles go out one by one, from him back towards the door
 *  felt     his visor, the light in it failing. "So. This is what they felt."
 *  teacher  wider, alone in the dark. "Master Azazel... you swore the door would hold."
 *  dark     black; the floor under him cracks red
 *  rise     from far below, Azazel, many voices at once: "Rise."
 *  answer   he lifts his head towards it, and says nothing
 *  sink     he comes apart into souls, sinking into the floor
 *  title    HELVAR, Entered; he dies (his drops) on the release
 * </pre>
 */
public final class HelvarDeathScript implements CineScript, HelvarStage.Acting {
    static final Component AZAZEL = Component.translatable("cine.groidcinematics.helvar.speaker.azazel");
    private final HelvarBeats.Death b = new HelvarBeats.Death();
    private final HelvarFx.Candles candles = new HelvarFx.Candles();
    private boolean started;

    private Vec3 eyes(SceneCtx c) {
        return c.subject() instanceof UnderworldKnightEntity h ? HelvarStage.eyes(h) : c.anchor.add(0, 2.5, 0);
    }

    @Override
    public @Nullable Shot shot(SceneCtx c) {
        int t = c.t();
        Vec3 a = c.anchor;
        if (t < b.felt) {
            float k = smooth(t / (float) b.felt);
            return new Shot(c.at(12 - 3 * k, 3, 3.2), a.add(0, 2.4, 0), 56, 0, t == 0);
        }
        if (t < b.teacher) {
            Vec3 e = eyes(c);
            float k = (t - b.felt) / (float) (b.teacher - b.felt);
            return new Shot(e.add(c.front.scale(2.8 - 0.3 * k)).add(0, -0.4, 0), e, 36, 0, t == b.felt);
        }
        if (t < b.rise) {
            float k = smooth((t - b.teacher) / (float) (b.rise - b.teacher));
            return new Shot(c.at(9 + 3 * k, -5, 5 + 3 * k), a.add(0, 2, 0), 60, 0, t == b.teacher);
        }
        if (t < b.sink) {
            // the red under him, his head lifting to it
            float k = smooth((t - b.rise) / (float) (b.sink - b.rise));
            Vec3 e = eyes(c);
            return new Shot(e.add(c.front.scale(8 - k)).add(c.right.scale(2.5)).add(0, 2.4, 0), e.add(0, -0.8 + 0.4 * k, 0), 52, 0, t == b.rise);
        }
        float k = smooth((t - b.sink) / (float) (b.end - b.sink));
        return new Shot(c.at(10 + 4 * k, 0, 3 + 4 * k), a.add(0, 1.5, 0), 58, 0, t == b.sink);
    }

    @Override
    public HelvarAnims.Frame frame(SceneCtx c, UnderworldKnightEntity e, float time) {
        // his own death, held at its end; his head lifting towards the voice
        float len = HelvarAnims.length("revenge_to_death");
        HelvarAnims.Frame f = HelvarAnims.Frame.of("revenge_to_death", Math.min(len, time / 20F));
        float lift = smooth(ramp(time, b.answer - 10, b.answer + 20));
        f.turn("head", -28 * lift, 0, 0).turn("chest", -8 * lift, 0, 0);
        return f;
    }

    @Override
    public float alpha(SceneCtx c, float time) {
        return 1 - ramp(time, b.sink, b.title);
    }

    @Override
    public float sink(SceneCtx c, float time) {
        return 2.5F * smooth(ramp(time, b.sink, b.title + 10));
    }

    @Override
    public void tick(SceneCtx c, int t) {
        if (Minecraft.getInstance().level == null) return;
        Vec3 a = c.anchor;
        RandomSource rnd = c.random(t);
        if (!started) {
            started = true;
            candles.find(c);
            BlockPos at = BlockPos.containing(a);
            candles.flames.sort((x, y) -> Double.compare(x.pos().distSqr(at), y.pos().distSqr(at)));
        }
        CineFx.vignette(0.6F);
        // the candles go out, from him back to the door
        int n = candles.flames.size();
        for (int i = 0; i < n; i++) {
            if (t == 10 + (int) ((b.dark - 20) * i / (float) Math.max(1, n))) {
                var f = candles.flames.get(i);
                candles.put(f, false);
                Ember.drift(Vec3.atCenterOf(f.pos()), new Vec3(0, 0.04, 0), "minecraft:big_smoke_" + rnd.nextInt(12), 30, 0.25F, 0x707C88, 0.5F);
                if (i % 3 == 0) CineSound.at("minecraft:block.candle.extinguish", Vec3.atCenterOf(f.pos()), 1.5F, 0.7F);
            }
        }
        if (t == b.felt) CineSound.line(HelvarBeats.BANK, "felt", eyes(c), HelvarIntroScript.NAME, HelvarIntroScript.NAME_COLOR);
        if (t == b.teacher) CineSound.line(HelvarBeats.BANK, "master", eyes(c), HelvarIntroScript.NAME, HelvarIntroScript.NAME_COLOR);
        if (t == b.dark) {
            CineSound.flat("minecraft:ambient.soul_sand_valley.mood", 1.0F, 0.4F);
            CineSound.flat("minecraft:block.beacon.deactivate", 1.0F, 0.4F);
        }
        if (t == b.rise - 10) {
            CineSound.flat("minecraft:entity.warden.dig", 1.0F, 0.5F);
            CineFx.shake(a, 30, 0.3F, 40);
        }
        if (t == b.rise) {
            CineSound.line(HelvarBeats.BANK, "az_rise", a.add(0, -4, 0), AZAZEL, 0xFF4A3A);
            CineFx.tint(0x400000, 0.18F);
        }
        if (t == b.answer) CineFx.tint(0x400000, 0);
        // he comes apart into souls that sink into the floor
        if (t >= b.sink && t < b.title + 20 && c.subject() instanceof UnderworldKnightEntity h) {
            for (int i = 0; i < 6; i++) {
                Vec3 p = HelvarStage.chest(h).add((rnd.nextFloat() - 0.5) * 2.2, (rnd.nextFloat() - 0.5) * 3.5, (rnd.nextFloat() - 0.5) * 2.2);
                Ember.drift(p, new Vec3(0, -0.05 - rnd.nextFloat() * 0.05, 0), "minecraft:soul_" + rnd.nextInt(11), 34, 0.35F, 0xFFFFFF, 1);
            }
            if (t % 10 == 0) CineSound.at("minecraft:particle.soul_escape", a, 2F, 0.4F);
        }
        if (t == b.title) {
            CineHud.title(new CineHud.Title(Component.translatable("cine.groidcinematics.helvar.title"),
                    Component.translatable("cine.groidcinematics.helvar.death.sub"), 0xBFEFFF, 0x2A5A8A, 16, 50, 26));
            CineSound.flat("minecraft:block.bell.use", 0.7F, 0.4F);
        }
        if (t == b.release + 20) candles.restore();
    }

    @Override
    public void render(SceneCtx c, PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float partial) {
        float time = c.time(partial);
        Vec3 a = c.anchor;
        // the floor under him cracks red where the voice comes up
        float red = ramp(time, b.dark + 10, b.rise + 10) * (1 - ramp(time, b.sink + 20, b.title + 20));
        if (red > 0) {
            var g = buffers.getBuffer(CineRenderTypes.glow());
            RandomSource r = c.random(5);
            for (int i = 0; i < 14; i++) {
                double ang = r.nextDouble() * Math.PI * 2;
                Vec3 p0 = a.add(0, 0.07, 0);
                Vec3 p = p0;
                for (int s = 0; s < 6; s++) {
                    ang += (r.nextDouble() - 0.5) * 0.9;
                    double len = (0.6 + r.nextDouble() * 1.2) * smooth(ramp(time, b.dark + 10 + s * 4, b.rise + s * 4));
                    Vec3 q = p.add(Math.cos(ang) * len, 0, Math.sin(ang) * len);
                    Draw.strip(g, pose, cam, p, q, 0.18 - s * 0.02, Draw.argb(0.9F * red, 1F, 0.25F, 0.1F), Draw.argb(0, 0.5F, 0, 0));
                    p = q;
                }
            }
            buffers.endBatch(CineRenderTypes.glow());
            HelvarFx.light(pose, buffers, cam, a.add(0, 0.4, 0), 4.5F * red, HelvarFx.argbA(0xFF2010, 0.4F * red * (0.8F + 0.2F * Mth.sin(time * 0.4F))), HelvarFx.GLOW, 0);
            buffers.endBatch();
        }
    }

    @Override
    public @Nullable Fog fog(SceneCtx c, float partial) {
        float time = c.time(partial);
        float k = ramp(time, 10, b.dark) * (1 - ramp(time, b.title + 20, b.end));
        float red = ramp(time, b.rise - 10, b.rise + 10) * (1 - ramp(time, b.sink, b.title));
        return new Fog(k, 26 - 8 * ramp(time, b.teacher, b.dark), Mth.lerp(red, 0.01F, 0.12F), 0.01F, Mth.lerp(red, 0.05F, 0.01F));
    }

    @Override
    public void end(SceneCtx c) {
        candles.restore();
        CineFx.vignette(0);
        CineFx.tint(0, 0);
    }
}
