package com.groid.cinematics.compat.azazel.client;

import com.benji.netherman.entity.AzazelEntity;
import com.groid.cinematics.compat.azazel.AzazelBeats;
import com.groid.cinematics.cinema.client.CineCamera;
import com.groid.cinematics.cinema.client.CineFx;
import com.groid.cinematics.cinema.client.CineHud;
import com.groid.cinematics.cinema.client.CineScript;
import com.groid.cinematics.cinema.client.CineSound;
import com.groid.cinematics.cinema.client.SceneCtx;
import com.groid.cinematics.cinema.client.Shot;
import com.groid.cinematics.cinema.fx.CineRenderTypes;
import com.groid.cinematics.cinema.fx.Draw;
import com.groid.cinematics.cinema.fx.Ember;
import com.groid.cinematics.cinema.fx.Ghost;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import static com.groid.cinematics.compat.azazel.client.AzazelStage.*;

/**
 * <b>The Descent</b>, as {@link AzazelBeats.Descent} lays it out. The Chariot on the server is held and unseen; what the viewers watch
 * is a client-only copy of it, acted with our clips ({@link AzazelAnims}) and put wherever the scene's clock says.
 * <p>
 * His congregation kneels down the aisle. The rite lights, the roof opens, and something wrapped in six wings comes down the light and
 * bursts open over them. He tells you to kneel; you do not. He knows what you have done to come here (the owner, 2026-10-18): scattered
 * Paimon, his guardian, made of his own power (the ash of him coming down the light); killed the Titans the Builders chained with his gift
 * (their gems chained to his wheel); cut the strings of the knight he gave the Nether (Helvar, a ghost of blue soul-fire, on gold strings
 * that snap). And now you come for him, wearing his work: the gems in your gear are torn out of you to him. Kneel, or give it back.
 */
public final class AzazelDescentScript implements CineScript {
    private static final AzazelBeats.Descent B = new AzazelBeats.Descent();
    private static final float SCALE = 1.15F;
    private static final AzazelTalk.Line[] LINES = {
            AzazelTalk.voiced("kneel", B.kneel, 30, B.notKneel - 4),
            AzazelTalk.voiced("not_kneel", B.notKneel, 30, B.guardian - 4),
            AzazelTalk.voiced("guardian", B.guardian, 30, B.builders - 4),
            AzazelTalk.voiced("builders", B.builders, 30, B.knight - 4),
            AzazelTalk.voiced("knight", B.knight, 12, B.knight2 - 2),
            AzazelTalk.voiced("knight2", B.knight2, 30, B.work - 4),
            AzazelTalk.voiced("work", B.work, 30, B.showcase + 30),
            AzazelTalk.voiced("give", B.rage, 30, B.title - 4)};
    /** What he does, clip by clip: when it starts, which clip, and how long the crossfade from the last one takes. */
    private static final Act[] ACTS = {
            new Act(0, "cocoon", 0), new Act(B.unfurl, "unfurl", 3), new Act(B.unfurl + 46, "loom", 10), new Act(B.kneel - 6, "tower", 14),
            new Act(B.notKneel, "mantle", 22), new Act(B.guardian, "loom", 24), new Act(B.work, "mantle", 20), new Act(B.showcase, "loom", 24), new Act(B.blow - 12, "rage", 5),
            new Act(B.blow + 24, "loom", 12), new Act(B.title + 10, "tower", 30)};

    private double floorY;
    private boolean ready;
    @Nullable private AzazelEntity actor;
    @Nullable private Entity knight;
    @Nullable private Congregation flock;

    record Act(int at, String clip, int fade) {}

    // ------------------------------------------------------------------ the set

    private void setup(SceneCtx c) {
        if (ready) return;
        ready = true;
        floorY = floorY(c);
        Ghost.forget();
        actor = AzazelStage.actor(0);
        knight = Ghost.actor("block_factorys_bosses:underworld_knight", "azazel_knight");
        flock = new Congregation(c, floorY, 4);
    }

    /** Where he is: far up the column, coming down, then hovering over the ring. */
    private Vec3 pos(SceneCtx c, double T) {
        double down = 1 - outCubic(prog(T, B.column + 40, B.unfurl));
        double hover = 1.4 + 0.25 * Math.sin(T * 0.08) * prog(T, B.unfurl, B.unfurl + 40);
        return new Vec3(c.anchor.x, floorY + hover + 13 * down, c.anchor.z);
    }

    private Vec3 face(SceneCtx c, double T) {
        return AzazelStage.face(pos(c, T), SCALE);
    }

    static AzazelAnims.Frame perform(Act[] acts, float T) {
        int i = 0;
        while (i + 1 < acts.length && acts[i + 1].at <= T) i++;
        Act a = acts[i];
        float since = (T - a.at) / 20F;
        if (i > 0 && a.fade > 0 && T - a.at < a.fade) {
            Act p = acts[i - 1];
            return AzazelAnims.Frame.of(p.clip, (T - p.at) / 20F).mix(a.clip, since, (T - a.at) / a.fade);
        }
        return AzazelAnims.Frame.of(a.clip, since);
    }

    private AzazelAnims.Frame frame(float T) {
        AzazelAnims.Frame f = perform(ACTS, T);
        // "...you do not kneel": the mask tilts, slowly, as a bird's head does at something it does not understand
        float tilt = (float) (smooth(prog(T, B.notKneel + 4, B.notKneel + 40)) * (1 - smooth(prog(T, B.guardian, B.guardian + 30))));
        f.turn("mask", 0, 0, 24 * tilt);
        // the knight: he looks down at his puppet
        float down = (float) (smooth(prog(T, B.knight, B.knight + 20)) * (1 - smooth(prog(T, B.work - 10, B.work + 10))));
        f.turn("main", 9 * down, 0, 0);
        f.mouth(AzazelTalk.mouth(LINES, T));
        return f;
    }

    // ------------------------------------------------------------------ the camera

