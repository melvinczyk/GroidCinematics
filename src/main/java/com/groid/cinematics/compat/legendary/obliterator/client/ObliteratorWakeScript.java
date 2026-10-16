package com.groid.cinematics.compat.legendary.obliterator.client;

import com.groid.cinematics.GroidCinematics;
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
import com.groid.cinematics.compat.legendary.obliterator.ObliteratorBeats;
import com.groid.cinematics.cinema.perform.Ease;
import com.groid.cinematics.cinema.perform.Performance;
import com.groid.cinematics.cinema.perform.Pose;
import com.groid.cinematics.cinema.scene.VoiceBank;
import net.miauczel.legendary_monsters.entity.AnimatedMonster.IAnimatedBoss.TheObliterator.TheObliteratorEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.miauczel.legendary_monsters.item.ModItems;
import org.jetbrains.annotations.Nullable;

import static com.groid.cinematics.compat.legendary.obliterator.client.ObliteratorFx.GREEN;
import static com.groid.cinematics.compat.legendary.obliterator.client.ObliteratorFx.ramp;

/**
 * The Door (see {@link ObliteratorBeats.Wake}), filmed in the Space Station's own hall: a round dome sixty blocks across and twenty-one
 * high over the Teleport Machine, four arches on the compass points, a floor of green roads. The Eye Crystal (one of its own eyes) hangs over
 * the machine; the machine's beam climbs the dome and under its crown an eye opens; the hall's hounds stand up round the walls; the roads
 * light and the door opens; a lone eye drifts out of the beam, the End's creatures come and kneel while it counts them its subjects, a body is
 * built round it and rises; it dismisses the other kingdoms, roars, names itself and sentences you.
 */
public final class ObliteratorWakeScript implements CineScript, ObliteratorStage.Acting {
    static final Component NAME = Component.translatable("cine.groidcinematics.obliterator.name");
    private static final ResourceLocation GLOW = GroidCinematics.id("textures/fx/glow.png");
    /** The dome over the machine, in blocks; where the eye hangs under its crown. */
    private static final double DOME = 21, EYE_Y = 16.2;
    private static final int HOUNDS = 6, WALKERS = 12, SEERS = 5;
    private static ItemStack crystalStack;

    private final ObliteratorBeats.Wake b;
    private final boolean full;

    private final Performance perf = new Performance();

    public ObliteratorWakeScript(boolean full) {
        this.full = full;
        b = new ObliteratorBeats.Wake(full);
        perform();
    }

    // ------------------------------------------------------------------ its body

    /** The shell of eight cubes drawn open {@code k} of the way: up, down, to each side and out from the eye (model units). */
    private static Pose shell(float k, float up, float dn, float side, float front) {
        Pose p = Pose.of();
        Object[][] cubes = {{"cube_front_top_left", 1, -1, -1}, {"cube_back_top_left", 1, -1, 1}, {"cube_front_top_right", -1, -1, -1}, {"cube_back_top_right", -1, -1, 1},
                {"cune_front_down_left", 1, 1, -1}, {"cube_back_down_left", 1, 1, 1}, {"cube_front_down_right", -1, 1, -1}, {"cube_back_down_right", -1, 1, 1}};
        for (Object[] c : cubes) {
            int sx = (int) c[1], sy = (int) c[2], fz = (int) c[3];
            p.pos((String) c[0], sx * side * k, sy * (sy < 0 ? up : dn) * k, fz * front * k);
        }
        return p;
    }

    private static Pose arms(float lx, float lz, float rx, float rz, float fl, float fr) {
        return Pose.of().rot("left_arm", lx, 0, lz).rot("right_arm", rx, 0, rz).rot("forearm_left", fl, 0, 0).rot("forearm_right", fr, 0, 0);
    }

