package com.groid.cinematics.legendary.obliterator.client;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.client.CineFx;
import com.groid.cinematics.client.CineScript;
import com.groid.cinematics.client.CineSound;
import com.groid.cinematics.client.SceneCtx;
import com.groid.cinematics.client.Shot;
import com.groid.cinematics.client.fx.CineRenderTypes;
import com.groid.cinematics.client.fx.Draw;
import com.groid.cinematics.client.fx.Ember;
import com.groid.cinematics.legendary.obliterator.ObliteratorBeats;
import com.groid.cinematics.scene.VoiceBank;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import static com.groid.cinematics.legendary.obliterator.client.ObliteratorFx.GREEN;
import static com.groid.cinematics.legendary.obliterator.client.ObliteratorFx.ramp;

/**
 * The Seal Breaks (see {@link ObliteratorBeats.Freed}): the Ender Dragon dies, and what it was jailing wakes.
 * <p>
 * The Dragon dissolves in its own light and the camera leaves it, up and out over the island into the black; there, far off, a seal of
 * the Builders' rings round a lone, shut eye. "The jailer is dead." The seal cracks, the eye opens and thanks you; the seal breaks; a body
 * is built round the eye while it claims the End. A small eye, its scout, leaves it, crosses the void and comes out over the island at the
 * one who killed the Titan, and stares: "I see all." A vision of the Space Station: a hound asleep on its floor wakes at its master's word,
 * looks up at the eye, and goes. Then the island again, and the Dragon's last light.
 */
public final class ObliteratorFreedScript implements CineScript {
    private static final ResourceLocation GLOW = GroidCinematics.id("textures/fx/glow.png");
    /** The seal's and the eye's size, in blocks; the body's scale; the scout's. */
    private static final double SEAL = 32, EYE = 14.5, BODY = 9, SCOUT = 2.6;

    private final ObliteratorBeats.Freed b = new ObliteratorBeats.Freed();
    // the stage, laid out once from the scene's own context (the same on every client)
    private Vec3 a, out, front, voidCam, eye, hall, player, meet;
    private Vec3 lastDragon, held;

    private void stage(SceneCtx c) {
        if (a != null) return;
        a = c.anchor;
        front = c.front;
        // away from the player and a little to one side: out over the void
        out = front.scale(-1).yRot((float) Math.toRadians(28));
        voidCam = a.add(out.scale(100)).add(0, 45, 0);
        eye = voidCam.add(out.scale(72)).add(0, 10, 0);
        // the hall of the vision: high over everything the island has
        hall = a.add(out.scale(30)).add(0, 75, 0);
        var p = Minecraft.getInstance().player;
        player = p != null ? p.getEyePosition() : a.add(front.scale(16)).add(0, 1.62, 0);
        // where the scout comes out: between the one who killed the Titan and the dying Dragon's light
        Vec3 toward = a.subtract(player).multiply(1, 0, 1);
        toward = toward.lengthSqr() < 1e-4 ? front.scale(-1) : toward.normalize();
        meet = player.add(toward.scale(8.5)).add(0, 0.4, 0);
    }

    private Vec3 dragon(SceneCtx c) {
        Entity e = c.subject();
        if (e != null && !e.isRemoved()) lastDragon = e.position().add(0, 2.5, 0);
        return lastDragon != null ? lastDragon : a.add(0, 6, 0);
    }

    private static Vec3 cam(Vec3 base, Vec3 dir, double d, double h) {
        return base.add(dir.scale(d)).add(0, h, 0);
    }

    private static Shot shot(Vec3 eye, Vec3 look, double fov, double roll, boolean cut) {
        return new Shot(eye, look, (float) fov, (float) roll, cut).asFree();
    }

    private static double ease(double k) {
        return ObliteratorFx.smooth(k);
    }

    private static double k(int t, int from, int to) {
        return Mth.clamp((t - from) / (double) Math.max(1, to - from), 0, 1);
    }

    // ------------------------------------------------------------------ the scout's flight

    /** The scout {@code k} (0..1) of the way from the body to the island: out of the chest, a long arc, and in. */
    private double scoutK(double time) {
        return Mth.clamp((time - b.scout - 0.1 * (b.arrive - b.scout)) / (0.9 * (b.arrive - b.scout)), 0, 1);
    }

    /** The orbit round the body while it is built, {@code s} (0..1) round it. */
    private Vec3 orbit(double s) {
        Vec3 from = eye.subtract(voidCam).multiply(1, 0, 1).normalize();
        return eye.subtract(from.yRot((float) Math.toRadians(Mth.lerp(s, -18, 38))).scale(Mth.lerp(s, 66, 58))).add(0, Mth.lerp(s, -22, -8), 0);
    }

    private Vec3 flight(double k) {
        Vec3 start = eye.add(0, -3, 0), d = meet.subtract(start);
        Vec3 side = new Vec3(-d.z, 0, d.x).normalize();
        double s = ease(k), arc = Math.sin(Math.PI * s);
        return start.add(d.scale(s)).add(0, 26 * arc, 0).add(side.scale(18 * arc * (1 - 0.5 * s)));
    }

