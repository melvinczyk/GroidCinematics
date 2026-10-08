package com.groid.cinematics.azazel.client;

import com.benji.netherman.entity.AzazelEntity;
import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.azazel.AzazelBeats;
import com.groid.cinematics.client.CineCamera;
import com.groid.cinematics.client.CineFx;
import com.groid.cinematics.client.CineHud;
import com.groid.cinematics.client.CineScript;
import com.groid.cinematics.client.CineSound;
import com.groid.cinematics.client.SceneCtx;
import com.groid.cinematics.client.Shot;
import com.groid.cinematics.client.fx.CineRenderTypes;
import com.groid.cinematics.client.fx.Draw;
import com.groid.cinematics.client.fx.Ember;
import com.groid.cinematics.client.fx.Ghost;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import static com.groid.cinematics.azazel.client.AzazelStage.*;

/**
 * <b>The Mind Broken</b>, as {@link AzazelBeats.Fall} lays it out. The mod's own death animation plays on a client-only copy of him
 * while his mind, dying, speaks to his body: what the Grown kept in the root of the world and the hand that closed on it; why he was
 * two; the knight he gave a throne to; what he condensed, let go. The mask breaks and the light that was his mind goes down through
 * the floor. Then black, and what that has loosed is told: the rarities stand up one by one, the new ones last, and gems go out over
 * the world.
 */
public final class AzazelFallScript implements CineScript {
    private static final AzazelBeats.Fall B = new AzazelBeats.Fall();
    private static final String K = "cine.groidcinematics.azazel.";
    private static final AzazelTalk.Line[] LINES = {
            new AzazelTalk.Line(K + "sorry", B.sorry, B.sorryEnd, B.sorryEnd + 40),
            new AzazelTalk.Line(K + "root", B.root, B.rootEnd, B.rootEnd + 30),
            new AzazelTalk.Line(K + "mind", B.mind, B.mindEnd, B.mindEnd + 30),
            new AzazelTalk.Line(K + "fool", B.fool, B.foolEnd, B.foolEnd + 30),
            new AzazelTalk.Line(K + "hold", B.hold, B.holdEnd, B.holdEnd + 28)};

    private double floorY;
    private boolean ready;
    @Nullable private AzazelEntity actor;
    @Nullable private Entity knight;

    private void setup(SceneCtx c) {
        if (ready) return;
        ready = true;
        floorY = floorY(c);
        Ghost.forget();
        var e = Ghost.actor("netherman:azazel", "azazel_cine");
        actor = e instanceof AzazelEntity a ? a : null;
        knight = Ghost.actor("block_factorys_bosses:underworld_knight", "azazel_knight");
        if (actor != null) {
            actor.getEntityData().set(AzazelEntity.IS_AGGRO, true);
            actor.getEntityData().set(AzazelEntity.ATTACK_STATE, 9);
            actor.getEntityData().set(AzazelEntity.PHASE_STATE, 2);
        }
    }

    private Vec3 base(SceneCtx c) {
        return c.anchor;
    }

    private Vec3 chest(SceneCtx c) {
        return base(c).add(0, 2.3, 0);
    }

    private Vec3 head(SceneCtx c) {
        return base(c).add(0, 3.5, 0);
    }

    // ------------------------------------------------------------------ the camera

