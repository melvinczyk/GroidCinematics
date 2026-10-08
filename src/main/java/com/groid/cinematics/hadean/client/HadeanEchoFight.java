package com.groid.cinematics.hadean.client;

import com.groid.cinematics.client.CineFx;
import com.groid.cinematics.client.SceneCtx;
import com.groid.cinematics.client.Shot;
import com.groid.cinematics.client.fx.CineRenderTypes;
import com.groid.cinematics.client.fx.Draw;
import com.groid.cinematics.client.fx.Ember;
import com.groid.cinematics.client.fx.Ghost;
import com.groid.cinematics.hadean.HadeanBeats;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import vzling.hadean.breathe.client.model.animation.HadeanEnforcerEntityAnimation;
import vzling.hadean.breathe.client.model.animation.HadeanEnforcerEntityAnimation2;

import java.util.ArrayList;
import java.util.List;

import static com.groid.cinematics.hadean.client.HadeanFx.BLUE;
import static com.groid.cinematics.hadean.client.HadeanFx.EMBER;
import static com.groid.cinematics.hadean.client.HadeanFx.GOLD;
import static com.groid.cinematics.hadean.client.HadeanFx.PALE;
import static com.groid.cinematics.hadean.client.HadeanFx.RED;
import static com.groid.cinematics.hadean.client.HadeanFx.ramp;
import static com.groid.cinematics.hadean.client.HadeanFx.smooth;

/**
 * The nine nights: "I held the king's gate against the clerk's dead." His echo (a red spectre of him, in the Enforcer's own model) stands in the
 * gate and fights the clerk's dead for real, with the clips of his own fighting style (slash, kick, sweeps, uppercut, guard, leap), every blow
 * landing on a body that is there to take it. Three waves in {@link HadeanBeats.Wake#FIGHT} ticks:
 * <pre>
 *  one    a slash, a short kick, a slash: they come singly, and he is not hurried
 *  two    a sweep, a double sweep, an uppercut that throws one over the gate: they come in a rush
 *  three  the horde: he takes the guard and holds it while they break on him, then leaps and brings the sword down; the blast takes them all
 *  after  the last of them fades; "Not one of them passed."
 * </pre>
 * The dead are wither skeletons drawn as pale light; each has a tick it reaches him, a tick it falls and a way it falls. Times here are the
 * fight's own ticks ({@code u}, 0 at "The clerk sent his dead").
 */
final class HadeanEchoFight {
    static final int LENGTH = HadeanBeats.Wake.FIGHT;
    /** Where the echo stands (forward of him), and how far in front of him a body stops to be hit. */
    static final double GATE = 4.0, REACH = 2.1;
    private static final float WALK = 0.22F;
    private static final int ECHO_RGB = 0xFFC8A0, AURA_RGB = 0xFF4A18, DEAD_RGB = 0x4C9BE0;

    private enum Style { FLY, LAUNCH, BLAST }

    private enum Kind { SLASH, KICK, SWEEP, UPPER, SLAM }

    /** A dead man: reaches his place at {@code arrive}, falls at {@code die}. */
    private record Foe(int arrive, int die, double fc, double lane, Style style, float scale, int seed) {
        int life() {
            return style == Style.LAUNCH ? 42 : style == Style.BLAST ? 30 : 34;
        }
    }

    /** A blow of his: the clip that is played, and when (fight ticks), how fast, which of the clip's moments is the hit. */
    private record Move(AnimationDefinition clip, float start, float speed) {
        float end() {
            return start + clip.lengthInSeconds() * 20F / speed;
        }
    }

    /** The guard: a clip held at one moment. */
    private record Hold(AnimationDefinition clip, float at, float from, float to) {}

    private record Hit(int tick, Kind kind, double lane, float power) {}

    private final List<Foe> foes = new ArrayList<>();
    private final List<Move> moves = new ArrayList<>();
    private final List<Hold> holds = new ArrayList<>();
    private final List<Hit> hits = new ArrayList<>();
    private static final AnimationDefinition GUARD = HadeanEnforcerEntityAnimation.SWORD_BLOCK;