    // ------------------------------------------------------------------ the camera

    @Override
    public @Nullable Shot shot(SceneCtx c) {
        stage(c);
        int t = c.t();
        Vec3 d = dragon(c);
        if (t < 48) {
            // the Dragon, from the island, low: it hangs in its own light and begins to come apart
            double k = k(t, 0, 48);
            return shot(cam(d, front.yRot((float) Math.toRadians(Mth.lerp(k, -34, 6))), Mth.lerp(k, 24, 15), Mth.lerp(k, -6, 1)), d, Mth.lerp(k, 62, 50), 0, t <= 0);
        }
        if (t < b.climb) {
            // closer, from the side, as the light comes out of it
            double k = k(t, 48, b.climb);
            return shot(cam(d, front.yRot((float) Math.toRadians(Mth.lerp(k, 62, 96))), Mth.lerp(k, 15, 11), Mth.lerp(k, 3, 6)), d.add(0, 0.5, 0), Mth.lerp(k, 52, 44), Mth.lerp(k, 0, 2), t == 48);
        }
        if (t < b.voidAt) {
            // up and out: the camera leaves it, over the island and past it into the black; the Dragon's light is a star behind
            double k = k(t, b.climb, b.voidAt), s = ease(k);
            Vec3 pos = a.add(out.scale(Mth.lerp(s, 11, 100))).add(0, Mth.lerp(s, 7, 45), 0);
            Vec3 look = d.lerp(eye, ease(Mth.clamp((k - 0.5) * 2.0, 0, 1)));
            return shot(pos, look, Mth.lerp(s, 46, 60), 0, false);
        }
        // the void: the seal, far off, and the camera creeping at it
        double push = 20 * ease(k(t, b.voidAt, b.open)) + 18 * ease(k(t, b.open, b.shatter)) - 22 * ease(k(t, b.shatter, b.shatter + 26));
        if (t < b.rule) {
            double fov = Mth.lerp(ease(k(t, b.seal, b.open)), 58, 50) - 8 * ease(k(t, b.open, b.shatter)) + 18 * ease(k(t, b.shatter, b.shatter + 18));
            // after the break the camera is thrown back from it
            double drift = 3.5 * Math.sin(t * 0.021);
            return shot(cam(voidCam, out, push, drift), eye.add(0, 0.5, 0), fov, 1.2 * Math.sin(t * 0.017), false);
        }
        if (t < b.scout) {
            // the End claimed: a slow orbit round the body as it is built, from low down, so that it towers
            double k = k(t, b.rule, b.scout), s = ease(k);
            return shot(orbit(s), eye.add(0, Mth.lerp(s, -14, -6), 0), Mth.lerp(s, 66, 58), Mth.lerp(s, -3, 2), t == b.rule);
        }
        if (t < b.arrive) {
            // the scout: held on the body as the small eye tears loose of it, then after it, across the void and in
            double k = k(t, b.scout, b.arrive), m = scoutK(t);
            Vec3 w = flight(m), tan = flight(Math.min(1, m + 0.03)).subtract(flight(Math.max(0, m - 0.03))).normalize();
            Vec3 chase = w.subtract(tan.scale(Mth.lerp(ease(m), 8, 13))).add(0, 2.8, 0).add(new Vec3(-tan.z, 0, tan.x).scale(2.6));
            double blend = ease(k(t, b.scout + 14, b.scout + 44));
            Vec3 pos = orbit(1).lerp(chase, blend);
            Vec3 look = eye.add(0, -4, 0).lerp(w, ease(k(t, b.scout, b.scout + 14))).lerp(flight(Math.min(1, m + 0.07)).add(tan.scale(14)), blend);
            return shot(pos, look, Mth.lerp(k, 56, 60) + 10 * blend, 4 * Math.sin(m * 6) * blend, false);
        }
        if (t < b.hound - 4) {
            // you: where you stand, looking at it, and it looks at you. It comes in, and the lens closes on its eye
            double k = k(t, b.arrive, b.hound - 40), s = ease(k);
            double near = Mth.lerp(s, 8.5, 3.2);
            Vec3 toward = meet.subtract(player).normalize();
            Vec3 at = player.add(toward.scale(near)).add(0, 0.4 * (1 - s), 0);
            double fov = Mth.lerp(s, 62, 24);
            return shot(player, at, fov, 1.5 * Math.sin(t * 0.05) * (1 - s), t == b.arrive);
        }
        if (t < b.hound + 6) return shot(player, meet, 24, 0, false);
        // the vision: a hall of the Station, seen far off
        Vec3 pur = pursuerAt(t);
        if (t < b.wake) {
            // low over the floor towards the sleeping hound
            double k = k(t, b.hound, b.wake), s = ease(k);
            return shot(hall.add(-19 + 8 * s, 1.7 - 0.5 * s, 14 - 7 * s), hall.add(2, 0.8, 2), Mth.lerp(s, 60, 46), 0, t == b.hound);
        }
        if (t < b.order) {
            // it wakes: close, at its head
            double k = k(t, b.wake, b.order), s = ease(k);
            return shot(hall.add(2 - 4.5 * s, 1.2 + 0.9 * s, 2 + 6.5 - 1.2 * s), hall.add(2, 1.3 + 0.3 * s, 2), Mth.lerp(s, 46, 40), -2 + 2 * s, t == b.wake);
        }
        if (t < b.hunt) {
            // the order from the dark: up from the hound's face to the eye over the hall, which is looking down
            double k = k(t, b.order, b.hunt), s = ease(k);
            return shot(hall.add(-6, Mth.lerp(s, 1.2, 3.5), 9), hall.add(2, Mth.lerp(s, 1.6, 15), 2).lerp(hall.add(2, 22, 2), s * 0.5), Mth.lerp(s, 50, 70), 0, t == b.order);
        }
        if (t < b.home) {
            // it goes: a tracking shot down the road, the portal opening at its end
            double k = k(t, b.hunt, b.home), s = ease(k);
            return shot(pur.add(-10 + 14 * s, 1.5, 11 - 2 * s), pur.add(3, 1.2, 0), Mth.lerp(s, 62, 58), 3 * (1 - s), t == b.hunt);
        }
        // home: the island, the Dragon's last light, and far off in the black a small green eye, shutting
        double k = k(t, b.home, b.end), s = ease(k);
        Vec3 toward = a.subtract(player).multiply(1, 0, 1).normalize();
        return shot(player.add(0, 0.2, 0), d.lerp(a.add(out.scale(60)).add(0, 28, 0), s * 0.55), Mth.lerp(s, 60, 54), 0, t == b.home);
    }

