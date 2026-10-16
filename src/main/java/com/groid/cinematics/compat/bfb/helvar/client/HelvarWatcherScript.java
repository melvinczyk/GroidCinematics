package com.groid.cinematics.compat.bfb.helvar.client;

import com.groid.cinematics.compat.bfb.helvar.HelvarBeats;
import com.groid.cinematics.cinema.client.CineFx;
import com.groid.cinematics.cinema.client.CineScript;
import com.groid.cinematics.cinema.client.CineSound;
import com.groid.cinematics.cinema.client.SceneCtx;
import com.groid.cinematics.cinema.client.Shot;
import com.groid.cinematics.cinema.fx.CineRenderTypes;
import com.groid.cinematics.cinema.fx.Draw;
import com.groid.cinematics.cinema.fx.Ember;
import com.groid.cinematics.cinema.scene.VoiceBank;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import net.unusual.block_factorys_bosses.entity.boss.knight.UnderworldKnightEntity;
import org.jetbrains.annotations.Nullable;

import static com.groid.cinematics.compat.bfb.helvar.client.HelvarFx.ramp;
import static com.groid.cinematics.compat.bfb.helvar.client.HelvarFx.smooth;

/**
 * The Watcher: the opening for a pack whose Hadean Enforcer is dead (beats and the story: {@link HelvarBeats.Watcher}). The
 * Villain's stage, but he knows. Round his throne burn the candles of his Sanctum, all but one: the Enforcer's, cold, smoking, its
 * chain lying slack. The camera draws back from it to him. He names the dead man; the candles dip and return; the wisps he
 * made wrong, which went to your side, lift out of his throne and leave towards you; and over him the closed eye of his seal
 * opens. No music: the dark, the candles, his voice.
 */
public final class HelvarWatcherScript implements CineScript, HelvarStage.Acting {
    private final HelvarBeats.Watcher b = new HelvarBeats.Watcher();
    private static final double FAR = 40;

    /** The candles of the Sanctum round the throne: how many, how far out (blocks), how tall. Number 0 is the Enforcer's. */
    private static final int CANDLES = 9;
    private static final double RING = 10, CANDLE_H = 1.9;
    private static final int WISPS = 8;
    /** The eye's height over the throne and its half-width (blocks). */
    private static final double EYE_UP = 24, EYE_W = 11;
    private static final int BLUE = 0x38B8FF;
    /** The Enforcer drawn this many times his size: a giant of the old war, as tall as the man who chained him. */
    private static final float EN_SCALE = 2.0F;

    @Nullable
    private UnderworldKnightEntity him(SceneCtx c) {
        return c.subject() instanceof UnderworldKnightEntity h ? h : null;
    }

    private Vec3 eyes(SceneCtx c) {
        UnderworldKnightEntity h = him(c);
        return h != null ? HelvarStage.eyes(h) : c.anchor.add(0, 6.2, 0);
    }

    // ------------------------------------------------------------------ the candles

    /** Where candle {@code i} stands: spread over the half ring in front of and beside the throne, the Enforcer's at the front left. */
    private Vec3 candle(SceneCtx c, int i) {
        double a = Math.toRadians(i == 0 ? 32 : 70 + 220.0 * (i - 1) / (CANDLES - 2));
        // 0 degrees is straight in front of him, towards the viewer; the ring runs round his sides and behind
        double f = Math.cos(a) * RING, r = Math.sin(a) * RING * (i == 0 ? -1 : (i % 2 == 0 ? 1 : -1));
        return c.at(f * (i == 0 ? 0.55 : 1), r * (i == 0 ? 0.55 : 1), 0);
    }

    /** Where the Enforcer stands: chained behind his candle, facing the viewer. */
    private Vec3 enforcer(SceneCtx c) {
        return candle(c, 0).add(c.front.scale(-3.2)).add(c.right.scale(0.3));
    }

    private static float yawToward(Vec3 dir) {
        return (float) (Mth.atan2(dir.z, dir.x) * Mth.RAD_TO_DEG) - 90F;
    }

