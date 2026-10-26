package com.groid.cinematics.compat.bfb.helvar.client;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.compat.bfb.helvar.HelvarBeats;
import com.groid.cine.client.CineFx;
import com.groid.cine.client.CineHud;
import com.groid.cine.client.CineScript;
import com.groid.cine.client.CineSound;
import com.groid.cine.client.SceneCtx;
import com.groid.cine.client.Shot;
import com.groid.cine.fx.CineRenderTypes;
import com.groid.cine.fx.Draw;
import com.groid.cine.fx.Ember;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import net.unusual.block_factorys_bosses.entity.boss.knight.UnderworldKnightEntity;
import org.jetbrains.annotations.Nullable;

import java.util.List;

import static com.groid.cinematics.compat.bfb.helvar.client.HelvarFx.ramp;
import static com.groid.cinematics.compat.bfb.helvar.client.HelvarFx.smooth;

/**
 * The Ledger: you walk into Helvar's hall (beats and the story: {@link HelvarBeats.Intro}). He tells it from his throne
 * (Block Factory's own seated pose, with gestures laid over it, our camera); then Block Factory's own intro plays whole with
 * its own camera: the dead challenger, the thrown sword, the leap, his rise, his blade levelled in your face.
 */
public final class HelvarIntroScript implements CineScript, HelvarStage.Acting {
    static final Component NAME = Component.translatable("cine.groidcinematics.helvar.name");
    static final int NAME_COLOR = 0x7FE8FF;
    static final String KNIGHT = "block_factorys_bosses:soul_knight_wither_skeleton";
    static final String IGNIS = "cataclysm:ignis", WARD = "cataclysm:netherite_monstrosity", VILLAGER = "minecraft:villager";

    private final HelvarBeats.Intro b = new HelvarBeats.Intro();
    private final HelvarFx.Candles candles = new HelvarFx.Candles();
    @Nullable private List<HelvarFx.Entry> entries;
    @Nullable private Vec3 player;
    private boolean started;
    /** Block Factory's camera as last seen (held through the hand-off). */
    @Nullable private Vec3[] lastCam;
    /** Where the dead challenger fell (his own intro's skeleton), and the page his soul is written into. */
    @Nullable private Vec3 slain;
    @Nullable private List<HelvarFx.Entry> slainEntries;
    /** The ledger hangs where it was when his throne scene began. */
    @Nullable private Vec3 ledgerAt;

    // ------------------------------------------------------------------ where things are

    @Nullable
    private UnderworldKnightEntity him(SceneCtx c) {
        return c.subject() instanceof UnderworldKnightEntity h ? h : null;
    }

    private Vec3 head(SceneCtx c) {
        UnderworldKnightEntity h = him(c);
        return h != null ? HelvarStage.head(h) : c.at(-19, 0, 12);
    }

    private Vec3 eyes(SceneCtx c) {
        UnderworldKnightEntity h = him(c);
        return h != null ? HelvarStage.eyes(h) : c.at(-19, 0, 12);
    }

    private Vec3 hand(SceneCtx c) {
        UnderworldKnightEntity h = him(c);
        return h != null ? HelvarStage.leftHand(h) : c.at(-18, -1, 10);
    }

    /** The ledger's top middle: before him on his throne, at his left. */
    private Vec3 ledgerTop(SceneCtx c) {
        if (ledgerAt == null) {
            UnderworldKnightEntity h = him(c);
            Vec3 chest = h != null ? HelvarStage.at(h, "chest") : null;
            if (chest == null) return c.at(-15, 1.7, 11);
            ledgerAt = chest.add(c.front.scale(3.2)).add(c.right.scale(-1.7)).add(0, 1.3, 0);
        }
        return ledgerAt;
    }

    private Vec3 ledgerMid(SceneCtx c) {
        return ledgerTop(c).add(0, -2.0, 0);
    }

    /** Where the player stood when he woke (each viewer: themselves). */
    private Vec3 you(SceneCtx c) {
        if (player == null) {
            var p = Minecraft.getInstance().player;
            player = p != null ? p.position() : c.at(20, 0, 0);
        }
        return player;
    }

    /** The Fire King's throne, risen out of the floor of the hall below his own, facing you; its scale. */
    static final float THRONE_SCALE = 1.5F;
    static final float IGNIS_SCALE = 1.45F;

    private Vec3 kingThrone(SceneCtx c) {
        return c.at(11, 0, 0);
    }

    /** The Fire King, on that throne's seat. */
    private Vec3 ignisAt(SceneCtx c) {
        return HelvarFx.throneSeat(kingThrone(c), c.front, THRONE_SCALE).add(0, -0.4, 0);
    }

    /** The warden of his cage, beside it, its face to the aisle. */
    private Vec3 wardAt(SceneCtx c) {
        return c.at(12, -9.5, 0);
    }

    /** His teacher's eyes: high in the dark over and behind his throne. */
    private Vec3 teacher(SceneCtx c) {
        return c.at(-24, 0, 22);
    }

    /** His dead: three ranks down each side of the hall, knights and soul skeletons. */
    static final int KEPT = 48;
    static final String SOUL_SKELETON = "block_factorys_bosses:soul_skeleton";

    private Vec3 kept(SceneCtx c, int i) {
        int side = i % 2 == 0 ? 1 : -1;
        int rank = (i / 2) % 3;
        int file = i / 6;
        return c.at(2.5 + file * 3.6 + rank * 1.2, side * (4.6 + rank * 3.0), 0);
    }

    /** The order they rise in: nearest the aisle and nearest him first. */
    private static int keptOrder(int i) {
        return (i / 6) * 3 + (i / 2) % 3;
    }

    private static float yawOf(Vec3 d) {
        return (float) (Mth.atan2(d.z, d.x) * Mth.RAD_TO_DEG) - 90F;
    }

    // ------------------------------------------------------------------ the camera

