package com.groid.cinematics.compat.bfb.helvar.client;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.compat.bfb.helvar.HelvarBeats;
import com.groid.cine.client.CineFx;
import com.groid.cine.client.CineHud;
import com.groid.cine.client.CineScript;
import com.groid.cine.client.CineSound;
import com.groid.cinematics.helvar.client.HelvarFxDraw;
import com.groid.cinematics.compat.hadean.client.HadeanFx;
import com.groid.cine.client.SceneCtx;
import com.groid.cine.client.Shot;
import com.groid.cine.fx.CineRenderTypes;
import com.groid.cine.fx.Draw;
import com.groid.cine.fx.Ember;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import net.unusual.block_factorys_bosses.entity.boss.knight.UnderworldKnightEntity;
import org.jetbrains.annotations.Nullable;

import static com.groid.cinematics.compat.bfb.helvar.client.HelvarFx.ramp;
import static com.groid.cinematics.compat.bfb.helvar.client.HelvarFx.smooth;

/**
 * Not Yet: his first life ends (beats: {@link HelvarBeats.Fall}).
 * <pre>
 *  fall     he goes down in his own collapse; every candle in the hall gutters out; wide, the dark closing in
 *  silence  nothing: a heartbeat
 *  notyet   his visor, low and close, the light in it all but out. "Not yet."
 *  pull     every soul in the hall leans to him: streams of them off the walls, the floor, the dead in their rows
 *  souls    a column of soul-fire over him; "O souls... become my flames once more."
 *  release  his ledger rises over him and opens: "Every soul I have ever taken... come back to me."
 *  spew     it bursts: every soul in it pours out, hundreds of them (Yazz's spirits), up and out over the hall
 *  swell    they wind back round him, tighter and faster, the hall shaking harder and harder; they go into him
 *  rise     the white burst: his armour changes; the candles all relit at once
 *  stand    low, the whole of him, risen. "Every soul I have ever kept stands up when I do."
 *  ledger   close. "I am written in no one's ledger."
 *  title    HELVAR, Unburied
 * </pre>
 */
public final class HelvarFallScript implements CineScript, HelvarStage.Acting {
    private static final ResourceLocation COLUMN = GroidCinematics.id("textures/fx/fire_column.png");
    private final HelvarBeats.Fall b = new HelvarBeats.Fall();
    /** When his collapse hits the floor; how many pillars go up round him when he rises. */
    private static final int IMPACT = 26, PILLARS = 8;
    private final HelvarFx.Candles candles = new HelvarFx.Candles();
    private boolean started;
    @Nullable private java.util.List<HelvarFx.Entry> ledger;
    /** The souls let out of his ledger. */
    private static final int SPIRITS = 180;
    /** Where his fallen body lies (his hips, on the floor): his collapse carries him forward off his anchor, and the scene centres on him. */
    @Nullable private Vec3 body;
    /** The drone under the swell. */
    @org.jetbrains.annotations.Nullable private CineSound.Ramp swellDrone;

    private Vec3 eyes(SceneCtx c) {
        return c.subject() instanceof UnderworldKnightEntity h ? HelvarStage.eyes(h) : c.anchor.add(0, 3.5, 0);
    }

    private Vec3 pillar(SceneCtx c, int i) {
        double an = i * Math.PI * 2 / PILLARS + 0.4;
        return c.anchor.add(Math.cos(an) * 8, 0, Math.sin(an) * 8);
    }

    private Vec3 head(SceneCtx c) {
        return c.subject() instanceof UnderworldKnightEntity h ? HelvarStage.head(h) : c.anchor.add(0, 3.8, 0);
    }

    private Vec3 chest(SceneCtx c) {
        return c.subject() instanceof UnderworldKnightEntity h ? HelvarStage.chest(h) : c.anchor.add(0, 3, 0);
    }

    /** The scene's centre: his body where it lies (the anchor until he is down). */
    private Vec3 center(SceneCtx c) {
        if (body == null) return c.anchor;
        // down at the impact; back to his anchor as he gets up (helvar.getup ends on his own crouch, over his anchor)
        float k = smooth(ramp(c.t(), IMPACT - 10, IMPACT + 6)) * (1 - smooth(ramp(c.t(), b.rise + 8, b.stand - 6)));
        return c.anchor.lerp(body, k);
    }

    /** The ledger's size (the intro's is 1). */
    private static final float LEDGER = 1.25F;

    private Vec3 ledgerTop(SceneCtx c, float time) {
        return book(c, time).add(0, 2.2 * smooth(ramp(time, b.release - 4, b.release + 12)) + 0.6, 0);
    }

    /** His ledger, over his body, turned to the hall. */
    private Vec3 book(SceneCtx c, float time) {
        float up = smooth(ramp(time, b.release - 14, b.release + 20));
        return center(c).add(0, 2.2 + 2.4 * up + 0.12 * Mth.sin(time * 0.09F), 0).add(c.front.scale(0.6));
    }

