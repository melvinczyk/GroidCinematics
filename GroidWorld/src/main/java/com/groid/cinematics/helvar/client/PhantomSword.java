package com.groid.cinematics.helvar.client;

import com.groid.cinematics.GroidCinematics;
import com.groid.cine.fx.CineRenderTypes;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector4f;
import software.bernie.geckolib.cache.GeckoLibCache;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.cache.object.GeoCube;
import software.bernie.geckolib.cache.object.GeoQuad;
import software.bernie.geckolib.cache.object.GeoVertex;
import software.bernie.geckolib.util.RenderUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * Helvar's own sword, as a ghost of soul-light: his model's sword cut out of Block Factory's geometry ({@code tools/gen_helvar_sword.py},
 * {@code geo/fx/helvar_sword.geo.json}) and drawn additively with his own texture, so the steel glows and the dark of the hilt falls away.
 * Only touched with GeckoLib and Block Factory's Bosses loaded ({@link HelvarFxDraw} checks). The model is laid out once along its blade:
 * {@code y} from the guard (0) to the tip ({@link #length}), {@code x} across the flat, {@code z} through it.
 */
final class PhantomSword {
    private static final ResourceLocation GEO = GroidCinematics.id("geo/fx/helvar_sword.geo.json"),
            TEX = new ResourceLocation("block_factorys_bosses", "textures/entity/knight_boss.png");
    /** Each quad: four corners of x y z u v, in the blade's frame (blocks). */
    private static List<float[]> quads;
    private static float length = 4F;
    private static boolean tried;

    private PhantomSword() {}

    static boolean ready() {
        if (!tried) {
            tried = true;
            try {
                bake();
            } catch (RuntimeException ex) {
                GroidCinematics.LOG.warn("[helvar] phantom sword: {}", ex.toString());
                quads = null;
            }
        }
        return quads != null && !quads.isEmpty();
    }

    /** Guard to tip, blocks, at scale 1. */
    static float length() {
        return length;
    }

    private static void bake() {
        BakedGeoModel model = GeckoLibCache.getBakedModels().get(GEO);
        if (model == null) return;
        List<float[]> raw = new ArrayList<>();
        PoseStack ps = new PoseStack();
        for (GeoBone b : model.topLevelBones()) walk(ps, b, raw);
        if (raw.isEmpty()) return;
        // its long axis, and which end the guard (the widest slice) is nearer: that end holds it
        float[] lo = {1e9F, 1e9F, 1e9F}, hi = {-1e9F, -1e9F, -1e9F};
        for (float[] q : raw) for (int i = 0; i < 4; i++) for (int a = 0; a < 3; a++) {
            lo[a] = Math.min(lo[a], q[i * 5 + a]);
            hi[a] = Math.max(hi[a], q[i * 5 + a]);
        }
        int ax = 0;
        for (int a = 1; a < 3; a++) if (hi[a] - lo[a] > hi[ax] - lo[ax]) ax = a;
        int slices = 24;
        float span = hi[ax] - lo[ax];
        float[] wide = new float[slices];
        for (float[] q : raw) for (int i = 0; i < 4; i++) {
            int s = Math.min(slices - 1, (int) ((q[i * 5 + ax] - lo[ax]) / span * slices));
            for (int a = 0; a < 3; a++) if (a != ax) wide[s] = Math.max(wide[s], Math.abs(q[i * 5 + a] - (lo[a] + hi[a]) / 2));
        }
        int guard = 0;
        for (int s = 1; s < slices; s++) if (wide[s] > wide[guard]) guard = s;
        boolean flip = guard > slices / 2;                 // the tip is at the low end
        float g = lo[ax] + span * (guard + 0.5F) / slices;
        // across: the other two axes, the wider one as x (the flat of the blade)
        int a1 = (ax + 1) % 3, a2 = (ax + 2) % 3;
        if (hi[a2] - lo[a2] > hi[a1] - lo[a1]) {
            int t = a1;
            a1 = a2;
            a2 = t;
        }
        float c1 = (lo[a1] + hi[a1]) / 2, c2 = (lo[a2] + hi[a2]) / 2;
        List<float[]> out = new ArrayList<>();
        for (float[] q : raw) {
            float[] o = new float[20];
            for (int i = 0; i < 4; i++) {
                float along = q[i * 5 + ax] - g;
                o[i * 5] = q[i * 5 + a1] - c1;
                o[i * 5 + 1] = flip ? -along : along;
                o[i * 5 + 2] = q[i * 5 + a2] - c2;
                o[i * 5 + 3] = q[i * 5 + 3];
                o[i * 5 + 4] = q[i * 5 + 4];
            }
            out.add(o);
        }
        length = flip ? g - lo[ax] : hi[ax] - g;
        quads = out;
        GroidCinematics.LOG.info("[helvar] phantom sword: {} quads, blade {} blocks", out.size(), length);
    }

    private static void walk(PoseStack ps, GeoBone bone, List<float[]> raw) {
        ps.pushPose();
        RenderUtils.prepMatrixForBone(ps, bone);
        for (GeoCube cube : bone.getCubes()) {
            ps.pushPose();
            RenderUtils.translateToPivotPoint(ps, cube);
            RenderUtils.rotateMatrixAroundCube(ps, cube);
            RenderUtils.translateAwayFromPivotPoint(ps, cube);
            Matrix4f m = ps.last().pose();
            for (GeoQuad q : cube.quads()) {
                if (q == null) continue;
                float[] f = new float[20];
                GeoVertex[] vs = q.vertices();
                for (int i = 0; i < 4; i++) {
                    Vector4f p = m.transform(new Vector4f(vs[i].position().x(), vs[i].position().y(), vs[i].position().z(), 1));
                    f[i * 5] = p.x();
                    f[i * 5 + 1] = p.y();
                    f[i * 5 + 2] = p.z();
                    f[i * 5 + 3] = vs[i].texU();
                    f[i * 5 + 4] = vs[i].texV();
                }
                raw.add(f);
            }
            ps.popPose();
        }
        for (GeoBone child : bone.getChildBones()) walk(ps, child, raw);
        ps.popPose();
    }

    /**
     * The sword with its guard at {@code guard}, its point along {@code dir}, its flat turned to face {@code face} as near as it can,
     * {@code scale} times his own, tinted {@code argb} (added: the steel glows, the dark falls away).
     */
    static void draw(MultiBufferSource b, PoseStack ps, Vec3 cam, Vec3 guard, Vec3 dir, Vec3 face, float scale, int argb) {
        if (!ready() || ((argb >>> 24) & 255) < 3) return;
        Vec3 y = dir.normalize();
        Vec3 z = face.subtract(y.scale(face.dot(y)));
        if (z.lengthSqr() < 1e-6) z = Math.abs(y.y) < 0.9 ? new Vec3(0, 1, 0).cross(y) : new Vec3(1, 0, 0).cross(y);
        z = z.normalize();
        Vec3 x = y.cross(z);
        VertexConsumer vc = b.getBuffer(CineRenderTypes.additive(TEX));
        Matrix4f m = ps.last().pose();
        int r = (argb >> 16) & 255, g = (argb >> 8) & 255, bl = argb & 255, a = (argb >>> 24) & 255;
        double ox = guard.x - cam.x, oy = guard.y - cam.y, oz = guard.z - cam.z;
        for (float[] q : quads)
            for (int i = 0; i < 4; i++) {
                double qx = q[i * 5] * scale, qy = q[i * 5 + 1] * scale, qz = q[i * 5 + 2] * scale;
                vc.vertex(m, (float) (ox + x.x * qx + y.x * qy + z.x * qz), (float) (oy + x.y * qx + y.y * qy + z.y * qz), (float) (oz + x.z * qx + y.z * qy + z.z * qz))
                        .color(r, g, bl, a).uv(q[i * 5 + 3], q[i * 5 + 4]).endVertex();
            }
    }
}
