package com.groid.cinematics.compat.bfb.helvar.client;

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
import com.groid.cine.fx.Ghost;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.unusual.block_factorys_bosses.entity.boss.knight.UnderworldKnightEntity;
import org.jetbrains.annotations.Nullable;

import static com.groid.cinematics.compat.bfb.helvar.client.HelvarFx.ramp;
import static com.groid.cinematics.compat.bfb.helvar.client.HelvarFx.smooth;

/**
 * His death, twice (beats and the story: {@link HelvarBeats.Death}; the plan: docs/HELVAR_ENDGAME.md).
 * <pre>
 *  the Echo rises ({@code fin} false)
 *  fall     his own last fall, held; the candles go out one by one, from him back towards the door
 *  felt     his visor, the light in it failing. "So. This is what they felt."
 *  teacher  wider, alone in the dark. "Master Azazel... you swore the door would hold."
 *  sink     his body goes down into the floor, coming apart in souls that sink with it
 *  dark     black; the floor where he was cracks red
 *  rise     from far below, Azazel, a spectre of his own voice: "Rise."
 *  shake    the ground shakes, harder and harder; the cracks run out across the hall
 *  erupt    souls burst up out of the floor in streams
 *  ball     they gather into a great turning ball over his place
 *  burst    it bursts: Helvar stands in it, blue, a spirit
 *  speak    "Nothing that comes to me ever leaves. Not even me."  HELVAR, The Echo
 *
 *  Entered ({@code fin} true)
 *  fall     the Echo goes down on his knee; the candles gutter
 *  rage     his head thrown back: "No... This was supposed to be MY kingdom!"
 *  ledger   head down, quiet: "I wrote every name in that book... and not one of them was ever mine."
 *  crack    light breaks out through him
 *  burst    he bursts into souls that go everywhere
 *  vision   the hall: the Charred Knights and the Kept die one by one, close, and their souls finally leave them, up into the dark
 *  back     the dark hall, empty
 *  azazel   Azazel's face over the place he died. "What a fool." "He held my gate... and called it his kingdom." Gone.
 *  title    HELVAR, Entered; he dies (his drops) on the release
 * </pre>
 */
public final class HelvarDeathScript implements CineScript, HelvarStage.Acting {
    static final Component AZAZEL = Component.translatable("cine.groidcinematics.helvar.speaker.azazel");
    /** The Echo's solidity: he is a spirit now. */
    static final float SPECTRAL = 0.45F;
    private static final int SOUL = 0x7FE8FF;
    private static final float AZ_SCALE = 1.15F;
    /** What falls in the vision: his Charred and his Kept (our own bodies; skipped without their mod). */
    private static final String[] FALLEN = {
            "groidcinematics:kept_legionary", "groidcinematics:kept_legionary", "groidcinematics:kept_legionary", "groidcinematics:kept_legionary",
            "groidcinematics:charred_knight", "groidcinematics:charred_knight", "groidcinematics:charred_knight", "groidcinematics:charred_knight",
            "groidcinematics:kept_archer", "groidcinematics:kept_archer", "groidcinematics:kept_archer", "groidcinematics:kept_archer",
            "groidcinematics:charred_knight", "groidcinematics:kept_legionary", "groidcinematics:kept_legionary", "groidcinematics:charred_knight"};
    /** The drone under the wait before Azazel comes; the whispering under him. */
    @Nullable private CineSound.Ramp omenDrone, whispers, netherBed;
    /** Where his chest was as he burst. */
    @Nullable private Vec3 burstAt;

    /** Azazel's lines: one take, not stacked (the user, 2026-10-26: "way too loud and not mysterious"); his reverb carries them. */
    private void azazelLine(SceneCtx c, String line) {
        CineSound.line("azazel", line, azazelFace(c), AZAZEL, 0xFF4A3A, 1);
    }
    /** The tick each marching body last stepped its legs on. */
    private static final java.util.Map<Entity, Integer> STEPPED = new java.util.WeakHashMap<>();
    /** The Nether army's march: blocks a tick, and where its front rank starts (blocks behind the stage's centre). */
    private static final float MARCH = 0.12F, START = -16F;

    private final HelvarBeats.Death b;
    private final boolean fin;
    private final HelvarFx.Candles candles = new HelvarFx.Candles();
    private boolean started;

    /** {@code fin}: the Echo's own death; else the first, which ends with him standing again. */
    public HelvarDeathScript(boolean fin) {
        this.fin = fin;
        this.b = new HelvarBeats.Death(fin);
    }

    private Vec3 eyes(SceneCtx c) {
        return c.subject() instanceof UnderworldKnightEntity h ? HelvarStage.eyes(h) : c.anchor.add(0, 2.5, 0);
    }

    private Vec3 chest(SceneCtx c) {
        return c.subject() instanceof UnderworldKnightEntity h ? HelvarStage.chest(h) : c.anchor.add(0, 2, 0);
    }

    private static final int GEYSERS = 8;

    /** Where the souls burst up out of the floor, round his place. */
    private Vec3 geyser(SceneCtx c, int i) {
        double an = i * Math.PI * 2 / GEYSERS + 0.2;
        double r = 5 + (i % 3) * 2.5;
        return c.anchor.add(Math.cos(an) * r, 0.05, Math.sin(an) * r);
    }

    /** The ball the souls gather into, over his place. */
    private Vec3 ballAt(SceneCtx c) {
        return c.anchor.add(0, 3.2, 0);
    }

    /** Where his eyes open in the black (he is under the floor, gone): about his head's height over his place. */
    private Vec3 echoEyes(SceneCtx c) {
        return c.anchor.add(0, 2.9, 0);
    }

    private static final int PILLARS = 14;

    /** The pillars of souls that burst up through the hall, in two rings round his circle, and when each goes up. */
    private Vec3 pillar(SceneCtx c, int i) {
        double an = i * 2.39996 + 0.5;
        double r = 8 + (i % 2) * 7 + (i % 3);
        return c.anchor.add(Math.cos(an) * r, 0.05, Math.sin(an) * r);
    }

    private int pillarT(int i) {
        return b.pillars + i * 4;
    }

    /** Where Azazel himself hangs over the place (his feet), and his mask. */
    private Vec3 azazelAt(SceneCtx c, float time) {
        double come = 1 - smooth(ramp(time, b.azazel, b.azazel + 50));
        double bob = 0.25 * Math.sin(time * 0.07);
        return c.anchor.add(c.front.scale(-1.5)).add(0, 1.6 + 6 * come + bob, 0);
    }

    private Vec3 azazelFace(SceneCtx c) {
        return azazelAt(c, c.t()).add(0, 2.94 * AZ_SCALE, 0);
    }

    /** The one watching (their feet), or a stand-in down the hall. */
    private Vec3 viewer(SceneCtx c) {
        var p = Minecraft.getInstance().player;
        if (p != null && p.position().distanceTo(c.anchor) < 40) return p.position();
        return c.at(10, 0, 0);
    }

    /** When the army is struck down, all of it, in one wave from the front rank back. */
    private int deathT() {
        return b.vision + 100;
    }

    /** Body {@code i} (rank {@code i / 4}, file {@code i % 4}) in the Nether column: marching on until the wave takes it. */
    private Vec3 fallenAt(SceneCtx c, int i, float time) {
        float adv = MARCH * Math.max(0F, Math.min(time, deathT() + (i / 4) * 3) - b.vision);
        // ranks and files wide enough that no two bodies ever overlap (the Charred Knights are broad)
        return c.anchor.add(c.front.scale(START - (i / 4) * 3.8 + adv)).add(c.right.scale((i % 4 - 1.5) * 3.6));
    }

    private Vec3 armyMid(SceneCtx c, float time) {
        float adv = MARCH * Math.max(0F, Math.min(time, deathT() + 4) - b.vision);
        return c.anchor.add(c.front.scale(START - 5.7 + adv)).add(0, 1.1, 0);
    }

    private float armyYaw(SceneCtx c) {
        return (float) Math.toDegrees(Math.atan2(c.front.x, -c.front.z)) + 180F;     // they march along the stage's front
    }

    /** The tick body {@code i} is struck: the wave runs back through the ranks in a breath. */
    private int fallT(int i) {
        return deathT() + (i / 4) * 3 + (i * 5) % 3;
    }

    private static int argb(float k, int rgb) {
        return (Mth.clamp((int) (k * 255F), 0, 255) << 24) | (rgb & 0xFFFFFF);
    }

    /** A place of its own: the world veiled out of sight, the depth cleared, a floor laid at {@code floor}'s height. */
    private static void veil(PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, Vec3 floor, float k, int top, int bottom, int ground) {
        // (ground 0: no floor of its own, the caller lays its land)
        buffers.endBatch();
        org.joml.Matrix4f m = ps.last().pose();
        // mostly gone: the depth cleared FIRST and the veil drawn as a solid, depth-writing shell, so nothing of the world stays in front of
        // it (drawn untested over a world still in the depth buffer, every wall nearer than the shell showed through the vision)
        boolean solid = k >= 0.5F;
        if (solid) com.mojang.blaze3d.systems.RenderSystem.clear(org.lwjgl.opengl.GL11.GL_DEPTH_BUFFER_BIT, Minecraft.ON_OSX);
        net.minecraft.client.renderer.RenderType shell = solid ? CineRenderTypes.floor() : CineRenderTypes.veil();
        VertexConsumer v = buffers.getBuffer(shell);
        float r = 60F;
        int ct = argb(k, top), cb = argb(k, bottom);
        float[][] faces = {
                {-r, -r, -r, r, -r, -r, r, r, -r, -r, r, -r}, {-r, -r, r, -r, r, r, r, r, r, r, -r, r},
                {-r, -r, -r, -r, r, -r, -r, r, r, -r, -r, r}, {r, -r, -r, r, -r, r, r, r, r, r, r, -r},
                {-r, r, -r, r, r, -r, r, r, r, -r, r, r}, {-r, -r, -r, -r, -r, r, r, -r, r, r, -r, -r}};
        for (float[] f : faces) {
            for (int i = 0; i < 4; i++) {
                float y = f[i * 3 + 1];
                int cc = y > 0 ? ct : cb;
                v.vertex(m, f[i * 3], y, f[i * 3 + 2]).color((cc >> 16) & 255, (cc >> 8) & 255, cc & 255, (cc >>> 24) & 255).endVertex();
            }
        }
        buffers.endBatch(shell);
        if (!solid || ground == 0) return;
        VertexConsumer g = buffers.getBuffer(CineRenderTypes.floor());
        float y = (float) (floor.y - cam.y) + 0.01F, x0 = (float) (floor.x - cam.x), z0 = (float) (floor.z - cam.z), s = 70F;
        int cg = argb(k, ground);
        int gr = (cg >> 16) & 255, gg = (cg >> 8) & 255, gb = cg & 255, ga = (cg >>> 24) & 255;
        g.vertex(m, x0 - s, y, z0 - s).color(gr, gg, gb, ga).endVertex();
        g.vertex(m, x0 - s, y, z0 + s).color(gr, gg, gb, ga).endVertex();
        g.vertex(m, x0 + s, y, z0 + s).color(gr, gg, gb, ga).endVertex();
        g.vertex(m, x0 + s, y, z0 - s).color(gr, gg, gb, ga).endVertex();
        buffers.endBatch(CineRenderTypes.floor());
    }

