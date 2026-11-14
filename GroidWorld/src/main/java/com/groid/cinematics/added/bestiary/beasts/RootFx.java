/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.util.RandomSource
 *  net.minecraft.world.phys.Vec3
 *  org.joml.Quaternionf
 *  org.joml.Vector3f
 *  org.joml.Vector3fc
 */
package com.groid.cinematics.added.bestiary.beasts;

import com.groid.cinematics.added.bestiary.ability.Casts;
import com.groid.cinematics.added.bestiary.ability.PowerBlock;
import com.groid.cinematics.added.bestiary.beasts.CrownRoot;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public final class RootFx {
    public static final int VINE = 3;
    public static final int COIL = 4;
    public static final int TUFT = 5;

    private RootFx() {
    }

    private static Quaternionf along(Vec3 d, float roll) {
        Vector3f to = new Vector3f((float)d.x, (float)d.y, (float)d.z);
        if (to.lengthSquared() < 1.0E-6f) {
            to.set(0.0f, 1.0f, 0.0f);
        }
        return new Quaternionf().rotationTo((Vector3fc)new Vector3f(0.0f, 1.0f, 0.0f), (Vector3fc)to.normalize()).rotateY(roll);
    }

    public static List<PowerBlock> coil(ServerLevel l, Vec3 feet, float width, int life) {
        RandomSource r = l.random;
        ArrayList<PowerBlock> out = new ArrayList<PowerBlock>();
        int strands = 2 + r.nextInt(2);
        float rad = 0.22f + width * 0.35f;
        for (int s = 0; s < strands; ++s) {
            double a0 = r.nextDouble() * Math.PI * 2.0;
            double turns = 1.1 + r.nextDouble() * 0.6;
            double top = 0.9 + r.nextDouble() * 0.5;
            int n = 9 + r.nextInt(4);
            Vec3 prev = feet.add(Math.cos(a0) * ((double)rad + 0.25), -0.05, Math.sin(a0) * ((double)rad + 0.25));
            for (int i = 1; i <= n; ++i) {
                PowerBlock t2;
                double u = (double)i / (double)n;
                double a = a0 + u * turns * Math.PI * 2.0 * (double)(s % 2 == 0 ? 1 : -1);
                double rr = (double)rad * (1.0 - 0.25 * u) + 0.05 * Math.sin(u * 9.0 + (double)s);
                Vec3 p = feet.add(Math.cos(a) * rr, u * top + (r.nextDouble() - 0.5) * 0.06, Math.sin(a) * rr);
                Vec3 d = p.subtract(prev);
                float size = (float)Math.max(0.12, d.length()) * 1.15f;
                PowerBlock b = PowerBlock.spawn(l, CrownRoot.part(4), prev, life);
                if (b != null) {
                    Quaternionf q = RootFx.along(d, r.nextFloat() * 6.28f);
                    b.pose(q, new Vector3f(0.001f), PowerBlock.Pivot.BOTTOM, 0);
                    int delay = i;
                    Casts.run(l, t -> {
                        if (t == delay) {
                            b.pose(q, new Vector3f(size), PowerBlock.Pivot.BOTTOM, 2);
                        }
                        return t >= delay;
                    });
                    out.add(b);
                }
                if (i % 4 == 2 && r.nextBoolean() && (t2 = PowerBlock.spawn(l, CrownRoot.part(5), p, life)) != null) {
                    Vec3 outward = new Vec3(Math.cos(a), 0.8, Math.sin(a));
                    Quaternionf q2 = RootFx.along(outward, r.nextFloat() * 6.28f);
                    t2.pose(q2, new Vector3f(0.001f), PowerBlock.Pivot.BOTTOM, 0);
                    int delay = i + 2;
                    Casts.run(l, t -> {
                        if (t == delay) {
                            t2.pose(q2, new Vector3f(0.32f), PowerBlock.Pivot.BOTTOM, 3);
                        }
                        return t >= delay;
                    });
                    out.add(t2);
                }
                prev = p;
            }
        }
        return out;
    }

    public static final class Vine {
        private final ServerLevel l;
        private final List<PowerBlock> pieces = new ArrayList<PowerBlock>();
        private final float seg;
        private final double phase;

        public Vine(ServerLevel l, float seg) {
            this.l = l;
            this.seg = seg;
            this.phase = l.random.nextDouble() * 10.0;
        }

        public void draw(Vec3 a, Vec3 b, int t) {
            Vec3 d = b.subtract(a);
            double len = d.length();
            int n = Math.max(1, (int)Math.ceil(len / (double)this.seg));
            while (this.pieces.size() > n) {
                this.pieces.remove(this.pieces.size() - 1).discard();
            }
            Vec3 side = d.cross(new Vec3(0.0, 1.0, 0.0));
            side = side.lengthSqr() < 1.0E-6 ? new Vec3(1.0, 0.0, 0.0) : side.normalize();
            Vec3 prev = a;
            for (int i = 0; i < n; ++i) {
                double u = (double)(i + 1) / (double)n;
                double sag = -0.06 * len * 4.0 * u * (1.0 - u);
                double sway = 0.12 * Math.sin(u * 7.0 + (double)t * 0.6 + this.phase) * 4.0 * u * (1.0 - u);
                Vec3 p = a.add(d.scale(u)).add(0.0, sag, 0.0).add(side.scale(sway));
                Vec3 dd = p.subtract(prev);
                float s = (float)Math.max(0.05, dd.length());
                Quaternionf q = RootFx.along(dd, (float)i * 1.7f);
                if (i >= this.pieces.size()) {
                    PowerBlock nb = PowerBlock.spawn(this.l, CrownRoot.part(3), prev, 120);
                    if (nb == null) break;
                    nb.pose(q, new Vector3f(s), PowerBlock.Pivot.BOTTOM, 0);
                    this.pieces.add(nb);
                } else {
                    this.pieces.get(i).to(prev, 1).pose(q, new Vector3f(s), PowerBlock.Pivot.BOTTOM, 1);
                }
                prev = p;
            }
        }

        public void discard() {
            for (PowerBlock p : this.pieces) {
                p.discard();
            }
            this.pieces.clear();
        }
    }
}

