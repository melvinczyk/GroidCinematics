package com.groid.cinematics.added.devourer.client.render;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.groid.cinematics.added.devourer.DogConfig;
import com.groid.cinematics.added.devourer.client.atmosphere.CloudNoiseTexture;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import javax.annotation.Nullable;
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

public final class WarpRingEffects {
    private static final int RING_SEGMENTS = 28;
    private static final int MIN_RING_SEGMENTS = 10;
    private static final int MAX_RINGS = 48;
    private static final int MAX_TEARS = 12;
    private static final int TEAR_POINTS = 9;
    private static final List<Ring> RINGS = new ArrayList<Ring>();
    private static final List<Tear> TEARS = new ArrayList<Tear>();
    private static int trailCounter = 0;

    private static DogConfig.EffectQuality quality() {
        return DogConfig.CLIENT.effectQuality();
    }

    private static boolean disabled() {
        return WarpRingEffects.quality().isOff() || (Boolean)DogConfig.CLIENT.chargeEffectsEnabled.get() == false;
    }

    private WarpRingEffects() {
    }

    public static void addBurst(Entity head) {
        if (WarpRingEffects.disabled()) {
            return;
        }
        Vec3 axis = WarpRingEffects.safeAxis(head);
        long now = head.level().getGameTime();
        RandomSource random = head.level().random;
        for (int i = 0; i < 3; ++i) {
            WarpRingEffects.addRing(new Ring(head.position(), axis, now + (long)i * 2L, 2.5f + (float)i * 0.8f, 14.0f + (float)i * 3.0f, 13.0f, random.nextFloat()));
        }
        WarpRingEffects.addTear(new Tear(head.position(), axis, random.nextLong(), now, 11.0f, 16.0f));
    }

    public static void addTrailRing(Entity head) {
        if (WarpRingEffects.disabled()) {
            return;
        }
        Vec3 axis = WarpRingEffects.safeAxis(head);
        long now = head.level().getGameTime();
        RandomSource random = head.level().random;
        WarpRingEffects.addRing(new Ring(head.position(), axis, now, 2.2f, 7.5f, 9.0f, random.nextFloat()));
        if (++trailCounter % 2 == 0) {
            WarpRingEffects.addTear(new Tear(head.position(), axis, random.nextLong(), now, 4.5f, 9.0f));
        }
    }

    private static void addRing(Ring ring) {
        int cap = WarpRingEffects.quality().count(48);
        while (RINGS.size() >= cap) {
            RINGS.remove(0);
        }
        RINGS.add(ring);
    }

    private static void addTear(Tear tear) {
        int cap = WarpRingEffects.quality().count(12);
        while (TEARS.size() >= cap) {
            TEARS.remove(0);
        }
        TEARS.add(tear);
    }

