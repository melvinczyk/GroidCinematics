package com.groid.cinematics.compat.eeeab.nameless.client;

import com.eeeab.eeeabsmobs.sever.entity.mob.relicron.EntityNamelessGuardian;
import com.groid.cinematics.cinema.client.CineFx;
import com.groid.cinematics.cinema.client.CineHud;
import com.groid.cinematics.cinema.client.CineScript;
import com.groid.cinematics.cinema.client.CineSound;
import com.groid.cinematics.cinema.client.SceneCtx;
import com.groid.cinematics.cinema.client.Shot;
import com.groid.cinematics.cinema.fx.Ember;
import com.groid.cinematics.compat.eeeab.nameless.NamelessBeats;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import static com.groid.cinematics.compat.eeeab.nameless.client.NamelessArt.*;

/**
 * The Nameless Guardian: <b>its waking</b>. See {@link NamelessBeats.Wake}. A Builder guardian gone wrong, standing dead in the middle
 * of its chamber, dust coming down through the lamp light. Nothing is said: only its own machine sounds. Its core stutters, its rune
 * ring lights in the floor and the light climbs into it, its eyes open, and it wakes in its own activation. The art is EEEAB's own
 * (its rings, glows and guardian sparks), in its glow's blue.
 */
public final class NamelessScript implements CineScript {
    private static final String E = "eeeabsmobs:", CREAK = E + "entity.nameless_guardian.creak", IDLE = E + "entity.nameless_guardian.idle",
            WHINE = E + "entity.nameless_guardian.accumulating", WHINE_END = E + "entity.nameless_guardian.accumulating_end",
            STEP = E + "entity.nameless_guardian.step", POUNCE = E + "entity.nameless_guardian.pre_pounce", WHOOSH = E + "entity.nameless_guardian.whoosh",
            BOOT = E + "entity.relicron.active", AXE = E + "giant_axe_hit";

    private final NamelessBeats.Wake w = new NamelessBeats.Wake();
    private Vec3 base = Vec3.ZERO;
    private double height = 3.74;
    private Vec3 front = new Vec3(0, 0, 1);
    private Vec3 side = new Vec3(-1, 0, 0);

    private void track(SceneCtx c) {
        front = c.front;
        side = new Vec3(-front.z, 0, front.x);
        base = c.anchor;
        if (c.subject() instanceof EntityNamelessGuardian e && !e.isRemoved()) {
            base = e.position();
            height = Math.max(3, e.getBbHeight());
        }
    }

    private Vec3 pt(double f, double r, double u) {
        return base.add(front.scale(f)).add(side.scale(r)).add(0, u, 0);
    }

    /** Its core (the mod's own core part: 2.6 up, 0.8 ahead). */
    private Vec3 core() {
        return pt(0.8, 0, 2.6);
    }

    private Vec3 head() {
        return pt(0.45, 0, height * 0.86);
    }

    private Vec3 eye(boolean right) {
        return pt(1.0, right ? -0.2 : 0.2, height * 0.8);
    }

    // ------------------------------------------------------------------ camera

