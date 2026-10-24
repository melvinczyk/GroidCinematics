package com.groid.cinematics.compat.bfb.helvar.client;

import com.groid.cinematics.cinema.client.CineScript;
import com.groid.cinematics.cinema.client.SceneCtx;
import com.groid.cinematics.cinema.client.Shot;
import com.groid.cinematics.cinema.fx.ActorPose;
import com.groid.cinematics.cinema.fx.ActorSwing;
import com.groid.cinematics.cinema.fx.Ember;
import com.groid.cinematics.cinema.fx.PlayerActor;
import com.groid.cinematics.cinema.perform.Warp;
import com.groid.cinematics.compat.bfb.helvar.HelvarOpening;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

import static com.groid.cinematics.compat.bfb.helvar.client.OpeningKit.beat;
import static com.groid.cinematics.compat.bfb.helvar.client.OpeningKit.ramp;
import static com.groid.cinematics.compat.bfb.helvar.client.OpeningKit.smooth;

/**
 * 0:51.35 on, the chorus and the break, at one of the two he took, filmed in his own place: the Possessed Paladin at the bottom of the
 * Collapsed Kingdom, or the Hadean Enforcer at his gate in the Nether. The boss and his foes are real (HelvarOpeningStage): Helvar's host
 * comes at him in waves, every one of them aggroed on him and he on them, his own moves and theirs; the camera cuts round him on every
 * second beat. Then what is his alone, between black where the other's footage goes:
 * <pre>
 *  paladin   1186 Helvar's soul chain on him, kneeling (a memory: actors)   1222 he stands, cursed
 *            1310 he raises his sword at the four    1328 a Groid's blade locked on his    1370 his end (the break's stab): bullet time, his soul goes up gold
 *  enforcer  1204 chained under the treacherous candle (a memory)         1240 his eyes catch fire
 *            1293 the four walking in through the wastes                 1319 he takes his guard   1346 he and a Groid
 *            1441 his end (the second stab)
 * </pre>
 * His end is his own body as an actor (his death clip, slowed); the real one is hidden then.
 */
final class OpeningBoss extends OpeningReel {
    private static final float FIGHT = HelvarOpening.CHORUS, CALM = 1186;
    private static final int K_FIGHT = 0, K_BLACK = 1, K_CHAIN = 2, K_CURSED = 3, K_CANDLE = 4, K_EYES = 5, K_FOUR = 6, K_RAISE = 7, K_CLASH = 8, K_END = 9;
    private static final int GOLD = 0xFFD27A, SOUL = 0x7FE8FF, EMBER = 0xFF6A2A;
    private static final Warp END_WARP = Warp.of(0).key(3, 1).key(5.5F, 0.06F).key(52, 0.06F).key(60, 0.6F);
    private static final float PAL_EYES = 2.75F, ENF_EYES = 1.78F;

    private final boolean paladin;
    private final float[] edges;
    private final int[] kinds;

    OpeningBoss(SceneCtx c, boolean paladin) {
        super(c);
        this.paladin = paladin;
        java.util.List<float[]> segs = new java.util.ArrayList<>();
        // the fight: a cut on every second beat of the chorus
        for (int n = 0; n < 18; n += 2) segs.add(new float[]{n == 0 ? FIGHT : beat(80 + n), K_FIGHT});
        if (paladin) {
            // where the other's footage goes in the edit, his fight goes on (more of it to choose from): never black before his end
            add(segs, CALM, K_CHAIN, 1204, K_FIGHT, 1222, K_CURSED, 1240, K_FIGHT, 1257, K_FIGHT, 1275, K_FIGHT, 1293, K_FIGHT, HelvarOpening.P_DUEL, K_RAISE,
                    1319, K_CLASH, HelvarOpening.BREAK1, K_END, HelvarOpening.BREAK2, K_BLACK);
        } else {
            add(segs, CALM, K_FIGHT, 1204, K_CANDLE, 1222, K_FIGHT, 1240, K_FIGHT, 1257, K_FIGHT, 1275, K_FIGHT, 1293, K_FOUR, 1310, K_FIGHT, HelvarOpening.E_DUEL, K_RAISE,
                    1328, K_CLASH, HelvarOpening.BREAK1, K_CLASH, 1405, K_CLASH, HelvarOpening.BREAK2, K_END, HelvarOpening.BREAK3, K_BLACK);
        }
        edges = new float[segs.size()];
        kinds = new int[segs.size()];
        for (int i = 0; i < segs.size(); i++) {
            edges[i] = segs.get(i)[0];
            kinds[i] = (int) segs.get(i)[1];
        }
    }

