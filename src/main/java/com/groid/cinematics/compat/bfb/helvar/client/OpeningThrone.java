package com.groid.cinematics.compat.bfb.helvar.client;

import com.groid.cinematics.cinema.client.CineScript;
import com.groid.cinematics.cinema.client.CineSound;
import com.groid.cinematics.cinema.client.SceneCtx;
import com.groid.cinematics.cinema.client.Shot;
import com.groid.cinematics.cinema.fx.Ember;
import com.groid.cinematics.cinema.fx.Actor;
import com.groid.cinematics.compat.bfb.helvar.HelvarBeats;
import com.groid.cinematics.compat.bfb.helvar.HelvarOpening;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

import static com.groid.cinematics.compat.bfb.helvar.client.OpeningKit.in;
import static com.groid.cinematics.compat.bfb.helvar.client.OpeningKit.ramp;
import static com.groid.cinematics.compat.bfb.helvar.client.OpeningKit.smooth;

/**
 * 0:00 - 0:15.75, the song's strings: Helvar on his throne, in the dark of his own hall (darker than it is). He knows.
 * <pre>
 *    0  fade up from black: far down the hall, low, creeping toward the dais
 *   48  his visor, low and close: "I see what you have done."
 *  132  round the dais, low and wide: he lifts his head: "The time is near."
 *  200  the strings swell: his gauntlet closing on the arm of the throne; his seal burning up under him, from above
 *  230  in on him as he leans forward: "Are you ready... to fight a god?"
 *  290  the spiral: corkscrewing in on his visor, faster and faster, into the light of his eyes on the drums (315); white
 * </pre>
 */
final class OpeningThrone extends OpeningReel {
    static final int FADE = 0, DONE = 48, NEAR = 132, SWELL = 200, SEAL = 214, GOD = 230, SPIRAL = 290, DRUMS = HelvarOpening.DRUMS;
    /** When each line is said (song ticks). */
    static final int L_DONE = 52, L_NEAR = 140, L_GOD = 228;
    private static final String KEY = "throne";

    OpeningThrone(SceneCtx c) {
        super(c);
    }

    @Override
    float from() {
        return 0;
    }

    @Override
    float to() {
        return DRUMS + 8;
    }

    private Vec3 eyes() {
        return OpeningKit.eyes(KEY, a, front);
    }

    private Vec3 hand() {
        var h = OpeningKit.helvar(KEY);
        if (h != null) {
            Vec3 p = HelvarStage.rightHand(h);
            if (p.distanceToSqr(a) < 400 && p.distanceToSqr(a) > 0.01) return p;
        }
        return a.add(right.scale(1.7)).add(front.scale(0.6)).add(0, 4.6, 0);
    }

