package com.groid.cinematics.compat.roaring.client;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.cinema.client.CineFx;
import com.groid.cinematics.cinema.client.CineHud;
import com.groid.cinematics.cinema.client.CineScript;
import com.groid.cinematics.cinema.client.CineSound;
import com.groid.cinematics.cinema.client.SceneCtx;
import com.groid.cinematics.cinema.client.Shot;
import com.groid.cinematics.cinema.fx.CineRenderTypes;
import com.groid.cinematics.cinema.fx.Draw;
import com.groid.cinematics.cinema.fx.Ember;
import com.groid.cinematics.cinema.fx.Ghost;
import com.groid.cinematics.compat.roaring.RoaringBeats;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.mcreator.roaring.entity.RoaringKnightEntity;
import net.mcreator.roaring.init.RoaringModParticleTypes;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * <b>The Unsealing</b>, as {@link RoaringBeats.Unseal} lays it out. The Knight on the server is held and unseen; what the viewers
 * watch is a client-only copy of it ({@link Ghost#actor}) put wherever the scene's clock says, turned and lifted and blinked about
 * freely, playing the mod's own clips (its spawn animation whole, at its own pace) when the choreography wants them. Its trail of
 * afterimages is the mod's renderer's own.
 * <p>
 * The Dark World's Builder prison: a seal of gold on the floor, a colossal blade hanging point-down over the bowed Knight, rings of
 * glyphs turning at its hilt. The Knight strains (cracks run down the blade) and the blade breaks; free, it moves.
 */
public final class RoaringUnsealScript implements CineScript {
    private static final ResourceLocation GLOW = GroidCinematics.id("textures/fx/glow.png");
    private static final Style GLYPHS = Style.EMPTY.withFont(new ResourceLocation("minecraft", "alt"));
    private static final int GOLD = 0xF2D58A, PALE = 0xFFF4D6, RED = 0xE0243C, WHITE = 0xFFFFFF, DARK = 0x0A0608;
    private static final float SFX = 0.9F;
    private static final String SPAWN = "animation.roaring_knight.spawn";

    private final RoaringBeats.Unseal b = new RoaringBeats.Unseal();
    private final SimpleParticleType shockwave = RoaringModParticleTypes.SHOCKWAVE.get(), charge = RoaringModParticleTypes.CHARGE.get();

    private double floorY;
    private boolean ready;
    @Nullable private RoaringKnightEntity actor;

    // ------------------------------------------------------------------ the numbers of the set

    private static final double RING = 11.4;
    /** The blade hangs point-down over the Knight's head. */
    private static final double TIP = 4.1, FULL = TIP + 4.6, GUARD = 19.4, TOP = 23.6;
    private static final double BW = 1.15, BD = 0.3;

    private static double smooth(double k) {
        k = Mth.clamp(k, 0, 1);
        return k * k * (3 - 2 * k);
    }

    private static double prog(double t, double a, double z) {
        return Mth.clamp((t - a) / (z - a), 0, 1);
    }

    private static double inSq(double k) {
        k = Mth.clamp(k, 0, 1);
        return k * k;
    }

    private static Vec3 base(SceneCtx c) {
        return c.anchor;
    }

    /** {@code anchor + front*f + right*r + up*u}: the scene's frame (front: towards whoever came, which is where the Knight will face). */
    private static Vec3 P(SceneCtx c, double f, double r, double u) {
        return c.anchor.add(c.front.scale(f)).add(c.right.scale(r)).add(0, u, 0);
    }

    /** A point at {@code rad} from the Knight, {@code deg} round from the front (0: in front of it, 90: its right-hand side as seen from the front), {@code h} up. */
    private static Vec3 polar(SceneCtx c, double rad, double deg, double h) {
        double a = Math.toRadians(deg);
        return P(c, Math.cos(a) * rad, Math.sin(a) * rad, h);
    }

    private void setup(SceneCtx c) {
        if (ready) return;
        ready = true;
        var level = Minecraft.getInstance().level;
        floorY = c.anchor.y - 1.5;
        if (level != null) {
            for (int i = 0; i < 8; i++) {
                BlockPos p = BlockPos.containing(c.anchor.x, c.anchor.y - i, c.anchor.z);
                if (!level.getBlockState(p).isAir()) {
                    floorY = p.getY() + 1.0;
                    break;
                }
            }
        }
        Entity e = Ghost.actor("roaring:roaring_knight", "roaring_cine");
        actor = e instanceof RoaringKnightEntity k ? k : null;
        if (actor != null) actor.addTag(RoaringCineRenderer.ACTOR_TAG);
    }

    // ------------------------------------------------------------------ the performer

    /** Where the Knight is, how it is turned, how far up. Everything the camera and the fx key off. */
    private record Perf(Vec3 pos, float yaw, float pitch, float roll, float squash, boolean show) {
        Vec3 chest() {
            return pos.add(0, 1.7, 0);
        }

        Vec3 head() {
            return pos.add(0, 2.85, 0);
        }
    }

    private Vec3 blinkPos(SceneCtx c, int i) {
        if (i < 0 || i >= b.blinks - 1) return base(c);
        double a = Math.toRadians(new double[]{150, 40, 255, 330, 205}[i]);
        double rad = new double[]{6.5, 7.5, 7, 6.5, 8}[i];
        return P(c, Math.cos(a) * rad, Math.sin(a) * rad, 0);
    }

    private Perf perf(SceneCtx c, double T) {
        Vec3 pos = base(c);
        float yaw = c.yaw, pitch = 0, roll = 0, squash = 1;
        // before: it waits under the blade, breathing, held
        if (T < b.bow) pos = pos.add(0, 0.05 * Math.sin(T * 0.12), 0);
        if (T >= b.bow && T < b.free) {
            double sink = 0.3 * smooth(prog(T, b.bow + 6, b.bow + 56));
            double power = prog(T, b.bow + 10, b.snap);
            double jit = 0.035 * power;
            RandomSource r = c.random((long) (T * 3));
            pos = pos.add((r.nextDouble() - 0.5) * jit, -sink * (1 - smooth(prog(T, b.snap - 4, b.snap + 2))), (r.nextDouble() - 0.5) * jit);
            // freed: it hangs in the air with its head back, then comes down and turns to look
            double up = smooth(prog(T, b.snap, b.snap + 34)) - smooth(prog(T, b.turn - 18, b.turn + 14));
            pos = pos.add(0, 1.5 * up, 0);
            yaw += (float) (22 * Math.sin(prog(T, b.snap, b.turn) * Math.PI * 1.4) * (1 - prog(T, b.turn - 20, b.turn + 10)));
            // thrown back by the break, then folding forward as it settles
            pitch = (float) (-14 * Math.sin(prog(T, b.snap, b.snap + 40) * Math.PI) + 9 * Math.sin(prog(T, b.turn - 24, b.turn + 20) * Math.PI));
            roll = (float) (7 * Math.sin(prog(T, b.snap, b.turn) * Math.PI * 2.2));
        }
        if (T >= b.free && T < b.blink0) pos = pos.add(0, 0.05 * Math.sin(T * 0.2), 0);
        if (T >= b.blink0 && T < b.lift) {
            int i = Math.min(b.blinks - 1, (int) ((T - b.blink0) / b.blinkLen));
            double at = b.blink0 + i * b.blinkLen;
            Vec3 to = blinkPos(c, i), from = blinkPos(c, i - 1);
            // a dash: three ticks across the arena, leaning into it, then the slash
            double dk = smooth(prog(T, at, at + 3));
            pos = from.lerp(to, dk).add(0, 0.5 * Math.sin(Math.PI * dk) + 0.35 * Math.sin(T * 0.35), 0);
            Vec3 face = i < b.blinks - 1 ? base(c).subtract(to) : c.front.scale(-1);
            yaw = (float) (Mth.atan2(face.z, face.x) * Mth.RAD_TO_DEG) - 90F;
            double k = prog(T, at, at + b.blinkLen);
            pitch = (float) (32 * Math.sin(Math.PI * prog(T, at, at + 4)) - 22 * Math.sin(Math.PI * prog(T, at + 4, at + 10)));
            yaw += (float) (50 * (smooth(prog(T, at + 3, at + 8)) - smooth(prog(T, at + 8, at + 13))) * (i % 2 == 0 ? 1 : -1));
            roll = (float) (12 * Math.sin(Math.PI * k) * (i % 2 == 0 ? 1 : -1));
            squash = 1F + 0.12F * (float) Math.sin(Math.PI * prog(T, at + 2, at + 7));
        }
        if (T >= b.lift && T < b.land) {
            double rise = smooth(prog(T, b.lift, b.lift + 28));
            double up = 4.6 * rise * (1 - inSq(prog(T, b.fall, b.fall + 7)));
            pos = pos.add(0, up, 0);
            yaw += (float) (540 * smooth(prog(T, b.lift, b.lift + 30)));
            // crouching to spring, tipping back as it rises, then driven head-down into the cut
            pitch = (float) (14 * Math.sin(Math.PI * prog(T, b.lift - 6, b.lift + 2)) - 22 * rise
                    + 70 * inSq(prog(T, b.fall - 2, b.fall + 6)) * (1 - prog(T, b.fall + 6, b.fall + 14)));
            squash = 1F - 0.14F * (float) Math.sin(Math.PI * prog(T, b.lift - 6, b.lift + 2)) + 0.18F * (float) Math.sin(Math.PI * prog(T, b.fall + 6, b.fall + 14));
        }
        if (T >= b.land && T < b.point) {
            // it lands: a bounce
            double k = prog(T, b.land, b.land + 12);
            squash = 1F - 0.2F * (float) Math.sin(Math.PI * k) * (float) (1 - k);
            pitch = (float) (10 * Math.sin(Math.PI * k));
        }
        return new Perf(pos, yaw, pitch, roll, squash, T < b.release);
    }

    // ------------------------------------------------------------------ the camera

    @Override
    public @Nullable Shot shot(SceneCtx c) {
        setup(c);
        // the camera marker is interpolated a tick behind the clock: shoot for the next tick
        int t = c.t() + 1;
        double T = t;
        Perf pf = perf(c, T);
        Vec3 chest = pf.chest(), head = pf.head();
        // ---- the seal
        if (t < b.crane) {
            double k = smooth(prog(T, 0, b.crane));
            Vec3 eye = polar(c, 17 - 7 * k, -24 + 14 * k, 0.5 + 0.5 * k);
            return new Shot(eye, P(c, 0, 0, 3.6 + 0.8 * k), 62 - 6 * (float) k, (float) (-3 + 3 * k), t == 0).asFree();
        }
        if (t < b.face) {
            // up the length of the blade: the eye climbs, the gaze runs up it to the rings at its hilt
            double k = smooth(prog(T, b.crane, b.face));
            Vec3 eye = polar(c, 11 + 2 * k, 18 - 36 * k, 1.2 + 15 * k);
            return new Shot(eye, P(c, 0, 0, 4.2 + 14.5 * Math.pow(k, 0.8)), 64 + 8 * (float) k, (float) (2 * Math.sin(k * Math.PI)), t == b.crane).asFree();
        }
        if (t < b.bow + 30) {
            // close on the bowed Knight, the point a hand's breadth over it; it creeps in
            double k = smooth(prog(T, b.face, b.bow + 30));
            Vec3 eye = P(c, 6.4 - 2.0 * k, 0.9 - 0.5 * k, 2.0 + 0.1 * k);
            double sh = 0.01 + 0.03 * prog(T, b.bow, b.bow + 30);
            RandomSource r = c.random(t);
            eye = eye.add((r.nextDouble() - 0.5) * sh, (r.nextDouble() - 0.5) * sh, 0);
            return new Shot(eye, P(c, 0, 0, 2.55 + 0.1 * k), 48 - 10 * (float) k, (float) (-1.5 * k), t == b.face).asFree();
        }
        if (t < b.snap - 4) {
            // the side: the blade's point on the Knight's head, the straining
            double k = smooth(prog(T, b.bow + 30, b.snap - 4));
            Vec3 eye = polar(c, 7.0 - 2.4 * k, 78 - 8 * k, 1.0 + 0.5 * k);
            Vec3 look = pf.pos.add(0, 2.0 + 0.5 * k, 0);
            return new Shot(eye, look, 52 - 14 * (float) k, (float) (3 * k), t == b.bow + 30).asFree();
        }
        if (t < b.snap) {
            // the snap-zoom on the point
            double k = prog(T, b.snap - 4, b.snap);
            return new Shot(polar(c, 5.0 - 1.0 * k, 70, 1.7), P(c, 0, 0, 3.0), 38 - 8 * (float) k, 6, false).asFree();
        }
        if (t < b.orbit) {
            // it breaks: from the floor, looking up, the Knight arching back and the shards falling
            double k = prog(T, b.snap, b.orbit);
            Vec3 eye = polar(c, 5.4 + 2.0 * k, 12, 0.2 + 0.3 * k);
            return new Shot(eye, head.add(0, 0.2 - 0.9 * k, 0), 80 - 14 * (float) k, (float) (-4 + 4 * k), t == b.snap).asFree();
        }
        if (t < b.turn) {
            // round it, rising, while it hangs in its power and then comes down
            double k = smooth(prog(T, b.orbit, b.turn));
            Vec3 eye = polar(c, 8.6 + 1.4 * k, -50 + 200 * k, 1.0 + 1.7 * Math.sin(k * Math.PI));
            return new Shot(eye, chest.add(0, 0.3, 0), 60, (float) (2 * Math.sin(k * Math.PI * 2)), t == b.orbit).asFree();
        }
        if (t < b.draw) {
            // in tight on the head as it comes round
            double k = smooth(prog(T, b.turn, b.draw));
            Vec3 eye = polar(c, 4.8 - 0.8 * k, 38 - 20 * k, 2.9 - 0.2 * k);
            return new Shot(eye, head.add(0, -0.15, 0), 40 - 6 * (float) k, 0, t == b.turn).asFree();
        }
        if (t < b.free) {
            // the draw, from low and to the side
            double k = smooth(prog(T, b.draw, b.free));
            Vec3 eye = polar(c, 6.8 - 1.2 * k, -42 + 14 * k, 0.5 + 0.5 * k);
            return new Shot(eye, pf.pos.add(0, 2.0 + 0.1 * k, 0), 60 - 10 * (float) k, (float) (-3 * k), t == b.draw).asFree();
        }
        // ---- free
        if (t < b.lift) {
            int i = Math.min(b.blinks - 1, (t - b.blink0) / b.blinkLen);
            double k = prog(T, b.blink0 + i * b.blinkLen, b.blink0 + (i + 1) * b.blinkLen);
            boolean cut = t == b.blink0 + i * b.blinkLen;
            Vec3 p = pf.pos;
            Vec3 toC = i < b.blinks - 1 ? base(c).subtract(p).multiply(1, 0, 1) : c.front.scale(-1);
            toC = toC.lengthSqr() < 1e-6 ? c.front.scale(-1) : toC.normalize();
            Vec3 side = new Vec3(-toC.z, 0, toC.x);
            Vec3 look = p.add(0, 1.9, 0);
            Vec3 eye;
            float fov;
            switch (i) {
                case 0 -> {
                    eye = p.add(toC.scale(7.5 - 1.2 * k)).add(side.scale(2.5)).add(0, 0.4, 0);
                    fov = 64;
                }
                case 1 -> {
                    eye = p.add(toC.scale(4.2)).add(side.scale(3.0 - 1.2 * k)).add(0, 3.4, 0);
                    fov = 52;
                }
                case 2 -> {
                    eye = p.add(toC.scale(3.4 - 0.8 * k)).add(0, 0.12, 0);
                    fov = 80;
                }
                case 3 -> {
                    eye = p.add(toC.scale(-3.4)).add(side.scale(1.2)).add(0, 2.6, 0);
                    look = p.add(toC.scale(6)).add(0, 1.3, 0);
                    fov = 58;
                }
                case 4 -> {
                    eye = p.add(toC.scale(6.2 - 1.4 * k)).add(side.scale(-3.2)).add(0, 1.0, 0);
                    fov = 56;
                }
                default -> {
                    eye = P(c, 7.2 - 1.6 * k, 2.6 - 1.4 * k, 1.2);
                    look = P(c, 0, 0, 2.0);
                    fov = 62 - 6 * (float) k;
                }
            }
            return new Shot(eye, look, fov, (float) ((i % 2 == 0 ? -1 : 1) * 3 * (1 - k)), cut).asFree();
        }
        if (t < b.fall) {
            // it rises, spinning, the sword up
            double k = smooth(prog(T, b.lift, b.fall));
            Vec3 eye = polar(c, 9.5, 8 + 8 * k, 0.4);
            return new Shot(eye, pf.pos.add(0, 1.8 + 0.4 * k, 0), 70 - 6 * (float) k, (float) (-2 * k), t == b.lift).asFree();
        }
        if (t < b.land) {
            // the fall, and the cut that runs out across the floor at the camera
            double k = prog(T, b.fall, b.land);
            return new Shot(P(c, 14.5 - 1.0 * k, 0.5, 1.1), P(c, 3, 0, 1.0 + 0.8 * k), 66 - 8 * (float) k, (float) (2 - 2 * k), t == b.fall).asFree();
        }
        double k = prog(T, b.land, b.release);
        double up = smooth(prog(T, b.title, b.release));
        Vec3 eye = polar(c, 8.4 + 1.0 * k + 3 * up, -34 + 52 * k, 0.5 + 0.8 * k + 3.5 * up);
        return new Shot(eye, P(c, 0, 0, 2.2 + 2.3 * smooth(prog(T, b.point, b.title + 12)) + 0.2 * up), 54 - 4 * (float) k, (float) (-1.5 + 2 * k), t == b.land).asFree();
    }

    // ------------------------------------------------------------------ cues

    @Override
    public void tick(SceneCtx c, int t) {
        setup(c);
        RandomSource rnd = c.random(t);
        Vec3 floor = base(c);
        double T = t;
        Perf pf = perf(c, T);
        if (actor != null) {
            actor.tickCount++;
            if (t == 0) {
                actor.tickCount = 0;
                actor.animationprocedure = "empty";
                actor.setTexture("roaring_knight");
            }
            if (t == b.bow) actor.animationprocedure = SPAWN;
            if (t == b.bow + 10) actor.setTexture("roaring_knight_power");
            if (t == b.bow + 66) actor.setTexture("roaring_knight");
            if (t == b.free + 2) actor.animationprocedure = "empty";
            for (int i = 0; i < b.blinks; i++) {
                int at = b.blink0 + i * b.blinkLen;
                if (t == at) actor.animationprocedure = "animation.roaring_knight.teleport";
                if (t == at + 3) actor.animationprocedure = new String[]{"slash", "swing2", "slash", "swing", "swing2", "swing"}[i].replaceFirst("^", "animation.roaring_knight.");
            }
            if (t == b.lift) actor.animationprocedure = "animation.roaring_knight.swing";
            if (t == b.fall) actor.animationprocedure = "animation.roaring_knight.slash";
            if (t == b.point) actor.animationprocedure = "animation.roaring_knight.point";
        }
        if (System.getProperty("groidcine.debug") != null && (t == 200 || t == 400 || t == 416)) {
            var lv = Minecraft.getInstance().level;
            if (lv != null) for (Entity en : lv.getEntities((Entity) null, new net.minecraft.world.phys.AABB(c.anchor, c.anchor).inflate(40), x -> true)) {
                GroidCinematics.LOG.info("[cine] roaring t{} entity {} #{} at {}", t, en.getType().builtInRegistryHolder().key().location(), en.getId(), en.position() + " removed=" + en.isRemoved() + " age=" + en.tickCount + " invisible=" + en.isInvisible());
            }
        }
        if (t == 0) {
            CineFx.fade(0F, 0.03F);
            CineFx.tint(DARK, 0.25F);
            CineFx.vignette(0.65F);
        }
        // ---------------- the prison
        if (t < b.snap) {
            if (t % 70 == 0) CineSound.at("roaring:generic.dark_fountain.loop", floor, 2.2F * SFX, 0.55F);
            // dark and gold motes rising out of the floor of the seal
            double k = t / (double) b.snap;
            int n = 1 + (int) (3 * k);
            for (int i = 0; i < n; i++) {
                double a = rnd.nextDouble() * Math.PI * 2, r = 1 + rnd.nextDouble() * (RING - 1.5);
                Vec3 p = new Vec3(floor.x + Math.cos(a) * r, floorY + 0.05, floor.z + Math.sin(a) * r);
                Ember.drift(p, new Vec3(0, 0.03 + 0.05 * rnd.nextDouble(), 0), "minecraft:generic_" + rnd.nextInt(8), 40 + rnd.nextInt(30), 0.1F + 0.08F * (float) k,
                        rnd.nextInt(3) == 0 ? GOLD : 0x30283A, 0.8F);
            }
        }
        if (t >= 6 && t <= 66 && t % 6 == 0) CineSound.flat("minecraft:block.amethyst_block.chime", 0.45F, 0.5F + 0.6F * (t - 6) / 60F);
        if (t == 4) CineSound.flat("minecraft:block.beacon.ambient", 0.9F, 0.5F);
        if (t == b.crane) CineSound.at("roaring:entity.knight.draw_power", floor.add(0, 8, 0), 1.2F * SFX, 0.55F);
        if (t == b.face) CineSound.flat("minecraft:block.beacon.power_select", 0.7F, 0.5F);
        if (t >= b.face && t < b.snap && t % Math.max(8, 22 - (int) (14 * prog(t, b.face, b.snap))) == 0) {
            CineSound.flat("minecraft:entity.warden.heartbeat", (float) (0.5 + 0.9 * prog(t, b.face, b.snap)), (float) (0.7 + 0.5 * prog(t, b.face, b.snap)));
        }
        if (t >= b.face && t < b.snap && t % 3 == 0) CineFx.shake(floor, 40, (float) (0.04 + 0.4 * prog(t, b.face, b.snap)), 4);
        // ---------------- it strains
        if (t == b.bow + 10) {
            CineSound.at("roaring:entity.knight.stretch", floor, 1.6F * SFX, 1F);
            CineSound.at("roaring:entity.knight.charge", floor, 1.2F * SFX, 0.8F);
        }
        if (t >= b.bow + 10 && t <= b.bow + 66) {
            // what the mod's own roar does first: the world drawn in towards it
            Vec3 ctr = pf.chest();
            for (int i = 0; i < 3; i++) {
                double an = rnd.nextDouble() * Math.PI * 2, r = 2.2 + rnd.nextDouble() * 2.6;
                Vec3 sp = new Vec3(ctr.x + Math.cos(an) * r, ctr.y - 1.4 + rnd.nextDouble() * 2.6, ctr.z + Math.sin(an) * r);
                Ember.converge(sp, ctr, "minecraft:generic_" + rnd.nextInt(8), 16, 0.11F, rnd.nextInt(3) == 0 ? RED : WHITE, 0.9F);
            }
        }
        if (t == b.bow + 55) CineSound.at("roaring:entity.knight.draw_strong_power", floor, 1.5F * SFX, 0.9F);
        for (int i = 0; i < 5; i++) {
            int at = b.crack + new int[]{0, 10, 18, 26, 32}[i];
            if (t == at) CineSound.flat("minecraft:block.glass.break", 0.35F + 0.15F * i, 0.5F + 0.12F * i);
        }
        if (t >= b.bow + 20 && t < b.snap && t % 4 == 0) {
            // the cracks' light spilling down on its head
            Vec3 tip = P(c, 0, 0, TIP);
            Ember.drift(tip.add((rnd.nextDouble() - 0.5) * 0.6, 0, (rnd.nextDouble() - 0.5) * 0.6), new Vec3(0, -0.04, 0), "minecraft:generic_" + rnd.nextInt(8), 18, 0.12F, PALE, 0.9F);
        }
        // ---------------- the break
        if (t == b.snap) {
            CineFx.flash(PALE, 1F, 0.09F);
            CineFx.shake(floor, 70, 1.8F, 60);
            CineSound.flat("minecraft:entity.lightning_bolt.thunder", 1F, 0.5F);
            CineSound.flat("minecraft:block.glass.break", 1.6F, 0.4F);
            CineSound.flat("minecraft:block.glass.break", 1.2F, 0.7F);
            CineSound.at("roaring:entity.knight.roar", floor, 2.6F * SFX, 0.85F);
            CineSound.at("roaring:generic.dark_prism.explode", floor, 1.6F * SFX, 0.6F);
            for (int i = 0; i < 90; i++) {
                double a = rnd.nextDouble() * Math.PI * 2, s = 0.15 + rnd.nextDouble() * 0.5;
                Ember.drift(P(c, 0, 0, TIP + rnd.nextDouble() * 6), new Vec3(Math.cos(a) * s, 0.05 + rnd.nextDouble() * 0.2, Math.sin(a) * s), "minecraft:generic_" + rnd.nextInt(8),
                        40, 0.16F, rnd.nextBoolean() ? GOLD : WHITE, 0.9F);
            }
        }
        if (t >= b.snap && t <= b.snap + 60 && t % 5 == 0) {
            var lv = Minecraft.getInstance().level;
            if (lv != null) lv.addParticle(shockwave, floor.x, pf.pos.y + 1.0, floor.z, 0, 0, 0);
            if (t % 10 == 0) CineSound.flat("minecraft:entity.generic.explode", 0.25F, 0.5F);
        }
        if (t > b.snap && t < b.snap + 56 && t % 5 == 0) {
            CineSound.at("minecraft:block.amethyst_cluster.break", floor.add((rnd.nextDouble() - 0.5) * 8, 0, (rnd.nextDouble() - 0.5) * 8), 0.8F, 0.6F + rnd.nextFloat() * 0.8F);
        }
        if (t >= b.snap && t < b.turn && t % 2 == 0) {
            Ember.drift(pf.chest().add((rnd.nextDouble() - 0.5) * 3, (rnd.nextDouble() - 0.5) * 3, (rnd.nextDouble() - 0.5) * 3), new Vec3(0, 0.04, 0),
                    "minecraft:generic_" + rnd.nextInt(8), 30, 0.14F, rnd.nextInt(3) == 0 ? RED : WHITE, 0.9F);
        }
        // ---------------- the draw
        if (t == b.turn) CineSound.at("roaring:entity.knight.draw_power", floor, 1.2F * SFX, 1.1F);
        if (t == b.drawn - 4) {
            CineSound.at("roaring:entity.knight.draw_sword", floor, 2.2F * SFX, 1F);
            CineFx.flash(WHITE, 0.45F, 0.2F);
            CineFx.shake(floor, 40, 0.7F, 14);
        }
        // ---------------- free
        for (int i = 0; i < b.blinks; i++) {
            int at = b.blink0 + i * b.blinkLen;
            if (t == at) {
                CineFx.flash(WHITE, 0.3F, 0.35F);
                CineSound.at("roaring:entity.knight.warp", perf(c, at + 1).pos, 1.6F * SFX, 0.9F + 0.08F * i);
                CineFx.shake(perf(c, at + 1).pos, 30, 0.35F, 6);
                var lv = Minecraft.getInstance().level;
                Vec3 p = perf(c, at + 1).pos;
                if (lv != null) for (int k = 0; k < 6; k++) lv.addParticle(RoaringModParticleTypes.SLASH.get(), p.x, p.y + 1.6, p.z, 0, 0, 0);
            }
            if (t == at + 4) {
                CineSound.at("roaring:entity.knight.slash", perf(c, at + 5).pos, 1.8F * SFX, 0.9F + 0.05F * i);
                CineFx.shake(perf(c, at + 5).pos, 30, 0.55F, 8);
            }
        }
        if (t == b.lift) {
            CineSound.at("roaring:entity.knight.strong_charge", floor, 1.6F * SFX, 1F);
            CineFx.shake(floor, 50, 0.4F, 24);
        }
        if (t == b.lift + 22) CineSound.at("roaring:entity.knight.charge_swing", floor, 1.4F * SFX, 0.8F);
        if (t >= b.lift && t < b.fall && t % 2 == 0) {
            Ember.spiral(floor.add(Math.cos(t) * 3.5, 0.1, Math.sin(t) * 3.5), pf.chest(), 1.4, 3, "minecraft:generic_" + rnd.nextInt(8), 24, 0.12F, rnd.nextBoolean() ? RED : WHITE, 0.9F);
        }
        if (t == b.fall) {
            CineFx.flash(WHITE, 0.9F, 0.1F);
            CineFx.shake(floor, 70, 1.5F, 40);
            CineSound.at("roaring:entity.knight.slash", floor, 2.6F * SFX, 0.7F);
            CineSound.flat("roaring:entity.knight.strong_beam", 0.9F, 0.9F);
            CineSound.flat("minecraft:entity.generic.explode", 0.7F, 0.5F);
        }
        if (t == b.fall + 5) CineFx.shake(floor, 70, 1.2F, 26);
        if (t == b.land) {
            CineSound.at("roaring:entity.knight.draw_strong_power", floor, 1.4F * SFX, 1.2F);
            CineFx.shake(floor, 40, 0.8F, 16);
            var lv = Minecraft.getInstance().level;
            if (lv != null) lv.addParticle(shockwave, floor.x, floor.y + 1.0, floor.z, 0, 0, 0);
        }
        if (t == b.title) {
            CineHud.title(new CineHud.Title(Component.translatable("cine.groidcinematics.roaring.title"),
                    Component.translatable("cine.groidcinematics.roaring.sub"), 0xFFFFFF, RED, 10, 56, 24, 4F));
        }
        if (t > b.land && t < b.release && t % 3 == 0) {
            Ember.drift(floor.add((rnd.nextDouble() - 0.5) * 9, 0.1, (rnd.nextDouble() - 0.5) * 9), new Vec3(0, 0.07, 0), "minecraft:generic_" + rnd.nextInt(8), 36, 0.13F,
                    rnd.nextInt(3) == 0 ? RED : 0x40384A, 0.85F);
        }
    }

    // ------------------------------------------------------------------ the world

    @Override
    public void render(SceneCtx c, PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, float partial) {
        setup(c);
        float T = c.time(partial);
        Perf pf = perf(c, T);
        drawSeal(c, ps, buffers, cam, T);
        if (T < b.snap) drawBlade(c, ps, buffers, cam, T);
        else drawShards(c, ps, buffers, cam, T);
        if (T >= b.snap) drawBreakFx(c, ps, buffers, cam, T);
        drawActor(c, ps, buffers, cam, partial, pf);
        drawPower(c, ps, buffers, cam, T, pf);
        drawFree(c, ps, buffers, cam, T, pf);
    }

    /** A camera-facing line of {@code w} blocks wide. */
    private static void line(VertexConsumer g, PoseStack ps, Vec3 cam, Vec3 a, Vec3 z, double w, int ca, int cz) {
        Vec3 d = z.subtract(a);
        Vec3 side = d.cross(cam.subtract(a.add(z).scale(0.5)));
        if (side.lengthSqr() < 1e-10) return;
        side = side.normalize().scale(w / 2);
        Draw.quad(g, ps, cam, a.add(side), z.add(side), z.subtract(side), a.subtract(side), ca, cz, cz, ca);
    }

    private static int gold(float a) {
        return Draw.argb(a, 0.95F, 0.82F, 0.5F);
    }

    private static int pale(float a) {
        return Draw.argb(a, 1F, 0.96F, 0.84F);
    }

    // ---- the seal on the floor

    private void drawSeal(SceneCtx c, PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, float T) {
        float draw = (float) prog(T, 4, 66);
        float life = 1F - (float) prog(T, b.snap + 4, b.snap + 70);
        if (life <= 0.01F) return;
        float broken = (float) prog(T, b.snap, b.snap + 10);
        float flick = 0.8F + 0.2F * Mth.sin(T * 0.4F);
        float strain = 1F + (float) prog(T, b.bow, b.snap) * 0.8F;
        float cr = Mth.lerp(broken, 0.95F, 0.9F), cg = Mth.lerp(broken, 0.82F, 0.15F), cb = Mth.lerp(broken, 0.5F, 0.2F);
        int core = Draw.argb(0.9F * life * flick, cr, cg, cb);
        int edge = Draw.argb(0.0F, cr, cg, cb);
        float spin = T * 0.004F;
        Vec3 ctr = new Vec3(c.anchor.x, floorY + 0.04, c.anchor.z);
        VertexConsumer g = buffers.getBuffer(CineRenderTypes.glow());
        int seg = 120;
        double[] rads = {RING, RING - 1.5, 7.4, 4.6, 2.2};
        double[] wid = {0.22, 0.08, 0.14, 0.08, 0.1};
        for (int ri = 0; ri < rads.length; ri++) {
            double rad = rads[ri];
            float dir = ri % 2 == 0 ? 1 : -1;
            for (int i = 0; i < seg; i++) {
                if ((double) i / seg > draw) break;
                // dashes in the inner rings
                if (ri >= 2 && (i / 3) % 2 == 1) continue;
                double a0 = Math.PI * 2 * i / seg + spin * dir * strain, a1 = Math.PI * 2 * (i + 1) / seg + spin * dir * strain;
                Draw.strip(g, ps, cam, ctr.add(Math.cos(a0) * rad, 0, Math.sin(a0) * rad), ctr.add(Math.cos(a1) * rad, 0, Math.sin(a1) * rad), wid[ri] * strain, core, edge);
            }
        }
        // the eight points: spokes out to the blade's footprint
        for (int i = 0; i < 8; i++) {
            if ((double) i / 8 > draw) break;
            double a = Math.PI * 2 * i / 8 + spin * strain;
            Draw.strip(g, ps, cam, ctr.add(Math.cos(a) * 2.2, 0, Math.sin(a) * 2.2), ctr.add(Math.cos(a) * (RING - 1.5), 0, Math.sin(a) * (RING - 1.5)), 0.1, core, edge);
        }
        // the blade's own shape, drawn on the floor beneath it: a long diamond
        for (int s = -1; s <= 1; s += 2) {
            Vec3 tip = ctr.add(c.front.scale(s * 8.4)), l = ctr.add(c.right.scale(-1.1)), r = ctr.add(c.right.scale(1.1));
            Draw.strip(g, ps, cam, l, tip, 0.1, core, edge);
            Draw.strip(g, ps, cam, r, tip, 0.1, core, edge);
        }
        buffers.endBatch(CineRenderTypes.glow());
        // the runes: a glyph each, on the floor between the rings
        Font font = Minecraft.getInstance().font;
        int[] rgb = {(int) (cr * 255), (int) (cg * 255), (int) (cb * 255)};
        int runes = 28;
        for (int i = 0; i < runes; i++) {
            float on = (float) prog(T, 6 + i * 2.0, 6 + i * 2.0 + 14);
            if (on <= 0.02F) continue;
            double a = Math.PI * 2 * i / runes + spin * strain;
            Vec3 p = ctr.add(Math.cos(a) * (RING - 0.75), 0.01, Math.sin(a) * (RING - 0.75));
            MutableComponent glyph = Component.literal(String.valueOf((char) ('a' + (i * 7 + 3) % 26))).withStyle(GLYPHS);
            ps.pushPose();
            ps.translate(p.x - cam.x, p.y - cam.y, p.z - cam.z);
            ps.mulPose(Axis.YP.rotationDegrees((float) (-Math.toDegrees(a) - 90)));
            ps.mulPose(Axis.XP.rotationDegrees(-90));
            ps.scale(0.12F, -0.12F, 0.12F);
            ps.translate(-font.width(glyph) / 2F, -4F, 0);
            int al = Mth.clamp((int) (255 * on * life * flick), 4, 255);
            font.drawInBatch(glyph, 0, 0, (al << 24) | rgb[0] << 16 | rgb[1] << 8 | rgb[2], false, ps.last().pose(), buffers, Font.DisplayMode.NORMAL, 0, LightTexture.FULL_BRIGHT);
            buffers.endBatch();
            ps.popPose();
        }
        // the floor glows under it, brighter as it strains
        var gt = CineRenderTypes.additive(GLOW);
        VertexConsumer gv = buffers.getBuffer(gt);
        float glow = (float) (0.1 + 0.3 * prog(T, b.face, b.snap)) * life * (1F - broken * 0.6F);
        Draw.billboard(gv, ps, cam, ctr.add(0, 0.6, 0), 4.2F * strain, 0F, Draw.argb(glow, cr, cg, cb));
        buffers.endBatch(gt);
    }

    // ---- the blade

    private Vec3 bp(SceneCtx c, double x, double z, double h, double sway) {
        return P(c, z, x + sway, h);
    }

    private void drawBlade(SceneCtx c, PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, float T) {
        float appear = (float) prog(T, 10, 54);
        if (appear <= 0.01F) return;
        float strain = (float) prog(T, b.bow + 8, b.snap);
        float flick = 0.85F + 0.15F * Mth.sin(T * 0.55F);
        double sway = Math.sin(T * 1.9) * 0.05 * strain * strain + (strain > 0.5 ? Math.sin(T * 3.7) * 0.08 * strain : 0);
        float al = appear;
        VertexConsumer g = buffers.getBuffer(CineRenderTypes.glow());
        double[] hs = {TIP, FULL, GUARD};
        double[] ws = {0.02, BW, BW};
        double[] ds = {0.01, BD, BD};
        for (int s = 0; s < 2; s++) {
            double h0 = hs[s], h1 = hs[s + 1], w0 = ws[s], w1 = ws[s + 1], d0 = ds[s], d1 = ds[s + 1];
            float a0 = (s == 0 ? 0.55F : 0.2F) * al * flick, a1 = 0.16F * al * flick;
            int c0 = gold(a0), c1 = gold(a1);
            // four faces
            double[][] cs = {{1, 1}, {-1, 1}, {-1, -1}, {1, -1}};
            for (int f = 0; f < 4; f++) {
                double[] p = cs[f], q = cs[(f + 1) % 4];
                Draw.quad(g, ps, cam, bp(c, p[0] * w0, p[1] * d0, h0, sway), bp(c, q[0] * w0, q[1] * d0, h0, sway), bp(c, q[0] * w1, q[1] * d1, h1, sway),
                        bp(c, p[0] * w1, p[1] * d1, h1, sway), c0, c0, c1, c1);
            }
            // the edges
            for (double[] p : cs) line(g, ps, cam, bp(c, p[0] * w0, p[1] * d0, h0, sway), bp(c, p[0] * w1, p[1] * d1, h1, sway), 0.07 + 0.05 * strain, gold(0.95F * al * flick), gold(0.8F * al * flick));
        }
        // the fuller, and a pulse of light climbing it
        line(g, ps, cam, bp(c, 0, BD + 0.02, TIP + 1.2, sway), bp(c, 0, BD + 0.02, GUARD - 0.4, sway), 0.12, pale(0.7F * al), pale(0.7F * al));
        double pulse = TIP + 1.2 + ((T * (0.2 + 0.5 * strain)) % 14);
        line(g, ps, cam, bp(c, 0, BD + 0.03, pulse, sway), bp(c, 0, BD + 0.03, Math.min(GUARD - 0.4, pulse + 2.4), sway), 0.3, pale(0.95F * al), pale(0.0F));
        // the guard, grip and pommel
        box(g, ps, cam, c, 3.5, 0.5, GUARD, GUARD + 0.8, sway, gold(0.55F * al * flick));
        box(g, ps, cam, c, 0.24, 0.24, GUARD + 0.8, GUARD + 3.0, sway, gold(0.5F * al * flick));
        box(g, ps, cam, c, 0.6, 0.6, GUARD + 3.0, TOP, sway, gold(0.6F * al * flick));
        // the cracks, as it strains
        RandomSource r = RandomSource.create(4242);
        for (int i = 0; i < 9; i++) {
            double x = (r.nextDouble() - 0.5) * 1.5, h = 8 + r.nextDouble() * 9;
            double pr = prog(T, b.crack + i * 4, b.crack + i * 4 + 26);
            int segs = 7;
            Vec3 prev = bp(c, x, BD + 0.04, h, sway);
            for (int k = 1; k <= segs; k++) {
                x += (r.nextDouble() - 0.5) * 0.55;
                h += (i % 2 == 0 ? 1 : -1) * (0.5 + r.nextDouble() * 0.7);
                x = Mth.clamp(x, -BW + 0.1, BW - 0.1);
                Vec3 now = bp(c, x, BD + 0.04, h, sway);
                if (k <= pr * segs) line(g, ps, cam, prev, now, 0.07 + 0.08 * pr, pale(al), pale(al));
                prev = now;
            }
        }
        // the chains: gold light from the blade down to its shoulders and hands, humming
        float chain = (float) prog(T, b.face - 30, b.face + 20) * al;
        if (chain > 0.01F) {
            Perf pf = perf(c, T);
            double[][] hold = {{0.95, 2.45}, {-0.95, 2.45}, {1.7, 1.45}, {-1.7, 1.45}};
            for (double[] hd : hold) {
                Vec3 from = bp(c, hd[0] * 0.2, 0, 9.5, sway), to = pf.pos.add(c.right.scale(hd[0])).add(0, hd[1], 0);
                Vec3 prev = from;
                for (int k = 1; k <= 14; k++) {
                    double f = k / 14.0;
                    Vec3 p = from.lerp(to, f).add(c.right.scale(Math.sin(f * 9 + T * 0.6) * 0.07 * (1 + strain * 3)));
                    line(g, ps, cam, prev, p, 0.07, gold(0.8F * chain), gold(0.8F * chain));
                    prev = p;
                }
            }
        }
        buffers.endBatch(CineRenderTypes.glow());
        // the rings of glyphs turning round its hilt
        VertexConsumer rg = buffers.getBuffer(CineRenderTypes.glow());
        double[][] rings = {{14.3, 3.6, 1}, {16.9, 2.9, -1}, {21.4, 2.3, 1}, {24.6, 1.6, -1}};
        for (double[] ring : rings) {
            Vec3 ctr = new Vec3(c.anchor.x, c.anchor.y + ring[0] + 0.0, c.anchor.z).add(c.right.scale(sway));
            ctr = new Vec3(ctr.x, floorY + ring[0], ctr.z);
            double spin = T * 0.02 * ring[2] * (1 + 2 * strain);
            for (int i = 0; i < 64; i++) {
                if ((i / 4) % 2 == 1) continue;
                double a0 = Math.PI * 2 * i / 64 + spin, a1 = Math.PI * 2 * (i + 1) / 64 + spin;
                Draw.strip(rg, ps, cam, ctr.add(Math.cos(a0) * ring[1], 0, Math.sin(a0) * ring[1]), ctr.add(Math.cos(a1) * ring[1], 0, Math.sin(a1) * ring[1]), 0.12,
                        gold(0.8F * al * flick), gold(0F));
            }
        }
        buffers.endBatch(CineRenderTypes.glow());
        // the inscription down its flat: the alt alphabet, a glyph every block
        Font font = Minecraft.getInstance().font;
        for (int i = 0; i < 9; i++) {
            double h = TIP + 3.2 + i * 1.35;
            float on = (float) prog(T, 26 + i * 3, 40 + i * 3) * al;
            if (on < 0.02F) continue;
            Vec3 p = bp(c, 0, BD + 0.06, h, sway);
            MutableComponent glyph = Component.literal(String.valueOf((char) ('a' + (i * 5 + 11) % 26))).withStyle(GLYPHS);
            ps.pushPose();
            ps.translate(p.x - cam.x, p.y - cam.y, p.z - cam.z);
            ps.mulPose(Axis.YP.rotationDegrees(-c.yaw));
            ps.scale(0.17F, -0.17F, 0.17F);
            ps.translate(-font.width(glyph) / 2F, -4F, 0);
            int a = Mth.clamp((int) (255 * on * flick), 4, 255);
            font.drawInBatch(glyph, 0, 0, (a << 24) | 0xFFF4D6, false, ps.last().pose(), buffers, Font.DisplayMode.NORMAL, 0, LightTexture.FULL_BRIGHT);
            buffers.endBatch();
            ps.popPose();
        }
        // light at its point, on the Knight's head
        var gt = CineRenderTypes.additive(GLOW);
        VertexConsumer gv = buffers.getBuffer(gt);
        Draw.billboard(gv, ps, cam, bp(c, 0, 0, TIP + 0.1, sway), (float) (0.9 + 1.4 * strain), 0F, Draw.argb(0.55F * al * flick, 1F, 0.9F, 0.65F));
        Draw.billboard(gv, ps, cam, bp(c, 0, 0, 12, sway), 7F, 0F, Draw.argb(0.09F * al + 0.12F * strain, 1F, 0.85F, 0.5F));
        buffers.endBatch(gt);
    }

    private void box(VertexConsumer g, PoseStack ps, Vec3 cam, SceneCtx c, double hw, double hd, double h0, double h1, double sway, int col) {
        double[][] cs = {{1, 1}, {-1, 1}, {-1, -1}, {1, -1}};
        int top = Draw.scale(col, 1.6F);
        for (int f = 0; f < 4; f++) {
            double[] p = cs[f], q = cs[(f + 1) % 4];
            Draw.quad(g, ps, cam, bp(c, p[0] * hw, p[1] * hd, h0, sway), bp(c, q[0] * hw, q[1] * hd, h0, sway), bp(c, q[0] * hw, q[1] * hd, h1, sway), bp(c, p[0] * hw, p[1] * hd, h1, sway),
                    col, col, top, top);
        }
        Draw.quad(g, ps, cam, bp(c, hw, hd, h1, sway), bp(c, -hw, hd, h1, sway), bp(c, -hw, -hd, h1, sway), bp(c, hw, -hd, h1, sway), top, top, top, top);
    }

    // ---- the shards

    private void drawShards(SceneCtx c, PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, float T) {
        float age = T - b.snap;
        if (age > 140) return;
        VertexConsumer g = buffers.getBuffer(CineRenderTypes.glow());
        RandomSource r = RandomSource.create(9001);
        for (int i = 0; i < 170; i++) {
            double h = TIP + r.nextDouble() * (TOP - TIP);
            double x0 = (r.nextDouble() - 0.5) * (h < FULL ? 0.5 : 2.2), z0 = (r.nextDouble() - 0.5) * 0.5;
            double ang = r.nextDouble() * Math.PI * 2, out = 0.03 + r.nextDouble() * 0.2 * (h < GUARD ? 1 : 1.6), vy = (r.nextDouble() - 0.35) * 0.35;
            double size = 0.1 + r.nextDouble() * (h < GUARD ? 0.35 : 0.5);
            double grav = -0.05 - r.nextDouble() * 0.02;
            Vec3 p0 = P(c, z0, x0, h);
            // the landing: solve y(t) = floor
            double y0 = p0.y - floorY;
            double tl = (-vy - Math.sqrt(vy * vy - 2 * grav * y0)) / grav;
            double tt = Math.min(age, Math.max(0, tl));
            Vec3 p = new Vec3(p0.x + Math.cos(ang) * out * tt, Math.max(floorY + 0.06, p0.y + vy * tt + 0.5 * grav * tt * tt), p0.z + Math.sin(ang) * out * tt);
            float fade = 1F - (float) prog(age, 50 + r.nextInt(40), 130);
            if (fade <= 0.01F) continue;
            float flash = age < 6 ? 1.6F : 1F;
            // a tumbling sliver
            double spin = age * (0.1 + r.nextDouble() * 0.25) * (r.nextBoolean() ? 1 : -1);
            Vec3 ax = new Vec3(Math.cos(spin + i), Math.sin(spin * 0.7 + i), Math.sin(spin + i * 2)).normalize().scale(size);
            Vec3 ay = ax.cross(new Vec3(0.3, 1, 0.2)).normalize().scale(size * 0.45);
            int col = gold(0.85F * fade * flash);
            int hot = pale(Math.min(1F, 1F * fade * flash));
            Draw.quad(g, ps, cam, p.add(ax), p.add(ay), p.subtract(ax), p.subtract(ay), hot, col, col, col);
        }
        buffers.endBatch(CineRenderTypes.glow());
    }

    private void drawBreakFx(SceneCtx c, PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, float T) {
        float age = T - b.snap;
        Vec3 ctr = new Vec3(c.anchor.x, floorY + 0.06, c.anchor.z);
        VertexConsumer g = buffers.getBuffer(CineRenderTypes.glow());
        // the flash of the break: a column of white where the blade was
        float col = 1F - (float) prog(age, 0, 14);
        if (col > 0.01F) {
            for (int s = 0; s < 3; s++) {
                double h = 26 - s * 4;
                Vec3 a = new Vec3(ctr.x, floorY, ctr.z), z = new Vec3(ctr.x, floorY + h, ctr.z);
                line(g, ps, cam, a, z, 0.7 - 0.2 * s + 1.2 * (1 - col), pale(0.4F * col), pale(0.0F));
            }
        }
        // waves out along the floor
        for (int w = 0; w < 4; w++) {
            float k = age - w * 7;
            if (k < 0 || k > 48) continue;
            double r = 1.5 + k * 0.62;
            float a = 1F - k / 48F;
            Draw.ring(g, ps, cam, ctr, r, r + 0.9 + k * 0.03, 80, Draw.argb(0F, 1F, 0.3F, 0.3F), Draw.argb(0.7F * a, 1F, 0.85F, 0.8F));
            Draw.ring(g, ps, cam, ctr, r + 0.9 + k * 0.03, r + 1.2 + k * 0.03, 80, Draw.argb(0.7F * a, 1F, 0.85F, 0.8F), Draw.argb(0F, 1F, 0.3F, 0.3F));
        }
        // cracks across the floor from where it stood
        RandomSource r = RandomSource.create(515);
        float crack = (float) prog(age, 0, 26);
        float fade = 1F - (float) prog(age, 50, 130);
        if (fade > 0.01F) {
            for (int i = 0; i < 16; i++) {
                double a = Math.PI * 2 * i / 16 + r.nextDouble() * 0.3, len = (4 + r.nextDouble() * 9) * crack;
                Vec3 prev = ctr;
                int segs = 9;
                for (int k = 1; k <= segs; k++) {
                    double f = k / (double) segs;
                    double aa = a + (r.nextDouble() - 0.5) * 0.35;
                    Vec3 now = ctr.add(Math.cos(aa) * len * f, 0, Math.sin(aa) * len * f);
                    Draw.strip(g, ps, cam, prev, now, 0.2 * (1 - f * 0.6), Draw.argb(0.95F * fade, 1F, 0.45F + 0.5F * (1 - (float) f), 0.4F), Draw.argb(0F, 1F, 0.1F, 0.1F));
                    prev = now;
                }
            }
        }
        buffers.endBatch(CineRenderTypes.glow());
    }

    // ---- the Knight

    private void drawActor(SceneCtx c, PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, float partial, Perf pf) {
        if (actor == null || !pf.show) return;
        Entity e = actor;
        e.setPos(pf.pos.x, pf.pos.y, pf.pos.z);
        e.xo = pf.pos.x;
        e.yo = pf.pos.y;
        e.zo = pf.pos.z;
        e.xOld = pf.pos.x;
        e.yOld = pf.pos.y;
        e.zOld = pf.pos.z;
        e.setYRot(pf.yaw);
        e.yRotO = pf.yaw;
        actor.yBodyRot = pf.yaw;
        actor.yBodyRotO = pf.yaw;
        actor.yHeadRot = pf.yaw;
        actor.yHeadRotO = pf.yaw;
        e.setXRot(0);
        e.xRotO = 0;
        // afterimages: where it was a moment ago, as soft light, the faster it moves the more of them
        for (int k = 1; k <= 5; k++) {
            Perf past = perf(c, c.time(partial) - k * 1.4);
            double d = past.pos.distanceTo(pf.pos);
            if (d < 0.35 || System.getProperty("groidcine.noghost") != null) continue;
            float al = (float) Math.min(1, d / 2.5) * 0.03F * (1F - k / 6F);
            Ghost.draw(e, past.pos, past.yaw, 1F, Draw.argb(al, 1F, 0.95F, 0.95F), ps, buffers, cam, partial, null);
        }
        buffers.endBatch();
        if (System.getProperty("groidcine.debug") != null && (int) c.time(partial) % 4 == 0 && partial < 0.2F && c.t() >= b.blink0 && c.t() < b.blink0 + 30) {
            GroidCinematics.LOG.info("[cine] roaring t{} actor {} cam {} dist {}", c.t(), pf.pos, cam, pf.pos.distanceTo(cam));
        }
        var disp = Minecraft.getInstance().getEntityRenderDispatcher();
        ps.pushPose();
        ps.translate(pf.pos.x - cam.x, pf.pos.y - cam.y, pf.pos.z - cam.z);
        // tilted about its middle, in its own frame (lean, roll), and squashed
        ps.translate(0, 1.5, 0);
        ps.mulPose(Axis.YP.rotationDegrees(-pf.yaw));
        ps.mulPose(Axis.XP.rotationDegrees(pf.pitch));
        ps.mulPose(Axis.ZP.rotationDegrees(pf.roll));
        ps.mulPose(Axis.YP.rotationDegrees(pf.yaw));
        ps.scale(2F - pf.squash, pf.squash, 2F - pf.squash);
        ps.translate(0, -1.5, 0);
        try {
            disp.getRenderer(e).render(e, pf.yaw, partial, ps, buffers, LightTexture.FULL_BRIGHT);
        } catch (Throwable ex) {
            GroidCinematics.LOG.error("[cine] roaring actor failed to draw", ex);
        }
        ps.popPose();
        buffers.endBatch();
    }

    /** Its power: a red glow behind it from the break, and its eyes. */
    private void drawPower(SceneCtx c, PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, float T, Perf pf) {
        float k = (float) (prog(T, b.bow + 10, b.snap) * 0.5 + prog(T, b.snap, b.snap + 10) * 0.5) * (1F - (float) prog(T, b.draw, b.free));
        float kk = (float) (prog(T, b.lift, b.fall) * (1 - prog(T, b.fall, b.fall + 6)));
        k = Math.max(k, kk);
        if (k <= 0.01F) return;
        var gt = CineRenderTypes.additive(GLOW);
        VertexConsumer gv = buffers.getBuffer(gt);
        float pulse = 0.8F + 0.2F * Mth.sin(T * 0.7F);
        Draw.billboard(gv, ps, cam, pf.chest(), (float) (2.2 + 3.4 * k), T * 0.01F, Draw.argb(0.22F * k * pulse, 0.9F, 0.1F, 0.18F));
        Draw.billboard(gv, ps, cam, pf.head().add(c.front.scale(0.35)), 0.5F + 0.5F * k, 0F, Draw.argb(0.6F * k, 1F, 0.35F, 0.4F));
        buffers.endBatch(gt);
    }

    // ---- free: blinks, the rise, the cut

    private void drawFree(SceneCtx c, PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, float T, Perf pf) {
        if (T < b.blink0) return;
        VertexConsumer g = buffers.getBuffer(CineRenderTypes.glow());
        Vec3 floor = new Vec3(c.anchor.x, floorY + 0.05, c.anchor.z);
        for (int i = 0; i < b.blinks - 1; i++) {
            float age = T - (b.blink0 + i * b.blinkLen);
            if (age < 0 || age > 18) continue;
            Vec3 p = perf(c, b.blink0 + i * b.blinkLen + 1).pos;
            float a = 1F - age / 18F;
            // where it landed: a ring, and a long white cut through the air at its middle
            Draw.ring(g, ps, cam, new Vec3(p.x, floorY + 0.06, p.z), 0.3 + age * 0.35, 0.5 + age * 0.4, 40, Draw.argb(0.8F * a, 1F, 0.3F, 0.3F), Draw.argb(0F, 1F, 0.1F, 0.1F));
            double ang = Math.toRadians(25 + 61 * i);
            Vec3 dir = c.right.scale(Math.cos(ang)).add(0, Math.sin(ang), 0).add(c.front.scale(0.3 * Math.cos(i)));
            Vec3 mid = p.add(0, 1.7, 0);
            double len = 5.5 * Math.min(1, age / 3 + 0.2);
            line(g, ps, cam, mid.subtract(dir.scale(len)), mid.add(dir.scale(len)), 0.18 * a, Draw.argb(0F, 1F, 1F, 1F), Draw.argb(0.95F * a, 1F, 1F, 1F));
            line(g, ps, cam, mid.subtract(dir.scale(len)), mid.add(dir.scale(len)), 0.55 * a, Draw.argb(0F, 1F, 0.2F, 0.3F), Draw.argb(0.5F * a, 1F, 0.2F, 0.3F));
        }
        // the rise: a ring of red gathering on the floor
        if (T >= b.lift && T < b.fall + 4) {
            float k = (float) prog(T, b.lift, b.fall);
            for (int w = 0; w < 3; w++) {
                double r = 7 - 6 * ((k * 2 + w / 3.0) % 1.0);
                Draw.ring(g, ps, cam, floor, r, r + 0.35, 64, Draw.argb(0.7F * k, 1F, 0.2F, 0.25F), Draw.argb(0.0F, 1F, 0.2F, 0.25F));
            }
        }
        // the cut: from where it fell, straight out across the floor towards whoever came, and a standing line of white at its head
        if (T >= b.fall) {
            float age = T - b.fall;
            double reach = 3 + age * 2.6;
            if (reach < 32) {
                float a = 1F - (float) prog(age, 6, 34);
                Vec3 a0 = floor, a1 = floor.add(c.front.scale(reach));
                Draw.strip(g, ps, cam, a0, a1, 0.7 * a, Draw.argb(0.95F * a, 1F, 1F, 1F), Draw.argb(0F, 1F, 0.2F, 0.3F));
                Draw.strip(g, ps, cam, a0, a1, 2.2 * a, Draw.argb(0.5F * a, 1F, 0.25F, 0.3F), Draw.argb(0F, 1F, 0.1F, 0.1F));
                line(g, ps, cam, a1, a1.add(0, 7 * a, 0), 0.3, Draw.argb(0.9F * a, 1F, 1F, 1F), Draw.argb(0F, 1F, 0.3F, 0.3F));
                // across it, like a gate: the sky is cut open at the head of the wave
                line(g, ps, cam, a1.add(c.right.scale(-5 * a)).add(0, 3.5, 0), a1.add(c.right.scale(5 * a)).add(0, 3.5, 0), 0.12, Draw.argb(0F, 1F, 1F, 1F), Draw.argb(0.8F * a, 1F, 1F, 1F));
            }
        }
        buffers.endBatch(CineRenderTypes.glow());
    }

    // ------------------------------------------------------------------ the dark

    @Override
    public @Nullable Fog fog(SceneCtx c, float partial) {
        float T = c.time(partial);
        float k = Mth.clamp(T / 30F, 0F, 1F) * (T < b.snap ? 0.85F : 0.65F);
        float far = 30F + 14F * (float) prog(T, b.crane, b.face) + 60F * (float) prog(T, b.snap, b.turn);
        return new Fog(k, far, 0.01F, 0.008F, 0.015F);
    }

    @Override
    public void end(SceneCtx c) {
        CineFx.tint(DARK, 0F);
        CineFx.vignette(0F);
        if (actor != null) {
            actor.animationprocedure = "empty";
            actor.setTexture("roaring_knight");
        }
    }
}