    private static void add(java.util.List<float[]> segs, float... pairs) {
        for (int i = 0; i + 1 < pairs.length; i += 2) segs.add(new float[]{pairs[i], pairs[i + 1]});
    }

    @Override
    float from() {
        return FIGHT;
    }

    @Override
    float to() {
        return paladin ? HelvarOpening.Part.PALADIN.to : HelvarOpening.Part.ENFORCER.to;
    }

    private int index(float s) {
        return Math.max(0, OpeningKit.cut(s, edges));
    }

    private int kind(float s) {
        return kinds[index(s)];
    }

    private float since(float s) {
        return s - edges[index(s)];
    }

    private float length(float s) {
        int i = index(s);
        return (i + 1 < edges.length ? edges[i + 1] : to()) - edges[i];
    }

    // ------------------------------------------------------------------ him

    private String name() {
        return paladin ? "paladin" : "enforcer";
    }

    /** The real boss, or null. */
    private Entity him() {
        return OpeningKit.cast(name());
    }

    private Vec3 pos() {
        Entity e = him();
        return e != null ? e.getPosition(Minecraft.getInstance().getFrameTime()) : OpeningKit.onGround(a);
    }

    /** The way he faces (his body), as a horizontal unit vector. */
    private Vec3 facing() {
        Entity e = him();
        if (!(e instanceof net.minecraft.world.entity.LivingEntity l)) return front;
        return Vec3.directionFromRotation(0, Mth.rotLerp(Minecraft.getInstance().getFrameTime(), l.yBodyRotO, l.yBodyRot));
    }

    @Override
    boolean hides(float s, Entity e) {
        if (!OpeningKit.onStage(e)) return true;
        int k = kind(s);
        // in his memories the fight is out of the picture (him and his foes); at his end he is an actor
        if (k == K_CHAIN || k == K_CURSED || k == K_CANDLE || k == K_FOUR) return true;
        return e == him() && (k == K_END || k == K_BLACK);
    }

    // ------------------------------------------------------------------ the camera