    /** Where the vision's hound is, and at what pace: asleep, risen, then down the +x road. */
    private Vec3 pursuerAt(int t) {
        Vec3 home = hall.add(2, 0, 2);
        if (t < b.hunt + 4) return home;
        double k = k(t, b.hunt + 4, b.home - 6);
        return home.add(30 * k * k * (3 - 2 * k) * 1.0 + 6 * k, 0, -2 * k);
    }

    // ------------------------------------------------------------------ cues

    private static Vec3 cameraPos() {
        return Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
    }

    private static float line(String l, int t, int at) {
        return VoiceBank.level(ObliteratorBeats.BANK, l, t - at);
    }

    @Override
    public void tick(SceneCtx c, int t) {
        var mc = Minecraft.getInstance();
        if (mc.level == null) return;
        stage(c);
        RandomSource rnd = c.random(t);
        Vec3 d = dragon(c);
        // the Dragon's own death is held while this plays (it begins to burst at 180); the client's copy is held with it
        if (t < b.release && c.subject() instanceof EnderDragon dr) {
            dr.dragonDeathTime = Math.min(dr.dragonDeathTime, ObliteratorBeats.Freed.HOLD);
            if (dr.dragonDeathTime >= ObliteratorBeats.Freed.HOLD) {
                if (held == null) held = dr.position();
                dr.setPos(held);
                dr.xo = dr.xOld = held.x;
                dr.yo = dr.yOld = held.y;
                dr.zo = dr.zOld = held.z;
                dr.setDeltaMovement(Vec3.ZERO);
            }
        }
        CineFx.vignette(t < b.climb ? 0.35F : 0.5F);
        if (t == 0) {
            CineFx.fade(1F, 1F);
            CineFx.shake(d, 120, 0.7F, 40);
        }
        if (t == 1) CineFx.fade(0F, 0.07F);
        // the island: the Dragon coming apart
        if (t < b.climb) {
            if (t % 14 == 6) CineFx.shake(d, 120, 0.25F + 0.45F * ramp(t, 0, b.climb), 10);
            if (t % 3 == 0) ObliteratorFx.burst(d.add((rnd.nextDouble() - 0.5) * 8, (rnd.nextDouble() - 0.5) * 3, (rnd.nextDouble() - 0.5) * 8), 3, 0.12, rnd);
        }
        if (t == b.climb) CineSound.flat("minecraft:entity.ender_dragon.growl", 0.9F, 0.55F);
        // leaving: wind, and the light going small
        if (t == b.climb + 10) ObliteratorFx.flat("legendary_monsters:ominous_windup", 0.8F, 0.45F);
        if (t == b.voidAt) {
            ObliteratorFx.flat("minecraft:entity.warden.heartbeat", 1F, 0.4F);
            CineFx.vignette(0.6F);
        }
        if (t >= b.voidAt && t < b.rule && (t - b.voidAt) % 44 == 0) ObliteratorFx.flat("minecraft:entity.warden.heartbeat", 0.9F, 0.4F);
        // the seal
        if (t == b.seal) ObliteratorFx.flat("legendary_monsters:annihilation_laser_charge", 0.8F, 0.4F);
        if (t == b.dead) CineSound.line(ObliteratorBeats.BANK, "free_dead", eye, ObliteratorWakeScript.NAME, GREEN);
        if (t >= b.crack && t < b.open && t % 7 == 0) {
            CineFx.shake(cameraPos(), 40, 0.25F + 0.4F * ramp(t, b.crack, b.open), 8);
            ObliteratorFx.flat("minecraft:block.glass.break", 0.5F, 0.5F + 0.4F * rnd.nextFloat());
        }
        if (t == b.open) {
            ObliteratorFx.flat("legendary_monsters:the_warped_one_roar", 0.6F, 0.35F);
            CineFx.flash(0xBFFFC8, 0.35F, 0.05F);
            CineFx.shake(cameraPos(), 40, 0.7F, 40);
        }
        if (t == b.thanks) CineSound.line(ObliteratorBeats.BANK, "free_thanks", eye, ObliteratorWakeScript.NAME, GREEN);
        if (t >= b.thanks && t < b.shatter && t % 5 == 0) CineFx.shake(cameraPos(), 40, 0.12F + 0.3F * line("free_thanks", t, b.thanks), 6);
        if (t == b.shatter) {
            CineFx.flash(0xE6FFEA, 0.9F, 0.045F);
            CineFx.shake(cameraPos(), 60, 1.6F, 50);
            ObliteratorFx.flat("minecraft:entity.generic.explode", 1F, 0.4F);
            ObliteratorFx.flat("legendary_monsters:huge_energy_explosion", 1F, 0.45F);
            ObliteratorFx.flat("minecraft:entity.lightning_bolt.thunder", 0.8F, 0.5F);
        }
        // the End claimed: a body built round the eye
        if (t == b.rule) {
            CineSound.line(ObliteratorBeats.BANK, "free_rule", eye, ObliteratorWakeScript.NAME, GREEN);
            ObliteratorFx.flat("legendary_monsters:annihilation_laser_charge", 1.1F, 0.5F);
        }
        if (t >= b.rule && t < b.rule + ObliteratorBeats.SPAWN_ANIM && t % 8 == 0) {
            CineFx.shake(cameraPos(), 60, 0.2F + 0.45F * ramp(t, b.rule, b.rule + ObliteratorBeats.SPAWN_ANIM), 10);
            ObliteratorFx.at("legendary_monsters:soul_shield_smash", cameraPos().add(eye.subtract(cameraPos()).normalize().scale(10)), 1.0F, 0.5F + rnd.nextFloat() * 0.3F);
        }
        if (t == b.rule + ObliteratorBeats.SPAWN_ANIM) {
            CineFx.flash(0xBFFFC8, 0.5F, 0.07F);
            ObliteratorFx.flat("legendary_monsters:the_obliterator_short_roar", 1.1F, 0.5F);
            CineFx.shake(cameraPos(), 60, 1.2F, 34);
        }
        // the scout
        if (t == b.scout) {
            CineFx.flash(0xBFFFC8, 0.5F, 0.06F);
            ObliteratorFx.flat("legendary_monsters:wandering_eye_ambient", 1.2F, 0.5F);
            ObliteratorFx.flat("legendary_monsters:annihilation_laser_charge", 0.8F, 0.9F);
        }
        if (t > b.scout && t < b.arrive && t % 6 == 0) ObliteratorFx.flat("minecraft:entity.phantom.flap", 0.5F, 1.4F);
        if (t == b.scout + 18) ObliteratorFx.flat("minecraft:entity.firework_rocket.launch", 1F, 0.6F);
        if (t == b.arrive) {
            CineFx.fade(0F, 1F);
            CineFx.flash(0x0A0A0A, 0.0F, 0.2F);
            ObliteratorFx.flat("minecraft:entity.warden.heartbeat", 1F, 0.5F);
        }
        if (t >= b.arrive && t < b.see && (t - b.arrive) % 30 == 0) ObliteratorFx.flat("minecraft:entity.warden.heartbeat", 0.9F, 0.5F);
        if (t == b.stare) ObliteratorFx.flat("legendary_monsters:wandering_eye_ambient", 1.1F, 0.4F);
        if (t == b.see) {
            CineSound.line(ObliteratorBeats.BANK, "free_see", eye, ObliteratorWakeScript.NAME, GREEN);
            CineFx.shake(cameraPos(), 20, 0.5F, 30);
        }
        if (t == b.hound - 34) CineFx.fade(1F, 0.09F);
        // the vision
        if (t == b.hound) {
            CineFx.fade(0F, 0.07F);
            ObliteratorFx.flat("minecraft:ambient.cave", 0.8F, 0.5F);
        }
        if (t == b.wake) {
            ObliteratorFx.at("legendary_monsters:annihilation_laser_charge", hall.add(2, 1, 2), 1.4F, 1.1F);
            ObliteratorFx.at("minecraft:entity.wolf.growl", hall.add(2, 1, 2), 1.8F, 0.4F);
        }
        if (t == b.wake + 24) ObliteratorFx.at("minecraft:entity.wolf.growl", hall.add(2, 1, 2), 1.8F, 0.5F);
        if (t == b.order) CineSound.line(ObliteratorBeats.BANK, "free_pursuer", eye, ObliteratorWakeScript.NAME, GREEN);
        if (t >= b.order && t < b.hunt && t % 5 == 0) CineFx.shake(cameraPos(), 40, 0.1F + 0.3F * line("free_pursuer", t, b.order), 6);
        if (t == b.hunt) {
            CineFx.flash(0xBFFFC8, 0.35F, 0.07F);
            ObliteratorFx.at("minecraft:entity.wolf.howl", hall.add(2, 2, 2), 2F, 0.45F);
            ObliteratorFx.at("legendary_monsters:annihilation_laser_charge", hall.add(30, 2, 0), 1.6F, 0.7F);
        }
        if (t >= b.hunt + 4 && t < b.home - 6 && t % 4 == 0) ObliteratorFx.at("minecraft:entity.ravager.step", pursuerAt(t), 1.8F, 0.5F);
        if (t == b.home - 30) CineFx.fade(1F, 0.1F);
        // home
        if (t == b.home) {
            CineFx.fade(0F, 0.05F);
            ObliteratorFx.flat("minecraft:entity.ender_dragon.death", 0.7F, 0.8F);
        }
        if (t == b.release) {
            CineFx.flash(0xE6FFEA, 0.8F, 0.05F);
            CineFx.shake(d, 160, 1.0F, 40);
        }
        // its hound's legs, stepped by the clock
        if (t >= b.hunt + 4 && t < b.home - 4) {
            var p = ObliteratorActors.pursuer("frd_hound", "idle", t - b.hunt, t);
            if (p != null) ObliteratorActors.stride(p, 1F);
        }
    }

