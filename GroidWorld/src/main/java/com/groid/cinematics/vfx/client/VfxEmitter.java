package com.groid.cinematics.vfx.client;

import com.groid.cinematics.vfx.VfxDef;
import com.groid.cinematics.vfx.VfxDef.Layer;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;

/**
 * GROID: the particles of one sprite layer of one playing effect. Positions are relative to where the effect began ({@link VfxInstance#bx}: floats
 * stay exact far from the world's centre), or to its moving origin for a {@code local} layer. Structure of arrays in one {@code float[]} (no object per particle, nothing
 * allocated after the first tick): position, last tick's position (frames draw between the two), velocity, age, life, size, rotation, a random
 * number fixed at birth (where the particle sits in a range curve) and its frame. A dead particle is overwritten by the last live one.
 */
final class VfxEmitter {
    static final int X = 0, Y = 1, Z = 2, PX = 3, PY = 4, PZ = 5, VX = 6, VY = 7, VZ = 8, AGE = 9, LIFE = 10, SIZE = 11, ROT = 12, PROT = 13,
            SPIN = 14, RND = 15, FRAME = 16, HIT = 17, HEAD = 18, STRIDE = 19;

    final Layer layer;
    final int index;
    final float[] p;
    /** Trail points (x, y, z) per particle, a ring of {@code layer.trail}; null without a trail. */
    final float[] trail;
    int count;
    private float acc;
    private final BlockPos.MutableBlockPos probe = new BlockPos.MutableBlockPos();

    VfxEmitter(Layer layer, int index) {
        this.layer = layer;
        this.index = index;
        this.p = new float[Math.max(1, layer.max) * STRIDE];
        this.trail = layer.trail > 0 ? new float[Math.max(1, layer.max) * layer.trail * 3] : null;
    }

    /** One tick: births from bursts and rate while the layer runs, then every particle moved, aged and killed. */
    void tick(VfxInstance in, int t, float lod) {
        if (!layer.spawned && !in.stopped && t >= 0 && t < layer.dur) {
            for (int k = 0; k < layer.burstAt.length; k++)
                if (layer.burstAt[k] == t) {
                    int n = Math.max(1, Math.round(layer.burstN[k] * lod));
                    for (int j = 0; j < n; j++) spawn(in, Float.NaN, 0, 0, 0, 0, 0);
                }
            if (layer.rate > 0) {
                acc += layer.rate * lod;
                while (acc >= 1) {
                    acc -= 1;
                    spawn(in, Float.NaN, 0, 0, 0, 0, 0);
                }
            }
        }
        if (count == 0) return;
        float s = in.scale;
        float g = layer.gravity * s, drag = layer.drag, swirl = layer.swirl, pull = layer.pull, noise = layer.noise * s;
        ClientLevel level = in.level;
        for (int i = 0; i < count; ) {
            int o = i * STRIDE;
            p[o + AGE] += 1;
            if (p[o + AGE] >= p[o + LIFE]) {
                if (layer.subDeathIdx >= 0) in.sub(layer.subDeathIdx, layer.subCount, this, o);
                kill(i);
                continue;
            }
            p[o + PX] = p[o + X];
            p[o + PY] = p[o + Y];
            p[o + PZ] = p[o + Z];
            p[o + PROT] = p[o + ROT];
            p[o + ROT] += p[o + SPIN];
            if (p[o + HIT] == 0) {
                float vx = p[o + VX], vy = p[o + VY] - g, vz = p[o + VZ];
                if (swirl != 0 || pull != 0) {
                    // round / toward the effect's origin (particles of a local layer hold their place relative to it)
                    float rx = layer.local ? p[o + X] : p[o + X] - in.cx, rz = layer.local ? p[o + Z] : p[o + Z] - in.cz;
                    float ry = layer.local ? p[o + Y] : p[o + Y] - in.cy;
                    float d = Mth.sqrt(rx * rx + rz * rz) + 1e-4F;
                    vx += (-rz / d) * swirl * s - rx / d * pull * s;
                    vz += (rx / d) * swirl * s - rz / d * pull * s;
                    vy -= ry * pull * 0.15F;
                }
                if (noise != 0) {
                    vx += (in.rand() - 0.5F) * noise;
                    vy += (in.rand() - 0.5F) * noise;
                    vz += (in.rand() - 0.5F) * noise;
                }
                vx *= drag;
                vy *= drag;
                vz *= drag;
                p[o + VX] = vx;
                p[o + VY] = vy;
                p[o + VZ] = vz;
                p[o + X] += vx;
                p[o + Y] += vy;
                p[o + Z] += vz;
                if (layer.collide && !layer.local && level != null) collide(in, o);
            }
            if (trail != null) {
                int head = ((int) p[o + HEAD] + 1) % layer.trail;
                p[o + HEAD] = head;
                int tb = (i * layer.trail + head) * 3;
                trail[tb] = p[o + X];
                trail[tb + 1] = p[o + Y];
                trail[tb + 2] = p[o + Z];
            }
            i++;
        }
    }