    @Override
    public @Nullable Shot shot(SceneCtx c) {
        track(c);
        int t = c.t();
        if (t < w.stir) {
            // its chamber: low across the floor toward the shape standing in the middle of it
            double k = ramp(t, 0, w.stir);
            return new Shot(pt(15 - 4 * k, 0.4, 1.3 + 0.5 * k), base.add(0, 2.0, 0), 50, t <= 0);
        }
        if (t < w.runes) {
            // round it, slowly, on its core as it stutters
            double k = ramp(t, w.stir, w.runes);
            double ang = Math.toRadians(-55 + 70 * k);
            Vec3 dir = front.scale(Math.cos(ang)).add(side.scale(Math.sin(ang)));
            return new Shot(base.add(dir.scale(8.5 - 1.5 * k)).add(0, 2.4, 0), core().add(0, -0.2, 0), 46, t == w.stir);
        }
        if (t < w.eyes) {
            // above, down on the rune ring lighting under it; then down with the light as it climbs into it
            double k = ramp(t, w.runes, w.eyes);
            double ang = Math.toRadians(30 + 50 * k);
            Vec3 dir = front.scale(Math.cos(ang)).add(side.scale(Math.sin(ang)));
            double up = 12 - 7.5 * ramp(t, w.climb, w.eyes);
            return new Shot(base.add(dir.scale(4 + 3 * k)).add(0, up, 0), base.add(0, 0.4 + 2 * ramp(t, w.climb, w.eyes), 0), 62 - 10 * (float) k, t == w.runes);
        }
        if (t < w.release) {
            // its face: the eyes open
            double k = ramp(t, w.eyes, w.release);
            Vec3 h = head();
            return new Shot(h.add(front.scale(5 - 1.8 * k)).add(side.scale(0.8 * (1 - k))).add(0, -0.5, 0), h, 40 - 8 * (float) k, t == w.eyes);
        }
        if (t < w.stand + 6) {
            // it wakes: low and wide, drawn back as it comes up
            double k = ramp(t, w.release, w.stand + 6);
            double hit = Math.max(0, 1 - Math.abs(t - w.release) / 8.0);
            RandomSource rs = RandomSource.create(t * 13L);
            Vec3 eye = pt(9 + 4 * k, 2.2 - 3 * k, 0.5 + 0.8 * k).add((rs.nextFloat() - 0.5) * 0.4 * hit, (rs.nextFloat() - 0.5) * 0.4 * hit, 0);
            return new Shot(eye, base.add(0, 1.9 + 0.7 * k, 0), 54 + 6 * (float) k, t == w.release);
        }
        // stood: low, looking up the length of it under the title, slowly round
        double k = ramp(t, w.stand + 6, w.end);
        double ang = Math.toRadians(20 - 40 * k);
        Vec3 dir = front.scale(Math.cos(ang)).add(side.scale(Math.sin(ang)));
        return new Shot(base.add(dir.scale(8 + 2.5 * k)).add(0, 0.5 + 1.0 * k, 0), base.add(0, height * 0.62, 0), 62, t == w.stand + 6);
    }

    // ------------------------------------------------------------------ cues

    @Override
    public void tick(SceneCtx c, int t) {
        track(c);
        RandomSource rnd = c.random(t);
        CineFx.vignette(0.5F);
        if (t == 0) CineFx.fade(0F, 0.05F);
        cues(t, rnd);
        dust(t, rnd);
        sparks(t, rnd);
    }

    /** How strongly the light is in it: its core's stutters, then the climb, steady from its eyes to the waking. */
    private float core(float time) {
        float s1 = pulse(time, w.stir, 7), s2 = pulse(time, w.flicker, 5), s3 = pulse(time, w.flicker + 13, 6) * 0.8F, s4 = pulse(time, w.runes - 6, 6) * 0.6F;
        // dimmed for its eyes' close-up (the core sits right under its face, knelt)
        float climb = ramp(time, w.climb, w.eyes) * (1F - ramp(time, w.release + 10, w.release + 30)) * (1F - 0.65F * ramp(time, w.eyes - 4, w.eyes + 4) * (1F - ramp(time, w.release - 4, w.release)));
        return Math.max(Math.max(Math.max(s1, s2), Math.max(s3, s4)), climb);
    }

    private static float pulse(float time, float at, float len) {
        float d = time - at;
        if (d < 0 || d > len * 2) return 0;
        return d < len * 0.25F ? d / (len * 0.25F) : 1F - (d - len * 0.25F) / (len * 1.75F);
    }

    /** Dust coming down through the lamp light, all over the chamber, until it wakes. */
    private void dust(int t, RandomSource rnd) {
        if (t > w.release + 30) return;
        for (int i = 0; i < 2; i++) {
            Vec3 at = base.add((rnd.nextDouble() - 0.5) * 26, 5 + rnd.nextDouble() * 6, (rnd.nextDouble() - 0.5) * 26);
            Ember.drift(at, new Vec3((rnd.nextFloat() - 0.5) * 0.01, -0.02 - rnd.nextFloat() * 0.02, (rnd.nextFloat() - 0.5) * 0.01), "minecraft:generic_" + rnd.nextInt(4),
                    120 + rnd.nextInt(60), 0.05F + rnd.nextFloat() * 0.05F, rnd.nextInt(3) == 0 ? LAMP : 0xBFB6A8, 0.55F);
        }
    }