    /** The Nether: its own land (netherrack, soul sand, lava, basalt, cliffs and lavafalls, a fortress bridge) under a burning red sky. */
    private void nether(SceneCtx c, PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float time, float vis) {
        // laid round where the army falls, fixed: laid round the moving army, the fossils and pillars slid along with it
        Vec3 mid = armyMid(c, deathT());
        Vec3 floor = new Vec3(mid.x, c.anchor.y, mid.z);
        veil(pose, buffers, cam, floor, vis, 0x2E7478, 0x0E3236, 0);      // the soul sand valley's own teal haze
        if (vis >= 0.5F) NetherVision.draw(pose, buffers, cam, floor, c.front, c.right, time, vis);
    }

    /** His eyes in the black, where he went down (the shot looks straight at them, so they are the middle of the screen). */
    @Override
    public void hud(SceneCtx c, net.minecraft.client.gui.GuiGraphics g, int w, int h, float partial) {
        if (fin) return;
        float time = c.time(partial);
        float dark = ramp(time, b.still - 6, b.still) * (1 - ramp(time, b.shake, b.shake + 30));
        if (dark <= 0) return;
        g.fill(0, 0, w, h, argb(dark, 0x000000));
        float open = smooth(ramp(time, b.still + 8, b.still + 22)) * (1 - ramp(time, b.shake + 10, b.shake + 30));
        if (open <= 0) return;
        float grow = ramp(time, b.still, b.shake);
        float pulse = 0.85F + 0.15F * Mth.sin(time * 0.5F);
        int cx = w / 2, cy = h / 2;
        int gap = (int) (h * (0.07F + 0.03F * grow)), ew = (int) (h * (0.045F + 0.02F * grow));
        for (int s2 = -1; s2 <= 1; s2 += 2) {
            int ex = cx + s2 * gap;
            // a slit of white-blue fire, its bloom round it
            for (int i = 6; i >= 0; i--) {
                float a = open * pulse * (i == 0 ? 1F : 0.07F);
                int bw = ew + i * ew / 6, bh = Math.max(1, (int) (ew * 0.22F * open)) + i * ew / 12;
                g.fill(ex - bw, cy - bh, ex + bw, cy + bh, argb(a, i == 0 ? 0xE8FCFF : 0x38A8FF));
            }
        }
    }

    // ================================================================ camera (never under the floor: every eye is 1.6+ up)

    @Override
    public @Nullable Shot shot(SceneCtx c) {
        return fin ? shotFinal(c) : shotEcho(c);
    }

    private Shot shotEcho(SceneCtx c) {
        int t = c.t();
        Vec3 a = c.anchor;
        if (t < b.felt) {
            float k = smooth(t / (float) b.felt);
            return new Shot(c.at(12 - 3 * k, 3, 3.2), a.add(0, 2.4, 0), 56, 0, t == 0);
        }
        if (t < b.teacher) {
            Vec3 e = eyes(c);
            float k = (t - b.felt) / (float) (b.teacher - b.felt);
            return new Shot(e.add(c.front.scale(2.8 - 0.3 * k)).add(0, -0.4, 0), e, 36, 0, t == b.felt);
        }
        if (t < b.sink) {
            float k = smooth((t - b.teacher) / (float) (b.sink - b.teacher));
            return new Shot(c.at(9 + 3 * k, -5, 5 + 3 * k), a.add(0, 2, 0), 60, 0, t == b.teacher);
        }
        if (t < b.dark) {
            // above him, looking down as the floor takes him
            float k = smooth((t - b.sink) / (float) (b.dark - b.sink));
            return new Shot(c.at(7 + 2 * k, 2.5, 6 + k), a.add(0, 0.8 - 0.6 * k, 0), 58, 0, t == b.sink);
        }
        if (t < b.rise) {
            // nothing: black, the camera on the place he went down
            return new Shot(c.at(9, 2.5, 7), a.add(0, 0.2, 0), 58, 0, t == b.dark);
        }
        if (t < b.still) {
            // the voice from below: high and wide over the cracks, barely moving
            float k = smooth((t - b.rise) / (float) (b.still - b.rise));
            return new Shot(c.at(11 + k, -3, 7.5 - k), a.add(0, 0.2 + 0.3 * k, 0), 62, 0, t == b.rise);
        }
        if (t < b.shake) {
            // his eyes, open in the black where he went down: low, creeping in on them
            float k = smooth((t - b.still) / (float) (b.shake - b.still));
            return new Shot(c.at(7.5 - 2.5 * k, 0.4, 1.9), echoEyes(c), 50 - 12 * k, 0, t == b.still);
        }
        if (t < b.pillars) {
            // the castle shakes: high in the hall, looking down, the lens shaking harder and harder
            float k = smooth((t - b.shake) / (float) (b.pillars - b.shake));
            Shot sh = new Shot(c.at(15 + 2 * k, -6, 9), a.add(0, 1, 0), 68, 0, t == b.shake);
            return com.groid.cine.client.Cam.handheld(sh, 0.1F + 0.5F * k, t);
        }
        if (t < b.erupt) {
            // pillars of souls up all round: low and wide, sweeping round the circle
            float k = smooth((t - b.pillars) / (float) (b.erupt - b.pillars));
            Vec3 dir = c.front.yRot((float) Math.toRadians(-35 + 70 * k));
            Shot sh = new Shot(a.add(dir.scale(17)).add(0, 1.8, 0), a.add(0, 4 + 2 * k, 0), 72, 0, t == b.pillars);
            return com.groid.cine.client.Cam.handheld(sh, 0.5F, t);
        }
        if (t < b.burst) {
            // the souls up out of the floor and into the ball: wide, the camera lifting with them
            float k = smooth((t - b.erupt) / (float) (b.burst - b.erupt));
            return new Shot(c.at(14 - 2 * k, 2, 2.5 + 1.5 * k), ballAt(c).add(0, -1 + k, 0), 66, 0, t == b.erupt);
        }
        if (t < b.face) {
            // the burst: low under him (but above the floor), the whole of him standing in it
            float k = smooth((t - b.burst) / (float) (b.face - b.burst));
            return new Shot(c.at(9 - k, 1.8, 1.8), eyes(c).add(0, 0.4 - 0.4 * k, 0), 66 - 4 * k, (float) (2 * (1 - k)), t == b.burst);
        }
        Vec3 e = eyes(c);
        if (t < b.title) {
            // the lurch: torn in to his face, as close as it goes, and held there while he speaks
            float lurch = smooth(ramp(t, b.face, b.face + 5));
            float drift = (t - b.face) / (float) Math.max(1, b.title - b.face);
            float roll = (float) ((1 - ramp(t, b.face, b.face + 14)) * 6 * Math.sin(t * 2.3));
            // as close as it goes without the lens inside his helmet (1.5 blocks off was in it)
            double d = 5.5 - 2.7 * lurch - 0.2 * drift;
            return new Shot(e.add(c.front.scale(d)).add(c.right.scale(0.15)).add(0, -0.1, 0), e, 44 - 16 * lurch, roll, t == b.face);
        }
        // the title: pulled back and low, the storm round him
        float k = smooth((t - b.title) / (float) Math.max(1, b.end - b.title));
        return new Shot(c.at(8 + 4 * k, 1.8, 1.8 + k), e.add(0, -0.6, 0), 60, 0, t == b.title);
    }

