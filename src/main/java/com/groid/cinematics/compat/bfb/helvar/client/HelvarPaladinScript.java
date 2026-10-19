package com.groid.cinematics.compat.bfb.helvar.client;

import com.groid.cinematics.cinema.client.CineFx;
import com.groid.cinematics.cinema.client.CineScript;
import com.groid.cinematics.cinema.client.CineSound;
import com.groid.cinematics.cinema.client.SceneCtx;
import com.groid.cinematics.cinema.client.Shot;
import com.groid.cinematics.cinema.fx.CineRenderTypes;
import com.groid.cinematics.cinema.fx.Draw;
import com.groid.cinematics.cinema.fx.Ember;
import com.groid.cinematics.cinema.scene.VoiceBank;
import com.groid.cinematics.compat.bfb.helvar.HelvarBeats;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.fml.ModList;
import net.unusual.block_factorys_bosses.entity.boss.knight.UnderworldKnightEntity;
import org.jetbrains.annotations.Nullable;

import static com.groid.cinematics.compat.bfb.helvar.client.HelvarFx.ramp;
import static com.groid.cinematics.compat.bfb.helvar.client.HelvarFx.smooth;

/**
 * The Paladin's End: the opening for a pack whose Possessed Paladin is dead (beats and the story: {@link HelvarBeats.Paladin}). The
 * Watcher's stage. His memory, played out from his throne: the paladin who held his castle against him, held up by the throat in his true
 * armour, kicking; the verdict; the seal; the man going out of the armour and the possessed thing dropped to its knees before the throne.
 * Then the memory goes out, and he knows: the paladin is dead, his page is empty, your name goes on it. No music: the dark, his voice.
 */
public final class HelvarPaladinScript implements CineScript, HelvarStage.Acting {
    private final HelvarBeats.Paladin b = new HelvarBeats.Paladin();
    private static final double FAR = 40;
    private static final int BLUE = 0x38B8FF, GOLD = 0xE8C57A;
    private static final int VOICE_COPIES = 3;
    private static final boolean LEGENDARY = ModList.get().isLoaded("legendary_monsters");
    private static final String[] LINES = {"w_castle", "w_armour", "w_killed", "w_page", "w_name", "w_next"};

    /** Where the paladin was let go (his feet then), held so the fall does not follow the arm down. */
    @Nullable
    private Vec3 letGo;

    @Nullable
    private UnderworldKnightEntity him(SceneCtx c) {
        return c.subject() instanceof UnderworldKnightEntity h ? h : null;
    }

    private Vec3 eyes(SceneCtx c) {
        UnderworldKnightEntity h = him(c);
        return h != null ? HelvarStage.eyes(h) : c.anchor.add(0, 6.2, 0);
    }

    private static float yawToward(Vec3 dir) {
        return (float) (Mth.atan2(dir.z, dir.x) * Mth.RAD_TO_DEG) - 90F;
    }

    // ------------------------------------------------------------------ the memory

    /** His hand at the paladin's throat: the drawn bone, or where it would be. */
    private Vec3 hand(SceneCtx c) {
        Vec3 guess = c.at(2.6, 0.6, 4.6);
        UnderworldKnightEntity h = him(c);
        Vec3 p = h != null ? HelvarStage.at(h, "left_hand") : null;
        return p != null && p.distanceToSqr(guess) < 25 ? p : guess;
    }

    /** How much of the memory is there at all. */
    private float memory(float time) {
        return smooth(ramp(time, 0, 24)) * (1 - smooth(ramp(time, b.back, b.back + 44)));
    }

    /** His grip: closed on the throat until the hand opens. */
    private float grip(float time) {
        return 1 - smooth(ramp(time, b.drop - 2, b.drop + 16));
    }

    /** The paladin's feet: hung from the hand by his throat; let go, dropped to the floor before the throne. */
    private Vec3 paladinFeet(SceneCtx c, float time) {
        Vec3 h = hand(c);
        Vec3 hung = new Vec3(h.x, h.y - com.groid.cinematics.compat.legendary.paladin.client.PaladinVision.NECK, h.z).add(c.front.scale(0.35));
        if (time < b.drop) {
            letGo = null;
            return hung;
        }
        if (letGo == null) letGo = hung;
        float fall = ramp(time, b.drop, b.drop + 7);
        return new Vec3(letGo.x, Mth.lerp(fall * fall, letGo.y, c.anchor.y), letGo.z);
    }