    /** Spirit {@code i}'s way out of the ledger: flung up and out over the hall, then wound back round him, tighter and faster, into his chest. */
    private Vec3 spirit(SceneCtx c, int i, float tt, Vec3 from, Vec3 core) {
        RandomSource r = RandomSource.create(i * 31L + 7);
        float born = b.spew + (i % 60) * 0.8F + r.nextFloat() * 2;
        double th = r.nextDouble() * Math.PI * 2, rad = 4 + r.nextDouble() * 9, hi = 2 + r.nextDouble() * 9;
        Vec3 cen = center(c);
        Vec3 apex = cen.add(Math.cos(th) * rad, hi, Math.sin(th) * rad);
        float apexT = born + 22 + r.nextInt(10);
        if (tt <= born) return from;
        if (tt < apexT) {
            float k = (tt - born) / (apexT - born);
            double e = 1 - Math.pow(1 - k, 3);
            Vec3 p = from.lerp(apex, e).add(0, 2.5 * Math.sin(Math.PI * k), 0);
            return Spirits.wiggle(p, apex.subtract(from).normalize(), tt, i, 0.4 * Math.sin(Math.PI * k));
        }
        float k = ramp(tt, apexT, b.breath - 2);
        double w = (i % 2 == 0 ? 1 : -1) * (0.05 + 0.02 * r.nextDouble());
        double ang = th + w * (tt - apexT) * (1 + 2.5 * k);
        double rr = rad * Math.pow(1 - k, 1.4) + 0.5 * (1 - k * k);
        double y = Mth.lerp(smooth(k), cen.y + hi, core.y + (r.nextDouble() - 0.5) * 2 * (1 - k));
        return Spirits.wiggle(new Vec3(cen.x + Math.cos(ang) * rr, y, cen.z + Math.sin(ang) * rr), new Vec3(0, 1, 0), tt, i, 0.3 * (1 - k));
    }

    @Override
    public @Nullable Shot shot(SceneCtx c) {
        int t = c.t();
        Shot s = shotAt(c, t);
        if (s == null) return null;
        // every shot follows his body to where it fell (the camera and the floor's rings were centred on his anchor, a body's length off)
        Vec3 off = center(c).subtract(c.anchor).multiply(1, 0, 1);
        return new Shot(s.eye().add(off), s.lookAt().add(off), s.fov(), s.roll(), s.cut(), s.free(), s.exact());
    }

    /** The shots about his anchor; {@link #shot} carries them to his body. Shots on his own bones are taken back by the offset first. */
    private @Nullable Shot shotAt(SceneCtx c, int t) {
        Vec3 a = c.anchor;
        Vec3 off = center(c).subtract(c.anchor).multiply(1, 0, 1);
        if (t < b.silence) {
            float k = smooth(t / (float) b.silence);
            return new Shot(c.at(11 - 2 * k, 4 + 2 * k, 2.2 + 1.5 * k), a.add(0, 2.5, 0), 60, 0, t == 0);
        }
        if (t < b.notyet - 6) {
            float k = smooth((t - b.silence) / (float) (b.notyet - 6 - b.silence));
            return new Shot(c.at(10 + 2 * k, -2, 4 + 1.5 * k), a.add(0, 1.5, 0), 56, 0, t == b.silence);
        }
        if (t < b.pull) {
            // his head where he lies face down, from beside it and just over the floor (his visor is on the floor): the light coming back under it
            Vec3 e = head(c).subtract(off);
            float k = smooth((t - b.notyet + 6) / (float) (b.pull - b.notyet + 6));
            // wide enough to clear his outstretched arms: from his side, his whole length on the floor, the light under his head
            return new Shot(e.add(c.right.scale(7 - k)).add(c.front.scale(-2)).add(0, 2.4 - 0.4 * k, 0), e.add(c.front.scale(-1.5)).add(0, -0.3, 0), 40 - 4 * k, 0, t == b.notyet - 6);
        }
        if (t < b.release) {
            // circling him low as the souls come in
            float k = (t - b.pull) / (float) (b.release - b.pull);
            Vec3 dir = c.front.yRot((float) Math.toRadians(-40 + 60 * k));
            return com.groid.cine.client.Cam.handheld(new Shot(a.add(dir.scale(10 - 2 * k)).add(0, 1.4 + k, 0), chest(c).subtract(off), 62, 0, t == b.pull), 0.05F, t);
        }
        if (t < b.release + 12) {
            // his ledger rising over him and opening: low, up past him at it
            float k = smooth((t - b.release) / 12F);
            Vec3 bk = book(c, t).subtract(off);
            return new Shot(a.add(c.front.scale(8 - k)).add(c.right.scale(2.5)).add(0, 1.3, 0), bk.add(0, 0.4 * k, 0), 56 - 6 * k, 0, t == b.release);
        }
        if (t < b.spew) {
            // in on the page, close, the names struck out one after another down it, and drifting down with them
            float k = smooth((t - b.release - 12) / (float) (b.spew - b.release - 12));
            Vec3 top = ledgerTop(c, t).subtract(off);
            Vec3 look = top.add(0, -(0.6 + 2.6 * k) * LEDGER, 0);
            return new Shot(look.add(c.front.scale(3.3 - 0.4 * k)).add(c.right.scale(0.3)).add(0, 0.25, 0), look, 46, 0, t == b.release + 12);
        }
        if (t < b.swell) {
            // it bursts: pulled back hard and wide, the souls pouring out over the whole hall
            float k = smooth(ramp(t, b.spew, b.spew + 20));
            Shot s = new Shot(a.add(c.front.scale(9 + 7 * k)).add(c.right.scale(2.5 - 4 * k)).add(0, 1.6 + 2.5 * k, 0), a.add(0, 4 + 2 * k, 0), 60 + 14 * k, 0, t == b.spew);
            return com.groid.cine.client.Cam.handheld(s, 0.4F * (1 - ramp(t, b.spew, b.spew + 30)) + 0.08F, t);
        }
        if (t < b.breath) {
            // they wind back round him: the camera inside the storm, circling with it and closing, shaking and tilting with the hall
            float k = (t - b.swell) / (float) (b.breath - b.swell);
            Vec3 dir = c.front.yRot((float) Math.toRadians(30 - 200 * k * (0.6 + 0.4 * k)));
            float swell = ramp(t, b.swell, b.breath);
            Shot s = new Shot(a.add(dir.scale(11 - 5 * k)).add(0, 1.6 + 2.2 * (1 - k), 0), chest(c).subtract(off), 66 - 12 * swell, 8 * swell * Mth.sin(t * 0.05F), t == b.swell);
            return com.groid.cine.client.Cam.handheld(s, 0.08F + 0.4F * swell, t);
        }
        if (t < b.rise) {
            // the held breath: his head, close, still
            Vec3 e = head(c).subtract(off);
            return new Shot(e.add(c.right.scale(6)).add(c.front.scale(-2)).add(0, 2.0, 0), e.add(c.front.scale(-1.5)).add(0, -0.3, 0), 34, 0, t == b.breath);
        }
        if (t < b.stand) {
            // low under him as he stands, the whole height of him over the camera
            float k = smooth((t - b.rise) / (float) (b.stand - b.rise));
            return new Shot(c.at(8 + 2 * k, 1.2, 1.7), eyes(c).subtract(off).add(0, 0.6 - 0.8 * k, 0), 70 - 6 * k, (float) (2.5 * (1 - k)), t == b.rise);
        }
        if (t < b.title) {
            float k = smooth((t - b.stand) / (float) (b.title - b.stand));
            Vec3 e = eyes(c).subtract(off);
            return new Shot(c.at(7 - 3 * k, 2.2 - k, 1.0 + 3 * k), e, 50 - 10 * k, 0, t == b.stand);
        }
        float k = smooth((t - b.title) / (float) (b.end - b.title));
        return new Shot(c.at(15 - 3 * k, -1.5, 2.5), a.add(0, 4.6, 0), 58, 0, t == b.title);
    }

