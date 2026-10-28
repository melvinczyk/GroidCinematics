package com.groid.cinematics.compat.ydtwo.twisted.client;

import com.groid.cine.fx.CineRenderTypes;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.yd2.entity.boss.TwistedWardenEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.Random;

/**
 * The Twisted Warden's own sonic boom (Yazz's Dungeons: The Sequel, {@code TwistedWardenSonicBoomVisuals}), the blast of it, copied so it can
 * go down any line at any size: the squares thrown off the mouth, the two glowing lines along the floor, the rings racing out. Its numbers
 * and colours are the mod's own, every length multiplied by {@code scale}; the mod's version stays tied to the warden's own boom (the windup
 * is not copied: ours is {@code TwistedFx.CHARGE}).
 */
final class TwistedBoomFx {
    private static final Vec3 UP = new Vec3(0, 1, 0);
    private static final int FRONT = rgb(200, 255, 255), MID = rgb(116, 240, 250), REAR = rgb(32, 153, 184), EDGE = rgb(141, 244, 250), GROUND = rgb(74, 247, 253);
    private static final float[] FULL_RING_SPAWNS = {
            (TwistedWardenEntity.SONIC_BOOM_RING_0_START_TICK - TwistedWardenEntity.SONIC_BOOM_BLAST_START_TICK) / 20F,
            (TwistedWardenEntity.SONIC_BOOM_RING_1_START_TICK - TwistedWardenEntity.SONIC_BOOM_BLAST_START_TICK) / 20F,
            (TwistedWardenEntity.SONIC_BOOM_RING_2_START_TICK - TwistedWardenEntity.SONIC_BOOM_BLAST_START_TICK) / 20F};
    private static final float BLAST_DURATION = (TwistedWardenEntity.SONIC_BOOM_BLAST_END_TICK - TwistedWardenEntity.SONIC_BOOM_BLAST_START_TICK) / 20F,
            RING_TRAVEL = TwistedWardenEntity.SONIC_BOOM_RING_TRAVEL_TICKS / 20F;

    private record Square(float delay, float life, double depth, double jitterX, double jitterY, double distance, float size, int color, double fwd, double side, double vert) {}

    private TwistedBoomFx() {}

    /** How many ticks the blast lasts: a beam sent for less is cut short. */
    static int lifeTicks() {
        return TwistedWardenEntity.SONIC_BOOM_BLAST_END_TICK - TwistedWardenEntity.SONIC_BOOM_BLAST_START_TICK;
    }

    private static final java.util.Map<Long, Square[]> SQUARES = new java.util.HashMap<>();

    private static Square[] squares(long seed) {
        if (SQUARES.size() > 32) SQUARES.clear();
        return SQUARES.computeIfAbsent(seed, TwistedBoomFx::make);
    }

    private static Square[] make(long seed) {
        Random r = new Random(seed);
        Square[] out = new Square[260];
        for (int i = 0; i < 130; i++) {
            float delay = r.nextFloat() * 0.11F, life = 0.28F + r.nextFloat() * 0.32F;
            r.nextDouble();  // the mod's seam position, which only places the square along the mouth's width
            double depth = -0.14 + r.nextDouble() * 0.22, jx = r.nextDouble() * 0.16, jy = (r.nextDouble() - 0.5) * 0.18, dist = 2.5 + r.nextDouble() * 7.5;
            float size = 0.105F * (1F + r.nextFloat() * 1.25F);
            int col = blue(r);
            double fwd = 0.82 + r.nextDouble() * 0.68, side = 0.1 + r.nextDouble() * 0.95, vert = (r.nextDouble() - 0.5) * 0.95;
            out[i * 2] = new Square(delay, life, depth, jx, jy, dist, size, col, fwd, side, vert);
            out[i * 2 + 1] = new Square(delay, life, depth, -jx, jy, dist, size, col, fwd, -side, vert);
        }
        return out;
    }

    /** The blast from {@code from} to {@code to}, {@code ageTicks} into it, every length {@code scale} times the mod's. */
    static void draw(PoseStack pose, MultiBufferSource.BufferSource buf, Vec3 cam, Vec3 from, Vec3 to, float ageTicks, float scale, long seed) {
        ClientLevel level = Minecraft.getInstance().level;
        Vec3 line = to.subtract(from);
        double len = line.length();
        if (level == null || len < 0.5) return;
        float age = ageTicks / 20F;
        Vec3 fwd = line.scale(1 / len);
        Vec3 left = fwd.cross(UP);
        left = left.lengthSqr() < 1e-8 ? new Vec3(1, 0, 0) : left.normalize();
        Vec3 up = left.cross(fwd).normalize();
        if (up.dot(UP) < 0) up = up.scale(-1);
        Vec3 flat = new Vec3(fwd.x, 0, fwd.z);
        flat = flat.lengthSqr() < 1e-8 ? new Vec3(0, 0, 1) : flat.normalize();
        Vec3 flatLeft = UP.cross(flat);
        flatLeft = flatLeft.lengthSqr() < 1e-8 ? new Vec3(1, 0, 0) : flatLeft.normalize();
        VertexConsumer vc = buf.getBuffer(CineRenderTypes.glow());
        Matrix4f m = pose.last().pose();
        squares(seed, age, from, fwd, left, up, cam, vc, m, scale);
        groundLines(level, age, from, flat, flatLeft, cam, vc, m, scale, (float) len);
        rings(level, age, from, fwd, left, up, cam, vc, m, scale, (float) len);
        buf.endBatch(CineRenderTypes.glow());
    }