    // ------------------------------------------------------------------ the light

    @Override
    public void render(SceneCtx c, PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float partial) {
        stage(c);
        float time = c.time(partial);
        if (time < b.voidAt + 80) renderDragonLight(pose, buffers, cam, c, time);
        if (time >= b.climb + 10 && time < b.hound - 30) renderVoid(pose, buffers, cam, partial, time);
        if (time >= b.hound - 2 && time < b.home) renderHall(pose, buffers, cam, partial, time);
        if (time >= b.arrive && time < b.hound) renderScoutClose(pose, buffers, cam, partial, time);
        if (time >= b.home) renderHome(pose, buffers, cam, partial, time);
    }

    private static int col(int rgb, float a) {
        return Draw.argb(a, (rgb >> 16 & 255) / 255F, (rgb >> 8 & 255) / 255F, (rgb & 255) / 255F);
    }

    /** The Dragon's light: what is left of it, a violet-white star that goes out over the island as the camera leaves, and a thread of it climbing. */
    private void renderDragonLight(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, SceneCtx c, float time) {
        Vec3 d = dragon(c);
        float on = ramp(time, b.climb - 30, b.climb + 20) * (1F - ramp(time, b.voidAt + 20, b.voidAt + 80));
        if (on <= 0.01F) return;
        VertexConsumer vc = buffers.getBuffer(CineRenderTypes.additive(GLOW));
        float pulse = 0.85F + 0.15F * Mth.sin(time * 0.2F);
        Draw.billboard(vc, pose, cam, d, 26F * pulse, 0, Draw.argb(0.35F * on, 0.75F, 0.35F, 1F));
        Draw.billboard(vc, pose, cam, d, 11F * pulse, 0, Draw.argb(0.8F * on, 0.95F, 0.85F, 1F));
        Draw.billboard(vc, pose, cam, d, 4F, 0, Draw.argb(1F * on, 1F, 1F, 1F));
        buffers.endBatch(CineRenderTypes.additive(GLOW));
        var g = buffers.getBuffer(CineRenderTypes.glow());
        int top = Draw.argb(0F, 0.7F, 0.3F, 1F), foot = Draw.argb(0.55F * on, 0.9F, 0.7F, 1F);
        for (int i = 0; i < 2; i++) {
            Vec3 side = i == 0 ? new Vec3(1, 0, 0) : new Vec3(0, 0, 1);
            Draw.quad(g, pose, cam, d.subtract(side.scale(1.6)), d.add(side.scale(1.6)), d.add(0, 160, 0).add(side.scale(0.4)), d.add(0, 160, 0).subtract(side.scale(0.4)), foot, foot, top, top);
        }
        buffers.endBatch(CineRenderTypes.glow());
    }