    @Override
    public @Nullable Shot shot(SceneCtx c) {
        setup(c);
        int t = c.t() + 1;
        double T = t;
        Vec3 head = head(c), chest = chest(c);
        // the nave is an aisle eight wide with a wall on its east (the scene's left, facing him): the open side is west, angles positive
        if (t < B.sorry) {
            // the stagger, wide from the front and a little low
            double k = smooth(prog(T, 0, B.sorry));
            return new Shot(polar(c, 14 - 2 * k, 14 - 8 * k, 1.1 + 0.4 * k), chest.add(0, 0.4, 0), 66 - 4 * (float) k, (float) (-2 + 2 * k), t == 0);
        }
        if (t < B.root) {
            // in on the mask while he says it
            double k = smooth(prog(T, B.sorry, B.root));
            return new Shot(polar(c, 9.2 - 3.4 * k, 6 - 4 * k, 3.1 + 0.3 * k), head.add(0, 0.05, 0), 52 - 14 * (float) k, (float) (-1 + 1.5 * k), t == B.sorry);
        }
        if (t < B.mind) {
            // the root of the world: high over the floor as it lights
            double k = smooth(prog(T, B.root, B.mind));
            return new Shot(polar(c, 10 + 2 * k, 20 + 30 * k, 9 + 3 * k), P(c, 0, 0, 0.5), 66, (float) (2 * Math.sin(k * 3)), t == B.root).asFree();
        }
        if (t < B.fool) {
            // wide from the front, the chest opening and two lights parting
            double k = smooth(prog(T, B.mind, B.fool));
            return new Shot(polar(c, 15 - 2 * k, 24 + 6 * k, 2.6 + 0.4 * k), chest.add(0, 0.8, 0), 62 - 6 * (float) k, (float) (-1.5 * k), t == B.mind);
        }
        if (t < B.hold) {
            // behind and beside the small figure at his feet, looking up the whole of him
            double k = smooth(prog(T, B.fool, B.hold));
            return new Shot(P(c, 9.5 - 1.5 * k, 2.4 - 1.0 * k, 0.8), head.add(0, -1.0 + 0.6 * k, 0), 70 - 6 * (float) k, (float) (2 - 2 * k), t == B.fool);
        }
        if (t < B.crack) {
            // the mask, near, cracking: the gems begin to pour
            double k = smooth(prog(T, B.hold, B.crack));
            RandomSource r = c.random(t);
            double sh = 0.008 + 0.05 * k;
            Vec3 eye = P(c, 5.0 - 1.4 * k, 0.4, 3.4 + 0.1 * k).add((r.nextDouble() - 0.5) * sh, (r.nextDouble() - 0.5) * sh, 0);
            return new Shot(eye, head, 46 - 10 * (float) k, 0, t == B.hold);
        }
        if (t < B.plunge) {
            // the break: three cuts, face, wings from the floor, face
            double k = prog(T, B.crack, B.plunge);
            if (k < 0.34) return new Shot(P(c, 3.6, 0.2, 3.5), head, 54, 0, t == B.crack);
            if (k < 0.7) return new Shot(polar(c, 10, 8 + 10 * k, 0.15), chest.add(0, 1.0, 0), 84, (float) (-4 + 6 * k), t == B.crack + (int) (0.34 * (B.plunge - B.crack)));
            return new Shot(P(c, 2.6 - 0.9 * k, 0.1, 3.5), head, 38, 0, t == B.crack + (int) (0.7 * (B.plunge - B.crack)));
        }
        if (t < B.black) {
            // after the light: down, with it, through the floor
            double k = prog(T, B.plunge, B.black);
            double e = inCubic(Math.min(1, k * 1.05));
            double y = chest.y - 60 * e;
            Vec3 eye = new Vec3(chest.x + 0.3, y + 4 * (1 - e) + 3, chest.z + 0.3);
            return new Shot(eye, new Vec3(chest.x, y - 12 - 20 * e, chest.z), 70 + 25 * (float) e, (float) (6 * e), t == B.plunge).asFree();
        }
        if (t < B.title) {
            // black, and the camera held (it keeps the world's own HUD, chat and all, off the screen) somewhere unseen
            return new Shot(new Vec3(chest.x + 0.3, chest.y - 60, chest.z + 0.3), new Vec3(chest.x, chest.y - 90, chest.z), 70, 0, false).asFree();
        }
        // the empty hall, from low in the aisle, the light still falling through the roof
        double k = smooth(prog(T, B.title, B.release));
        return new Shot(P(c, 14 + 3 * k, 1.0 + 1.5 * k, 1.3 + 0.8 * k), P(c, 0, 0, 5.5 + 0.8 * k), 66, (float) (-1 + 2 * k), t == B.title);
    }

    // ------------------------------------------------------------------ cues