    @Override
    public HelvarAnims.Frame frame(SceneCtx c, UnderworldKnightEntity e, float time) {
        // his own collapse, face down; the souls pour into him where he lies (he shudders, his head lifts to them); then he gets up off his
        // hand into his own crouch (helvar.getup: he never stands upright, he cannot), and holds it, breathing, until the fight takes him
        float len = HelvarAnims.length("fake_death_cinematic");
        HelvarAnims.Frame f = HelvarAnims.Frame.of("fake_death_cinematic", Math.min(len, time / 20F));
        float up = HelvarAnims.length("helvar.getup");
        if (time >= b.rise) f.mix("helvar.getup", Math.min(up, (time - b.rise) / 20F), ramp(time, b.rise, b.rise + 3));
        float idle = HelvarAnims.length("animation.idle1");
        float settled = time - b.rise - up * 20;
        if (settled > -8 && idle > 0) f.mix("animation.idle1", (Math.max(0, settled) / 20F) % idle, smooth(ramp(settled, -8, 8)));
        // down, but not still: as the souls come he heaves up off the floor on his arms, slowly, each breath larger; his free hand reaches up for
        // the ledger as he lets it go; with the souls winding into him he arches back, heaving (no jitter: the user, 2026-10-26)
        float down = 1 - ramp(time, b.rise, b.rise + 6);
        float lift = smooth(ramp(time, b.pull, b.souls + 30)) * down;
        float reach = smooth(ramp(time, b.release - 14, b.release + 10)) * (1 - smooth(ramp(time, b.spew + 4, b.spew + 20))) * down;
        float heave = smooth(ramp(time, b.swell - 20, b.breath)) * (1 - smooth(ramp(time, b.breath, b.breath + 10)));
        float breath = 0.5F + 0.5F * Mth.sin(time * (0.18F + 0.12F * heave));
        f.turn("chest", (-8 * lift - 18 * heave) * (0.7F + 0.3F * breath), 0, 0);
        f.turn("head", -14 * lift - 22 * reach - 16 * heave * breath, 0, 0);
        f.turn("arm_R", -70 * reach, 0, 18 * reach);
        f.add("g_lookup", 0, 0.8F * ramp(time, b.pull, b.souls) * (1 - ramp(time, b.rise - 4, b.rise + 8)));
        f.breathe(time, 1.2F);
        f.weight = 1 - ramp(time, b.title + 30, b.end);
        return f;
    }

