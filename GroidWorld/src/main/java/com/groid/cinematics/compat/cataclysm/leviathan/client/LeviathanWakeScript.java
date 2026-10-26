package com.groid.cinematics.compat.cataclysm.leviathan.client;

import com.github.L_Ender.cataclysm.entity.AnimationMonster.BossMonsters.The_Leviathan.The_Leviathan_Entity;
import com.groid.cinematics.compat.cataclysm.CataFx;
import com.groid.cinematics.compat.cataclysm.leviathan.LeviathanBeats;
import com.groid.cine.client.CineFx;
import com.groid.cine.client.CineHud;
import com.groid.cine.client.CineScript;
import com.groid.cine.client.CineSound;
import com.groid.cine.client.SceneCtx;
import com.groid.cine.client.Shot;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * The Awakening (see {@link LeviathanBeats.Wake}). The camera makes one long orbit of the altar through the seals (no cuts), holds
 * wide while the rift opens and the Titan comes through, and closes on his face for the roar. The sea is the scene's dark: the
 * fog is the colour of deep water, and the Titan is a black shape against it.
 */
public final class LeviathanWakeScript implements CineScript {
    static final Component NAME = Component.translatable("cine.groidcinematics.leviathan.name");
    static final int NAME_COLOR = 0x6FD8E8;
    private static final int HELVAR = 0x3C8CFF, SCYLLA = 0xFFD27A, ABYSS = 0x7A4CFF;

    private final LeviathanBeats.Wake b;

    public LeviathanWakeScript(boolean full) {
        b = new LeviathanBeats.Wake(full);
    }

    private static double smooth(double k) {
        k = Mth.clamp(k, 0, 1);
        return k * k * (3 - 2 * k);
    }

    private static float ramp(float t, float a, float z) {
        return (float) smooth((t - a) / (z - a));
    }

    // ------------------------------------------------------------------ the camera

    /** Where his head is (his real head part when it is placed, else eight blocks ahead of him). */
    private static Vec3 head(@Nullable The_Leviathan_Entity e, Vec3 fallback, Vec3 f) {
        if (e == null) return fallback;
        Vec3 h = e.headPart != null ? e.headPart.position() : null;
        return h != null && h.distanceToSqr(e.position()) > 1 && h.distanceToSqr(e.position()) < 40 * 40 ? h : e.position().add(f.scale(6));
    }

    @Override
    public @Nullable Shot shot(SceneCtx c) {
        int t = c.t();
        Vec3 a = c.anchor, f = c.front;
        Vec3 rift = LeviathanBeats.riftAt(a, f), end = LeviathanBeats.endAt(a);
        The_Leviathan_Entity e = c.subject() instanceof The_Leviathan_Entity l ? l : null;
        Vec3 titan = e != null ? e.position() : end;
        Vec3 head = head(e, end.add(f.scale(6)), f);
        boolean full = b.seals > 0;
        if (full && t < b.seals) {
            // the offering: low beside the altar, pushing in on the sacrifice
            double k = t / (double) b.seals;
            return new Shot(c.at(5.5 - 1.2 * k, 1.5, 0.2), a.add(0, 0.2, 0), 48 - 4 * (float) k, t <= 0).asFree();
        }
        // one orbit of the altar through the whole scene, no cuts: [angle from the summoner's side, distance, height], and where it looks
        double ang, r, h, fov;
        Vec3 look;
        if (full && t < b.shatter) {
            // through the seals: from behind the altar round to its flank, rising and drawing back
            double k = smooth((t - b.seals) / (double) (b.shatter - b.seals));
            ang = Math.toRadians(Mth.lerp(k, 250, 90));
            r = Mth.lerp(k, 6, 15);
            h = Mth.lerp(k, 0.8, 3.5);
            look = a.add(0, 1.2 + 2.0 * k, 0);
            fov = 56;
        } else if (t < b.arrive - 12) {
            // broadside on the flank: the rift opening, then the whole length of him passing overhead
            double follow = smooth((t - (b.emerge - 14)) / 44.0);
            ang = Math.toRadians(90);
            r = Mth.lerp(smooth((t - b.shatter) / 60.0), 15, 13);
            h = Mth.lerp(smooth((t - b.shatter) / 60.0), 3.5, 2.0);
            look = rift.lerp(titan, follow);
            fov = (float) Mth.lerp(follow, 66, 74);
        } else if (t < b.kneel) {
            // he settles over the altar and turns to face the summoner: the camera swings round in front of him and closes
            double k = smooth((t - (b.arrive - 12)) / (double) (b.kneel - b.arrive + 12));
            ang = Math.toRadians(Mth.lerp(k, 90, 8));
            r = Mth.lerp(k, 13, 13);
            h = Mth.lerp(k, 2.0, 5.5);
            look = titan.lerp(head, 0.5);
            fov = (float) Mth.lerp(k, 74, 54);
        } else if (t < b.title) {
            double k = (t - b.kneel) / (double) (b.title - b.kneel);
            ang = Math.toRadians(8 - 14 * k);
            r = 13 - 3 * k;
            h = 5.5 + 2 * k;
            look = titan.lerp(head, 0.6);
            fov = 54 - 6 * (float) k;
        } else {
            // his name: drawing back from him over the sea
            double k = smooth((t - b.title) / (double) (b.end - b.title));
            ang = Math.toRadians(-6 - 30 * k);
            r = 10 + 24 * k;
            h = 7.5 + 8 * k;
            look = end.add(0, 1, 0);
            fov = 52 + 10 * (float) k;
        }
        Vec3 eye = a.add(f.yRot((float) ang).scale(r)).add(0, h, 0);
        Shot shot = new Shot(eye, look, (float) fov, 0, false);
        // drawing back over the sea for his name, the arena's pillars can come between: that last move is kept clear of them
        return t >= b.title ? shot : shot.asFree();
    }