    private float squirm(float time) {
        // fighting the hand; wild as the seal stamps; gone with the man
        float base = 0.75F + 0.25F * Mth.sin(time * 0.21F);
        float seized = 1.8F * ramp(time, b.seal, b.seal + 3) * (1 - ramp(time, b.seal + 6, b.turn));
        return Math.max(base * (1 - ramp(time, b.seal, b.seal + 2)), seized) * (1 - ramp(time, b.turn - 4, b.turn + 4));
    }

    // ------------------------------------------------------------------ the camera

    @Override
    public @Nullable Shot shot(SceneCtx c) {
        int t = c.t();
        Vec3 a = c.anchor;
        Vec3 e = eyes(c);
        Vec3 throat = hand(c);
        int talk = b.castle + HelvarBeats.len("w_castle", 50) + 12;
        if (t < talk) {
            // low and to the side: the knight held up off the floor before the throne, his feet kicking over nothing; creeping in
            float k = t / (float) talk;
            Vec3 eye = c.at(15 - 3 * k, 6.5 - 1.0 * k, 1.6 + 0.3 * k);
            return new Shot(eye, throat.add(0, -0.8, 0).lerp(e, 0.25), 50 - 4 * k, 0, t == 0, true);
        }
        if (t < b.seal) {
            // closer, from his other side: the visor over the paladin it is passing sentence on
            float k = smooth((t - talk) / (float) (b.seal - talk));
            Vec3 eye = c.at(8.5 - 1.0 * k, -5.5 + 0.6 * k, 4.4);
            return new Shot(eye, throat.add(0, -0.4, 0).lerp(e, 0.45 + 0.1 * k), 44 - 6 * k, 0, false, true);
        }
        if (t < b.drop + 12) {
            // the seal, the man going out of the armour, the drop: wide, still
            float k = (t - b.seal) / (float) (b.drop + 12 - b.seal);
            Vec3 eye = c.at(15 + 1.0 * k, 3.5, 2.6);
            Vec3 look = throat.add(0, -1.2, 0).lerp(c.at(3.0, 0.6, 1.6), smooth(ramp(t, b.drop, b.drop + 10)));
            return new Shot(eye, look, 48, 0, false, true);
        }
        if (t < b.killed) {
            // drawn back across the dark from the kneeling armour to the throne
            float k = smooth((t - b.drop - 12) / (float) (b.killed - b.drop - 12));
            Vec3 from = c.at(16, 3.5, 2.6);
            Vec3 to = c.at(FAR - 6, -3.2, 2.6);
            Vec3 look = c.at(3.0, 0.6, 1.6).lerp(a.add(0, 4.6, 0), k);
            return new Shot(from.lerp(to, k), look, Mth.lerp(k, 48, 42), 0, false, true);
        }
        if (t < b.page) {
            // the throne from the far dark, creeping in
            float k = (t - b.killed) / (float) (b.page - b.killed);
            return new Shot(c.at(FAR - 6 - 8 * k, -3.2 + 3.2 * k, 2.6 - 0.5 * k), a.add(0, 4.9, 0), 42 - 2 * k, 0, false, true);
        }
        if (t < b.name) {
            // across to his side, low: the profile of the visor
            float k = smooth((t - b.page) / (float) (b.name - b.page));
            Vec3 eye = c.at(12 - 3 * k, 9.5 - 1.8 * k, 1.2);
            return new Shot(eye, e.add(0, -0.3, 0), 36 - 4 * k, 0, false, true);
        }
        if (t < b.next) {
            // driven in to the visor while he promises your name
            float k = smooth(smooth((t - b.name) / (float) (b.next - b.name)));
            Vec3 start = c.at(12, -0.6, 2.2);
            Vec3 end = e.add(c.front.scale(3.6)).add(c.right.scale(0.4)).add(0, -0.3, 0);
            return new Shot(start.lerp(end, k), a.add(0, 4.8, 0).lerp(e, k), Mth.lerp(k, 46, 30), 0, false, true);
        }
        // his face, close, turned on you; a last slow push while he says it
        float k = smooth(ramp(t, b.next, b.end));
        Vec3 from = e.add(c.front.scale(3.6)).add(c.right.scale(0.4)).add(0, -0.3, 0);
        Vec3 to = e.add(c.front.scale(2.4)).add(c.right.scale(0.1)).add(0, -0.15, 0);
        return new Shot(from.lerp(to, k), e, Mth.lerp(k, 30, 24), 0, false, true);
    }

    // ------------------------------------------------------------------ his body on the throne