    HadeanEchoFight() {
        // ---- one: singly
        move(HadeanEnforcerEntityAnimation.SLASH, 28, 1.6F);
        foe(43, 43, 6.3, 0.0, Style.FLY);
        hit(43, Kind.SLASH, 0.0, 1F);
        move(HadeanEnforcerEntityAnimation.SHORT_KICK, 61, 1.1F);
        foe(75, 75, 6.2, 0.5, Style.FLY);
        hit(75, Kind.KICK, 0.5, 1F);
        move(HadeanEnforcerEntityAnimation.SLASH, 96, 1.6F);
        foe(111, 111, 6.3, -0.4, Style.FLY);
        hit(111, Kind.SLASH, -0.4, 1F);
        // ---- two: a rush
        move(HadeanEnforcerEntityAnimation.SWEEP, 128, 1.5F);
        foe(135, 135, 6.3, -1.5, Style.FLY);
        foe(135, 136, 6.2, -0.4, Style.FLY);
        hit(135, Kind.SWEEP, -0.8, 1.1F);
        foe(142, 142, 6.3, 0.9, Style.FLY);
        foe(142, 143, 6.0, 1.9, Style.FLY);
        hit(142, Kind.SWEEP, 1.4, 1.1F);
        move(HadeanEnforcerEntityAnimation2.DOUBLE_SWEEP, 160, 1.4F);
        foe(167, 167, 6.3, -1.6, Style.FLY);
        foe(167, 168, 6.2, 0.4, Style.FLY);
        hit(167, Kind.SWEEP, -0.6, 1.2F);
        foe(174, 174, 6.3, 1.5, Style.FLY);
        foe(174, 175, 6.2, -0.6, Style.FLY);
        foe(174, 176, 6.8, 0.2, Style.FLY);
        hit(174, Kind.SWEEP, 0.5, 1.3F);
        move(HadeanEnforcerEntityAnimation2.UPPERCUT, 192, 1.25F);
        foe(211, 211, 6.0, 0.0, Style.LAUNCH);
        foe(211, 213, 6.4, -1.2, Style.LAUNCH);
        foe(212, 214, 6.4, 1.1, Style.LAUNCH);
        hit(211, Kind.UPPER, 0.0, 1.4F);
        // ---- three: the horde breaks on his guard, and the sword comes down
        holds.add(new Hold(GUARD, 0.7F, 224, 264));
        for (int i = 0; i < 20; i++) {
            RandomSource r = RandomSource.create(700 + i);
            int row = i / 6;
            double fc = 6.2 + row * 1.15 + r.nextDouble() * 0.3;
            double lane = (i % 6 - 2.5) * 1.05 + (r.nextDouble() - 0.5) * 0.4;
            int arrive = 216 + Math.round(i * 3.4F);
            int die = 290 + Math.round((float) (Math.hypot(fc - GATE, lane) * 0.9));
            foes.add(new Foe(arrive, die, fc, lane, Style.BLAST, 0.96F + r.nextFloat() * 0.1F, 700 + i));
        }
        move(HadeanEnforcerEntityAnimation.JUMP, 262, 0.9F);
        hit(290, Kind.SLAM, 0.0, 2F);
        holds.add(new Hold(GUARD, 0.7F, 300, LENGTH + 40));
    }

    private void foe(int arrive, int die, double fc, double lane, Style style) {
        foes.add(new Foe(arrive, die, fc, lane, style, 0.96F + RandomSource.create(arrive * 31L + die).nextFloat() * 0.1F, arrive * 7 + die));
    }

    private void move(AnimationDefinition clip, float start, float speed) {
        moves.add(new Move(clip, start, speed));
    }

    private void hit(int tick, Kind kind, double lane, float power) {
        hits.add(new Hit(tick, kind, lane, power));
    }

    // ------------------------------------------------------------------ him

    /** The echo's alpha: stepping out of his chest as a light, standing in the gate, going home again. */
    float presence(float u) {
        return ramp(u, 22, 40) * (1F - ramp(u, LENGTH - 18, LENGTH + 4));
    }

    /** A step forward on each blow. */
    private double lunge(float u) {
        double f = 0;
        for (Hit h : hits) {
            if (h.kind == Kind.SLAM) continue;
            float d = (u - h.tick) / 5F;
            f += 0.5 * h.power * Math.exp(-d * d);
        }
        return f;
    }

    /** How much of him is in a blow right now: 0 at guard, 1 swinging. */
    private float busy(float u) {
        float w = 0;
        for (Move m : moves) w = Math.max(w, moveWeight(m, u));
        return w;
    }

    private static float moveWeight(Move m, float u) {
        return ramp(u, m.start, m.start + 2.5F) * (1F - ramp(u, m.end() - 4F, m.end()));
    }

