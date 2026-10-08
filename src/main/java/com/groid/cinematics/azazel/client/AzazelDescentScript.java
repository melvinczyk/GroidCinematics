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
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import static com.groid.cinematics.azazel.client.AzazelStage.*;

/**
 * <b>The Descent</b>, as {@link AzazelBeats.Descent} lays it out. The Chariot on the server is held and unseen; what the viewers watch
 * is a client-only copy of it ({@link Ghost#actor}), put wherever the scene's clock says and playing the mod's own clips.
 * <p>
 * The rite in the hall: a ring of gold and ancient debris on the floor that the mod has just burned away. It lights, the roof opens in
 * a column of honey-coloured light and the Chariot comes down it, faceless, wings spread, wheels turning. He asks for your hands, then
 * for them wider, and sees what you carry: every gem in your gear is his work, and it is drawn out of you to him.
 */
public final class AzazelDescentScript implements CineScript {
    private static final int TALK_BAR = 0;
    private static final AzazelBeats.Descent B = new AzazelBeats.Descent();
    /** What he says, typed (lang keys): the mod's rite asks for hands; he knows his work. */
    private static final AzazelTalk.Line[] LINES = {
            new AzazelTalk.Line("cine.groidcinematics.azazel.hands", B.hands, B.handsEnd - 14, B.handsEnd + 16),
            new AzazelTalk.Line("cine.groidcinematics.azazel.wider", B.wider, B.widerEnd - 4, B.widerEnd + 30),
            new AzazelTalk.Line("cine.groidcinematics.azazel.work", B.work, B.workEnd - 10, B.workEnd + 34)};

    private double floorY;
    private boolean ready;
    @Nullable private AzazelEntity actor;

    // ------------------------------------------------------------------ the set

    private void setup(SceneCtx c) {
        if (ready) return;
        ready = true;
        floorY = floorY(c);
        Ghost.forget();
        var e = Ghost.actor("netherman:azazel", "azazel_cine");
        actor = e instanceof AzazelEntity a ? a : null;
        if (actor != null) {
            actor.getEntityData().set(AzazelEntity.IS_AGGRO, true);
            actor.getEntityData().set(AzazelEntity.ATTACK_STATE, 0);
        }
    }

    /** The Chariot: where he is, how he is turned, how far down the column. */
    private record Perf(Vec3 pos, float yaw, float squash, boolean show) {
        Vec3 chest() {
            return pos.add(0, 2.3, 0);
        }

        Vec3 head() {
            return pos.add(0, 3.5, 0);
        }
    }

    private Perf perf(SceneCtx c, double T) {
        Vec3 base = new Vec3(c.anchor.x, c.anchor.y, c.anchor.z);
        double down = 1 - outCubic(prog(T, B.descend, B.touch));
        double y = 28 * down;
        float squash = 1F;
        if (T >= B.touch && T < B.touch + 14) {
            double k = prog(T, B.touch, B.touch + 14);
            squash = 1F - 0.1F * (float) Math.sin(Math.PI * k) * (float) (1 - k * 0.4);
        }
        // hovering once down; lifting a little at the end
        double hover = T >= B.touch ? 0.1 * Math.sin(T * 0.11) * (1 - prog(T, B.title, B.release)) : 0;
        float yaw = c.yaw;
        return new Perf(base.add(0, y + hover, 0), yaw, squash, T >= B.descend - 4);
    }

    // ------------------------------------------------------------------ the camera