    private Shot shotFinal(SceneCtx c) {
        int t = c.t();
        Vec3 a = c.anchor;
        if (t < b.rage) {
            float k = smooth(t / (float) b.rage);
            return new Shot(c.at(12 - 3 * k, 3, 3), a.add(0, 2.2, 0), 58, 0, t == 0);
        }
        if (t < b.ledger) {
            // his face thrown up at the dark
            Vec3 e = eyes(c);
            float k = (t - b.rage) / (float) (b.ledger - b.rage);
            return new Shot(e.add(c.front.scale(3.6 - 0.6 * k)).add(c.right.scale(-0.8)).add(0, -0.9, 0), e.add(0, 0.3, 0), 42, 0, t == b.rage);
        }
        if (t < b.crack) {
            float k = smooth((t - b.ledger) / (float) (b.crack - b.ledger));
            // from his side and above (his head down, he leans out over the floor toward the front): from in front, the lens was inside his armour
            Vec3 base = c.subject() != null ? c.subject().position() : a;
            Vec3 eye = base.add(c.right.scale(9 + k)).add(c.front.scale(3)).add(0, 4.5, 0);
            return new Shot(eye, chest(c), 44, 0, t == b.ledger);
        }
        if (t < b.vision) {
            float k = smooth((t - b.crack) / (float) (b.vision - b.crack));
            return new Shot(c.at(10 + 3 * k, -1.5, 2.6 + k), a.add(0, 2.2, 0), 60, 0, t == b.crack);
        }
        if (t < b.back) {
            // the Nether: the army marches on, and is struck down all at once; the camera follows their souls up
            int d = deathT();
            Vec3 mid = armyMid(c, t);
            if (t < b.vision + 55) {
                float k = smooth((t - b.vision) / 55F);
                // beside their way, never in it (the column marched through the lens)
                return new Shot(c.anchor.add(c.front.scale(START + 18)).add(c.right.scale(11 - 2 * k)).add(0, 1.4, 0), mid.add(0, 0.5 + 0.2 * k, 0), 62, 0, t == b.vision).asFree();
            }
            if (t < d - 6) {
                float k = smooth((t - b.vision - 55) / (float) (d - 6 - b.vision - 55));
                return new Shot(mid.add(c.right.scale(12 - 3 * k)).add(c.front.scale(3 + 3 * k)).add(0, 2.2 - 0.6 * k, 0), mid.add(c.front.scale(1.5)), 60, 0, t == b.vision + 55).asFree();
            }
            if (t < d + 34) {
                float k = smooth((t - d + 6) / 40F);
                return new Shot(mid.add(c.front.scale(9 - 2 * k)).add(c.right.scale(-4 + 1.5 * k)).add(0, 1.1, 0), mid.add(c.front.scale(-1)).add(0, 0.6, 0), 64 - 6 * k, 0, t == d - 6).asFree();
            }
            if (t < d + 80) {
                // the whole fallen army from above and aside, the souls beginning to leave
                float k = smooth((t - d - 34) / 46F);
                return new Shot(mid.add(c.front.scale(15 - 3 * k)).add(c.right.scale(11 - 3 * k)).add(0, 3.5 + 1.5 * k, 0), mid.add(0, 2 + 2 * k, 0), 62, 0, t == d + 34).asFree();
            }
            float k = smooth(ramp(t, d + 80, b.back));
            return new Shot(mid.add(c.front.scale(8)).add(0, 1.4, 0), mid.add(0, 1 + 16 * k, 0), 66 + 6 * k, 0, t == d + 80).asFree();
        }
        if (t < b.omen) return new Shot(c.at(12, 2, 2.2), a.add(0, 1.5, 0), 60, 0, t == b.back);
        if (t < b.azazel) {
            // something is coming: low over the floor, creeping in on the place he died, the shaking growing; at the end the lens tilts up
            // into the dark over it, where the eyes are
            float k = smooth((t - b.omen) / (float) (b.azazel - b.omen));
            float up = smooth(ramp(t, b.eyes - 20, b.eyes + 30));
            Shot s = new Shot(c.at(13 - 4 * k, 1.4, 1.7), a.add(0, 0.4 + 7.5 * up, 0), 62 - 8 * up, 0, t == b.omen);
            return com.groid.cine.client.Cam.handheld(s, 0.06F + 0.3F * ramp(t, b.omen, b.hush), t);
        }
        Vec3 face = azazelFace(c);
        if (t < b.fool) {
            // he comes: low and wide, up at the light breaking open over the place
            float k = smooth((t - b.azazel) / (float) (b.fool - b.azazel));
            return new Shot(c.at(13 - 2 * k, 1.8, 1.6), face.add(0, -1.5 + 1.2 * k, 0), 64 - 4 * k, 0, t == b.azazel);
        }
        if (t < b.craft) {
            // his mask, over his dead student
            float k = smooth((t - b.fool) / (float) (b.craft - b.fool));
            return new Shot(face.add(c.front.scale(13 - 2.5 * k)).add(c.right.scale(3)).add(0, -3.2, 0), face.add(0, -0.6, 0), 44 - 4 * k, 0, t == b.fool);
        }
        if (t < b.you) {
            // round him as he tells it
            float k = smooth((t - b.craft) / (float) (b.you - b.craft));
            Vec3 dir = c.front.yRot((float) Math.toRadians(30 - 70 * k));
            return new Shot(face.add(dir.scale(13)).add(0, -3.0, 0), face.add(0, -0.8, 0), 48, 0, t == b.craft);
        }
        // he turns to you: from where you stand, up at him, and in
        Vec3 me = viewer(c).add(0, 1.62, 0);
        float k = smooth((t - b.you) / (float) Math.max(1, b.gone - b.you));
        Vec3 back = me.subtract(face);
        // from your side of him, but never so far that he is small: he fills the frame, closing in
        double dist = Math.max(9.0, Math.min(15.0, back.length()) * (0.95 - 0.25 * k));
        Vec3 eye = face.add(back.normalize().scale(dist));
        return new Shot(eye, face, 50 - 14 * k, 0, t == b.you);
    }

    // ================================================================ his body

    @Override
    public HelvarAnims.Frame frame(SceneCtx c, UnderworldKnightEntity e, float time) {
        float len = HelvarAnims.length("revenge_to_death");
        if (!fin && time >= b.burst) {
            // standing in the burst, a spirit
            float idle = HelvarAnims.length("animation.idle1");
            HelvarAnims.Frame f = HelvarAnims.Frame.of("animation.idle1", idle > 0 ? ((time - b.burst) / 20F) % idle : 0);
            f.add("g_present", 0, ramp(time, b.speak, b.speak + 14) * (1 - ramp(time, b.title + 10, b.title + 30)));
            f.breathe(time, 1.3F);
            return f;
        }
        HelvarAnims.Frame f = HelvarAnims.Frame.of("revenge_to_death", Math.min(len, time / 20F));
        if (fin) {
            // his head thrown back in the rage, then down
            float up = smooth(ramp(time, b.rage - 6, b.rage + 8)) * (1 - smooth(ramp(time, b.ledger - 10, b.ledger + 10)));
            float down = smooth(ramp(time, b.ledger - 6, b.ledger + 14));
            float shake = up * Mth.sin(time * 1.9F) * 2.5F;
            f.turn("head", -38 * up + 18 * down, shake, 0).turn("chest", -12 * up + 6 * down, 0, shake * 0.5F);
            float crack = ramp(time, b.crack, b.burst);
            f.turn("chest", crack * 3 * Mth.sin(time * 3.1F), 0, crack * 2 * Mth.sin(time * 2.7F));
        } else {
            float lift = smooth(ramp(time, b.teacher - 10, b.teacher + 20)) * (1 - ramp(time, b.sink, b.sink + 20));
            f.turn("head", -20 * lift, 0, 0).turn("chest", -6 * lift, 0, 0);
        }
        return f;
    }

    @Override
    public float alpha(SceneCtx c, float time) {
        if (fin) return SPECTRAL * (1 - ramp(time, b.burst - 2, b.burst + 3));
        // he goes down into the floor and is gone; he stands again in the burst, a spirit
        if (time < b.burst) return 1 - ramp(time, b.sink + 10, b.sink + 46);
        return SPECTRAL * ramp(time, b.burst - 1, b.burst + 4);
    }

    @Override
    public float sink(SceneCtx c, float time) {
        if (fin || time >= b.burst) return 0;
        return 3.2F * smooth(ramp(time, b.sink, b.sink + 46));
    }

    @Override
    public boolean spirit(SceneCtx c, float time) {
        return fin || time >= b.burst - 1;
    }

    /** He stands in the burst as the summoned Echo (his summon skin, spirits round him), and stays so to the end of the scene. */
    @Override
    public boolean summoned(SceneCtx c, float time) {
        return fin || time >= b.burst - 1;                  // the Echo keeps his all-blue summon skin to his end
    }

    @Override
    public float glow(SceneCtx c, float time) {
        return fin ? ramp(time, b.crack, b.burst) : 0;
    }

    // ================================================================ sound, particles, words

    @Override
    public void tick(SceneCtx c, int t) {
        if (Minecraft.getInstance().level == null) return;
        Vec3 a = c.anchor;
        RandomSource rnd = c.random(t);
        if (!started) {
            started = true;
            candles.find(c);
            BlockPos at = BlockPos.containing(a);
            candles.flames.sort((x, y) -> Double.compare(x.pos().distSqr(at), y.pos().distSqr(at)));
        }
        CineFx.vignette(0.6F);
        // the candles go out, from him back to the door
        int n = candles.flames.size();
        int dark = fin ? b.rage : b.sink;
        for (int i = 0; i < n; i++) {
            if (t == 10 + (int) ((dark - 20) * i / (float) Math.max(1, n))) {
                var f = candles.flames.get(i);
                candles.put(f, false);
                Ember.drift(Vec3.atCenterOf(f.pos()), new Vec3(0, 0.04, 0), "minecraft:big_smoke_" + rnd.nextInt(12), 30, 0.25F, 0x707C88, 0.5F);
                if (i % 3 == 0) CineSound.at("minecraft:block.candle.extinguish", Vec3.atCenterOf(f.pos()), 1.5F, 0.7F);
            }
        }
        if (fin) tickFinal(c, t, a, rnd);
        else tickEcho(c, t, a, rnd);
        if (t == b.title) {
            CineHud.title(new CineHud.Title(Component.translatable(fin ? "cine.groidcinematics.helvar.title" : "cine.groidcinematics.helvar.echo"),
                    Component.translatable(fin ? "cine.groidcinematics.helvar.death.sub" : "cine.groidcinematics.helvar.echo.sub"), 0xBFEFFF, 0x2A5A8A, 16, 50, 26));
            CineSound.sting();
        }
        if (t == b.release + 20) candles.restore();
    }