    /** Specks of light hung in the black round {@code c}: the only thing in it that shows the camera is moving. */
    private static void motes(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, Vec3 c, float time, int n, double spread, float alpha) {
        if (alpha <= 0.01F) return;
        VertexConsumer vc = buffers.getBuffer(CineRenderTypes.additive(GLOW));
        for (int i = 0; i < n; i++) {
            RandomSource r = RandomSource.create(i * 7919L + 13);
            double ang = r.nextDouble() * Math.PI * 2 + time * 0.0015 * (1 + r.nextDouble()), rad = Math.sqrt(r.nextDouble()) * spread;
            Vec3 p = c.add(Math.cos(ang) * rad, (r.nextDouble() - 0.5) * spread * 0.5 + Math.sin(time * 0.01 + i) * 1.5, Math.sin(ang) * rad);
            float tw = 0.55F + 0.45F * Mth.sin(time * (0.05F + 0.04F * r.nextFloat()) + i);
            Draw.billboard(vc, pose, cam, p, 0.25F + 0.5F * r.nextFloat(), 0, col(r.nextBoolean() ? GREEN : 0xD8FFE0, alpha * tw * 0.7F));
        }
        buffers.endBatch(CineRenderTypes.additive(GLOW));
    }

    /** A shock ring standing in the plane across {@code normal}: {@code r} out, {@code w} thick. */
    private static void ringPlane(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, Vec3 c, Vec3 normal, double r, double w, float alpha) {
        if (alpha <= 0.01F || r < 0.2) return;
        Vec3 n = normal.normalize();
        Vec3 u = Math.abs(n.y) > 0.9 ? new Vec3(1, 0, 0) : new Vec3(0, 1, 0).cross(n).normalize(), v = n.cross(u).normalize();
        VertexConsumer g = buffers.getBuffer(CineRenderTypes.glow());
        int none = col(GREEN, 0), hot = col(0xE6FFEA, alpha), mid = col(GREEN, 0.5F * alpha);
        int seg = 64;
        for (int i = 0; i < seg; i++) {
            double a0 = Math.PI * 2 * i / seg, a1 = Math.PI * 2 * (i + 1) / seg;
            Vec3 i0 = c.add(u.scale(Math.cos(a0) * (r - w))).add(v.scale(Math.sin(a0) * (r - w))), i1 = c.add(u.scale(Math.cos(a1) * (r - w))).add(v.scale(Math.sin(a1) * (r - w)));
            Vec3 o0 = c.add(u.scale(Math.cos(a0) * r)).add(v.scale(Math.sin(a0) * r)), o1 = c.add(u.scale(Math.cos(a1) * r)).add(v.scale(Math.sin(a1) * r));
            Vec3 e0 = c.add(u.scale(Math.cos(a0) * (r + w * 0.4))).add(v.scale(Math.sin(a0) * (r + w * 0.4))), e1 = c.add(u.scale(Math.cos(a1) * (r + w * 0.4))).add(v.scale(Math.sin(a1) * (r + w * 0.4)));
            Draw.quad(g, pose, cam, i0, i1, o1, o0, none, none, hot, hot);
            Draw.quad(g, pose, cam, o0, o1, e1, e0, hot, hot, none, none);
            Draw.quad(g, pose, cam, i0, i1, o1, o0, mid, mid, mid, mid);
        }
        buffers.endBatch(CineRenderTypes.glow());
    }