    @Override
    public @Nullable Shot shot(SceneCtx c) {
        setup(c);
        // the camera marker is interpolated a tick behind the clock: shoot for the next tick
        int t = c.t() + 1;
        double T = t;
        Perf pf = perf(c, T);
        Vec3 head = pf.head(), chest = pf.chest();
        // The Lair's nave is an aisle eight wide between galleries and a wall: shots keep to its middle, and the camera's own
        // wall-avoidance does the rest (only the crane over the ring is placed free).
        if (t < B.ring) {
            // low on the floor, creeping in on the ring as it draws itself
            double k = smooth(prog(T, 0, B.ring));
            return new Shot(P(c, 11 - 3.5 * k, 1.5 - 1.0 * k, 0.4 + 0.2 * k), P(c, 0, 0, 0.3), 62 - 8 * (float) k, (float) (-4 + 4 * k), t == 0);
        }
        if (t < B.column) {
            // rising off the floor over the lit ring, looking down into it
            double k = smooth(prog(T, B.ring, B.column));
            return new Shot(P(c, 8.5 - 2.0 * k, 1.5 + 2.5 * k, 0.6 + 6.0 * k), P(c, 0, 0, 0.2 + 1.5 * k), 66 - 8 * (float) k, (float) (3 - 6 * k * k), t == B.ring).asFree();
        }
        if (t < B.descend) {
            // back along the aisle, the whole column: the roof opens, ash falls
            double k = smooth(prog(T, B.column, B.descend));
            return new Shot(P(c, 17 - 3 * k, 0.5, 1.3 + 0.8 * k), P(c, 0, 0, 9 + 9 * k), 74 - 8 * (float) k, (float) (1.5 * k), t == B.column);
        }
        if (t < B.touch) {
            // low under him, looking up as he comes down; the tilt follows him to the floor
            double k = prog(T, B.descend, B.touch);
            return new Shot(P(c, 14.5 - 3 * smooth(k), 1.5, 0.5 + 0.6 * k), pf.pos.add(0, 3.2, 0), 78 - 14 * (float) smooth(k), (float) (-3 * (1 - k)), t == B.descend);
        }
        if (t < B.mask) {
            // he lands: pulling back as the ring of gold goes out
            double k = prog(T, B.touch, B.mask);
            return new Shot(P(c, 11 + 4 * smooth(k), 2.0 + 1.5 * k, 1.2 + 2.0 * k), chest, 70 - 6 * (float) k, (float) (2 * k), t == B.touch);
        }
        if (t < B.hands) {
            // in on the mask, faceless, burning
            double k = smooth(prog(T, B.mask, B.hands));
            return new Shot(P(c, 8.6 - 3.4 * k, 1.2 - 0.6 * k, 3.4 + 0.2 * k), head.add(0, 0.1, 0), 54 - 12 * (float) k, (float) (-1.5 * k), t == B.mask);
        }
        if (t < B.work) {
            // yours: where you stand, looking up at him as he asks (your hands come up from the foot of the frame)
            double k = smooth(prog(T, B.hands, B.work));
            return new Shot(P(c, 11.5 - 2.4 * k, 0.4, 1.75 - 0.15 * k), head.add(0, -0.5 + 0.35 * k, 0), 66 - 8 * (float) k, (float) (0.8 * Math.sin(k * 5)), t == B.hands);
        }
        if (t < B.title) {
            // he looks at you: nearer, tilting up with the gems that stream out of you
            double k = smooth(prog(T, B.work, B.title));
            return new Shot(P(c, 9 - 2.2 * k, 0.6 - 0.9 * k, 1.8 + 0.4 * k), chest.add(0, 0.9 + 0.5 * k, 0), 62 - 8 * (float) k, (float) (-2 * Math.sin(k * 3)), t == B.work);
        }
        // the title: low in the aisle, all of him above the words
        double k = smooth(prog(T, B.title, B.release));
        return new Shot(P(c, 10.5 + 1.5 * k, 0.5 + 0.8 * k, 1.0 + 0.5 * k), P(c, 0, 0, 4.9 + 0.6 * k), 64, (float) (-1 + 2 * k), t == B.title);
    }

    // ------------------------------------------------------------------ cues