    /**
     * Its acting, in scene ticks round its own beats: it hangs slumped like a dead machine; its eye lights; the shell tears open and the arms
     * go wide as it rises to its height; it dismisses the other thrones (one hand, then a sweep of the other); spreads itself at "There is only
     * the End"; roars (its own clip); is sovereign, every plate flung open; and levels a hand at you and leans in.
     */
    private void perform() {
        int s = b.stand, ig = b.ignis, ro = b.roar, na = b.name, dm = b.doom, ti = b.title;
        Pose dormant = Pose.of().rot("body", 32, 0, 0).pos("body", 0, 10, 0).plus(arms(25, 22, 25, -22, 35, 35));
        Pose wind = Pose.of().rot("body", 4, 0, 0).pos("body", 0, 2, 0).plus(arms(8, -26, 8, 26, 10, 10)).plus(shell(0.3F, 14, 14, 12, 10));
        Pose risen = Pose.of().rot("body", -14, 0, 0).pos("body", 0, -4, 0).plus(arms(0, -62, 0, 62, -10, -10)).plus(shell(1F, 14, 14, 12, 10));
        Pose gestureL = Pose.of().rot("body", -4, -12, 0).plus(arms(-70, -25, 10, 15, -50, 0)).plus(shell(0.5F, 14, 14, 12, 10));
        Pose sweepR = Pose.of().rot("body", 0, 28, 0).rot("left_arm", 10, 0, -30).rot("right_arm", -25, -75, 62).plus(shell(0.4F, 14, 14, 12, 10));
        Pose spread = Pose.of().rot("body", -20, 0, 0).pos("body", 0, -8, 0).plus(arms(-15, -92, -15, 92, -18, -18)).plus(shell(1.3F, 16, 16, 14, 12));
        Pose sovereign = Pose.of().rot("body", -26, 0, 0).pos("body", 0, -8, 0).plus(arms(-30, -104, -30, 104, -20, -20)).plus(shell(1.5F, 16, 16, 16, 14));
        Pose point = Pose.of().rot("body", 24, 0, 0).pos("body", 0, 0, -6).rot("right_arm", -100, 0, 8).rot("left_arm", 25, 0, -55).plus(shell(0.3F, 14, 14, 0, 10));
        Pose rest = Pose.of();
        perf.layer()
                .at(s - 56, rest)
                .at(s - 26, dormant)
                .at(s + 14, dormant)
                .at(s + 34, Ease.IN, wind)
                .at(s + 58, Ease.SNAP, risen)
                .at(ig + 16, risen)
                // "I know of the fire king, and how the clerk chained him": one hand, turned out, as if setting it aside
                .at(ig + 44, Ease.OUT, gestureL)
                .at(ig + 66, gestureL)
                // "It does not concern me. Other thrones are nothing.": the sweep of the other arm, the whole body behind it
                .at(ig + 82, Ease.SNAP, sweepR)
                .at(ig + 118, sweepR)
                // "There is only the End.": both arms flung out, the shell open
                .at(ig + 142, Ease.OUT, spread)
                .at(ro - 6, spread)
                .at(ro + 16, Ease.SNAP, rest)
                .at(ro + 104, Ease.INOUT, rest)
                // "Sovereign of the End.": every plate thrown open
                .at(ro + 130, Ease.OUT, sovereign)
                .at(dm - 14, sovereign)
                // "Your doom approaches.": the hand levelled at you, the weight forward
                .at(dm + 4, Ease.SNAP, point)
                .at(ti + 6, point)
                .at(ti + 44, Ease.INOUT, spread);
        // the machine breathes: a slow sway, and the shell flexes with every word
        perf.procedural((t, sink) -> {
            float on = Performance.smooth((t - (s - 20)) / 30F);
            sink.rot("body", 1.6F * on * Mth.sin(t * 0.07F), 1.4F * on * Mth.sin(t * 0.043F + 1F), 1.1F * on * Mth.sin(t * 0.05F + 2F));
            sink.pos("body", 0, 0.8F * on * Mth.sin(t * 0.09F), 0);
            float v = Math.max(VoiceBank.level("obliterator", "door_ignis", t - ig), Math.max(VoiceBank.level("obliterator", "door_name", t - na), VoiceBank.level("obliterator", "door_doom", t - dm)));
            sink.pos("upper_part", 0, -4F * v, 0);
            sink.pos("lower_part", 0, 4F * v, 0);
            // a slow turn of the power ring, quickening as it takes the stage
            sink.rot("bigRing", 0, t * (1.0F + 3.0F * Performance.smooth((t - s) / 80F)), 0);
        });
    }

    /** Lays the scene's performance on the boss as it is posed (its own roar clip has the body for its length). */
    @Override
    public void act(SceneCtx c, TheObliteratorEntity e, ObliteratorPoseModel m, float time) {
        float roar = ObliteratorFx.ramp(time, b.roar - 4, b.roar + 4) * (1F - ObliteratorFx.ramp(time, b.roar + 88, b.roar + 104));
        float w = 1F - 0.9F * roar;
        perf.apply(time, new Performance.Sink() {
            @Override
            public void rot(String bone, float x, float y, float z) {
                m.rot(bone, x * w, y * w, z * w);
            }

            @Override
            public void pos(String bone, float x, float y, float z) {
                m.pos(bone, x * w, y * w, z * w);
            }

            @Override
            public void clip(net.minecraft.client.animation.AnimationDefinition def, float seconds, float weight) {
                m.clip(def, seconds, weight);
            }
        });
    }

    // ------------------------------------------------------------------ the stage

    /** A point round the machine: {@code deg} off the scene's front, {@code r} out, {@code h} up from the floor. */
    private static Vec3 around(SceneCtx c, double deg, double r, double h) {
        return c.anchor.add(c.front.yRot((float) Math.toRadians(deg)).scale(r)).add(0, h, 0);
    }

    /** The boss's centre at scene tick {@code t}: its feet on the machine, lifted. */
    private Vec3 core(SceneCtx c, int t) {
        return c.anchor.add(0, 1 + b.lift(t) + 2.5, 0);
    }

    private static Vec3 houndAt(Vec3 a, int k) {
        double ang = Math.toRadians(30 + 60 * k + 7 * Math.sin(k * 3.1)), r = 20 + 2.6 * Math.sin(k * 2.3 + 1);
        return a.add(Math.cos(ang) * r, 0, Math.sin(ang) * r);
    }

    private static Vec3 walkerAt(Vec3 a, int k) {
        double ang = Math.toRadians(11 + 30 * k + 6 * Math.sin(k * 5.7)), r = 12 + 3.2 * (0.5 + 0.5 * Math.sin(k * 4.4));
        return a.add(Math.cos(ang) * r, 0, Math.sin(ang) * r);
    }

    private static Vec3 seerAt(Vec3 a, int k, float time) {
        double ang = Math.toRadians(72 * k) + time * 0.012 * (k % 2 == 0 ? 1 : -1), r = 9 + 4.5 * (0.5 + 0.5 * Math.sin(k * 2.9));
        return a.add(Math.cos(ang) * r, 7 + 5 * (0.5 + 0.5 * Math.sin(k * 1.7 + time * 0.03)), Math.sin(ang) * r);
    }

    private static Shot cam(Vec3 eye, Vec3 look, double fov, boolean cut) {
        return cam(eye, look, fov, 0, cut);
    }

    private static Shot cam(Vec3 eye, Vec3 look, double fov, double roll, boolean cut) {
        return new Shot(eye, look, (float) fov, (float) roll, cut).asFree();
    }

