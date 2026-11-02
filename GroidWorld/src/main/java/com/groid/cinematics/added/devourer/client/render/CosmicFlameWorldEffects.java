package com.groid.cinematics.added.devourer.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.groid.cinematics.added.devourer.client.render.DogRenderTypes;
import com.groid.cinematics.added.devourer.registry.ModEffects;
import net.minecraft.Util;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

public final class CosmicFlameWorldEffects {
    private static final int VOID = 656400;
    private static final int DEEP = 2625600;
    private static final int VIOLET = 7877320;
    private static final int MAGENTA = 15411400;
    private static final int CYAN = 5954815;
    private static final int CORE = 14809343;
    private static final float RISE_SPEED = 0.35f;
    private static final float GOLDEN = 2.399963f;

    private CosmicFlameWorldEffects() {
    }

    @SubscribeEvent
    public static void onRenderLivingPost(RenderLivingEvent.Post<?, ?> event) {
        LivingEntity entity = event.getEntity();
        MobEffectInstance effect = entity.getEffect((MobEffect)ModEffects.COSMIC_FLAME.get());
        if (effect == null || entity.isInvisible()) {
            return;
        }
        int id = entity.getId();
        float time = (float)Util.getMillis() / 1000.0f;
        float bodyH = Math.max(0.8f, entity.getBbHeight());
        float bodyR = Math.max(0.22f, entity.getBbWidth() * 0.5f) + 0.04f;
        float unit = Mth.clamp((float)(entity.getBbWidth() * 0.11f), (float)0.05f, (float)0.15f);
        float intensity = Mth.clamp((float)((float)effect.getDuration() / 20.0f), (float)0.35f, (float)1.0f) * (1.0f + (float)effect.getAmplifier() * 0.15f);
        int count = 22 + (int)(bodyH * 5.0f);
        PoseStack poseStack = event.getPoseStack();
        MultiBufferSource buffers = event.getMultiBufferSource();
        VertexConsumer body = buffers.getBuffer(DogRenderTypes.VOID_BEAM);
        VertexConsumer glow = buffers.getBuffer(RenderType.lightning());
        Matrix4f pose = poseStack.last().pose();
        for (int i = 0; i < count; ++i) {
            boolean voidBite;
            int seed = id * 131 + i * 17;
            float r1 = CosmicFlameWorldEffects.hash(seed, 1);
            float r2 = CosmicFlameWorldEffects.hash(seed, 2);
            float r3 = CosmicFlameWorldEffects.hash(seed, 3);
            float life = CosmicFlameWorldEffects.frac(time * 0.35f * (0.75f + 0.5f * r1) + r2);
            float dir = (i & 1) == 0 ? 1.0f : -1.0f;
            float theta = (float)i * 2.399963f + r3 * 6.28f + time * 0.5f * dir * (0.5f + 0.5f * r1);
            float profile = Mth.sin((float)(life * (float)Math.PI));
            float rr = bodyR * (0.6f + 0.4f * profile);
            float cx = Mth.cos((float)theta) * rr;
            float cz = Mth.sin((float)theta) * rr;
            float cy = life * bodyH;
            float fade = Mth.clamp((float)(life / 0.15f), (float)0.0f, (float)1.0f) * Mth.clamp((float)((1.0f - life) / 0.3f), (float)0.0f, (float)1.0f);
            int alpha = (int)(235.0f * intensity * fade);
            if (alpha < 8) continue;
            float half = unit * (0.7f + 0.6f * r2);
            boolean bl = voidBite = r3 < 0.32f;
            if (voidBite) {
                CosmicFlameWorldEffects.drawCube(body, pose, cx, cy, cz, half * 1.15f, 656400, Math.min(255, (int)((float)alpha * 1.1f)));
                continue;
            }
            int rgb = r1 > 0.85f ? 5954815 : (life < 0.4f ? 15411400 : (life < 0.72f ? 7877320 : 2625600));
            if (r2 > 0.93f) {
                rgb = 14809343;
            }
            CosmicFlameWorldEffects.drawCube(body, pose, cx, cy, cz, half, rgb, alpha);
            CosmicFlameWorldEffects.drawCube(glow, pose, cx, cy, cz, half * 1.35f, rgb, (int)((float)alpha * 0.28f));
        }
    }

    private static void drawCube(VertexConsumer c, Matrix4f pose, float x, float y, float z, float half, int rgb, int alpha) {
        float x0 = x - half;
        float x1 = x + half;
        float y0 = y - half;
        float y1 = y + half;
        float z0 = z - half;
        float z1 = z + half;
        CosmicFlameWorldEffects.face(c, pose, x0, y1, z0, x1, y1, z0, x1, y1, z1, x0, y1, z1, CosmicFlameWorldEffects.shade(rgb, 1.0f), alpha);
        CosmicFlameWorldEffects.face(c, pose, x0, y0, z1, x1, y0, z1, x1, y0, z0, x0, y0, z0, CosmicFlameWorldEffects.shade(rgb, 0.45f), alpha);
        CosmicFlameWorldEffects.face(c, pose, x0, y0, z1, x0, y1, z1, x1, y1, z1, x1, y0, z1, CosmicFlameWorldEffects.shade(rgb, 0.8f), alpha);
        CosmicFlameWorldEffects.face(c, pose, x1, y0, z0, x1, y1, z0, x0, y1, z0, x0, y0, z0, CosmicFlameWorldEffects.shade(rgb, 0.8f), alpha);
        CosmicFlameWorldEffects.face(c, pose, x0, y0, z0, x0, y1, z0, x0, y1, z1, x0, y0, z1, CosmicFlameWorldEffects.shade(rgb, 0.68f), alpha);
        CosmicFlameWorldEffects.face(c, pose, x1, y0, z1, x1, y1, z1, x1, y1, z0, x1, y0, z0, CosmicFlameWorldEffects.shade(rgb, 0.68f), alpha);
    }

    private static void face(VertexConsumer c, Matrix4f pose, float ax, float ay, float az, float bx, float by, float bz, float dx, float dy, float dz, float ex, float ey, float ez, int rgb, int alpha) {
        int r = rgb >> 16 & 0xFF;
        int g = rgb >> 8 & 0xFF;
        int b = rgb & 0xFF;
        c.vertex(pose, ax, ay, az).color(r, g, b, alpha).endVertex();
        c.vertex(pose, bx, by, bz).color(r, g, b, alpha).endVertex();
        c.vertex(pose, dx, dy, dz).color(r, g, b, alpha).endVertex();
        c.vertex(pose, ex, ey, ez).color(r, g, b, alpha).endVertex();
    }

    private static int shade(int rgb, float f) {
        int r = (int)((float)(rgb >> 16 & 0xFF) * f);
        int g = (int)((float)(rgb >> 8 & 0xFF) * f);
        int b = (int)((float)(rgb & 0xFF) * f);
        return r << 16 | g << 8 | b;
    }

    private static float hash(int a, int salt) {
        int h = a * 374761393 + salt * 668265263;
        h = (h ^ h >> 13) * 1274126177;
        h ^= h >> 16;
        return (float)(h & Integer.MAX_VALUE) / 2.1474836E9f;
    }

    private static float frac(float v) {
        return v - (float)Mth.floor((float)v);
    }
}