    @Override
    public void tick(SceneCtx c, int t) {
        setup(c);
        RandomSource rnd = c.random(t);
        Vec3 floor = new Vec3(c.anchor.x, floorY, c.anchor.z);
        double T = t;
        Perf pf = perf(c, T);
        if (actor != null) {
            actor.tickCount++;
            if (t == 0) actor.tickCount = 0;
            var data = actor.getEntityData();
            // his own clips: the spawn animation as he arrives, idle once he is down
            if (t == B.descend) data.set(AzazelEntity.ATTACK_STATE, 10);
            if (t == B.touch + 6) data.set(AzazelEntity.ATTACK_STATE, 0);
            if (t == B.hands) data.set(AzazelEntity.ATTACK_STATE, 1);
            if (t == B.wider) data.set(AzazelEntity.ATTACK_STATE, 0);
            // calm again for the title, as the mod leaves him (praying) when the scene lets go
            if (t == B.title) data.set(AzazelEntity.IS_AGGRO, false);
        }
        AzazelTalk.cues(c, LINES, t);
        if (t == 0) {
            CineFx.fade(0F, 0.05F);
            CineFx.tint(ASH, 0.3F);
            CineFx.vignette(0.7F);
            CineSound.at("netherman:giant_bell", floor, 3F, 0.6F);
        }
        // ---- the rite lights: nodes one after another, a bell as each catches
        for (int i = 0; i < 8; i++) {
            int at = 22 + i * 4;
            if (t == at) CineSound.at("netherman:bell_beast" + (1 + i % 4), floor, 1.6F, 0.55F + 0.07F * i);
        }
        if (t >= 8 && t < B.descend) {
            double k = prog(T, 8, B.column);
            int n = 1 + (int) (4 * k);
            for (int i = 0; i < n; i++) {
                double a = rnd.nextDouble() * Math.PI * 2, r = 0.6 + rnd.nextDouble() * 3.4;
                Vec3 p = floor.add(Math.cos(a) * r, 0.05, Math.sin(a) * r);
                Ember.drift(p, new Vec3(0, 0.05 + rnd.nextDouble() * 0.06, 0), "minecraft:flame", 30 + rnd.nextInt(24), 0.1F + rnd.nextFloat() * 0.12F, HONEY, 0.9F);
            }
        }
        if (t == B.ring) {
            CineSound.at("netherman:summon1", floor, 2.5F, 0.7F);
            CineFx.shake(floor, 24, 0.06F, 30);
            CineFx.tint(HONEY, 0.12F);
        }
        // ---- the roof opens: ash falls through the column
        if (t >= B.column && t < B.touch) {
            if (t == B.column) {
                CineSound.at("netherman:riftsound", floor, 3F, 0.5F);
                CineSound.at("netherman:church_ambient", floor, 2.5F, 0.7F);
                CineFx.shake(floor, 40, 0.1F, B.touch - B.column);
            }
            for (int i = 0; i < 6; i++) {
                double a = rnd.nextDouble() * Math.PI * 2, r = rnd.nextDouble() * 4.2;
                Vec3 p = floor.add(Math.cos(a) * r, 9 + rnd.nextDouble() * 12, Math.sin(a) * r);
                Ember.drift(p, new Vec3(0, -0.22 - rnd.nextDouble() * 0.12, 0), "minecraft:ash", 50, 0.16F, 0x5A4A44, 0.7F);
            }
        }
        // ---- he burns: flame and ash lifting off the frame and the feathers the whole time he is there
        if (t >= B.descend - 10 && t < B.release) {
            for (int i = 0; i < 2; i++) {
                double a = rnd.nextDouble() * Math.PI * 2, r = 0.8 + rnd.nextDouble() * 5.5;
                Vec3 p = pf.pos.add(Math.cos(a) * r, 1.2 + rnd.nextDouble() * 2.6, Math.sin(a) * r);
                Ember.drift(p, new Vec3(0, 0.03 + rnd.nextDouble() * 0.04, 0), rnd.nextInt(4) == 0 ? "minecraft:ash" : "minecraft:flame", 20 + rnd.nextInt(16), 0.08F + rnd.nextFloat() * 0.1F, rnd.nextBoolean() ? HONEY : GOLD, 0.85F);
            }
        }
        // ---- wings, nearer
        if (t >= B.descend - 40 && t < B.touch && t % 14 == 0) CineSound.at("netherman:wing" + (1 + rnd.nextInt(3)), floor.add(0, 14 * (1 - prog(T, B.descend, B.touch)), 0), 3F, 0.7F);
        if (t == B.descend) {
            CineSound.at("netherman:spawn_unit", floor, 3F, 0.6F);
            CineSound.at("netherman:azazel_idle4", floor.add(0, 14, 0), 4F, 0.8F);
        }
        // ---- touchdown
        if (t == B.touch) {
            CineSound.at("netherman:stomp", floor, 4F, 0.5F);
            CineSound.at("netherman:giant_bell", floor, 4F, 0.5F);
            CineSound.at("netherman:flash", floor, 3F, 0.8F);
            CineFx.flash(PALE, 0.55F, 0.05F);
            CineFx.shake(floor, 40, 0.35F, 26);
            for (int i = 0; i < 70; i++) {
                double a = rnd.nextDouble() * Math.PI * 2, r = 0.5 + rnd.nextDouble() * 2.5;
                Vec3 p = floor.add(Math.cos(a) * r, 0.1, Math.sin(a) * r);
                Vec3 v = new Vec3(Math.cos(a) * (0.1 + rnd.nextDouble() * 0.3), 0.04 + rnd.nextDouble() * 0.2, Math.sin(a) * (0.1 + rnd.nextDouble() * 0.3));
                Ember.drift(p, v, "minecraft:flame", 28 + rnd.nextInt(20), 0.14F + rnd.nextFloat() * 0.16F, rnd.nextBoolean() ? GOLD : HONEY, 1F);
            }
        }
        if (t == B.mask) {
            CineSound.at("netherman:breath_azazel", pf.head(), 3F, 0.7F);
            CineFx.tint(CRIMSON, 0.1F);
        }
        // ---- gems are drawn out of you
        if (t == B.work) CineSound.at("netherman:whisper", floor, 3F, 0.7F);
        if (t >= B.work && t <= B.work + 40 && t % 6 == 0) CineSound.flat("minecraft:block.amethyst_block.chime", 0.6F, 0.7F + 0.05F * ((t - B.work) / 6));
        if (t == B.title) {
            CineHud.title(new CineHud.Title(Component.translatable("cine.groidcinematics.azazel.title"), Component.translatable("cine.groidcinematics.azazel.sub"),
                    0xF2C25A, 0xB0182A, 14, 52, 22));
            CineSound.at("netherman:giant_bell", floor, 4F, 0.45F);
            CineSound.at("netherman:azazel_phase", floor, 3F, 0.7F);
            CineFx.shake(floor, 40, 0.16F, 30);
        }
        if (t == B.release - 12) CineFx.tint(0, 0F);
    }