    private static double ease(double k) {
        return ObliteratorFx.smooth(k);
    }

    // ------------------------------------------------------------------ the camera

    @Override
    public @Nullable Shot shot(SceneCtx c) {
        int t = c.t();
        Vec3 a = c.anchor;
        if (full) {
            if (t < b.beam) {
                // the crystal over the machine, close: a slow push, the hall dark round it
                double k = t / (double) b.beam;
                return cam(around(c, -28 + 14 * k, Mth.lerp(k, 3.8, 2.7), Mth.lerp(k, 2.5, 1.9)), a.add(0, 1.9, 0), Mth.lerp(k, 42, 30), t <= 0);
            }
            if (t < b.eye + 58) {
                // from the floor up the beam: the crystal goes up it, and the hall's roof is a long way off
                double k = ease((t - b.beam) / (double) (b.eye + 58 - b.beam));
                return cam(around(c, 10 - 20 * k, Mth.lerp(k, 2.0, 7.5), Mth.lerp(k, 0.25, 0.7)), a.add(0, Mth.lerp(k, 9, 14.5), 0), Mth.lerp(k, 80, 60), t == b.beam);
            }
            if (t < b.hounds) {
                // the eye over the hall, seen from across it: it opens, it looks down
                double k = (t - (b.eye + 58)) / (double) (b.hounds - b.eye - 58);
                return cam(around(c, Mth.lerp(k, 70, 20), 16, 1.4), a.add(0, Mth.lerp(k, 14.5, 12), 0), Mth.lerp(k, 56, 46), t == b.eye + 58);
            }
            if (t < b.gate + 54) {
                // the hall seen whole from high behind the machine, the hounds standing up in a ring round it
                double k = ease((t - b.hounds) / (double) (b.gate + 54 - b.hounds));
                return cam(around(c, Mth.lerp(k, 160, 215), Mth.lerp(k, 22, 19), Mth.lerp(k, 3.5, 8.5)), a.add(0, 2.2, 0), 66, t == b.hounds);
            }
            if (t < b.door) {
                // a hound close, low, its head coming up
                double k = (t - (b.gate + 54)) / (double) (b.door - b.gate - 54);
                Vec3 h = houndAt(a, 2), to = a.subtract(h).multiply(1, 0, 1).normalize(), side = new Vec3(-to.z, 0, to.x);
                return cam(h.add(to.scale(Mth.lerp(k, 5.6, 4.2))).add(side.scale(2.4)).add(0, 0.8, 0), h.add(0, Mth.lerp(k, 3.2, 4.2), 0), 56, t == b.gate + 54);
            }
            if (t < b.spawn) {
                // the door: the machine from the floor, the roads running out from it
                double k = (t - b.door) / (double) (b.spawn - b.door);
                return cam(around(c, Mth.lerp(k, -14, 6), Mth.lerp(k, 12.5, 8.5), Mth.lerp(k, 0.5, 1.1)), a.add(0, Mth.lerp(k, 2.2, 4.8), 0), Mth.lerp(k, 68, 58), t == b.door);
            }
        }
        Vec3 core = core(c, t);
        if (t < b.build) {
            // its eye alone, out of the beam: macro, circling
            double k = (t - b.spawn) / (double) (b.build - b.spawn);
            return cam(core.add(c.front.yRot((float) Math.toRadians(Mth.lerp(k, 28, -18))).scale(Mth.lerp(k, 8.4, 8.0))).add(0, 0.3, 0), core, Mth.lerp(k, 38, 44), t == b.spawn);
        }
        if (t < b.spawn + 132) {
            // pulled back and craned up as the body is built round it
            double k = ease((t - b.build) / (double) (b.spawn + 132 - b.build));
            return cam(core.add(c.front.yRot((float) Math.toRadians(Mth.lerp(k, -18, -72))).scale(Mth.lerp(k, 8, 15))).add(0, Mth.lerp(k, 0.3, 5.5) - 2.2, 0), core.add(0, 0.4, 0), Mth.lerp(k, 44, 58), false);
        }
        if (t < b.stand + 14) {
            // it hangs dormant: slumped like a dead machine, the lens low and close, creeping round it, waiting for something to move
            double k = (t - (b.spawn + 132)) / (double) (b.stand + 14 - b.spawn - 132);
            return cam(core.add(c.front.yRot((float) Math.toRadians(Mth.lerp(k, -72, -38))).scale(Mth.lerp(k, 15, 10.5))).add(0, Mth.lerp(k, 3.0, 0.6), 0), core.add(0, Mth.lerp(k, 0.5, 0.0), 0), Mth.lerp(k, 56, 46), false);
        }
        if (t < b.stand + 58) {
            // it wakes: the eye lights, the lens is thrown back and craned up as the shell tears open and the arms go wide
            double k = ease((t - b.stand - 14) / 44.0);
            return cam(core.add(c.front.yRot((float) Math.toRadians(Mth.lerp(k, -38, -66))).scale(Mth.lerp(k, 10.5, 15.5))).add(0, Mth.lerp(k, 0.6, -1.0), 0), core.add(0, Mth.lerp(k, 0.0, 0.9), 0), Mth.lerp(k, 46, 66), 3.0 * Math.sin(k * 5) * (1 - k), t == b.stand + 14);
        }
        if (t < b.ignis + 62) {
            // low and wide, looking up at the tyrant, with its power-ring turning behind it
            double k = ease((t - b.stand - 58) / (double) (b.ignis + 62 - b.stand - 58));
            return cam(core.add(c.front.yRot((float) Math.toRadians(Mth.lerp(k, -66, -18))).scale(Mth.lerp(k, 15.5, 10.5))).add(0, Mth.lerp(k, -1.0, -3.6), 0), core.add(0, 0.6, 0), Mth.lerp(k, 66, 56), 0, false);
        }
        if (t < b.ignis + 124) {
            // "other thrones are nothing": from the side, the lens sweeping with the arm that dismisses them
            double k = (t - b.ignis - 62) / 62.0;
            return cam(core.add(c.front.yRot((float) Math.toRadians(Mth.lerp(k, 52, 84))).scale(Mth.lerp(k, 9.5, 11))).add(0, Mth.lerp(k, -0.6, 1.2), 0), core.add(0, 0.4, 0), Mth.lerp(k, 56, 52), -2.0 * k, t == b.ignis + 62);
        }
        if (t < b.roar - 4) {
            // "There is only the End.": the lens falls in on its eye, the shell opening round it
            double k = ease((t - b.ignis - 124) / (double) (b.roar - 4 - b.ignis - 124));
            return cam(core.add(c.front.yRot((float) Math.toRadians(Mth.lerp(k, 14, 0))).scale(Mth.lerp(k, 10.5, 4.6))).add(0, Mth.lerp(k, -0.6, 0.2), 0), core.add(0, Mth.lerp(k, 0.4, 0.1), 0), Mth.lerp(k, 56, 32), 0, t == b.ignis + 124);
        }
        if (t < b.name + 10) {
            // the roar: in low and fast
            double k = ease((t - (b.roar - 4)) / (double) (b.name + 10 - b.roar + 4));
            return cam(core.add(c.front.yRot((float) Math.toRadians(Mth.lerp(k, 38, 6))).scale(Mth.lerp(k, 10.5, 6.2))).add(0, Mth.lerp(k, 0.8, -1.6), 0), core.add(0, Mth.lerp(k, 0.5, 1.3), 0), Mth.lerp(k, 56, 44), t == b.roar - 4);
        }
        if (t < b.doom - 6) {
            // "I am the Obliterator. Sovereign of the End.": wide and low from the front, the whole of it spread against the dome; a slow, heavy push
            double k = (t - b.name - 10) / (double) (b.doom - 6 - b.name - 10);
            return cam(core.add(c.front.yRot((float) Math.toRadians(Mth.lerp(k, -34, -8))).scale(Mth.lerp(k, 13.5, 9))).add(0, Mth.lerp(k, -3.4, -2.6), 0), core.add(0, Mth.lerp(k, 0.9, 0.7), 0), Mth.lerp(k, 70, 56), 1.5 * (1 - k), t == b.name + 10);
        }
        if (t < b.title) {
            // "Your doom approaches.": from where you stand, looking up at it, and it comes down at you, the hand levelled; the lens closing as it leans in
            double k = (t - (b.doom - 6)) / (double) (b.title - b.doom + 6);
            var p = Minecraft.getInstance().player;
            Vec3 eye = p != null ? p.getEyePosition() : around(c, 0, 9, 1.6);
            return cam(eye, core.add(0, Mth.lerp(ease(k), 0.1, 0.9), 0), Mth.lerp(ease(k), 70, 46), 1.2 * Math.sin(t * 0.7) * k, t == b.doom - 6);
        }
        double k = ease((t - b.title) / (double) (b.end - b.title));
        return cam(core.add(c.front.yRot((float) Math.toRadians(Mth.lerp(k, -22, 22))).scale(Mth.lerp(k, 9, 25))).add(0, Mth.lerp(k, -0.8, 12), 0), core.add(0, Mth.lerp(k, -0.5, -2.2), 0), Mth.lerp(k, 56, 64), t == b.title);
    }

