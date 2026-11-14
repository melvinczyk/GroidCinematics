/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  net.minecraft.client.model.Model
 *  net.minecraft.client.model.geom.ModelPart
 *  net.minecraft.client.renderer.MultiBufferSource
 *  net.minecraft.client.renderer.RenderType
 *  net.minecraft.client.renderer.entity.EntityRendererProvider$Context
 *  net.minecraft.client.renderer.entity.MobRenderer
 *  net.minecraft.client.renderer.entity.RenderLayerParent
 *  net.minecraft.client.renderer.entity.layers.RenderLayer
 *  net.minecraft.client.renderer.texture.OverlayTexture
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.util.Mth
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.Mob
 */
package com.groid.cinematics.added.bestiary.beasts.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.groid.cinematics.added.bestiary.beasts.SandMaw;
import com.groid.cinematics.added.bestiary.beasts.client.BeastModel;
import com.groid.cinematics.added.bestiary.beasts.client.Fall;
import com.groid.cinematics.added.bestiary.beasts.client.WoundMarks;
import com.groid.cinematics.added.bestiary.beasts.client.Wounds;
import com.groid.cinematics.added.bestiary.v21.Draw;
import java.lang.invoke.StringConcatFactory;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;

public class SandMawRenderer
extends MobRenderer<SandMaw, BeastModel<SandMaw>> {
    private static final String NAME = "sand_maw";
    static final int SEGS = 11;
    static final float[] REAR = new float[]{-8.0f, -7.0f, -5.0f, -2.0f, 3.0f, 9.0f, 14.0f, 18.0f, 20.0f, 20.0f, 18.0f};
    static final float[] BACK = new float[]{-12.0f, -12.0f, -10.0f, -8.0f, -6.0f, -3.0f, 0.0f, 6.0f, 10.0f, 12.0f, 12.0f};
    static final float[] DOWN = new float[]{0.0f, 4.0f, 9.0f, 14.0f, 20.0f, 25.0f, 28.0f, 28.0f, 26.0f, 22.0f, 18.0f};
    static final float JAW_REST = 12.0f;
    private static final ResourceLocation TEX = BeastModel.texture("sand_maw");
    private static final RenderType GLOW = RenderType.eyes((ResourceLocation)BeastModel.glowTexture("sand_maw"));

    public SandMawRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new BeastModel<SandMaw>(ctx.bakeLayer(BeastModel.layer(NAME)), NAME, SandMawRenderer::pose), 2.0f);
        ((BeastModel)this.model).follow = 0.45f;
        ((BeastModel)this.model).lag("seg", 0.6f, 0.04f).lag("jaw", 0.55f, 0.0f).lag("tail", 0.5f, 0.06f);
        this.addLayer(new Wounds(this, NAME));
        this.addLayer(new WoundMarks(this, NAME));
        if (BeastModel.glows(NAME)) {
            this.addLayer(new Glow((RenderLayerParent<SandMaw, BeastModel<SandMaw>>)this));
        }
    }

    public ResourceLocation getTextureLocation(SandMaw e) {
        return BeastModel.texture(NAME, BeastModel.stage((LivingEntity)e));
    }

    public void render(SandMaw e, float yaw, float pt, PoseStack pose, MultiBufferSource buf, int light) {
        ((BeastModel)this.model).partialTick = pt;
        this.shadowRadius = e.underground() ? 0.0f : 2.0f;
        super.render(e, yaw, pt, pose, buf, light);
    }

    protected float getFlipDegrees(SandMaw e) {
        return 0.0f;
    }

    private static float ease(float x) {
        x = Mth.clamp((float)x, (float)0.0f, (float)1.0f);
        return x * x * (3.0f - 2.0f * x);
    }

    private static void bend(BeastModel<?> m, float[] a, float[] b, float t, float sway, float age) {
        for (int k = 0; k < 11; ++k) {
            ModelPart s = m.bone("seg" + k);
            if (s == null) continue;
            float deg = Mth.lerp((float)t, (float)a[k], (float)b[k]) + sway * Mth.sin((float)(age * 0.12f - (float)k * 0.5f));
            s.xRot += deg * ((float)Math.PI / 180);
            s.zRot += sway * 0.4f * Mth.sin((float)(age * 0.09f - (float)k * 0.7f)) * ((float)Math.PI / 180);
        }
    }

    private static void jaw(BeastModel<?> m, float deg) {
        float d = (deg - 12.0f) * ((float)Math.PI / 180);
        if (m.has("jaw0")) {
            m.bone((String)"jaw0").zRot += d;
        }
        if (m.has("jaw1")) {
            m.bone((String)"jaw1").zRot -= d;
        }
        if (m.has("jaw2")) {
            m.bone((String)"jaw2").xRot += d;
        }
        if (m.has("jaw3")) {
            m.bone((String)"jaw3").xRot -= d;
        }
    }

    private static void sink(BeastModel<?> m, float blocks) {
        m.bone((String)"seg0").y += blocks * 16.0f;
    }

    static void dead(BeastModel<?> m) {
        if (!m.has("seg0")) {
            return;
        }
        ModelPart s0 = m.bone("seg0");
        s0.xRot += 1.5707964f;
        s0.z += 50.0f;
        s0.y -= 16.0f;
        for (int k = 1; k < 11; ++k) {
            m.bone(("seg" + ((int)k) + "")).zRot = m.bone(("seg" + ((int)k) + "")).zRot + (float)(k < 6 ? 6 : -9) * ((float)Math.PI / 180);
        }
        SandMawRenderer.jaw(m, 38.0f);
    }

    static void pose(BeastModel<?> m, SandMaw e, float age, float pt) {
        if (!m.has("seg0")) {
            return;
        }
        float t = e.time(pt);
        float breathe = 4.0f * Mth.sin((float)(age * 0.15f));
        int k = 0;
        while (m.has("tail" + k)) {
            ModelPart tl = m.bone("tail" + k);
            tl.xRot += (0.05f + 0.03f * (float)k) * Mth.sin((float)(age * 0.11f - (float)k * 0.7f));
            tl.zRot += (0.06f + 0.04f * (float)k) * Mth.sin((float)(age * 0.09f - (float)k * 0.9f + 1.3f));
            ++k;
        }
        if (m.has("grinder") && e.deathTime == 0) {
            int st = e.state();
            float spin = st == 3 || st == 7 || st == 9 || st == 4 ? 0.55f : (st == 8 ? 0.9f : 0.12f);
            m.bone((String)"grinder").yRot += age * spin;
            m.bone((String)"grinder2").yRot -= age * spin * 1.4f;
        }
        if (e.deathTime > 0) {
            float dt = (float)e.deathTime + pt;
            float shriek = SandMawRenderer.ease(dt / 8.0f) * (1.0f - SandMawRenderer.ease((dt - 14.0f) / 8.0f));
            float writhe = SandMawRenderer.ease((dt - 10.0f) / 6.0f) * (1.0f - SandMawRenderer.ease((dt - 30.0f) / 10.0f));
            float d = Fall.topple(dt, 28.0f, 13.0f);
            float[] zero = new float[11];
            SandMawRenderer.bend(m, REAR, zero, shriek, 0.0f, age);
            for (int k2 = 0; k2 < 11; ++k2) {
                ModelPart s = m.bone("seg" + k2);
                s.xRot += (1.0f - d) * (1.0f - shriek) * REAR[k2] * ((float)Math.PI / 180) * 0.8f;
                s.zRot += writhe * 22.0f * Mth.sin((float)(dt * 0.8f - (float)k2 * 0.65f)) * ((float)Math.PI / 180);
                s.xRot += shriek * 1.5f * Mth.sin((float)(dt * 3.1f + (float)k2)) * ((float)Math.PI / 180);
            }
            ModelPart s0 = m.bone("seg0");
            s0.xRot += 90.0f * d * ((float)Math.PI / 180);
            s0.z += 50.0f * d;
            s0.y += 24.0f * (1.0f - d) - 16.0f * d;
            for (int k3 = 1; k3 < 11; ++k3) {
                ModelPart s = m.bone("seg" + k3);
                s.zRot = s.zRot + (float)(k3 < 6 ? 6 : -9) * d * ((float)Math.PI / 180);
                s.zRot += 7.0f * Fall.shudder(dt, 41.0f + (float)k3 * 0.7f) * ((float)Math.PI / 180);
                s.xRot += 3.0f * Fall.shudder(dt, 41.0f + (float)k3 * 0.7f) * ((float)Math.PI / 180);
            }
            s0.y -= 2.5f * Fall.shudder(dt, 41.0f);
            SandMawRenderer.jaw(m, Mth.lerp((float)d, (float)(20.0f + 60.0f * shriek + 25.0f * writhe), (float)38.0f));
            return;
        }
        if (e.hurtTime > 0 && !e.underground()) {
            float h = (float)e.hurtTime / 10.0f;
            for (int k4 = 4; k4 < 11; ++k4) {
                m.bone(("seg" + ((int)k4) + "")).xRot -= 3.5f * h * ((float)Math.PI / 180);
            }
            SandMawRenderer.jaw(m, 12.0f + 25.0f * h);
        }
        switch (e.state()) {
            case 0: {
                ModelPart s0 = m.bone("seg0");
                s0.xRot += 1.5707964f;
                s0.z += 50.0f;
                s0.y += 22.0f;
                for (int k5 = 1; k5 < 11; ++k5) {
                    m.bone(("seg" + ((int)k5) + "")).zRot += 0.2443461f * Mth.sin((float)(age * 0.35f - (float)k5 * 0.7f));
                }
                SandMawRenderer.jaw(m, 0.0f);
                break;
            }
            case 1: {
                if (t < 30.0f) {
                    SandMawRenderer.sink(m, 30.0f);
                    return;
                }
                float p = SandMawRenderer.ease((t - 30.0f) / 14.0f);
                float[] zero = new float[11];
                SandMawRenderer.bend(m, zero, REAR, p * 0.6f, 2.0f, age);
                SandMawRenderer.sink(m, 8.5f * (1.0f - p) + 1.5f);
                SandMawRenderer.jaw(m, p < 0.7f ? 0.0f : 50.0f * (p - 0.7f) / 0.3f);
                break;
            }
            case 2: {
                SandMawRenderer.bend(m, REAR, REAR, 0.0f, 3.0f, age);
                SandMawRenderer.sink(m, 1.5f);
                for (k = 0; k < 11; ++k) {
                    float w;
                    ModelPart s = m.bone("seg" + k);
                    s.zRot += 3.5f * Mth.sin((float)(age * 0.16f - (float)k * 0.6f)) * ((float)Math.PI / 180);
                    s.xScale = s.zScale = (w = 1.0f + 0.035f * Mth.sin((float)(age * 0.22f - (float)k * 0.8f)));
                }
                for (k = 7; k < 11; ++k) {
                    m.bone(("seg" + ((int)k) + "")).zRot += 5.0f * Mth.sin((float)(age * 0.07f)) * ((float)Math.PI / 180);
                    m.bone(("seg" + ((int)k) + "")).xRot += 3.0f * Mth.sin((float)(age * 0.11f + 1.0f)) * ((float)Math.PI / 180);
                }
                SandMawRenderer.jaw(m, 20.0f + breathe + 6.0f * Math.max(0.0f, Mth.sin((float)(age * 0.5f))) * Mth.clamp((float)((Mth.sin((float)(age * 0.05f)) - 0.6f) / 0.2f), (float)0.0f, (float)1.0f));
                break;
            }
            case 9: {
                SandMawRenderer.bend(m, REAR, REAR, 0.0f, 3.0f, age);
                SandMawRenderer.sink(m, 1.5f);
                float gulp = Mth.sin((float)(age * 0.35f));
                for (int k6 = 3; k6 < 8; ++k6) {
                    float w;
                    ModelPart s = m.bone("seg" + k6);
                    s.xScale = s.zScale = (w = 1.0f + 0.08f * Mth.sin((float)(age * 0.35f - (float)k6 * 0.7f)));
                }
                m.bone((String)"seg8").xRot += 4.0f * gulp * ((float)Math.PI / 180);
                SandMawRenderer.jaw(m, 2.0f);
                break;
            }
            case 8: {
                SandMawRenderer.sink(m, 1.5f);
                SandMawRenderer.bend(m, DOWN, DOWN, 1.0f, 0.0f, age);
                float w = Mth.sin((float)(age * 0.5f)) * (0.5f + 0.5f * Mth.sin((float)(age * 0.13f)));
                for (int k7 = 2; k7 < 7; ++k7) {
                    m.bone(("seg" + ((int)k7) + "")).zRot += 0.04f * w;
                }
                m.bone((String)"seg1").xRot += 0.05f * Mth.sin((float)(age * 0.31f));
                SandMawRenderer.jaw(m, 35.0f);
                break;
            }
            case 3: {
                SandMawRenderer.sink(m, 1.5f);
                if (t < 22.0f) {
                    float p = SandMawRenderer.ease(t / 22.0f);
                    SandMawRenderer.bend(m, REAR, BACK, p, 1.0f, age);
                    for (int k8 = 0; k8 < 11; ++k8) {
                        m.bone(("seg" + ((int)k8) + "")).zRot += p * 1.2f * Mth.sin((float)(age * 2.7f + (float)k8)) * ((float)Math.PI / 180);
                    }
                    SandMawRenderer.jaw(m, 20.0f + 30.0f * p);
                    break;
                }
                if (t < 30.0f) {
                    float p = (t - 22.0f) / 8.0f;
                    SandMawRenderer.bend(m, BACK, DOWN, p * p * 1.08f, 0.0f, age);
                    SandMawRenderer.jaw(m, 60.0f + 10.0f * p);
                    break;
                }
                float p = SandMawRenderer.ease((t - 30.0f) / 14.0f);
                float wob = (1.0f - p) * Mth.sin((float)((t - 30.0f) * 1.4f));
                SandMawRenderer.bend(m, DOWN, REAR, p, 0.0f, age);
                for (int k9 = 0; k9 < 11; ++k9) {
                    m.bone(("seg" + ((int)k9) + "")).xRot += 3.0f * wob * ((float)Math.PI / 180);
                }
                SandMawRenderer.jaw(m, 60.0f - 40.0f * p);
                break;
            }
            case 6: {
                SandMawRenderer.sink(m, 1.5f);
                float back = SandMawRenderer.ease(t / 14.0f);
                float out = SandMawRenderer.ease((t - 14.0f) / 5.0f) * (1.0f - SandMawRenderer.ease((t - 14.0f - 10.0f) / 10.0f));
                SandMawRenderer.bend(m, REAR, BACK, back * (1.0f - out), 1.0f, age);
                for (int k10 = 6; k10 < 11; ++k10) {
                    m.bone(("seg" + ((int)k10) + "")).xRot += 6.0f * out * ((float)Math.PI / 180);
                }
                SandMawRenderer.jaw(m, 20.0f + 45.0f * Math.max(back * 0.6f, out));
                break;
            }
            case 7: {
                SandMawRenderer.sink(m, 1.5f);
                float s = SandMawRenderer.ease(t / 8.0f) * (1.0f - SandMawRenderer.ease((t - 32.0f + 8.0f) / 8.0f));
                SandMawRenderer.bend(m, REAR, REAR, 0.0f, 0.0f, age);
                for (int k11 = 0; k11 < 11; ++k11) {
                    m.bone(("seg" + ((int)k11) + "")).zRot += 16.0f * s * Mth.sin((float)(t * 0.9f - (float)k11 * 0.5f)) * ((float)Math.PI / 180);
                }
                SandMawRenderer.jaw(m, 30.0f + 20.0f * s);
                break;
            }
            case 4: {
                float in = SandMawRenderer.ease(t / 12.0f);
                float[] zero = new float[11];
                SandMawRenderer.bend(m, REAR, zero, in, 2.0f, age);
                m.bone((String)"seg0").yRot += t * 0.06f;
                SandMawRenderer.sink(m, 1.5f);
                SandMawRenderer.jaw(m, 20.0f + 55.0f * in + 4.0f * Mth.sin((float)(age * 0.6f)));
                break;
            }
            case 5: {
                float p = SandMawRenderer.ease(t / 16.0f);
                float[] zero = new float[11];
                SandMawRenderer.bend(m, REAR, zero, p, 0.0f, age);
                SandMawRenderer.sink(m, 1.5f + 9.0f * p);
                SandMawRenderer.jaw(m, 20.0f * (1.0f - p));
                break;
            }
        }
    }

    private static final class Glow
    extends RenderLayer<SandMaw, BeastModel<SandMaw>> {
        Glow(RenderLayerParent<SandMaw, BeastModel<SandMaw>> parent) {
            super(parent);
        }

        public void render(PoseStack pose, MultiBufferSource buf, int light, SandMaw e, float limbSwing, float limbAmount, float pt, float age, float yaw, float pitch) {
            if (e.isInvisible()) {
                return;
            }
            Draw.model((Model)this.getParentModel(), pose, buf.getBuffer(RenderType.eyes((ResourceLocation)BeastModel.glowTexture(SandMawRenderer.NAME, BeastModel.stage((LivingEntity)e)))), 0xF00000, OverlayTexture.NO_OVERLAY, -1);
        }
    }
}

