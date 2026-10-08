package com.groid.cinematics.legendary.obliterator.client;

import com.groid.cinematics.client.CineFx;
import com.groid.cinematics.client.CineHud;
import com.groid.cinematics.client.CineScript;
import com.groid.cinematics.client.SceneCtx;
import com.groid.cinematics.client.Shot;
import com.groid.cinematics.client.fx.CineRenderTypes;
import com.groid.cinematics.client.fx.Draw;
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
 * Its second and third forms, over its own animations (see {@link ObliteratorBeats.Phase2}, {@link ObliteratorBeats.Phase3}).
 * Second: it tumbles apart and re-forms while portals open round the arena and its hounds come through them. Third: the light
 * of the arena is taken, there is only its silence (the two lines its mod gives it: "." and "'...'"), and a ring of its power
 * goes out from it.
 */
public final class ObliteratorPhaseScript implements CineScript {
    private static final int PORTALS = 8;
    private final boolean second;
    private final ObliteratorBeats.Phase2 p2 = new ObliteratorBeats.Phase2();
    private final ObliteratorBeats.Phase3 p3 = new ObliteratorBeats.Phase3();
    private Vec3 at = Vec3.ZERO;

    public ObliteratorPhaseScript(boolean second) {
        this.second = second;
    }

    private Vec3 body(SceneCtx c) {
        Entity e = c.subject();
        if (e != null) at = e.position();
        else if (at == Vec3.ZERO) at = c.anchor;
        return at.add(0, 3.0, 0);
    }

    private static Vec3 portalAt(Vec3 at, int i) {
        double ang = Math.PI * 2 * i / PORTALS + 0.2;
        return at.add(Math.cos(ang) * 17, 0, Math.sin(ang) * 17);
    }

    @Override
    public @Nullable Shot shot(SceneCtx c) {
        int t = c.t(), end = second ? p2.end : p3.end;
        Vec3 body = body(c), f = c.front;
        double k = t / (double) end;
        double ang, r, h, fov;
        if (second) {
            ang = Math.toRadians(Mth.lerp((float) k, 15, -110));
            r = Mth.lerp((float) ObliteratorFx.smooth(k), 10, 17);
            h = Mth.lerp((float) ObliteratorFx.smooth(k), 1.8, 5);
            fov = 62;
        } else {
            // it falls apart and re-forms in the dark: close, then drawn back from it as the ring goes out
            ang = Math.toRadians(Mth.lerp((float) k, -20, 40));
            r = Mth.lerp((float) ObliteratorFx.smooth(k), 9, 20);
            h = Mth.lerp((float) ObliteratorFx.smooth(k), 2, 6);
            fov = Mth.lerp((float) k, 54, 64);
        }
        return new Shot(at.add(f.yRot((float) ang).scale(r)).add(0, h, 0), body, (float) fov, 0, t <= 0).asFree();
    }

