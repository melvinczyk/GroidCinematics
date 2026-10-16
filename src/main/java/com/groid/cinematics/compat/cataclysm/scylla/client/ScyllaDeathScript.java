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
 * Tide Stilled: her death. Her own animation plays; the rain slackens as she speaks; the debt she paid with her soul is paid (the
 * clerk's ledger is closed) and the soul that was Helvar's lifts off her, pearl-white, up into the grey; she asks that the thing
 * below be left sleeping; far under the floor it stirs once, and is still. The rain stops.
 */
final class ScyllaDeathScript extends ScyllaScripts.Base {
    private final ScyllaBeats.Death b = new ScyllaBeats.Death();
    private final int gone = b.release + ScyllaBeats.Death.FADE;

    @Override
    public @Nullable Shot shot(SceneCtx c) {
        track(c);
        int t = c.t();
        double[][] keys = {
                {0, -50, 12, 0.5, 0.8, 58},
                {b.ledger, -24, 9, 0.8, 1.0, 50},
                {b.sea, 6, 7, 0.4, 0.6, 42},
                {b.title, 14, 11, 1.8, 1.0, 50},
                {b.end, 6, 17, 7.0, 0.0, 62}};
        return orbit(t, keys, t <= 0);
    }

    @Override
    public void tick(SceneCtx c, int t) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        track(c);
        ScyllaFx.sweep();
        RandomSource rnd = c.random(t);
        Vec3 ch = chest(), hd = head();
        CineFx.vignette(0.4F);
        if (t < 40) CineFx.blur(2.5F * (1F - t / 40F));
        // the rain slackens as she speaks and has stopped by the end of her last word
        float rain = 1F - ramp(t, b.ledger, b.title);
        weather(c, (int) (6 * rain), rain > 0.2F, rnd);
        if (t == 0) {
            CineFx.flash(0xDDF4FF, 0.5F, 0.05F);
            CineFx.shake(base, 60, 0.9F, 24);
            CataFx.flat("cataclysm:scylla_roar", 0.8F, 0.6F);
            for (int i = 0; i < 6; i++) {
                double a = Math.PI * 2 * i / 6;
                ScyllaFx.waveAt(base.add(Math.cos(a) * 3, 0, Math.sin(a) * 3), base.add(Math.cos(a) * 20, 0, Math.sin(a) * 20), 40);
            }
        }
        if (t == b.ledger) CineSound.line(ScyllaBeats.BANK, "end_ledger", hd, NAME, COLOR);
        // the soul that was Helvar's, lifting off her, pearl-white
        if (t >= b.ledger + 30 && t < b.title + 20) {
            int n = t % 2 == 0 ? 1 + (int) (3 * ramp(t, b.ledger + 30, b.sea)) : 0;
            for (int i = 0; i < n; i++) {
                Vec3 p = ch.add((rnd.nextDouble() - 0.5) * 2.4, (rnd.nextDouble() - 0.5) * 2, (rnd.nextDouble() - 0.5) * 2.4);
                Ember.drift(p, new Vec3((rnd.nextDouble() - 0.5) * 0.02, 0.07 + rnd.nextDouble() * 0.05, (rnd.nextDouble() - 0.5) * 0.02), "minecraft:soul_" + rnd.nextInt(11), 90, 0.18F, 0xFFFFFF, 0.9F);
                if (i == 0) ScyllaFx.particle(ParticleTypes.END_ROD, p, new Vec3(0, 0.05, 0));
            }
        }
        if (t == b.ledger + 34) {
            CataFx.flat("minecraft:particle.soul_escape", 1.2F, 0.7F);
            CataFx.flat("minecraft:block.beacon.deactivate", 0.8F, 0.7F);
        }
        if (t == b.sea) CineSound.line(ScyllaBeats.BANK, "end_sea", hd, NAME, COLOR);
        // far under the floor it stirs once, and is still
        if (t == b.sea + 50) {
            CataFx.flat("cataclysm:leviathan_roar", 0.8F, 0.3F);
            CineFx.shake(base, 80, 0.4F, 30);
        }
        if (t == b.title) {
            CineHud.title(new CineHud.Title(Component.translatable("cine.groidcinematics.scylla.death"), Component.empty(), 0xF4EFE6, 0x8AB8C8, 18, 60, 30, 3.8F));
            CataFx.flat("minecraft:block.bell.resonate", 0.6F, 0.6F);
        }
        if (t == gone - 4) {
            // her pearl: warm light on the water where she lay
            for (int i = 0; i < 60; i++) {
                Ember.drift(base.add((rnd.nextDouble() - 0.5) * 2, rnd.nextDouble() * 2.5, (rnd.nextDouble() - 0.5) * 2), new Vec3(0, 0.03 + rnd.nextDouble() * 0.04, 0), "minecraft:glow", 70, 0.12F, 0xFFFFFF, 0.9F);
            }
            CataFx.at("minecraft:block.amethyst_block.chime", base.add(0, 1, 0), 4, 0.7F);
        }
    }

    @Override
    public @Nullable Fog fog(SceneCtx c, float partial) {
        float time = c.time(partial);
        float k = 0.55F * ramp(time, 0, 40) * (1F - ramp(time, b.title, b.end) * 0.6F);
        // storm-grey easing to the pale, windless grey of the morning after
        float calm = ramp(time, b.ledger, b.title);
        return new Fog(k, 42, 0.26F + 0.3F * calm, 0.34F + 0.28F * calm, 0.4F + 0.25F * calm);
    }
}
