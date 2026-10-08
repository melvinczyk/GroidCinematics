package com.groid.cinematics.legendary.obliterator.client;

import com.groid.cinematics.client.CineFx;
import com.groid.cinematics.client.CineHud;
import com.groid.cinematics.client.CineScript;
import com.groid.cinematics.client.SceneCtx;
import com.groid.cinematics.client.Shot;
import com.groid.cinematics.legendary.obliterator.ObliteratorBeats;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import static com.groid.cinematics.legendary.obliterator.client.ObliteratorFx.GREEN;
import static com.groid.cinematics.legendary.obliterator.client.ObliteratorFx.ramp;

/**
 * The Door (see {@link ObliteratorBeats.Wake}). The camera starts on the machine and the crystal, cranes back to find the eye
 * opening in the dark over the void, turns through the hounds on the rim, cuts wide on the machine as it opens, and then stays with
 * the boss's own spawn animation: an eye alone, a body built round it, and the stand. The sky is the scene's dark: the fog closes in
 * black-green, and everything that is lit is lit by it.
 */
public final class ObliteratorWakeScript implements CineScript {
    static final Component NAME = Component.translatable("cine.groidcinematics.obliterator.name");
    private static final int HOUNDS = 9;

    private final ObliteratorBeats.Wake b;
    private final boolean full;

    public ObliteratorWakeScript(boolean full) {
        this.full = full;
        b = new ObliteratorBeats.Wake(full);
    }

    /** Where the eye hangs: behind the machine from the summoner's side, high over the void. */
    private static Vec3 sky(SceneCtx c) {
        return c.anchor.add(c.front.scale(-34)).add(0, 19, 0);
    }

    private static Vec3 body(SceneCtx c) {
        Entity e = c.subject();
        return (e != null ? e.position() : c.anchor).add(0, 3.0, 0);
    }

    // ------------------------------------------------------------------ the camera

    @Override
    public @Nullable Shot shot(SceneCtx c) {
        int t = c.t();
        Vec3 a = c.anchor, f = c.front, m = a.add(0, 1.4, 0), body = body(c);
        if (full && t < b.eye) {
            double k = t / (double) b.eye;
            return new Shot(a.add(f.scale(5.2 - 1.2 * k)).add(0, 1.5, 0), m, 50 - 4 * (float) k, t <= 0).asFree();
        }
        if (full && t < b.hounds) {
            double k = ObliteratorFx.smooth((t - b.eye) / (double) (b.hounds - b.eye));
            Vec3 eye = a.add(f.scale(5 + 3 * k)).add(0, 1.3 + 1.2 * k, 0);
            return new Shot(eye, m.lerp(sky(c), 0.1 + 0.8 * k), 64, 0, false).asFree();
        }
        if (full && t < b.door) {
            double k = ObliteratorFx.smooth((t - b.hounds) / (double) (b.door - b.hounds));
            Vec3 eye = a.add(f.yRot((float) Math.toRadians(-25 + 60 * k)).scale(8.5)).add(0, 1.8, 0);
            return new Shot(eye, a.add(0, 1.8, 0), 66, 0, false).asFree();
        }
        if (full && t < b.spawn) {
            double k = (t - b.door) / (double) (b.spawn - b.door);
            return new Shot(a.add(f.scale(15 - 2 * k)).add(0, 0.8, 0), a.add(0, 3.5 + 1.5 * k, 0), 62 - 6 * (float) k, t == b.door).asFree();
        }
        double ang, r, h, fov;
        Vec3 look = body;
        if (t < b.build) {
            // its eye alone, drifting out of the dark: close, circling slowly
            double k = (t - b.spawn) / (double) (b.build - b.spawn);
            ang = Math.toRadians(Mth.lerp((float) k, 25, -50));
            r = Mth.lerp((float) k, 9, 13);
            h = Mth.lerp((float) k, 2.6, 4);
            look = body.add(0, 0.3, 0);
            fov = 50;
        } else if (t < b.stand) {
            double k = ObliteratorFx.smooth((t - b.build) / (double) (b.stand - b.build));
            ang = Math.toRadians(Mth.lerp((float) k, -50, -28));
            r = Mth.lerp((float) k, 13, 18);
            h = Mth.lerp((float) k, 4, 2);
            fov = Mth.lerp((float) k, 50, 56);
        } else if (t < b.doom) {
            double k = (t - b.stand) / (double) (b.doom - b.stand);
            ang = Math.toRadians(Mth.lerp((float) k, -28, -6));
            r = Mth.lerp((float) k, 18, 15);
            h = Mth.lerp((float) k, 2, 1.3);
            look = body.add(0, 0.8, 0);
            fov = 54;
        } else if (t < b.title) {
            // "Your Doom Approaches.": close on the eye
            double k = ObliteratorFx.smooth((t - b.doom) / (double) (b.title - b.doom));
            ang = Math.toRadians(Mth.lerp((float) k, -6, 3));
            r = Mth.lerp((float) k, 15, 8.5);
            h = 3.4;
            look = body.add(0, 0.5, 0);
            fov = Mth.lerp((float) k, 52, 40);
        } else {
            double k = ObliteratorFx.smooth((t - b.title) / (double) (b.end - b.title));
            ang = Math.toRadians(Mth.lerp((float) k, 3, -16));
            r = Mth.lerp((float) k, 8.5, 26);
            h = Mth.lerp((float) k, 3.4, 10);
            look = body.add(0, 0.4, 0);
            fov = Mth.lerp((float) k, 40, 60);
        }
        return new Shot(a.add(f.yRot((float) ang).scale(r)).add(0, h, 0), look, (float) fov, 0, t == b.spawn && !full).asFree();
    }

