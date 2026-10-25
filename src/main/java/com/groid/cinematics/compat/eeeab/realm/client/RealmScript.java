package com.groid.cinematics.compat.eeeab.realm.client;

import com.eeeab.eeeabsmobs.sever.entity.mob.relicron.EntityRealmWarden;
import com.groid.cinematics.cinema.client.CineFx;
import com.groid.cinematics.cinema.client.CineHud;
import com.groid.cinematics.cinema.client.CineScript;
import com.groid.cinematics.cinema.client.CineSound;
import com.groid.cinematics.cinema.client.SceneCtx;
import com.groid.cinematics.cinema.client.Shot;
import com.groid.cinematics.cinema.fx.CineRenderTypes;
import com.groid.cinematics.cinema.fx.Draw;
import com.groid.cinematics.cinema.fx.Ember;
import com.groid.cinematics.compat.eeeab.realm.RealmBeats;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * The Realm Warden: <b>the Warden Wakes</b>. See {@link RealmBeats}. A Builder guardian gone wrong, knelt dead in its ruin. Nothing is
 * said; it has only its machine voice. Everything is the mod's own art: its rings, bursts, flashes and spark sprites, its sounds, its
 * own activation; the conduits, arcs and the booster's flame are drawn by us in its colours (the second phase's cyan).
 */
public final class RealmScript implements CineScript {
    private static final String ART = "eeeabsmobs";
    private static final ResourceLocation RING = new ResourceLocation(ART, "textures/particle/big_ring.png");
    private static final ResourceLocation BURST = new ResourceLocation(ART, "textures/particle/crit_ring_1.png");
    private static final ResourceLocation STAR = new ResourceLocation(ART, "textures/particle/cross_flash.png");
    private static final ResourceLocation GLOW = new ResourceLocation(ART, "textures/particle/glow.png");
    private static final ResourceLocation ARCS = new ResourceLocation(ART, "textures/particle/guardian_spark_1.png");
    private static final int CYAN = 0x85F0FF, PALE = 0xE0FAFF, FLAME = 0xFFC060, EMBER = 0xFF7A20;
    private static final double R = 10.0;

    private final RealmBeats.Wake w = new RealmBeats.Wake();
    private Vec3 base = Vec3.ZERO;
    private double height = 4.45;
    private Vec3 front = new Vec3(0, 0, 1);
    private Vec3 side = new Vec3(-1, 0, 0);

    private static float ramp(float t, float a, float z) {
        float k = Mth.clamp((t - a) / (z - a), 0F, 1F);
        return k * k * (3 - 2 * k);
    }

    private void track(SceneCtx c) {
        front = c.front;
        side = new Vec3(-front.z, 0, front.x);
        base = c.anchor;
        if (c.subject() instanceof EntityRealmWarden e && !e.isRemoved()) {
            base = e.position();
            height = Math.max(3, e.getBbHeight());
        }
    }

    private Vec3 pt(double f, double r, double u) {
        return base.add(front.scale(f)).add(side.scale(r)).add(0, u, 0);
    }

    /** Its eyes: knelt (bent forward over its knees) until it rises, then stood. */
    private Vec3 eye(float time) {
        float up = ramp(time, w.release + 20, w.release + 76);
        return pt(Mth.lerp(up, 1.0, 0.25), 0, Mth.lerp(up, 2.05, height * 0.86));
    }

    /** The mouth of the booster on its back: knelt, it points up and back over its shoulders. */
    private Vec3 booster() {
        return pt(0.35, 0, 2.95);
    }

    private Vec3 body() {
        return base.add(0, 1.6, 0).add(front.scale(0.5));
    }

    // ------------------------------------------------------------------ camera