    @Override
    public void tick(SceneCtx c, int t) {
        setup(c);
        RandomSource rnd = c.random(t);
        Vec3 floor = new Vec3(c.anchor.x, floorY, c.anchor.z);
        if (actor != null) {
            actor.tickCount++;
            if (t == 0) actor.tickCount = 0;
            // the mod's death animation is ten seconds: whole, then he holds as the last of it leaves him
            if (t == 200) actor.getEntityData().set(AzazelEntity.ATTACK_STATE, 10);
        }
        AzazelTalk.cues(c, LINES, t);
        if (t == 0) {
            CineFx.fade(0F, 0.06F);
            CineFx.tint(CRIMSON, 0.16F);
            CineFx.vignette(0.7F);
            CineSound.at("netherman:azazel_idle4", chest(c), 4F, 0.6F);
            CineSound.at("netherman:shock", floor, 3F, 0.6F);
            CineFx.shake(floor, 40, 0.3F, 24);
        }
        if (t == 10) CineSound.at("netherman:breath_azazel", head(c), 3F, 0.7F);
        if (t % 50 == 20 && t < B.crack) CineSound.at("netherman:wing" + (1 + rnd.nextInt(3)), chest(c), 2.4F, 0.5F);
        // the bell, as each thing is said
        for (int mark : new int[]{B.sorry, B.root, B.mind, B.fool, B.hold}) {
            if (t == mark) CineSound.at("netherman:giant_bell", floor, 2.4F, 0.4F + 0.05F * ((mark - B.sorry) / 120));
        }
        if (t >= B.root && t < B.rootEnd + 20 && t % 3 == 0) {
            // motes of green in the roots' light
            double a = rnd.nextDouble() * Math.PI * 2, r = 1 + rnd.nextDouble() * 7;
            Ember.drift(floor.add(Math.cos(a) * r, 0.1, Math.sin(a) * r), new Vec3(0, 0.05 + rnd.nextDouble() * 0.05, 0), "minecraft:glow", 40, 0.12F, 0x5FE08A, 0.9F);
        }
        if (t == B.rootEnd - 20) {
            // the hand closes
            CineSound.at("netherman:summon2", floor, 3F, 0.5F);
            CineFx.flash(0xC8FFD0, 0.35F, 0.05F);
            CineFx.shake(floor, 30, 0.16F, 14);
        }
        if (t == B.mind + 30) CineSound.at("netherman:riftsound", chest(c), 3F, 0.8F);
        if (t == B.fool) CineSound.at("netherman:whisper", floor, 3F, 0.5F);
        // the gems begin to pour as the mask cracks
        if (t >= B.hold + 20 && t < B.crack && t % 3 == 0) {
            CineSound.at("minecraft:block.amethyst_block.break", head(c), 2F, 0.7F + rnd.nextFloat() * 0.5F);
        }
        if (t == B.crack) {
            CineSound.at("netherman:flash", head(c), 4F, 0.6F);
            CineFx.flash(PALE, 0.7F, 0.04F);
            CineFx.shake(floor, 40, 0.5F, 40);
            CineSound.at("minecraft:entity.glass.break", head(c), 3F, 0.6F);
        }
        if (t == B.plunge) {
            CineSound.at("netherman:giant_bell", floor, 5F, 0.35F);
            CineSound.at("netherman:azazel_phase", chest(c), 4F, 0.5F);
            CineFx.flash(0xFFFFFF, 0.9F, 0.03F);
            CineFx.shake(floor, 60, 0.6F, 50);
            for (int i = 0; i < 90; i++) {
                Vec3 v = new Vec3((rnd.nextDouble() - 0.5) * 0.5, 0.1 + rnd.nextDouble() * 0.5, (rnd.nextDouble() - 0.5) * 0.5);
                Ember.drift(chest(c), v, "minecraft:flame", 40 + rnd.nextInt(30), 0.2F + rnd.nextFloat() * 0.2F, rnd.nextBoolean() ? GOLD : PALE, 1F);
            }
        }
        if (t == B.dive) CineSound.flat("netherman:riftsound", 1.2F, 0.5F);
        if (t == B.black) {
            CineFx.tint(0, 0F);
            CineSound.flat("minecraft:block.beacon.activate", 0.9F, 0.6F);
        }
        // ---- the rarities, one after another, the new ones last
        for (int i = 0; i < 9; i++) {
            int at = (i < 6 ? B.ladder + i * 14 : B.newTiers + (i - 6) * 26);
            if (t == at) CineSound.flat(i < 6 ? "minecraft:block.amethyst_block.chime" : "minecraft:block.bell.use", 0.8F, i < 6 ? 0.6F + 0.12F * i : 0.5F + 0.1F * (i - 6));
            if (t == at + 4 && i >= 6) CineSound.flat("netherman:giant_bell", 0.5F, 0.5F + 0.1F * (i - 6));
        }
        if (t == B.loose) {
            CineSound.flat("minecraft:ui.toast.challenge_complete", 1F, 0.8F);
            CineSound.flat("netherman:flash", 0.8F, 0.7F);
        }
        if (t >= B.loose && t < B.loose + 60 && t % 4 == 0) CineSound.flat("minecraft:block.amethyst_block.chime", 0.5F, 0.8F + rnd.nextFloat() * 0.8F);
        if (t == B.title) {
            CineFx.fade(0F, 0.04F);
            CineHud.title(new CineHud.Title(Component.translatable(K + "death"), Component.translatable(K + "death.sub"), 0xF2C25A, 0xB0182A, 14, 60, 26));
            CineSound.at("netherman:giant_bell", floor, 3F, 0.4F);
        }
    }

