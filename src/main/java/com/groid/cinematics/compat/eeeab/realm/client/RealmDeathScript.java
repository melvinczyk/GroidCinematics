package com.groid.cinematics.compat.eeeab.realm.client;

import com.eeeab.eeeabsmobs.sever.entity.mob.relicron.EntityRealmWarden;
import com.groid.cinematics.cinema.client.CineFx;
import com.groid.cinematics.cinema.client.CineHud;
import com.groid.cinematics.cinema.client.CineScript;
import com.groid.cinematics.cinema.client.CineSound;
import com.groid.cinematics.cinema.client.SceneCtx;
import com.groid.cinematics.cinema.client.Shot;
import com.groid.cinematics.cinema.fx.Ember;
import com.groid.cinematics.compat.eeeab.realm.RealmBeats;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import static com.groid.cinematics.compat.eeeab.realm.client.RealmArt.*;

/**
 * The Realm Warden's death. See {@link RealmBeats.Death}. It staggers in its own death animation, shorting out red, its glow
 * sputtering; the core in its chest builds, white-hot; it blows, and the body bursts into every part it was built from
 * ({@link RealmWreck}: its own model, piece by piece), thrown and tumbling over the floor, arcing to each other; one by one the parts
 * go dark, the head's eyes last. Then it is dark, and smoke.
 */
public final class RealmDeathScript implements CineScript, RealmLook.Driver {
    private static final String ART = "eeeabsmobs";
    private static final String ZAP = ART + ":entity.relic_observer.attack", SERVO = ART + ":entity.nameless_guardian.creak", CLANK = "cataclysm:robot_hurt",
            EMP = "cataclysm:emp_activated", WHINE = ART + ":entity.nameless_guardian.accumulating";

    private final RealmBeats.Death w = new RealmBeats.Death();
    private Vec3 base = Vec3.ZERO;
    private double height = 4.45;
    private Vec3 front = new Vec3(0, 0, 1);
    private Vec3 side = new Vec3(-1, 0, 0);
    private RealmWreck wreck;
    private boolean tried;

    private void track(SceneCtx c) {
        front = c.front;
        side = new Vec3(-front.z, 0, front.x);
        if (wreck != null) return;
        base = c.anchor;
        if (c.subject() instanceof EntityRealmWarden e && !e.isRemoved()) {
            base = e.position();
            height = Math.max(3, e.getBbHeight());
        }
    }

    private Vec3 pt(double f, double r, double u) {
        return base.add(front.scale(f)).add(side.scale(r)).add(0, u, 0);
    }

    private Vec3 core() {
        return base.add(front.scale(0.6)).add(0, height * 0.55, 0);
    }

    @Override
    public boolean hides(SceneCtx c, Entity e) {
        return wreck != null && e == c.subject();
    }

    @Override
    public RealmLook.Glow glow(SceneCtx c, float time) {
        RandomSource r = RandomSource.create(c.seed + (long) (time * 1.5F) * 104729);
        if (time < w.core) return new RealmLook.Glow(0F, r.nextFloat() < 0.55F ? 0.6F + 0.4F * r.nextFloat() : 0F);
        // the core building: the whole of it over-bright
        float k = ramp(time, w.core, w.split);
        return new RealmLook.Glow(0F, r.nextFloat() < 0.2F * (1F - k) ? 0.3F : 0.8F + 0.7F * k);
    }

    // ------------------------------------------------------------------ camera