    // ------------------------------------------------------------------ cues

    @Override
    public void tick(SceneCtx c, int t) {
        var mc = Minecraft.getInstance();
        if (mc.level == null) return;
        Vec3 a = c.anchor, core = core(c, t);
        RandomSource rnd = c.random(t);
        Entity e = c.subject();
        if (t == 0) {
            CineFx.fade(1F, 1F);
            ObliteratorFx.flat("minecraft:block.respawn_anchor.charge", 0.9F, 0.5F);
            ObliteratorFx.at("legendary_monsters:annihilation_laser_charge", a, 1.4F, 0.5F);
        }
        if (t == 1) CineFx.fade(0F, 0.08F);
        CineFx.vignette(t < b.stand ? 0.55F : 0.4F);
        if (full) {
            // the Station's light going: it flickers, and holds a little dimmer each time
            if (t == 10 || t == 15 || t == 18) CineFx.flash(0x000000, 0.0F, 0.2F);
            if (t < b.door && t % 38 == 12) ObliteratorFx.flat("minecraft:entity.warden.heartbeat", 0.9F, 0.45F);
            if (t < b.beam && t % 4 == 0) {
                // the crystal drinking the dark: motes spiralling in round it
                Vec3 p = a.add((rnd.nextDouble() - 0.5) * 6, 0.2 + rnd.nextDouble() * 2.5, (rnd.nextDouble() - 0.5) * 6);
                Ember.converge(p, a.add(0, 1.8, 0), "minecraft:soul_fire_flame", 22, 0.3F, GREEN, 0.9F);
            }
            if (t == b.beam) {
                CineFx.flash(0xBFFFC8, 0.7F, 0.06F);
                CineFx.shake(a, 70, 0.9F, 34);
                ObliteratorFx.flat("minecraft:entity.generic.explode", 0.7F, 0.5F);
                ObliteratorFx.at("legendary_monsters:ominous_windup", a, 2.0F, 0.6F);
                dust(a, 40, rnd, 8);
            }
            if (t > b.beam && t < b.door && t % 6 == 0) {
                // motes climbing the beam
                Ember.drift(a.add((rnd.nextDouble() - 0.5) * 1.6, 0.5, (rnd.nextDouble() - 0.5) * 1.6), new Vec3(0, 0.35 + rnd.nextDouble() * 0.2, 0), "minecraft:soul_fire_flame", 40, 0.25F, GREEN, 0.9F);
            }
            if (t == b.eye) {
                ObliteratorFx.flat("legendary_monsters:the_warped_one_roar", 0.7F, 0.35F);
                CineFx.shake(a, 70, 0.5F, 50);
                dust(a, 60, rnd, 14);
            }
            if (t == b.answer) ObliteratorFx.line("obliterator", "door_answer", a, NAME, GREEN);
            if (t >= b.hounds && t < b.hounds + HOUNDS * 4 && (t - b.hounds) % 4 == 0) {
                int k = (t - b.hounds) / 4;
                ObliteratorFx.at("legendary_monsters:wandering_eye_ambient", houndAt(a, k).add(0, 3, 0), 1.4F, 0.5F);
            }
            if (t == b.gate) ObliteratorFx.line("obliterator", "door_gate", a, NAME, GREEN);
            if (t == b.door) {
                CineFx.flash(0x9CFFB0, 0.6F, 0.07F);
                CineFx.shake(a, 70, 0.8F, 40);
                ObliteratorFx.flat("legendary_monsters:huge_energy_explosion", 0.9F, 0.5F);
                ObliteratorFx.flat("minecraft:entity.generic.explode", 0.7F, 0.5F);
                dust(a, 90, rnd, 18);
            }
            if (t > b.door && t < b.spawn) {
                ObliteratorFx.converge(a.add(0, 2, 0), 9, 2, rnd);
                if (t % 4 == 0) CineFx.shake(a, 60, 0.3F + 0.5F * ramp(t, b.door, b.spawn), 6);
                if (t % 7 == 0) dust(a, 12, rnd, 20);
            }
            if (t == b.dragon) ObliteratorFx.line("obliterator", "door_dragon", a, NAME, GREEN);
        }
        if (t == b.spawn) {
            CineFx.flash(0xBFFFC8, 0.85F, 0.05F);
            CineFx.shake(a, 70, 1.0F, 30);
            ObliteratorFx.burst(core, 90, 0.5, rnd);
            ObliteratorFx.flat("minecraft:entity.wither.spawn", 0.5F, 0.6F);
            ObliteratorFx.flat("legendary_monsters:annihilation_laser_charge", 1.2F, 0.5F);
        }
        if (t > b.spawn && t < b.build && t % 22 == 0) ObliteratorFx.flat("minecraft:entity.warden.heartbeat", 1.0F, 0.4F);
        if (t == b.realm) ObliteratorFx.line("obliterator", "door_realm", a, NAME, GREEN);
        if (t >= b.realm + 6 && t < b.realm + 6 + WALKERS * 3 && (t - b.realm - 6) % 3 == 0) {
            // its walkers arrive from nowhere, one by one, and kneel
            int k = (t - b.realm - 6) / 3;
            Vec3 w = walkerAt(a, k);
            ObliteratorFx.at("minecraft:entity.enderman.teleport", w, 1.2F, 0.7F + rnd.nextFloat() * 0.3F);
            for (int i = 0; i < 14; i++) mc.level.addParticle(ParticleTypes.PORTAL, w.x, w.y + 1 + rnd.nextDouble() * 2, w.z, (rnd.nextDouble() - 0.5), -0.3 + rnd.nextDouble(), (rnd.nextDouble() - 0.5));
        }
        if (t >= b.build && t < b.stand) {
            // a body built round the eye out of whatever the dark can spare
            ObliteratorFx.converge(core, 12, 5, rnd);
            if (t % 6 == 0) CineFx.shake(a, 70, 0.2F + 0.5F * ramp(t, b.build, b.stand), 8);
            if (t == b.build) ObliteratorFx.flat("legendary_monsters:annihilation_laser_charge", 1.1F, 0.55F);
            if (t % 10 == 0) ObliteratorFx.at("legendary_monsters:soul_shield_smash", core, 1.0F, 0.5F + rnd.nextFloat() * 0.3F);
        }
        awaken(c, t, a, core, rnd);
        if (t == b.ignis) ObliteratorFx.line("obliterator", "door_ignis", a, NAME, GREEN);
        if (t == b.roar) {
            // its own roar, and the hall shudders
            ObliteratorFx.flat("legendary_monsters:the_warped_one_roar", 1.3F, 0.6F);
            ObliteratorFx.flat("legendary_monsters:huge_energy_explosion", 0.9F, 0.55F);
            CineFx.flash(0xBFFFC8, 0.45F, 0.07F);
            CineFx.shake(a, 90, 1.4F, 60);
            ObliteratorFx.burst(core, 160, 0.9, rnd);
        }
        if (t >= b.roar && t < b.roar + 40 && t % 4 == 0) dust(a, 18, rnd, 18);
        if (t == b.name) ObliteratorFx.line("obliterator", "door_name", a, NAME, GREEN);
        if (t == b.doom) {
            ObliteratorFx.line("obliterator", "door_doom", a, NAME, GREEN);
            ObliteratorFx.flat("minecraft:entity.warden.sonic_boom", 0.7F, 0.45F);
            CineFx.shake(a, 70, 0.7F, 30);
        }
        if (t == b.title) {
            CineHud.title(new CineHud.Title(Component.translatable("cine.groidcinematics.obliterator.title"),
                    Component.translatable("cine.groidcinematics.obliterator.epithet"), 0xE6FFEA, 0x1F8A3C, 14, 56, 24));
            ObliteratorFx.flat("minecraft:block.bell.resonate", 0.7F, 0.35F);
        }
        // its own animations, played for the camera (client side only): it hangs and breathes, then roars
        if (e != null) {
            if (t >= b.stand + 8 && t < b.roar) ObliteratorStage.play(e, "idle", t - b.stand - 8);
            else if (t >= b.roar && t < b.roar + ObliteratorBeats.ROAR_ANIM) ObliteratorStage.play(e, "roar_teleport", t - b.roar);
            else if (t >= b.roar + ObliteratorBeats.ROAR_ANIM) ObliteratorStage.play(e, "idle", t - b.roar - ObliteratorBeats.ROAR_ANIM);
        }
    }