    // ------------------------------------------------------------------ world effects

    @Override
    public void render(SceneCtx c, PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, float partial) {
        setup(c);
        float T = c.time(partial);
        if (T < B.dive + 10) drawActor(c, ps, buffers, cam, partial, T);
        drawRoots(c, ps, buffers, cam, T);
        drawSplit(c, ps, buffers, cam, T);
        drawKnight(c, ps, buffers, cam, partial, T);
        drawGems(c, ps, buffers, cam, T);
        drawBreak(c, ps, buffers, cam, T);
        drawDive(c, ps, buffers, cam, T);
    }

    private void drawActor(SceneCtx c, PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, float partial, float T) {
        if (actor == null || T >= B.plunge + 2) return;
        var e = actor;
        Vec3 p = base(c);
        e.setPos(p.x, p.y, p.z);
        e.xo = e.xOld = p.x;
        e.yo = e.yOld = p.y;
        e.zo = e.zOld = p.z;
        e.setYRot(c.yaw);
        e.yRotO = c.yaw;
        e.yBodyRot = c.yaw;
        e.yBodyRotO = c.yaw;
        e.yHeadRot = c.yaw;
        e.yHeadRotO = c.yaw;
        buffers.endBatch();
        ps.pushPose();
        ps.translate(p.x - cam.x, p.y - cam.y, p.z - cam.z);
        try {
            Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(e).render(e, c.yaw, partial, ps, buffers, LightTexture.FULL_BRIGHT);
        } catch (Throwable ex) {
            GroidCinematics.LOG.error("[cine] azazel actor failed to draw", ex);
        }
        ps.popPose();
        buffers.endBatch();
    }

    /** The root of the world: veins of green light running out over the floor from under him, branching, then drawn in to his hand. */
    private void drawRoots(SceneCtx c, PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, float T) {
        float grow = (float) smooth(prog(T, B.root, B.root + 90));
        float pull = (float) smooth(prog(T, B.rootEnd - 20, B.rootEnd + 10));
        float life = 1F - (float) smooth(prog(T, B.mind + 40, B.mind + 80));
        if (grow <= 0.01F || life <= 0.01F) return;
        VertexConsumer g = buffers.getBuffer(CineRenderTypes.glow());
        Vec3 ctr = new Vec3(c.anchor.x, floorY + 0.05, c.anchor.z);
        int veins = 16;
        for (int i = 0; i < veins; i++) {
            RandomSource r = c.random(100 + i);
            double a = Math.PI * 2 * i / veins + r.nextDouble() * 0.3;
            double len = (6 + r.nextDouble() * 9) * grow * (1 - 0.92 * pull);
            Vec3 prev = ctr;
            double ang = a;
            int segs = 14;
            for (int s = 1; s <= segs; s++) {
                double d = len * s / segs;
                ang += (r.nextDouble() - 0.5) * 0.5;
                Vec3 p = ctr.add(Math.cos(ang) * d, 0, Math.sin(ang) * d);
                float k = s / (float) segs;
                float pulse = 0.75F + 0.25F * Mth.sin(T * 0.25F - (float) d * 0.9F);
                int core = Draw.argb(0.85F * life * pulse * (1 - 0.5F * k), 0.35F + 0.6F * (1 - k), 0.95F, 0.45F + 0.2F * (1 - k));
                int edge = Draw.argb(0F, 0.2F, 0.8F, 0.35F);
                Draw.strip(g, ps, cam, prev, p, 0.2 * (1 - 0.7 * k) + 0.04, core, edge);
                prev = p;
                // a side shoot every third segment
                if (s % 3 == 0) {
                    double sa = ang + (r.nextBoolean() ? 1 : -1) * (0.7 + r.nextDouble() * 0.5);
                    Vec3 q = p.add(Math.cos(sa) * len * 0.22, 0, Math.sin(sa) * len * 0.22);
                    Draw.strip(g, ps, cam, p, q, 0.08, Draw.scale(core, 0.7F), edge);
                }
            }
        }
        // the knot where it all meets: the hand that closes
        var gt = CineRenderTypes.additive(GLOW);
        VertexConsumer gv = buffers.getBuffer(gt);
        Draw.billboard(gv, ps, cam, new Vec3(c.anchor.x, floorY + 1.0, c.anchor.z), (float) (1.5 + 3 * pull), 0F, Draw.argb(0.4F * grow * life, 0.55F, 1F, 0.6F));
        buffers.endBatch(gt);
    }

