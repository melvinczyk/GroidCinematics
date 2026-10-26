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
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * The Realm Warden: <b>the Forgotten Construct</b>. See {@link RealmBeats}. A Builder guardian gone wrong, knelt in the dark of a
 * factory nobody has worked in for ages. Nothing is said: its machine sounds and its console. The light is the hall's floodlights,
 * drawn; the electricity is {@link RealmFxClient}'s (the mods' own lightning art); its body and its waking are its own. The power
 * that wakes it comes up out of the ground ({@link RealmArt}): Cataclysm's soul strike sigil turning under it and Legendary
 * Monsters' rune ring round it, Travel Optics' coral bolts erupting at the conduits' ends, Block Factory's soul shockwave domes,
 * Alex's Caves' beam as a column of power pouring up into it, motes rising off the floor.
 */
public final class RealmScript implements CineScript {
    private static final String ART = "eeeabsmobs";
    private static final ResourceLocation RING = new ResourceLocation(ART, "textures/particle/big_ring.png"),
            BURST = new ResourceLocation(ART, "textures/particle/crit_ring_1.png"), STAR = new ResourceLocation(ART, "textures/particle/cross_flash.png"),
            GLOW = new ResourceLocation(ART, "textures/particle/glow.png");
    private static final ResourceLocation ALT = new ResourceLocation("minecraft", "alt");
    private static final int CYAN = 0x85F0FF, PALE = 0xE0FAFF, LAMP = 0xFFE2A8, RED = 0xFF4A3A, FLAME = 0xFFC060, EMBER = 0xFF7A20;
    private static final double R = 10.0;
    /** The hall's floodlights: forward, right, height. The last hangs over it. */
    private static final double[][] LAMPS = {{19, 4, 10}, {19, -4, 10}, {13, 4, 10}, {13, -4, 10}, {7, 4, 10}, {7, -4, 10}, {0.5, 0, 11}};

    // machine sounds: its own mod's, Cataclysm's Prowler, Watcher and Harbinger, Alex's Caves' mine guardian scan; a missing mod is silent
    private static final String LOCK = ART + ":infrared_ray.target_lock", BOOT = ART + ":entity.relicron.active", WAKE = ART + ":entity.relic_annihilator.active",
            WHINE = ART + ":entity.nameless_guardian.accumulating", SERVO = ART + ":entity.nameless_guardian.creak", PULSE = ART + ":entity.relic_observer.electric_pulse",
            ZAP = ART + ":entity.relic_observer.attack", SCAN = "alexscaves:mine_guardian_scan", HUM = "cataclysm:prowler_idle", CLANK = "cataclysm:robot_hurt",
            SPOOL = "cataclysm:prowler_saw_spin_attack", BEAM = "cataclysm:harbinger_deathlaser_prepare";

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

    /** Its head, knelt (bent forward over its knees): where it looks out from in the scan. */
    private Vec3 head() {
        return pt(1.7, 0, 2.3);
    }

    /** The mouth of the booster on its back: knelt, it points up and back over its shoulders. */
    private Vec3 booster() {
        return pt(0.35, 0, 2.95);
    }

    private Vec3 body() {
        return base.add(0, 1.6, 0).add(front.scale(0.5));
    }

    /** When floodlight {@code i} comes on (the aisle in pairs, farthest first, then the one over it). */
    private int lampOn(int i) {
        return i == LAMPS.length - 1 ? w.lamps + 52 : w.lamps + (i / 2) * 16;
    }

    /** When floodlight {@code i} blows (the aisle's nearest pair at the fists, the rest at the slam; the one over it stays). */
    private int lampOff(int i) {
        if (i == 4) return w.fistL;
        if (i == 5) return w.fistR;
        if (i < 4) return w.fists;
        return Integer.MAX_VALUE;
    }

    // ------------------------------------------------------------------ camera