    // ------------------------------------------------------------------ cues

    @Override
    public void tick(SceneCtx c, int t) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        Vec3 a = c.anchor, f = c.front;
        Vec3 floor = a.add(0, -0.85, 0);
        Vec3 rift = LeviathanBeats.riftAt(a, f), end = LeviathanBeats.endAt(a);
        RandomSource rnd = c.random(t);
        The_Leviathan_Entity e = c.subject() instanceof The_Leviathan_Entity l ? l : null;
        Vec3 titan = e != null ? e.position() : end;
        Vec3 head = head(e, end.add(f.scale(6)), f);
        boolean full = b.seals > 0;
        float yawDeg = (float) Math.toDegrees(Math.atan2(-f.x, f.z));
        CineFx.vignette(t < b.shatter ? 0.5F : 0.3F);
        // the sea itself: bubbles climbing, a heartbeat far below
        LeviathanFx.bubbles(a, 16, a.y - 1, 12, 2, rnd);
        if (t % 46 == 8) LeviathanFx.flat("minecraft:entity.warden.heartbeat", 1.0F, 0.5F);
        if (t % 140 == 30) LeviathanFx.flat("cataclysm:leviathan_idle", 0.6F, 0.45F);
        if (full) {
            if (t == 0) {
                LeviathanFx.at("minecraft:block.respawn_anchor.charge", a, 2, 0.5F);
                LeviathanFx.flat("cataclysm:abyss_blast_only_charge", 0.6F, 0.5F);
                CineFx.shake(a, 40, 0.15F, 90);
            }
            seals(c, t, floor, rnd);
            if (t == b.clerk) CineSound.line(LeviathanBeats.BANK, "wake_clerk", a.add(0, 3, 0), NAME, NAME_COLOR);
            if (t == b.sealdie) CineSound.line(LeviathanBeats.BANK, "wake_seal", a.add(0, 3, 0), NAME, NAME_COLOR);
            if (t == b.tides) CineSound.line(LeviathanBeats.BANK, "wake_tides", a.add(0, 3, 0), NAME, NAME_COLOR);
        }
        if (t == b.shatter) {
            // the gold seal goes: white, then the water shaking to its walls
            CineFx.flash(0xE8FFFF, 0.8F, 0.06F);
            CineFx.shake(a, 90, 1.3F, 40);
            LeviathanFx.flat("minecraft:entity.generic.explode", 1.3F, 0.5F);
            LeviathanFx.flat("cataclysm:ignis_earthquake", 1.0F, 0.6F);
            LeviathanFx.flat("minecraft:entity.lightning_bolt.thunder", 1.0F, 0.6F);
            LeviathanFx.flat("minecraft:entity.warden.sonic_boom", 1.2F, 0.6F);
            for (int i = 0; i < 4; i++) LeviathanFx.particle(ParticleTypes.SONIC_BOOM, a.add(0, 1 + i * 2.5, 0), Vec3.ZERO);
            LeviathanFx.burst(ParticleTypes.END_ROD, a.add(0, 1, 0), 120, 1.4, rnd);
            LeviathanFx.burst(ParticleTypes.DRAGON_BREATH, a.add(0, 1, 0), 80, 0.8, rnd);
            CataFx.ring(floor, 0, 90, 220F, 30, SCYLLA, 0.9F, false, 1);
            CataFx.ring(floor, 0, 90, 340F, 44, 0xFFFFFF, 0.6F, false, 1);
        }
        if (t == b.rift) {
            LeviathanFx.portal(rift, yawDeg, LeviathanBeats.GLIDE + 150);
            LeviathanFx.flat("cataclysm:portal_abyss_blast", 1.4F, 0.6F);
            CineFx.shake(a, 90, 0.8F, 20);
        }
        if (t >= b.rift && t < b.arrive) {
            // the door breathing out: a purple vortex of the abyss round it
            double ang = t * 0.35;
            for (int i = 0; i < 3; i++) {
                double aa = ang + i * 2.09, rr = 6 + 3 * Math.sin(t * 0.1 + i);
                LeviathanFx.particle(ParticleTypes.DRAGON_BREATH, rift.add(Math.cos(aa) * rr, (rnd.nextDouble() - 0.5) * 8, Math.sin(aa) * rr).add(f.scale(Math.sin(aa) * 0)), new Vec3(0, 0.02, 0));
            }
            if (t % 3 == 0) LeviathanFx.particle(ParticleTypes.REVERSE_PORTAL, rift.add((rnd.nextDouble() - 0.5) * 10, (rnd.nextDouble() - 0.5) * 10, (rnd.nextDouble() - 0.5) * 10), Vec3.ZERO);
        }
        if (t >= b.emerge - 40 && t < b.arrive) {
            // the Titan's wake: bubbles pouring off the length of it, the water shuddering as it passes
            LeviathanFx.bubbles(titan, 7, titan.y - 4, 8, 6, rnd);
            if (t % 8 == 0) CineFx.shake(a, 90, 0.35F + 0.25F * (float) smooth((t - b.emerge) / 40.0), 8);
            if (t % 24 == 0) LeviathanFx.at("cataclysm:leviathan_idle", titan, 6, 0.55F);
        }
        if (t == b.emerge) {
            LeviathanFx.flat("cataclysm:leviathan_roar", 1.0F, 0.5F);
            LeviathanFx.burst(ParticleTypes.DRAGON_BREATH, rift, 90, 1.0, rnd);
            for (int i = 0; i < 3; i++) LeviathanFx.particle(ParticleTypes.SONIC_BOOM, rift.add(0, i * 3 - 3, 0), Vec3.ZERO);
        }
        if (t == b.sea) CineSound.line(LeviathanBeats.BANK, "wake_sea", titan, NAME, NAME_COLOR);
        if (t == b.kneel) {
            // its roar: the sea shaking, booms from the mouth, a storm of the abyss
            CineSound.line(LeviathanBeats.BANK, "wake_kneel", titan, NAME, NAME_COLOR);
            LeviathanFx.flat("cataclysm:leviathan_roar", 1.6F, 0.6F);
            LeviathanFx.flat("cataclysm:leviathan_stun_roar", 1.2F, 0.5F);
            CineFx.flash(0xBFFFFF, 0.4F, 0.08F);
            CineFx.shake(a, 90, 1.0F, 50);
            LeviathanFx.burst(ParticleTypes.DRAGON_BREATH, head, 140, 1.2, rnd);
            LeviathanFx.burst(ParticleTypes.BUBBLE, head, 160, 1.6, rnd);
        }
        if (t >= b.kneel && t < b.kneel + 36 && t % 6 == 0) {
            LeviathanFx.flat("minecraft:entity.warden.sonic_boom", 0.8F, 0.55F);
            LeviathanFx.particle(ParticleTypes.SONIC_BOOM, head.add(f.scale(2 + (t - b.kneel) * 0.25)), Vec3.ZERO);
        }
        if (t == b.title) {
            CineHud.title(new CineHud.Title(Component.translatable("cine.groidcinematics.leviathan.title"),
                    Component.translatable("cine.groidcinematics.leviathan.epithet"), 0xCFFFFF, 0x1488A0, 14, 58, 24));
            CineSound.sting();
            LeviathanFx.flat("minecraft:entity.wither.spawn", 0.45F, 0.6F);
        }
    }

    /** The two seals round the altar: Helvar's blue candles (dying with him) and Scylla's gold ring (straining, then gone). */
    private void seals(SceneCtx c, int t, Vec3 floor, RandomSource rnd) {
        Vec3 a = c.anchor;
        if (t >= b.seals && t < b.shatter) {
            float strain = ramp(t, b.tides, b.shatter);
            // Scylla's: a ring of gold light, steady, then guttering as it is pulled at
            float gold = t < b.tides ? 1F : 0.45F + 0.55F * Mth.abs(Mth.sin(t * 0.55F));
            for (int i = 0; i < 2; i++) {
                double aa = rnd.nextDouble() * Math.PI * 2;
                LeviathanFx.particle(ParticleTypes.WAX_ON, floor.add(Math.cos(aa) * 11, 0.3, Math.sin(aa) * 11), new Vec3(0, 0.05 + rnd.nextDouble() * 0.05, 0));
            }
            if (t % 3 == 0) LeviathanFx.ring(ParticleTypes.END_ROD, floor.add(0, 0.2, 0), 11, 5, 0.04, rnd);
            if (t % 8 == 0) CataFx.ring(floor, 0, 90, 120F + 6F * strain * Mth.sin(t * 0.9F), 12, SCYLLA, 0.9F * gold, false, 0);
            // Helvar's: twelve blue candles, put out one by one as the clerk is named, the last as his seal breaks
            if (t < b.sealdie + 40) {
                for (int i = 0; i < 12; i++) {
                    int out = b.clerk + (b.sealdie + 40 - b.clerk) * i / 12;
                    if (t >= out) continue;
                    double aa = Math.PI * 2 * i / 12;
                    Vec3 p = floor.add(Math.cos(aa) * 7.5, 0.9, Math.sin(aa) * 7.5);
                    if (t % 2 == 0) com.groid.cine.fx.Ember.drift(p, new Vec3(0, 0.03, 0), "minecraft:soul_fire_flame", 12, 0.3F, 0xFFFFFF, 0.95F);
                }
                if (t % 8 == 0) CataFx.ring(floor.add(0, 0.05, 0), 0, 90, 80F, 12, HELVAR, 0.9F, false, 0);
            }
        }
        if (t == b.seals) LeviathanFx.flat("minecraft:block.beacon.activate", 1.0F, 0.5F);
        for (int i = 0; i < 12; i++) {
            int out = b.clerk + (b.sealdie + 40 - b.clerk) * i / 12;
            if (t != out) continue;
            double aa = Math.PI * 2 * i / 12;
            Vec3 p = floor.add(Math.cos(aa) * 7.5, 0.9, Math.sin(aa) * 7.5);
            LeviathanFx.at("minecraft:block.candle.extinguish", p, 4F, 0.7F);
            LeviathanFx.burst(ParticleTypes.SMOKE, p, 8, 0.05, rnd);
        }
        if (t == b.sealdie + 40) {
            // his seal breaks: blue flare, cracks of light in the floor
            CineFx.flash(0x6FA8FF, 0.35F, 0.09F);
            CineFx.shake(a, 70, 0.7F, 22);
            LeviathanFx.flat("minecraft:block.beacon.deactivate", 1.2F, 0.4F);
            LeviathanFx.flat("minecraft:entity.lightning_bolt.impact", 1.0F, 0.7F);
            LeviathanFx.particle(ParticleTypes.SONIC_BOOM, a.add(0, 1.5, 0), Vec3.ZERO);
            LeviathanFx.burst(ParticleTypes.SOUL_FIRE_FLAME, floor.add(0, 1, 0), 90, 0.9, rnd);
            LeviathanFx.burst(ParticleTypes.ELECTRIC_SPARK, floor.add(0, 1, 0), 60, 1.1, rnd);
            CataFx.ring(floor, 0, 90, 190F, 24, HELVAR, 0.9F, false, 1);
        }
        // the Titan's sigils burn into the floor round the altar as the gold strains
        if (t == b.tides + 20) {
            for (int i = 0; i < 6; i++) LeviathanFx.mark(floor.add(Math.cos(i * 1.047) * 13, 0, Math.sin(i * 1.047) * 13), b.shatter - b.tides - 20 + 30);
            LeviathanFx.flat("cataclysm:abyss_blast_only_charge", 0.8F, 0.5F);
        }
        if (t >= b.tides && t < b.shatter && t % 10 == 0) {
            CineFx.shake(a, 70, 0.25F + 0.5F * ramp(t, b.tides, b.shatter), 8);
            LeviathanFx.burst(ParticleTypes.ELECTRIC_SPARK, floor.add((rnd.nextDouble() - 0.5) * 22, 0.5, (rnd.nextDouble() - 0.5) * 22), 14, 0.5, rnd);
        }
    }

    // ------------------------------------------------------------------ the world

    @Override
    public @Nullable Fog fog(SceneCtx c, float partial) {
        float time = c.time(partial);
        // the deep: black-blue, thickening the lights out, clearing to a cold teal as the Titan comes (so he reads as a silhouette)
        float teal = ramp(time, b.rift, b.emerge + 30) * (1F - ramp(time, b.title + 20, b.end));
        float far = Mth.lerp(teal, 52, 120);
        return new Fog(1F, far, Mth.lerp(teal, 0.01F, 0.04F), Mth.lerp(teal, 0.04F, 0.22F), Mth.lerp(teal, 0.09F, 0.34F));
    }

    @Override
    public void end(SceneCtx c) {
        CineFx.vignette(0);
    }
}
