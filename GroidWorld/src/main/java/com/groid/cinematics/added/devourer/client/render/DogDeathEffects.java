package com.groid.cinematics.added.devourer.client.render;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.groid.cinematics.added.devourer.client.atmosphere.SoftGlowTexture;
import com.groid.cinematics.added.devourer.client.overlay.SpaceFractureOverlay;
import com.groid.cinematics.added.devourer.client.render.Phase2TransitionEffects;
import com.groid.cinematics.added.devourer.client.render.ScreenShaker;
import com.groid.cinematics.added.devourer.client.sound.DogBossMusic;
import com.groid.cinematics.added.devourer.entity.boss.DevourerHeadEntity;
import com.groid.cinematics.added.devourer.entity.boss.DevourerPhase;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

public final class DogDeathEffects {
    private static final int DEATH_DURATION = 200;
    private static final float PUFF_LIFE_TICKS = 16.0f;
    private static final int MAX_PUFFS = 64;
    private static boolean dying = false;
    private static float deathStart = 0.0f;
    private static final List<Puff> PUFFS = new ArrayList<Puff>();

    private DogDeathEffects() {
    }

    public static boolean isDying() {
        return dying;
    }

    private static float deathProgress() {
        Minecraft mc = Minecraft.getInstance();
        if (!dying || mc.level == null) {
            return 0.0f;
        }
        return Mth.clamp((float)(((float)mc.level.getGameTime() - deathStart) / 200.0f), (float)0.0f, (float)1.0f);
    }

    public static float bodyAlpha() {
        if (!dying) {
            return 1.0f;
        }
        float p = DogDeathEffects.deathProgress();
        return Mth.clamp((float)(1.0f - (float)Math.pow(p, 1.5) * 0.95f), (float)0.0f, (float)1.0f);
    }