    @Override
    Shot shot(float s) {
        float t = since(s), len = length(s), k = Mth.clamp(t / len, 0, 1);
        Vec3 p = pos(), f = facing(), r = new Vec3(-f.z, 0, f.x);
        Vec3 chest = p.add(0, paladin ? 1.9 : 1.3, 0);
        switch (kind(s)) {
            case K_FIGHT -> {
                // nine angles on him, one per cut, turning with him as he fights
                int n = index(s) % 9;
                // the Enforcer's gate is close and cluttered: his angles stand further off and higher
                double far = paladin ? 1 : 1.45, up = paladin ? 0 : 1.2;
                return switch (n) {
                    case 0 -> inside(p.add(f.scale((7 - 1.5 * k) * far)).add(r.scale(3 * far)).add(0, 0.5 + up, 0), chest, 72 - 6 * k, -4);
                    case 1 -> inside(orbit(p, f, r, Mth.lerp(smooth(k), -60, 40), 6.5 * far, 2.0 + up), chest, 54, 0);
                    case 2 -> inside(p.add(f.scale(5 * far)).add(r.scale(-5 * far)).add(0, 6.5 - k + up, 0), p.add(0, 0.8, 0), 60, 6);
                    case 3 -> inside(p.add(r.scale(6.5 * far)).add(f.scale(-2 + 4 * k)).add(0, 1.2 + up, 0), chest, 50, 0);
                    case 4 -> inside(p.add(f.scale(3.2 * far)).add(r.scale(-0.8)).add(0, 0.35 + up * 0.5, 0), chest.add(0, 0.6, 0), 66, 8);
                    case 5 -> inside(p.add(f.scale(-3.5 * far)).add(r.scale(1.4)).add(0, 2.6 + up, 0), p.add(f.scale(5)).add(0, 1.2, 0), 58, -3);
                    case 6 -> inside(p.add(f.scale(1.0)).add(0, 11 - 2 * k, 0), p, 64, 40 * k);
                    case 7 -> inside(p.add(f.scale(2.6 * far)).add(r.scale(1.6 * far)).add(0, 1.6 + up * 0.5, 0), chest.add(0, 0.4, 0), 40, -14);
                    default -> inside(p.add(f.scale((-9 + 2 * k) * far)).add(r.scale(-4 * far)).add(0, 1.4 + up, 0), chest, 60, 0);
                };
            }
            case K_CHAIN -> {
                // low behind the kneeling Paladin: Helvar over him, the chain between
                Vec3 h = OpeningKit.onGround(a).add(front.scale(6));
                return inside(OpeningKit.onGround(a).add(front.scale(-2.6)).add(right.scale(1.6)).add(0, 0.7, 0), h.add(0, 5.5 - k, 0), 60, -6);
            }
            case K_CURSED -> {
                Vec3 q = OpeningKit.onGround(a);
                return inside(q.add(front.scale(4.2 - 1.2 * smooth(k))).add(0, 0.5, 0), q.add(0, PAL_EYES - 0.8 + 0.8 * smooth(k), 0), 50 - 8 * k, 0);
            }
            case K_CANDLE -> {
                Vec3 q = OpeningKit.onGround(a);
                return inside(q.add(front.scale(5.2 - 1.4 * smooth(k))).add(right.scale(0.8)).add(0, 0.9, 0), q.add(front.scale(0.6)).add(0, 1.2, 0), 46, 0);
            }
            case K_EYES -> {
                Vec3 eyes = p.add(0, ENF_EYES, 0);
                return inside(eyes.add(f.scale(3.0 - 0.6 * smooth(k))).add(0, 0.1, 0), eyes, 30, 0);
            }
            case K_FOUR -> {
                Vec3 m = fourAt(t * 0.5F, 0);
                return inside(m.add(front.scale(-5.5 - 0.6 * k)).add(0, 0.7, 0), m.add(0, 1.5, 0), 62, 2);
            }
            case K_RAISE -> {
                return inside(p.add(f.scale(3.0)).add(r.scale(0.8)).add(0, 0.4, 0), chest.add(0, 0.5, 0), 52, paladin ? -8 : 8);
            }
            case K_CLASH -> {
                // side on to the two of them, creeping in
                Vec3 mid = p.add(f.scale(1.2));
                return inside(mid.add(r.scale(4.6 - 1.4 * smooth(k))).add(0, 1.8, 0), mid.add(0, 1.6, 0), 46, 0);
            }
            case K_END -> {
                Vec3 q = OpeningKit.onGround(a);
                if (paladin) {
                    float u = END_WARP.at(t);
                    if (t < 56) return inside(round(q, Mth.lerp(smooth(t / 56F), -200, 70), 6.0 - 1.6 * smooth(t / 56F), 2.2), q.add(0, 1.9, 0), 54, 0);
                    float kk = smooth((t - 56) / (len - 56));
                    Vec3 eyes = q.add(0, PAL_EYES - 0.8 * Math.min(1, u / 60F), 0);
                    return inside(eyes.add(front.scale(2.4 - 0.9 * kk)).add(0, 0.6, 0), eyes.add(0, 1.4 * kk, 0), 40, 0);
                }
                float kk = smooth(k);
                return inside(round(q, 100, 5.6 - 1.4 * kk, 0.7 + 0.4 * kk), q.add(0, 1.1 + 0.3 * kk, 0), 56 - 8 * kk, 0);
            }
            default -> {
                return shot(p.add(f.scale(6)).add(0, 2, 0), chest, 60);
            }
        }
    }