    private static void squares(long seed, float age, Vec3 origin, Vec3 fwd, Vec3 left, Vec3 up, Vec3 cam, VertexConsumer vc, Matrix4f m, float s) {
        if (age < 0 || age > 0.62F) return;
        for (Square q : squares(seed)) {
            float p = clamp01((age - q.delay) / q.life);
            if (p <= 0 || p >= 1) continue;
            Vec3 start = origin.add(fwd.scale(q.depth * s)).add(left.scale(q.jitterX * s)).add(up.scale(q.jitterY * s));
            Vec3 dir = fwd.scale(q.fwd).add(left.scale(q.side)).add(up.scale(q.vert));
            dir = dir.lengthSqr() < 1e-8 ? fwd : dir.normalize();
            Vec3 at = start.add(dir.scale(q.distance * s * easeOut(p)));
            billboard(vc, m, cam, at, q.size * s, alpha(q.color, clamp01((1F - p) / 0.42F)));
        }
    }

    private static void groundLines(ClientLevel level, float age, Vec3 mouth, Vec3 fwd, Vec3 left, Vec3 cam, VertexConsumer vc, Matrix4f m, float s, float len) {
        if (age < 0 || age > BLAST_DURATION) return;
        float p = clamp01(age / BLAST_DURATION), end = len * p, start = p > 0.72F ? len * clamp01((p - 0.72F) / 0.28F) : 0F;
        for (double sign = -1; sign <= 1; sign += 2) {
            float step = 0.55F * s, width = 1.4F * s;
            for (float d = start; d < end; d += step) {
                float next = Math.min(end, d + step);
                Vec3 a = ground(level, mouth.add(fwd.scale(d)).add(left.scale(sign * 3.5 * s))), b = ground(level, mouth.add(fwd.scale(next)).add(left.scale(sign * 3.5 * s)));
                Vec3 out = left.scale(sign * width * 0.5);
                int outer = alpha(GROUND, 0.9F), inner = alpha(GROUND, 0.06F);
                vertex(vc, m, a.add(out).subtract(cam), outer);
                vertex(vc, m, a.subtract(out).subtract(cam), inner);
                vertex(vc, m, b.subtract(out).subtract(cam), inner);
                vertex(vc, m, b.add(out).subtract(cam), outer);
            }
        }
    }

    private static void rings(ClientLevel level, float age, Vec3 mouth, Vec3 fwd, Vec3 left, Vec3 up, Vec3 cam, VertexConsumer vc, Matrix4f m, float s, float len) {
        for (int i = 0; i < 6; i++) {
            float p = clamp01((age - i * 0.058333334F) / 0.35F);
            if (p <= 0 || p >= 1) continue;
            float dist = Mth.lerp(easeOut(p), 0.25F, 7.5F) * s, a = clamp01((1F - p) / 0.35F), outer = 3.1F * s;
            float inner = Mth.lerp(Math.max(0.16F, 1F - smoother(p)), outer - 0.08F * s, 2.38F * s);
            ring(vc, m, cam, lift(level, mouth.add(fwd.scale(dist)), left, up, outer), left, up, inner, outer, a);
        }
        for (float spawn : FULL_RING_SPAWNS) {
            if (age < spawn) continue;
            float p = clamp01((age - spawn) / RING_TRAVEL);
            if (p >= 1) continue;
            float a = clamp01(p / 0.08F) * clamp01((1F - p) / 0.28F), dist = Mth.lerp(easeOut(p), 0.25F, len);
            ring(vc, m, cam, lift(level, mouth.add(fwd.scale(dist)), left, up, 3.5F * s), left, up, 2.1F * s, 3.5F * s, a);
        }
    }

