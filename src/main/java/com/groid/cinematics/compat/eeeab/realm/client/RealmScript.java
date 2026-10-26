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
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * The Realm Warden: <b>the Forgotten Construct</b>. See {@link RealmBeats}. A Builder guardian gone wrong, knelt in the dark of a
 * factory nobody has worked in for ages. Nothing is said: its machine sounds and its console. The electricity is {@link RealmFxClient}'s (the mods' own lightning art); its body and its waking are its own. The power
 * that wakes it comes up out of the ground ({@link RealmArt}): Cataclysm's soul strike sigil turning under it and Legendary
 * Monsters' rune ring round it, Travel Optics' coral bolts erupting at the conduits' ends, Block Factory's soul shockwave domes,
 * Alex's Caves' beam as a column of power pouring up into it, motes rising off the floor.
 */
public final class RealmScript implements CineScript {
    private static final String ART = "eeeabsmobs";
    private static final ResourceLocation RING = new ResourceLocation(ART, "textures/particle/big_ring.png"),
            BURST = new ResourceLocation(ART, "textures/particle/crit_ring_1.png"), STAR = new ResourceLocation(ART, "textures/particle/cross_flash.png"),
            GLOW = new ResourceLocation(ART, "textures/particle/glow.png");
    private static final int CYAN = 0x85F0FF, PALE = 0xE0FAFF, RED = 0xFF4A3A, FLAME = 0xFFC060, EMBER = 0xFF7A20;
    private static final double R = 10.0;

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

    // ------------------------------------------------------------------ camera