    /** His body at fight tick {@code u}: the guard between blows, each blow's own clip while it lasts, the breath over it. */
    void pose(HadeanPoseModel m, float u) {
        float total = 0;
        for (Move mv : moves) total += moveWeight(mv, u);
        float holdW = 0;
        for (Hold h : holds) holdW += ramp(u, h.from, h.from + 5F) * (1F - ramp(u, h.to - 5F, h.to));
        float other = Math.min(1F, total);
        // between blows he is in the guard (the sword up, his weight on his back foot)
        float rest = 1F - other;
        m.clip(GUARD, 0.7F, rest * (0.85F + 0.15F * Mth.sin(u * 0.13F)));
        for (Move mv : moves) {
            float w = moveWeight(mv, u);
            if (w <= 0.001F) continue;
            m.clip(mv.clip, (u - mv.start) / 20F * mv.speed, w / Math.max(1F, total));
        }
        float breath = Mth.sin(u * 0.16F);
        m.rot("body", 1.2F * breath * (1F - other), 0, 0);
        m.rot("head", -3F * breath * (1F - other) + 6F * holdW, 0, 0);
    }

    Vec3 pos(SceneCtx c, float u) {
        return c.at(GATE + lunge(u), 0, 0);
    }

    Vec3 head(SceneCtx c, float u) {
        net.minecraft.world.entity.Entity e = c.subject();
        return c.at(GATE + lunge(u), 0, e != null ? Math.max(1.78F, e.getEyeHeight()) : 1.78F);
    }

    // ------------------------------------------------------------------ them

    /** A body's place at {@code u}: scene-frame (forward, right, up), alpha, tilt in degrees, and whether it is walking. Null if it is not there. */
    @Nullable
    private double[] foeAt(Foe f, float u) {
        double dist = Math.min(26D, WALK * f.arrive + 6D);
        double start = f.arrive - dist / WALK;
        if (u < start - 1) return null;
        if (u < f.arrive) {
            double fw = f.fc + (f.arrive - u) * WALK;
            return new double[]{fw, f.lane, 0, 1 - ramp((float) fw, 20F, 33F), 0, 1};
        }
        if (u < f.die) {
            double jit = 0.05 * Math.sin(u * 0.9 + f.seed);
            return new double[]{f.fc + jit, f.lane, 0, 1, 0, 0};
        }
        float k = (u - f.die) / f.life();
        if (k >= 1F) return null;
        float fade = 1F - ramp(k, 0.5F, 1F);
        switch (f.style) {
            case FLY -> {
                float kk = Math.min(1F, k * 1.3F);
                double df = 3.4 * (1 - (1 - kk) * (1 - kk));
                double dy = k < 0.62F ? 1.1 * Math.sin(Math.PI * Math.min(1F, k * 1.6F)) : 0;
                return new double[]{f.fc + df, f.lane * (1 + 0.5 * k), dy, fade, 80 * smooth(Math.min(1F, k * 1.8F)), 1};
            }
            case LAUNCH -> {
                return new double[]{f.fc + 1.6 * k, f.lane * (1 + 0.3 * k), 5.0 * Math.sin(Math.PI * k), 1F - ramp(k, 0.65F, 1F), 540 * k, 1};
            }
            default -> {
                double ang = Math.atan2(f.lane, f.fc - GATE);
                double push = 3.4 * smooth(Math.min(1F, k * 1.1F));
                double dy = 0.9 * Math.sin(Math.PI * Math.min(1F, k * 2F));
                return new double[]{f.fc + Math.cos(ang) * push, f.lane + Math.sin(ang) * push, dy, fade, 85 * smooth(Math.min(1F, k * 2.2F)), 1};
            }
        }
    }

    // ------------------------------------------------------------------ the camera

    private Shot s(Vec3 eye, Vec3 look, float fov, boolean cut) {
        return new Shot(eye, look, fov, 0, cut).asFree();
    }