    public static void onStage(byte stage, double x, double y, double z) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return;
        }
        float now = mc.level.getGameTime();
        switch (stage) {
            case 10: {
                dying = true;
                deathStart = now;
                PUFFS.clear();
                DogBossMusic.swapToEulogy();
                break;
            }
            case 11: {
                if (PUFFS.size() >= 64) break;
                PUFFS.add(new Puff(now, new Vec3(x, y, z), mc.level.random.nextLong()));
                break;
            }
            case 12: {
                SpaceFractureOverlay.flash();
                ScreenShaker.kick(2.0f, 30);
                break;
            }
            case 13: {
                Phase2TransitionEffects.deathFinale(x, y, z);
                SpaceFractureOverlay.flash();
                ScreenShaker.kick(4.0f, 55);
                break;
            }
            case 14: {
                DogBossMusic.swapToEulogy();
                break;
            }
        }
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            dying = false;
            PUFFS.clear();
            return;
        }
        boolean phaseDying = false;
        for (Entity entity : mc.level.entitiesForRendering()) {
            DevourerHeadEntity head;
            if (!(entity instanceof DevourerHeadEntity) || (head = (DevourerHeadEntity)entity).getPhase() != DevourerPhase.DYING) continue;
            phaseDying = true;
            break;
        }
        if (phaseDying && !dying) {
            dying = true;
            deathStart = mc.level.getGameTime();
            DogBossMusic.swapToEulogy();
        } else if (!phaseDying && dying) {
            dying = false;
        }
        PUFFS.removeIf(puff -> (float)mc.level.getGameTime() - puff.spawnTime >= 16.0f);
    }

    @SubscribeEvent
    public static void onRenderLevelStage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || PUFFS.isEmpty()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return;
        }
        float now = (float)mc.level.getGameTime() + event.getPartialTick();
        Vec3 cam = event.getCamera().getPosition();
        PoseStack poseStack = event.getPoseStack();
        RenderSystem.enableBlend();
        RenderSystem.depthMask((boolean)false);
        RenderSystem.disableCull();
        RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
        RenderSystem.setShaderTexture((int)0, (ResourceLocation)SoftGlowTexture.get());
        RenderSystem.blendFunc((GlStateManager.SourceFactor)GlStateManager.SourceFactor.SRC_ALPHA, (GlStateManager.DestFactor)GlStateManager.DestFactor.ONE);
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder builder = tesselator.getBuilder();
        builder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
        for (Puff puff : PUFFS) {
            float age = now - puff.spawnTime;
            if (age < 0.0f || age >= 16.0f) continue;
            float p = age / 16.0f;
            float fade = (1.0f - p) * (1.0f - p);
            poseStack.pushPose();
            poseStack.translate(puff.pos.x - cam.x, puff.pos.y - cam.y, puff.pos.z - cam.z);
            Matrix4f pose = poseStack.last().pose();
            Vec3 view = puff.pos.subtract(cam);
            Vec3 axis = view.lengthSqr() > 1.0E-4 ? view.normalize() : new Vec3(0.0, 0.0, 1.0);
            Vec3 right = axis.cross(new Vec3(0.0, 1.0, 0.0));
            if (right.lengthSqr() < 1.0E-6) {
                right = axis.cross(new Vec3(1.0, 0.0, 0.0));
            }
            right = right.normalize();
            Vec3 up = right.cross(axis).normalize();
            DogDeathEffects.softDot(builder, pose, right, up, Vec3.ZERO, 1.6f * fade, 190, 90, 255, (int)(200.0f * fade));
            DogDeathEffects.softDot(builder, pose, right, up, Vec3.ZERO, 0.8f * (1.0f - p * 0.5f), 255, 240, 255, (int)(230.0f * fade));
            DogDeathEffects.softRing(builder, pose, right, up, 0.4f + p * 3.0f, 0.35f, 230, 170, 255, (int)(150.0f * fade));
            RandomSource random = RandomSource.create((long)puff.seed);
            int shards = 3 + (int)(puff.seed & 1L);
            for (int s = 0; s < shards; ++s) {
                double angle = (double)random.nextFloat() * Math.PI * 2.0;
                Vec3 dir = right.scale(Math.cos(angle)).add(up.scale(Math.sin(angle)));
                double reach = (1.5 + (double)random.nextFloat() * 1.5) * (double)p;
                DogDeathEffects.softLine(builder, pose, right, up, dir.scale(reach * 0.5), dir.scale(reach), 0.18f * fade, 255, 235, 255, (int)(200.0f * fade));
            }
            poseStack.popPose();
        }
        tesselator.end();
        RenderSystem.enableCull();
        RenderSystem.depthMask((boolean)true);
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
    }

    private static void softDot(BufferBuilder builder, Matrix4f pose, Vec3 right, Vec3 up, Vec3 center, float size, int r, int g, int b, int a) {
        if (a < 3 || size <= 0.0f) {
            return;
        }
        Vec3 s1 = right.scale((double)size);
        Vec3 s2 = up.scale((double)size);
        DogDeathEffects.vertexTex(builder, pose, center.subtract(s1).subtract(s2), 0.0f, 0.0f, r, g, b, a);
        DogDeathEffects.vertexTex(builder, pose, center.add(s1).subtract(s2), 1.0f, 0.0f, r, g, b, a);
        DogDeathEffects.vertexTex(builder, pose, center.add(s1).add(s2), 1.0f, 1.0f, r, g, b, a);
        DogDeathEffects.vertexTex(builder, pose, center.subtract(s1).add(s2), 0.0f, 1.0f, r, g, b, a);
    }

    private static void softLine(BufferBuilder builder, Matrix4f pose, Vec3 right, Vec3 up, Vec3 from, Vec3 to, float halfWidth, int r, int g, int b, int a) {
        Vec3 normal;
        if (a < 3) {
            return;
        }
        Vec3 along = to.subtract(from);
        Vec3 side = along.cross(normal = right.cross(up));
        if (side.lengthSqr() < 1.0E-8) {
            return;
        }
        side = side.normalize().scale((double)halfWidth);
        DogDeathEffects.vertexTex(builder, pose, from.subtract(side), 0.5f, 0.0f, r, g, b, a);
        DogDeathEffects.vertexTex(builder, pose, from.add(side), 0.5f, 1.0f, r, g, b, a);
        DogDeathEffects.vertexTex(builder, pose, to.add(side), 0.5f, 1.0f, r, g, b, a);
        DogDeathEffects.vertexTex(builder, pose, to.subtract(side), 0.5f, 0.0f, r, g, b, a);
    }

    private static void softRing(BufferBuilder builder, Matrix4f pose, Vec3 u, Vec3 v, float radius, float halfWidth, int r, int g, int b, int a) {
        if (a < 3 || radius <= 0.01f) {
            return;
        }
        int segments = 24;
        for (int s = 0; s < segments; ++s) {
            double a0 = (double)s * (Math.PI * 2 / (double)segments);
            double a1 = (double)(s + 1) * (Math.PI * 2 / (double)segments);
            Vec3 d0 = u.scale(Math.cos(a0)).add(v.scale(Math.sin(a0)));
            Vec3 d1 = u.scale(Math.cos(a1)).add(v.scale(Math.sin(a1)));
            DogDeathEffects.vertexTex(builder, pose, d0.scale((double)(radius - halfWidth)), 0.5f, 0.0f, r, g, b, a);
            DogDeathEffects.vertexTex(builder, pose, d0.scale((double)(radius + halfWidth)), 0.5f, 1.0f, r, g, b, a);
            DogDeathEffects.vertexTex(builder, pose, d1.scale((double)(radius + halfWidth)), 0.5f, 1.0f, r, g, b, a);
            DogDeathEffects.vertexTex(builder, pose, d1.scale((double)(radius - halfWidth)), 0.5f, 0.0f, r, g, b, a);
        }
    }

    private static void vertexTex(BufferBuilder builder, Matrix4f pose, Vec3 pos, float u, float v, int r, int g, int b, int a) {
        builder.vertex(pose, (float)pos.x, (float)pos.y, (float)pos.z).uv(u, v).color(r, g, b, Mth.clamp((int)a, (int)0, (int)255)).endVertex();
    }

    private record Puff(float spawnTime, Vec3 pos, long seed) {
    }
}

