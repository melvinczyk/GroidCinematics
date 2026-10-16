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

/**
 * Her two phase changes. <b>The Tide Rises</b> (two thirds): she calls the sea and the storm to her, rain thickening, a bolt
 * storm over her, a ring of lightning as her own enchanting begins. <b>The Deep Stirs</b> (one third): the water goes black from
 * the bottom up, the Leviathan's marks burn into the floor round her, its heartbeat under everything; she begs the one who is
 * wounding her to stop, and takes her hold on it again.
 */
final class ScyllaPhaseScript extends ScyllaScripts.Base {
    private final boolean deep;
    private final ScyllaBeats.Tide tb;
    private final ScyllaBeats.Deep db;
    private final int a1, a2, a3, release, title, end;

    ScyllaPhaseScript(boolean deep) {
        this.deep = deep;
        this.tb = deep ? null : new ScyllaBeats.Tide();
        this.db = deep ? new ScyllaBeats.Deep() : null;
        a1 = deep ? db.no : tb.one;
        a2 = deep ? db.crack : tb.two;
        a3 = deep ? db.hold : -1;
        release = deep ? db.release : tb.release;
        title = deep ? db.title : tb.title;
        end = deep ? db.end : tb.end;
    }

    @Override
    public @Nullable Shot shot(SceneCtx c) {
        track(c);
        int t = c.t();
        double[][] keys = deep ? new double[][]{
                // low and close, the floor going dark under her; shrinking from the thing below
                {0, -40, 11, -0.4, 1.0, 56},
                {a2, -18, 7.5, 0.0, 1.4, 46},
                {a3, 8, 6.5, 0.6, 1.6, 40},
                {release, 24, 9.5, -0.6, 1.8, 52},
                {end, 10, 15, 3.0, 1.8, 60}}
                : new double[][]{
                // wide and low, the sea heaving; closing as she calls the storm
                {0, -48, 13, -0.2, 1.0, 56},
                {a2, -20, 9, 0.3, 1.4, 48},
                {release, 14, 8, 0.0, 1.8, 46},
                {end, 0, 16, 3.5, 2.0, 62}};
        return orbit(t, keys, t <= 0);
    }

