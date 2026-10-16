package com.groid.cinematics.compat.hadean.client;

import com.groid.cinematics.cinema.client.CineFx;
import com.groid.cinematics.cinema.client.SceneCtx;
import com.groid.cinematics.cinema.client.Shot;
import com.groid.cinematics.cinema.fx.CineRenderTypes;
import com.groid.cinematics.cinema.fx.Draw;
import com.groid.cinematics.cinema.fx.Ember;
import com.groid.cinematics.cinema.fx.Ghost;
import com.groid.cinematics.compat.hadean.HadeanBeats;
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

import static com.groid.cinematics.compat.hadean.client.HadeanFx.BLUE;
import static com.groid.cinematics.compat.hadean.client.HadeanFx.EMBER;
import static com.groid.cinematics.compat.hadean.client.HadeanFx.GOLD;
import static com.groid.cinematics.compat.hadean.client.HadeanFx.PALE;
import static com.groid.cinematics.compat.hadean.client.HadeanFx.RED;
import static com.groid.cinematics.compat.hadean.client.HadeanFx.ramp;
import static com.groid.cinematics.compat.hadean.client.HadeanFx.smooth;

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
 * The dead are Block Factory's soul-knight wither skeletons in spectral blue (a vanilla wither skeleton without it). Each marches in, takes a
 * place round him, faces him and swings its sword at him again and again (every swing a clash against his blade or guard) until the tick he
 * cuts it down, and falls the way the blow throws it. Times here are the fight's own ticks ({@code u}, 0 at "The clerk sent his dead").
 */
final class HadeanEchoFight {
    static final int LENGTH = HadeanBeats.Wake.FIGHT;
    /** Where the echo stands (forward of him), and how far in front of him a body stops to be hit. */
    static final double GATE = 4.0, REACH = 2.1;
    private static final float WALK = 0.22F;
    private static final int ECHO_RGB = 0xFFC8A0, AURA_RGB = 0xFF4A18, DEAD_RGB = 0x4C9BE0, SPECTRE_RGB = 0x9CCBFF;
    private static final String KNIGHT = "block_factorys_bosses:soul_knight_wither_skeleton";
    private static float attackTicks = -1F;

    private enum Style { FLY, LAUNCH, BLAST }

    private enum Kind { SLASH, KICK, SWEEP, UPPER, SLAM }

    /** A dead man: reaches his place at {@code arrive}, falls at {@code die}. */
    private record Foe(int arrive, int die, double fc, double lane, Style style, float scale, int seed) {
        int life() {
            return style == Style.LAUNCH ? 42 : style == Style.BLAST ? 30 : 34;
        }

        double dist() {
            return Math.hypot(fc - GATE, lane);
        }

        /** The ticks between the starts of its swings. */
        int period(int swing) {
            return swing + 5 + Math.floorMod(seed, 7);
        }
    }