    /** Mind and body: two lights part at his chest; the one stays up in the fire, the other goes down into the stone on a thread. */
    private void drawSplit(SceneCtx c, PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, float T) {
        float k = (float) smooth(prog(T, B.mind + 10, B.mind + 70));
        float life = 1F - (float) smooth(prog(T, B.fool + 10, B.fool + 50));
        if (k <= 0.01F || life <= 0.01F) return;
        Vec3 ch = chest(c);
        Vec3 up = ch.add(0, 2.4 + 3.2 * k, 0), down = ch.add(0, -ch.y + floorY - 40 * k + 1.2 * 0, 0);
        var gt = CineRenderTypes.additive(GLOW);
        VertexConsumer gv = buffers.getBuffer(gt);
        float pulse = 0.85F + 0.15F * Mth.sin(T * 0.4F);
        // the mind: crimson fire, high
        Draw.billboard(gv, ps, cam, up, 1.7F * pulse, 0F, Draw.argb(0.55F * life, 1F, 0.28F, 0.2F));
        Draw.billboard(gv, ps, cam, up, 0.6F, 0F, Draw.argb(0.9F * life, 1F, 0.8F, 0.6F));
        // the body: gold, sinking through the floor, its thread seen through the stone
        Vec3 sink = new Vec3(c.anchor.x, Math.max(floorY - 30 * k, ch.y - 12 * k), c.anchor.z);
        Draw.billboard(gv, ps, cam, sink, 1.3F * pulse, 0F, Draw.argb(0.5F * life, 1F, 0.75F, 0.25F));
        buffers.endBatch(gt);
        VertexConsumer th = buffers.getBuffer(CineRenderTypes.glowThrough());
        Vec3 side = new Vec3(0.05, 0, 0);
        int cc = Draw.argb(0.5F * life, 1F, 0.8F, 0.35F), ce = Draw.argb(0F, 1F, 0.7F, 0.2F);
        Draw.quad(th, ps, cam, ch.add(side), ch.subtract(side), sink.subtract(side), sink.add(side), cc, cc, ce, ce);
        Draw.quad(th, ps, cam, ch.add(0, 0, 0.05), ch.add(0, 0, -0.05), sink.add(0, 0, -0.05), sink.add(0, 0, 0.05), cc, cc, ce, ce);
        buffers.endBatch(CineRenderTypes.glowThrough());
    }

    /** The knight at his feet (Helvar, small, crimson, a light and not a body), if his mod is there to draw him. */
    private void drawKnight(SceneCtx c, PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, float partial, float T) {
        if (knight == null) return;
        float k = (float) (smooth(prog(T, B.fool - 10, B.fool + 40)) * (1 - smooth(prog(T, B.hold, B.hold + 30))));
        if (k <= 0.02F) return;
        Vec3 at = P(c, 4.8, -3.0, 0).with(net.minecraft.core.Direction.Axis.Y, floorY);
        float yaw = c.yaw + 180F + (float) (Math.sin(T * 0.05) * 3);
        buffers.endBatch();
        Ghost.draw(knight, at, yaw, 0.75F, Draw.argb(0.16F * k, 1F, 0.16F, 0.14F), ps, buffers, cam, partial, e -> {
            if (e instanceof net.minecraft.world.entity.LivingEntity l) l.tickCount = (int) T;
        }, false, false);
        buffers.endBatch();
        // a crown of ash above his head: it is a throne of fire, and it is not his
        var gt = CineRenderTypes.additive(GLOW);
        VertexConsumer gv = buffers.getBuffer(gt);
        Draw.billboard(gv, ps, cam, at.add(0, 2.3, 0), 1.0F, 0F, Draw.argb(0.35F * k, 1F, 0.45F, 0.2F));
        buffers.endBatch(gt);
    }

    /** What he condensed, coming out through the cracks of the mask: Apotheosis's and Fallen Gems' own gems, spilling into the hall. */
    private void drawGems(SceneCtx c, PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, float T) {
        if (T < B.hold + 14 || T > B.plunge + 30) return;
        Vec3 h = head(c);
        int n = (int) Mth.clamp((T - B.hold) * 0.7F, 0, 48);
        for (int i = 0; i < n; i++) {
            float start = B.hold + 14 + i * 1.2F;
            float age = T - start;
            if (age < 0) continue;
            RandomSource r = c.random(700 + i);
            double a = r.nextDouble() * Math.PI * 2, sp = 0.05 + r.nextDouble() * 0.14;
            Vec3 pos = h.add(c.front.scale(0.6)).add(Math.cos(a) * sp * age, 0.1 * age - 0.0038 * age * age * (1 + r.nextDouble()), Math.sin(a) * sp * age);
            float fade = Mth.clamp(age / 6F, 0, 1) * (1F - (float) prog(T, B.plunge, B.plunge + 30));
            gem(ps, buffers, cam, gem(i), pos, 0.6F + r.nextFloat() * 0.5F, (float) (age * 0.08 + i), rgba(0xFFFFFF, 0.95F * fade));
            gem(ps, buffers, cam, gem(i), pos, 1.4F, 0F, rgba(GOLD, 0.14F * fade));
        }
    }

