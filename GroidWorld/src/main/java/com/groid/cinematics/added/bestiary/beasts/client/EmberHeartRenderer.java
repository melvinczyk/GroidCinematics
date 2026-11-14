/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  com.mojang.blaze3d.vertex.PoseStack$Pose
 *  com.mojang.blaze3d.vertex.VertexConsumer
 *  net.minecraft.client.model.Model
 *  net.minecraft.client.model.geom.ModelPart
 *  net.minecraft.client.renderer.MultiBufferSource
 *  net.minecraft.client.renderer.RenderType
 *  net.minecraft.client.renderer.entity.EntityRendererProvider$Context
 *  net.minecraft.client.renderer.entity.MobRenderer
 *  net.minecraft.client.renderer.entity.RenderLayerParent
 *  net.minecraft.client.renderer.entity.layers.RenderLayer
 *  net.minecraft.client.renderer.texture.OverlayTexture
 *  net.minecraft.core.particles.ParticleOptions
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.util.Mth
 *  net.minecraft.util.RandomSource
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.Mob
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.phys.Vec3
 *  org.joml.Matrix4f
 *  org.joml.Vector3f
 */
package com.groid.cinematics.added.bestiary.beasts.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.groid.cinematics.added.bestiary.beasts.BeastFx;
import com.groid.cinematics.added.bestiary.beasts.EmberHeart;
import com.groid.cinematics.added.bestiary.beasts.client.BeastModel;
import com.groid.cinematics.added.bestiary.beasts.client.Fall;
import com.groid.cinematics.added.bestiary.beasts.client.WardShell;
import com.groid.cinematics.added.bestiary.beasts.client.WoundMarks;
import com.groid.cinematics.added.bestiary.beasts.client.Wounds;
import com.groid.cinematics.added.bestiary.v21.Draw;
import com.groid.cinematics.added.bestiary.v21.Vtx;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public class EmberHeartRenderer
extends MobRenderer<EmberHeart, BeastModel<EmberHeart>> {
    private static final String NAME = "ember_heart";
    private static final ResourceLocation TEX = BeastModel.texture("ember_heart");
    private static final RenderType GLOW = RenderType.eyes((ResourceLocation)BeastModel.glowTexture("ember_heart"));
    private static final String[][] CLAWS = new String[][]{{"fore-1", "~107"}, {"fore-1", "~108"}, {"fore-1", "~109"}, {"fore1", "~127"}, {"fore1", "~128"}, {"fore1", "~129"}};
    private static final ResourceLocation BEAM_CORE = BeastModel.texture("beam_core");
    private static final ResourceLocation BEAM_SWIRL = BeastModel.texture("beam_swirl");
    private static final Map<Integer, float[]> MOODS = new HashMap<Integer, float[]>();

    public EmberHeartRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new BeastModel<EmberHeart>(ctx.bakeLayer(BeastModel.layer(NAME)), NAME, EmberHeartRenderer::pose), 2.4f);
        ((BeastModel<EmberHeart>)this.model).settle = EmberHeartRenderer::plant;
        this.addLayer(new Wounds(this, NAME));
        this.addLayer(new WoundMarks(this, NAME));
        this.addLayer(new WardShell(this, 16747056));
        if (BeastModel.glows(NAME)) {
            this.addLayer(new Glow((RenderLayerParent<EmberHeart, BeastModel<EmberHeart>>)this));
        }
    }

    public ResourceLocation getTextureLocation(EmberHeart e) {
        return BeastModel.texture(NAME, BeastModel.stage((LivingEntity)e));
    }

    public void render(EmberHeart e, float yaw, float pt, PoseStack pose, MultiBufferSource buf, int light) {
        ((BeastModel)this.model).partialTick = pt;
        int f = e.fingers();
        for (int i = 0; i < CLAWS.length; ++i) {
            ModelPart bone = ((BeastModel)this.model).bone(CLAWS[i][0]);
            if (bone == null || !bone.hasChild(CLAWS[i][1])) continue;
            bone.getChild((String)EmberHeartRenderer.CLAWS[i][1]).visible = (f & 1 << i) != 0;
        }
        super.render(e, yaw, pt, pose, buf, light);
        Vec3 end = e.beamEnd();
        if (end != null && e.state() == 11 && e.deathTime == 0) {
            this.beam(e, end, pt, pose, buf);
        }
        if (e.tickCount != e.ventShown && e.deathTime == 0 && e.state() != 4) {
            e.ventShown = e.tickCount;
            this.chimney(e, pt);
        }
    }

    private void chimney(EmberHeart e, float pt) {
        List<ModelPart> chain = ((BeastModel)this.model).chain("body");
        if (chain.isEmpty()) {
            return;
        }
        Level level = e.level();
        RandomSource r = level.getRandom();
        Vec3 at = BeastModel.toWorld(((BeastModel)this.model).modelPoint(chain, 0.0f, -56.5f, -0.5f), e.getPosition(pt), Mth.rotLerp((float)pt, (float)e.yBodyRotO, (float)e.yBodyRot));
        boolean asleep = e.asleep();
        if (!asleep && e.tickCount % 2 == 0) {
            level.addParticle((ParticleOptions)BeastFx.FIRE.get().of(0xFFFFFF, 0.75f + r.nextFloat() * 0.35f), at.x + (double)(r.nextFloat() - 0.5f) * 0.35, at.y - 0.1, at.z + (double)(r.nextFloat() - 0.5f) * 0.35, 0.0, 0.035, 0.0);
        }
        if (e.tickCount % (asleep ? 8 : 3) == 0) {
            level.addParticle((ParticleOptions)BeastFx.SMOKE.get().of(4867656, 1.6f), at.x, at.y + 0.5, at.z, (double)(r.nextFloat() - 0.5f) * 0.02, 0.06, (double)(r.nextFloat() - 0.5f) * 0.02);
        }
        if (!asleep && r.nextInt(6) == 0) {
            level.addParticle((ParticleOptions)BeastFx.EMBER.get().of(0xFFFFFF, 1.0f), at.x, at.y + 0.2, at.z, (double)(r.nextFloat() - 0.5f) * 0.06, 0.12, (double)(r.nextFloat() - 0.5f) * 0.06);
        }
    }

    private void beam(EmberHeart e, Vec3 end, float pt, PoseStack pose, MultiBufferSource buf) {
        Vec3 p;
        float bodyYaw = Mth.rotLerp((float)pt, (float)e.yBodyRotO, (float)e.yBodyRot);
        List<ModelPart> chain = ((BeastModel)this.model).chain("body");
        if (chain.isEmpty()) {
            return;
        }
        Vector3f m = ((BeastModel)this.model).modelPoint(chain, 0.0f, -20.9f, -22.6f);
        Vec3 at = e.getPosition(pt);
        Vec3 a = BeastModel.toWorld(m, Vec3.ZERO, bodyYaw);
        Vec3 b = end.subtract(at);
        float age = (float)e.tickCount + pt;
        float pulse = 1.0f + 0.08f * Mth.sin((float)(age * 1.9f));
        EmberHeartRenderer.prism(buf.getBuffer(RenderType.beaconBeam((ResourceLocation)BEAM_CORE, (boolean)false)), pose, a, b, 0.11f * pulse, age * 4.0f, -age * 0.25f, 255, 255, 255, 255);
        ResourceLocation flame = new ResourceLocation("bestiary", "textures/entity/beast/fireball_fire_" + (int)age / 2 % 4 + ".png");
        EmberHeartRenderer.prism(buf.getBuffer(RenderType.entityTranslucentEmissive((ResourceLocation)flame)), pose, a, b, 0.3f * pulse, age * 7.0f, -age * 0.6f, 255, 255, 255, 230);
        EmberHeartRenderer.prism(buf.getBuffer(RenderType.energySwirl((ResourceLocation)BEAM_SWIRL, (float)(-age * 0.02f % 1.0f), (float)(age * 0.05f % 1.0f))), pose, a, b, 0.55f * pulse, -age * 5.0f, 0.0f, 230, 90, 30, 110);
        Vec3 eye = this.entityRenderDispatcher.camera.getPosition().subtract(at);
        VertexConsumer vc = buf.getBuffer(RenderType.lightning());
        Matrix4f mx = pose.last().pose();
        Vec3 d = b.subtract(a);
        double len = d.length();
        Vec3 dir = d.scale(1.0 / len);
        Vec3 u = dir.cross(new Vec3(0.0, 1.0, 0.0));
        if (u.lengthSqr() < 1.0E-4) {
            u = dir.cross(new Vec3(1.0, 0.0, 0.0));
        }
        u = u.normalize();
        Vec3 v = dir.cross(u).normalize();
        int n = Math.max(12, (int)(len * 4.0));
        for (int strand = 0; strand < 3; ++strand) {
            Vec3 prev = null;
            for (int i = 0; i <= n; ++i) {
                double s = (double)i / (double)n;
                double ang = s * len * 1.6 - (double)age * 0.45 + (double)strand * Math.PI * 2.0 / 3.0;
                double rad = 0.42 + 0.06 * Math.sin(s * 9.0 + (double)age * 0.3);
                p = a.add(d.scale(s)).add(u.scale(Math.cos(ang) * rad)).add(v.scale(Math.sin(ang) * rad));
                if (prev != null) {
                    EmberHeartRenderer.glowStrip(vc, mx, eye, prev, p, 0.07f, 1.0f, 0.45f, 0.1f, 0.35f);
                    EmberHeartRenderer.glowStrip(vc, mx, eye, prev, p, 0.025f, 1.0f, 0.85f, 0.45f, 0.95f);
                }
                prev = p;
            }
        }
        for (int k = 0; k < 4; ++k) {
            double s = ((double)age * 0.035 + (double)k / 4.0) % 1.0;
            Vec3 c = a.add(d.scale(s));
            Vec3 prev = null;
            float rr = 0.5f + 0.25f * (float)Math.sin(s * Math.PI);
            for (int i = 0; i <= 16; ++i) {
                double ang = (double)i * Math.PI * 2.0 / 16.0;
                p = c.add(u.scale(Math.cos(ang) * (double)rr)).add(v.scale(Math.sin(ang) * (double)rr));
                if (prev != null) {
                    EmberHeartRenderer.glowStrip(vc, mx, eye, prev, p, 0.04f, 1.0f, 0.6f, 0.2f, 0.7f * (float)Math.sin(s * Math.PI));
                }
                prev = p;
            }
        }
        EmberHeartRenderer.flare(vc, mx, eye, a, 0.7f * pulse, 1.0f, 0.8f, 0.4f);
        EmberHeartRenderer.flare(vc, mx, eye, b, 1.3f * pulse, 1.0f, 0.55f, 0.15f);
    }

    private static void glowStrip(VertexConsumer vc, Matrix4f m, Vec3 eye, Vec3 p, Vec3 q, float w, float r, float g, float b, float al) {
        Vec3 side = q.subtract(p).cross(p.add(q).scale(0.5).subtract(eye)).normalize().scale((double)w);
        if (!Double.isFinite(side.x)) {
            return;
        }
        Vec3[] c = new Vec3[]{p.subtract(side), p.add(side), q.add(side), q.subtract(side)};
        for (int i : new int[]{0, 1, 2, 3, 3, 2, 1, 0}) {
            Vtx.of(vc).addVertex(m, (float)c[i].x, (float)c[i].y, (float)c[i].z).setColor(r, g, b, al).end();
        }
    }

    private static void flare(VertexConsumer vc, Matrix4f m, Vec3 eye, Vec3 c, float size, float r, float g, float b) {
        Vec3 f = c.subtract(eye).normalize();
        Vec3 u = new Vec3(0.0, 1.0, 0.0).cross(f).normalize();
        Vec3 v = f.cross(u).normalize();
        float[][] layers = new float[][]{{1.0f, 0.25f}, {0.6f, 0.35f}, {0.3f, 0.7f}};
        for (int L = 0; L < layers.length; ++L) {
            float rr = size * layers[L][0];
            float al = layers[L][1];
            float k = L == 2 ? 1.0f : 0.0f;
            for (int i = 0; i < 12; ++i) {
                double a0 = (double)i * Math.PI * 2.0 / 12.0;
                double a1 = (double)(i + 1) * Math.PI * 2.0 / 12.0;
                Vec3 p = c.add(u.scale(Math.cos(a0) * (double)rr)).add(v.scale(Math.sin(a0) * (double)rr));
                Vec3 q = c.add(u.scale(Math.cos(a1) * (double)rr)).add(v.scale(Math.sin(a1) * (double)rr));
                for (Vec3 x : new Vec3[]{c, p, q, q, c, q, p, p}) {
                    Vtx.of(vc).addVertex(m, (float)x.x, (float)x.y, (float)x.z).setColor(r + (1.0f - r) * k, g + (1.0f - g) * k, b + (1.0f - b) * k, al).end();
                }
            }
        }
    }

    private static void prism(VertexConsumer vc, PoseStack pose, Vec3 a, Vec3 b, float w, float spin, float scroll, int r, int g, int bl, int al) {
        Vec3 d = b.subtract(a);
        double len = d.length();
        if (len < 0.1) {
            return;
        }
        d = d.scale(1.0 / len);
        Vec3 up = Math.abs(d.y) > 0.9 ? new Vec3(1.0, 0.0, 0.0) : new Vec3(0.0, 1.0, 0.0);
        Vec3 u = d.cross(up).normalize();
        Vec3 v = d.cross(u).normalize();
        double s = Math.toRadians(spin);
        double cs = Math.cos(s);
        double sn = Math.sin(s);
        Vec3 u2 = u.scale(cs).add(v.scale(sn));
        Vec3 v2 = v.scale(cs).subtract(u.scale(sn));
        Vec3[] c = new Vec3[]{u2.add(v2).scale((double)w), u2.subtract(v2).scale((double)w), u2.scale(-1.0).subtract(v2).scale((double)w), v2.subtract(u2).scale((double)w)};
        float v0 = scroll;
        float v1 = scroll + (float)len * 0.5f;
        PoseStack.Pose last = pose.last();
        for (int k = 0; k < 4; ++k) {
            Vec3 p = c[k];
            Vec3 q = c[(k + 1) % 4];
            EmberHeartRenderer.vertex(vc, last, a.add(p), r, g, bl, al, 0.0f, v0);
            EmberHeartRenderer.vertex(vc, last, a.add(q), r, g, bl, al, 1.0f, v0);
            EmberHeartRenderer.vertex(vc, last, b.add(q), r, g, bl, al, 1.0f, v1);
            EmberHeartRenderer.vertex(vc, last, b.add(p), r, g, bl, al, 0.0f, v1);
        }
    }

    private static void vertex(VertexConsumer vc, PoseStack.Pose last, Vec3 p, int r, int g, int b, int a, float u, float v) {
        Vtx.of(vc).addVertex(last, (float)p.x, (float)p.y, (float)p.z).setColor(r, g, b, a).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(0xF000F0).setNormal(last, 0.0f, 1.0f, 0.0f).end();
    }

    protected float getFlipDegrees(EmberHeart e) {
        return 0.0f;
    }

    static void plant(BeastModel<?> m, EmberHeart e, float age, float pt) {
        if (!m.has("body") || e.deathTime > 0 || e.asleep()) {
            return;
        }
        float lowest = -1.0E9f;
        for (BeastModel.Box b : BeastModel.boxes(NAME)) {
            if (!b.bone().startsWith("leg")) continue;
            List<ModelPart> chain = m.chain(b.bone());
            for (int i = 0; i < 8; ++i) {
                lowest = Math.max(lowest, m.modelPoint(chain, b.ox() + (float)((i & 1) == 0 ? 0 : b.sx()), b.oy() + (float)((i & 2) == 0 ? 0 : b.sy()), b.oz() + (float)((i & 4) == 0 ? 0 : b.sz())).y());
            }
        }
        if (lowest < -1.0E8f) {
            return;
        }
        float gap = Mth.clamp((float)(24.0f - lowest), (float)-20.0f, (float)20.0f);
        if (Math.abs(gap) < 0.05f) {
            return;
        }
        for (String bone : new String[]{"body", "leg1", "leg-1"}) {
            m.bone((String)bone).y += gap;
        }
    }

    private static float ease(float x) {
        x = Mth.clamp((float)x, (float)0.0f, (float)1.0f);
        return x * x * (3.0f - 2.0f * x);
    }

    private static void rot(BeastModel<?> m, String b, float x, float y, float z) {
        ModelPart p = m.bone(b);
        if (p == null) {
            return;
        }
        p.xRot += x;
        p.yRot += y;
        p.zRot += z;
    }

    private static void arms(BeastModel<?> m, float raise, float spread, float elbow) {
        EmberHeartRenderer.rot(m, "arm-1", -raise, 0.0f, spread);
        EmberHeartRenderer.rot(m, "arm1", -raise, 0.0f, -spread);
        EmberHeartRenderer.rot(m, "fore-1", -elbow, 0.0f, 0.0f);
        EmberHeartRenderer.rot(m, "fore1", -elbow, 0.0f, 0.0f);
    }

    static void dead(BeastModel<?> m) {
        if (!m.has("body")) {
            return;
        }
        EmberHeartRenderer.rot(m, "body", 1.15f, 0.0f, 0.0f);
        m.bone((String)"body").y += 16.0f;
        m.bone((String)"body").z -= 6.0f;
        EmberHeartRenderer.arms(m, 1.3f, 0.5f, -0.4f);
        EmberHeartRenderer.rot(m, "head", 0.3f, 0.4f, 0.0f);
        EmberHeartRenderer.rot(m, "leg-1", -0.9f, 0.0f, 0.2f);
        EmberHeartRenderer.rot(m, "leg1", -0.7f, 0.0f, -0.15f);
    }

    static void pose(BeastModel<?> m, EmberHeart e, float age, float pt) {
        if (!m.has("body")) {
            return;
        }
        float t = e.time(pt);
        float walk = e.walkAnimation.position(pt);
        float speed = Math.min(1.0f, e.walkAnimation.speed(pt));
        float sw = Mth.sin((float)(walk * 0.5f)) * 0.45f * speed;
        EmberHeartRenderer.rot(m, "leg-1", sw, 0.0f, 0.0f);
        EmberHeartRenderer.rot(m, "leg1", -sw, 0.0f, 0.0f);
        EmberHeartRenderer.rot(m, "arm-1", -sw * 0.7f, 0.0f, 0.0f);
        EmberHeartRenderer.rot(m, "arm1", sw * 0.7f, 0.0f, 0.0f);
        EmberHeartRenderer.rot(m, "body", 0.03f * Mth.sin((float)(age * 0.06f)), 0.0f, 0.04f * sw);
        float step = Mth.abs((float)Mth.sin((float)(walk * 0.5f)));
        m.bone((String)"body").y += (1.0f - step) * 1.6f * speed;
        EmberHeartRenderer.rot(m, "body", 0.05f * step * speed, 0.06f * Mth.sin((float)(walk * 0.5f)) * speed, 0.05f * Mth.sin((float)(walk * 0.5f)) * speed);
        EmberHeartRenderer.rot(m, "head", -0.05f * step * speed, -0.06f * Mth.sin((float)(walk * 0.5f)) * speed, -0.04f * Mth.sin((float)(walk * 0.5f)) * speed);
        EmberHeartRenderer.rot(m, "fore-1", -0.25f * Math.max(0.0f, sw) * speed, 0.0f, 0.0f);
        EmberHeartRenderer.rot(m, "fore1", -0.25f * Math.max(0.0f, -sw) * speed, 0.0f, 0.0f);
        if (e.deathTime > 0) {
            float d = (float)e.deathTime + pt;
            float back = EmberHeartRenderer.ease(d / 8.0f) * (1.0f - EmberHeartRenderer.ease((d - 10.0f) / 8.0f));
            EmberHeartRenderer.rot(m, "body", -0.28f * back, 0.0f, 0.0f);
            EmberHeartRenderer.rot(m, "head", -0.4f * back, 0.0f, 0.0f);
            EmberHeartRenderer.arms(m, 0.35f * back, 0.4f * back, 0.0f);
            float knees = Fall.topple(d, 10.0f, 9.0f);
            float kneel = knees * (1.0f - Fall.slump(d, 30.0f, 12.0f));
            m.bone((String)"body").y += 9.0f * kneel + 1.6f * Fall.shudder(d, 19.0f);
            EmberHeartRenderer.rot(m, "leg-1", -1.3f * kneel, 0.0f, 0.1f * kneel);
            EmberHeartRenderer.rot(m, "leg1", -1.3f * kneel, 0.0f, -0.1f * kneel);
            EmberHeartRenderer.rot(m, "body", 0.05f * Mth.sin((float)((d - 19.0f) * 0.5f)) * knees * (1.0f - Fall.topple(d, 26.0f, 14.0f)), 0.0f, 0.0f);
            float over = Fall.topple(d, 26.0f, 14.0f);
            EmberHeartRenderer.rot(m, "body", 1.15f * over, 0.0f, 0.0f);
            m.bone((String)"body").y += 16.0f * over * (1.0f - kneel * 0.5f) + 2.0f * Fall.shudder(d, 40.0f);
            m.bone((String)"body").z -= 6.0f * over;
            float brace = Fall.slump(d, 28.0f, 10.0f);
            EmberHeartRenderer.arms(m, 1.3f * brace, 0.5f * brace, -0.4f * brace);
            EmberHeartRenderer.rot(m, "arm-1", 0.08f * Fall.shudder(d, 41.0f), 0.0f, 0.0f);
            EmberHeartRenderer.rot(m, "arm1", 0.08f * Fall.shudder(d, 42.0f), 0.0f, 0.0f);
            float head = Fall.slump(d, 34.0f, 10.0f);
            EmberHeartRenderer.rot(m, "head", 0.3f * head + 0.1f * Fall.shudder(d, 43.0f), 0.4f * head, 0.0f);
            float legs = Fall.slump(d, 32.0f, 12.0f);
            EmberHeartRenderer.rot(m, "leg-1", -0.9f * legs, 0.0f, 0.2f * legs);
            EmberHeartRenderer.rot(m, "leg1", -0.7f * legs, 0.0f, -0.15f * legs);
            return;
        }
        if (speed < 0.05f && !e.asleep()) {
            EmberHeartRenderer.rot(m, "body", 0.0f, 0.0f, 0.05f * Mth.sin((float)(age * 0.035f)));
            EmberHeartRenderer.rot(m, "head", 0.0f, 0.35f * Mth.sin((float)(age * 0.017f)), 0.0f);
            EmberHeartRenderer.rot(m, "arm-1", 0.06f * Mth.sin((float)(age * 0.05f)), 0.0f, 0.0f);
            EmberHeartRenderer.rot(m, "arm1", 0.06f * Mth.sin((float)(age * 0.05f + 1.5f)), 0.0f, 0.0f);
            m.bone((String)"body").yScale = 1.0f + 0.015f * Mth.sin((float)(age * 0.09f));
        }
        if (!e.hunting() && !e.asleep() && e.deathTime == 0 && e.state() == 0) {
            boolean wasDown;
            int mood = e.mood();
            float[] r = MOODS.computeIfAbsent(e.getId(), k -> new float[]{mood, mood, -999.0f});
            if (r[0] != (float)mood) {
                r[1] = r[0];
                r[0] = mood;
                r[2] = age;
            }
            if (MOODS.size() > 64) {
                MOODS.keySet().removeIf(id -> id.intValue() != e.getId());
            }
            float since = age - r[2];
            boolean down = mood == 1 || mood == 2;
            boolean bl = wasDown = (int)r[1] == 1 || (int)r[1] == 2;
            float w = down ? (wasDown ? 1.0f : Fall.topple(since, 8.0f, 14.0f)) : (wasDown ? 1.0f - EmberHeartRenderer.ease((since - 6.0f) / 16.0f) : 0.0f);
            float reach = down && !wasDown ? Mth.sin((float)(Mth.clamp((float)(since / 22.0f), (float)0.0f, (float)1.0f) * (float)Math.PI)) : 0.0f;
            float push = !down && wasDown ? Mth.sin((float)(Mth.clamp((float)(since / 20.0f), (float)0.0f, (float)1.0f) * (float)Math.PI)) : 0.0f;
            EmberHeartRenderer.arms(m, 0.6f * reach + 0.5f * push, 0.2f * reach, 0.5f * reach + 0.3f * push);
            EmberHeartRenderer.rot(m, "body", 0.35f * reach + 0.3f * push, 0.0f, 0.0f);
            if (w > 0.0f) {
                float br = Mth.sin((float)(age * 0.07f)) * w;
                m.bone((String)"body").y = m.bone((String)"body").y + (15.0f * w + 0.4f * br + 1.2f * (down && !wasDown ? Fall.shudder(since, 22.0f) : 0.0f));
                m.bone((String)"leg-1").y += 15.0f * w;
                m.bone((String)"leg1").y += 15.0f * w;
                EmberHeartRenderer.rot(m, "body", -0.06f * w + 0.015f * br, 0.0f, 0.0f);
                EmberHeartRenderer.rot(m, "leg-1", -1.48f * w, 0.32f * w, 0.06f * w);
                EmberHeartRenderer.rot(m, "leg1", -1.48f * w, -0.32f * w, -0.06f * w);
                EmberHeartRenderer.arms(m, 0.28f * w, 0.32f * w, 0.42f * w);
                EmberHeartRenderer.rot(m, "head", 0.18f * w, 0.35f * Mth.sin((float)(age * 0.012f)) * w, 0.05f * Mth.sin((float)(age * 0.009f)) * w);
                if (mood == 2 && down) {
                    float c = EmberHeartRenderer.ease((since - 24.0f) / 14.0f) * 1.0f;
                    EmberHeartRenderer.rot(m, "arm1", -1.0f * c, 0.2f * c, 0.25f * c);
                    EmberHeartRenderer.rot(m, "fore1", -1.3f * c, 0.0f, 0.0f);
                    EmberHeartRenderer.rot(m, "body", 0.22f * c, 0.0f, 0.0f);
                    EmberHeartRenderer.rot(m, "head", -0.12f * c, 0.0f, 0.0f);
                }
            } else if (mood == 3) {
                float c = age % 120.0f / 120.0f;
                float s = c < 0.7f ? Mth.sin((float)(c / 0.7f * (float)Math.PI)) : 0.0f;
                EmberHeartRenderer.rot(m, "arm1", -2.6f * s, 0.0f, -0.4f * s);
                EmberHeartRenderer.rot(m, "fore1", -0.9f * s + 0.2f * Mth.sin((float)(age * 0.8f)) * s, 0.0f, 0.0f);
                EmberHeartRenderer.rot(m, "head", 0.3f * s, -0.3f * s, 0.0f);
                EmberHeartRenderer.rot(m, "body", 0.1f * s, 0.0f, -0.1f * s);
            }
        }
        if (e.asleep()) {
            EmberHeartRenderer.rot(m, "body", 0.45f, 0.0f, 0.0f);
            m.bone((String)"body").y += 6.0f;
            EmberHeartRenderer.rot(m, "head", 0.5f, 0.0f, 0.0f);
            EmberHeartRenderer.arms(m, -0.2f, 0.15f, -0.3f);
            return;
        }
        switch (e.state()) {
            case 5: {
                float p = EmberHeartRenderer.ease(t / 40.0f);
                EmberHeartRenderer.rot(m, "body", 0.45f * (1.0f - p) - 0.2f * Mth.sin((float)(p * (float)Math.PI)), 0.0f, 0.0f);
                m.bone((String)"body").y += 6.0f * (1.0f - p);
                EmberHeartRenderer.arms(m, 1.2f * Mth.sin((float)(p * (float)Math.PI)), 0.5f * Mth.sin((float)(p * (float)Math.PI)), 0.0f);
                EmberHeartRenderer.rot(m, "head", -0.5f * Mth.sin((float)(p * (float)Math.PI)), 0.0f, 0.0f);
                break;
            }
            case 1: {
                float up = t < 19.0f ? EmberHeartRenderer.ease(t / 19.0f) : 1.0f - EmberHeartRenderer.ease((t - 24.0f + 5.0f) / 5.0f);
                float down = t < 19.0f ? 0.0f : EmberHeartRenderer.ease((t - 24.0f + 5.0f) / 5.0f) * (1.0f - EmberHeartRenderer.ease((t - 24.0f - 8.0f) / 12.0f));
                EmberHeartRenderer.arms(m, 2.6f * up - 0.4f * down, -0.15f * up, 0.4f * up);
                EmberHeartRenderer.rot(m, "body", -0.25f * up + 0.35f * down, 0.0f, 0.0f);
                break;
            }
            case 2: {
                if (t < 20.0f) {
                    float beat = Mth.sin((float)(t / 20.0f * (float)Math.PI * 4.0f));
                    EmberHeartRenderer.rot(m, "arm-1", -1.0f - 0.35f * Math.max(0.0f, beat), 0.0f, -0.45f);
                    EmberHeartRenderer.rot(m, "arm1", -1.0f - 0.35f * Math.max(0.0f, -beat), 0.0f, 0.45f);
                    EmberHeartRenderer.rot(m, "fore-1", -1.4f, 0.0f, 0.0f);
                    EmberHeartRenderer.rot(m, "fore1", -1.4f, 0.0f, 0.0f);
                    EmberHeartRenderer.rot(m, "body", 0.08f * Math.abs(beat), 0.0f, 0.0f);
                    m.bone((String)"body").y += Math.abs(beat);
                    break;
                }
                float up = EmberHeartRenderer.ease((t - 20.0f) / 8.0f) * (1.0f - EmberHeartRenderer.ease((t - 44.0f) / 14.0f));
                EmberHeartRenderer.arms(m, 2.7f * up, 0.65f * up, 0.25f * up);
                EmberHeartRenderer.rot(m, "head", -0.65f * up, 0.0f, 0.0f);
                EmberHeartRenderer.rot(m, "body", -0.22f * up, 0.0f, 0.0f);
                m.bone((String)"body").y -= 2.0f * up;
                break;
            }
            case 3: {
                float s = EmberHeartRenderer.ease(t / 15.0f) * (1.0f - EmberHeartRenderer.ease((t - 26.0f - 8.0f) / 14.0f));
                EmberHeartRenderer.arms(m, 1.4f * s, 0.9f * s, 0.3f * s);
                EmberHeartRenderer.rot(m, "head", -0.5f * s, 0.0f, 0.0f);
                EmberHeartRenderer.rot(m, "body", -0.2f * s, 0.0f, 0.0f);
                break;
            }
            case 7: {
                float s = EmberHeartRenderer.ease(t / 16.0f) * (1.0f - EmberHeartRenderer.ease((t - 66.0f + 8.0f) / 8.0f));
                EmberHeartRenderer.rot(m, "head", 0.35f * s + 0.04f * Mth.sin((float)(age * 1.3f)) * s, 0.15f * Mth.sin((float)(age * 0.2f)) * s, 0.0f);
                EmberHeartRenderer.rot(m, "body", 0.25f * s, 0.0f, 0.0f);
                EmberHeartRenderer.arms(m, 0.4f * s, 0.6f * s, 0.3f * s);
                break;
            }
            case 8: {
                float up = EmberHeartRenderer.ease(t / 18.0f);
                float down = EmberHeartRenderer.ease((t - 22.0f + 4.0f) / 4.0f);
                float rel = 1.0f - EmberHeartRenderer.ease((t - 50.0f + 10.0f) / 10.0f);
                EmberHeartRenderer.arms(m, (2.4f * up - 2.9f * down) * rel, -0.2f * up * rel, 0.3f * rel);
                EmberHeartRenderer.rot(m, "body", (-0.2f * up + 0.75f * down) * rel, 0.0f, 0.0f);
                m.bone((String)"body").y += 7.0f * down * rel;
                EmberHeartRenderer.rot(m, "leg-1", -1.1f * down * rel, 0.0f, 0.1f * down * rel);
                EmberHeartRenderer.rot(m, "leg1", 0.35f * down * rel, 0.0f, 0.0f);
                EmberHeartRenderer.rot(m, "head", -0.3f * down * rel, 0.0f, 0.0f);
                if (!(down > 0.9f)) break;
                m.bone((String)"body").x += 0.25f * Mth.sin((float)(age * 2.1f)) * rel;
                break;
            }
            case 6: {
                float s = EmberHeartRenderer.ease(t / 12.0f) * (1.0f - EmberHeartRenderer.ease((t - 80.0f + 12.0f) / 12.0f));
                float heave = t > 16.0f ? Mth.sin((float)((t - 16.0f) * 0.45f)) : 0.0f;
                EmberHeartRenderer.rot(m, "body", (0.75f + 0.06f * heave) * s, 0.0f, 0.0f);
                m.bone((String)"body").y += (5.0f + heave) * s;
                EmberHeartRenderer.rot(m, "head", 0.45f * s, 0.0f, 0.0f);
                EmberHeartRenderer.arms(m, 0.9f * s, -0.55f * s, 1.3f * s);
                EmberHeartRenderer.rot(m, "leg-1", -0.5f * s, 0.0f, 0.1f * s);
                EmberHeartRenderer.rot(m, "leg1", -0.5f * s, 0.0f, -0.1f * s);
                m.bone((String)"body").xScale = m.bone((String)"body").zScale = 1.0f + 0.05f * heave * s;
                break;
            }
            case 9: {
                float in = EmberHeartRenderer.ease(t / 14.0f);
                float out = 1.0f - EmberHeartRenderer.ease((t - 14.0f) / 14.0f);
                if (t < 14.0f) {
                    EmberHeartRenderer.rot(m, "body", 0.0f, (float)(-Math.PI) * in, 0.08f * in);
                    EmberHeartRenderer.rot(m, "arm1", -1.2f * in, 0.0f, 1.4f * in);
                    EmberHeartRenderer.rot(m, "fore1", -0.3f * in, 0.0f, 0.0f);
                    EmberHeartRenderer.rot(m, "head", 0.0f, -0.5f * in, 0.0f);
                    break;
                }
                EmberHeartRenderer.rot(m, "body", 0.0f, 0.25f * out, 0.0f);
                EmberHeartRenderer.rot(m, "arm1", -1.2f * out, 0.0f, 1.4f * out);
                EmberHeartRenderer.rot(m, "head", 0.1f * out, 0.0f, 0.0f);
                break;
            }
            case 10: {
                float crouch = EmberHeartRenderer.ease(t / 24.0f) * (1.0f - EmberHeartRenderer.ease((t - 24.0f - 30.0f) / 12.0f));
                boolean running = t >= 24.0f && t < 54.0f;
                float stride = running ? Mth.sin((float)(age * 0.9f)) : 0.0f;
                EmberHeartRenderer.rot(m, "body", 0.55f * crouch, 0.0f, 0.06f * stride);
                m.bone((String)"body").y += 3.0f * crouch;
                EmberHeartRenderer.rot(m, "head", -0.35f * crouch, 0.0f, 0.0f);
                EmberHeartRenderer.arms(m, -0.7f * crouch, 0.35f * crouch, 0.4f * crouch);
                EmberHeartRenderer.rot(m, "leg-1", 0.7f * stride - 0.2f * crouch, 0.0f, 0.0f);
                EmberHeartRenderer.rot(m, "leg1", -0.7f * stride - 0.2f * crouch, 0.0f, 0.0f);
                if (running || !(t < 24.0f)) break;
                m.bone((String)"body").x += 0.3f * Mth.sin((float)(age * 1.7f)) * crouch;
                break;
            }
            case 11: {
                boolean firing;
                float s = EmberHeartRenderer.ease(t / 14.0f) * (1.0f - EmberHeartRenderer.ease((t - 112.0f + 14.0f) / 14.0f));
                boolean bl = firing = t >= 34.0f && t < 94.0f;
                float shake = firing ? 0.03f * Mth.sin((float)(age * 2.3f)) : (t < 34.0f ? 0.015f * Mth.sin((float)(age * 3.1f)) * t / 34.0f : 0.0f);
                EmberHeartRenderer.rot(m, "body", (-0.3f + shake) * s, 0.0f, 0.0f);
                EmberHeartRenderer.rot(m, "head", -0.5f * s, 0.0f, 0.0f);
                EmberHeartRenderer.arms(m, -0.55f * s, 1.05f * s, 0.7f * s);
                EmberHeartRenderer.rot(m, "leg-1", 0.25f * s, 0.0f, 0.08f * s);
                EmberHeartRenderer.rot(m, "leg1", -0.2f * s, 0.0f, -0.08f * s);
                break;
            }
            case 12: {
                float up = EmberHeartRenderer.ease(t / 14.0f) * (1.0f - EmberHeartRenderer.ease((t - 14.0f) / 8.0f));
                float down = EmberHeartRenderer.ease((t - 16.0f) / 6.0f) * (1.0f - EmberHeartRenderer.ease((t - 120.0f + 16.0f) / 16.0f));
                EmberHeartRenderer.arms(m, -1.9f * up + 0.4f * down, 0.3f * up, 0.6f * down);
                EmberHeartRenderer.rot(m, "body", 0.45f * down - 0.15f * up, 0.0f, 0.0f);
                m.bone((String)"body").y += 6.0f * down;
                EmberHeartRenderer.rot(m, "head", 0.2f * down - 0.3f * up, 0.0f, 0.0f);
                break;
            }
            case 13: {
                float s = EmberHeartRenderer.ease(t / 10.0f) * (1.0f - EmberHeartRenderer.ease((t - 44.0f + 10.0f) / 10.0f));
                EmberHeartRenderer.rot(m, "body", 0.35f * s, 0.0f, 0.0f);
                EmberHeartRenderer.arms(m, -0.3f * s, 0.9f * s, 0.2f * s);
                EmberHeartRenderer.rot(m, "head", 0.3f * s, 0.0f, 0.0f);
                m.bone((String)"body").x += 0.2f * Mth.sin((float)(age * 2.1f)) * s;
                break;
            }
            case 4: {
                float s = EmberHeartRenderer.ease(t / 10.0f) * (1.0f - EmberHeartRenderer.ease((t - 80.0f + 10.0f) / 10.0f));
                float breath = Mth.sin((float)(age * 0.12f));
                m.bone((String)"body").y += 9.0f * s;
                EmberHeartRenderer.rot(m, "body", (0.3f + 0.03f * breath) * s, 0.0f, 0.05f * s);
                EmberHeartRenderer.rot(m, "leg-1", -1.3f * s, 0.1f * s, 0.0f);
                EmberHeartRenderer.rot(m, "leg1", -1.3f * s, -0.1f * s, 0.0f);
                EmberHeartRenderer.arms(m, -0.15f * s, 0.25f * s, -0.15f * s);
                EmberHeartRenderer.rot(m, "head", 0.6f * s, 0.0f, 0.1f * s);
                m.bone((String)"body").yScale = 1.0f + 0.02f * breath * s;
                break;
            }
        }
    }

    private static final class Glow
    extends RenderLayer<EmberHeart, BeastModel<EmberHeart>> {
        Glow(RenderLayerParent<EmberHeart, BeastModel<EmberHeart>> parent) {
            super(parent);
        }

        public void render(PoseStack pose, MultiBufferSource buf, int light, EmberHeart e, float limbSwing, float limbAmount, float pt, float age, float yaw, float pitch) {
            if (e.isInvisible()) {
                return;
            }
            float k = e.state() == 4 ? 0.3f : (e.asleep() ? 0.45f + 0.1f * Mth.sin((float)(age * 0.05f)) : (e.state() == 11 ? 1.0f : 0.85f + 0.15f * Mth.sin((float)(age * 0.2f))));
            int c = 0xFF000000 | (int)(255.0f * k) << 16 | (int)(255.0f * k) << 8 | (int)(255.0f * k);
            Draw.model((Model)this.getParentModel(), pose, buf.getBuffer(RenderType.eyes((ResourceLocation)BeastModel.glowTexture(EmberHeartRenderer.NAME, BeastModel.stage((LivingEntity)e)))), 0xF00000, OverlayTexture.NO_OVERLAY, c);
        }
    }
}