    /** A body drawn: scene-frame place, alpha, tilt, facing (degrees from the scene's forward), whether it walks, how far, and its place in its swing (ticks; negative between swings). */
    private record Body(double fw, double rt, double up, float alpha, float tilt, float yaw, boolean walking, boolean dying, float walked, float swing) {}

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
        // ---- one: they come singly, then press in from the sides while he fights the one in front
        move(HadeanEnforcerEntityAnimation.SLASH, 28, 1.6F);
        foe(30, 43, 2.3, 0, Style.FLY);
        foe(33, 45, 2.6, -40, Style.FLY);
        hit(43, Kind.SLASH, 0.0, 1F);
        move(HadeanEnforcerEntityAnimation.SHORT_KICK, 61, 1.1F);
        foe(44, 75, 2.3, 12, Style.FLY);
        foe(48, 77, 2.7, 50, Style.FLY);
        hit(75, Kind.KICK, 0.5, 1F);
        move(HadeanEnforcerEntityAnimation.SLASH, 96, 1.6F);
        foe(62, 111, 2.3, -8, Style.FLY);
        foe(66, 113, 2.7, -50, Style.FLY);
        foe(70, 114, 2.6, 38, Style.FLY);
        hit(111, Kind.SLASH, -0.4, 1F);
        // ---- two: a rush, and they close round him on both sides
        move(HadeanEnforcerEntityAnimation.SWEEP, 128, 1.5F);
        foe(100, 135, 2.4, -70, Style.FLY);
        foe(104, 136, 2.2, -35, Style.FLY);
        foe(108, 137, 2.6, -88, Style.FLY);
        hit(135, Kind.SWEEP, -0.8, 1.1F);
        foe(112, 142, 2.4, 30, Style.FLY);
        foe(116, 143, 2.2, 65, Style.FLY);
        foe(120, 144, 2.6, 92, Style.FLY);
        hit(142, Kind.SWEEP, 1.4, 1.1F);
        move(HadeanEnforcerEntityAnimation2.DOUBLE_SWEEP, 160, 1.4F);
        foe(130, 167, 2.3, -60, Style.FLY);
        foe(134, 168, 2.2, -20, Style.FLY);
        foe(138, 169, 2.7, -85, Style.FLY);
        hit(167, Kind.SWEEP, -0.6, 1.2F);
        foe(140, 174, 2.3, 25, Style.FLY);
        foe(144, 175, 2.2, 60, Style.FLY);
        foe(148, 176, 2.7, 0, Style.FLY);
        foe(150, 176, 3.3, -35, Style.FLY);
        hit(174, Kind.SWEEP, 0.5, 1.3F);
        move(HadeanEnforcerEntityAnimation2.UPPERCUT, 192, 1.25F);
        foe(180, 211, 2.2, 0, Style.LAUNCH);
        foe(186, 213, 2.5, -30, Style.LAUNCH);
        foe(188, 214, 2.5, 30, Style.LAUNCH);
        hit(211, Kind.UPPER, 0.0, 1.4F);
        // ---- three: the horde closes round him in two ranks and breaks on his guard, and the sword comes down
        holds.add(new Hold(GUARD, 0.7F, 224, 264));
        for (int i = 0; i < 22; i++) {
            RandomSource r = RandomSource.create(700 + i);
            int rank = i % 2, j = i / 2;
            double deg = -105 + 210 * (j + 0.5 * rank + 0.25) / 11.0 + (r.nextDouble() - 0.5) * 6;
            double d = 2.25 + 1.05 * rank + r.nextDouble() * 0.25;
            int arrive = 206 + Math.round(i * 2.4F) + r.nextInt(4);
            int die = 290 + Math.round((float) (d * 0.9));
            double a = Math.toRadians(deg);
            foes.add(new Foe(arrive, die, GATE + d * Math.cos(a), d * Math.sin(a), Style.BLAST, 0.98F + r.nextFloat() * 0.08F, 700 + i));
        }
        move(HadeanEnforcerEntityAnimation.JUMP, 262, 0.9F);
        hit(290, Kind.SLAM, 0.0, 2F);
        holds.add(new Hold(GUARD, 0.7F, 300, LENGTH + 40));
    }

    /** A dead man at {@code d} blocks from the echo, {@code deg} degrees to his right of dead ahead, from {@code arrive} to {@code die}. */
    private void foe(int arrive, int die, double d, double deg, Style style) {
        double a = Math.toRadians(deg);
        foes.add(new Foe(arrive, die, GATE + d * Math.cos(a), d * Math.sin(a), style, 0.98F + RandomSource.create(arrive * 31L + die).nextFloat() * 0.08F, arrive * 7 + die));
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

    /** How long a sword swing of theirs is, in ticks. */
    private static int swingTicks() {
        if (attackTicks < 0F) {
            try {
                attackTicks = com.groid.cinematics.compat.bfb.SoulKnight.attackTicks();
            } catch (Throwable t) {
                attackTicks = 18F;
            }
        }
        return Math.max(8, Math.round(attackTicks));
    }

    /** The body of {@code f} at {@code u}: marching in, then at his side swinging at him, then thrown. Null if it is not there. */
    @Nullable
    private Body foeAt(Foe f, float u) {
        double dist = Math.min(26D, WALK * f.arrive + 6D);
        double start = f.arrive - dist / WALK;
        if (u < start - 1) return null;
        double dx = f.fc - GATE, dr = f.lane, d = Math.max(0.5, f.dist());
        double ux = dx / d, ur = dr / d;
        float toEcho = (float) Math.toDegrees(Math.atan2(-dr, -dx));
        if (u < f.arrive) {
            double fw = f.fc + (f.arrive - u) * WALK;
            // marching down the hall, turning to him as they close
            float yaw = Mth.lerp(ramp((float) fw, (float) (f.fc + 4), (float) f.fc), 180F, 180F + Mth.wrapDegrees(toEcho - 180F));
            return new Body(fw, f.lane, 0, 1 - ramp((float) fw, 20F, 33F), 0, yaw, true, false, (float) ((u - start) * WALK), -1F);
        }
        if (u < f.die) {
            // in his reach, facing him: a step in on each swing, a shuffle between
            int sw = swingTicks(), period = f.period(sw);
            float clock = Math.floorMod(Math.round(u - f.arrive + f.seed * 3), period) + (u - (float) Math.floor(u));
            boolean swinging = clock < sw;
            float bump = swinging ? (float) Math.exp(-Math.pow((clock - 0.5F * sw) / (0.2F * sw), 2)) : 0F;
            double in = 0.35 * bump - 0.04 * Math.sin(u * 0.2 + f.seed);
            double side = 0.06 * Math.sin(u * 0.13 + f.seed * 1.7);
            return new Body(f.fc - ux * in - ur * side, f.lane - ur * in + ux * side, 0, 1, 0, toEcho, false, false, 0, swinging ? clock : -1F);
        }
        float k = (u - f.die) / f.life();
        if (k >= 1F) return null;
        float fade = 1F - ramp(k, 0.5F, 1F);
        switch (f.style) {
            case FLY -> {
                float kk = Math.min(1F, k * 1.3F);
                double push = 3.4 * (1 - (1 - kk) * (1 - kk));
                double dy = k < 0.62F ? 1.1 * Math.sin(Math.PI * Math.min(1F, k * 1.6F)) : 0;
                return new Body(f.fc + ux * push, f.lane + ur * push, dy, fade, 80 * smooth(Math.min(1F, k * 1.8F)), toEcho, false, true, 0, -1F);
            }
            case LAUNCH -> {
                double push = 1.6 * k;
                return new Body(f.fc + ux * push, f.lane + ur * push, 5.0 * Math.sin(Math.PI * k), 1F - ramp(k, 0.65F, 1F), 540 * k, toEcho, false, true, 0, -1F);
            }
            default -> {
                double push = 3.4 * smooth(Math.min(1F, k * 1.1F));
                double dy = 0.9 * Math.sin(Math.PI * Math.min(1F, k * 2F));
                return new Body(f.fc + ux * push, f.lane + ur * push, dy, fade, 85 * smooth(Math.min(1F, k * 2.2F)), toEcho, false, true, 0, -1F);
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
            Vec3 at = c.at(f.fc, f.lane, 1.0);
            HadeanFx.burst(at, 7, 0.5F, 0.3F, rnd, true);
            if (!voiced) {
                voiced = true;
                HadeanFx.at("minecraft:entity.wither_skeleton.death", at, 0.5F, 0.55F + rnd.nextFloat() * 0.2F);
            }
        }
        // every swing of theirs that reaches him: steel on steel
        int sw = swingTicks();
        boolean clashed = false;
        for (Foe f : foes) {
            if (u <= f.arrive || u >= f.die) continue;
            if (Math.floorMod(u - f.arrive + f.seed * 3, f.period(sw)) != Math.round(0.5F * sw)) continue;
            Vec3 at = c.at(GATE + (f.fc - GATE) * 0.4, f.lane * 0.4, 1.1 + 0.3 * rnd.nextFloat());
            HadeanFx.sparks(at, 7, 0.22, rnd, 0x9FD8FF);
            if (!clashed) {
                clashed = true;
                HadeanFx.at(rnd.nextFloat() < 0.5F ? "minecraft:item.shield.block" : "minecraft:entity.player.attack.strong", at, 0.45F, 0.55F + rnd.nextFloat() * 0.35F);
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

        // the dead: soul knights in spectral blue, each marching, swinging at him, or thrown
        Entity dead = Ghost.actor(KNIGHT, "hd_knight");
        boolean knight = dead != null;
        if (dead == null) dead = Ghost.actor("minecraft:wither_skeleton", "hd_dead");
        if (dead != null) {
            int sw = swingTicks();
            for (Foe f : foes) {
                Body p = foeAt(f, u);
                if (p == null) continue;
                float alpha = p.alpha * in;
                if (alpha < 0.03F) continue;
                final boolean isKnight = knight;
                final Body body = p;
                final float walkAt = p.walked * 4F;
                java.util.function.Consumer<Entity> setup = ent -> {
                    if (isKnight) {
                        try {
                            com.groid.cinematics.compat.bfb.SoulKnight.pose(ent, body.swing >= 0F, body.walking, body.swing >= 0F ? body.swing : u * 0.7F + f.seed, partial);
                        } catch (Throwable ignored) {
                            // no Block Factory's Bosses to pose it
                        }
                    }
                    if (ent instanceof LivingEntity l) {
                        float amp = body.walking ? 1F : 0F;
                        l.walkAnimation.update(walkAt + amp * (1F - partial) - l.walkAnimation.position(), 1F);
                        l.walkAnimation.setSpeed(amp);
                        l.attackAnim = body.swing >= 0F ? body.swing / sw : 0F;
                        l.oAttackAnim = l.attackAnim;
                        l.swinging = body.swing >= 0F;
                    }
                };
                Vec3 at = c.at(p.fw, p.rt, p.up);
                float yaw = c.yaw + p.yaw;
                // the body, in its own armour and sword, there and not there
                Ghost.draw(dead, at, yaw, f.scale, ((int) (Math.min(1F, alpha * 0.7F) * 255) << 24) | SPECTRE_RGB, ps, buffers, cam, partial, setup, false, false, p.tilt, true);
                // and the soul-fire it is made of, over its shape
                Ghost.draw(dead, at, yaw, f.scale, ((int) (Math.min(1F, alpha) * 95) << 24) | DEAD_RGB, ps, buffers, cam, partial, setup, false, true, p.tilt, false);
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
