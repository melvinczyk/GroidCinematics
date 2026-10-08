package com.groid.cinematics.legendary.obliterator.client;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.client.CineFx;
import com.groid.cinematics.client.CineHud;
import com.groid.cinematics.client.CineScript;
import com.groid.cinematics.client.CineSound;
import com.groid.cinematics.client.SceneCtx;
import com.groid.cinematics.client.Shot;
import com.groid.cinematics.client.fx.CineRenderTypes;
import com.groid.cinematics.client.fx.Draw;
import com.groid.cinematics.client.fx.Ember;
import com.groid.cinematics.client.fx.Ghost;
import com.groid.cinematics.legendary.obliterator.ObliteratorBeats;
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

import static com.groid.cinematics.legendary.obliterator.client.ObliteratorFx.GREEN;
import static com.groid.cinematics.legendary.obliterator.client.ObliteratorFx.ramp;

/**
 * The Door (see {@link ObliteratorBeats.Wake}), filmed in the Space Station's own hall: a round dome sixty blocks across and twenty-one
 * high over the Teleport Machine, four arches on the compass points, a floor of green roads. The Eye Crystal (one of its own eyes) hangs over
 * the machine; the machine's beam climbs the dome and under its crown an eye opens; the hall's hounds stand up round the walls; the roads
 * light and the door opens; a lone eye drifts out of the beam, the End's creatures come and kneel while it counts them its subjects, a body is
 * built round it and rises; it dismisses the other kingdoms, roars, names itself and sentences you.
 */
public final class ObliteratorWakeScript implements CineScript {
    static final Component NAME = Component.translatable("cine.groidcinematics.obliterator.name");
    private static final ResourceLocation GLOW = GroidCinematics.id("textures/fx/glow.png");
    /** The dome over the machine, in blocks; where the eye hangs under its crown. */
    private static final double DOME = 21, EYE_Y = 16.2;
    private static final int HOUNDS = 6, WALKERS = 12, SEERS = 5;
    private static ItemStack crystalStack;

    private final ObliteratorBeats.Wake b;
    private final boolean full;

    public ObliteratorWakeScript(boolean full) {
        this.full = full;
        b = new ObliteratorBeats.Wake(full);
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
        return new Shot(eye, look, (float) fov, 0, cut).asFree();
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
        if (t < b.ignis + 70) {
            // low and wide: it stands in its beam and it hangs there
            double k = (t - (b.spawn + 132)) / (double) (b.ignis + 70 - b.spawn - 132);
            return cam(core.add(c.front.yRot((float) Math.toRadians(Mth.lerp(k, -72, -20))).scale(Mth.lerp(k, 15, 11))).add(0, Mth.lerp(k, 3.2, -1.4), 0), core.add(0, 0.7, 0), Mth.lerp(k, 58, 60), false);
        }
        if (t < b.roar - 4) {
            // a slow orbit round it while it dismisses the world
            double k = (t - (b.ignis + 70)) / (double) (b.roar - 4 - b.ignis - 70);
            return cam(core.add(c.front.yRot((float) Math.toRadians(Mth.lerp(k, -20, 38))).scale(Mth.lerp(k, 11, 10.5))).add(0, Mth.lerp(k, -1.4, 0.8), 0), core.add(0, 0.5, 0), 56, false);
        }
        if (t < b.name + 30) {
            // the roar: in low and fast
            double k = ease((t - (b.roar - 4)) / (double) (b.name + 30 - b.roar + 4));
            return cam(core.add(c.front.yRot((float) Math.toRadians(Mth.lerp(k, 38, 6))).scale(Mth.lerp(k, 10.5, 6.2))).add(0, Mth.lerp(k, 0.8, -1.6), 0), core.add(0, Mth.lerp(k, 0.5, 1.3), 0), Mth.lerp(k, 56, 44), t == b.roar - 4);
        }
        if (t < b.title) {
            // "Your doom approaches.": from where you stand, looking up at it, and it looks down
            double k = (t - (b.name + 30)) / (double) (b.title - b.name - 30);
            var p = Minecraft.getInstance().player;
            Vec3 eye = p != null ? p.getEyePosition() : around(c, 0, 9, 1.6);
            return cam(eye, core.add(0, Mth.lerp(k, 0.3, 0.9), 0), Mth.lerp(k, 64, 50), t == b.name + 30);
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
            if (t == b.answer) CineSound.line("obliterator", "door_answer", a, NAME, GREEN);
            if (t >= b.hounds && t < b.hounds + HOUNDS * 4 && (t - b.hounds) % 4 == 0) {
                int k = (t - b.hounds) / 4;
                ObliteratorFx.at("minecraft:entity.wolf.growl", houndAt(a, k), 1.8F, 0.4F);
                ObliteratorFx.at("legendary_monsters:wandering_eye_ambient", houndAt(a, k).add(0, 3, 0), 1.4F, 0.5F);
            }
            if (t == b.gate) CineSound.line("obliterator", "door_gate", a, NAME, GREEN);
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
            if (t == b.dragon) CineSound.line("obliterator", "door_dragon", a, NAME, GREEN);
        }
        if (t == b.spawn) {
            CineFx.flash(0xBFFFC8, 0.85F, 0.05F);
            CineFx.shake(a, 70, 1.0F, 30);
            ObliteratorFx.burst(core, 90, 0.5, rnd);
            ObliteratorFx.flat("minecraft:entity.wither.spawn", 0.5F, 0.6F);
            ObliteratorFx.flat("legendary_monsters:annihilation_laser_charge", 1.2F, 0.5F);
        }
        if (t > b.spawn && t < b.build && t % 22 == 0) ObliteratorFx.flat("minecraft:entity.warden.heartbeat", 1.0F, 0.4F);
        if (t == b.realm) CineSound.line("obliterator", "door_realm", a, NAME, GREEN);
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
        if (t == b.stand) {
            CineFx.flash(0xBFFFC8, 0.5F, 0.08F);
            CineFx.shake(a, 80, 1.2F, 34);
            ObliteratorFx.flat("legendary_monsters:the_obliterator_short_roar", 1.2F, 0.55F);
            ObliteratorFx.burst(core, 120, 0.7, rnd);
            dust(a, 50, rnd, 16);
        }
        if (t == b.ignis) CineSound.line("obliterator", "door_ignis", a, NAME, GREEN);
        if (t == b.roar) {
            // its own roar, and the hall shudders
            ObliteratorFx.flat("legendary_monsters:the_warped_one_roar", 1.3F, 0.6F);
            ObliteratorFx.flat("legendary_monsters:huge_energy_explosion", 0.9F, 0.55F);
            CineFx.flash(0xBFFFC8, 0.45F, 0.07F);
            CineFx.shake(a, 90, 1.4F, 60);
            ObliteratorFx.burst(core, 160, 0.9, rnd);
        }
        if (t >= b.roar && t < b.roar + 40 && t % 4 == 0) dust(a, 18, rnd, 18);
        if (t == b.name) CineSound.line("obliterator", "door_name", a, NAME, GREEN);
        if (t == b.doom) {
            CineSound.line("obliterator", "door_doom", a, NAME, GREEN);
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
        shocks(pose, buffers, cam, time, b.stand, 1, a);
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