    /** The camera at fight tick {@code u} ({@code cut}: a new shot begins this tick). */
    Shot shot(SceneCtx c, float u, int tick) {
        int t = tick;
        if (u < 60) {
            // behind him, low at his shoulder: the dark coming down the hall
            float k = u / 60F;
            return s(c.at(-3.2 + 1.6 * k, 1.9 - 0.5 * k, 2.0), c.at(13, 0, 1.2), 58, t == 0);
        }
        if (u < 128) {
            // from the side, tracking: the blows land across the frame
            float k = (u - 60) / 68F;
            return s(c.at(5.0 + 1.0 * k, -4.6 + 0.4 * k, 1.35), c.at(GATE + 1.6 + lunge(u) * 0.5, 0, 1.3), 46, t == 60);
        }
        if (u < 190) {
            // high, from the side of the dead: the sweeps fan out under him
            float k = (u - 128) / 62F;
            return s(c.at(10.5 - 1.2 * k, -5.2 + 1.2 * k, 4.6 - 0.8 * k), c.at(GATE + 0.8, 0, 1.2), 50, t == 128);
        }
        if (u < 226) {
            // low in front, from the ground: the uppercut throws a man over the gate
            float k = (u - 190) / 36F;
            return s(c.at(9.4, 1.4 - 0.8 * k, 0.35), c.at(GATE + 1.4, 0, 1.6 + 2.2 * smooth(Math.max(0, (k - 0.35) / 0.65))), 62, t == 190);
        }
        if (u < 264) {
            // over his shoulder as the horde piles into his guard: he does not move
            float k = (u - 226) / 38F;
            return s(c.at(-1.2 + 0.8 * k, 1.3, 2.5 - 0.1 * k), c.at(8.5, -0.2, 1.1), 52 - 6 * k, t == 226);
        }
        if (u < 290) {
            // low wide from the side: he leaves the ground
            float k = (u - 264) / 26F;
            return s(c.at(4.4, -7.4 + 1.2 * k, 0.8), c.at(GATE + 1.4, 0, 1.6 + 1.6 * Math.sin(Math.PI * Math.min(1F, k * 1.15F))), 66, t == 264);
        }
        if (u < 312) {
            // high, looking down on the blast
            float k = (u - 290) / 22F;
            return s(c.at(1.2 - 0.8 * k, -5.8 + 1.0 * k, 6.6 - 0.6 * k), c.at(6.4, 0, 0.4), 62, t == 290);
        }
        // the last of them going out: a slow push on him standing in the gate
        float k = smooth((u - 312) / (float) (LENGTH - 312));
        return s(c.at(8.8 - 1.6 * k, 0.5 - 0.2 * k, 1.3 + 0.1 * k), c.at(GATE, 0, 1.7 + 0.1 * k), 48 - 6 * k, t == 312);
    }

    // ------------------------------------------------------------------ what happens

    void tick(SceneCtx c, int u, RandomSource rnd, Vec3 chest) {
        if (u < 0 || u > LENGTH + 10) return;
        Vec3 echoAt = pos(c, u);
        if (u == 0) {
            HadeanFx.flat("minecraft:block.respawn_anchor.charge", 0.5F, 0.55F);
        }
        if (u == 22) {
            // the light reaches the gate and he stands up in it
            HadeanFx.at("minecraft:block.beacon.activate", c.at(GATE, 0, 1), 0.5F, 0.5F);
            HadeanFx.at("minecraft:entity.blaze.shoot", c.at(GATE, 0, 1), 0.7F, 0.4F);
            HadeanFx.burst(c.at(GATE, 0, 0.2), 40, 0.8F, 0.5F, rnd, false);
            CineFx.shake(c.anchor, 40, 0.35F, 10);
        }
        if (u == LENGTH - 16) HadeanFx.at("minecraft:block.respawn_anchor.deplete", chest, 0.5F, 0.6F);
        // each blow
        for (Hit h : hits) if (u == h.tick) strike(c, h, rnd);
        // the fall of each body
        boolean voiced = false;
        for (Foe f : foes) {
            if (u != f.die) continue;
            double[] p = foeAt(f, u);
            Vec3 at = c.at(f.fc, f.lane, 1.0);
            HadeanFx.burst(at, 7, 0.5F, 0.3F, rnd, true);
            if (!voiced) {
                voiced = true;
                HadeanFx.at("minecraft:entity.wither_skeleton.death", at, 0.5F, 0.55F + rnd.nextFloat() * 0.2F);
            }
        }
        // the guard: they come on, and he holds
        for (Hold h : holds) {
            if (u > h.from + 6 && u < h.to - 6 && (u - h.from) % 8 == 0) {
                Vec3 at = c.at(GATE + 1.0, (rnd.nextFloat() - 0.5) * 1.6, 1.0 + rnd.nextFloat() * 0.8);
                HadeanFx.at("minecraft:item.shield.block", at, 0.85F, 0.55F + rnd.nextFloat() * 0.3F);
                HadeanFx.sparks(at, 9, 0.25, rnd, 0xFFB060);
                if (u % 16 == 0) CineFx.shake(c.anchor, 40, 0.16F, 6);
            }
        }
        // the gate's fire
        if (u % 3 == 0 && presence(u) > 0.2F) {
            Ember.drift(echoAt.add((rnd.nextDouble() - 0.5) * 0.8, 0.2 + rnd.nextDouble() * 1.6, (rnd.nextDouble() - 0.5) * 0.8), new Vec3(0, 0.04 + rnd.nextDouble() * 0.04, 0),
                    rnd.nextFloat() < 0.3F ? "minecraft:lava" : "minecraft:flame", 28, 0.04F, 0xFFFFFF, 1F);
        }
    }