    private Vec3 orbit(Vec3 o, Vec3 f, Vec3 r, double deg, double dist, double up) {
        double t = Math.toRadians(deg);
        return o.add(f.scale(Math.cos(t) * dist)).add(r.scale(Math.sin(t) * dist)).add(0, up, 0);
    }

    /** One of the four walking in, {@code t} ticks in, {@code lane} -1.5..1.5 across. */
    private Vec3 fourAt(float t, double lane) {
        return OpeningKit.onGround(at(14 - 0.11 * t, lane * 2.8, 0));
    }

    // ------------------------------------------------------------------ the bodies

    @Override
    void render(float s, PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam) {
        float t = since(s);
        Vec3 q = OpeningKit.onGround(a);
        float back = c.yaw + 180;
        switch (kind(s)) {
            case K_CHAIN -> {
                Pal.draw("chain", q, c.yaw, Pal.SLEEP, 0.5F, 0, smooth(ramp(t, 0, 8)), s, OpeningKit.light(q, 6), ps, buffers, cam);
                Vec3 h = q.add(front.scale(6));
                HelvarAnims.Frame f = HelvarAnims.Frame.of("animation.idle1", (s / 20F) % Math.max(0.1F, HelvarAnims.length("animation.idle1")));
                f.add("g_harvest", 0, smooth(ramp(t, 0, 6)));
                OpeningKit.helvar("boss_stand", h, back, f, s, OpeningKit.light(h, 6), ps, buffers, cam);
                Vec3 hand = h.add(front.scale(-1.6)).add(right.scale(-1.2)).add(0, 4.4, 0);
                HelvarFx.chain(ps, buffers, cam, hand, q.add(0, 1.6, 0), HelvarFx.argbA(SOUL, 0.9F * ramp(t, 2, 6)), s);
                // the binding: soul chains out of the floor round him, drawn tight one after another
                for (int j = 0; j < 4; j++) {
                    float on = ramp(t, 3 + 2 * j, 6 + 2 * j);
                    if (on <= 0) continue;
                    Vec3 post = OpeningKit.onGround(round(q, 45 + 90 * j, 3.4, 0));
                    Fx.chain(ps, buffers, cam, post.add(0, 0.1, 0), q.add(0, 1.4, 0), 0.8F * on, 0.9F * on, SOUL, s, j);
                }
                buffers.endBatch();
            }
            case K_CURSED -> {
                Pal.draw("cursed", q, c.yaw, Pal.AWAKEN, 8.6F + t / 20F, 1, 0, s, OpeningKit.light(q, 6), ps, buffers, cam);
                eyes(ps, buffers, cam, q.add(0, PAL_EYES, 0).add(front.scale(0.35)), 0.16, SOUL, smooth(ramp(t, 4, 10)), 0.35F);
            }
            case K_CANDLE -> {
                Enf.draw("candle", q, c.yaw, Enf.GUARD, 0, 0, 1, s, OpeningKit.light(q, 4), ps, buffers, cam);
                Vec3 candle = q.add(front.scale(1.7)).add(0, 1.1, 0);
                Fx.flame(ps, buffers, cam, candle, 0.3F, SOUL, 0.95F, s, 3);
                HelvarFx.light(ps, buffers, cam, candle, 3.5F, HelvarFx.argbA(0x38B8FF, 0.35F), HelvarFx.GLOW, 0);
                for (int j = 0; j < 4; j++) {
                    Vec3 post = OpeningKit.onGround(round(q, 45 + 90 * j, 3.2, 0));
                    Fx.chain(ps, buffers, cam, post.add(0, 0.1, 0), q.add(0, 1.3, 0), 0.8F, 0.9F, SOUL, s, j);
                }
                buffers.endBatch();
            }
            case K_FOUR -> {
                float u = t * 0.5F;
                for (int j = 0; j < 4; j++) {
                    Vec3 w = fourAt(u, j - 1.5);
                    OpeningKit.walker(j, w, back, u, u * 0.5F, OpeningKit.light(w, 8), ps, buffers, cam);
                }
            }
            case K_CLASH -> {
                // the Groid who duels him stands where the stand-in is, two blocks before his ground, going through their own weapon's combo
                // (Better Combat's), their shield up as each of his blows comes in; a second one circling to his flank, cutting in
                int who = paladin ? 3 : 0, second = paladin ? 2 : 1;
                Vec3 w = q.add(front.scale(2.4));
                float cycle = t % (OpeningKit.SWING * 2);
                boolean guard = cycle >= OpeningKit.SWING * 1.6F;
                OpeningKit.fighter(who, w, back, t, s, guard, OpeningKit.light(w, 9), ps, buffers, cam);
                Vec3 w2 = OpeningKit.onGround(round(q, Mth.lerp(smooth(Math.min(1, t / 30F)), 80, 45), 2.6, 0));
                OpeningKit.fighter(second, w2, yawTo(w2, q), t + 7, s, false, OpeningKit.light(w2, 9), ps, buffers, cam);
                sparks(ps, buffers, cam, q.add(front.scale(1.25)).add(0, paladin ? 2.0 : 1.4, 0), OpeningKit.landed(who, t), paladin ? SOUL : EMBER);
                sparks(ps, buffers, cam, q.add(0, paladin ? 1.9 : 1.3, 0).lerp(w2.add(0, 1.2, 0), 0.4), OpeningKit.landed(second, t + 7), OpeningKit.COLOR[second]);
                if (guard) sparks(ps, buffers, cam, w.add(front.scale(-0.6)).add(0, 1.2, 0), cycle - OpeningKit.SWING * 1.6F - 2, 0xFFF1C0);
            }
            case K_END -> {
                if (paladin) paladinEnd(t, q, ps, buffers, cam);
                else enforcerEnd(t, q, ps, buffers, cam);
            }
            default -> {
            }
        }
    }