    // ------------------------------------------------------------------ world effects

    @Override
    public void render(SceneCtx c, PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, float partial) {
        setup(c);
        float T = c.time(partial);
        Perf pf = perf(c, T);
        drawRite(c, ps, buffers, cam, T);
        drawColumn(c, ps, buffers, cam, T);
        if (T >= B.touch) drawShock(c, ps, buffers, cam, T);
        drawActor(c, ps, buffers, cam, partial, pf);
        drawGems(c, ps, buffers, cam, T, pf);
        drawGlow(c, ps, buffers, cam, T, pf);
    }

    private static Vec3 flat(SceneCtx c, double y) {
        return new Vec3(c.anchor.x, y, c.anchor.z);
    }

    /** The rite on the floor: gold nodes at the cardinal points, ancient debris between, an eight-pointed star drawn between them. */
    private void drawRite(SceneCtx c, PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, float T) {
        float life = 1F - (float) prog(T, B.touch + 10, B.touch + 70);
        if (life <= 0.01F) return;
        float lit = (float) prog(T, 20, B.ring + 40);
        float pulse = 0.8F + 0.2F * Mth.sin(T * 0.35F);
        Vec3 ctr = flat(c, floorY + 0.04);
        VertexConsumer g = buffers.getBuffer(CineRenderTypes.glow());
        int core = Draw.argb(0.85F * life * pulse * Math.max(0.2F, lit), 0.96F, 0.76F, 0.35F);
        int edge = Draw.argb(0.0F, 0.96F, 0.56F, 0.2F);
        float spin = T * 0.004F;
        // two rings and the pointed star between the nodes
        Draw.ring(g, ps, cam, ctr, 3.0, 3.18, 96, core, core);
        Draw.ring(g, ps, cam, ctr, 3.18, 3.5, 96, core, edge);
        Draw.ring(g, ps, cam, ctr, 5.0, 5.08, 128, Draw.scale(core, 0.6F), Draw.scale(core, 0.6F));
        Draw.ring(g, ps, cam, ctr, 5.4, 5.46, 128, Draw.scale(core, 0.35F), Draw.scale(core, 0.35F));
        for (int i = 0; i < 8; i++) {
            double a = spin + Math.PI * 2 * i / 8, a2 = spin + Math.PI * 2 * ((i + 3) % 8) / 8;
            float node = (float) prog(T, 20 + i * 4, 32 + i * 4);
            Vec3 p = ctr.add(Math.cos(a) * 3.0, 0, Math.sin(a) * 3.0);
            Vec3 q = ctr.add(Math.cos(a2) * 3.0, 0, Math.sin(a2) * 3.0);
            Draw.strip(g, ps, cam, p, p.add(q.subtract(p).scale(node)), 0.14, Draw.scale(core, 0.9F), edge);
            // the node: gold at the cardinal points, the darker ancient debris between
            boolean gold = i % 2 == 0;
            int nc = gold ? core : Draw.argb(0.7F * life * lit, 0.55F, 0.2F, 0.22F);
            double s = 0.34 * node;
            Draw.quad(g, ps, cam, p.add(s, 0, 0), p.add(0, 0, s), p.add(-s, 0, 0), p.add(0, 0, -s), nc, nc, nc, nc);
        }
    }