    @Override
    public @Nullable Shot shot(SceneCtx c) {
        track(c);
        int t = c.t();
        if (t < w.spark) {
            // a dead machine knelt in the dark, far and low; a slow drift in
            double k = ramp(t, 0, w.spark);
            return new Shot(pt(15 - 3 * k, 5 - 1.5 * k, 0.8), base.add(0, 1.6, 0), 56, t <= 0);
        }
        if (t < w.lines) {
            // closer, three-quarter, as the sparks run over its frame
            double k = ramp(t, w.spark, w.lines);
            return new Shot(pt(8.5 - 1.5 * k, 4.5 - 1.5 * k, 1.2 + 0.4 * k), body(), 50 - 4 * (float) k, t == w.spark);
        }
        if (t < w.arcs) {
            // straight down on the conduits crawling in to it
            double k = ramp(t, w.lines, w.arcs);
            return new Shot(base.add(side.scale(2.5)).add(front.scale(1.5)).add(0, 22 - 5 * k, 0), base.add(front.scale(0.6)), 66, (float) (k * 24), t == w.lines, true);
        }
        if (t < w.booster) {
            // on the floor among the arcs, swinging round it
            double k = ramp(t, w.arcs, w.booster);
            double ang = Math.toRadians(48 - 70 * k);
            Vec3 dir = front.scale(Math.cos(ang)).add(side.scale(Math.sin(ang)));
            return new Shot(base.add(dir.scale(11 - 2 * k)).add(0, 0.5, 0), body().add(0, 0.4 * k, 0), 56, t == w.arcs);
        }
        if (t < w.eyes) {
            // behind it and above, on the booster as it coughs and catches
            double k = ramp(t, w.booster, w.eyes);
            Vec3 eye = pt(-6.5 + 1.5 * k, 3.5 - 1 * k, 4.6 + 0.3 * k);
            double ign = Math.max(0, 1 - Math.abs(t - (w.booster + 22)) / 10.0);
            RandomSource rs = RandomSource.create(t * 23L);
            eye = eye.add((rs.nextFloat() - 0.5) * 0.3 * ign, (rs.nextFloat() - 0.5) * 0.3 * ign, 0);
            return new Shot(eye, booster(), 50 - 6 * (float) k, t == w.booster);
        }
        if (t < w.release) {
            // the face: push in as the eyes light
            double k = ramp(t, w.eyes, w.release);
            Vec3 e = eye(t);
            return new Shot(e.add(front.scale(5.5 - 2.6 * k)).add(side.scale(0.8 * (1 - k))).add(0, -0.3 + 0.2 * k, 0), e, 42 - 12 * (float) k, t == w.eyes);
        }
        if (t < w.fistL - 6) {
            // it rises in its own activation: low and wide, drawn back
            double k = ramp(t, w.release, w.fistL - 6);
            return new Shot(pt(11 + 3 * k, 2.5 - 4.5 * k, 0.4 + 1.2 * k), base.add(0, 1.8 + 1.0 * k, 0), 54 + 6 * (float) k, t == w.release);
        }
        if (t < w.fists + 4) {
            // the fists on the floor, the camera thrown by each
            double k = ramp(t, w.fistL - 6, w.fists + 4);
            Vec3 eye = pt(11 - 1.5 * k, 7.5 - 2 * k, 1.1);
            double hit = Math.max(0, 1 - Math.min(Math.abs(t - w.fistL), Math.min(Math.abs(t - w.fistR), Math.abs(t - w.fists))) / 7.0);
            RandomSource rs = RandomSource.create(t * 13L);
            eye = eye.add((rs.nextFloat() - 0.5) * 0.5 * hit, (rs.nextFloat() - 0.5) * 0.5 * hit, 0);
            return new Shot(eye, base.add(0, height * 0.42, 0), 56 - 6 * (float) hit, t == w.fistL - 6);
        }
        // stood: ground level, circling out under the title
        double k = ramp(t, w.fists + 4, w.end);
        double ang = Math.toRadians(-18 + 46 * k);
        Vec3 dir = front.scale(Math.cos(ang)).add(side.scale(Math.sin(ang)));
        return new Shot(base.add(dir.scale(10 + 3 * k)).add(0, 1.4 + 1.4 * k, 0), base.add(0, height * 0.6, 0), 58 + 4 * (float) k, t == w.fists + 4);
    }

    // ------------------------------------------------------------------ cues

    @Override
    public void tick(SceneCtx c, int t) {
        track(c);
        RandomSource rnd = c.random(t);
        CineFx.vignette(0.5F);
        if (t == 0) CineFx.fade(0F, 0.6F);
        if (c.subject() instanceof EntityRealmWarden e && !e.isRemoved()) drive(e, t);
        cues(t, rnd);
    }

