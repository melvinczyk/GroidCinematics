package com.groid.cinematics.compat.alexscaves.lux.client;

import com.github.alexmodguy.alexscaves.server.entity.living.LuxtructosaurusEntity;
import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.compat.alexscaves.lux.LuxBeats;
import com.groid.cinematics.cinema.client.CineFx;
import com.groid.cinematics.cinema.client.CineHud;
import com.groid.cinematics.cinema.client.CineScript;
import com.groid.cinematics.cinema.client.CineSound;
import com.groid.cinematics.cinema.client.SceneCtx;
import com.groid.cinematics.cinema.client.Shot;
import com.groid.cinematics.cinema.fx.CineRenderTypes;
import com.groid.cinematics.cinema.fx.Draw;
import com.groid.cinematics.cinema.fx.Ember;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.Nullable;

/**
 * The Luxtructosaurus, the Bone King, Titan of the Primordial Caves: <b>the Bone King Wakes</b>, <b>the Mountain Speaks</b>
 * (the enrage roar) and <b>the Bone King Falls</b>. See {@link LuxBeats}. A Titan never speaks: it is revealed. Scale, the
 * ground, the sky turning red and thick with ash, the volcano answering it. Its body is the mod's own, in the mod's own
 * summon, roar and epic-death animations; around it, the mod's catalyst and ash, and the pale soul-fire of whatever
 * Helvar's craft left in it, the one cold colour in a red world.
 */
public final class LuxScript implements CineScript {
    private static final ResourceLocation GLOW = GroidCinematics.id("textures/fx/glow.png");
    private static final ResourceLocation FLARE = GroidCinematics.id("textures/fx/flare.png");
    private static final int LAVA = 0xFF6A10, HOT = 0xFFC468, EMBER = 0xFF3A00, SOUL = 0x7FE8FF, SMOKE = 0x3A3430;
    private static final int FOUNTAINS = 7;
    private static final double RING = 13.0;

    private final LuxBeats.Kind kind;
    private final LuxBeats.Wake w = new LuxBeats.Wake();
    private final LuxBeats.Rage r = new LuxBeats.Rage();
    private final LuxBeats.Death d = new LuxBeats.Death();
    private Vec3 base = Vec3.ZERO;
    private Vec3 front = new Vec3(0, 0, 1);
    private Vec3 side = new Vec3(-1, 0, 0);
    private Vec3 head = Vec3.ZERO;
    private double height = 10;
    private Vec3[][] cracks;
    private ItemStack catalyst;

    public LuxScript(LuxBeats.Kind kind) {
        this.kind = kind;
    }

    private static float ramp(float t, float a, float z) {
        float k = Mth.clamp((t - a) / (z - a), 0F, 1F);
        return k * k * (3 - 2 * k);
    }

    private static int argb(float a, int rgb) {
        return Draw.argb(Mth.clamp(a, 0F, 1F), ((rgb >> 16) & 255) / 255F, ((rgb >> 8) & 255) / 255F, (rgb & 255) / 255F);
    }

    private void track(SceneCtx c) {
        front = c.front;
        side = c.right;
        base = c.anchor;
        head = base.add(0, height * 0.85, 0).add(front.scale(height * 0.45));
        if (c.subject() instanceof LuxtructosaurusEntity e && !e.isRemoved()) {
            base = e.position();
            height = Math.max(8, e.getBbHeight());
            if (e.headPart != null) head = e.headPart.position().add(0, e.headPart.getBbHeight() * 0.5, 0);
            else head = base.add(0, height * 0.85, 0).add(front.scale(height * 0.45));
        }
        if (cracks == null) buildCracks(c);
    }

    private Vec3 pt(double f, double rt, double u) {
        return base.add(front.scale(f)).add(side.scale(rt)).add(0, u, 0);
    }

    private float yawOf() {
        return (float) (Mth.atan2(-front.x, front.z) * Mth.RAD_TO_DEG);
    }

    /** The fissures that split the ground from the catalyst's landing: jagged paths out to the ring and past it. */
    private void buildCracks(SceneCtx c) {
        RandomSource rs = c.random(41);
        int n = 11;
        cracks = new Vec3[n][];
        for (int i = 0; i < n; i++) {
            double a = Math.PI * 2 * i / n + rs.nextDouble() * 0.4;
            double len = 16 + rs.nextDouble() * 16;
            int segs = 10;
            Vec3[] p = new Vec3[segs + 1];
            double ang = a;
            Vec3 at = Vec3.ZERO;
            for (int s = 0; s <= segs; s++) {
                p[s] = at;
                ang += (rs.nextDouble() - 0.5) * 0.7;
                at = at.add(Math.cos(ang) * len / segs, 0, Math.sin(ang) * len / segs);
            }
            cracks[i] = p;
        }
    }

    private Vec3 fountain(int i) {
        double a = Math.PI * 2 * i / FOUNTAINS + 0.35 + 0.4 * Math.sin(i * 2.3);
        double rr = RING * (0.8 + 0.25 * ((i * 5) % 3) / 2.0);
        return base.add(Math.cos(a) * rr, 0, Math.sin(a) * rr);
    }

    // ------------------------------------------------------------------ camera

    @Override
    public @Nullable Shot shot(SceneCtx c) {
        track(c);
        int t = c.t();
        return switch (kind) {
            case WAKE -> wakeShot(t);
            case RAGE -> rageShot(t);
            case DEATH -> deathShot(t);
        };
    }