    private void paladinEnd(float t, Vec3 q, PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam) {
        float u = END_WARP.at(t);
        float death = Math.max(0, u - 4.5F);
        Pal.draw("end", q, c.yaw, death > 0 ? Pal.DEATH : Pal.PARRY, death > 0 ? death / 20F * 1.25F : 0.75F, 1, 0, u, OpeningKit.light(q, 9), ps, buffers, cam);
        for (int side = -1; side <= 1; side += 2) {
            Vec3 w = OpeningKit.onGround(round(q, 32 * side, 2.6, 0));
            finisher(side < 0 ? 1 : 2, w, yawTo(w, q), u, ps, buffers, cam);
        }
        float free = smooth(ramp(u, 5, 9));
        eyes(ps, buffers, cam, q.add(0, PAL_EYES, 0).add(front.scale(0.35)), 0.12, SOUL, 1 - free, 0.35F);
        if (free > 0) {
            for (int j = 0; j < 7; j++) {
                double rise = (u - 5) * 0.9 + j * 0.6;
                Vec3 w = q.add(0, 1.6 + rise, 0).add(right.scale(0.25 * Math.sin(j * 1.7 + u)));
                HelvarFx.light(ps, buffers, cam, w, 0.45F, HelvarFx.argbA(GOLD, 0.7F * free * (1 - j / 8F)), HelvarFx.GLOW, 0);
            }
            HelvarFx.light(ps, buffers, cam, q.add(0, 1.8, 0), 2.2F, HelvarFx.argbA(GOLD, 0.18F * free), HelvarFx.GLOW, 0);
            buffers.endBatch();
        }
        sparks(ps, buffers, cam, q.add(0, 1.6, 0), u - 4.5F, GOLD);
    }

    private void enforcerEnd(float t, Vec3 q, PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam) {
        float u = Warp.of(0).key(2, 1).key(4.5F, 0.08F).key(32, 0.08F).key(38, 0.7F).at(t);
        float death = Math.max(0, u - 3.5F);
        Enf.draw("end", q, c.yaw, death > 0 ? Enf.DEAD : Enf.GUARD, death / 20F, death > 0 ? 1 : 0, 0, u, OpeningKit.light(q, 11), ps, buffers, cam);
        for (int side = -1; side <= 1; side += 2) {
            Vec3 w = OpeningKit.onGround(round(q, 28 * side, 2.4, 0));
            finisher(side < 0 ? 0 : 3, w, yawTo(w, q), u, ps, buffers, cam);
        }
        sparks(ps, buffers, cam, q.add(0, 1.4, 0), u - 3.2F, EMBER);
    }