    /** Where its eye is, on the front of the shell. */
    private static Vec3 eyeOf(SceneCtx c, Vec3 core) {
        return core.add(c.front.scale(1.4)).add(0, 0.2, 0);
    }

    /** From the body built to the doom: it hangs dead, wakes, dismisses the other thrones, spreads itself, and points. */
    private void awaken(SceneCtx c, int t, Vec3 a, Vec3 core, RandomSource rnd) {
        Vec3 eye = eyeOf(c, core);
        if (t == b.stand) {
            // built: and dead. A tremor in the floor, nothing else
            CineFx.shake(a, 80, 0.5F, 20);
            ObliteratorFx.flat("legendary_monsters:soul_shield_smash", 0.9F, 0.4F);
        }
        if (t > b.stand - 20 && t < b.stand + 14 && t % 18 == 0) ObliteratorFx.flat("minecraft:entity.warden.heartbeat", 0.9F, 0.4F);
        if (t == b.stand + 14) {
            // its eye lights in the dead shell: a white flare, a note held under the hall
            CineFx.flash(0xE6FFEA, 0.6F, 0.1F);
            CineFx.shake(a, 80, 0.8F, 36);
            ObliteratorFx.burst(eye, 60, 0.3, rnd);
            ObliteratorFx.flat("legendary_monsters:annihilation_laser_charge", 1.2F, 0.4F);
            ObliteratorFx.flat("minecraft:block.beacon.power_select", 1.0F, 0.5F);
            ObliteratorFx.at("legendary_monsters:wandering_eye_ambient", eye, 2.0F, 0.4F);
        }
        if (t > b.stand + 14 && t < b.stand + 58) {
            // the wind-up: the dark pulled in to it, the floor shaking harder as the plates start to part
            ObliteratorFx.converge(core, 11, 4, rnd);
            if (t % 4 == 0) CineFx.shake(a, 70, 0.2F + 0.7F * ramp(t, b.stand + 14, b.stand + 58), 6);
            if (t % 9 == 0) ObliteratorFx.at("minecraft:block.piston.extend", core, 2.0F, 0.5F + 0.4F * ramp(t, b.stand + 14, b.stand + 58));
        }
        if (t == b.stand + 58) {
            // it rises: the shell tears open, the arms go wide, the hall rings
            CineFx.flash(0xBFFFC8, 0.7F, 0.07F);
            CineFx.shake(a, 90, 1.7F, 40);
            ObliteratorFx.flat("legendary_monsters:the_obliterator_short_roar", 1.2F, 0.55F);
            ObliteratorFx.flat("legendary_monsters:huge_energy_explosion", 0.9F, 0.55F);
            ObliteratorFx.flat("minecraft:entity.generic.explode", 0.8F, 0.55F);
            ObliteratorFx.burst(core, 160, 0.9, rnd);
            dust(a, 90, rnd, 16);
        }
        if (t >= b.stand + 58 && t < b.ignis && t % 6 == 0) {
            // the power ring and the plates still moving: crackle off the open shell
            ObliteratorFx.burst(core.add((rnd.nextDouble() - 0.5) * 6, (rnd.nextDouble() - 0.5) * 3, (rnd.nextDouble() - 0.5) * 6), 8, 0.2, rnd);
        }
        if (t == b.ignis + 44 || t == b.ignis + 82) {
            // a hand turned out, then the sweep: each sends a wave out across the floor, as if the thrones were being cleared
            CineFx.shake(a, 70, t == b.ignis + 82 ? 1.1F : 0.5F, 16);
            ObliteratorFx.flat("minecraft:entity.phantom.swoop", 0.8F, 0.4F);
            ObliteratorFx.flat("minecraft:entity.generic.explode", t == b.ignis + 82 ? 0.7F : 0.4F, 0.6F);
        }
        if (t == b.ignis + 142) {
            // both arms flung wide: "There is only the End."
            CineFx.flash(0xBFFFC8, 0.5F, 0.08F);
            CineFx.shake(a, 90, 1.3F, 36);
            ObliteratorFx.flat("legendary_monsters:huge_energy_explosion", 0.8F, 0.5F);
            ObliteratorFx.burst(core, 100, 0.7, rnd);
        }
        if (t >= b.ignis + 130 && t < b.roar && t % 3 == 0) ObliteratorFx.converge(eye, 8, 3, rnd);
        if (t == b.doom + 4) {
            // the hand levelled: a bolt from it to where you stand, and the floor under you cracks with light
            var me = Minecraft.getInstance().player;
            CineFx.flash(0xE6FFEA, 0.4F, 0.06F);
            CineFx.shake(a, 90, 1.0F, 30);
            ObliteratorFx.flat("minecraft:entity.lightning_bolt.thunder", 0.8F, 0.55F);
            ObliteratorFx.flat("legendary_monsters:annihilation_laser_charge", 1.1F, 0.8F);
            if (me != null) ObliteratorFx.burst(me.position().add(0, 0.2, 0), 50, 0.4, rnd);
        }
    }

