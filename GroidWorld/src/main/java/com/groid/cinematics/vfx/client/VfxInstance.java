package com.groid.cinematics.vfx.client;

import com.groid.cinematics.vfx.Vfx;
import com.groid.cinematics.vfx.VfxDef;
import com.groid.cinematics.vfx.VfxDef.Layer;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/**
 * GROID: one playing effect: its file, the caller's parameters, its frame (origin, forward, right, up), a sprite emitter per sprite layer and the
 * tints baked per layer. Coordinates are kept relative to {@link #bx} (where it began) in floats.
 */
final class VfxInstance {
    final VfxDef def;
    final ClientLevel level;
    final int handle, entity, target, flags;
    final float scale, ofwd, oup, oright;
    final double bx, by, bz;
    /** Origin and target now and a tick ago, relative to {@link #bx}. */
    float cx, cy, cz, pcx, pcy, pcz, tx, ty, tz, ptx, pty, ptz;
    final boolean hasTarget;
    /** The sent direction's rise: kept when the direction turns with a body. */
    private final float dy0;
    /** Forward, right and up (unit vectors). */
    float fx, fy, fz, rx, ry, rz, ux, uy, uz;
    /** The attached entity's velocity (blocks a tick), for inheriting. */
    float evx, evy, evz;
    final VfxEmitter[] emitters;
    final int[][] colors;
    int age;
    boolean stopped;
    int stopAge;
    /** World light at the origin, 0.15 to 1 (blended layers darken with it; added light does not). */
    float light = 1;
    private long seed;
    private final float[] scratch = new float[6], dirv = new float[3];

    VfxInstance(VfxDef def, ClientLevel level, Vfx.Msg m) {
        this.def = def;
        this.level = level;
        this.handle = m.handle;
        this.entity = m.entity;
        this.target = m.target;
        this.flags = m.flags;
        this.scale = m.scale <= 0 ? 1 : m.scale;
        this.ofwd = m.ofwd;
        this.oup = m.oup;
        this.oright = m.oright;
        this.bx = m.x;
        this.by = m.y;
        this.bz = m.z;
        this.hasTarget = m.hasTarget;
        this.seed = (m.handle * 0x9E3779B97F4A7C15L) ^ Double.doubleToLongBits(m.x * 31 + m.z);
        setDir(m.dx, m.dy, m.dz);
        dy0 = fy;
        if (hasTarget) {
            tx = ptx = (float) (m.tx - bx);
            ty = pty = (float) (m.ty - by);
            tz = ptz = (float) (m.tz - bz);
        }
        emitters = new VfxEmitter[def.layers.length];
        colors = new int[def.layers.length][];
        for (int i = 0; i < def.layers.length; i++) {
            Layer l = def.layers[i];
            if (l.type == VfxDef.Type.SPRITE) emitters[i] = new VfxEmitter(l, i);
            colors[i] = l.color.bake(m.tint, m.tint2);
        }
        follow();
        pcx = cx;
        pcy = cy;
        pcz = cz;
        sampleLight();
    }

    void setDir(float dx, float dy, float dz) {
        float n = Mth.sqrt(dx * dx + dy * dy + dz * dz);
        if (n < 1e-5F) {
            dx = 0;
            dy = 0;
            dz = 1;
            n = 1;
        }
        fx = dx / n;
        fy = dy / n;
        fz = dz / n;
        // right = forward x up (facing south, right is west); straight up or down: east
        float ax = -fz, az = fx, an = Mth.sqrt(ax * ax + az * az);
        if (an < 1e-4F) {
            rx = 1;
            ry = 0;
            rz = 0;
        } else {
            rx = ax / an;
            ry = 0;
            rz = az / an;
        }
        // up = right x forward
        ux = ry * fz - rz * fy;
        uy = rz * fx - rx * fz;
        uz = rx * fy - ry * fx;
    }

    /** The attached entity moves the origin (and turns the direction); a target entity moves the far end. */
    private void follow() {
        if (entity >= 0) {
            Entity e = level.getEntity(entity);
            if (e == null || e.isRemoved()) {
                if (!stopped) stop();
            } else {
                float yaw = (e instanceof LivingEntity l ? l.yBodyRot : e.getYRot()) * Mth.DEG_TO_RAD;
                float hx = -Mth.sin(yaw), hz = Mth.cos(yaw);       // the body's forward, level
                // right of a level forward (hx, hz) is (-hz, hx): facing south, west
                cx = (float) (e.getX() - bx) + hx * ofwd - hz * oright;
                cy = (float) (e.getY() - by) + oup;
                cz = (float) (e.getZ() - bz) + hz * ofwd + hx * oright;
                if ((flags & Vfx.FOLLOW_LOOK) != 0) {
                    Vec3 lk = e.getLookAngle();
                    setDir((float) lk.x, (float) lk.y, (float) lk.z);
                } else if ((flags & Vfx.FOLLOW_YAW) != 0) {
                    float lv = Mth.sqrt(Math.max(0, 1 - dy0 * dy0));
                    setDir(hx * lv, dy0, hz * lv);
                }
                Vec3 v = e.getDeltaMovement();
                evx = (float) v.x;
                evy = (float) v.y;
                evz = (float) v.z;
            }
        }
        if ((flags & Vfx.TARGET_ENTITY) != 0 && target >= 0) {
            Entity t = level.getEntity(target);
            if (t != null && !t.isRemoved()) {
                tx = (float) (t.getX() - bx);
                ty = (float) (t.getY() + t.getBbHeight() * 0.5 - by);
                tz = (float) (t.getZ() - bz);
            }
        }
    }