    // ------------------------------------------------------------------ cues

    @Override
    public void tick(SceneCtx c, int t) {
        if (Minecraft.getInstance().level == null) return;
        Vec3 a = c.anchor, f = c.front, body = body(c);
        RandomSource rnd = c.random(t);
        CineFx.vignette(t < b.stand ? 0.55F : 0.35F);
        if (full) {
            if (t == b.dark) {
                ObliteratorFx.flat("minecraft:block.respawn_anchor.charge", 0.9F, 0.5F);
                ObliteratorFx.at("legendary_monsters:annihilation_laser_charge", a, 1.4F, 0.5F);
            }
            // the Station's light going: it flickers, and holds a little dimmer each time
            if (t == 10 || t == 15 || t == 18) CineFx.flash(0x000000, 0.0F, 0.2F);
            if (t < b.door && t % 38 == 12) ObliteratorFx.flat("minecraft:entity.warden.heartbeat", 0.9F, 0.45F);
            if (t == b.eye) {
                ObliteratorFx.flat("legendary_monsters:the_warped_one_roar", 0.7F, 0.35F);
                CineFx.shake(a, 60, 0.25F, 60);
            }
            if (t >= b.hounds && t < b.hounds + HOUNDS * 3 && (t - b.hounds) % 3 == 0) ObliteratorFx.at("minecraft:entity.wolf.growl", houndAt(a, (t - b.hounds) / 3), 1.4F, 0.4F);
            if (t == b.door) {
                CineFx.flash(0x9CFFB0, 0.55F, 0.07F);
                CineFx.shake(a, 70, 0.8F, 30);
                ObliteratorFx.flat("legendary_monsters:annihilation_laser_charge", 1.2F, 0.6F);
                ObliteratorFx.flat("minecraft:entity.generic.explode", 0.7F, 0.5F);
            }
            if (t > b.door && t < b.spawn) {
                ObliteratorFx.converge(a.add(0, 2, 0), 9, 2, rnd);
                if (t % 4 == 0) CineFx.shake(a, 60, 0.3F + 0.5F * ramp(t, b.door, b.spawn), 6);
            }
        }
        if (t == b.spawn) {
            CineFx.flash(0xBFFFC8, 0.8F, 0.06F);
            CineFx.shake(a, 70, 1.0F, 26);
            ObliteratorFx.burst(body, 80, 0.5, rnd);
            ObliteratorFx.flat("minecraft:entity.wither.spawn", 0.5F, 0.6F);
        }
        if (t > b.spawn && t < b.build && t % 22 == 0) ObliteratorFx.flat("minecraft:entity.warden.heartbeat", 1.0F, 0.4F);
        if (t >= b.build && t < b.stand) {
            // a body built round the eye out of whatever the dark can spare
            ObliteratorFx.converge(body, 12, 5, rnd);
            if (t % 6 == 0) CineFx.shake(a, 70, 0.2F + 0.5F * ramp(t, b.build, b.stand), 8);
            if (t == b.build) ObliteratorFx.flat("legendary_monsters:annihilation_laser_charge", 1.1F, 0.55F);
            if (t % 10 == 0) ObliteratorFx.at("legendary_monsters:soul_shield_smash", body, 1.0F, 0.5F + rnd.nextFloat() * 0.3F);
        }
        if (t == b.stand) {
            CineFx.flash(0xBFFFC8, 0.5F, 0.08F);
            CineFx.shake(a, 80, 1.2F, 34);
            ObliteratorFx.flat("legendary_monsters:the_obliterator_short_roar", 1.2F, 0.55F);
            ObliteratorFx.burst(body, 120, 0.7, rnd);
        }
        if (t == b.doom) {
            // its own words
            CineHud.say(NAME, GREEN, Component.translatable("cine.groidcinematics.obliterator.doom"), 70);
            ObliteratorFx.flat("minecraft:entity.warden.sonic_boom", 0.7F, 0.45F);
            ObliteratorFx.flat("legendary_monsters:the_obliterator_short_roar", 0.8F, 0.4F);
            CineFx.shake(a, 70, 0.7F, 30);
        }
        if (t == b.title) {
            CineHud.title(new CineHud.Title(Component.translatable("cine.groidcinematics.obliterator.title"),
                    Component.translatable("cine.groidcinematics.obliterator.epithet"), 0xE6FFEA, 0x1F8A3C, 14, 56, 24));
            ObliteratorFx.flat("minecraft:block.bell.resonate", 0.7F, 0.35F);
        }
    }