    /**
     * Client side: from the eyes it is put in its activation at frame 0 (the knelt pose, but active, so the mod's own glow fades in),
     * held there until the server lets the activation play.
     */
    private void drive(EntityRealmWarden e, int t) {
        if (t < w.eyes || t >= w.release) return;
        if (e.getAnimation() != EntityRealmWarden.ACTIVATE_ANIMATION) e.setAnimation(EntityRealmWarden.ACTIVATE_ANIMATION);
        e.setAnimationTick(0);
        if (!e.isActive()) e.setActive(true);
    }

    private static String snd(String id) {
        return ART + ":entity.realm_warden." + id;
    }

    /** Machine sounds from the pack: EEEAB's other relicrons and guardians first, then the Harbinger's (Cataclysm) and a few others. */
    private static final String LOCK = ART + ":infrared_ray.target_lock", BOOT = ART + ":entity.relicron.active", WAKE = ART + ":entity.relic_annihilator.active",
            WHINE = ART + ":entity.nameless_guardian.accumulating", SERVO = ART + ":entity.nameless_guardian.creak", PULSE = ART + ":entity.relic_observer.electric_pulse",
            ZAP = ART + ":entity.relic_observer.attack", SCAN = "alexscaves:mine_guardian_scan", STUTTER = "cataclysm:harbinger_stun", IDLE = "cataclysm:harbinger_idle",
            MODE = "cataclysm:harbinger_mode_change";

    private void sparks(RandomSource rnd, Vec3 at, int n, double speed, int rgb) {
        for (int i = 0; i < n; i++) {
            double a = rnd.nextDouble() * Math.PI * 2, v = speed * (0.3 + rnd.nextDouble());
            Ember.drift(at, new Vec3(Math.cos(a) * v, 0.05 + rnd.nextFloat() * 0.3, Math.sin(a) * v), "minecraft:generic_" + rnd.nextInt(8), 16 + rnd.nextInt(16), 0.18F, rgb, 1F);
        }
    }

    private void rubble(RandomSource rnd, Vec3 at, int n, double speed) {
        for (int i = 0; i < n; i++) {
            double a = rnd.nextDouble() * Math.PI * 2, v = speed * (0.4 + rnd.nextDouble() * 0.8);
            Ember.drift(at.add(Math.cos(a) * 0.6, 0.2, Math.sin(a) * 0.6), new Vec3(Math.cos(a) * v, 0.04 + rnd.nextFloat() * 0.1, Math.sin(a) * v),
                    "minecraft:generic_" + rnd.nextInt(8), 14 + rnd.nextInt(12), 0.33F, rnd.nextBoolean() ? 0x5E5C5A : 0x8A8682, 0.95F);
        }
    }

    private void smoke(RandomSource rnd, Vec3 at, int n) {
        for (int i = 0; i < n; i++)
            Ember.drift(at.add((rnd.nextFloat() - 0.5) * 0.4, 0, (rnd.nextFloat() - 0.5) * 0.4), new Vec3((rnd.nextFloat() - 0.5) * 0.03, 0.05 + rnd.nextFloat() * 0.05, (rnd.nextFloat() - 0.5) * 0.03),
                    "minecraft:generic_" + rnd.nextInt(8), 40 + rnd.nextInt(30), 0.6F, 0x3A3A3A, 0.7F);
    }

    private Vec3 onFrame(RandomSource rnd) {
        return base.add(front.scale(0.6)).add((rnd.nextFloat() - 0.5) * 2.4, 0.4 + rnd.nextFloat() * 2.4, (rnd.nextFloat() - 0.5) * 2.4);
    }