    /** Dust and broken stone shaken down off the dome: {@code n} pieces, from {@code h} up. */
    private static void dust(Vec3 a, int n, RandomSource rnd, double h) {
        var level = Minecraft.getInstance().level;
        if (level == null) return;
        BlockParticleOption stone = new BlockParticleOption(ParticleTypes.FALLING_DUST, Blocks.END_STONE_BRICKS.defaultBlockState());
        for (int i = 0; i < n; i++) {
            double ang = rnd.nextDouble() * Math.PI * 2, r = Math.sqrt(rnd.nextDouble()) * 17;
            level.addParticle(stone, a.x + Math.cos(ang) * r, a.y + h + rnd.nextDouble() * 4, a.z + Math.sin(ang) * r, 0, -0.05, 0);
        }
    }

    // ------------------------------------------------------------------ the light

    @Override
    public void render(SceneCtx c, PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float partial) {
        float time = c.time(partial);
        Vec3 a = c.anchor, core = a.add(0, 1 + b.lift((int) time) + 2.5, 0);
        float spin = time * 0.02F;
        if (full) {
            float seal = ramp(time, b.beam, b.beam + 40) * (1F - ramp(time, b.stand, b.stand + 40));
            // the Builders' seal, on the floor under the machine and in the air under the dome
            ObliteratorLight.seal(pose, buffers, cam, a.add(0, 0.06, 0), new Vec3(0, 1, 0), 11, spin, 0.8F * seal, ramp(time, b.door - 10, b.spawn));
            float eyeA = ramp(time, b.eye, b.eye + 60) * (1F - ramp(time, b.stand, b.stand + 50));
            Vec3 eyeAt = a.add(0, EYE_Y, 0);
            ObliteratorLight.seal(pose, buffers, cam, eyeAt.add(0, -0.3, 0), new Vec3(0, -1, 0), 13.5, -spin * 0.8F, 0.7F * eyeA, ramp(time, b.door - 10, b.spawn));
            ObliteratorFx.eye(pose, buffers, cam, eyeAt, a.add(0, 1, 0), 9.2, ramp(time, b.eye, b.eye + 64), eyeA, time);
            // the crystal: over the machine, turning, then up the beam
            float up = ramp(time, b.beam - 2, b.beam + 22);
            if (time < b.beam + 24) crystal(pose, buffers, cam, a.add(0, 1.9 + 0.15 * Mth.sin(time * 0.15F) + 12 * up * up, 0), time, 1.6F * (1F - up));
            ObliteratorFx.beam(pose, buffers, cam, a.add(0, 0.5, 0), DOME - 0.8, 1.2 + 0.6 * ramp(time, b.door, b.spawn) + 0.2 * Mth.sin(time * 0.5F),
                    ramp(time, b.beam, b.beam + 14) * (1F - ramp(time, b.build + 10, b.stand)), time);
            // the roads
            ObliteratorLight.floorLines(pose, buffers, cam, a, 29, ramp(time, b.door, b.door + 36), 1F - ramp(time, b.stand, b.stand + 30), time);
            // its hounds, in their own skins, standing up round the hall
            hounds(pose, buffers, cam, partial, time, a);
            // the door: a shockwave out across the floor
            shocks(pose, buffers, cam, time, b.door, 0, a);
        }
        seers(pose, buffers, cam, partial, time, a);
        if (time >= b.realm) walkers(pose, buffers, cam, partial, time, a);
        // the boss's own light: lightning to the dome while it is built, and crown rings at the roar
        if (time >= b.spawn + 20 && time < b.stand + 10) {
            int n = 1 + (int) (4 * ramp(time, b.spawn + 20, b.stand));
            long seed = (long) (time * 0.5F);
            for (int i = 0; i < n; i++) {
                RandomSource r = RandomSource.create(seed * 31 + i * 7919L);
                double ang = r.nextDouble() * Math.PI * 2, rad = 14 + r.nextDouble() * 8;
                Vec3 to = a.add(Math.cos(ang) * rad, 6 + r.nextDouble() * 9, Math.sin(ang) * rad);
                ObliteratorLight.lightning(pose, buffers, cam, core, to, seed * 13 + i, 0.16, 0.9F * ramp(time, b.spawn + 20, b.build + 20));
            }
        }
        shocks(pose, buffers, cam, time, b.stand + 58, 2, a);
        shocks(pose, buffers, cam, time, b.ignis + 82, 1, a);
        shocks(pose, buffers, cam, time, b.ignis + 142, 1, a);
        // its crown: the Builders' seal stood behind it like a halo, turning against a second, brightest as it speaks
        float halo = ramp(time, b.stand + 40, b.stand + 80) * (1F - ramp(time, b.title + 20, b.end - 10));
        if (halo > 0.02F) {
            Vec3 behind = core.add(c.front.scale(-3.4)).add(0, 0.6, 0);
            float talk = Math.max(VoiceBank.level("obliterator", "door_ignis", time - b.ignis), Math.max(VoiceBank.level("obliterator", "door_name", time - b.name), VoiceBank.level("obliterator", "door_doom", time - b.doom)));
            float spun = time * (0.02F + 0.03F * ramp(time, b.ignis + 120, b.roar));
            ObliteratorLight.seal(pose, buffers, cam, behind, c.front, 11.5, spun, (0.55F + 0.3F * talk) * halo, 0.1F * ramp(time, b.roar, b.name));
            ObliteratorLight.seal(pose, buffers, cam, behind.add(c.front.scale(-0.4)), c.front, 7.5, -spun * 1.6F, (0.4F + 0.3F * talk) * halo, 0F);
        }
        // the hand levelled at you: a bolt from it to where you stand
        if (time >= b.doom + 4 && time < b.doom + 22) {
            var me = Minecraft.getInstance().player;
            if (me != null) {
                float kk = (time - b.doom - 4) / 18F;
                Vec3 hand = core.add(c.front.scale(3.2)).add(0, -0.5, 0);
                ObliteratorLight.lightning(pose, buffers, cam, hand, me.position().add(0, 0.5, 0), (long) (time * 0.7F) * 31, 0.45, 1F - kk);
            }
        }
        shocks(pose, buffers, cam, time, b.roar, 3, a);
        if (time >= b.roar && time < b.roar + 60) {
            for (int i = 0; i < 6; i++) {
                RandomSource r = RandomSource.create((long) (time * 0.5F) * 17 + i * 101L);
                double ang = r.nextDouble() * Math.PI * 2, rad = 10 + r.nextDouble() * 12;
                ObliteratorLight.lightning(pose, buffers, cam, core, a.add(Math.cos(ang) * rad, 8 + r.nextDouble() * 10, Math.sin(ang) * rad), (long) (time * 0.5F) * 29 + i, 0.2, 0.9F * (1F - ramp(time, b.roar + 30, b.roar + 60)));
            }
        }
    }

