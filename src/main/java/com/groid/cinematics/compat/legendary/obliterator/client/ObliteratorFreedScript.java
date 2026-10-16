package com.groid.cinematics.compat.legendary.obliterator.client;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.cinema.client.CineFx;
import com.groid.cinematics.cinema.client.CineScript;
import com.groid.cinematics.cinema.client.CineSound;
import com.groid.cinematics.cinema.client.SceneCtx;
import com.groid.cinematics.cinema.client.Shot;
import com.groid.cinematics.cinema.fx.CineRenderTypes;
import com.groid.cinematics.cinema.fx.Draw;
import com.groid.cinematics.cinema.fx.Ember;
import com.groid.cinematics.compat.legendary.obliterator.ObliteratorBeats;
import com.groid.cinematics.cinema.scene.VoiceBank;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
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

import static com.groid.cinematics.compat.legendary.obliterator.client.ObliteratorFx.GREEN;
import static com.groid.cinematics.compat.legendary.obliterator.client.ObliteratorFx.ramp;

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
    private static final double SEAL = 60, EYE = 44, BODY = 9, SCOUT = 2.6;
    /** How far past the camera's start the eye hangs: far enough that it fills the black like a sky. */
    private static final double EYE_DIST = 118;

    /** It is not named here: whoever speaks is only ??? until the Door. */
    private static final Component UNKNOWN = Component.translatable("cine.groidcinematics.obliterator.unknown");

    private final ObliteratorBeats.Freed b = new ObliteratorBeats.Freed();
    // the stage, laid out once from the scene's own context (the same on every client)
    private Vec3 a, out, front, voidCam, eye, hall, player, meet, flat, scoutEnd, holo;
    private Vec3 lastDragon, held;

    private void stage(SceneCtx c) {
        if (a != null) return;
        a = c.anchor;
        front = c.front;
        // away from the player and a little to one side: out over the void
        out = front.scale(-1).yRot((float) Math.toRadians(28));
        voidCam = a.add(out.scale(100)).add(0, 45, 0);
        eye = voidCam.add(out.scale(EYE_DIST)).add(0, 14, 0);
        // the hall of the vision: high over everything the island has
        hall = a.add(out.scale(30)).add(0, 75, 0);
        holo = hall.add(-4, 0, 7);
        var p = Minecraft.getInstance().player;
        player = p != null ? p.getEyePosition() : a.add(front.scale(16)).add(0, 1.62, 0);
        // where the scout comes out: between the one who killed the Titan and the dying Dragon's light
        Vec3 toward = a.subtract(player).multiply(1, 0, 1);
        toward = toward.lengthSqr() < 1e-4 ? front.scale(-1) : toward.normalize();
        // high over the island, where its scout comes out: above the horizon, so the lens looks up at it into the black and never down at the ground
        flat = toward;
        meet = player.add(toward.scale(8.5)).add(0, 4.2, 0);
        scoutEnd = player.add(toward.scale(3.2)).add(0, 2.2, 0);
    }

    /** Your own body is in the shots where it is analysed: the beam on you, and the lens's view of you. */
    @Override
    public boolean showSelf(SceneCtx c) {
        int t = c.t();
        return t >= b.skyLook - 2 && t < b.hound - 30;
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

    private static double k(double t, int from, int to) {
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
        return eye.subtract(from.yRot((float) Math.toRadians(Mth.lerp(s, -18, 38))).scale(Mth.lerp(s, 104, 92))).add(0, Mth.lerp(s, -30, -12), 0);
    }

    private Vec3 flight(double k) {
        Vec3 start = eye, d = meet.subtract(start);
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
            return shot(orbit(s), eye.add(0, Mth.lerp(s, -3, 0), 0), Mth.lerp(s, 62, 54), Mth.lerp(s, -3, 2), t == b.rule);
        }
        if (t < b.arrive) {
            // the scout: held on the body as the small eye tears loose of it, then after it, across the void and in
            double k = k(t, b.scout, b.arrive), m = scoutK(t);
            Vec3 w = flight(m), tan = flight(Math.min(1, m + 0.03)).subtract(flight(Math.max(0, m - 0.03))).normalize();
            Vec3 chase = w.subtract(tan.scale(Mth.lerp(ease(m), 8, 13))).add(0, 2.8, 0).add(new Vec3(-tan.z, 0, tan.x).scale(2.6));
            double blend = ease(k(t, b.scout + 14, b.scout + 44));
            Vec3 pos = orbit(1).lerp(chase, blend);
            Vec3 look = eye.lerp(w, ease(k(t, b.scout, b.scout + 14))).lerp(flight(Math.min(1, m + 0.07)).add(tan.scale(14)), blend);
            return shot(pos, look, Mth.lerp(k, 56, 60) + 10 * blend, 4 * Math.sin(m * 6) * blend, false);
        }
        if (t < b.skyLook - 4) {
            // you: where you stand, looking up at it, and it looks down at you. It comes in, and the lens closes on its eye
            double k = k(t, b.arrive, b.skyLook - 40), s = ease(k);
            double near = Mth.lerp(s, 8.5, 3.2);
            Vec3 at = player.add(flat.scale(near)).add(0, Mth.lerp(s, 4.2, 2.2), 0);
            double fov = Mth.lerp(s, 62, 24);
            return shot(player, at, fov, 1.5 * Math.sin(t * 0.05) * (1 - s), t == b.arrive);
        }
        if (t < b.pov) {
            // behind you, low, the lens rising over your shoulder past the scout to the eye in the sky, which has opened over the island and is painting you
            double k = k(t, b.skyLook, b.pov), s = ease(k);
            Vec3 pos = player.subtract(flat.scale(4.2 - 1.2 * s)).add(0, -0.4 + 0.5 * s, 0).add(new Vec3(-flat.z, 0, flat.x).scale(1.4 * (1 - s)));
            Vec3 look = player.add(flat.scale(3)).add(0, 0.6, 0).lerp(skyEye(), ease(k(t, b.skyLook + 8, b.pov - 6)) * 0.9);
            return shot(pos, look, Mth.lerp(s, 66, 72), 1.5 * Math.sin(t * 0.03), t == b.skyLook);
        }
        if (t < b.hound + 6) {
            // its own view of you: from where the scout hangs, the lens sweeps you head to foot and back, then closes on your face and holds
            Vec3 lens = scoutEnd.add(0, 0.35, 0);
            double sweep = k(t, b.pov, b.lock), hold = k(t, b.lock, b.mark);
            double down = Math.sin(Math.PI * ease(sweep));
            Vec3 face = player.add(0, 0.05, 0), feet = player.add(0, -1.5, 0);
            Vec3 look = face.lerp(feet, down).lerp(face.add(0, 0.1, 0), ease(hold));
            double fov = Mth.lerp(ease(sweep), 52, 46) - 14 * ease(hold) - 4 * ease(k(t, b.mark, b.hound));
            return shot(lens.lerp(player.add(flat.scale(2.2)).add(0, 0.9, 0), 0.25 * ease(hold)), look, fov, 1.2 * Math.sin(t * 0.045) * (1 - ease(hold)), t == b.pov);
        }
        // the vision: a hall of the Station, seen far off
        Vec3 pur = pursuerAt(t), home = hall.add(2, 0, 2), f = faceDir(), side = new Vec3(-f.z, 0, f.x);
        if (t < b.face) {
            // low over the floor, creeping at the dormant hound: kneeling on its sword, helm bowed
            double k = k(t, b.hound, b.face), s = ease(k);
            return shot(hall.add(-19 + 9 * s, 1.7 - 0.6 * s, 14 - 7 * s), home.add(0, 1.1 + 0.5 * s, 0), Mth.lerp(s, 60, 46), 0, t == b.hound);
        }
        if (t < b.wake) {
            // its face: the helm filling the frame, dark, the lens creeping in; the eyes light inside it
            double k = k(t, b.face, b.wake), s = ease(k);
            Vec3 hd = headAt(t);
            double dist = Mth.lerp(s, 6.0, 4.4) - 0.8 * ease(k(t, b.ignite, b.wake));
            Vec3 at = hd.add(f.scale(dist)).add(side.scale(Mth.lerp(s, 1.0, 0.25))).add(0, -0.25 + 0.2 * s, 0);
            return shot(at, hd.add(0, 0.05, 0), Mth.lerp(s, 34, 24), 1.2 * (1 - s), t == b.face);
        }
        if (t < b.quarry) {
            // it stands: the lens falls back and cranes up as it rises to its full height
            double k = k(t, b.wake, b.quarry), s = ease(k);
            Vec3 hd = headAt(t);
            Vec3 from = hd.add(f.scale(2.0)).add(side.scale(0.25)).add(0, 0.1, 0), to = home.add(f.scale(8.5)).add(side.scale(3.0)).add(0, 0.8, 0);
            return shot(from.lerp(to, s), hd.add(0, -0.7 * s, 0), Mth.lerp(s, 22, 50), -2 * s, false);
        }
        if (t < b.order) {
            // shown its quarry: first the likeness it is given, standing in the hall; then the hound's helm, turning to it
            double k = k(t, b.quarry, b.order);
            double cut = 0.5;
            if (k < cut) {
                double s = ease(k / cut);
                Vec3 h2 = holo.add(0, 1.0, 0);
                Vec3 pos = h2.add(Vec3.directionFromRotation(0, (float) Mth.lerp(s, 200, 250)).scale(Mth.lerp(s, 7.5, 5.8))).add(0, 0.6, 0);
                return shot(pos, h2.add(0, 0.1, 0), Mth.lerp(s, 52, 44), 1.4 * (1 - s), t == b.quarry);
            }
            double s = ease((k - cut) / (1 - cut));
            Vec3 hd = headAt(t), towardHolo = holo.subtract(hd).multiply(1, 0, 1).normalize(), sd = new Vec3(-towardHolo.z, 0, towardHolo.x);
            Vec3 pos = hd.add(towardHolo.scale(2.2 - 0.5 * s)).add(sd.scale(3.6 - 1.4 * s)).add(0, -0.3 + 0.3 * s, 0);
            return shot(pos, hd.add(0, 0.05, 0), Mth.lerp(s, 46, 34), -1.0 * s, k - cut < 0.02);
        }
        if (t < b.hunt) {
            // the order from the dark: up from the hound's face to the eye over the hall, which is looking down
            double k = k(t, b.order, b.hunt), s = ease(k);
            return shot(hall.add(-6, Mth.lerp(s, 1.2, 3.5), 9), hall.add(2, Mth.lerp(s, 2.2, 15), 2).lerp(hall.add(2, 22, 2), s * 0.5), Mth.lerp(s, 50, 70), 0, t == b.order);
        }
        if (t < b.hunt + RUN) {
            // it takes its stance: low and close at its side, the blade drawn across, the lens pushing in
            double k = k(t, b.hunt, b.hunt + RUN), s = ease(k);
            return shot(pur.add(-6.5 + 2 * s, 0.9 + 0.3 * s, 5.5 - 1.5 * s), pur.add(0.4, 2.3 - 0.2 * s, 0), Mth.lerp(s, 52, 40), 2 * (1 - s), t == b.hunt);
        }
        if (t < b.home) {
            // the run: from just behind the portal, the road coming at the lens, the hound growing out of the dark and diving through
            double k = k(t, b.hunt + RUN, b.hunt + GONE), s = ease(k);
            Vec3 gate = hall.add(34, 0, 0);
            if (t >= b.hunt + GONE - 6) {
                double q = k(t, b.hunt + GONE - 6, b.home);
                return shot(gate.add(Mth.lerp(ease(q), 7, 15), 2.0 + 1.5 * ease(q), 3.5), gate.add(0, 4.8, 0), Mth.lerp(ease(q), 40, 54), 0, false);
            }
            return shot(gate.add(7, 1.3, 3.5 - 2.5 * s), pur.add(0, 1.9, 0).lerp(gate.add(0, 2.6, 0), s * s * 0.4), Mth.lerp(s, 62, 38), 2.5 * Math.sin(t * 0.7) * s * (1 - s), t == b.hunt + RUN);
        }
        // home: the island, the Dragon's last light, and far off in the black a small green eye, shutting
        double k = k(t, b.home, b.end), s = ease(k);
        Vec3 d2 = dragon(c);
        return shot(player.add(0, 0.2, 0), d2.lerp(homeEye(), s * 0.8), Mth.lerp(s, 60, 54), 0, t == b.home);
    }

    /** The eye hung over the horizon past the island as the scene closes, and its half-width: it fills a good part of the sky. */
    private static final double HOME_EYE = 120;
    /** How far (per unit of its size) the scout's model hangs above its drawing origin: lowered by this so the lens centres on the eye itself, not on the empty air under it. */
    private static final double SCOUT_LIFT = 0.30;

    /** The eye in the sky over the island while it analyses you: huge, high, beyond the scout. */
    private Vec3 skyEye() {
        return player.add(flat.scale(80)).add(0, 70, 0);
    }

    private Vec3 homeEye() {
        return a.add(out.scale(130)).add(0, 120, 0);
    }

    /** Ticks into the hunt: it runs from RUN, leaps at LEAP, is through the portal at GONE. */
    private static final int RUN = 28, LEAP = 66, GONE = 78;

    /** The way its face is turned while it kneels: out across the hall, to the dark. */
    private Vec3 faceDir() {
        return new Vec3(-32, 0, 28).normalize();
    }

    /** Its head, at scene time {@code time}, over the spot it kneels on: it stands (and its head rises) as it wakes. */
    private Vec3 headAt(double time) {
        double up = Mth.lerp(ease(k((int) time, b.wake + 4, b.wake + 38)), HEAD_KNEEL, HEAD_STAND);
        return hall.add(2, 0, 2).add(0, up, 0).add(faceDir().scale(0.15));
    }

    /** The helm's height above the floor kneeling and standing, in blocks (the hound is drawn 1.15 times its own size). */
    private static final double HEAD_KNEEL = 3.6, HEAD_STAND = 6.0;

    /** Where the vision's hound is: kneeling, risen, then down the +x road gathering pace and into the portal's mouth in a leap. */
    private Vec3 pursuerAt(double t) {
        Vec3 home = hall.add(2, 0, 2);
        if (t < b.hunt + RUN) return home;
        double k = k(t, b.hunt + RUN, b.hunt + GONE - 2);
        double lk = k(t, b.hunt + LEAP, b.hunt + GONE - 2);
        // it pulls away slowly and is a blur by the end; the last strides are a dive up into the ring
        return home.add(31.5 * Math.pow(k, 1.9), 3.4 * Math.sin(Math.PI * lk * 0.9) + 1.8 * lk * lk, -2 * k);
    }

    /** The hound's yaw: down at the dark while it kneels, up at its master as it is spoken to, round to the road as it sets off. */
    private float pursuerYaw(double time, Vec3 at) {
        Vec3 home = hall.add(2, 0, 2);
        float dark = ObliteratorActors.yawToward(home, hall.add(-30, 0, 30)), eyeYaw = ObliteratorActors.yawToward(home, hall.add(-4, 0, 0)), road = -90F;
        float y = Mth.rotLerp(ObliteratorFx.smooth((time - (b.wake + 10)) / 30F), dark, eyeYaw);
        // shown its quarry it turns to the likeness; at the order it looks up to its master again
        y = Mth.rotLerp(ObliteratorFx.smooth((time - b.quarry) / 16F), y, ObliteratorActors.yawToward(home, holo));
        y = Mth.rotLerp(ObliteratorFx.smooth((time - (b.order - 6)) / 16F), y, eyeYaw);
        return Mth.rotLerp(ObliteratorFx.smooth((time - (b.hunt + 6)) / 18F), y, road);
    }

    /** Its legs' pace (0..1) down the road. */
    private float pursuerSpeed(double t) {
        return t < b.hunt + RUN ? 0F : Mth.clamp(0.25F + 1.1F * (float) k(t, b.hunt + RUN, b.hunt + GONE - 8), 0F, 1F);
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
        if (t == b.climb) ObliteratorFx.flat("minecraft:entity.ender_dragon.growl", 0.9F, 0.55F);
        // leaving: wind, and the light going small
        if (t == b.climb + 10) ObliteratorFx.flat("legendary_monsters:ominous_windup", 0.8F, 0.45F);
        if (t == b.voidAt) {
            ObliteratorFx.flat("minecraft:entity.warden.heartbeat", 1F, 0.4F);
            CineFx.vignette(0.6F);
        }
        if (t >= b.voidAt && t < b.rule && (t - b.voidAt) % 44 == 0) ObliteratorFx.flat("minecraft:entity.warden.heartbeat", 0.9F, 0.4F);
        // the seal
        if (t == b.seal) ObliteratorFx.flat("legendary_monsters:annihilation_laser_charge", 0.8F, 0.4F);
        if (t == b.dead) ObliteratorFx.line(ObliteratorBeats.BANK, "free_dead", eye, UNKNOWN, GREEN);
        if (t >= b.crack && t < b.open && t % 7 == 0) {
            CineFx.shake(cameraPos(), 40, 0.25F + 0.4F * ramp(t, b.crack, b.open), 8);
            ObliteratorFx.flat("minecraft:block.glass.break", 0.5F, 0.5F + 0.4F * rnd.nextFloat());
        }
        if (t == b.open) {
            ObliteratorFx.flat("legendary_monsters:the_warped_one_roar", 0.6F, 0.35F);
            CineFx.flash(0xBFFFC8, 0.35F, 0.05F);
            CineFx.shake(cameraPos(), 40, 0.7F, 40);
        }
        if (t == b.thanks) ObliteratorFx.line(ObliteratorBeats.BANK, "free_thanks", eye, UNKNOWN, GREEN);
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
            ObliteratorFx.line(ObliteratorBeats.BANK, "free_rule", eye, UNKNOWN, GREEN);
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
            ObliteratorFx.line(ObliteratorBeats.BANK, "free_see", eye, UNKNOWN, GREEN);
            CineFx.shake(cameraPos(), 20, 0.5F, 30);
        }
        // it analyses you: the eye in the sky opens over the island and lays its beam on you; then the lens, its own view; it reads you, locks, marks
        if (t == b.skyLook) {
            CineFx.shake(cameraPos(), 80, 0.5F, 40);
            ObliteratorFx.flat("legendary_monsters:ominous_windup", 0.9F, 0.4F);
            ObliteratorFx.flat("minecraft:block.beacon.power_select", 0.7F, 0.5F);
        }
        if (t == b.skyLook + 30) ObliteratorFx.line(ObliteratorBeats.BANK, "free_scan", eye, UNKNOWN, GREEN);
        if (t >= b.skyLook && t < b.pov && (t - b.skyLook) % 24 == 12) ObliteratorFx.flat("minecraft:entity.warden.heartbeat", 0.8F, 0.45F);
        if (t == b.pov) {
            CineFx.flash(0xBFFFC8, 0.3F, 0.1F);
            ObliteratorFx.flat("legendary_monsters:annihilation_laser_charge", 0.9F, 0.8F);
        }
        if (t > b.pov && t < b.lock && (t - b.pov) % 4 == 0) ObliteratorFx.flat("minecraft:block.note_block.bit", 0.5F, 0.6F + 1.4F * (t - b.pov) / (float) (b.lock - b.pov));
        if (t == b.weak) ObliteratorFx.line(ObliteratorBeats.BANK, "free_weak", eye, UNKNOWN, GREEN);
        if (t >= b.weak && t < b.lock && t % 5 == 0) CineFx.shake(cameraPos(), 20, 0.06F + 0.18F * line("free_weak", t, b.weak), 5);
        if (t == b.lock) {
            CineFx.flash(0xE6FFEA, 0.5F, 0.12F);
            CineFx.shake(cameraPos(), 20, 0.6F, 20);
            ObliteratorFx.flat("minecraft:block.beacon.activate", 1F, 0.55F);
            ObliteratorFx.flat("minecraft:entity.warden.sonic_boom", 0.4F, 0.6F);
        }
        if (t >= b.lock && t < b.hound - 40 && (t - b.lock) % 18 == 0) ObliteratorFx.flat("minecraft:entity.warden.heartbeat", 1F, 0.5F);
        if (t == b.mark) {
            ObliteratorFx.line(ObliteratorBeats.BANK, "free_mark", eye, UNKNOWN, GREEN);
            CineFx.shake(cameraPos(), 20, 0.4F, 30);
        }
        if (t == b.hound - 34) CineFx.fade(1F, 0.09F);
        // the vision: the hound dormant, its face, its eyes lit, the hunt
        if (t == b.hound) {
            CineFx.fade(0F, 0.07F);
            ObliteratorFx.flat("minecraft:ambient.cave", 0.8F, 0.5F);
        }
        if (t >= b.hound && t < b.face && (t - b.hound) % 22 == 8) ObliteratorFx.flat("minecraft:entity.warden.heartbeat", 0.8F, 0.35F);
        if (t == b.face) {
            ObliteratorFx.flat("legendary_monsters:annihilation_laser_charge", 0.9F, 0.45F);
            CineFx.shake(cameraPos(), 20, 0.15F, 20);
        }
        if (t > b.face && t < b.ignite && t % 6 == 0) CineFx.shake(cameraPos(), 12, 0.04F + 0.14F * ramp(t, b.face, b.ignite), 5);
        if (t == b.ignite - 6) ObliteratorFx.flat("legendary_monsters:annihilation_laser_charge", 1.2F, 1.4F);
        if (t == b.ignite) {
            // the eyes light: a white flare, a low rumble up through the floor
            CineFx.flash(0xE6FFEA, 0.55F, 0.12F);
            CineFx.shake(cameraPos(), 20, 0.7F, 26);
            ObliteratorFx.flat("legendary_monsters:wandering_eye_ambient", 1.2F, 0.45F);
            ObliteratorFx.flat("minecraft:entity.warden.sonic_boom", 0.5F, 0.55F);
        }
        if (t == b.wake) {
            ObliteratorFx.at("minecraft:item.armor.equip_netherite", hall.add(2, 2, 2), 2.0F, 0.5F);
            ObliteratorFx.at("minecraft:block.anvil.land", hall.add(2, 0.5, 2), 1.4F, 0.4F);
        }
        if (t == b.wake + 26) {
            CineFx.shake(cameraPos(), 20, 0.5F, 18);
            ObliteratorFx.at("minecraft:entity.iron_golem.step", hall.add(2, 0, 2), 2.0F, 0.5F);
        }
        // shown its quarry: the likeness is made, and the hound looks at it
        if (t == b.quarry) {
            CineFx.flash(0xBFFFC8, 0.25F, 0.1F);
            ObliteratorFx.at("minecraft:block.beacon.power_select", hall.add(-4, 2, 7), 1.4F, 0.5F);
            ObliteratorFx.at("legendary_monsters:annihilation_laser_charge", hall.add(-4, 2, 7), 1.0F, 0.7F);
        }
        if (t == b.quarry + 10) ObliteratorFx.line(ObliteratorBeats.BANK, "free_quarry", eye, UNKNOWN, GREEN);
        if (t >= b.quarry && t < b.order && t % 6 == 0) CineFx.shake(cameraPos(), 30, 0.06F + 0.2F * line("free_quarry", t, b.quarry + 10), 5);
        if (t == b.order - 14) ObliteratorFx.at("minecraft:entity.ravager.roar", hall.add(2, 2, 2), 1.2F, 0.4F);
        if (t == b.order) ObliteratorFx.line(ObliteratorBeats.BANK, "free_pursuer", eye, UNKNOWN, GREEN);
        if (t >= b.order && t < b.hunt && t % 5 == 0) CineFx.shake(cameraPos(), 40, 0.1F + 0.3F * line("free_pursuer", t, b.order), 6);
        if (t == b.hunt) {
            // its stance: the blade drawn across, the hall's floor lit along the road it will take
            CineFx.flash(0xBFFFC8, 0.3F, 0.07F);
            ObliteratorFx.at("minecraft:entity.iron_golem.attack", hall.add(2, 2, 2), 2F, 0.45F);
            ObliteratorFx.at("legendary_monsters:annihilation_laser_charge", hall.add(30, 2, 0), 1.6F, 0.7F);
        }
        if (t == b.hunt + 12) {
            CineFx.shake(cameraPos(), 30, 0.7F, 20);
            ObliteratorFx.at("minecraft:entity.generic.explode", hall.add(2, 0, 2), 1.4F, 0.6F);
        }
        if (t == b.hunt + RUN - 4) ObliteratorFx.flat("minecraft:entity.ender_dragon.flap", 0.6F, 0.6F);
        if (t >= b.hunt + RUN && t < b.hunt + GONE - 2) {
            // its stride: faster and heavier as it goes, the floor throwing sparks
            int every = Math.max(2, 6 - (t - b.hunt - RUN) / 9);
            if (t % every == 0) {
                ObliteratorFx.at("minecraft:entity.ravager.step", pursuerAt(t), 2.2F, 0.45F + 0.01F * (t - b.hunt - RUN));
                CineFx.shake(cameraPos(), 18, 0.12F + 0.25F * ramp(t, b.hunt + RUN, b.hunt + GONE), 4);
                Vec3 p = pursuerAt(t);
                for (int i = 0; i < 3; i++) Minecraft.getInstance().level.addParticle(net.minecraft.core.particles.ParticleTypes.SOUL_FIRE_FLAME, p.x - 0.8, p.y + 0.15, p.z + (rnd.nextDouble() - 0.5), -0.25 - rnd.nextDouble() * 0.15, 0.08, 0);
            }
        }
        if (t == b.hunt + LEAP) {
            ObliteratorFx.flat("minecraft:entity.ender_dragon.growl", 0.8F, 0.9F);
            ObliteratorFx.flat("legendary_monsters:the_obliterator_short_roar", 0.7F, 1.2F);
        }
        if (t == b.hunt + GONE) {
            // through: the portal takes it with a white flash, and closes behind
            CineFx.flash(0xE6FFEA, 0.9F, 0.06F);
            CineFx.shake(cameraPos(), 30, 1.1F, 30);
            ObliteratorFx.flat("minecraft:block.portal.travel", 0.9F, 1.5F);
            ObliteratorFx.flat("minecraft:entity.generic.explode", 0.9F, 0.5F);
        }
        if (t == b.home - 12) CineFx.fade(1F, 0.14F);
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
        if (t >= b.hunt + RUN && t < b.hunt + GONE) {
            var p = com.groid.cinematics.cinema.fx.Ghost.actor("legendary_monsters:annihilation_pursuer", "frd_hound");
            if (p != null) ObliteratorActors.stride(p, pursuerSpeed(t));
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
        if (time >= b.arrive && time < b.pov) renderScoutClose(pose, buffers, cam, partial, time);
        if (time >= b.skyLook && time < b.hound + 6) renderAnalysis(pose, buffers, cam, time);
        if (time >= b.quarry - 12 && time < b.hunt + 20) renderHolo(pose, buffers, cam, time);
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
        ObliteratorFx.lockOverride = pulse > 0.08F ? 1F : -1F;
        ObliteratorSkyEye.draw(pose, buffers, cam, eye, voidCam, er * (1 + 0.12 * ramp(time, b.rule, b.rule + 30)), open, eyeA * (0.85F + 0.15F * pulse), time);
        ObliteratorFx.lockOverride = -1F;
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
                ObliteratorLight.lightning(pose, buffers, cam, eye, eye.add(dir.scale(70 + r.nextDouble() * 90)), (long) (time * 0.5F) * 17 + i, 0.5, 0.9F * (1F - ramp(time, b.shatter + 16, b.shatter + 36)));
            }
        }
        // the End claimed: it has no body here (its body is where it stands, in the Station); only its eye, which swells, burns, and throws its will out in lightning and rings
        if (time >= b.rule - 4) {
            float flare = ramp(time, b.rule, b.rule + 40) * (1F - ramp(time, b.scout, b.scout + 30));
            VertexConsumer vc = buffers.getBuffer(CineRenderTypes.additive(GLOW));
            Draw.billboard(vc, pose, cam, eye, (float) (EYE * 2.4 + 10 * pulseRule), 0, col(GREEN, 0.3F * flare));
            buffers.endBatch(CineRenderTypes.additive(GLOW));
            int n = (int) (7 * ramp(time, b.rule + 6, b.rule + 80));
            for (int i = 0; i < n; i++) {
                RandomSource r = RandomSource.create((long) (time * 0.4F) * 13 + i * 7907L);
                Vec3 dir = new Vec3(r.nextGaussian(), r.nextGaussian() * 0.5, r.nextGaussian()).normalize();
                ObliteratorLight.lightning(pose, buffers, cam, eye, eye.add(dir.scale(70 + r.nextDouble() * 110)), (long) (time * 0.4F) * 29 + i, 0.4, 0.8F * flare);
            }
            // each phrase of its claim sends a ring out across the dark
            for (int i = 0; i < 3; i++) {
                float age = time - b.rule - 30 - i * 52;
                if (age < 0 || age > 56) continue;
                float kk = age / 56F;
                ringPlane(pose, buffers, cam, eye, toCam, 8 + 120 * (1F - (1F - kk) * (1F - kk)), 3.5 * (1F - kk) + 0.4, 0.7F * (1F - kk));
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

    /** Its analysis of you: the eye in the sky, a beam of it laid on you, rings spreading from your feet, and the lens's plane of light sweeping you head to foot. */
    private void renderAnalysis(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float time) {
        float on = ramp(time, b.skyLook, b.skyLook + 50) * (1F - ramp(time, b.hound - 40, b.hound));
        Vec3 sky = skyEye(), feet = player.add(0, -1.62, 0);
        float lp = Math.max(line("free_scan", (int) time, b.skyLook + 30), Math.max(line("free_weak", (int) time, b.weak), line("free_mark", (int) time, b.mark)));
        ObliteratorFx.lockOverride = time >= b.lock ? 1F : lp > 0.08F ? 0.8F : -1F;
        ObliteratorSkyEye.draw(pose, buffers, cam, sky, player, 58 * (1 + 0.04 * lp), ramp(time, b.skyLook, b.skyLook + 56) * (1F - ramp(time, b.hound - 36, b.hound - 4)), on, time);
        ObliteratorFx.lockOverride = -1F;
        // the beam: from the eye down the sky onto you, and the rings it makes where it lands
        float beam = ramp(time, b.skyLook + 24, b.skyLook + 60) * (1F - ramp(time, b.mark + 20, b.hound - 20));
        if (beam > 0.01F) {
            VertexConsumer g = buffers.getBuffer(CineRenderTypes.glow());
            Vec3 across = new Vec3(-flat.z, 0, flat.x);
            double w0 = 1.6 + 0.5 * Mth.sin(time * 0.3F), w1 = 0.9;
            int top = col(GREEN, 0F), foot = col(GREEN, 0.5F * beam), core = col(0xE6FFEA, 0.55F * beam);
            Draw.quad(g, pose, cam, sky.subtract(across.scale(w0 * 6)), sky.add(across.scale(w0 * 6)), player.add(across.scale(w1)), player.subtract(across.scale(w1)), top, top, foot, foot);
            Draw.quad(g, pose, cam, sky.subtract(across.scale(w0)), sky.add(across.scale(w0)), player.add(across.scale(w1 * 0.3)), player.subtract(across.scale(w1 * 0.3)), top, top, core, core);
            buffers.endBatch(CineRenderTypes.glow());
            for (int i = 0; i < 3; i++) {
                float age = (time + i * 22) % 66F / 66F;
                ringPlane(pose, buffers, cam, feet.add(0, 0.06, 0), new Vec3(0, 1, 0), 0.6 + 4.5 * age, 0.25 + 0.2 * age, 0.8F * beam * (1F - age));
            }
        }
        // the plane of light the lens draws down you and up again
        if (time >= b.pov && time < b.lock + 6) {
            float sweep = ramp(time, b.pov, b.lock);
            double y = player.y + 0.3 - 1.95 * Math.sin(Math.PI * sweep);
            float al = ramp(time, b.pov, b.pov + 8) * (1F - ramp(time, b.lock, b.lock + 6));
            VertexConsumer g = buffers.getBuffer(CineRenderTypes.glow());
            Vec3 c0 = new Vec3(player.x, y, player.z), ax = new Vec3(-flat.z, 0, flat.x).scale(1.3), az = flat.scale(1.3);
            int fill = col(GREEN, 0.16F * al), edge = col(0xE6FFEA, 0.85F * al);
            Draw.quad(g, pose, cam, c0.subtract(ax).subtract(az), c0.add(ax).subtract(az), c0.add(ax).add(az), c0.subtract(ax).add(az), fill, fill, fill, fill);
            Draw.strip(g, pose, cam, c0.subtract(ax).subtract(az), c0.add(ax).subtract(az), 0.04, edge, edge);
            Draw.strip(g, pose, cam, c0.subtract(ax).add(az), c0.add(ax).add(az), 0.04, edge, edge);
            Draw.strip(g, pose, cam, c0.subtract(ax).subtract(az), c0.subtract(ax).add(az), 0.04, edge, edge);
            Draw.strip(g, pose, cam, c0.add(ax).subtract(az), c0.add(ax).add(az), 0.04, edge, edge);
            buffers.endBatch(CineRenderTypes.glow());
        }
    }

    /** The likeness it shows the hound: a figure of you made of green light, turning on a ring on the floor, read by a line of light running up and down it. */
    private void renderHolo(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float time) {
        float on = ramp(time, b.quarry - 12, b.quarry + 16) * (1F - ramp(time, b.hunt - 2, b.hunt + 20));
        if (on <= 0.01F) return;
        float spin = time * 0.03F;
        ObliteratorLight.seal(pose, buffers, cam, holo.add(0, 0.04, 0), new Vec3(0, 1, 0), 2.4, -spin * 2F, 0.6F * on, 0F);
        VertexConsumer g = buffers.getBuffer(CineRenderTypes.glow());
        // legs, body, arms, head: each a box of light, its edges bright. {centre x, base y, centre z, half width, height, half depth}
        double[][] parts = {{-0.13, 0, 0, 0.13, 0.75, 0.13}, {0.13, 0, 0, 0.13, 0.75, 0.13}, {0, 0.75, 0, 0.26, 0.75, 0.13}, {-0.38, 0.75, 0, 0.12, 0.75, 0.12}, {0.38, 0.75, 0, 0.12, 0.75, 0.12}, {0, 1.5, 0, 0.25, 0.5, 0.25}};
        float flick = 0.85F + 0.15F * Mth.sin(time * 0.5F);
        float scanY = (0.5F + 0.5F * Mth.sin(time * 0.09F)) * 2.0F;
        int[][] faces = {{0, 1, 3, 2}, {4, 5, 7, 6}, {0, 1, 5, 4}, {2, 3, 7, 6}, {0, 2, 6, 4}, {1, 3, 7, 5}};
        int[][] edges = {{0, 1}, {2, 3}, {4, 5}, {6, 7}, {0, 2}, {1, 3}, {4, 6}, {5, 7}, {0, 4}, {1, 5}, {2, 6}, {3, 7}};
        int fill = col(GREEN, 0.14F * on * flick), edge = col(0xBFFFC8, 0.8F * on * flick);
        for (double[] pt : parts) {
            Vec3[] cs = new Vec3[8];
            for (int i = 0; i < 8; i++) {
                double x = pt[0] + ((i & 1) == 0 ? -pt[3] : pt[3]), y = pt[1] + ((i & 2) == 0 ? 0 : pt[4]), z = pt[2] + ((i & 4) == 0 ? -pt[5] : pt[5]);
                cs[i] = holo.add(x * Math.cos(spin) - z * Math.sin(spin), y, x * Math.sin(spin) + z * Math.cos(spin));
            }
            for (int[] f : faces) Draw.quad(g, pose, cam, cs[f[0]], cs[f[1]], cs[f[2]], cs[f[3]], fill, fill, fill, fill);
            for (int[] e : edges) Draw.strip(g, pose, cam, cs[e[0]], cs[e[1]], 0.018, edge, edge);
        }
        // the line of light that reads it
        Vec3 c0 = holo.add(0, scanY, 0);
        int read = col(0xE6FFEA, 0.9F * on);
        Draw.strip(g, pose, cam, c0.add(-0.7, 0, 0), c0.add(0.7, 0, 0), 0.03, read, read);
        buffers.endBatch(CineRenderTypes.glow());
    }

    /** You, and it before you: the scout in its own skin, hanging in the air with the island behind it. */
    private void renderScoutClose(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float partial, float time) {
        var e = ObliteratorActors.eye("frd_scout", time);
        if (e == null) return;
        float k = ramp(time, b.arrive, b.skyLook - 40);
        float s = (float) SCOUT * (0.9F + 0.1F * Mth.sin(time * 0.08F)) * (1F + 0.06F * line("free_see", (int) time, b.see));
        Vec3 at = meet.add(0, 0.3 * Mth.sin(time * 0.05F) + (2.2 - 4.2) * k, 0).subtract(flat.scale(5.3 * k));
        ObliteratorActors.draw(pose, buffers, cam, partial, e, at.add(0, -0.6 * s * 0.5 - SCOUT_LIFT * s, 0), ObliteratorActors.yawToward(at, player), 0, s * 0.8F, LightTexture.pack(15, 4));
        VertexConsumer vc = buffers.getBuffer(CineRenderTypes.additive(GLOW));
        Draw.billboard(vc, pose, cam, at, 4F + 2F * k, 0, col(GREEN, 0.3F + 0.2F * k));
        buffers.endBatch(CineRenderTypes.additive(GLOW));
    }

    private void renderHall(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float partial, float time) {
        float on = ramp(time, b.hound - 2, b.hound + 20) * (1F - ramp(time, b.home - 14, b.home - 2));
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
        // the hound: kneeling dormant on its sword, risen at its master's word, in its stance, down the road and into the portal's mouth
        String mode;
        int since;
        if (time < b.wake) {
            mode = "sleep";
            since = (int) (time - b.hound);
        } else if (time < b.wake + 42) {
            mode = "awaken";
            since = (int) (time - b.wake);
        } else if (time < b.hunt) {
            mode = "idle";
            since = (int) (time - b.wake - 42);
        } else if (time < b.hunt + 34) {
            mode = "stomp";
            since = (int) (time - b.hunt);
        } else if (time < b.hunt + LEAP) {
            mode = "idle2";
            since = (int) (time - b.hunt - 34);
        } else {
            mode = "slam";
            since = (int) (time - b.hunt - LEAP);
        }
        var p = ObliteratorActors.pursuer("frd_hound", mode, since, time);
        if (p != null && time < b.hunt + GONE) {
            Vec3 at = pursuerAt(time);
            ObliteratorActors.draw(pose, buffers, cam, partial, p, at, pursuerYaw(time, at), 0, 1.15F, LightTexture.pack(13, 4));
        }
        // its eyes: dark while it kneels; then they light, a white flare that settles, two beams laid down the way it is looking
        float ign = ramp(time, b.ignite, b.ignite + 5) * (1F - ramp(time, b.wake + 4, b.wake + 22));
        if (ign > 0.01F && time < b.hunt) {
            Vec3 hd = headAt(time), f = faceDir(), side = new Vec3(-f.z, 0, f.x);
            float flare = 1F - ramp(time, b.ignite + 5, b.ignite + 34);
            float size = 0.3F + 0.8F * flare + 0.04F * Mth.sin(time * 0.6F);
            VertexConsumer vc = buffers.getBuffer(CineRenderTypes.additive(GLOW));
            Vec3[] eyes = {hd.add(f.scale(EYE_OUT)).add(side.scale(EYE_SIDE)).add(0, EYE_UP, 0), hd.add(f.scale(EYE_OUT)).add(side.scale(-EYE_SIDE)).add(0, EYE_UP, 0)};
            for (Vec3 e : eyes) {
                Draw.billboard(vc, pose, cam, e, size, 0, col(0xE6FFEA, 0.9F * ign));
                Draw.billboard(vc, pose, cam, e, size * 2.2F, 0, col(GREEN, 0.3F * ign * (0.5F + flare)));
            }
            buffers.endBatch(CineRenderTypes.additive(GLOW));
            VertexConsumer g = buffers.getBuffer(CineRenderTypes.glow());
            for (Vec3 e : eyes) {
                Vec3 across = f.cross(cam.subtract(e)).normalize().scale(0.04 + 0.06 * flare);
                Vec3 tip = e.add(f.scale(9 + 6 * flare));
                int in = col(GREEN, 0.7F * ign), out = col(GREEN, 0F);
                Draw.quad(g, pose, cam, e.subtract(across), e.add(across), tip.add(across.scale(3)), tip.subtract(across.scale(3)), in, in, out, out);
            }
            buffers.endBatch(CineRenderTypes.glow());
        }
        // the master: an eye over the hall, which opens to give its order and watches the hound go
        float eyeOpen = ramp(time, b.order - 14, b.order + 20) * (1F - ramp(time, b.hunt + GONE - 10, b.hunt + GONE + 14));
        float lp = line("free_pursuer", (int) time, b.order);
        Vec3 eyeAt = hall.add(-4, 24, 0);
        ObliteratorFx.lockOverride = lp > 0.05F ? 1F : -1F;
        ObliteratorSkyEye.draw(pose, buffers, cam, eyeAt, hall.add(2, 1, 2), 12 * (1 + 0.05 * lp), eyeOpen, eyeOpen * (0.8F + 0.2F * lp), time);
        ObliteratorFx.lockOverride = -1F;
        // the portal at the end of the road: it opens as the hound sets off, swells as it dives in, and closes behind it
        Vec3 gate = hall.add(34, 0, 0);
        float pk = ramp(time, b.hunt + 4, b.hunt + 30) * (1F - ramp(time, b.hunt + GONE + 6, b.hunt + GONE + 26));
        float bump = ramp(time, b.hunt + GONE - 8, b.hunt + GONE) * (1F - ramp(time, b.hunt + GONE, b.hunt + GONE + 22));
        ObliteratorFx.portal(pose, buffers, cam, gate, hall, 5 * (1 + 0.5F * bump), pk, time);
        if (time >= b.hunt + 10 && time < b.hunt + 50) ringPlane(pose, buffers, cam, hall.add(2, 0.1, 2), new Vec3(0, 1, 0), 2 + 40 * ramp(time, b.hunt + 10, b.hunt + 50), 2.5, 0.8F * (1F - ramp(time, b.hunt + 10, b.hunt + 50)));
        if (time >= b.hunt + GONE && time < b.hunt + GONE + 30) {
            float kk = (time - b.hunt - GONE) / 30F;
            ringPlane(pose, buffers, cam, gate.add(0, 5.5, 0), new Vec3(1, 0, 0), 4 + 22 * (1F - (1F - kk) * (1F - kk)), 3 * (1F - kk) + 0.4, 0.9F * (1F - kk));
        }
    }

    /** Where the eyes are on the helm, from its centre: out front, to each side, and up, in blocks. */
    private static final double EYE_OUT = 0.62, EYE_SIDE = 0.32, EYE_UP = -0.05;

    private void renderHome(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float partial, float time) {
        // huge over the horizon, an eye in the sky, shutting
        Vec3 at = homeEye();
        float open = 1F - ramp(time, b.release + 20, b.end - 6);
        float on = ramp(time, b.home, b.home + 20);
        ObliteratorSkyEye.draw(pose, buffers, cam, at, player, HOME_EYE, open * on, on * (0.5F + 0.5F * open), time);
    }

    // ------------------------------------------------------------------ its view of you

    private static final net.minecraft.resources.ResourceLocation ALT = new net.minecraft.resources.ResourceLocation("minecraft", "alt");
    private static final String RUNES = "abcdefghijklmnopqrstuvwxyz";

    private static Component runic(String text) {
        return Component.literal(text).withStyle(net.minecraft.network.chat.Style.EMPTY.withFont(ALT));
    }

    private static String gibberish(java.util.Random r, int n) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) sb.append(RUNES.charAt(r.nextInt(RUNES.length())));
        return sb.toString();
    }

    /** What it reads off you, typed out one line after another. */
    private String[] readings(float time) {
        var p = Minecraft.getInstance().player;
        String name = p != null ? p.getName().getString().toUpperCase(java.util.Locale.ROOT) : "?";
        int armor = p != null ? p.getArmorValue() : 0;
        String held = p != null && !p.getMainHandItem().isEmpty() ? p.getMainHandItem().getHoverName().getString().toUpperCase(java.util.Locale.ROOT) : "NOTHING";
        if (held.length() > 22) held = held.substring(0, 22);
        String hp = p != null ? (int) Math.ceil(p.getHealth()) + " / " + (int) p.getMaxHealth() : "?";
        return new String[]{"SOURCE ........... ???", "SUBJECT .......... " + name, "KIND ............. WALKER", "VITALITY ......... " + hp, "ARMOUR ........... " + armor,
                "CARRIES .......... " + held, "SLAIN ............ ENDER DRAGON", "THREAT ........... " + (time < b.lock ? "UNMEASURED" : "MARKED")};
    }

    @Override
    public void hud(SceneCtx c, GuiGraphics g, int w, int h, float partial) {
        float time = c.time(partial);
        if (time < b.pov || time >= b.hound + 2) return;
        var font = Minecraft.getInstance().font;
        float fade = ramp(time, b.pov, b.pov + 10) * (1F - ramp(time, b.hound - 14, b.hound + 2));
        int A = (int) (255 * fade);
        if (A < 8) return;
        java.util.Random r = new java.util.Random(c.seed ^ ((long) (time * 0.5F) * 0x9E3779B97F4A7C15L));
        float tScan = time - b.pov, lockK = Mth.clamp((time - b.lock) / 14F, 0F, 1F);
        int cx = w / 2, cy = h / 2;
        // the lens's picture: a green cast, scanlines, a darkened frame
        g.fill(0, 0, w, h, ((int) (26 * fade) << 24) | 0x002A10);
        for (int y = 0; y < h; y += 4) g.fill(0, y, w, y + 1, ((int) (0x30 * fade) << 24));
        g.fillGradient(0, 0, w, h / 6, ((int) (0x90 * fade) << 24), 0x00000000);
        g.fillGradient(0, h - h / 6, w, h, 0x00000000, ((int) (0x90 * fade) << 24));
        // the reticle: four brackets closing on you
        float close = time < b.lock ? 1F : 1F - 0.6F * lockK;
        int half = (int) (h * 0.30F * close), arm = Math.max(14, half / 3);
        int rc = (A << 24) | (time >= b.lock ? 0xE6FFEA : GREEN);
        for (int sx = -1; sx <= 1; sx += 2)
            for (int sy = -1; sy <= 1; sy += 2) {
                int x0 = cx + sx * half, y0 = cy + sy * half;
                g.fill(Math.min(x0, x0 - sx * arm), Math.min(y0, y0 - 2 * sy), Math.max(x0, x0 - sx * arm), Math.max(y0, y0 - 2 * sy) + 2, rc);
                g.fill(Math.min(x0, x0 - 2 * sx), Math.min(y0, y0 - sy * arm), Math.max(x0, x0 - 2 * sx) + 2, Math.max(y0, y0 - sy * arm), rc);
            }
        g.fill(cx - 12, cy - 1, cx - 4, cy + 1, rc);
        g.fill(cx + 4, cy - 1, cx + 12, cy + 1, rc);
        g.fill(cx - 1, cy - 12, cx + 1, cy - 4, rc);
        g.fill(cx - 1, cy + 4, cx + 1, cy + 12, rc);
        // the left margin: its thoughts in the runic alphabet, scrolling
        g.pose().pushPose();
        g.pose().translate(24, h * 0.22F, 0);
        for (int i = 0; i < 9; i++) {
            java.util.Random lr = new java.util.Random(c.seed + i * 977L + (long) (time / (4 + i % 3)));
            g.drawString(font, runic(gibberish(lr, 10 + lr.nextInt(8))), 0, i * 11, ((int) (A * 0.55F) << 24) | GREEN, false);
        }
        g.pose().popPose();
        // the right margin: what it makes of you
        String[] read = readings(time);
        g.pose().pushPose();
        g.pose().translate(w - 24, h * 0.22F, 0);
        for (int i = 0; i < read.length; i++) {
            float at = i * 14;
            if (tScan < at) continue;
            String text = read[i].substring(0, Math.min(read[i].length(), (int) ((tScan - at) * 1.5F) + 1));
            boolean hot = i == read.length - 1 && time >= b.lock;
            g.drawString(font, text, -font.width(text), i * 11, ((int) (A * 0.92F) << 24) | (hot ? 0xE6FFEA : GREEN), true);
        }
        g.pose().popPose();
        // the scan's progress; then the verdict
        if (time < b.lock) {
            int bw = (int) (w * 0.34F), bx = cx - bw / 2, by = (int) (h * 0.84F);
            float k = tScan / (float) (b.lock - b.pov);
            g.fill(bx, by, bx + bw, by + 4, ((int) (A * 0.35F) << 24) | GREEN);
            g.fill(bx, by, bx + (int) (bw * k), by + 4, (A << 24) | GREEN);
            g.drawCenteredString(font, "ANALYSING  " + (int) (k * 100) + "%", cx, by - 12, (A << 24) | GREEN);
        } else {
            float f = (time - b.lock) % 8 < 4 ? 1F : 0.7F;
            Component word = Component.literal(time < b.mark ? "LOCKED" : "MARKED").withStyle(net.minecraft.ChatFormatting.BOLD);
            int tw = font.width(word);
            g.pose().pushPose();
            g.pose().translate(cx, (int) (h * 0.80F) - 6, 0);
            g.pose().scale(5.0F, 5.0F, 1F);
            g.drawString(font, word, -tw / 2 - 1, 0, ((int) (A * 0.6F) << 24) | 0xFF2020, false);
            g.drawString(font, word, -tw / 2 + 1, 0, ((int) (A * 0.6F) << 24) | 0x20FFFF, false);
            g.drawString(font, word, -tw / 2, 0, ((int) (A * f) << 24) | 0xE6FFEA, false);
            g.pose().popPose();
        }
        // a few bars of the picture slipping
        int bars = 1 + (int) (4 * lockK);
        for (int i = 0; i < bars; i++) {
            int by = r.nextInt(h), bh = 2 + r.nextInt(8), bx = r.nextInt(w / 2);
            g.fill(bx, by, Math.min(w, bx + w / 4 + r.nextInt(w / 3)), by + bh, r.nextBoolean() ? 0x2200FF60 : 0x20FFFFFF);
        }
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