    private void tickEcho(SceneCtx c, int t, Vec3 a, RandomSource rnd) {
        if (t == b.felt) CineSound.line(HelvarBeats.BANK, "felt", eyes(c), HelvarIntroScript.NAME, HelvarIntroScript.NAME_COLOR);
        if (t == b.teacher) CineSound.line(HelvarBeats.BANK, "master", eyes(c), HelvarIntroScript.NAME, HelvarIntroScript.NAME_COLOR);
        // the floor takes him: souls going down with him
        if (t >= b.sink && t < b.dark && c.subject() instanceof UnderworldKnightEntity h) {
            for (int i = 0; i < 6; i++) {
                Vec3 p = HelvarStage.chest(h).add((rnd.nextFloat() - 0.5) * 2.2, (rnd.nextFloat() - 0.5) * 3.5, (rnd.nextFloat() - 0.5) * 2.2);
                Ember.drift(p, new Vec3(0, -0.06 - rnd.nextFloat() * 0.05, 0), "minecraft:soul_" + rnd.nextInt(11), 34, 0.35F, 0xFFFFFF, 1);
            }
            if (t % 10 == 0) CineSound.at("minecraft:particle.soul_escape", a, 2F, 0.4F);
        }
        if (t == b.sink) CineSound.flat("minecraft:block.sculk.charge", 1.0F, 0.4F);
        if (t == b.dark) {
            CineSound.flat("minecraft:block.beacon.deactivate", 1.0F, 0.4F);
            CineSound.flat("minecraft:ambient.soul_sand_valley.mood", 1.0F, 0.3F);
        }
        // everything goes dark: all of it
        if (t >= b.dark && t < b.rise - 6) CineFx.fade(1F, 0.06F);
        if (t >= b.rise - 6 && t < b.still) CineFx.fade(0.75F, 0.05F);
        // the black where only his eyes are is the hud's own (drawn over them would hide them): see hud
        if (t >= b.still && t < b.shake) CineFx.fade(0F, 0.2F);
        if (t >= b.shake && t < b.pillars) CineFx.fade(0.45F, 0.03F);
        if (t >= b.pillars && t < b.burst) CineFx.fade(0.15F, 0.05F);
        // a held breath before the burst: everything cut, the ball's light the only thing left, one heartbeat
        if (t == b.burst - 16) {
            Minecraft.getInstance().getSoundManager().stop();
            CineFx.fade(0.85F, 0.25F);
        }
        if (t == b.burst - 10) CineSound.flat("minecraft:entity.warden.heartbeat", 1.6F, 0.4F);
        if (t == b.burst - 1) CineFx.fade(0F, 1F);
        if (t == b.rise) {
            // one take, low, from far under the floor: a whisper of a command, not a shout (the user, 2026-10-26: too loud)
            CineSound.line("azazel", "h_rise", a.add(0, -6, 0), AZAZEL, 0xFF4A3A, 1);
            CineFx.tint(0x400000, 0.12F);
        }
        // ---- his eyes in the dark
        if (t == b.still) {
            CineSound.flat("minecraft:entity.warden.heartbeat", 1.2F, 0.35F);
            CineSound.flat("minecraft:block.respawn_anchor.charge", 0.5F, 0.35F);
        }
        if (t == b.still + 18) CineSound.flat("ydtwo:twisted_warden.soul_whispers", 0.8F, 0.7F);
        if (t == b.still + 30) CineSound.flat("minecraft:entity.warden.heartbeat", 1.4F, 0.33F);
        if (t == b.shake - 8) CineSound.flat("minecraft:entity.warden.roar", 0.5F, 0.4F);
        // ---- the castle shakes, harder and harder: rock breaking, dust and stone falling out of the dark
        if (t >= b.shake && t < b.burst) {
            float k = ramp(t, b.shake, b.erupt);
            if ((t - b.shake) % 8 == 0) CineFx.shake(a, 60, 0.4F + 1.4F * k, 10);
            if ((t - b.shake) % 12 == 0) CineSound.flat("minecraft:entity.warden.dig", 0.7F + 0.3F * k, 0.45F);
            if ((t - b.shake) % 7 == 3) CineSound.flat(rnd.nextBoolean() ? "minecraft:block.deepslate.break" : "minecraft:block.stone.break", 0.5F + 0.5F * k, 0.4F + rnd.nextFloat() * 0.2F);
            if ((t - b.shake) % 30 == 15) CineSound.flat("minecraft:entity.generic.explode", 0.35F + 0.4F * k, 0.4F);
            if ((t - b.shake) % 20 == 0) CineSound.flat("minecraft:block.chain.break", 0.6F, 0.5F + rnd.nextFloat() * 0.2F);
            for (int i = 0; i < 2 + (int) (10 * k); i++)
                Ember.drift(a.add((rnd.nextFloat() - 0.5) * 34, 10 + rnd.nextFloat() * 8, (rnd.nextFloat() - 0.5) * 34), new Vec3(0, -0.3 - rnd.nextFloat() * 0.2, 0),
                        rnd.nextInt(3) == 0 ? "minecraft:big_smoke_" + rnd.nextInt(12) : "minecraft:ash", 50, 0.15F + rnd.nextFloat() * 0.25F, 0x7A6A60, 0.9F);
            if (rnd.nextInt(2) == 0)
                Ember.drift(a.add((rnd.nextFloat() - 0.5) * 14, 0.1, (rnd.nextFloat() - 0.5) * 14), new Vec3(0, 0.05, 0), "minecraft:big_smoke_" + rnd.nextInt(12), 26, 0.3F, 0x6A5050, 0.5F);
        }
        if (t == b.shake) {
            CineFx.tint(0x102040, 0.1F);
            CineSound.at("netherman:giant_bell", a.add(0, 14, 0), 2F, 0.45F);
            int from = b.shake, to = b.burst;
            omenDrone = CineSound.ramp("minecraft:ambient.soul_sand_valley.loop", null, x -> 1.0F * ramp(x, from, to - 20) * (1 - ramp(x, to - 2, to)), x -> 0.5F + 0.3F * ramp(x, from, to));
        }
        if (t == b.burst - 17 && omenDrone != null) omenDrone.end();
        // ---- pillars of souls burst up all through the hall, souls exploding
        for (int i = 0; i < PILLARS; i++) {
            int pt = pillarT(i);
            if (t == pt) {
                Vec3 pp = pillar(c, i);
                CineSound.at("minecraft:entity.lightning_bolt.thunder", pp, 1.0F, 1.4F + rnd.nextFloat() * 0.3F);
                CineSound.at("minecraft:block.respawn_anchor.charge", pp, 1.5F, 0.6F);
                CineSound.at("minecraft:particle.soul_escape", pp, 2F, 0.5F);
                if (i % 2 == 0) CineSound.at("minecraft:entity.generic.explode", pp, 1.0F, 0.6F);
                CineFx.shake(pp, 40, 0.6F, 8);
                ModFx.soulRing(pp, 0.5, 30, rnd);
            }
            if (t >= pt && t < b.burst) ModFx.soulColumn(pillar(c, i), 0.9, 14, 3, rnd);
            if (t >= pt && t < b.burst && (t - pt) % 24 == 12) CineSound.at("minecraft:entity.blaze.burn", pillar(c, i), 0.8F, 0.4F);
        }
        // souls bursting in the air between them
        if (t >= b.pillars && t < b.burst && (t - b.pillars) % 9 == 0) {
            Vec3 pp = a.add((rnd.nextFloat() - 0.5) * 26, 2 + rnd.nextFloat() * 6, (rnd.nextFloat() - 0.5) * 26);
            for (int i = 0; i < 24; i++) {
                Vec3 v = new Vec3(rnd.nextFloat() - 0.5, rnd.nextFloat() - 0.5, rnd.nextFloat() - 0.5).normalize().scale(0.2 + rnd.nextFloat() * 0.2);
                Ember.drift(pp, v, i % 2 == 0 ? "minecraft:soul_fire_flame" : "minecraft:soul_" + rnd.nextInt(11), 24, 0.3F, 0xFFFFFF, 1);
            }
            CineSound.at("minecraft:entity.vex.death", pp, 1.2F, 0.5F + rnd.nextFloat() * 0.3F);
            CineSound.at("minecraft:entity.firework_rocket.blast", pp, 0.8F, 0.5F);
        }
        if (t == b.erupt) {
            CineFx.tint(0x1060FF, 0.12F);
            CineSound.flat("minecraft:particle.soul_escape", 1.6F, 0.4F);
            CineSound.flat("minecraft:block.respawn_anchor.charge", 1.0F, 0.45F);
        }
        // the souls come up out of the floor and gather into the ball
        if (t >= b.erupt && t < b.burst) for (int i = 0; i < GEYSERS; i++) if (t >= b.erupt + i * 4) ModFx.soulJet(geyser(c, i), 3, rnd);
        if (t == b.burst) ModFx.soulRing(a, 1.1, 80, rnd);
        // the pillar out of his circle, as high as the hall, burning down slowly
        if (t >= b.burst && t < b.burst + 50) ModFx.soulColumn(a, 2.4, 30, (int) (40 * (1 - ramp(t, b.burst, b.burst + 50))) + 4, rnd);
        if (t >= b.erupt && t < b.burst) {
            float k = ramp(t, b.erupt, b.burst);
            Vec3 ball = ballAt(c);
            for (int i = 0; i < GEYSERS; i++) if (t == b.erupt + i * 4) CineSound.at("minecraft:entity.blaze.shoot", geyser(c, i), 1.6F, 0.4F);
            if ((t - b.erupt) % 7 == 0) CineSound.at("minecraft:entity.lightning_bolt.thunder", ball, 0.35F + 0.4F * k, 1.6F);
            if ((t - b.erupt) % 12 == 0) CineSound.at("minecraft:particle.soul_escape", ball, 1.5F, 0.4F + 0.6F * k);
            if (t == b.ball) CineSound.flat("minecraft:block.beacon.ambient", 1.0F, 0.5F);
            if (t == b.burst - 30) CineSound.flat("minecraft:block.portal.trigger", 0.5F, 0.6F);
        }
        if (t == b.burst) {
            CineFx.flash(0xD8FCFF, 1.0F, 0.04F);
            CineFx.shake(a, 40, 1.6F, 36);
            CineFx.tint(0x3070FF, 0.1F);
            CineSound.flat("minecraft:entity.generic.explode", 1.2F, 0.5F);
            CineSound.flat("minecraft:entity.warden.sonic_boom", 0.6F, 0.5F);
            CineSound.flat("minecraft:block.respawn_anchor.set_spawn", 1.2F, 0.5F);
            CineSound.flat("minecraft:entity.lightning_bolt.impact", 1.2F, 0.6F);
            CineSound.flat("minecraft:entity.wither.spawn", 0.7F, 0.6F);
            CineSound.flat("minecraft:block.beacon.activate", 1.2F, 0.5F);
            CineSound.flat("ydtwo:twisted_warden.soul_echoes", 1.2F, 0.8F);
            CineSound.flat("ydtwo:twisted_warden.soul_wind", 1.0F, 0.8F);
            // every candle in the hall at once, blue
            candles.restore();
        }
        // the lurch into his face
        if (t == b.face) {
            CineSound.flat("minecraft:entity.warden.roar", 1.0F, 0.55F);
            CineSound.flat("minecraft:entity.ghast.scream", 0.6F, 0.4F);
            CineSound.flat("minecraft:entity.wither.ambient", 0.8F, 0.5F);
            CineFx.flash(0x9FE8FF, 0.55F, 0.12F);
            CineFx.shake(a, 30, 1.4F, 16);
        }
        if (t >= b.face && t < b.title) CineFx.vignette(0.9F);
        if (t == b.burst + 20) CineFx.tint(0x3070FF, 0.06F);
        if (t == b.speak) CineSound.line(HelvarBeats.BANK, "x_rise", eyes(c), HelvarIntroScript.NAME, HelvarIntroScript.NAME_COLOR);

        if (t == b.release) CineFx.tint(0, 0);
    }

