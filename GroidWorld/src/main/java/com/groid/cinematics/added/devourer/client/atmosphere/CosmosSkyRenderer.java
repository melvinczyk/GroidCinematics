package com.groid.cinematics.added.devourer.client.atmosphere;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.groid.cinematics.added.devourer.DogConfig;
import com.groid.cinematics.added.devourer.SkyRip;
import com.groid.cinematics.added.devourer.client.atmosphere.CloudNoiseTexture;
import com.groid.cinematics.added.devourer.client.atmosphere.DogAtmosphere;
import com.groid.cinematics.added.devourer.client.atmosphere.SoftGlowTexture;
import com.groid.cinematics.added.devourer.client.render.ScreenShaker;
import com.groid.cinematics.added.devourer.client.sound.DogMusicAnalysis;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

public final class CosmosSkyRenderer {
    private static final float DOME_RADIUS = 140.0f;
    private static final int STAR_COUNT = 300;
    private static final Vec3[] STAR_DIR;
    private static final float[] STAR_SIZE;
    private static final float[] STAR_PHASE;
    private static final List<int[]> CONSTELLATION_EDGES;
    private static float[] CONSTELLATION_WAVE;
    private static final int STRIPE_COUNT = 10;
    private static final int SPINE_POINTS = 7;
    private static final int SCATTER_PER_SCAR = 4;
    private static final float[] STRIPE_YAW;
    private static final float[] STRIPE_ELEVATION;
    private static final float[] STRIPE_HALF_LENGTH;
    private static final float[] STRIPE_WIDTH;
    private static final float[] STRIPE_DRIFT;
    private static final float[] STRIPE_BOB_AMPLITUDE;
    private static final float[] STRIPE_BOB_SPEED;
    private static final float[] STRIPE_PHASE;
    private static final float[][] SCAR_ELEVATION_KINK;
    private static final float[][] SCAR_WIDTH_JAG;
    private static final float[] STRIPE_SCROLL;
    private static final float[] STRIPE_MASK_V_DRIFT;
    private static final float[] STRIPE_U_OFFSET;
    private static final float[] STRIPE_V_OFFSET;
    private static final float[] STRIPE_SWEEP_AMPLITUDE;
    private static final float[] STRIPE_SWEEP_SPEED;
    private static final float[][] SCATTER_ALONG;
    private static final float[][] SCATTER_SIZE;
    private static final float[][] SCATTER_PHASE;
    private static final int GALAXY_ARMS = 3;
    private static final int GALAXY_DOTS_PER_ARM = 26;
    private static final float GALAXY_ELEVATION = 1.05f;
    private static final float GALAXY_YAW = 2.3f;
    private static final float GALAXY_SPAN = 0.38f;
    private static final float GALAXY_SPIN = 0.02f;
    private static final int RIFT_BASE_SLOTS = 3;
    private static final int RIFT_SLOTS = 6;
    private static final float RIFT_LIFETIME_SECONDS = 4.0f;
    private static final int SERPENT_SLOTS = 2;
    private static final float SERPENT_TRAVEL_SECONDS = 14.0f;
    private static final int SERPENT_NODES = 22;
    private static final int METEOR_SLOTS = 5;
    private static final float METEOR_TRAVEL_SECONDS = 1.1f;
    private static float p2Blend;
    private static final boolean[] STAR_KILLED;
    private static int starsKilled;
    private static final int STAR_KILL_CAP = 30;
    private static double nextAmbientAt;
    private static int ambientType;
    private static float ambientStart;
    private static long ambientSeed;
    private static int ambientStar;
    private static final float RIFT_BEAT_WIDTH = 0.42f;
    private static final float RIFT_BEAT_GLOW = 0.75f;
    private static final float STAR_BEAT_FLARE = 1.15f;
    private static final float CRACK_BEAT_GLOW = 0.7f;
    private static final float CRACK_BEAT_WIDTH = 0.4f;
    private static final float CONSTELLATION_WAVE_SECONDS = 0.72f;
    private static final float CONSTELLATION_PULSE_WIDTH = 0.55f;
    private static final float CONSTELLATION_BEAT_GLOW = 3.6f;
    private static final float CONSTELLATION_BEAT_WIDTH = 1.6f;
    private static final float CONSTELLATION_CHAIN_STAGGER = 0.55f;
    private static final float CONSTELLATION_TRIGGER_RISE = 0.22f;
    private static final float RIFT_FALLBACK_SECONDS = 1.9f;
    private static final float STAR_FALLBACK_SECONDS = 1.3f;
    private static final float CRACK_FALLBACK_SECONDS = 2.6f;
    private static float riftBeat;
    private static float starBeat;
    private static float crackBeat;
    private static float skyReact;
    private static float constellationWave;
    private static float lastBassPunch;
    private static float scarTime;
    private static float lastFrameTime;
    private static float churnSpeed;
    private static final float CHURN_ENRAGED = 1.8f;
    private static final int CRACK_ARMS = 7;
    private static final int CRACK_ARM_POINTS = 10;
    private static final Vec3 CRACK_ORIGIN;
    private static final Vec3[][] CRACK_ARM_PTS;
    private static final float CRACK_ARM_REACH = 0.62f;
    private static final int HOLE_CORNERS = 11;
    private static final float[] HOLE_CORNER_RADIUS;
    private static final float BEND_SECONDS_YAW = 1.5f;
    private static final float BEND_SECONDS_ELEVATION = 0.5f;
    private static final Vec3[] ARM_POINTS;
    private static final float[] ARM_WIDTH;
    private static final float[] ARM_ALPHA;
    private static final float[] ARM_SCRATCH_WIDTH;
    private static final int[] ARM_SCRATCH_ALPHA;
    private static final int HOLE_DEPTH_LAYERS = 4;
    private static final double MITRE_LIMIT = 2.5;
    private static final Vec3[] STRIP_SIDE;

    private CosmosSkyRenderer() {
    }