    @Override
    Shot shot(float s) {
        Vec3 e = eyes();
        Vec3 up = new Vec3(0, 1, 0);
        switch (OpeningKit.cut(s, FADE, DONE, NEAR, SWELL, SEAL, GOD, SPIRAL, DRUMS)) {
            case 0 -> {
                // far down the hall, low: creeping in, a long lens, the dais a shape in the dark
                float k = s / DONE;
                return shot(at(36 - 8 * k, -5.5 + 1.8 * k, 2.0 + 0.6 * k), a.add(0, 5.5, 0), 34);
            }
            case 1 -> {
                // his visor, low and to his right: a slow push as he speaks
                float k = smooth((s - DONE) / (NEAR - DONE));
                Vec3 eye = e.add(front.scale(5.6 - 1.6 * k)).add(right.scale(2.4 - 0.9 * k)).add(0, -1.5 + 0.4 * k, 0);
                return shot(eye, e.add(0, -0.15, 0), 32 - 3 * k, 2 - 2 * k);
            }
            case 2 -> {
                // round the dais, low and wide, from his left to his front: his head comes up
                float k = (s - NEAR) / (SWELL - NEAR);
                float deg = Mth.lerp(smooth(k), -48, -14);
                return shot(round(deg, 13.5 - 2 * k, 2.2 + 0.6 * k), a.add(0, 6.0 + 0.4 * k, 0), 44);
            }
            case 3 -> {
                // his helm in profile on the swell, drifting round toward his face
                float k = (s - SWELL) / (SEAL - SWELL);
                double deg = Mth.lerp(k, 80, 62);
                return shot(round(e, deg, 3.0, -0.15), e.add(0, -0.1, 0), 34, -4);
            }
            case 4 -> {
                // straight down on him: the seal burns up round the throne, turning slowly
                float k = (s - SEAL) / (GOD - SEAL);
                Vec3 mid = a.add(front.scale(2.0));
                double t = Math.toRadians(20 + 40 * k);
                Vec3 off = front.scale(Math.cos(t) * 0.4).add(right.scale(Math.sin(t) * 0.4));
                return shot(mid.add(off).add(0, 17 - 3 * k, 0), mid, 62, 30 * k);
            }
            case 5 -> {
                // in on him as he leans forward: "Are you ready..."
                float k = smooth((s - GOD) / (SPIRAL - GOD));
                Vec3 eye = e.add(front.scale(11.5 - 4.6 * k)).add(right.scale(0.5)).add(0, -0.4 + 0.3 * k, 0);
                return shot(eye, e.add(0, -0.4 + 0.3 * k, 0), 40 - 7 * k);
            }
            case 6 -> {
                // the spiral: a corkscrew in on the visor, faster and faster, the frame turning over and over
                float k = (s - SPIRAL) / (DRUMS - SPIRAL);
                float kk = (float) Math.pow(Mth.clamp(k, 0, 1), 2.1);
                double d = Mth.lerp(kk, 6.9, 0.25), r = 1.5 * (1 - kk);
                double th = Mth.TWO_PI * 2.4 * kk;
                Vec3 eye = e.add(front.scale(d)).add(right.scale(Math.cos(th) * r)).add(up.scale(Math.sin(th) * r));
                return shot(eye, e.add(front.scale(0.2)), Mth.lerp(kk, 33, 9), -560 * kk);
            }
            default -> {
                // inside the light
                return shot(e.add(front.scale(0.25)), e, 9, -560);
            }
        }
    }

    // ------------------------------------------------------------------ him

    private HelvarAnims.Frame frame(float s) {
        HelvarAnims.Frame f = HelvarAnims.Frame.of("intro_animation", 0);
        // bowed over his ledger in the dark, then the head lifts to the hall; up for "the time is near"; leaning in for "a god"
        float bowed = 1 - ramp(s, DONE - 10, DONE + 14);
        f.add("g_read", 0, 0.9F * bowed);
        f.add("g_lookup", 0, 0.7F * ramp(s, L_NEAR - 6, L_NEAR + 24) * (1 - ramp(s, GOD - 4, GOD + 16)));
        f.add("g_fist", 0, ramp(s, SWELL - 2, SWELL + 8) * (1 - ramp(s, GOD, GOD + 12)));
        f.add("g_toward", 0, ramp(s, GOD - 2, GOD + 40));
        f.breathe(s, 0.9F);
        return f;
    }

    @Override
    void tick(int s) {
        if (s == L_DONE) CineSound.voice(HelvarBeats.BANK, "g_done", 3);
        if (s == L_NEAR) CineSound.voice(HelvarBeats.BANK, "g_near", 3);
        if (s == L_GOD) CineSound.voice(HelvarBeats.BANK, "g_god", 3);
        RandomSource rnd = c.random(s);
        // soul-light drifting up through the dark round the dais
        if (s % 2 == 0 && s < DRUMS) {
            Vec3 p = at((rnd.nextDouble() - 0.3) * 14, (rnd.nextDouble() - 0.5) * 16, rnd.nextDouble() * 8);
            Ember.drift(p, new Vec3(0, 0.02 + rnd.nextDouble() * 0.03, 0), rnd.nextFloat() < 0.7F ? "minecraft:soul_fire_flame" : "minecraft:soul_" + rnd.nextInt(11),
                    90, 0.14F, 0xFFFFFF, 0.6F);
        }
    }

    @org.jetbrains.annotations.Nullable private Boolean own;