    private void tickFinal(SceneCtx c, int t, Vec3 a, RandomSource rnd) {
        if (t == b.rage) CineSound.line(HelvarBeats.BANK, "x_kingdom", eyes(c), HelvarIntroScript.NAME, HelvarIntroScript.NAME_COLOR);
        if (t == b.rage + 26) {
            // MY kingdom: the shout shakes the hall
            CineFx.shake(a, 30, 0.9F, 18);
            CineFx.flash(0xFF3020, 0.35F, 0.08F);
        }
        if (t == b.ledger) CineSound.line(HelvarBeats.BANK, "x_ledger", eyes(c), HelvarIntroScript.NAME, HelvarIntroScript.NAME_COLOR);
        // light breaks out through him
        if (t >= b.crack && t < b.burst && c.subject() instanceof UnderworldKnightEntity h) {
            float k = ramp(t, b.crack, b.burst);
            for (int i = 0; i < 2 + (int) (8 * k); i++) {
                Vec3 p = HelvarStage.chest(h).add((rnd.nextFloat() - 0.5) * 1.8, (rnd.nextFloat() - 0.5) * 2.8, (rnd.nextFloat() - 0.5) * 1.8);
                Ember.drift(p, new Vec3((rnd.nextFloat() - 0.5) * 0.1, 0.05, (rnd.nextFloat() - 0.5) * 0.1), "minecraft:soul", 16, 0.3F, 0x6FB8FF, 1);
            }
            if ((t - b.crack) % 8 == 0) CineSound.flat("minecraft:block.amethyst_block.break", 0.6F + 0.4F * k, 0.5F + 0.3F * k);
            if ((t - b.crack) % 10 == 0) CineFx.shake(a, 20, 0.2F + 0.5F * k, 10);
        }
        if (t == b.burst - 1) burstAt = chest(c);
        if (t == b.burst) {
            CineFx.flash(0xE8FCFF, 1.0F, 0.03F);
            CineFx.shake(a, 40, 1.8F, 40);
            CineSound.flat("minecraft:entity.generic.explode", 1.3F, 0.5F);
            CineSound.flat("minecraft:entity.warden.sonic_boom", 0.7F, 0.45F);
            CineSound.flat("minecraft:particle.soul_escape", 1.8F, 0.4F);
            // (his souls burst out of him: drawn in render, Yazz's spirits; no fire)
            CineSound.flat("ydtwo:twisted_warden.soul_echoes", 1.2F, 0.9F);
            CineSound.flat("ydtwo:twisted_warden.soul_wind", 1.0F, 0.9F);
        }
        if (t > b.burst && t < b.vision && t % 3 == 0) CineSound.at("minecraft:particle.soul_escape", a.add(0, 3, 0), 1.2F, 0.6F);
        // ---- the vision
        if (t == b.vision - 10) CineFx.flash(0x000000, 1.0F, 0.06F);
        if (t == b.vision) {
            CineFx.tint(0x30B0C0, 0.04F);
            CineSound.flat("minecraft:ambient.soul_sand_valley.mood", 0.8F, 0.8F);
            int from = b.vision, to = b.back;
            netherBed = CineSound.ramp("minecraft:ambient.soul_sand_valley.loop", null, x -> 0.8F * ramp(x, from, from + 20) * (1 - ramp(x, to - 20, to)), x -> 0.9F);
        }
        if (t > b.vision && t < b.back) {
            CineFx.vignette(0.3F);
            // the valley's drifting souls and ash, and its soul fires
            Vec3 m = armyMid(c, t);
            for (int k = 0; k < 2; k++)
                Ember.drift(m.add((rnd.nextFloat() - 0.5) * 36, rnd.nextFloat() * 8, (rnd.nextFloat() - 0.5) * 36), new Vec3(0.03, 0.02, 0.01), rnd.nextInt(3) == 0 ? "minecraft:soul" : "minecraft:white_ash", 50, 0.2F, 0x9FD8FF, 0.8F);
            Vec3 fm = armyMid(c, deathT());
            Vec3 fp = NetherVision.fire(new Vec3(fm.x, a.y, fm.z), c.right, t);
            if (fp != null) Ember.drift(fp.add((rnd.nextFloat() - 0.5) * 0.8, 0, (rnd.nextFloat() - 0.5) * 0.8), new Vec3(0, 0.05, 0), "minecraft:soul_fire_flame", 20, 0.3F, 0xFFFFFF, 1);
            // the tramp of the march
            if (t < deathT() && (t - b.vision) % 14 == 0) CineSound.at("minecraft:entity.iron_golem.step", m, 1.3F, 0.5F);
            if (t < deathT() && (t - b.vision) % 40 == 0) CineSound.at("minecraft:block.soul_sand.step", m, 1.0F, 0.6F);
            // armour on the march, their dead voices, the Nether's own sounds round them
            if (t < deathT() && (t - b.vision) % 9 == 3) CineSound.at("minecraft:item.armor.equip_chain", m.add((rnd.nextFloat() - 0.5) * 8, 0, (rnd.nextFloat() - 0.5) * 8), 0.9F, 0.6F + rnd.nextFloat() * 0.3F);
            if (t < deathT() && (t - b.vision) % 33 == 10) CineSound.at(rnd.nextBoolean() ? "minecraft:entity.wither_skeleton.ambient" : "minecraft:entity.zombie.ambient", m, 1.3F, 0.6F);
            if ((t - b.vision) % 50 == 25) CineSound.at("minecraft:block.fire.ambient", m.add((rnd.nextFloat() - 0.5) * 16, 0, (rnd.nextFloat() - 0.5) * 16), 1.5F, 0.6F);
            if ((t - b.vision) % 70 == 0) CineSound.flat("minecraft:ambient.soul_sand_valley.additions", 0.6F, 0.8F);
            if (t == b.vision + 4) CineSound.flat("minecraft:event.raid.horn", 0.5F, 0.6F);
        }
        if (t == deathT()) {
            CineFx.flash(0xBFEFFF, 0.5F, 0.1F);
            CineFx.shake(armyMid(c, t), 30, 0.7F, 20);
            CineSound.flat("minecraft:entity.warden.sonic_boom", 0.8F, 0.5F);
        }
        // every soul goes up at once
        for (int i = 0; i < FALLEN.length; i++) {
            int fall = fallT(i);
            if (t == fall + 6) CineSound.at("minecraft:entity.vex.death", fallenAt(c, i, t), 0.5F, 0.5F);
            if (t == fall) {
                // struck: a cry, armour hitting stone
                CineSound.at(i % 3 == 0 ? "minecraft:entity.wither_skeleton.death" : i % 3 == 1 ? "minecraft:entity.zombie.death" : "minecraft:entity.skeleton.death",
                        fallenAt(c, i, t), 1.4F, 0.6F + rnd.nextFloat() * 0.3F);
                if (i % 2 == 0) CineSound.at("minecraft:item.armor.equip_netherite", fallenAt(c, i, t), 1.2F, 0.5F);
            }
            if (t >= fall + 18 && t < fall + 40 && t % 4 == 0)
                Ember.drift(fallenAt(c, i, t).add((rnd.nextFloat() - 0.5) * 0.8, 0.4 + rnd.nextFloat() * 1.4, (rnd.nextFloat() - 0.5) * 0.8), new Vec3(0, 0.04, 0), "minecraft:soul_fire_flame", 20, 0.25F, 0xFFFFFF, 0.9F);
            if (t == fall + 22) {
                CineSound.at("minecraft:particle.soul_escape", fallenAt(c, i, t), 1.6F, 0.6F + rnd.nextFloat() * 0.5F);
                if (i % 3 == 0) CineSound.at("ydtwo:twisted_warden.soul_whispers", fallenAt(c, i, t), 1.0F, 1.0F + rnd.nextFloat() * 0.3F);
            }
        }
        if (t == b.back) {
            CineFx.flash(0x000000, 1.0F, 0.05F);
            CineFx.tint(0, 0);
        }
        // ---- something is coming
        if (t == b.omen + 30) CineSound.at("netherman:giant_bell", a.add(c.front.scale(-30)).add(0, 10, 0), 3F, 0.5F);
        if (t == b.omen) {
            int from = b.omen, to = b.hush;
            omenDrone = CineSound.ramp("minecraft:ambient.soul_sand_valley.loop", null, x -> 0.9F * ramp(x, from, to - 30) * (1 - ramp(x, to - 4, to)),
                    x -> 0.5F + 0.2F * ramp(x, from, to));
            CineFx.tint(0x200000, 0.08F);
        }
        if (t > b.omen && t < b.hush) {
            float k = ramp(t, b.omen, b.hush);
            // the heart slows as the dread grows; the ground answers with a rumble, closer each time
            int beat = (int) Mth.lerp(k, 26, 40);
            if ((t - b.omen) % beat == 0) CineSound.flat("minecraft:entity.warden.heartbeat", 0.8F + 0.6F * k, 0.6F - 0.1F * k);
            if ((t - b.omen) % 45 == 20) {
                // something vast breathing under the floor (Nether Mansion's own Azazel)
                CineSound.at("netherman:breath_azazel", a.add(0, -3, 0), 1.2F + 1.2F * k, 0.6F);
                CineSound.at("minecraft:block.basalt.break", a, 3F, 0.4F);
                CineFx.shake(a, 40, 0.25F + 0.8F * k, 26);
            }
            if (t % 4 == 0) Ember.drift(a.add((rnd.nextFloat() - 0.5) * 10, 0.1, (rnd.nextFloat() - 0.5) * 10), new Vec3(0, 0.05 + 0.1 * k, 0),
                    "minecraft:ash", 40, 0.25F, 0xFF5030, 0.9F);
            CineFx.vignette(0.4F + 0.4F * k);
        }
        if (t == b.eyes) {
            CineSound.flat("netherman:whisper", 0.5F, 0.8F);
            CineSound.flat("minecraft:block.respawn_anchor.deplete", 0.6F, 0.4F);
        }
        if (t == b.hush) {
            // a breath of nothing at all
            if (omenDrone != null) omenDrone.end();
            CineFx.fade(0.6F, 0.08F);
        }
        if (t == b.azazel) CineFx.fade(0, 0.2F);
        // ---- his teacher, himself
        // ---- his teacher, himself: he does not arrive, he is simply there; quiet, close, never raised
        // he comes, and the whole Nether wakes and trembles under it (every sound in your head: positional ones out at his mask faded and cut
        // as the camera moved off him)
        if (t == b.azazel) {
            CineFx.flash(0xFF2A10, 0.9F, 0.05F);
            CineFx.shake(a, 60, 2.2F, 70);
            CineSound.flat("netherman:azazel_phase", 1.0F, 0.6F);
            CineSound.flat("netherman:riftsound", 1.0F, 0.6F);
            CineSound.flat("minecraft:entity.generic.explode", 1.0F, 0.4F);
            CineSound.flat("minecraft:entity.wither.spawn", 0.7F, 0.5F);
            CineSound.flat("minecraft:entity.lightning_bolt.thunder", 1.0F, 0.5F);
            CineSound.flat("minecraft:entity.warden.sonic_boom", 0.7F, 0.4F);
            CineSound.flat("netherman:giant_bell", 1.0F, 0.5F);
            CineFx.tint(0x300000, 0.10F);
            // under all of him, the whispering of the things that serve him, never stopping
            int from = b.azazel, to = b.gone;
            whispers = CineSound.ramp("netherman:whisper", null, x -> 0.35F * ramp(x, from, from + 40) * (1 - ramp(x, to - 10, to + 20)), x -> 0.75F);
        }
        if (t >= b.azazel && t < b.azazel + 50) ModFx.redColumn(a, 2.5, 10, rnd);
        // the quake rolls on: the floor bucks, rock breaks, fire and ash burst up out of it, the ground roaring
        if (t > b.azazel && t < b.azazel + 90) {
            float k = 1 - ramp(t, b.azazel, b.azazel + 90);
            if ((t - b.azazel) % 8 == 0) CineFx.shake(a, 30, 0.5F + 1.6F * k, 10);
            if ((t - b.azazel) % 6 == 0) CineSound.flat(rnd.nextBoolean() ? "minecraft:block.basalt.break" : "minecraft:block.netherrack.break", 0.8F * k + 0.2F, 0.4F + rnd.nextFloat() * 0.3F);
            if ((t - b.azazel) % 14 == 4) CineSound.flat("minecraft:entity.warden.dig", 0.9F * k + 0.1F, 0.5F);
            if ((t - b.azazel) % 20 == 10) CineSound.flat("minecraft:entity.generic.explode", 0.5F * k, 0.4F + rnd.nextFloat() * 0.2F);
            if ((t - b.azazel) % 25 == 12) CineSound.flat("netherman:breath_azazel", 0.8F, 0.5F);
            for (int i = 0; i < (int) (14 * k); i++) {
                Vec3 p = a.add((rnd.nextFloat() - 0.5) * 24, 0.1, (rnd.nextFloat() - 0.5) * 24);
                Ember.drift(p, new Vec3((rnd.nextFloat() - 0.5) * 0.1, 0.2 + rnd.nextFloat() * 0.4, (rnd.nextFloat() - 0.5) * 0.1),
                        rnd.nextInt(3) == 0 ? "minecraft:lava" : rnd.nextBoolean() ? "minecraft:flame" : "minecraft:large_smoke", 30 + rnd.nextInt(30), 0.08F + rnd.nextFloat() * 0.12F, 0xFFFFFF, 1F);
            }
            // dust and stone falling from the dark above
            for (int i = 0; i < (int) (8 * k); i++)
                Ember.drift(a.add((rnd.nextFloat() - 0.5) * 30, 12 + rnd.nextFloat() * 6, (rnd.nextFloat() - 0.5) * 30), new Vec3(0, -0.35, 0), "minecraft:ash", 50, 0.3F, 0x806050, 1F);
        }
        if (t == b.azazel + 22) {
            CineSound.flat("netherman:azazel_idle1", 0.9F, 0.5F);
            CineFx.flash(0xFF3020, 0.4F, 0.06F);
        }
        if (t == b.fool) azazelLine(c, "h_fool");
        if (t == b.gate) azazelLine(c, "h_gate");
        if (t == b.craft) azazelLine(c, "h_craft");
        if (t == b.you - 10) CineSound.flat("netherman:azazel_idle2", 0.8F, 0.6F);
        if (t == b.you) azazelLine(c, "h_you");
        if (t == b.come) azazelLine(c, "h_come");
        if (t == b.come - 30 || t == b.gate - 20) CineSound.flat("netherman:azazel_pray", 0.8F, 0.55F);
        // he goes: a last breath, then he bursts into golden dust that hangs in the hall and settles
        if (t == b.gone - 24) {
            CineSound.flat("netherman:breath_azazel", 0.8F, 0.7F);
            CineSound.flat("minecraft:block.beacon.deactivate", 0.6F, 0.5F);
        }
        if (t == b.gone - 10) CineSound.flat("minecraft:block.amethyst_block.resonate", 1.0F, 0.5F);
        if (t == b.gone) {
            CineFx.flash(0xFFE6A0, 0.85F, 0.04F);
            CineFx.shake(a, 30, 0.9F, 20);
            CineFx.tint(0x3A2A00, 0.10F);
            CineSound.flat("netherman:flash", 0.8F, 0.7F);
            CineSound.flat("minecraft:entity.generic.explode", 0.7F, 0.5F);
            CineSound.flat("minecraft:block.amethyst_block.break", 1.2F, 0.5F);
            CineSound.flat("minecraft:entity.illusioner.mirror_move", 1.0F, 0.6F);
            CineSound.flat("minecraft:block.respawn_anchor.deplete", 0.8F, 0.6F);
            Vec3 f = azazelFace(c), mid = azazelAt(c, t).add(0, 1.6 * AZ_SCALE, 0);
            for (int i = 0; i < 520; i++) {
                // out of his whole height, flung wide, slowing to hang in the air
                Vec3 from = mid.add((rnd.nextDouble() - 0.5) * 2.4, (rnd.nextDouble() - 0.4) * 3.4 * AZ_SCALE, (rnd.nextDouble() - 0.5) * 2.4);
                Vec3 d = from.subtract(mid).normalize().scale(0.25 + rnd.nextDouble() * 0.7).add(0, 0.05, 0);
                String sp = rnd.nextInt(3) == 0 ? "netherexp:gold_glimmer" : rnd.nextInt(2) == 0 ? "minecraft:glow" : "cataclysm:blast_dust_" + rnd.nextInt(6);
                int col = rnd.nextInt(4) == 0 ? 0xFFF4C8 : rnd.nextBoolean() ? 0xFFC93A : 0xE8A21C;
                Ember.drift(from, d, sp, 70 + rnd.nextInt(90), 0.08F + rnd.nextFloat() * 0.2F, col, 1F);
            }
        }
        // the dust falls through the dark, glinting; the hall breathes out
        if (t > b.gone && t < b.title + 30) {
            float k = 1 - ramp(t, b.gone + 20, b.title + 30);
            Vec3 mid = azazelAt(c, b.gone);
            for (int i = 0; i < (int) (10 * k); i++) {
                Vec3 p = mid.add((rnd.nextDouble() - 0.5) * 14, 2 + rnd.nextDouble() * 8, (rnd.nextDouble() - 0.5) * 14);
                Ember.drift(p, new Vec3((rnd.nextDouble() - 0.5) * 0.02, -0.03 - rnd.nextDouble() * 0.03, (rnd.nextDouble() - 0.5) * 0.02),
                        rnd.nextBoolean() ? "netherexp:gold_glimmer" : "minecraft:glow", 60 + rnd.nextInt(40), 0.06F + rnd.nextFloat() * 0.1F, 0xFFD25A, 0.9F);
            }
            if ((t - b.gone) % 9 == 4) CineSound.flat("minecraft:block.amethyst_block.chime", 0.35F * k + 0.05F, 0.6F + rnd.nextFloat() * 0.5F);
        }
        if (t == b.gone + 60) CineFx.tint(0, 0);
    }