    private Vec3 catalystAt(int t) {
        float k = ramp(t, w.fall, w.hit);
        return base.add(Math.sin(t * 0.4) * 0.15 * (1 - k), 0.5 + 34 * (1 - k * k), 0);
    }

    private Shot wakeShot(int t) {
        double u = height;
        if (t < w.fall) {
            // the dead crater from far and high, a slow crane down; ash on the wind
            double k = ramp(t, 0, w.fall);
            return new Shot(pt(1.5 * u - 4 * k, -0.8 * u, 0.9 * u - 0.45 * u * k), base.add(0, 1.5, 0), 66, t <= 0).asFree();
        }
        if (t < w.hit - 8) {
            // beside the catalyst as it falls, the ground rushing up
            Vec3 cat = catalystAt(t);
            double k = ramp(t, w.fall, w.hit);
            return new Shot(cat.add(front.scale(7 - 3 * k)).add(side.scale(3.5 - 1.5 * k)).add(0, 1.5, 0), cat.add(0, -1.5, 0), 56 + 12 * (float) k, t == w.fall).asFree();
        }
        if (t < w.hit + 16) {
            // ground level at the point it lands: the macro, the flash, the camera shoved
            double k = ramp(t, w.hit - 8, w.hit + 16);
            double hitK = Math.max(0, 1 - Math.abs(t - w.hit) / 6.0);
            RandomSource n = RandomSource.create(t * 31L);
            Vec3 eye = pt(2.6 - 0.6 * k, 0.8, 0.45).add((n.nextFloat() - 0.5) * 0.35 * hitK, (n.nextFloat() - 0.5) * 0.35 * hitK, 0);
            return new Shot(eye, base.add(0, 0.3, 0), 78 - 10 * (float) hitK, t == w.hit - 8);
        }
        if (t < w.erupt) {
            // low, circling the ring as the ground splits under the dark
            double k = ramp(t, w.hit + 16, w.erupt);
            double ang = Math.toRadians(-70 + 85 * k);
            Vec3 dir = front.scale(Math.cos(ang)).add(side.scale(Math.sin(ang)));
            return new Shot(base.add(dir.scale(15 + 4 * k)).add(0, 0.8 + 0.6 * k, 0), base.add(0, 1.5 + 2.5 * k, 0), 72 - 6 * (float) k,
                    (float) (3 * Math.sin(t * 0.1)), t == w.hit + 16);
        }
        if (t < w.release) return eruptionShot(t);
        int rt = t - w.release;
        int rise = w.roar - w.release;
        if (t < w.roar) {
            if (rt < 38) {
                // the ground heaves: low and wide, dead on, as the mountain comes up out of it
                double k = ramp(rt, 0, 38);
                return new Shot(pt(3.1 * u - 5 * k, 0.5 * u * (1 - k), 1.1), base.add(0, u * (0.35 + 0.15 * k), 0), 54 - 4 * (float) k, rt == 0).asFree();
            }
            if (rt < 78) {
                // under its chin as it climbs: orbiting, looking up the neck
                double k = ramp(rt, 38, 78);
                double ang = Math.toRadians(-62 + 105 * k);
                Vec3 dir = front.scale(Math.cos(ang)).add(side.scale(Math.sin(ang)));
                return new Shot(base.add(dir.scale(1.5 * u)).add(0, 1.0, 0), head.subtract(0, u * 0.1, 0), 66 - 8 * (float) k, (float) (4 * (0.5 - k)), rt == 38);
            }
            // out of the ash behind its shoulder: the full height, the crane rising with the head
            double k = ramp(rt, 78, rise);
            return new Shot(pt(2.3 * u, -1.0 * u + 0.4 * u * k, 0.3 * u + 0.6 * u * k), head.add(0, -u * 0.1 * (1 - k), 0), 58 - 8 * (float) k, rt == 78).asFree();
        }
        int ro = t - w.roar;
        if (ro < 16) {
            // the face: a hard cut into the jaw as it opens, the push so close the mouth fills the frame
            double k = ramp(ro, 0, 16);
            return new Shot(head.add(front.scale(1.15 * u - 0.45 * u * k)).add(side.scale(0.28 * u)).add(0, -0.12 * u, 0), head, 46 - 10 * (float) k,
                    (float) (-5 * (1 - k)), ro == 0, true);
        }
        if (ro < 52) {
            // the whole of it against the red sky, pulled back as the roar goes on
            double k = ramp(ro, 16, 52);
            return new Shot(pt(3.4 * u + 1.2 * u * k, 1.6 * u - 0.4 * u * k, 0.5 + 0.12 * u * k), head.add(0, -u * 0.25, 0), 56 - 6 * (float) k, ro == 16).asFree();
        }
        // a slow orbit up and out over the scorched ring; the title hangs on it
        double k = ramp(t, w.roar + 52, w.end);
        double ang = Math.toRadians(30 + 70 * k);
        Vec3 dir = front.scale(Math.cos(ang)).add(side.scale(Math.sin(ang)));
        return new Shot(base.add(dir.scale(3.2 * u + 0.6 * u * k)).add(0, 0.5 * u + 0.8 * u * k, 0), base.add(0, u * 0.55, 0), 58, ro == 52).asFree();
    }