    @Override
    public boolean showSelf(SceneCtx c) {
        int t = c.t();
        return t >= B.kneel - 6 && t < B.notKneel;
    }

    @Override
    public @Nullable Shot shot(SceneCtx c) {
        setup(c);
        // the camera marker is interpolated a tick behind the clock: shoot for the next tick
        int t = c.t() + 1;
        double T = t;
        Vec3 face = face(c, T);
        if (t < B.rite) {
            // low along the floor between the kneeling rows, towards the empty rite
            double k = smooth(prog(T, 0, B.rite));
            return new Shot(P(c, 14.5 - 6.5 * k, 0.0, 2.3 - 0.4 * k), P(c, 0, 0, 0.6), 62 - 6 * (float) k, (float) (1.5 - 1.5 * k), t == 0);
        }
        if (t < B.column) {
            // rising over the ring as it lights, looking down into it
            double k = smooth(prog(T, B.rite, B.column));
            return new Shot(P(c, 5.0 - 1.5 * k, 1.2, 1.2 + 6.5 * k), P(c, 0, 0, 0.2), 64 - 8 * (float) k, (float) (2 - 4 * k), t == B.rite).asFree();
        }
        if (t < B.descend) {
            // flat on the floor at the ring's edge, looking straight up the column at what is coming down it
            double k = smooth(prog(T, B.column, B.descend));
            Vec3 at = pos(c, T).add(0, 3.2, 0);
            return new Shot(P(c, 4.2 - 0.6 * k, 0.6, 0.35), at, 82 - 6 * (float) k, (float) (2 * Math.sin(T * 0.03)), t == B.column).asFree();
        }
        if (t < B.unfurl) {
            // wide from behind the congregation, the wrapped thing settling over the ring above their bowed heads
            double k = smooth(prog(T, B.descend, B.unfurl));
            return new Shot(P(c, 14 - 2.5 * k, -0.6, 1.3 + 0.3 * k), face.add(0, -0.4, 0), 64 - 6 * (float) k, 0, t == B.descend);
        }
        if (t < B.kneel - 6) {
            // under him as the wings burst: low and close, then thrown back with the blast
            double k = prog(T, B.unfurl, B.kneel - 6);
            double back = outCubic(prog(T, B.unfurl + 12, B.unfurl + 40));
            return new Shot(P(c, 6.0 + 6.0 * back, 1.4 - 0.6 * back, 2.2 + 0.6 * back), face.add(0, 0.2, 0), 84 - 6 * (float) k, (float) (-4 * (1 - back)), t == B.unfurl);
        }
        int reverse = B.kneel + 26;
        if (t < reverse) {
            // over your shoulder: you, small, and him filling the hall
            double k = smooth(prog(T, B.kneel - 6, reverse));
            Vec3 you = you(c);
            Vec3 eye = you.add(c.front.scale(2.1 - 0.4 * k)).add(c.right.scale(0.85)).add(0, 1.95, 0);
            return new Shot(eye, face.add(0, 0.6 - 0.4 * k, 0), 72 - 6 * (float) k, 0, t == B.kneel - 6);
        }
        if (t < B.notKneel) {
            // his side: high behind his wing, looking down the hall at them going to their knees, and you, still standing
            double k = smooth(prog(T, reverse, B.notKneel));
            Vec3 you = you(c);
            Vec3 eye = P(c, -3.0 - 1.0 * k, 2.6, face.y - c.anchor.y + 3.2 + 0.6 * k);
            return new Shot(eye, you.add(c.front.scale(-4)).add(0, 0.5, 0), 58 - 4 * (float) k, (float) (-2 + k), t == reverse).asFree();
        }
        if (t < B.guardian) {
            // he leans down over you: in on the mask, from below, closer as it tilts
            // ...and a stare that bends the room: pulling back while closing in on the mask (the dolly zoom)
            double k = smooth(prog(T, B.notKneel, B.guardian));
            double dist = 10 + 6 * k;
            return new Shot(P(c, dist, 0.4, face.y - c.anchor.y - 1.0), face, (float) (2 * Math.toDegrees(Math.atan(4.2 / dist))), (float) (-1.5 * k), t == B.notKneel);
        }
        if (t < B.builders) {
            // Paimon: low in the aisle looking up the light, the ash of his guardian coming down it over the bowed heads
            double k = smooth(prog(T, B.guardian, B.builders));
            return new Shot(P(c, 11.5 - 2.0 * k, -2.2, 0.7), face.add(0, 3.5 - 3.3 * k, 0), 70 - 6 * (float) k, (float) (1.2 * k), t == B.guardian);
        }
        if (t < B.knight) {
            // the Titans' gems round him, chained: wide and low, arcing across the aisle
            double k = smooth(prog(T, B.builders, B.knight));
            return new Shot(polar(c, 12.5 - 1.5 * k, -16 + 32 * k, 1.0 + 0.6 * k), face.add(0, 0.8, 0), 72 - 4 * (float) k, (float) (1.5 - 3 * k), t == B.builders);
        }
        int half = B.knight2;
        if (t < half) {
            // behind the kneeling knight, looking up the gold strings to the hand that holds them
            double k = smooth(prog(T, B.knight, half));
            return new Shot(P(c, 10.5 - 1.0 * k, 3.8, 1.8 + 0.4 * k), face.add(c.right.scale(1.0)).add(0, -1.0, 0), 64 - 6 * (float) k, (float) (-1.5 * k), t == B.knight);
        }
        if (t < B.work) {
            // beside the knight's bowed head as the strings lift it: he believes the throne is his
            double k = smooth(prog(T, half, B.work));
            Vec3 head = knightAt(c).add(0, 2.0, 0);
            return new Shot(head.add(c.front.scale(4.2 - 0.5 * k)).add(c.right.scale(1.6)).add(0, 0.3 + 0.3 * k, 0), head.add(0, 0.3 + 0.5 * k, 0), 52 - 4 * (float) k, (float) (2 * k), t == half);
        }
        int pov = B.work + 46;
        if (t < pov) {
            // yours: looking up at him as what you carry is torn out of you
            double k = smooth(prog(T, B.work, pov));
            Vec3 eye = you(c).add(0, 1.62, 0);
            return new Shot(eye, face.add(0, -0.3 + 0.3 * k, 0), 70 - 6 * (float) k, (float) (Math.sin(T * 0.5) * 0.6 * (1 - k)), t == B.work);
        }
        if (t < B.showcase) {
            // in at the wheel as your gems reach him
            double k = smooth(prog(T, pov, B.showcase));
            return new Shot(P(c, 7.2 - 0.8 * k, -1.4 + 0.6 * k, face.y - c.anchor.y + 0.1), face, 60 - 6 * (float) k, (float) (1.5 * k), t == pov);
        }
        if (t < B.rage) {
            // the showcase: round him slowly with your gems, every one of them his, turning about him
            double k = smooth(prog(T, B.showcase, B.rage));
            return new Shot(polar(c, 9.5 - 1.0 * k, -50 + 100 * k, face.y - c.anchor.y + 0.4 - 0.6 * k), face.add(0, -0.2, 0), 56 - 4 * (float) k, (float) (2 * Math.sin(k * Math.PI)), t == B.showcase).asFree();
        }
        if (t < B.title) {
            // the order, then the blow: low in front, then thrown back by it
            double k = smooth(prog(T, B.rage, B.blow));
            double back = outCubic(prog(T, B.blow, B.blow + 16));
            return new Shot(P(c, 8.6 - 1.4 * k + 6.5 * back, 0.2, 0.8 + 0.4 * back), face.add(0, 0.4, 0), 64 - 6 * (float) k + 14 * (float) back, (float) (-3 * back * (1 - prog(T, B.blow + 16, B.title))), t == B.rage);
        }
        // the title: low in the aisle, all of him above the words, the congregation at the foot of the frame
        double k = smooth(prog(T, B.title, B.release));
        return new Shot(P(c, 14.5 + 1.5 * k, 0.5, 0.9 + 0.4 * k), face.add(0, 1.2 + 0.4 * k, 0), 66, (float) (-1 + 2 * k), t == B.title);
    }