    private void cues(int t, RandomSource rnd) {
        // ---- dead: a low hum under the floor, dust
        if (t < w.release && t % 40 == 10) CineSound.at(snd("hum"), base, 2F + 3F * ramp(t, 0, w.eyes), 0.45F + 0.3F * ramp(t, 0, w.eyes));
        if (t < w.eyes && t % 40 == 30) CineSound.at(IDLE, base, 1.5F + 2F * ramp(t, 0, w.eyes), 0.5F + 0.25F * ramp(t, 0, w.eyes));
        if (t < w.release && t % 3 == 0)
            Ember.drift(base.add((rnd.nextFloat() - 0.5) * 12, rnd.nextFloat() * 5, (rnd.nextFloat() - 0.5) * 12), new Vec3(0, -0.012, 0), "minecraft:generic_" + rnd.nextInt(8), 60, 0.2F, 0x7A7870, 0.45F);
        // ---- sparks run over the frame, stuttering
        if (t == w.spark || t == w.spark + 13 || t == w.spark + 22 || t == w.spark + 30) {
            Vec3 at = onFrame(rnd);
            CineSound.at(snd("short_hum"), at, 2F, 0.55F + rnd.nextFloat() * 0.2F);
            CineSound.at(t == w.spark ? STUTTER : ZAP, at, t == w.spark ? 2F : 1.4F, 1.1F + rnd.nextFloat() * 0.2F);
            CineFx.flash(CYAN, 0.08F, 0.12F);
            sparks(rnd, at, 18, 0.12, CYAN);
        }
        // ---- the conduits light and crawl in
        if (t == w.lines) {
            CineSound.flat("minecraft:block.beacon.activate", 0.8F, 0.6F);
            CineSound.at(ART + ":entity.relic_earthshaker.electromagnetic", base, 4F, 0.6F);
            CineSound.at(PULSE, base, 3F, 0.7F);
            CineFx.shake(base, 40, 0.15F, 12);
        }
        if (t > w.lines && t < w.arcs && t % 9 == 0) CineSound.at("minecraft:block.beacon.ambient", base, 3F, 1.4F + rnd.nextFloat() * 0.3F);
        // ---- arcs leap from the floor to it
        if (t >= w.arcs && t < w.eyes && t % 5 == 0) {
            Vec3 at = onFrame(rnd);
            float k = ramp(t, w.arcs, w.eyes);
            CineSound.at("minecraft:entity.lightning_bolt.impact", at, 0.6F + 0.8F * k, 1.5F + rnd.nextFloat() * 0.5F);
            if (t % 15 == 0) CineSound.at(snd("short_hum"), at, 2F, 0.8F + 0.5F * k);
            if (t % 20 == 2) CineSound.at(PULSE, at, 2F, 0.9F + 0.4F * k);
            sparks(rnd, at, 6 + (int) (10 * k), 0.15, PALE);
            CineFx.shake(base, 30, 0.05F + 0.12F * k, 4);
        }
        // ---- the booster: three coughs of smoke, then it catches
        int ign = w.booster + 22;
        if (t == w.booster) CineSound.at(WHINE, booster(), 4F, 0.8F);
        if (t == w.booster || t == w.booster + 8 || t == w.booster + 15) {
            CineSound.at(snd("airflow"), booster(), 2F, 0.5F);
            CineSound.at("minecraft:block.fire.extinguish", booster(), 1F, 0.6F);
            smoke(rnd, booster(), 10);
            sparks(rnd, booster(), 6, 0.08, EMBER);
        }
        if (t == ign) {
            CineSound.at(snd("launch"), booster(), 4F, 0.8F);
            CineSound.at(ART + ":entity.relic_annihilator.launch", booster(), 3F, 0.7F);
            CineSound.flat("minecraft:item.firecharge.use", 0.8F, 0.6F);
            CineFx.shake(base, 40, 0.35F, 14);
            CineFx.flash(FLAME, 0.15F, 0.1F);
            sparks(rnd, booster(), 30, 0.25, FLAME);
        }
        if (t > ign && t < w.release + 20) {
            if (t % 8 == 0) CineSound.at(snd("airflow"), booster(), 2.5F, 0.8F);
            if (t % 2 == 0) {
                smoke(rnd, booster().add(0, 0.6, 0), 1);
                sparks(rnd, booster().add(0, 0.4, 0), 2, 0.06, EMBER);
            }
        }
        // ---- the eyes light
        if (t == w.eyes) {
            CineSound.at(snd("hum"), eye(t), 6F, 1F);
            CineSound.flat("minecraft:block.beacon.power_select", 0.6F, 0.7F);
            CineSound.at(BOOT, eye(t), 5F, 0.9F);
            CineSound.at(SCAN, eye(t), 3F, 1F);
            CineFx.flash(CYAN, 0.25F, 0.08F);
        }
        if (t > w.eyes && t < w.release && t % 6 == 0) CineFx.shake(base, 30, 0.05F + 0.2F * ramp(t, w.eyes, w.release), 5);
        if (t == w.release - 8) CineSound.at(LOCK, eye(t), 4F, 1F);
        // ---- it rises (its own activation under these)
        if (t == w.release) {
            CineFx.shake(base, 60, 0.6F, 30);
            CineFx.flash(PALE, 0.35F, 0.06F);
            CineSound.flat("minecraft:entity.iron_golem.repair", 0.7F, 0.4F);
            CineSound.at(WAKE, base, 5F, 0.8F);
            CineSound.at(MODE, base, 4F, 0.8F);
            rubble(rnd, base, 50, 0.4);
        }
        if (t == w.voice) CineSound.at(snd("voice1"), eye(t), 8F, 1F);
        if (t == w.release + 8 || t == w.release + 32 || t == w.fistR + 8) CineSound.at(SERVO, base.add(0, 2, 0), 3F, 0.6F + rnd.nextFloat() * 0.15F);
        if (t == w.fistL || t == w.fistR) {
            Vec3 fist = fist(t == w.fistR);
            CineFx.shake(base, 70, 0.8F, 18);
            CineFx.blur(3F);
            CineSound.at(snd("shake_ground"), fist, 6F, 0.9F);
            rubble(rnd, fist, 60, 0.55);
            sparks(rnd, fist, 24, 0.3, CYAN);
        }
        if (t == w.fists) {
            CineFx.shake(base, 90, 1.2F, 40);
            CineFx.blur(6F);
            CineFx.flash(PALE, 0.6F, 0.05F);
            CineSound.at(snd("blast"), base, 10F, 0.8F);
            CineSound.at(snd("shock"), base, 10F, 0.9F);
            CineSound.flat("minecraft:entity.generic.explode", 0.7F, 0.45F);
            rubble(rnd, base, 90, 0.8);
            sparks(rnd, base.add(0, 0.5, 0), 120, 0.7, CYAN);
        }
        if (t > w.fists && t < w.fists + 24 && t % 3 == 0) CineFx.blur(3F * (1F - (t - w.fists) / 24F));
        if (t == w.title) {
            CineHud.title(new CineHud.Title(Component.translatable("cine.groidcinematics.realm.wake"),
                    Component.translatable("cine.groidcinematics.realm.wake.sub"), PALE, CYAN, 18, 60, 30, 3.8F));
            CineSound.sting();
        }
    }