    /** Eruption: quick cuts between the fountains, each a different reading of the same violence. */
    private Shot eruptionShot(int t) {
        double u = height;
        int e = t - w.erupt;
        int len = (w.release - w.erupt) / 4;
        RandomSource n = RandomSource.create(t * 7L);
        double rumble = 0.05 + 0.15 * ramp(t, w.erupt, w.release);
        Vec3 jit = new Vec3((n.nextFloat() - 0.5) * rumble, (n.nextFloat() - 0.5) * rumble, (n.nextFloat() - 0.5) * rumble);
        if (e < len) {
            // looking up the length of one fountain from its foot
            Vec3 f = fountain(0);
            double k = ramp(e, 0, len);
            return new Shot(f.add(front.scale(5.5)).add(side.scale(2.5)).add(0, 0.5, 0).add(jit), f.add(0, 15 + 4 * k, 0), 70 - 14 * (float) k, (float) (8 * (1 - k)), e == 0);
        }
        if (e < 2 * len) {
            // from the rim, behind: every fountain at once
            double k = ramp(e, len, 2 * len);
            return new Shot(pt(-2.0 * u + 0.4 * u * k, 0.3 * u, 0.9 * u).add(jit), base.add(0, 6, 0), 74 - 8 * (float) k, e == len).asFree();
        }
        if (e < 3 * len) {
            // canted, at the ground, the spray coming straight over the lens
            double k = ramp(e, 2 * len, 3 * len);
            Vec3 f = fountain(3);
            return new Shot(f.add(front.scale(-3.5 + 1.5 * k)).add(side.scale(-6)).add(0, 0.7, 0).add(jit), f.add(0, 9, 0), 64, (float) (13 - 6 * k), e == 2 * len);
        }
        // the push, hard, to the throat of the volcano
        double k = ramp(e, 3 * len, w.release - w.erupt);
        return new Shot(pt(16 - 12 * k * k, 0.8 * (1 - k), 1.4 - 0.5 * k).add(jit), base.add(0, 2 + 3 * k, 0), 62 + 12 * (float) k, e == 3 * len);
    }

    private Shot rageShot(int t) {
        double u = height;
        if (t < 26) {
            // a slow creep at ground level, the thing standing dead still
            double k = ramp(t, 0, 26);
            return new Shot(pt(3.0 * u - 0.5 * u * k, 0.9 * u, 0.8), head.add(0, -u * 0.3, 0), 52, t <= 0).asFree();
        }
        if (t < r.release) {
            // a fast push at the head; the embers in it brighten
            double k = ramp(t, 26, r.release);
            return new Shot(head.add(front.scale(1.7 * u - 0.7 * u * k)).add(side.scale(-0.5 * u * (1 - k))).add(0, -0.05 * u, 0), head, 50 - 12 * (float) k,
                    (float) (3 * Math.sin(t * 0.5) * k), t == 26, true);
        }
        int ro = t - r.release;
        if (ro < 20) {
            // below the jaw, looking up into the roar
            double k = ramp(ro, 0, 20);
            return new Shot(head.add(front.scale(0.8 * u)).add(side.scale(0.15 * u)).add(0, -0.7 * u, 0), head.add(0, 0.05 * u * k, 0), 70 - 14 * (float) k, (float) (-6 * (1 - k)), ro == 0).asFree();
        }
        if (ro < 54) {
            // side-on, the whole body: the volcano catching in it
            double k = ramp(ro, 20, 54);
            return new Shot(pt(0.1 * u, 1.9 * u + 0.3 * u * k, 0.5 * u), base.add(0, u * 0.55, 0), 62 - 4 * (float) k, ro == 20).asFree();
        }
        double k = ramp(t, r.release + 54, r.end);
        double ang = Math.toRadians(-18 + 36 * k);
        Vec3 dir = front.scale(Math.cos(ang)).add(side.scale(Math.sin(ang)));
        return new Shot(base.add(dir.scale(2.6 * u + 0.5 * u * k)).add(0, 0.18 * u + 0.35 * u * k, 0), base.add(0, u * 0.6, 0), 58, ro == 54).asFree();
    }

    private Shot deathShot(int t) {
        double u = height;
        int dt = LuxBeats.deathTicks();
        if (t < 44) {
            // three-quarter front, low, a slow drift: it is already coming apart
            double k = ramp(t, 0, 44);
            return new Shot(pt(2.2 * u - 0.2 * u * k, 1.4 * u - 0.5 * u * k, 0.25 * u), base.add(0, u * 0.6, 0), 58, t <= 0).asFree();
        }
        if (t < 82) {
            // the head, close, as the light goes out of it
            double k = ramp(t, 44, 82);
            return new Shot(head.add(front.scale(0.9 * u)).add(side.scale(-0.5 * u + 0.35 * u * k)).add(0, 0.05 * u, 0), head, 46 - 8 * (float) k, t == 44).asFree();
        }
        if (t < d.soul) {
            // from above, the body turned to ash, falling inward, the crane going up
            double k = ramp(t, 82, d.soul);
            return new Shot(pt(0.7 * u, 0.9 * u, 1.2 * u + 0.8 * u * k), base.add(0, u * 0.35 * (1 - k), 0), 62 + 6 * (float) k, t == 82).asFree();
        }
        // the ash standing in the air, and something pale rising out of it; the camera lifting with it
        double k = ramp(t, d.soul, d.end);
        return new Shot(pt(2.0 * u, 0.5 * u * (1 - k), 0.3 * u + 0.9 * u * k), base.add(0, u * (0.5 + 0.9 * k), 0), 56 - 4 * (float) k, t == d.soul).asFree();
    }