    private void sampleLight() {
        BlockPos at = BlockPos.containing(bx + cx, by + cy + 0.5, bz + cz);
        int packed = LevelRenderer.getLightColor(level, at);
        float sky = LightTexture.sky(packed) / 15F * level.getSkyDarken(1F), block = LightTexture.block(packed) / 15F;
        light = 0.15F + 0.85F * Math.max(sky, block);
    }

    void stop() {
        stopped = true;
        stopAge = age;
    }

    /** One tick; false once it is over. */
    boolean tick(float lod) {
        pcx = cx;
        pcy = cy;
        pcz = cz;
        ptx = tx;
        pty = ty;
        ptz = tz;
        follow();
        if ((age & 7) == 0) sampleLight();
        boolean alive = false;
        for (VfxEmitter e : emitters) {
            if (e == null) continue;
            e.tick(this, age - e.layer.delay, lod);
            if (e.count > 0) alive = true;
        }
        age++;
        if (age > def.life) return false;
        if (stopped) return alive || age - stopAge < VfxClient.FADE;
        return alive || age < def.emitEnd;
    }

    /** 1, falling to 0 over a few ticks once stopped (meshes fade instead of vanishing). */
    float fade(float pt) {
        if (!stopped) return 1;
        return Mth.clamp(1F - (age + pt - stopAge) / VfxClient.FADE, 0F, 1F);
    }

    // ---- a layer's place --------------------------------------------------------------------------------------------------------------

    /** The layer's anchor (origin, target, half way) plus its offset, relative to {@link #bx}, between ticks; into {@code out}. */
    void anchor(Layer l, float pt, float[] out) {
        float ox = pcx + (cx - pcx) * pt, oy = pcy + (cy - pcy) * pt, oz = pcz + (cz - pcz) * pt;
        if (l.at != VfxDef.Anchor.ORIGIN) {
            float ex, ey, ez;
            if (hasTarget) {
                ex = ptx + (tx - ptx) * pt;
                ey = pty + (ty - pty) * pt;
                ez = ptz + (tz - ptz) * pt;
            } else {
                ex = ox + fx * l.beamLen * scale;
                ey = oy + fy * l.beamLen * scale;
                ez = oz + fz * l.beamLen * scale;
            }
            if (l.at == VfxDef.Anchor.TARGET) {
                ox = ex;
                oy = ey;
                oz = ez;
            } else {
                ox = (ox + ex) * 0.5F;
                oy = (oy + ey) * 0.5F;
                oz = (oz + ez) * 0.5F;
            }
        }
        float s = scale;
        out[0] = ox + (fx * l.ofwd + ux * l.oup + rx * l.oright) * s;
        out[1] = oy + (fy * l.ofwd + uy * l.oup + ry * l.oright) * s;
        out[2] = oz + (fz * l.ofwd + uz * l.oup + rz * l.oright) * s;
    }

    private final float[] anc = new float[3];

