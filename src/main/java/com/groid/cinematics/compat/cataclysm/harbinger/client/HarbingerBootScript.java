package com.groid.cinematics.compat.cataclysm.harbinger.client;

import com.github.L_Ender.cataclysm.entity.AnimationMonster.BossMonsters.The_Harbinger_Entity;
import com.groid.cinematics.compat.cataclysm.harbinger.HarbingerBeats;
import com.groid.cinematics.compat.cataclysm.harbinger.HarbingerBeats.Boot;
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
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * <b>Boot</b>: a Nether Star offered to the dormant Harbinger, and the machine waking, as {@link HarbingerBeats.Boot} lays it out.
 * <pre>
 *  0       the machine in the dark of its factory: hunched, dead, a red lamp blinking in its chest, a thread of steam
 *  start   over your shoulder: the star leaves your hand and floats to the empty socket, light trailing
 *  insert  it seats: a clang through the factory, light runs out along the plating, the first vents blow
 *  log     its console wakes and reads out what the Builders left in it: PROTOTYPE 01, PATTERN: WITHER, STABILITY 3%, HOLD
 *  scan    inside its head: its own eye, scanlines, a laser sweeping you head to foot ("Scanning.")
 *  lock    a reticle closing on you, readouts in the runic alphabet ("Threat detected.")
 *  annihilate  THREAT. ANNIHILATE.
 *  glitch  its old instruction (HOLD) fights the new one: the readout tears into runic gibberish, the picture breaks up
 *  surge   out again: the stability climbs; steam from every seam, sparks, the whole frame straining; the console fails over
 *  power   Cataclysm's own power-up: it stands, heads up, a pulse through the floor
 *  title   THE HARBINGER / Forgotten Calamity
 * </pre>
 * Nothing here is hand-drawn but the glow of the star; the steam, sparks and puffs are the game's own particles, the star is
 * the item, and the machine is its own model.
 */
public final class HarbingerBootScript implements CineScript {
    private static final net.minecraft.resources.ResourceLocation GLOW = com.groid.cinematics.GroidCinematics.id("textures/fx/glow.png");
    private static final float SFX = 0.55F;
    private static final int STEEL = 0xC8E4F4, AMBER = 0xFFC060, RED = 0xFF4A3A, CRIMSON = 0xFF2A2A;
    private static final net.minecraft.resources.ResourceLocation ALT = new net.minecraft.resources.ResourceLocation("minecraft", "alt");
    private static final net.minecraft.network.chat.Component NAME = Component.translatable("cine.groidcinematics.harbinger.name");

    private final HarbingerBeats.Boot b = new HarbingerBeats.Boot();
    private final int skip;

    /** {@code shortVersion}: the scene starts at the power-up (something else woke the machine). */
    public HarbingerBootScript(boolean shortVersion) {
        this.skip = shortVersion ? b.power - 16 : 0;
    }

    // ------------------------------------------------------------------ where things are

    private static Vec3 base(SceneCtx c) {
        Entity e = c.subject();
        return e != null ? e.position() : c.anchor;
    }

    private static double w(SceneCtx c) {
        Entity e = c.subject();
        return e != null ? e.getBbWidth() : 2.4;
    }

    private static double h(SceneCtx c) {
        Entity e = c.subject();
        return e != null ? e.getBbHeight() : 4.0;
    }

    /** {@code base + front*f + right*r + up*u} in the machine's own terms (it faces the scene's front). */
    private static Vec3 at(SceneCtx c, double f, double r, double u) {
        return base(c).add(c.front.scale(f)).add(c.right.scale(r)).add(0, u, 0);
    }

    /** The empty socket in its chest. */
    private Vec3 seat(SceneCtx c) {
        return at(c, 0.3 * w(c), 0, 0.42 * h(c));
    }

    private Vec3 body(SceneCtx c) {
        return at(c, 0, 0, 0.55 * h(c));
    }

    private Vec3[] vents(SceneCtx c) {
        double w = w(c), h = h(c);
        return new Vec3[]{at(c, 0.1 * w, 0.62 * w, 0.8 * h), at(c, 0.1 * w, -0.62 * w, 0.8 * h), at(c, -0.5 * w, 0.3 * w, 0.78 * h), at(c, -0.5 * w, -0.3 * w, 0.78 * h),
                at(c, 0.3 * w, 0.5 * w, 0.38 * h), at(c, 0.3 * w, -0.5 * w, 0.38 * h), at(c, 0.62 * w, 0.2 * w, 0.46 * h), at(c, 0.62 * w, -0.2 * w, 0.46 * h)};
    }

    private int time(SceneCtx c) {
        return c.t() + skip;
    }

    // ------------------------------------------------------------------ the camera