    /** The mask breaks: rays out of the face; at the plunge a column of white goes down through everything. */
    private void drawBreak(SceneCtx c, PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, float T) {
        float k = (float) prog(T, B.crack, B.plunge);
        float after = (float) prog(T, B.plunge, B.plunge + 40);
        if (T < B.hold + 30 || T > B.plunge + 60) return;
        VertexConsumer g = buffers.getBuffer(CineRenderTypes.glowThrough());
        Vec3 h = head(c).add(c.front.scale(0.5));
        float crack = (float) smooth(prog(T, B.hold + 30, B.crack)) * (1 - after);
        // cracks of light across the mask
        for (int i = 0; i < 9; i++) {
            RandomSource r = c.random(300 + i);
            double a = r.nextDouble() * Math.PI * 2;
            double len = 0.5 + 1.8 * crack * (0.6 + r.nextDouble() * 0.6);
            Vec3 d = c.right.scale(Math.cos(a)).add(0, Math.sin(a), 0).scale(len);
            Vec3 side = c.front.scale(0.03);
            int core = Draw.argb(0.8F * crack, 1F, 0.9F, 0.55F), edge = Draw.argb(0F, 1F, 0.6F, 0.2F);
            Draw.quad(g, ps, cam, h.add(side), h.subtract(side), h.add(d).subtract(side), h.add(d).add(side), core, core, edge, edge);
        }
        // the break: great rays out of the face
        float burst = (float) smooth(prog(T, B.crack, B.crack + 10)) * (1 - after);
        for (int i = 0; i < 14; i++) {
            RandomSource r = c.random(400 + i);
            double a = Math.PI * 2 * i / 14 + r.nextDouble() * 0.2;
            double len = 6 + 12 * r.nextDouble() * burst;
            Vec3 d = c.right.scale(Math.cos(a)).add(0, Math.sin(a) * 0.8, 0).add(c.front.scale(0.3 + r.nextDouble() * 0.6)).normalize().scale(len);
            Vec3 w = c.right.cross(d).normalize().scale(0.14 + 0.2 * burst);
            int core = Draw.argb(0.7F * burst, 1F, 0.95F, 0.7F), edge = Draw.argb(0F, 1F, 0.8F, 0.4F);
            Draw.quad(g, ps, cam, h.add(w), h.subtract(w), h.add(d).subtract(w.scale(0.1)), h.add(d).add(w.scale(0.1)), core, core, edge, edge);
        }
        // the column: his mind, leaving, straight down
        if (T >= B.plunge) {
            float col = 1F - after * 0.4F;
            double r0 = 0.5 + 1.4 * (1 - after), top = chest(c).y + 8;
            int seg = 20;
            for (int i = 0; i < seg; i++) {
                double a0 = Math.PI * 2 * i / seg, a1 = Math.PI * 2 * (i + 1) / seg;
                Vec3 b0 = new Vec3(c.anchor.x + Math.cos(a0) * r0, floorY - 60, c.anchor.z + Math.sin(a0) * r0);
                Vec3 b1 = new Vec3(c.anchor.x + Math.cos(a1) * r0, floorY - 60, c.anchor.z + Math.sin(a1) * r0);
                Vec3 t0 = new Vec3(b0.x, top, b0.z), t1 = new Vec3(b1.x, top, b1.z);
                int lo = Draw.argb(0.0F, 1F, 0.9F, 0.6F), hi = Draw.argb(0.7F * col, 1F, 0.95F, 0.75F);
                Draw.quad(g, ps, cam, b0, b1, t1, t0, lo, lo, hi, hi);
            }
        }
        buffers.endBatch(CineRenderTypes.glowThrough());
    }