    private void renderVoid(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float partial, float time) {
        Vec3 toCam = voidCam.subtract(eye).normalize();
        // the dust of the void round the camera's path and round the seal
        motes(pose, buffers, cam, voidCam.add(out.scale(40)), time, 70, 90, ramp(time, b.climb + 10, b.voidAt) * (1F - ramp(time, b.scout + 40, b.arrive)));
        motes(pose, buffers, cam, eye, time, 40, 70, ramp(time, b.seal, b.open));
        float sealA = ramp(time, b.voidAt - 40, b.voidAt + 40) * (1F - ramp(time, b.shatter + 4, b.shatter + 26));
        float crack = Math.max(ramp(time, b.crack, b.open + 10) * 0.55F, ramp(time, b.shatter - 3, b.shatter + 12));
        float spin = time * 0.014F;
        float pulseThanks = line("free_thanks", (int) time, b.thanks), pulseRule = line("free_rule", (int) time, b.rule), pulseDead = line("free_dead", (int) time, b.dead);
        // the Builders' seal, three rings standing across the eye, turning against each other
        ObliteratorLight.seal(pose, buffers, cam, eye, toCam, SEAL, spin, 0.85F * sealA * (0.9F + 0.2F * pulseDead), crack);
        ObliteratorLight.seal(pose, buffers, cam, eye.add(toCam.scale(-3)), toCam, SEAL * 0.62, -spin * 1.4F, 0.6F * sealA, crack * 1.2F);
        // its eye: shut until it opens, then looking at you; it swells with each word
        float open = 0.05F + 0.95F * ramp(time, b.open, b.open + 54);
        float eyeA = ramp(time, b.voidAt - 30, b.voidAt + 50) * (1F - ramp(time, b.scout + 4, b.scout + 20));
        float pulse = Math.max(pulseThanks, Math.max(pulseRule, line("free_see", (int) time, b.see)));
        double er = EYE * (1 + 0.07 * pulse) * (1 + 0.5 * ramp(time, b.shatter, b.shatter + 10) * (1F - ramp(time, b.shatter + 10, b.shatter + 40)));
        ObliteratorFx.eye(pose, buffers, cam, eye, voidCam, er, open, eyeA * (0.85F + 0.15F * pulse), time);
        // the break: rings across the void, and lightning to all sides
        for (int i = 0; i < 3; i++) {
            float age = time - b.shatter - i * 8;
            if (age < 0 || age > 60) continue;
            float kk = age / 60F;
            ringPlane(pose, buffers, cam, eye, toCam, 6 + 150 * (1F - (1F - kk) * (1F - kk)), 5 * (1F - kk) + 0.5, 0.95F * (1F - kk));
        }
        if (time >= b.shatter && time < b.shatter + 36) {
            for (int i = 0; i < 7; i++) {
                RandomSource r = RandomSource.create((long) (time * 0.5F) * 31 + i * 101L);
                Vec3 dir = new Vec3(r.nextGaussian(), r.nextGaussian() * 0.7, r.nextGaussian()).normalize();
                ObliteratorLight.lightning(pose, buffers, cam, eye, eye.add(dir.scale(40 + r.nextDouble() * 50)), (long) (time * 0.5F) * 17 + i, 0.5, 0.9F * (1F - ramp(time, b.shatter + 16, b.shatter + 36)));
            }
        }
        // its body: built round the eye out of the dark (its own spawn animation), towering
        if (time >= b.rule - 4) {
            int since = (int) time - b.rule;
            String anim = since >= b.scout - b.rule - 6 ? "roar_teleport" : since >= ObliteratorBeats.SPAWN_ANIM ? "idle" : "spawn";
            var m = ObliteratorActors.body("frd_body", anim, anim.equals("spawn") ? since : anim.equals("idle") ? since - ObliteratorBeats.SPAWN_ANIM : since - (b.scout - b.rule - 6), time);
            if (m != null) {
                float on = ramp(time, b.rule, b.rule + 20);
                Vec3 feet = eye.add(0, -2.5 * BODY, 0);
                float yaw = ObliteratorActors.yawToward(feet, voidCam);
                // the lit, solid body, a green glow through it as it assembles
                if (on > 0.02F) ObliteratorActors.draw(pose, buffers, cam, partial, m, feet, yaw, 0, (float) (BODY * (0.4 + 0.6 * on)), LightTexture.pack(15, 4));
                float flare = ramp(time, b.rule, b.rule + ObliteratorBeats.SPAWN_ANIM) * (1F - ramp(time, b.scout, b.scout + 30));
                VertexConsumer vc = buffers.getBuffer(CineRenderTypes.additive(GLOW));
                Draw.billboard(vc, pose, cam, eye, (float) (22 + 8 * pulseRule), 0, col(GREEN, 0.28F * flare));
                buffers.endBatch(CineRenderTypes.additive(GLOW));
                int n = (int) (6 * ramp(time, b.rule + 10, b.rule + 120));
                for (int i = 0; i < n; i++) {
                    RandomSource r = RandomSource.create((long) (time * 0.4F) * 13 + i * 7907L);
                    Vec3 dir = new Vec3(r.nextGaussian(), r.nextGaussian() * 0.5, r.nextGaussian()).normalize();
                    ObliteratorLight.lightning(pose, buffers, cam, eye, eye.add(dir.scale(30 + r.nextDouble() * 60)), (long) (time * 0.4F) * 29 + i, 0.35, 0.7F * flare);
                }
            }
        }
        // the scout: a small eye out of the chest, a streak of light behind it
        if (time >= b.scout - 6 && time < b.arrive + 4) {
            float k = (float) scoutK(time);
            Vec3 w = flight(k);
            var e = ObliteratorActors.eye("frd_scout", time);
            if (e != null) {
                Vec3 look = flight(Math.min(1F, k + 0.03F));
                float s = (float) (SCOUT * (0.5 + 0.5 * ramp(time, b.scout, b.scout + 16)));
                ObliteratorActors.draw(pose, buffers, cam, partial, e, w.add(0, -0.6 * s, 0), ObliteratorActors.yawToward(w, look), 0, s, LightTexture.pack(15, 4));
                VertexConsumer vc = buffers.getBuffer(CineRenderTypes.additive(GLOW));
                Draw.billboard(vc, pose, cam, w, 9F, 0, col(GREEN, 0.55F));
                for (int i = 1; i <= 14; i++) Draw.billboard(vc, pose, cam, flight(Math.max(0, k - i * 0.012F)), 6F * (1F - i / 15F), 0, col(GREEN, 0.45F * (1F - i / 15F)));
                buffers.endBatch(CineRenderTypes.additive(GLOW));
            }
        }
    }