    /** He is in his own hall: the real Helvar waits where the seated pose puts ours on his bones (he is hidden; ours takes his place). */
    private boolean ownThrone() {
        if (own != null) return own;
        var level = net.minecraft.client.Minecraft.getInstance().level;
        if (level == null) return false;
        Vec3 home = OpeningKit.seatedFeet(a, front);
        own = !level.getEntitiesOfClass(net.unusual.block_factorys_bosses.entity.boss.knight.UnderworldKnightEntity.class,
                new net.minecraft.world.phys.AABB(home, home).inflate(3)).isEmpty();
        return own;
    }

    /** Where his feet go for the seated pose to put him on the seat at the anchor (his own bones, or the drawn throne). */
    private Vec3 feet() {
        return OpeningKit.seatedFeet(a, front);
    }

    /** The pile of bones he sits on (Block Factory's own entity): where his hall's is, or right under the seat. Found once. */
    @org.jetbrains.annotations.Nullable private Vec3 pileAt;
    private float pileYaw;

    private void findPile() {
        if (pileAt != null) return;
        pileAt = OpeningKit.onGround(a);
        pileYaw = c.yaw;
        var level = net.minecraft.client.Minecraft.getInstance().level;
        if (level == null) return;
        var t = net.minecraftforge.registries.ForgeRegistries.ENTITY_TYPES.getValue(new net.minecraft.resources.ResourceLocation(PILE));
        double best = 24 * 24;
        for (var e : level.entitiesForRendering()) {
            if (e.getType() != t) continue;
            double d = e.position().distanceToSqr(a);
            if (d < best) {
                best = d;
                pileAt = e.position();
                pileYaw = e.getYRot();
            }
        }
        com.groid.cinematics.GroidCinematics.LOG.info("[cine] opening: the pile of bones at {} (the seat {})", pileAt, a);
    }

    private static final String PILE = "block_factorys_bosses:pile_of_bones";

    @Override
    void render(float s, PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam) {
        if (!ownThrone()) HelvarFx.throne(ps, buffers, cam, OpeningKit.throneAt(a, front), front, OpeningKit.THRONE_SCALE, 1, 2);
        // the pile of bones under him (the world's own is hidden with everything else)
        findPile();
        var pile = com.groid.cinematics.cinema.fx.Ghost.actor(PILE, "op_pile");
        if (pile != null) Actor.draw(pile, pileAt, pileYaw, 1F, s, Actor.light(pileAt.add(0, 1, 0)), 0F, ps, buffers, cam, null);
        OpeningKit.helvar(KEY, feet(), c.yaw, frame(s), s, Actor.light(a.add(0, 2, 0)), ps, buffers, cam);
        // the seal, burning up under him on the swell and staying lit
        float seal = smooth(ramp(s, SEAL - 4, SEAL + 12));
        if (seal > 0) HelvarFx.sigil(ps, buffers, cam, a.add(front.scale(2.0)).add(0, 0.06, 0), front, 6.5, seal, s);
        buffers.endBatch();
    }

    @Override
    void hud(float s, GuiGraphics g, int w, int h) {
        // up from black, and never all the way: a veil of black over everything; a breath of cold light on the swell; white on the drums
        OpeningKit.wash(g, w, h, 0x000000, Math.max(0.55F, 1F - smooth(ramp(s, 4, 40))));
        float swell = ramp(s, SWELL - 1, SWELL + 1) * (1 - ramp(s, SWELL + 1, SWELL + 9));
        OpeningKit.wash(g, w, h, 0xBFF6FF, 0.35F * swell);
        OpeningKit.speedLines(g, w, h, 0.9F * in(ramp(s, SPIRAL + 6, DRUMS)), 0xDFF6FF, (long) s);
        OpeningKit.wash(g, w, h, 0xFFFFFF, in(ramp(s, DRUMS - 6, DRUMS)));
    }

    @Override
    CineScript.Fog fog(float s) {
        // nothing but him: the dark begins just past him and is total a few blocks behind his throne, from wherever the camera is
        Shot sh = shot(s);
        float d = (float) sh.eye().distanceTo(eyes());
        return new CineScript.Fog(1, d + 5F, 0.0F, 0.0F, 0.0F, Math.max(0.5F, d - 1F));
    }
}
