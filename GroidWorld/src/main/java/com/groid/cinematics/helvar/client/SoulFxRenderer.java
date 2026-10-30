package com.groid.cinematics.helvar.client;

import com.groid.cinematics.helvar.army.SoulFx;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.fml.ModList;
import org.joml.Matrix4f;

/**
 * Draws {@link SoulFx}: sprites, not particles. The art is other mods' own: Block Factory's Bosses' soul faces and swooping souls (the
 * Underworld Knight's), its danger-zone frame, and the game's soul fire. Without that mod the game's soul sprites stand in.
 */
public final class SoulFxRenderer extends EntityRenderer<SoulFx> {
    private static final boolean BFB = ModList.get().isLoaded("block_factorys_bosses");
    private static final ResourceLocation WHITE = new ResourceLocation("textures/misc/white.png"), FIRE = new ResourceLocation("textures/block/soul_fire_0.png"),
            DANGER = new ResourceLocation("block_factorys_bosses", "textures/entity/danger_zone.png");
    private static final ResourceLocation[] FACES = new ResourceLocation[9], SWOOP = new ResourceLocation[32], VANILLA = new ResourceLocation[11];

    static {
        for (int i = 0; i < FACES.length; i++) FACES[i] = new ResourceLocation("block_factorys_bosses", "textures/particle/knight/souls_" + (i + 1) + ".png");
        for (int i = 0; i < SWOOP.length; i++) SWOOP[i] = new ResourceLocation("block_factorys_bosses", String.format("textures/particle/knight/spin_soul_%02d.png", i + 1));
        for (int i = 0; i < VANILLA.length; i++) VANILLA[i] = new ResourceLocation("textures/particle/soul_" + i + ".png");
    }