    private static Vec3 safeAxis(Entity head) {
        Vec3 delta = head.getDeltaMovement();
        return delta.lengthSqr() > 1.0E-4 ? delta.normalize() : new Vec3(0.0, 1.0, 0.0);
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) {
            RINGS.clear();
            TEARS.clear();
            return;
        }
        WarpRingEffects.expire(minecraft.level.getGameTime());
    }

    @SubscribeEvent
    public static void onRenderLevelStage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || RINGS.isEmpty() && TEARS.isEmpty() || WarpRingEffects.disabled()) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) {
            return;
        }
        float now = (float)minecraft.level.getGameTime() + event.getPartialTick();
        Vec3 cameraPos = event.getCamera().getPosition();
        PoseStack poseStack = event.getPoseStack();
        RenderSystem.enableBlend();
        RenderSystem.depthMask((boolean)false);
        RenderSystem.disableCull();
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder builder = tesselator.getBuilder();
        RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
        RenderSystem.setShaderTexture((int)0, (ResourceLocation)CloudNoiseTexture.get());
        RenderSystem.defaultBlendFunc();
        builder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
        WarpRingEffects.drawDarkRings(builder, poseStack, now, cameraPos);
        WarpRingEffects.drawTearWounds(builder, poseStack, now, cameraPos);
        tesselator.end();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        RenderSystem.blendFunc((GlStateManager.SourceFactor)GlStateManager.SourceFactor.SRC_ALPHA, (GlStateManager.DestFactor)GlStateManager.DestFactor.ONE);
        builder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        WarpRingEffects.drawRingRims(builder, poseStack, now, cameraPos);
        WarpRingEffects.drawTearSeams(builder, poseStack, now, cameraPos);
        tesselator.end();
        RenderSystem.enableCull();
        RenderSystem.depthMask((boolean)true);
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
    }

    private static void expire(float now) {
        Iterator<Ring> it = RINGS.iterator();
        while (it.hasNext()) {
            Ring ring = it.next();
            if (!(now - (float)ring.spawnGameTime >= ring.lifeTicks)) continue;
            it.remove();
        }
        Iterator<Tear> tearIt = TEARS.iterator();
        while (tearIt.hasNext()) {
            Tear tear = tearIt.next();
            if (!(now - (float)tear.spawnGameTime >= tear.lifeTicks)) continue;
            tearIt.remove();
        }
    }

    private static float ringProgress(Ring ring, float now) {
        float age = now - (float)ring.spawnGameTime;
        return age < 0.0f ? -1.0f : Math.min(age / ring.lifeTicks, 1.0f);
    }

    private static float ringRadius(Ring ring, float progress) {
        float eased = 1.0f - (1.0f - progress) * (1.0f - progress);
        return Mth.lerp((float)eased, (float)ring.startRadius, (float)ring.endRadius);
    }

    private static void drawDarkRings(BufferBuilder builder, PoseStack poseStack, float now, Vec3 cameraPos) {
        for (Ring ring : RINGS) {
            float progress = WarpRingEffects.ringProgress(ring, now);
            if (progress < 0.0f || progress >= 1.0f) continue;
            float radius = WarpRingEffects.ringRadius(ring, progress);
            float fade = (float)Math.pow(1.0f - progress, 1.3);
            float width = 1.1f + progress * 1.4f;
            poseStack.pushPose();
            poseStack.translate(ring.center.x - cameraPos.x, ring.center.y - cameraPos.y, ring.center.z - cameraPos.z);
            Matrix4f pose = poseStack.last().pose();
            Vec3[] basis = WarpRingEffects.planeBasis(ring.axis);
            float uOffset = ring.uOffset + (now - (float)ring.spawnGameTime) * 0.05f;
            WarpRingEffects.drawRingTex(builder, pose, basis[0], basis[1], radius, width, uOffset, 3.0f, 12, 3, 20, (int)(215.0f * fade));
            poseStack.popPose();
        }
    }

    private static void drawRingRims(BufferBuilder builder, PoseStack poseStack, float now, Vec3 cameraPos) {
        for (Ring ring : RINGS) {
            float progress = WarpRingEffects.ringProgress(ring, now);
            if (progress < 0.0f || progress >= 1.0f) continue;
            float radius = WarpRingEffects.ringRadius(ring, progress);
            float fade = (float)Math.pow(1.0f - progress, 1.5);
            poseStack.pushPose();
            poseStack.translate(ring.center.x - cameraPos.x, ring.center.y - cameraPos.y, ring.center.z - cameraPos.z);
            Matrix4f pose = poseStack.last().pose();
            Vec3[] basis = WarpRingEffects.planeBasis(ring.axis);
            float width = 1.1f + progress * 1.4f;
            WarpRingEffects.drawRing(builder, pose, basis[0], basis[1], radius + width * 0.75f, 0.16f, 170, 55, 230, (int)(95.0f * fade));
            WarpRingEffects.drawRing(builder, pose, basis[0], basis[1], radius - width * 0.75f, 0.12f, 45, 150, 210, (int)(70.0f * fade));
            poseStack.popPose();
        }
    }

    private static float tearEnvelope(float progress) {
        return Mth.clamp((float)(progress / 0.18f), (float)0.0f, (float)1.0f) * Mth.clamp((float)((1.0f - progress) / 0.25f), (float)0.0f, (float)1.0f);
    }

    private static Vec3[] tearPoints(Tear tear) {
        RandomSource random = RandomSource.create((long)tear.seed);
        Vec3[] basis = WarpRingEffects.planeBasis(tear.axis);
        Vec3[] points = new Vec3[9];
        for (int i = 0; i < 9; ++i) {
            float fraction = (float)i / 8.0f;
            double along = (fraction * 2.0f - 1.0f) * tear.halfLength;
            float pinch = (float)Math.sin(Math.PI * (double)fraction);
            double jitterU = (random.nextFloat() - 0.5f) * 1.7f * pinch;
            double jitterV = (random.nextFloat() - 0.5f) * 1.7f * pinch;
            points[i] = tear.axis.scale(along).add(basis[0].scale(jitterU)).add(basis[1].scale(jitterV));
        }
        return points;
    }

    private static void drawTearWounds(BufferBuilder builder, PoseStack poseStack, float now, Vec3 cameraPos) {
        for (Tear tear : TEARS) {
            float age = now - (float)tear.spawnGameTime;
            float envelope = WarpRingEffects.tearEnvelope(age / tear.lifeTicks);
            if (envelope <= 0.0f) continue;
            poseStack.pushPose();
            poseStack.translate(tear.center.x - cameraPos.x, tear.center.y - cameraPos.y, tear.center.z - cameraPos.z);
            Matrix4f pose = poseStack.last().pose();
            Vec3[] points = WarpRingEffects.tearPoints(tear);
            float halfWidth = 1.15f * envelope;
            WarpRingEffects.drawBillboardBandTex(builder, pose, points, halfWidth, tear.center, cameraPos, (float)(tear.seed & 0xFFL) / 255.0f, 1.6f, 10, 2, 16, (int)(225.0f * envelope));
            poseStack.popPose();
        }
    }

    private static void drawTearSeams(BufferBuilder builder, PoseStack poseStack, float now, Vec3 cameraPos) {
        for (Tear tear : TEARS) {
            float age = now - (float)tear.spawnGameTime;
            float envelope = WarpRingEffects.tearEnvelope(age / tear.lifeTicks);
            if (envelope <= 0.0f) continue;
            poseStack.pushPose();
            poseStack.translate(tear.center.x - cameraPos.x, tear.center.y - cameraPos.y, tear.center.z - cameraPos.z);
            Matrix4f pose = poseStack.last().pose();
            Vec3[] points = WarpRingEffects.tearPoints(tear);
            WarpRingEffects.drawBillboardBand(builder, pose, points, 0.2f * envelope, tear.center, cameraPos, 245, 225, 255, (int)(215.0f * envelope));
            WarpRingEffects.drawBillboardBand(builder, pose, points, 0.5f * envelope, tear.center, cameraPos, 150, 40, 200, (int)(70.0f * envelope));
            RandomSource random = RandomSource.create((long)(tear.seed * 31L));
            Vec3[] basis = WarpRingEffects.planeBasis(tear.axis);
            int branches = 5 + (int)(tear.seed & 3L);
            float reach = tear.halfLength * 0.85f;
            for (int branch = 0; branch < branches; ++branch) {
                float flicker = 0.55f + 0.45f * (float)Math.sin(now * 1.6f + (float)branch * 2.1f + (float)(tear.seed & 7L));
                int alpha = (int)(170.0f * envelope * flicker);
                int anchor = 1 + random.nextInt(7);
                double angle = (double)random.nextFloat() * Math.PI * 2.0;
                Vec3 outward = basis[0].scale(Math.cos(angle)).add(basis[1].scale(Math.sin(angle)));
                Vec3 point = points[anchor];
                Vec3 heading = outward;
                for (int seg = 0; seg < 3; ++seg) {
                    Vec3 veer = basis[0].scale((double)((random.nextFloat() - 0.5f) * 0.6f)).add(basis[1].scale((double)((random.nextFloat() - 0.5f) * 0.6f))).add(tear.axis.scale((double)((random.nextFloat() - 0.5f) * 0.35f)));
                    heading = heading.add(veer).normalize();
                    float length = reach * (0.3f + random.nextFloat() * 0.18f) * envelope;
                    Vec3 next = point.add(heading.scale((double)length));
                    float limbWidth = (0.16f - (float)seg * 0.04f) * envelope;
                    WarpRingEffects.drawBillboardSegment(builder, pose, point, next, limbWidth, tear.center, cameraPos, 200, 120, 255, alpha);
                    if (seg == 1 && random.nextBoolean()) {
                        Vec3 forkHeading = heading.add(outward.cross(tear.axis).scale(random.nextBoolean() ? 0.9 : -0.9)).normalize();
                        Vec3 forkEnd = next.add(forkHeading.scale((double)(length * 0.7f)));
                        WarpRingEffects.drawBillboardSegment(builder, pose, next, forkEnd, limbWidth * 0.6f, tear.center, cameraPos, 200, 120, 255, (int)((float)alpha * 0.7f));
                    }
                    point = next;
                }
            }
            poseStack.popPose();
        }
    }

    private static Vec3[] planeBasis(Vec3 axis) {
        Vec3 reference = Math.abs(axis.y) > 0.98 ? new Vec3(1.0, 0.0, 0.0) : new Vec3(0.0, 1.0, 0.0);
        Vec3 u = axis.cross(reference).normalize();
        Vec3 v = axis.cross(u).normalize();
        return new Vec3[]{u, v};
    }

    private static void drawRing(BufferBuilder builder, Matrix4f pose, Vec3 u, Vec3 v, float radius, float halfWidth, int r, int g, int b, int a) {
        if (a < 3 || radius <= halfWidth) {
            return;
        }
        int segments = WarpRingEffects.quality().detail(28, 10);
        for (int s = 0; s < segments; ++s) {
            double a0 = (double)s * (Math.PI * 2 / (double)segments);
            double a1 = (double)(s + 1) * (Math.PI * 2 / (double)segments);
            Vec3 dir0 = u.scale(Math.cos(a0)).add(v.scale(Math.sin(a0)));
            Vec3 dir1 = u.scale(Math.cos(a1)).add(v.scale(Math.sin(a1)));
            WarpRingEffects.vertex(builder, pose, dir0.scale((double)(radius - halfWidth)), r, g, b, a);
            WarpRingEffects.vertex(builder, pose, dir0.scale((double)(radius + halfWidth)), r, g, b, a);
            WarpRingEffects.vertex(builder, pose, dir1.scale((double)(radius + halfWidth)), r, g, b, a);
            WarpRingEffects.vertex(builder, pose, dir1.scale((double)(radius - halfWidth)), r, g, b, a);
        }
    }

    private static void drawRingTex(BufferBuilder builder, Matrix4f pose, Vec3 u, Vec3 v, float radius, float halfWidth, float uOffset, float uTiles, int r, int g, int b, int a) {
        if (a < 3 || radius <= halfWidth) {
            return;
        }
        int segments = WarpRingEffects.quality().detail(28, 10);
        for (int s = 0; s < segments; ++s) {
            double a0 = (double)s * (Math.PI * 2 / (double)segments);
            double a1 = (double)(s + 1) * (Math.PI * 2 / (double)segments);
            float u0 = uOffset + uTiles * (float)s / (float)segments;
            float u1 = uOffset + uTiles * (float)(s + 1) / (float)segments;
            Vec3 dir0 = u.scale(Math.cos(a0)).add(v.scale(Math.sin(a0)));
            Vec3 dir1 = u.scale(Math.cos(a1)).add(v.scale(Math.sin(a1)));
            WarpRingEffects.vertexTex(builder, pose, dir0.scale((double)(radius - halfWidth)), u0, 0.0f, r, g, b, a);
            WarpRingEffects.vertexTex(builder, pose, dir0.scale((double)(radius + halfWidth)), u0, 1.0f, r, g, b, a);
            WarpRingEffects.vertexTex(builder, pose, dir1.scale((double)(radius + halfWidth)), u1, 1.0f, r, g, b, a);
            WarpRingEffects.vertexTex(builder, pose, dir1.scale((double)(radius - halfWidth)), u1, 0.0f, r, g, b, a);
        }
    }

    private static void drawBillboardBand(BufferBuilder builder, Matrix4f pose, Vec3[] points, float halfWidth, Vec3 worldCenter, Vec3 cameraPos, int r, int g, int b, int a) {
        if (a < 3) {
            return;
        }
        for (int i = 0; i < points.length - 1; ++i) {
            WarpRingEffects.drawBillboardSegment(builder, pose, points[i], points[i + 1], halfWidth, worldCenter, cameraPos, r, g, b, a);
        }
    }

    private static void drawBillboardBandTex(BufferBuilder builder, Matrix4f pose, Vec3[] points, float halfWidth, Vec3 worldCenter, Vec3 cameraPos, float uOffset, float uTiles, int r, int g, int b, int a) {
        if (a < 3) {
            return;
        }
        for (int i = 0; i < points.length - 1; ++i) {
            Vec3 side = WarpRingEffects.billboardSide(points[i], points[i + 1], worldCenter, cameraPos);
            if (side == null) continue;
            Vec3 offset = side.scale((double)halfWidth);
            float u0 = uOffset + uTiles * (float)i / (float)(points.length - 1);
            float u1 = uOffset + uTiles * (float)(i + 1) / (float)(points.length - 1);
            WarpRingEffects.vertexTex(builder, pose, points[i].subtract(offset), u0, 0.0f, r, g, b, a);
            WarpRingEffects.vertexTex(builder, pose, points[i].add(offset), u0, 1.0f, r, g, b, a);
            WarpRingEffects.vertexTex(builder, pose, points[i + 1].add(offset), u1, 1.0f, r, g, b, a);
            WarpRingEffects.vertexTex(builder, pose, points[i + 1].subtract(offset), u1, 0.0f, r, g, b, a);
        }
    }

    private static void drawBillboardSegment(BufferBuilder builder, Matrix4f pose, Vec3 from, Vec3 to, float halfWidth, Vec3 worldCenter, Vec3 cameraPos, int r, int g, int b, int a) {
        Vec3 side = WarpRingEffects.billboardSide(from, to, worldCenter, cameraPos);
        if (side == null) {
            return;
        }
        Vec3 offset = side.scale((double)halfWidth);
        WarpRingEffects.vertex(builder, pose, from.subtract(offset), r, g, b, a);
        WarpRingEffects.vertex(builder, pose, from.add(offset), r, g, b, a);
        WarpRingEffects.vertex(builder, pose, to.add(offset), r, g, b, a);
        WarpRingEffects.vertex(builder, pose, to.subtract(offset), r, g, b, a);
    }

    @Nullable
    private static Vec3 billboardSide(Vec3 from, Vec3 to, Vec3 worldCenter, Vec3 cameraPos) {
        Vec3 toCamera;
        Vec3 segment = to.subtract(from);
        Vec3 side = segment.cross(toCamera = cameraPos.subtract(worldCenter.add(from.add(to).scale(0.5))));
        if (side.lengthSqr() < 1.0E-6 && (side = segment.cross(new Vec3(0.0, 1.0, 0.0))).lengthSqr() < 1.0E-6) {
            return null;
        }
        return side.normalize();
    }

    private static void vertex(BufferBuilder builder, Matrix4f pose, Vec3 pos, int r, int g, int b, int a) {
        builder.vertex(pose, (float)pos.x, (float)pos.y, (float)pos.z).color(r, g, b, Mth.clamp((int)a, (int)0, (int)255)).endVertex();
    }

    private static void vertexTex(BufferBuilder builder, Matrix4f pose, Vec3 pos, float u, float v, int r, int g, int b, int a) {
        builder.vertex(pose, (float)pos.x, (float)pos.y, (float)pos.z).uv(u, v).color(r, g, b, Mth.clamp((int)a, (int)0, (int)255)).endVertex();
    }

    private record Ring(Vec3 center, Vec3 axis, long spawnGameTime, float startRadius, float endRadius, float lifeTicks, float uOffset) {
    }

    private record Tear(Vec3 center, Vec3 axis, long seed, long spawnGameTime, float halfLength, float lifeTicks) {
    }
}