    /** Falling with the light: streaks of stone going up past the camera. */
    private void drawDive(SceneCtx c, PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, float T) {
        if (T < B.plunge + 8 || T > B.black) return;
        float k = (float) prog(T, B.plunge + 8, B.black);
        VertexConsumer g = buffers.getBuffer(CineRenderTypes.glowThrough());
        for (int i = 0; i < 46; i++) {
            RandomSource r = c.random(500 + i);
            double a = r.nextDouble() * Math.PI * 2, rad = 0.9 + r.nextDouble() * 4.5;
            double len = 5 + 14 * k * (0.5 + r.nextDouble());
            double y0 = cam.y - 12 + ((T * (1.5 + 5 * k) * (0.6 + r.nextDouble()) + r.nextDouble() * 80) % 70) - 8;
            Vec3 p = new Vec3(c.anchor.x + Math.cos(a) * rad, y0, c.anchor.z + Math.sin(a) * rad);
            Vec3 d = new Vec3(0, len, 0);
            Vec3 w = new Vec3(-Math.sin(a), 0, Math.cos(a)).scale(0.04 + 0.05 * r.nextDouble());
            boolean hot = r.nextInt(3) == 0;
            int c0 = hot ? Draw.argb(0.9F, 1F, 0.85F, 0.5F) : Draw.argb(0.5F, 0.55F, 0.28F, 0.28F), c1 = Draw.argb(0F, 1F, 0.8F, 0.4F);
            Draw.quad(g, ps, cam, p.add(w), p.subtract(w), p.add(d).subtract(w), p.add(d).add(w), c0, c0, c1, c1);
        }
        buffers.endBatch(CineRenderTypes.glowThrough());
    }

    // ------------------------------------------------------------------ the frame

    @Override
    public @Nullable Fog fog(SceneCtx c, float partial) {
        float T = c.time(partial);
        float dive = (float) smooth(prog(T, B.plunge + 4, B.plunge + 60));
        float back = 1F - (float) smooth(prog(T, B.title, B.title + 30));
        float k = Math.min(1F, Math.max(dive, 0) * (T < B.title ? 1F : back));
        return k <= 0.01F ? null : new Fog(k, 14 - 11 * k, 0.02F, 0.01F, 0.01F);
    }

    @Override
    public boolean showSelf(SceneCtx c) {
        return false;
    }

    @Override
    public void hud(SceneCtx c, GuiGraphics g, int w, int h, float partial) {
        float T = c.time(partial);
        int bar = Math.round(h * 0.11F * CineCamera.bars(partial));
        AzazelTalk.draw(g, w, h, LINES, T, bar);
        // black from the dive to the title's return
        float dark = (float) (smooth(prog(T, B.black - 30, B.black)) * (1 - smooth(prog(T, B.title - 6, B.title + 24))));
        if (dark > 0.005F) g.fill(0, 0, w, h, ((int) (dark * 255) << 24));
        if (T >= B.black - 4 && T < B.title + 10) drawLadder(g, w, h, T);
    }

    private static final int[] TIER_RGB = {0x9A9A9A, 0x33FF33, 0x5577FF, 0xCC22CC, 0xED7014};