    private Vec3 fist(boolean right) {
        return pt(1.9, right ? -1.5 : 1.5, 0.1);
    }

    // ------------------------------------------------------------------ the world fx

    @Override
    public void render(SceneCtx c, PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float partial) {
        track(c);
        float time = c.time(partial);
        conduits(pose, buffers, cam, time);
        arcs(pose, buffers, cam, time);
        flame(pose, buffers, cam, time);
        eyes(pose, buffers, cam, time);
        shock(pose, buffers, cam, fist(false), time - w.fistL, 0.8F, CYAN);
        shock(pose, buffers, cam, fist(true), time - w.fistR, 0.8F, CYAN);
        for (int i = 0; i < 4; i++) shock(pose, buffers, cam, base, time - (w.fists + i * 6), 1.4F, i == 0 ? PALE : CYAN);
        if (time >= w.fists - 2 && time < w.fists + 30) burst(pose, buffers, cam, time - w.fists);
    }

    private static int argb(float a, int rgb) {
        return Draw.argb(Mth.clamp(a, 0F, 1F), ((rgb >> 16) & 255) / 255F, ((rgb >> 8) & 255) / 255F, (rgb & 255) / 255F);
    }

    private void decal(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, ResourceLocation tex, Vec3 c, double r, double rot, int col) {
        if (((col >>> 24) & 255) < 2) return;
        VertexConsumer vc = buffers.getBuffer(CineRenderTypes.additive(tex));
        Vec3[] p = new Vec3[4];
        for (int i = 0; i < 4; i++) {
            double a = rot + Math.PI / 4 + i * Math.PI / 2;
            p[i] = c.add(Math.cos(a) * r * 1.41421, 0, Math.sin(a) * r * 1.41421);
        }
        Draw.quadUv(vc, pose, cam, p[0], p[1], p[2], p[3], col, 0, 0, 1, 1);
        buffers.endBatch(CineRenderTypes.additive(tex));
    }

    private void flare(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, ResourceLocation tex, Vec3 at, float r, float spin, int col) {
        if (((col >>> 24) & 255) < 2) return;
        VertexConsumer vc = buffers.getBuffer(CineRenderTypes.additive(tex));
        Draw.billboard(vc, pose, cam, at, r, spin, col);
        buffers.endBatch(CineRenderTypes.additive(tex));
    }