    // ================================================================ drawn

    @Override
    public void render(SceneCtx c, PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float partial) {
        float time = c.time(partial);
        Vec3 a = c.anchor;
        if (!fin) renderEcho(c, pose, buffers, cam, time, a);
        else renderFinal(c, pose, buffers, cam, partial, time, a);
    }

    private void renderEcho(SceneCtx c, PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float time, Vec3 a) {
        // the floor under him cracks red where the voice comes up, running out across the hall as the ground shakes
        float red = ramp(time, b.dark, b.rise + 10) * (1 - ramp(time, b.erupt + 20, b.burst));
        if (red > 0) {
            var g = buffers.getBuffer(CineRenderTypes.glow());
            RandomSource r = c.random(5);
            float reach = 1 + 2.2F * smooth(ramp(time, b.shake, b.erupt));
            for (int i = 0; i < 18; i++) {
                double ang = r.nextDouble() * Math.PI * 2;
                Vec3 p = a.add(0, 0.07, 0);
                for (int s = 0; s < 8; s++) {
                    ang += (r.nextDouble() - 0.5) * 0.9;
                    double len = (0.6 + r.nextDouble() * 1.2) * reach * smooth(ramp(time, b.dark + s * 4, b.rise + 10 + s * 4));
                    Vec3 q = p.add(Math.cos(ang) * len, 0, Math.sin(ang) * len);
                    Draw.strip(g, pose, cam, p, q, 0.2 - s * 0.02, Draw.argb(0.9F * red, 1F, 0.25F, 0.1F), Draw.argb(0, 0.5F, 0, 0));
                    p = q;
                }
            }
            buffers.endBatch(CineRenderTypes.glow());
            HelvarFx.light(pose, buffers, cam, a.add(0, 0.4, 0), 4.5F * red * reach, HelvarFx.argbA(0xFF2010, 0.4F * red * (0.8F + 0.2F * Mth.sin(time * 0.4F))), HelvarFx.GLOW, 0);
            buffers.endBatch();
        }
        // his teacher's eyes, red in the black over the place, as the voice comes up
        float eyesK = ramp(time, b.rise - 10, b.rise + 6) * (1 - ramp(time, b.erupt, b.erupt + 20));
        if (eyesK > 0) {
            RandomSource r = c.random(77);
            Vec3 top = a.add(0, 9, 0).add(c.front.scale(-3));
            HelvarFx.light(pose, buffers, cam, top, 12F, HelvarFx.argbA(0xFF2A10, 0.3F * eyesK), HelvarFx.GLOW, 0);
            for (int i = 0; i < 13; i++) {
                float open = ramp(time, b.rise - 8 + i * 2, b.rise + 2 + i * 2) * eyesK;
                Vec3 p = top.add(c.right.scale((r.nextFloat() - 0.5) * 16)).add(0, (r.nextFloat() - 0.5) * 6, 0).add(c.front.scale((r.nextFloat() - 0.5) * 4));
                HelvarFx.light(pose, buffers, cam, p, 0.8F + r.nextFloat() * 0.9F, HelvarFx.argbA(0xFF5030, open), HelvarFx.FLARE, 0);
            }
            buffers.endBatch();
        }
        // the pillars of souls through the hall: columns of cold light, flaring as each bursts up, guttering to the burst
        for (int i = 0; i < PILLARS; i++) {
            float age = time - pillarT(i);
            if (age < 0 || time > b.burst + 6) continue;
            float k = Math.min(1, age / 4F) * (1 - ramp(time, b.burst, b.burst + 6));
            float flare = 1 + 1.5F * Math.max(0, 1 - age / 10F);
            Vec3 base = pillar(c, i);
            float h = 22 * smooth(Math.min(1, age / 6F));
            for (int s2 = 0; s2 < 12; s2++) {
                float y = h * s2 / 11F;
                float flick = 0.8F + 0.2F * Mth.sin(time * 0.9F + s2 + i);
                HelvarFx.light(pose, buffers, cam, base.add(0, y, 0), (1.4F - 0.5F * s2 / 11F) * flare, HelvarFx.argbA(SOUL, 0.35F * k * flick), HelvarFx.GLOW, 0);
            }
            HelvarFx.light(pose, buffers, cam, base.add(0, 0.3, 0), 3F * flare, HelvarFx.argbA(0xBFF8FF, 0.5F * k), HelvarFx.FLARE, time * 0.02F);
            if (age < 14) HelvarFxDraw.burstSprite(buffers, pose, cam, HelvarFxDraw.rings(), base.add(0, 0.3, 0), 2.2F, age, 14, 0xBFF8FF);
        }
        buffers.endBatch();
        // the great pillar out of his circle at the burst, as high as the hall, burning down
        float gp = time - b.burst;
        if (gp > 0 && gp < 70) {
            float k = (1 - ramp(gp, 40, 70)) * Math.min(1, gp / 2F);
            float w = 1 + 2F * (1 - ramp(gp, 0, 20));
            for (int s2 = 0; s2 < 22; s2++) {
                float y = 40F * s2 / 21F * smooth(Math.min(1, gp / 5F));
                HelvarFx.light(pose, buffers, cam, a.add(0, y, 0), 3.6F * w, HelvarFx.argbA(SOUL, 0.5F * k), HelvarFx.GLOW, 0);
                HelvarFx.light(pose, buffers, cam, a.add(0, y, 0), 1.6F * w, HelvarFx.argbA(0xFFFFFF, 0.6F * k), HelvarFx.GLOW, 0);
            }
            buffers.endBatch();
        }
        // geysers of souls up out of the cracks, streams of them into the ball
        float storm = ramp(time, b.erupt, b.erupt + 10) * (1 - ramp(time, b.burst, b.burst + 3));
        if (storm > 0) {
            Vec3 ballP = ballAt(c);
            for (int i = 0; i < GEYSERS; i++) {
                float ga = time - (b.erupt + i * 4);
                if (ga < 0) continue;
                Vec3 g = geyser(c, i);
                HelvarFxDraw.soulStream(buffers, pose, cam, g.add(0, 2, 0), ballP, time, 5, storm, i);
                if (ga < 14) HelvarFxDraw.burstSprite(buffers, pose, cam, HelvarFxDraw.rings(), g.add(0, 0.3, 0), 2.6F, ga, 14, 0xBFF8FF);
            }
            buffers.endBatch();
        }
        // the ball of souls
        float ball = ramp(time, b.erupt + 6, b.ball + 10) * (1 - ramp(time, b.burst, b.burst + 3));
        if (ball > 0) {
            Vec3 bp = ballAt(c);
            float grow = smooth(ramp(time, b.erupt, b.burst));
            HelvarFxDraw.orbitFaces(buffers, pose, cam, bp, 1.2 + 2.4 * grow, time, 12, 0.4, 0.09, ball, 1);
            HelvarFxDraw.orbitFaces(buffers, pose, cam, bp, 1.0 + 2.2 * grow, time, 10, -1.1, -0.12, ball, 5);
            HelvarFxDraw.orbitFaces(buffers, pose, cam, bp, 0.8 + 2.0 * grow, time, 8, 1.4, 0.15, ball, 9);
            // lightning off it to the floor, more and more
            int bolts = 1 + (int) (6 * grow);
            for (int i = 0; i < bolts; i++) {
                double an = i * 2.4 + (int) (time / 4) * 1.3;
                Vec3 to = a.add(Math.cos(an) * (3 + i * 1.2), 0.1, Math.sin(an) * (3 + i * 1.2));
                HelvarFxDraw.lightning(buffers, pose, cam, bp, to, time, i + 31, 0.06F, HelvarFxDraw.BLUE, ball * (0.5F + 0.5F * Mth.sin(time * 1.7F + i)));
            }
            HelvarFxDraw.seal(buffers, pose, cam, a.add(0, 0.06, 0), 4 + 7 * grow, -time * 0.015, HelvarFxDraw.BLUE, ball * 0.9F);
            buffers.endBatch();
            Vec3 at = bp;
            float pulse = 0.85F + 0.15F * Mth.sin(time * (0.4F + 0.6F * grow));
            HelvarFx.light(pose, buffers, cam, at, (1.2F + 4.2F * grow) * pulse, HelvarFx.argbA(SOUL, 0.55F * ball), HelvarFx.GLOW, 0);
            HelvarFx.light(pose, buffers, cam, at, (0.6F + 2.4F * grow) * pulse, HelvarFx.argbA(0xE8FCFF, 0.7F * ball), HelvarFx.FLARE, time * 0.02F);
            for (int i = 0; i < 16; i++) {
                double an = time * (0.05 + 0.01 * (i % 4)) + i * Math.PI * 2 / 16;
                double tilt = (i % 4) * 0.8;
                double rr = 0.8 + 2.2 * grow;
                Vec3 p = at.add(Math.cos(an) * rr, Math.sin(an) * Math.sin(tilt) * rr, Math.sin(an) * Math.cos(tilt) * rr);
                HelvarFx.light(pose, buffers, cam, p, 0.35F + 0.25F * grow, HelvarFx.argbA(SOUL, 0.8F * ball), HelvarFx.GLOW, 0);
            }
            buffers.endBatch();
        }
        shockwave(pose, buffers, cam, a, time - b.burst);
        // the burst itself: a dome of soul fire, light, rings, bolts flung out
        float age = time - b.burst;
        if (age > 0 && age < 40) {
            float k = age / 40F;
            HadeanFx.shockwave(pose, buffers, cam, a, age, 26, 34, HelvarFxDraw.BLUE);
            HelvarFxDraw.burstSprite(buffers, pose, cam, new net.minecraft.resources.ResourceLocation[]{HelvarFxDraw.IMPACT}, ballAt(c), 14F, age, 22, 0xD8FCFF);
            HelvarFxDraw.burstSprite(buffers, pose, cam, HelvarFxDraw.rings(), ballAt(c), 10F, age, 16, 0x9FE8FF);
            if (age < 12) for (int i = 0; i < 8; i++) {
                double an = i * Math.PI / 4;
                HelvarFxDraw.lightning(buffers, pose, cam, ballAt(c), a.add(Math.cos(an) * 12, 0.2, Math.sin(an) * 12), time, i + 51, 0.08F, HelvarFxDraw.BLUE, 1 - age / 12F);
            }
            buffers.endBatch();
        }
        // the spirit: a cold light round him, a storm of the souls he has kept turning round him, and his eyes
        float spirit = ramp(time, b.burst, b.burst + 10);
        if (spirit > 0) {
            Vec3 ch = chest(c);
            HelvarFx.light(pose, buffers, cam, ch, 5.5F, HelvarFx.argbA(0x3FA8FF, 0.14F * spirit), HelvarFx.GLOW, 0);
            float wide = 1 - ramp(time, b.face, b.face + 5) * (1 - ramp(time, b.title, b.title + 10));
            HelvarFxDraw.orbitFaces(buffers, pose, cam, ch, 3.4, time, 12, 0.25, 0.07, spirit * wide, 2);
            HelvarFxDraw.orbitFaces(buffers, pose, cam, ch.add(0, 1.2, 0), 2.6, time, 9, -0.5, -0.1, spirit * 0.8F * wide, 6);
            // his eyes: in the close-up they burn white, too bright to look at
            Vec3 e = eyes(c);
            float stare = ramp(time, b.face, b.face + 4) * (1 - ramp(time, b.title + 10, b.title + 40));
            Vec3 side = c.right.scale(0.22);
            for (int s2 = -1; s2 <= 1; s2 += 2) {
                float pulse = 0.85F + 0.15F * Mth.sin(time * 1.9F + s2);
                HelvarFx.light(pose, buffers, cam, e.add(side.scale(s2)), (0.18F + 0.45F * stare) * pulse, HelvarFx.argbA(0xFFFFFF, 0.6F * spirit + 0.4F * stare), HelvarFx.FLARE, time * 0.03F * s2);
                HelvarFx.light(pose, buffers, cam, e.add(side.scale(s2)), (0.6F + 1.6F * stare) * pulse, HelvarFx.argbA(0x38A8FF, 0.5F * spirit + 0.4F * stare), HelvarFx.GLOW, 0);
            }
            buffers.endBatch();
        }
    }