    /** You, and it before you: the scout in its own skin, hanging in the air with the island behind it. */
    private void renderScoutClose(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float partial, float time) {
        var e = ObliteratorActors.eye("frd_scout", time);
        if (e == null) return;
        float k = ramp(time, b.arrive, b.hound - 40);
        float s = (float) SCOUT * (0.9F + 0.1F * Mth.sin(time * 0.08F)) * (1F + 0.06F * line("free_see", (int) time, b.see));
        Vec3 toward = meet.subtract(player).normalize();
        Vec3 at = meet.add(0, 0.3 * Mth.sin(time * 0.05F), 0).subtract(toward.scale(5.3 * k));
        ObliteratorActors.draw(pose, buffers, cam, partial, e, at.add(0, -0.6 * s * 0.5, 0), ObliteratorActors.yawToward(at, player), 0, s * 0.8F, LightTexture.pack(15, 4));
        VertexConsumer vc = buffers.getBuffer(CineRenderTypes.additive(GLOW));
        Draw.billboard(vc, pose, cam, at, 4F + 2F * k, 0, col(GREEN, 0.3F + 0.2F * k));
        buffers.endBatch(CineRenderTypes.additive(GLOW));
    }

    private void renderHall(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float partial, float time) {
        float on = ramp(time, b.hound - 2, b.hound + 20) * (1F - ramp(time, b.home - 36, b.home - 8));
        Vec3 floor = hall.add(0, 0.05, 0);
        motes(pose, buffers, cam, hall.add(0, 6, 0), time, 50, 40, on * 0.6F);
        ObliteratorLight.seal(pose, buffers, cam, floor, new Vec3(0, 1, 0), 15, time * 0.01F, 0.7F * on, 0F);
        ObliteratorLight.seal(pose, buffers, cam, floor.add(0, 0.02, 0), new Vec3(0, 1, 0), 30, -time * 0.006F, 0.35F * on, 0.15F);
        // the roads out of it, running; the +x road lights when the hound goes
        ObliteratorLight.floorLines(pose, buffers, cam, hall, 34, ramp(time, b.hound, b.wake + 30), 0.55F * on, time);
        float run = ramp(time, b.hunt, b.hunt + 24);
        if (run > 0) ObliteratorLight.floorLines(pose, buffers, cam, hall, 36, run, 0.5F * on, time);
        // the hall's dark: pillars of green light far out round it
        for (int i = 0; i < 8; i++) {
            double ang = Math.PI * 2 * i / 8 + 0.2;
            ObliteratorFx.beam(pose, buffers, cam, hall.add(Math.cos(ang) * 31, 0, Math.sin(ang) * 31), 30, 0.55, 0.28F * on, time + i * 9);
        }
        // the hound: asleep, then up, then gone down the road
        String mode = time < b.wake ? "sleep" : "awaken";
        int since = (int) (time - (time < b.wake ? b.hound : b.wake));
        if (time >= b.wake + 36) mode = "idle";
        var p = ObliteratorActors.pursuer("frd_hound", mode, mode.equals("sleep") ? since : mode.equals("awaken") ? since : (int) time - b.wake - 36, time);
        if (p != null) {
            Vec3 at = pursuerAt((int) time);
            float yaw = time < b.hunt + 4 ? ObliteratorActors.yawToward(at, hall.add(-30, 0, 30)) : ObliteratorActors.yawToward(at, at.add(1, 0, 0));
            // a look up at the eye as it is spoken to
            if (time >= b.order - 6 && time < b.hunt + 2) yaw = ObliteratorActors.yawToward(at, hall.add(-4, 0, 0));
            float vis = 1F - ramp(time, b.home - 22, b.home - 8);
            if (vis > 0.02F) ObliteratorActors.draw(pose, buffers, cam, partial, p, at, yaw, 0, 1.15F, LightTexture.pack(13, 4));
        }
        // the master: an eye over the hall, which opens to give its order
        float eyeOpen = ramp(time, b.order - 14, b.order + 20) * (1F - ramp(time, b.hunt + 20, b.hunt + 50));
        float lp = line("free_pursuer", (int) time, b.order);
        Vec3 eyeAt = hall.add(-4, 24, 0);
        ObliteratorFx.eye(pose, buffers, cam, eyeAt, hall.add(2, 1, 2), 12 * (1 + 0.05 * lp), eyeOpen, eyeOpen * (0.8F + 0.2F * lp), time);
        // the portal at the end of the road
        float pk = ramp(time, b.hunt + 4, b.hunt + 30) * (1F - ramp(time, b.home - 20, b.home - 6));
        ObliteratorFx.portal(pose, buffers, cam, hall.add(34, 0, 0), hall, 5, pk, time);
        if (time >= b.hunt && time < b.hunt + 40) ringPlane(pose, buffers, cam, hall.add(2, 0.1, 2), new Vec3(0, 1, 0), 2 + 40 * ramp(time, b.hunt, b.hunt + 40), 2.5, 0.8F * (1F - ramp(time, b.hunt, b.hunt + 40)));
    }