    // ------------------------------------------------------------------ cues

    @Nullable
    private static ParticleOptions ashParticle() {
        var p = ForgeRegistries.PARTICLE_TYPES.getValue(new ResourceLocation("alexscaves", "luxtructosaurus_ash"));
        return p instanceof SimpleParticleType s ? s : null;
    }

    private static String snd(String id) {
        return "alexscaves:luxtructosaurus_" + id;
    }

    /** Ash falling over the whole stage, camera-wide. */
    private void ashfall(RandomSource rnd, int n, double spread) {
        var level = Minecraft.getInstance().level;
        if (level == null) return;
        ParticleOptions mod = ashParticle();
        for (int i = 0; i < n; i++) {
            double x = base.x + (rnd.nextDouble() - 0.5) * spread, z = base.z + (rnd.nextDouble() - 0.5) * spread, y = base.y + 4 + rnd.nextDouble() * 26;
            ParticleOptions p = mod != null && rnd.nextInt(3) == 0 ? mod : rnd.nextBoolean() ? ParticleTypes.WHITE_ASH : ParticleTypes.ASH;
            level.addParticle(p, true, x, y, z, 0.02 + rnd.nextDouble() * 0.04, -0.03 - rnd.nextDouble() * 0.04, (rnd.nextDouble() - 0.5) * 0.04);
        }
    }

    private void lavaBurst(RandomSource rnd, Vec3 at, int n, double speed) {
        for (int i = 0; i < n; i++) {
            double a = rnd.nextDouble() * Math.PI * 2, spread = 0.25 * rnd.nextDouble();
            Vec3 v = new Vec3(Math.cos(a) * spread, 0.5 + rnd.nextDouble() * 0.5, Math.sin(a) * spread).scale(speed);
            Ember.drift(at.add(Math.cos(a) * 0.6, 0.2, Math.sin(a) * 0.6), v, "minecraft:generic_" + rnd.nextInt(8), 36 + rnd.nextInt(30),
                    0.35F + rnd.nextFloat() * 0.35F, rnd.nextInt(3) == 0 ? HOT : rnd.nextBoolean() ? LAVA : EMBER, 1F);
        }
    }

    private void smokeUp(RandomSource rnd, Vec3 at, int n, double spread, double speed) {
        for (int i = 0; i < n; i++) {
            Vec3 p = at.add((rnd.nextDouble() - 0.5) * spread, rnd.nextDouble() * 2, (rnd.nextDouble() - 0.5) * spread);
            Ember.drift(p, new Vec3((rnd.nextDouble() - 0.5) * 0.1, speed * (0.5 + rnd.nextDouble()), (rnd.nextDouble() - 0.5) * 0.1),
                    "minecraft:generic_" + rnd.nextInt(8), 60 + rnd.nextInt(40), 1.2F + rnd.nextFloat(), SMOKE, 0.55F);
        }
    }

    @Override
    public void tick(SceneCtx c, int t) {
        track(c);
        RandomSource rnd = c.random(t);
        CineFx.vignette(0.55F);
        if (t == 0) CineFx.fade(0F, 0.05F);
        switch (kind) {
            case WAKE -> wakeCues(t, rnd);
            case RAGE -> rageCues(t, rnd);
            case DEATH -> deathCues(t, rnd);
        }
    }

