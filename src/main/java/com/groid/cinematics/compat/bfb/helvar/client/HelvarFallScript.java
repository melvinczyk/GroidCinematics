package com.groid.cinematics.compat.bfb.helvar.client;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.compat.bfb.helvar.HelvarBeats;
import com.groid.cinematics.cinema.client.CineFx;
import com.groid.cinematics.cinema.client.CineHud;
import com.groid.cinematics.cinema.client.CineScript;
import com.groid.cinematics.cinema.client.CineSound;
import com.groid.cinematics.helvar.client.HelvarFxDraw;
import com.groid.cinematics.compat.hadean.client.HadeanFx;
import com.groid.cinematics.cinema.client.SceneCtx;
import com.groid.cinematics.cinema.client.Shot;
import com.groid.cinematics.cinema.fx.CineRenderTypes;
import com.groid.cinematics.cinema.fx.Draw;
import com.groid.cinematics.cinema.fx.Ember;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import net.unusual.block_factorys_bosses.entity.boss.knight.UnderworldKnightEntity;
import org.jetbrains.annotations.Nullable;

import static com.groid.cinematics.compat.bfb.helvar.client.HelvarFx.ramp;
import static com.groid.cinematics.compat.bfb.helvar.client.HelvarFx.smooth;

/**
 * Not Yet: his first life ends (beats: {@link HelvarBeats.Fall}).
 * <pre>
 *  fall     he goes down in his own collapse; every candle in the hall gutters out; wide, the dark closing in
 *  silence  nothing: a heartbeat
 *  notyet   his visor, low and close, the light in it all but out. "Not yet."
 *  pull     every soul in the hall leans to him: streams of them off the walls, the floor, the dead in their rows
 *  souls    he is lifted to his feet by them, arms flung wide, a column of soul-fire; "O souls... become my flames once more."
 *  rise     the white burst: his armour changes; the candles all relit at once
 *  stand    low, the whole of him, risen. "Every soul I have ever kept stands up when I do."
 *  ledger   close. "I am written in no one's ledger."
 *  title    HELVAR, Unburied
 * </pre>
 */
public final class HelvarFallScript implements CineScript, HelvarStage.Acting {
    private static final ResourceLocation COLUMN = GroidCinematics.id("textures/fx/fire_column.png");
    private final HelvarBeats.Fall b = new HelvarBeats.Fall();
    /** When his collapse hits the floor; how many pillars go up round him when he rises. */
    private static final int IMPACT = 26, PILLARS = 8;
    private final HelvarFx.Candles candles = new HelvarFx.Candles();
    private boolean started;

    private Vec3 eyes(SceneCtx c) {
        return c.subject() instanceof UnderworldKnightEntity h ? HelvarStage.eyes(h) : c.anchor.add(0, 3.5, 0);
    }

    private Vec3 pillar(SceneCtx c, int i) {
        double an = i * Math.PI * 2 / PILLARS + 0.4;
        return c.anchor.add(Math.cos(an) * 8, 0, Math.sin(an) * 8);
    }

    private Vec3 chest(SceneCtx c) {
        return c.subject() instanceof UnderworldKnightEntity h ? HelvarStage.chest(h) : c.anchor.add(0, 3, 0);
    }