    @Override
    public @Nullable Shot shot(SceneCtx c) {
        int t = c.t();
        UnderworldKnightEntity h = him(c);
        if (t >= b.walkin) {
            // his own intro whole, with its own camera
            // (held where it ends: under the title his body eases into his own stance, which has no camera in it)
            if (h != null && t < b.title + 30) {
                Vec3[] cam = HelvarStage.bfbCamera(h);
                if (cam != null) lastCam = cam;
            }
            if (lastCam != null) return new Shot(lastCam[0], lastCam[1], t >= b.throne ? 60 : 66, 0, t == b.walkin, true);
            return new Shot(c.at(14, 3, 4), head(c), 60, t == b.walkin);
        }
        Vec3 he = head(c), hd = hand(c);
        if (t < b.hold - 4) {
            // from you, up the dark aisle to the throne in the apse
            float k = smooth(t / (float) (b.hold - 4));
            Vec3 eye = you(c).add(0, 2.2 + 5 * k, 0).lerp(c.at(2, 3, 8), 0.55 * k);
            return new Shot(eye, he.add(0, -1, 0), 62 - 10 * k, t == 0);
        }
        if (t < b.pull) {
            // the soul writhing in his hand
            float k = smooth((t - b.hold) / (float) (b.pull - b.hold));
            return new Shot(he.add(c.front.scale(8.5 - 1.5 * k)).add(c.right.scale(2.5)).add(0, 3.6, 0), hd.lerp(he, 0.4), 46, 0, t == b.hold - 4);
        }
        if (t < b.orion) {
            // torn out of his hand into the page
            Vec3 m = ledgerMid(c), mid = m.lerp(hd, 0.5);
            float k = smooth((t - b.pull) / (float) (b.orion - b.pull));
            return new Shot(he.add(c.front.scale(7.5)).add(c.right.scale(-2)).add(0, 4.2, 0), mid.lerp(m, k), 50, 0, t == b.pull);
        }
        if (t < b.scylla) {
            // the page
            Vec3 m = ledgerMid(c);
            return new Shot(m.add(c.front.scale(3.4)).add(0, 2.2, 0), m.add(0, 0.2, 0), 46, 0, t == b.orion);
        }
        if (t < b.there) {
            float k = smooth((t - b.scylla) / (float) (b.there - b.scylla));
            return new Shot(he.add(c.front.scale(7 + k)).add(c.right.scale(3.5)).add(0, 3.2, 0), he.add(0, -0.8, 0), 46, 0, t == b.scylla);
        }
        if (t < b.candles) {
            // he looks up from the page, down the hall at you: his visor, close. "There you are. I have been expecting you."
            Vec3 e = eyes(c);
            float k = (t - b.there) / (float) (b.candles - b.there);
            return new Shot(e.add(c.front.scale(4.2 - 0.6 * k)).add(0, -0.4, 0), e, 38, 0, t == b.there);
        }
        if (t < b.name) {
            // "Every candle you lit in my Sanctums... I felt it.": low in the hall, the soul candles down both sides, him at the end of them
            float k = smooth((t - b.candles) / (float) (b.name - b.candles));
            return new Shot(c.at(13 - 2.5 * k, -3.2, 1.7), he.add(0, -0.6, 0), 60 - 6 * k, 0, t == b.candles);
        }
        if (t < b.you) {
            // "...and told me your name.": back on the page, where your name is about to be written
            Vec3 m = ledgerMid(c);
            float k = smooth((t - b.name) / (float) (b.you - b.name));
            return new Shot(m.add(c.front.scale(3.6 - 0.6 * k)).add(c.right.scale(0.8)).add(0, 2.2, 0), m.add(0, 0.2, 0), 44, 0, t == b.name);
        }
        if (t < b.iam) {
            // and to you, closer still, from the side
            Vec3 e = eyes(c);
            float k = (t - b.you) / (float) (b.iam - b.you);
            return new Shot(e.add(c.front.scale(3.6 - 0.5 * k)).add(c.right.scale(1.3)).add(0, -0.5, 0), e, 36, 0, t == b.you);
        }
        if (t < b.azazel) {
            // the whole of him on his throne, from the hall below
            float k = smooth((t - b.iam) / (float) (b.azazel - b.iam));
            return new Shot(he.add(c.front.scale(12 - 3 * k)).add(c.right.scale(3)).add(0, -2.5, 0), he.add(0, -1.5, 0), 58, 0, t == b.iam);
        }
        if (t < b.gift) {
            // from the hall: him on his throne, and over and behind him, his teacher's eyes opening in the red dark
            float k = smooth((t - b.azazel) / (float) (b.gift - b.azazel));
            return new Shot(c.at(11 - 2 * k, 2.5, 2.2), he.lerp(teacher(c), 0.45), 66, 0, t == b.azazel);
        }
        if (t < b.ignis - 14) {
            // his fist
            return new Shot(hd.add(c.front.scale(3.4)).add(c.right.scale(-2.6)).add(0, 0.8, 0), hd.lerp(he, 0.25), 46, 0, t == b.gift);
        }
        if (t < b.warden) {
            // the Fire King's throne coming up out of the floor of the hall, low and wide; then in on him, chained
            Vec3 th = kingThrone(c), ig = ignisAt(c);
            float rise = smooth(ramp(t, b.ignis - 14, b.ignis + 40));
            float push = smooth(ramp(t, b.ignis + 40, b.warden));
            Vec3 wide = th.add(c.front.scale(13)).add(c.right.scale(5.5)).add(0, 0.8, 0);
            Vec3 close = ig.add(c.front.scale(7.5)).add(c.right.scale(2.5)).add(0, 2.2, 0);
            Vec3 look = th.add(0, 4 + 4 * rise, 0).lerp(ig.add(0, 3.2, 0), push);
            return new Shot(wide.lerp(close, push), look, 66 - 18 * push, 0, t == b.ignis - 14);
        }
        if (t < b.kingdom) {
            // the warden, from its feet, as it heaves up out of the floor and its charter is rewritten
            Vec3 w = wardAt(c);
            float k = smooth((t - b.warden) / (float) (b.kingdom - b.warden));
            Vec3 eye = w.add(c.right.scale(15 - 3 * k)).add(c.front.scale(8 - 4 * k)).add(0, 1.6 + 1.5 * k, 0);
            return new Shot(eye, w.add(0, 6, 0), 66 - 6 * k, 0, t == b.warden);
        }
        // over his shoulder, down the hall: his dead standing up along the aisle
        float k = smooth((t - b.kingdom) / (float) (b.walkin - b.kingdom));
        return new Shot(he.add(c.front.scale(-1.2)).add(c.right.scale(1.4)).add(0, 1.6 + k, 0), c.at(12, 0, 1), 62, 0, t == b.kingdom);
    }