    /** {@code extra} + 1 shockwaves one after another from tick {@code at}, out across the hall. */
    private static void shocks(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float time, int at, int extra, Vec3 a) {
        for (int i = 0; i <= extra; i++) {
            float age = time - at - i * 9;
            if (age < 0 || age > 44) continue;
            float k = age / 44F;
            ObliteratorLight.shock(pose, buffers, cam, a, 31 * (1F - (1F - k) * (1F - k)), 2.2, 3.4 * (1F - k), 0.9F * (1F - k));
        }
    }

    private static void crystal(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, Vec3 at, float time, float scale) {
        if (scale <= 0.02F) return;
        if (crystalStack == null) crystalStack = new ItemStack(ModItems.EYE_CRYSTAL.get());
        pose.pushPose();
        pose.translate(at.x - cam.x, at.y - cam.y, at.z - cam.z);
        pose.mulPose(Axis.YP.rotationDegrees(time * 5F));
        pose.scale(scale * 2.6F, scale * 2.6F, scale * 2.6F);
        Minecraft.getInstance().getItemRenderer().renderStatic(crystalStack, ItemDisplayContext.FIXED, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, pose, buffers, Minecraft.getInstance().level, 0);
        pose.popPose();
        buffers.endBatch();
        VertexConsumer vc = buffers.getBuffer(CineRenderTypes.additive(GLOW));
        Draw.billboard(vc, pose, cam, at, 1.6F * scale * (0.9F + 0.1F * Mth.sin(time * 0.4F)), 0, Draw.argb(0.6F, 0.3F, 1F, 0.45F));
        buffers.endBatch(CineRenderTypes.additive(GLOW));
    }