    @Override
    public void tick(SceneCtx c, int t) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        Vec3 a = c.anchor;
        RandomSource rnd = c.random(t);
        if (!started) {
            started = true;
            candles.find(c);
            // nearest him first
            candles.flames.sort((x, y) -> Double.compare(x.pos().distSqr(net.minecraft.core.BlockPos.containing(a)), y.pos().distSqr(net.minecraft.core.BlockPos.containing(a))));
        }
        // where his body came down (its chest: his hips bone is not tracked, it always reads his standing place)
        if (t >= IMPACT - 10 && t <= IMPACT + 30 && c.subject() instanceof UnderworldKnightEntity hb) {
            Vec3 hp = HelvarStage.chest(hb);
            body = new Vec3(hp.x, a.y, hp.z);
        }
        CineFx.vignette(0.55F);
        if (t == 0) {
            CineSound.flat("minecraft:block.fire.extinguish", 1.2F, 0.5F);
            CineSound.flat("minecraft:block.beacon.deactivate", 1.0F, 0.45F);
        }
        // the candles gutter out, outwards from him
        int n = candles.flames.size();
        for (int i = 0; i < n; i++) {
            if (t == 4 + (int) (30F * i / Math.max(1, n))) {
                var f = candles.flames.get(i);
                candles.put(f, false);
                Ember.drift(Vec3.atCenterOf(f.pos()), new Vec3(0, 0.05, 0), "minecraft:big_smoke_" + rnd.nextInt(12), 30, 0.3F, 0x8090A0, 0.6F);
            }
        }
        // he hits the floor
        if (t == IMPACT) {
            CineSound.flat("minecraft:entity.generic.big_fall", 1.4F, 0.5F);
            CineSound.flat("minecraft:block.anvil.land", 0.7F, 0.4F);
            CineSound.flat("minecraft:item.armor.equip_netherite", 1.2F, 0.5F);
            CineSound.flat("minecraft:block.chain.fall", 1.0F, 0.5F);
            CineFx.shake(a, 30, 0.9F, 16);
        }
        // his sword clatters down after him; the last of his breath goes out of the armour
        if (t == IMPACT + 9) CineSound.flat("minecraft:item.trident.hit_ground", 1.2F, 0.5F);
        if (t == IMPACT + 18) CineSound.flat("minecraft:block.chain.break", 0.8F, 0.6F);
        if (t == IMPACT + 34) CineSound.flat("minecraft:entity.wither_skeleton.death", 0.5F, 0.4F);
        if (t > IMPACT && t < b.silence && (t - IMPACT) % 26 == 13) CineSound.flat("minecraft:particle.soul_escape", 0.7F, 0.4F);
        // the silence: the hall all but black, his heart the only thing in it
        if (t >= b.silence && t < b.notyet) {
            CineFx.fade(0.7F, 0.04F);
            if ((t - b.silence) % 22 == 0) {
                CineSound.flat("minecraft:entity.warden.heartbeat", 1.2F, 0.45F);
                CineFx.vignette(1F);
            }
        }
        if (t == b.notyet - 2) CineFx.fade(0F, 0.25F);
        if (t == b.notyet) CineSound.line(HelvarBeats.BANK, "notyet", eyes(c), HelvarIntroScript.NAME, HelvarIntroScript.NAME_COLOR);
        // every soul in the hall to him
        if (t == b.pull) {
            CineSound.flat("minecraft:particle.soul_escape", 1.5F, 0.4F);
            CineSound.flat("minecraft:block.portal.trigger", 0.5F, 0.5F);
        }
        if (t >= b.pull && t < b.breath) {
            float k = (t - b.pull) / (float) (b.breath - b.pull);
            Vec3 cen = center(c);
            int count = 8 + (int) (26 * k);
            // the heart of him, quickening as they come
            int beat = Math.max(6, 22 - (int) (16 * k));
            if ((t - b.pull) % beat == 0) CineSound.flat("minecraft:entity.warden.heartbeat", 0.9F + 0.3F * k, 0.5F + 0.2F * k);
            if (t % 30 == 0) CineFx.shake(cen, 18, 0.15F + 0.35F * k, 30);
            if (t % 6 == 0 && count > 0) CineSound.at("minecraft:block.soul_sand.break", chest(c), 0.6F, 0.6F + 0.4F * k);
            if (t % 12 == 0) CineSound.flat("minecraft:particle.soul_escape", 1.0F, 0.5F + 0.6F * k);
            CineFx.tint(0x1060FF, 0.12F * k);
        }
        if (t == b.souls) {
            CineSound.line(HelvarBeats.BANK, "souls", eyes(c), HelvarIntroScript.NAME, HelvarIntroScript.NAME_COLOR);
            CineSound.flat("minecraft:block.respawn_anchor.charge", 1.0F, 0.5F);
        }
        // his ledger, let go
        if (t == b.release - 14) {
            CineSound.at("minecraft:block.enchantment_table.use", book(c, t), 2.5F, 0.4F);
            CineSound.at("minecraft:item.book.page_turn", book(c, t), 2F, 0.5F);
            CineSound.flat("ydtwo:twisted_warden.soul_whispers", 0.7F, 0.8F);
        }
        if (ledger != null) for (HelvarFx.Entry e : ledger) if (t == e.struck()) {
            CineSound.flat("minecraft:item.firecharge.use", 0.25F, 1.3F + 0.4F * c.random(t).nextFloat());
            CineSound.flat("minecraft:particle.soul_escape", 0.9F, 0.6F + 0.8F * ramp(t, b.release, b.spew));
        }
        if (t == b.release) CineSound.line(HelvarBeats.BANK, "x_release", eyes(c), HelvarIntroScript.NAME, HelvarIntroScript.NAME_COLOR);
        if (t > b.release && t < b.spew && (t - b.release) % 14 == 0) CineFx.shake(center(c), 20, 0.15F + 0.3F * ramp(t, b.release, b.spew), 12);
        // it bursts: every soul in it at once
        if (t == b.spew) {
            CineFx.flash(0xD8FCFF, 0.9F, 0.06F);
            CineFx.shake(center(c), 40, 1.4F, 30);
            CineSound.flat("ydtwo:twisted_warden.mouth_open", 1.4F, 0.7F);
            CineSound.flat("ydtwo:twisted_warden.soul_echoes", 1.2F, 0.9F);
            CineSound.flat("ydtwo:twisted_warden.soul_wind", 1.2F, 0.8F);
            CineSound.flat("minecraft:entity.warden.sonic_boom", 0.8F, 0.4F);
            CineSound.flat("minecraft:entity.ghast.scream", 0.7F, 0.35F);
            CineSound.flat("minecraft:entity.wither.spawn", 0.4F, 1.2F);
            CineSound.flat("minecraft:particle.soul_escape", 2F, 0.5F);
        }
        if (t > b.spew && t < b.breath) {
            // the souls' own voices, in waves, and their rush going past the camera
            if ((t - b.spew) % 11 == 0) CineSound.flat("minecraft:entity.vex.ambient", 0.6F + 0.3F * c.random(t).nextFloat(), 0.5F + 0.4F * c.random(t + 1).nextFloat());
            if ((t - b.spew) % 7 == 0) CineSound.flat("minecraft:particle.soul_escape", 1.4F, 0.4F + 0.8F * c.random(t + 2).nextFloat());
            if ((t - b.spew) % 23 == 0) CineSound.flat("minecraft:entity.allay.death", 0.35F, 0.3F + 0.3F * c.random(t + 3).nextFloat());
            if ((t - b.spew) % 31 == 5) CineSound.flat("minecraft:entity.phantom.swoop", 0.8F, 0.5F);
        }
        if (t == b.swell - 10) CineSound.flat("ydtwo:twisted_warden.soul_wind", 1.0F, 0.6F);
        // the swell: the souls past bearing, a drone climbing under them, the hall shaking harder each time
        if (t == b.swell) {
            int from = b.swell, to = b.breath;
            swellDrone = CineSound.ramp("minecraft:block.beacon.ambient", null, x -> 0.4F + 0.6F * ramp(x, from, to), x -> 0.5F + 0.9F * ramp(x, from, to));
            CineSound.flat("minecraft:entity.wither.ambient", 0.8F, 0.4F);
        }
        if (t > b.swell && t < b.breath) {
            float k = ramp(t, b.swell, b.breath);
            if ((t - b.swell) % 10 == 0) {
                CineFx.shake(center(c), 30, 0.3F + 1.0F * k, 12);
                CineSound.flat("minecraft:entity.warden.heartbeat", 0.8F + 0.6F * k, 0.5F + 0.3F * k);
                CineSound.flat("minecraft:entity.vex.charge", 0.6F + 0.4F * k, 0.5F + 0.5F * k);
            }
            if ((t - b.swell) % 18 == 9) CineFx.flash(0x5FB8FF, 0.12F + 0.2F * k, 0.08F);
            CineFx.vignette(0.6F + 0.4F * k);
        }
        // the held breath: everything stops but his heart
        if (t == b.breath) {
            if (swellDrone != null) swellDrone.end();
            Minecraft.getInstance().getSoundManager().stop();
            CineFx.tint(0x1060FF, 0);
            CineFx.fade(0.8F, 0.3F);
        }
        if (t == b.breath + 4) CineSound.flat("minecraft:entity.warden.heartbeat", 1.6F, 0.4F);
        if (t == b.rise - 2) CineFx.fade(0F, 0.5F);
        if (t == b.rise) {
            CineFx.flash(0xD8FCFF, 0.8F, 0.1F);
            CineFx.shake(a, 40, 1.6F, 40);
            CineFx.tint(0x1060FF, 0);
            CineSound.flat("minecraft:entity.generic.explode", 1.2F, 0.6F);
            CineSound.flat("minecraft:entity.warden.sonic_boom", 0.6F, 0.5F);
            CineSound.flat("minecraft:entity.wither.spawn", 0.5F, 0.8F);
            CineSound.flat("minecraft:block.respawn_anchor.set_spawn", 1.2F, 0.6F);
            CineSound.flat("minecraft:entity.warden.roar", 1.0F, 0.6F);
            CineSound.flat("minecraft:entity.lightning_bolt.thunder", 0.9F, 0.5F);
            candles.restore();
        }
        // he gets up: armour grinding, his weight on the floor
        if (t == b.rise + 14) CineSound.at("minecraft:entity.iron_golem.repair", eyes(c), 1.6F, 0.4F);
        if (t > b.rise && t < b.stand && (t - b.rise) % 9 == 4) {
            // bone and plate grinding back together all the way up
            CineSound.at(rnd.nextBoolean() ? "minecraft:block.bone_block.place" : "minecraft:item.armor.equip_chain", eyes(c), 1.2F, 0.4F + rnd.nextFloat() * 0.2F);
            if (rnd.nextInt(3) == 0) CineSound.at("minecraft:block.soul_soil.break", a, 1.0F, 0.5F);
        }
        if (t == b.rise + 40) CineSound.flat("minecraft:entity.warden.emerge", 0.8F, 0.6F);
        if (t == b.rise + 30) {
            CineSound.at("minecraft:block.netherite_block.place", a, 2F, 0.4F);
            CineSound.at("minecraft:entity.ravager.step", a, 1.6F, 0.5F);
            CineFx.shake(a, 18, 0.4F, 10);
        }
        if (t == b.rise + 52) {
            CineSound.at("minecraft:entity.iron_golem.step", a, 1.8F, 0.4F);
            CineSound.at("minecraft:item.armor.equip_netherite", eyes(c), 1.6F, 0.6F);
        }
        // the pillars of his return go up round him, one after another
        for (int i = 0; i < PILLARS; i++) if (t == b.rise + 2 + i * 3) CineSound.at("minecraft:entity.blaze.shoot", pillar(c, i), 1.6F, 0.4F);
        if (t == b.stand) {
            CineSound.line(HelvarBeats.BANK, "nothing", eyes(c), HelvarIntroScript.NAME, HelvarIntroScript.NAME_COLOR);
            CineSound.flat("ydtwo:twisted_warden.soul_whispers", 0.6F, 0.6F);
            CineSound.flat("minecraft:block.respawn_anchor.ambient", 0.8F, 0.4F);
            CineSound.flat("minecraft:block.beacon.power_select", 0.6F, 0.5F);
            CineFx.shake(a, 12, 0.3F, 14);
        }
        if (t == b.stand + 30) CineSound.at("minecraft:entity.blaze.burn", eyes(c), 1.2F, 0.4F);
        if (t == b.title) {
            CineHud.title(new CineHud.Title(Component.translatable("cine.groidcinematics.helvar.fall"),
                    Component.translatable("cine.groidcinematics.helvar.fall.sub"), 0xFFFFFF, 0x1E8CFF, 12, 40, 18));
            CineSound.sting();
            CineSound.flat("minecraft:entity.lightning_bolt.thunder", 0.6F, 0.6F);
            CineSound.flat("netherman:giant_bell", 0.6F, 0.6F);
        }
        // the column of soul fire over him, then his return: real particles (Block Factory's souls, Nether Expansion's embers)
        float col = ramp(t, b.souls - 10, b.souls + 20) * (1 - ramp(t, b.release - 16, b.release + 4)) + ramp(t, b.rise - 6, b.rise) * (1 - ramp(t, b.rise + 4, b.rise + 40));
        if (col > 0) ModFx.soulColumn(center(c), 1.6 + 2 * ramp(t, b.rise - 4, b.rise), 12, (int) (14 * col), rnd);
        for (int i = 0; i < PILLARS; i++) {
            int pa = t - (b.rise + 2 + i * 3);
            if (pa >= 0 && pa < 24) ModFx.soulJet(pillar(c, i), pa < 6 ? 12 : 4, rnd);
        }
        if (t == b.rise || t == b.rise + 6) ModFx.soulRing(center(c), 0.9, 64, rnd);
        if (t == IMPACT) ModFx.soulRing(center(c), 0.5, 40, rnd);
        // risen: soul-fire streaming off him
        if (t > b.rise && t % 2 == 0 && c.subject() instanceof UnderworldKnightEntity h) {
            Vec3 p = HelvarStage.chest(h).add((rnd.nextFloat() - 0.5) * 2, (rnd.nextFloat() - 0.5) * 3, (rnd.nextFloat() - 0.5) * 2);
            Ember.drift(p, new Vec3(0, 0.06, 0), "minecraft:soul_fire_flame", 30, 0.25F, 0xFFFFFF, 0.9F);
        }
    }

    @Override
    public void render(SceneCtx c, PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float partial) {
        float time = c.time(partial);
        // the floor's fire, rings and seal under his body, where it lies
        Vec3 a = center(c);
        // the column of soul-fire that lifts him
        // (it gives way to the ledger, and comes back as he rises)
        float col = ramp(time, b.souls - 10, b.souls + 20) * (1 - ramp(time, b.release - 16, b.release + 4))
                + ramp(time, b.rise - 6, b.rise) * (1 - ramp(time, b.rise + 4, b.rise + 40));
        // (drawn as particles in tick: soulColumn)
        // the dust of his fall
        float fallAge = time - IMPACT;
        if (fallAge > 0 && fallAge < 24) {
            HadeanFx.shockwave(pose, buffers, cam, a, fallAge, 9, 24, 0x7FA0C0);
            HelvarFxDraw.flat(buffers, HelvarFxDraw.at(HelvarFxDraw.rings(), fallAge / 18F), pose, cam, a.add(0, 0.08, 0), 2 + 5 * HelvarFxDraw.ease(fallAge / 18F), 0, HelvarFxDraw.col(0xA8C8E0, Math.max(0, 1 - fallAge / 18F)));
        }
        // the souls of the hall, in streams off its candles and its dead, into him
        float stream = ramp(time, b.pull, b.pull + 20) * (1 - ramp(time, b.spew - 4, b.spew + 10));
        if (stream > 0) {
            int n = candles.flames.size();
            Vec3 into = chest(c);
            for (int i = 0; i < 14; i++) {
                Vec3 from = n > 0 && i < 10 ? Vec3.atCenterOf(candles.flames.get((i * 7) % n).pos())
                        : a.add(c.front.scale(-12 + i * 3)).add(c.right.scale(i % 2 == 0 ? 9 : -9)).add(0, 1.5, 0);
                float on = ramp(time, b.pull + i * 3, b.pull + i * 3 + 14) * stream;
                HelvarFxDraw.soulStream(buffers, pose, cam, from, into, time, 6, on, i);
            }
            // and the souls thrashing round him as they go in
            HelvarFxDraw.orbitFaces(buffers, pose, cam, into, 2.6 - 0.8 * ramp(time, b.pull, b.breath), time, 10, 0.5, 0.12, stream, 3);
            HelvarFxDraw.orbitFaces(buffers, pose, cam, into.add(0, 0.8, 0), 2.0, time, 8, -0.9, -0.16, stream * 0.8F, 7);
            buffers.endBatch();
        }
        // his ledger over him, opening; it bursts, and every soul in it pours out over the hall and winds back into him
        float bookA = ramp(time, b.release - 14, b.release + 6) * (1 - ramp(time, b.spew, b.spew + 6));
        if (bookA > 0) {
            if (ledger == null) ledger = HelvarFx.released(b.release + 14, b.spew - 10);
            float open = smooth(ramp(time, b.release - 4, b.release + 12));
            Vec3 bk = book(c, time);
            HelvarFx.ledger(pose, buffers, cam, ledgerTop(c, time), c.front, Math.max(0.05F, open), bookA, ledger, time, LEDGER);
            // each name struck lets its soul out of the page
            for (int i = 0; i < ledger.size(); i++) {
                int at = ledger.get(i).struck();
                Vec3 line = ledgerTop(c, time).add(0, -(0.22 + 0.13 * i) * LEDGER, 0).add(c.right.scale(((i * 37) % 11 - 5) * 0.12 * LEDGER)).add(c.front.scale(0.05));
                Spirits.escaping(buffers, pose, cam, line, time, at + 2, 40, 0.7F, bookA, 300 + i);
            }
            HelvarFx.light(pose, buffers, cam, bk, 2.5F + 3F * open, HelvarFx.argbA(0x38E8FF, 0.4F * bookA * (0.8F + 0.2F * Mth.sin(time * 0.7F))), HelvarFx.GLOW, 0);
            buffers.endBatch();
        }
        float spewAge = time - b.spew;
        if (spewAge > 0 && spewAge < 30) {
            Vec3 bk = book(c, b.spew);
            HelvarFxDraw.burstSprite(buffers, pose, cam, new ResourceLocation[]{HelvarFxDraw.IMPACT}, bk, 9F, spewAge, 20, 0xD8FCFF);
            HelvarFxDraw.burstSprite(buffers, pose, cam, HelvarFxDraw.rings(), bk, 7F, spewAge, 16, 0x9FE8FF);
            buffers.endBatch();
        }
        if (time > b.spew && time < b.breath + 2) {
            Vec3 bk = book(c, b.spew), core = chest(c);
            float gone = 1 - ramp(time, b.breath - 6, b.breath + 2);
            for (int i = 0; i < SPIRITS; i++) {
                final int fi = i;
                float born = b.spew + (i % 60) * 0.8F;
                if (time < born) continue;
                Spirits.draw(buffers, pose, cam, x -> spirit(c, fi, x, bk, core), time, 7, 0.9F + (i % 5) * 0.12F, gone * Math.min(1F, (time - born) / 3F), i);
            }
            // where they go in: a storm of light round him, building
            float in = ramp(time, b.swell, b.breath);
            if (in > 0) HelvarFx.light(pose, buffers, cam, core, 2 + 3 * in, HelvarFx.argbA(0x3FA8FF, 0.25F * in * gone), HelvarFx.GLOW, 0);
            buffers.endBatch();
        }
        // soul lightning off him as they fill him
        float arcs = ramp(time, b.souls, b.souls + 20) * (1 - ramp(time, b.breath, b.breath + 3));
        if (arcs > 0) {
            Vec3 from = chest(c);
            for (int i = 0; i < 5; i++) {
                double an = i * 1.256 + (int) (time / 5) * 0.9;
                Vec3 to = a.add(Math.cos(an) * (4 + i), 0.1, Math.sin(an) * (4 + i));
                HelvarFxDraw.lightning(buffers, pose, cam, from, to, time, i + 11, 0.05F, HelvarFxDraw.BLUE, arcs * (0.6F + 0.4F * Mth.sin(time * 1.3F + i)));
            }
            buffers.endBatch();
        }
        // his seal under him, burning in as the souls come, flaring as he rises
        float seal = ramp(time, b.pull, b.souls) * (1 - ramp(time, b.title, b.end));
        float sealFlare = ramp(time, b.rise - 2, b.rise) * (1 - ramp(time, b.rise, b.rise + 30));
        HelvarFxDraw.seal(buffers, pose, cam, a.add(0, 0.06, 0), 6.5 + 2 * sealFlare, time * 0.01, HadeanFx.mix(HelvarFxDraw.BLUE, 0xFFFFFF, sealFlare), seal * (0.8F + 0.6F * sealFlare));
        buffers.endBatch();
        // the pillars of his return
        for (int i = 0; i < PILLARS; i++) {
            float pa = time - (b.rise + 2 + i * 3);
            if (pa < 0 || pa > 40) continue;
            float k = 1 - pa / 40F;
            HelvarFxDraw.burstSprite(buffers, pose, cam, HelvarFxDraw.rings(), pillar(c, i).add(0, 0.3, 0), 3F, pa, 14, 0xBFF8FF);
        }
        float riseAge = time - b.rise;
        if (riseAge > 0 && riseAge < 30) {
            HelvarFxDraw.burstSprite(buffers, pose, cam, new net.minecraft.resources.ResourceLocation[]{HelvarFxDraw.IMPACT}, chest(c), 4F, riseAge, 14, 0x9FE8FF);
        }
        buffers.endBatch();
        // the shockwave of his return
        float age = time - b.rise;
        if (age > 0 && age < 44) {
            var g = buffers.getBuffer(CineRenderTypes.glow());
            for (int w = 0; w < 2; w++) {
                float aw = age - w * 10;
                if (aw <= 0 || aw >= 34) continue;
                double rr = 2 + aw * (1.6 - 0.4 * w);
                float al = (1 - aw / 34F) * (w == 0 ? 1F : 0.6F);
                Draw.ring(g, pose, cam, a.add(0, 0.1, 0), rr, rr + 1.8, 72, Draw.argb(0.9F * al, 0.6F, 0.95F, 1F), Draw.argb(0, 0.2F, 0.5F, 1F));
            }
            buffers.endBatch(CineRenderTypes.glow());
        }
        // "Not yet.": the light in his visor coming back from nothing
        float relit = ramp(time, b.notyet - 4, b.notyet + 18) * (1 - ramp(time, b.pull + 10, b.pull + 30));
        if (relit > 0) {
            Vec3 e = eyes(c);
            Vec3 side = c.right.scale(0.22);
            for (int s2 = -1; s2 <= 1; s2 += 2) {
                HelvarFx.light(pose, buffers, cam, e.add(side.scale(s2)), 0.08F + 0.16F * relit, HelvarFx.argbA(0xBFF8FF, relit), HelvarFx.FLARE, time * 0.02F);
                HelvarFx.light(pose, buffers, cam, e.add(side.scale(s2)), 0.25F + 0.35F * relit, HelvarFx.argbA(0x38A8FF, 0.6F * relit), HelvarFx.GLOW, 0);
            }
            buffers.endBatch();
        }
        // risen: his eyes burn, and a crown of soul-fire turns over him, larger than his own
        if (c.subject() instanceof UnderworldKnightEntity h) {
            float crown = ramp(time, b.rise + 10, b.stand) * (1 - ramp(time, b.title + 20, b.end));
            if (crown > 0) {
                Vec3 head = HelvarStage.head(h).add(0, 1.1, 0);
                for (int i = 0; i < 12; i++) {
                    double an = time * 0.035 + i * Math.PI * 2 / 12;
                    Vec3 p = head.add(Math.cos(an) * 1.5, 0.15 * Mth.sin(time * 0.25F + i), Math.sin(an) * 1.5);
                    HelvarFx.light(pose, buffers, cam, p, (0.55F + 0.15F * Mth.sin(time * 0.5F + i)) * crown, HelvarFx.argbA(0x52E4FF, 0.8F * crown), HelvarFx.GLOW, 0);
                }
                float flare = ramp(time, b.stand, b.stand + 12) * (1 - ramp(time, b.title, b.title + 30));
                HelvarFx.light(pose, buffers, cam, eyes(c), 0.8F + 1.6F * flare, HelvarFx.argbA(0xBFF8FF, (0.5F + 0.4F * flare) * crown), HelvarFx.FLARE, time * 0.01F);
                buffers.endBatch();
            }
        }
    }

    @Override
    public @Nullable Fog fog(SceneCtx c, float partial) {
        float time = c.time(partial);
        float k = ramp(time, 0, 30) * (1 - 0.6F * ramp(time, b.rise, b.rise + 20)) * (1 - ramp(time, b.title, b.end));
        // the hall goes darker as its souls leave it for him
        return new Fog(k, 22 - 8 * ramp(time, b.pull, b.souls) * (1 - ramp(time, b.rise, b.rise + 10)) + 16 * ramp(time, b.rise, b.stand), 0.01F, 0.03F, 0.07F);
    }

    @Override
    public void end(SceneCtx c) {
        candles.restore();
        CineFx.fade(0, 1);
        CineFx.vignette(0);
        CineFx.tint(0, 0);
    }
}