    @Override
    public boolean showSelf(SceneCtx c) {
        return c.t() < b.hold - 4;
    }

    // ------------------------------------------------------------------ his body

    @Override
    public HelvarAnims.Frame frame(SceneCtx c, UnderworldKnightEntity e, float time) {
        HelvarAnims.Frame f = HelvarAnims.Frame.of("intro_animation", b.clip(time));
        if (time < b.walkin) {
            // on his throne: the soul held up in his hand; the ledger read; then telling it, his hands and head with the words
            float harvest = ramp(time, b.hold - 30, b.hold - 6) * (1 - ramp(time, b.entered, b.entered + 20));
            float read = ramp(time, b.entered + 6, b.entered + 26) * (1 - ramp(time, b.there - 20, b.there))
                    + ramp(time, b.name, b.name + 16) * (1 - ramp(time, b.you - 10, b.you + 6));
            f.add("g_harvest", 0, harvest).add("g_read", 0, read);
            float fight = harvest * (1 - ramp(time, b.pull, b.pull + 20));
            f.turn("arm_L", fight * 4 * Mth.sin(time * 1.3F), 0, fight * 3 * Mth.sin(time * 1.7F));
            f.turn("head", read * 5 * Mth.sin((time - b.entered) * 0.06F), 0, read * 4 * Mth.sin(time * 0.03F));
            f.add("g_toward", 0, ramp(time, b.there - 6, b.there + 8) * (1 - ramp(time, b.name - 6, b.name + 10))
                    + ramp(time, b.you - 6, b.you + 8) * (1 - ramp(time, b.iam + 20, b.iam + 40)));
            f.add("g_present", 0, ramp(time, b.iam + 30, b.iam + 46) * (1 - ramp(time, b.azazel, b.azazel + 14))
                    + ramp(time, b.kingdom, b.kingdom + 16) * (1 - ramp(time, b.walkin - 16, b.walkin)));
            f.add("g_lookup", 0, ramp(time, b.azazel + 20, b.azazel + 40) * (1 - ramp(time, b.gift - 10, b.gift + 6)));
            f.add("g_fist", 0, ramp(time, b.gift + 24, b.gift + 38) * (1 - ramp(time, b.ignis - 6, b.ignis + 10)));
            // looking down at each vision in turn
            float atIgnis = ramp(time, b.ignis, b.ignis + 14) * (1 - ramp(time, b.warden, b.warden + 10));
            float atWard = ramp(time, b.warden, b.warden + 14) * (1 - ramp(time, b.kingdom, b.kingdom + 10));
            f.turn("head", 10 * atIgnis + 8 * atWard, 0, -14 * atIgnis + 14 * atWard);
            f.breathe(time, 0.8F);
        }
        // the hand-off: into exactly the stance his own animation shows next, so nothing snaps when the scene lets him go
        float idle = ramp(time, b.title + 40, b.end - 8);
        if (idle > 0) f.mix("animation.idle1", (time / 20F) % Math.max(0.1F, HelvarAnims.length("animation.idle1")), idle);
        return f;
    }

    /** Dev ({@code -Dgroidcine.debug=true}): where his swords are in his own intro, as the sampler has them. */
    private void debugSwords(UnderworldKnightEntity h, float clip) {
        HelvarAnims.Frame f = HelvarAnims.Frame.of("intro_animation", clip);
        StringBuilder sb = new StringBuilder();
        for (String bone : new String[]{"sword", "sword2", "sword9", "sword7", "root_skeleton"}) {
            float[] v = f.bones.get(bone);
            Vec3 w = HelvarStage.at(h, bone);
            sb.append(String.format(" %s scale %s at %s;", bone, v == null ? "-" : String.format("%.2f", v[6]), w == null ? "-" : String.format("%.1f %.1f %.1f", w.x, w.y, w.z)));
        }
        GroidCinematics.LOG.info("[cine] Helvar intro clip {}s:{}", String.format("%.2f", clip), sb);
    }

    // ------------------------------------------------------------------ cues