    @Override
    public void tick(SceneCtx c, int t) {
        if (Minecraft.getInstance().level == null) return;
        Vec3 body = body(c);
        RandomSource rnd = c.random(t);
        CineFx.vignette(0.45F);
        if (second) {
            if (t == 0) {
                ObliteratorFx.flat("legendary_monsters:the_obliterator_short_roar", 1.0F, 0.6F);
                CineFx.shake(at, 70, 0.6F, 30);
            }
            if (t == p2.portals) ObliteratorFx.flat("legendary_monsters:annihilation_laser_charge", 1.1F, 0.5F);
            if (t >= p2.portals && t < p2.portals + 24 && t % 3 == 0) {
                Vec3 p = portalAt(at, (t - p2.portals) / 3 % PORTALS);
                ObliteratorFx.at("minecraft:block.respawn_anchor.charge", p, 1.6F, 0.7F);
                ObliteratorFx.burst(p.add(0, 2, 0), 14, 0.35, rnd);
            }
            if (t >= p2.hounds && t < p2.hounds + PORTALS * 2 && (t - p2.hounds) % 2 == 0) {
                ObliteratorFx.at("minecraft:entity.wolf.growl", portalAt(at, (t - p2.hounds) / 2), 1.6F, 0.45F);
            }
            if (t == 44) {
                CineFx.shake(at, 80, 1.1F, 30);
                ObliteratorFx.burst(body, 140, 0.8, rnd);
                ObliteratorFx.flat("minecraft:entity.generic.explode", 0.7F, 0.5F);
            }
            if (t == p2.title) {
                CineHud.title(new CineHud.Title(Component.translatable("cine.groidcinematics.obliterator.p2"),
                        Component.translatable("cine.groidcinematics.obliterator.p2.sub"), 0xE6FFEA, 0x1F8A3C, 12, 44, 20));
                ObliteratorFx.flat("minecraft:block.bell.resonate", 0.6F, 0.4F);
            }
        } else {
            if (t == 0) {
                ObliteratorFx.flat("legendary_monsters:the_obliterator_short_roar", 0.9F, 0.45F);
                CineFx.shake(at, 70, 0.5F, 40);
            }
            if (t == 20) CineHud.say(ObliteratorWakeScript.NAME, GREEN, Component.translatable("cine.groidcinematics.obliterator.p3a"), 30);
            if (t == 52) CineHud.say(ObliteratorWakeScript.NAME, GREEN, Component.translatable("cine.groidcinematics.obliterator.p3b"), 30);
            if (t > p3.dark && t < p3.ring && t % 30 == 4) ObliteratorFx.flat("minecraft:entity.warden.heartbeat", 1.0F, 0.4F);
            if (t >= 40 && t < p3.ring) ObliteratorFx.converge(body, 14, 3, rnd);
            if (t == p3.ring) {
                CineFx.flash(0xBFFFC8, 0.7F, 0.06F);
                CineFx.shake(at, 90, 1.3F, 36);
                ObliteratorFx.flat("minecraft:entity.generic.explode", 0.9F, 0.4F);
                ObliteratorFx.flat("legendary_monsters:the_obliterator_short_roar", 1.1F, 0.5F);
                ObliteratorFx.burst(body, 160, 0.9, rnd);
            }
            if (t == p3.title) {
                CineHud.title(new CineHud.Title(Component.translatable("cine.groidcinematics.obliterator.p3"), Component.empty(), 0xE6FFEA, 0x1F8A3C, 12, 40, 24, 3.8F));
                ObliteratorFx.flat("minecraft:block.bell.resonate", 0.6F, 0.3F);
            }
        }
    }

    @Override
    public void render(SceneCtx c, PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float partial) {
        float time = c.time(partial);
        if (second) {
            for (int i = 0; i < PORTALS; i++) {
                Vec3 p = portalAt(at, i);
                float k = ramp(time, p2.portals + i * 2, p2.portals + i * 2 + 20) * (1F - ramp(time, p2.end - 24, p2.end));
                ObliteratorFx.portal(pose, buffers, cam, p, at, 3.2, k, time);
                float yaw = (float) Math.toDegrees(Math.atan2(-(at.x - p.x), at.z - p.z));
                ObliteratorFx.hound(pose, buffers, cam, partial, i, p.add(Math.sin(i * 3.1) * 0.8, 0, Math.cos(i * 2.3) * 0.8), yaw, 1.5F,
                        0.6F * ramp(time, p2.hounds + i * 2, p2.hounds + i * 2 + 14) * (1F - ramp(time, p2.end - 24, p2.end)));
            }
        } else if (time >= p3.ring) {
            // the ring of its power going out from it
            float k = ramp(time, p3.ring, p3.ring + 34);
            var g = buffers.getBuffer(CineRenderTypes.glow());
            double r = 3 + 34 * k;
            int clear = Draw.argb(0, 0.3F, 1F, 0.45F), hot = Draw.argb(0.85F * (1F - k), 0.4F, 1F, 0.55F);
            Draw.ring(g, pose, cam, at.add(0, 0.15, 0), r - 2.2, r, 72, clear, hot);
            Draw.ring(g, pose, cam, at.add(0, 0.15, 0), r, r + 0.6, 72, hot, clear);
            buffers.endBatch(CineRenderTypes.glow());
        }
    }

    @Override
    public @Nullable Fog fog(SceneCtx c, float partial) {
        float time = c.time(partial);
        float far;
        if (second) {
            far = 70;
        } else {
            // its light is taken: the arena closes in to a few blocks, and comes back with the ring
            far = Mth.lerp(ramp(time, p3.dark, p3.dark + 36), 90, 15);
            far = Mth.lerp(ramp(time, p3.ring, p3.ring + 40), far, 80);
        }
        return new Fog(1F, far, 0.005F, 0.03F, 0.015F);
    }

    @Override
    public void end(SceneCtx c) {
        CineFx.vignette(0);
        com.groid.cinematics.client.fx.Ghost.forget();
    }
}
