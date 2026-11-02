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
import com.groid.cinematics.added.devourer.client.atmosphere.SoftGlowTexture;
import com.groid.cinematics.added.devourer.client.overlay.SpaceFractureOverlay;
import com.groid.cinematics.added.devourer.client.render.DogIntroEffects;
import com.groid.cinematics.added.devourer.client.render.ScreenShaker;
import com.groid.cinematics.added.devourer.client.render.SoftRibbon;
import com.groid.cinematics.added.devourer.client.sound.DogBossMusic;
import com.groid.cinematics.added.devourer.entity.boss.DevourerHeadEntity;
import com.groid.cinematics.added.devourer.entity.boss.DevourerPhase;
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

public final class Phase2TransitionEffects {
    private static final float VORTEX_RADIUS = 30.0f;
    private static final float VORTEX_GROW_TICKS = 30.0f;
    private static final float VORTEX_COLLAPSE_TICKS = 10.0f;
    private static final float VORTEX_SPIN_RAD_PER_TICK = 0.045f;
    private static final int VORTEX_ARMS = 4;
    private static final int ARM_POINTS = 22;
    private static final double HIDE_RADIUS = 7.0;
    private static final int SUCTION_STREAKS = 14;
    private static final float[] CRACK_REACH = new float[]{6.0f, 12.0f, 25.0f};
    private static final int[] CRACK_SEAMS = new int[]{4, 6, 9};
    private static final float[] CRACK_LIFE_TICKS = new float[]{50.0f, 60.0f, 400.0f};
    private static final float CRACK_SHOCKWAVE_RADIUS = 15.0f;
    private static final float CRACK_SHOCKWAVE_LIFE = 10.0f;
    private static final float UNLEASH_RING_RADIUS = 80.0f;
    private static final float UNLEASH_RING_LIFE = 22.0f;
    private static final int UNLEASH_STREAKS = 26;
    private static final float UNLEASH_STREAK_LIFE = 18.0f;
    private static final float UNLEASH_SHAKE_DEG = 3.2f;
    private static final int UNLEASH_SHAKE_TICKS = 50;
    private static final int RIPPLE_WAVES = 3;
    private static final int RIPPLES_PER_WAVE = 10;
    private static final float RIPPLE_WAVE_DELAY = 7.0f;
    private static final float RIPPLE_BASE_DISTANCE = 22.0f;
    private static final float RIPPLE_WAVE_SPACING = 24.0f;
    private static final float RIPPLE_LIFE_TICKS = 26.0f;
    private static final int MAX_MINI_RIFTS = 8;
    private static final float MINI_RIFT_LIFE_TICKS = 32.0f;
    private static final float MINI_RIFT_BIG_LIFE_TICKS = 55.0f;
    private static final float MINI_RIFT_RADIUS = 7.0f;
    private static final float MINI_RIFT_STAGE_TICKS = 6.0f;
    @Nullable
    private static Vec3 vortexPos = null;
    private static float vortexOpenedAt = 0.0f;
    private static float vortexCollapsedAt = 0.0f;
    private static boolean transitionActive = false;
    private static float unleashAt = -1.0f;
    private static long unleashSeed = 0L;
    private static final List<Crack> CRACKS = new ArrayList<Crack>();
    private static final List<Shockwave> SHOCKWAVES = new ArrayList<Shockwave>();
    private static final List<Ripple> RIPPLES = new ArrayList<Ripple>();
    private static final List<MiniRift> MINI_RIFTS = new ArrayList<MiniRift>();
    private static int scanCooldown = 0;
    private static int orphanTicks = 0;
    private static final int VORTEX_ORPHAN_SCANS = 30;
    private static final int SCAN_INTERVAL_TICKS = 20;
    private static final Vec3[] RIPPLE_PTS = new Vec3[3];
    private static final float[] RIPPLE_W = new float[3];
    private static final int[] RIPPLE_A = new int[3];
    private static final Vec3[] RIPPLE_SIDE = new Vec3[3];
    private static final Vec3[] ARM_PTS = new Vec3[23];
    private static final float[] ARM_W = new float[23];
    private static final int[] ARM_A = new int[23];
    private static final int[] ARM_RGB = new int[23];
    private static final Vec3[] ARM_SIDE = new Vec3[23];
    private static final float[] SEAM_WIDTH = new float[4];
    private static final float[] SEAM_CORE_W = new float[4];
    private static final float[] SEAM_GHOST_W = new float[4];
    private static final int[] SEAM_CORE_A = new int[4];
    private static final int[] SEAM_GHOST_A = new int[4];
    private static final Vec3[] SEAM_SIDE = new Vec3[4];
    private static Vec3 DOT_AXIS_A = new Vec3(1.0, 0.0, 0.0);
    private static Vec3 DOT_AXIS_B = new Vec3(0.0, 1.0, 0.0);

    private Phase2TransitionEffects() {
    }

