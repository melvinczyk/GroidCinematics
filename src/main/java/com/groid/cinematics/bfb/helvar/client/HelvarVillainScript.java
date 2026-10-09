package com.groid.cinematics.bfb.helvar.client;

import com.groid.cinematics.bfb.helvar.HelvarBeats;
import com.groid.cinematics.client.CineFx;
import com.groid.cinematics.client.CineScript;
import com.groid.cinematics.client.CineSound;
import com.groid.cinematics.client.SceneCtx;
import com.groid.cinematics.client.Shot;
import com.groid.cinematics.client.fx.CineRenderTypes;
import com.groid.cinematics.client.fx.Draw;
import com.groid.cinematics.client.fx.Ember;
import com.groid.cinematics.scene.VoiceBank;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import net.unusual.block_factorys_bosses.entity.boss.knight.UnderworldKnightEntity;
import org.jetbrains.annotations.Nullable;

import java.util.List;

import static com.groid.cinematics.bfb.helvar.client.HelvarFx.ramp;
import static com.groid.cinematics.bfb.helvar.client.HelvarFx.smooth;

/**
 * The Villain: the pack's opening (beats and the story: {@link HelvarBeats.Villain}). Helvar stands in the dark, far off, only
 * his visor alight. He warns you off; the camera drives in to his face; he says whose ledger your name goes in; the ledger
 * unrolls in his hand; the camera is torn back across the dark and he is small again. No music: the dark, a heartbeat, his
 * voice.
 */
public final class HelvarVillainScript implements CineScript, HelvarStage.Acting {
    private final HelvarBeats.Villain b = new HelvarBeats.Villain();
    @Nullable private List<HelvarFx.Entry> entries;
    private boolean started;
    /** The far camera at the start and the end: low, off to one side of his front. */
    private static final double FAR = 44, FAR_END = 74;

    @Nullable
    private UnderworldKnightEntity him(SceneCtx c) {
        return c.subject() instanceof UnderworldKnightEntity h ? h : null;
    }

    private Vec3 eyes(SceneCtx c) {
        UnderworldKnightEntity h = him(c);
        return h != null ? HelvarStage.eyes(h) : c.anchor.add(0, 6.2, 0);
    }

    private Vec3 chest(SceneCtx c) {
        UnderworldKnightEntity h = him(c);
        return h != null ? HelvarStage.chest(h) : c.anchor.add(0, 4.2, 0);
    }

    /** The ledger's top middle: held open before him, at his left. */
    private Vec3 ledgerTop(SceneCtx c) {
        UnderworldKnightEntity h = him(c);
        Vec3 hand = h != null ? HelvarStage.leftHand(h) : c.anchor.add(0, 3.4, 0);
        return hand.add(c.front.scale(1.0)).add(c.right.scale(-0.2)).add(0, 1.9, 0);
    }

    private float openK(float time) {
        return smooth(ramp(time, b.ledger, b.ledger + 40));
    }

    // ------------------------------------------------------------------ the camera