    @Override
    public @Nullable Shot shot(SceneCtx c) {
        track(c);
        int t = c.t();
        if (t < w.console) {
            // its hall: down the aisle at floor height, creeping toward the shape knelt in it
            double k = ramp(t, 0, w.console);
            return new Shot(pt(22 - 6 * k, 0.6, 1.2 + 0.6 * k), base.add(0, 1.5, 0), 48, t <= 0);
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
        if (t < w.peak) {
            // behind it and above, on the booster as it coughs and catches
            double k = ramp(t, w.booster, w.peak);
            Vec3 eye = pt(-6.5 + 1.5 * k, 3.5 - 1 * k, 4.6 + 0.3 * k);
            double ign = Math.max(0, 1 - Math.abs(t - (w.booster + 22)) / 10.0);
            RandomSource rs = RandomSource.create(t * 23L);
            eye = eye.add((rs.nextFloat() - 0.5) * 0.3 * ign, (rs.nextFloat() - 0.5) * 0.3 * ign, 0);
            return new Shot(eye, booster(), 50 - 6 * (float) k, t == w.booster);
        }
        if (t < w.release) {
            // its face as the power peaks: a push in
            double k = ramp(t, w.peak, w.release);
            Vec3 h = head();
            return new Shot(h.add(front.scale(6 - 2.5 * k)).add(side.scale(1.2 * (1 - k))).add(0, -0.4, 0), h, 46 - 10 * (float) k, t == w.peak);
        }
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
        float wake = ramp(time, w.lines, w.arcs) * (1F - ramp(time, w.peak - 8, w.peak));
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
        if (t < w.peak && t % 37 == 11) CineSound.at("minecraft:block.pointed_dripstone.drip_water", pt(4 + rnd.nextInt(14), (rnd.nextFloat() - 0.5) * 10, 0), 1.2F, 0.8F + rnd.nextFloat() * 0.3F);
        if (t < w.peak && t % 53 == 20) CineSound.at("minecraft:block.chain.step", pt(rnd.nextInt(20), (rnd.nextFloat() - 0.5) * 10, 9), 1.5F, 0.5F);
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
        if (t > w.lines + 40 && t < w.peak - 8 && t % 20 == 0) CineSound.at("minecraft:block.beacon.ambient", base, 3F, 0.6F + 0.4F * ramp(t, w.lines, w.peak));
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
        if (t >= w.arcs && t < w.peak && t % 6 == 0) {
            float k = ramp(t, w.arcs, w.peak);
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
        if (t > ign && t < w.peak && t % 8 == 0) CineSound.at(snd("airflow"), booster(), 2F, 0.8F);
        // ---- the power peaks: it boots
        if (t == w.peak) {
            CineSound.at(WAKE, head(), 4F, 0.9F);
            CineSound.at(SCAN, head(), 3F, 1F);
            CineSound.at(BEAM, head(), 2F, 1.2F);
        }
        if (t == w.release - 8) CineSound.at(LOCK, head(), 3F, 0.9F);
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
        }
        if (t == w.fists) {
            CineFx.shake(base, 90, 1.2F, 40);
            CineFx.blur(6F);
            CineFx.flash(PALE, 0.6F, 0.05F);
            CineSound.at(snd("blast"), base, 10F, 0.8F);
            CineSound.at(snd("shock"), base, 10F, 0.9F);
            CineSound.flat("cataclysm:emp_activated", 0.9F, 0.8F);
        }
        if (t > w.fists && t < w.fists + 24 && t % 3 == 0) CineFx.blur(3F * (1F - (t - w.fists) / 24F));
        if (t == w.title) {
            CineHud.title(new CineHud.Title(Component.translatable("cine.groidcinematics.realm.wake"),
                    Component.translatable("cine.groidcinematics.realm.wake.sub"), PALE, CYAN, 18, 70, 30, 3.8F));
            CineSound.sting();
        }
    }

    private Vec3 fist(boolean right) {
        return pt(1.9, right ? -1.5 : 1.5, 0.1);
    }

    // ------------------------------------------------------------------ the world

    @Override
    public void render(SceneCtx c, PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float partial) {
        track(c);
        float time = c.time(partial);
        ground(pose, buffers, cam, time);
        conduits(pose, buffers, cam, time);
        arcs(pose, buffers, cam, time);
        flame(pose, buffers, cam, time);
        shock(pose, buffers, cam, fist(false), time - w.fistL, 0.8F, CYAN);
        shock(pose, buffers, cam, fist(true), time - w.fistR, 0.8F, CYAN);
        for (int i = 0; i < 4; i++) shock(pose, buffers, cam, base, time - (w.fists + i * 6), 1.4F, i == 0 ? PALE : CYAN);
        if (time >= w.fists - 2 && time < w.fists + 30) burst(pose, buffers, cam, time - w.fists);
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
        float col = Math.max(ramp(time, w.arcs, w.booster) * (1F - ramp(time, w.peak - 8, w.peak)), rise);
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
        float speed = 0.015F + 0.03F * ramp(time, w.arcs, w.peak);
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
        float k = ramp(time, w.arcs, w.arcs + 8) * (1F - ramp(time, w.peak - 6, w.peak));
        float rise = ramp(time, w.release + 40, w.release + 50) * (1F - ramp(time, w.fists + 6, w.fists + 20));
        if (k <= 0.01F && rise <= 0.01F) return;
        float more = Math.max(ramp(time, w.arcs, w.peak), rise);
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
        float k = ramp(time, ign, ign + 4) * (1F - ramp(time, w.peak - 4, w.peak));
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
        console(g, h0, time);
    }

    private void console(GuiGraphics g, int h, float time) {
        if (time < w.console || time >= w.peak) return;
        var font = Minecraft.getInstance().font;
        float age = time - w.console;
        float power = ramp(time, w.lines, w.peak - 10);
        float out = 1F - ramp(time, w.peak - 8, w.peak);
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



    @Override
    public @Nullable Fog fog(SceneCtx c, float partial) {
        float time = c.time(partial);
        float k = 0.55F * (1F - 0.6F * ramp(time, w.release, w.fists));
        return new Fog(k, 34, 0.02F, 0.025F, 0.035F, 6);
    }

    @Override
    public void end(SceneCtx c) {
        CineFx.vignette(0);
    }
}
