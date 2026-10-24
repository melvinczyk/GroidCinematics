package com.groid.cinematics.compat.bfb.helvar.client;

import com.groid.cinematics.cinema.fx.CineRenderTypes;
import com.groid.cinematics.cinema.fx.Draw;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * A fight against his host, for one hero (the HadeanEchoFight's shape, made general): each foe walks in to its place round the hero, faces
 * them and swings until the moment it is struck, then is thrown (back, up, or blasted out) and lies where it falls. Places are in the hero's
 * frame (degrees from the way the hero faces, positive to their right; distance), times in actor ticks, so a slowed clock slows all of it.
 */
final class OpeningMelee {
    static final int FLY = 0, LAUNCH = 1, BLAST = 2;

    record Foe(String type, double deg, double dist, float arrive, float die, int style, int seed) {}

    final String key;
    final List<Foe> foes = new ArrayList<>();
    /** The blows: actor tick, and the colour of the arc. */
    final List<float[]> blows = new ArrayList<>();

    OpeningMelee(String key) {
        this.key = key;
    }

    OpeningMelee foe(String type, double deg, double dist, float arrive, float die, int style) {
        foes.add(new Foe(type, deg, dist, arrive, die, style, foes.size() * 7919 + key.hashCode()));
        return this;
    }

    /** A blow of the hero's at actor tick {@code at}: an arc of light from {@code deg0} to {@code deg1} round them, {@code rgb}. */
    OpeningMelee blow(float at, float deg0, float deg1, int rgb) {
        blows.add(new float[]{at, deg0, deg1, rgb});
        return this;
    }

    private static Vec3 dir(Vec3 front, double deg) {
        Vec3 right = new Vec3(-front.z, 0, front.x);
        double t = Math.toRadians(deg);
        return front.scale(Math.cos(t)).add(right.scale(Math.sin(t)));
    }

    private static float yawTo(Vec3 from, Vec3 to) {
        Vec3 d = to.subtract(from);
        return (float) (Mth.atan2(d.z, d.x) * Mth.RAD_TO_DEG) - 90F;
    }

    /** Draws every foe at actor time {@code u} round the hero at {@code hero}, facing {@code front}. */
    void draw(Vec3 hero, Vec3 front, float u, PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam) {
        int i = 0;
        for (Foe f : foes) {
            i++;
            Vec3 d = dir(front, f.deg);
            Vec3 stand = OpeningKit.onGround(hero.add(d.scale(f.dist)));
            float walkIn = 24;
            if (u < f.arrive - walkIn) continue;
            Vec3 p;
            float tilt = 0, swing = -1, stride = 0, walked = 0;
            double lift = 0;
            if (u < f.arrive) {
                // walking in to its place
                float k = (f.arrive - u) / walkIn;
                p = OpeningKit.onGround(stand.add(d.scale(7 * k)));
                stride = 0.8F;
                walked = u * 0.35F;
            } else if (u < f.die) {
                // at the hero, swinging
                float period = 13 + (f.seed & 7);
                float clock = (u - f.arrive + (f.seed & 15)) % period;
                swing = clock < 8 ? clock / 8F : -1;
                double in = swing >= 0 ? 0.3 * Math.sin(Math.PI * swing) : 0;
                p = stand.subtract(d.scale(in));
            } else {
                float k = Math.min(1F, (u - f.die) / (f.style == LAUNCH ? 26F : 18F));
                switch (f.style) {
                    case LAUNCH -> {
                        p = stand.add(d.scale(2.2 * k));
                        lift = 5.5 * Math.sin(Math.PI * k);
                        // turning over and over in the air, landing on its back
                        tilt = k < 1 ? 450 * k : 90;
                    }
                    case BLAST -> {
                        p = stand.add(d.scale(5.5 * (1 - (1 - k) * (1 - k))));
                        lift = 1.6 * Math.sin(Math.PI * Math.min(1, k * 1.3));
                        tilt = 90 * OpeningKit.smooth(Math.min(1, k * 1.5F));
                    }
                    default -> {
                        p = stand.add(d.scale(3.4 * (1 - (1 - k) * (1 - k))));
                        lift = 1.0 * Math.sin(Math.PI * Math.min(1, k * 1.5));
                        tilt = 88 * OpeningKit.smooth(Math.min(1, k * 1.7F));
                    }
                }
                p = OpeningKit.onGround(p).add(0, lift, 0);
            }
            float yaw = yawTo(stand, hero);
            OpeningKit.unit(f.type, key + "_" + i, p, yaw, u + (f.seed & 31), walked, stride, swing, tilt, ps, buffers, cam);
        }
        // the hero's blows: an arc of light round them, at chest height, bright at its head
        VertexConsumer g = null;
        for (float[] b : blows) {
            float age = u - b[0];
            if (age < -3 || age > 9) continue;
            if (g == null) g = buffers.getBuffer(CineRenderTypes.glow());
            float head = Mth.clamp((age + 3) / 4F, 0, 1);
            float fade = 1 - Mth.clamp(age / 9F, 0, 1);
            int rgb = (int) b[3];
            int n = 18;
            for (int j = 0; j < n; j++) {
                float k0 = j / (float) n, k1 = (j + 1) / (float) n;
                if (k1 > head) break;
                double a0 = Mth.lerp(k0, b[1], b[2]), a1 = Mth.lerp(k1, b[1], b[2]);
                Vec3 p0 = hero.add(dir(front, a0).scale(1.8)).add(0, 1.2 + 0.3 * k0, 0), p1 = hero.add(dir(front, a1).scale(1.8)).add(0, 1.2 + 0.3 * k1, 0);
                float a = fade * (0.25F + 0.75F * (k1 / Math.max(0.01F, head)));
                Draw.strip(g, ps, cam, p0, p1, 0.22 * a, Draw.argb(0.85F * a, ((rgb >> 16) & 255) / 255F, ((rgb >> 8) & 255) / 255F, (rgb & 255) / 255F),
                        Draw.argb(0, ((rgb >> 16) & 255) / 255F, ((rgb >> 8) & 255) / 255F, (rgb & 255) / 255F));
            }
        }
        if (g != null) buffers.endBatch(CineRenderTypes.glow());
    }

    /** The foes struck at {@code u}: where (for sparks). */
    List<Vec3> struck(Vec3 hero, Vec3 front, float u0, float u1) {
        List<Vec3> out = new ArrayList<>();
        for (Foe f : foes) if (f.die >= u0 && f.die < u1) out.add(hero.add(dir(front, f.deg).scale(f.dist)).add(0, 1.2, 0));
        return out;
    }
}
