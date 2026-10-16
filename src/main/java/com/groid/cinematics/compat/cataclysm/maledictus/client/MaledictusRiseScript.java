package com.groid.cinematics.compat.cataclysm.maledictus.client;

import com.github.L_Ender.cataclysm.entity.InternalAnimationMonster.IABossMonsters.Maledictus.Maledictus_Entity;
import com.groid.cinematics.compat.cataclysm.CataFx;
import com.groid.cinematics.compat.cataclysm.maledictus.MaledictusBeats;
import com.groid.cinematics.cinema.client.CineFx;
import com.groid.cinematics.cinema.client.CineHud;
import com.groid.cinematics.cinema.client.CineScript;
import com.groid.cinematics.cinema.client.CineSound;
import com.groid.cinematics.cinema.client.SceneCtx;
import com.groid.cinematics.cinema.client.Shot;
import com.groid.cinematics.cinema.fx.CineRenderTypes;
import com.groid.cinematics.cinema.fx.Draw;
import com.groid.cinematics.cinema.fx.Ember;
import com.groid.cinematics.cinema.perform.Performance;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * The Rising: a Cursed Tombstone lit in the Frosted Prison. Cataclysm's own spectral flame and Phantom Halberds, the game's snow
 * and ice, and runes (Elder Futhark, in the world's own font): his real name, scratched out, and the one name he kept. He is
 * grief that turns to rage, played by his own body ({@link MaledictusActing}) and walked by the server
 * ({@code MaledictusChoreo}); this script films it.
 * <pre>
 *  0       low at the stone, pushing in: snow on the wind, spectral flame stirring, a heartbeat. "So many winters... so cold."
 *  helvar  "Helvar!": the ice bursts, halberds stab down round the stone, he comes out of it roaring, hung in the air
 *  scan    he searches the hall for the one he called (orbit), sinks to the floor
 *  notyou  "You are not him." One long steadicam on his face as he walks to you ("The death on your hands": push in, then his
 *          back, over his shoulder at you, then low and close)
 *  away    he turns his back and goes to the stone (a tracking shot alongside); his hand to the frost on the wall
 *  spin    the debt: he turns on you (whip), and the dead rise down the aisle behind him
 *  stride  he strides at you (backing steadicam); the halberd levelled: your own eyes (point of view)
 *  leap    he springs back (wide, still), lands, "Come!" (low), the halberd raised and the dead round him; the title
 * </pre>
 */
public final class MaledictusRiseScript implements CineScript, MaledictusStage.Acting {
    static final Component NAME = Component.translatable("cine.groidcinematics.maledictus.name");
    static final int COLOR = 0x9FD8FF;
    private static final net.minecraft.resources.ResourceLocation GLOW = com.groid.cinematics.GroidCinematics.id("textures/fx/glow.png");

    private final MaledictusBeats.Rise b;
    private final boolean full;
    private final Performance perf;

    public MaledictusRiseScript(boolean full) {
        this.full = full;
        this.b = new MaledictusBeats.Rise(full);
        this.perf = MaledictusActing.rise(b, full);
    }

    @Nullable
    private static Maledictus_Entity mal(SceneCtx c) {
        return c.subject() instanceof Maledictus_Entity m ? m : null;
    }

    @Override
    public void act(SceneCtx c, Maledictus_Entity e, MaledictusPoseModel m, float time) {
        m.perform(perf, time);
    }

    // ------------------------------------------------------------------ the camera

    /** Where you are standing (the scene is staged to you), the feet. */
    private static Vec3 you(SceneCtx c) {
        var p = Minecraft.getInstance().player;
        return p == null ? c.anchor.add(c.front.scale(8)) : p.position();
    }

    @Override
    public boolean showSelf(SceneCtx c) {
        int t = c.t();
        return t >= b.dead + MaledictusBeats.Rise.DEAD_2 && t < b.dead + MaledictusBeats.Rise.DEAD_3;
    }

    @Override
    public @Nullable Shot shot(SceneCtx c) {
        int t = c.t();
        Vec3 a = c.anchor, f = c.front, r = c.right;
        if (full && t < b.helvar) {
            // low at the stone, pushing in, a slow arc
            double s = smooth(t / (double) b.helvar);
            Vec3 eye = a.add(f.yRot((float) Math.toRadians(-22 + 30 * s)).scale(Mth.lerp(s, 10.5, 5.6))).add(0, Mth.lerp(s, 1.0, 1.9), 0);
            return new Shot(eye, a.add(0, 1.4 + 0.9 * smooth((t - b.scratch + 20) / 40.0), 0), (float) Mth.lerp(s, 56, 48), 0, t <= 0).asFree();
        }
        Maledictus_Entity m = mal(c);
        Vec3 him = m != null ? m.position() : a;
        double bh = m != null ? m.getBbHeight() : 2.6;
        Vec3 head = him.add(0, bh * 0.9, 0), chest = him.add(0, bh * 0.62, 0);
        Vec3 pl = you(c);
        double D = Math.sqrt((pl.x - a.x) * (pl.x - a.x) + (pl.z - a.z) * (pl.z - a.z));
        var p = Minecraft.getInstance().player;
        Vec3 plEye = p == null ? pl.add(0, 1.6, 0) : p.getEyePosition();
        int dead2 = b.dead + MaledictusBeats.Rise.DEAD_2, dead3 = b.dead + MaledictusBeats.Rise.DEAD_3;

        // "Helvar!": low and wide on the stone as the ice goes, punching in
        if (t < b.helvar + 34) {
            double k = smooth((t - b.helvar) / 34.0);
            Vec3 eye = a.add(f.scale(Mth.lerp(k, 7.4, 6.0))).add(r.scale(-1.4)).add(0, Mth.lerp(k, 0.5, 1.1), 0);
            float fov = (float) (Mth.lerp(k, 84, 58) + 12 * Math.max(0, 1 - (t - b.helvar) / 8.0));
            return new Shot(eye, a.add(0, Mth.lerp(k, 1.7, 2.3), 0), fov, (float) (3 * (1 - k)), t == b.helvar).asFree();
        }
        // searching the hall: round him as his head turns, craning down as he sinks
        if (t < b.notyou - 12) {
            double k = smooth((t - (b.helvar + 34)) / (double) (b.notyou - 12 - b.helvar - 34));
            Vec3 eye = him.add(f.yRot((float) Math.toRadians(Mth.lerp(k, -55, 25))).scale(Mth.lerp(k, 7.0, 5.2))).add(0, Mth.lerp(k, 2.6, 1.6), 0);
            return new Shot(eye, him.add(0, bh * 0.75, 0), (float) Mth.lerp(k, 50, 42), 0, t == b.helvar + 34).asFree();
        }
        // "You are not him": his face, held ahead of him as he walks, pushing in on the death on your hands
        if (t < dead2) {
            double k = smooth((t - (b.notyou - 12)) / (double) (dead2 - b.notyou + 12));
            double dist = Mth.lerp(k, 4.0, 2.2);
            Vec3 eye = him.add(f.scale(dist)).add(r.scale(Mth.lerp(k, 1.0, 0.45))).add(0, bh * Mth.lerp(k, 0.95, 0.9), 0);
            return new Shot(eye, head.add(0, 0.05, 0), (float) Mth.lerp(k, 38, 27), 0, t == b.notyou - 12).asFree();
        }
        // "The oath-breaker is dead...": over his shoulder at you, nothing between
        if (t < dead3) {
            double k = (t - dead2) / (double) (dead3 - dead2);
            Vec3 eye = him.add(f.scale(-2.3 + 0.3 * k)).add(r.scale(1.25)).add(0, bh * 1.08, 0);
            return new Shot(eye, plEye.add(r.scale(-0.2)), 40, 0, t == dead2).asFree();
        }
        // "...and you are the one who killed him": low, close, looking up at him; he sets his jaw and turns away
        if (t < b.away + 14) {
            double k = smooth((t - dead3) / (double) (b.away + 14 - dead3));
            Vec3 eye = him.add(f.scale(Mth.lerp(k, 3.2, 2.5))).add(r.scale(-1.2)).add(0, Mth.lerp(k, 0.4, 0.7), 0);
            return new Shot(eye, head.add(0, 0.5, 0), (float) Mth.lerp(k, 46, 40), 0, t == dead3).asFree();
        }
        // he goes back to the stone: a track alongside, the camera pacing him
        if (t < b.atStone - 14) {
            Vec3 eye = him.add(r.scale(6.8)).add(f.scale(1.2)).add(0, 1.6, 0);
            return new Shot(eye, him.add(0, bh * 0.7, 0), 36, 0, t == b.away + 14).asFree();
        }
        // his hand to the frost on the wall: over his shoulder, pushing in
        if (t < b.spin) {
            double k = smooth((t - (b.atStone - 14)) / (double) (b.spin - b.atStone + 14));
            Vec3 eye = him.add(f.scale(Mth.lerp(k, 3.6, 2.5))).add(r.scale(Mth.lerp(k, 2.4, 1.9))).add(0, Mth.lerp(k, 1.9, 1.7), 0);
            return new Shot(eye, him.add(f.scale(-0.5)).add(0, bh * 0.72, 0), (float) Mth.lerp(k, 42, 36), 0, t == b.atStone - 14).asFree();
        }
        // he turns on you: a whip from low on your side
        if (t < b.spin + 22) {
            double k = (t - b.spin) / 22.0;
            Vec3 eye = a.add(f.scale(4.4)).add(r.scale(-1.7)).add(0, 0.6, 0);
            return new Shot(eye, him.add(0, bh * 0.7, 0), (float) Mth.lerp(k, 64, 50), (float) (5 * (1 - k)), t == b.spin).asFree();
        }
        // "...a debt of blood lies between us": behind him, down the aisle at the dead rising and at you
        if (t < b.rise - 14) {
            double k = smooth((t - (b.spin + 22)) / (double) (b.rise - 14 - b.spin - 22));
            Vec3 eye = him.add(f.scale(Mth.lerp(k, -3.6, -2.4))).add(r.scale(0.9)).add(0, Mth.lerp(k, 1.4, 1.6), 0);
            return new Shot(eye, a.add(f.scale(Math.max(6, D - 1))).add(0, 1.4, 0), (float) Mth.lerp(k, 58, 50), 0, t == b.spin + 22).asFree();
        }
        // he strides at you: ahead of him, backing away as he comes
        if (t < b.point) {
            double k = smooth((t - (b.rise - 14)) / (double) (b.point - b.rise + 14));
            Vec3 eye = him.add(f.scale(Mth.lerp(k, 4.6, 3.6))).add(r.scale(Mth.lerp(k, 1.2, 0.6))).add(0, Mth.lerp(k, 1.0, 1.2), 0);
            return new Shot(eye, head.add(0, -0.1, 0), (float) Mth.lerp(k, 46, 40), 0, t == b.rise - 14).asFree();
        }
        // the halberd levelled at you: your own eyes
        if (t < b.leap - 6) {
            double sway = 0.45 * Math.sin(t * 0.21);
            Vec3 eye = plEye.add(f.scale(-0.25));
            return new Shot(eye, head.add(0, 0.1 + 0.05 * sway, 0), (float) (54 - 4 * smooth((t - b.point) / 40.0)), (float) (0.8 * sway), t == b.point).asFree();
        }
        // the spring back: a wide still from the side so the leap reads
        if (t < b.land + 14) {
            Vec3 stood = him.add(f.scale(t < b.land ? 0 : -0.1));
            Vec3 eye = a.add(f.scale(Math.max(2, D - 4.5))).add(r.scale(9.0)).add(0, 1.8, 0);
            return new Shot(eye, a.add(f.scale(Math.max(2, D - 5))).add(0, 1.5, 0), 52, 0, t == b.leap - 6).asFree();
        }
        // "Come!": low and close, then the halberd up and the dead round him
        if (t < b.witness + 34) {
            double k = smooth((t - (b.land + 14)) / (double) (b.witness + 34 - b.land - 14));
            Vec3 eye = him.add(f.scale(Mth.lerp(k, 5.2, 4.2))).add(r.scale(Mth.lerp(k, -1.8, -1.0))).add(0, Mth.lerp(k, 0.4, 0.9), 0);
            return new Shot(eye, head.add(0, Mth.lerp(k, 0.1, 0.6), 0), (float) Mth.lerp(k, 70, 58), (float) (3 * Math.sin((t - b.come) * 0.07)), t == b.land + 14).asFree();
        }
        if (t < b.title) {
            double k = smooth((t - (b.witness + 34)) / (double) (b.title - b.witness - 34));
            Vec3 eye = him.add(f.yRot((float) Math.toRadians(Mth.lerp(k, -35, 40))).scale(Mth.lerp(k, 6.0, 8.0))).add(0, Mth.lerp(k, 1.4, 3.2), 0);
            return new Shot(eye, him.add(0, bh * 0.75, 0), (float) Mth.lerp(k, 54, 60), 0, t == b.witness + 34).asFree();
        }
        // craned up and away over the dead
        double k = smooth((t - b.title) / (double) (b.end - b.title));
        Vec3 eye = him.add(f.yRot((float) Math.toRadians(40)).scale(Mth.lerp(k, 8, 17))).add(0, Mth.lerp(k, 3.2, 12), 0);
        return new Shot(eye, him.add(0, bh * 0.5, 0), 60, 0, t == b.title).asFree();
    }

    // ------------------------------------------------------------------ cues

    @Override
    public void tick(SceneCtx c, int t) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        Vec3 a = c.anchor;
        RandomSource rnd = c.random(t);
        Maledictus_Entity m = mal(c);
        double bh = m != null ? m.getBbHeight() : 3.0;
        Vec3 him = m != null ? m.position() : a;
        Vec3 chest = him.add(0, bh * 0.6, 0), head = him.add(0, bh * 0.9, 0);
        CineFx.vignette(t < b.title ? 0.5F : 0.2F);

        // snow on the wind, the whole way through (thinner once he is up)
        int flakes = t < b.helvar ? 7 : 4;
        for (int i = 0; i < flakes; i++) {
            double ang = rnd.nextDouble() * Math.PI * 2, r = 1 + rnd.nextDouble() * 16;
            Vec3 p = a.add(Math.cos(ang) * r, 0.5 + rnd.nextDouble() * 9, Math.sin(ang) * r);
            CataFx.particle(ParticleTypes.SNOWFLAKE, p, new Vec3(0.12 + rnd.nextDouble() * 0.1, -0.05 - rnd.nextDouble() * 0.05, 0.03));
        }
        if (t % 44 == 0) CataFx.flat("minecraft:item.elytra.flying", 0.9F, 0.5F);

        if (full && t < b.helvar) {
            if (t == 0) {
                CineFx.shake(a, 40, 0.15F, 30);
                CataFx.at("minecraft:block.glass.break", a.add(0, 1, 0), 3, 0.4F);
                CataFx.flat("minecraft:block.beacon.ambient", 0.9F, 0.5F);
            }
            // a heartbeat in the frost, quickening
            int beat = Math.max(16, 30 - (int) (14 * t / (float) b.helvar));
            if (t >= 10 && t % beat == 0) CataFx.flat("minecraft:entity.warden.heartbeat", 1.3F, 0.55F);
            // the spectral flame stirring in the stone, thicker as it comes
            int n = 1 + (int) (4 * t / (float) b.helvar);
            for (int i = 0; i < n; i++) {
                CataFx.phantomFlame(a.add((rnd.nextDouble() - 0.5) * 1.4, 0.4 + rnd.nextDouble() * 1.4, (rnd.nextDouble() - 0.5) * 1.4),
                        new Vec3((rnd.nextDouble() - 0.5) * 0.02, 0.04 + rnd.nextDouble() * 0.05, (rnd.nextDouble() - 0.5) * 0.02));
            }
            if (t % 5 == 0) CataFx.particle(ParticleTypes.END_ROD, a.add((rnd.nextDouble() - 0.5) * 2.5, 0.3 + rnd.nextDouble() * 2, (rnd.nextDouble() - 0.5) * 2.5), new Vec3(0, 0.01, 0));
            if (t == b.cold) CineSound.line(MaledictusBeats.BANK, "mal_cold", a.add(0, 2, 0), NAME, COLOR);
            // the scratching: stone on stone
            if (t >= b.scratch + 22 && t < b.scratch + 22 + 28 && t % 5 == 0) {
                CataFx.at("minecraft:item.axe.scrape", a.add(0, 2.4, 0), 3, 0.5F + rnd.nextFloat() * 0.2F);
                CataFx.shards(Blocks.PACKED_ICE.defaultBlockState(), a.add((rnd.nextDouble() - 0.5) * 1.6, 2.6 + rnd.nextDouble() * 0.5, 0), 4, 0.12, rnd);
            }
            if (t == b.scratch + 74) CataFx.flat("minecraft:block.beacon.power_select", 0.9F, 0.4F);
        }

        if (t == b.helvar) {
            CineSound.line(MaledictusBeats.BANK, "mal_helvar", a.add(0, 2, 0), NAME, COLOR);
            CineFx.flash(0xDCEFFF, 0.8F, 0.07F);
            CineFx.shake(a, 70, 1.1F, 26);
            CataFx.flat("minecraft:entity.generic.explode", 1.0F, 0.55F);
            CataFx.flat("minecraft:block.glass.break", 1.6F, 0.5F);
            CataFx.flat("minecraft:entity.lightning_bolt.thunder", 0.9F, 0.7F);
            CataFx.shards(Blocks.BLUE_ICE.defaultBlockState(), a.add(0, 1, 0), 140, 0.9, rnd);
            CataFx.shards(Blocks.PACKED_ICE.defaultBlockState(), a.add(0, 1.5, 0), 80, 0.6, rnd);
            for (int i = 0; i < 60; i++) {
                Vec3 v = new Vec3(rnd.nextGaussian(), rnd.nextDouble() * 0.7, rnd.nextGaussian()).normalize().scale(0.3 + rnd.nextDouble() * 0.7);
                CataFx.particle(ParticleTypes.SNOWFLAKE, a.add(0, 1.2, 0), v);
                CataFx.phantomFlame(a.add(0, 1.2, 0), v.scale(0.5));
            }
            CataFx.lightning(a.add(0, 0, 0), 50, 7F);
            rain(a, 70, rnd);
            for (int i = 0; i < 4; i++) Ember.spiral(a.add(Math.cos(i * 1.57) * 3, 0.2, Math.sin(i * 1.57) * 3), a.add(0, 3, 0), 2.5, 5, "minecraft:soul_" + rnd.nextInt(8), 50, 0.3F, 0xBFE6FF, 0.9F);
            // spectral halberds stab down round the stone
            for (int i = 0; i < 8; i++) {
                double ang = Math.PI * 2 * i / 8 + 0.2, r = 5.5 + 1.5 * (i % 2);
                CataFx.halberd(floor(a, ang, r), (float) Math.toDegrees(ang) + 90F, i % 3, i, 240);
            }
        }
        if (t >= b.helvar && t < b.helvar + 24 && t % 4 == 0) {
            CataFx.at("minecraft:entity.player.attack.crit", a.add(Math.cos(t) * 6, 1, Math.sin(t) * 6), 3, 0.4F);
        }
        // his spirit about him: ghosts of him left in the air as he moves, frost smoking off his shoulders
        if (m != null && t >= b.emerge) {
            if (t % 12 == 0 && t < b.title + 40) CataFx.afterImage(m, 0x78C8FF, 24);
            if (t % 2 == 0) {
                CataFx.phantomFlame(chest.add((rnd.nextDouble() - 0.5) * 2.2, (rnd.nextDouble() - 0.4) * 2, (rnd.nextDouble() - 0.5) * 2.2), new Vec3(0, 0.03 + rnd.nextDouble() * 0.03, 0));
            }
            if (t % 3 == 0) CataFx.particle(ParticleTypes.WHITE_ASH, chest.add((rnd.nextDouble() - 0.5) * 2, rnd.nextDouble() * 2, (rnd.nextDouble() - 0.5) * 2), new Vec3(0.04, 0.02, 0));
            // his breath in the cold, in the silences
            if (t % 16 == 0 && t > b.settle) CataFx.particle(ParticleTypes.CLOUD, head.add(c.front.scale(0.5)), c.front.scale(0.03).add(0, 0.015, 0));
        }
        if (t == b.emerge) {
            CataFx.flat("cataclysm:maledictus_battle_cry", 0.9F, 0.8F);
            CineFx.shake(a, 60, 0.6F, 20);
        }
        // his weight on the floor: the first touch, and a heavy step every few ticks while he walks
        if (t == b.settle) {
            CataFx.at("minecraft:block.stone.place", him, 2, 0.5F);
            CataFx.shards(Blocks.SNOW_BLOCK.defaultBlockState(), him.add(0, 0.2, 0), 18, 0.25, rnd);
            for (int i = 0; i < 10; i++) {
                double ang = rnd.nextDouble() * Math.PI * 2;
                CataFx.particle(ParticleTypes.SNOWFLAKE, him.add(0, 0.2, 0), new Vec3(Math.cos(ang), 0.05, Math.sin(ang)).scale(0.12 + rnd.nextDouble() * 0.12));
            }
        }
        boolean walking = (t >= b.walk && t < b.dead + 2) || (t >= b.away + 22 && t < b.atStone) || (t >= b.stride && t < b.point - 6);
        if (walking && m != null && t % 15 == 0) {
            CataFx.at("minecraft:entity.iron_golem.step", him, 2.2F, 0.55F + 0.1F * rnd.nextFloat());
            CataFx.shards(Blocks.SNOW_BLOCK.defaultBlockState(), him.add(0, 0.1, 0), 3, 0.08, rnd);
        }
        if (t == b.notyou) CineSound.line(MaledictusBeats.BANK, "mal_notyou", head, NAME, COLOR);
        if (t == b.dead) CineSound.line(MaledictusBeats.BANK, "mal_dead", head, NAME, COLOR);
        // the grip tightening on "...you are the one who killed him"
        if (t == b.dead + MaledictusBeats.Rise.DEAD_3) CataFx.at("minecraft:block.chain.break", head, 1.2F, 0.5F);
        if (t == b.debt) CineSound.line(MaledictusBeats.BANK, "mal_debt", head, NAME, COLOR);
        // his hand to the frost on the wall
        if (t >= b.atStone - 6 && t < b.spin && t % 3 == 0) {
            Vec3 hand = him.add(c.front.scale(-0.7)).add(0, bh * 0.6, 0);
            CataFx.shards(Blocks.PACKED_ICE.defaultBlockState(), hand, 2, 0.05, rnd);
            CataFx.particle(ParticleTypes.SNOWFLAKE, hand, new Vec3(0, 0.02, 0));
        }
        if (t == b.atStone - 4) CataFx.flat("minecraft:block.glass.break", 0.5F, 0.4F);
        // "...a debt of blood": he turns on you, the dead rise
        if (t == b.spin) {
            CineFx.shake(a, 60, 0.8F, 18);
            CineFx.flash(0xDCEFFF, 0.25F, 0.12F);
            CataFx.flat("minecraft:entity.generic.explode", 0.7F, 0.6F);
            CataFx.flat("cataclysm:maledictus_short_roar", 0.8F, 0.8F);
            CataFx.shards(Blocks.BLUE_ICE.defaultBlockState(), him.add(0, 0.5, 0), 70, 0.6, rnd);
            rain(a, 40, rnd);
        }
        if (t == b.rise) CineSound.line(MaledictusBeats.BANK, "mal_rise", head, NAME, COLOR);
        // "Draw your weapon": the halberd brought level
        if (t == b.point + 10) CataFx.at("minecraft:item.trident.throw", head, 2F, 0.6F);
        if (t > b.dead && t < b.come && t % 30 == 0) CataFx.flat("minecraft:entity.warden.heartbeat", 1.0F, 0.6F);
        // the spring back
        if (t == b.leap) CataFx.at("cataclysm:maledictus_leap", him, 3F, 0.7F);
        if (t == b.land) {
            rain(a, 50, rnd);
            CineFx.shake(a, 70, 1.0F, 20);
            CataFx.flat("minecraft:entity.generic.explode", 0.8F, 0.6F);
            CataFx.at("cataclysm:maledictus_leap", him, 4, 0.8F);
            CataFx.shards(Blocks.SNOW_BLOCK.defaultBlockState(), him.add(0, 0.2, 0), 120, 0.7, rnd);
            for (int i = 0; i < 50; i++) {
                double ang = rnd.nextDouble() * Math.PI * 2;
                CataFx.particle(ParticleTypes.SNOWFLAKE, him.add(0, 0.3, 0), new Vec3(Math.cos(ang), 0.1 + rnd.nextDouble() * 0.2, Math.sin(ang)).scale(0.2 + rnd.nextDouble() * 0.5));
            }
        }
        if (t == b.rise + 20) {
            // the halberds the dead have set round the field: spectral spears, standing
            for (int i = 0; i < 8; i++) {
                double ang = Math.PI * 2 * (i + 0.5) / 8, r = 9.5;
                CataFx.halberd(floor(a, ang, r), (float) Math.toDegrees(ang) + 90F, i % 4, i, 400);
            }
        }
        if (t == b.come) CineSound.line(MaledictusBeats.BANK, "mal_come", head, NAME, COLOR);
        if (t == b.witness) {
            CataFx.lightning(a, 70, 9F);
            rain(a, 90, rnd);
            CineFx.flash(0xDCEFFF, 0.3F, 0.1F);
            CineFx.shake(a, 70, 0.7F, 22);
            CataFx.flat("cataclysm:maledictus_short_roar", 1.0F, 0.7F);
            CataFx.shards(Blocks.BLUE_ICE.defaultBlockState(), him.add(0, 0.5, 0), 70, 0.7, rnd);
            for (int i = 0; i < 10; i++) {
                double ang = Math.PI * 2 * i / 10, r = 6 + 4 * (i % 2);
                CataFx.halberd(floor(a, ang, r), (float) Math.toDegrees(ang) + 90F, i % 4, i, 400);
            }
        }
        if (t == b.title) {
            // the halberd goes back to the dead (his maces are his again)
            CineFx.flash(0xDCEFFF, 0.35F, 0.12F);
            CineHud.title(new CineHud.Title(Component.translatable("cine.groidcinematics.maledictus.title"),
                    Component.translatable("cine.groidcinematics.maledictus.epithet"), 0xE6F6FF, 0x4AA8FF, 14, 58, 24, 3.4F));
            CataFx.flat("minecraft:block.bell.resonate", 0.7F, 0.45F);
            CataFx.flat("minecraft:entity.wither.spawn", 0.45F, 0.7F);
        }
    }

    /** The prison shaking: stone and ice falling from its roof. */
    private static void rain(Vec3 a, int n, RandomSource rnd) {
        var stone = Blocks.STONE_BRICKS.defaultBlockState();
        var ice = Blocks.PACKED_ICE.defaultBlockState();
        for (int i = 0; i < n; i++) {
            Vec3 p = a.add((rnd.nextDouble() - 0.5) * 14, 6 + rnd.nextDouble() * 4, (rnd.nextDouble() - 0.5) * 14);
            CataFx.shardsAt(i % 3 == 0 ? ice : stone, p, new Vec3((rnd.nextDouble() - 0.5) * 0.05, -0.05 - rnd.nextDouble() * 0.1, (rnd.nextDouble() - 0.5) * 0.05));
        }
    }

    private static Vec3 floor(Vec3 a, double ang, double r) {
        Vec3 p = a.add(Math.cos(ang) * r, 0, Math.sin(ang) * r);
        double y = com.groid.cinematics.compat.cataclysm.ignis.client.IgnisFx.floor(Minecraft.getInstance().level, p.x, p.z, a.y);
        return new Vec3(p.x, Double.isNaN(y) ? a.y : y, p.z);
    }

    // ------------------------------------------------------------------ the world

    @Override
    public void render(SceneCtx c, PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float partial) {
        float time = c.time(partial);
        // a cold light about the stone, and about him, so the scene reads in any dark
        Maledictus_Entity m = mal(c);
        VertexConsumer gl = buffers.getBuffer(CineRenderTypes.additive(GLOW));
        float pulse = 0.8F + 0.2F * Mth.sin(time * 0.3F);
        if (full && time < b.helvar + 30) {
            Draw.billboard(gl, pose, cam, c.anchor.add(0, 1.4, 0), 6F, 0F, Draw.argb(0.3F * pulse * ramp(time, 0, 20) * (1F - ramp(time, b.helvar + 6, b.helvar + 30)), 0.35F, 0.65F, 1F));
        }
        if (m != null && time >= b.emerge) {
            Draw.billboard(gl, pose, cam, m.getPosition(partial).add(0, m.getBbHeight() * 0.7, 0), 8F, 0F, Draw.argb(0.16F * pulse * (1F - ramp(time, b.end - 30, b.end)), 0.4F, 0.7F, 1F));
        }
        buffers.endBatch(CineRenderTypes.additive(GLOW));
        warband(c, pose, buffers, cam, partial, time);
    }

    /** The dead of the frost: spectral strays standing in ranks either side of the aisle, rising out of the floor as he turns on you. */
    private void warband(SceneCtx c, PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float partial, float time) {
        float k = ramp(time, b.spin, b.spin + 70) * (1F - ramp(time, b.end - 40, b.end));
        if (k <= 0.01F) return;
        var actor = com.groid.cinematics.cinema.fx.Ghost.actor("minecraft:stray", "maledictus_dead");
        if (actor == null) return;
        Vec3 a = c.anchor;
        float bob = 0.8F + 0.2F * Mth.sin(time * 0.15F);
        for (int row = 0; row < 4; row++) {
            for (int side = -1; side <= 1; side += 2) {
                double d = 6 + row * 3.4, w = side * (6.4 + (row % 2) * 1.8);
                Vec3 p = a.add(c.front.scale(d)).add(c.right.scale(w));
                double rise = (1 - k) * -2.4;
                float yaw = (float) (Math.toDegrees(Math.atan2(-(a.x - p.x), a.z - p.z)));
                com.groid.cinematics.cinema.fx.Ghost.draw(actor, new Vec3(p.x, p.y + rise, p.z), yaw, 1.15F, Draw.argb(0.16F * k * bob, 0.45F, 0.75F, 1F),
                        pose, buffers, cam, partial, null);
            }
        }
    }

    @Override
    public @Nullable Fog fog(SceneCtx c, float partial) {
        float time = c.time(partial);
        float k = ramp(time, 0, 30) * (1F - 0.3F * ramp(time, b.notyou, b.title)) * (1F - ramp(time, b.title + 40, b.end));
        return new Fog(k * 0.9F, 30, 0.42F, 0.52F, 0.64F);
    }

    @Override
    public void end(SceneCtx c) {
        CineFx.vignette(0);
    }

    private static float ramp(float t, float a, float z) {
        float k = Mth.clamp((t - a) / (z - a), 0F, 1F);
        return k * k * (3 - 2 * k);
    }

    private static double smooth(double k) {
        k = Mth.clamp(k, 0, 1);
        return k * k * (3 - 2 * k);
    }
}