    @Override
    public @Nullable Shot shot(SceneCtx c) {
        int t = time(c);
        Vec3 ctr = body(c), seat = seat(c);
        double w = w(c), h = h(c);
        var me = Minecraft.getInstance().player;
        if (skip > 0) return rise(c, t, ctr, w, h);
        if (t < b.start) {
            // the dead machine in the dark: low and far, creeping in
            double k = t / (double) b.start;
            return new Shot(at(c, 3.2 * h - 1.0 * h * k, 1.0 * h - 0.3 * h * k, 0.3 * h), ctr.add(0, -0.1 * h, 0), 52 - 4 * (float) k, 0, t <= 0).asFree();
        }
        if (t < b.insert) {
            // over your shoulder, then following the star in to the socket
            double k = smooth((t - b.start) / (double) (b.insert - b.start));
            Vec3 back = me != null ? me.getEyePosition().add(c.front.scale(1.6)).add(c.right.scale(-0.9)).add(0, 0.25, 0) : at(c, 6, 1, 1.8);
            Vec3 close = at(c, 0.3 * w + 3.4, 1.6, 0.42 * h + 0.3);
            return new Shot(back.lerp(close, k), ctr.lerp(seat, 0.3 + 0.7 * k), 56 - 14 * (float) k, 0, near(t, b.start)).asFree();
        }
        if (t < b.scan) {
            // close on the chest as the light runs out of it, a slow arc across the front
            double k = (t - b.insert) / (double) (b.scan - b.insert);
            double ang = Math.toRadians(26 - 52 * k);
            Vec3 eye = seat.add(c.front.yRot((float) ang).scale(4.6 + 1.2 * k)).add(0, 0.25 + 0.5 * k, 0);
            return new Shot(eye, seat.add(0, 0.25 * k, 0), 44 + 6 * (float) k, 0, false).asFree();
        }
        if (t < b.surge) return pov(c, t, me);
        if (t < b.power) {
            // back off and drop low as it strains: the whole frame in view, shaking
            double k = smooth((t - b.surge) / (double) (b.power - b.surge));
            Vec3 eye = ctr.add(c.front.yRot((float) Math.toRadians(-26 - 20 * k)).scale(1.5 * h + 1.6 * h * k)).add(0, 0.2 * h - 0.3 * h * k, 0);
            return new Shot(eye, ctr.add(0, 0.12 * h * k, 0), 50 + 12 * (float) k, 0, false).asFree();
        }
        return rise(c, t, ctr, w, h);
    }

    /** Inside its head: its own eye looking at you, sweeping down you, locking on, jolting as it malfunctions. */
    private Shot pov(SceneCtx c, int t, @Nullable net.minecraft.client.player.LocalPlayer me) {
        double w = w(c), h = h(c);
        Vec3 eye = at(c, 0.55 * w, 0, 0.8 * h);
        Vec3 target = me != null ? me.position().add(0, me.getBbHeight() * 0.55, 0) : at(c, 8, 0, 1);
        double height = me != null ? me.getBbHeight() : 1.8;
        float fov = 80;
        float roll = 0;
        Vec3 look = target;
        if (t < b.lock) {
            // the sweep: head, down to the feet, and back up to the chest
            double k = (t - b.scan) / (double) (b.lock - b.scan);
            double sweep = k < 0.5 ? 1 - 2 * k : 2 * (k - 0.5) * 0.55;
            look = target.add(0, (sweep - 0.5) * height * 1.2, 0).add(c.right.scale(Math.sin(k * 18) * 0.25));
            fov = 80 - 6 * (float) k;
        } else if (t < b.annihilate) {
            double k = (t - b.lock) / (double) (b.annihilate - b.lock);
            fov = (float) Mth.lerp(smooth(k), 70, 46);
        } else if (t < b.glitch) {
            double k = (t - b.annihilate) / (double) (b.glitch - b.annihilate);
            fov = (float) Mth.lerp(smooth(k), 46, 30);
        } else {
            // it is coming apart: the view jolts, tilts and tears
            double k = Mth.clamp((t - b.glitch) / (double) (b.surge - b.glitch), 0, 1);
            RandomSource r = RandomSource.create(c.seed + t * 31L);
            double jolt = 0.1 + 0.5 * k;
            look = target.add((r.nextDouble() - 0.5) * jolt * 2, (r.nextDouble() - 0.5) * jolt * 1.4, (r.nextDouble() - 0.5) * jolt * 2);
            roll = (float) ((r.nextDouble() - 0.5) * 24 * k);
            fov = (float) (30 + (r.nextDouble() - 0.4) * 22 * k);
        }
        return new Shot(eye, look, fov, roll, near(t, b.scan)).asFree();
    }

    /** It stands: low, in front, looking up the length of it; then drawing back as it clears its steam. */
    private Shot rise(SceneCtx c, int t, Vec3 ctr, double w, double h) {
        if (t < b.title + 40) {
            double k = smooth((t - b.power) / (double) (b.title + 40 - b.power));
            Vec3 eye = base(c).add(c.front.yRot((float) Math.toRadians(-40 + 70 * k)).scale(1.55 * h + 1.0 * h * k)).add(0, 0.15 + 0.3 * h * k, 0);
            return new Shot(eye, base(c).add(0, 0.62 * h, 0), 66 - 10 * (float) k, 0, near(t, b.power)).asFree();
        }
        double k = smooth((t - b.title - 40) / (double) Math.max(1, b.end - b.title - 40));
        Vec3 eye = base(c).add(c.front.yRot((float) Math.toRadians(30 + 15 * k)).scale(3.0 * h + 1.0 * h * k)).add(0, 0.5 * h + 0.7 * h * k, 0);
        return new Shot(eye, base(c).add(0, 0.6 * h, 0), 56, 0, false).asFree();
    }

    @Override
    public boolean showSelf(SceneCtx c) {
        int t = time(c);
        return skip == 0 && ((t >= b.start && t < b.start + 34) || (t >= b.scan && t < b.surge));
    }

    // ------------------------------------------------------------------ cues