    // ------------------------------------------------------------------ cues

    @Override
    public void tick(SceneCtx c, int t) {
        setup(c);
        RandomSource rnd = c.random(t);
        Vec3 floor = new Vec3(c.anchor.x, floorY, c.anchor.z);
        double T = t;
        Vec3 face = face(c, T);
        if (actor != null) actor.tickCount++;
        if (knight != null) knight.tickCount++;
        if (flock != null) {
            flock.tick();
            if (t >= B.kneel + 10) flock.kneel(t - B.kneel - 10);
        }
        AzazelTalk.cues(c, LINES, t);
        if (t == 0) {
            CineFx.fade(0F, 0.04F);
            CineFx.tint(ASH, 0.3F);
            CineFx.vignette(0.75F);
            CineSound.at("netherman:church_ambient", floor, 2.2F, 0.6F);
            CineSound.at("netherman:giant_bell", floor, 2.5F, 0.5F);
        }
        if (t == 60) CineSound.at("netherman:idle_pray", P(c, 8, 0, 1), 2F, 0.7F);
        // ---- the rite lights: a node after another, a bell as each catches
        for (int i = 0; i < 8; i++) if (t == B.rite + 8 + i * 6) CineSound.at("netherman:bell_beast" + (1 + i % 4), floor, 1.6F, 0.5F + 0.06F * i);
        if (t >= B.rite && t < B.unfurl) {
            int n = 1 + (int) (4 * prog(T, B.rite, B.column));
            for (int i = 0; i < n; i++) {
                double a = rnd.nextDouble() * Math.PI * 2, r = 0.6 + rnd.nextDouble() * 3.4;
                Ember.drift(floor.add(Math.cos(a) * r, 0.05, Math.sin(a) * r), new Vec3(0, 0.05 + rnd.nextDouble() * 0.06, 0), "minecraft:flame", 30 + rnd.nextInt(24), 0.1F + rnd.nextFloat() * 0.12F, HONEY, 0.9F);
            }
        }
        if (t == B.rite + 56) {
            CineSound.at("netherman:summon1", floor, 2.5F, 0.6F);
            CineFx.shake(floor, 24, 0.06F, 30);
            CineFx.tint(HONEY, 0.12F);
        }
        // ---- the roof opens; ash and feathers come down the light
        if (t == B.column) {
            CineSound.at("netherman:riftsound", floor, 3F, 0.45F);
            CineSound.at("netherman:church_ambient", floor, 3F, 0.5F);
            CineFx.shake(floor, 40, 0.08F, B.unfurl - B.column);
        }
        if (t >= B.column && t < B.unfurl + 20) {
            for (int i = 0; i < 6; i++) {
                double a = rnd.nextDouble() * Math.PI * 2, r = rnd.nextDouble() * 4.2;
                Ember.drift(floor.add(Math.cos(a) * r, 8 + rnd.nextDouble() * 14, Math.sin(a) * r), new Vec3(0, -0.2 - rnd.nextDouble() * 0.12, 0), "minecraft:generic_2", 50, 0.16F, 0x5A4A44, 0.7F);
            }
        }
        // ---- wings, coming nearer down the column; his breath inside them
        if (t >= B.column + 40 && t < B.unfurl && t % 16 == 0) CineSound.at("netherman:wing" + (1 + rnd.nextInt(3)), pos(c, T), 3F, 0.55F);
        if (t == B.descend + 20) CineSound.at("netherman:breath_azazel", face, 3F, 0.5F);
        // ---- the wings burst open
        if (t == B.unfurl + 14) {
            CineSound.at("netherman:flash", floor, 4F, 0.6F);
            CineSound.at("netherman:giant_bell", floor, 4F, 0.45F);
            CineSound.at("netherman:wheel_attack", face, 3F, 0.6F);
            CineSound.at("netherman:azazel_idle4", face, 4F, 0.6F);
            CineFx.flash(PALE, 0.7F, 0.04F);
            CineFx.shake(floor, 48, 0.45F, 30);
            CineFx.tint(CRIMSON, 0.1F);
            burst(face, rnd, 90);
        }
        // he burns the whole time he is there: flame and ash lifting off the wings
        if (t >= B.unfurl && t < B.release) {
            for (int i = 0; i < 2; i++) {
                double a = rnd.nextDouble() * Math.PI * 2, r = 1 + rnd.nextDouble() * 7;
                Vec3 p = pos(c, T).add(Math.cos(a) * r, 2 + rnd.nextDouble() * 2.6, Math.sin(a) * r);
                Ember.drift(p, new Vec3(0, 0.03 + rnd.nextDouble() * 0.04, 0), rnd.nextInt(4) == 0 ? "minecraft:generic_2" : "minecraft:flame", 20 + rnd.nextInt(16), 0.08F + rnd.nextFloat() * 0.1F, rnd.nextBoolean() ? HONEY : GOLD, 0.85F);
            }
            if (t % 40 == 0) CineSound.at("netherman:wing" + (1 + rnd.nextInt(3)), face, 1.8F, 0.5F);
        }
        // ---- kneel
        if (t == B.kneel) {
            CineSound.at("netherman:azazel_voice", face, 3F, 0.55F);
            CineSound.at("netherman:giant_bell", floor, 3F, 0.4F);
            CineFx.shake(floor, 40, 0.12F, 14);
        }
        if (t == B.notKneel + 8) CineSound.at("netherman:breath_azazel", face, 3F, 0.45F);
        // ---- Paimon: the ash of him, and the gem dust he was, coming down the light
        if (t >= B.guardian - 6 && t < B.builders + 10) {
            for (int i = 0; i < 7; i++) {
                double a = rnd.nextDouble() * Math.PI * 2, r = rnd.nextDouble() * 6;
                boolean dust = rnd.nextInt(3) == 0;
                Ember.drift(floor.add(Math.cos(a) * r, 9 + rnd.nextDouble() * 10, Math.sin(a) * r), new Vec3((rnd.nextDouble() - 0.5) * 0.03, -0.16 - rnd.nextDouble() * 0.1, (rnd.nextDouble() - 0.5) * 0.03),
                        dust ? "minecraft:glitter_" + rnd.nextInt(8) : "minecraft:generic_2", 70, dust ? 0.12F : 0.18F, dust ? 0xC9A0FF : 0x4A4040, 0.8F);
            }
        }
        if (t == B.guardian) {
            CineSound.flat("minecraft:block.fire.extinguish", 1F, 0.45F);
            CineSound.at("groidcinematics:paimon.soul", face, 2F, 0.5F);
            CineFx.tint(0x4A4040, 0.18F);
        }
        if (t == B.builders - 6) CineFx.tint(ASH, 0.3F);
        // ---- the Builders: the Titans' gems, chained one by one
        for (int i = 0; i < CHAINED.length; i++) if (t == chainAt(i)) CineSound.at("netherman:prison" + (1 + i % 4), face, 2.2F, 0.7F + 0.04F * i);
        if (t == B.builders + AzazelBeats.len("builders") - 8) {
            CineSound.at("netherman:giant_bell", floor, 3F, 0.55F);
            CineFx.flash(GOLD, 0.25F, 0.08F);
            CineFx.shake(floor, 30, 0.1F, 12);
        }
        // ---- the knight on his strings; and a laugh, after
        if (t == B.knight + 4) CineSound.at("netherman:damned", P(c, 4.2, 0, 1.5), 1.6F, 0.6F);
        if (t == cutAt()) {
            CineSound.flat("minecraft:block.chain.break", 1.6F, 0.6F);
            CineSound.flat("minecraft:block.chain.break", 1.2F, 0.45F);
            CineSound.at("netherman:damned", knightAt(c), 1.6F, 0.4F);
        }
        if (t == B.knight2 + AzazelBeats.len("knight2") + 10) CineSound.at("netherman:laugh", face, 3F, 0.5F);
        // ---- your gems torn out of you
        if (t == B.work + 6) CineSound.at("netherman:whisper", face, 3F, 0.6F);
        if (t >= B.work + 6 && t <= B.work + 80 && t % 5 == 0) CineSound.flat("minecraft:block.amethyst_block.break", 0.55F, 0.6F + 0.04F * ((t - B.work) / 5));
        // ---- the blow
        if (t == B.rage + 20) CineSound.at("netherman:spinning_wheel", face, 3F, 0.6F);
        if (t == B.blow) {
            CineSound.at("netherman:shock", floor, 4F, 0.55F);
            CineSound.at("netherman:roar", face, 4F, 0.5F);
            CineSound.at("netherman:stomp", floor, 4F, 0.5F);
            CineFx.flash(PALE, 0.55F, 0.06F);
            CineFx.shake(floor, 60, 0.6F, 30);
            burst(face, rnd, 120);
        }
        if (t == B.title) {
            CineHud.title(new CineHud.Title(Component.translatable(K + "title"), Component.translatable(K + "sub"), GOLD, CRIMSON, 14, 52, 20));
            CineSound.at("netherman:giant_bell", floor, 4F, 0.4F);
            CineSound.at("netherman:azazel_phase", floor, 3F, 0.6F);
            CineFx.shake(floor, 40, 0.14F, 30);
        }
        moreSound(c, t, rnd, floor, face);
        if (t == B.release - 12) CineFx.tint(0, 0F);
    }