    private static Vec3 houndAt(Vec3 a, int i) {
        double ang = Math.PI * 2 * i / HOUNDS + Math.sin(i * 12.9898) * 0.25, r = 27 + 6 * (0.5 + 0.5 * Math.sin(i * 78.233));
        return a.add(Math.cos(ang) * r, 0, Math.sin(ang) * r);
    }

    @Override
    public void render(SceneCtx c, PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float partial) {
        float time = c.time(partial);
        Vec3 a = c.anchor;
        if (full) {
            float out = 1F - ramp(time, b.doom, b.title + 30);
            ObliteratorFx.eye(pose, buffers, cam, sky(c), a.add(0, 2, 0), 17, ramp(time, b.eye, b.eye + 70), out, time);
            for (int i = 0; i < HOUNDS; i++) {
                float k = ramp(time, b.hounds + i * 3, b.hounds + i * 3 + 18) * out;
                Vec3 p = houndAt(a, i);
                float yaw = (float) Math.toDegrees(Math.atan2(-(a.x - p.x), a.z - p.z));
                ObliteratorFx.hound(pose, buffers, cam, partial, i, p, yaw, 1.4F, 0.55F * k);
            }
            ObliteratorFx.beam(pose, buffers, cam, a.add(0, 0.5, 0), 70, 1.6, ramp(time, b.door, b.door + 14) * (1F - ramp(time, b.spawn + 4, b.spawn + 40)), time);
        }
    }

    @Override
    public @Nullable Fog fog(SceneCtx c, float partial) {
        float time = c.time(partial);
        float far = full ? Mth.lerp(ramp(time, b.dark, b.eye), 120, 96) : 58;
        far = Mth.lerp(ramp(time, b.build, b.stand), far, 66);
        far = Mth.lerp(ramp(time, b.title, b.end), far, 110);
        return new Fog(1F, far, 0.005F, 0.03F, 0.015F);
    }

    @Override
    public void end(SceneCtx c) {
        CineFx.vignette(0);
        com.groid.cinematics.client.fx.Ghost.forget();
    }
}