    private void collide(VfxInstance in, int o) {
        probe.set(Mth.floor(in.bx + p[o + X]), Mth.floor(in.by + p[o + Y]), Mth.floor(in.bz + p[o + Z]));
        var st = in.level.getBlockState(probe);
        if (st.isAir() || st.getCollisionShape(in.level, probe).isEmpty()) return;
        if (layer.bounce > 0 && Math.abs(p[o + VY]) > 0.02F) {
            p[o + Y] = p[o + PY];
            p[o + VY] = -p[o + VY] * layer.bounce;
            p[o + VX] *= 0.7F;
            p[o + VZ] *= 0.7F;
        } else {
            p[o + X] = p[o + PX];
            p[o + Y] = p[o + PY];
            p[o + Z] = p[o + PZ];
            p[o + VX] = p[o + VY] = p[o + VZ] = 0;
            p[o + HIT] = 1;
        }
        if (layer.subHitIdx >= 0 && p[o + HIT] == 1) in.sub(layer.subHitIdx, layer.subCount, this, o);
    }

    private void kill(int i) {
        count--;
        VfxClient.live--;
        if (i != count) {
            System.arraycopy(p, count * STRIDE, p, i * STRIDE, STRIDE);
            if (trail != null) System.arraycopy(trail, count * layer.trail * 3, trail, i * layer.trail * 3, layer.trail * 3);
        }
    }

    /**
     * One particle born. {@code atX} NaN: where the layer's shape puts it; otherwise there (a sub-emitter: the dying particle's place), its velocity
     * {@code ivx..ivz} added.
     */
    void spawn(VfxInstance in, float atX, float atY, float atZ, float ivx, float ivy, float ivz) {
        if (count >= layer.max || VfxClient.live >= VfxClient.MAX_LIVE) return;
        int o = count * STRIDE;
        float s = in.scale;
        float[] c = in.shapePoint(layer, this.p, o);           // writes X, Y, Z (and returns the outward direction)
        if (!Float.isNaN(atX)) {
            p[o + X] = atX + (p[o + X] - c[3]);                // the shape's spread kept round the given point
            p[o + Y] = atY + (p[o + Y] - c[4]);
            p[o + Z] = atZ + (p[o + Z] - c[5]);
        }
        float vx = 0, vy = 0, vz = 0;
        float sp = layer.speed.pick(in.rand()) * s;
        switch (layer.vel) {
            case OUT -> {
                vx = c[0] * sp;
                vy = c[1] * sp;
                vz = c[2] * sp;
            }
            case DIR -> {
                float[] d = in.cone(in.fx, in.fy, in.fz, layer.spread);
                vx = d[0] * sp;
                vy = d[1] * sp;
                vz = d[2] * sp;
            }
            case UP -> {
                float[] d = in.cone(0, 1, 0, layer.spread);
                vx = d[0] * sp;
                vy = d[1] * sp;
                vz = d[2] * sp;
            }
            case RAND -> {
                float[] d = in.unit();
                vx = d[0] * sp;
                vy = d[1] * sp;
                vz = d[2] * sp;
            }
            case NONE -> {}
        }
        vy += layer.up.pick(in.rand()) * s;
        if (layer.inherit != 0) {
            vx += in.evx * layer.inherit;
            vy += in.evy * layer.inherit;
            vz += in.evz * layer.inherit;
        }
        p[o + VX] = vx + ivx;
        p[o + VY] = vy + ivy;
        p[o + VZ] = vz + ivz;
        p[o + PX] = p[o + X];
        p[o + PY] = p[o + Y];
        p[o + PZ] = p[o + Z];
        p[o + AGE] = 0;
        p[o + LIFE] = Math.max(1, layer.life.pick(in.rand()));
        p[o + SIZE] = layer.size.pick(in.rand());
        p[o + ROT] = p[o + PROT] = layer.rot.pick(in.rand());
        p[o + SPIN] = layer.spin.pick(in.rand());
        p[o + RND] = in.rand();
        p[o + FRAME] = in.rand();
        p[o + HIT] = 0;
        p[o + HEAD] = 0;
        if (trail != null) {
            int tb = count * layer.trail * 3;
            for (int k = 0; k < layer.trail; k++) {
                trail[tb + k * 3] = p[o + X];
                trail[tb + k * 3 + 1] = p[o + Y];
                trail[tb + k * 3 + 2] = p[o + Z];
            }
        }
        count++;
        VfxClient.live++;
    }

    void clear() {
        VfxClient.live -= count;
        count = 0;
    }

    static boolean isSprite(Layer l) {
        return l.type == VfxDef.Type.SPRITE;
    }
}