    /** The bed under it all: the hall's drone and the deep sounds that make each beat land. */
    private void moreSound(SceneCtx c, int t, RandomSource rnd, Vec3 floor, Vec3 face) {
        // a low drone that keeps coming back, and a slow heart under the rite
        if (t % 90 == 0 && t < B.release - 40) CineSound.at("minecraft:ambient.basalt_deltas.mood", floor, 2.5F, 0.5F);
        if (t >= B.rite && t < B.unfurl && (t - B.rite) % 24 == 0) CineSound.flat("minecraft:entity.warden.heartbeat", 0.9F, 0.55F);
        if (t == B.dark + 2) CineSound.flat("minecraft:block.respawn_anchor.deplete", 1F, 0.5F);
        if (t == 30) CineSound.at("netherman:idle_pray", P(c, 10, 0, 1), 2.5F, 0.6F);
        if (t == B.rite + 2) CineSound.at("minecraft:block.bell.resonate", floor, 2.5F, 0.5F);
        if (t == B.column + 2) CineSound.flat("minecraft:block.beacon.activate", 1.2F, 0.5F);
        if (t == B.descend) CineSound.at("minecraft:entity.lightning_bolt.thunder", floor.add(0, 14, 0), 2F, 0.5F);
        if (t >= B.descend && t < B.unfurl && t % 20 == 0) CineSound.at("minecraft:entity.ender_dragon.flap", pos(c, t), 2F, 0.5F);
        if (t == B.unfurl + 10) CineSound.flat("minecraft:entity.lightning_bolt.thunder", 1.2F, 0.6F);
        if (t == B.unfurl + 14) CineSound.at("minecraft:entity.ender_dragon.flap", face, 4F, 0.5F);
        // the order, and the congregation obeying it: a low groan of voices, a bell, the knees on stone
        if (t == B.kneel + 2) CineSound.flat("minecraft:entity.elder_guardian.curse", 0.7F, 0.5F);
        if (t == B.kneel + 12) CineSound.at("netherman:azazel_pray", P(c, 7, 0, 1), 3F, 0.7F);
        for (int i = 0; i < 4; i++) if (t == B.kneel + 12 + i * 3) CineSound.at("minecraft:block.deepslate.step", P(c, 4.5 + i * 2.2, 0, 0), 1.5F, 0.6F);
        // you stand
        if (t == B.notKneel) CineSound.flat("minecraft:block.respawn_anchor.deplete", 1F, 0.6F);
        if (t == B.notKneel + 20) CineSound.flat("minecraft:entity.warden.heartbeat", 1F, 0.5F);
        if (t == B.notKneel + 44) CineSound.flat("minecraft:entity.warden.heartbeat", 1F, 0.5F);
        // the Builders' power, the knight
        if (t == B.builders) CineSound.at("netherman:giant_bell", floor, 2.5F, 0.6F);
        if (t == B.builders + AzazelBeats.len("builders") - 4) CineSound.flat("minecraft:block.chain.break", 1.2F, 0.5F);
        if (t == B.knight) CineSound.flat("minecraft:block.soul_sand.break", 1F, 0.5F);
        if (t >= B.knight + 6 && t < B.knight + 40 && t % 8 == 0) CineSound.flat("minecraft:block.chain.place", 0.8F, 0.7F);
        if (t == B.knight + 60) CineSound.flat("minecraft:particle.soul_escape", 1.2F, 0.6F);
        // your work, taken; the wheel winding up; the blow
        if (t == B.work) CineSound.flat("minecraft:entity.elder_guardian.curse", 0.6F, 0.6F);
        if (t == B.work + 40) CineSound.at("minecraft:block.bell.resonate", face, 2F, 0.6F);
        if (t == B.rage) CineSound.at("minecraft:entity.ender_dragon.growl", face, 3F, 0.5F);
        if (t == B.blow - 4) CineSound.at("minecraft:item.trident.thunder", face, 3F, 0.6F);
        if (t == B.blow) CineSound.flat("minecraft:entity.warden.sonic_boom", 1F, 0.5F);
        if (t == B.title + 2) CineSound.flat("minecraft:entity.lightning_bolt.thunder", 1F, 0.45F);
    }