    @Override
    public void tick(SceneCtx c, int t0) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        int t = t0 + skip;
        RandomSource rnd = c.random(t);
        Vec3 seat = seat(c), ctr = body(c);
        Vec3[] vents = vents(c);
        double h = h(c);
        CineFx.vignette(t < b.power ? 0.55F : 0.18F);
        if (skip == 0) {
            dormant(c, t, rnd, seat, vents);
            star(c, t, rnd, seat);
            seated(c, t, rnd, seat, vents, ctr, h);
        }
        scanning(c, t, rnd, seat);
        surge(c, t, rnd, vents, ctr, h);
        power(c, t, rnd, seat, vents, ctr, h);
    }

    private void sfx(String id, Vec3 p, float vol, float pitch) {
        CineSound.at(id, p, vol * SFX, pitch);
    }

    private void flat(String id, float vol, float pitch) {
        CineSound.flat(id, vol * SFX, pitch);
    }

    private void steam(Vec3 p, Vec3 dir, int n, double speed, RandomSource rnd) {
        var level = Minecraft.getInstance().level;
        for (int i = 0; i < n; i++) {
            Vec3 v = dir.scale(speed * (0.7 + rnd.nextDouble() * 0.6)).add((rnd.nextDouble() - 0.5) * 0.05, (rnd.nextDouble() - 0.3) * 0.04, (rnd.nextDouble() - 0.5) * 0.05);
            level.addParticle(ParticleTypes.CLOUD, true, p.x, p.y, p.z, v.x, v.y, v.z);
            if (i % 3 == 0) level.addParticle(ParticleTypes.POOF, true, p.x, p.y, p.z, v.x * 0.6, v.y * 0.6, v.z * 0.6);
        }
    }

    /** Cataclysm's own EM pulse (the Harbinger's lasers and charges throw it): a ring out through the air. */
    private void emPulse(Vec3 p) {
        var level = Minecraft.getInstance().level;
        level.addParticle(com.github.L_Ender.cataclysm.init.ModParticle.EM_PULSE.get(), true, p.x, p.y, p.z, 0, 0, 0);
    }

    private void sparks(Vec3 p, int n, double spread, RandomSource rnd) {
        var level = Minecraft.getInstance().level;
        for (int i = 0; i < n; i++) {
            level.addParticle(ParticleTypes.ELECTRIC_SPARK, true, p.x + (rnd.nextDouble() - 0.5) * spread, p.y + (rnd.nextDouble() - 0.5) * spread, p.z + (rnd.nextDouble() - 0.5) * spread,
                    (rnd.nextDouble() - 0.5) * 0.6, (rnd.nextDouble() - 0.2) * 0.6, (rnd.nextDouble() - 0.5) * 0.6);
        }
    }

    /** 0..start: the dead machine, a red lamp blinking in its chest, a thread of steam, a drip. */
    private void dormant(SceneCtx c, int t, RandomSource rnd, Vec3 seat, Vec3[] vents) {
        if (t >= b.insert) return;
        if (t == 0) com.groid.cinematics.GroidCinematics.LOG.info("[cine] harbinger size {} x {}", w(c), h(c));
        if (t == 0) flat("minecraft:block.beacon.deactivate", 0.8F, 0.5F);
        // the red lamp
        if (t % 24 < 5 && t % 2 == 0) Ember.drift(seat.add(c.right.scale(0.5)).add(0, 0.4, 0), Vec3.ZERO, "minecraft:generic_0", 3, 0.09F, RED, 1F);
        if (t % 38 == 11) sfx("minecraft:block.pointed_dripstone.drip_water", vents[rnd.nextInt(vents.length)], 1.2F, 0.8F);
        if (t % 17 == 3) steam(vents[rnd.nextInt(vents.length)], new Vec3(0, 1, 0), 1, 0.012, rnd);
        if (t % 70 == 40) sfx("minecraft:block.iron_door.close", seat, 1.4F, 0.4F);
        if (t == b.start - 6) flat("minecraft:block.beacon.power_select", 0.6F, 1.5F);
    }

    /** The star in the air: a glow, a trail, chimes climbing; its arrival is the clang. */
    private void star(SceneCtx c, int t, RandomSource rnd, Vec3 seat) {
        if (t < b.start || t >= b.insert) return;
        float k = (t - b.start) / (float) (b.insert - b.start);
        Vec3 p = starAt(c, k);
        for (int i = 0; i < 2; i++) {
            Ember.drift(p.add((rnd.nextDouble() - 0.5) * 0.2, (rnd.nextDouble() - 0.5) * 0.2, (rnd.nextDouble() - 0.5) * 0.2), new Vec3(0, 0.01, 0), "minecraft:generic_" + rnd.nextInt(8), 16, 0.06F + 0.05F * k, 0xCFEFFF, 0.9F);
        }
        if ((t - b.start) % 8 == 0) flat("minecraft:block.amethyst_block.chime", 0.6F + 0.5F * k, 1.0F + 1.0F * k);
        if (t == b.start) flat("minecraft:block.beacon.activate", 0.5F, 1.7F);
    }

    /** From your hand to the socket, in an arc. */
    private Vec3 starAt(SceneCtx c, float k) {
        var me = Minecraft.getInstance().player;
        Vec3 hand = me != null ? me.getEyePosition().add(me.getLookAngle().scale(0.5)).add(0, -0.45, 0) : at(c, 5, 0, 1.4);
        double e = smooth(k);
        return hand.lerp(seat(c), e).add(0, Math.sin(Math.PI * e) * 0.9, 0);
    }

    /** The star seats: the clang, the flash, the first light and the first steam. */
    private void seated(SceneCtx c, int t, RandomSource rnd, Vec3 seat, Vec3[] vents, Vec3 ctr, double h) {
        if (t == b.insert) {
            CineFx.flash(0xE8F6FF, 0.55F, 0.07F);
            CineFx.shake(c.anchor, 60, 0.9F, 18);
            flat("minecraft:block.anvil.land", 1.2F, 0.5F);
            flat("minecraft:block.piston.extend", 1.4F, 0.6F);
            flat("minecraft:block.beacon.power_select", 1.2F, 0.8F);
            flat("cataclysm:harbinger_stun", 1.0F, 0.7F);
            sparks(seat, 40, 0.6, rnd);
            for (int i = 0; i < 4; i++) steam(vents[i], c.front.scale(0.3).add(0, 1, 0).normalize(), 6, 0.1, rnd);
        }
        if (t > b.insert && t < b.insert + 40) {
            // light running out of the socket along the plating: sparks crawling away from it
            float k = (t - b.insert) / 40F;
            Vec3 out = seat.add(c.right.scale((rnd.nextDouble() - 0.5) * 3.2 * k)).add(0, (rnd.nextDouble() - 0.5) * 3 * k, 0);
            sparks(out, 2, 0.3, rnd);
            if (t % 5 == 0) Ember.drift(seat, Vec3.ZERO, "minecraft:generic_" + rnd.nextInt(8), 8, 0.5F * (1 - k), 0xCFEFFF, 0.5F);
        }
        if (t >= b.insert + 10 && t < b.scan && (t - b.insert - 10) % 17 == 0) {
            int i = rnd.nextInt(vents.length);
            steam(vents[i], vents[i].subtract(ctr).normalize().add(0, 0.8, 0).normalize(), 5, 0.12, rnd);
            sfx("minecraft:block.fire.extinguish", vents[i], 1.5F, 1.3F + rnd.nextFloat() * 0.3F);
            if (rnd.nextBoolean()) sfx("minecraft:block.piston.contract", vents[i], 1.3F, 0.7F);
        }
        if (t >= b.insert && t < b.scan && t % 11 == 5) sfx("minecraft:entity.iron_golem.hurt", ctr, 1.0F, 0.4F + rnd.nextFloat() * 0.3F);
    }

    /** Its view of you: the scan, the lock, the order, and the order fighting the old one. */
    private void scanning(SceneCtx c, int t, RandomSource rnd, Vec3 seat) {
        if (skip > 0 || t < b.scan || t >= b.surge) return;
        var me = Minecraft.getInstance().player;
        Vec3 voice = me != null ? me.position() : seat;
        if (t == b.scan) {
            flat("minecraft:block.beacon.activate", 1.0F, 1.6F);
            flat("minecraft:entity.warden.sonic_charge", 0.6F, 1.6F);
            CineSound.line(Boot.BANK, "scan", voice, NAME, STEEL);
        }
        if (t < b.lock && (t - b.scan) % 5 == 0) flat("minecraft:block.note_block.bit", 0.7F, 0.8F + 1.2F * (t - b.scan) / (float) (b.lock - b.scan));
        if (t == b.lock) {
            CineFx.flash(0xFF2A2A, 0.35F, 0.12F);
            flat("minecraft:block.note_block.bell", 1.4F, 0.55F);
            flat("minecraft:entity.iron_golem.hurt", 1.0F, 0.4F);
            CineSound.line(Boot.BANK, "threat", voice, NAME, RED);
        }
        if (t >= b.lock && t < b.annihilate && (t - b.lock) % 7 == 0) flat("minecraft:block.note_block.bell", 0.8F, 0.55F);
        if (t == b.annihilate) {
            CineFx.flash(0xFFFFFF, 0.6F, 0.1F);
            CineFx.shake(c.anchor, 60, 0.7F, 14);
            flat("minecraft:entity.warden.sonic_boom", 1.0F, 0.6F);
            flat("cataclysm:harbinger_charge_prepare", 1.2F, 0.5F);
            CineSound.line(Boot.BANK, "annihilate", voice, NAME, CRIMSON);
        }
        if (t >= b.annihilate && t < b.glitch && t % 4 == 0) flat("minecraft:block.note_block.bass", 1.0F, 0.5F);
        if (t == b.glitch) CineSound.line(Boot.BANK, "glitch", voice, NAME, CRIMSON);
        if (t >= b.glitch) {
            float k = Mth.clamp((t - b.glitch) / (float) (b.surge - b.glitch), 0F, 1F);
            // its readout tearing: static, random blips, white-outs
            if (t % 2 == 0) flat("minecraft:block.note_block.bit", 0.45F + 0.3F * k, 0.4F + 1.6F * rnd.nextFloat());
            if (rnd.nextFloat() < 0.12F + 0.25F * k) CineFx.flash(rnd.nextBoolean() ? 0xFFFFFF : 0xFF2A2A, 0.18F + 0.25F * k, 0.25F);
            if (t % 3 == 0) CineFx.shake(c.anchor, 60, 0.25F + 0.7F * k, 4);
            if (t % 9 == 0) flat("minecraft:entity.guardian.attack", 0.4F, 0.4F + 0.5F * rnd.nextFloat());
        }
        CineFx.tint(0xFF1010, 0.06F + (t >= b.lock ? 0.07F : 0F));
    }

    /** The stability climbing and the machine straining against itself. */
    private void surge(SceneCtx c, int t, RandomSource rnd, Vec3[] vents, Vec3 ctr, double h) {
        if (t < b.surge || t >= b.power) return;
        float k = (t - b.surge) / (float) (b.power - b.surge);
        if (t == b.surge) {
            flat("cataclysm:harbinger_charge_prepare", 1.0F, 0.6F);
            flat("minecraft:entity.wither.ambient", 0.8F, 0.4F);
        }
        if (t % 3 == 0) CineFx.shake(c.anchor, 60, 0.15F + 0.5F * k, 5);
        int n = 1 + (int) (3 * k);
        for (int i = 0; i < n; i++) {
            int v = rnd.nextInt(vents.length);
            if (t % 2 == 0) steam(vents[v], vents[v].subtract(ctr).normalize().add(0, 0.7, 0).normalize(), 3, 0.2, rnd);
        }
        if (t % 4 == 0) sparks(ctr.add((rnd.nextDouble() - 0.5) * 2.4, (rnd.nextDouble() - 0.5) * h * 0.8, (rnd.nextDouble() - 0.5) * 2.4), 6, 0.5, rnd);
        // the alarm: red through the dark, faster as it climbs
        float pulse = 0.5F + 0.5F * Mth.sin(t * (0.25F + 0.5F * k));
        CineFx.tint(0xFF2010, 0.04F + 0.12F * pulse * k);
        if (t % Math.max(5, 16 - (int) (10 * k)) == 0) flat("minecraft:block.note_block.bit", 0.5F, 0.5F + 0.5F * k);
        if (t % 9 == 0) sfx("minecraft:block.piston.extend", vents[rnd.nextInt(vents.length)], 1.4F, 0.5F + 0.3F * rnd.nextFloat());
        if (t == b.power - 18) flat("cataclysm:harbinger_prepare", 1.2F, 0.7F);
    }

    /** The order to stand, and the machine standing. */
    private void power(SceneCtx c, int t, RandomSource rnd, Vec3 seat, Vec3[] vents, Vec3 ctr, double h) {
        Vec3 floor = base(c).add(0, 0.15, 0);
        if (t == b.power) {
            CineFx.flash(0xE8F6FF, 0.95F, 0.045F);
            CineFx.shake(c.anchor, 70, 1.5F, 40);
            flat("cataclysm:harbinger_mode_change", 1.4F, 0.7F);
            flat("minecraft:entity.generic.explode", 1.2F, 0.5F);
            flat("minecraft:block.beacon.activate", 1.2F, 0.6F);
            for (Vec3 v : vents) steam(v, v.subtract(ctr).normalize().add(0, 0.8, 0).normalize(), 14, 0.3, rnd);
            sparks(seat, 60, 1.2, rnd);
            emPulse(ctr);
        }
        if (t > b.power && t < b.up && t % 4 == 0) {
            int v = rnd.nextInt(vents.length);
            steam(vents[v], new Vec3(0, 1, 0), 6, 0.18, rnd);
            if (t % 8 == 0) sfx("minecraft:block.piston.extend", vents[v], 1.6F, 0.5F);
        }
        if (t == b.power + 18) sfx("cataclysm:harbinger_idle", ctr, 3F, 0.8F);
        if (t == b.power + 14 || t == b.power + 26) emPulse(ctr);
        if (t == b.up) {
            emPulse(floor.add(0, 0.6, 0));
            CineFx.shake(c.anchor, 70, 0.8F, 20);
            sfx("minecraft:block.anvil.land", floor, 2F, 0.4F);
            sfx("minecraft:entity.iron_golem.step", floor, 3F, 0.4F);
            steam(floor.add(c.right.scale(2)), new Vec3(0, 0.4, 0), 12, 0.3, rnd);
            steam(floor.add(c.right.scale(-2)), new Vec3(0, 0.4, 0), 12, 0.3, rnd);
        }
        if (t == b.title) {
            CineHud.title(new CineHud.Title(Component.translatable("cine.groidcinematics.harbinger.title"),
                    Component.translatable("cine.groidcinematics.harbinger.sub"), 0xE8F4FF, 0x6FB8FF, 14, 58, 24, 3.6F));
            flat("minecraft:block.bell.resonate", 0.7F, 0.45F);
        }
    }

    // ------------------------------------------------------------------ the world: the star

    @Override
    public void render(SceneCtx c, PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, float partial) {
        if (skip > 0) return;
        float time = c.time(partial) + skip;
        beams(c, ps, buffers, cam, time);
        if (time < b.start || time > b.insert + 6) return;
        float k = Mth.clamp((time - b.start) / (float) (b.insert - b.start), 0F, 1F);
        Vec3 p = k >= 1F ? seat(c) : starAt(c, k);
        float fade = 1F - Mth.clamp((time - b.insert) / 6F, 0F, 1F);
        // the glow round it, brightening as it nears its socket
        var glowType = CineRenderTypes.additive(GLOW);
        VertexConsumer g = buffers.getBuffer(glowType);
        Draw.billboard(g, ps, cam, p, 0.5F + 0.8F * k, time * 0.05F, Draw.argb(0.5F * fade, 0.7F, 0.88F, 1F));
        Draw.billboard(g, ps, cam, p, 0.22F + 0.35F * k, -time * 0.08F, Draw.argb(0.85F * fade, 1F, 1F, 1F));
        buffers.endBatch(glowType);
        // the star itself: the item, turning
        ps.pushPose();
        ps.translate(p.x - cam.x, p.y - cam.y, p.z - cam.z);
        ps.mulPose(com.mojang.math.Axis.YP.rotationDegrees(time * 9F));
        float s = 0.9F + 0.5F * (1F - k);
        ps.scale(s, s, s);
        Minecraft.getInstance().getItemRenderer().renderStatic(new ItemStack(Items.NETHER_STAR), ItemDisplayContext.FIXED, 15728880, OverlayTexture.NO_OVERLAY, ps, buffers,
                Minecraft.getInstance().level, 0);
        ps.popPose();
        buffers.endBatch();
    }

    /** Three lasers from its heads to you and a plane of light sweeping your body, from the scan to the straining. */
    private void beams(SceneCtx c, PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, float time) {
        if (time < b.scan - 2 || time > b.surge) return;
        var me = Minecraft.getInstance().player;
        if (me == null) return;
        double w = w(c), h = h(c);
        float k = Mth.clamp((time - b.scan) / (float) (b.lock - b.scan), 0F, 1F);
        double sweep = k < 0.5F ? 1 - 2 * k : 2 * (k - 0.5F) * 0.55;
        if (time >= b.lock) sweep = 0.55 + 0.05 * Mth.sin(time * 0.9F);
        double ht = me.getBbHeight();
        Vec3 feet = me.position();
        Vec3 hit = feet.add(0, sweep * ht, 0);
        float alpha = Mth.clamp((time - b.scan + 2) / 6F, 0F, 1F) * (time > b.glitch ? (0.4F + 0.6F * ((int) (time * 1.3F) % 2)) : 1F);
        VertexConsumer vc = buffers.getBuffer(CineRenderTypes.glow());
        Vec3[] heads = {at(c, 0.55 * w, 0, 0.8 * h), at(c, 0.35 * w, 0.62 * w, 0.74 * h), at(c, 0.35 * w, -0.62 * w, 0.74 * h)};
        int core = Draw.argb(0.95F * alpha, 1F, 0.35F, 0.3F), edge = Draw.argb(0.0F, 1F, 0.1F, 0.1F);
        for (int i = 0; i < 3; i++) {
            if (i == 0 && time >= b.scan) continue;      // the middle head is the camera in the scan
            Draw.strip(vc, ps, cam, heads[i], hit, 0.07, core, edge);
        }
        // the sweep: a plane of light across your body at the height of the beams
        Vec3 side = c.right.scale(0.55 + 0.1 * Mth.sin(time * 0.7F));
        Vec3 depth = c.front.scale(0.45);
        int pl = Draw.argb(0.38F * alpha, 1F, 0.2F, 0.18F);
        Draw.quad(vc, ps, cam, hit.subtract(side).subtract(depth), hit.add(side).subtract(depth), hit.add(side).add(depth), hit.subtract(side).add(depth), pl, pl, pl, pl);
        int ring = Draw.argb(0.9F * alpha, 1F, 0.45F, 0.4F);
        Draw.strip(vc, ps, cam, hit.subtract(side).subtract(depth), hit.add(side).subtract(depth), 0.05, ring, ring);
        Draw.strip(vc, ps, cam, hit.add(side).subtract(depth), hit.add(side).add(depth), 0.05, ring, ring);
        Draw.strip(vc, ps, cam, hit.add(side).add(depth), hit.subtract(side).add(depth), 0.05, ring, ring);
        Draw.strip(vc, ps, cam, hit.subtract(side).add(depth), hit.subtract(side).subtract(depth), 0.05, ring, ring);
        buffers.endBatch(CineRenderTypes.glow());
    }

    // ------------------------------------------------------------------ the console

    private static final String[][] LOG = {
            {"0", "> UNIT ................. PROTOTYPE 01"},
            {"11", "> PATTERN .............. WITHER"},
            {"22", "> STABILITY ............ @"},
            {"34", "> INSTRUCTION: HOLD"},
            {"44", "> INSTRUCTION: HOLD"},
            {"54", "> AWAITING FURTHER INSTRUCTION"},
    };

    @Override
    public void hud(SceneCtx c, GuiGraphics g, int w, int h, float partial) {
        float time = c.time(partial) + skip;
        if (skip > 0) return;
        if (time >= b.scan && time < b.surge) {
            pov(c, g, w, h, time);
            return;
        }
        console(c, g, w, h, time);
    }

    // ---- the console (before the scan, and failing after it)

    private void console(SceneCtx c, GuiGraphics g, int w, int h, float time) {
        boolean after = time >= b.surge;
        if (time < b.log || time >= b.scan && !after || time > b.power + 26) return;
        var font = Minecraft.getInstance().font;
        float age = after ? 999 : time - b.log;
        // the console failing over: it flickers from the surge on, and goes out as the machine stands
        float fail = Mth.clamp((time - b.surge) / (float) (b.power - b.surge), 0F, 1F);
        float out = 1F - Mth.clamp((time - b.power) / 20F, 0F, 1F);
        float flick = fail > 0 && (int) (time * 1.7F) % 5 == 0 ? 0.35F : 1F;
        int y = (int) (h * 0.2F), x = 28;
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().scale(1.15F, 1.15F, 1F);
        int i = 0;
        for (String[] line : LOG) {
            float at = Float.parseFloat(line[0]);
            if (age < at) continue;
            String text = line[1];
            if (text.contains("@")) {
                // the stability reading: 3%, and then it climbs
                String reading = fail <= 0.02F ? "3%" : fail < 0.99F ? Math.min(99, 3 + (int) (fail * fail * 96)) + "%" : "ERROR";
                text = text.replace("@", reading);
            }
            if (text.contains("HOLD") && fail > 0.55F && i >= 3) {
                // the instruction eaten by the failing line
                text = text.replace("HOLD", fail > 0.8F ? "H#L-" : "HO#D");
            }
            int shown = Math.min(text.length(), (int) ((age - at) * 1.6F) + 1);
            boolean last = i == LOG.length - 1;
            int col = text.contains("STABILITY") && fail > 0.3F ? mix(AMBER, RED, fail) : last ? STEEL : AMBER;
            int a = (int) (255 * Mth.clamp(flick * out, 0F, 1F));
            if (a > 8) g.drawString(font, text.substring(0, shown), 0, i * 11, (a << 24) | col, true);
            if (last && shown >= text.length() && (int) (time / 6) % 2 == 0 && a > 8) g.drawString(font, "_", font.width(text) + 3, i * 11, (a << 24) | STEEL, true);
            i++;
        }
        g.pose().popPose();
    }

    // ---- its own view of you

    private static final String RUNES = "abcdefghijklmnopqrstuvwxyz";

    /** Text in the enchanting table's alphabet (vanilla's {@code alt} font). */
    private static Component runic(String text) {
        return Component.literal(text).withStyle(net.minecraft.network.chat.Style.EMPTY.withFont(ALT));
    }

    private static String gibberish(java.util.Random r, int n) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) sb.append(RUNES.charAt(r.nextInt(RUNES.length())));
        return sb.toString();
    }

    /** Text with a chromatic split (red one way, cyan the other) under it, centred on {@code cx}. */
    private static void bigText(GuiGraphics g, Component text, int cx, int y, float scale, int rgb, int a, int split) {
        var font = Minecraft.getInstance().font;
        int tw = font.width(text);
        g.pose().pushPose();
        g.pose().translate(cx, y, 0);
        g.pose().scale(scale, scale, 1F);
        int x = -tw / 2;
        if (split != 0) {
            g.drawString(font, text, x - split, 0, ((a * 6 / 10) << 24) | 0xFF2020, false);
            g.drawString(font, text, x + split, 0, ((a * 6 / 10) << 24) | 0x20FFFF, false);
        }
        g.drawString(font, text, x, 0, (a << 24) | rgb, false);
        g.pose().popPose();
    }

    private void pov(SceneCtx c, GuiGraphics g, int w, int h, float time) {
        var font = Minecraft.getInstance().font;
        java.util.Random r = new java.util.Random(c.seed ^ ((long) (time * 0.5F) * 0x9E3779B97F4A7C15L));
        float tScan = time - b.scan;
        float lockK = Mth.clamp((time - b.lock) / 14F, 0F, 1F);
        float glitchK = Mth.clamp((time - b.glitch) / 50F, 0F, 1F);
        boolean broken = time >= b.glitch;
        // the whole picture stutters once it breaks
        float alpha = broken && r.nextFloat() < 0.15F * glitchK + 0.05F ? 0.35F : 1F;
        int A = (int) (255 * alpha);
        // red cast, scanlines, a darkened frame
        g.fill(0, 0, w, h, ((int) (36 + 30 * glitchK) << 24) | 0x300000);
        for (int y = 0; y < h; y += 4) g.fill(0, y, w, y + 1, 0x34000000);
        g.fillGradient(0, 0, w, h / 6, 0x90000000, 0x00000000);
        g.fillGradient(0, h - h / 6, w, h, 0x00000000, 0x90000000);
        int cx = w / 2, cy = h / 2;
        // the reticle: four corner brackets closing on you, a cross of ticks
        float close = time < b.lock ? 1F : 1F - 0.62F * lockK;
        int half = (int) (h * 0.30F * close);
        int arm = Math.max(14, half / 3);
        int rc = (A << 24) | (time >= b.lock ? CRIMSON : STEEL);
        for (int sx = -1; sx <= 1; sx += 2) {
            for (int sy = -1; sy <= 1; sy += 2) {
                int x0 = cx + sx * half, y0 = cy + sy * half;
                g.fill(Math.min(x0, x0 - sx * arm), Math.min(y0, y0 - 2 * sy) , Math.max(x0, x0 - sx * arm), Math.max(y0, y0 - 2 * sy) + 2, rc);
                g.fill(Math.min(x0, x0 - 2 * sx), Math.min(y0, y0 - sy * arm), Math.max(x0, x0 - 2 * sx) + 2, Math.max(y0, y0 - sy * arm), rc);
            }
        }
        g.fill(cx - 12, cy - 1, cx - 4, cy + 1, rc);
        g.fill(cx + 4, cy - 1, cx + 12, cy + 1, rc);
        g.fill(cx - 1, cy - 12, cx + 1, cy - 4, rc);
        g.fill(cx - 1, cy + 4, cx + 1, cy + 12, rc);
        // the left margin: its thoughts in the runic alphabet, scrolling
        g.pose().pushPose();
        g.pose().translate(24, h * 0.22F, 0);
        g.pose().scale(1.0F, 1.0F, 1F);
        for (int i = 0; i < 9; i++) {
            java.util.Random lr = new java.util.Random(c.seed + i * 977L + (long) (time / (4 + i % 3)));
            g.drawString(font, runic(gibberish(lr, 10 + lr.nextInt(8))), 0, i * 11, ((int) (A * 0.55F) << 24) | CRIMSON, false);
        }
        g.pose().popPose();
        // the right margin: what it makes of you, typed out (and going wrong)
        String[] read = {"SUBJECT ........ HUMAN ?", "HEIGHT .......... 1.8 M", "ARMED ............ YES", "PATTERN MATCH ... WITHER 0%", "LIVING ........... ???", "THREAT LEVEL ..... " + (time < b.lock ? "?" : time < b.glitch ? "MAXIMUM" : "#GIB#")};
        g.pose().pushPose();
        g.pose().translate(w - 24, h * 0.22F, 0);
        for (int i = 0; i < read.length; i++) {
            float at = i * 12;
            if (tScan < at) continue;
            String text = read[i].substring(0, Math.min(read[i].length(), (int) ((tScan - at) * 1.5F) + 1));
            boolean bad = i == read.length - 1 && time >= b.lock;
            if (text.contains("#GIB#")) text = text.replace("#GIB#", gibberish(r, 6));
            Component line = broken && i >= 3 && r.nextFloat() < glitchK || text.contains("THREAT LEVEL") && broken ? runic(text) : Component.literal(text);
            g.drawString(font, line, -font.width(line), i * 11, ((int) (A * 0.9F) << 24) | (bad ? CRIMSON : STEEL), true);
        }
        g.pose().popPose();
        // the scan's progress
        if (time < b.lock) {
            int bw = (int) (w * 0.34F), bx = cx - bw / 2, by = (int) (h * 0.84F);
            float k = tScan / (float) (b.lock - b.scan);
            g.fill(bx, by, bx + bw, by + 4, ((int) (A * 0.35F) << 24) | STEEL);
            g.fill(bx, by, bx + (int) (bw * k), by + 4, (A << 24) | STEEL);
            g.drawCenteredString(font, "SCANNING  " + (int) (k * 100) + "%", cx, by - 12, (A << 24) | STEEL);
        }
        int big = (int) (h * 0.80F);
        // the word
        if (time >= b.lock && time < b.annihilate) {
            float f = (time - b.lock) % 6 < 3 ? 1F : 0.65F;
            bigText(g, Component.literal("THREAT").withStyle(net.minecraft.ChatFormatting.BOLD), cx, big - 6, 5.0F, CRIMSON, (int) (A * f), 0);
        } else if (time >= b.annihilate && time < b.glitch) {
            float k = (time - b.annihilate) / (float) (b.glitch - b.annihilate);
            int shake = (int) (3 + 6 * k);
            bigText(g, Component.literal("ANNIHILATE").withStyle(net.minecraft.ChatFormatting.BOLD), cx + r.nextInt(shake * 2 + 1) - shake, big - 6 + r.nextInt(shake + 1), 5.0F + 1.5F * k, 0xFFFFFF, A, 2 + (int) (6 * k));
            bigText(g, Component.literal("THREAT").withStyle(net.minecraft.ChatFormatting.BOLD), cx, (int) (h * 0.12F), 2.2F, CRIMSON, (int) (A * 0.8F), 0);
        } else if (broken) {
            // "THREAT ANNIHILATE", torn apart letter by letter into runes, with the old order breaking through
            String base = "THREAT ANNIHILATE";
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < base.length(); i++) sb.append(r.nextFloat() < glitchK * 0.9F && base.charAt(i) != ' ' ? RUNES.charAt(r.nextInt(RUNES.length())) : base.charAt(i));
            boolean hold = r.nextFloat() < 0.18F + 0.1F * glitchK;
            if (hold) {
                // the instruction the Builders gave it, over everything: HOLD, clean and white, for two ticks
                bigText(g, Component.literal("HOLD").withStyle(net.minecraft.ChatFormatting.BOLD), cx + r.nextInt(7) - 3, big - 10, 7.0F, 0xFFFFFF, 255, 5);
            } else {
                Component word = r.nextFloat() < 0.55F ? runic(sb.toString()) : Component.literal(sb.toString());
                bigText(g, word, cx + r.nextInt(15) - 7, big - 6 + r.nextInt(9) - 4, 4.4F, r.nextBoolean() ? CRIMSON : 0xFFFFFF, A, 3 + (int) (7 * glitchK));
            }
            // the runic line streaming across the bottom: P I U A N S P F U H M P O U A E H P F O U H P O U H
            String stream = gibberish(r, 26);
            bigText(g, runic(stream), cx - (int) (glitchK * 40) + r.nextInt(9) - 4, (int) (h * 0.90F), 2.6F, CRIMSON, (int) (A * 0.9F), 2);
            // the picture tearing: bars of colour sliding across it
            int bars = 2 + (int) (14 * glitchK);
            for (int i = 0; i < bars; i++) {
                int by = r.nextInt(h), bh = 2 + r.nextInt(2 + (int) (26 * glitchK)), bx = r.nextInt(w / 2), bw = w / 4 + r.nextInt(w / 2);
                int col = switch (r.nextInt(4)) { case 0 -> 0x40FF2020; case 1 -> 0x4020FFFF; case 2 -> 0x30FFFFFF; default -> 0x60000000; };
                g.fill(bx, by, Math.min(w, bx + bw), by + bh, col);
            }
            // and the console's old line, the one thing it was ever told
            if (r.nextFloat() < 0.5F) g.drawString(font, "INSTRUCTION: HOLD", 28 + r.nextInt(40), (int) (h * 0.62F) + r.nextInt(12), ((int) (A * 0.8F) << 24) | AMBER, true);
        }
    }

    private static int mix(int a, int b, float k) {
        int r = (int) Mth.lerp(k, a >> 16 & 255, b >> 16 & 255), gr = (int) Mth.lerp(k, a >> 8 & 255, b >> 8 & 255), bl = (int) Mth.lerp(k, a & 255, b & 255);
        return r << 16 | gr << 8 | bl;
    }

    // ------------------------------------------------------------------ the world

    @Override
    public @Nullable Fog fog(SceneCtx c, float partial) {
        float time = c.time(partial) + skip;
        float dark = 0.45F * (1F - smoothF((time - b.insert) / 60F)) * (1F - smoothF((time - b.power) / 20F));
        float steam = 0.16F * smoothF((time - b.insert) / 80F) * (1F - smoothF((time - b.power - 6) / 30F));
        float k = Math.max(dark, steam);
        if (k <= 0.01F) return null;
        // the factory's dark first; then its own steam, pale and close
        return dark >= steam ? new Fog(k, 40, 0.05F, 0.06F, 0.08F) : new Fog(k, 34, 0.55F, 0.6F, 0.64F);
    }

    @Override
    public void end(SceneCtx c) {
        CineFx.vignette(0);
    }

    private static boolean near(int t, int at) {
        return t == at;
    }

    private static double smooth(double k) {
        k = Mth.clamp(k, 0, 1);
        return k * k * (3 - 2 * k);
    }

    private static float smoothF(float k) {
        return (float) smooth(k);
    }
}