    @Override
    public @Nullable Shot shot(SceneCtx c) {
        track(c);
        int t = c.t();
        if (t < w.core) {
            // the killing blow: it staggers, three-quarter, the camera knocked about
            RandomSource rs = RandomSource.create(t * 19L);
            double j = 0.3 * (1 - t / (double) w.core);
            return new Shot(pt(8, 5, 2.2).add((rs.nextFloat() - 0.5) * j, (rs.nextFloat() - 0.5) * j, 0), base.add(0, height * 0.5, 0), 54, t == 0);
        }
        if (t < w.split) {
            // the core building: pushing in on its chest
            double k = ramp(t, w.core, w.split);
            Vec3 cc = core();
            RandomSource rs = RandomSource.create(t * 7L);
            double j = 0.12 * k;
            return new Shot(cc.add(front.scale(6 - 2.5 * k)).add(side.scale(1.5 - k)).add((rs.nextFloat() - 0.5) * j, (rs.nextFloat() - 0.5) * j, 0), cc, 46 - 8 * (float) k, t == w.core);
        }
        if (t < w.settle) {
            // it blows: thrown back wide as the parts fly
            double k = ramp(t, w.split, w.settle);
            RandomSource rs = RandomSource.create(t * 11L);
            double j = 0.5 * Math.max(0, 1 - (t - w.split) / 14.0);
            Vec3 eye = pt(9 + 7 * k, 6 + 3 * k, 3 + 2 * k).add((rs.nextFloat() - 0.5) * j, (rs.nextFloat() - 0.5) * j, 0);
            return new Shot(eye, base.add(0, 1.5 - 0.8 * k, 0), 60 + 6 * (float) k, t == w.split);
        }
        if (t < w.eyes - 10) {
            // the wreck scattered over the floor, going dark: low, slowly round
            double k = ramp(t, w.settle, w.eyes - 10);
            double ang = Math.toRadians(40 - 70 * k);
            Vec3 dir = front.scale(Math.cos(ang)).add(side.scale(Math.sin(ang)));
            return new Shot(base.add(dir.scale(12 - 2 * k)).add(0, 2.2 - 0.8 * k, 0), base.add(0, 0.6, 0), 58, t == w.settle);
        }
        // the head, last to go out
        Vec3 h = head(t - w.split);
        double k = ramp(t, w.eyes - 10, w.end);
        return new Shot(h.add(front.scale(3.2 - 0.8 * k)).add(side.scale(1.2)).add(0, 0.8 - 0.3 * k, 0), h, 44 - 6 * (float) k, t == w.eyes - 10);
    }

    /** Where its head is, {@code since} ticks after it blew (it whole before). */
    private Vec3 head(float since) {
        if (wreck != null) for (int i = 0; i < wreck.size(); i++) if (wreck.isHead(i)) return wreck.where(i, Math.max(0F, since));
        return base.add(0, height * 0.86, 0);
    }

    // ------------------------------------------------------------------ cues

    @Override
    public void tick(SceneCtx c, int t) {
        track(c);
        RandomSource rnd = c.random(t);
        CineFx.vignette(0.6F);
        cues(t, rnd);
        embers(t, rnd);
        if (t == w.end - 22) CineFx.fade(1F, 0.06F);
    }

    private static String snd(String id) {
        return ART + ":entity.realm_warden." + id;
    }

    private Vec3 onFrame(RandomSource rnd) {
        return base.add(front.scale(0.5)).add((rnd.nextFloat() - 0.5) * 2.6, 0.5 + rnd.nextFloat() * (height - 1), (rnd.nextFloat() - 0.5) * 2.6);
    }

    private void sparks(RandomSource rnd, Vec3 at, int n, double speed, int rgb) {
        for (int i = 0; i < n; i++) {
            double a = rnd.nextDouble() * Math.PI * 2, v = speed * (0.3 + rnd.nextDouble());
            Ember.drift(at, new Vec3(Math.cos(a) * v, 0.05 + rnd.nextFloat() * 0.35, Math.sin(a) * v), "minecraft:generic_" + rnd.nextInt(8), 14 + rnd.nextInt(16), 0.17F, rgb, 1F);
        }
    }

    private void smoke(RandomSource rnd, Vec3 at, int n, float size) {
        for (int i = 0; i < n; i++)
            Ember.drift(at.add((rnd.nextFloat() - 0.5) * 0.5, 0, (rnd.nextFloat() - 0.5) * 0.5), new Vec3((rnd.nextFloat() - 0.5) * 0.03, 0.03 + rnd.nextFloat() * 0.05, (rnd.nextFloat() - 0.5) * 0.03),
                    "minecraft:generic_" + rnd.nextInt(8), 50 + rnd.nextInt(30), size, 0x262626, 0.75F);
    }