    /**
     * A new particle's place from its layer's shape, written into {@code p} at {@code o} (relative to {@link #bx}, or to the origin for a local
     * layer). Returns {outward x, y, z, centre x, y, z}.
     */
    float[] shapePoint(Layer l, float[] p, int o) {
        anchor(l, 1F, anc);
        float cxs = anc[0], cys = anc[1], czs = anc[2];
        if (l.local) {
            cxs -= cx;
            cys -= cy;
            czs -= cz;
        }
        float s = scale, px = 0, py = 0, pz = 0, ox = 0, oy = 0, oz = 0;
        // the plane of a disc or a ring: level, or square to the direction
        float ax = 1, ay = 0, az = 0, bxv = 0, byv = 0, bzv = 1;
        if (l.shapeOnDir) {
            ax = rx;
            ay = ry;
            az = rz;
            bxv = ux;
            byv = uy;
            bzv = uz;
        }
        switch (l.shape) {
            case POINT -> {
                float[] d = unit();
                ox = d[0];
                oy = d[1];
                oz = d[2];
            }
            case SPHERE -> {
                float[] d = unit();
                float r = l.surface ? l.r : l.r0 + (l.r - l.r0) * (float) Math.cbrt(rand());
                ox = d[0];
                oy = d[1];
                oz = d[2];
                px = d[0] * r * s;
                py = d[1] * r * s;
                pz = d[2] * r * s;
            }
            case DISC, RING -> {
                float a = rand() * Mth.TWO_PI;
                float r = l.shape == VfxDef.Shape.RING || l.surface ? l.r : Mth.sqrt(l.r0 * l.r0 + (l.r * l.r - l.r0 * l.r0) * rand());
                float c = Mth.cos(a), sn = Mth.sin(a);
                ox = ax * c + bxv * sn;
                oy = ay * c + byv * sn;
                oz = az * c + bzv * sn;
                px = ox * r * s;
                py = oy * r * s;
                pz = oz * r * s;
            }
            case CONE -> {
                float[] d = cone(fx, fy, fz, l.angle);
                ox = d[0];
                oy = d[1];
                oz = d[2];
                float r = l.r * rand() * s;
                px = ox * r;
                py = oy * r;
                pz = oz * r;
            }
            case LINE -> {
                float k = rand() * l.len * s;
                px = fx * k;
                py = fy * k;
                pz = fz * k;
                float[] d = unit();
                ox = d[0];
                oy = d[1];
                oz = d[2];
            }
            case BOX -> {
                float a = (rand() - 0.5F) * l.bx * s, b = (rand() - 0.5F) * l.by * s, c = (rand() - 0.5F) * l.bz * s;
                px = rx * a + c * fx;
                py = b + c * fy;
                pz = rz * a + c * fz;
                float n = Mth.sqrt(px * px + py * py + pz * pz) + 1e-4F;
                ox = px / n;
                oy = py / n;
                oz = pz / n;
            }
            case PATH -> {
                float ex = hasTarget ? tx : cx + fx * l.len * s, ey = hasTarget ? ty : cy + fy * l.len * s, ez = hasTarget ? tz : cz + fz * l.len * s;
                float k = rand();
                float[] d = unit();
                float r = l.r * rand() * s;
                px = (ex - anc[0]) * k + d[0] * r;
                py = (ey - anc[1]) * k + d[1] * r;
                pz = (ez - anc[2]) * k + d[2] * r;
                ox = d[0];
                oy = d[1];
                oz = d[2];
            }
        }
        p[o + VfxEmitter.X] = cxs + px;
        p[o + VfxEmitter.Y] = cys + py;
        p[o + VfxEmitter.Z] = czs + pz;
        scratch[0] = ox;
        scratch[1] = oy;
        scratch[2] = oz;
        scratch[3] = cxs;
        scratch[4] = cys;
        scratch[5] = czs;
        return scratch;
    }

    /** Particles of the layer {@code idx} born where particle {@code o} of {@code from} is (it died or struck the ground). */
    void sub(int idx, int n, VfxEmitter from, int o) {
        VfxEmitter to = emitters[idx];
        if (to == null) return;
        float x = from.p[o + VfxEmitter.X], y = from.p[o + VfxEmitter.Y], z = from.p[o + VfxEmitter.Z];
        if (from.layer.local) {
            x += cx;
            y += cy;
            z += cz;
        }
        if (to.layer.local) {
            x -= cx;
            y -= cy;
            z -= cz;
        }
        float k = 0.3F;
        for (int i = 0; i < n; i++)
            to.spawn(this, x, y, z, from.p[o + VfxEmitter.VX] * k, from.p[o + VfxEmitter.VY] * k, from.p[o + VfxEmitter.VZ] * k);
    }

    // ---- randomness (one xorshift per effect: no shared Random, nothing allocated) ----------------------------------------------------

    float rand() {
        seed ^= seed << 13;
        seed ^= seed >>> 7;
        seed ^= seed << 17;
        return (seed >>> 40) / (float) (1L << 24);
    }

    float[] unit() {
        float z = rand() * 2 - 1, a = rand() * Mth.TWO_PI, r = Mth.sqrt(Math.max(0, 1 - z * z));
        dirv[0] = r * Mth.cos(a);
        dirv[1] = z;
        dirv[2] = r * Mth.sin(a);
        return dirv;
    }

    /** A random direction within {@code deg} of (dx, dy, dz). */
    float[] cone(float dx, float dy, float dz, float deg) {
        if (deg <= 0) {
            dirv[0] = dx;
            dirv[1] = dy;
            dirv[2] = dz;
            return dirv;
        }
        float cosMax = Mth.cos(Math.min(180, deg) * Mth.DEG_TO_RAD);
        float c = 1 - rand() * (1 - cosMax), s = Mth.sqrt(Math.max(0, 1 - c * c)), a = rand() * Mth.TWO_PI;
        // a basis round d
        float px, py, pz;
        if (Math.abs(dy) < 0.9F) {
            px = -dz;
            py = 0;
            pz = dx;
        } else {
            px = 1;
            py = 0;
            pz = 0;
        }
        float n = Mth.sqrt(px * px + py * py + pz * pz);
        px /= n;
        py /= n;
        pz /= n;
        float qx = dy * pz - dz * py, qy = dz * px - dx * pz, qz = dx * py - dy * px;
        float ca = Mth.cos(a) * s, sa = Mth.sin(a) * s;
        dirv[0] = dx * c + px * ca + qx * sa;
        dirv[1] = dy * c + py * ca + qy * sa;
        dirv[2] = dz * c + pz * ca + qz * sa;
        return dirv;
    }
}