    /** The killing blow: the last attack of their weapon's combo (the Lichblade's stab, the Tempest's long spin, the Shadowsting's lunge), held as it lands. */
    private static void finisher(int who, Vec3 w, float yaw, float u, PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam) {
        var moves = com.groid.cinematics.compat.bfb.helvar.HelvarOpeningMoves.plan(who).moves();
        var m = moves[moves.length - 1];
        PlayerActor actor = PlayerActor.get(OpeningKit.CAST[who]);
        if (actor != null) ActorSwing.set(actor, m.anim(), Math.min(u * m.rate(), (m.hit() - m.at() + 1) * m.rate()));
        try {
            OpeningKit.player(OpeningKit.CAST[who], w, yaw, u, 0, 0, -1, null, 0, -8, 0, OpeningKit.light(w, 9), ps, buffers, cam);
        } finally {
            if (actor != null) ActorSwing.set(actor, null, 0);
        }
    }

    private static float yawTo(Vec3 from, Vec3 to) {
        Vec3 d = to.subtract(from);
        return (float) (Mth.atan2(d.z, d.x) * Mth.RAD_TO_DEG) - 90F;
    }

    private void eyes(PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, Vec3 at, double gap, int rgb, float k, float size) {
        if (k <= 0.01F) return;
        for (int side = -1; side <= 1; side += 2)
            HelvarFx.light(ps, buffers, cam, at.add(right.scale(gap * side)), size, HelvarFx.argbA(rgb, 0.95F * k), HelvarFx.FLARE, 0);
        HelvarFx.light(ps, buffers, cam, at, size * 4, HelvarFx.argbA(rgb, 0.2F * k), HelvarFx.GLOW, 0);
        buffers.endBatch();
    }

    private void sparks(PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, Vec3 at, float age, int rgb) {
        if (age < -1 || age > 8) return;
        float k = 1 - Mth.clamp(age / 8F, 0, 1);
        HelvarFx.light(ps, buffers, cam, at, 0.8F + 1.6F * k, HelvarFx.argbA(0xFFFFFF, 0.9F * k), HelvarFx.FLARE, age * 0.4F);
        HelvarFx.light(ps, buffers, cam, at, 2.6F * k, HelvarFx.argbA(rgb, 0.5F * k), HelvarFx.GLOW, 0);
        buffers.endBatch();
    }

    @Override
    void tick(int s) {
        RandomSource rnd = c.random(s);
        int k = kind(s);
        if ((k == K_CHAIN || k == K_CURSED || k == K_CANDLE) && s % 2 == 0) {
            Vec3 p = OpeningKit.onGround(a).add((rnd.nextDouble() - 0.5) * 10, rnd.nextDouble() * 5, (rnd.nextDouble() - 0.5) * 10);
            Ember.drift(p, new Vec3(0, 0.03, 0), "minecraft:soul_fire_flame", 60, 0.14F, 0xFFFFFF, 0.6F);
        }
    }

    @Override
    void hud(float s, GuiGraphics g, int w, int h) {
        int k = kind(s);
        float t = since(s);
        if (k == K_BLACK) {
            OpeningKit.wash(g, w, h, 0x000000, 1);
            return;
        }
        // a white hit on each cut of the fight; the memories darker, veiled
        if (k == K_FIGHT && t < 3) OpeningKit.wash(g, w, h, 0xFFFFFF, 0.3F * (1 - t / 3F));
        if (k == K_CHAIN || k == K_CURSED || k == K_CANDLE) OpeningKit.wash(g, w, h, 0x000000, 0.35F);
        float stab = s - (paladin ? HelvarOpening.BREAK1 : HelvarOpening.BREAK2);
        if (stab >= 0 && stab < 2.5F) OpeningKit.wash(g, w, h, 0xFFFFFF, 0.85F * (1 - stab / 2.5F));
        if (k == K_END) OpeningKit.speedLines(g, w, h, 0.6F * ramp(t, 3, 6) * (1 - ramp(t, 45, 52)), paladin ? 0xFFE0A0 : 0xFFB070, (long) (s * 0.25F));
    }