    private void wakeCues(int t, RandomSource rnd) {
        float red = ramp(t, w.erupt - 14, w.erupt + 50);
        CineFx.tint(0xA02800, 0.04F + 0.1F * red);
        ashfall(rnd, 2 + (int) (14 * red), 70);
        if (t == 0) CineSound.flat("minecraft:ambient.basalt_deltas.loop", 0.6F, 0.6F);
        // ---- before the catalyst: a held breath
        if (t < w.fall && t % 24 == 8) CineSound.flat("minecraft:entity.warden.heartbeat", 0.8F, 0.5F);
        // ---- the catalyst falls
        if (t == w.fall) {
            CineSound.at("minecraft:entity.firework_rocket.twinkle_far", catalystAt(t), 4F, 0.5F);
            CineSound.flat("minecraft:block.beacon.ambient", 0.6F, 0.4F);
        }
        if (t >= w.fall && t < w.hit) {
            Vec3 cat = catalystAt(t);
            float k = ramp(t, w.fall, w.hit);
            for (int i = 0; i < 2; i++)
                Ember.drift(cat.add((rnd.nextDouble() - 0.5) * 0.5, (rnd.nextDouble() - 0.5) * 0.5, (rnd.nextDouble() - 0.5) * 0.5),
                        new Vec3(0, 0.02, 0), "minecraft:generic_" + rnd.nextInt(8), 24, 0.3F, rnd.nextBoolean() ? HOT : EMBER, 0.9F);
            if (t % 5 == 0) CineSound.at("minecraft:block.amethyst_block.chime", cat, 3F, 0.5F + 0.9F * k);
        }
        // ---- impact
        if (t == w.hit) {
            CineFx.flash(HOT, 0.8F, 0.07F);
            CineFx.shake(base, 80, 0.7F, 26);
            CineSound.flat("minecraft:entity.generic.explode", 0.9F, 0.4F);
            CineSound.at("alexscaves:primal_magma_fissure_close", base, 8F, 0.5F);
            CineSound.at(snd("attack_stomp"), base, 10F, 0.35F);
            lavaBurst(rnd, base, 70, 0.9);
            smokeUp(rnd, base, 14, 3, 0.1);
        }
        // ---- the ground splits
        if (t >= w.hit && t < w.erupt && t % 9 == 2) {
            CineSound.at("minecraft:block.stone.break", base.add((rnd.nextDouble() - 0.5) * 16, 0, (rnd.nextDouble() - 0.5) * 16), 4F, 0.4F + rnd.nextFloat() * 0.3F);
            CineFx.shake(base, 70, 0.08F + 0.2F * ramp(t, w.hit, w.erupt), 8);
        }
        if (t >= w.hit && t < w.erupt && t % 20 == 4) CineSound.flat("minecraft:entity.warden.sonic_charge", 0.5F + 0.4F * ramp(t, w.hit, w.erupt), 0.35F);
        if (t >= w.cracks && t < w.erupt) {
            double reach = 4 + 26 * ramp(t, w.cracks, w.erupt);
            Vec3[] cr = cracks[rnd.nextInt(cracks.length)];
            Vec3 p = base.add(cr[Math.min(cr.length - 1, (int) (reach / 3))]);
            Ember.drift(p.add(0, 0.2, 0), new Vec3(0, 0.08 + rnd.nextFloat() * 0.1, 0), "minecraft:generic_" + rnd.nextInt(8), 30, 0.3F, rnd.nextBoolean() ? LAVA : HOT, 1F);
        }
        // ---- the eruption
        if (t == w.erupt) {
            CineFx.flash(LAVA, 0.6F, 0.05F);
            CineFx.shake(base, 90, 1.0F, 70);
            CineFx.blur(5F);
            CineSound.flat("minecraft:entity.generic.explode", 1F, 0.3F);
            CineSound.flat("minecraft:entity.ender_dragon.growl", 0.7F, 0.35F);
            CineSound.at("alexscaves:tephra_whistle", base, 8F, 0.7F);
        }
        if (t >= w.erupt && t < w.release + 24) {
            for (int i = 0; i < FOUNTAINS; i++) {
                int born = w.erupt + i * 4;
                if (t < born) continue;
                Vec3 f = fountain(i);
                if (t == born) {
                    CineSound.at("minecraft:entity.generic.explode", f, 6F, 0.5F + rnd.nextFloat() * 0.2F);
                    CineSound.at("minecraft:block.lava.pop", f, 6F, 0.5F);
                }
                lavaBurst(rnd, f, 2, 1.1);
                if (t % 3 == i % 3) smokeUp(rnd, f.add(0, 3, 0), 1, 3, 0.12);
            }
            if (t % 6 == 0) CineSound.at("alexscaves:tephra_whistle", base.add((rnd.nextDouble() - 0.5) * 40, 20, (rnd.nextDouble() - 0.5) * 40), 5F, 0.8F + rnd.nextFloat() * 0.5F);
        }
        // ---- it climbs
        if (t >= w.release - 22 && t < w.release) {
            CineFx.shake(base, 90, 0.7F, 6);
            if (t % 5 == 0) CineSound.at(snd("step"), base, 10F, 0.35F);
        }
        if (t == w.release) {
            CineFx.flash(LAVA, 0.5F, 0.04F);
            CineFx.shake(base, 100, 1.1F, 70);
            lavaBurst(rnd, base, 120, 1.3);
            smokeUp(rnd, base, 24, 6, 0.14);
        }
        if (t > w.release && t < w.roar) {
            if (t % 7 == 0) lavaBurst(rnd, base.add((rnd.nextDouble() - 0.5) * 8, 0, (rnd.nextDouble() - 0.5) * 8), 5, 0.6);
            if (t % 4 == 0) CineFx.shake(base, 90, 0.35F, 6);
        }
        // ---- the roar
        if (t == w.roar) {
            CineFx.shake(base, 110, 1.2F, 60);
            CineFx.flash(HOT, 0.45F, 0.05F);
            CineFx.blur(6F);
            smokeUp(rnd, head, 18, 5, 0.1);
        }
        if (t > w.roar && t < w.roar + 40 && t % 2 == 0) {
            CineFx.shake(base, 110, 0.25F, 6);
            ashfall(rnd, 10, 50);
        }
        if (t == w.title) {
            CineHud.title(new CineHud.Title(Component.translatable("cine.groidcinematics.lux.wake"), Component.translatable("cine.groidcinematics.lux.wake.sub"),
                    0xFFE0A0, 0xFF5A1A, 20, 70, 36, 2.6F));
            CineSound.flat("minecraft:block.bell.resonate", 0.7F, 0.3F);
        }
    }

