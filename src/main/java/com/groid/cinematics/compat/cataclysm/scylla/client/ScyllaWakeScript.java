package com.groid.cinematics.compat.cataclysm.scylla.client;

import com.groid.cinematics.compat.cataclysm.CataFx;
import com.groid.cinematics.compat.cataclysm.scylla.ScyllaBeats;
import com.groid.cinematics.cinema.client.CineFx;
import com.groid.cinematics.cinema.client.CineHud;
import com.groid.cinematics.cinema.client.CineSound;
import com.groid.cinematics.cinema.client.SceneCtx;
import com.groid.cinematics.cinema.client.Shot;
import com.groid.cinematics.cinema.fx.Ember;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * The Tide Wakes (see {@link ScyllaBeats.Wake}). The world tells it: in the dark water the Leviathan's pull whispers what it told
 * Captain Cornelia (that the guardian would fall); her last log entry; the lanterns of her fleet on the horizon, tolling a bell, and
 * the storm that sinks them. Scylla sleeps as her anchor and speaks from it: the clerk is dead, and still she is not free; she will
 * not let the sea be taken. Then the transformation: the storm gathers on the anchor, lightning on it faster and faster, waves rolling
 * in from every side, a whirlpool, a column of water, and she unfolds out of it in a burst of thunder.
 */
final class ScyllaWakeScript extends ScyllaScripts.Base {
    private static final Component DEEP = Component.translatable("cine.groidcinematics.scylla.deep");
    private static final int DEEP_COLOR = 0x8A7AE8, LANTERN = 0xFFD9A0;
    private final ScyllaBeats.Wake b = new ScyllaBeats.Wake();
    /** Three ships on the horizon behind her: distance, sideways offset (blocks). */
    private static final double[][] SHIPS = {{40, -15}, {47, 3}, {54, 19}};
    /** The ticks lightning falls on her anchor, closer and closer together. */
    private final List<Integer> strikes = new ArrayList<>();

    ScyllaWakeScript() {
        double t = b.stir + 6;
        while (t < b.release) {
            strikes.add((int) t);
            double u = (t - b.stir) / ScyllaBeats.Wake.TRANSFORM;
            t += 20 - 17 * Math.pow(u, 1.4);
        }
    }

    // ------------------------------------------------------------------ the camera

    @Override
    public @Nullable Shot shot(SceneCtx c) {
        track(c);
        int t = c.t();
        if (t < b.tide) {
            // the pull: low over the dark water, creeping in on the sleeping anchor, the horizon swaying like a dream
            double k = t / (double) b.tide;
            Vec3 ch = chest();
            Vec3 eye = ch.add(front.scale(17 - 6 * k)).add(0, -height * 0.3 + 0.6 * Math.sin(t * 0.035), 0).add(c.right.scale(1.5 * Math.sin(t * 0.021)));
            return new Shot(eye, ch.add(0, 0.2, 0), 62 - 8 * (float) k, (float) (5 * Math.sin(t * 0.03) * (1 - k)), t <= 0).asFree();
        }
        if (t < b.stir) {
            // she speaks from her anchor: one slow orbit, closing for the confession, drawing back to show what she sank, closing again
            double[][] keys = {
                    {b.tide, -62, 15, 0.5, 0.8, 58},
                    {b.helvar, -34, 10.5, 0.8, 1.0, 52},
                    {b.paid, -8, 6.2, 1.4, 1.5, 40},
                    {b.captain, 0, 16, 2.4, 1.6, 64},
                    {b.rise, 12, 10, 1.0, 1.5, 50},
                    {b.stir, 26, 9, -0.2, 1.6, 52}};
            return orbit(t, keys, t == b.tide);
        }
        if (t < b.release) {
            // the transformation: round the anchor faster and faster, lower and tighter, looking up at it as the storm closes
            double u = (t - b.stir) / (double) ScyllaBeats.Wake.TRANSFORM;
            double e = u * u * (3 - 2 * u);
            Vec3 ch = chest();
            double ang = Math.toRadians(26 + 250 * e);
            Vec3 eye = ch.add(front.yRot((float) ang).scale(9 - 3 * e)).add(0, -0.3 - 0.4 * e + 0.5 * Math.sin(t * 0.3) * u, 0);
            return new Shot(eye, ch.add(0, 0.1 + 0.7 * e, 0), 54 - 10 * (float) e, (float) (3 * Math.sin(t * 0.4) * u), false).asFree();
        }
        // she unfolds: thrown back, low, the camera drawing off as she rises, then a slow lift
        double k = smooth((t - b.release) / (double) (b.end - b.release));
        double snap = smooth((t - b.release) / (double) ScyllaBeats.SPAWN_TICKS);
        Vec3 ch = chest();
        Vec3 eye = ch.add(front.yRot((float) Math.toRadians(8 - 14 * k)).scale(8 + 5 * snap + 3 * k)).add(0, -2.2 + 1.5 * snap + 3 * k, 0);
        return new Shot(eye, ch.add(0, 1.4 + 0.8 * snap + 1.0 * k, 0), 58 - 8 * (float) snap + 6 * (float) k, 0, t == b.release).asFree();
    }