    @Override
    public void tick(SceneCtx c, int t) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        RandomSource rnd = c.random(t);
        UnderworldKnightEntity h = him(c);
        if (!started) {
            started = true;
            candles.find(c);
            candles.snuff();
            entries = HelvarFx.entries(new int[]{b.entered, b.orion, b.champion, b.scylla, b.entered2 + 6, b.name + com.groid.cine.scene.VoiceBank.ticks("helvar", "i_name", 150) - 30}, "You");
            int writ = b.entered2 + 22;
            slainEntries = List.of(new HelvarFx.Entry("The river village, six more", "KEPT", writ - 60, 0x5FA9B8, false, false),
                    new HelvarFx.Entry("A farmer of the river village", "ENTERED", writ - 50, HelvarFx.INK, false, true),
                    new HelvarFx.Entry("A wanderer, name unknown", "ENTERED", writ, HelvarFx.INK, false, true));
        }
        if (h != null && t % 10 == 0 && Boolean.getBoolean("groidcine.debug")) debugSwords(h, b.clip(t));
        CineFx.vignette(t < b.walkin ? 0.6F : 0.35F);
        if (t == 0) {
            CineSound.flat("minecraft:ambient.soul_sand_valley.mood", 1.0F, 0.6F);
            CineSound.flat("minecraft:block.beacon.deactivate", 0.8F, 0.4F);
        }
        // his candles catch, from the door up the aisle to him
        if (t >= 8 && t < b.hold + 20 && !candles.flames.isEmpty()) {
            int n = candles.flames.size();
            for (int i = 0; i < n; i++) {
                if (8 + (int) ((b.hold + 10) * i / (float) n) != t) continue;
                var fl = candles.flames.get(i);
                candles.light(fl);
                Vec3 p = Vec3.atCenterOf(fl.pos());
                for (int j = 0; j < 4; j++) Ember.drift(p, new Vec3((rnd.nextFloat() - 0.5) * 0.05, 0.06, (rnd.nextFloat() - 0.5) * 0.05), "minecraft:soul_fire_flame", 20, 0.18F, 0xFFFFFF, 1);
                if (i % 3 == 0) CineSound.at("minecraft:item.flintandsteel.use", p, 1.2F, 0.6F + rnd.nextFloat() * 0.2F);
            }
        }
        // the captive soul
        if (t == b.hold - 20) {
            CineSound.at("minecraft:particle.soul_escape", hand(c), 3F, 0.6F);
            CineSound.at("minecraft:entity.vex.charge", hand(c), 2F, 0.5F);
        }
        // (not over "Hold still.": the soul's growl drowned its last word)
        if (t > b.hold - 20 && t < b.pull + 30 && t % 10 == 0 && (t < b.hold || t > b.hold + HelvarBeats.len("hold", 24) + 6)) CineSound.at("minecraft:entity.vex.ambient", hand(c), 1.5F, 0.4F + rnd.nextFloat() * 0.2F);
        // the villager in his grip: it struggles, begs and chokes until it is torn into the page
        if (t >= b.hold - 18 && t <= b.entered && t % 6 == 0 && rnd.nextInt(3) > 0) {
            boolean last = t >= b.pull;
            String snd = last || rnd.nextInt(3) == 0 ? "minecraft:entity.villager.hurt" : rnd.nextBoolean() ? "minecraft:entity.villager.no" : "minecraft:entity.villager.ambient";
            boolean spoken = t >= b.hold && t <= b.hold + HelvarBeats.len("hold", 24) + 6;   // quieter under "Hold still."
            CineSound.at(snd, hand(c), spoken ? 0.45F : last ? 1.3F : 0.9F, (last ? 1.15F : 0.85F) + rnd.nextFloat() * 0.25F);
        }
        if (t == b.entered) CineSound.at("minecraft:entity.villager.death", hand(c), 1.2F, 0.8F);
        line(c, t, b.hold, "hold");
        line(c, t, b.farmer, "farmer");
        if (t >= b.pull && t < b.entered + 6) {
            Vec3 from = hand(c), to = ledgerMid(c);
            for (int i = 0; i < 4; i++) Ember.converge(from.add((rnd.nextFloat() - 0.5) * 0.5, rnd.nextFloat() * 0.6, (rnd.nextFloat() - 0.5) * 0.5), to,
                    rnd.nextFloat() < 0.5F ? "minecraft:soul_fire_flame" : "minecraft:soul_" + rnd.nextInt(11), 18 + rnd.nextInt(10), 0.3F, 0xFFFFFF, 1);
            if (t % 6 == 0) CineSound.at("minecraft:particle.soul_escape", from, 2F, 0.5F + 0.02F * (t - b.pull));
        }
        if (t == b.entered - 4) {
            CineSound.at("minecraft:block.enchantment_table.use", ledgerMid(c), 2F, 0.5F);
            CineFx.flash(0x9FF4FF, 0.15F, 0.05F);
        }
        line(c, t, b.entered, "entered");
        if (t == b.orion - 10 || t == b.champion - 8) CineSound.at("minecraft:item.book.page_turn", ledgerMid(c), 2F, 0.55F);
        line(c, t, b.orion, "x_freed");
        // "They are not in my ledger anymore.": the two names burn out of the page
        int gone = b.orion + com.groid.cine.scene.VoiceBank.ticks("helvar", "x_freed", 220) * 11 / 20;
        if (t == gone) {
            CineSound.at("minecraft:block.fire.extinguish", ledgerMid(c), 1.6F, 0.6F);
            CineSound.at("minecraft:entity.vex.death", ledgerMid(c), 1.2F, 0.5F);
            CineFx.flash(0xFF3A2A, 0.12F, 0.06F);
        }
        if (t == b.there - 4) CineSound.flat("minecraft:block.beacon.activate", 0.7F, 0.5F);
        line(c, t, b.there, "i_there");
        line(c, t, b.candles, "i_candles");
        // as he names the candles, every soul candle in the hall dips and flares
        if (t == b.candles + 30) {
            CineSound.flat("minecraft:block.candle.extinguish", 1.0F, 0.5F);
            CineFx.flash(0x9FF4FF, 0.12F, 0.04F);
        }
        if (t == b.name - 6) CineSound.at("minecraft:item.book.page_turn", ledgerMid(c), 2F, 0.5F);
        line(c, t, b.name, "i_name");
        line(c, t, b.you, "you");
        line(c, t, b.iam, "iam");
        line(c, t, b.azazel, "azazel");
        if (t == b.azazel + 20) {
            CineSound.flat("minecraft:entity.elder_guardian.curse", 0.5F, 0.4F);
            CineSound.flat("minecraft:ambient.crimson_forest.mood", 1.2F, 0.5F);
        }
        line(c, t, b.gift, "gift");
        if (t >= b.gift + 20 && t < b.gift + 60) {
            Vec3 hd = hand(c);
            for (int i = 0; i < 3; i++) {
                double ang = rnd.nextDouble() * Math.PI * 2, r = 4 + rnd.nextDouble() * 6;
                Ember.converge(hd.add(Math.cos(ang) * r, rnd.nextDouble() * 4 - 1, Math.sin(ang) * r), hd, "minecraft:soul_fire_flame", 24, 0.25F, 0xFFFFFF, 1);
            }
        }
        if (t == b.gift + 38) CineSound.at("minecraft:item.armor.equip_netherite", hand(c), 2F, 0.5F);
        if (t == b.ignis - 14) {
            // the Fire King's throne heaves up out of the hall floor
            CineSound.flat("minecraft:entity.warden.emerge", 1.2F, 0.55F);
            CineFx.shake(kingThrone(c), 30, 0.55F, 60);
        }
        if (t >= b.ignis - 14 && t < b.ignis + 40 && t % 3 == 0) {
            Vec3 th = kingThrone(c);
            for (int j = 0; j < 5; j++) {
                Vec3 p = th.add(c.right.scale((rnd.nextFloat() - 0.5) * 12)).add(c.front.scale((rnd.nextFloat() - 0.2) * 7));
                Ember.drift(p.add(0, 0.3, 0), new Vec3((rnd.nextFloat() - 0.5) * 0.1, 0.05 + rnd.nextFloat() * 0.08, (rnd.nextFloat() - 0.5) * 0.1),
                        rnd.nextFloat() < 0.5F ? "minecraft:big_smoke_" + rnd.nextInt(12) : "minecraft:lava", 40, 0.7F, 0xB0A090, 0.8F);
            }
            if (t % 9 == 0) CineSound.at("minecraft:block.basalt.break", th, 3F, 0.5F);
        }
        if (t == b.ignis + 20) {
            // the King on it: fire
            CineSound.at("minecraft:entity.blaze.ambient", ignisAt(c), 3F, 0.4F);
            CineSound.at("minecraft:item.firecharge.use", ignisAt(c), 3F, 0.5F);
            CineFx.flash(0xFF9040, 0.25F, 0.05F);
        }
        if (t > b.ignis + 20 && t < b.ignis + 110 && t % 2 == 0) {
            Vec3 ig = ignisAt(c);
            Ember.drift(ig.add((rnd.nextFloat() - 0.5) * 3, rnd.nextFloat() * 5, (rnd.nextFloat() - 0.5) * 3), new Vec3(0, 0.08, 0),
                    "minecraft:flame", 24, 0.35F, 0xFFFFFF, 1);
        }
        if (t == b.ignis + 110) {
            // chained: his fire choked blue
            CineSound.at("minecraft:block.chain.place", ignisAt(c), 3F, 0.45F);
            CineSound.at("minecraft:block.chain.break", ignisAt(c), 3F, 0.4F);
            CineSound.at("minecraft:block.fire.extinguish", ignisAt(c), 3F, 0.5F);
            CineFx.flash(0x40B8FF, 0.25F, 0.05F);
            CineFx.shake(ignisAt(c), 20, 0.3F, 12);
        }
        line(c, t, b.ignis, "ignis");
        if (t == b.warden) {
            CineSound.flat("minecraft:entity.iron_golem.repair", 1.0F, 0.4F);
            CineSound.flat("minecraft:entity.warden.emerge", 0.9F, 0.7F);
            CineFx.shake(wardAt(c), 30, 0.45F, 40);
        }
        if (t == b.warden + 38) {
            CineSound.flat("minecraft:block.respawn_anchor.deplete", 1.0F, 0.6F);
            CineSound.flat("minecraft:block.anvil.land", 0.7F, 0.4F);
            CineFx.flash(0x40D8FF, 0.2F, 0.05F);
        }
        line(c, t, b.warden, "warden");
        line(c, t, b.kingdom, "kingdom");
        for (int i = 0; i < KEPT; i++) {
            if (t != b.kingdom + keptOrder(i) * 2) continue;
            Vec3 p = kept(c, i);
            for (int j = 0; j < 6; j++) Ember.drift(p.add((rnd.nextFloat() - 0.5) * 1.2, rnd.nextFloat() * 2.4, (rnd.nextFloat() - 0.5) * 1.2),
                    new Vec3(0, 0.03, 0), "minecraft:soul_" + rnd.nextInt(11), 30, 0.35F, 0xFFFFFF, 0.9F);
            if (i % 4 == 0) CineSound.at("minecraft:particle.soul_escape", p, 2F, 0.5F);
            if (i % 6 == 0) CineSound.at("minecraft:entity.skeleton.ambient", p, 1.2F, 0.5F);
        }
        // his own intro: the dead man walking in, the throw, the kill, the leap
        if (t == b.walkin + 4) CineSound.flat("minecraft:entity.skeleton.ambient", 0.6F, 0.6F);
        if (t > b.walkin && t < b.walkin + 180 && (t - b.walkin) % 13 == 0 && h != null) {
            Vec3 sk = HelvarStage.at(h, "torso2");
            if (sk != null) CineSound.at("minecraft:entity.skeleton.step", sk, 1.4F, 0.8F);
        }
        line(c, t, b.another, "another");
        if (t == b.throwT - 8) {
            CineSound.flat("minecraft:item.trident.throw", 1.2F, 0.6F);
            CineSound.flat("minecraft:entity.player.attack.sweep", 1.0F, 0.5F);
        }
        if (t == b.throwT + 2) {
            CineSound.flat("minecraft:item.trident.hit", 1.2F, 0.6F);
            CineSound.flat("minecraft:entity.skeleton.death", 1.0F, 0.6F);
            CineSound.flat("minecraft:block.bone_block.break", 1.2F, 0.6F);
            CineFx.shake(c.anchor, 30, 0.35F, 10);
            Vec3 sk = h != null ? HelvarStage.at(h, "torso2") : null;
            if (sk != null) slain = sk;
            if (sk != null) {
                for (int i = 0; i < 30; i++) Ember.drift(sk.add(0, 1, 0), new Vec3((rnd.nextFloat() - 0.5) * 0.1, 0.12 + rnd.nextFloat() * 0.1, (rnd.nextFloat() - 0.5) * 0.1),
                        "minecraft:soul_" + rnd.nextInt(11), 40, 0.4F, 0xFFFFFF, 1);
            }
        }
        line(c, t, b.entered2, "entered");
        if (t == b.entered2 - 4 && slain != null) CineSound.at("minecraft:item.book.page_turn", slain.add(0, 2.6, 0), 2F, 0.5F);
        if (t == b.entered2 + 22 && slain != null) {
            // his soul hits the page: written
            CineSound.at("minecraft:block.enchantment_table.use", slain.add(0, 2.6, 0), 2F, 0.6F);
            CineSound.at("minecraft:particle.soul_escape", slain.add(0, 2.6, 0), 2F, 0.4F);
        }
        if (t == b.entered2 + 44 && slain != null) CineSound.at("minecraft:item.book.put", slain.add(0, 2.6, 0), 2F, 0.5F);
        if (t == b.walkin + (int) (HelvarBeats.Intro.LEAP * 20)) CineSound.flat("minecraft:entity.ender_dragon.flap", 1.0F, 0.5F);
        if (t == b.land - 4) {
            CineSound.flat("minecraft:entity.generic.explode", 1.0F, 0.5F);
            CineSound.flat("minecraft:block.anvil.land", 0.8F, 0.4F);
            CineFx.shake(c.anchor, 40, 1.0F, 26);
            CineFx.flash(0x80E8FF, 0.25F, 0.06F);
            Vec3 f = h != null ? h.position() : c.anchor;
            for (int i = 0; i < 60; i++) {
                double ang = rnd.nextDouble() * Math.PI * 2;
                Ember.drift(f.add(0, 0.3, 0), new Vec3(Math.cos(ang) * (0.3 + rnd.nextDouble() * 0.4), 0.04 + rnd.nextDouble() * 0.1, Math.sin(ang) * (0.3 + rnd.nextDouble() * 0.4)),
                        rnd.nextFloat() < 0.5F ? "minecraft:soul_fire_flame" : "minecraft:big_smoke_" + rnd.nextInt(12), 30, 0.6F, 0xC8E0F0, 0.8F);
            }
        }
        // his rise and flourish, and the blade levelled in your face
        if (t == b.walkin + 280 || t == b.walkin + 296) CineSound.flat("block_factorys_bosses:entity.knight.horizontal_slash", 0.7F, 0.9F);
        line(c, t, b.throne, "throne");
        if (t == b.levelled - 3) {
            CineSound.flat("minecraft:entity.player.attack.sweep", 1.2F, 0.5F);
            CineSound.flat("minecraft:block.anvil.land", 0.5F, 0.6F);
        }
        if (t == b.levelled) {
            CineFx.shake(c.anchor, 80, 0.5F, 12);
            CineFx.flash(0xFFFFFF, 0.15F, 0.08F);
        }
        line(c, t, b.rest, "rest");
        if (t == b.title) {
            CineHud.title(new CineHud.Title(Component.translatable("cine.groidcinematics.helvar.title"),
                    Component.translatable("cine.groidcinematics.helvar.epithet"), 0xD8FCFF, 0x1E8CFF, 14, 62, 24));
            CineSound.flat("minecraft:entity.wither.spawn", 0.5F, 0.6F);
            CineSound.sting();
            CineFx.shake(c.anchor, 40, 0.5F, 24);
        }
        // the air of his hall
        if (t % 2 == 0) {
            Vec3 p = c.at(rnd.nextDouble() * 30 - 6, (rnd.nextDouble() - 0.5) * 22, 0.5 + rnd.nextDouble() * 7);
            Ember.drift(p, new Vec3(0, 0.015 + rnd.nextDouble() * 0.02, 0), "minecraft:soul_fire_flame", 70, 0.1F, 0xFFFFFF, 0.6F);
        }
    }

    private void line(SceneCtx c, int t, int at, String line) {
        if (t == at) CineSound.line(HelvarBeats.BANK, line, head(c), NAME, NAME_COLOR);
    }

    // ------------------------------------------------------------------ the world

    @Override
    public void render(SceneCtx c, PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float partial) {
        float time = c.time(partial);
        UnderworldKnightEntity h = him(c);
        // the captive soul in his hand: a farmer, writhing, torn away into the page
        float soul = ramp(time, b.hold - 26, b.hold - 6) * (1 - ramp(time, b.pull + 6, b.entered));
        if (soul > 0 && h != null) {
            Vec3 hd = hand(c).add(0, 0.25, 0);
            float shrink = 1 - 0.7F * ramp(time, b.pull, b.entered);
            Vec3 at = hd.lerp(ledgerMid(c), smooth(ramp(time, b.pull + 4, b.entered)));
            float writhe = 18 * Mth.sin(time * 0.9F) + 10 * Mth.sin(time * 2.3F);
            HelvarFx.spectre(VILLAGER, "helvar_farmer", at.add(0, -0.7 * shrink, 0), c.yaw + 180 + writhe, 0.85F * shrink,
                    HelvarFx.argbA(0x7FE8FF, 0.16F * soul), pose, buffers, cam, partial);
            HelvarFx.light(pose, buffers, cam, at.add(0, 0.3, 0), 2.4F * shrink, HelvarFx.argbA(0x38E8FF, 0.45F * soul), HelvarFx.GLOW, 0);
            HelvarFx.light(pose, buffers, cam, at.add(0, 0.3, 0), 0.9F * shrink, HelvarFx.argbA(0xDFFFFF, 0.6F * soul), HelvarFx.FLARE, time * 0.05F);
            buffers.endBatch();
        }
        // his teacher's eyes, red in the dark above the hall
        float eyesK = ramp(time, b.azazel + 10, b.azazel + 40) * (1 - ramp(time, b.gift, b.gift + 30));
        if (eyesK > 0) {
            RandomSource r = c.random(77);
            Vec3 top = teacher(c);
            HelvarFx.light(pose, buffers, cam, top, 10F, HelvarFx.argbA(0xFF2A10, 0.3F * eyesK), HelvarFx.GLOW, 0);
            for (int i = 0; i < 11; i++) {
                float open = ramp(time, b.azazel + 14 + i * 5, b.azazel + 26 + i * 5) * eyesK;
                Vec3 p = top.add(c.right.scale((r.nextFloat() - 0.5) * 18)).add(0, (r.nextFloat() - 0.5) * 7, 0).add(c.front.scale((r.nextFloat() - 0.5) * 4));
                HelvarFx.light(pose, buffers, cam, p, 0.9F + r.nextFloat() * 0.8F, HelvarFx.argbA(0xFF5030, open), HelvarFx.FLARE, 0);
            }
            buffers.endBatch();
        }
        // the Fire King's throne, up out of the floor of the hall; on it, the King, in chains, his fire choked blue
        float throneUp = ramp(time, b.ignis - 14, b.ignis + 40) * (1 - ramp(time, b.kingdom + 10, b.kingdom + 60));
        HelvarFx.throne(pose, buffers, cam, kingThrone(c), c.front, THRONE_SCALE, throneUp, 8);
        float king = ramp(time, b.ignis + 14, b.ignis + 34) * (1 - ramp(time, b.kingdom, b.kingdom + 30));
        if (king > 0) {
            Vec3 ig = ignisAt(c);
            float drained = ramp(time, b.ignis + 106, b.ignis + 130);
            int col = CineHud.lerpColor(HelvarFx.EMBER, HelvarFx.SOUL_DEEP, drained);
            float flick = 0.8F + 0.2F * Mth.sin(time * 0.9F) * Mth.sin(time * 0.37F);
            HelvarFx.light(pose, buffers, cam, ig.add(0, 3, 0), 7F, HelvarFx.argbA(col, 0.25F * king * flick), HelvarFx.GLOW, 0);
            buffers.endBatch();
            HelvarFx.spectre(IGNIS, "helvar_ignis", ig, yawOf(c.front), IGNIS_SCALE, HelvarFx.argbA(col, 0.07F * king * flick), pose, buffers, cam, partial);
            float chained = ramp(time, b.ignis + 104, b.ignis + 112);
            if (chained > 0) {
                int chainCol = HelvarFx.argbA(HelvarFx.SOUL, 0.9F * king * chained);
                Vec3 th = kingThrone(c);
                for (int side : new int[]{-1, 1}) {
                    Vec3 wrist = ig.add(c.right.scale(side * 1.9)).add(0, 3.6, 0);
                    HelvarFx.chain(pose, buffers, cam, wrist, th.add(c.right.scale(side * 3 * THRONE_SCALE)).add(0, 4.5 * THRONE_SCALE, 0), chainCol, time);
                    HelvarFx.chain(pose, buffers, cam, wrist, th.add(c.right.scale(side * 4.2)).add(c.front.scale(2.5)).add(0, 0.1, 0), chainCol, time + 3);
                    HelvarFx.chain(pose, buffers, cam, ig.add(c.right.scale(side * 0.9)).add(0, 0.6, 0), th.add(c.right.scale(side * 2.5)).add(c.front.scale(3)).add(0, 0.05, 0), chainCol, time + 7);
                }
                buffers.endBatch(CineRenderTypes.glow());
            }
        }
        // the warden of his cage, heaving up out of the floor beside it, its charter rewritten
        float wardK = ramp(time, b.warden - 4, b.warden + 30) * (1 - ramp(time, b.kingdom + 10, b.kingdom + 50));
        if (wardK > 0) {
            Vec3 w = wardAt(c).add(0, -6 * (1 - smooth(ramp(time, b.warden - 4, b.warden + 36))), 0);
            HelvarFx.spectre(WARD, "helvar_ward", w, yawOf(c.right), 1.3F, HelvarFx.argbA(0x2A86E0, 0.02F * wardK), pose, buffers, cam, partial);
            HelvarFx.light(pose, buffers, cam, w.add(c.right.scale(2.5)).add(0, 6.5, 0), 1.6F, HelvarFx.argbA(0xFF4020, 0.7F * ramp(time, b.warden + 20, b.warden + 30) * wardK), HelvarFx.FLARE, 0);
            buffers.endBatch();
            charter(pose, buffers, cam, c, w, time, wardK);
        }
        // his dead, in their ranks down the hall, until the dead man has walked through them and been cut down
        float keptK = ramp(time, b.kingdom, b.kingdom + 40) * (1 - ramp(time, b.land, b.land + 40));
        if (keptK > 0) {
            Vec3 throne = head(c);
            for (int i = 0; i < KEPT; i++) {
                int at = b.kingdom + keptOrder(i) * 2;
                float k = ramp(time, at, at + 20) * keptK;
                if (k <= 0) continue;
                Vec3 p = kept(c, i);
                Vec3 pos = p.add(0, -1.8 * (1 - smooth(Math.min(1, k * 1.5F))), 0);
                int side = i % 2 == 0 ? 1 : -1;
                float face = yawOf(c.right.scale(-side));
                float toHim = yawOf(throne.subtract(p));
                float yaw = face + Mth.wrapDegrees(toHim - face) * smooth(ramp(time, b.walkin - 30 + (i % 7), b.walkin + (i % 7)));
                boolean knight = (i / 2) % 3 != 1;
                HelvarFx.spectre(knight ? KNIGHT : SOUL_SKELETON, knight ? "helvar_kept" : "helvar_kept_skel", pos, yaw, knight ? 1.15F : 1.0F,
                        HelvarFx.argbA(knight ? 0x2A9CE8 : 0x48D0F0, 0.12F * k), pose, buffers, cam, partial);
            }
        }
        // the dead challenger's soul torn up out of him into a ledger opened over where he fell, written in, and shut
        if (slain != null && slainEntries != null) {
            float open2 = ramp(time, b.entered2 - 8, b.entered2 + 2) * (1 - ramp(time, b.entered2 + 40, b.entered2 + 50));
            Vec3 book = slain.add(0, 3.4, 0);
            Vec3 eye = lastCam != null ? lastCam[0] : cam;
            Vec3 toEye = eye.subtract(book).multiply(1, 0, 1);
            Vec3 face = toEye.lengthSqr() < 1e-4 ? c.front : toEye.normalize();
            if (open2 > 0) HelvarFx.ledger(pose, buffers, cam, book, face, open2, open2, slainEntries, time, 0.55F);
            float rise = ramp(time, b.entered2 - 2, b.entered2 + 22);
            float soul2 = ramp(time, b.entered2 - 6, b.entered2) * (1 - ramp(time, b.entered2 + 18, b.entered2 + 24));
            if (soul2 > 0) {
                Vec3 at = slain.add(0, 0.6, 0).lerp(book.add(0, -1.1, 0), smooth(rise));
                float shrink = 1 - 0.75F * rise;
                float writhe = 22 * Mth.sin(time * 1.1F) + 12 * Mth.sin(time * 2.7F);
                HelvarFx.spectre(SOUL_SKELETON, "helvar_wanderer", at.add(0, -0.8 * shrink, 0), yawOf(face) + writhe, 0.9F * shrink,
                        HelvarFx.argbA(0x7FE8FF, 0.18F * soul2), pose, buffers, cam, partial);
                HelvarFx.light(pose, buffers, cam, at.add(0, 0.3, 0), 2.6F * shrink, HelvarFx.argbA(0x38E8FF, 0.5F * soul2), HelvarFx.GLOW, 0);
                HelvarFx.light(pose, buffers, cam, at.add(0, 0.3, 0), 1.0F * shrink, HelvarFx.argbA(0xDFFFFF, 0.7F * soul2), HelvarFx.FLARE, time * 0.05F);
                buffers.endBatch();
            }
            float hit = ramp(time, b.entered2 + 20, b.entered2 + 23) * (1 - ramp(time, b.entered2 + 23, b.entered2 + 34));
            if (hit > 0) {
                HelvarFx.light(pose, buffers, cam, book.add(0, -1.0, 0), 3.2F, HelvarFx.argbA(0x9FF4FF, 0.8F * hit), HelvarFx.GLOW, 0);
                buffers.endBatch();
            }
        }
        // the ledger, before his throne
        float open = ramp(time, b.hold - 30, b.hold - 6);
        float ledgerA = open * (1 - ramp(time, b.you + 20, b.you + 50));
        if (entries != null && ledgerA > 0) HelvarFx.ledger(pose, buffers, cam, ledgerTop(c), c.front, open, ledgerA, entries, time);
        // his landing
        float age = time - b.land + 4;
        if (age > 0 && age < 30 && h != null) {
            var g = buffers.getBuffer(CineRenderTypes.glow());
            double rr = 1.5 + age * 0.9;
            Draw.ring(g, pose, cam, h.getPosition(partial).add(0, 0.1, 0), rr, rr + 1.2, 64, Draw.argb(0.7F * (1 - age / 30F), 0.5F, 0.9F, 1F), Draw.argb(0, 0.2F, 0.5F, 1F));
            buffers.endBatch(CineRenderTypes.glow());
        }
    }

    /** HOLD THE GATE, carved in light over the warden's chest; then rewritten. */
    private void charter(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, SceneCtx c, Vec3 w, float time, float k) {
        var font = Minecraft.getInstance().font;
        float swap = ramp(time, b.warden + 34, b.warden + 42);
        boolean glitch = time > b.warden + 24 && time < b.warden + 46 && Mth.sin(time * 3.1F) > 0.2F;
        String text = swap >= 1 ? "HOLD THE KING" : glitch ? "HOLD THE §kGATE" : "HOLD THE GATE";
        int col = swap >= 1 ? 0x60E8FF : 0xE8C890;
        double s = 0.075;
        Vec3 face = c.right;
        Vec3 x = new Vec3(face.z, 0, -face.x);
        Vec3 o = w.add(face.scale(3.2)).add(0, 8.4, 0).add(x.scale(-font.width("HOLD THE GATE") * s / 2));
        pose.pushPose();
        HelvarFx.frame(pose, cam, o, x.scale(s), new Vec3(0, -s, 0), face.scale(s));
        font.drawInBatch(Component.literal(text).withStyle(net.minecraft.ChatFormatting.BOLD), 0, 0, HelvarFx.argbA(col, k), false,
                pose.last().pose(), buffers, net.minecraft.client.gui.Font.DisplayMode.NORMAL, 0, net.minecraft.client.renderer.LightTexture.FULL_BRIGHT);
        pose.popPose();
        buffers.endBatch();
    }

    @Override
    public @Nullable Fog fog(SceneCtx c, float partial) {
        float time = c.time(partial);
        float dark = 1 - 0.5F * ramp(time, 8, b.hold + 20);
        float red = ramp(time, b.azazel + 10, b.azazel + 40) * (1 - ramp(time, b.gift, b.gift + 30));
        float k = dark * (1 - ramp(time, b.walkin, b.walkin + 60));
        return new Fog(k, 24 + 40 * ramp(time, 8, b.hold + 30), Mth.lerp(red, 0.01F, 0.16F), Mth.lerp(red, 0.03F, 0.01F), Mth.lerp(red, 0.06F, 0.01F));
    }

    @Override
    public void end(SceneCtx c) {
        candles.restore();
        CineFx.vignette(0);
    }
}