    /** The Builders' conduits in the floor: lit one by one, crawling in to it, pulses riding them; dark again once it stands. */
    private void conduits(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float time) {
        float k = ramp(time, w.lines, w.lines + 24) * (1F - ramp(time, w.release + 20, w.release + 60));
        if (k <= 0.01F) return;
        VertexConsumer g = buffers.getBuffer(CineRenderTypes.glow());
        RandomSource r = RandomSource.create(7171);
        float speed = 0.015F + 0.03F * ramp(time, w.arcs, w.release);
        for (int i = 0; i < 10; i++) {
            double a0 = Math.PI * 2 * i / 10 + r.nextDouble() * 0.25;
            Vec3 from = base.add(Math.cos(a0) * R, 0.06, Math.sin(a0) * R);
            Vec3 to = base.add(Math.cos(a0) * 1.3, 0.06, Math.sin(a0) * 1.3);
            // square-cornered, like circuitry: along one axis, then the other
            Vec3[] pts = new Vec3[7];
            for (int s = 0; s < 7; s++) {
                Vec3 q = from.lerp(to, s / 6.0);
                if (s > 0 && s < 6) q = s % 2 == 1 ? new Vec3(q.x + (r.nextDouble() - 0.5) * 1.4, q.y, pts[s - 1].z) : new Vec3(pts[s - 1].x, q.y, q.z);
                pts[s] = q;
            }
            float reveal = ramp(time, w.lines + i * 2F, w.lines + i * 2F + 28);
            for (int s = 0; s < 6; s++) {
                if (s / 6F > reveal) break;
                int dim = argb(0.28F * k, CYAN);
                Draw.strip(g, pose, cam, pts[s], pts[s + 1], 0.09, dim, dim);
                float u = (time * speed + i * 0.13F) % 1F;
                float near = 1F - Math.min(1F, Math.abs(u - s / 6F) * 7F);
                if (near > 0) {
                    int hot = argb(0.95F * k * near, PALE);
                    Draw.strip(g, pose, cam, pts[s], pts[s + 1], 0.22, hot, hot);
                }
            }
        }
        buffers.endBatch(CineRenderTypes.glow());
    }

    /** Lightning leaping from the conduits' ends to its plating, more and brighter toward the eyes; a crackle over the frame. */
    private void arcs(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float time) {
        float k = ramp(time, w.arcs, w.arcs + 10) * (1F - ramp(time, w.release + 10, w.release + 40));
        if (k <= 0.01F) return;
        float more = ramp(time, w.arcs, w.release);
        int n = 2 + (int) (5 * more);
        long seed = (long) (time / 2);
        RandomSource r = RandomSource.create(seed * 911 + 5);
        VertexConsumer g = buffers.getBuffer(CineRenderTypes.glow());
        for (int i = 0; i < n; i++) {
            double a0 = r.nextDouble() * Math.PI * 2;
            Vec3 from = base.add(Math.cos(a0) * (2.5 + r.nextDouble() * 4), 0.1, Math.sin(a0) * (2.5 + r.nextDouble() * 4));
            Vec3 to = base.add(front.scale(0.5)).add((r.nextDouble() - 0.5) * 2, 0.6 + r.nextDouble() * 2.2, (r.nextDouble() - 0.5) * 2);
            Vec3 prev = from;
            for (int s = 1; s <= 6; s++) {
                Vec3 q = from.lerp(to, s / 6.0).add(0, Math.sin(s / 6.0 * Math.PI) * 0.8, 0);
                if (s < 6) q = q.add((r.nextDouble() - 0.5) * 0.7, (r.nextDouble() - 0.5) * 0.7, (r.nextDouble() - 0.5) * 0.7);
                int hot = argb(0.9F * k, PALE), halo = argb(0.25F * k, CYAN);
                Draw.strip(g, pose, cam, prev, q, 0.05, hot, hot);
                Draw.strip(g, pose, cam, prev, q, 0.2, halo, halo);
                prev = q;
            }
        }
        buffers.endBatch(CineRenderTypes.glow());
        VertexConsumer vc = buffers.getBuffer(CineRenderTypes.additive(ARCS));
        for (int i = 0; i < 3 + (int) (6 * more); i++) {
            Vec3 p = base.add(front.scale(0.5)).add((r.nextDouble() - 0.5) * 2.6, 0.3 + r.nextDouble() * 2.6, (r.nextDouble() - 0.5) * 2.6);
            Draw.billboard(vc, pose, cam, p, 0.5F + r.nextFloat() * 0.8F, r.nextFloat() * 6.28F, argb(0.9F * k, 0xFFFFFF));
        }
        buffers.endBatch(CineRenderTypes.additive(ARCS));
    }

