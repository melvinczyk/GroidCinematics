/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  com.mojang.blaze3d.vertex.VertexConsumer
 *  com.mojang.math.Axis
 *  net.minecraft.client.model.Model
 *  net.minecraft.client.model.geom.ModelPart
 *  net.minecraft.client.renderer.LevelRenderer
 *  net.minecraft.client.renderer.MultiBufferSource
 *  net.minecraft.client.renderer.RenderType
 *  net.minecraft.client.renderer.entity.EntityRendererProvider$Context
 *  net.minecraft.client.renderer.entity.MobRenderer
 *  net.minecraft.client.renderer.entity.RenderLayerParent
 *  net.minecraft.client.renderer.entity.layers.RenderLayer
 *  net.minecraft.client.renderer.texture.OverlayTexture
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.util.Mth
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.Mob
 *  net.minecraft.world.phys.AABB
 *  net.minecraftforge.entity.PartEntity
 */
package com.groid.cinematics.added.bestiary.beasts.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.groid.cinematics.added.bestiary.beasts.DeepMother;
import com.groid.cinematics.added.bestiary.beasts.client.BeastModel;
import com.groid.cinematics.added.bestiary.beasts.client.Blend;
import com.groid.cinematics.added.bestiary.beasts.client.WardShell;
import com.groid.cinematics.added.bestiary.beasts.client.WoundMarks;
import com.groid.cinematics.added.bestiary.beasts.client.Wounds;
import com.groid.cinematics.added.bestiary.v21.Draw;
import java.lang.invoke.StringConcatFactory;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.entity.PartEntity;