    private void strike(SceneCtx c, Hit h, RandomSource rnd) {
        Vec3 at = c.at(GATE + REACH - 0.2, h.lane, 1.1);
        switch (h.kind) {
            case SLASH -> {
                HadeanFx.at("minecraft:entity.player.attack.sweep", at, 1.2F, 0.5F);
                HadeanFx.at("minecraft:item.trident.hit", at, 0.8F, 0.6F);
                HadeanFx.at("minecraft:entity.wither_skeleton.hurt", at, 0.6F, 0.6F);
                CineFx.shake(c.anchor, 40, 0.28F, 7);
            }
            case KICK -> {
                HadeanFx.at("minecraft:entity.player.attack.knockback", at, 1.3F, 0.5F);
                HadeanFx.at("minecraft:entity.wither_skeleton.hurt", at, 0.6F, 0.5F);
                CineFx.shake(c.anchor, 40, 0.34F, 8);
            }
            case SWEEP -> {
                HadeanFx.at("minecraft:entity.player.attack.sweep", at, 1.3F, 0.45F);
                HadeanFx.at("minecraft:item.trident.hit_ground", at, 0.7F, 0.6F);
                HadeanFx.at("minecraft:entity.wither_skeleton.hurt", at, 0.6F, 0.55F);
                CineFx.shake(c.anchor, 40, 0.34F, 8);
            }
            case UPPER -> {
                HadeanFx.at("minecraft:entity.player.attack.strong", at, 1.4F, 0.4F);
                HadeanFx.at("minecraft:entity.blaze.shoot", at, 0.8F, 0.4F);
                HadeanFx.at("minecraft:entity.wither_skeleton.hurt", at, 0.7F, 0.5F);
                CineFx.shake(c.anchor, 40, 0.5F, 12);
                CineFx.flash(0xFF9A50, 0.2F, 0.08F);
            }
            case SLAM -> {
                Vec3 g = c.at(GATE + 1.2, 0, 0.1);
                HadeanFx.at("minecraft:entity.generic.explode", g, 1.6F, 0.45F);
                HadeanFx.at("minecraft:block.anvil.land", g, 1.2F, 0.35F);
                HadeanFx.at("minecraft:entity.lightning_bolt.thunder", g, 0.7F, 0.55F);
                CineFx.shake(c.anchor, 60, 1.0F, 26);
                CineFx.flash(0xFFC080, 0.45F, 0.06F);
                HadeanFx.burst(g, 90, 1.4F, 0.9F, rnd, false);
            }
        }
        HadeanFx.sparks(at, 16, 0.4, rnd, 0xFFA050);
        HadeanFx.burst(at.add(0, -0.3, 0), 10, 0.5F, 0.3F, rnd, true);
    }

    // ------------------------------------------------------------------ what is drawn

