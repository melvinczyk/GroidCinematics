package com.groid.cinematics.compat.cataclysm.remnant.client;

import com.github.L_Ender.cataclysm.entity.InternalAnimationMonster.IABossMonsters.Ancient_Remnant.Ancient_Remnant_Entity;
import com.github.L_Ender.cataclysm.init.ModItems;
import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.compat.cataclysm.CataFx;
import com.groid.cinematics.compat.cataclysm.remnant.RemnantBeats;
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
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.WeakHashMap;
import java.util.function.DoubleUnaryOperator;

/**
 * <b>The Dry One</b>: the Necklace of the Desert offered to the sleeping Titan, as {@link RemnantBeats.Wake} lays it out.
 * <pre>
 *  0       the chamber in the dark; sand trickling from the stone; the Titan breathing under its drifts. The Pharaoh's inscription is read out
 *  offer   over your shoulder: the necklace leaves your hand and floats to its throat
 *  seat    it hangs; gold runs out of it into a ring of desert glyphs drawn on the floor
 *  dune    a memory (sepia, haze): the Titan walks the dunes under a white sun, before the Builders; its steps shake the world
 *  pyramid the cult come, and a stepped pyramid rises layer by layer over it
 *  rite    the cult kneel at their bowls of sand, cords of light running from the Titan to each of them: they ask it for its deathlessness
 *  bone    the cords tear; the cult crumble to sand and stand up again as bone, the guards of its sleep
 *  glass   back in the chamber: an hourglass of light hangs over it, full of the room's sand
 *  drain   it runs out: the sand rains upward into the Titan, eyes open in the dark, the floor cracks, the glyphs flare
 *  power   the glass breaks; the sand storm; Cataclysm's own awakening and roar; title THE ANCIENT REMNANT / The Dry One
 * </pre>
 * The Titan, the cult (as spectres) and the sand are real models and particles; the glyphs, the pyramid, the cords and the hourglass
 * are drawn in light.
 */
public final class RemnantWakeScript implements CineScript {
    private static final ResourceLocation GLOW = GroidCinematics.id("textures/fx/glow.png");
    private static final float SFX = 0.7F;
    private static final int GOLD = 0xFFD068, SAND = 0xE6BE6E, DUST = 0xC8A25C, BONE = 0xDCE8E2, EMBER = 0xFF9A3C;
    private static final int CULT = 14;
    private static final Component NAME = Component.translatable("cine.groidcinematics.remnant.name");

    private final RemnantBeats.Wake b = new RemnantBeats.Wake();
    private final int skip;

    /** {@code shortVersion}: the scene starts a little before the awakening (something else woke the Titan). */
    public RemnantWakeScript(boolean shortVersion) {
        this.skip = shortVersion ? b.power - 40 : 0;
        // its heartbeat: from the necklace seating, slow, quickening until it wakes
        List<Integer> l = new ArrayList<>();
        int t = b.seat;
        while (t < b.power - 4) {
            l.add(t);
            double k = (t - b.seat) / (double) (b.power - b.seat);
            t += (int) Math.round(Mth.lerp(Math.sqrt(k), 38, 9));
        }
        beats = l.stream().mapToInt(Integer::intValue).toArray();
    }

    private final int[] beats;
    private final WeakHashMap<Entity, Integer> anims = new WeakHashMap<>();

    /** 1 at a heartbeat, dying away: what the glyphs and the necklace pulse with. */
    private float pulse(float time) {
        int last = -1000;
        for (int bt : beats) {
            if (bt <= time) last = bt;
            else break;
        }
        return time - last > 40 ? 0F : (float) Math.exp(-(time - last) / 6.0);
    }

    // ------------------------------------------------------------------ where things are

    private static Vec3 base(SceneCtx c) {
        Entity e = c.subject();
        return e != null ? e.position() : c.anchor;
    }

    /** The Titan's size, floored so a missing or still-small entity does not crush the staging. */
    private static double w(SceneCtx c) {
        Entity e = c.subject();
        return Math.max(e != null ? e.getBbWidth() : 4, 3);
    }

    private static double h(SceneCtx c) {
        Entity e = c.subject();
        return Math.max(e != null ? e.getBbHeight() : 4, 3);
    }

    /** A length to stage by: the Titan's greater dimension. */
    private static double s(SceneCtx c) {
        return Math.max(w(c), h(c) * 1.2);
    }

    /** The way the Titan itself faces. */
    private static Vec3 tf(SceneCtx c) {
        Entity e = c.subject();
        return Vec3.directionFromRotation(0, e instanceof LivingEntity l ? l.yBodyRot : c.yaw);
    }

    private static Vec3 tr(SceneCtx c) {
        Vec3 f = tf(c);
        return new Vec3(-f.z, 0, f.x);
    }

    /** {@code base + scene front*f + right*r + up*u}: the player's side of it. */
    private static Vec3 at(SceneCtx c, double f, double r, double u) {
        return base(c).add(c.front.scale(f)).add(c.right.scale(r)).add(0, u, 0);
    }

    /** The same in the Titan's own terms. */
    private static Vec3 on(SceneCtx c, double f, double r, double u) {
        return base(c).add(tf(c).scale(f)).add(tr(c).scale(r)).add(0, u, 0);
    }

    private Vec3 body(SceneCtx c) {
        return at(c, 0, 0, 0.45 * h(c));
    }

    /** Where the necklace hangs (a guess at its throat, forward of the body and low: it sleeps). */
    private Vec3 neck(SceneCtx c) {
        return on(c, 0.34 * w(c), 0, 0.5 * h(c));
    }

    private Vec3 head(SceneCtx c) {
        return on(c, 0.46 * w(c), 0, 0.5 * h(c));
    }

    private int time(SceneCtx c) {
        return c.t() + skip;
    }

    private static double smooth(double k) {
        k = Mth.clamp(k, 0, 1);
        return k * k * (3 - 2 * k);
    }

    private static float smoothF(float k) {
        return (float) smooth(k);
    }

    private static double prog(int t, int a, int z) {
        return Mth.clamp((t - a) / (double) (z - a), 0, 1);
    }

    private static Vec3 lerp(Vec3 a, Vec3 z, double k) {
        return a.lerp(z, k);
    }

    // ------------------------------------------------------------------ the camera

    @Override
    public @Nullable Shot shot(SceneCtx c) {
        int t = time(c);
        double S = s(c), W = w(c), H = h(c);
        Vec3 ctr = body(c), neck = neck(c), floor = base(c);
        var me = Minecraft.getInstance().player;
        if (skip > 0 || t >= b.power) return rise(c, t, ctr, S, H);
        if (t < b.offer) {
            if (t < 46) {
                // low along the dais, tilting up the length of the sleeper
                double k = t / 46.0;
                return new Shot(at(c, 1.15 * S - 0.3 * S * k, -0.7 * S + 0.5 * S * k, 0.5 + 0.3 * k), ctr.add(0, 0.35 * H * k, 0), 62 - 8 * (float) k, 0, t <= 0);
            }
            // then up and round it: the sand coming down, the whole body under the stone
            double k = prog(t, 46, b.offer);
            double ang = Math.toRadians(-25 + 60 * k);
            return new Shot(ctr.add(c.front.yRot((float) ang).scale(1.25 * S)).add(0, 0.9 * H + 0.6 * H * k, 0), ctr.add(0, 0.1 * H, 0), 64, 0, t == 46);
        }
        if (t < b.seat) {
            // over your shoulder, following the necklace in
            double k = smooth(prog(t, b.offer, b.seat));
            Vec3 back = me != null ? me.getEyePosition().add(c.front.scale(1.8)).add(c.right.scale(-1.0)).add(0, 0.3, 0) : at(c, 1.4 * S, 0.6 * S, 1.8);
            Vec3 close = neck.add(c.front.scale(0.5 * S)).add(c.right.scale(0.28 * S)).add(0, 0.1 * S, 0);
            return new Shot(lerp(back, close, k), lerp(ctr, neck, 0.3 + 0.7 * k), 58 - 14 * (float) k, 0, t == b.offer);
        }
        if (t < b.dune) {
            // close on the throat as it beats: a slow arc, pushing in on each beat
            double k = prog(t, b.seat, b.dune);
            double push = 0.1 * S * pulse(t);
            Vec3 eye = neck.add(c.front.yRot((float) Math.toRadians(24 - 48 * k)).scale(0.5 * S - push + 0.12 * S * k)).add(0, 0.12 * S + 0.22 * S * k, 0);
            return new Shot(eye, neck.add(0, 0.05 * S * k, 0), 46 + 8 * (float) k, 0, t == b.seat);
        }
        if (t < b.pyramid) {
            // the dunes: low and small under it, the Titan the size of a hill going by, then turning its face to you
            double k = prog(t, b.dune, b.pyramid);
            Vec3 titan = giantPos(c, t);
            double G = giantScale(t);
            if (t < roarAt()) {
                Vec3 eye = at(c, 1.0 * S, Mth.lerp(smooth(prog(t, b.dune, roarAt())), -1.6 * S, 0.9 * S), 0.8);
                return new Shot(eye, titan.add(0, 0.42 * H * G, 0), 66 - 6 * (float) smooth(prog(t, b.dune, roarAt())), 0, t == b.dune).asFree();
            }
            // the roar: right under its jaw, looking up
            double q = prog(t, roarAt(), b.pyramid);
            Vec3 eye = at(c, Mth.lerp(smooth(q), 1.0 * S, -0.35 * S), 0.35 * S, 0.7);
            return new Shot(eye, titan.add(0, (0.7 + 0.1 * q) * H * G, 0), 66 - 6 * (float) q, (float) (Math.sin(t * 1.9) * 0.6), t == roarAt()).asFree();
        }
        if (t < b.rite) {
            // the pyramid going up round it: a crane from the foot to above the top
            double k = smooth(prog(t, b.pyramid, b.rite));
            Vec3 eye = lerp(at(c, 1.2 * S, 1.0 * S, 0.4), at(c, 2.2 * S, 0.6 * S, 1.8 * H), k);
            return new Shot(eye, floor.add(0, (0.4 + 0.6 * k) * H, 0), 66 - 6 * (float) k, 0, t == b.pyramid);
        }
        if (t < b.bone) {
            // the rite: round the ring at the height of their faces
            double k = prog(t, b.rite, b.bone);
            Vec3 eye = ctr.add(c.front.yRot((float) Math.toRadians(40 + 100 * k)).scale(1.1 * S)).add(0, 0.5 * H + 0.4, 0);
            return new Shot(eye, ctr.add(0, 0.05 * H, 0), 56, 0, t == b.rite);
        }
        if (t < b.glass) {
            // the bone: low, close, one of them going to sand; then rising to see the whole ring stand up
            double k = smooth(prog(t, b.bone, b.glass));
            Vec3 eye = lerp(at(c, 0.7 * S, 0.55 * S, 0.8), at(c, 1.7 * S, 0.3 * S, 1.2 * H), k);
            return new Shot(eye, lerp(onRing(c, 0, 0.9), ctr, k).add(0, 0.5 * (1 - k) + 0.1 * H * k, 0), 54 + 8 * (float) k, 0, t == b.bone);
        }
        // back in the room: up under the hourglass, looking up through it as it runs
        double k = smooth(prog(t, b.glass, b.power));
        Vec3 glass = glassCentre(c);
        Vec3 eye = lerp(at(c, 0.8 * S, -0.4 * S, 0.4), at(c, 1.3 * S, 0.3 * S, 0.5 * H), k);
        return new Shot(eye, lerp(glass.add(0, -0.4 * S, 0), glass.add(0, -0.1 * S, 0), k), 64 + 8 * (float) k, (float) (Math.sin(t * 0.8) * 0.9 * k * k), t == b.glass);
    }