    @Override
    public @Nullable Shot shot(SceneCtx c) {
        int t = c.t();
        Vec3 a = c.anchor;
        Vec3 e = eyes(c);
        if (t < b.push) {
            // far off, low, creeping in; a long lens, so he is a small shape in a lot of dark
            float k = t / (float) b.push;
            Vec3 eye = c.at(FAR - 7 * k, 3.5 - 1.5 * k, 1.5 + 0.4 * k);
            return new Shot(eye, a.add(0, 4.9, 0), 40, 0, t == 0, true);
        }
        if (t < b.claim) {
            // driven in to his face: slow, then fast, then settling at the visor
            float k = (t - b.push) / (float) (b.claim - b.push);
            float s = smooth(smooth(k));
            Vec3 start = c.at(FAR - 7, 2.0, 1.9);
            Vec3 end = e.add(c.front.scale(3.9)).add(c.right.scale(0.5)).add(0, -0.3, 0);
            return new Shot(start.lerp(end, s), a.add(0, 4.9, 0).lerp(e, smooth(k * 1.6F > 1 ? 1 : k * 1.6F)), Mth.lerp(s, 40, 30), 0, t == b.push, true);
        }
        if (t < b.ledger) {
            // the visor, close; a breath nearer while he speaks
            float k = (t - b.claim) / (float) (b.ledger - b.claim);
            return new Shot(e.add(c.front.scale(3.9 - 0.7 * k)).add(c.right.scale(0.5 - 0.2 * k)).add(0, -0.3, 0), e, 30 - 3 * k, 0, false, true);
        }
        if (t < b.whip) {
            // down off the visor to the ledger as it unrolls, then still on the pair of them
            float k = smooth((t - b.ledger) / 34F);
            Vec3 look = e.lerp(chest(c).add(0, 2.2, 0), k * 0.8F);
            // then a slow creep in on the page while the last names are written
            float hold = ramp(t, b.ledger + 34, b.whip);
            Vec3 eye = e.add(c.front.scale(3.2 + 5.8 * k - 1.6 * hold)).add(c.right.scale(0.3 - 0.9 * k)).add(0, -0.3 - 0.2 * k, 0);
            return new Shot(eye, look.lerp(ledgerTop(c).add(0, -1.8, 0), 0.6F * hold), 27 + 12 * k - 4 * hold, 0, false, true);
        }
        // torn back: slow for two ticks, then gone
        float k = ramp(t, b.whip, b.far);
        float s = k * k * (3 - 2 * k);
        s = Mth.lerp(0.55F, k, s);
        Vec3 from = e.add(c.front.scale(9.0)).add(c.right.scale(-0.6)).add(0, -0.5, 0);
        Vec3 to = c.at(FAR_END, 5, 3.2);
        Vec3 eye = from.lerp(to, s);
        Vec3 look = chest(c).add(0, 2.2, 0).lerp(a.add(0, 4.6, 0), s);
        float slow = ramp(t, b.far, b.fade);
        eye = eye.add(c.right.scale(-1.5 * slow)).add(c.front.scale(3 * slow));
        return new Shot(eye, look, Mth.lerp(s, 39, 52), 0, false, true);
    }

    // ------------------------------------------------------------------ his body

    @Override
    public HelvarAnims.Frame frame(SceneCtx c, UnderworldKnightEntity e, float time) {
        // seated on his throne (his own seated pose); the head comes up to warn you, leans in to claim you, bows to his ledger
        HelvarAnims.Frame f = HelvarAnims.Frame.of("intro_animation", 0);
        float bowed = 1 - ramp(time, b.warn - 6, b.warn + 18);
        f.add("g_read", 0, 0.9F * bowed);
        f.add("g_present", 0, ramp(time, b.warn + 50, b.push) * (1 - ramp(time, b.push + 20, b.push + 50)));
        float claim = ramp(time, b.claim - 8, b.claim + 30) * (1 - ramp(time, b.ledger - 10, b.ledger + 10));
        f.add("g_toward", 0, claim);
        // the ledger: the left arm up, the book held, the head bowed over it
        float book = ramp(time, b.ledger - 6, b.ledger + 26);
        f.add("g_harvest", 0, book);
        f.add("g_read", 0, 0.8F * book);
        f.breathe(time, 0.9F);
        return f;
    }

    // ------------------------------------------------------------------ cues