    @Override
    public @Nullable Shot shot(SceneCtx c) {
        int t = c.t();
        Vec3 a = c.anchor;
        if (t < b.silence) {
            float k = smooth(t / (float) b.silence);
            return new Shot(c.at(11 - 2 * k, 4 + 2 * k, 2.2 + 1.5 * k), a.add(0, 2.5, 0), 60, 0, t == 0);
        }
        if (t < b.notyet - 6) {
            float k = smooth((t - b.silence) / (float) (b.notyet - 6 - b.silence));
            return new Shot(c.at(10 + 2 * k, -2, 4 + 1.5 * k), a.add(0, 1.5, 0), 56, 0, t == b.silence);
        }
        if (t < b.pull) {
            // his visor, as close as it goes: the light in it coming back
            Vec3 e = eyes(c);
            float k = smooth((t - b.notyet + 6) / (float) (b.pull - b.notyet + 6));
            return new Shot(e.add(c.front.scale(4.2 - 0.8 * k)).add(c.right.scale(0.6)).add(0, 0.9 - 0.3 * k, 0), e, 34 - 4 * k, 0, t == b.notyet - 6);
        }
        if (t < b.rise) {
            // circling him low as the souls come in, rising with him
            float k = (t - b.pull) / (float) (b.rise - b.pull);
            double ang = Math.toRadians(-40 + 110 * k);
            Vec3 dir = c.front.yRot((float) ang);
            return new Shot(a.add(dir.scale(10 - 2 * k)).add(0, 1.4 + 2.5 * k, 0), a.add(0, 2.8 + 2.4 * smooth(k), 0), 64, 0, t == b.pull);
        }
        if (t < b.stand) {
            // low under him as he stands, the whole height of him over the camera
            float k = smooth((t - b.rise) / (float) (b.stand - b.rise));
            return new Shot(c.at(8 + 2 * k, 1.2, 1.7), eyes(c).add(0, 0.6 - 0.8 * k, 0), 70 - 6 * k, (float) (2.5 * (1 - k)), t == b.rise);
        }
        if (t < b.title) {
            float k = smooth((t - b.stand) / (float) (b.title - b.stand));
            Vec3 e = eyes(c);
            return new Shot(c.at(7 - 3 * k, 2.2 - k, 1.0 + 3 * k), e, 50 - 10 * k, 0, t == b.stand);
        }
        float k = smooth((t - b.title) / (float) (b.end - b.title));
        return new Shot(c.at(15 - 3 * k, -1.5, 2.5), a.add(0, 4.6, 0), 58, 0, t == b.title);
    }

    @Override
    public HelvarAnims.Frame frame(SceneCtx c, UnderworldKnightEntity e, float time) {
        // his own collapse; lifted by the souls into their pose; standing, risen; back to his own stance at the end
        float len = HelvarAnims.length("fake_death_cinematic");
        HelvarAnims.Frame f = HelvarAnims.Frame.of("fake_death_cinematic", Math.min(len, time / 20F));
        f.mix("souls", 0, ramp(time, b.pull + 6, b.souls + 16));
        f.mix("risen", 0, ramp(time, b.rise + 6, b.stand));
        float tremble = (1 - ramp(time, b.rise, b.rise + 10)) * ramp(time, b.souls, b.souls + 10);
        f.turn("chest", tremble * 2 * Mth.sin(time * 2.1F), 0, tremble * 1.5F * Mth.sin(time * 1.7F));
        f.add("g_present", 0, ramp(time, b.stand, b.stand + 14) * (1 - ramp(time, b.title, b.title + 20)));
        f.breathe(time, 1.2F);
        f.weight = 1 - ramp(time, b.title + 30, b.end);
        return f;
    }