    /** The awakening: wide and low, pulling away as it stands, then in on its head at the roar. */
    private @Nullable Shot rise(SceneCtx c, int t, Vec3 ctr, double S, double H) {
        double k = smooth(prog(t, b.power - 40, b.release));
        double orbit = Math.toRadians(-12 + 30 * k);
        Vec3 eye = ctr.add(c.front.yRot((float) orbit).scale(1.5 * S + 0.6 * S * k)).add(0, 0.45 * H + 0.5 * H * k, 0);
        float fov = 62 + 10 * (float) k;
        Vec3 look = ctr.add(0, (0.15 + 0.25 * k) * H, 0);
        if (t >= b.title) {
            double q = smooth(prog(t, b.title, b.end));
            eye = eye.add(c.front.scale(-0.3 * S * q));
            fov -= 6 * (float) q;
        }
        return new Shot(eye, look, fov, 0, t <= b.power - 40 || t == b.power);
    }

    @Override
    public boolean showSelf(SceneCtx c) {
        int t = time(c);
        return skip == 0 && t >= b.offer && t < b.offer + 30;
    }

    // ------------------------------------------------------------------ the memory's furniture

    /** The tick the giant turns and roars (the dune beat: it walks, charges, then faces you). */
    private int roarAt() {
        return b.dune + 58;
    }

    /** The Titan of the memory, as big as a hill while it is free and shrinking to its own size as it is buried. */
    private double giantScale(int t) {
        return t < b.pyramid ? 1.6 : Mth.lerp(smooth(prog(t, b.pyramid, b.pyramid + 36)), 1.6, 1.0);
    }

    /** Where the memory's Titan stands (on the floor of the vision): crossing far behind its sleeping body, then settling onto it. */
    private Vec3 giantPos(SceneCtx c, int t) {
        double S = s(c);
        Vec3 far = base(c).add(c.front.scale(-1.5 * S));
        if (t < roarAt()) return far.add(c.right.scale(Mth.lerp(smooth(prog(t, b.dune, roarAt())), -3.0 * S, 0.5 * S)));
        Vec3 stop = far.add(c.right.scale(0.5 * S));
        return t < b.pyramid ? stop : stop.lerp(base(c), smooth(prog(t, b.pyramid, b.pyramid + 36)));
    }

    private float giantYaw(SceneCtx c, int t) {
        float right = yawTo(Vec3.ZERO, c.right), face = yawTo(Vec3.ZERO, c.front);
        float own = tf(c).equals(Vec3.ZERO) ? face : yawTo(Vec3.ZERO, tf(c));
        if (t < roarAt()) return right;
        if (t < b.pyramid) return right + Mth.wrapDegrees(face - right) * smoothF((t - roarAt()) / 10F);
        return face + Mth.wrapDegrees(own - face) * smoothF((t - b.pyramid) / 36F);
    }

    /** Which of the Titan's own animations the memory's body is in. */
    private int giantAnim(int t) {
        if (t < b.dune + 24) return 0;
        if (t < roarAt()) return 1;
        if (t < b.pyramid) return 2;
        return 3;
    }

    /** Plays one of its own animations on a client-only Titan (stopping the last), once: 0 walk (limbs), 1 charge, 2 sandstorm roar, 3 sleep. */
    private void setAnim(Entity e, int mode, int now) {
        if (!(e instanceof Ancient_Remnant_Entity r)) return;
        Integer cur = anims.get(e);
        if (cur != null && cur == mode) return;
        anims.put(e, mode);
        r.stopAllAnimationStates();
        r.tickCount = now;
        switch (mode) {
            case 1 -> r.chargeAnimationState.start(now);
            case 2 -> r.sandstormroarAnimationState.start(now);
            case 3 -> r.sleepAnimationState.start(now);
            default -> {
            }
        }
    }

    /** A cultist's place on the ring round the Titan. */
    private Vec3 onRing(SceneCtx c, int i, double radius) {
        double S = s(c);
        double a = Math.PI * 2 * i / CULT + 0.3;
        return base(c).add(c.front.scale(Math.cos(a) * radius * S * 1.45)).add(c.right.scale(Math.sin(a) * radius * S * 1.45));
    }

    /** Yaw (degrees) that turns a model at {@code from} to face {@code to} on the flat. */
    private static float yawTo(Vec3 from, Vec3 to) {
        return (float) Math.toDegrees(Math.atan2(-(to.x - from.x), to.z - from.z));
    }

    private int pyramidLayers() {
        return 7;
    }

    private double layerHalf(SceneCtx c, int i) {
        double S = s(c);
        return 2.9 * S * (1 - i / (pyramidLayers() + 0.6));
    }

    private double layerH(SceneCtx c) {
        return Math.max(1.3, 0.34 * s(c));
    }

    /** How many layers stand, as a fraction (the pyramid is built bottom-up between {@code pyramid} and {@code rite}). */
    private double built(int t, float partial) {
        return Mth.clamp((t + partial - b.pyramid) / (double) (b.rite - 8 - b.pyramid), 0, 1) * pyramidLayers();
    }

    private Vec3 glassCentre(SceneCtx c) {
        return base(c).add(0, h(c) + 0.9 * s(c), 0);
    }

    private double glassHeight(SceneCtx c) {
        return 1.3 * s(c);
    }

    // ------------------------------------------------------------------ cues

    @Override
    public void tick(SceneCtx c, int t0) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        int t = t0 + skip;
        RandomSource rnd = c.random(t);
        Vec3 ctr = body(c), floor = base(c);
        double S = s(c), W = w(c), H = h(c);
        if (t0 == 0) GroidCinematics.LOG.info("[cine] remnant scene: size {} x {} yaw {} subject {}", w(c), h(c), tf(c), c.subject() != null);