    private void embers(int t, RandomSource rnd) {
        if (t < w.split && t % 2 == 0) sparks(rnd, onFrame(rnd), 4 + (t > w.core ? 6 : 0), 0.2, rnd.nextBoolean() ? RED : EMBER);
        if (t == w.split) {
            sparks(rnd, core(), 140, 0.9, RED);
            sparks(rnd, core(), 60, 0.6, ROSE);
            smoke(rnd, base.add(0, 1, 0), 30, 1.2F);
        }
        if (wreck != null && t > w.split && t % 3 == 0) {
            float since = t - w.split;
            for (int i = 0; i < wreck.size(); i++) {
                if (rnd.nextFloat() > 0.25F) continue;
                Vec3 at = wreck.where(i, since);
                boolean lit = since < wreck.darkAt(i);
                if (lit && rnd.nextFloat() < 0.5F) sparks(rnd, at, 3, 0.12, RED);
                smoke(rnd, at, 1, lit ? 0.5F : 0.7F);
            }
        }
    }

    private void cues(int t, RandomSource rnd) {
        if (t == 0) {
            CineFx.flash(ROSE, 0.4F, 0.08F);
            CineFx.shake(base, 50, 0.8F, 20);
            CineSound.at(snd("death1"), base, 8F, 0.8F);
            CineSound.at(CLANK, base, 4F, 0.5F);
        }
        if (t < w.split && t % 3 == 0 && rnd.nextFloat() < 0.7F) CineSound.at(ZAP, onFrame(rnd), 1.6F, 0.7F + rnd.nextFloat() * 0.5F);
        if (t == 14 || t == 26) CineSound.at(SERVO, base.add(0, 2, 0), 4F, 0.4F);
        if (t == w.core) {
            CineSound.at(WHINE, core(), 6F, 0.7F);
            CineSound.at("minecraft:entity.warden.sonic_charge", core(), 4F, 0.8F);
            CineSound.at(snd("death2"), base, 6F, 0.7F);
        }
        if (t > w.core && t < w.split && t % 5 == 0) CineSound.at(snd("short_hum"), core(), 3F, 0.6F + (t - w.core) / (float) (w.split - w.core));
        if (t == w.split) {
            CineFx.flash(0xFFD8C8, 0.5F, 0.06F);
            CineFx.shake(base, 110, 1.6F, 50);
            CineFx.blur(8F);
            CineSound.at(snd("blast"), base, 10F, 0.6F);
            CineSound.at(EMP, base, 8F, 0.5F);
            CineSound.at("minecraft:entity.generic.explode", base, 8F, 0.5F);
            CineSound.at("minecraft:entity.warden.sonic_boom", base, 5F, 0.5F);
            CineSound.at(snd("death3"), base, 8F, 0.8F);
            CineSound.flat("minecraft:entity.iron_golem.death", 0.7F, 0.5F);
        }
        if (t > w.split && t < w.split + 24 && t % 3 == 0) CineFx.blur(4F * (1F - (t - w.split) / 24F));
        // the parts landing: clanks and scrapes
        if (t > w.split + 8 && t < w.settle + 10 && t % 4 == 0 && rnd.nextFloat() < 0.6F)
            CineSound.at(rnd.nextBoolean() ? "minecraft:block.anvil.land" : "minecraft:block.chain.fall", base.add((rnd.nextFloat() - 0.5) * 12, 0, (rnd.nextFloat() - 0.5) * 12), 1.6F, 0.5F + rnd.nextFloat() * 0.3F);
        // going dark, piece by piece
        if (wreck != null) {
            for (int i = 0; i < wreck.size(); i++) {
                if (t == w.split + (int) wreck.darkAt(i)) {
                    Vec3 at = wreck.where(i, t - w.split);
                    CineSound.at("minecraft:block.beacon.deactivate", at, wreck.isHead(i) ? 3F : 1.2F, 0.6F + rnd.nextFloat() * 0.3F);
                    CineSound.at(ZAP, at, 1F, 1.6F);
                }
            }
        }
        if (t > w.settle && t < w.eyes + 10 && t % 9 == 0 && rnd.nextFloat() < 0.6F) CineSound.at(ZAP, base.add((rnd.nextFloat() - 0.5) * 10, 0.3, (rnd.nextFloat() - 0.5) * 10), 0.9F, 1.3F + rnd.nextFloat() * 0.4F);
        if (t == w.eyes + 22) CineSound.at(snd("short_hum"), head(t - w.split), 2F, 0.4F);
        if (t == w.eyes + 30) {
            CineHud.title(new CineHud.Title(Component.translatable("cine.groidcinematics.realm.death"),
                    Component.translatable("cine.groidcinematics.realm.death.sub"), 0xBFBFBF, 0x7A2A26, 12, 40, 18, 3.4F));
        }
    }