    private static void burst(Vec3 at, RandomSource rnd, int n) {
        for (int i = 0; i < n; i++) {
            double a = rnd.nextDouble() * Math.PI * 2, e = (rnd.nextDouble() - 0.3) * 1.2, s = 0.25 + rnd.nextDouble() * 0.55;
            Vec3 v = new Vec3(Math.cos(a) * Math.cos(e) * s, Math.sin(e) * s * 0.6, Math.sin(a) * Math.cos(e) * s);
            Ember.drift(at, v, rnd.nextInt(3) == 0 ? "minecraft:glitter_4" : "minecraft:flame", 24 + rnd.nextInt(20), 0.14F + rnd.nextFloat() * 0.18F, rnd.nextBoolean() ? GOLD : PALE, 1F);
        }
    }

    // ------------------------------------------------------------------ world effects

    /** The Titans' gems the Builders were given the power to chain. */
    private static final String[] CHAINED = {"solar", "lunar", "inferno", "lightning", "forest", "earth", "endersurge", "tyrannical"};

    private static int chainAt(int i) {
        return B.builders + 12 + i * 7;
    }

    @Override
    public void render(SceneCtx c, PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, float partial) {
        setup(c);
        float T = c.time(partial);
        Vec3 pos = pos(c, T);
        if (flock != null) flock.draw(ps, buffers, cam, partial, 1F);
        drawRite(c, ps, buffers, cam, T);
        drawColumn(c, ps, buffers, cam, T);
        drawShock(c, ps, buffers, cam, T, B.unfurl + 14, 26);
        drawShock(c, ps, buffers, cam, T, B.blow, 40);
        if (T >= B.column + 20 && T < B.release) drawActor(actor, pos, c.yaw, SCALE, frame(T), ps, buffers, cam, partial);
        drawGlow(c, ps, buffers, cam, T);
        drawChains(c, ps, buffers, cam, T);
        drawKnight(c, ps, buffers, cam, partial, T);
        drawGems(c, ps, buffers, cam, T);
    }