    /** Its own sparks: off its core when it stutters; spiralling up round it as the light climbs; bursting off it as it wakes. */
    private void sparks(int t, RandomSource rnd) {
        float k = core(t);
        if (k > 0.3F && t < w.climb && rnd.nextFloat() < k) {
            Vec3 at = core();
            Ember.drift(at, new Vec3((rnd.nextFloat() - 0.5) * 0.12, 0.03 + rnd.nextFloat() * 0.06, (rnd.nextFloat() - 0.5) * 0.12), SPARKS[rnd.nextInt(SPARKS.length)],
                    16 + rnd.nextInt(10), 0.18F, rnd.nextBoolean() ? BLUE : PALE, 1F);
        }
        if (t >= w.climb && t < w.release) {
            for (int i = 0; i < 2; i++) {
                double a = rnd.nextDouble() * Math.PI * 2;
                Vec3 at = base.add(Math.cos(a) * 4.5, 0.1, Math.sin(a) * 4.5);
                Ember.spiral(at, base, 0.8, height * 0.75, SPARKS[rnd.nextInt(SPARKS.length)], 30 + rnd.nextInt(10), 0.16F, rnd.nextBoolean() ? BLUE : PALE, 1F);
            }
        }
        if (t >= w.release && t < w.release + 8) {
            for (int i = 0; i < 6; i++) {
                double a = rnd.nextDouble() * Math.PI * 2;
                Vec3 v = new Vec3(Math.cos(a) * 0.35, 0.1 + rnd.nextFloat() * 0.3, Math.sin(a) * 0.35);
                Ember.drift(core(), v, SPARKS[rnd.nextInt(SPARKS.length)], 20 + rnd.nextInt(12), 0.22F, rnd.nextBoolean() ? BLUE : WHITE, 1F);
            }
        }
    }

    private void cues(int t, RandomSource rnd) {
        // ---- the chamber: the lava under the grates, water dripping, chains
        if (t < w.release && t % 31 == 7) CineSound.at("minecraft:block.lava.pop", pt(rnd.nextInt(16) - 8, (rnd.nextFloat() - 0.5) * 16, -1), 1.4F, 0.8F + rnd.nextFloat() * 0.3F);
        if (t < w.release && t % 70 == 3) CineSound.flat("minecraft:block.lava.ambient", 0.4F, 0.7F);
        if (t < w.eyes && t % 41 == 13) CineSound.at("minecraft:block.pointed_dripstone.drip_water", pt(rnd.nextInt(14) - 4, (rnd.nextFloat() - 0.5) * 14, 6), 1.2F, 0.8F + rnd.nextFloat() * 0.3F);
        if (t < w.eyes && t % 57 == 22) CineSound.at("minecraft:block.chain.step", pt(rnd.nextInt(10), (rnd.nextFloat() - 0.5) * 12, 8), 1.5F, 0.5F);
        // ---- it stirs: a creak through it, the core stutters
        if (t == w.stir) {
            CineSound.at(CREAK, core(), 3F, 0.6F);
            CineSound.at("minecraft:block.beacon.deactivate", core(), 1.5F, 1.4F);
        }
        if (t == w.flicker || t == w.flicker + 13 || t == w.runes - 6) {
            CineSound.at("minecraft:block.beacon.ambient", core(), 2F, 1.2F + rnd.nextFloat() * 0.3F);
            CineSound.at(CREAK, base.add(0, 2, 0), 2F, 0.7F + rnd.nextFloat() * 0.15F);
        }
        if (t == w.flicker + 26) CineSound.at(IDLE, head(), 2F, 0.6F);
        // ---- its rune ring lights; the light climbs into it
        if (t == w.runes) {
            CineSound.at("minecraft:block.respawn_anchor.charge", base, 3F, 0.6F);
            CineSound.at("minecraft:block.beacon.power_select", base, 3F, 0.5F);
            CineFx.shake(base, 30, 0.08F, 8);
        }
        if (t == w.climb) {
            CineSound.at(WHINE, base.add(0, 2, 0), 3F, 1.5F);
            CineSound.at("minecraft:block.beacon.activate", base, 3F, 0.6F);
        }
        if (t > w.climb && t < w.eyes && t % 10 == 0) CineSound.at("minecraft:block.amethyst_block.chime", base.add(0, ramp(t, w.climb, w.eyes) * height, 0), 2F, 0.6F + ramp(t, w.climb, w.eyes));
        // ---- its eyes open
        if (t == w.eyes) {
            CineSound.at(WHINE_END, head(), 3F, 2F);
            CineSound.at(BOOT, head(), 3F, 0.8F);
        }
        if (t == w.release - 6) CineSound.at(E + "infrared_ray.target_lock", head(), 2.5F, 0.8F);
        // ---- it wakes (its own activation under these)
        if (t == w.release) {
            CineFx.shake(base, 60, 0.5F, 24);
            CineFx.flash(PALE, 0.3F, 0.06F);
            CineSound.at(BOOT, base, 5F, 0.7F);
            CineSound.at("minecraft:block.respawn_anchor.set_spawn", base, 4F, 0.6F);
        }
        if (t == w.release + 6 || t == w.release + 22 || t == w.release + 38) CineSound.at(CREAK, base.add(0, 2, 0), 3F, 0.55F + rnd.nextFloat() * 0.2F);
        if (t == w.release + 14 || t == w.release + 34) CineSound.at(STEP, base, 3F, 0.8F);
        if (t == w.stand - 10) {
            CineSound.at(POUNCE, base.add(0, 2, 0), 4F, 0.8F);
            CineSound.at(WHOOSH, base.add(0, 2, 0), 3F, 0.7F);
        }
        if (t == w.stand - 2) {
            CineFx.shake(base, 80, 0.9F, 24);
            CineFx.blur(4F);
            CineSound.at(AXE, base, 6F, 0.3F);
            CineSound.at("minecraft:entity.generic.explode", base, 3F, 0.6F);
        }
        if (t == w.title) {
            CineHud.title(new CineHud.Title(Component.translatable("cine.groidcinematics.nameless.wake"),
                    Component.translatable("cine.groidcinematics.nameless.wake.sub"), PALE, BLUE, 18, 70, 30, 3.8F));
            CineSound.sting();
        }
    }