    @SubscribeEvent
    public static void onRenderLevelStage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_SKY) {
            return;
        }
        float intensity = DogAtmosphere.getIntensity();
        Minecraft minecraft = Minecraft.getInstance();
        if (intensity <= 0.0f || minecraft.level == null) {
            if (starsKilled > 0) {
                Arrays.fill(STAR_KILLED, false);
                starsKilled = 0;
            }
            p2Blend = 0.0f;
            riftBeat = 0.0f;
            starBeat = 0.0f;
            crackBeat = 0.0f;
            skyReact = 0.0f;
            constellationWave = 0.0f;
            lastBassPunch = 0.0f;
            nextAmbientAt = -1.0;
            ambientType = -1;
            return;
        }
        float time = ((float)minecraft.level.getGameTime() + event.getPartialTick()) / 20.0f;
        Matrix4f pose = event.getPoseStack().last().pose();
        float dt = lastFrameTime == 0.0f ? 0.0f : Mth.clamp((float)(time - lastFrameTime), (float)0.0f, (float)0.25f);
        lastFrameTime = time;
        churnSpeed += ((DogAtmosphere.isEnraged() ? 1.8f : 1.0f) - churnSpeed) * 0.02f;
        scarTime += dt * churnSpeed;
        float p2Target = DogAtmosphere.isPhaseTwo() ? 1.0f : 0.0f;
        if ((p2Blend = Mth.clamp((float)(p2Blend + Math.signum(p2Target - p2Blend) * dt / 2.3f), (float)0.0f, (float)1.0f)) > 0.6f) {
            CosmosSkyRenderer.tickAmbientEvents(time);
        }
        skyReact = p2Blend * ((Double)DogConfig.CLIENT.reactiveSkyIntensity.get()).floatValue();
        float bassPunch = DogMusicAnalysis.punch(DogMusicAnalysis.Band.BASS, 1.9f);
        riftBeat = skyReact * bassPunch;
        starBeat = skyReact * DogMusicAnalysis.punch(DogMusicAnalysis.Band.TREBLE, 1.3f);
        crackBeat = skyReact * DogMusicAnalysis.punch(DogMusicAnalysis.Band.MID, 2.6f);
        if (bassPunch > lastBassPunch + 0.22f) {
            constellationWave = 0.0f;
        }
        lastBassPunch = bassPunch;
        constellationWave = Math.min(constellationWave + dt / 0.72f, 2.1f);
        int nebulaRgb = DogAtmosphere.getNebulaColor();
        float flash = DogAtmosphere.getSwapFlash();
        float laserBlend = DogAtmosphere.getLaserBlend();
        float laserBoost = 1.0f + 0.25f * laserBlend;
        float heavenDim = 1.0f - 0.55f * laserBlend;
        RenderSystem.enableBlend();
        RenderSystem.depthMask((boolean)false);
        RenderSystem.disableCull();
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder builder = tesselator.getBuilder();
        RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
        RenderSystem.setShaderTexture((int)0, (ResourceLocation)CloudNoiseTexture.get());
        RenderSystem.defaultBlendFunc();
        builder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
        CosmosSkyRenderer.drawScarBodies(builder, pose, scarTime, intensity * laserBoost);
        CosmosSkyRenderer.drawCrackHoleDark(builder, pose, time, intensity);
        tesselator.end();
        RenderSystem.blendFunc((GlStateManager.SourceFactor)GlStateManager.SourceFactor.SRC_ALPHA, (GlStateManager.DestFactor)GlStateManager.DestFactor.ONE);
        builder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
        CosmosSkyRenderer.drawScarInnards(builder, pose, scarTime, nebulaRgb, intensity * laserBoost, flash);
        tesselator.end();
        RenderSystem.setShaderTexture((int)0, (ResourceLocation)SoftGlowTexture.get());
        builder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
        CosmosSkyRenderer.drawGalaxy(builder, pose, time, nebulaRgb, intensity * heavenDim, flash);
        CosmosSkyRenderer.drawStars(builder, pose, time, intensity * heavenDim, flash);
        CosmosSkyRenderer.drawConstellations(builder, pose, nebulaRgb, intensity * heavenDim, flash);
        CosmosSkyRenderer.drawVoidRifts(builder, pose, time, nebulaRgb, intensity);
        CosmosSkyRenderer.drawSerpents(builder, pose, time, nebulaRgb, intensity);
        CosmosSkyRenderer.drawMeteors(builder, pose, time, intensity * heavenDim);
        CosmosSkyRenderer.drawSkyCrack(builder, pose, time, nebulaRgb, intensity);
        CosmosSkyRenderer.drawAmbientEvent(builder, pose, time, intensity);
        tesselator.end();
        RenderSystem.enableCull();
        RenderSystem.depthMask((boolean)true);
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
    }

    private static void drawStars(BufferBuilder builder, Matrix4f pose, float time, float intensity, float flash) {
        for (int i = 0; i < 300; ++i) {
            float dead = STAR_KILLED[i] ? 1.0f : (i % 5 == 0 ? p2Blend : 0.0f);
            if (dead >= 1.0f) continue;
            float twinkle = 0.55f + 0.45f * (float)Math.sin(time * (1.7f + 1.1f * p2Blend) + STAR_PHASE[i]);
            int alpha = (int)(200.0f * (twinkle *= 1.0f + 1.15f * starBeat) * intensity * (1.0f + flash * 0.5f) * (1.0f - dead));
            if (alpha < 5) continue;
            int r = 235;
            int g = 240;
            int b = 255;
            if (i % 10 == 3 && p2Blend > 0.0f) {
                g = (int)Mth.lerp((float)p2Blend, (float)g, (float)155.0f);
                b = (int)Mth.lerp((float)p2Blend, (float)b, (float)223.0f);
                r = 255;
            }
            CosmosSkyRenderer.drawBillboardDot(builder, pose, STAR_DIR[i], STAR_SIZE[i], r, g, b, Math.min(alpha, 255));
        }
    }

    private static void drawConstellations(BufferBuilder builder, Matrix4f pose, int rgb, float intensity, float flash) {
        int r = rgb >> 16 & 0xFF;
        int g = rgb >> 8 & 0xFF;
        int b = rgb & 0xFF;
        int alpha = (int)(55.0f * intensity * (1.0f + flash * 1.5f));
        if (alpha < 5) {
            return;
        }
        for (int i = 0; i < CONSTELLATION_EDGES.size(); ++i) {
            int[] edge = CONSTELLATION_EDGES.get(i);
            Vec3 from = STAR_DIR[edge[0]].scale(140.0);
            Vec3 to = STAR_DIR[edge[1]].scale(140.0);
            float lead = constellationWave - CONSTELLATION_WAVE[i];
            float pulse = lead < 0.0f ? 0.0f : Math.max(0.0f, 1.0f - lead / 0.55f) * skyReact;
            int lineAlpha = (int)((float)alpha * (1.0f + 3.6f * pulse));
            float halfWidth = 0.22f * (1.0f + 1.6f * pulse);
            int nodeAlpha = (int)((float)alpha * 3.0f * (1.0f + 3.6f * pulse * 0.5f));
            CosmosSkyRenderer.drawSkyLine(builder, pose, from, to, halfWidth, r, g, b, Math.min(lineAlpha, 255));
            CosmosSkyRenderer.drawBillboardDot(builder, pose, STAR_DIR[edge[0]], 1.1f, r, g, b, Math.min(nodeAlpha, 255));
            CosmosSkyRenderer.drawBillboardDot(builder, pose, STAR_DIR[edge[1]], 1.1f, r, g, b, Math.min(nodeAlpha, 255));
        }
    }

    private static float scarYawOffset(int stripe, float time) {
        return time * STRIPE_DRIFT[stripe] * 0.25f + STRIPE_SWEEP_AMPLITUDE[stripe] * (float)Math.sin(time * STRIPE_SWEEP_SPEED[stripe] + STRIPE_PHASE[stripe] * 1.7f);
    }

    private static float scarElevationOffset(int stripe, float time) {
        return STRIPE_BOB_AMPLITUDE[stripe] * (float)Math.sin((double)(time * STRIPE_BOB_SPEED[stripe]) * (Math.PI * 2) + (double)STRIPE_PHASE[stripe]);
    }

    private static void buildScarSpine(int stripe, float time, Vec3[] outPoints, float[] outWidths, float widthScale) {
        float yaw = STRIPE_YAW[stripe] + CosmosSkyRenderer.scarYawOffset(stripe, time);
        float elevation = STRIPE_ELEVATION[stripe] + CosmosSkyRenderer.scarElevationOffset(stripe, time);
        float yawVelocity = STRIPE_DRIFT[stripe] * 0.25f + STRIPE_SWEEP_AMPLITUDE[stripe] * STRIPE_SWEEP_SPEED[stripe] * (float)Math.cos(time * STRIPE_SWEEP_SPEED[stripe] + STRIPE_PHASE[stripe] * 1.7f);
        float elevationVelocity = STRIPE_BOB_AMPLITUDE[stripe] * STRIPE_BOB_SPEED[stripe] * ((float)Math.PI * 2) * (float)Math.cos((double)(time * STRIPE_BOB_SPEED[stripe]) * (Math.PI * 2) + (double)STRIPE_PHASE[stripe]);
        for (int k = 0; k < 7; ++k) {
            float fraction = (float)k / 6.0f;
            float bow = (float)Math.sin(Math.PI * (double)fraction);
            float pointYaw = yaw + (fraction * 2.0f - 1.0f) * STRIPE_HALF_LENGTH[stripe] + yawVelocity * 1.5f * bow;
            float writhe = 0.022f * (float)Math.sin(time * 0.16f + (float)k * 1.9f + STRIPE_PHASE[stripe] * 2.3f);
            float pointElevation = elevation + SCAR_ELEVATION_KINK[stripe][k] + writhe + elevationVelocity * 0.5f * bow;
            outPoints[k] = CosmosSkyRenderer.direction(pointYaw, pointElevation).scale(140.0);
            float profile = (float)Math.pow(Math.sin(Math.PI * (double)fraction), 0.75);
            float swell = 1.0f + 0.28f * (float)Math.sin(time * 0.11f + (float)k * 2.6f + STRIPE_PHASE[stripe]);
            outWidths[k] = STRIPE_WIDTH[stripe] * profile * SCAR_WIDTH_JAG[stripe][k] * swell * widthScale;
        }
    }

    private static float noiseTilesAlong(int stripe) {
        return STRIPE_HALF_LENGTH[stripe] * 140.0f / (2.0f * STRIPE_WIDTH[stripe]);
    }

    private static float maskUMotion(int stripe, float time) {
        return -CosmosSkyRenderer.scarYawOffset(stripe, time) * 140.0f / (4.0f * STRIPE_WIDTH[stripe]);
    }

    private static float maskVMotion(int stripe, float time) {
        return -CosmosSkyRenderer.scarElevationOffset(stripe, time) * 140.0f / (2.0f * STRIPE_WIDTH[stripe]);
    }

    private static void drawScarBodies(BufferBuilder builder, Matrix4f pose, float time, float intensity) {
        Vec3[] points = new Vec3[7];
        float[] widths = new float[7];
        for (int i = 0; i < 10; ++i) {
            float breath = 0.88f + 0.12f * (float)Math.sin(time * 0.35f + STRIPE_PHASE[i]);
            int alpha = (int)(250.0f * breath * intensity);
            if (alpha < 4) continue;
            CosmosSkyRenderer.buildScarSpine(i, time, points, widths, 1.3f);
            float tiles = CosmosSkyRenderer.noiseTilesAlong(i);
            float uMotion = CosmosSkyRenderer.maskUMotion(i, time);
            float vMotion = CosmosSkyRenderer.maskVMotion(i, time);
            float scroll = STRIPE_SCROLL[i] * time * 0.35f;
            float vDrift = STRIPE_MASK_V_DRIFT[i] * time;
            CosmosSkyRenderer.drawTaperedStripTex(builder, pose, points, widths, STRIPE_U_OFFSET[i] + uMotion + scroll, tiles, STRIPE_V_OFFSET[i] + vMotion + vDrift, 7, 4, 14, alpha);
            float tiles2 = tiles * (1.7f + 0.3f * (float)Math.sin(time * 0.06f + STRIPE_PHASE[i]));
            CosmosSkyRenderer.drawTaperedStripTex(builder, pose, points, widths, STRIPE_U_OFFSET[i] + 0.5f + uMotion * 1.7f - scroll * 0.6f - tiles2 * 0.5f, tiles2, STRIPE_V_OFFSET[i] + 0.37f + vMotion * 1.7f - vDrift * 1.6f, 7, 4, 14, (int)((float)alpha * 0.72f));
        }
    }

    private static void drawScarInnards(BufferBuilder builder, Matrix4f pose, float time, int rgb, float intensity, float flash) {
        int r = rgb >> 16 & 0xFF;
        int g = rgb >> 8 & 0xFF;
        int b = rgb & 0xFF;
        Vec3[] points = new Vec3[7];
        float[] widths = new float[7];
        for (int i = 0; i < 10; ++i) {
            float breath = 0.75f + 0.25f * (float)Math.sin(time * 0.35f + STRIPE_PHASE[i]);
            float base = intensity * (1.0f + flash);
            CosmosSkyRenderer.buildScarSpine(i, time, points, widths, 0.9f);
            float tiles = CosmosSkyRenderer.noiseTilesAlong(i);
            float uMotion = CosmosSkyRenderer.maskUMotion(i, time);
            float scroll = STRIPE_SCROLL[i] * time * 0.35f;
            int alpha = (int)(48.0f * breath * base);
            CosmosSkyRenderer.drawTaperedStripTex(builder, pose, points, widths, STRIPE_U_OFFSET[i] + 0.23f + uMotion + scroll, tiles, STRIPE_V_OFFSET[i] + 0.61f + CosmosSkyRenderer.maskVMotion(i, time) + STRIPE_MASK_V_DRIFT[i] * time, r, g, b, alpha);
            for (int s = 0; s < 4; ++s) {
                float along = SCATTER_ALONG[i][s] * 6.0f;
                int k = Math.min((int)along, 5);
                Vec3 center = points[k].lerp(points[k + 1], (double)(along - (float)k));
                Vec3 axis = points[k + 1].subtract(points[k]);
                if (axis.lengthSqr() < 1.0E-6) continue;
                axis = axis.normalize();
                float twinkle = 0.6f + 0.4f * (float)Math.sin(time * 0.9f + SCATTER_PHASE[i][s]);
                float size = STRIPE_WIDTH[i] * SCATTER_SIZE[i][s];
                Vec3 u = axis.scale((double)(size * 1.8f));
                Vec3 v = center.normalize().cross(axis).normalize().scale((double)(size * 0.7f));
                int patchAlpha = (int)(48.0f * twinkle * base);
                if (patchAlpha < 3) continue;
                float pu = SCATTER_PHASE[i][s] * 0.3f + uMotion * 0.5f + scroll * 0.5f;
                float pv = SCATTER_ALONG[i][s] * 0.7f;
                CosmosSkyRenderer.vertexTex(builder, pose, center.subtract(u).subtract(v), pu, pv, r, g, b, patchAlpha);
                CosmosSkyRenderer.vertexTex(builder, pose, center.add(u).subtract(v), pu + 0.6f, pv, r, g, b, patchAlpha);
                CosmosSkyRenderer.vertexTex(builder, pose, center.add(u).add(v), pu + 0.6f, pv + 0.6f, r, g, b, patchAlpha);
                CosmosSkyRenderer.vertexTex(builder, pose, center.subtract(u).add(v), pu, pv + 0.6f, r, g, b, patchAlpha);
            }
        }
    }

    private static void drawTaperedStripTex(BufferBuilder builder, Matrix4f pose, Vec3[] points, float[] widths, float uStart, float uTiles, float vOffset, int r, int g, int b, int alpha) {
        if (alpha < 3) {
            return;
        }
        for (int k = 0; k < points.length - 1; ++k) {
            Vec3 mid = points[k].add(points[k + 1]).scale(0.5);
            Vec3 side = points[k + 1].subtract(points[k]).cross(mid);
            if (side.lengthSqr() < 1.0E-6) continue;
            side = side.normalize();
            Vec3 sideA = side.scale((double)widths[k]);
            Vec3 sideB = side.scale((double)widths[k + 1]);
            float u0 = uStart + uTiles * (float)k / (float)(points.length - 1);
            float u1 = uStart + uTiles * (float)(k + 1) / (float)(points.length - 1);
            CosmosSkyRenderer.vertexTex(builder, pose, points[k].subtract(sideA), u0, vOffset, r, g, b, alpha);
            CosmosSkyRenderer.vertexTex(builder, pose, points[k].add(sideA), u0, vOffset + 1.0f, r, g, b, alpha);
            CosmosSkyRenderer.vertexTex(builder, pose, points[k + 1].add(sideB), u1, vOffset + 1.0f, r, g, b, alpha);
            CosmosSkyRenderer.vertexTex(builder, pose, points[k + 1].subtract(sideB), u1, vOffset, r, g, b, alpha);
        }
    }

    private static void drawGalaxy(BufferBuilder builder, Matrix4f pose, float time, int rgb, float intensity, float flash) {
        if (p2Blend > 0.0f) {
            rgb = DogAtmosphere.blendRgb(rgb, 16725432, 0.3f * p2Blend);
        }
        int r = rgb >> 16 & 0xFF;
        int g = rgb >> 8 & 0xFF;
        int b = rgb & 0xFF;
        Vec3 center = CosmosSkyRenderer.direction(2.3f, 1.05f);
        Vec3 u = center.cross(new Vec3(0.0, 1.0, 0.0)).normalize();
        Vec3 v = center.cross(u).normalize();
        float spin = time * 0.02f * (1.0f + 0.5f * p2Blend);
        CosmosSkyRenderer.drawBillboardDot(builder, pose, center, 3.2f, 255, 245, 255, (int)(70.0f * intensity * (1.0f + flash)));
        for (int arm = 0; arm < 3; ++arm) {
            float armOffset = (float)arm * 2.0943952f;
            for (int k = 1; k <= 26; ++k) {
                float fraction = (float)k / 26.0f;
                float angle = armOffset + spin + fraction * 3.4f;
                float radius = fraction * 0.38f;
                Vec3 dir = center.add(u.scale(Math.cos(angle) * (double)radius)).add(v.scale(Math.sin(angle) * (double)radius)).normalize();
                float size = 0.55f + (1.0f - fraction) * 0.7f;
                int alpha = (int)((95.0f - fraction * 65.0f) * intensity * (1.0f + flash * 0.6f));
                float coreness = 1.0f - fraction;
                int cr = (int)Mth.lerp((float)(coreness * 0.7f), (float)r, (float)255.0f);
                int cg = (int)Mth.lerp((float)(coreness * 0.7f), (float)g, (float)245.0f);
                int cb = (int)Mth.lerp((float)(coreness * 0.7f), (float)b, (float)255.0f);
                CosmosSkyRenderer.drawBillboardDot(builder, pose, dir, size, cr, cg, cb, Mth.clamp((int)alpha, (int)0, (int)255));
            }
        }
    }

    private static void drawVoidRifts(BufferBuilder builder, Matrix4f pose, float time, int rgb, float intensity) {
        int r = rgb >> 16 & 0xFF;
        int g = rgb >> 8 & 0xFF;
        int b = rgb & 0xFF;
        float health = DogAtmosphere.getBossHealthFraction();
        int activeSlots = 3 + (health < 0.75f ? 1 : 0) + (health < 0.5f ? 1 : 0) + (health < 0.25f ? 1 : 0);
        if (p2Blend > 0.6f) {
            activeSlots = 6;
        }
        for (int slot = 0; slot < activeSlots; ++slot) {
            float progress;
            float envelope;
            float period = slot < 3 ? 13.0f + (float)slot * 6.5f : 8.5f + (float)(slot - 3) * 5.0f;
            float local = (time + (float)slot * 5.3f) % period;
            if (local > 4.0f || (envelope = Mth.clamp((float)((progress = local / 4.0f) / 0.15f), (float)0.0f, (float)1.0f) * Mth.clamp((float)((1.0f - progress) / 0.2f), (float)0.0f, (float)1.0f)) <= 0.0f) continue;
            long cycle = (long)((time + (float)slot * 5.3f) / period);
            RandomSource random = RandomSource.create((long)((long)slot * 104729L + cycle));
            Vec3 center = CosmosSkyRenderer.randomDirection(random, 0.1);
            Vec3 u = center.cross(new Vec3(0.0, 1.0, 0.0)).normalize();
            Vec3 v = center.cross(u).normalize();
            float tilt = random.nextFloat() * (float)Math.PI;
            Vec3 slitAxis = u.scale(Math.cos(tilt)).add(v.scale(Math.sin(tilt)));
            float breathe = 1.0f + 0.1f * p2Blend * (float)Math.sin((double)time * 2.0943951023931953 + (double)((float)slot * 1.31f));
            float halfLength = (6.0f + random.nextFloat() * 8.0f) * envelope * (breathe += 0.42f * riftBeat);
            Vec3 from = center.scale(140.0).add(slitAxis.scale((double)(-halfLength)));
            Vec3 to = center.scale(140.0).add(slitAxis.scale((double)halfLength));
            int glowAlpha = (int)Math.min(255.0f, 120.0f * envelope * intensity * (1.0f + 0.75f * riftBeat));
            CosmosSkyRenderer.drawSkyLine(builder, pose, from, to, 1.6f, r, g, b, (int)((float)glowAlpha * 0.5f));
            CosmosSkyRenderer.drawSkyLine(builder, pose, from, to, 0.45f, 255, 255, 255, glowAlpha);
            int branches = 4 + random.nextInt(3);
            for (int branch = 0; branch < branches; ++branch) {
                float flicker = 0.5f + 0.5f * (float)Math.sin(time * 31.0f + (float)branch * 2.1f + (float)slot);
                int branchAlpha = (int)((float)glowAlpha * 0.7f * flicker);
                if (branchAlpha < 5) continue;
                Vec3 point = center.scale(140.0).add(slitAxis.scale((double)((random.nextFloat() * 2.0f - 1.0f) * halfLength * 0.8f)));
                Vec3 heading = slitAxis.cross(center).normalize().scale(random.nextBoolean() ? 1.0 : -1.0);
                for (int seg = 0; seg < 3; ++seg) {
                    Vec3 kink = u.scale((double)(random.nextFloat() - 0.5f)).add(v.scale((double)(random.nextFloat() - 0.5f)));
                    Vec3 next = point.add(heading.scale((double)(2.0f + random.nextFloat() * 2.5f)).add(kink.scale(2.0)).scale((double)envelope));
                    CosmosSkyRenderer.drawSkyLine(builder, pose, point, next, 0.22f, r, g, b, branchAlpha);
                    point = next;
                }
            }
        }
    }

    private static void drawSerpents(BufferBuilder builder, Matrix4f pose, float time, int rgb, float intensity) {
        int r = rgb >> 16 & 0xFF;
        int g = rgb >> 8 & 0xFF;
        int b = rgb & 0xFF;
        for (int slot = 0; slot < 2; ++slot) {
            Vec3 end;
            float period = 23.0f + (float)slot * 7.0f;
            float local = (time + (float)slot * 11.0f) % period;
            if (local > 14.0f) continue;
            float progress = local / 14.0f;
            long cycle = (long)((time + (float)slot * 11.0f) / period);
            RandomSource random = RandomSource.create((long)((long)slot * 15485863L + cycle));
            Vec3 start = CosmosSkyRenderer.randomDirection(random, 0.05);
            Vec3 perpendicular = start.cross(end = CosmosSkyRenderer.randomDirection(random, 0.05));
            if (perpendicular.lengthSqr() < 1.0E-4) continue;
            perpendicular = perpendicular.normalize();
            float wiggleRate = 5.0f + random.nextFloat() * 3.0f;
            float fade = (float)Math.sin(Math.PI * (double)progress);
            for (int node = 0; node < 22; ++node) {
                float nodeProgress = progress - (float)node * 0.012f;
                if (nodeProgress <= 0.0f || nodeProgress >= 1.0f) continue;
                float sway = 0.06f * (float)Math.sin((double)(nodeProgress * wiggleRate) * Math.PI * 2.0 + (double)(time * 2.2f));
                Vec3 dir = start.scale((double)(1.0f - nodeProgress)).add(end.scale((double)nodeProgress)).add(perpendicular.scale((double)sway)).normalize();
                float taper = 1.0f - Math.abs((float)node - 2.0f) / 22.0f;
                float size = 1.7f * taper + 0.4f;
                int alpha = (int)((node == 0 ? 85.0f : 55.0f) * taper * fade * intensity);
                if (alpha < 4) continue;
                CosmosSkyRenderer.drawBillboardDot(builder, pose, dir, size, r, g, b, alpha);
            }
        }
    }

    private static void drawMeteors(BufferBuilder builder, Matrix4f pose, float time, float intensity) {
        for (int slot = 0; slot < 5; ++slot) {
            float period = 9.0f + (float)slot * 3.1f;
            float local = (time + (float)slot * 4.7f) % period;
            if (local > 1.1f) continue;
            float progress = local / 1.1f;
            long cycle = (long)((time + (float)slot * 4.7f) / period);
            RandomSource random = RandomSource.create((long)((long)slot * 7919L + cycle));
            Vec3 start = CosmosSkyRenderer.randomDirection(random, 0.25);
            Vec3 sweep = CosmosSkyRenderer.randomDirection(random, -0.2);
            Vec3 headDir = start.add(sweep.subtract(start).scale((double)progress * 0.35)).normalize();
            Vec3 tailDir = start.add(sweep.subtract(start).scale(Math.max(0.0, (double)progress - 0.1) * 0.35)).normalize();
            int alpha = (int)(200.0f * intensity * (float)Math.sin(Math.PI * (double)progress));
            if (alpha < 5) continue;
            CosmosSkyRenderer.drawSkyLine(builder, pose, tailDir.scale(140.0), headDir.scale(140.0), 0.5f, 220, 245, 255, alpha);
            CosmosSkyRenderer.drawBillboardDot(builder, pose, headDir, 0.9f, 255, 255, 255, alpha);
        }
    }

    private static void tickAmbientEvents(float time) {
        if (nextAmbientAt < 0.0) {
            nextAmbientAt = (double)time + 8.0;
            return;
        }
        if ((double)time < nextAmbientAt) {
            return;
        }
        RandomSource random = RandomSource.create((long)((long)(time * 20.0f)));
        int roll = random.nextInt(10);
        ambientType = roll < 5 ? 0 : (roll < 8 ? 1 : 2);
        ambientStart = time;
        ambientSeed = random.nextLong();
        float frequency = DogAtmosphere.isEnraged() ? 1.5f : 1.0f;
        nextAmbientAt = time + (6.0f + random.nextFloat() * 14.0f) / frequency;
        if (ambientType == 1) {
            ScreenShaker.tremor(0.22f, 8);
        } else if (ambientType == 2) {
            if (starsKilled < 30) {
                for (int probe = 0; probe < 20; ++probe) {
                    int candidate = random.nextInt(300);
                    if (STAR_KILLED[candidate] || candidate % 5 == 0) continue;
                    ambientStar = candidate;
                    CosmosSkyRenderer.STAR_KILLED[candidate] = true;
                    ++starsKilled;
                    break;
                }
            } else {
                ambientType = 0;
            }
        }
    }

    private static void drawAmbientEvent(BufferBuilder builder, Matrix4f pose, float time, float intensity) {
        if (ambientType < 0) {
            return;
        }
        float age = time - ambientStart;
        RandomSource random = RandomSource.create((long)ambientSeed);
        switch (ambientType) {
            case 0: {
                if (age > 0.8f) {
                    return;
                }
                float envelope = age < 0.15f ? 1.0f : 1.0f - (age - 0.15f) / 0.65f;
                Vec3 center = CosmosSkyRenderer.randomDirection(random, 0.15);
                Vec3[] basisU = new Vec3[]{center.cross(new Vec3(0.0, 1.0, 0.0)).normalize()};
                Vec3 u = basisU[0];
                Vec3 v = center.cross(u).normalize();
                float tilt = random.nextFloat() * (float)Math.PI;
                Vec3 dir = u.scale(Math.cos(tilt)).add(v.scale(Math.sin(tilt)));
                float len = 4.0f + random.nextFloat() * 6.0f;
                Vec3 p0 = center.scale(140.0).subtract(dir.scale((double)len));
                Vec3 mid = center.scale(140.0).add(u.scale((double)((random.nextFloat() - 0.5f) * 2.5f))).add(v.scale((double)((random.nextFloat() - 0.5f) * 2.5f)));
                Vec3 p1 = center.scale(140.0).add(dir.scale((double)len));
                int alpha = (int)(230.0f * envelope * intensity);
                CosmosSkyRenderer.drawBillboardDot(builder, pose, center, 3.5f, 255, 53, 184, (int)((float)alpha * 0.4f));
                CosmosSkyRenderer.drawSkyLine(builder, pose, p0, mid, 0.25f, 255, 245, 255, alpha);
                CosmosSkyRenderer.drawSkyLine(builder, pose, mid, p1, 0.25f, 255, 245, 255, alpha);
                break;
            }
            case 2: {
                if (age > 0.7f || ambientStar < 0) {
                    return;
                }
                Vec3 dir = STAR_DIR[ambientStar];
                if (age < 0.15f) {
                    CosmosSkyRenderer.drawBillboardDot(builder, pose, dir, STAR_SIZE[ambientStar] * 3.0f, 255, 245, 255, (int)(255.0f * intensity));
                    break;
                }
                float fall = (age - 0.15f) / 0.55f;
                Vec3 ember = new Vec3(dir.x, dir.y - (double)fall * 0.07, dir.z).normalize();
                CosmosSkyRenderer.drawBillboardDot(builder, pose, ember, 0.5f, 255, 155, 223, (int)(200.0f * (1.0f - fall) * intensity));
                break;
            }
        }
    }

    private static void drawSkyCrack(BufferBuilder builder, Matrix4f pose, float time, int nebulaRgb, float intensity) {
        float stage = DogAtmosphere.getCrackStage();
        if (stage <= 0.02f) {
            return;
        }
        int r = nebulaRgb >> 16 & 0xFF;
        int g = nebulaRgb >> 8 & 0xFF;
        int b = nebulaRgb & 0xFF;
        float flicker = (0.82f + 0.18f * (float)Math.sin(time * 3.1f)) * (1.0f + 0.7f * crackBeat);
        float holeNow = DogAtmosphere.getCrackHole();
        float holeCut = holeNow > 0.01f ? CosmosSkyRenderer.holeRadius(holeNow, time) * 0.86f : 0.0f;
        Vec3 holeCentre = CRACK_ORIGIN.scale(140.0);
        Vec3[] clip = new Vec3[2];
        for (int arm = 0; arm < 7; ++arm) {
            float along;
            float armStart = (float)arm * 0.71428573f;
            float armReveal = Mth.clamp((float)(stage - armStart), (float)0.0f, (float)1.0f);
            if (armReveal <= 0.01f) continue;
            float widthMul = (0.55f + 0.85f * armReveal) * (1.0f + 0.4f * crackBeat);
            int count = 0;
            for (int i = 0; i < 10 && !((along = (float)i / 9.0f) > armReveal); ++i) {
                Vec3 at = CRACK_ARM_PTS[arm][i].scale(140.0);
                if (holeCut > 0.0f && at.distanceTo(holeCentre) < (double)holeCut) {
                    Vec3 next;
                    Vec3 vec3 = next = i < 9 ? CRACK_ARM_PTS[arm][i + 1].scale(140.0) : null;
                    if (next == null || !CosmosSkyRenderer.clipOutsideHole(clip, at, next, holeCentre, holeCut)) continue;
                    at = clip[0];
                }
                float edge = Mth.clamp((float)((armReveal - along) / 0.18f), (float)0.0f, (float)1.0f);
                float taper = 1.0f - 0.75f * along;
                CosmosSkyRenderer.ARM_POINTS[count] = at;
                CosmosSkyRenderer.ARM_WIDTH[count] = widthMul * taper;
                CosmosSkyRenderer.ARM_ALPHA[count] = intensity * flicker * edge;
                ++count;
            }
            if (count < 2) continue;
            CosmosSkyRenderer.drawArmRibbon(builder, pose, count, 9.0f, 38.0f, 120, 70, 255);
            CosmosSkyRenderer.drawArmRibbon(builder, pose, count, 4.6f, 72.0f, r, g, b);
            CosmosSkyRenderer.drawArmRibbon(builder, pose, count, 1.2f, 225.0f, 255, 245, 255);
        }
        if (holeNow > 0.01f) {
            CosmosSkyRenderer.drawCrackHoleGlow(builder, pose, time, holeNow, intensity, r, g, b);
        }
    }

    private static void drawArmRibbon(BufferBuilder builder, Matrix4f pose, int count, float widthScale, float alphaScale, int r, int g, int b) {
        for (int i = 0; i < count; ++i) {
            CosmosSkyRenderer.ARM_SCRATCH_WIDTH[i] = ARM_WIDTH[i] * widthScale;
            CosmosSkyRenderer.ARM_SCRATCH_ALPHA[i] = (int)(ARM_ALPHA[i] * alphaScale);
        }
        CosmosSkyRenderer.drawSkyStrip(builder, pose, ARM_POINTS, ARM_SCRATCH_WIDTH, ARM_SCRATCH_ALPHA, count, r, g, b);
    }

    private static float holeRadius(float hole, float time) {
        float pulse = 0.94f + 0.06f * (float)Math.sin(time * 2.0f);
        return 30.0f * hole * pulse;
    }

    private static void drawCrackHoleDark(BufferBuilder builder, Matrix4f pose, float time, float intensity) {
        float hole = DogAtmosphere.getCrackHole();
        if (hole <= 0.01f) {
            return;
        }
        float radius = CosmosSkyRenderer.holeRadius(hole, time);
        int alpha = (int)(232.0f * Mth.clamp((float)(hole * 1.4f), (float)0.0f, (float)1.0f) * intensity);
        if (alpha < 3) {
            return;
        }
        Vec3 centre = CRACK_ORIGIN.scale(140.0);
        Vec3 up = Math.abs(CosmosSkyRenderer.CRACK_ORIGIN.y) > 0.98 ? new Vec3(1.0, 0.0, 0.0) : new Vec3(0.0, 1.0, 0.0);
        Vec3 u = CRACK_ORIGIN.cross(up).normalize();
        Vec3 v = CRACK_ORIGIN.cross(u).normalize();
        for (int i = 0; i < 11; ++i) {
            Vec3 a = CosmosSkyRenderer.holeCorner(centre, u, v, radius, i, time);
            Vec3 b = CosmosSkyRenderer.holeCorner(centre, u, v, radius, (i + 1) % 11, time);
            CosmosSkyRenderer.vertexTex(builder, pose, centre, 0.5f, 0.5f, 2, 0, 6, alpha);
            CosmosSkyRenderer.vertexTex(builder, pose, centre, 0.5f, 0.5f, 2, 0, 6, alpha);
            CosmosSkyRenderer.vertexTex(builder, pose, a, 0.5f, 0.5f, 3, 0, 10, alpha);
            CosmosSkyRenderer.vertexTex(builder, pose, b, 0.5f, 0.5f, 3, 0, 10, alpha);
        }
    }

    private static boolean clipOutsideHole(Vec3[] out, Vec3 from, Vec3 to, Vec3 centre, float radius) {
        double c;
        boolean toInside;
        double radiusSqr = radius * radius;
        boolean fromInside = from.distanceToSqr(centre) < radiusSqr;
        boolean bl = toInside = to.distanceToSqr(centre) < radiusSqr;
        if (fromInside && toInside) {
            return false;
        }
        if (!fromInside && !toInside) {
            out[0] = from;
            out[1] = to;
            return true;
        }
        Vec3 span = to.subtract(from);
        Vec3 offset = from.subtract(centre);
        double a = span.lengthSqr();
        double b = 2.0 * offset.dot(span);
        double discriminant = b * b - 4.0 * a * (c = offset.lengthSqr() - radiusSqr);
        if (discriminant < 0.0 || a < 1.0E-9) {
            return !fromInside;
        }
        double root = Math.sqrt(discriminant);
        double t = (-b - root) / (2.0 * a);
        if (t < 0.0 || t > 1.0) {
            t = (-b + root) / (2.0 * a);
        }
        t = Mth.clamp((double)t, (double)0.0, (double)1.0);
        Vec3 crossing = from.add(span.scale(t));
        if (fromInside) {
            out[0] = crossing;
            out[1] = to;
        } else {
            out[0] = from;
            out[1] = crossing;
        }
        return true;
    }

    private static Vec3 holeCorner(Vec3 centre, Vec3 u, Vec3 v, float radius, int i, float time) {
        float angle = (float)(Math.PI * 2 * (double)i / 11.0);
        float wobble = 1.0f + 0.06f * (float)Math.sin(time * 1.7f + (float)i * 2.3f);
        float rad = radius * HOLE_CORNER_RADIUS[i] * wobble;
        return centre.add(u.scale(Math.cos(angle) * (double)rad)).add(v.scale(Math.sin(angle) * (double)rad));
    }

    private static void drawCrackHoleGlow(BufferBuilder builder, Matrix4f pose, float time, float hole, float intensity, int r, int g, int b) {
        float radius = CosmosSkyRenderer.holeRadius(hole, time);
        Vec3 centre = CRACK_ORIGIN.scale(140.0);
        Vec3 up = Math.abs(CosmosSkyRenderer.CRACK_ORIGIN.y) > 0.98 ? new Vec3(1.0, 0.0, 0.0) : new Vec3(0.0, 1.0, 0.0);
        Vec3 u = CRACK_ORIGIN.cross(up).normalize();
        Vec3 v = CRACK_ORIGIN.cross(u).normalize();
        float rimFlicker = 0.85f + 0.15f * (float)Math.sin(time * 5.3f);
        for (int i = 0; i < 11; ++i) {
            Vec3 a = CosmosSkyRenderer.holeCorner(centre, u, v, radius, i, time);
            Vec3 b2 = CosmosSkyRenderer.holeCorner(centre, u, v, radius, (i + 1) % 11, time);
            CosmosSkyRenderer.drawSkyLine(builder, pose, a, b2, 7.0f * hole, 150, 70, 255, (int)(70.0f * intensity * hole * rimFlicker));
            CosmosSkyRenderer.drawSkyLine(builder, pose, a, b2, 2.0f * hole, 255, 245, 255, (int)(200.0f * intensity * hole * rimFlicker));
        }
        for (int layer = 0; layer < 4; ++layer) {
            float depth = (float)layer / 3.0f;
            float ringRadius = radius * (0.74f - 0.6f * depth);
            float spin = time * (0.55f - 0.38f * depth) * (layer % 2 == 0 ? 1.0f : -1.0f);
            int count = 9 - layer;
            for (int i = 0; i < count; ++i) {
                float angle = (float)(Math.PI * 2 * (double)i / (double)count) + spin;
                Vec3 at = centre.add(u.scale(Math.cos(angle) * (double)ringRadius)).add(v.scale(Math.sin(angle) * (double)ringRadius));
                int dr = (int)Mth.lerp((float)depth, (float)r, (float)90.0f);
                int dg = (int)Mth.lerp((float)depth, (float)g, (float)220.0f);
                int db = (int)Mth.lerp((float)depth, (float)b, (float)255.0f);
                float twinkle = 0.55f + 0.45f * (float)Math.sin(time * 3.0f + (float)i * 1.9f + (float)layer);
                CosmosSkyRenderer.drawBillboardDot(builder, pose, at.normalize(), radius * (0.16f - 0.07f * depth), dr, dg, db, (int)(150.0f * intensity * hole * twinkle * (1.0f - 0.35f * depth)));
            }
        }
        CosmosSkyRenderer.drawBillboardDot(builder, pose, CRACK_ORIGIN, radius * 0.34f, 120, 210, 255, (int)(60.0f * intensity * hole));
    }

    private static void drawBillboardDot(BufferBuilder builder, Matrix4f pose, Vec3 dir, float size, int r, int g, int b, int a) {
        if (a < 3) {
            return;
        }
        Vec3 center = dir.scale(140.0);
        Vec3 reference = Math.abs(dir.y) > 0.98 ? new Vec3(1.0, 0.0, 0.0) : new Vec3(0.0, 1.0, 0.0);
        Vec3 u = dir.cross(reference).normalize().scale((double)size);
        Vec3 v = dir.cross(u).normalize().scale((double)size);
        CosmosSkyRenderer.vertexTex(builder, pose, center.subtract(u).subtract(v), 0.0f, 0.0f, r, g, b, a);
        CosmosSkyRenderer.vertexTex(builder, pose, center.add(u).subtract(v), 1.0f, 0.0f, r, g, b, a);
        CosmosSkyRenderer.vertexTex(builder, pose, center.add(u).add(v), 1.0f, 1.0f, r, g, b, a);
        CosmosSkyRenderer.vertexTex(builder, pose, center.subtract(u).add(v), 0.0f, 1.0f, r, g, b, a);
    }

    private static void drawSkyStrip(BufferBuilder builder, Matrix4f pose, Vec3[] points, float[] halfWidth, int[] alpha, int count, int r, int g, int b) {
        int i;
        if (count < 2) {
            return;
        }
        for (i = 0; i < count; ++i) {
            Vec3 normal;
            Vec3 point = points[i];
            Vec3 before = i > 0 ? point.subtract(points[i - 1]) : null;
            Vec3 after = i < count - 1 ? points[i + 1].subtract(point) : null;
            Vec3 normalBefore = before == null ? null : CosmosSkyRenderer.sideNormal(before, point);
            Vec3 normalAfter = after == null ? null : CosmosSkyRenderer.sideNormal(after, point);
            double stretch = 1.0;
            if (normalBefore == null) {
                normal = normalAfter;
            } else if (normalAfter == null) {
                normal = normalBefore;
            } else {
                Vec3 bisector = normalBefore.add(normalAfter);
                if (bisector.lengthSqr() < 1.0E-8) {
                    normal = normalAfter;
                } else {
                    normal = bisector.normalize();
                    double cos = normal.dot(normalAfter);
                    stretch = cos < 0.001 ? 2.5 : Math.min(1.0 / cos, 2.5);
                }
            }
            CosmosSkyRenderer.STRIP_SIDE[i] = normal == null ? Vec3.ZERO : normal.scale((double)halfWidth[i] * stretch);
        }
        for (i = 0; i < count - 1; ++i) {
            int a0 = alpha[i];
            int a1 = alpha[i + 1];
            if (a0 < 3 && a1 < 3) continue;
            Vec3 p0 = points[i];
            Vec3 p1 = points[i + 1];
            Vec3 s0 = STRIP_SIDE[i];
            Vec3 s1 = STRIP_SIDE[i + 1];
            CosmosSkyRenderer.vertexTex(builder, pose, p0.subtract(s0), 0.5f, 0.0f, r, g, b, a0);
            CosmosSkyRenderer.vertexTex(builder, pose, p0.add(s0), 0.5f, 1.0f, r, g, b, a0);
            CosmosSkyRenderer.vertexTex(builder, pose, p1.add(s1), 0.5f, 1.0f, r, g, b, a1);
            CosmosSkyRenderer.vertexTex(builder, pose, p1.subtract(s1), 0.5f, 0.0f, r, g, b, a1);
        }
    }

    private static Vec3 sideNormal(Vec3 chord, Vec3 at) {
        Vec3 side = chord.cross(at);
        return side.lengthSqr() < 1.0E-8 ? null : side.normalize();
    }

    private static void drawSkyLine(BufferBuilder builder, Matrix4f pose, Vec3 from, Vec3 to, float halfWidth, int r, int g, int b, int a) {
        if (a < 3) {
            return;
        }
        Vec3 mid = from.add(to).scale(0.5);
        Vec3 side = to.subtract(from).cross(mid);
        if (side.lengthSqr() < 1.0E-6) {
            return;
        }
        side = side.normalize().scale((double)halfWidth);
        CosmosSkyRenderer.vertexTex(builder, pose, from.subtract(side), 0.5f, 0.0f, r, g, b, a);
        CosmosSkyRenderer.vertexTex(builder, pose, from.add(side), 0.5f, 1.0f, r, g, b, a);
        CosmosSkyRenderer.vertexTex(builder, pose, to.add(side), 0.5f, 1.0f, r, g, b, a);
        CosmosSkyRenderer.vertexTex(builder, pose, to.subtract(side), 0.5f, 0.0f, r, g, b, a);
    }

    private static void vertexTex(BufferBuilder builder, Matrix4f pose, Vec3 pos, float u, float v, int r, int g, int b, int a) {
        builder.vertex(pose, (float)pos.x, (float)pos.y, (float)pos.z).uv(u, v).color(r, g, b, Mth.clamp((int)a, (int)0, (int)255)).endVertex();
    }

    private static Vec3 direction(float yaw, float elevation) {
        float cosE = (float)Math.cos(elevation);
        return new Vec3(Math.cos(yaw) * (double)cosE, Math.sin(elevation), Math.sin(yaw) * (double)cosE);
    }

    private static Vec3 randomDirection(RandomSource random, double minY) {
        double z;
        double y;
        double x;
        double lengthSqr;
        while (!((lengthSqr = (x = random.nextDouble() * 2.0 - 1.0) * x + (y = random.nextDouble() * 2.0 - 1.0) * y + (z = random.nextDouble() * 2.0 - 1.0) * z) > 1.0E-4 && lengthSqr <= 1.0 && y / Math.sqrt(lengthSqr) >= minY)) {
        }
        double inv = 1.0 / Math.sqrt(lengthSqr);
        return new Vec3(x * inv, y * inv, z * inv);
    }

    static {
        int i;
        STAR_DIR = new Vec3[300];
        STAR_SIZE = new float[300];
        STAR_PHASE = new float[300];
        CONSTELLATION_EDGES = new ArrayList<int[]>();
        CONSTELLATION_WAVE = new float[0];
        STRIPE_YAW = new float[10];
        STRIPE_ELEVATION = new float[10];
        STRIPE_HALF_LENGTH = new float[10];
        STRIPE_WIDTH = new float[10];
        STRIPE_DRIFT = new float[10];
        STRIPE_BOB_AMPLITUDE = new float[10];
        STRIPE_BOB_SPEED = new float[10];
        STRIPE_PHASE = new float[10];
        SCAR_ELEVATION_KINK = new float[10][7];
        SCAR_WIDTH_JAG = new float[10][7];
        STRIPE_SCROLL = new float[10];
        STRIPE_MASK_V_DRIFT = new float[10];
        STRIPE_U_OFFSET = new float[10];
        STRIPE_V_OFFSET = new float[10];
        STRIPE_SWEEP_AMPLITUDE = new float[10];
        STRIPE_SWEEP_SPEED = new float[10];
        SCATTER_ALONG = new float[10][4];
        SCATTER_SIZE = new float[10][4];
        SCATTER_PHASE = new float[10][4];
        p2Blend = 0.0f;
        STAR_KILLED = new boolean[300];
        starsKilled = 0;
        nextAmbientAt = -1.0;
        ambientType = -1;
        ambientStart = 0.0f;
        ambientSeed = 0L;
        ambientStar = -1;
        riftBeat = 0.0f;
        starBeat = 0.0f;
        crackBeat = 0.0f;
        skyReact = 0.0f;
        constellationWave = 0.0f;
        lastBassPunch = 0.0f;
        scarTime = 0.0f;
        lastFrameTime = 0.0f;
        churnSpeed = 1.0f;
        RandomSource random = RandomSource.create((long)0xD06D06L);
        for (int i2 = 0; i2 < 300; ++i2) {
            CosmosSkyRenderer.STAR_DIR[i2] = CosmosSkyRenderer.randomDirection(random, -0.15);
            CosmosSkyRenderer.STAR_SIZE[i2] = 0.35f + random.nextFloat() * 0.75f;
            CosmosSkyRenderer.STAR_PHASE[i2] = random.nextFloat() * ((float)Math.PI * 2);
        }
        ArrayList<Float> constellationWave = new ArrayList<Float>();
        for (int c = 0; c < 12; ++c) {
            int previous = random.nextInt(300);
            int links = 3 + random.nextInt(3);
            int chainFirstEdge = CONSTELLATION_EDGES.size();
            float chainDelay = random.nextFloat() * 0.55f;
            for (int l = 0; l < links; ++l) {
                int best = -1;
                double bestDot = -1.0;
                for (int probe = 0; probe < 40; ++probe) {
                    double dot;
                    int candidate = random.nextInt(300);
                    if (candidate == previous || !((dot = STAR_DIR[previous].dot(STAR_DIR[candidate])) > bestDot) || !(dot < 0.998)) continue;
                    bestDot = dot;
                    best = candidate;
                }
                if (best == -1 || bestDot < 0.9) break;
                CONSTELLATION_EDGES.add(new int[]{previous, best});
                previous = best;
            }
            int chainEdges = CONSTELLATION_EDGES.size() - chainFirstEdge;
            for (int e = 0; e < chainEdges; ++e) {
                float along = chainEdges <= 1 ? 0.0f : (float)e / (float)(chainEdges - 1);
                constellationWave.add(Float.valueOf(chainDelay + along));
            }
        }
        CONSTELLATION_WAVE = new float[constellationWave.size()];
        for (i = 0; i < CONSTELLATION_WAVE.length; ++i) {
            CosmosSkyRenderer.CONSTELLATION_WAVE[i] = ((Float)constellationWave.get(i)).floatValue();
        }
        for (i = 0; i < 10; ++i) {
            CosmosSkyRenderer.STRIPE_YAW[i] = random.nextFloat() * ((float)Math.PI * 2);
            CosmosSkyRenderer.STRIPE_ELEVATION[i] = -0.02f + random.nextFloat() * 0.55f;
            CosmosSkyRenderer.STRIPE_HALF_LENGTH[i] = 0.3f + random.nextFloat() * 0.3f;
            CosmosSkyRenderer.STRIPE_WIDTH[i] = 6.0f + random.nextFloat() * 7.0f;
            CosmosSkyRenderer.STRIPE_DRIFT[i] = (random.nextFloat() - 0.5f) * 0.016f;
            CosmosSkyRenderer.STRIPE_BOB_AMPLITUDE[i] = 0.03f + random.nextFloat() * 0.05f;
            CosmosSkyRenderer.STRIPE_BOB_SPEED[i] = 0.1f + random.nextFloat() * 0.16f;
            CosmosSkyRenderer.STRIPE_PHASE[i] = random.nextFloat() * ((float)Math.PI * 2);
            for (int k = 0; k < 7; ++k) {
                CosmosSkyRenderer.SCAR_ELEVATION_KINK[i][k] = (random.nextFloat() - 0.5f) * 0.05f;
                CosmosSkyRenderer.SCAR_WIDTH_JAG[i][k] = 0.65f + random.nextFloat() * 0.7f;
            }
            CosmosSkyRenderer.STRIPE_SCROLL[i] = (random.nextBoolean() ? 1.0f : -1.0f) * (0.025f + random.nextFloat() * 0.035f);
            CosmosSkyRenderer.STRIPE_MASK_V_DRIFT[i] = (random.nextBoolean() ? 1.0f : -1.0f) * (0.008f + random.nextFloat() * 0.014f);
            CosmosSkyRenderer.STRIPE_U_OFFSET[i] = random.nextFloat();
            CosmosSkyRenderer.STRIPE_V_OFFSET[i] = random.nextFloat();
            CosmosSkyRenderer.STRIPE_SWEEP_AMPLITUDE[i] = 0.08f + random.nextFloat() * 0.1f;
            CosmosSkyRenderer.STRIPE_SWEEP_SPEED[i] = (float)Math.PI * 2 / (17.0f + random.nextFloat() * 18.0f);
            for (int s = 0; s < 4; ++s) {
                CosmosSkyRenderer.SCATTER_ALONG[i][s] = 0.15f + random.nextFloat() * 0.7f;
                CosmosSkyRenderer.SCATTER_SIZE[i][s] = 0.35f + random.nextFloat() * 0.4f;
                CosmosSkyRenderer.SCATTER_PHASE[i][s] = random.nextFloat() * ((float)Math.PI * 2);
            }
        }
        CRACK_ORIGIN = SkyRip.direction();
        CRACK_ARM_PTS = new Vec3[7][10];
        HOLE_CORNER_RADIUS = new float[11];
        random = RandomSource.create((long)1554630572L);
        Vec3 up = Math.abs(CosmosSkyRenderer.CRACK_ORIGIN.y) > 0.98 ? new Vec3(1.0, 0.0, 0.0) : new Vec3(0.0, 1.0, 0.0);
        Vec3 tangentA = CRACK_ORIGIN.cross(up).normalize();
        Vec3 tangentB = CRACK_ORIGIN.cross(tangentA).normalize();
        for (int arm = 0; arm < 7; ++arm) {
            float angle = (float)(Math.PI * 2 * (double)arm / 7.0) + (random.nextFloat() - 0.5f) * 0.55f;
            float reach = 0.62f * (0.55f + 0.45f * random.nextFloat());
            Vec3 outward = tangentA.scale(Math.cos(angle)).add(tangentB.scale(Math.sin(angle)));
            for (int i3 = 0; i3 < 10; ++i3) {
                float f = (float)i3 / 9.0f;
                Vec3 base = CRACK_ORIGIN.add(outward.scale((double)(reach * f))).normalize();
                Vec3 sideA = base.cross(up).normalize();
                Vec3 sideB = base.cross(sideA).normalize();
                float spread = 0.16f * f;
                double ja = (random.nextFloat() - 0.5f) * spread;
                double jb = (double)((random.nextFloat() - 0.5f) * spread) * 0.7;
                CosmosSkyRenderer.CRACK_ARM_PTS[arm][i3] = base.add(sideA.scale(ja)).add(sideB.scale(jb)).normalize();
            }
        }
        for (int i4 = 0; i4 < 11; ++i4) {
            CosmosSkyRenderer.HOLE_CORNER_RADIUS[i4] = 0.72f + 0.28f * random.nextFloat();
        }
        ARM_POINTS = new Vec3[12];
        ARM_WIDTH = new float[12];
        ARM_ALPHA = new float[12];
        ARM_SCRATCH_WIDTH = new float[12];
        ARM_SCRATCH_ALPHA = new int[12];
        STRIP_SIDE = new Vec3[12];
    }
}