    @Override
    public void tick(SceneCtx c, int t) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        Vec3 a = c.anchor;
        RandomSource rnd = c.random(t);
        if (!started) {
            started = true;
            candles.find(c);
            // nearest him first
            candles.flames.sort((x, y) -> Double.compare(x.pos().distSqr(net.minecraft.core.BlockPos.containing(a)), y.pos().distSqr(net.minecraft.core.BlockPos.containing(a))));
        }
        CineFx.vignette(0.55F);
        if (t == 0) {
            CineSound.flat("minecraft:block.fire.extinguish", 1.2F, 0.5F);
            CineSound.flat("minecraft:block.beacon.deactivate", 1.0F, 0.45F);
        }
        // the candles gutter out, outwards from him
        int n = candles.flames.size();
        for (int i = 0; i < n; i++) {
            if (t == 4 + (int) (30F * i / Math.max(1, n))) {
                var f = candles.flames.get(i);
                candles.put(f, false);
                Ember.drift(Vec3.atCenterOf(f.pos()), new Vec3(0, 0.05, 0), "minecraft:big_smoke_" + rnd.nextInt(12), 30, 0.3F, 0x8090A0, 0.6F);
            }
        }
        // he hits the floor
        if (t == IMPACT) {
            CineSound.flat("minecraft:entity.generic.big_fall", 1.4F, 0.5F);
            CineSound.flat("minecraft:block.anvil.land", 0.7F, 0.4F);
            CineFx.shake(a, 30, 0.9F, 16);
        }
        // the silence: the hall all but black, his heart the only thing in it
        if (t >= b.silence && t < b.notyet) {
            CineFx.fade(0.7F, 0.04F);
            if ((t - b.silence) % 22 == 0) {
                CineSound.flat("minecraft:entity.warden.heartbeat", 1.2F, 0.45F);
                CineFx.vignette(1F);
            }
        }
        if (t == b.notyet - 2) CineFx.fade(0F, 0.25F);
        if (t == b.notyet) CineSound.line(HelvarBeats.BANK, "notyet", eyes(c), HelvarIntroScript.NAME, HelvarIntroScript.NAME_COLOR);
        // every soul in the hall to him
        if (t == b.pull) {
            CineSound.flat("minecraft:particle.soul_escape", 1.5F, 0.4F);
            CineSound.flat("minecraft:block.portal.trigger", 0.5F, 0.5F);
        }
        if (t >= b.pull && t < b.rise) {
            float k = (t - b.pull) / (float) (b.rise - b.pull);
            int count = 8 + (int) (26 * k);
            // the heart of him, quickening as they come
            int beat = Math.max(6, 22 - (int) (16 * k));
            if ((t - b.pull) % beat == 0) CineSound.flat("minecraft:entity.warden.heartbeat", 0.9F + 0.3F * k, 0.5F + 0.2F * k);
            if (t % 30 == 0) CineFx.shake(a, 18, 0.15F + 0.35F * k, 30);
            if (t % 6 == 0 && count > 0) CineSound.at("minecraft:block.soul_sand.break", chest(c), 0.6F, 0.6F + 0.4F * k);
            if (t % 12 == 0) CineSound.flat("minecraft:particle.soul_escape", 1.0F, 0.5F + 0.6F * k);
            CineFx.tint(0x1060FF, 0.12F * k);
        }
        if (t == b.souls) {
            CineSound.line(HelvarBeats.BANK, "souls", eyes(c), HelvarIntroScript.NAME, HelvarIntroScript.NAME_COLOR);
            CineSound.flat("minecraft:block.respawn_anchor.charge", 1.0F, 0.5F);
        }
        if (t == b.rise) {
            CineFx.flash(0xD8FCFF, 0.8F, 0.1F);
            CineFx.shake(a, 40, 1.6F, 40);
            CineFx.tint(0x1060FF, 0);
            CineSound.flat("minecraft:entity.generic.explode", 1.2F, 0.6F);
            CineSound.flat("minecraft:entity.warden.sonic_boom", 0.6F, 0.5F);
            CineSound.flat("minecraft:entity.wither.spawn", 0.5F, 0.8F);
            CineSound.flat("minecraft:block.respawn_anchor.set_spawn", 1.2F, 0.6F);
            candles.restore();
        }
        // the pillars of his return go up round him, one after another
        for (int i = 0; i < PILLARS; i++) if (t == b.rise + 2 + i * 3) CineSound.at("minecraft:entity.blaze.shoot", pillar(c, i), 1.6F, 0.4F);
        if (t == b.stand) {
            CineSound.line(HelvarBeats.BANK, "nothing", eyes(c), HelvarIntroScript.NAME, HelvarIntroScript.NAME_COLOR);
            CineSound.flat("minecraft:block.respawn_anchor.ambient", 0.8F, 0.4F);
            CineFx.shake(a, 12, 0.3F, 14);
        }
        if (t == b.title) {
            CineHud.title(new CineHud.Title(Component.translatable("cine.groidcinematics.helvar.fall"),
                    Component.translatable("cine.groidcinematics.helvar.fall.sub"), 0xFFFFFF, 0x1E8CFF, 12, 40, 18));
            CineSound.flat("minecraft:block.bell.resonate", 0.8F, 0.6F);
        }
        // risen: soul-fire streaming off him
        if (t > b.rise && t % 2 == 0 && c.subject() instanceof UnderworldKnightEntity h) {
            Vec3 p = HelvarStage.chest(h).add((rnd.nextFloat() - 0.5) * 2, (rnd.nextFloat() - 0.5) * 3, (rnd.nextFloat() - 0.5) * 2);
            Ember.drift(p, new Vec3(0, 0.06, 0), "minecraft:soul_fire_flame", 30, 0.25F, 0xFFFFFF, 0.9F);
        }
    }

    @Override
    public void render(SceneCtx c, PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float partial) {
        float time = c.time(partial);
        Vec3 a = c.anchor;
        // the column of soul-fire that lifts him
        float col = ramp(time, b.souls - 10, b.souls + 20) * (1 - ramp(time, b.rise + 4, b.rise + 40));
        if (col > 0) {
            var vc = buffers.getBuffer(CineRenderTypes.additive(COLUMN));
            float burst = ramp(time, b.rise - 4, b.rise) * (1 - ramp(time, b.rise, b.rise + 30));
            double r = 2.2 + 3.0 * burst;
            Draw.tube(vc, pose, cam, a, 14 + 30 * burst, r, r * 0.6, 24, Draw.argb(0.85F * col, 0.3F, 0.85F, 1F), Draw.argb(0, 0.1F, 0.4F, 1F),
                    3, 1.5F, -time * 0.03F, time * 0.02);
            Draw.tube(vc, pose, cam, a, 9, r * 0.6, r * 0.3, 18, Draw.argb(0.9F * col, 0.7F, 0.95F, 1F), Draw.argb(0, 0.3F, 0.7F, 1F),
                    2, 1F, -time * 0.05F, -time * 0.03);
            buffers.endBatch();
        }
        // the dust of his fall
        float fallAge = time - IMPACT;
        if (fallAge > 0 && fallAge < 24) {
            HadeanFx.shockwave(pose, buffers, cam, a, fallAge, 9, 24, 0x7FA0C0);
            HelvarFxDraw.flat(buffers, HelvarFxDraw.at(HelvarFxDraw.rings(), fallAge / 18F), pose, cam, a.add(0, 0.08, 0), 2 + 5 * HelvarFxDraw.ease(fallAge / 18F), 0, HelvarFxDraw.col(0xA8C8E0, Math.max(0, 1 - fallAge / 18F)));
        }
        // the souls of the hall, in streams off its candles and its dead, into him
        float stream = ramp(time, b.pull, b.pull + 20) * (1 - ramp(time, b.rise - 4, b.rise));
        if (stream > 0) {
            int n = candles.flames.size();
            Vec3 into = chest(c);
            for (int i = 0; i < 14; i++) {
                Vec3 from = n > 0 && i < 10 ? Vec3.atCenterOf(candles.flames.get((i * 7) % n).pos())
                        : a.add(c.front.scale(-12 + i * 3)).add(c.right.scale(i % 2 == 0 ? 9 : -9)).add(0, 1.5, 0);
                float on = ramp(time, b.pull + i * 3, b.pull + i * 3 + 14) * stream;
                HelvarFxDraw.soulStream(buffers, pose, cam, from, into, time, 6, on, i);
            }
            // and the souls thrashing round him as they go in
            HelvarFxDraw.orbitFaces(buffers, pose, cam, into, 2.6 - 0.8 * ramp(time, b.pull, b.rise), time, 10, 0.5, 0.12, stream, 3);
            HelvarFxDraw.orbitFaces(buffers, pose, cam, into.add(0, 0.8, 0), 2.0, time, 8, -0.9, -0.16, stream * 0.8F, 7);
            buffers.endBatch();
        }
        // soul lightning off him as they fill him
        float arcs = ramp(time, b.souls, b.souls + 20) * (1 - ramp(time, b.rise, b.rise + 6));
        if (arcs > 0) {
            Vec3 from = chest(c);
            for (int i = 0; i < 5; i++) {
                double an = i * 1.256 + (int) (time / 5) * 0.9;
                Vec3 to = a.add(Math.cos(an) * (4 + i), 0.1, Math.sin(an) * (4 + i));
                HelvarFxDraw.lightning(buffers, pose, cam, from, to, time, i + 11, 0.05F, HelvarFxDraw.BLUE, arcs * (0.6F + 0.4F * Mth.sin(time * 1.3F + i)));
            }
            buffers.endBatch();
        }
        // his seal under him, burning in as the souls come, flaring as he rises
        float seal = ramp(time, b.pull, b.souls) * (1 - ramp(time, b.title, b.end));
        float sealFlare = ramp(time, b.rise - 2, b.rise) * (1 - ramp(time, b.rise, b.rise + 30));
        HelvarFxDraw.seal(buffers, pose, cam, a.add(0, 0.06, 0), 6.5 + 2 * sealFlare, time * 0.01, HadeanFx.mix(HelvarFxDraw.BLUE, 0xFFFFFF, sealFlare), seal * (0.8F + 0.6F * sealFlare));
        buffers.endBatch();
        // the pillars of his return
        for (int i = 0; i < PILLARS; i++) {
            float pa = time - (b.rise + 2 + i * 3);
            if (pa < 0 || pa > 40) continue;
            float k = 1 - pa / 40F;
            HadeanFx.pillar(pose, buffers, cam, pillar(c, i), 11 * HelvarFxDraw.ease(pa / 4F) * (0.5F + 0.5F * k), 0.9, k, HelvarFxDraw.BLUE, time + i);
            HelvarFxDraw.burstSprite(buffers, pose, cam, HelvarFxDraw.rings(), pillar(c, i).add(0, 0.3, 0), 3F, pa, 14, 0xBFF8FF);
        }
        float riseAge = time - b.rise;
        if (riseAge > 0 && riseAge < 30) {
            HadeanFx.shockwave(pose, buffers, cam, a, riseAge, 22, 30, HelvarFxDraw.BLUE);
            HelvarFxDraw.burstSprite(buffers, pose, cam, new net.minecraft.resources.ResourceLocation[]{HelvarFxDraw.IMPACT}, chest(c), 4F, riseAge, 14, 0x9FE8FF);
        }
        buffers.endBatch();
        // the shockwave of his return
        float age = time - b.rise;
        if (age > 0 && age < 44) {
            var g = buffers.getBuffer(CineRenderTypes.glow());
            for (int w = 0; w < 2; w++) {
                float aw = age - w * 10;
                if (aw <= 0 || aw >= 34) continue;
                double rr = 2 + aw * (1.6 - 0.4 * w);
                float al = (1 - aw / 34F) * (w == 0 ? 1F : 0.6F);
                Draw.ring(g, pose, cam, a.add(0, 0.1, 0), rr, rr + 1.8, 72, Draw.argb(0.9F * al, 0.6F, 0.95F, 1F), Draw.argb(0, 0.2F, 0.5F, 1F));
            }
            buffers.endBatch(CineRenderTypes.glow());
        }
        // "Not yet.": the light in his visor coming back from nothing
        float relit = ramp(time, b.notyet - 4, b.notyet + 18) * (1 - ramp(time, b.pull + 10, b.pull + 30));
        if (relit > 0) {
            Vec3 e = eyes(c);
            Vec3 side = c.right.scale(0.22);
            for (int s2 = -1; s2 <= 1; s2 += 2) {
                HelvarFx.light(pose, buffers, cam, e.add(side.scale(s2)), 0.08F + 0.16F * relit, HelvarFx.argbA(0xBFF8FF, relit), HelvarFx.FLARE, time * 0.02F);
                HelvarFx.light(pose, buffers, cam, e.add(side.scale(s2)), 0.25F + 0.35F * relit, HelvarFx.argbA(0x38A8FF, 0.6F * relit), HelvarFx.GLOW, 0);
            }
            buffers.endBatch();
        }
        // risen: his eyes burn, and a crown of soul-fire turns over him, larger than his own
        if (c.subject() instanceof UnderworldKnightEntity h) {
            float crown = ramp(time, b.rise + 10, b.stand) * (1 - ramp(time, b.title + 20, b.end));
            if (crown > 0) {
                Vec3 head = HelvarStage.head(h).add(0, 1.1, 0);
                for (int i = 0; i < 12; i++) {
                    double an = time * 0.035 + i * Math.PI * 2 / 12;
                    Vec3 p = head.add(Math.cos(an) * 1.5, 0.15 * Mth.sin(time * 0.25F + i), Math.sin(an) * 1.5);
                    HelvarFx.light(pose, buffers, cam, p, (0.55F + 0.15F * Mth.sin(time * 0.5F + i)) * crown, HelvarFx.argbA(0x52E4FF, 0.8F * crown), HelvarFx.GLOW, 0);
                }
                float flare = ramp(time, b.stand, b.stand + 12) * (1 - ramp(time, b.title, b.title + 30));
                HelvarFx.light(pose, buffers, cam, eyes(c), 0.8F + 1.6F * flare, HelvarFx.argbA(0xBFF8FF, (0.5F + 0.4F * flare) * crown), HelvarFx.FLARE, time * 0.01F);
                buffers.endBatch();
            }
        }
    }

    @Override
    public @Nullable Fog fog(SceneCtx c, float partial) {
        float time = c.time(partial);
        float k = ramp(time, 0, 30) * (1 - 0.6F * ramp(time, b.rise, b.rise + 20)) * (1 - ramp(time, b.title, b.end));
        // the hall goes darker as its souls leave it for him
        return new Fog(k, 22 - 8 * ramp(time, b.pull, b.souls) * (1 - ramp(time, b.rise, b.rise + 10)) + 16 * ramp(time, b.rise, b.stand), 0.01F, 0.03F, 0.07F);
    }

    @Override
    public void end(SceneCtx c) {
        candles.restore();
        CineFx.fade(0, 1);
        CineFx.vignette(0);
        CineFx.tint(0, 0);
    }
}