    private Vec3 flat(SceneCtx c, double y) {
        return new Vec3(c.anchor.x, y, c.anchor.z);
    }

    /** The rite on the floor: gold nodes at the cardinal points, ancient debris between, an eight-pointed star drawn between them. */
    private void drawRite(SceneCtx c, PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, float T) {
        float life = 1F - (float) prog(T, B.unfurl + 14, B.unfurl + 80);
        if (life <= 0.01F) return;
        float lit = (float) prog(T, B.rite + 4, B.rite + 70);
        float pulse = 0.8F + 0.2F * Mth.sin(T * 0.35F);
        Vec3 ctr = flat(c, floorY + 0.04);
        VertexConsumer g = buffers.getBuffer(CineRenderTypes.glow());
        int core = Draw.argb(0.85F * life * pulse * Math.max(0.15F, lit), 0.96F, 0.76F, 0.35F);
        int edge = Draw.argb(0F, 0.96F, 0.56F, 0.2F);
        float spin = T * 0.004F;
        Draw.ring(g, ps, cam, ctr, 3.0, 3.18, 96, core, core);
        Draw.ring(g, ps, cam, ctr, 3.18, 3.5, 96, core, edge);
        Draw.ring(g, ps, cam, ctr, 5.0, 5.08, 128, Draw.scale(core, 0.6F), Draw.scale(core, 0.6F));
        Draw.ring(g, ps, cam, ctr, 5.4, 5.46, 128, Draw.scale(core, 0.35F), Draw.scale(core, 0.35F));
        for (int i = 0; i < 8; i++) {
            double a = spin + Math.PI * 2 * i / 8, a2 = spin + Math.PI * 2 * ((i + 3) % 8) / 8;
            float node = (float) prog(T, B.rite + 8 + i * 6, B.rite + 20 + i * 6);
            Vec3 p = ctr.add(Math.cos(a) * 3.0, 0, Math.sin(a) * 3.0);
            Vec3 q = ctr.add(Math.cos(a2) * 3.0, 0, Math.sin(a2) * 3.0);
            Draw.strip(g, ps, cam, p, p.add(q.subtract(p).scale(node)), 0.14, Draw.scale(core, 0.9F), edge);
            int nc = i % 2 == 0 ? core : Draw.argb(0.7F * life * lit, 0.55F, 0.2F, 0.22F);
            double s = 0.34 * node;
            Draw.quad(g, ps, cam, p.add(s, 0, 0), p.add(0, 0, s), p.add(-s, 0, 0), p.add(0, 0, -s), nc, nc, nc, nc);
        }
    }

    /** The column he comes down: honey at the roof, pale at the floor, strips of brighter light turning in it. */
    private void drawColumn(SceneCtx c, PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, float T) {
        float open = (float) smooth(prog(T, B.column, B.column + 40)) * (1F - (float) smooth(prog(T, B.unfurl + 14, B.unfurl + 50)));
        if (open <= 0.01F) return;
        VertexConsumer g = buffers.getBuffer(CineRenderTypes.glow());
        double r = 3.9 * (0.55 + 0.45 * open);
        double top = floorY + 40;
        int seg = 36;
        for (int i = 0; i < seg; i++) {
            double a0 = Math.PI * 2 * i / seg + T * 0.004, a1 = Math.PI * 2 * (i + 1) / seg + T * 0.004;
            Vec3 b0 = new Vec3(c.anchor.x + Math.cos(a0) * r, floorY, c.anchor.z + Math.sin(a0) * r);
            Vec3 b1 = new Vec3(c.anchor.x + Math.cos(a1) * r, floorY, c.anchor.z + Math.sin(a1) * r);
            float flick = 0.7F + 0.3F * Mth.sin(T * 0.2F + i * 1.3F);
            int bot = Draw.argb(0.05F * open * flick, 1F, 0.86F, 0.5F), up = Draw.argb(0.3F * open * flick, 1F, 0.64F, 0.22F);
            Draw.quad(g, ps, cam, b0, b1, new Vec3(b1.x, top, b1.z), new Vec3(b0.x, top, b0.z), bot, bot, up, up);
        }
        for (int s = 0; s < 6; s++) {
            double a = T * 0.012 + Math.PI * 2 * s / 6;
            double rr = r * (0.3 + 0.12 * Math.sin(T * 0.05 + s));
            Vec3 b = new Vec3(c.anchor.x + Math.cos(a) * rr, floorY, c.anchor.z + Math.sin(a) * rr);
            Vec3 tp = new Vec3(b.x, top, b.z);
            Vec3 side = new Vec3(-Math.sin(a), 0, Math.cos(a)).scale(0.22);
            int bot = Draw.argb(0F, 1F, 0.9F, 0.6F), up = Draw.argb(0.4F * open, 1F, 0.86F, 0.5F);
            Draw.quad(g, ps, cam, b.add(side), b.subtract(side), tp.subtract(side), tp.add(side), bot, bot, up, up);
        }
    }

    /** A ring of light going out through the hall from under him, starting at {@code at}. */
    private void drawShock(SceneCtx c, PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, float T, int at, double reach) {
        float k = (float) prog(T, at, at + 34);
        if (k <= 0 || k >= 1) return;
        VertexConsumer g = buffers.getBuffer(CineRenderTypes.glow());
        double r = 1.5 + reach * outCubic(k);
        int core = Draw.argb(0.75F * (1 - k), 1F, 0.84F, 0.45F), edge = Draw.argb(0F, 1F, 0.6F, 0.2F);
        Vec3 ctr = flat(c, floorY + 0.06);
        Draw.ring(g, ps, cam, ctr, r - 1.6, r, 120, edge, core);
        Draw.ring(g, ps, cam, ctr, r, r + 0.3, 120, core, edge);
    }