    // ------------------------------------------------------------------ the world

    @Override
    public void render(SceneCtx c, PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float partial) {
        track(c);
        float time = c.time(partial);
        if (!tried && time >= w.split) {
            // the instant it blows: its body as it is now, taken apart (its last render posed the model)
            tried = true;
            if (c.subject() instanceof EntityRealmWarden e && !e.isRemoved()) {
                base = e.position();
                // its parts go dark one by one from fade (ticks after the split), the head's eyes last
                wreck = RealmWreck.capture(e, partial, core(), w.fade - w.split, w.eyes - w.split - 20, w.eyes - w.split + 14, c.seed);
            }
        }
        RealmFxClient.palette(true);
        shorting(pose, buffers, cam, time, c.seed);
        coreBuild(pose, buffers, cam, time);
        if (wreck != null) {
            float since = time - w.split;
            wreck.render(pose, buffers, cam, since, 1F);
            arcsBetween(pose, buffers, cam, since, c.seed);
            headEyes(pose, buffers, cam, since);
        }
        blast(pose, buffers, cam, time, c.seed);
        RealmFxClient.palette(false);
    }

    /** Red electricity all over it as it dies, more as the core builds. */
    private void shorting(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float time, long seed) {
        if (time >= w.split) return;
        float k = 0.5F + 0.5F * ramp(time, w.core, w.split);
        RandomSource r = RandomSource.create(seed + (long) (time / 2) * 733);
        for (int i = 0; i < 2 + (int) (6 * k); i++) {
            Vec3 s = onFrame(r);
            Vec3 e = r.nextFloat() < 0.3F ? base.add((r.nextDouble() - 0.5) * 8, 0.05, (r.nextDouble() - 0.5) * 8)
                    : s.add((r.nextDouble() - 0.5) * 3, (r.nextDouble() - 0.5) * 3, (r.nextDouble() - 0.5) * 3);
            RealmFxClient.bolt(pose, buffers, cam, s, e, 0.08F, r.nextLong(), k, r.nextFloat() < 0.4F);
        }
    }

    /** The core in its chest building, white-hot in red, until it blows. */
    private void coreBuild(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float time) {
        if (time < w.core || time >= w.split) return;
        float k = ramp(time, w.core, w.split);
        float pulse = 0.85F + 0.15F * Mth.sin(time * (1F + 2F * k));
        Vec3 cc = core().add(front.scale(0.6));
        flare(pose, buffers, cam, E_GLOW, cc, (1F + 4F * k) * pulse, 0F, argb(0.7F, RED));
        flare(pose, buffers, cam, have(BFB_LIGHT, E_GLOW), cc, (0.5F + 2F * k) * pulse, 0F, argb(0.9F, 0xFFF0E8));
        flare(pose, buffers, cam, have(BFB_STAR, E_STAR), cc, 1F + 5F * k, time * 0.06F, argb(0.8F * k, ROSE));
        decal(pose, buffers, cam, E_GLOW, base.add(0, 0.06, 0), 3 + 5 * k, 0, argb(0.4F * k, RED));
    }