    @Override
    public @Nullable Shot shot(SceneCtx c) {
        track(c);
        int t = c.t();
        if (t < w.lamps) {
            // the dark hall: down the aisle at floor height, creeping toward a shape under one dead light
            double k = ramp(t, 0, w.lamps);
            return new Shot(pt(26 - 5 * k, 0.6, 1.2), base.add(0, 1.5, 0), 46, t <= 0);
        }
        if (t < w.console) {
            // the floodlights coming on overhead: looking up the aisle, then down to it
            double k = ramp(t, w.lamps, w.console);
            Vec3 eye = pt(22 - 6 * k, 1.5 - 0.5 * k, 2.2 + 1.5 * k);
            Vec3 look = pt(10 - 9 * k, 0, 7 - 5.5 * k);
            return new Shot(eye, look, 58 - 8 * (float) k, t == w.lamps);
        }
        if (t < w.arcs) {
            // straight down on the conduits crawling in, the console over the picture
            double k = ramp(t, w.console, w.arcs);
            return new Shot(base.add(side.scale(2.5)).add(front.scale(1.5)).add(0, 13 - 3 * k, 0), base.add(front.scale(0.6)), 66, (float) (k * 24), t == w.console, true);
        }
        if (t < w.booster) {
            // on the floor among the arcs, swinging round it
            double k = ramp(t, w.arcs, w.booster);
            double ang = Math.toRadians(48 - 70 * k);
            Vec3 dir = front.scale(Math.cos(ang)).add(side.scale(Math.sin(ang)));
            return new Shot(base.add(dir.scale(10 - 2 * k)).add(0, 0.5, 0), body().add(0, 0.4 * k, 0), 54, t == w.arcs);
        }
        if (t < w.scan) {
            // behind it and above, on the booster as it coughs and catches
            double k = ramp(t, w.booster, w.scan);
            Vec3 eye = pt(-6.5 + 1.5 * k, 3.5 - 1 * k, 4.6 + 0.3 * k);
            double ign = Math.max(0, 1 - Math.abs(t - (w.booster + 22)) / 10.0);
            RandomSource rs = RandomSource.create(t * 23L);
            eye = eye.add((rs.nextFloat() - 0.5) * 0.3 * ign, (rs.nextFloat() - 0.5) * 0.3 * ign, 0);
            return new Shot(eye, booster(), 50 - 6 * (float) k, t == w.booster);
        }
        if (t < w.release) return pov(c, t);
        if (t < w.fistL - 6) {
            // it rises in its own activation: low and wide, drawn back
            double k = ramp(t, w.release, w.fistL - 6);
            return new Shot(pt(11 + 3 * k, 2.5 - 4.5 * k, 0.4 + 1.2 * k), base.add(0, 1.8 + 1.0 * k, 0), 54 + 6 * (float) k, t == w.release);
        }
        if (t < w.fists + 4) {
            // the fists on the floor, the camera thrown by each, the lights blowing over it
            double k = ramp(t, w.fistL - 6, w.fists + 4);
            Vec3 eye = pt(11 - 1.5 * k, 7.5 - 2 * k, 1.1);
            double hit = Math.max(0, 1 - Math.min(Math.abs(t - w.fistL), Math.min(Math.abs(t - w.fistR), Math.abs(t - w.fists))) / 7.0);
            RandomSource rs = RandomSource.create(t * 13L);
            eye = eye.add((rs.nextFloat() - 0.5) * 0.5 * hit, (rs.nextFloat() - 0.5) * 0.5 * hit, 0);
            return new Shot(eye, base.add(0, height * 0.42, 0), 56 - 6 * (float) hit, t == w.fistL - 6);
        }
        // stood: low, looking up the length of it under the title, slowly round
        double k = ramp(t, w.fists + 4, w.end);
        double ang = Math.toRadians(-18 + 40 * k);
        Vec3 dir = front.scale(Math.cos(ang)).add(side.scale(Math.sin(ang)));
        return new Shot(base.add(dir.scale(8 + 3 * k)).add(0, 0.6 + 1.2 * k, 0), base.add(0, height * 0.65, 0), 62 + 2 * (float) k, t == w.fists + 4);
    }

    @Override
    public boolean showSelf(SceneCtx c) {
        int t = c.t();
        return t >= w.scan && t < w.release;
    }

    /** Inside its head: looking at you, sweeping down you, locking on. */
    private Shot pov(SceneCtx c, int t) {
        var me = Minecraft.getInstance().player;
        Vec3 eye = head();
        Vec3 target = me != null ? me.position().add(0, me.getBbHeight() * 0.55, 0) : pt(10, 0, 1);
        double ht = me != null ? me.getBbHeight() : 1.8;
        Vec3 look = target;
        // its eye zooms to frame you, however far off you stand
        float frame = (float) Math.toDegrees(2 * Math.atan(ht * 1.4 / Math.max(2, eye.distanceTo(target))));
        float fov;
        if (t < w.lock) {
            double k = (t - w.scan) / (double) (w.lock - w.scan);
            double sweep = k < 0.5 ? 1 - 2 * k : 2 * (k - 0.5) * 0.55;
            look = target.add(0, (sweep - 0.5) * ht * 0.9, 0).add(side.scale(Math.sin(k * 16) * 0.1));
            float zoom = (float) Mth.clamp((t - w.scan) / 10.0, 0, 1);
            fov = Mth.clamp(Mth.lerp(zoom, 70F, frame * 1.7F), 10F, 74F);
        } else {
            double k = Mth.clamp((t - w.lock) / (double) (w.release - w.lock), 0, 1);
            fov = Mth.clamp((float) Mth.lerp(k * k * (3 - 2 * k), frame * 1.5F, frame * 0.8F), 6F, 74F);
            RandomSource r = RandomSource.create(c.seed + t * 31L);
            double jolt = t >= w.intruder ? 0.05 : 0;
            look = target.add((r.nextDouble() - 0.5) * jolt, (r.nextDouble() - 0.5) * jolt, 0);
        }
        return new Shot(eye, look, fov, 0, t == w.scan).asFree();
    }

    // ------------------------------------------------------------------ cues

    @Override
    public void tick(SceneCtx c, int t) {
        track(c);
        RandomSource rnd = c.random(t);
        CineFx.vignette(0.55F);
        if (t == 0) CineFx.fade(0F, 0.04F);
        cues(t, rnd);
        motes(t, rnd);
    }

    /** How hard the power is coming up out of the ground: up from the conduits to the scan, and again as it rises. */
    private float power(float time) {
        float wake = ramp(time, w.lines, w.arcs) * (1F - ramp(time, w.scan - 8, w.scan));
        float rise = ramp(time, w.release, w.release + 10) * (1F - ramp(time, w.fists + 12, w.fists + 50));
        return Math.max(wake, rise);
    }

