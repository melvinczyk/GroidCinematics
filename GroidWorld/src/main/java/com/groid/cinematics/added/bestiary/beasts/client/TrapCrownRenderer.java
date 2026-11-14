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
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.Mob
 */
package com.groid.cinematics.added.bestiary.beasts.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.groid.cinematics.added.bestiary.beasts.TrapCrown;
import com.groid.cinematics.added.bestiary.beasts.client.BeastModel;
import com.groid.cinematics.added.bestiary.beasts.client.Blend;
import com.groid.cinematics.added.bestiary.beasts.client.WoundMarks;
import com.groid.cinematics.added.bestiary.beasts.client.Wounds;
import com.groid.cinematics.added.bestiary.v21.Draw;
import java.lang.invoke.StringConcatFactory;
import java.util.ArrayList;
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
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;

public class TrapCrownRenderer
extends MobRenderer<TrapCrown, BeastModel<TrapCrown>> {
    private static final String NAME = "trap_crown";
    private static final float[] HX;
    private static final float[] HZ;
    private static final float[] LX;
    private static final float[] LZ;
    private static final float[] SHARE;

    public TrapCrownRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new BeastModel<TrapCrown>(ctx.bakeLayer(BeastModel.layer(NAME)), NAME, TrapCrownRenderer::pose), 2.2f);
        ((BeastModel)this.model).follow = 0.85f;
        this.addLayer(new Wounds(this, NAME));
        this.addLayer(new WoundMarks(this, NAME));
        if (BeastModel.glows(NAME)) {
            this.addLayer(new Glow((RenderLayerParent<TrapCrown, BeastModel<TrapCrown>>)this));
        }
        this.addLayer(new MawGlow((RenderLayerParent<TrapCrown, BeastModel<TrapCrown>>)this));
    }

    public ResourceLocation getTextureLocation(TrapCrown e) {
        return BeastModel.texture(NAME, BeastModel.stage((LivingEntity)e));
    }

    public void render(TrapCrown e, float yaw, float pt, PoseStack pose, MultiBufferSource buf, int light) {
        ((BeastModel)this.model).partialTick = pt;
        super.render(e, yaw, pt, pose, buf, light);
    }

    protected float getFlipDegrees(TrapCrown e) {
        return 0.0f;
    }

    private static float ease(float x) {
        x = Mth.clamp((float)x, (float)0.0f, (float)1.0f);
        return x * x * (3.0f - 2.0f * x);
    }

    private static void tip(ModelPart p, float fx, float fz, float a) {
        p.xRot += -fz * a;
        p.zRot += fx * a;
    }

    private static void neck(BeastModel<?> m, int k, float bend) {
        for (int i = 0; i < 4; ++i) {
            TrapCrownRenderer.tip(m.bone("n" + k + "_" + i), HX[k], HZ[k], bend * SHARE[i]);
        }
    }

    private static void gape(BeastModel<?> m, String up, String low, int k, float open) {
        float a = open >= 0.0f ? -0.32f * open : -0.4f * open;
        TrapCrownRenderer.tip(m.bone(up), HX[k], HZ[k], a);
        TrapCrownRenderer.tip(m.bone(low), HX[k], HZ[k], -a * 0.85f);
    }

    private static void head(BeastModel<?> m, int k, float bend, float headTip, float open) {
        TrapCrownRenderer.neck(m, k, bend);
        TrapCrownRenderer.tip(m.bone("h" + k), HX[k], HZ[k], headTip);
        TrapCrownRenderer.gape(m, "u" + k, "l" + k, k, open);
    }

    private static void dive(BeastModel<?> m, TrapCrown e, int k, float d, float t, float age) {
        if (d == 0.0f) {
            return;
        }
        if (d < 0.0f) {
            float b = -d / 0.25f;
            TrapCrownRenderer.tip(m.bone("n" + k + "_0"), HX[k], HZ[k], -0.32f * b);
            TrapCrownRenderer.tip(m.bone("n" + k + "_2"), HX[k], HZ[k], 0.18f * b);
            TrapCrownRenderer.tip(m.bone("n" + k + "_3"), HX[k], HZ[k], 0.22f * b);
            TrapCrownRenderer.tip(m.bone("h" + k), HX[k], HZ[k], -0.25f * b);
            TrapCrownRenderer.gape(m, "u" + k, "l" + k, k, 1.25f * b);
            if (t < 15.0f) {
                m.bone(("h" + ((int)k) + "")).xRot += 0.025f * Mth.sin((float)(age * 2.2f)) * b;
            }
            return;
        }
        float a = TrapCrown.fall(k, e.aimDrop() + 0.9f);
        float p = Mth.clamp((float)d, (float)0.0f, (float)1.0f);
        float whip = d < 1.0f ? Mth.sin((float)(p * (float)Math.PI)) : 0.0f;
        ModelPart root = m.bone("n" + k + "_0");
        TrapCrownRenderer.tip(root, HX[k], HZ[k], a * p);
        TrapCrownRenderer.tip(m.bone("n" + k + "_2"), HX[k], HZ[k], -0.25f * whip);
        TrapCrownRenderer.tip(m.bone("n" + k + "_3"), HX[k], HZ[k], -0.3f * whip + 0.1f * p);
        float lie = t - 22.0f;
        TrapCrownRenderer.gape(m, "u" + k, "l" + k, k, p < 0.92f ? 1.25f : (lie < 4.0f ? -1.0f : -1.0f + 1.7f * TrapCrownRenderer.ease((lie - 4.0f) / 6.0f) + 0.1f * Mth.sin((float)(age * 0.5f))));
        float flat = (float)Math.asin(Math.min(1.0f, 0.9f / TrapCrown.TRAP_L[k]));
        TrapCrownRenderer.tip(m.bone("h" + k), HX[k], HZ[k], -Math.max(0.0f, a - flat) * p * p);
        if (lie > 0.0f && lie < 20.0f) {
            TrapCrownRenderer.tip(m.bone("n" + k + "_3"), HX[k], HZ[k], 0.12f * (float)Math.exp(-lie / 5.0f) * Mth.sin((float)(lie * 0.8f)));
        }
        float reach = TrapCrown.stretch(k, e.aimDist(), a) * 16.0f * p;
        root.x += HX[k] * reach;
        root.z += HZ[k] * reach;
    }

    private static void mouths(BeastModel<?> m, TrapCrown e, float age) {
        for (int k = 0; k < 3; ++k) {
            boolean busy = e.state() == 6 && e.active() == k;
            boolean gaping = e.state() == 1 && e.active() == k || e.state() == 7;
            float c = (age + (float)(k * 47)) % 140.0f;
            float smack = c < 8.0f && !gaping && !busy ? Mth.sin((float)(c / 8.0f * (float)Math.PI)) : 0.0f;
            TrapCrownRenderer.gape(m, "u" + k, "l" + k, k, -0.7f * smack);
            ModelPart t0 = m.bone("tg" + k + "_0");
            ModelPart t1 = m.bone("tg" + k + "_1");
            if (t0 == null || t1 == null) continue;
            float f = (age + (float)(k * 71)) % (gaping ? 24.0f : (busy ? 30.0f : 200.0f));
            float flick = f < 14.0f ? Mth.sin((float)(f / 14.0f * (float)Math.PI)) : 0.0f;
            float wag = gaping ? 0.25f : 0.08f;
            TrapCrownRenderer.tip(t0, HX[k], HZ[k], -0.12f * flick + wag * 0.5f * Mth.sin((float)(age * (gaping ? 0.9f : 0.15f) + (float)k)));
            TrapCrownRenderer.tip(t1, HX[k], HZ[k], -0.4f * flick + wag * Mth.sin((float)(age * (gaping ? 1.1f : 0.22f) + (float)(k * 2))));
            t1.yRot += 0.15f * Mth.sin((float)(age * 0.3f + (float)k));
            t0.zScale = 1.0f + 1.2f * flick;
        }
    }

    private static void vines(BeastModel<?> m, float rise, float sweep, float slam, float age) {
        for (int v = 0; v < 2; ++v) {
            int s = v == 0 ? 1 : -1;
            for (int i = 0; i < 6; ++i) {
                ModelPart w = m.bone("w" + v + "_" + i);
                if (w == null) {
                    return;
                }
                float curl = -0.22f * rise * (i == 0 ? 1.4f : 1.0f) + 0.25f * slam * (i == 0 ? 1.0f : 0.3f);
                TrapCrownRenderer.tip(w, s, 0.12f, curl += 0.04f * rise * Mth.sin((float)(age * 2.6f + (float)i + (float)v)));
                w.zRot += 0.02f * Mth.sin((float)(age * 0.05f + (float)i * 0.7f + (float)(v * 2)));
            }
            m.bone(("w" + ((int)v) + "_0")).yRot += (float)s * 1.45f * sweep;
        }
    }

    static void pose(BeastModel<?> m, TrapCrown e, float age, float pt) {
        int k;
        if (!m.has("h0")) {
            return;
        }
        for (int k2 = 0; k2 < 3; ++k2) {
            boolean on;
            m.bone(("h" + ((int)k2) + "")).visible = on = !e.cut(k2);
            m.bone(("n" + ((int)k2) + "_2")).visible = on;
            m.bone(("n" + ((int)k2) + "_3")).visible = on;
        }
        float t = e.time(pt);
        if (e.phase() >= 2) {
            TrapCrownRenderer.gape(m, "dig_u", "dig_l", 0, 1.2f);
        }
        if (e.deathTime > 0) {
            TrapCrownRenderer.wilt(m, ((float)e.deathTime + pt) / 90.0f);
            return;
        }
        for (k = 0; k < 3; ++k) {
            for (int i = 0; i < 4; ++i) {
                ModelPart n = m.bone("n" + k + "_" + i);
                TrapCrownRenderer.tip(n, HX[k], HZ[k], 0.035f * Mth.sin((float)(age * 0.05f + (float)k * 2.1f + (float)i * 0.5f)));
                n.yRot += 0.025f * Mth.sin((float)(age * 0.037f + (float)k * 1.3f + (float)i * 0.4f));
            }
            TrapCrownRenderer.gape(m, "u" + k, "l" + k, k, 0.12f * Mth.sin((float)(age * 0.07f + (float)k * 1.7f)));
        }
        for (k = 0; k < 4; ++k) {
            TrapCrownRenderer.tip(m.bone("leaf" + k), LX[k], LZ[k], 0.03f * Mth.sin((float)(age * 0.06f + (float)k)));
        }
        if (e.state() != 2) {
            TrapCrownRenderer.vines(m, 0.0f, 0.0f, 0.0f, age);
        }
        TrapCrownRenderer.mouths(m, e, age);
        for (k = 1; k < 3; ++k) {
            float c = (float)e.tickCount + pt - (float)e.caught[k];
            if (c < 0.0f || c >= 12.0f || e.cut(k)) continue;
            float out = Mth.sin((float)((float)Math.PI * c / 12.0f));
            ModelPart root = m.bone("n" + k + "_0");
            root.x += HX[k] * 22.0f * out;
            root.z += HZ[k] * 22.0f * out;
            TrapCrownRenderer.tip(root, HX[k], HZ[k], -0.25f * out);
            TrapCrownRenderer.gape(m, "u" + k, "l" + k, k, c < 3.0f ? 1.3f : -1.0f);
        }
        float spent = Blend.of((Entity)e, 0, e.dazed(), 0.7f);
        if (spent > 0.0f) {
            for (int k3 = 0; k3 < 3; ++k3) {
                TrapCrownRenderer.head(m, k3, 0.45f * spent, 0.3f * spent, -0.5f * spent);
            }
            if (spent >= 1.0f) {
                return;
            }
        }
        int act = e.active();
        switch (e.state()) {
            case 1: 
            case 6: {
                float d = TrapCrown.dive(e.state(), act, act, t);
                TrapCrownRenderer.dive(m, e, act, d, t, age);
                if (e.state() == 6) {
                    TrapCrownRenderer.gape(m, "u" + act, "l" + act, act, -1.0f + 0.15f * Mth.sin((float)(age * 0.9f)));
                    ModelPart h = m.bone("h" + act);
                    h.yRot += 0.08f * Mth.sin((float)(age * 0.45f));
                    h.yScale = h.zScale = 1.0f + 0.07f * Mth.sin((float)(age * 0.8f));
                    h.xScale = h.zScale;
                }
                for (int k4 = 0; k4 < 3; ++k4) {
                    if (k4 == act) continue;
                    TrapCrownRenderer.head(m, k4, -0.08f, 0.0f, 0.3f);
                }
                break;
            }
            case 5: {
                for (int k5 = 0; k5 < 3; ++k5) {
                    TrapCrownRenderer.dive(m, e, k5, TrapCrown.dive(e.state(), act, k5, t), t - (float)(TrapCrown.TRIPLE_ORDER[k5] * 14), age);
                }
                break;
            }
            case 2: {
                float rise = TrapCrownRenderer.ease(t / 14.0f) * (1.0f - TrapCrownRenderer.ease((t - 18.0f + 1.0f) / 2.0f));
                float sweep = TrapCrownRenderer.ease((t - 14.0f) / 4.0f) * (1.0f - TrapCrownRenderer.ease((t - 18.0f - 6.0f) / 10.0f));
                float slam = t >= 17.0f ? 1.0f - TrapCrownRenderer.ease((t - 18.0f - 2.0f) / 6.0f) : 0.0f;
                TrapCrownRenderer.vines(m, rise, sweep, slam, age);
                for (int k6 = 0; k6 < 3; ++k6) {
                    TrapCrownRenderer.head(m, k6, -0.1f * rise, 0.0f, 0.4f * rise);
                }
                break;
            }
            case 3: {
                float rear = TrapCrownRenderer.ease(t / 16.0f) * (1.0f - TrapCrownRenderer.ease((t - 44.0f + 8.0f) / 8.0f));
                float pump = 0.0f;
                int gap = e.phase() >= 3 ? 4 : 6;
                for (int i = 0; i < 5; ++i) {
                    float u = t - 16.0f - (float)(i * gap);
                    if (!(u >= 0.0f) || !(u < 5.0f)) continue;
                    pump = Math.max(pump, Mth.sin((float)(u / 5.0f * (float)Math.PI)));
                }
                TrapCrownRenderer.head(m, act, -0.4f * rear + 0.15f * pump, -0.7f * rear + 0.3f * pump, 0.9f * rear - 0.6f * pump);
                ModelPart h = m.bone("h" + act);
                h.yScale = h.zScale = 1.0f + 0.12f * rear * (1.0f - pump);
                h.xScale = h.zScale;
                break;
            }
            case 4: {
                float build = TrapCrownRenderer.ease(t / 26.0f);
                float burst = TrapCrownRenderer.ease((t - 26.0f) / 3.0f);
                float rest = TrapCrownRenderer.ease((t - 26.0f - 6.0f) / 12.0f);
                for (int k7 = 0; k7 < 3; ++k7) {
                    float shake = t < 26.0f ? 0.05f * build * Mth.sin((float)(age * 2.8f + (float)k7 * 1.9f)) : 0.0f;
                    TrapCrownRenderer.head(m, k7, -0.1f * build * (1.0f - burst), 0.0f, t < 26.0f ? -0.8f * build : 1.2f * (1.0f - rest));
                    m.bone(("n" + ((int)k7) + "_3")).zRot += shake;
                    ModelPart h = m.bone("h" + k7);
                    h.yScale = h.zScale = 1.0f + 0.15f * build * (1.0f - burst);
                    h.xScale = h.zScale;
                }
                break;
            }
            case 8: 
            case 9: {
                float sunk = TrapCrown.sunk(e.state(), t);
                m.bone((String)"body").y += 88.0f * sunk;
                boolean up = e.state() == 9;
                for (int k8 = 0; k8 < 3; ++k8) {
                    TrapCrownRenderer.head(m, k8, up ? -0.3f * (1.0f - TrapCrownRenderer.ease(t / 20.0f)) : 0.2f * sunk, 0.0f, up ? 1.2f * (1.0f - TrapCrownRenderer.ease(t / 24.0f)) : -1.0f);
                }
                m.bone((String)"body").zRot = m.bone((String)"body").zRot + 0.03f * Mth.sin((float)(age * 2.3f)) * (up ? 1.0f - TrapCrownRenderer.ease(t / 10.0f) : sunk);
                break;
            }
            case 10: {
                float down = TrapCrownRenderer.ease(t / 14.0f) * (1.0f - TrapCrownRenderer.ease((t - 52.0f + 12.0f) / 12.0f));
                for (int k9 = 0; k9 < 3; ++k9) {
                    TrapCrownRenderer.tip(m.bone("n" + k9 + "_0"), HX[k9], HZ[k9], TrapCrown.fall(k9, -TrapCrown.UP[k9]) * 0.9f * down);
                    TrapCrownRenderer.gape(m, "u" + k9, "l" + k9, k9, -1.0f * down);
                }
                m.bone((String)"body").y = m.bone((String)"body").y + (1.5f * down + (t > 16.0f && t < 36.0f ? 0.6f * Mth.sin((float)(age * 2.5f)) : 0.0f));
                break;
            }
            case 11: {
                int k10;
                float heave = TrapCrownRenderer.ease(t / 18.0f) * (1.0f - TrapCrownRenderer.ease((t - 40.0f + 10.0f) / 10.0f));
                m.bone((String)"body").y += -2.0f * heave + 0.8f * Mth.sin((float)(age * 3.0f)) * heave;
                for (k10 = 0; k10 < 4; ++k10) {
                    TrapCrownRenderer.tip(m.bone("leaf" + k10), LX[k10], LZ[k10], 0.4f * heave);
                }
                for (k10 = 0; k10 < 3; ++k10) {
                    TrapCrownRenderer.head(m, k10, -0.2f * heave, -0.2f * heave, 0.8f * heave);
                }
                break;
            }
            case 7: {
                int k11;
                float up = TrapCrownRenderer.ease(t / 14.0f);
                float down = TrapCrownRenderer.ease((t - 18.0f) / 5.0f);
                float rest = TrapCrownRenderer.ease((t - 28.0f) / 14.0f);
                for (k11 = 0; k11 < 3; ++k11) {
                    TrapCrownRenderer.head(m, k11, (-0.45f * up + 0.7f * down) * (1.0f - rest), -0.5f * up * (1.0f - rest), 1.3f * (1.0f - rest));
                    m.bone(("n" + ((int)k11) + "_2")).zRot += 0.06f * Mth.sin((float)(age * 2.4f + (float)k11)) * up * (1.0f - down);
                }
                for (k11 = 0; k11 < 4; ++k11) {
                    TrapCrownRenderer.tip(m.bone("leaf" + k11), LX[k11], LZ[k11], -0.5f * up * (1.0f - rest));
                }
                break;
            }
        }
    }

    private static void wilt(BeastModel<?> m, float f) {
        int k;
        for (k = 0; k < 3; ++k) {
            float d = TrapCrownRenderer.ease((f * 90.0f - 8.0f - (float)(k * 18)) / 22.0f);
            float a = TrapCrown.fall(k, -(TrapCrown.UP[k] + 0.625f) + 1.0f);
            TrapCrownRenderer.tip(m.bone("n" + k + "_0"), HX[k], HZ[k], a * d);
            TrapCrownRenderer.neck(m, k, 0.25f * d);
            TrapCrownRenderer.gape(m, "u" + k, "l" + k, k, -1.0f * d);
        }
        for (k = 0; k < 4; ++k) {
            TrapCrownRenderer.tip(m.bone("leaf" + k), LX[k], LZ[k], 0.15f * TrapCrownRenderer.ease(f));
        }
    }

    static void dead(BeastModel<?> m) {
        if (!m.has("h0")) {
            return;
        }
        TrapCrownRenderer.wilt(m, 1.0f);
    }

    static {
        float a;
        int k;
        HX = new float[3];
        HZ = new float[3];
        LX = new float[4];
        LZ = new float[4];
        SHARE = new float[]{0.15f, 0.25f, 0.3f, 0.3f};
        for (k = 0; k < 3; ++k) {
            a = TrapCrown.HEAD_YAW[k] * ((float)Math.PI / 180);
            TrapCrownRenderer.HX[k] = Mth.sin((float)a);
            TrapCrownRenderer.HZ[k] = -Mth.cos((float)a);
        }
        for (k = 0; k < 4; ++k) {
            a = (float)k / 4.0f * ((float)Math.PI * 2) + 0.4f;
            TrapCrownRenderer.LX[k] = Mth.cos((float)a);
            TrapCrownRenderer.LZ[k] = -Mth.sin((float)a);
        }
    }

    private static final class Glow
    extends RenderLayer<TrapCrown, BeastModel<TrapCrown>> {
        Glow(RenderLayerParent<TrapCrown, BeastModel<TrapCrown>> parent) {
            super(parent);
        }

        public void render(PoseStack pose, MultiBufferSource buf, int light, TrapCrown e, float limbSwing, float limbAmount, float pt, float age, float yaw, float pitch) {
            if (e.isInvisible() || e.deathTime > 40) {
                return;
            }
            Draw.model((Model)this.getParentModel(), pose, buf.getBuffer(RenderType.eyes((ResourceLocation)BeastModel.glowTexture(TrapCrownRenderer.NAME, BeastModel.stage((LivingEntity)e)))), 0xF00000, OverlayTexture.NO_OVERLAY, -1);
        }
    }

    private static final class MawGlow
    extends RenderLayer<TrapCrown, BeastModel<TrapCrown>> {
        private static final ResourceLocation TEX = new ResourceLocation("bestiary", "textures/entity/beast/trap_crown_maw_glow.png");

        MawGlow(RenderLayerParent<TrapCrown, BeastModel<TrapCrown>> parent) {
            super(parent);
        }

        public void render(PoseStack pose, MultiBufferSource buf, int light, TrapCrown e, float limbSwing, float limbAmount, float pt, float age, float yaw, float pitch) {
            int k;
            if (e.isInvisible() || e.deathTime > 0) {
                return;
            }
            BeastModel m = (BeastModel)this.getParentModel();
            boolean all = e.phase() >= 3;
            boolean[] lit = new boolean[3];
            boolean any = false;
            for (int k2 = 0; k2 < 3; ++k2) {
                lit[k2] = all || TrapCrown.dive(e.state(), e.active(), k2, e.time(pt)) > 0.9f && e.state() != 6;
                any |= lit[k2];
            }
            if (!any) {
                return;
            }
            ArrayList<ModelPart> hidden = new ArrayList<ModelPart>();
            for (ModelPart modelPart : m.root().getAllParts().toList()) {
                if (!modelPart.visible) continue;
                hidden.add(modelPart);
            }
            for (ModelPart modelPart : hidden) {
                modelPart.visible = false;
            }
            m.root().visible = true;
            for (k = 0; k < 3; ++k) {
                if (!lit[k]) continue;
                for (ModelPart p : (java.util.List<ModelPart>) m.chain("u" + k)) {
                    p.visible = true;
                }
            }
            for (k = 0; k < 3; ++k) {
                if (!lit[k]) continue;
                m.bone(("l" + ((int)k) + "")).visible = true;
                m.bone(("u" + ((int)k) + "")).visible = true;
            }
            float pulse = 0.75f + 0.25f * Mth.sin((float)(age * 0.3f));
            int n = (int)(255.0f * pulse) << 24 | 0xFFFFFF;
            Draw.model((Model)m, pose, buf.getBuffer(RenderType.eyes((ResourceLocation)TEX)), 0xF00000, OverlayTexture.NO_OVERLAY, n);
            for (ModelPart p : m.root().getAllParts().toList()) {
                p.visible = false;
            }
            for (ModelPart p : hidden) {
                p.visible = true;
            }
        }
    }
}