    /** A light behind and in him, and at the mask's mouth while he speaks. */
    private void drawGlow(SceneCtx c, PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, float T) {
        if (T < B.column + 40 || T >= B.release) return;
        Vec3 face = face(c, T);
        float k = (float) (0.4 * prog(T, B.column + 40, B.unfurl) + 0.6 * prog(T, B.unfurl + 10, B.unfurl + 30));
        var gt = CineRenderTypes.additive(GLOW);
        VertexConsumer gv = buffers.getBuffer(gt);
        float pulse = 0.85F + 0.15F * Mth.sin(T * 0.3F);
        float rage = (float) (prog(T, B.rage + 10, B.blow) * (1 - prog(T, B.blow, B.blow + 30)));
        Draw.billboard(gv, ps, cam, face.subtract(c.front.scale(0.6)), 9F + 3F * k + 6F * rage, T * 0.003F, Draw.argb((0.22F + 0.3F * rage) * k * pulse, 1F, 0.66F - 0.3F * rage, 0.26F));
        float talk = AzazelTalk.mouth(LINES, T);
        if (talk > 0) Draw.billboard(gv, ps, cam, face.add(c.front.scale(0.8)).add(0, -0.45, 0), 1.2F + talk, 0F, Draw.argb(0.16F * talk, 1F, 0.35F, 0.2F));
        buffers.endBatch(gt);
    }

    /** "I gave them the power to chain gods": the Titans' gems in a ring round him, a gold chain from his wheel to each, drawn taut. */
    private void drawChains(SceneCtx c, PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, float T) {
        if (T < B.builders || T > B.knight + 20) return;
        Vec3 face = face(c, T);
        float out = 1F - (float) smooth(prog(T, B.knight - 4, B.knight + 18));
        float taut = (float) smooth(prog(T, B.builders + AzazelBeats.len("builders") - 10, B.builders + AzazelBeats.len("builders")));
        VertexConsumer g = buffers.getBuffer(CineRenderTypes.glow());
        for (int i = 0; i < CHAINED.length; i++) {
            float in = (float) smooth(prog(T, chainAt(i) - 8, chainAt(i) + 6));
            if (in <= 0) continue;
            double a = Math.toRadians(-150 + 300.0 * i / (CHAINED.length - 1)) + Math.sin(T * 0.01 + i) * 0.05;
            double rad = 6.2 - 0.6 * taut;
            Vec3 p = face.add(c.front.scale(Math.cos(a) * rad * 0.55)).add(c.right.scale(Math.sin(a) * rad)).add(0, 1.4 + 1.6 * Math.cos(a * 1.5 + i) - 0.6 * taut, 0);
            float a1 = in * out;
            // the chain: links as short strips, sagging until it is pulled taut
            int links = 14;
            Vec3 prev = face;
            for (int l = 1; l <= links; l++) {
                double s = (double) l / links;
                double sag = (1 - taut) * 0.9 * Math.sin(Math.PI * s);
                Vec3 q = face.lerp(p, s * in).add(0, -sag, 0);
                int col = Draw.argb(0.8F * a1, 1F, 0.8F - 0.2F * taut, 0.35F);
                Draw.strip(g, ps, cam, prev, q, l % 2 == 0 ? 0.09 : 0.05, col, Draw.argb(0.1F * a1, 1F, 0.6F, 0.2F));
                prev = q;
            }
            gem(ps, buffers, cam, CHAINED[i], p, 1.4F, (float) Math.sin(T * 0.03 + i) * 0.2F, a1);
            g = buffers.getBuffer(CineRenderTypes.glow());
        }
    }

    /** "The knight knelt": Helvar, a ghost of blue soul-fire on one knee before him, gold strings from the wheel to his head and hands. */
    private void drawKnight(SceneCtx c, PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, float partial, float T) {
        if (T < B.knight - 4 || T > B.work + 16) return;
        float a = (float) (smooth(prog(T, B.knight - 4, B.knight + 16)) * (1 - smooth(prog(T, B.work - 6, B.work + 16))));
        if (a <= 0.01F) return;
        Vec3 at = knightAt(c);
        // a tug on the strings; then they are cut, and he slumps
        float cut = (float) smooth(prog(T, cutAt(), cutAt() + 6));
        float tug = (float) (smooth(prog(T, B.knight2 + 2, B.knight2 + 14)) * (1 - cut));
        Vec3 lift = new Vec3(0, 0.25 * tug - 0.45 * smooth(prog(T, cutAt(), cutAt() + 14)), 0);
        if (knight != null) {
            // his rig carries props only some of his animations show (spare swords, a skeleton puppet): hidden for this draw alone
            var props = props(knight, true);
            try {
                ps.pushPose();
                drawKnightBody(knight, at.add(lift), c.yaw + 160F, ps, buffers, cam, partial, KNIGHT_SCALE);
                ps.popPose();
            } finally {
                for (var b : props) b.setHidden(false);
            }
        }
        Vec3 face = face(c, T);
        Vec3 head = at.add(0, 2.9 * KNIGHT_SCALE, 0).add(lift), handL = at.add(c.right.scale(0.65)).add(0, 1.7 * KNIGHT_SCALE, 0).add(lift), handR = at.add(c.right.scale(-0.65)).add(0, 1.7 * KNIGHT_SCALE, 0).add(lift);
        VertexConsumer g = buffers.getBuffer(CineRenderTypes.glow());
        Vec3[] ends = {head, handL, handR};
        for (int i = 0; i < ends.length; i++) {
            float grow = (float) smooth(prog(T, B.knight + 6 + i * 8, B.knight + 26 + i * 8));
            if (grow <= 0) continue;
            Vec3 from = face.add(c.right.scale((i - 1) * 1.6)).add(0, 1.2, 0);
            Vec3 to = from.lerp(ends[i], grow * (1 - 0.85 * cut));          // cut: what is left springs back up to the hand
            int col = Draw.argb(0.9F * a * (1 - 0.6F * cut), 1F, 0.84F, 0.42F);
            Draw.strip(g, ps, cam, from, to, 0.035, col, Draw.argb(0.2F * a, 1F, 0.7F, 0.3F));
        }
    }