public class DeepMotherRenderer
extends MobRenderer<DeepMother, BeastModel<DeepMother>> {
    private static final String NAME = "deep_mother";
    private static final ResourceLocation TEX = BeastModel.texture("deep_mother");
    private static final RenderType GLOW = RenderType.eyes((ResourceLocation)BeastModel.glowTexture("deep_mother"));
    private static final int ARMS = 8;
    private final Map<Integer, float[]> lean = new HashMap<Integer, float[]>();
    private static final Map<Integer, float[]> drag = new HashMap<Integer, float[]>();

    public DeepMotherRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new BeastModel<DeepMother>(ctx.bakeLayer(BeastModel.layer(NAME)), NAME, DeepMotherRenderer::pose), 0.0f);
        this.addLayer(new Wounds(this, NAME));
        this.addLayer(new WoundMarks(this, NAME));
        this.addLayer(new WardShell(this, 4251840));
        if (BeastModel.glows(NAME)) {
            this.addLayer(new Glow((RenderLayerParent<DeepMother, BeastModel<DeepMother>>)this));
        }
    }

    public ResourceLocation getTextureLocation(DeepMother e) {
        return BeastModel.texture(NAME, BeastModel.stage((LivingEntity)e));
    }

    public void render(DeepMother e, float yaw, float pt, PoseStack pose, MultiBufferSource buf, int light) {
        ((BeastModel)this.model).partialTick = pt;
        super.render(e, yaw, pt, pose, buf, light);
        if (e.hasCustomName() && "hitbox".equals(e.getCustomName().getString())) {
            VertexConsumer lines = buf.getBuffer(RenderType.lines());
            LevelRenderer.renderLineBox((PoseStack)pose, (VertexConsumer)lines, (AABB)e.getBoundingBox().move(-e.getX(), -e.getY(), -e.getZ()), (float)1.0f, (float)1.0f, (float)0.0f, (float)1.0f);
            if (e.getParts() != null) {
                for (PartEntity<?> p : e.getParts()) {
                    LevelRenderer.renderLineBox((PoseStack)pose, (VertexConsumer)lines, (AABB)p.getBoundingBox().move(-e.getX(), -e.getY(), -e.getZ()), (float)0.0f, (float)1.0f, (float)1.0f, (float)1.0f);
                }
            }
        }
    }

    protected void setupRotations(DeepMother e, PoseStack pose, float bob, float yaw, float pt) {
        float scale = 1.0f;
        super.setupRotations(e, pose, bob, yaw, pt);
        float[] l = this.lean.computeIfAbsent(e.getId(), k -> new float[1]);
        float sp = (float)Math.sqrt(Mth.square((double)(e.getX() - e.xo)) + Mth.square((double)(e.getY() - e.yo)) + Mth.square((double)(e.getZ() - e.zo)));
        l[0] = Mth.lerp((float)0.05f, (float)l[0], (float)Mth.clamp((float)(sp / 0.3f), (float)0.0f, (float)1.0f));
        if (this.lean.size() > 32) {
            this.lean.clear();
        }
        pose.translate(0.0, 2.6, 0.0);
        pose.mulPose(Axis.XP.rotationDegrees(-(l[0] * 70.0f) - e.getXRot() * 0.6f));
        pose.translate(0.0, -2.6, 0.0);
        e.lean = l[0];
        ((BeastModel)this.model).leanDeg = -(l[0] * 70.0f) - e.getXRot() * 0.6f;
        ((BeastModel)this.model).leanAt = 2.6f;
    }

    protected float getFlipDegrees(DeepMother e) {
        return 0.0f;
    }

    private static float ease(float x) {
        x = Mth.clamp((float)x, (float)0.0f, (float)1.0f);
        return x * x * (3.0f - 2.0f * x);
    }

    private static int segs(BeastModel<?> m, int k) {
        int n = 0;
        while (m.has("t" + k + "_" + n)) {
            ++n;
        }
        return n;
    }

    private static void arm(BeastModel<?> m, int k, float per, float wave, float age) {
        int n = DeepMotherRenderer.segs(m, k);
        for (int i = 0; i < n; ++i) {
            ModelPart p = m.bone("t" + k + "_" + i);
            p.xRot += per + wave * Mth.sin((float)(age * 0.11f + (float)k * 1.3f - (float)i * 0.6f));
            p.zRot += wave * 0.6f * Mth.sin((float)(age * 0.08f + (float)k * 0.7f - (float)i * 0.5f));
        }
    }

    static void dead(BeastModel<?> m) {
        if (!m.has("body")) {
            return;
        }
        m.bone((String)"body").y += 24.0f;
        for (int k = 0; k < 8; ++k) {
            DeepMotherRenderer.arm(m, k, 0.16f, 0.0f, 0.0f);
        }
    }

    static void pose(BeastModel<?> m, DeepMother e, float age, float pt) {
        float go;
        if (!m.has("body")) {
            return;
        }
        float t = e.time(pt);
        ModelPart body = m.bone("body");
        body.y += Mth.sin((float)(age * 0.06f)) * 1.2f;
        float sink = 0.0f;
        float front = 0.0f;
        float reach = 0.0f;
        float all = 0.0f;
        float sweep = 0.0f;
        float lift = 0.0f;
        float clap = 0.0f;
        if (!e.hunting() && e.deathTime == 0 && e.state() == 0) {
            for (int k = 0; k < 8; ++k) {
                DeepMotherRenderer.arm(m, k, 0.05f, 0.04f, age * 0.6f);
            }
            if (e.mood() == 3) {
                float c = age % 160.0f / 160.0f;
                float s = c < 0.6f ? Mth.sin((float)(c / 0.6f * (float)Math.PI)) : 0.0f;
                DeepMotherRenderer.arm(m, 0, -0.13f * s, 0.0f, age);
            }
            return;
        }
        if (e.deathTime > 0) {
            float dt = (float)e.deathTime + pt;
            float d = DeepMotherRenderer.ease(dt / 60.0f);
            float speed = Mth.sin((float)(Mth.clamp((float)(dt / 60.0f), (float)0.0f, (float)1.0f) * (float)Math.PI));
            sink = d * 1.5f;
            for (int k = 0; k < 8; ++k) {
                DeepMotherRenderer.arm(m, k, 0.16f * d - 0.22f * speed, 0.05f * (1.0f - d), age);
            }
            body.xRot += 0.15f * speed;
            body.y += sink * 16.0f;
            return;
        }
        float spent = Blend.of((Entity)e, 0, e.dazed(), 0.8f);
        if (spent > 0.0f) {
            body.y += (16.0f + Mth.sin((float)(age * 0.05f)) * 1.5f) * spent;
            body.yScale = Mth.lerp((float)spent, (float)body.yScale, (float)0.9f);
            body.xScale = body.zScale = Mth.lerp((float)spent, (float)body.xScale, (float)1.06f);
            body.xRot += 0.12f * spent;
            if (spent >= 1.0f) {
                for (int k = 0; k < 8; ++k) {
                    DeepMotherRenderer.arm(m, k, 0.1f, 0.03f, age * 0.5f);
                }
                return;
            }
        }
        all = 0.12f * e.lean;
        if (e.state() == 13) {
            float back = DeepMotherRenderer.ease(t / 16.0f);
            go = DeepMotherRenderer.ease((t - 16.0f) / 4.0f) * (1.0f - DeepMotherRenderer.ease((t - 16.0f - 14.0f) / 14.0f));
            all += -0.16f * back * (1.0f - go) + 0.22f * go;
            body.xScale = body.zScale = 1.0f + 0.12f * back * (1.0f - go);
            body.yScale = 1.0f - 0.08f * back * (1.0f - go) + 0.08f * go;
        }
        switch (e.state()) {
            case 1: {
                float wind = DeepMotherRenderer.ease(t / 22.0f);
                float lash = DeepMotherRenderer.ease((t - 26.0f + 4.0f) / 4.0f);
                float back = DeepMotherRenderer.ease((t - 26.0f - 2.0f) / 14.0f);
                float a = t < 22.0f ? wind : 1.0f - lash;
                front = -0.42f * a + 0.5f * lash * (1.0f - back);
                all = -0.05f * a + 0.06f * lash * (1.0f - back);
                body.xRot += -0.35f * a + 0.4f * lash * (1.0f - back);
                body.yScale = 1.0f + 0.08f * a - 0.06f * lash * (1.0f - back);
                body.xScale = body.zScale = 1.0f - 0.04f * a + 0.06f * lash * (1.0f - back);
                break;
            }
            case 14: {
                float wind = DeepMotherRenderer.ease(t / 20.0f);
                float lash = DeepMotherRenderer.ease((t - 24.0f + 4.0f) / 4.0f);
                float back = DeepMotherRenderer.ease((t - 24.0f - 2.0f) / 16.0f);
                float a = t < 20.0f ? wind : 1.0f - lash;
                front = -0.55f * a + 0.6f * lash * (1.0f - back);
                all = -0.06f * a + 0.05f * lash * (1.0f - back);
                body.xRot += -0.5f * a + 0.45f * lash * (1.0f - back);
                body.y -= 10.0f * (a + lash * (1.0f - back));
                body.yScale = 1.0f + 0.1f * a - 0.05f * lash * (1.0f - back);
                break;
            }
            case 15: {
                float open = t < 14.0f ? DeepMotherRenderer.ease(t / 14.0f) : 1.0f - DeepMotherRenderer.ease((t - 16.0f + 2.0f) / 3.0f);
                float shut = DeepMotherRenderer.ease((t - 16.0f + 2.0f) / 3.0f) * (1.0f - DeepMotherRenderer.ease((t - 16.0f - 6.0f) / 10.0f));
                clap = -1.0f * open + 0.9f * shut;
                body.xRot += 0.15f * open;
                body.xScale = body.zScale = 1.0f + 0.06f * open - 0.04f * shut;
                break;
            }
            case 2: {
                float out = t < 20.0f ? DeepMotherRenderer.ease(t / 20.0f) : 1.0f - DeepMotherRenderer.ease((t - 70.0f + 12.0f) / 12.0f);
                float hold = t >= 20.0f ? DeepMotherRenderer.ease((t - 20.0f) / 6.0f) * (1.0f - DeepMotherRenderer.ease((t - 70.0f + 12.0f) / 12.0f)) : 0.0f;
                reach = out;
                front = -0.08f * out + 0.14f * hold + 0.03f * hold * Mth.sin((float)(age * 0.6f));
                all = 0.05f * hold;
                body.xRot += 0.25f * out - 0.1f * hold;
                body.y -= 6.0f * out;
                break;
            }
            case 3: {
                float s;
                body.xScale = body.zScale = (s = 1.0f + 0.15f * Mth.sin((float)(Mth.clamp((float)(t / 36.0f), (float)0.0f, (float)1.0f) * (float)Math.PI)));
                break;
            }
            case 6: {
                float fill = DeepMotherRenderer.ease(t / 18.0f);
                float end = DeepMotherRenderer.ease((t - 46.0f + 6.0f) / 6.0f);
                float throb = t >= 18.0f ? 0.5f + 0.5f * Mth.sin((float)((t - 18.0f) * 0.9f)) : 0.0f;
                float s = fill * (1.0f - end);
                body.xScale = body.zScale = 1.0f + 0.16f * s - 0.1f * throb * (1.0f - end);
                body.yScale = 1.0f - 0.06f * s + 0.05f * throb * (1.0f - end);
                body.xRot += 0.3f * s;
                front = -0.16f * s;
                all = 0.08f * s;
                break;
            }
            case 7: {
                body.yRot += t * 0.08f;
                break;
            }
            case 8: {
                float tell = DeepMotherRenderer.ease(t / 17.0f);
                go = DeepMotherRenderer.ease((t - 20.0f + 3.0f) / 5.0f);
                float back = DeepMotherRenderer.ease((t - 20.0f - 4.0f) / 12.0f);
                sweep = t < 17.0f ? -1.1f * tell : -1.1f + 2.4f * go - 1.3f * back;
                lift = t < 17.0f ? -0.14f * tell : -0.14f + 0.18f * go - 0.04f * back;
                body.yRot += -0.35f * tell + 0.8f * go - 0.45f * back;
                body.zRot += 0.12f * (go - back) - 0.06f * tell;
                all = -0.03f * tell;
                break;
            }
            case 9: {
                float u;
                float fill = DeepMotherRenderer.ease(t / 14.0f) * (1.0f - DeepMotherRenderer.ease((t - 44.0f + 8.0f) / 8.0f));
                float pump = 0.0f;
                for (int k = 0; k < 3; ++k) {
                    u = t - 16.0f - (float)(k * 6);
                    if (!(u >= 0.0f) || !(u < 6.0f)) continue;
                    pump = Math.max(pump, Mth.sin((float)(u / 6.0f * (float)Math.PI)));
                }
                body.xScale = body.zScale = 1.0f + 0.16f * fill - 0.12f * pump;
                body.yScale = 1.0f + 0.06f * pump;
                body.xRot += -0.12f * fill + 0.16f * pump;
                break;
            }
            case 10: {
                float down = DeepMotherRenderer.ease(t / 14.0f) * (1.0f - DeepMotherRenderer.ease((t - 64.0f + 12.0f) / 12.0f));
                all = 0.14f * down;
                body.y += 14.0f * down;
                body.xRot += 0.1f * down;
                break;
            }
            case 11: {
                float u;
                float up = DeepMotherRenderer.ease(t / 12.0f) * (1.0f - DeepMotherRenderer.ease((t - 58.0f + 10.0f) / 10.0f));
                float beat = 0.0f;
                for (int k = 0; k < 4; ++k) {
                    u = t - 12.0f - (float)(k * 10);
                    if (!(u >= 0.0f) || !(u < 8.0f)) continue;
                    beat = Math.max(beat, Mth.sin((float)(u / 8.0f * (float)Math.PI)));
                }
                front = -0.24f * up + 0.2f * beat;
                body.y -= 10.0f * up;
                body.xRot += -0.1f * up;
                body.xScale = body.zScale = 1.0f + 0.06f * up;
                break;
            }
            case 12: {
                float rise = DeepMotherRenderer.ease(t / 26.0f);
                float fall = DeepMotherRenderer.ease((t - 26.0f + 2.0f) / 5.0f);
                float rest = DeepMotherRenderer.ease((t - 26.0f - 10.0f) / 28.0f);
                float h = t < 24.0f ? rise : 1.0f - fall;
                body.y -= 46.0f * h - 12.0f * fall * (1.0f - rest);
                all = -0.16f * h + 0.22f * fall * (1.0f - rest);
                body.xRot += -0.18f * h;
                break;
            }
            case 4: {
                sink = DeepMotherRenderer.ease(t / 26.0f) * 5.0f;
                break;
            }
            case 5: {
                sink = (1.0f - DeepMotherRenderer.ease(t / 14.0f)) * 5.0f;
                break;
            }
        }
        body.y += sink * 16.0f;
        for (int k = 0; k < 8; ++k) {
            boolean f;
            boolean bl = f = k == 0 || k == 7;
            if (f && front != 0.0f) {
                DeepMotherRenderer.arm(m, k, front + all, 0.03f, age);
                continue;
            }
            if (f && reach > 0.0f) {
                DeepMotherRenderer.arm(m, k, 0.1f * reach - 0.02f + all, 0.04f * (1.0f - reach), age);
                continue;
            }
            if (k == 1 && (sweep != 0.0f || lift != 0.0f)) {
                DeepMotherRenderer.arm(m, k, lift + all, 0.02f, age);
                m.bone((String)"t1_0").yRot += sweep;
                continue;
            }
            if ((k == 1 || k == 6) && clap != 0.0f) {
                DeepMotherRenderer.arm(m, k, 0.05f + all, 0.02f, age);
                m.bone(("t" + ((int)k) + "_0")).yRot = m.bone(("t" + ((int)k) + "_0")).yRot + (k == 1 ? -clap : clap);
                continue;
            }
            DeepMotherRenderer.arm(m, k, all, f ? 0.06f : 0.09f, age);
        }
        DeepMotherRenderer.swim(m, e, age, pt);
    }

    private static void swim(BeastModel<?> m, DeepMother e, float age, float pt) {
        float[] d = drag.computeIfAbsent(e.getId(), k -> new float[]{0.0f, 0.0f, age, Mth.rotLerp((float)pt, (float)e.yBodyRotO, (float)e.yBodyRot)});
        if (drag.size() > 32) {
            drag.clear();
        }
        float yaw = Mth.rotLerp((float)pt, (float)e.yBodyRotO, (float)e.yBodyRot);
        float dt = Mth.clamp((float)(age - d[2]), (float)0.0f, (float)2.0f);
        float turn = Mth.wrapDegrees((float)(yaw - d[3])) * ((float)Math.PI / 180);
        d[2] = age;
        d[3] = yaw;
        d[1] = d[1] + (-turn * 2.5f - d[0] * 0.12f * dt - d[1] * 0.18f * dt);
        d[0] = Mth.clamp((float)(d[0] + d[1] * dt), (float)-0.9f, (float)0.9f);
        float c = age * 0.04f % 1.0f;
        float jet = e.lean;
        float pump = c < 0.3f ? DeepMotherRenderer.ease(c / 0.3f) : 1.0f - DeepMotherRenderer.ease((c - 0.3f) / 0.7f);
        for (int k2 = 0; k2 < 8; ++k2) {
            int n = DeepMotherRenderer.segs(m, k2);
            for (int i = 0; i < n; ++i) {
                ModelPart p = m.bone("t" + k2 + "_" + i);
                float along = ((float)i + 1.0f) / (float)n;
                p.yRot += d[0] * along * 0.35f;
                p.xRot -= jet * (0.06f + 0.05f * pump) * along;
            }
        }
    }

    private static final class Glow
    extends RenderLayer<DeepMother, BeastModel<DeepMother>> {
        Glow(RenderLayerParent<DeepMother, BeastModel<DeepMother>> parent) {
            super(parent);
        }

        public void render(PoseStack pose, MultiBufferSource buf, int light, DeepMother e, float limbSwing, float limbAmount, float pt, float age, float yaw, float pitch) {
            if (e.isInvisible()) {
                return;
            }
            Draw.model((Model)this.getParentModel(), pose, buf.getBuffer(RenderType.eyes((ResourceLocation)BeastModel.glowTexture(DeepMotherRenderer.NAME, BeastModel.stage((LivingEntity)e)))), 0xF00000, OverlayTexture.NO_OVERLAY, -1);
        }
    }
}