    /** The booster's flame once it catches: a hot core and a long ragged plume up and back, guttering out as it rises. */
    private void flame(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float time) {
        int ign = w.booster + 22;
        float k = ramp(time, ign, ign + 4) * (1F - ramp(time, w.release + 10, w.release + 30));
        if (k <= 0.01F) return;
        Vec3 at = booster();
        Vec3 dir = front.scale(-0.45).add(0, 1, 0).normalize();
        float flick = 0.8F + 0.2F * Mth.sin(time * 2.3F) + 0.1F * Mth.sin(time * 5.1F);
        float len = (1.6F + 0.6F * flick) * k;
        VertexConsumer g = buffers.getBuffer(CineRenderTypes.glow());
        Vec3 tip = at.add(dir.scale(len));
        int hot = argb(0.95F * k, 0xFFF0C0), out = argb(0F, EMBER);
        for (int i = 0; i < 3; i++) {
            Vec3 across = i == 0 ? side : i == 1 ? side.add(front).normalize() : side.subtract(front).normalize();
            Draw.quad(g, pose, cam, at.add(across.scale(0.32)), at.subtract(across.scale(0.32)), tip.subtract(across.scale(0.05)), tip.add(across.scale(0.05)), hot, hot, out, out);
        }
        buffers.endBatch(CineRenderTypes.glow());
        flare(pose, buffers, cam, GLOW, at, 1.4F * k * flick, 0F, argb(0.6F * k, FLAME));
        flare(pose, buffers, cam, STAR, at, 0.9F * k, time * 0.05F, argb(0.7F * k, 0xFFE0A0));
    }

    /** The two eyes lighting, cyan, before the mod's own glow is full; a star across them on the instant. */
    private void eyes(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float time) {
        float k = ramp(time, w.eyes, w.eyes + 8) * (1F - ramp(time, w.release + 30, w.release + 60));
        if (k <= 0.01F) return;
        Vec3 e = eye(time).add(front.scale(0.45));
        float flick = 0.85F + 0.15F * Mth.sin(time * 1.1F);
        for (int s = -1; s <= 1; s += 2) flare(pose, buffers, cam, GLOW, e.add(side.scale(0.2 * s)), 0.16F * k * flick, 0F, argb(0.85F * k, CYAN));
        float star = 1F - ramp(time, w.eyes, w.eyes + 18);
        flare(pose, buffers, cam, STAR, e, 1.2F * star * k, time * 0.02F, argb(0.8F * star, PALE));
    }

    private void shock(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, Vec3 at, float k, float speed, int rgb) {
        if (k < 0 || k >= 40) return;
        float r = 1 + k * speed * 1.1F;
        float a = 1F - k / 40F;
        decal(pose, buffers, cam, RING, at.add(0, 0.1, 0), r, 0, argb(0.85F * a, rgb));
        decal(pose, buffers, cam, RING, at.add(0, 0.11, 0), r * 0.8, 0, argb(0.4F * a, rgb));
    }

    private void burst(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float k) {
        float kk = Math.max(0, k);
        float a = 1F - kk / 30F;
        decal(pose, buffers, cam, BURST, base.add(0, 0.14, 0), 2 + kk * 0.3, kk * 0.03, argb(0.65F * a * a, PALE));
        flare(pose, buffers, cam, STAR, base.add(0, 1.2, 0), 3.5F * (1F - kk / 40F), kk * 0.05F, argb(0.7F * a, PALE));
    }

    @Override
    public @Nullable Fog fog(SceneCtx c, float partial) {
        float time = c.time(partial);
        float k = ramp(time, 0, 40) * (1F - 0.6F * ramp(time, w.release, w.fists)) * 0.55F;
        return new Fog(k, 40, 0.02F, 0.04F, 0.06F);
    }

    @Override
    public void end(SceneCtx c) {
        CineFx.vignette(0);
    }
}