    /** Motes of power rising off the floor round it, thicker as it comes. */
    private void motes(int t, RandomSource rnd) {
        float k = power(t);
        if (k <= 0.02F) return;
        for (int i = 0; i < 1 + (int) (5 * k); i++) {
            double a = rnd.nextDouble() * Math.PI * 2, d = 1.5 + rnd.nextDouble() * 8;
            Vec3 at = base.add(Math.cos(a) * d, 0.1, Math.sin(a) * d);
            Ember.drift(at, new Vec3((base.x - at.x) * 0.006, 0.05 + rnd.nextFloat() * 0.09, (base.z - at.z) * 0.006), "minecraft:generic_" + rnd.nextInt(4),
                    30 + rnd.nextInt(20), 0.12F + rnd.nextFloat() * 0.1F, rnd.nextBoolean() ? CYAN : PALE, 0.9F);
        }
    }

    private static String snd(String id) {
        return ART + ":entity.realm_warden." + id;
    }

    private void cues(int t, RandomSource rnd) {
        // ---- the hall: a machine's hum somewhere in the walls, water dripping, chains
        if (t < w.release && t % 100 == 4) CineSound.flat(HUM, 0.35F, 0.55F);
        if (t < w.scan && t % 37 == 11) CineSound.at("minecraft:block.pointed_dripstone.drip_water", pt(4 + rnd.nextInt(14), (rnd.nextFloat() - 0.5) * 10, 0), 1.2F, 0.8F + rnd.nextFloat() * 0.3F);
        if (t < w.scan && t % 53 == 20) CineSound.at("minecraft:block.chain.step", pt(rnd.nextInt(20), (rnd.nextFloat() - 0.5) * 10, 9), 1.5F, 0.5F);
        // the one dead light over it, buzzing
        if (t < lampOn(LAMPS.length - 1) && t % 23 == 3) CineSound.at(ZAP, pt(0.5, 0, 11), 0.5F, 1.8F);
        // ---- the floodlights clank on
        for (int i = 0; i < LAMPS.length; i++) {
            if (t == lampOn(i)) {
                Vec3 at = pt(LAMPS[i][0], LAMPS[i][1], LAMPS[i][2]);
                CineSound.at("minecraft:block.iron_trapdoor.close", at, 2.5F, 0.5F);
                CineSound.at("minecraft:block.lever.click", at, 1.5F, 0.6F);
                if (i % 2 == 0 || i == LAMPS.length - 1) CineSound.at("minecraft:block.beacon.activate", at, 1.2F, 0.6F);
                CineFx.shake(base, 40, 0.05F, 4);
            }
        }
        // ---- the console wakes; the conduits light and crawl in
        if (t == w.console) {
            CineSound.flat(BOOT, 0.5F, 0.7F);
            CineSound.flat("minecraft:block.note_block.bit", 0.5F, 0.6F);
        }
        if (t > w.console && t < w.console + 70 && t % 9 == 0) CineSound.flat("minecraft:block.note_block.hat", 0.25F, 1.6F);
        for (int i = 0; i < 10; i++) {
            if (t == geyserAt(i)) {
                Vec3 at = ends()[i];
                CineSound.at(PULSE, at, 2.5F, 0.7F + rnd.nextFloat() * 0.3F);
                CineSound.at("minecraft:block.respawn_anchor.charge", at, 1.6F, 0.7F + rnd.nextFloat() * 0.2F);
                CineFx.shake(base, 30, 0.08F, 5);
            }
        }
        if (t > w.lines + 40 && t < w.scan - 8 && t % 20 == 0) CineSound.at("minecraft:block.beacon.ambient", base, 3F, 0.6F + 0.4F * ramp(t, w.lines, w.scan));
        if (t == w.arcs) {
            CineSound.at("minecraft:block.beacon.power_select", base, 3F, 0.5F);
            CineSound.at("minecraft:block.respawn_anchor.set_spawn", base, 3F, 0.6F);
        }
        if (t == w.lines) {
            CineSound.at(PULSE, base, 4F, 0.7F);
            CineSound.at(ART + ":entity.relic_earthshaker.electromagnetic", base, 4F, 0.6F);
            CineFx.shake(base, 40, 0.15F, 12);
        }
        // ---- arcs leap to it
        if (t >= w.arcs && t < w.scan && t % 6 == 0) {
            float k = ramp(t, w.arcs, w.scan);
            CineSound.at(ZAP, body(), 1.5F + k, 0.9F + rnd.nextFloat() * 0.4F);
            if (t % 18 == 0) CineSound.at(CLANK, body(), 1.5F, 0.6F + rnd.nextFloat() * 0.2F);
            CineFx.shake(base, 30, 0.04F + 0.1F * k, 4);
        }
        // ---- the booster: a motor spinning up, three coughs, then it catches
        int ign = w.booster + 22;
        if (t == w.booster) CineSound.at(SPOOL, booster(), 3F, 0.55F);
        if (t == w.booster || t == w.booster + 8 || t == w.booster + 15) {
            CineSound.at(snd("airflow"), booster(), 2F, 0.5F);
            CineSound.at("minecraft:block.fire.extinguish", booster(), 1F, 0.6F);
        }
        if (t == ign) {
            CineSound.at(snd("launch"), booster(), 4F, 0.8F);
            CineSound.at(ART + ":entity.relic_annihilator.launch", booster(), 3F, 0.7F);
            CineFx.shake(base, 40, 0.35F, 14);
            CineFx.flash(FLAME, 0.15F, 0.1F);
        }
        if (t > ign && t < w.scan && t % 8 == 0) CineSound.at(snd("airflow"), booster(), 2F, 0.8F);
        // ---- inside its head: the scan
        if (t == w.scan) {
            CineSound.flat(WAKE, 0.8F, 0.9F);
            CineSound.flat(SCAN, 0.9F, 1F);
            CineSound.flat(BEAM, 0.4F, 1.4F);
        }
        if (t > w.scan && t < w.lock && (t - w.scan) % 6 == 0) CineSound.flat("minecraft:block.note_block.bit", 0.5F, 0.8F + 1.0F * (t - w.scan) / (w.lock - w.scan));
        if (t == w.lock) CineSound.flat(LOCK, 1F, 0.9F);
        if (t == w.intruder) {
            CineSound.flat(LOCK, 1F, 0.6F);
            CineSound.flat(WHINE, 0.9F, 1.1F);
        }
        if (t > w.intruder && t < w.release && (t - w.intruder) % 8 == 0) CineSound.flat("minecraft:block.note_block.bit", 0.7F, 0.5F);
        // ---- it rises (its own activation under these); the lights blow out over it
        if (t == w.release) {
            CineFx.shake(base, 60, 0.6F, 30);
            CineFx.flash(PALE, 0.35F, 0.06F);
            CineSound.at(WAKE, base, 5F, 0.8F);
            CineSound.at(BOOT, base, 5F, 0.9F);
        }
        if (t == w.voice) CineSound.at(snd("voice1"), base.add(0, 3, 0), 8F, 1F);
        if (t == w.release + 8 || t == w.release + 32 || t == w.fistR + 8) CineSound.at(SERVO, base.add(0, 2, 0), 3F, 0.6F + rnd.nextFloat() * 0.15F);
        if (t == w.fistL || t == w.fistR) {
            CineFx.shake(base, 70, 0.8F, 18);
            CineFx.blur(3F);
            CineSound.at(snd("shake_ground"), fist(t == w.fistR), 6F, 0.9F);
            blowLamp(t == w.fistL ? 4 : 5);
        }
        if (t == w.fists) {
            CineFx.shake(base, 90, 1.2F, 40);
            CineFx.blur(6F);
            CineFx.flash(PALE, 0.6F, 0.05F);
            CineSound.at(snd("blast"), base, 10F, 0.8F);
            CineSound.at(snd("shock"), base, 10F, 0.9F);
            CineSound.flat("cataclysm:emp_activated", 0.9F, 0.8F);
            for (int i = 0; i < 4; i++) blowLamp(i);
        }
        if (t > w.fists && t < w.fists + 24 && t % 3 == 0) CineFx.blur(3F * (1F - (t - w.fists) / 24F));
        if (t == w.title) {
            CineHud.title(new CineHud.Title(Component.translatable("cine.groidcinematics.realm.wake"),
                    Component.translatable("cine.groidcinematics.realm.wake.sub"), PALE, CYAN, 18, 70, 30, 3.8F));
            CineSound.sting();
        }
    }