    private void renderFinal(SceneCtx c, PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float partial, float time, Vec3 a) {
        // light breaking out of him, then the burst
        float crack = ramp(time, b.crack, b.burst) * (1 - ramp(time, b.burst, b.burst + 4));
        if (crack > 0) {
            Vec3 ch = chest(c);
            var g = buffers.getBuffer(CineRenderTypes.glow());
            RandomSource r = c.random(9);
            for (int i = 0; i < 10; i++) {
                Vec3 d = new Vec3(r.nextDouble() - 0.5, r.nextDouble() - 0.5, r.nextDouble() - 0.5).normalize();
                Draw.strip(g, pose, cam, ch, ch.add(d.scale((0.8 + r.nextDouble() * 1.8) * crack)), 0.12 * crack, Draw.argb(0.9F * crack, 0.8F, 0.97F, 1F), Draw.argb(0, 0.3F, 0.7F, 1F));
            }
            buffers.endBatch(CineRenderTypes.glow());
            HelvarFx.light(pose, buffers, cam, ch, 1 + 3 * crack, HelvarFx.argbA(0xE8FCFF, 0.6F * crack), HelvarFx.FLARE, time * 0.03F);
            buffers.endBatch();
        }
        shockwave(pose, buffers, cam, a, time - b.burst);
        // he bursts into souls: every one he held flung out of him across the hall and up into the dark
        float sa = time - b.burst;
        if (sa > 0 && sa < 60) {
            Vec3 ch = burstAt != null ? burstAt : chest(c);
            for (int i = 0; i < 90; i++) {
                RandomSource r = RandomSource.create(i * 17L + 3);
                Vec3 d = new Vec3(r.nextDouble() - 0.5, r.nextDouble() * 0.9 - 0.15, r.nextDouble() - 0.5).normalize();
                double reach = 6 + r.nextDouble() * 12;
                final int fi = i;
                Spirits.draw(buffers, pose, cam, x -> {
                    float k = Math.max(0, x - b.burst) / 40F;
                    double e = 1 - Math.pow(1 - Math.min(1, k), 3);
                    return Spirits.wiggle(ch.add(d.scale(reach * e)).add(0, 3 * k * k, 0), d, x, fi, 0.4);
                }, time, 6, 1.1F, 1 - ramp(sa, 30, 60), i);
            }
        }
        goldBurst(c, pose, buffers, cam, time);
        // ---- the Nether, and its army: marching, struck down together, their souls finally leaving them
        float vis = ramp(time, b.vision - 4, b.vision + 6) * (1 - ramp(time, b.back - 4, b.back));
        if (vis > 0.01F) {
            nether(c, pose, buffers, cam, time, vis);
            for (int i = 0; i < FALLEN.length; i++) {
                Entity e = Ghost.actor(FALLEN[i], "hv_fallen" + i);
                if (e == null) continue;
                int fall = fallT(i);
                float in = ramp(time, b.vision, b.vision + 8);
                // struck, it stops where it stands, flares white, and fades as its soul leaves it: no toppling (the vanilla death roll laid
                // them on their sides in a heap, glitched)
                float gone = 1 - ramp(time, fall + 6, fall + 40);
                float flare = ramp(time, fall, fall + 3) * (1 - ramp(time, fall + 3, fall + 16));
                final int fi = fall;
                Vec3 at = fallenAt(c, i, time);
                boolean walking = time < fall;
                if (gone > 0.01F) Ghost.draw(e, at, armyYaw(c), 1F, HelvarFx.argbA(0xFFFFFF, Math.min(1F, (1F + flare) * vis * in * gone)),
                        pose, buffers, cam, partial,
                        en -> {
                            en.tickCount = walking ? (int) time + fi * 3 : fi + fi * 3;
                            if (en instanceof LivingEntity l) {
                                l.setHealth(l.getMaxHealth());
                                l.deathTime = 0;
                                // their legs step once a tick at a march's pace (stepped every frame they ran), and GeckoLib bodies walk only when
                                // they are moving: give them the march's own velocity
                                int tick = (int) time;
                                if (STEPPED.getOrDefault(en, -1) != tick) {
                                    STEPPED.put(en, tick);
                                    l.walkAnimation.update(walking ? 0.42F : 0F, 0.4F);
                                }
                                Vec3 v = walking ? c.front.scale(MARCH) : Vec3.ZERO;
                                l.setDeltaMovement(v);
                            }
                        }, false, true, 0F, true);
                // its souls, let go at last: Yazz's spirits wriggling up out of it into the dark
                Vec3 chestAt = fallenAt(c, i, fall).add(0, 1.2, 0);
                for (int k = 0; k < 3; k++) Spirits.escaping(buffers, pose, cam, chestAt.add(0, k * 0.3, 0), time, fall + 20 + k * 5, 150, 1.1F, vis, i * 3 + k);
            }
            buffers.endBatch();
        }
        // ---- something coming: red light welling up through the floor where he died, pulsing, wider each beat; then two red eyes high in the dark
        float dread = ramp(time, b.omen, b.omen + 60) * (1 - ramp(time, b.azazel + 10, b.azazel + 40));
        if (dread > 0.01F) {
            float k = ramp(time, b.omen, b.hush);
            float pulse = 0.65F + 0.35F * Mth.sin(time * (0.12F + 0.1F * k));
            HelvarFx.light(pose, buffers, cam, a.add(0, 0.08, 0), 3F + 9F * k, HelvarFx.argbA(0xFF1A08, 0.5F * dread * pulse), HelvarFx.GLOW, 0);
            float eyes = ramp(time, b.eyes, b.eyes + 24) * (1 - ramp(time, b.azazel + 30, b.azazel + 50));
            if (eyes > 0.01F) {
                Vec3 over = a.add(c.front.scale(-1.5)).add(0, 8.2, 0);
                for (int side = -1; side <= 1; side += 2) {
                    Vec3 eye = over.add(c.right.scale(0.55 * side));
                    HelvarFx.light(pose, buffers, cam, eye, 0.5F, HelvarFx.argbA(0xFF2A18, eyes), HelvarFx.FLARE, time * 0.01F);
                    HelvarFx.light(pose, buffers, cam, eye, 1.8F, HelvarFx.argbA(0xFF1008, 0.35F * eyes), HelvarFx.GLOW, 0);
                }
            }
            buffers.endBatch();
        }
        // ---- his teacher, himself: a cocoon of red light breaking open over the place, the Chariot unfurling out of it
        float here = ramp(time, b.azazel, b.azazel + 20) * (1 - ramp(time, b.gone - 8, b.gone));
        if (here > 0.01F) {
            Vec3 at = azazelAt(c, time), face = at.add(0, 2.94 * AZ_SCALE, 0);
            float bloom = ramp(time, b.azazel, b.azazel + 24) * (1 - ramp(time, b.azazel + 24, b.azazel + 60));
            // a low red light under him and almost nothing on him: he is mostly shadow
            HelvarFx.light(pose, buffers, cam, face, 9F * (0.3F + bloom), HelvarFx.argbA(0xFF2010, (0.08F + 0.3F * bloom) * here), HelvarFx.GLOW, 0);
            HelvarFx.light(pose, buffers, cam, face, 2.5F * bloom, HelvarFx.argbA(0xFFD0B0, 0.5F * bloom), HelvarFx.FLARE, time * 0.02F);
            buffers.endBatch();
            if (net.minecraftforge.fml.ModList.get().isLoaded("netherman")) AzazelActor.draw(c, at, yawTo(c, at, time), AZ_SCALE, time - b.azazel, b, pose, buffers, cam, partial,
                    // the dark he comes out of, a little light as he speaks to you, gold as he goes
                    Math.round(3 + 3 * ramp(time, b.you - 10, b.you + 30) + 9 * ramp(time, b.gone - 22, b.gone)));
            // he goes: gold light swelling through him, then the burst
            float out = ramp(time, b.gone - 22, b.gone);
            if (out > 0) {
                HelvarFx.light(pose, buffers, cam, face.add(0, -1.5, 0), 6F * out, HelvarFx.argbA(0xFFC93A, 0.6F * out), HelvarFx.GLOW, 0);
                HelvarFx.light(pose, buffers, cam, face, 2F * out, HelvarFx.argbA(0xFFF4C8, out), HelvarFx.FLARE, time * 0.05F);
                buffers.endBatch();
            }
        }
    }