    /** How brightly candle {@code i} burns: catching one by one in the dark, all dipping while he speaks of them, the Enforcer's never. */
    private float flame(int i, float time) {
        if (i == 0) return smooth(ramp(time, 0, 6)) * (1 - smooth(ramp(time, b.snap, b.snap + 8))) * (0.9F + 0.1F * Mth.sin(time * 0.7F));
        float lit = smooth(ramp(time, 4 + 3 * i, 14 + 3 * i));
        float dip = ramp(time, b.cold + 14, b.cold + 22) * (1 - ramp(time, b.cold + 52, b.coldEnd + 40));
        float flick = 0.88F + 0.12F * Mth.sin(time * (0.6F + 0.07F * i) + i * 2.1F) * Mth.sin(time * 0.17F + i);
        return lit * (1 - 0.88F * dip) * flick;
    }

    // ------------------------------------------------------------------ the wisps

    /** Wisp {@code i} at scene time: lifts from the throne at its own moment, drifts out towards the viewer and past, sputtering. */
    private Vec3 wisp(SceneCtx c, int i, float time) {
        float t0 = b.wisps + 6 + i * 6.5F;
        float k = (time - t0) / 70F;
        if (k < 0 || k > 1.4F) return null;
        double side = (i % 2 == 0 ? 1 : -1) * (0.6 + 0.5 * ((i * 37) % 7) / 7.0);
        double f = 1.2 + k * 34;
        double r = side * (0.6 + k * 4.5) + Math.sin(time * 0.09 + i) * 0.7;
        double u = 3.4 + 4.0 * Math.sin(Math.min(1, k * 1.6) * Math.PI / 2) + Math.sin(time * 0.13 + i * 1.7) * 0.5;
        return c.at(f, r, u);
    }

    /** A wisp's light: wrong. It gutters, drops out, comes back, and its colour will not settle. */
    private int wispColor(int i, float time, float a) {
        float n = Mth.sin(time * 0.9F + i * 5.3F) * Mth.sin(time * 0.37F + i * 1.9F);
        float step = ((int) (time * 0.5F + i * 3)) % 7 == 0 ? 0.15F : 1F;
        float on = Mth.clamp(0.55F + 0.5F * n, 0.1F, 1F) * step;
        int rgb = n > 0.35F ? 0xE6FFB8 : (n < -0.4F ? 0x9FD8FF : 0xC9FF9A);
        return HelvarFx.argbA(rgb, a * on);
    }

    // ------------------------------------------------------------------ the camera

    @Override
    public @Nullable Shot shot(SceneCtx c) {
        int t = c.t();
        Vec3 a = c.anchor;
        Vec3 e = eyes(c);
        Vec3 cold = candle(c, 0);
        int back = b.dead + 50, hold = b.down + 6;
        if (t < back) {
            // on the Enforcer, chained under his candle: close and low, creeping in on the blow; then drawn back and up across the ring, to him
            Vec3 en = enforcer(c);
            Vec3 near0 = en.add(c.front.scale(11.5)).add(c.right.scale(-4.5)).add(0, 1.6, 0);
            Vec3 near1 = en.add(c.front.scale(9.5)).add(c.right.scale(-3.6)).add(0, 1.9, 0);
            Vec3 end = c.at(FAR - 10, -3.2, 2.6);
            if (t < hold) {
                float k = t / (float) hold;
                return new Shot(near0.lerp(near1, k), en.add(0, 3.6 * EN_SCALE / 2 + 0.2, 0), 46, 0, t == 0, true);
            }
            float k = smooth((t - hold) / (float) (back - hold));
            Vec3 look = en.add(0, 3.6 * EN_SCALE / 2 + 0.2, 0).lerp(a.add(0, 4.6, 0), k);
            return new Shot(near1.lerp(end, k), look, Mth.lerp(k, 46, 42), 0, false, true);
        }
        if (t < b.gate) {
            // the throne from the far dark, creeping in
            float k = (t - back) / (float) (b.gate - back);
            return new Shot(c.at(FAR - 10 - 4 * k, -3.2 + 3.2 * k, 2.6 - 0.5 * k), a.add(0, 4.9, 0), 42 - 2 * k, 0, false, true);
        }
        if (t < b.cold) {
            // across to his side, low: the profile of the visor over the ring
            float k = smooth((t - b.gate) / (float) (b.cold - b.gate));
            Vec3 eye = c.at(12 - 3 * k, 9.5 - 1.8 * k, 1.2);
            return new Shot(eye, e.add(0, -0.3, 0), 36 - 4 * k, 0, false, true);
        }
        if (t < b.wisps) {
            // the ring itself: the flames dipping round him, the camera sliding along it
            float k = (t - b.cold) / (float) (b.wisps - b.cold);
            Vec3 eye = c.at(15, -2.5 + 9 * k, 2.4);
            return new Shot(eye, a.add(0, 3.8 - 0.6 * k, 0).add(c.right.scale(-1.2 + 1.8 * k)), 46, 0, false, true);
        }
        if (t < b.allow) {
            // wide on him and the empty air before him, where the wisps go; the camera low and still, a little drift
            float k = (t - b.wisps) / (float) (b.allow - b.wisps);
            Vec3 eye = c.at(14 - 2 * k, 3.2 - 1.8 * k, 1.5);
            return new Shot(eye, a.add(0, 4.6 + 0.8 * k, 0).add(c.right.scale(1.0 - 1.8 * k)), 52 - 6 * k, 0, false, true);
        }
        if (t < b.see) {
            // driven in to the visor while he says it was allowed
            float k = smooth(smooth((t - b.allow) / (float) (b.see - b.allow)));
            Vec3 start = c.at(12, -0.6, 2.2);
            Vec3 end = e.add(c.front.scale(3.6)).add(c.right.scale(0.4)).add(0, -0.3, 0);
            return new Shot(start.lerp(end, k), a.add(0, 4.8, 0).lerp(e, k), Mth.lerp(k, 46, 30), 0, false, true);
        }
        // up from his face and back, tilting to the eye while he says he still sees: he is small again, the eye is not
        float k = smooth(ramp(t, b.see, b.fade));
        Vec3 from = e.add(c.front.scale(3.6)).add(c.right.scale(0.4)).add(0, -0.3, 0);
        Vec3 to = c.at(FAR - 6, 1.6, 2.0);
        Vec3 look = e.lerp(a.add(0, EYE_UP * 0.42, 0), k);
        float drift = ramp(t, b.fade - 40, b.end);
        return new Shot(from.lerp(to, k).add(c.front.scale(-1.5 * drift)), look, Mth.lerp(k, 30, 58), 0, false, true);
    }