    private static Vec3 lift(ClientLevel level, Vec3 c, Vec3 left, Vec3 up, float r) {
        double need = 0;
        for (int i = 0; i < 32; i++) {
            double ang = i / 32.0 * Math.PI * 2;
            Vec3 p = c.add(left.scale(Math.cos(ang) * r)).add(up.scale(Math.sin(ang) * r));
            double g = top(level, p);
            if (!Double.isNaN(g)) need = Math.max(need, g + 0.14F - p.y);
        }
        return need > 0 ? c.add(0, need, 0) : c;
    }

    private static void ring(VertexConsumer vc, Matrix4f m, Vec3 cam, Vec3 c, Vec3 left, Vec3 up, float in, float out, float alpha) {
        if (alpha <= 0.01F || out <= in) return;
        int oc = alpha(EDGE, alpha), ic = alpha(MID, alpha * 0.46F);
        for (int i = 0; i < 128; i++) {
            double a0 = i / 128.0 * Math.PI * 2, a1 = (i + 1) / 128.0 * Math.PI * 2;
            Vec3 r0 = left.scale(Math.cos(a0)).add(up.scale(Math.sin(a0))), r1 = left.scale(Math.cos(a1)).add(up.scale(Math.sin(a1)));
            Vec3 oa = c.add(r0.scale(out)).subtract(cam), ia = c.add(r0.scale(in)).subtract(cam), ib = c.add(r1.scale(in)).subtract(cam), ob = c.add(r1.scale(out)).subtract(cam);
            vertex(vc, m, oa, oc);
            vertex(vc, m, ia, ic);
            vertex(vc, m, ib, ic);
            vertex(vc, m, ob, oc);
            vertex(vc, m, ob, oc);
            vertex(vc, m, ib, ic);
            vertex(vc, m, ia, ic);
            vertex(vc, m, oa, oc);
        }
    }

    private static void billboard(VertexConsumer vc, Matrix4f m, Vec3 cam, Vec3 at, float size, int col) {
        var rot = Minecraft.getInstance().gameRenderer.getMainCamera().rotation();
        Vector3f r = new Vector3f(1, 0, 0).rotate(rot).mul(size * 0.5F), u = new Vector3f(0, 1, 0).rotate(rot).mul(size * 0.5F);
        Vec3 p = at.subtract(cam);
        float x = (float) p.x, y = (float) p.y, z = (float) p.z;
        vertex(vc, m, x - r.x - u.x, y - r.y - u.y, z - r.z - u.z, col);
        vertex(vc, m, x + r.x - u.x, y + r.y - u.y, z + r.z - u.z, col);
        vertex(vc, m, x + r.x + u.x, y + r.y + u.y, z + r.z + u.z, col);
        vertex(vc, m, x - r.x + u.x, y - r.y + u.y, z - r.z + u.z, col);
    }

    private static Vec3 ground(ClientLevel level, Vec3 p) {
        double g = top(level, p);
        return Double.isNaN(g) ? new Vec3(p.x, p.y - 1, p.z) : new Vec3(p.x, g + 0.025, p.z);
    }

    private static double top(ClientLevel level, Vec3 p) {
        int min = Math.max(level.getMinBuildHeight(), Mth.floor(p.y - 16));
        BlockPos.MutableBlockPos probe = new BlockPos(Mth.floor(p.x), Mth.floor(p.y + 1.5), Mth.floor(p.z)).mutable();
        while (probe.getY() >= min) {
            BlockState state = level.getBlockState(probe);
            VoxelShape shape = state.getCollisionShape(level, probe);
            if (!shape.isEmpty()) return probe.getY() + shape.max(Direction.Axis.Y);
            probe.move(Direction.DOWN);
        }
        return Double.NaN;
    }

    private static void vertex(VertexConsumer vc, Matrix4f m, Vec3 p, int col) {
        vertex(vc, m, (float) p.x, (float) p.y, (float) p.z, col);
    }

    private static void vertex(VertexConsumer vc, Matrix4f m, float x, float y, float z, int col) {
        vc.vertex(m, x, y, z).color(col >>> 16 & 255, col >>> 8 & 255, col & 255, col >>> 24 & 255).endVertex();
    }

    private static int blue(Random r) {
        return switch (r.nextInt(4)) {
            case 0 -> FRONT;
            case 1 -> MID;
            case 2 -> EDGE;
            default -> REAR;
        };
    }

    private static int rgb(int r, int g, int b) {
        return 0xFF000000 | r << 16 | g << 8 | b;
    }

    private static int alpha(int col, float a) {
        return Mth.clamp((int) (a * 255F), 0, 255) << 24 | col & 0xFFFFFF;
    }

    private static float clamp01(float v) {
        return Mth.clamp(v, 0F, 1F);
    }

    private static float easeOut(float v) {
        float i = 1F - clamp01(v);
        return 1F - i * i * i;
    }

    private static float smoother(float v) {
        float p = clamp01(v);
        return p * p * p * (p * (p * 6F - 15F) + 10F);
    }
}