    private void hounds(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float partial, float time, Vec3 a) {
        for (int k = 0; k < HOUNDS; k++) {
            float wakeAt = b.hounds + k * 4;
            if (time < wakeAt - 10) continue;
            Vec3 h = houndAt(a, k);
            float yaw = ObliteratorActors.yawToward(h, a);
            // asleep on the floor, then up: each in its own time
            String mode = time < wakeAt ? "sleep" : time < wakeAt + 36 ? "awaken" : "idle";
            int elapsed = (int) (time - (time < wakeAt ? wakeAt - 10 : wakeAt));
            var p = ObliteratorActors.pursuer("obl_hound_" + k, mode, elapsed, time);
            if (p == null) continue;
            ObliteratorActors.draw(pose, buffers, cam, partial, p, h, yaw, 0, 1F, LightTexture.pack(11, 4));
        }
    }

    private void walkers(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float partial, float time, Vec3 a) {
        for (int k = 0; k < WALKERS; k++) {
            float at = b.realm + 6 + k * 3;
            if (time < at) continue;
            Entity e = Ghost.actor("minecraft:enderman", "obl_walker_" + k);
            if (e == null) continue;
            Vec3 w = walkerAt(a, k);
            // kneeling to it: the head bowed
            float bow = 55F * ramp(time, at + 6, at + 26);
            ObliteratorActors.draw(pose, buffers, cam, partial, e, w, ObliteratorActors.yawToward(w, a), bow, 1F, LightTexture.pack(8, 4));
        }
    }

    private void seers(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float partial, float time, Vec3 a) {
        float start = full ? b.hounds + 10 : b.spawn;
        for (int k = 0; k < SEERS; k++) {
            float on = ramp(time, start + k * 6, start + k * 6 + 20);
            if (on <= 0.01F) continue;
            var w = ObliteratorActors.eye("obl_seer_" + k, time);
            if (w == null) continue;
            Vec3 p = seerAt(a, k, time);
            ObliteratorActors.draw(pose, buffers, cam, partial, w, p, ObliteratorActors.yawToward(p, a.add(0, 5, 0)), 0, 1.6F * on, LightTexture.pack(13, 4));
        }
    }

    @Override
    public @Nullable Fog fog(SceneCtx c, float partial) {
        float time = c.time(partial);
        float far = full ? Mth.lerp(ramp(time, 0, 40), 110, 30) : 60;
        far = Mth.lerp(ramp(time, b.eye, b.eye + 70), far, 46);
        far = Mth.lerp(ramp(time, b.door, b.door + 20), far, 62);
        far = Mth.lerp(ramp(time, b.title, b.end), far, 100);
        return new Fog(1F, far, 0.0F, 0.02F, 0.01F);
    }

    @Override
    public void end(SceneCtx c) {
        CineFx.vignette(0);
        CineFx.fade(0F, 0.1F);
        ObliteratorStage.forget();
        ObliteratorActors.forget();
    }
}