    @Override
    public HelvarAnims.Frame frame(SceneCtx c, UnderworldKnightEntity e, float time) {
        // seated: the left hand out at the paladin's throat, the arm jolted by his kicks, leaning in on the seal; let go, the head bows
        // over the memory; it comes up to speak, and turns on you at the last
        float grip = grip(time);
        float sq = squirm(time);
        float lean = smooth(ramp(time, b.seal - 6, b.seal + 2)) * (1 - smooth(ramp(time, b.turn, b.drop)));
        HelvarAnims.Frame f = HelvarAnims.Frame.of("intro_animation", 0);
        f.add("g_harvest", 0, grip);
        f.turn("arm_L", grip * (12 + 3 * sq * Mth.sin(time * 1.1F)), 0, grip * 2 * sq * Mth.sin(time * 0.8F));
        f.turn("chest", 6 * lean, 0, 0).turn("head", 8 * lean, 0, 0);
        float bowed = ramp(time, b.drop + 10, b.back + 20) * (1 - ramp(time, b.killed - 10, b.killed + 14));
        f.add("g_read", 0, 0.9F * bowed);
        f.add("g_toward", 0, ramp(time, b.name - 10, b.name + 20));
        f.add("g_present", 0, ramp(time, b.next - 14, b.next + 6));
        f.breathe(time, 0.9F);
        return f;
    }

    // ------------------------------------------------------------------ cues