    private void rageCues(int t, RandomSource rnd) {
        CineFx.tint(0xA02800, 0.08F + 0.08F * ramp(t, r.release, r.release + 40));
        ashfall(rnd, 6, 60);
        if (t == 0) CineSound.flat("minecraft:ambient.basalt_deltas.loop", 0.5F, 0.6F);
        if (t < r.release && t % 16 == 4) {
            float k = ramp(t, 0, r.release);
            CineSound.flat("minecraft:entity.warden.heartbeat", 0.6F + 0.5F * k, 0.5F + 0.3F * k);
            CineFx.shake(base, 80, 0.06F + 0.2F * k, 8);
        }
        if (t < r.release && t % 3 == 0) {
            float k = ramp(t, 20, r.release);
            Vec3 at = base.add((rnd.nextDouble() - 0.5) * height * 0.8, rnd.nextDouble() * height * 0.7, (rnd.nextDouble() - 0.5) * height * 0.8);
            Ember.drift(at, new Vec3(0, 0.04 + 0.05 * k, 0), "minecraft:generic_" + rnd.nextInt(8), 30, 0.3F, rnd.nextBoolean() ? LAVA : HOT, 0.6F + 0.4F * k);
        }
        if (t == r.release) {
            CineFx.flash(HOT, 0.4F, 0.06F);
            CineFx.blur(5F);
        }
        if (t > r.release && t < r.release + LuxBeats.roarTicks()) {
            if (t % 2 == 0) CineFx.shake(base, 110, 0.4F, 6);
            if (t % 3 == 0) lavaBurst(rnd, base.add((rnd.nextDouble() - 0.5) * height * 0.9, height * 0.4, (rnd.nextDouble() - 0.5) * height * 0.9), 2, 0.25);
            if (t == r.release + 20) {
                CineFx.shake(base, 120, 1.0F, 50);
                CineFx.flash(LAVA, 0.35F, 0.05F);
                lavaBurst(rnd, head, 60, 0.7);
            }
        }
        if (t == r.title) {
            CineHud.title(new CineHud.Title(Component.translatable("cine.groidcinematics.lux.rage"), Component.translatable("cine.groidcinematics.lux.rage.sub"),
                    0xFFD890, 0xFF3A00, 16, 54, 30, 2.6F));
            CineSound.flat("minecraft:block.bell.resonate", 0.6F, 0.28F);
        }
    }

    private void deathCues(int t, RandomSource rnd) {
        float lift = ramp(t, d.soul, d.end);
        CineFx.tint(0xA02800, 0.12F * (1F - ramp(t, 60, d.end)));
        ashfall(rnd, 12, 70);
        if (t == 0) CineFx.shake(base, 100, 0.6F, 40);
        if (t < d.soul && t % 4 == 0) {
            Vec3 at = base.add((rnd.nextDouble() - 0.5) * height * 0.9, rnd.nextDouble() * height * 0.9, (rnd.nextDouble() - 0.5) * height * 0.9);
            Ember.drift(at, new Vec3((rnd.nextDouble() - 0.5) * 0.05, 0.05, (rnd.nextDouble() - 0.5) * 0.05), "minecraft:generic_" + rnd.nextInt(8), 50, 0.5F, SMOKE, 0.7F);
            if (rnd.nextInt(3) == 0) Ember.drift(at, new Vec3(0, 0.06, 0), "minecraft:generic_" + rnd.nextInt(8), 36, 0.25F, rnd.nextBoolean() ? LAVA : HOT, 0.9F);
        }
        if (t >= d.soul && t % 2 == 0) {
            // the soul, pale, out of where the chest was: one cold light rising out of all that ash
            Vec3 at = base.add((rnd.nextDouble() - 0.5) * 3, height * 0.45, (rnd.nextDouble() - 0.5) * 3);
            Ember.drift(at, new Vec3((rnd.nextDouble() - 0.5) * 0.03, 0.08 + rnd.nextFloat() * 0.06, (rnd.nextDouble() - 0.5) * 0.03), "minecraft:generic_" + rnd.nextInt(8),
                    70, 0.4F, SOUL, 0.9F);
        }
        if (t == d.soul) {
            CineSound.flat("minecraft:block.beacon.deactivate", 0.8F, 0.4F);
            CineSound.flat("minecraft:particle.soul_escape", 1F, 0.6F);
            CineFx.flash(SOUL, 0.25F, 0.04F);
        }
        if (t == d.title) {
            CineHud.title(new CineHud.Title(Component.translatable("cine.groidcinematics.lux.death"), Component.translatable("cine.groidcinematics.lux.death.sub"),
                    0xE8F5FF, 0x7FE8FF, 18, 64, 34, 2.6F));
            CineSound.flat("minecraft:block.bell.resonate", 0.6F, 0.3F);
        }
    }

    // ------------------------------------------------------------------ the world fx

    @Override
    public void render(SceneCtx c, PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float partial) {
        track(c);
        float time = c.time(partial);
        if (kind == LuxBeats.Kind.WAKE) {
            catalystFx(pose, buffers, cam, time, partial);
            fissures(pose, buffers, cam, time);
            fountains(pose, buffers, cam, time);
            bodyGlow(pose, buffers, cam, time);
            for (int i = 0; i < 3; i++) shock(pose, buffers, cam, time - (w.hit + i * 7), 1.2F, HOT);
            shock(pose, buffers, cam, time - w.erupt, 1.8F, LAVA);
            shock(pose, buffers, cam, time - w.release, 1.6F, LAVA);
            shock(pose, buffers, cam, time - w.roar, 2.2F, HOT);
        } else if (kind == LuxBeats.Kind.RAGE) {
            rageGlow(pose, buffers, cam, time);
            shock(pose, buffers, cam, time - (r.release + 20), 2.0F, LAVA);
        } else {
            soulFx(pose, buffers, cam, time);
        }
    }

    private void flare(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, ResourceLocation tex, Vec3 at, float rad, float spin, int col) {
        if (((col >>> 24) & 255) < 2) return;
        VertexConsumer vc = buffers.getBuffer(CineRenderTypes.additive(tex));
        Draw.billboard(vc, pose, cam, at, rad, spin, col);
        buffers.endBatch(CineRenderTypes.additive(tex));
    }