    /** The column the Chariot comes down: honey at the roof, pale at the floor, strips of brighter light turning in it. */
    private void drawColumn(SceneCtx c, PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, float T) {
        float open = (float) smooth(prog(T, B.column, B.column + 40)) * (1F - (float) smooth(prog(T, B.touch + 4, B.touch + 40)));
        if (open <= 0.01F) return;
        VertexConsumer g = buffers.getBuffer(CineRenderTypes.glow());
        double r = 3.7 * (0.55 + 0.45 * open);
        double top = floorY + 34;
        int seg = 36;
        for (int i = 0; i < seg; i++) {
            double a0 = Math.PI * 2 * i / seg + T * 0.004, a1 = Math.PI * 2 * (i + 1) / seg + T * 0.004;
            Vec3 b0 = new Vec3(c.anchor.x + Math.cos(a0) * r, floorY, c.anchor.z + Math.sin(a0) * r);
            Vec3 b1 = new Vec3(c.anchor.x + Math.cos(a1) * r, floorY, c.anchor.z + Math.sin(a1) * r);
            Vec3 t1 = new Vec3(b1.x, top, b1.z), t0 = new Vec3(b0.x, top, b0.z);
            float flick = 0.7F + 0.3F * Mth.sin(T * 0.2F + i * 1.3F);
            int bot = Draw.argb(0.05F * open * flick, 1F, 0.86F, 0.5F), up = Draw.argb(0.3F * open * flick, 1F, 0.64F, 0.22F);
            Draw.quad(g, ps, cam, b0, b1, t1, t0, bot, bot, up, up);
        }
        // the bright strips, turning
        for (int s = 0; s < 6; s++) {
            double a = T * 0.012 + Math.PI * 2 * s / 6;
            double rr = r * (0.3 + 0.12 * Math.sin(T * 0.05 + s));
            Vec3 b = new Vec3(c.anchor.x + Math.cos(a) * rr, floorY, c.anchor.z + Math.sin(a) * rr);
            Vec3 t = new Vec3(b.x, top, b.z);
            Vec3 side = new Vec3(-Math.sin(a), 0, Math.cos(a)).scale(0.22);
            int bot = Draw.argb(0.0F, 1F, 0.9F, 0.6F), up = Draw.argb(0.4F * open, 1F, 0.86F, 0.5F);
            Draw.quad(g, ps, cam, b.add(side), b.subtract(side), t.subtract(side), t.add(side), bot, bot, up, up);
        }
    }