    // ------------------------------------------------------------------ his body

    @Override
    public HelvarAnims.Frame frame(SceneCtx c, UnderworldKnightEntity e, float time) {
        // seated, head bowed over the cold candle; it comes up to speak, follows the wisps out, turns on you at the last
        HelvarAnims.Frame f = HelvarAnims.Frame.of("intro_animation", 0);
        float bowed = 1 - ramp(time, b.dead - 8, b.dead + 14);
        f.add("g_read", 0, 0.9F * bowed);
        f.add("g_toward", 0, ramp(time, b.wisps, b.wisps + 30) * (1 - ramp(time, b.allow - 6, b.allow + 12)));
        f.add("g_present", 0, ramp(time, b.allow - 6, b.see) * (1 - ramp(time, b.see + 40, b.fade)));
        f.breathe(time, 0.9F);
        return f;
    }

    // ------------------------------------------------------------------ cues

    @Override
    public void tick(SceneCtx c, int t) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;
        RandomSource rnd = c.random(t);
        CineFx.vignette(0.55F);
        if (t == 0) {
            CineFx.fade(0, 1);
            CineSound.flat("minecraft:ambient.soul_sand_valley.mood", 0.8F, 0.55F);
            CineSound.flat("minecraft:ambient.basalt_deltas.mood", 0.6F, 0.5F);
            CineSound.flat("minecraft:ambient.cave", 0.8F, 0.5F);
        }
        // the candles catching, one by one
        for (int i = 1; i < CANDLES; i++) {
            if (t == 4 + 3 * i + 4) CineSound.at("minecraft:block.fire.ambient", candle(c, i), 1.4F, 0.5F);
            if (t == 4 + 3 * i + 6) CineSound.at("minecraft:item.flintandsteel.use", candle(c, i), 0.5F, 0.5F);
        }
        // the cold one: a thread of smoke, always
        if (t % 4 == 0 && t > b.snap + 8 && t < b.fade) {
            Vec3 p = candle(c, 0).add(0, CANDLE_H, 0);
            Ember.drift(p, new Vec3((rnd.nextFloat() - 0.5) * 0.004, 0.02 + rnd.nextFloat() * 0.015, 0), "minecraft:large_smoke", 70, 0.16F, 0xA0A8B8, 0.18F);
        }
        // the Enforcer's end: the blow, the chains parting, his candle going out, the fall, the embers
        Vec3 en = enforcer(c);
        if (t == b.kill - 8) CineSound.flat("minecraft:entity.warden.sonic_charge", 0.35F, 0.6F);
        if (t == b.kill) {
            CineSound.flat("minecraft:entity.player.attack.crit", 0.9F, 0.55F);
            CineSound.flat("minecraft:entity.iron_golem.damage", 0.7F, 0.5F);
            CineFx.flash(0xFFE2C0, 0.3F, 0.15F);
            CineFx.shake(en, 40, 0.45F, 10);
        }
        if (t == b.snap) {
            CineSound.flat("minecraft:block.chain.break", 0.8F, 0.6F);
            CineSound.flat("minecraft:block.fire.extinguish", 0.7F, 0.5F);
            CineSound.flat("minecraft:block.beacon.deactivate", 0.5F, 0.4F);
            CineFx.flash(0x9FF4FF, 0.15F, 0.08F);
        }
        if (t == b.snap + 12) CineSound.flat("minecraft:entity.ravager.death", 0.5F, 0.5F);
        if (t == b.down - 6) {
            CineSound.flat("minecraft:entity.generic.explode", 0.35F, 0.5F);
            CineFx.shake(en, 40, 0.3F, 8);
        }
        if (t >= b.snap && t < b.down + 28 && t % 2 == 0) {
            Vec3 p = en.add((rnd.nextDouble() - 0.5) * 3.0, 0.3 + rnd.nextDouble() * 5.0, (rnd.nextDouble() - 0.5) * 3.0);
            Ember.drift(p, new Vec3(0, 0.03 + rnd.nextFloat() * 0.04, 0), rnd.nextFloat() < 0.5F ? "minecraft:flame" : "minecraft:soul_fire_flame", 40, 0.2F, 0xFF7A3A, 1);
        }
        if (t == b.dead - 30) {
            CineSound.flat("minecraft:block.respawn_anchor.charge", 0.45F, 0.5F);
            CineSound.flat("minecraft:block.beacon.activate", 0.35F, 0.45F);
        }
        if (t == b.dead) say(c, "w_dead");
        if (t == b.gate) {
            say(c, "w_gate");
            CineSound.flat("minecraft:entity.warden.listening_angry", 0.55F, 0.5F);
        }
        if (t == b.cold) say(c, "w_cold");
        // every flame dips, and is let go again
        if (t == b.cold + 14) {
            CineSound.flat("minecraft:block.beacon.deactivate", 0.5F, 0.45F);
            CineSound.flat("minecraft:block.fire.extinguish", 0.5F, 0.5F);
        }
        if (t == b.cold + 54) CineSound.flat("minecraft:block.respawn_anchor.charge", 0.35F, 0.55F);
        if (t == b.wisps) say(c, "w_wisps");
        if (t == b.wisps - 4) CineSound.flat("minecraft:entity.allay.ambient_without_item", 0.5F, 0.5F);
        // the wisps going: small wrong sounds, stuttering
        for (int i = 0; i < WISPS; i++) {
            float t0 = b.wisps + 6 + i * 6.5F;
            if (t == (int) t0) CineSound.flat("minecraft:entity.vex.ambient", 0.18F, 0.7F + 0.05F * (i % 4));
            if (t == (int) t0 + 24 + 7 * (i % 3)) CineSound.flat("minecraft:block.amethyst_block.chime", 0.14F, 0.6F + 0.08F * (i % 3));
        }
        if (t == b.allow) say(c, "w_allow");
        if (t >= b.allow && t < b.see) {
            float k = (t - b.allow) / (float) (b.see - b.allow);
            int every = Math.round(Mth.lerp(k, 28, 16));
            if ((t - b.allow) % every == 0) CineSound.flat("minecraft:entity.warden.heartbeat", 0.45F, 0.6F);
        }
        if (t == b.eye) {
            CineSound.flat("minecraft:entity.elder_guardian.curse", 0.3F, 0.4F);
            CineSound.flat("minecraft:block.beacon.power_select", 0.35F, 0.4F);
        }
        if (t == b.see) say(c, "w_see", 1);
        if (t == b.see + 22) CineFx.flash(0x9FF4FF, 0.1F, 0.05F);
        if (t == b.fade) CineFx.fade(1, 0.03F);
        // the air of the dark
        if (t % 3 == 0 && t < b.fade) {
            Vec3 p = c.at((rnd.nextDouble() - 0.4) * 22, (rnd.nextDouble() - 0.5) * 22, rnd.nextDouble() * 9);
            Ember.drift(p, new Vec3(0, 0.015 + rnd.nextDouble() * 0.02, 0), "minecraft:soul_fire_flame", 80, 0.12F, 0xFFFFFF, 0.5F);
        }
    }

    // ------------------------------------------------------------------ the world

    private float visor(float time) {
        float lit = smooth(ramp(time, b.dead - 26, b.dead - 2));
        String[] lines = {"w_dead", "w_gate", "w_cold", "w_wisps", "w_allow", "w_see"};
        int[] at = {b.dead, b.gate, b.cold, b.wisps, b.allow, b.see};
        float voice = 0;
        for (int i = 0; i < lines.length; i++) voice = Math.max(voice, VoiceBank.level(HelvarBeats.BANK, lines[i], time - at[i]));
        float flicker = 0.85F + 0.15F * Mth.sin(time * 0.7F) * Mth.sin(time * 0.23F);
        return lit * (0.55F + 0.45F * voice) * flicker;
    }

    private void say(SceneCtx c, String line) {
        say(c, line, 0);
    }

    /** {@code extra} more copies on top: the last line must carry over the dark and the swell. */
    private void say(SceneCtx c, String line, int extra) {
        CineSound.line(HelvarBeats.BANK, line, eyes(c), HelvarIntroScript.NAME, HelvarIntroScript.NAME_COLOR, VOICE_COPIES + extra);
    }

    private static final int VOICE_COPIES = 3;
    private static final float THRONE_SCALE = 1.6F;

    /** A ribbon between two points that always faces the camera (vertical and slanted lines too: {@link Draw#strip} lies flat). */
    private static void line(VertexConsumer vc, PoseStack pose, Vec3 cam, Vec3 p0, Vec3 p1, double w, int core, int edge) {
        Vec3 d = p1.subtract(p0);
        Vec3 side = d.cross(p0.add(p1).scale(0.5).subtract(cam));
        if (side.lengthSqr() < 1e-8) return;
        side = side.normalize().scale(w / 2);
        Draw.quad(vc, pose, cam, p0.add(side), p1.add(side), p1, p0, edge, edge, core, core);
        Draw.quad(vc, pose, cam, p0, p1, p1.subtract(side), p0.subtract(side), core, core, edge, edge);
    }

    /** Nothing but him: a black floor at his feet and a black box round the whole stage. */
    private static void blackout(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, Vec3 a) {
        var vc = buffers.getBuffer(net.minecraft.client.renderer.RenderType.debugQuads());
        int k = 0xFF000000;
        double r = 150, y0 = a.y + 0.02, y1 = a.y + r;
        Vec3 f00 = new Vec3(a.x - r, y0, a.z - r), f10 = new Vec3(a.x + r, y0, a.z - r), f11 = new Vec3(a.x + r, y0, a.z + r), f01 = new Vec3(a.x - r, y0, a.z + r);
        Vec3 c00 = f00.add(0, y1 - y0, 0), c10 = f10.add(0, y1 - y0, 0), c11 = f11.add(0, y1 - y0, 0), c01 = f01.add(0, y1 - y0, 0);
        Draw.quad(vc, pose, cam, f00, f10, f11, f01, k, k, k, k);
        Draw.quad(vc, pose, cam, c00, c10, c11, c01, k, k, k, k);
        Draw.quad(vc, pose, cam, f00, f10, c10, c00, k, k, k, k);
        Draw.quad(vc, pose, cam, f10, f11, c11, c10, k, k, k, k);
        Draw.quad(vc, pose, cam, f11, f01, c01, c11, k, k, k, k);
        Draw.quad(vc, pose, cam, f01, f00, c00, c01, k, k, k, k);
        buffers.endBatch(net.minecraft.client.renderer.RenderType.debugQuads());
    }

    @Override
    public void render(SceneCtx c, PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float partial) {
        float time = c.time(partial);
        Vec3 a = c.anchor;
        Vec3 e = eyes(c);
        blackout(pose, buffers, cam, a);
        HelvarFx.throne(pose, buffers, cam, a.add(c.front.scale(1.5 * THRONE_SCALE)), c.front, THRONE_SCALE, 1, 0);
        float v = visor(time);
        float near = 1 - ramp(time, b.allow, b.see);
        if (v > 0) {
            Vec3 side = c.right.scale(0.34);
            Vec3 front = c.front.scale(0.45);
            HelvarFx.light(pose, buffers, cam, e.add(front).add(side), 0.5F + 0.4F * near, HelvarFx.argbA(0x7FE8FF, 0.9F * v), HelvarFx.FLARE, 0);
            HelvarFx.light(pose, buffers, cam, e.add(front).subtract(side), 0.5F + 0.4F * near, HelvarFx.argbA(0x7FE8FF, 0.9F * v), HelvarFx.FLARE, 0);
            HelvarFx.light(pose, buffers, cam, e.add(front), 2.6F, HelvarFx.argbA(BLUE, 0.22F * v), HelvarFx.GLOW, 0);
            buffers.endBatch();
        }
        enforcerRender(c, pose, buffers, cam, partial, time);
        // the Sanctum's candles: a pale stub, a blue flame; the cold one has its chain lying slack beside it
        float rim = smooth(ramp(time, 10, b.dead));
        VertexConsumer g = buffers.getBuffer(CineRenderTypes.glow());
        for (int i = 0; i < CANDLES; i++) {
            Vec3 p = candle(c, i);
            float f = flame(i, time);
            float glow = Math.max(f, i == 0 ? 0.12F : 0);
            int wax = HelvarFx.argbA(i == 0 ? 0x6A7488 : 0xB8D4F0, 0.55F * (i == 0 ? 0.6F : 0.25F + 0.75F * f));
            line(g, pose, cam, p, p.add(0, CANDLE_H, 0), 0.42, wax, wax & 0xFFFFFF);
        }
        // the Enforcer's chain, blue gone grey: links on the floor from the cold candle, once it has parted
        Vec3 cold = candle(c, 0);
        float slack = smooth(ramp(time, b.snap, b.snap + 10));
        for (int i = 0; i < 9; i++) {
            Vec3 p0 = cold.add(c.front.scale(0.4 + 0.5 * i)).add(c.right.scale(0.25 * Mth.sin(i * 1.3F) - 0.1 * i)).add(0, 0.05, 0);
            Vec3 p1 = p0.add(c.front.scale(0.34)).add(c.right.scale(-0.05));
            int link = HelvarFx.argbA(0x6A7488, 0.5F * slack * (1 - 0.06F * i));
            Draw.strip(g, pose, cam, p0, p1, i % 2 == 0 ? 0.18 : 0.1, link, link & 0xFFFFFF);
        }
        buffers.endBatch(CineRenderTypes.glow());
        for (int i = 0; i < CANDLES; i++) {
            float f = flame(i, time);
            if (f <= 0.01F) continue;
            Vec3 top = candle(c, i).add(0, CANDLE_H + 0.35, 0);
            HelvarFx.light(pose, buffers, cam, top, 1.1F * (0.5F + 0.5F * f), HelvarFx.argbA(0xBFE8FF, 0.95F * f), HelvarFx.FLARE, 0);
            HelvarFx.light(pose, buffers, cam, top, 3.4F * f, HelvarFx.argbA(BLUE, 0.3F * f), HelvarFx.GLOW, 0);
            HelvarFx.light(pose, buffers, cam, candle(c, i).add(0, 0.2, 0), 4.5F * f, HelvarFx.argbA(0x1C6CB0, 0.1F * f), HelvarFx.GLOW, 0);
        }
        buffers.endBatch();
        // the barest rim of cold light behind him, so the shape of him can be made out and no more
        float shape = rim * (1 - 0.3F * ramp(time, b.allow, b.see));
        Vec3 back = a.add(c.front.scale(-0.5)).add(0, 4.2, 0);
        HelvarFx.light(pose, buffers, cam, back, 9F, HelvarFx.argbA(0x1C6CB0, 0.15F * shape), HelvarFx.GLOW, 0);
        HelvarFx.light(pose, buffers, cam, a.add(0, 0.3, 0), 6F, HelvarFx.argbA(BLUE, 0.06F * shape), HelvarFx.GLOW, 0);
        buffers.endBatch();
        // the wisps he made wrong
        for (int i = 0; i < WISPS; i++) {
            Vec3 p = wisp(c, i, time);
            if (p == null) continue;
            float k = (time - (b.wisps + 6 + i * 6.5F)) / 70F;
            float vis = ramp(k, 0, 0.12F) * (1 - ramp(k, 1.0F, 1.4F));
            int col = wispColor(i, time, vis);
            // a short trail of where it was
            for (int s = 1; s <= 4; s++) {
                Vec3 q = wisp(c, i, time - 2.2F * s);
                if (q == null) break;
                HelvarFx.light(pose, buffers, cam, q, 0.55F * (1 - 0.18F * s), HelvarFx.argbA(0xC9FF9A, 0.16F * vis * (5 - s) / 4F), HelvarFx.GLOW, 0);
            }
            HelvarFx.light(pose, buffers, cam, p, 0.5F, col, HelvarFx.FLARE, time * 0.1F);
            HelvarFx.light(pose, buffers, cam, p, 2.2F, (col & 0xFFFFFF) | (((col >>> 24) / 4) << 24), HelvarFx.GLOW, 0);
        }
        buffers.endBatch();
        eye(c, pose, buffers, cam, time);
    }

    /** The Hadean Enforcer, in the warm light of a thing remembered: held by blue chains to his candle, struck, falling, let go in embers. */
    private void enforcerRender(SceneCtx c, PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float partial, float time) {
        if (time >= b.down + 40) return;
        Vec3 en = enforcer(c);
        float yaw = yawToward(c.front);
        Vec3 chest = en.add(0, 1.9 * EN_SCALE, 0);
        // the chains: from his candle and from the floor behind him, taut, until they part
        float held = 1 - smooth(ramp(time, b.snap - 1, b.snap + 3));
        if (held > 0.02F) {
            int blue = HelvarFx.argbA(BLUE, 0.85F * held);
            Vec3 top = candle(c, 0).add(0, CANDLE_H, 0);
            HelvarFx.chain(pose, buffers, cam, top, chest, blue, time);
            for (int s = -1; s <= 1; s += 2) {
                HelvarFx.chain(pose, buffers, cam, en.add(c.right.scale(2.6 * s)).add(c.front.scale(-1.2)).add(0, 0.2, 0), chest.add(0, -0.4, 0), blue, time);
            }
            buffers.endBatch(CineRenderTypes.glow());
            HelvarFx.light(pose, buffers, cam, chest, 4.5F, HelvarFx.argbA(BLUE, 0.2F * held), HelvarFx.GLOW, 0);
            buffers.endBatch();
        }
        if (net.minecraftforge.fml.ModList.get().isLoaded("hadean_breathe")) {
            // standing his guard, chained; the blow rocks him back; he drops to a knee and goes forward onto his sword
            float guard = 1 - smooth(ramp(time, b.kill, b.snap + 6));
            float kneel = smooth(ramp(time, b.kill + 4, b.snap + 20));
            float rock = 6F * smooth(ramp(time, b.kill, b.kill + 5)) * (1 - smooth(ramp(time, b.kill + 5, b.snap + 8)));
            float fall = ramp(time, b.snap + 20, b.down);
            float tilt = rock - 78F * fall * fall;
            float alpha = 0.92F * (1 - smooth(ramp(time, b.down - 2, b.down + 36)));
            // the fire in him dims as he goes
            int argb = ((int) (Mth.clamp(alpha, 0, 1) * 255) << 24) | HelvarFx.lerp(0xFFD2B0, 0xFF5A20, ramp(time, b.snap, b.down));
            com.groid.cinematics.compat.hadean.client.HadeanVision.draw(en, yaw, EN_SCALE, argb, guard, kneel, tilt, pose, buffers, cam, partial);
            buffers.endBatch(CineRenderTypes.glow());
        }
        // the player's blow: two strokes of white light across him
        float age = time - b.kill;
        if (age >= 0 && age < 10) {
            float k = 1 - age / 10F;
            VertexConsumer s = buffers.getBuffer(CineRenderTypes.glow());
            int core = Draw.argb(0.95F * k, 1F, 0.95F, 0.85F), edge = Draw.argb(0, 1F, 0.7F, 0.4F);
            float grow = smooth(Math.min(1, age / 3F));
            Vec3 a0 = chest.add(c.right.scale(-2.4)).add(0, 2.0, 0), a1 = chest.add(c.right.scale(2.2)).add(0, -1.6, 0);
            line(s, pose, cam, a0, a0.lerp(a1, grow), 0.55 * k + 0.1, core, edge);
            Vec3 b0 = chest.add(c.right.scale(2.0)).add(0, 1.6, 0), b1 = chest.add(c.right.scale(-1.8)).add(0, -1.2, 0);
            line(s, pose, cam, b0, b0.lerp(b1, Math.max(0, grow - 0.15F)), 0.35 * k + 0.05, core, edge);
            buffers.endBatch(CineRenderTypes.glow());
        }
    }

    /** His seal's eye, large over the throne: a closed lid that parts, an iris of cold light, no pupil but the dark. */
    private void eye(SceneCtx c, PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float time) {
        float open = smooth(ramp(time, b.eye, b.eye + 44));
        float closed = smooth(ramp(time, b.eye - 20, b.eye));
        if (closed <= 0.01F) return;
        Vec3 mid = c.anchor.add(c.front.scale(-6)).add(0, EYE_UP, 0);
        VertexConsumer g = buffers.getBuffer(CineRenderTypes.glow());
        float pulse = 0.85F + 0.15F * Mth.sin(time * 0.2F);
        int core = Draw.argb(0.9F * closed * pulse, 0.45F, 0.95F, 1F), edge = Draw.argb(0, 0.1F, 0.4F, 1F);
        double h = EYE_W * 0.42 * open;
        Vec3 prevU = null, prevL = null;
        int n = 28;
        for (int i = 0; i <= n; i++) {
            double u = -1 + 2.0 * i / n;
            double x = u * EYE_W * closed;
            double bow = (1 - u * u) * h;
            Vec3 up = mid.add(c.right.scale(x)).add(0, bow, 0), lo = mid.add(c.right.scale(x)).add(0, -bow * 0.85, 0);
            if (prevU != null) {
                line(g, pose, cam, prevU, up, 0.55, core, edge);
                line(g, pose, cam, prevL, lo, 0.55, core, edge);
            }
            prevU = up;
            prevL = lo;
        }
        // the lashes of the closed eye, drawn in as it parts
        if (open < 0.9F) {
            for (int i = 2; i < n - 1; i += 3) {
                double u = -1 + 2.0 * i / n;
                Vec3 p = mid.add(c.right.scale(u * EYE_W * closed)).add(0, -(1 - u * u) * h * 0.85, 0);
                line(g, pose, cam, p, p.add(c.right.scale(u * 0.6)).add(0, -1.3 * closed * (1 - open), 0), 0.3, core, edge);
            }
        }
        buffers.endBatch(CineRenderTypes.glow());
        if (open > 0.05F) {
            float seeing = ramp(time, b.eye + 14, b.eye + 50) * (0.85F + 0.15F * Mth.sin(time * 0.3F));
            HelvarFx.light(pose, buffers, cam, mid, 8.5F * open, HelvarFx.argbA(0x38E8FF, 0.5F * seeing), HelvarFx.GLOW, 0);
            HelvarFx.light(pose, buffers, cam, mid, 3.2F * open, HelvarFx.argbA(0xBFF4FF, 0.9F * seeing), HelvarFx.FLARE, 0);
            // the pupil: a ring of dark within the light, a slit
            VertexConsumer r = buffers.getBuffer(CineRenderTypes.glow());
            Draw.ring(r, pose, cam, mid, 1.3 * open, 1.9 * open, 40, Draw.argb(0.6F * seeing, 0.5F, 0.95F, 1F), Draw.argb(0, 0.2F, 0.5F, 1F));
            buffers.endBatch(CineRenderTypes.glow());
        }
    }

    @Override
    public @Nullable Fog fog(SceneCtx c, float partial) {
        float time = c.time(partial);
        // the dark closes in on everything but his ring; opens a little for the face, and for the eye
        float far = 66 - 14 * ramp(time, b.allow, b.see) + 40 * ramp(time, b.see, b.fade);
        return new Fog(1, far, 0.004F, 0.008F, 0.014F);
    }

    @Override
    public void end(SceneCtx c) {
        CineFx.vignette(0);
        CineFx.fade(0, 1);
    }
}