    @Override
    public void tick(SceneCtx c, int t) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;
        RandomSource rnd = c.random(t);
        CineFx.vignette(0.55F);
        Vec3 throat = hand(c);
        if (t == 0) {
            CineFx.fade(0, 1);
            CineSound.flat("minecraft:ambient.soul_sand_valley.mood", 0.8F, 0.55F);
            CineSound.flat("minecraft:ambient.basalt_deltas.mood", 0.6F, 0.5F);
            CineSound.flat("minecraft:ambient.cave", 0.8F, 0.5F);
        }
        // the paladin fighting the hand: armour scraping, a choked breath, his heels finding nothing
        if (t < b.seal && t % 9 == (t / 9) % 3) {
            CineSound.flat("minecraft:item.armor.equip_iron", 0.35F + 0.15F * rnd.nextFloat(), 0.55F + 0.2F * rnd.nextFloat());
            if (rnd.nextInt(3) == 0) CineSound.flat("minecraft:entity.player.hurt_drown", 0.22F, 0.55F + 0.1F * rnd.nextFloat());
        }
        if (t == 30 || t == b.armour - 16) CineSound.flat("minecraft:block.chain.break", 0.25F, 0.5F);
        if (t == b.castle) say(c, "w_castle", 0);
        if (t == b.armour) say(c, "w_armour", 0);
        // the seal
        if (t == b.seal - 10) CineSound.flat("minecraft:entity.warden.sonic_charge", 0.4F, 0.55F);
        if (t == b.seal) {
            CineSound.flat("minecraft:entity.elder_guardian.curse", 0.45F, 0.45F);
            CineSound.flat("minecraft:block.beacon.deactivate", 0.6F, 0.45F);
            CineSound.flat("minecraft:entity.wither.hurt", 0.25F, 0.5F);
            CineFx.flash(0x9FF4FF, 0.3F, 0.12F);
            CineFx.shake(throat, 40, 0.4F, 10);
        }
        if (t > b.seal && t < b.turn && t % 3 == 0) CineSound.flat("minecraft:item.armor.equip_netherite", 0.4F, 0.45F + 0.2F * rnd.nextFloat());
        // the man going out of the armour
        if (t == b.turn) {
            CineSound.flat("minecraft:particle.soul_escape", 1F, 0.5F);
            CineSound.flat("minecraft:block.sculk_shrieker.shriek", 0.22F, 0.45F);
            CineSound.flat("minecraft:block.respawn_anchor.deplete", 0.5F, 0.5F);
        }
        if (t >= b.turn && t < b.turn + 30 && t % 2 == 0) {
            Vec3 chest = throat.add(0, -0.9, 0).add(c.front.scale(0.35));
            Ember.drift(chest.add((rnd.nextDouble() - 0.5) * 0.8, (rnd.nextDouble() - 0.5) * 1.2, (rnd.nextDouble() - 0.5) * 0.8),
                    new Vec3(0, 0.04 + rnd.nextFloat() * 0.03, 0), "minecraft:soul_fire_flame", 40, 0.18F, 0xFFF3C4, 0.8F);
        }
        // let go: the armour falls to its knees
        if (t == b.drop - 2) CineSound.flat("minecraft:entity.iron_golem.step", 0.5F, 0.5F);
        if (t == b.drop + 7) {
            CineSound.flat("minecraft:block.anvil.land", 0.4F, 0.45F);
            CineSound.flat("minecraft:entity.generic.big_fall", 0.6F, 0.5F);
            CineFx.shake(throat, 40, 0.25F, 6);
        }
        if (t == b.back) CineSound.flat("minecraft:block.beacon.deactivate", 0.4F, 0.4F);
        // back on the throne, now: the visor coming up again, and he knows
        if (t == b.killed - 30) {
            CineSound.flat("minecraft:block.respawn_anchor.charge", 0.45F, 0.5F);
            CineSound.flat("minecraft:block.beacon.activate", 0.35F, 0.45F);
        }
        if (t == b.killed) say(c, "w_killed", 0);
        if (t == b.page) {
            say(c, "w_page", 0);
            CineSound.flat("minecraft:entity.warden.listening_angry", 0.5F, 0.5F);
        }
        if (t == b.page + 6) CineSound.flat("minecraft:item.book.page_turn", 0.9F, 0.5F);
        if (t == b.name) say(c, "w_name", 0);
        if (t >= b.name && t < b.next) {
            float k = (t - b.name) / (float) (b.next - b.name);
            int every = Math.round(Mth.lerp(k, 28, 14));
            if ((t - b.name) % every == 0) CineSound.flat("minecraft:entity.warden.heartbeat", 0.5F, 0.6F);
        }
        if (t == b.next - 8) CineSound.flat("minecraft:entity.elder_guardian.curse", 0.3F, 0.4F);
        if (t == b.next) say(c, "w_next", 1);
        if (t == b.next + 4) CineFx.flash(0x9FF4FF, 0.12F, 0.05F);
        if (t == b.fade) CineFx.fade(1, 0.03F);
        // the air of the dark
        if (t % 3 == 0 && t < b.fade) {
            Vec3 p = c.at((rnd.nextDouble() - 0.4) * 22, (rnd.nextDouble() - 0.5) * 22, rnd.nextDouble() * 9);
            Ember.drift(p, new Vec3(0, 0.015 + rnd.nextDouble() * 0.02, 0), "minecraft:soul_fire_flame", 80, 0.12F, 0xFFFFFF, 0.5F);
        }
    }

    /** {@code extra} more copies on top: the last line must carry over the dark. */
    private void say(SceneCtx c, String line, int extra) {
        CineSound.line(HelvarBeats.BANK, line, eyes(c), HelvarIntroScript.NAME, HelvarIntroScript.NAME_COLOR, VOICE_COPIES + extra);
    }

    // ------------------------------------------------------------------ the world

    private float visor(float time) {
        // lit through the memory, dimmed while it goes out, lit again for you
        float lit = smooth(ramp(time, 8, 30)) * (1 - 0.75F * ramp(time, b.drop + 10, b.back + 10) * (1 - ramp(time, b.killed - 26, b.killed - 2)));
        int[] at = {b.castle, b.armour, b.killed, b.page, b.name, b.next};
        float voice = 0;
        for (int i = 0; i < LINES.length; i++) voice = Math.max(voice, VoiceBank.level(HelvarBeats.BANK, LINES[i], time - at[i]));
        float flicker = 0.85F + 0.15F * Mth.sin(time * 0.7F) * Mth.sin(time * 0.23F);
        float last = 1 + 0.6F * ramp(time, b.next, b.next + 6) * (1 - ramp(time, b.fade - 10, b.fade + 20));
        return lit * (0.55F + 0.45F * voice) * flicker * last;
    }

    @Override
    public void render(SceneCtx c, PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float partial) {
        float time = c.time(partial);
        Vec3 a = c.anchor;
        Vec3 e = eyes(c);
        HelvarWatcherScript.blackout(pose, buffers, cam, a);
        float v = visor(time);
        float near = 1 - ramp(time, b.name, b.next);
        if (v > 0) {
            Vec3 side = c.right.scale(0.34);
            Vec3 front = c.front.scale(0.45);
            HelvarFx.light(pose, buffers, cam, e.add(front).add(side), 0.5F + 0.4F * near, HelvarFx.argbA(0x7FE8FF, 0.9F * Math.min(1, v)), HelvarFx.FLARE, 0);
            HelvarFx.light(pose, buffers, cam, e.add(front).subtract(side), 0.5F + 0.4F * near, HelvarFx.argbA(0x7FE8FF, 0.9F * Math.min(1, v)), HelvarFx.FLARE, 0);
            HelvarFx.light(pose, buffers, cam, e.add(front), 2.6F, HelvarFx.argbA(BLUE, 0.22F * v), HelvarFx.GLOW, 0);
            buffers.endBatch();
        }
        // the barest rim of cold light behind him: the shape of him, no more
        HelvarFx.light(pose, buffers, cam, a.add(c.front.scale(-0.5)).add(0, 4.2, 0), 9F, HelvarFx.argbA(0x1C6CB0, 0.15F), HelvarFx.GLOW, 0);
        HelvarFx.light(pose, buffers, cam, a.add(0, 0.3, 0), 6F, HelvarFx.argbA(BLUE, 0.06F), HelvarFx.GLOW, 0);
        buffers.endBatch();
        renderMemory(c, pose, buffers, cam, partial, time);
    }

    /** The paladin, remembered: in his castle's gold going grey, the possessed armour left in his place. */
    private void renderMemory(SceneCtx c, PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float partial, float time) {
        float mem = memory(time);
        if (mem <= 0.01F) return;
        Vec3 pf = paladinFeet(c, time);
        float justice = 1 - smooth(ramp(time, b.turn - 6, b.turn + 24));
        float limp = smooth(ramp(time, b.turn - 4, b.turn + 10));
        float kneel = smooth(ramp(time, b.drop + 5, b.drop + 16));
        int man = HelvarFx.lerp(0xFFF3D8, 0xD8E8F4, ramp(time, b.castle, b.seal));
        if (LEGENDARY) {
            // facing his killer on the throne
            com.groid.cinematics.compat.legendary.paladin.client.PaladinVision.draw(pf, yawToward(c.front.scale(-1)), justice, man, 0xB8D4F0, mem,
                    1F, squirm(time), limp, kneel, time, pose, buffers, cam, partial);
            buffers.endBatch(CineRenderTypes.glow());
        }
        // the seal on his breastplate, and on the floor under him
        float stamp = smooth(ramp(time, b.seal - 2, b.seal + 6)) * (1 - ramp(time, b.back - 10, b.back + 30));
        if (stamp > 0.01F) {
            Vec3 chest = pf.add(0, kneel > 0.5F ? 1.3 : 1.6, 0).add(c.front.scale(0.15));
            float burst = 1 + 1.6F * (1 - ramp(time, b.seal, b.seal + 12));
            HelvarFx.light(pose, buffers, cam, chest, 0.9F * burst, HelvarFx.argbA(0xBFF4FF, 0.9F * stamp * mem), HelvarFx.FLARE, time * 0.05F);
            HelvarFx.light(pose, buffers, cam, chest, 3.2F * burst, HelvarFx.argbA(BLUE, 0.35F * stamp * mem), HelvarFx.GLOW, 0);
            buffers.endBatch();
            Vec3 floor = new Vec3(pf.x, c.anchor.y, pf.z);
            HelvarFx.sigil(pose, buffers, cam, floor, c.front, 2.6, stamp * mem * ramp(time, b.seal, b.seal + 30), time);
            buffers.endBatch(CineRenderTypes.glow());
        }
        // his castle's last light on him, going out with the man
        float gold = mem * justice;
        if (gold > 0.01F) {
            HelvarFx.light(pose, buffers, cam, pf.add(0, 1.4, 0), 3.6F, HelvarFx.argbA(GOLD, 0.16F * gold), HelvarFx.GLOW, 0);
            buffers.endBatch();
        }
        // a pool of cold light on the floor before the throne, so the memory has somewhere to stand
        int pool = HelvarFx.argbA(0x1C6CB0, 0.10F * mem);
        Draw.ring(buffers.getBuffer(CineRenderTypes.glow()), pose, cam, new Vec3(pf.x, c.anchor.y + 0.04, pf.z), 0.2, 5.0, 48, pool, pool & 0xFFFFFF);
        buffers.endBatch(CineRenderTypes.glow());
    }

    @Override
    public @Nullable Fog fog(SceneCtx c, float partial) {
        float time = c.time(partial);
        // the dark closes in on everything but his throne; opens a little for his face
        float far = 66 - 14 * ramp(time, b.name, b.next);
        return new Fog(1, far, 0.004F, 0.008F, 0.014F);
    }

    @Override
    public void end(SceneCtx c) {
        CineFx.vignette(0);
        CineFx.fade(0, 1);
    }
}