    /** The golden burst he goes in: a flash of gold, rings of it out across the hall, a glow that dies slowly. */
    private void goldBurst(SceneCtx c, PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float time) {
        float age = time - b.gone;
        if (age <= 0 || age > 80) return;
        Vec3 mid = azazelAt(c, b.gone).add(0, 1.6 * AZ_SCALE, 0);
        HelvarFx.light(pose, buffers, cam, mid, 4F + 10F * HelvarFxDraw.ease(age / 10F), HelvarFx.argbA(0xFFC93A, 0.7F * (1 - ramp(age, 4, 60))), HelvarFx.GLOW, 0);
        HelvarFx.light(pose, buffers, cam, mid, 6F * (1 - ramp(age, 0, 14)), HelvarFx.argbA(0xFFF8E0, 1 - ramp(age, 0, 14)), HelvarFx.FLARE, time * 0.03F);
        buffers.endBatch();
        var g = buffers.getBuffer(CineRenderTypes.glow());
        for (int w = 0; w < 3; w++) {
            float aw = age - w * 6;
            if (aw <= 0 || aw >= 40) continue;
            double rr = 1 + aw * (0.7 - 0.12 * w);
            float al = (1 - aw / 40F) * (1F - 0.25F * w);
            Draw.ring(g, pose, cam, mid.add(0, -1.2 + w * 1.2, 0), rr, rr + 0.8, 64, Draw.argb(0.8F * al, 1F, 0.82F, 0.35F), Draw.argb(0, 1F, 0.6F, 0.1F));
        }
        buffers.endBatch(CineRenderTypes.glow());
    }

    /** Azazel turned over the hall (where the camera has watched from), then from {@code you} round to the one watching. */
    private float yawTo(SceneCtx c, Vec3 at, float time) {
        Vec3 hall = c.front, me = viewer(c).subtract(at).multiply(1, 0, 1);
        if (me.lengthSqr() < 1e-4) me = hall;
        float yHall = (float) Math.toDegrees(Math.atan2(-hall.x, hall.z)), yMe = (float) Math.toDegrees(Math.atan2(-me.x, me.z));
        return yHall + Mth.wrapDegrees(yMe - yHall) * smooth(ramp(time, b.you - 16, b.you + 4));
    }

    private static void shockwave(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, Vec3 a, float age) {
        if (age <= 0 || age >= 44) return;
        var g = buffers.getBuffer(CineRenderTypes.glow());
        for (int w = 0; w < 2; w++) {
            float aw = age - w * 10;
            if (aw <= 0 || aw >= 34) continue;
            double rr = 2 + aw * (1.7 - 0.4 * w);
            float al = (1 - aw / 34F) * (w == 0 ? 1F : 0.6F);
            Draw.ring(g, pose, cam, a.add(0, 0.1, 0), rr, rr + 1.8, 72, Draw.argb(0.9F * al, 0.6F, 0.95F, 1F), Draw.argb(0, 0.2F, 0.5F, 1F));
        }
        buffers.endBatch(CineRenderTypes.glow());
    }

    @Override
    public @Nullable Fog fog(SceneCtx c, float partial) {
        float time = c.time(partial);
        if (fin) {
            // the Nether, once the army is in view; else the dark of the hall
            float nv = ramp(time, b.vision - 4, b.vision + 2) * (1 - ramp(time, b.back - 2, b.back));
            if (nv > 0.5F) return new Fog(1F, 50, 0.22F, 0.05F, 0.03F);
            // the wait: the dark closes in, reddening
            float dread = ramp(time, b.omen, b.hush) * (1 - ramp(time, b.azazel + 20, b.azazel + 60));
            if (dread > 0.01F) return new Fog(1F, Mth.lerp(dread, 24, 13), Mth.lerp(dread, 0.02F, 0.09F), 0.01F, 0.01F);
            // while he is here, a close red dark: he is half in it
            float him = ramp(time, b.azazel + 40, b.azazel + 70) * (1 - ramp(time, b.gone, b.gone + 40));
            if (him > 0.01F) return new Fog(1F, Mth.lerp(him, 24, 19), Mth.lerp(him, 0.02F, 0.05F), 0.005F, 0.005F);
            float k = ramp(time, 10, b.rage) * (1 - ramp(time, b.title + 20, b.end));
            return new Fog(k, 24, 0.02F, 0.01F, 0.02F);
        }
        float k = ramp(time, 10, b.sink) * (1 - ramp(time, b.title + 20, b.end));
        float red = ramp(time, b.rise - 10, b.rise + 10) * (1 - ramp(time, b.erupt, b.burst));
        float blue = ramp(time, b.burst, b.burst + 10);
        return new Fog(k, 26 - 8 * ramp(time, b.teacher, b.dark) + 6 * blue, Mth.lerp(red, 0.01F, 0.12F), Mth.lerp(blue, 0.01F, 0.03F), Mth.lerp(red, 0.05F, 0.01F) + 0.06F * blue);
    }

    @Override
    public void end(SceneCtx c) {
        candles.restore();
        CineFx.vignette(0);
        CineFx.tint(0, 0);
    }
}