    @Override
    public void tick(SceneCtx c, int t) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;
        RandomSource rnd = c.random(t);
        if (!started) {
            started = true;
            int l = b.ledger;
            entries = HelvarFx.entries(new int[]{l + 8, l + 14, l + 20, l + 26, l + 32, l + 46}, "You");
        }
        CineFx.vignette(0.55F);
        if (t == 0) {
            CineFx.fade(0, 1);
            CineSound.flat("minecraft:ambient.soul_sand_valley.mood", 0.8F, 0.55F);
            CineSound.flat("minecraft:ambient.basalt_deltas.mood", 0.6F, 0.5F);
            CineSound.flat("minecraft:ambient.cave", 0.8F, 0.5F);
        }
        // the dark breathing: a low moan every few seconds, and a distant shriek now and then
        if (t > 20 && t < b.fade && t % 70 == 35) CineSound.flat("minecraft:entity.wither.ambient", 0.22F, 0.35F + 0.1F * rnd.nextFloat());
        if (t > 40 && t < b.warn - 40 && t % 90 == 60) CineSound.flat("minecraft:ambient.soul_sand_valley.mood", 0.6F, 0.4F);
        if (t == b.push + 20) CineSound.flat("minecraft:entity.warden.sonic_charge", 0.45F, 0.6F);
        // the visor ignites
        if (t == b.warn - 30) {
            CineSound.flat("minecraft:block.respawn_anchor.charge", 0.45F, 0.5F);
            CineSound.flat("minecraft:block.beacon.activate", 0.35F, 0.45F);
        }
        if (t == b.warn) {
            // his voice, heavy: layered, with the dark answering under it
            CineSound.line(HelvarBeats.BANK, "v_warn", eyes(c), HelvarIntroScript.NAME, HelvarIntroScript.NAME_COLOR, VOICE_COPIES);
            CineSound.flat("minecraft:entity.warden.listening_angry", 0.7F, 0.5F);
            CineSound.flat("minecraft:entity.wither.ambient", 0.5F, 0.4F);
        }
        // the drive in: a heartbeat under it, quickening
        if (t >= b.push && t < b.claim) {
            float k = (t - b.push) / (float) (b.claim - b.push);
            int every = Math.round(Mth.lerp(k, 26, 14));
            if ((t - b.push) % every == 0) CineSound.flat("minecraft:entity.warden.heartbeat", 0.5F, 0.6F);
        }
        if (t == b.push) CineSound.flat("minecraft:entity.elder_guardian.curse", 0.25F, 0.4F);
        if (t == b.claim - 6) CineSound.flat("minecraft:block.beacon.deactivate", 0.5F, 0.4F);
        if (t == b.claim) {
            CineSound.line(HelvarBeats.BANK, "v_claim", eyes(c), HelvarIntroScript.NAME, HelvarIntroScript.NAME_COLOR, VOICE_COPIES);
            CineSound.flat("minecraft:entity.warden.roar", 0.5F, 0.45F);
            CineSound.flat("minecraft:entity.ender_dragon.growl", 0.5F, 0.4F);
        }
        // the ledger opens
        if (t == b.ledger - 4) CineSound.at("minecraft:item.book.page_turn", ledgerTop(c), 2F, 0.5F);
        if (t == b.ledger + 8) CineSound.at("minecraft:item.book.page_turn", ledgerTop(c), 2F, 0.45F);
        if (t == b.ledger + 20) CineSound.at("minecraft:block.enchantment_table.use", ledgerTop(c), 2F, 0.5F);
        if (t >= b.ledger && t < b.ledger + 50 && t % 3 == 0) {
            Vec3 p = ledgerTop(c).add(c.right.scale((rnd.nextFloat() - 0.5) * 3.2)).add(0, -rnd.nextFloat() * 3.8, 0);
            Ember.drift(p, new Vec3(0, 0.03 + rnd.nextFloat() * 0.03, 0), rnd.nextFloat() < 0.5F ? "minecraft:soul_fire_flame" : "minecraft:soul_" + rnd.nextInt(11),
                    26, 0.2F, 0xFFFFFF, 1);
        }
        if (t == b.ledger + 46) {
            // the last name goes in
            CineSound.at("minecraft:block.anvil.land", ledgerTop(c), 1.5F, 0.4F);
            CineFx.flash(0x9FF4FF, 0.12F, 0.05F);
        }
        // the whip
        if (t == b.whip - 2) CineSound.flat("minecraft:entity.ender_dragon.flap", 0.9F, 0.5F);
        if (t == b.whip) {
            CineSound.flat("minecraft:entity.warden.sonic_boom", 0.6F, 0.7F);
            CineSound.flat("minecraft:block.anvil.land", 0.5F, 0.45F);
            CineFx.shake(c.anchor, 80, 0.5F, 18);
            CineFx.flash(0x9FF4FF, 0.25F, 0.08F);
        }
        if (t >= b.whip && t < b.far) CineFx.blur(6F);
        if (t == b.whip + 4) CineSound.flat("minecraft:entity.wither.spawn", 0.35F, 0.5F);
        if (t == b.far + 6) CineSound.flat("minecraft:ambient.soul_sand_valley.mood", 0.7F, 0.45F);
        if (t == b.fade) CineFx.fade(1, 0.03F);
        // the air of the dark: soul-light drifting past him, near him only
        if (t % 3 == 0 && t < b.fade) {
            Vec3 p = c.at((rnd.nextDouble() - 0.4) * 12, (rnd.nextDouble() - 0.5) * 14, rnd.nextDouble() * 7);
            Ember.drift(p, new Vec3(0, 0.015 + rnd.nextDouble() * 0.02, 0), "minecraft:soul_fire_flame", 80, 0.12F, 0xFFFFFF, 0.5F);
        }
    }

    // ------------------------------------------------------------------ the world

    /** How brightly his visor burns: out, then lit as he stirs; swelling with his voice. */
    private float visor(SceneCtx c, float time) {
        float lit = smooth(ramp(time, b.warn - 26, b.warn - 2));
        float voice = Math.max(VoiceBank.level(HelvarBeats.BANK, "v_warn", time - b.warn), VoiceBank.level(HelvarBeats.BANK, "v_claim", time - b.claim));
        float flicker = 0.85F + 0.15F * Mth.sin(time * 0.7F) * Mth.sin(time * 0.23F);
        return lit * (0.55F + 0.45F * voice) * flicker;
    }

    /** His voice is stacked this many times: one sound tops out at full volume. */
    private static final int VOICE_COPIES = 3;

    private static final float THRONE_SCALE = 1.6F;
    private static final double THRONE_BACK = 0, THRONE_DOWN = 0;

    /** Nothing but him: a black floor at his feet and a black box round the whole stage (the ground, the sky, everything else gone). */
    private static void blackout(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, Vec3 a) {
        var vc = buffers.getBuffer(net.minecraft.client.renderer.RenderType.debugQuads());
        int k = 0xFF000000;
        double r = 150, y0 = a.y + 0.02, y1 = a.y + r;
        Vec3 f00 = new Vec3(a.x - r, y0, a.z - r), f10 = new Vec3(a.x + r, y0, a.z - r), f11 = new Vec3(a.x + r, y0, a.z + r), f01 = new Vec3(a.x - r, y0, a.z + r);
        Vec3 c00 = f00.add(0, y1 - y0, 0), c10 = f10.add(0, y1 - y0, 0), c11 = f11.add(0, y1 - y0, 0), c01 = f01.add(0, y1 - y0, 0);
        Draw.quad(vc, pose, cam, f00, f10, f11, f01, k, k, k, k);
        Draw.quad(vc, pose, cam, c00, c10, c11, c01, k, k, k, k);
        Draw.quad(vc, pose, cam, f00, f10, c10, c00, k, k, k, k);
        Draw.quad(vc, pose, cam, f10, f11, c11, c10, k, k, k, k);
        Draw.quad(vc, pose, cam, f11, f01, c01, c11, k, k, k, k);
        Draw.quad(vc, pose, cam, f01, f00, c00, c01, k, k, k, k);
        buffers.endBatch(net.minecraft.client.renderer.RenderType.debugQuads());
    }

    @Override
    public void render(SceneCtx c, PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float partial) {
        float time = c.time(partial);
        Vec3 a = c.anchor;
        Vec3 e = eyes(c);
        blackout(pose, buffers, cam, a);
        // his throne, barely lit
        HelvarFx.throne(pose, buffers, cam, a.add(c.front.scale(1.5 * THRONE_SCALE + THRONE_BACK)).add(0, THRONE_DOWN, 0), c.front, THRONE_SCALE, 1, 0);
        float v = visor(c, time);
        float near = 1 - ramp(time, b.push, b.claim);
        // his visor: two cold points, and the glow they make on his own face
        if (v > 0) {
            Vec3 side = c.right.scale(0.34);
            Vec3 front = c.front.scale(0.45);
            HelvarFx.light(pose, buffers, cam, e.add(front).add(side), 0.5F + 0.4F * near, HelvarFx.argbA(0x7FE8FF, 0.9F * v), HelvarFx.FLARE, 0);
            HelvarFx.light(pose, buffers, cam, e.add(front).subtract(side), 0.5F + 0.4F * near, HelvarFx.argbA(0x7FE8FF, 0.9F * v), HelvarFx.FLARE, 0);
            HelvarFx.light(pose, buffers, cam, e.add(front), 2.6F, HelvarFx.argbA(0x38B8FF, 0.22F * v), HelvarFx.GLOW, 0);
            buffers.endBatch();
        }
        // the barest rim of cold light behind him, so the shape of him can be made out and no more
        float rim = smooth(ramp(time, 10, b.warn)) * (1 - ramp(time, b.push + 30, b.claim));
        float after = ramp(time, b.whip, b.far);
        float shape = Math.max(rim, 1.2F * after);
        if (shape > 0) {
            Vec3 back = a.add(c.front.scale(-0.5)).add(0, 4.2, 0);
            HelvarFx.light(pose, buffers, cam, back, 9F, HelvarFx.argbA(0x1C6CB0, 0.17F * shape), HelvarFx.GLOW, 0);
            HelvarFx.light(pose, buffers, cam, a.add(0, 0.3, 0), 6F, HelvarFx.argbA(0x38B8FF, 0.07F * shape), HelvarFx.GLOW, 0);
            buffers.endBatch();
        }
        // the ledger, open in his hand: the page unrolling, the names writing
        float open = openK(time);
        if (entries != null && open > 0) {
            float alpha = open * (1 - 0.4F * ramp(time, b.whip, b.far));
            HelvarFx.ledger(pose, buffers, cam, ledgerTop(c), c.front, open, alpha, entries, time);
            Vec3 mid = ledgerTop(c).add(0, -2.0 * open, 0);
            HelvarFx.light(pose, buffers, cam, mid, 4.2F, HelvarFx.argbA(0x38E8FF, 0.22F * open), HelvarFx.GLOW, 0);
            buffers.endBatch();
        }
        // the ground pulsing once under him as the whip begins
        float age = time - b.whip;
        if (age > 0 && age < 30) {
            var g = buffers.getBuffer(CineRenderTypes.glow());
            double r = 1.5 + age * 1.1;
            Draw.ring(g, pose, cam, a.add(0, 0.1, 0), r, r + 1.0, 64, Draw.argb(0.5F * (1 - age / 30F), 0.5F, 0.9F, 1F), Draw.argb(0, 0.2F, 0.5F, 1F));
            buffers.endBatch(CineRenderTypes.glow());
        }
    }

    @Override
    public @Nullable Fog fog(SceneCtx c, float partial) {
        float time = c.time(partial);
        // the dark closes in on everything but him; opens a little for the face
        float far = 62 - 16 * ramp(time, b.push, b.claim) + 30 * ramp(time, b.whip, b.far);
        return new Fog(1, far, 0.004F, 0.008F, 0.014F);
    }

    @Override
    public void end(SceneCtx c) {
        CineFx.vignette(0);
        CineFx.fade(0, 1);
    }
}