    private void catalystFx(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float time, float partial) {
        if (time < w.fall || time > w.hit + 2) return;
        Vec3 at = catalystAt((int) time).lerp(catalystAt((int) time + 1), time - (int) time);
        flare(pose, buffers, cam, GLOW, at, 2.2F, 0F, argb(0.5F, LAVA));
        flare(pose, buffers, cam, FLARE, at, 1.3F, time * 0.08F, argb(0.8F, HOT));
        // a thin streak of heat up the line it fell
        VertexConsumer vc = buffers.getBuffer(CineRenderTypes.glow());
        Vec3 top = at.add(0, 18, 0);
        int bot = argb(0.5F, HOT), tp = argb(0F, LAVA);
        Draw.quad(vc, pose, cam, at.add(side.scale(0.18)), at.subtract(side.scale(0.18)), top.subtract(side.scale(0.04)), top.add(side.scale(0.04)), bot, bot, tp, tp);
        Draw.quad(vc, pose, cam, at.add(front.scale(0.18)), at.subtract(front.scale(0.18)), top.subtract(front.scale(0.04)), top.add(front.scale(0.04)), bot, bot, tp, tp);
        buffers.endBatch(CineRenderTypes.glow());
        var item = catalystItem();
        if (item.isEmpty()) return;
        pose.pushPose();
        pose.translate(at.x - cam.x, at.y - cam.y, at.z - cam.z);
        pose.mulPose(Axis.YP.rotationDegrees(time * 17F));
        pose.mulPose(Axis.ZP.rotationDegrees(22F));
        pose.scale(2.4F, 2.4F, 2.4F);
        Minecraft.getInstance().getItemRenderer().renderStatic(item, ItemDisplayContext.FIXED, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, pose, buffers,
                Minecraft.getInstance().level, 0);
        pose.popPose();
        buffers.endBatch();
    }

    private ItemStack catalystItem() {
        if (catalyst == null) {
            var it = ForgeRegistries.ITEMS.getValue(new ResourceLocation("alexscaves", "ominous_catalyst"));
            catalyst = it == null ? ItemStack.EMPTY : new ItemStack(it);
        }
        return catalyst;
    }

    /** Glowing fissures spreading out of the landing point, widening and brightening until the ground gives. */
    private void fissures(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float time) {
        float grow = ramp(time, w.hit, w.erupt);
        float k = Math.min(1F, grow * 4F) * (1F - 0.65F * ramp(time, w.release + 30, w.end));
        if (k <= 0.01F) return;
        float pulse = 0.75F + 0.25F * Mth.sin(time * 0.5F);
        VertexConsumer vc = buffers.getBuffer(CineRenderTypes.glow());
        double reach = 3 + 30 * grow;
        double wid = 0.25 + 0.9 * ramp(time, w.erupt - 20, w.erupt + 20);
        for (Vec3[] cr : cracks) {
            for (int s = 0; s < cr.length - 1; s++) {
                double dist = cr[s].length();
                if (dist > reach) break;
                double f = Mth.clamp((reach - dist) / 6.0, 0, 1);
                Vec3 a = base.add(cr[s]).add(0, 0.12, 0), b = base.add(cr[s + 1]).add(0, 0.12, 0);
                float fall = 1F - (float) (dist / 34.0) * 0.6F;
                Draw.strip(vc, pose, cam, a, b, wid * 2.8 * f, argb(0.16F * k * pulse * fall, EMBER), argb(0F, EMBER));
                Draw.strip(vc, pose, cam, a, b, wid * f, argb(0.95F * k * pulse * fall, HOT), argb(0.3F * k * fall, LAVA));
            }
        }
        buffers.endBatch(CineRenderTypes.glow());
        flare(pose, buffers, cam, GLOW, base.add(0, 0.4, 0), 6F + 8F * grow, 0F, argb(0.5F * k * pulse, LAVA));
    }

    private void fountains(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float time) {
        if (time < w.erupt) return;
        float fade = 1F - ramp(time, w.release + 10, w.release + 60);
        if (fade <= 0.01F) return;
        VertexConsumer vc = buffers.getBuffer(CineRenderTypes.glow());
        for (int i = 0; i < FOUNTAINS; i++) {
            float born = w.erupt + i * 4;
            float k = ramp(time, born, born + 10) * fade;
            if (k <= 0.01F) continue;
            Vec3 p = fountain(i);
            RandomSource rs = RandomSource.create((long) (time * 0.5F) * 13 + i);
            double hgt = (16 + 14 * ((i * 7) % 5) / 4.0) * k * (0.85 + 0.15 * rs.nextFloat());
            double wd = 1.1 + 0.4 * rs.nextFloat();
            int bot = argb(0.8F * k, HOT), mid = argb(0.55F * k, LAVA), top = argb(0F, EMBER);
            for (int ax = 0; ax < 2; ax++) {
                Vec3 s = ax == 0 ? side : front;
                Draw.quad(vc, pose, cam, p.add(s.scale(wd)), p.subtract(s.scale(wd)), p.subtract(s.scale(wd * 0.5)).add(0, hgt * 0.45, 0), p.add(s.scale(wd * 0.5)).add(0, hgt * 0.45, 0), bot, bot, mid, mid);
                Vec3 q = p.add(0, hgt * 0.45, 0);
                Draw.quad(vc, pose, cam, q.add(s.scale(wd * 0.5)), q.subtract(s.scale(wd * 0.5)), q.subtract(s.scale(wd * 0.15)).add(0, hgt * 0.55, 0), q.add(s.scale(wd * 0.15)).add(0, hgt * 0.55, 0), mid, mid, top, top);
            }
        }
        buffers.endBatch(CineRenderTypes.glow());
        for (int i = 0; i < FOUNTAINS; i++) {
            float k = ramp(time, w.erupt + i * 4, w.erupt + i * 4 + 10) * fade;
            flare(pose, buffers, cam, GLOW, fountain(i).add(0, 1.5, 0), 7F * k, 0F, argb(0.5F * k, LAVA));
        }
    }