    public static void onStage(byte stage, double x, double y, double z) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) {
            return;
        }
        float now = minecraft.level.getGameTime();
        Vec3 pos = new Vec3(x, y, z);
        switch (stage) {
            case 0: {
                vortexPos = pos;
                vortexOpenedAt = now;
                vortexCollapsedAt = 0.0f;
                transitionActive = true;
                unleashAt = -1.0f;
                CRACKS.clear();
                break;
            }
            case 1: {
                SHOCKWAVES.add(new Shockwave(now, 10.0f, 8.0f, 0.5f));
                break;
            }
            case 2: {
                break;
            }
            case 19: {
                vortexCollapsedAt = now;
                transitionActive = false;
                orphanTicks = 0;
                break;
            }
            case 3: {
                DogBossMusic.swapToPhase2();
                break;
            }
            case 4: {
                Phase2TransitionEffects.addCrack(1, pos, now);
                break;
            }
            case 5: {
                Phase2TransitionEffects.addCrack(2, pos, now);
                break;
            }
            case 6: {
                Phase2TransitionEffects.addCrack(3, pos, now);
                vortexCollapsedAt = now;
                break;
            }
            case 7: {
                unleashAt = now;
                unleashSeed = minecraft.level.random.nextLong();
                transitionActive = false;
                SHOCKWAVES.add(new Shockwave(now, 80.0f, 22.0f, 1.0f));
                SHOCKWAVES.add(new Shockwave(now + 5.0f, 56.0f, 22.0f, 0.8f));
                SHOCKWAVES.add(new Shockwave(now + 11.0f, 92.0f, 26.400002f, 0.6f));
                RandomSource random = minecraft.level.random;
                for (int wave = 0; wave < 3; ++wave) {
                    for (int i = 0; i < 10; ++i) {
                        float distance = 22.0f + (float)wave * 24.0f + (random.nextFloat() - 0.5f) * 10.0f;
                        float size = (7.0f - (float)wave * 1.2f) * (0.75f + random.nextFloat() * 0.5f);
                        RIPPLES.add(new Ripple(now + 3.0f + (float)wave * 7.0f + random.nextFloat() * 3.0f, (double)random.nextFloat() * Math.PI * 2.0, distance, size, random.nextLong()));
                    }
                }
                ScreenShaker.kick(3.2f, 50);
                SpaceFractureOverlay.flash();
                break;
            }
            case 8: {
                Phase2TransitionEffects.addMiniRift(new MiniRift(now, pos, minecraft.level.random.nextLong(), 32.0f, false));
                ScreenShaker.tremor(0.4f, 10);
                break;
            }
            case 9: {
                Phase2TransitionEffects.addMiniRift(new MiniRift(now, pos, minecraft.level.random.nextLong(), 55.0f, true));
                ScreenShaker.tremor(0.4f, 10);
                break;
            }
        }
    }

    public static void worldBurst(double x, double y, double z, float maxRadius, int rings, float strength) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) {
            return;
        }
        float now = minecraft.level.getGameTime();
        vortexPos = new Vec3(x, y, z);
        vortexOpenedAt = now + 1000000.0f;
        vortexCollapsedAt = 0.0f;
        transitionActive = false;
        for (int i = 0; i < rings; ++i) {
            SHOCKWAVES.add(new Shockwave(now + (float)i * 4.0f, maxRadius * (0.55f + 0.45f * (float)i / (float)Math.max(1, rings - 1)), 22.0f * (1.0f + 0.2f * (float)i), strength * (1.0f - (float)i * 0.18f)));
        }
    }

    public static void deathFinale(double x, double y, double z) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) {
            return;
        }
        float now = minecraft.level.getGameTime();
        vortexPos = new Vec3(x, y, z);
        vortexOpenedAt = now + 1000000.0f;
        vortexCollapsedAt = 0.0f;
        transitionActive = false;
        unleashAt = now;
        unleashSeed = minecraft.level.random.nextLong();
        SHOCKWAVES.add(new Shockwave(now, 60.0f, 22.0f, 1.0f));
        SHOCKWAVES.add(new Shockwave(now + 4.0f, 95.0f, 26.400002f, 0.85f));
        SHOCKWAVES.add(new Shockwave(now + 9.0f, 130.0f, 30.8f, 0.7f));
        SHOCKWAVES.add(new Shockwave(now + 15.0f, 170.0f, 35.2f, 0.55f));
        RandomSource random = minecraft.level.random;
        for (int wave = 0; wave < 5; ++wave) {
            for (int i = 0; i < 12; ++i) {
                float distance = 18.0f + (float)wave * 26.0f + (random.nextFloat() - 0.5f) * 12.0f;
                float size = (8.0f - (float)wave) * (0.7f + random.nextFloat() * 0.6f);
                RIPPLES.add(new Ripple(now + 2.0f + (float)wave * 6.0f + random.nextFloat() * 3.0f, (double)random.nextFloat() * Math.PI * 2.0, distance, size, random.nextLong()));
            }
        }
    }

    private static DogConfig.EffectQuality quality() {
        return DogConfig.CLIENT.effectQuality();
    }

    private static boolean riftsHidden() {
        return Phase2TransitionEffects.quality().isOff() || (Boolean)DogConfig.CLIENT.maelstromRiftsEnabled.get() == false;
    }

    private static void addMiniRift(MiniRift rift) {
        int cap = Phase2TransitionEffects.quality().count(8);
        while (MINI_RIFTS.size() >= cap) {
            MINI_RIFTS.remove(0);
        }
        MINI_RIFTS.add(rift);
    }

    private static void addCrack(int stage, Vec3 pos, float now) {
        vortexPos = pos;
        CRACKS.add(new Crack(stage, now, Minecraft.getInstance().level.random.nextLong()));
        SHOCKWAVES.add(new Shockwave(now, 15.0f * (0.7f + 0.3f * (float)stage), 10.0f, 0.45f + 0.15f * (float)stage));
    }

    private static boolean holdsVortex(DevourerPhase phase) {
        return phase == DevourerPhase.TRANSITION || phase == DevourerPhase.DEPARTING;
    }

    public static boolean shouldHide(Entity entity) {
        if (DogIntroEffects.hidesInSky(entity)) {
            return true;
        }
        if (transitionActive && vortexPos != null && entity.position().distanceToSqr(vortexPos) < 49.0) {
            return true;
        }
        for (MiniRift rift : MINI_RIFTS) {
            if (!rift.hide || !(entity.position().distanceToSqr(rift.pos) < 49.0)) continue;
            return true;
        }
        return false;
    }

    public static float ambientIntensity() {
        if (!transitionActive || vortexPos == null) {
            return 0.0f;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) {
            return 0.0f;
        }
        float age = (float)minecraft.level.getGameTime() - vortexOpenedAt;
        return Mth.clamp((float)(age / 30.0f), (float)0.0f, (float)1.0f);
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) {
            vortexPos = null;
            transitionActive = false;
            unleashAt = -1.0f;
            CRACKS.clear();
            SHOCKWAVES.clear();
            RIPPLES.clear();
            MINI_RIFTS.clear();
            orphanTicks = 0;
            return;
        }
        Phase2TransitionEffects.expire(minecraft.level.getGameTime());
        if (--scanCooldown > 0) {
            return;
        }
        scanCooldown = 20;
        if (!transitionActive) {
            for (Entity entity : minecraft.level.entitiesForRendering()) {
                DevourerHeadEntity head;
                if (!(entity instanceof DevourerHeadEntity) || !(head = (DevourerHeadEntity)entity).isAlive() || !Phase2TransitionEffects.holdsVortex(head.getPhase())) continue;
                vortexPos = head.getVortexPos();
                vortexOpenedAt = (float)minecraft.level.getGameTime() - 30.0f;
                vortexCollapsedAt = 0.0f;
                transitionActive = true;
                orphanTicks = 0;
                break;
            }
        } else if (vortexPos != null) {
            boolean stillTransitioning = false;
            boolean headPresent = false;
            for (Entity entity : minecraft.level.entitiesForRendering()) {
                if (!(entity instanceof DevourerHeadEntity)) continue;
                DevourerHeadEntity head = (DevourerHeadEntity)entity;
                headPresent = true;
                if (!Phase2TransitionEffects.holdsVortex(head.getPhase())) continue;
                stillTransitioning = true;
                break;
            }
            if (stillTransitioning) {
                orphanTicks = 0;
            } else if (unleashAt < 0.0f && (headPresent || ++orphanTicks >= 30)) {
                transitionActive = false;
                vortexPos = null;
                vortexCollapsedAt = 0.0f;
                orphanTicks = 0;
                CRACKS.clear();
                SHOCKWAVES.clear();
                RIPPLES.clear();
            }
        }
    }

    @SubscribeEvent
    public static void onRenderLevelStage(RenderLevelStageEvent event) {
        boolean mainShow;
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) {
            return;
        }
        boolean vortexVisible = vortexPos != null && (transitionActive || vortexCollapsedAt > 0.0f);
        boolean unleashing = unleashAt >= 0.0f;
        boolean bl = mainShow = vortexPos != null && (vortexVisible || !CRACKS.isEmpty() || !SHOCKWAVES.isEmpty() || !RIPPLES.isEmpty() || unleashing);
        if (!mainShow && MINI_RIFTS.isEmpty()) {
            return;
        }
        if (Phase2TransitionEffects.quality().isOff()) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) {
            return;
        }
        float now = (float)minecraft.level.getGameTime() + event.getPartialTick();
        Vec3 cameraPos = event.getCamera().getPosition();
        PoseStack poseStack = event.getPoseStack();
        Vec3 u = new Vec3(1.0, 0.0, 0.0);
        Vec3 v = new Vec3(0.0, 0.0, 1.0);
        DOT_AXIS_A = u;
        DOT_AXIS_B = v;
        float vortexEnvelope = Phase2TransitionEffects.vortexEnvelope(now);
        RenderSystem.enableBlend();
        RenderSystem.depthMask((boolean)false);
        RenderSystem.disableCull();
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder builder = tesselator.getBuilder();
        if (mainShow && vortexEnvelope > 0.0f) {
            poseStack.pushPose();
            poseStack.translate(Phase2TransitionEffects.vortexPos.x - cameraPos.x, Phase2TransitionEffects.vortexPos.y - cameraPos.y, Phase2TransitionEffects.vortexPos.z - cameraPos.z);
            RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
            RenderSystem.setShaderTexture((int)0, (ResourceLocation)CloudNoiseTexture.get());
            RenderSystem.defaultBlendFunc();
            builder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
            Phase2TransitionEffects.drawVortexBody(builder, poseStack.last().pose(), u, v, now, vortexEnvelope);
            tesselator.end();
            poseStack.popPose();
        }
        RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
        RenderSystem.setShaderTexture((int)0, (ResourceLocation)SoftGlowTexture.get());
        RenderSystem.blendFunc((GlStateManager.SourceFactor)GlStateManager.SourceFactor.SRC_ALPHA, (GlStateManager.DestFactor)GlStateManager.DestFactor.ONE);
        builder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
        if (mainShow) {
            poseStack.pushPose();
            poseStack.translate(Phase2TransitionEffects.vortexPos.x - cameraPos.x, Phase2TransitionEffects.vortexPos.y - cameraPos.y, Phase2TransitionEffects.vortexPos.z - cameraPos.z);
            Matrix4f pose = poseStack.last().pose();
            if (vortexEnvelope > 0.0f) {
                Phase2TransitionEffects.drawVortexGlow(builder, pose, u, v, now, vortexEnvelope);
            }
            Phase2TransitionEffects.drawCracks(builder, pose, u, v, now);
            Phase2TransitionEffects.drawShockwaves(builder, pose, u, v, now);
            if (unleashing) {
                Phase2TransitionEffects.drawUnleashBurst(builder, pose, u, v, now);
                Phase2TransitionEffects.drawRipples(builder, pose, u, v, now);
            }
            poseStack.popPose();
        }
        if (!Phase2TransitionEffects.riftsHidden()) {
            for (MiniRift rift : MINI_RIFTS) {
                poseStack.pushPose();
                poseStack.translate(rift.pos.x - cameraPos.x, rift.pos.y - cameraPos.y, rift.pos.z - cameraPos.z);
                Phase2TransitionEffects.drawMiniRift(builder, poseStack.last().pose(), u, v, rift, now);
                poseStack.popPose();
            }
        }
        tesselator.end();
        RenderSystem.enableCull();
        RenderSystem.depthMask((boolean)true);
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
    }

    private static float vortexEnvelope(float now) {
        if (vortexPos == null) {
            return 0.0f;
        }
        float grow = Mth.clamp((float)((now - vortexOpenedAt) / 30.0f), (float)0.0f, (float)1.0f);
        grow = grow * grow * (3.0f - 2.0f * grow);
        if (vortexCollapsedAt > 0.0f) {
            float collapse = 1.0f - Mth.clamp((float)((now - vortexCollapsedAt) / 10.0f), (float)0.0f, (float)1.0f);
            return grow * collapse * collapse;
        }
        return grow;
    }

    private static void drawVortexBody(BufferBuilder builder, Matrix4f pose, Vec3 u, Vec3 v, float now, float envelope) {
        float spin = now * 0.045f;
        int ringCount = 7;
        for (int i = 0; i < ringCount; ++i) {
            float fraction = ((float)i + 0.5f) / (float)ringCount;
            float radius = 30.0f * envelope * fraction;
            float halfWidth = 30.0f * envelope * 0.6f / (float)ringCount * 1.6f;
            float ringSpin = spin * (2.2f - 1.4f * fraction);
            float body = (float)Math.sin(Math.PI * (double)Math.min(fraction * 1.15f, 1.0f));
            int alpha = (int)(235.0f * body * envelope);
            Phase2TransitionEffects.drawRingTex(builder, pose, Phase2TransitionEffects.rotate(u, v, ringSpin), Phase2TransitionEffects.rotateV(u, v, ringSpin), radius, halfWidth, (float)i * 0.37f + now * (0.01f + 0.012f * (1.0f - fraction)), 3.0f + (float)i * 0.7f, 22, 8, 36, alpha);
        }
    }

    private static void drawVortexGlow(BufferBuilder builder, Matrix4f pose, Vec3 u, Vec3 v, float now, float envelope) {
        float spin = now * 0.045f;
        float maxRadius = 30.0f * envelope;
        SoftRibbon.SideAxis inPlane = SoftRibbon.inPlane(u.cross(v));
        for (int arm = 0; arm < 4; ++arm) {
            double armOffset = (double)arm * 1.5707963267948966 + (double)spin * 1.6;
            for (int k = 0; k <= 22; ++k) {
                float fraction = (float)k / 22.0f;
                double theta = armOffset + (double)fraction * Math.PI * 2.6;
                double radius = (double)maxRadius * Math.pow(fraction, 0.75);
                Phase2TransitionEffects.ARM_PTS[k] = u.scale(Math.cos(theta) * radius).add(v.scale(Math.sin(theta) * radius));
                Phase2TransitionEffects.ARM_W[k] = 0.5f + 2.4f * (1.0f - fraction) * envelope;
                Phase2TransitionEffects.ARM_A[k] = (int)(150.0f * envelope * (0.35f + 0.65f * (1.0f - fraction)));
                int r = (int)(255.0f * (1.0f - fraction * 0.55f));
                int g = (int)(60.0f + 40.0f * (1.0f - fraction));
                Phase2TransitionEffects.ARM_RGB[k] = r << 16 | g << 8 | 0xFF;
            }
            SoftRibbon.draw(builder, pose, ARM_PTS, ARM_W, ARM_A, ARM_RGB, 23, 0, 0, 0, inPlane, ARM_SIDE);
        }
        float flare = vortexCollapsedAt > 0.0f ? 1.8f : 1.0f;
        float pulse = 0.9f + 0.1f * (float)Math.sin(now * 0.7f);
        Phase2TransitionEffects.drawSoftDot(builder, pose, Vec3.ZERO, maxRadius * 0.55f * flare * pulse, 255, 235, 255, (int)(230.0f * envelope));
        Phase2TransitionEffects.drawSoftDot(builder, pose, Vec3.ZERO, maxRadius * 0.3f * flare, 255, 255, 255, (int)(255.0f * envelope));
        Phase2TransitionEffects.drawSoftDot(builder, pose, Vec3.ZERO, maxRadius * 0.95f, 200, 90, 255, (int)(90.0f * envelope));
        RandomSource random = RandomSource.create((long)218558477L);
        for (int i = 0; i < 14; ++i) {
            double baseAngle = (double)random.nextFloat() * Math.PI * 2.0;
            float phase = random.nextFloat();
            float speed = 0.02f + random.nextFloat() * 0.02f;
            float progress = (now * speed + phase) % 1.0f;
            double radius = maxRadius * (1.05f - progress);
            double angle = baseAngle + (double)spin * 2.0 + (double)progress * 2.2;
            Vec3 from = u.scale(Math.cos(angle) * radius).add(v.scale(Math.sin(angle) * radius));
            double radius2 = radius - (double)(maxRadius * 0.09f);
            double angle2 = angle + 0.16;
            Vec3 to = u.scale(Math.cos(angle2) * radius2).add(v.scale(Math.sin(angle2) * radius2));
            int alpha = (int)((double)(170.0f * envelope) * Math.sin(Math.PI * (double)progress));
            Phase2TransitionEffects.drawSoftLine(builder, pose, from, to, 0.35f, 220, 170, 255, alpha);
        }
    }

    private static void drawCracks(BufferBuilder builder, Matrix4f pose, Vec3 u, Vec3 v, float now) {
        for (Crack crack : CRACKS) {
            float progress;
            int idx = crack.stage - 1;
            float age = now - crack.spawnTime;
            float life = CRACK_LIFE_TICKS[idx];
            if (unleashAt >= 0.0f) {
                life = Math.min(life, unleashAt - crack.spawnTime + 15.0f);
            }
            if ((progress = age / life) <= 0.0f || progress >= 1.0f) continue;
            float open = Mth.clamp((float)(age / 3.0f), (float)0.0f, (float)1.0f);
            float fade = Mth.clamp((float)((1.0f - progress) / 0.25f), (float)0.0f, (float)1.0f);
            float envelope = open * fade;
            float reach = CRACK_REACH[idx];
            RandomSource random = RandomSource.create((long)crack.seed);
            int seams = CRACK_SEAMS[idx];
            Phase2TransitionEffects.drawSoftDot(builder, pose, Vec3.ZERO, reach * 0.3f * envelope, 255, 245, 255, (int)(235.0f * envelope));
            for (int s = 0; s < seams; ++s) {
                int k;
                double angle = (double)random.nextFloat() * Math.PI * 2.0;
                Vec3 dir = u.scale(Math.cos(angle)).add(v.scale(Math.sin(angle)));
                Vec3 side = u.scale(-Math.sin(angle)).add(v.scale(Math.cos(angle)));
                float length = reach * (0.65f + random.nextFloat() * 0.35f) * open;
                Vec3 point = Vec3.ZERO;
                Vec3[] pts = new Vec3[4];
                pts[0] = point;
                for (int k2 = 1; k2 < 4; ++k2) {
                    float along = length * (float)k2 / 3.0f;
                    double kink = (double)((random.nextFloat() - 0.5f) * reach * 0.22f) * (k2 < 3 ? 1.0 : 0.4);
                    pts[k2] = dir.scale((double)along).add(side.scale(kink));
                }
                float flicker = 0.7f + 0.3f * (float)Math.sin(now * 1.9f + (float)s * 2.3f + (float)crack.stage);
                Vec3 planeNormal = DOT_AXIS_A.cross(DOT_AXIS_B);
                for (k = 0; k < 4; ++k) {
                    float taper = 1.0f - (float)k / 4.5f;
                    Phase2TransitionEffects.SEAM_WIDTH[k] = taper * envelope;
                }
                for (k = 0; k < 4; ++k) {
                    Phase2TransitionEffects.SEAM_CORE_W[k] = SEAM_WIDTH[k] * 0.65f;
                    Phase2TransitionEffects.SEAM_GHOST_W[k] = SEAM_WIDTH[k] * 1.5f;
                    Phase2TransitionEffects.SEAM_CORE_A[k] = (int)(220.0f * envelope * flicker);
                    Phase2TransitionEffects.SEAM_GHOST_A[k] = (int)(80.0f * envelope * flicker);
                }
                SoftRibbon.draw(builder, pose, pts, SEAM_GHOST_W, SEAM_GHOST_A, 4, 170, 60, 235, SoftRibbon.inPlane(planeNormal), SEAM_SIDE);
                SoftRibbon.draw(builder, pose, pts, SEAM_CORE_W, SEAM_CORE_A, 4, 255, 240, 255, SoftRibbon.inPlane(planeNormal), SEAM_SIDE);
                if ((s & 1) != 0) continue;
                Vec3 forkDir = dir.add(side.scale(random.nextBoolean() ? 0.8 : -0.8)).normalize();
                Vec3 forkEnd = pts[2].add(forkDir.scale((double)(length * 0.35f)));
                Phase2TransitionEffects.drawSoftLine(builder, pose, pts[2], forkEnd, 0.4f * envelope, 230, 180, 255, (int)(150.0f * envelope * flicker));
            }
        }
    }

    private static void drawShockwaves(BufferBuilder builder, Matrix4f pose, Vec3 u, Vec3 v, float now) {
        for (Shockwave wave : SHOCKWAVES) {
            float progress;
            float age = now - wave.spawnTime;
            if (age < 0.0f || (progress = age / wave.lifeTicks) >= 1.0f) continue;
            float eased = 1.0f - (1.0f - progress) * (1.0f - progress);
            float radius = wave.maxRadius * eased;
            float fade = (float)Math.pow(1.0f - progress, 1.4);
            float width = 0.8f + radius * 0.06f;
            int alpha = (int)(200.0f * fade * wave.strength);
            Phase2TransitionEffects.drawSoftRing(builder, pose, u, v, radius, width, 235, 190, 255, alpha);
            Phase2TransitionEffects.drawSoftRing(builder, pose, u, v, radius * 0.96f, width * 0.55f, 255, 250, 255, (int)((float)alpha * 0.8f));
        }
    }

    private static void drawUnleashBurst(BufferBuilder builder, Matrix4f pose, Vec3 u, Vec3 v, float now) {
        float age = now - unleashAt;
        if (age < 0.0f || age > 24.0f) {
            return;
        }
        float progress = Mth.clamp((float)(age / 18.0f), (float)0.0f, (float)1.0f);
        float fade = (float)Math.pow(1.0f - progress, 1.2);
        Phase2TransitionEffects.drawSoftDot(builder, pose, Vec3.ZERO, 26.0f * (1.0f - progress * 0.6f), 255, 250, 255, (int)(255.0f * fade));
        Phase2TransitionEffects.drawSoftDot(builder, pose, Vec3.ZERO, 44.0f * (1.0f - progress * 0.4f), 220, 120, 255, (int)(140.0f * fade));
        RandomSource random = RandomSource.create((long)unleashSeed);
        float eased = 1.0f - (1.0f - progress) * (1.0f - progress);
        for (int i = 0; i < 26; ++i) {
            double angle = (double)random.nextFloat() * Math.PI * 2.0;
            float speedScale = 0.6f + random.nextFloat() * 0.4f;
            Vec3 dir = u.scale(Math.cos(angle)).add(v.scale(Math.sin(angle)));
            double headDist = 72.0f * eased * speedScale;
            double tailDist = Math.max(0.0, headDist - 6.0 - (double)random.nextFloat() * 6.0);
            Phase2TransitionEffects.drawSoftLine(builder, pose, dir.scale(tailDist), dir.scale(headDist), 0.45f + 0.5f * fade, 255, 220, 255, (int)(220.0f * fade));
        }
    }

    private static void drawRipples(BufferBuilder builder, Matrix4f pose, Vec3 u, Vec3 v, float now) {
        for (Ripple ripple : RIPPLES) {
            float progress;
            float age = now - ripple.spawnTime;
            if (age < 0.0f || (progress = age / 26.0f) >= 1.0f) continue;
            float open = Mth.clamp((float)(age / 2.0f), (float)0.0f, (float)1.0f);
            float fade = Mth.clamp((float)((1.0f - progress) / 0.35f), (float)0.0f, (float)1.0f);
            float envelope = open * fade;
            Vec3 center = u.scale(Math.cos(ripple.angle) * (double)ripple.distance).add(v.scale(Math.sin(ripple.angle) * (double)ripple.distance));
            RandomSource random = RandomSource.create((long)ripple.seed);
            float flicker = 0.7f + 0.3f * (float)Math.sin(now * 2.3f + (float)(ripple.seed & 7L));
            Phase2TransitionEffects.drawSoftDot(builder, pose, center, ripple.size * 0.4f * envelope, 255, 245, 255, (int)(220.0f * envelope));
            int seams = 3 + (int)(ripple.seed & 1L);
            for (int s = 0; s < seams; ++s) {
                double angle = (double)random.nextFloat() * Math.PI * 2.0;
                Vec3 dir = u.scale(Math.cos(angle)).add(v.scale(Math.sin(angle)));
                Vec3 side = u.scale(-Math.sin(angle)).add(v.scale(Math.cos(angle)));
                float length = ripple.size * (0.7f + random.nextFloat() * 0.5f) * open;
                Vec3 mid = center.add(dir.scale((double)(length * 0.55f))).add(side.scale((double)((random.nextFloat() - 0.5f) * ripple.size * 0.3f)));
                Vec3 end = center.add(dir.scale((double)length));
                Phase2TransitionEffects.RIPPLE_PTS[0] = center;
                Phase2TransitionEffects.RIPPLE_PTS[1] = mid;
                Phase2TransitionEffects.RIPPLE_PTS[2] = end;
                Phase2TransitionEffects.RIPPLE_W[0] = 0.45f * envelope;
                Phase2TransitionEffects.RIPPLE_W[1] = 0.375f * envelope;
                Phase2TransitionEffects.RIPPLE_W[2] = 0.3f * envelope;
                Phase2TransitionEffects.RIPPLE_A[0] = (int)(200.0f * envelope * flicker);
                Phase2TransitionEffects.RIPPLE_A[1] = (int)(192.0f * envelope * flicker);
                Phase2TransitionEffects.RIPPLE_A[2] = (int)(185.0f * envelope * flicker);
                Phase2TransitionEffects.drawSoftLine(builder, pose, center, end, 1.0f * envelope, 175, 65, 235, (int)(70.0f * envelope * flicker));
                SoftRibbon.draw(builder, pose, RIPPLE_PTS, RIPPLE_W, RIPPLE_A, 3, 255, 240, 255, SoftRibbon.inPlane(u.cross(v)), RIPPLE_SIDE);
            }
        }
    }

    private static void drawMiniRift(BufferBuilder builder, Matrix4f pose, Vec3 u, Vec3 v, MiniRift rift, float now) {
        float age = now - rift.spawnTime;
        float progress = age / rift.lifeTicks;
        if (progress < 0.0f || progress >= 1.0f) {
            return;
        }
        float fadeOut = Mth.clamp((float)((1.0f - progress) / 0.3f), (float)0.0f, (float)1.0f);
        int stage = Mth.clamp((int)((int)(age / 6.0f) + 1), (int)1, (int)3);
        int idx = stage - 1;
        float reach = CRACK_REACH[idx];
        int seams = CRACK_SEAMS[idx];
        float stageAge = age - (float)(stage - 1) * 6.0f;
        float open = Mth.clamp((float)(stageAge / 2.5f), (float)0.0f, (float)1.0f);
        float envelope = fadeOut * (0.6f + 0.4f * open);
        float ringRadius = reach * 1.6f * Mth.clamp((float)(stageAge / 6.0f), (float)0.0f, (float)1.0f);
        float ringFade = (1.0f - Mth.clamp((float)(stageAge / 6.0f), (float)0.0f, (float)1.0f)) * fadeOut;
        if (ringRadius > 0.5f) {
            Phase2TransitionEffects.drawSoftRing(builder, pose, u, v, ringRadius, 0.8f + ringRadius * 0.05f, 235, 190, 255, (int)(170.0f * ringFade));
        }
        Phase2TransitionEffects.drawSoftDot(builder, pose, Vec3.ZERO, reach * 0.32f * envelope, 255, 245, 255, (int)(235.0f * envelope));
        RandomSource random = RandomSource.create((long)rift.seed);
        for (int s = 0; s < seams; ++s) {
            double angle = (double)random.nextFloat() * Math.PI * 2.0;
            Vec3 dir = u.scale(Math.cos(angle)).add(v.scale(Math.sin(angle)));
            Vec3 side = u.scale(-Math.sin(angle)).add(v.scale(Math.cos(angle)));
            float length = reach * (0.65f + random.nextFloat() * 0.35f) * (0.5f + 0.5f * open);
            Vec3[] pts = new Vec3[4];
            pts[0] = Vec3.ZERO;
            for (int k = 1; k < 4; ++k) {
                float along = length * (float)k / 3.0f;
                double kink = (double)((random.nextFloat() - 0.5f) * reach * 0.22f) * (k < 3 ? 1.0 : 0.4);
                pts[k] = dir.scale((double)along).add(side.scale(kink));
            }
            float flicker = 0.7f + 0.3f * (float)Math.sin(now * 1.9f + (float)s * 2.3f + (float)stage);
            SoftRibbon.SideAxis seamAxis = SoftRibbon.inPlane(u.cross(v));
            for (int k = 0; k < 4; ++k) {
                float taper = 1.0f - (float)k / 4.5f;
                Phase2TransitionEffects.SEAM_CORE_W[k] = 0.65f * taper * envelope;
                Phase2TransitionEffects.SEAM_GHOST_W[k] = 1.5f * taper * envelope;
                Phase2TransitionEffects.SEAM_CORE_A[k] = (int)(220.0f * envelope * flicker);
                Phase2TransitionEffects.SEAM_GHOST_A[k] = (int)(80.0f * envelope * flicker);
            }
            SoftRibbon.draw(builder, pose, pts, SEAM_GHOST_W, SEAM_GHOST_A, 4, 170, 60, 235, seamAxis, SEAM_SIDE);
            SoftRibbon.draw(builder, pose, pts, SEAM_CORE_W, SEAM_CORE_A, 4, 255, 240, 255, seamAxis, SEAM_SIDE);
            if ((s & 1) != 0) continue;
            Vec3 forkDir = dir.add(side.scale(random.nextBoolean() ? 0.8 : -0.8)).normalize();
            Vec3 forkEnd = pts[2].add(forkDir.scale((double)(length * 0.35f)));
            Phase2TransitionEffects.drawSoftLine(builder, pose, pts[2], forkEnd, 0.4f * envelope, 230, 180, 255, (int)(150.0f * envelope * flicker));
        }
    }

    private static void expire(float now) {
        Iterator<Crack> it = CRACKS.iterator();
        while (it.hasNext()) {
            Crack crack = it.next();
            float life = CRACK_LIFE_TICKS[crack.stage - 1];
            if (unleashAt >= 0.0f) {
                life = Math.min(life, unleashAt - crack.spawnTime + 15.0f);
            }
            if (!(now - crack.spawnTime >= life)) continue;
            it.remove();
        }
        SHOCKWAVES.removeIf(wave -> now - wave.spawnTime >= wave.lifeTicks);
        RIPPLES.removeIf(ripple -> now - ripple.spawnTime >= 26.0f);
        MINI_RIFTS.removeIf(rift -> now - rift.spawnTime >= rift.lifeTicks);
        if (unleashAt >= 0.0f && now - unleashAt > 24.0f && CRACKS.isEmpty() && SHOCKWAVES.isEmpty() && RIPPLES.isEmpty()) {
            unleashAt = -1.0f;
            vortexPos = null;
            vortexCollapsedAt = 0.0f;
        } else if (unleashAt < 0.0f && vortexCollapsedAt > 0.0f && !transitionActive && now - vortexCollapsedAt > 10.0f && CRACKS.isEmpty() && SHOCKWAVES.isEmpty() && RIPPLES.isEmpty()) {
            vortexPos = null;
            vortexCollapsedAt = 0.0f;
        }
    }

    private static Vec3 rotate(Vec3 u, Vec3 v, float angle) {
        return u.scale(Math.cos(angle)).add(v.scale(Math.sin(angle)));
    }

    private static Vec3 rotateV(Vec3 u, Vec3 v, float angle) {
        return u.scale(-Math.sin(angle)).add(v.scale(Math.cos(angle)));
    }

    private static void drawSoftDot(BufferBuilder builder, Matrix4f pose, Vec3 center, float size, int r, int g, int b, int a) {
        if (a < 3 || size <= 0.0f) {
            return;
        }
        Vec3 s1 = DOT_AXIS_A.scale((double)size);
        Vec3 s2 = DOT_AXIS_B.scale((double)size);
        Phase2TransitionEffects.vertexTex(builder, pose, center.subtract(s1).subtract(s2), 0.0f, 0.0f, r, g, b, a);
        Phase2TransitionEffects.vertexTex(builder, pose, center.add(s1).subtract(s2), 1.0f, 0.0f, r, g, b, a);
        Phase2TransitionEffects.vertexTex(builder, pose, center.add(s1).add(s2), 1.0f, 1.0f, r, g, b, a);
        Phase2TransitionEffects.vertexTex(builder, pose, center.subtract(s1).add(s2), 0.0f, 1.0f, r, g, b, a);
    }

    private static void drawSoftLine(BufferBuilder builder, Matrix4f pose, Vec3 from, Vec3 to, float halfWidth, int r, int g, int b, int a) {
        Vec3 normal;
        if (a < 3) {
            return;
        }
        Vec3 along = to.subtract(from);
        Vec3 side = along.cross(normal = DOT_AXIS_A.cross(DOT_AXIS_B));
        if (side.lengthSqr() < 1.0E-8) {
            return;
        }
        side = side.normalize().scale((double)halfWidth);
        Phase2TransitionEffects.vertexTex(builder, pose, from.subtract(side), 0.5f, 0.0f, r, g, b, a);
        Phase2TransitionEffects.vertexTex(builder, pose, from.add(side), 0.5f, 1.0f, r, g, b, a);
        Phase2TransitionEffects.vertexTex(builder, pose, to.add(side), 0.5f, 1.0f, r, g, b, a);
        Phase2TransitionEffects.vertexTex(builder, pose, to.subtract(side), 0.5f, 0.0f, r, g, b, a);
    }

    private static void drawSoftRing(BufferBuilder builder, Matrix4f pose, Vec3 u, Vec3 v, float radius, float halfWidth, int r, int g, int b, int a) {
        if (a < 3 || radius <= 0.01f) {
            return;
        }
        int segments = 40;
        for (int s = 0; s < segments; ++s) {
            double a0 = (double)s * (Math.PI * 2 / (double)segments);
            double a1 = (double)(s + 1) * (Math.PI * 2 / (double)segments);
            Vec3 dir0 = u.scale(Math.cos(a0)).add(v.scale(Math.sin(a0)));
            Vec3 dir1 = u.scale(Math.cos(a1)).add(v.scale(Math.sin(a1)));
            Phase2TransitionEffects.vertexTex(builder, pose, dir0.scale((double)(radius - halfWidth)), 0.5f, 0.0f, r, g, b, a);
            Phase2TransitionEffects.vertexTex(builder, pose, dir0.scale((double)(radius + halfWidth)), 0.5f, 1.0f, r, g, b, a);
            Phase2TransitionEffects.vertexTex(builder, pose, dir1.scale((double)(radius + halfWidth)), 0.5f, 1.0f, r, g, b, a);
            Phase2TransitionEffects.vertexTex(builder, pose, dir1.scale((double)(radius - halfWidth)), 0.5f, 0.0f, r, g, b, a);
        }
    }

    private static void drawRingTex(BufferBuilder builder, Matrix4f pose, Vec3 u, Vec3 v, float radius, float halfWidth, float uOffset, float uTiles, int r, int g, int b, int a) {
        if (a < 3 || radius <= 0.01f) {
            return;
        }
        int segments = 40;
        for (int s = 0; s < segments; ++s) {
            double a0 = (double)s * (Math.PI * 2 / (double)segments);
            double a1 = (double)(s + 1) * (Math.PI * 2 / (double)segments);
            float u0 = uOffset + uTiles * (float)s / (float)segments;
            float u1 = uOffset + uTiles * (float)(s + 1) / (float)segments;
            Vec3 dir0 = u.scale(Math.cos(a0)).add(v.scale(Math.sin(a0)));
            Vec3 dir1 = u.scale(Math.cos(a1)).add(v.scale(Math.sin(a1)));
            Phase2TransitionEffects.vertexTex(builder, pose, dir0.scale((double)Math.max(0.0f, radius - halfWidth)), u0, 0.0f, r, g, b, a);
            Phase2TransitionEffects.vertexTex(builder, pose, dir0.scale((double)(radius + halfWidth)), u0, 1.0f, r, g, b, a);
            Phase2TransitionEffects.vertexTex(builder, pose, dir1.scale((double)(radius + halfWidth)), u1, 1.0f, r, g, b, a);
            Phase2TransitionEffects.vertexTex(builder, pose, dir1.scale((double)Math.max(0.0f, radius - halfWidth)), u1, 0.0f, r, g, b, a);
        }
    }

    private static void vertexTex(BufferBuilder builder, Matrix4f pose, Vec3 pos, float texU, float texV, int r, int g, int b, int a) {
        builder.vertex(pose, (float)pos.x, (float)pos.y, (float)pos.z).uv(texU, texV).color(r, g, b, Mth.clamp((int)a, (int)0, (int)255)).endVertex();
    }

    private record Shockwave(float spawnTime, float maxRadius, float lifeTicks, float strength) {
    }

    private record Ripple(float spawnTime, double angle, float distance, float size, long seed) {
    }

    private record MiniRift(float spawnTime, Vec3 pos, long seed, float lifeTicks, boolean hide) {
    }

    private record Crack(int stage, float spawnTime, long seed) {
    }
}