    /** On black: the rarities stand up one after another as Apotheosis has them, then the ones beyond. */
    private void drawLadder(GuiGraphics g, int w, int h, float T) {
        float fadeOut = 1F - (float) smooth(prog(T, B.title - 30, B.title - 4));
        if (fadeOut <= 0.01F) return;
        var font = Minecraft.getInstance().font;
        int n = 9;
        int pw = Math.min(h / 9, w / (n + 2));
        int gap = pw / 3;
        int total = n * pw + (n - 1) * gap;
        int x0 = (w - total) / 2;
        int base = (int) (h * 0.8F);
        RenderSystem.enableBlend();
        for (int i = 0; i < n; i++) {
            int at = i < 6 ? B.ladder + i * 14 : B.newTiers + (i - 6) * 26;
            float rise = (float) smooth(prog(T, at, at + 26));
            if (rise <= 0.002F) continue;
            float flick = 0.88F + 0.12F * Mth.sin(T * 0.3F + i * 1.9F);
            int rgb;
            String icon;
            String name;
            if (i < 5) {
                rgb = TIER_RGB[i];
                icon = MATERIALS[i];
                name = K + "tier." + i;
            } else if (i == 5) {
                rgb = Mth.hsvToRgb((T * 0.01F) % 1F, 0.55F, 1F);
                icon = "gem_dust";
                name = K + "tier.5";
            } else {
                rgb = i == 6 ? 0xFFE9A8 : i == 7 ? 0xA070FF : 0xFF5060;
                icon = i == 6 ? "fabled_material" : i == 7 ? "sigil_ascension" : "sigil_prismatic_conversion";
                name = i == 6 ? K + "tier.6" : K + "tier.unknown";
            }
            int ph = (int) ((pw * 1.2F + i * pw * 0.22F) * rise);
            int x = x0 + i * (pw + gap);
            int a = (int) (255 * rise * fadeOut);
            // the pillar of light, brightest at its head
            g.fillGradient(x + pw / 4, base - ph, x + pw - pw / 4, base, ((int) (a * 0.8F * flick) << 24) | rgb, (0) << 24 | rgb);
            g.fillGradient(x + pw / 2 - 1, base - ph, x + pw / 2 + 1, base, ((int) (a * flick) << 24) | 0xFFFFFF, 0);
            // the icon on its head, large and crisp
            int is = (int) (pw * 0.9F);
            g.setColor(1F, 1F, 1F, a / 255F);
            g.blit(tex(icon), x + (pw - is) / 2, base - ph - is / 2, is, is, 0, 0, 16, 16, 16, 16);
            g.setColor(1F, 1F, 1F, 1F);
            // its name, under it
            Component label = Component.translatable(name);
            int lw = font.width(label);
            float ls = Math.max(1F, pw / 56F);
            var pose = g.pose();
            pose.pushPose();
            pose.translate(x + pw / 2F, base + 8, 0);
            pose.scale(ls, ls, 1);
            g.drawString(font, label, -lw / 2, 0, (a << 24) | (rgb & 0xFFFFFF), false);
            pose.popPose();
        }
        // the line over the new three
        float bk = (float) smooth(prog(T, B.newTiers - 10, B.newTiers + 20));
        if (bk > 0.01F) {
            Component beyond = Component.translatable(K + "beyond");
            float bs = Math.max(1.2F, pw / 44F);
            var pose = g.pose();
            pose.pushPose();
            // above the tallest of them, centred over the three
            pose.translate(x0 + 7 * (pw + gap) + pw / 2F, base - pw * (1.2F + 8 * 0.22F) - pw * 1.1F, 0);
            pose.scale(bs, bs, 1);
            g.drawString(font, beyond, -font.width(beyond) / 2, 0, ((int) (255 * bk * fadeOut) << 24) | 0xF2C25A, false);
            pose.popPose();
        }
        // gems out over the world, then what it means
        if (T >= B.loose) drawLoose(g, w, h, T, fadeOut);
        RenderSystem.disableBlend();
    }

    private void drawLoose(GuiGraphics g, int w, int h, float T, float fadeOut) {
        float k = (float) prog(T, B.loose, B.title - 20);
        int count = 64;
        for (int i = 0; i < count; i++) {
            RandomSource r = RandomSource.create(1000 + i);
            float start = B.loose + r.nextFloat() * 36F;
            float age = T - start;
            if (age < 0) continue;
            double ang = r.nextDouble() * Math.PI * 2, sp = 3 + r.nextDouble() * 9;
            float x = w / 2F + (float) (Math.cos(ang) * sp * age * w / 800F), y = h * 0.55F + (float) (Math.sin(ang) * sp * age * h / 800F) + 0.02F * age * age;
            int size = (int) ((10 + r.nextInt(18)) * h / 600F);
            float a = Mth.clamp(age / 5F, 0, 1) * (1F - Mth.clamp((age - 60F) / 30F, 0, 1)) * fadeOut;
            if (a <= 0.01F || x < -size || x > w + size || y > h + size) continue;
            g.setColor(1F, 1F, 1F, a);
            g.blit(tex(gem(i)), (int) x - size / 2, (int) y - size / 2, size, size, 0, 0, 16, 16, 16, 16);
        }
        g.setColor(1F, 1F, 1F, 1F);
        var font = Minecraft.getInstance().font;
        String[] keys = {"loose", "loose.1", "loose.2", "loose.3"};
        for (int i = 0; i < keys.length; i++) {
            float a = (float) smooth(prog(T, B.loose + 8 + i * 22, B.loose + 30 + i * 22)) * fadeOut;
            if (a <= 0.01F) continue;
            Component line = Component.translatable(K + keys[i]);
            float s = i == 0 ? Math.max(1.6F, h / 380F) : Math.max(1.2F, h / 520F);
            var pose = g.pose();
            pose.pushPose();
            pose.translate(w / 2F, h * (0.06F + 0.045F * i) + (i > 0 ? h * 0.02F : 0), 0);
            pose.scale(s, s, 1);
            g.drawString(font, line, -font.width(line) / 2, 0, ((int) (a * 255) << 24) | (i == 0 ? 0xFFF1CF : 0xF2C25A), false);
            pose.popPose();
        }
    }

    @Override
    public void end(SceneCtx c) {
        CineFx.tint(0, 0F);
        CineFx.vignette(0F);
        CineFx.fade(0F, 0.1F);
    }
}