    @Override
    CineScript.Fog fog(float s) {
        int k = kind(s);
        if (k == K_CHAIN || k == K_CURSED || k == K_CANDLE || k == K_EYES) return new CineScript.Fog(1, 16, 0.003F, 0.004F, 0.008F);
        return null;
    }

    // ------------------------------------------------------------------ the two, through their own mods (each class loads only with its mod)

    private static final class Pal {
        static final int IDLE = 0, PARRY = 6, SLEEP = 7, AWAKEN = 8, DEATH = 9;

        static void draw(String key, Vec3 at, float yaw, int move, float sec, float w, float kneel, float time, int light, PoseStack ps,
                         MultiBufferSource.BufferSource buffers, Vec3 cam) {
            if (!OpeningKit.paladin()) return;
            PalImpl.draw(key, at, yaw, move, sec, w, kneel, time, light, ps, buffers, cam);
        }
    }

    private static final class PalImpl {
        static void draw(String key, Vec3 at, float yaw, int move, float sec, float w, float kneel, float time, int light, PoseStack ps,
                         MultiBufferSource.BufferSource buffers, Vec3 cam) {
            var m = switch (move) {
                case 6 -> com.groid.cinematics.compat.legendary.paladin.client.PaladinOpening.Move.PARRY;
                case 7 -> com.groid.cinematics.compat.legendary.paladin.client.PaladinOpening.Move.SLEEP;
                case 8 -> com.groid.cinematics.compat.legendary.paladin.client.PaladinOpening.Move.AWAKEN;
                case 9 -> com.groid.cinematics.compat.legendary.paladin.client.PaladinOpening.Move.DEATH;
                default -> com.groid.cinematics.compat.legendary.paladin.client.PaladinOpening.Move.IDLE;
            };
            com.groid.cinematics.compat.legendary.paladin.client.PaladinOpening.draw(key, at, yaw, m, sec, w, kneel, time, light, 0, ps, buffers, cam);
        }
    }

    private static final class Enf {
        static final int GUARD = 0, DEAD = 8;

        static void draw(String key, Vec3 at, float yaw, int move, float sec, float w, float kneel, float time, int light, PoseStack ps,
                         MultiBufferSource.BufferSource buffers, Vec3 cam) {
            if (!OpeningKit.enforcer()) return;
            EnfImpl.draw(key, at, yaw, move, sec, w, kneel, time, light, ps, buffers, cam);
        }
    }

    private static final class EnfImpl {
        static void draw(String key, Vec3 at, float yaw, int move, float sec, float w, float kneel, float time, int light, PoseStack ps,
                         MultiBufferSource.BufferSource buffers, Vec3 cam) {
            var m = move == 8 ? com.groid.cinematics.compat.hadean.client.HadeanOpening.Move.DEAD : com.groid.cinematics.compat.hadean.client.HadeanOpening.Move.GUARD;
            com.groid.cinematics.compat.hadean.client.HadeanOpening.draw(key, at, yaw, m, sec, w, kneel, time, light, 0, ps, buffers, cam);
        }
    }

    /** Fire and chains drawn with the Enforcer scenes' own tools (ours, no Hadean Breathe class). */
    private static final class Fx {
        static void flame(PoseStack ps, MultiBufferSource buffers, Vec3 cam, Vec3 p, float size, int rgb, float a, float time, int seed) {
            com.groid.cinematics.compat.hadean.client.HadeanFx.flame(ps, buffers, cam, p, size, rgb, a, time, seed);
        }

        static void chain(PoseStack ps, MultiBufferSource buffers, Vec3 cam, Vec3 a, Vec3 b, float taut, float alpha, int rgb, float time, int seed) {
            com.groid.cinematics.compat.hadean.client.HadeanFx.chain(ps, buffers, cam, a, b, taut, alpha, rgb, time, seed);
        }
    }
}