    private void renderHome(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float partial, float time) {
        // far out in the black, a small green eye, shutting
        Vec3 at = a.add(out.scale(60)).add(0, 28, 0);
        float open = 1F - ramp(time, b.release + 20, b.end - 6);
        float on = ramp(time, b.home, b.home + 20);
        ObliteratorFx.eye(pose, buffers, cam, at, player, 6, open * on, on * (0.5F + 0.5F * open), time);
    }

    // ------------------------------------------------------------------ the sky

    @Override
    public @Nullable Fog fog(SceneCtx c, float partial) {
        float time = c.time(partial);
        // the world falls away as the camera leaves it; the vision is a hall in the dark with nothing behind it
        float k = ramp(time, b.climb + 30, b.voidAt) * (1F - ramp(time, b.arrive - 2, b.arrive + 4)) + ramp(time, b.hound - 2, b.hound + 6) * (1F - ramp(time, b.home - 4, b.home));
        if (k <= 0.01F) return null;
        boolean hall = time >= b.hound - 2 && time < b.home;
        return new Fog(Math.min(1F, k), hall ? 58 : 160, 0.0F, 0.015F, 0.008F);
    }

    @Override
    public void end(SceneCtx c) {
        CineFx.vignette(0);
        CineFx.fade(0F, 0.1F);
        ObliteratorActors.forget();
        ObliteratorStage.forget();
    }
}