        if (t < b.dune || t >= b.glass) dark(c, t, rnd, ctr, floor, S, H);
        if (t >= b.offer && t < b.seat) offer(c, t, rnd);
        if (t == b.seat) seated(c, t, rnd, ctr);
        if (t > b.seat && t < b.dune) {
            if (t % 2 == 0) goldRun(c, rnd, 1);
        }
        if (t >= b.dune - 6 && t < b.glass) memory(c, t, rnd, ctr, floor, S, H);
        if (t >= b.glass && t < b.power) hourglass(c, t, rnd, ctr, floor, S, H);
        for (int i = 0; i < beats.length; i++) if (beats[i] == t) heartbeat(c, t, i, rnd, ctr, floor, S, H);
        if (t >= b.drain && t < b.release) vortex(c, t, rnd, floor, S, H);
        if (t >= b.power) power(c, t, rnd, ctr, floor, S, H);
    }

    private static void sfx(String id, Vec3 p, float vol, float pitch) {
        CineSound.at(id, p, vol * SFX, pitch);
    }

    private static void flat(String id, float vol, float pitch) {
        CineSound.flat(id, vol * SFX, pitch);
    }

    private void sand(Vec3 p, Vec3 v) {
        var level = Minecraft.getInstance().level;
        if (level != null) level.addParticle(new BlockParticleOption(ParticleTypes.FALLING_DUST, Blocks.SAND.defaultBlockState()), true, p.x, p.y, p.z, v.x, v.y, v.z);
    }

    private void mote(Vec3 p, Vec3 v, int life, float size, int rgb, float alpha) {
        Ember.drift(p, v, "minecraft:generic_" + (int) (Math.abs(p.x * 7 + p.z * 13 + life) % 8), life, size, rgb, alpha);
    }

    /** The chamber: the first dark and the last (before the glass), sand trickling and the Titan breathing. */
    private void dark(SceneCtx c, int t, RandomSource rnd, Vec3 ctr, Vec3 floor, double S, double H) {
        if (t < b.offer || t >= b.glass) {
            if (t < b.seat || t >= b.glass) CineFx.vignette(0.5F);
            if (t < b.seat) CineFx.tint(0x20140A, 0.2F);
        }
        if (t == 0) {
            flat("minecraft:ambient.cave", 0.8F, 0.5F);
            flat("cataclysm:sandstorm", 0.35F, 0.5F);
        }
        if (t < b.glass && t % 56 == 12) {
            sfx("cataclysm:remnant_breathing", ctr, 3.2F, 0.55F);
            // each breath heaves the drifts off its back
            for (int i = 0; i < 6; i++) sand(ctr.add((rnd.nextDouble() - 0.5) * W(c), 0.3 * H, (rnd.nextDouble() - 0.5) * W(c)), new Vec3((rnd.nextDouble() - 0.5) * 0.05, 0.08, (rnd.nextDouble() - 0.5) * 0.05));
        }
        if (t < b.glass && t % 3 == 0) {
            // trickles down from the stone round it
            for (int i = 0; i < 2; i++) {
                double a = rnd.nextDouble() * Math.PI * 2, r = (0.4 + rnd.nextDouble() * 1.1) * S;
                Vec3 p = floor.add(Math.cos(a) * r, H * 1.8 + rnd.nextDouble() * 2, Math.sin(a) * r);
                sand(p, new Vec3(0, -0.12, 0));
            }
        }
        if (t < b.glass && t % 26 == 5) sfx("minecraft:block.sand.step", floor.add((rnd.nextDouble() - 0.5) * S, 0.5, (rnd.nextDouble() - 0.5) * S), 1.6F, 0.5F + 0.2F * rnd.nextFloat());
    }

    private static double W(SceneCtx c) {
        return w(c);
    }

    /** The necklace on its way: a trail of gold motes, and the hush of the room. */
    private void offer(SceneCtx c, int t, RandomSource rnd) {
        double k = prog(t, b.offer, b.seat);
        Vec3 p = necklaceAt(c, (float) k);
        if (t == b.offer) {
            flat("minecraft:item.armor.equip_gold", 1.0F, 0.6F);
            flat("minecraft:block.amethyst_block.resonate", 0.9F, 0.5F);
        }
        for (int i = 0; i < 2; i++) mote(p.add((rnd.nextDouble() - 0.5) * 0.3, (rnd.nextDouble() - 0.5) * 0.3, (rnd.nextDouble() - 0.5) * 0.3), new Vec3(0, 0.01, 0), 22, 0.14F, GOLD, 0.9F);
        if (t % 6 == 0) sfx("minecraft:block.note_block.chime", p, 1.4F, 0.5F + 0.6F * (float) k);
        // the sand stops falling: everything is listening
        if (t == b.offer + 20) flat("cataclysm:remnant_idle", 0.6F, 0.5F);
        CineFx.tint(0x20140A, 0.2F);
    }

    private Vec3 necklaceAt(SceneCtx c, float k) {
        var me = Minecraft.getInstance().player;
        Vec3 hand = me != null ? me.getEyePosition().add(me.getLookAngle().scale(0.7)).add(0, -0.35, 0) : at(c, 6, 0, 1.4);
        Vec3 neck = neck(c);
        double e = smooth(k);
        return lerp(hand, neck, e).add(0, Math.sin(Math.PI * e) * 0.55 * s(c) * 0.3, 0);
    }

    /** The necklace hangs: the gold runs out of it. */
    private void seated(SceneCtx c, int t, RandomSource rnd, Vec3 ctr) {
        Vec3 neck = neck(c);
        CineFx.flash(GOLD, 0.45F, 0.08F);
        CineFx.shake(c.anchor, 40, 0.5F, 24);
        flat("minecraft:block.beacon.activate", 1.0F, 0.5F);
        sfx("minecraft:block.chain.place", neck, 2.2F, 0.5F);
        sfx("cataclysm:remnant_breathing", ctr, 3.2F, 0.45F);
        goldRun(c, rnd, 18);
        CataFx.ring(base(c).add(0, 0.12, 0), 0, 90, (float) s(c) * 0.55F, 28, SAND, 0.6F, false, 1);
    }

    /** Gold motes running out along the floor from its throat to the ring of glyphs. */
    private void goldRun(SceneCtx c, RandomSource rnd, int n) {
        Vec3 neck = neck(c), floor = base(c);
        for (int i = 0; i < n; i++) {
            double a = rnd.nextDouble() * Math.PI * 2, r = (0.3 + rnd.nextDouble() * 1.2) * s(c);
            Vec3 p = floor.add(Math.cos(a) * r, 0.15, Math.sin(a) * r);
            Ember.converge(p, neck, "minecraft:generic_" + rnd.nextInt(8), 18 + rnd.nextInt(10), 0.16F, GOLD, 0.85F);
        }
    }

    // ---- the memory

    private void memory(SceneCtx c, int t, RandomSource rnd, Vec3 ctr, Vec3 floor, double S, double H) {
        boolean inside = t >= b.dune && t < b.glass - 4;
        if (inside) {
            CineFx.tint(0xE0A848, 0.24F);
            CineFx.vignette(0.55F);
        }
        if (t == b.dune - 6) {
            CineFx.flash(0xFFF0C8, 0.9F, 0.05F);
            flat("minecraft:block.beacon.deactivate", 0.9F, 0.6F);
        }
        if (t == b.dune) {
            flat("cataclysm:sandstorm", 0.9F, 0.7F);
            flat("minecraft:ambient.basalt_deltas.loop", 0.5F, 0.5F);
        }
        if (inside && t % 60 == 30) flat("cataclysm:sandstorm", 0.7F, 0.8F);
        // wind: dust streaming across the whole of it
        if (inside) {
            for (int i = 0; i < 3; i++) {
                Vec3 p = floor.add(c.front.scale((rnd.nextDouble() - 0.2) * 2.4 * S)).add(c.right.scale(-2.8 * S)).add(0, rnd.nextDouble() * 1.4 * H, 0);
                mote(p, c.right.scale(0.55 + rnd.nextDouble() * 0.4).add(0, 0.01, 0), 70, 0.35F, DUST, 0.45F);
            }
        }
        if (t >= b.dune && t < b.pyramid + 36) {
            Vec3 titan = giantPos(c, t);
            double G = giantScale(t);
            if (t < roarAt()) {
                // its footfalls: the ground a mile off jumps; faster once it is charging
                int gap = t < b.dune + 24 ? 12 : 6;
                if ((t - b.dune) % gap == 3) {
                    sfx("cataclysm:remnant_stomp", titan, 5F, 0.45F + 0.1F * rnd.nextFloat());
                    CineFx.shake(c.anchor, 90, 0.5F + (gap == 6 ? 0.5F : 0F), 8);
                    for (int i = 0; i < 10; i++) {
                        Vec3 p = titan.add((rnd.nextDouble() - 0.5) * 6 * G, 0.2, (rnd.nextDouble() - 0.5) * 6 * G);
                        mote(p, new Vec3((rnd.nextDouble() - 0.5) * 0.2, 0.12 + rnd.nextDouble() * 0.2, (rnd.nextDouble() - 0.5) * 0.2), 40, 1.2F, DUST, 0.5F);
                    }
                }
                if (t == b.dune + 24) {
                    sfx("cataclysm:remnant_charge_prepare", titan, 5F, 0.6F);
                    flat("cataclysm:remnant_charge_roar", 0.8F, 0.55F);
                }
            } else if (t < b.pyramid) {
                if (t == roarAt()) {
                    flat("cataclysm:remnant_roar", 1.8F, 0.5F);
                    sfx("cataclysm:remnant_roar", titan, 6F, 0.45F);
                    CineFx.flash(0xFFE2A0, 0.5F, 0.07F);
                }
                CineFx.shake(c.anchor, 90, 0.9F, 3);
                // its sandstorm roar: a wall of sand coming out of the jaws toward you
                Vec3 mouth = titan.add(c.front.scale(1.2 * G)).add(0, 0.7 * h(c) * G, 0);
                for (int i = 0; i < 9; i++) {
                    Vec3 v = c.front.scale(1.0 + rnd.nextDouble() * 0.8).add(c.right.scale((rnd.nextDouble() - 0.5) * 0.7)).add(0, (rnd.nextDouble() - 0.5) * 0.5, 0);
                    mote(mouth.add((rnd.nextDouble() - 0.5) * 3, (rnd.nextDouble() - 0.5) * 3, 0), v, 38, 0.9F + rnd.nextFloat(), DUST, 0.5F);
                }
            }
        }
        if (t >= b.pyramid && t < b.rite) {
            // each layer lands: a thud through the ground
            double perLayer = (b.rite - 8 - b.pyramid) / (double) pyramidLayers();
            for (int i = 0; i < pyramidLayers(); i++) {
                if (t == b.pyramid + (int) (perLayer * (i + 0.7))) {
                    sfx("minecraft:block.stone.place", floor, 3F, 0.4F + 0.05F * i);
                    sfx("minecraft:block.sand.break", floor, 3F, 0.5F);
                    CineFx.shake(c.anchor, 60, 0.45F, 6);
                    double half = layerHalf(c, i);
                    for (int j = 0; j < 6; j++) {
                        double a = rnd.nextDouble() * Math.PI * 2;
                        sand(floor.add(Math.cos(a) * half, i * layerH(c) + 0.2, Math.sin(a) * half), new Vec3(Math.cos(a) * 0.12, 0.1, Math.sin(a) * 0.12));
                    }
                }
            }
            if (t == b.pyramid + 24) flat("minecraft:entity.husk.ambient", 0.6F, 0.4F);
        }
        if (t >= b.pyramid + 18 && t < b.bone) {
            // the cult's chant: no words, the drum and the bone mobs' own voices
            int beat = t >= b.rite ? 10 : 20;
            if (t % beat == 0) sfx("minecraft:block.note_block.basedrum", floor, 2.4F, 0.5F);
            if (t % (beat * 2) == beat) sfx("minecraft:block.note_block.basedrum", floor, 2.0F, 0.7F);
            if (t % 34 == 0) sfx("cataclysm:wadjet_ambient", onRing(c, rnd.nextInt(CULT), 1.0), 2F, 0.4F + 0.2F * rnd.nextFloat());
            if (t % 50 == 8) sfx("minecraft:entity.husk.ambient", onRing(c, rnd.nextInt(CULT), 1.0), 2F, 0.4F);
        }
        if (t == b.rite) {
            flat("minecraft:block.beacon.power_select", 1F, 0.5F);
            CineFx.flash(GOLD, 0.3F, 0.06F);
        }
        if (t >= b.rite && t < b.bone) {
            // the cords draw taut: gold running along them toward the cult
            if (t % 2 == 0) {
                int i = rnd.nextInt(CULT);
                Vec3 to = onRing(c, i, 1.0).add(0, 1.1, 0);
                Ember.converge(ctr, to, "minecraft:generic_" + rnd.nextInt(8), 16, 0.16F, GOLD, 0.85F);
            }
            if (t % 20 == 0) sfx("cataclysm:remnant_breathing", ctr, 3F, 0.4F);
        }
        if (t >= b.bone && t < b.glass) {
            if (t == b.bone) {
                flat("cataclysm:remnant_roar", 0.9F, 0.4F);
                CineFx.flash(0xFF6A30, 0.35F, 0.1F);
                CineFx.shake(c.anchor, 60, 1.0F, 16);
                sfx("minecraft:entity.generic.explode", floor, 2.4F, 0.4F);
            }
            for (int i = 0; i < CULT; i++) {
                int at = crumbleAt(i);
                if (t == at) {
                    sfx("minecraft:block.sand.break", onRing(c, i, 1.0), 2.4F, 0.4F);
                    sfx("minecraft:entity.skeleton.ambient", onRing(c, i, 1.0), 2.0F, 0.45F);
                }
                if (t >= at && t < at + 16) {
                    Vec3 p = onRing(c, i, 1.0);
                    for (int j = 0; j < 5; j++) sand(p.add((rnd.nextDouble() - 0.5) * 0.9, rnd.nextDouble() * 2.2, (rnd.nextDouble() - 0.5) * 0.9), new Vec3(0, -0.02, 0));
                    if (t == at + 15) sfx("minecraft:entity.skeleton.step", p, 2.0F, 0.5F);
                }
            }
        }
    }

    private int crumbleAt(int i) {
        return b.bone + 4 + i * 2;
    }

    /** A heartbeat through the stone: a ring out along the floor, the sand on the dais jumping, a thud you feel; stronger each time. */
    private void heartbeat(SceneCtx c, int t, int i, RandomSource rnd, Vec3 ctr, Vec3 floor, double S, double H) {
        float k = Mth.clamp((t - b.seat) / (float) (b.power - b.seat), 0F, 1F);
        sfx("minecraft:entity.warden.heartbeat", ctr, 4F, 0.55F + 0.35F * k);
        sfx("cataclysm:remnant_breathing", ctr, 2F, 0.4F + 0.2F * k);
        CineFx.shake(c.anchor, 60, 0.25F + 0.9F * k, 8);
        CataFx.ring(floor.add(0, 0.12, 0), 0, 90, (float) (0.5 * S), 24, SAND, 0.35F + 0.4F * k, false, 1);
        int n = 8 + (int) (30 * k);
        for (int j = 0; j < n; j++) {
            double a = rnd.nextDouble() * Math.PI * 2, r = (0.2 + rnd.nextDouble() * 1.2) * S;
            sand(floor.add(Math.cos(a) * r, 0.15, Math.sin(a) * r), new Vec3(0, 0.1 + rnd.nextDouble() * 0.15 * (1 + k), 0));
        }
        if (k > 0.5F) CineFx.flash(GOLD, 0.12F * k, 0.2F);
    }

    /** The sand storm gathering round it: a whirlwind of dust circling up. */
    private void vortex(SceneCtx c, int t, RandomSource rnd, Vec3 floor, double S, double H) {
        float k = Mth.clamp((t - b.drain) / (float) (b.power - b.drain), 0F, 1F);
        int n = 2 + (int) (7 * k) + (t >= b.power ? 5 : 0);
        for (int i = 0; i < n; i++) {
            double a = rnd.nextDouble() * Math.PI * 2, r = (0.7 + rnd.nextDouble() * 1.2) * S;
            Vec3 p = floor.add(Math.cos(a) * r, 0.2, Math.sin(a) * r);
            Ember.spiral(p, floor.add(0, 0.2, 0), 1.3 + rnd.nextDouble(), 3 + rnd.nextDouble() * 4 * H * 0.25, "minecraft:generic_" + rnd.nextInt(8), 34 + rnd.nextInt(20),
                    0.45F, DUST, 0.55F);
        }
    }

    // ---- the hourglass

    private double remaining(int t, float partial) {
        return 1 - Mth.clamp((t + partial - b.drain) / (double) (b.power - b.drain), 0, 1);
    }

    private void hourglass(SceneCtx c, int t, RandomSource rnd, Vec3 ctr, Vec3 floor, double S, double H) {
        Vec3 g = glassCentre(c);
        double gh = glassHeight(c);
        if (t == b.glass) {
            CineFx.flash(0xFFE8B0, 0.8F, 0.06F);
            flat("minecraft:block.bell.use", 1.0F, 0.45F);
            flat("minecraft:block.amethyst_cluster.break", 1.0F, 0.5F);
            CineFx.tint(0x000000, 0F);
        }
        if (t >= b.drain) {
            double rem = remaining(t, 0), k = 1 - rem;
            // the stream through the neck, and the grains falling
            if (t % 2 == 0) mote(g.add((rnd.nextDouble() - 0.5) * 0.1, gh * 0.5, (rnd.nextDouble() - 0.5) * 0.1), new Vec3(0, -0.18, 0), 14, 0.1F, SAND, 0.9F);
            if (t % 5 == 0) sfx("minecraft:block.sand.step", g, 1.4F, 0.4F);
            // the room's sand rains upward into the Titan
            int n = 2 + (int) (6 * k);
            for (int i = 0; i < n; i++) {
                double a = rnd.nextDouble() * Math.PI * 2, r = (0.6 + rnd.nextDouble() * 1.8) * S;
                Vec3 p = floor.add(Math.cos(a) * r, 0.2 + rnd.nextDouble() * 0.5, Math.sin(a) * r);
                Ember.converge(p, ctr.add((rnd.nextDouble() - 0.5) * 0.6 * S, 0, (rnd.nextDouble() - 0.5) * 0.6 * S), "minecraft:generic_" + rnd.nextInt(8), 22 + rnd.nextInt(10), 0.2F, SAND, 0.8F);
            }
            // a deeper note as it runs out
            if (t % Math.max(6, 22 - (int) (16 * k)) == 0) sfx("minecraft:block.note_block.didgeridoo", ctr, 2.6F, 0.5F + 0.4F * (float) k);
            if (t % 3 == 0) CineFx.shake(c.anchor, 60, 0.15F + 0.8F * (float) k, 5);
            if (t % 6 == 0) {
                // the stone coming down
                Vec3 p = floor.add((rnd.nextDouble() - 0.5) * 3 * S, H * 1.6, (rnd.nextDouble() - 0.5) * 3 * S);
                CataFx.shardsAt(Blocks.SANDSTONE.defaultBlockState(), p, new Vec3(0, -0.2, 0));
                sfx("minecraft:block.stone.break", p, 1.6F, 0.5F);
            }
            if (t == b.drain + 12) flat("cataclysm:remnant_charge_prepare", 0.9F, 0.55F);
            if (t == b.drain + 36) flat("cataclysm:remnant_idle", 1.0F, 0.45F);
            float pulse = 0.5F + 0.5F * Mth.sin(t * (0.3F + 0.5F * (float) k));
            CineFx.tint(0xFFC060, 0.04F + 0.14F * pulse * (float) k);
        }
        if (t == b.power - 22) flat("cataclysm:remnant_charge_roar", 0.7F, 0.6F);
    }

    // ---- the waking

    private void power(SceneCtx c, int t, RandomSource rnd, Vec3 ctr, Vec3 floor, double S, double H) {
        if (t == b.power) {
            CineFx.flash(0xFFEBB8, 1.0F, 0.04F);
            CineFx.shake(c.anchor, 80, 1.8F, 46);
            CataFx.shockwave(floor.add(0, 0.5, 0));
            for (int i = 0; i < 3; i++) CataFx.ring(floor.add(0, 0.15 + i * 0.05, 0), 0, 90, (float) (0.8 * S + i * 0.5 * S), 26 + i * 8, i == 0 ? 0xFFF0C8 : SAND, 0.8F, false, 1);
            flat("minecraft:entity.generic.explode", 1.2F, 0.45F);
            flat("cataclysm:remnant_shockwave", 1.3F, 0.5F);
            flat("minecraft:block.beacon.power_select", 1.0F, 0.4F);
            // the glass breaks
            Vec3 g = glassCentre(c);
            CataFx.shards(Blocks.GLASS.defaultBlockState(), g, 40, 0.5, rnd);
            sfx("minecraft:block.glass.break", g, 3.4F, 0.6F);
            sfx("minecraft:block.amethyst_cluster.break", g, 3.4F, 0.4F);
            // and the sand storm out of the sleeper
            for (int i = 0; i < 90; i++) {
                double a = rnd.nextDouble() * Math.PI * 2, sp = 0.3 + rnd.nextDouble() * 0.9;
                mote(ctr, new Vec3(Math.cos(a) * sp, 0.05 + rnd.nextDouble() * 0.5, Math.sin(a) * sp), 50, 0.5F, DUST, 0.7F);
            }
            for (int i = 0; i < 40; i++) {
                double a = rnd.nextDouble() * Math.PI * 2, sp = 0.2 + rnd.nextDouble() * 0.5;
                sand(ctr.add(0, rnd.nextDouble() * H * 0.4, 0), new Vec3(Math.cos(a) * sp, 0.2 + rnd.nextDouble() * 0.5, Math.sin(a) * sp));
            }
        }
        if (t > b.power && t < b.release) {
            // sand sliding from it as it rises
            if (t % 2 == 0) {
                Vec3 p = ctr.add((rnd.nextDouble() - 0.5) * W(c), (rnd.nextDouble() - 0.2) * H * 0.7, (rnd.nextDouble() - 0.5) * W(c));
                sand(p, new Vec3((rnd.nextDouble() - 0.5) * 0.1, -0.05, (rnd.nextDouble() - 0.5) * 0.1));
            }
            if (t % 12 == 0) mote(floor.add((rnd.nextDouble() - 0.5) * 2 * S, 0.3, (rnd.nextDouble() - 0.5) * 2 * S), new Vec3(rnd.nextDouble() * 0.3, 0.08, rnd.nextDouble() * 0.3), 60, 0.55F, DUST, 0.5F);
        }
        if (t == b.power + 14) {
            flat("cataclysm:remnant_roar", 1.4F, 0.65F);
            CataFx.roar(head(c), SAND, 0.5F, 1F, 0.6F, 4F, 24);
        }
        if (t == b.power + 34) CineFx.shake(c.anchor, 70, 1.0F, 20);
        if (t == b.title) {
            CineHud.title(new CineHud.Title(Component.translatable("cine.groidcinematics.remnant.title"),
                    Component.translatable("cine.groidcinematics.remnant.sub"), 0xFFE9B8, 0xE0A040, 14, 58, 24, 3.6F));
            flat("minecraft:block.bell.resonate", 0.7F, 0.4F);
        }
        if (t < b.title) CineFx.tint(0xFFC060, 0.1F * (1F - (t - b.power) / (float) (b.title - b.power)));
    }

    // ------------------------------------------------------------------ the world, drawn in light

    @Override
    public void render(SceneCtx c, PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, float partial) {
        float time = c.time(partial) + skip;
        int t = (int) time;
        Vec3 floor = base(c), ctr = body(c);
        double S = s(c), H = h(c);
        VertexConsumer vc = buffers.getBuffer(CineRenderTypes.glow());
        if (time >= b.seat && time < b.release + 20) glyphs(c, ps, vc, cam, time, floor, S);
        if (time >= b.rite && time < b.bone + 20) cords(c, ps, vc, cam, time, ctr, t);
        if (time >= b.pyramid - 2 && time < b.glass - 6) pyramid(c, ps, vc, cam, time, floor);
        if (time >= b.dune - 2 && time < b.pyramid - 2) sun(c, ps, buffers, cam, time, floor, S);
        if (time >= b.glass && time < b.power + 2) hourglassGlass(c, ps, vc, cam, time);
        if (time >= b.drain - 6 && time < b.release + 4) cracks(c, ps, vc, cam, time, floor, S);
        if (time >= b.power && time < b.power + 90) beams(c, ps, vc, cam, time, floor, S);
        buffers.endBatch(CineRenderTypes.glow());
        if (time >= b.dune && time < b.glass - 6) spectres(c, ps, buffers, cam, time, partial, floor, S, H);
        if (time >= b.drain + 14 && time < b.release + 10) eyes(c, ps, buffers, cam, time);
        if (time >= b.offer && time < b.power + 4) necklace(c, ps, buffers, cam, time);
        if (time >= b.drain - 10 && time < b.release + 10) debris(c, ps, buffers, cam, time, floor, S, H);
    }

    /** The ring of desert glyphs on the floor, lit by the necklace. */
    private void glyphs(SceneCtx c, PoseStack ps, VertexConsumer vc, Vec3 cam, float time, Vec3 floor, double S) {
        float k = smoothF((time - b.seat) / 22F);
        float out = 1F - smoothF((time - b.release) / 18F);
        float inMem = time >= b.dune && time < b.glass ? 0.25F : 1F;
        float rush = time >= b.drain ? 1F + 1.4F * smoothF((time - b.drain) / (float) (b.power - b.drain)) : 1F;
        float a = k * out * inMem * rush * (1F + 0.9F * pulse(time));
        if (a < 0.02F) return;
        Vec3 o = floor.add(0, 0.09, 0);
        int gold = Draw.argb(0.55F * a, 1F, 0.78F, 0.32F), edge = Draw.argb(0.0F, 1F, 0.6F, 0.2F), hot = Draw.argb(0.9F * a, 1F, 0.9F, 0.6F);
        double R = 1.5 * S;
        Draw.ring(vc, ps, cam, o, R - 0.1, R + 0.1, 64, gold, gold);
        Draw.ring(vc, ps, cam, o, R * 0.62 - 0.07, R * 0.62 + 0.07, 56, gold, gold);
        Draw.ring(vc, ps, cam, o, R * 1.12 - 0.05, R * 1.12 + 0.05, 64, hot, hot);
        // glyph blocks round the outer rings, turning against each other: ticks, eyes (diamonds), stepped marks
        float spin = time * 0.012F * (1F + 0.8F * (rush - 1F));
        for (int i = 0; i < 24; i++) {
            double ang = Math.PI * 2 * i / 24 + spin;
            Vec3 p = o.add(Math.cos(ang) * R * 0.86, 0, Math.sin(ang) * R * 0.86);
            Vec3 rad = new Vec3(Math.cos(ang), 0, Math.sin(ang)), tan = new Vec3(-Math.sin(ang), 0, Math.cos(ang));
            double sz = 0.22 + 0.04 * (i % 3);
            switch (i % 3) {
                case 0 -> diamond(vc, ps, cam, p, rad, tan, sz, hot);
                case 1 -> Draw.strip(vc, ps, cam, p.add(rad.scale(-sz * 1.5)), p.add(rad.scale(sz * 1.5)), 0.1, hot, edge);
                default -> {
                    Draw.strip(vc, ps, cam, p.add(tan.scale(-sz)), p.add(tan.scale(sz)), 0.1, hot, edge);
                    Draw.strip(vc, ps, cam, p.add(rad.scale(sz)).add(tan.scale(-sz)), p.add(rad.scale(sz)).add(tan.scale(sz)), 0.08, gold, edge);
                }
            }
        }
        for (int i = 0; i < 12; i++) {
            double ang = -Math.PI * 2 * i / 12 - spin * 1.5;
            Vec3 p = o.add(Math.cos(ang) * R * 0.62, 0, Math.sin(ang) * R * 0.62);
            Vec3 rad = new Vec3(Math.cos(ang), 0, Math.sin(ang));
            Draw.strip(vc, ps, cam, p.add(rad.scale(0.4)), p.add(rad.scale(-0.4)), 0.14, gold, edge);
        }
        // the eye of the desert at its heart: a long almond with a disc
        Vec3 f = tf(c), r = tr(c);
        double ew = 0.55 * S, eh = 0.2 * S;
        Vec3 c0 = o.add(0, 0.01, 0);
        Vec3 left = c0.add(f.scale(-ew)), right = c0.add(f.scale(ew));
        for (int i = 0; i < 16; i++) {
            double u0 = i / 16.0 * 2 - 1, u1 = (i + 1) / 16.0 * 2 - 1;
            double y0 = eh * (1 - u0 * u0), y1 = eh * (1 - u1 * u1);
            Vec3 a0 = c0.add(f.scale(u0 * ew)).add(r.scale(y0)), a1 = c0.add(f.scale(u1 * ew)).add(r.scale(y1));
            Vec3 b0 = c0.add(f.scale(u0 * ew)).add(r.scale(-y0)), b1 = c0.add(f.scale(u1 * ew)).add(r.scale(-y1));
            Draw.strip(vc, ps, cam, a0, a1, 0.1, hot, edge);
            Draw.strip(vc, ps, cam, b0, b1, 0.1, hot, edge);
        }
        Draw.ring(vc, ps, cam, c0, 0.0, 0.16 * S, 20, hot, gold);
    }

    private static void diamond(VertexConsumer vc, PoseStack ps, Vec3 cam, Vec3 p, Vec3 rad, Vec3 tan, double sz, int col) {
        Vec3 a = p.add(rad.scale(sz)), b2 = p.add(tan.scale(sz * 0.6)), c2 = p.add(rad.scale(-sz)), d = p.add(tan.scale(-sz * 0.6));
        Draw.quad(vc, ps, cam, a, b2, c2, d, col, col, col, col);
    }

    /** Cords of light from the Titan to each of the cult. */
    private void cords(SceneCtx c, PoseStack ps, VertexConsumer vc, Vec3 cam, float time, Vec3 ctr, int t) {
        float in = smoothF((time - b.rite) / 14F), out = 1F - smoothF((time - b.bone - 6) / 12F);
        float a = in * out;
        if (a < 0.02F) return;
        for (int i = 0; i < CULT; i++) {
            int snap = crumbleAt(i) - 2;
            if (time > snap) continue;
            Vec3 p = onRing(c, i, 1.0).add(0, 1.1, 0);
            // a cord sags toward the floor and draws taut as the rite goes on
            float taut = smoothF((time - b.rite) / 40F);
            Vec3 prev = ctr;
            int n = 8;
            for (int j = 1; j <= n; j++) {
                double u = j / (double) n;
                Vec3 q = ctr.lerp(p, u).add(0, Math.sin(u * Math.PI) * (1.2 - 0.9 * taut) * s(c) * 0.25 + Math.sin(u * 9 + time * 0.3 + i) * 0.05 * (1 - taut), 0);
                float pulse = 0.65F + 0.35F * Mth.sin(time * 0.4F - (float) u * 6F + i);
                int core = Draw.argb(0.7F * a * pulse, 1F, 0.82F, 0.4F), edge = Draw.argb(0F, 1F, 0.6F, 0.2F);
                Draw.strip(vc, ps, cam, prev, q, 0.1, core, edge);
                Draw.strip(vc, ps, cam, prev.add(0, 0.02, 0), q.add(0, 0.02, 0), 0.05, core, edge);
                prev = q;
            }
        }
    }

    /** The pyramid, a stepped hull of light round the Titan, rising layer by layer. */
    private void pyramid(SceneCtx c, PoseStack ps, VertexConsumer vc, Vec3 cam, float time, Vec3 floor) {
        double built = built((int) time, time - (int) time);
        float out = 1F - smoothF((time - (b.glass - 22)) / 14F);
        if (out < 0.02F) return;
        double lh = layerH(c);
        for (int i = 0; i < pyramidLayers(); i++) {
            double k = Mth.clamp(built - i, 0, 1);
            if (k <= 0) continue;
            double e = smooth(k);
            double half = layerHalf(c, i);
            // it comes down onto its place from above, flaring bright as it lands
            double y = floor.y + i * lh + (1 - e) * 6;
            float flare = (float) Math.max(0, 1 - Math.abs(k - 0.95) * 8) * 0.8F;
            float a = (0.1F + flare) * out * (float) Math.min(1, k * 3);
            int face = Draw.argb(a, 0.95F, 0.72F, 0.32F), line = Draw.argb(Math.min(1F, 0.55F * out + flare), 1F, 0.84F, 0.45F);
            Vec3 c0 = new Vec3(floor.x, y, floor.z);
            Vec3 f = new Vec3(1, 0, 0), r = new Vec3(0, 0, 1);
            Vec3[] lo = {c0.add(-half, 0, -half), c0.add(half, 0, -half), c0.add(half, 0, half), c0.add(-half, 0, half)};
            double half2 = i + 1 < pyramidLayers() ? layerHalf(c, i + 1) : 0.0;
            Vec3[] hi = {c0.add(-half2, lh, -half2), c0.add(half2, lh, -half2), c0.add(half2, lh, half2), c0.add(-half2, lh, half2)};
            for (int j = 0; j < 4; j++) {
                int n = (j + 1) % 4;
                Draw.quad(vc, ps, cam, lo[j], lo[n], hi[n], hi[j], face, face, face, face);
                Draw.strip(vc, ps, cam, lo[j], lo[n], 0.12, line, Draw.argb(0F, 1F, 0.7F, 0.3F));
            }
        }
    }

    /** A white sun low behind the dune-walker. */
    private void sun(SceneCtx c, PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, float time, Vec3 floor, double S) {
        float a = smoothF((time - b.dune + 2) / 10F) * (1F - smoothF((time - b.pyramid + 4) / 10F));
        if (a < 0.02F) return;
        Vec3 p = floor.add(c.front.scale(-62)).add(c.right.scale(22)).add(0, 34, 0);
        var type = CineRenderTypes.additive(GLOW);
        VertexConsumer g = buffers.getBuffer(type);
        Draw.billboard(g, ps, cam, p, 30F, 0F, Draw.argb(0.55F * a, 1F, 0.8F, 0.45F));
        Draw.billboard(g, ps, cam, p, 14F, 0F, Draw.argb(0.9F * a, 1F, 0.95F, 0.8F));
        Draw.billboard(g, ps, cam, p, 6F, 0F, Draw.argb(1F * a, 1F, 1F, 1F));
        buffers.endBatch(type);
    }

    /** The Titan walking, the cult standing at their bowls, and then the bone mobs standing in the same places. */
    private void spectres(SceneCtx c, PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, float time, float partial, Vec3 floor, double S, double H) {
        int ti = (int) time;
        // the Titan of the memory: as big as a hill, walking, charging and roaring (its own animations), then buried under its pyramid
        if (time < b.pyramid + 44) {
            Entity titan = Ghost.actor("cataclysm:ancient_remnant", "rc_titan");
            if (titan != null) {
                Vec3 p = giantPos(c, ti);
                int mode = giantAnim(ti);
                float fadeIn = smoothF((time - b.dune + 2) / 8F), fadeOut = 1F - smoothF((time - b.pyramid - 34) / 10F);
                float roar = mode == 2 ? 1.25F : 1F;
                Ghost.draw(titan, p, giantYaw(c, ti), (float) giantScale(ti), Draw.argb(0.4F * fadeIn * fadeOut * roar, 1F, 0.8F, 0.4F), ps, buffers, cam, partial, e -> {
                    e.tickCount = (int) time;
                    setAnim(e, mode, (int) time);
                    if (mode == 0 && e instanceof LivingEntity l) l.walkAnimation.update(0.9F, 1F);
                }, true, true);
            }
        }
        // the cult
        if (time >= b.pyramid + 14) {
            Entity husk = Ghost.actor("minecraft:husk", "rc_husk"), bone = Ghost.actor("minecraft:skeleton", "rc_bone");
            for (int i = 0; i < CULT; i++) {
                double arrive = b.pyramid + 14 + i * 2;
                float in = smoothF((float) ((time - arrive) / 12));
                if (in <= 0) continue;
                Vec3 p = onRing(c, i, 1.0);
                float yaw = yawTo(p, floor);
                int crumble = crumbleAt(i);
                float dying = Mth.clamp((time - crumble) / 16F, 0F, 1F);
                float bow = time >= b.rite ? 30F : 0F;
                if (husk != null && dying < 1F) {
                    float flick = 0.9F + 0.1F * Mth.sin(time * 0.5F + i);
                    Ghost.draw(husk, p, yaw, 1.25F, Draw.argb(0.3F * in * (1F - dying) * flick, 1F, 0.78F, 0.38F), ps, buffers, cam, partial, e -> {
                        e.setXRot(bow);
                        e.xRotO = bow;
                        e.tickCount = (int) time;
                    }, true);
                }
                if (bone != null && time >= crumble + 12) {
                    float rise = smoothF((time - crumble - 12) / 12F);
                    Ghost.draw(bone, p, yaw, 1.25F, Draw.argb(0.24F * rise, 0.85F, 0.95F, 0.9F), ps, buffers, cam, partial, e -> {
                        e.setXRot(0);
                        e.xRotO = 0;
                        e.tickCount = (int) time;
                    }, true);
                }
            }
            // their priests: two Wadjets at the head of the ring, once the bone is up
            Entity wadjet = Ghost.actor("cataclysm:wadjet", "rc_wadjet");
            if (wadjet != null && time >= b.bone + 24) {
                float rise = smoothF((time - b.bone - 24) / 14F);
                for (int j = -1; j <= 1; j += 2) {
                    Vec3 p = floor.add(c.front.scale(1.9 * S)).add(c.right.scale(j * 0.9 * S));
                    Ghost.draw(wadjet, p, yawTo(p, floor), 1.4F, Draw.argb(0.22F * rise, 0.85F, 0.95F, 0.9F), ps, buffers, cam, partial, e -> e.tickCount = (int) time, true);
                }
            }
        }
        buffers.endBatch(CineRenderTypes.glow());
    }

    /** Cracks running out of it across the floor, glowing from inside, longer as the sand drains. */
    private void cracks(SceneCtx c, PoseStack ps, VertexConsumer vc, Vec3 cam, float time, Vec3 floor, double S) {
        float k = smoothF((time - b.drain + 6) / (float) (b.power - b.drain + 6));
        float out = 1F - smoothF((time - b.release) / 16F);
        float a = Math.max(k, time >= b.power ? 1F : 0F) * out;
        if (a < 0.03F) return;
        RandomSource r = RandomSource.create(c.seed + 91);
        Vec3 o = floor.add(0, 0.1, 0);
        int branches = 11;
        for (int i = 0; i < branches; i++) {
            double ang = Math.PI * 2 * i / branches + r.nextDouble() * 0.4;
            double reach = (1.2 + 1.8 * r.nextDouble()) * S * Math.min(1F, k * 1.15F + (time >= b.power ? 1F : 0F));
            Vec3 prev = o;
            int steps = 7;
            for (int j = 1; j <= steps; j++) {
                double u = j / (double) steps;
                if (u * reach > reach) break;
                ang += (r.nextDouble() - 0.5) * 0.5;
                Vec3 q = prev.add(Math.cos(ang) * reach / steps, 0, Math.sin(ang) * reach / steps);
                float fade = 1F - (float) u * 0.6F;
                int core = Draw.argb(0.95F * a * fade, 1F, 0.7F, 0.25F), edge = Draw.argb(0F, 1F, 0.45F, 0.1F);
                Draw.strip(vc, ps, cam, prev, q, 0.45 * (1 - u * 0.6), core, edge);
                prev = q;
            }
        }
    }

    /** Light coming down through the roof of the world onto it. */
    private void beams(SceneCtx c, PoseStack ps, VertexConsumer vc, Vec3 cam, float time, Vec3 floor, double S) {
        float k = smoothF((time - b.power) / 5F) * (1F - smoothF((time - b.power - 34) / 50F));
        if (k < 0.02F) return;
        double top = 44;
        for (int i = 0; i < 7; i++) {
            double ang = Math.PI * 2 * i / 6;
            Vec3 base = i == 6 ? floor : floor.add(Math.cos(ang) * 0.95 * S, 0, Math.sin(ang) * 0.95 * S);
            double r = i == 6 ? 0.9 * S * 0.5 : 0.35;
            int cb = Draw.argb(0.5F * k, 1F, 0.82F, 0.45F), ct = Draw.argb(0F, 1F, 0.7F, 0.3F);
            for (int g = 0; g < 10; g++) {
                double a0 = Math.PI * 2 * g / 10, a1 = Math.PI * 2 * (g + 1) / 10;
                Vec3 b0 = base.add(Math.cos(a0) * r, 0, Math.sin(a0) * r), b1 = base.add(Math.cos(a1) * r, 0, Math.sin(a1) * r);
                Draw.quad(vc, ps, cam, b0, b1, b1.add(0, top, 0), b0.add(0, top, 0), cb, cb, ct, ct);
            }
        }
    }

    /** Stones lifting off the floor and turning slowly round it as the sand goes. */
    private void debris(SceneCtx c, PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, float time, Vec3 floor, double S, double H) {
        float k = smoothF((time - b.drain + 10) / (float) (b.power - b.drain));
        float out = time >= b.power ? 1F + smoothF((time - b.power) / 30F) * 2F : 1F;
        float fade = 1F - smoothF((time - b.release) / 10F);
        if (fade < 0.02F) return;
        RandomSource r = RandomSource.create(c.seed + 17);
        for (int i = 0; i < 16; i++) {
            double a0 = r.nextDouble() * Math.PI * 2, rad = (0.55 + r.nextDouble() * 0.9) * S * out, sp = (0.015 + r.nextDouble() * 0.02) * (r.nextBoolean() ? 1 : -1);
            double lift = (0.15 + r.nextDouble() * 1.2) * H * k;
            float size = 0.3F + r.nextFloat() * 0.5F;
            double ang = a0 + time * sp * 3;
            Vec3 p = floor.add(Math.cos(ang) * rad, 0.3 + lift + Math.sin(time * 0.05 + i) * 0.15, Math.sin(ang) * rad);
            ps.pushPose();
            ps.translate(p.x - cam.x, p.y - cam.y, p.z - cam.z);
            ps.mulPose(com.mojang.math.Axis.YP.rotationDegrees((float) (time * (3 + i % 5) + i * 40)));
            ps.mulPose(com.mojang.math.Axis.XP.rotationDegrees((float) (time * (2 + i % 3) + i * 17)));
            ps.scale(size * fade, size * fade, size * fade);
            ps.translate(-0.5, -0.5, -0.5);
            Minecraft.getInstance().getBlockRenderer().renderSingleBlock((i % 3 == 0 ? Blocks.SMOOTH_SANDSTONE : i % 3 == 1 ? Blocks.SANDSTONE : Blocks.CHISELED_SANDSTONE).defaultBlockState(),
                    ps, buffers, 15728880, OverlayTexture.NO_OVERLAY);
            ps.popPose();
        }
        buffers.endBatch();
    }

    // ---- the hourglass, drawn as light

    private double glassRadius(double u, double rb) {
        double w = Math.abs(2 * u - 1);
        double neck = rb * 0.07;
        return neck + (rb - neck) * Math.pow(Math.sin(Math.min(1, w * 1.1) * Math.PI / 2), 0.85) * (1 - 0.22 * Math.pow(w, 5));
    }

    private void lathe(VertexConsumer vc, PoseStack ps, Vec3 cam, Vec3 base, double height, double u0, double u1, DoubleUnaryOperator radius, int steps, int segs,
                       int colA, int colB, double spin) {
        for (int s = 0; s < steps; s++) {
            double ua = u0 + (u1 - u0) * s / steps, ub = u0 + (u1 - u0) * (s + 1) / steps;
            double ra = radius.applyAsDouble(ua), rb = radius.applyAsDouble(ub);
            double ya = ua * height, yb = ub * height;
            for (int g = 0; g < segs; g++) {
                double a0 = spin + Math.PI * 2 * g / segs, a1 = spin + Math.PI * 2 * (g + 1) / segs;
                Vec3 p0 = base.add(Math.cos(a0) * ra, ya, Math.sin(a0) * ra), p1 = base.add(Math.cos(a1) * ra, ya, Math.sin(a1) * ra);
                Vec3 p2 = base.add(Math.cos(a1) * rb, yb, Math.sin(a1) * rb), p3 = base.add(Math.cos(a0) * rb, yb, Math.sin(a0) * rb);
                Draw.quad(vc, ps, cam, p0, p1, p2, p3, colA, colA, colB, colB);
            }
        }
    }

    private void hourglassGlass(SceneCtx c, PoseStack ps, VertexConsumer vc, Vec3 cam, float time) {
        float in = smoothF((time - b.glass) / 16F);
        float out = time >= b.power ? 0F : 1F;
        float a = in * out;
        if (a < 0.02F) return;
        double gh = glassHeight(c), rb = 0.42 * gh;
        Vec3 base = glassCentre(c).add(0, -gh / 2, 0);
        float shake = time >= b.drain ? (float) ((time - b.drain) / (b.power - b.drain)) : 0F;
        base = base.add(Math.sin(time * 2.3) * 0.04 * shake * gh, 0, Math.cos(time * 1.9) * 0.04 * shake * gh);
        double spin = time * 0.01;
        int glassA = Draw.argb(0.07F * a, 0.7F, 0.85F, 1F), glassB = Draw.argb(0.12F * a, 0.9F, 0.95F, 1F);
        DoubleUnaryOperator shell = u -> glassRadius(u, rb);
        lathe(vc, ps, cam, base, gh, 0, 1, shell, 16, 16, glassA, glassB, spin);
        // rim rings in gold, top and bottom, and bright lines at the neck
        for (double u : new double[]{0, 1}) {
            double r = glassRadius(u, rb) * 1.05;
            Draw.ring(vc, ps, cam, base.add(0, u * gh, 0), r - 0.05 * gh * 0.4, r + 0.05 * gh * 0.4, 32, Draw.argb(0.8F * a, 1F, 0.8F, 0.4F), Draw.argb(0.8F * a, 1F, 0.8F, 0.4F));
        }
        // the sand: the upper bulb draining, the lower filling, one stream between
        double rem = remaining((int) time, time - (int) time);
        if (time < b.drain) rem = 1;
        int sandA = Draw.argb(0.42F * a, 0.9F, 0.65F, 0.25F), sandB = Draw.argb(0.55F * a, 1F, 0.8F, 0.4F);
        double up = 0.5 + 0.48 * rem;
        lathe(vc, ps, cam, base, gh, 0.5, up, u -> glassRadius(u, rb) * 0.9, 12, 16, sandA, sandB, spin);
        // its top surface sinking toward the neck in a funnel as it runs out
        double dip = (1 - rem) * 0.15 * gh;
        Vec3 topC = base.add(0, up * gh - dip, 0);
        double tr = glassRadius(up, rb) * 0.9;
        for (int g = 0; g < 16; g++) {
            double a0 = Math.PI * 2 * g / 16, a1 = Math.PI * 2 * (g + 1) / 16;
            Draw.quad(vc, ps, cam, topC, topC.add(Math.cos(a0) * tr, dip, Math.sin(a0) * tr), topC.add(Math.cos(a1) * tr, dip, Math.sin(a1) * tr), topC, sandB, sandB, sandB, sandB);
        }
        double pile = 0.5 * (1 - rem) * 0.95;
        if (pile > 0.01) {
            // a mound: its peak under the stream
            lathe(vc, ps, cam, base, gh, 0, pile, u -> glassRadius(Math.max(u, 0.5 - 0.5 * (1 - (pile - u) / Math.max(pile, 0.01))), rb) * 0.9 * (0.45 + 0.55 * (1 - u / Math.max(pile, 0.01))), 8, 16, sandB, sandA, spin);
        }
        if (time >= b.drain - 4) {
            // the stream through the neck down to the pile
            double sx = 0.04 * gh;
            Vec3 top = base.add(0, 0.52 * gh, 0), bot = base.add(0, pile * gh + 0.02 * gh, 0);
            int core = Draw.argb(0.85F * a, 1F, 0.85F, 0.5F);
            Draw.quad(vc, ps, cam, top.add(-sx, 0, 0), top.add(sx, 0, 0), bot.add(sx, 0, 0), bot.add(-sx, 0, 0), core, core, core, core);
            Draw.quad(vc, ps, cam, top.add(0, 0, -sx), top.add(0, 0, sx), bot.add(0, 0, sx), bot.add(0, 0, -sx), core, core, core, core);
        }
    }

    // ---- the necklace, the eyes

    private void necklace(SceneCtx c, PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, float time) {
        float k = Mth.clamp((time - b.offer) / (float) (b.seat - b.offer), 0F, 1F);
        Vec3 p = k >= 1F ? neck(c) : necklaceAt(c, k);
        float pulse = time >= b.seat ? 0.55F + 0.7F * pulse(time) : 1F;
        float fade = 1F - Mth.clamp((time - b.power) / 4F, 0F, 1F);
        float grow = time >= b.drain ? 1F + 1.4F * smoothF((time - b.drain) / (float) (b.power - b.drain)) : 1F;
        var type = CineRenderTypes.additive(GLOW);
        VertexConsumer g = buffers.getBuffer(type);
        Draw.billboard(g, ps, cam, p, (0.6F + 0.6F * k) * grow, time * 0.04F, Draw.argb(0.5F * pulse * fade, 1F, 0.78F, 0.35F));
        Draw.billboard(g, ps, cam, p, (0.25F + 0.2F * k) * grow, -time * 0.07F, Draw.argb(0.85F * pulse * fade, 1F, 0.95F, 0.7F));
        buffers.endBatch(type);
        ps.pushPose();
        ps.translate(p.x - cam.x, p.y - cam.y, p.z - cam.z);
        ps.mulPose(com.mojang.math.Axis.YP.rotationDegrees(time * 7F));
        float sz = 0.9F + 0.6F * (1F - k);
        ps.scale(sz, sz, sz);
        if (fade > 0.01F) {
            Minecraft.getInstance().getItemRenderer().renderStatic(new ItemStack(ModItems.NECKLACE_OF_THE_DESERT.get()), ItemDisplayContext.FIXED, 15728880,
                    OverlayTexture.NO_OVERLAY, ps, buffers, Minecraft.getInstance().level, 0);
        }
        ps.popPose();
        buffers.endBatch();
    }

    /** Two eyes opening in the dark, orange and slit, and a haze of heat round the head. */
    private void eyes(SceneCtx c, PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, float time) {
        float k = smoothF((time - b.drain - 14) / 26F);
        float flick = time >= b.power ? 1F : 0.8F + 0.2F * Mth.sin(time * 1.3F);
        float out = 1F - smoothF((time - b.release) / 10F);
        Vec3 head = head(c);
        Vec3 r = tr(c);
        double sep = 0.12 * w(c);
        var type = CineRenderTypes.additive(GLOW);
        VertexConsumer g = buffers.getBuffer(type);
        for (int i = -1; i <= 1; i += 2) {
            Vec3 p = head.add(r.scale(i * sep)).add(0, 0.06 * h(c), 0);
            Draw.billboard(g, ps, cam, p, 0.9F * k, 0F, Draw.argb(0.55F * k * flick * out, 1F, 0.45F, 0.1F));
            Draw.billboard(g, ps, cam, p, 0.34F * k, 0F, Draw.argb(0.95F * k * flick * out, 1F, 0.85F, 0.45F));
        }
        buffers.endBatch(type);
    }

    // ------------------------------------------------------------------ HUD

    @Override
    public void hud(SceneCtx c, GuiGraphics g, int w, int h, float partial) {
        float time = c.time(partial) + skip;
        if (skip > 0) return;
        var font = Minecraft.getInstance().font;
        if (time < b.offer) inscription(g, font, w, h, time);
        caption(g, font, w, h, time, b.dune, b.pyramid, "dune");
        caption(g, font, w, h, time, b.pyramid, b.rite, "pyramid");
        caption(g, font, w, h, time, b.rite, b.bone, "rite");
        caption(g, font, w, h, time, b.bone, b.glass, "bone");
    }

    /** The Pharaoh's inscription, typed out in gold, three lines on the wall of the dark. */
    private void inscription(GuiGraphics g, net.minecraft.client.gui.Font font, int w, int h, float time) {
        float fade = Mth.clamp((time - b.card) / 14F, 0F, 1F) * (1F - Mth.clamp((time - (b.offer - 10)) / 10F, 0F, 1F));
        if (fade <= 0.01F) return;
        int a = (int) (255 * fade);
        int[] start = {b.card + 4, b.card + 36, b.card + 96};
        float cps = 1.9F;
        int y = (int) (h * 0.7F);
        String head = Component.translatable("cine.groidcinematics.remnant.inscription.head").getString();
        g.drawCenteredString(font, head, w / 2, y - 18, ((int) (a * 0.55F) << 24) | 0xA88850);
        for (int i = 0; i < 3; i++) {
            String line = Component.translatable("cine.groidcinematics.remnant.inscription." + i).getString();
            int shown = Mth.clamp((int) ((time - start[i]) * cps), 0, line.length());
            if (shown <= 0) continue;
            g.pose().pushPose();
            g.pose().translate(w / 2F, y + i * 15, 0);
            g.pose().scale(1.25F, 1.25F, 1F);
            g.drawCenteredString(font, line.substring(0, shown), 0, 0, (a << 24) | GOLD);
            g.pose().popPose();
        }
    }

    /** One short line over the memory's beat. */
    private void caption(GuiGraphics g, net.minecraft.client.gui.Font font, int w, int h, float time, int a0, int a1, String key) {
        if (time < a0 + 4 || time >= a1) return;
        float fade = Mth.clamp((time - a0 - 4) / 10F, 0F, 1F) * (1F - Mth.clamp((time - (a1 - 10)) / 8F, 0F, 1F));
        if (fade <= 0.01F) return;
        String text = Component.translatable("cine.groidcinematics.remnant.memory." + key).getString();
        int a = (int) (235 * fade);
        g.pose().pushPose();
        g.pose().translate(w / 2F, h * 0.8F, 0);
        g.pose().scale(1.4F, 1.4F, 1F);
        g.drawCenteredString(font, Component.literal(text).withStyle(net.minecraft.ChatFormatting.ITALIC), 0, 0, (a << 24) | 0xF4DDA8);
        g.pose().popPose();
    }

    // ------------------------------------------------------------------ the world's air

    @Override
    public @Nullable Fog fog(SceneCtx c, float partial) {
        float time = c.time(partial) + skip;
        float haze = (time >= b.dune - 4 && time < b.glass - 4) ? 0.92F * smoothF((time - b.dune + 4) / 16F) * (1F - smoothF((time - b.glass + 12) / 14F)) : 0F;
        float dark = 0.3F * (1F - smoothF((time - b.drain) / 40F)) * (time < b.dune ? 1F : 0F);
        float storm = 0.45F * smoothF((time - b.power) / 4F) * (1F - smoothF((time - b.power - 24) / 40F));
        float k = Math.max(haze, Math.max(dark, storm));
        if (k <= 0.01F) return null;
        if (haze >= dark && haze >= storm) return new Fog(k, 16, 0.74F, 0.55F, 0.28F);
        if (storm >= dark) return new Fog(k, 30, 0.7F, 0.52F, 0.3F);
        return new Fog(k, 44, 0.05F, 0.04F, 0.03F);
    }

    @Override
    public void end(SceneCtx c) {
        CineFx.vignette(0);
        CineFx.tint(0, 0);
        Ghost.forget();
    }
}