    private void blowLamp(int i) {
        Vec3 at = pt(LAMPS[i][0], LAMPS[i][1], LAMPS[i][2]);
        CineSound.at("minecraft:block.glass.break", at, 2.5F, 0.6F);
        CineSound.at(ZAP, at, 2F, 1.2F);
    }

    private Vec3 fist(boolean right) {
        return pt(1.9, right ? -1.5 : 1.5, 0.1);
    }

    // ------------------------------------------------------------------ the world

    @Override
    public void render(SceneCtx c, PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float partial) {
        track(c);
        float time = c.time(partial);
        lamps(pose, buffers, cam, time, c.seed);
        ground(pose, buffers, cam, time);
        conduits(pose, buffers, cam, time);
        arcs(pose, buffers, cam, time);
        flame(pose, buffers, cam, time);
        if (time >= w.scan && time < w.release) scanBeam(pose, buffers, cam, time);
        shock(pose, buffers, cam, fist(false), time - w.fistL, 0.8F, CYAN);
        shock(pose, buffers, cam, fist(true), time - w.fistR, 0.8F, CYAN);
        for (int i = 0; i < 4; i++) shock(pose, buffers, cam, base, time - (w.fists + i * 6), 1.4F, i == 0 ? PALE : CYAN);
        if (time >= w.fists - 2 && time < w.fists + 30) burst(pose, buffers, cam, time - w.fists);
        // a lamp blowing: a white flash and lightning down from it
        for (int i = 0; i < 6; i++) {
            float since = time - lampOff(i);
            if (since >= 0 && since < 8) {
                Vec3 at = pt(LAMPS[i][0], LAMPS[i][1], LAMPS[i][2]);
                flare(pose, buffers, cam, STAR, at, 3F * (1F - since / 8F), since * 0.3F, argb(1F - since / 8F, 0xFFFFFF));
                RealmFxClient.bolt(pose, buffers, cam, at, new Vec3(at.x, base.y + 0.1, at.z).add(front.scale((i % 3) - 1)), 0.1F, c.seed + i * 31L + (long) since, 1F - since / 8F, true);
            }
        }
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

    /** How bright floodlight {@code i} is: off, stuttering on, steady, blown. */
    private float lampLevel(int i, float time, long seed) {
        int on = lampOn(i);
        if (time >= lampOff(i)) return 0F;
        if (time < on) {
            // the one over it: a dead tube that sputters now and then in the dark
            if (i == LAMPS.length - 1) {
                RandomSource r = RandomSource.create(seed + (long) (time / 3) * 17);
                return r.nextFloat() < 0.12F ? 0.35F + r.nextFloat() * 0.3F : 0.04F;
            }
            return 0F;
        }
        float since = time - on;
        if (since < 10) {
            RandomSource r = RandomSource.create(seed + i * 991L + (long) since);
            return r.nextFloat() < 0.5F ? 1F : 0.15F;
        }
        return 0.92F + 0.08F * Mth.sin(time * 0.37F + i);
    }

    /** The hall's floodlights: a cone of dusty light from each fixture down to a pool on the floor. */
    private void lamps(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float time, long seed) {
        float fade = 1F - 0.7F * ramp(time, w.scan - 4, w.scan) * (1F - ramp(time, w.release - 2, w.release));
        for (int i = 0; i < LAMPS.length; i++) {
            float lv = lampLevel(i, time, seed) * fade;
            if (lv <= 0.01F) continue;
            Vec3 top = pt(LAMPS[i][0], LAMPS[i][1], LAMPS[i][2]);
            Vec3 floor = new Vec3(top.x, base.y + 0.04, top.z);
            double rad = i == LAMPS.length - 1 ? 3.6 : 3.0;
            VertexConsumer g = buffers.getBuffer(CineRenderTypes.glow());
            int topC = argb(0.26F * lv, LAMP), botC = argb(0F, LAMP);
            for (int k = 0; k < 4; k++) {
                double a = Math.PI * k / 4;
                Vec3 across = front.scale(Math.cos(a)).add(side.scale(Math.sin(a)));
                Draw.quad(g, pose, cam, top.add(across.scale(0.25)), top.subtract(across.scale(0.25)), floor.subtract(across.scale(rad)), floor.add(across.scale(rad)), topC, topC, botC, botC);
            }
            buffers.endBatch(CineRenderTypes.glow());
            decal(pose, buffers, cam, GLOW, floor, rad * 1.1, 0, argb(0.42F * lv, LAMP));
            // the fixture's glare only from below it
            if (cam.y < top.y - 0.5) {
                flare(pose, buffers, cam, GLOW, top, 1.6F, 0F, argb(0.8F * Math.min(1F, lv), LAMP));
                flare(pose, buffers, cam, STAR, top, 1.2F * lv, 0F, argb(0.6F * Math.min(1F, lv), 0xFFFFFF));
            }
        }
    }

    /** The conduits' outer ends (where the power erupts): the same draws as {@link #conduits}. */
    private Vec3[] ends() {
        RandomSource r = RandomSource.create(7171);
        Vec3[] out = new Vec3[10];
        for (int i = 0; i < 10; i++) {
            double a0 = Math.PI * 2 * i / 10 + r.nextDouble() * 0.25;
            out[i] = base.add(Math.cos(a0) * R, 0, Math.sin(a0) * R);
            for (int k = 0; k < 3; k++) r.nextDouble();
        }
        return out;
    }

    /** When the power erupts at conduit {@code i}'s end: round the ring, one after another. */
    private int geyserAt(int i) {
        return w.lines + 6 + ((i * 7) % 10) * 4;
    }

    /**
     * The power out of the ground: the soul strike sigil turning under it, the rune ring round it, the coral bolts erupting at the
     * conduits' ends and pumping, a column of power pouring up into it, domes of light where it bursts out; dark for the scan, then
     * all of it again, harder, as it rises.
     */
    private void ground(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float time) {
        float k = power(time);
        float rise = ramp(time, w.release, w.release + 10) * (1F - ramp(time, w.fists + 12, w.fists + 50));
        if (k <= 0.01F) return;
        Vec3 floor = base.add(0, 0.05, 0);
        float beat = 0.8F + 0.2F * Mth.sin(time * (0.25F + 0.35F * k));
        RealmArt.sigil(pose, buffers, cam, floor, 5.2 + 1.2 * rise, time * 0.012, 0.9F * k * beat, false);
        RealmArt.decal(pose, buffers, cam, RealmArt.E_GLOW, floor.add(0, 0.01, 0), 6.5, 0, argb(0.25F * k, CYAN));
        RealmArt.decal(pose, buffers, cam, RealmArt.have(RealmArt.RUNES, RealmArt.E_RING), floor.add(0, 0.02, 0), R + 0.8, -time * 0.006,
                argb(0.75F * ramp(time, w.lines + 10, w.lines + 40) * k, 0xFFFFFF));
        Vec3[] ends = ends();
        for (int i = 0; i < ends.length; i++) {
            float since = time - geyserAt(i);
            if (since < 0 && rise <= 0) continue;
            float up = since < 0 ? 0F : Math.min(1F, since / 4F);
            double h = (2.4 + 1.2 * Mth.sin(time * 0.21F + i)) * Math.max(up, rise) * (1 + 0.6 * rise);
            RealmArt.geyser(pose, buffers, cam, ends[i], h, k, time, i * 31L, false);
            if (since >= 0 && since < 12) RealmArt.dome(pose, buffers, cam, ends[i], 1.0 + since * 0.18, argb(0.5F * (1F - since / 12F), PALE));
        }
        // the column of power pouring up into it, from the arcs on
        float col = Math.max(ramp(time, w.arcs, w.booster) * (1F - ramp(time, w.scan - 8, w.scan)), rise);
        if (col > 0.01F) {
            ResourceLocation tex = RealmArt.have(RealmArt.BEAM_PALE, RealmArt.E_GLOW);
            double h = (4.5 + 2.5 * rise) * Math.min(1F, col * 1.4F);
            RealmArt.column(pose, buffers, cam, tex, floor, h, 2.1 + 0.6 * rise, 1.2, argb(0.32F * col, CYAN), argb(0F, CYAN), -time * 0.06F);
            RealmArt.column(pose, buffers, cam, tex, floor, h * 0.8, 1.3, 0.7, argb(0.25F * col, PALE), argb(0F, PALE), -time * 0.1F);
        }
        // domes of light bursting out from under it as the power first comes, and as it rises
        for (float at : new float[]{w.lines, w.arcs, w.release}) {
            float since = time - at;
            if (since >= 0 && since < 20) RealmArt.dome(pose, buffers, cam, floor, 2 + since * (at == w.release ? 0.45 : 0.25), argb(0.5F * (1F - since / 20F), PALE));
        }
    }

    /** The Builders' conduits in the floor: lit one by one, crawling in to it, pulses riding them; dark again once it stands. */
    private void conduits(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float time) {
        float k = ramp(time, w.lines, w.lines + 24) * (1F - ramp(time, w.release + 20, w.release + 60));
        if (k <= 0.01F) return;
        VertexConsumer g = buffers.getBuffer(CineRenderTypes.glow());
        RandomSource r = RandomSource.create(7171);
        float speed = 0.015F + 0.03F * ramp(time, w.arcs, w.scan);
        for (int i = 0; i < 10; i++) {
            double a0 = Math.PI * 2 * i / 10 + r.nextDouble() * 0.25;
            Vec3 from = base.add(Math.cos(a0) * R, 0.06, Math.sin(a0) * R);
            Vec3 to = base.add(Math.cos(a0) * 1.3, 0.06, Math.sin(a0) * 1.3);
            Vec3[] pts = new Vec3[7];
            for (int s = 0; s < 7; s++) {
                Vec3 q = from.lerp(to, s / 6.0);
                if (s > 0 && s < 6) q = s % 2 == 1 ? new Vec3(q.x + (r.nextDouble() - 0.5) * 1.4, q.y, pts[s - 1].z) : new Vec3(pts[s - 1].x, q.y, q.z);
                pts[s] = q;
            }
            float reveal = ramp(time, w.lines + i * 2F, w.lines + i * 2F + 28);
            for (int s = 0; s < 6; s++) {
                if (s / 6F > reveal) break;
                int dim = argb(0.45F * k, CYAN), halo = argb(0.18F * k, CYAN);
                Draw.strip(g, pose, cam, pts[s], pts[s + 1], 0.14, dim, dim);
                Draw.strip(g, pose, cam, pts[s], pts[s + 1], 0.6, halo, argb(0F, CYAN));
                float u = (time * speed + i * 0.13F) % 1F;
                float near = 1F - Math.min(1F, Math.abs(u - s / 6F) * 7F);
                if (near > 0) {
                    int hot = argb(0.95F * k * near, PALE);
                    Draw.strip(g, pose, cam, pts[s], pts[s + 1], 0.36, hot, hot);
                    Draw.strip(g, pose, cam, pts[s], pts[s + 1], 1.0, argb(0.35F * k * near, CYAN), argb(0F, CYAN));
                }
            }
        }
        buffers.endBatch(CineRenderTypes.glow());
    }

    /** Lightning leaping from the floor to its plating (the mods' lightning art), more toward the scan, and again as it stands. */
    private void arcs(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float time) {
        float k = ramp(time, w.arcs, w.arcs + 8) * (1F - ramp(time, w.scan - 6, w.scan));
        float rise = ramp(time, w.release + 40, w.release + 50) * (1F - ramp(time, w.fists + 6, w.fists + 20));
        if (k <= 0.01F && rise <= 0.01F) return;
        float more = Math.max(ramp(time, w.arcs, w.scan), rise);
        int n = 1 + (int) (4 * more);
        long seed = (long) (time / 2);
        RandomSource r = RandomSource.create(seed * 911 + 5);
        for (int i = 0; i < n; i++) {
            double a0 = r.nextDouble() * Math.PI * 2;
            Vec3 from = base.add(Math.cos(a0) * (2.5 + r.nextDouble() * 4), 0.1, Math.sin(a0) * (2.5 + r.nextDouble() * 4));
            Vec3 to = base.add(front.scale(0.5)).add((r.nextDouble() - 0.5) * 2, 0.6 + r.nextDouble() * (rise > 0 ? 3.5 : 2.2), (r.nextDouble() - 0.5) * 2);
            RealmFxClient.bolt(pose, buffers, cam, from, to, 0.09F, r.nextLong(), Math.max(k, rise), r.nextFloat() < 0.4F);
        }
    }

    /** The booster's flame once it catches: a hot core and a long ragged plume up and back, guttering out by the scan. */
    private void flame(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float time) {
        int ign = w.booster + 22;
        float k = ramp(time, ign, ign + 4) * (1F - ramp(time, w.scan - 4, w.scan));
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

    /** The scan: a plane of light sweeping your body, two lines in to it from below the picture; red once it has you. */
    private void scanBeam(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float time) {
        var me = Minecraft.getInstance().player;
        if (me == null) return;
        float k = Mth.clamp((time - w.scan) / (float) (w.lock - w.scan), 0F, 1F);
        double sweep = k < 0.5F ? 1 - 2 * k : 2 * (k - 0.5F) * 0.55;
        if (time >= w.lock) sweep = 0.55 + 0.05 * Mth.sin(time * 0.9F);
        Vec3 hit = me.position().add(0, sweep * me.getBbHeight(), 0);
        float alpha = Mth.clamp((time - w.scan + 2) / 6F, 0F, 1F);
        int beam = time >= w.intruder ? RED : CYAN;
        VertexConsumer vc = buffers.getBuffer(CineRenderTypes.glow());
        Vec3 from = head().add(0, -0.6, 0);
        int core = argb(0.9F * alpha, beam), edge = argb(0F, beam);
        RealmFxClient.ribbon(vc, pose, cam, from.add(side.scale(0.4)), hit, 0.05, core, edge);
        RealmFxClient.ribbon(vc, pose, cam, from.subtract(side.scale(0.4)), hit, 0.05, core, edge);
        Vec3 sd = side.scale(0.55), dp = front.scale(0.45);
        int pl = argb(0.35F * alpha, beam), rim = argb(0.95F * alpha, beam);
        Vec3 p0 = hit.subtract(sd).subtract(dp), p1 = hit.add(sd).subtract(dp), p2 = hit.add(sd).add(dp), p3 = hit.subtract(sd).add(dp);
        // both faces: seen from above or below
        Draw.quad(vc, pose, cam, p0, p1, p2, p3, pl, pl, pl, pl);
        Draw.quad(vc, pose, cam, p3, p2, p1, p0, pl, pl, pl, pl);
        RealmFxClient.ribbon(vc, pose, cam, p0, p1, 0.05, rim, rim);
        RealmFxClient.ribbon(vc, pose, cam, p1, p2, 0.05, rim, rim);
        RealmFxClient.ribbon(vc, pose, cam, p2, p3, 0.05, rim, rim);
        RealmFxClient.ribbon(vc, pose, cam, p3, p0, 0.05, rim, rim);
        buffers.endBatch(CineRenderTypes.glow());
        // a pale light on you so its eye can see you in the dark
        flare(pose, buffers, cam, GLOW, me.position().add(0, me.getBbHeight() * 0.5, 0), 1.6F, 0F, argb(0.25F * alpha, beam));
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

    // ------------------------------------------------------------------ the console and its view of you

    private static final String[][] LOG = {
            {"0", "> UNIT ................ RW-01"},
            {"12", "> CLASS ............... REALM WARDEN"},
            {"24", "> STATUS .............. DORMANT"},
            {"36", "> POWER ............... @"},
            {"50", "> INSTRUCTION: GUARD"},
            {"64", "> GUARD ............... ?"},
    };

    @Override
    public void hud(SceneCtx c, GuiGraphics g, int w0, int h0, float partial) {
        float time = c.time(partial);
        if (time >= w.scan && time < w.release) {
            view(c, g, w0, h0, time);
            return;
        }
        console(g, h0, time);
    }

    private void console(GuiGraphics g, int h, float time) {
        if (time < w.console || time >= w.scan) return;
        var font = Minecraft.getInstance().font;
        float age = time - w.console;
        float power = ramp(time, w.lines, w.scan - 10);
        float out = 1F - ramp(time, w.scan - 8, w.scan);
        g.pose().pushPose();
        g.pose().translate(28, h * 0.2F, 0);
        g.pose().scale(1.15F, 1.15F, 1F);
        int i = 0;
        for (String[] line : LOG) {
            float at = Float.parseFloat(line[0]);
            if (age < at) continue;
            String text = line[1];
            if (text.contains("@")) text = text.replace("@", (power <= 0.01F ? 0 : Math.min(100, 1 + (int) (power * power * 99))) + "%");
            if (text.endsWith("DORMANT") && power > 0.6F) text = text.replace("DORMANT", "WAKING");
            int shown = Math.min(text.length(), (int) ((age - at) * 1.6F) + 1);
            boolean last = i == LOG.length - 1;
            int col = last ? RED : text.contains("INSTRUCTION") ? PALE : CYAN;
            int a = (int) (255 * out);
            if (a > 8) g.drawString(font, text.substring(0, shown), 0, i * 11, (a << 24) | col, true);
            if (last && shown >= text.length() && (int) (time / 6) % 2 == 0 && a > 8) g.drawString(font, "_", font.width(text) + 3, i * 11, (a << 24) | PALE, true);
            i++;
        }
        g.pose().popPose();
    }

    private static Component runic(String text) {
        return Component.literal(text).withStyle(Style.EMPTY.withFont(ALT));
    }

    private static void bigText(GuiGraphics g, Component text, int cx, int y, float scale, int rgb, int a, int split) {
        var font = Minecraft.getInstance().font;
        int tw = font.width(text);
        g.pose().pushPose();
        g.pose().translate(cx, y, 0);
        g.pose().scale(scale, scale, 1F);
        int x = -tw / 2;
        if (split != 0) {
            g.drawString(font, text, x - split, 0, ((a * 6 / 10) << 24) | 0x2060FF, false);
            g.drawString(font, text, x + split, 0, ((a * 6 / 10) << 24) | 0x20FFFF, false);
        }
        g.drawString(font, text, x, 0, (a << 24) | rgb, false);
        g.pose().popPose();
    }

    /** Its view of you: scanlines, a reticle closing, what it reads of you, then INTRUDER. */
    private void view(SceneCtx c, GuiGraphics g, int w0, int h0, float time) {
        var font = Minecraft.getInstance().font;
        java.util.Random r = new java.util.Random(c.seed ^ ((long) (time * 0.5F) * 0x9E3779B97F4A7C15L));
        float tScan = time - w.scan;
        float lockK = Mth.clamp((time - w.lock) / 12F, 0F, 1F);
        boolean intr = time >= w.intruder;
        g.fill(0, 0, w0, h0, ((intr ? 50 : 30) << 24) | (intr ? 0x200000 : 0x001828));
        for (int y = 0; y < h0; y += 4) g.fill(0, y, w0, y + 1, 0x30000000);
        g.fillGradient(0, 0, w0, h0 / 6, 0x90000000, 0x00000000);
        g.fillGradient(0, h0 - h0 / 6, w0, h0, 0x00000000, 0x90000000);
        int cx = w0 / 2, cy = h0 / 2;
        float close = time < w.lock ? 1F : 1F - 0.6F * lockK;
        int half = (int) (h0 * 0.30F * close), arm = Math.max(14, half / 3);
        int rc = 0xFF000000 | (intr ? RED : time >= w.lock ? PALE : CYAN);
        for (int sx = -1; sx <= 1; sx += 2) {
            for (int sy = -1; sy <= 1; sy += 2) {
                int x0 = cx + sx * half, y0 = cy + sy * half;
                g.fill(Math.min(x0, x0 - sx * arm), Math.min(y0, y0 - 2 * sy), Math.max(x0, x0 - sx * arm), Math.max(y0, y0 - 2 * sy) + 2, rc);
                g.fill(Math.min(x0, x0 - 2 * sx), Math.min(y0, y0 - sy * arm), Math.max(x0, x0 - 2 * sx) + 2, Math.max(y0, y0 - sy * arm), rc);
            }
        }
        g.fill(cx - 12, cy - 1, cx - 4, cy + 1, rc);
        g.fill(cx + 4, cy - 1, cx + 12, cy + 1, rc);
        g.fill(cx - 1, cy - 12, cx + 1, cy - 4, rc);
        g.fill(cx - 1, cy + 4, cx + 1, cy + 12, rc);
        // the left margin: Builder script scrolling
        g.pose().pushPose();
        g.pose().translate(24, h0 * 0.22F, 0);
        for (int i = 0; i < 9; i++) {
            java.util.Random lr = new java.util.Random(c.seed + i * 977L + (long) (time / (4 + i % 3)));
            StringBuilder sb = new StringBuilder();
            int n = 10 + lr.nextInt(8);
            for (int j = 0; j < n; j++) sb.append((char) ('a' + lr.nextInt(26)));
            g.drawString(font, runic(sb.toString()), 0, i * 11, (0x8C << 24) | CYAN, false);
        }
        g.pose().popPose();
        // the right margin: what it makes of you
        String[] read = {"SUBJECT ......... ORGANIC", "BUILDER MARK .... NONE", "CLEARANCE ....... NONE", "IN RECORDS ...... NO", "STATUS .......... " + (time < w.lock ? "?" : "INTRUDER")};
        g.pose().pushPose();
        g.pose().translate(w0 - 24, h0 * 0.22F, 0);
        for (int i = 0; i < read.length; i++) {
            float at = i * 9;
            if (tScan < at) continue;
            String text = read[i].substring(0, Math.min(read[i].length(), (int) ((tScan - at) * 1.6F) + 1));
            boolean bad = i == read.length - 1 && time >= w.lock || text.endsWith("NONE") || text.endsWith("NO");
            g.drawString(font, text, -font.width(text), i * 11, 0xE6000000 | (bad ? RED : PALE), true);
        }
        g.pose().popPose();
        if (time < w.lock) {
            int bw = (int) (w0 * 0.34F), bx = cx - bw / 2, by = (int) (h0 * 0.84F);
            float k = tScan / (float) (w.lock - w.scan);
            g.fill(bx, by, bx + bw, by + 4, 0x59000000 | CYAN);
            g.fill(bx, by, bx + (int) (bw * k), by + 4, 0xFF000000 | CYAN);
            g.drawCenteredString(font, "SCANNING  " + (int) (k * 100) + "%", cx, by - 12, 0xFF000000 | PALE);
        } else if (!intr) {
            g.drawCenteredString(font, "MATCH: NONE", cx, (int) (h0 * 0.82F), 0xFF000000 | RED);
        } else {
            float k = Mth.clamp((time - w.intruder) / (float) (w.release - w.intruder), 0F, 1F);
            int shake = (int) (2 + 5 * k);
            float f = (time - w.intruder) % 6 < 3 ? 1F : 0.7F;
            bigText(g, Component.literal("INTRUDER").withStyle(ChatFormatting.BOLD), cx + r.nextInt(shake * 2 + 1) - shake, (int) (h0 * 0.74F) + r.nextInt(shake + 1),
                    5.0F + 1.2F * k, RED, (int) (255 * f), 2 + (int) (5 * k));
            bigText(g, Component.literal("ENGAGE"), cx, (int) (h0 * 0.12F), 2.2F, PALE, Math.max(8, (int) (200 * k)), 0);
        }
    }

    @Override
    public @Nullable Fog fog(SceneCtx c, float partial) {
        float time = c.time(partial);
        float k = (0.75F - 0.25F * ramp(time, w.lamps, w.console)) * (1F - 0.6F * ramp(time, w.release, w.fists));
        // its eye sees through the dark
        if (time >= w.scan && time < w.release) k *= 0.35F;
        return new Fog(k, 34, 0.02F, 0.025F, 0.035F, 6);
    }

    @Override
    public void end(SceneCtx c) {
        CineFx.vignette(0);
    }
}