    public SoulFxRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
    }

    @Override
    public ResourceLocation getTextureLocation(SoulFx e) {
        return WHITE;
    }

    @Override
    public boolean shouldRender(SoulFx e, net.minecraft.client.renderer.culling.Frustum f, double x, double y, double z) {
        return true;
    }

    @Override
    public void render(SoulFx e, float yaw, float partial, PoseStack ps, MultiBufferSource buf, int light) {
        float time = e.tickCount + partial;
        switch (e.kind()) {
            case SoulFx.STREAM -> stream(e, ps, buf, time, partial);
            case SoulFx.DECAL -> decal(e, ps, buf, time, partial);
            case SoulFx.FLAME -> flame(e, ps, buf, time, partial);
            default -> HelvarFxDraw.render(e, partial, ps, buf);
        }
    }

    // ------------------------------------------------------------------ stream

    private void stream(SoulFx e, PoseStack ps, MultiBufferSource buf, float time, float partial) {
        Entity a = e.level().getEntity(e.from()), b = e.level().getEntity(e.to());
        if (a == null || b == null) return;
        Vec3 origin = e.getPosition(partial);
        Vec3 pa = a.getPosition(partial).add(0, a.getBbHeight() * 0.62, 0).subtract(origin), pb = b.getPosition(partial).add(0, b.getBbHeight() * 0.7, 0).subtract(origin);
        Vec3 cam = entityRenderDispatcher.camera.getPosition().subtract(origin);
        Matrix4f m = ps.last().pose();
        float fadeIn = Math.min(1F, time / 8F), fadeOut = Math.min(1F, (e.life() - time) / 8F), master = Math.max(0F, Math.min(fadeIn, fadeOut));
        int n = 9;
        Vec3 span = pb.subtract(pa);
        Vec3 side = span.cross(new Vec3(0, 1, 0));
        side = side.lengthSqr() < 1e-4 ? new Vec3(1, 0, 0) : side.normalize();
        // the thread: a faint line the souls run along
        VertexConsumer thread = buf.getBuffer(RenderType.entityTranslucentEmissive(WHITE));
        Vec3 prev = null;
        for (int i = 0; i <= 24; i++) {
            Vec3 p = point(pa, pb, side, i / 24.0, time);
            if (prev != null) ribbon(thread, m, prev, p, cam, 0.045F, 0.35F * master, 0.75F, 0.95F, 1F);
            prev = p;
        }
        // the souls themselves: faces of the dead, and the Knight's swooping souls between them
        for (int i = 0; i < n; i++) {
            double t = (time * 0.04 + i / (double) n) % 1.0;
            Vec3 p = point(pa, pb, side, t, time);
            float edge = (float) Math.sin(t * Math.PI), alpha = Math.min(1F, edge * 1.6F) * master;
            boolean face = i % 3 == 0;
            ResourceLocation tex = !BFB ? VANILLA[(int) (time * 0.8 + i * 3) % VANILLA.length]
                    : face ? FACES[(i / 3 + (int) (time * 0.12)) % FACES.length] : SWOOP[(int) (time * 0.9 + i * 5) % SWOOP.length];
            float size = face ? 0.42F + 0.2F * edge : 0.7F;
            billboard(buf.getBuffer(RenderType.entityTranslucentEmissive(tex)), m, p, cam, size, face ? 0F : (float) (t * 5), 0.45F, 0.95F, 1F, alpha);
        }
    }

    /** A curve from the victim to the thing drinking it, bowed up and swaying. */
    private static Vec3 point(Vec3 a, Vec3 b, Vec3 side, double t, float time) {
        double bow = Math.sin(t * Math.PI), sway = Math.sin(time * 0.15 + t * 7) * 0.22 * bow;
        return a.lerp(b, t).add(0, bow * (0.5 + a.distanceTo(b) * 0.05), 0).add(side.scale(sway));
    }

    // ------------------------------------------------------------------ decal / flame

    private void decal(SoulFx e, PoseStack ps, MultiBufferSource buf, float time, float partial) {
        float prog = e.progress(partial), r = e.radius(), pulse = 0.7F + 0.3F * (float) Math.sin(time * 0.5F);
        float fadeOut = Math.min(1F, (e.life() - time) / 6F), fadeIn = Math.min(1F, time / 5F), a = Math.max(0F, Math.min(fadeIn, fadeOut));
        Matrix4f m = ps.last().pose();
        VertexConsumer white = buf.getBuffer(RenderType.entityTranslucentEmissive(WHITE));
        float y = 0.07F, w = 0.06F + r * 0.012F;
        // the zone: a faint floor, its edge, and the edge closing in until it lands
        disc(white, m, r, y, 0.07F * a, 0.2F, 0.7F, 0.85F);
        ring(white, m, r, w, y + 0.01F, time * 0.01F, 0.75F * a * pulse, 0.45F, 0.95F, 1F);
        ring(white, m, Math.max(0.2F, r * (1F - 0.9F * prog)), w * 0.8F, y + 0.02F, -time * 0.02F, 0.9F * a, 0.7F, 1F, 1F);
        if (BFB && r <= 3.2F) {                                  // small zones carry the Underworld's own danger frame too
            VertexConsumer vc = buf.getBuffer(RenderType.entityTranslucentEmissive(DANGER));
            flat(vc, m, r * 1.05F, y + 0.03F, time * 0.012F, 0.55F * a * pulse, 0.45F, 0.95F, 1F);
        }
    }

    private static void ring(VertexConsumer vc, Matrix4f m, float r, float w, float y, float rot, float a, float cr, float cg, float cb) {
        int n = 40;
        for (int i = 0; i < n; i++) {
            if (i % 5 == 4) continue;                              // broken into dashes
            double a0 = rot + i * Math.PI * 2 / n, a1 = rot + (i + 1) * Math.PI * 2 / n;
            float c0 = (float) Math.cos(a0), s0 = (float) Math.sin(a0), c1 = (float) Math.cos(a1), s1 = (float) Math.sin(a1);
            quad(vc, m, c0 * (r - w), y, s0 * (r - w), c0 * (r + w), y, s0 * (r + w), c1 * (r + w), y, s1 * (r + w), c1 * (r - w), y, s1 * (r - w), 0, 0, 1, 1, cr, cg, cb, a);
        }
    }

    private static void disc(VertexConsumer vc, Matrix4f m, float r, float y, float a, float cr, float cg, float cb) {
        int n = 24;
        for (int i = 0; i < n; i++) {
            double a0 = i * Math.PI * 2 / n, a1 = (i + 1) * Math.PI * 2 / n;
            quad(vc, m, 0, y, 0, (float) Math.cos(a0) * r, y, (float) Math.sin(a0) * r, (float) Math.cos(a1) * r, y, (float) Math.sin(a1) * r, 0, y, 0, 0, 0, 1, 1, cr, cg, cb, a);
        }
    }

    private void flame(SoulFx e, PoseStack ps, MultiBufferSource buf, float time, float partial) {
        if (BFB) {                                              // the Underworld Knight's own flame
            HelvarFxDraw.patch(e, partial, ps, buf);
            return;
        }
        float r = e.radius(), fade = Math.max(0F, Math.min(Math.min(1F, time / 6F), (e.life() - time) / 12F));
        Matrix4f m = ps.last().pose();
        VertexConsumer vc = buf.getBuffer(RenderType.entityTranslucentEmissive(FIRE));
        int tufts = Math.max(3, (int) (r * r * 1.1F));
        java.util.Random rng = new java.util.Random(e.getId() * 7919L);
        for (int i = 0; i < tufts; i++) {
            double ang = rng.nextDouble() * Math.PI * 2, d = Math.sqrt(rng.nextDouble()) * r;
            float rot = rng.nextFloat() * 3.14159F, h = 0.6F + rng.nextFloat() * 0.45F, w = 0.4F + rng.nextFloat() * 0.25F;
            int frame = (int) (time * 0.7F + i * 5) % 32;
            float v0 = frame / 32F, v1 = (frame + 1) / 32F;
            float x = (float) (Math.cos(ang) * d), z = (float) (Math.sin(ang) * d), grow = fade * (0.8F + 0.2F * (float) Math.sin(time * 0.3F + i));
            for (int k = 0; k < 2; k++) {
                float cr = (float) Math.cos(rot + k * 1.5708F) * w * 0.5F, sr = (float) Math.sin(rot + k * 1.5708F) * w * 0.5F;
                quad(vc, m, x - cr, 0, z - sr, x + cr, 0, z + sr, x + cr, h * grow, z + sr, x - cr, h * grow, z - sr, 0, v1, 1, v0, 0.35F, 0.7F, 0.95F, fade * 0.7F);
            }
        }
    }

    // ------------------------------------------------------------------ quads (drawn both ways round: eyes() culls)

    private static void flat(VertexConsumer vc, Matrix4f m, float r, float y, float rot, float a, float cr, float cg, float cb) {
        float c = (float) Math.cos(rot) * r, s = (float) Math.sin(rot) * r;
        quad(vc, m, -c - s, y, -s + c, c - s, y, s + c, c + s, y, s - c, -c + s, y, -s - c, 0, 0, 1, 1, cr, cg, cb, a);
    }

    private static void billboard(VertexConsumer vc, Matrix4f m, Vec3 p, Vec3 cam, float size, float spin, float r, float g, float b, float a) {
        if (a <= 0.01F) return;
        Vec3 look = cam.subtract(p).normalize();
        Vec3 right = look.cross(new Vec3(0, 1, 0));
        right = right.lengthSqr() < 1e-4 ? new Vec3(1, 0, 0) : right.normalize();
        Vec3 up = right.cross(look).normalize();
        double cs = Math.cos(spin), sn = Math.sin(spin);
        Vec3 rr = right.scale(cs).add(up.scale(sn)).scale(size), uu = up.scale(cs).subtract(right.scale(sn)).scale(size);
        quad(vc, m, (float) (p.x - rr.x - uu.x), (float) (p.y - rr.y - uu.y), (float) (p.z - rr.z - uu.z), (float) (p.x + rr.x - uu.x), (float) (p.y + rr.y - uu.y), (float) (p.z + rr.z - uu.z),
                (float) (p.x + rr.x + uu.x), (float) (p.y + rr.y + uu.y), (float) (p.z + rr.z + uu.z), (float) (p.x - rr.x + uu.x), (float) (p.y - rr.y + uu.y), (float) (p.z - rr.z + uu.z), 0, 1, 1, 0, r, g, b, a);
    }

    private static void ribbon(VertexConsumer vc, Matrix4f m, Vec3 a, Vec3 b, Vec3 cam, float w, float al, float r, float g, float bl) {
        Vec3 dir = b.subtract(a), view = cam.subtract(a.add(b).scale(0.5));
        Vec3 side = dir.cross(view);
        if (side.lengthSqr() < 1e-6) return;
        side = side.normalize().scale(w);
        quad(vc, m, (float) (a.x - side.x), (float) (a.y - side.y), (float) (a.z - side.z), (float) (a.x + side.x), (float) (a.y + side.y), (float) (a.z + side.z),
                (float) (b.x + side.x), (float) (b.y + side.y), (float) (b.z + side.z), (float) (b.x - side.x), (float) (b.y - side.y), (float) (b.z - side.z), 0, 0, 1, 1, r, g, bl, al);
    }

    private static void quad(VertexConsumer vc, Matrix4f m, float x0, float y0, float z0, float x1, float y1, float z1, float x2, float y2, float z2, float x3, float y3, float z3,
                             float u0, float v0, float u1, float v1, float r, float g, float b, float a) {
        float[][] p = {{x0, y0, z0, u0, v0}, {x1, y1, z1, u1, v0}, {x2, y2, z2, u1, v1}, {x3, y3, z3, u0, v1}};
        for (int pass = 0; pass < 2; pass++)
            for (int i = 0; i < 4; i++) {
                float[] q = p[pass == 0 ? i : 3 - i];
                vc.vertex(m, q[0], q[1], q[2]).color(r, g, b, a).uv(q[3], q[4]).overlayCoords(0, 10).uv2(0xF000F0).normal(0, 1, 0).endVertex();
            }
    }
}