    /** The ring of gold that goes out through the hall when he lands. */
    private void drawShock(SceneCtx c, PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, float T) {
        float k = (float) prog(T, B.touch, B.touch + 34);
        if (k <= 0 || k >= 1) return;
        VertexConsumer g = buffers.getBuffer(CineRenderTypes.glow());
        float e = (float) outCubic(k);
        double r = 1.5 + 30 * e;
        int core = Draw.argb(0.7F * (1 - k), 1F, 0.84F, 0.45F), edge = Draw.argb(0F, 1F, 0.6F, 0.2F);
        Vec3 ctr = flat(c, floorY + 0.06);
        Draw.ring(g, ps, cam, ctr, r - 1.4, r, 120, edge, core);
        Draw.ring(g, ps, cam, ctr, r, r + 0.25, 120, core, edge);
    }

    /** A soft light behind and in him; his eyes are the mask's two red slits once he is down. */
    private void drawGlow(SceneCtx c, PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, float T, Perf pf) {
        if (!pf.show) return;
        float k = (float) (prog(T, B.descend, B.touch) * 0.6 + prog(T, B.touch, B.touch + 20) * 0.4);
        var gt = CineRenderTypes.additive(GLOW);
        VertexConsumer gv = buffers.getBuffer(gt);
        float pulse = 0.85F + 0.15F * Mth.sin(T * 0.3F);
        Draw.billboard(gv, ps, cam, pf.chest(), 7F + 2F * k, T * 0.003F, Draw.argb(0.2F * k * pulse, 1F, 0.7F, 0.28F));
        Draw.billboard(gv, ps, cam, pf.head().add(c.front.scale(0.7)), 1.4F, 0F, Draw.argb(0.3F * k * pulse, 1F, 0.3F, 0.25F));
        buffers.endBatch(gt);
    }

    private void drawActor(SceneCtx c, PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, float partial, Perf pf) {
        if (actor == null || !pf.show || c.t() >= B.release) return;
        var e = actor;
        e.setPos(pf.pos.x, pf.pos.y, pf.pos.z);
        e.xo = e.xOld = pf.pos.x;
        e.yo = e.yOld = pf.pos.y;
        e.zo = e.zOld = pf.pos.z;
        e.setYRot(pf.yaw);
        e.yRotO = pf.yaw;
        e.yBodyRot = pf.yaw;
        e.yBodyRotO = pf.yaw;
        e.yHeadRot = pf.yaw;
        e.yHeadRotO = pf.yaw;
        buffers.endBatch();
        ps.pushPose();
        ps.translate(pf.pos.x - cam.x, pf.pos.y - cam.y, pf.pos.z - cam.z);
        ps.scale(2F - pf.squash, pf.squash, 2F - pf.squash);
        try {
            net.minecraft.client.Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(e).render(e, pf.yaw, partial, ps, buffers, LightTexture.FULL_BRIGHT);
        } catch (Throwable ex) {
            GroidCinematics.LOG.error("[cine] azazel actor failed to draw", ex);
        }
        ps.popPose();
        buffers.endBatch();
    }

    private static final int GEMS = 30;

    /** "You carry my work": the gems out of your gear streaming to him, circling, and in. */
    private void drawGems(SceneCtx c, PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, float T, Perf pf) {
        if (T < B.work - 4 || T > B.release) return;
        for (int i = 0; i < GEMS; i++) {
            float start = B.work + i * 1.7F;
            float k = (float) prog(T, start, start + 46);
            if (k <= 0) continue;
            RandomSource r = c.random(900 + i);
            // from where you stand, out of your hands and your chest, to his chest along an arc
            Vec3 from = P(c, 8.2 + r.nextDouble() * 1.0, (r.nextDouble() - 0.5) * 2.6, 0.9 + r.nextDouble() * 1.4);
            Vec3 to = pf.chest().add(0, 0.6, 0);
            double e = smooth(k);
            Vec3 mid = from.lerp(to, e);
            double arc = Math.sin(Math.PI * e) * (2.5 + r.nextDouble() * 2);
            // then in orbit about his chest, tightening, before the title
            double orbit = prog(T, start + 46, B.title + 20);
            double ang = i * 2.399 + T * 0.05;
            Vec3 pos = mid.add(0, arc, 0);
            if (orbit > 0 || k >= 1) {
                double rad = 3.3 - 1.2 * smooth(orbit);
                pos = to.add(Math.cos(ang) * rad, Math.sin(ang * 0.7 + i) * 1.2, Math.sin(ang) * rad);
            }
            float fade = (float) (smooth(prog(T, start, start + 8)) * (1 - prog(T, B.title + 6, B.title + 30)));
            gem(ps, buffers, cam, gem(i), pos, 1.25F, (float) (T * 0.05 + i), rgba(0xFFFFFF, 0.95F * fade));
            gem(ps, buffers, cam, gem(i), pos, 2.6F, 0F, rgba(GOLD, 0.16F * fade));
        }
    }