    /** The blow-out: white going red, the soul explosion, a dome, EM pulses racing out, lightning thrown off. */
    private void blast(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float time, long seed) {
        float since = time - w.split;
        if (since < 0 || since >= 50) return;
        float k = since / 50F, a = 1F - k;
        Vec3 cc = core();
        flare(pose, buffers, cam, have(frame(SOUL_RED, since / 26F), E_GLOW), cc, 4.5F, 0F, argb(since < 26 ? 1F : 0F, 0xFFFFFF));
        flare(pose, buffers, cam, have(BFB_LIGHT, E_GLOW), cc, 4F * a * a, 0F, argb(a * a, 0xFFFFFF));
        flare(pose, buffers, cam, E_GLOW, cc, 7F * (0.4F + k), 0F, argb(0.4F * a, RED));
        dome(pose, buffers, cam, base, 3 + since * 0.4, argb(0.45F * a, ROSE));
        for (int i = 0; i < 3; i++) {
            float s = since - i * 6;
            if (s >= 0) decal(pose, buffers, cam, have(PULSE, E_RING), base.add(0, 0.1 + i * 0.01, 0), 2 + s * 0.75, i, argb(Math.max(0F, 1F - s / 40F), 0xFFFFFF));
        }
        decal(pose, buffers, cam, have(CRACK, E_RADIAL), base.add(0, 0.05, 0), 5, 0.3, argb(Math.min(1F, 2.5F * a), 0xFFFFFF));
        if (since < 14) {
            RandomSource r = RandomSource.create(seed + (long) (since / 2) * 29);
            for (int i = 0; i < 10; i++) {
                double ang = r.nextDouble() * Math.PI * 2;
                Vec3 to = base.add(Math.cos(ang) * (5 + r.nextDouble() * 8), 0.2 + r.nextDouble() * 5, Math.sin(ang) * (5 + r.nextDouble() * 8));
                RealmFxClient.bolt(pose, buffers, cam, cc, to, 0.15F, r.nextLong(), 1F - since / 14F, true);
            }
        }
    }

    /** Arcs jumping between the parts still lit, fewer and fewer. */
    private void arcsBetween(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float since, long seed) {
        if (since < 4) return;
        RandomSource r = RandomSource.create(seed + (long) (since / 2) * 389);
        int n = wreck.size();
        for (int k = 0; k < 6; k++) {
            int i = r.nextInt(n), j = r.nextInt(n);
            if (i == j || since > wreck.darkAt(i) || since > wreck.darkAt(j) || r.nextFloat() < 0.4F) continue;
            Vec3 a = wreck.where(i, since), b = wreck.where(j, since);
            if (a.distanceTo(b) > 7) continue;
            RealmFxClient.bolt(pose, buffers, cam, a, b, 0.07F, r.nextLong(), 0.8F, false);
        }
    }

    /** The head's eyes: two red points, flickering out last. */
    private void headEyes(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float since) {
        float out = w.eyes - w.split + 14;
        if (since > out + 12) return;
        Vec3 h = head(since);
        float k = 1F - ramp(since, out, out + 12);
        if (since > out - 20 && ((int) (since * 1.3F)) % 4 == 0) k *= 0.2F;
        flare(pose, buffers, cam, E_GLOW, h.add(0, 0.2, 0), 0.5F * k, 0F, argb(0.9F * k, RED));
    }

    @Override
    public @Nullable Fog fog(SceneCtx c, float partial) {
        float time = c.time(partial);
        float k = 0.25F + 0.4F * ramp(time, w.settle, w.end);
        return new Fog(k, 32, 0.03F, 0.015F, 0.015F, 5);
    }

    @Override
    public void end(SceneCtx c) {
        CineFx.vignette(0);
        CineFx.fade(0F, 0.08F);
        RealmFxClient.palette(false);
    }
}