    // ------------------------------------------------------------------ cues

    @Override
    public void tick(SceneCtx c, int t) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        track(c);
        ScyllaFx.sweep();
        RandomSource rnd = c.random(t);
        // her own animation is held at its first frame until she is let go: then it plays, unheld
        if (t < b.release) hold(ScyllaBeats.SPAWN);
        Vec3 ch = chest(), hd = head();
        boolean dark = t < b.tide;
        CineFx.vignette(dark ? 0.65F : 0.3F);
        // ---- weather: a storm out at sea the whole time, closer once she speaks, a gale in the transformation
        float gale = ramp(t, b.stir, b.release);
        weather(c, (dark ? 3 : 7) + (int) (14 * gale), true, rnd);
        if (t % 40 == 0) CataFx.flat("minecraft:ambient.underwater.loop.additions", 0.7F, 0.6F);
        if (t % 90 == 10) CataFx.flat("minecraft:weather.rain", 0.5F, 0.7F);
        // ---- the pull: whispers rising off the water
        if (t >= b.whisper - 30 && t < b.tide) {
            for (int i = 0; i < 2; i++) {
                double a = rnd.nextDouble() * Math.PI * 2, d = 4 + rnd.nextDouble() * 14;
                Ember.drift(base.add(Math.cos(a) * d, 0.3, Math.sin(a) * d), new Vec3(0, 0.02 + rnd.nextDouble() * 0.03, 0), "minecraft:nautilus", 70, 0.1F, 0x9AA0FF, 0.7F);
            }
        }
        if (t == b.whisper) CineSound.line(ScyllaBeats.BANK, "whisper_fall", ch, DEEP, DEEP_COLOR);
        if (t == b.whisper + 8) CataFx.flat("minecraft:entity.warden.nearby_close", 0.8F, 0.5F);
        // ---- Cornelia's last entry, and her fleet's lanterns coming up on the horizon
        if (t == b.log) {
            CineHud.say(Component.translatable("cine.groidcinematics.scylla.log.who"), 0xE6D8B0, Component.translatable("cine.groidcinematics.scylla.log"), 130);
        }
        if (t >= b.log) fleet(c, t, rnd);
        // ---- she speaks, from her anchor
        if (t == b.tide) {
            CineFx.flash(0xCFEFFF, 0.5F, 0.08F);
            CineFx.shake(base, 60, 0.5F, 16);
            CataFx.flat("minecraft:entity.lightning_bolt.thunder", 0.9F, 0.7F);
            ScyllaFx.bolt(base.add(front.scale(7)), STORM, 0);
            ScyllaFx.spray(base, 60, 2.2, 0.5, rnd);
            CineSound.line(ScyllaBeats.BANK, "wake_tide", hd, NAME, COLOR);
        }
        if (t == b.helvar) CineSound.line(ScyllaBeats.BANK, "wake_helvar", hd, NAME, COLOR);
        if (t == b.paid) {
            CineSound.line(ScyllaBeats.BANK, "wake_paid", hd, NAME, COLOR);
            // a heartbeat under the floor: the thing she holds shut
            CataFx.flat("minecraft:entity.warden.heartbeat", 1.0F, 0.5F);
        }
        if (t == b.paid + 28) CataFx.flat("minecraft:entity.warden.heartbeat", 1.2F, 0.45F);
        if (t == b.captain) CineSound.line(ScyllaBeats.BANK, "wake_captain", hd, NAME, COLOR);
        if (t == b.rise) CineSound.line(ScyllaBeats.BANK, "wake_rise", hd, NAME, COLOR);
        // a soft light on her through her confession: pearl-white motes lifting off her
        if (t >= b.helvar && t < b.captain && t % 4 == 0) {
            Ember.drift(ch.add((rnd.nextDouble() - 0.5) * 2.4, (rnd.nextDouble() - 0.4) * 2, (rnd.nextDouble() - 0.5) * 2.4), new Vec3(0, 0.03, 0), "minecraft:glow", 50, 0.1F, 0xFFFFFF, 0.8F);
        }
        if (t >= b.stir) transformation(c, t, rnd, ch);
        if (t == b.title) {
            CineHud.title(new CineHud.Title(Component.translatable("cine.groidcinematics.scylla.title"),
                    Component.translatable("cine.groidcinematics.scylla.epithet"), 0xE6F8FF, 0x3AA8D0, 14, 58, 24));
            CataFx.flat("minecraft:block.bell.resonate", 0.8F, 0.7F);
        }
    }

    /** The anchor, the storm gathering on it, and what comes out. */
    private void transformation(SceneCtx c, int t, RandomSource rnd, Vec3 ch) {
        float u = Math.min(1F, (t - b.stir) / (float) ScyllaBeats.Wake.TRANSFORM);
        if (t == b.stir) {
            CataFx.flat("minecraft:entity.wither.ambient", 0.7F, 0.4F);
            CataFx.flat("cataclysm:leviathan_roar", 0.5F, 0.5F);
            CataFx.lightning(base.add(0, 9, 0), ScyllaBeats.Wake.TRANSFORM + 30, 12F);
        }
        if (t < b.release) {
            CineFx.tint(0x0A1830, 0.25F * u);
            if (t % 4 == 0) CineFx.shake(base, 60, 0.12F + 0.5F * u, 8);
            // lightning on the anchor, closer and closer together
            if (strikes.contains(t)) {
                ScyllaFx.bolt(base.add((rnd.nextDouble() - 0.5) * 1.5, 0, (rnd.nextDouble() - 0.5) * 1.5), STORM, 0);
                CataFx.flat("minecraft:entity.lightning_bolt.thunder", 0.6F + 0.5F * u, 0.6F + rnd.nextFloat() * 0.5F);
                CineFx.flash(0xCFEFFF, 0.18F + 0.45F * u, 0.18F);
                CineFx.shake(base, 60, 0.4F + 0.6F * u, 10);
                for (int i = 0; i < 10; i++) {
                    ScyllaFx.particle(ParticleTypes.ELECTRIC_SPARK, ch.add((rnd.nextDouble() - 0.5) * 2, (rnd.nextDouble() - 0.5) * 3, (rnd.nextDouble() - 0.5) * 2),
                            new Vec3((rnd.nextDouble() - 0.5) * 0.6, rnd.nextDouble() * 0.4, (rnd.nextDouble() - 0.5) * 0.6));
                }
            }
            // arcs crawling over the anchor between the strikes
            if (t % 2 == 0) {
                ScyllaFx.particle(ParticleTypes.ELECTRIC_SPARK, ch.add((rnd.nextDouble() - 0.5) * 1.6, (rnd.nextDouble() - 0.6) * 3.2, (rnd.nextDouble() - 0.5) * 1.6), Vec3.ZERO);
            }
            // waves rolling in from every side, more and more of them, to break on the dais
            int every = u < 0.5F ? 10 : u < 0.8F ? 6 : 3;
            if ((t - b.stir) % every == 0) {
                double a = rnd.nextDouble() * Math.PI * 2;
                Vec3 from = base.add(Math.cos(a) * 27, 0, Math.sin(a) * 27);
                ScyllaFx.waveAt(from, base, 46);
                CataFx.at("minecraft:entity.generic.splash", from, 8F, 0.5F + rnd.nextFloat() * 0.3F);
            }
            // a whirlpool winding in: spray and bubbles swept round the dais, tighter and faster
            for (int i = 0; i < 4 + (int) (14 * u); i++) {
                double a = rnd.nextDouble() * Math.PI * 2, d = 7 + rnd.nextDouble() * 12;
                Vec3 tangent = new Vec3(-Math.sin(a), 0, Math.cos(a)).scale(0.5 + 0.4 * u).add(Math.cos(a) * -0.18, 0.04, Math.sin(a) * -0.18);
                ScyllaFx.particle(rnd.nextInt(3) == 0 ? ParticleTypes.BUBBLE_POP : ParticleTypes.SPLASH, base.add(Math.cos(a) * d, 0.3 + rnd.nextDouble(), Math.sin(a) * d), tangent);
            }
            for (int i = 0; i < (int) (10 * u); i++) {
                double a = rnd.nextDouble() * Math.PI * 2, d = rnd.nextDouble() * (1.2 + 2.5 * u);
                ScyllaFx.particle(ParticleTypes.BUBBLE_COLUMN_UP, base.add(Math.cos(a) * d, 0.3 + rnd.nextDouble() * 4.0 * u, Math.sin(a) * d), new Vec3(0, 0.25 + 0.2 * u, 0));
            }
            if (t % 12 == 0) CataFx.at("minecraft:block.beacon.ambient", ch, 8F, 0.5F + 0.6F * u);
        }
        if (t == b.release) {
            // she breaks out of it
            CineFx.flash(0xFFFFFF, 0.8F, 0.09F);
            CineFx.shake(base, 80, 1.7F, 40);
            CataFx.flat("minecraft:entity.lightning_bolt.thunder", 1.4F, 0.55F);
            CataFx.flat("minecraft:entity.generic.explode", 0.9F, 0.7F);
            CataFx.flat("cataclysm:scylla_roar", 1.2F, 0.85F);
            for (int i = 0; i < 14; i++) {
                double a = Math.PI * 2 * i / 14 + 0.2, d = 4 + 6 * (i % 3);
                ScyllaFx.bolt(base.add(Math.cos(a) * d, 0, Math.sin(a) * d), STORM, i % 4 * 2);
            }
            // the sea thrown out from her on every side
            for (int i = 0; i < 8; i++) {
                double a = Math.PI * 2 * i / 8;
                Vec3 from = base.add(Math.cos(a) * 3, 0, Math.sin(a) * 3);
                ScyllaFx.waveAt(from, base.add(Math.cos(a) * 20, 0, Math.sin(a) * 20), 40);
            }
            ScyllaFx.spray(base, 240, 3.4, 1.0, rnd);
            for (int i = 0; i < 30; i++) {
                ScyllaFx.particle(ParticleTypes.ELECTRIC_SPARK, ch.add((rnd.nextDouble() - 0.5), (rnd.nextDouble() - 0.5) * 3, (rnd.nextDouble() - 0.5)), new Vec3((rnd.nextDouble() - 0.5), rnd.nextDouble() * 0.6, (rnd.nextDouble() - 0.5)));
            }
        }
        if (t > b.release && t < b.release + ScyllaBeats.SPAWN_TICKS) {
            // while she unfolds: the storm still on her
            if (t % 5 == 0) {
                double a = rnd.nextDouble() * Math.PI * 2, d = 3 + rnd.nextDouble() * 8;
                ScyllaFx.bolt(base.add(Math.cos(a) * d, 0, Math.sin(a) * d), STORM, 0);
                CataFx.flat("minecraft:entity.lightning_bolt.thunder", 0.5F, 0.7F + rnd.nextFloat() * 0.4F);
            }
            if (t % 8 == 0) {
                double a = rnd.nextDouble() * Math.PI * 2;
                ScyllaFx.waveAt(base.add(Math.cos(a) * 3, 0, Math.sin(a) * 3), base.add(Math.cos(a) * 20, 0, Math.sin(a) * 20), 36);
            }
            if (t % 3 == 0) ScyllaFx.spray(base.add((rnd.nextDouble() - 0.5) * 4, 0, (rnd.nextDouble() - 0.5) * 4), 14, 1.5, 0.7, rnd);
        }
    }

    /** The fleet's lanterns: steady until she sinks it. */
    private void fleet(SceneCtx c, int t, RandomSource rnd) {
        Vec3 away = front.scale(-1), side = new Vec3(-away.z, 0, away.x);
        for (int s = 0; s < SHIPS.length; s++) {
            Vec3 at = base.add(away.scale(SHIPS[s][0])).add(side.scale(SHIPS[s][1]));
            int out = b.sunk + 24 + s * 16;
            if (t >= b.sunk && t == b.sunk + s * 10) {
                ScyllaFx.bolt(at, STORM, 0);
                CataFx.flat("minecraft:entity.lightning_bolt.thunder", 0.9F, 0.6F + 0.1F * s);
                ScyllaFx.spray(at, 40, 3.0, 0.7, rnd);
                ScyllaFx.waveAt(base.add(away.scale(60)).add(side.scale(SHIPS[s][1])), at, 40);
                CineFx.shake(base, 80, 0.25F, 10);
            }
            if (t == out) {
                CataFx.at("minecraft:block.fire.extinguish", at, 6F, 0.5F);
                for (int k = 0; k < 6; k++) {
                    Ember.drift(at.add(0, 2, 0), new Vec3((rnd.nextDouble() - 0.5) * 0.1, 0.06, (rnd.nextDouble() - 0.5) * 0.1), "minecraft:big_smoke_" + rnd.nextInt(12), 80, 1.4F, 0x303A40, 0.6F);
                }
            }
            if (t >= out || t % 2 != 0) continue;
            // a hull of lanterns and a mast of three, swaying with the swell
            double sway = Math.sin(t * 0.07 + s) * 0.6;
            for (int i = 0; i < 6; i++) {
                Ember.drift(at.add(side.scale((i - 2.5) * 1.5)).add(0, 1.2 + sway * 0.3, 0), Vec3.ZERO, "minecraft:flame", 4, 0.55F, LANTERN, 0.9F);
            }
            for (int i = 0; i < 3; i++) Ember.drift(at.add(0, 4.5 + i * 3.2 + sway * 0.4, 0), Vec3.ZERO, "minecraft:flame", 4, 0.45F, LANTERN, 0.8F);
        }
        // the bell, far off, tolling for the ones who answered it
        if (t < b.sunk + 60 && (t - b.log) % 54 == 0) CataFx.at("minecraft:block.bell.use", base.add(front.scale(-44)), 12F, 0.45F);
    }

    @Override
    public @Nullable Fog fog(SceneCtx c, float partial) {
        float time = c.time(partial);
        // the deep, close and green-black; lifting to storm-grey as she wakes; black thunderheads closing in for the transformation
        float lift = ramp(time, b.tide, b.tide + 50);
        float closing = ramp(time, b.stir, b.release) * (1F - ramp(time, b.release, b.release + 30));
        float k = 0.9F * (1F - ramp(time, b.tide, b.tide + 40)) + 0.45F * lift * (1F - ramp(time, b.release, b.end)) + 0.4F * closing;
        float far = 18 + 70 * ramp(time, b.tide, b.tide + 60) - 40 * closing;
        return new Fog(k, far, 0.02F + 0.26F * lift * (1F - closing), 0.07F + 0.36F * lift * (1F - closing), 0.10F + 0.43F * lift * (1F - closing));
    }
}