    // ------------------------------------------------------------------ the frame

    @Override
    public void hud(SceneCtx c, GuiGraphics g, int w, int h, float partial) {
        float T = c.time(partial);
        int bar = Math.round(h * 0.11F * CineCamera.bars(partial));
        AzazelTalk.draw(g, w, h, LINES, T, bar);
        drawHands(g, w, h, T);
    }

    /** Your hands: gold, open, rising from the foot of the frame as he asks and parting as he asks for more. */
    private void drawHands(GuiGraphics g, int w, int h, float T) {
        float up = (float) (smooth(prog(T, B.hands + 14, B.handsEnd + 6)) * (1 - smooth(prog(T, B.work + 8, B.work + 30))));
        if (up <= 0.01F) return;
        float wide = (float) smooth(prog(T, B.wider, B.widerEnd + 10));
        int px = Math.max(5, h / 70);
        int rise = (int) (up * 22 * px);
        float shake = (float) Math.sin(T * 0.9) * 0.6F * px * wide;
        for (int side = -1; side <= 1; side += 2) {
            int cx = (int) (w / 2F + side * (px * 14 + wide * px * 22) + shake * side);
            int baseY = h + 4 * px - rise;
            drawHand(g, cx, baseY, px, side, (float) up);
        }
    }

    private static final String[] HAND = {
            "..a..a.a..a..",
            "..a.aaaaa.a..",
            ".aa.aaaaa.aa.",
            ".aaaaaaaaaaa.",
            ".aaaaaaaaaaa.",
            "aaaaaaaaaaaaa",
            "aaaaaaaaaaaaa",
            ".aaaaaaaaaaa.",
            "..aaaaaaaaa..",
            "..aaaaaaaaa..",
            "...bbbbbbb...",
            "...bbbbbbb...",
            "...bbbbbbb..."};

    private void drawHand(GuiGraphics g, int cx, int baseY, int px, int side, float alpha) {
        int rows = HAND.length;
        for (int y = 0; y < rows; y++) {
            String row = HAND[y];
            for (int x = 0; x < row.length(); x++) {
                char ch = row.charAt(x);
                if (ch == '.') continue;
                int rx = side < 0 ? x : row.length() - 1 - x;
                int col = ch == 'a' ? (y < 4 ? 0xF2C25A : 0xE0A83C) : 0x7A5A26;
                // a pixel in the palm picks up light
                if (ch == 'a' && (x + y) % 5 == 0) col = 0xFFE9A8;
                int x0 = cx + (rx - row.length() / 2) * px, y0 = baseY + (y - rows) * px;
                g.fill(x0, y0, x0 + px, y0 + px, ((int) (alpha * 255) << 24) | col);
            }
        }
    }

    @Override
    public @Nullable Fog fog(SceneCtx c, float partial) {
        float T = c.time(partial);
        // the hall goes dark under the rite, and lifts when he arrives
        float k = (float) (smooth(prog(T, 0, 30)) * (1 - smooth(prog(T, B.touch, B.mask + 40))) * 0.55);
        return k <= 0.01F ? null : new Fog(k, 46, 0.03F, 0.02F, 0.02F);
    }

    @Override
    public void end(SceneCtx c) {
        CineFx.tint(0, 0F);
        CineFx.vignette(0F);
    }
}