    // ------------------------------------------------------------------ the world

    @Override
    public void render(SceneCtx c, PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float partial) {
        track(c);
        float time = c.time(partial);
        Vec3 floor = base.add(0, 0.05, 0);
        // its rune ring in the floor: lit from the runes, gone dark once it stands
        float ring = ramp(time, w.runes, w.runes + 18) * (1F - ramp(time, w.release + 20, w.release + 50));
        if (ring > 0.01F) {
            float beat = 0.8F + 0.2F * Mth.sin(time * 0.3F);
            decal(pose, buffers, cam, RADIAL, floor, 5.5, 0, argb(0.3F * ring, DEEP));
            decal(pose, buffers, cam, RING, floor.add(0, 0.01, 0), 5.0, time * 0.01, argb(0.85F * ring * beat, BLUE));
            decal(pose, buffers, cam, CRIT, floor.add(0, 0.02, 0), 3.4, -time * 0.015, argb(0.6F * ring * beat, PALE));
            decal(pose, buffers, cam, GLOW, floor.add(0, 0.015, 0), 4.0, 0, argb(0.25F * ring, BLUE));
        }
        // the light climbing up into it
        float climb = ramp(time, w.climb, w.eyes) * (1F - ramp(time, w.release, w.release + 16));
        if (climb > 0.01F) column(pose, buffers, cam, floor, height * Math.min(1F, climb * 1.2F), 1.6, argb(0.35F * climb, BLUE));
        // its core: the stutters, then lit as the light reaches it
        float k = core(time);
        if (k > 0.01F) {
            flare(pose, buffers, cam, GLOW, core(), 1.1F * k, 0F, argb(0.8F * k, BLUE));
            flare(pose, buffers, cam, ORB, core(), 0.45F * k, 0F, argb(k, WHITE));
            flare(pose, buffers, cam, FLASH, core(), 1.4F * k, time * 0.04F, argb(0.5F * k, PALE));
        }
        // its eyes open, then its own glow takes them
        float eyes = ramp(time, w.eyes, w.eyes + 10) * (1F - ramp(time, w.release + 10, w.release + 30));
        if (eyes > 0.01F) {
            float flick = time < w.eyes + 14 ? (Mth.sin(time * 2.7F) > -0.3F ? 1F : 0.25F) : 1F;
            for (boolean r : new boolean[]{false, true}) {
                flare(pose, buffers, cam, GLOW, eye(r), 0.5F * eyes, 0F, argb(0.9F * eyes * flick, BLUE));
                flare(pose, buffers, cam, ORB, eye(r), 0.16F * eyes, 0F, argb(eyes * flick, WHITE));
            }
        }
        // the waking's burst, and its axe coming down
        shock(pose, buffers, cam, base, time - w.release, 0.5F, PALE);
        for (int i = 0; i < 3; i++) shock(pose, buffers, cam, base, time - (w.stand - 2 + i * 5), 0.9F, i == 0 ? WHITE : BLUE);
    }

    @Override
    public @Nullable Fog fog(SceneCtx c, float partial) {
        float time = c.time(partial);
        float k = 0.45F * (1F - 0.6F * ramp(time, w.release, w.stand));
        return new Fog(k, 36, 0.06F, 0.05F, 0.04F, 6);
    }

    @Override
    public void end(SceneCtx c) {
        CineFx.vignette(0);
    }
}