    /** A ring racing across the ground, {@code k} ticks old. */
    private void shock(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float k, float speed, int rgb) {
        if (k < 0 || k >= 44) return;
        double rad = 1 + k * speed * 1.2;
        float a = 1F - k / 44F;
        VertexConsumer vc = buffers.getBuffer(CineRenderTypes.glow());
        Vec3 at = base.add(0, 0.15, 0);
        Draw.ring(vc, pose, cam, at, rad * 0.9, rad, 40, argb(0F, rgb), argb(0.8F * a, rgb));
        Draw.ring(vc, pose, cam, at, rad, rad * 1.1 + 0.4, 40, argb(0.8F * a, rgb), argb(0F, rgb));
        buffers.endBatch(CineRenderTypes.glow());
    }

    /** The volcano catching in it: heat gathering about the whole body, then flaring as the roar breaks. */
    private void rageGlow(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float time) {
        float k = ramp(time, 14, r.release) * 0.6F + ramp(time, r.release, r.release + 24) * 0.4F;
        k *= 1F - 0.3F * ramp(time, r.release + 60, r.end);
        if (k <= 0.01F) return;
        float pulse = 0.8F + 0.2F * Mth.sin(time * 0.6F);
        flare(pose, buffers, cam, GLOW, base.add(0, height * 0.45, 0), (float) height * 1.1F, 0F, argb(0.28F * k * pulse, EMBER));
        flare(pose, buffers, cam, GLOW, head, (float) height * 0.5F, 0F, argb(0.35F * k * pulse, LAVA));
        flare(pose, buffers, cam, GLOW, base.add(0, 0.5, 0), (float) height * 1.6F, 0F, argb(0.2F * k, LAVA));
    }

    /** The heat of it standing in the haze: a warm glow about the body once it is up, so it reads and does not drown. */
    private void bodyGlow(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float time) {
        float k = ramp(time, w.release + 20, w.release + 70) * (1F - 0.3F * ramp(time, w.roar + 60, w.end));
        if (k <= 0.01F) return;
        float pulse = 0.85F + 0.15F * Mth.sin(time * 0.4F);
        flare(pose, buffers, cam, GLOW, base.add(0, height * 0.4, 0).add(front.scale(height * 0.15)), (float) height * 1.0F, 0F, argb(0.3F * k * pulse, EMBER));
        flare(pose, buffers, cam, GLOW, head, (float) height * 0.55F, 0F, argb(0.3F * k * pulse, LAVA));
        flare(pose, buffers, cam, GLOW, base.add(0, 0.6, 0), (float) height * 1.5F, 0F, argb(0.22F * k, LAVA));
    }

    /** The one cold light: whatever was bound in it, let go. */
    private void soulFx(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float time) {
        float k = ramp(time, d.soul, d.soul + 24) * (1F - ramp(time, d.end - 30, d.end));
        if (k <= 0.01F) return;
        float lift = ramp(time, d.soul, d.end);
        Vec3 at = base.add(0, height * (0.45 + 0.9 * lift), 0);
        float pulse = 0.85F + 0.15F * Mth.sin(time * 0.35F);
        flare(pose, buffers, cam, GLOW, at, (float) height * 0.5F, 0F, argb(0.35F * k * pulse, SOUL));
        flare(pose, buffers, cam, FLARE, at, (float) height * 0.22F * k, time * 0.02F, argb(0.8F * k, 0xE8FBFF));
        VertexConsumer vc = buffers.getBuffer(CineRenderTypes.glow());
        Vec3 foot = base.add(0, height * 0.3, 0);
        int bot = argb(0.5F * k, SOUL), tp = argb(0F, SOUL);
        Draw.quad(vc, pose, cam, foot.add(side.scale(0.9)), foot.subtract(side.scale(0.9)), at.subtract(side.scale(0.15)), at.add(side.scale(0.15)), bot, bot, tp, tp);
        Draw.quad(vc, pose, cam, foot.add(front.scale(0.9)), foot.subtract(front.scale(0.9)), at.subtract(front.scale(0.15)), at.add(front.scale(0.15)), bot, bot, tp, tp);
        buffers.endBatch(CineRenderTypes.glow());
    }

    @Override
    public @Nullable Fog fog(SceneCtx c, float partial) {
        float time = c.time(partial);
        float k = switch (kind) {
            case WAKE -> 0.12F * ramp(time, 0, 30) + 0.3F * ramp(time, w.erupt - 14, w.erupt + 50);
            case RAGE -> 0.35F;
            case DEATH -> 0.4F * (1F - ramp(time, 70, d.end));
        };
        return new Fog(k, kind == LuxBeats.Kind.WAKE ? 110 : 130, 0.28F, 0.1F, 0.05F);
    }

    @Override
    public void end(SceneCtx c) {
        CineFx.vignette(0);
    }
}