    /** "And you cut his strings": when they snap (late in the line, on "strings"). */
    private static int cutAt() {
        return B.knight2 + (int) (AzazelBeats.len("knight2") * 0.75F);
    }

    /** Helvar as he is (his own renderer, textures and all: his rig's effect planes are see-through only in their textures). */
    private static final float KNIGHT_SCALE = 0.7F;

    private Vec3 knightAt(SceneCtx c) {
        Vec3 p = P(c, 3.6, 2.4, 0);
        return new Vec3(p.x, floorY, p.z);
    }

    private static void drawKnightBody(Entity e, Vec3 at, float yaw, PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, float partial, float scale) {
        e.setPos(at.x, at.y, at.z);
        e.xo = e.xOld = at.x;
        e.yo = e.yOld = at.y;
        e.zo = e.zOld = at.z;
        e.setYRot(yaw);
        e.yRotO = yaw;
        if (e instanceof net.minecraft.world.entity.LivingEntity l) {
            l.yBodyRot = l.yBodyRotO = yaw;
            l.yHeadRot = l.yHeadRotO = yaw;
        }
        buffers.endBatch();
        ps.pushPose();
        ps.translate(at.x - cam.x, at.y - cam.y, at.z - cam.z);
        ps.scale(scale, scale, scale);
        try {
            Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(e).render(e, yaw, partial, ps, buffers, net.minecraft.client.renderer.LightTexture.FULL_BRIGHT);
        } catch (Throwable ex) {
            com.groid.cinematics.GroidCinematics.LOG.error("[cine] knight failed to draw", ex);
        }
        ps.popPose();
        buffers.endBatch();
    }

    private static final String[] KNIGHT_PROPS = {"sword2", "sword9", "dagger2", "root_skeleton", "root_skeleton2", "sword7", "head_pieces"};

    /** Helvar's prop bones that are showing, hidden (and returned, to be shown again after). */
    @SuppressWarnings("unchecked")
    private static java.util.List<software.bernie.geckolib.cache.object.GeoBone> props(Entity knight, boolean hide) {
        var out = new java.util.ArrayList<software.bernie.geckolib.cache.object.GeoBone>();
        try {
            if (Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(knight) instanceof software.bernie.geckolib.renderer.GeoEntityRenderer<?> r) {
                var model = (software.bernie.geckolib.model.GeoModel<software.bernie.geckolib.core.animatable.GeoAnimatable>) r.getGeoModel();
                var baked = model.getBakedModel(model.getModelResource((software.bernie.geckolib.core.animatable.GeoAnimatable) knight));
                for (String n : KNIGHT_PROPS) {
                    baked.getBone(n).ifPresent(b -> {
                        if (!b.isHidden()) {
                            b.setHidden(true);
                            out.add(b);
                        }
                    });
                }
            }
        } catch (Throwable ignored) {
            // not GeckoLib, or another rig: draw it as it is
        }
        return out;
    }

    private static final int CARRIED = 21;

    /** "You wear my work": the gems out of your gear, torn out of you to him, then circling into the wheel. */
    private void drawGems(SceneCtx c, PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, float T) {
        if (T < B.work || T > B.blow + 8) return;
        Vec3 face = face(c, T);
        Vec3 you = you(c);
        for (int i = 0; i < CARRIED; i++) {
            float start = B.work + 6 + i * 2.2F;
            float k = (float) prog(T, start, start + 50);
            if (k <= 0) continue;
            RandomSource r = c.random(900 + i);
            Vec3 from = you.subtract(c.front.scale(1.6 + r.nextDouble())).add(c.right.scale((r.nextDouble() - 0.5) * 1.6)).add(0, 0.3 + r.nextDouble() * 1.0, 0);
            double e = smooth(k);
            Vec3 pos = from.lerp(face, e).add(0, Math.sin(Math.PI * e) * (1.5 + r.nextDouble() * 2), 0);
            // round him in a wide slow ring (three rings, tilted), until the order: then drawn into the wheel
            double in = smooth(prog(T, B.rage + 6, B.blow));
            if (k >= 1) {
                double ang = i * 2.399 + T * 0.03;
                double rad = (4.6 + 0.9 * (i % 3)) * (1 - 0.85 * in);
                double tilt = (i % 3 - 1) * 0.45;
                Vec3 ring = c.right.scale(Math.cos(ang) * rad).add(c.front.scale(Math.sin(ang) * rad));
                pos = face.add(ring).add(0, Math.sin(ang) * rad * tilt + Math.sin(T * 0.05 + i) * 0.25, 0);
            }
            float fade = (float) (smooth(prog(T, start, start + 6)) * (1 - prog(T, B.blow - 4, B.blow + 4)));
            String name = ELEMENT_GEMS[i % ELEMENT_GEMS.length];
            gem(ps, buffers, cam, name, pos, 1.25F, (float) Math.sin(T * 0.03 + i) * 0.3F, fade);
        }
    }

    // ------------------------------------------------------------------ the frame

    @Override
    public void hud(SceneCtx c, GuiGraphics g, int w, int h, float partial) {
        float T = c.time(partial);
        int bar = Math.round(h * 0.11F * CineCamera.bars(partial));
    }

    @Override
    public @Nullable Fog fog(SceneCtx c, float partial) {
        float T = c.time(partial);
        // the hall dark under the rite; it lifts when the wings open
        float k = (float) (smooth(prog(T, 0, 30)) * (1 - smooth(prog(T, B.unfurl + 14, B.unfurl + 60))) * 0.55);
        return k <= 0.01F ? null : new Fog(k, 44, 0.03F, 0.02F, 0.02F);
    }

    @Override
    public void end(SceneCtx c) {
        CineFx.tint(0, 0F);
        CineFx.vignette(0F);
    }
}