    void render(SceneCtx c, PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, float partial, float u, float in, Vec3 chest) {
        if (in <= 0.01F) return;
        float pres = presence(u) * in;
        Vec3 g = pos(c, u);
        // the light stepping out of his chest and going home
        float out = ramp(u, 0, 24), back = ramp(u, LENGTH - 20, LENGTH + 2);
        if (out < 1F && u >= 0) {
            Vec3 p = chest.lerp(c.at(GATE, 0, 1.1), smooth(out)).add(0, 0.4 * Math.sin(Math.PI * out), 0);
            Vec3 pb = chest.lerp(c.at(GATE, 0, 1.1), smooth(Math.max(0, out - 0.12F)));
            HadeanFx.orb(ps, buffers, cam, p, pb, 0.24F, RED, in, u);
        }
        if (back > 0F && back < 1F) {
            Vec3 p = c.at(GATE, 0, 1.1).lerp(chest, smooth(back));
            HadeanFx.orb(ps, buffers, cam, p, c.at(GATE, 0, 1.1).lerp(chest, smooth(Math.max(0, back - 0.12F))), 0.24F, RED, in, u);
        }
        // the gate's ground: his fire under him
        VertexConsumer glow = buffers.getBuffer(CineRenderTypes.glow());
        Draw.ring(glow, ps, cam, g.add(0, 0.04, 0), 0.2, 2.3 + 0.2 * busy(u), 40, HadeanFx.col(RED, 0.42F * pres), 0);
        HadeanFx.sigil(ps, buffers, cam, g, 1.9, ramp(u, 18, 50) * (1F - back), 0.8F * in, RED, u);

        // the dead
        Entity dead = Ghost.actor("minecraft:wither_skeleton", "hd_dead");
        if (dead != null) {
            for (Foe f : foes) {
                double[] p = foeAt(f, u);
                if (p == null) continue;
                float alpha = (float) p[3] * (f.style == Style.BLAST ? 0.34F : 0.5F) * in;
                if (alpha < 0.03F) continue;
                int argb = ((int) (alpha * 255) << 24) | DEAD_RGB;
                boolean walking = p[5] > 0.5;
                boolean dying = u >= f.die;
                int seed = f.seed;
                boolean attacking = !walking && !dying;
                float swing = ((u * 0.9F + seed * 3F) % 12F) / 12F;
                Ghost.draw(dead, c.at(p[0], p[1], p[2]), c.yaw + 180F, f.scale, argb, ps, buffers, cam, partial, ent -> {
                    if (ent instanceof LivingEntity l) {
                        l.walkAnimation.update(walking || dying ? 0.8F : 0.1F, 0.5F);
                        l.attackAnim = attacking ? swing : 0F;
                        l.oAttackAnim = l.attackAnim;
                        l.swinging = attacking;
                    }
                }, false, true, (float) p[4]);
            }
        }

        // him: the echo, with the last few moments of his sword behind him as fainter copies of himself
        Entity echo = Ghost.actor("hadean_breathe:hadean_enforcer", "hd_past");
        if (echo != null && pres > 0.02F) {
            float act = busy(u);
            for (int i = 2; i >= 0; i--) {
                float uu = u - i * 2.6F;
                float a = pres * (i == 0 ? 0.9F : 0.3F * act / i);
                if (a < 0.02F) continue;
                int argb = ((int) (Math.min(1F, a) * 255) << 24) | ECHO_RGB;
                // the real skin drawn translucent, tinted fire
                final float at = uu;
                Entity actor = echo;
                HadeanStage.echo(actor, m -> pose(m, at));
                try {
                    Ghost.draw(echo, pos(c, uu), c.yaw, 1.0F, argb, ps, buffers, cam, partial, null, false, false, 0F, true);
                    // and the fire he is made of, over his shape
                    if (i == 0) Ghost.draw(echo, pos(c, uu), c.yaw, 1.0F, ((int) (Math.min(1F, pres) * 70) << 24) | AURA_RGB, ps, buffers, cam, partial, null, false, true);
                } finally {
                    HadeanStage.endEcho();
                }
            }
            // the eyes
            Vec3 hd = head(c, u);
            for (int side = -1; side <= 1; side += 2) {
                Vec3 eye = hd.add(c.front.scale(0.27)).add(c.right.scale(0.11 * side)).add(0, -0.03, 0);
                HadeanFx.flame(ps, buffers, cam, eye, 0.07F, HadeanFx.mix(0xFF4A12, GOLD, 0.4F), 0.9F * pres, u, 60 + side);
            }
        }

        // the blows, drawn as the light they leave
        for (Hit h : hits) {
            float age = u - h.tick;
            if (age < -3 || age > 12) continue;
            blow(c, ps, buffers, cam, h, age, in);
        }
        // the leap's landing
        for (Hit h : hits) {
            if (h.kind != Kind.SLAM) continue;
            Vec3 at = c.at(GATE + 1.2, 0, 0);
            HadeanFx.shockwave(ps, buffers, cam, at, u - h.tick, 24, 48, EMBER);
            HadeanFx.shockwave(ps, buffers, cam, at, u - h.tick - 5, 18, 44, RED);
            float pk = ramp(u, h.tick, h.tick + 3) * (1F - ramp(u, h.tick + 4, h.tick + 40));
            HadeanFx.pillar(ps, buffers, cam, at, 6 * smooth((u - h.tick) / 10.0), 1.2, 0.8F * pk * in, RED, u);
        }
    }