    @Override
    public void tick(SceneCtx c, int t) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        track(c);
        ScyllaFx.sweep();
        RandomSource rnd = c.random(t);
        if (t < release) hold(deep ? ScyllaBeats.ENCHANT_2 : ScyllaBeats.ENCHANT_1);
        Vec3 hd = head();
        float k = ramp(t, 0, release);
        CineFx.vignette(deep ? 0.35F + 0.4F * k : 0.3F);
        if (!deep) {
            // ---- the Tide Rises
            weather(c, 5 + (int) (10 * k), true, rnd);
            if (t == a1) CineSound.line(ScyllaBeats.BANK, "tide_one", hd, NAME, COLOR);
            if (t == a2) {
                CineSound.line(ScyllaBeats.BANK, "tide_two", hd, NAME, COLOR);
                CataFx.lightning(base.add(0, 8, 0), 90, 14F);
            }
            if (t >= a2 && t < release && t % 6 == 0) {
                double a = rnd.nextDouble() * Math.PI * 2, d = 5 + rnd.nextDouble() * 9;
                ScyllaFx.bolt(base.add(Math.cos(a) * d, 0, Math.sin(a) * d), STORM, 0);
                CataFx.flat("minecraft:entity.lightning_bolt.thunder", 0.6F, 0.7F + rnd.nextFloat() * 0.4F);
            }
            if (t >= a1 && t < release && t % 7 == 0) {
                // the tide coming in from every side to break on her dais
                double a = rnd.nextDouble() * Math.PI * 2;
                Vec3 from = base.add(Math.cos(a) * 25, 0, Math.sin(a) * 25);
                ScyllaFx.waveAt(from, base, 44);
                CataFx.at("minecraft:entity.generic.splash", from, 8F, 0.5F + rnd.nextFloat() * 0.3F);
            }
            if (t >= a1 && t < release && t % 3 == 0) {
                // the sea drawn up round her feet
                double a = rnd.nextDouble() * Math.PI * 2, d = 2 + rnd.nextDouble() * 4;
                Vec3 p = base.add(Math.cos(a) * d, 0.2, Math.sin(a) * d);
                ScyllaFx.particle(ParticleTypes.BUBBLE_COLUMN_UP, p, new Vec3(0, 0.15, 0));
                ScyllaFx.spray(p, 5, 0.6, 0.5, rnd);
            }
            if (t == release) {
                CineFx.flash(0xE8FAFF, 0.9F, 0.06F);
                CineFx.shake(base, 70, 1.1F, 28);
                CataFx.flat("minecraft:entity.lightning_bolt.thunder", 1.2F, 0.6F);
                CataFx.flat("cataclysm:scylla_roar", 1.0F, 1.0F);
                for (int i = 0; i < 10; i++) {
                    double a = Math.PI * 2 * i / 10;
                    ScyllaFx.bolt(base.add(Math.cos(a) * 8, 0, Math.sin(a) * 8), STORM, i % 3 * 2);
                }
                ScyllaFx.spray(base, 130, 3.2, 0.9, rnd);
                for (int i = 0; i < 8; i++) {
                    double a = Math.PI * 2 * i / 8;
                    ScyllaFx.waveAt(base.add(Math.cos(a) * 3, 0, Math.sin(a) * 3), base.add(Math.cos(a) * 20, 0, Math.sin(a) * 20), 40);
                }
            }
            if (t == title) {
                CineHud.title(new CineHud.Title(Component.translatable("cine.groidcinematics.scylla.tide"), Component.empty(), 0xE6F8FF, 0x3AA8D0, 10, 36, 18, 3.4F));
                CataFx.flat("minecraft:block.bell.resonate", 0.7F, 0.8F);
            }
            return;
        }
        // ---- the Deep Stirs
        weather(c, 4, true, rnd);
        // the water going black from the bottom up: ink rising off the floor, the Leviathan's marks burning in
        if (t % 2 == 0) {
            double a = rnd.nextDouble() * Math.PI * 2, d = rnd.nextDouble() * 14;
            ScyllaFx.particle(ParticleTypes.SQUID_INK, base.add(Math.cos(a) * d, 0.2, Math.sin(a) * d), new Vec3(0, 0.06 + 0.1 * k, 0));
        }
        if (t == a1 - 10 || t == a2 || t == a3 - 10) {
            for (int i = 0; i < 4; i++) {
                double a = Math.PI * 2 * i / 4 + t * 0.01, d = 5 + 2.5 * (i % 2);
                ScyllaFx.mark(base.add(Math.cos(a) * d, 0, Math.sin(a) * d), 80);
            }
            CataFx.flat("cataclysm:leviathan_roar", 0.7F, 0.35F);
            CineFx.shake(base, 70, 0.6F, 24);
        }
        if (t % 24 == 8) CataFx.flat("minecraft:entity.warden.heartbeat", 1.0F + 0.5F * k, 0.4F);
        if (t % 6 == 0) CineFx.shake(base, 60, 0.06F + 0.18F * k, 8);
        if (t == a1) CineSound.line(ScyllaBeats.BANK, "deep_no", hd, NAME, COLOR);
        if (t == a2) CineSound.line(ScyllaBeats.BANK, "deep_crack", hd, NAME, COLOR);
        if (t == a3) CineSound.line(ScyllaBeats.BANK, "deep_hold", hd, NAME, COLOR);
        CineFx.tint(0x05081A, 0.45F * k);
        if (t == release) {
            CineFx.flash(0x8AE8FF, 0.7F, 0.07F);
            CineFx.shake(base, 70, 1.0F, 26);
            CataFx.flat("cataclysm:scylla_roar", 1.0F, 0.8F);
            ScyllaFx.spray(base, 100, 3.0, 0.8, rnd);
            for (int i = 0; i < 6; i++) {
                double a = Math.PI * 2 * i / 6;
                ScyllaFx.waveAt(base.add(Math.cos(a) * 3, 0, Math.sin(a) * 3), base.add(Math.cos(a) * 20, 0, Math.sin(a) * 20), 40);
                ScyllaFx.bolt(base.add(Math.cos(a) * 7, 0, Math.sin(a) * 7), STORM, i);
            }
        }
        if (t == title) {
            CineHud.title(new CineHud.Title(Component.translatable("cine.groidcinematics.scylla.deep.title"), Component.empty(), 0xBFB8FF, 0x4A3AA8, 10, 36, 18, 3.4F));
            CataFx.flat("minecraft:block.bell.resonate", 0.6F, 0.5F);
        }
    }

    @Override
    public @Nullable Fog fog(SceneCtx c, float partial) {
        float time = c.time(partial);
        if (!deep) {
            float k = (0.2F + 0.35F * ramp(time, 0, release)) * (1F - ramp(time, release + 20, end));
            return new Fog(k, 60 - 20 * ramp(time, 0, release), 0.22F, 0.3F, 0.38F);
        }
        float k = 0.75F * ramp(time, 6, a3) * (1F - 0.6F * ramp(time, release, end));
        return new Fog(k, 40 - 28 * ramp(time, 6, a3), 0.02F, 0.03F, 0.07F);
    }
}