    /** One blow's trail of light: a ribbon along the path of the sword, brightest at the head, fading with age. */
    private void blow(SceneCtx c, PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, Hit h, float age, float in) {
        float fade = (1F - ramp(age, 1F, 11F)) * ramp(age, -3F, 0F) * in;
        if (fade <= 0.01F || h.kind == Kind.SLAM) return;
        VertexConsumer vc = buffers.getBuffer(CineRenderTypes.glow());
        Vec3 chest = c.at(GATE + lunge(h.tick), 0, 1.25);
        Vec3 e1, e2;
        double r, th0, th1;
        switch (h.kind) {
            case SWEEP -> {
                // flat, round his waist: from behind his right shoulder across the front
                e1 = c.right;
                e2 = c.front;
                r = 2.0;
                th0 = h.lane < 0 ? Math.toRadians(160) : Math.toRadians(20);
                th1 = h.lane < 0 ? Math.toRadians(20) : Math.toRadians(160);
                chest = chest.add(0, -0.15, 0);
            }
            case UPPER -> {
                // up the front of him, from the ground to over his head
                e1 = c.front;
                e2 = new Vec3(0, 1, 0);
                r = 2.0;
                th0 = Math.toRadians(-70);
                th1 = Math.toRadians(100);
                chest = chest.add(c.front.scale(-0.2)).add(0, -0.1, 0);
            }
            case KICK -> {
                e1 = c.front;
                e2 = new Vec3(0, 1, 0);
                r = 1.5;
                th0 = Math.toRadians(-60);
                th1 = Math.toRadians(30);
                chest = chest.add(0, -0.75, 0);
            }
            default -> {
                // the slash: down and across, on a slant
                e1 = c.right.scale(Math.cos(0.7)).add(0, Math.sin(0.7), 0);
                e2 = c.front;
                r = 1.9;
                th0 = Math.toRadians(150);
                th1 = Math.toRadians(20);
            }
        }
        int seg = 18;
        // the head of the arc runs ahead with age; the tail follows
        double head = Mth.lerp(Mth.clamp((age + 3F) / 5F, 0F, 1F), th0, th1);
        double tail = Mth.lerp(Mth.clamp((age - 2F) / 8F, 0F, 1F), th0, th1);
        for (int i = 0; i < seg; i++) {
            double a0 = Mth.lerp(i / (double) seg, tail, head), a1 = Mth.lerp((i + 1) / (double) seg, tail, head);
            double w0 = 0.05 + 0.36 * (i / (double) seg), w1 = 0.05 + 0.36 * ((i + 1) / (double) seg);
            Vec3 p0 = arcPoint(chest, e1, e2, r, a0), p1 = arcPoint(chest, e1, e2, r, a1);
            Vec3 o0 = arcPoint(chest, e1, e2, r + w0, a0), o1 = arcPoint(chest, e1, e2, r + w1, a1);
            Vec3 n0 = arcPoint(chest, e1, e2, r - w0, a0), n1 = arcPoint(chest, e1, e2, r - w1, a1);
            float k0 = i / (float) seg, k1 = (i + 1) / (float) seg;
            int hot0 = HadeanFx.col(HadeanFx.mix(RED, 0xFFE0B0, k0), fade * k0), hot1 = HadeanFx.col(HadeanFx.mix(RED, 0xFFE0B0, k1), fade * k1);
            int edge0 = HadeanFx.col(RED, 0), edge1 = HadeanFx.col(RED, 0);
            Draw.quad(vc, ps, cam, o0, o1, p1, p0, edge0, edge1, hot1, hot0);
            Draw.quad(vc, ps, cam, p0, p1, n1, n0, hot0, hot1, edge1, edge0);
        }
    }

    private static Vec3 arcPoint(Vec3 center, Vec3 e1, Vec3 e2, double r, double th) {
        return center.add(e1.scale(Math.cos(th) * r)).add(e2.scale(Math.sin(th) * r));
    }
}
