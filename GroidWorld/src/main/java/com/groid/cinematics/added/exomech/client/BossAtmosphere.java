/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.platform.GlStateManager
 *  com.mojang.blaze3d.systems.RenderSystem
 *  com.mojang.blaze3d.vertex.BufferBuilder
 *  com.mojang.blaze3d.vertex.BufferBuilder$RenderedBuffer
 *  com.mojang.blaze3d.vertex.BufferUploader
 *  com.mojang.blaze3d.vertex.DefaultVertexFormat
 *  com.mojang.blaze3d.vertex.PoseStack
 *  com.mojang.blaze3d.vertex.Tesselator
 *  com.mojang.blaze3d.vertex.VertexFormat$Mode
 *  com.mojang.blaze3d.vertex.VertexSorting
 *  net.minecraft.client.Camera
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.ParticleStatus
 *  net.minecraft.client.multiplayer.ClientLevel
 *  net.minecraft.client.renderer.GameRenderer
 *  net.minecraft.client.renderer.MultiBufferSource
 *  net.minecraft.client.renderer.MultiBufferSource$BufferSource
 *  net.minecraft.client.renderer.ShaderInstance
 *  net.minecraft.core.BlockPos
 *  net.minecraft.sounds.SoundEvents
 *  net.minecraft.sounds.SoundSource
 *  net.minecraft.util.Mth
 *  net.minecraft.world.effect.MobEffects
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.level.levelgen.Heightmap$Types
 *  net.minecraft.world.level.material.FogType
 *  net.minecraft.world.phys.Vec3
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.client.event.ClientPlayerNetworkEvent$LoggingOut
 *  net.minecraftforge.client.event.RenderLevelStageEvent
 *  net.minecraftforge.client.event.RenderLevelStageEvent$Stage
 *  net.minecraftforge.client.event.ViewportEvent$ComputeFogColor
 *  net.minecraftforge.event.TickEvent$ClientTickEvent
 *  net.minecraftforge.event.TickEvent$Phase
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber
 *  org.joml.Matrix4f
 *  org.joml.Matrix4fc
 *  org.lwjgl.opengl.GL11
 */
package com.groid.cinematics.added.exomech.client;

import com.groid.cinematics.added.exomech.CombatRuntimeRules;
import com.groid.cinematics.added.exomech.FarViewNetwork;
import com.groid.cinematics.added.exomech.MechClientConfig;
import com.groid.cinematics.added.exomech.MechEntity;
import com.groid.cinematics.added.exomech.StormCombatRules;
import com.groid.cinematics.added.exomech.StormNetwork;
import com.groid.cinematics.added.exomech.WrathRules;
import com.groid.cinematics.added.exomech.client.FarViewClient;
import com.groid.cinematics.added.exomech.client.PrismaticFx;
import com.groid.cinematics.added.exomech.client.ShaderPackCompat;
import com.groid.cinematics.added.exomech.client.StormShaders;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexSorting;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.ParticleStatus;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.lwjgl.opengl.GL11;

@Mod.EventBusSubscriber(modid="groidcinematics", value={Dist.CLIENT})
public final class BossAtmosphere {
    private static ClientLevel level;
    private static float strength;
    private static float previousStrength;
    private static float defeatGlow;
    private static int clock;
    private static int nextBolt;
    private static int rainSound;
    private static Matrix4f pendingSkyView;
    private static Matrix4f pendingSkyProjection;
    private static final List<Bolt> BOLTS;
    private static final MultiBufferSource.BufferSource BUFFERS;

    private static void clear() {
        defeatGlow = 0.0f;
        previousStrength = 0.0f;
        strength = 0.0f;
        clock = 0;
        nextBolt = 25;
        rainSound = 0;
        BOLTS.clear();
        pendingSkyProjection = null;
        pendingSkyView = null;
    }

    public static void accept(StormNetwork.Burst message) {
        Minecraft mc = Minecraft.getInstance();
        if (level != mc.level) {
            BossAtmosphere.clear();
            level = mc.level;
        }
        if (level == null || mc.player == null || !level.dimension().location().equals(message.dimension()) || !StormCombatRules.validAttack(message.attack()) || !((Boolean)MechClientConfig.STORM_ENABLED.get()).booleanValue() || (Double)MechClientConfig.STORM_STRENGTH.get() <= 0.0) {
            return;
        }
        Vec3 relative = message.origin().subtract(mc.gameRenderer.getMainCamera().getPosition());
        if (!Double.isFinite(relative.lengthSqr()) || relative.lengthSqr() > 1048576.0) {
            return;
        }
        int count = StormCombatRules.attackBolts(message.attack());
        double facing = Math.atan2(relative.z, relative.x);
        for (int i = 0; i < count; ++i) {
            long seed = message.seed() + (long)i * 7919L;
            double angle = facing + ((double)i - (double)(count - 1) * 0.5) * Math.PI * 1.65 / (double)count + BossAtmosphere.noise(seed) * 0.09;
            BossAtmosphere.addBolt(angle, seed, clock + StormCombatRules.boltDelay(i, message.seed()));
        }
        nextBolt = Math.max(nextBolt, clock + 35);
        BossAtmosphere.thunder(Math.max(strength, 0.3f));
    }

    private static void addBolt(double angle, long seed, int born) {
        double radius = 39.0 + BossAtmosphere.noise(seed + 1L) * 5.0;
        Vec3 top = new Vec3(Math.cos(angle) * radius, 23.0 + (BossAtmosphere.noise(seed + 2L) + 1.0) * 15.0, Math.sin(angle) * radius);
        Vec3 bottom = new Vec3(top.x + BossAtmosphere.noise(seed + 3L) * 13.0, -9.0 + BossAtmosphere.noise(seed + 4L) * 9.0, top.z + BossAtmosphere.noise(seed + 5L) * 13.0);
        BOLTS.add(new Bolt(top, bottom, seed, born));
    }

    private static void thunder(float volume) {
        Minecraft mc = Minecraft.getInstance();
        if (level != null && mc.player != null && ((Boolean)MechClientConfig.STORM_SOUND.get()).booleanValue()) {
            level.playLocalSound(mc.player.getX(), mc.player.getY() + 12.0, mc.player.getZ(), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.WEATHER, volume * 0.65f, 0.65f, false);
        }
    }

    @SubscribeEvent
    public static void logout(ClientPlayerNetworkEvent.LoggingOut event) {
        BossAtmosphere.clear();
        level = null;
    }

    private static double noise(long seed) {
        return StormCombatRules.noise(seed);
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (level != mc.level) {
            BossAtmosphere.clear();
            level = mc.level;
        }
        if (level == null || mc.player == null || mc.isPaused()) {
            return;
        }
        float target = 0.0f;
        float deathTarget = 0.0f;
        if (((Boolean)MechClientConfig.STORM_ENABLED.get()).booleanValue() && mc.player.isAlive()) {
            Vec3 camera = mc.gameRenderer.getMainCamera().getPosition();
            for (MechEntity mech : FarViewClient.atmosphereMechs()) {
                if (mech.isRemoved()) continue;
                float influence = StormCombatRules.influence(Math.sqrt(FarViewNetwork.bounds((Entity)mech).distanceToSqr(camera)));
                if (mech.defeatPlaying()) {
                    target = Math.max(target, influence);
                    if (mech.variant() == 0 && mech.visibleMech()) {
                        deathTarget = Math.max(deathTarget, influence * (float)WrathRules.deathCharge(0, mech.defeatTick()));
                    }
                }
                if (mech.phase() >= 8 || mech.health() <= 0.0f) continue;
                target = Math.max(target, influence);
            }
        }
        defeatGlow = Mth.lerp((float)0.14f, (float)defeatGlow, (float)(deathTarget * ((Double)MechClientConfig.STORM_STRENGTH.get()).floatValue()));
        previousStrength = strength;
        strength = StormCombatRules.fade(strength, target * ((Double)MechClientConfig.STORM_STRENGTH.get()).floatValue());
        ++clock;
        BOLTS.removeIf(b -> clock - b.born() >= 22);
        if (!((Boolean)MechClientConfig.STORM_ENABLED.get()).booleanValue() || (Double)MechClientConfig.STORM_STRENGTH.get() <= 0.0) {
            BOLTS.clear();
        }
        if (strength < 0.01f) {
            nextBolt = clock + 25;
            return;
        }
        if (clock >= nextBolt && target > 0.0f) {
            long seed = level.getGameTime() * 7717L;
            BossAtmosphere.addBolt(BossAtmosphere.noise(seed) * Math.PI, seed, clock);
            nextBolt = clock + StormCombatRules.boltInterval(seed);
            BossAtmosphere.thunder(strength);
        }
        if (clock >= rainSound && ((Boolean)MechClientConfig.STORM_SOUND.get()).booleanValue() && level.canSeeSky(mc.player.blockPosition())) {
            rainSound = clock + 45;
            level.playLocalSound(mc.player.getX(), mc.player.getY() + 3.0, mc.player.getZ(), SoundEvents.WEATHER_RAIN, SoundSource.WEATHER, strength * 0.45f, 0.8f, false);
        }
    }

    private static boolean clearAir(Camera camera) {
        LivingEntity living;
        Entity entity;
        return camera.getFluidInCamera() == FogType.NONE && (!((entity = camera.getEntity()) instanceof LivingEntity) || !(living = (LivingEntity)entity).hasEffect(MobEffects.BLINDNESS) && !living.hasEffect(MobEffects.DARKNESS));
    }

    @SubscribeEvent
    public static void fog(ViewportEvent.ComputeFogColor event) {
        if (strength <= 0.001f || !BossAtmosphere.clearAir(event.getCamera())) {
            return;
        }
        float mix = strength * 0.7f;
        event.setRed(Mth.lerp((float)mix, (float)event.getRed(), (float)(0.085f + defeatGlow * 0.28f)));
        event.setGreen(Mth.lerp((float)mix, (float)event.getGreen(), (float)(0.093f - defeatGlow * 0.055f)));
        event.setBlue(Mth.lerp((float)mix, (float)event.getBlue(), (float)(0.108f - defeatGlow * 0.05f)));
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @SubscribeEvent
    public static void render(RenderLevelStageEvent event) {
        if (ShaderPackCompat.shadowPass()) {
            return;
        }
        if (level == null || level != Minecraft.getInstance().level || strength <= 0.001f || !BossAtmosphere.clearAir(event.getCamera())) {
            pendingSkyProjection = null;
            pendingSkyView = null;
            return;
        }
        float partial = event.getPartialTick();
        float alpha = Mth.lerp((float)partial, (float)previousStrength, (float)strength);
        boolean shaders = ShaderPackCompat.active();
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_SKY) {
            if (shaders) {
                pendingSkyView = new Matrix4f((Matrix4fc)event.getPoseStack().last().pose());
                pendingSkyProjection = new Matrix4f((Matrix4fc)RenderSystem.getProjectionMatrix());
            } else {
                BossAtmosphere.sky(event.getPoseStack().last().pose(), RenderSystem.getProjectionMatrix(), (float)clock + partial, alpha, false);
            }
        }
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_LEVEL && shaders && pendingSkyView != null) {
            try {
                BossAtmosphere.sky(pendingSkyView, pendingSkyProjection, (float)clock + partial, alpha, true);
            }
            finally {
                pendingSkyProjection = null;
                pendingSkyView = null;
            }
        }
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_WEATHER) {
            BossAtmosphere.rain(event, alpha);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void sky(Matrix4f view, Matrix4f projection, float time, float alpha, boolean late) {
        float flash = 0.0f;
        if (((Boolean)MechClientConfig.STORM_FLASH.get()).booleanValue()) {
            for (Bolt b : BOLTS) {
                flash = Math.max(flash, StormCombatRules.boltOpacity(time - (float)b.born()) * 0.12f);
            }
        }
        boolean depth = GL11.glIsEnabled((int)2929);
        boolean blend = GL11.glIsEnabled((int)3042);
        boolean cull = GL11.glIsEnabled((int)2884);
        boolean mask = GL11.glGetBoolean((int)2930);
        ShaderInstance shader = RenderSystem.getShader();
        float[] color = (float[])RenderSystem.getShaderColor().clone();
        int depthFunc = GL11.glGetInteger((int)2932);
        int drawTarget = GL11.glGetInteger((int)36006);
        int readTarget = GL11.glGetInteger((int)36010);
        Matrix4f oldProjection = new Matrix4f((Matrix4fc)RenderSystem.getProjectionMatrix());
        VertexSorting sorting = RenderSystem.getVertexSorting();
        PoseStack modelView = RenderSystem.getModelViewStack();
        modelView.pushPose();
        modelView.setIdentity();
        modelView.mulPoseMatrix(view);
        RenderSystem.applyModelViewMatrix();
        PoseStack skyPose = new PoseStack();
        int srcRgb = GL11.glGetInteger((int)32969);
        int dstRgb = GL11.glGetInteger((int)32968);
        int srcAlpha = GL11.glGetInteger((int)32971);
        int dstAlpha = GL11.glGetInteger((int)32970);
        try {
            if (late) {
                Minecraft.getInstance().getMainRenderTarget().bindWrite(false);
            }
            RenderSystem.setProjectionMatrix((Matrix4f)projection, (VertexSorting)sorting);
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.disableCull();
            if (late) {
                RenderSystem.enableDepthTest();
                RenderSystem.depthFunc((int)515);
            } else {
                RenderSystem.disableDepthTest();
            }
            RenderSystem.depthMask((boolean)false);
            RenderSystem.setShader(() -> StormShaders.clouds != null ? StormShaders.clouds : GameRenderer.getPositionColorShader());
            RenderSystem.setShaderColor((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
            if (StormShaders.clouds != null) {
                StormShaders.clouds.safeGetUniform("StormTime").set(time / 20.0f);
                StormShaders.clouds.safeGetUniform("StormFlash").set(flash);
                StormShaders.clouds.safeGetUniform("DefeatGlow").set(defeatGlow);
            }
            BufferBuilder b = Tesselator.getInstance().getBuilder();
            b.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
            int sectors = 48;
            int bands = 8;
            for (int band = 0; band < bands; ++band) {
                for (int sector = 0; sector < sectors; ++sector) {
                    double a = (double)sector * Math.PI * 2.0 / (double)sectors;
                    double d = (double)(sector + 1) * Math.PI * 2.0 / (double)sectors;
                    double low = -1.5707963267948966 + (double)band * Math.PI / (double)bands;
                    double high = -1.5707963267948966 + (double)(band + 1) * Math.PI / (double)bands;
                    BossAtmosphere.skyVertex(skyPose, b, a, low, time, alpha, flash);
                    BossAtmosphere.skyVertex(skyPose, b, d, low, time, alpha, flash);
                    BossAtmosphere.skyVertex(skyPose, b, d, high, time, alpha, flash);
                    BossAtmosphere.skyVertex(skyPose, b, a, high, time, alpha, flash);
                }
            }
            BufferUploader.drawWithShader((BufferBuilder.RenderedBuffer)b.end());
            RenderSystem.setShader(() -> StormShaders.skyLightning != null ? StormShaders.skyLightning : GameRenderer.getPositionColorShader());
            b.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
            for (Bolt bolt : BOLTS) {
                float fade = StormCombatRules.boltOpacity(time - (float)bolt.born());
                if (fade <= 0.0f) continue;
                BossAtmosphere.skyBolt(skyPose, b, bolt.start(), bolt.end(), bolt.seed(), Math.min(1.0f, alpha * 1.3f) * fade, 2);
            }
            BufferUploader.drawWithShader((BufferBuilder.RenderedBuffer)b.end());
        }
        finally {
            modelView.popPose();
            RenderSystem.applyModelViewMatrix();
            RenderSystem.setProjectionMatrix((Matrix4f)oldProjection, (VertexSorting)sorting);
            if (late) {
                GlStateManager._glBindFramebuffer((int)36009, (int)drawTarget);
                GlStateManager._glBindFramebuffer((int)36008, (int)readTarget);
            }
            RenderSystem.depthFunc((int)depthFunc);
            RenderSystem.blendFuncSeparate((int)srcRgb, (int)dstRgb, (int)srcAlpha, (int)dstAlpha);
            RenderSystem.depthMask((boolean)mask);
            if (depth) {
                RenderSystem.enableDepthTest();
            } else {
                RenderSystem.disableDepthTest();
            }
            if (cull) {
                RenderSystem.enableCull();
            } else {
                RenderSystem.disableCull();
            }
            if (blend) {
                RenderSystem.enableBlend();
            } else {
                RenderSystem.disableBlend();
            }
            RenderSystem.setShaderColor((float)color[0], (float)color[1], (float)color[2], (float)color[3]);
            RenderSystem.setShader(() -> shader);
        }
    }

    private static void skyVertex(PoseStack pose, BufferBuilder b, double a, double elevation, float time, float alpha, float flash) {
        float cloud = (float)(0.5 + 0.24 * Math.sin(a * 5.0 + elevation * 8.0 + (double)time * 0.002) + 0.2 * Math.sin(a * 9.0 - elevation * 5.0 - (double)time * 0.0013));
        float horizon = (float)Math.max(0.0, 1.0 - Math.abs(elevation) * 1.1);
        float r = 0.022f + cloud * 0.1f + horizon * 0.016f + flash + defeatGlow * (0.15f + cloud * 0.12f);
        float g = (0.027f + cloud * 0.105f + horizon * 0.018f) * (1.0f - defeatGlow * 0.6f) + flash;
        float blue = (0.036f + cloud * 0.115f + horizon * 0.02f) * (1.0f - defeatGlow * 0.5f) + flash;
        b.vertex(pose.last().pose(), (float)(Math.cos(a) * Math.cos(elevation) * 60.0), (float)(Math.sin(elevation) * 60.0), (float)(Math.sin(a) * Math.cos(elevation) * 60.0)).color(r, g, blue, StormCombatRules.skyOpacity(alpha)).endVertex();
    }

    private static void skyBolt(PoseStack pose, BufferBuilder b, Vec3 from, Vec3 to, long seed, float alpha, int branch) {
        Vec3 delta = to.subtract(from);
        Vec3 axis = delta.normalize();
        Vec3 side = axis.cross(new Vec3(0.0, 1.0, 0.0));
        side = side.lengthSqr() < 0.01 ? new Vec3(1.0, 0.0, 0.0) : side.normalize();
        Vec3 last = from;
        for (int i = 1; i <= 11; ++i) {
            double t = (double)i / 11.0;
            Vec3 next = from.add(delta.scale(t)).add(side.scale(BossAtmosphere.noise(seed + (long)(i * 43)) * Math.sin(t * Math.PI) * delta.length() * 0.13));
            BossAtmosphere.skyRibbon(pose, b, last, next, 0.48f, alpha * 0.08f, false);
            BossAtmosphere.skyRibbon(pose, b, last, next, 0.17f, alpha * 0.3f, false);
            BossAtmosphere.skyRibbon(pose, b, last, next, 0.045f, alpha * 0.96f, true);
            if (branch > 0 && (i == 4 || i == 7)) {
                BossAtmosphere.skyBolt(pose, b, next, next.add(side.scale(BossAtmosphere.noise(seed + (long)i) * delta.length() * 0.45)).add(0.0, -delta.length() * 0.25, 0.0), seed + (long)(i * 109), alpha * 0.6f, branch - 1);
            }
            last = next;
        }
    }

    private static void skyRibbon(PoseStack pose, BufferBuilder b, Vec3 a, Vec3 z, float width, float alpha, boolean core) {
        Vec3 side = z.subtract(a).cross(a.add(z).scale(0.5)).normalize().scale((double)width);
        for (Vec3 v : new Vec3[]{a.subtract(side), a.add(side), z.add(side), z.subtract(side)}) {
            b.vertex(pose.last().pose(), (float)v.x, (float)v.y, (float)v.z).color(core ? 0.9f : 0.4f, core ? 0.96f : 0.63f, 1.0f, alpha).endVertex();
        }
    }

    private static void rain(RenderLevelStageEvent event, float alpha) {
        Minecraft mc = Minecraft.getInstance();
        Vec3 camera = event.getCamera().getPosition();
        PoseStack pose = event.getPoseStack();
        int quality = CombatRuntimeRules.particleDetail(((ParticleStatus)mc.options.particles().get()).getId());
        int count = quality == 0 ? 28 : (quality == 1 ? 60 : 100);
        double time = (float)clock + event.getPartialTick();
        int cx = Mth.floor((double)camera.x);
        int cz = Mth.floor((double)camera.z);
        float[] color = new float[]{0.32f, 0.43f, 0.55f};
        for (int i = 0; i < count; ++i) {
            int x = cx + (int)Math.floor(BossAtmosphere.noise(i * 23) * 12.0);
            int z = cz + (int)Math.floor(BossAtmosphere.noise(i * 23 + 1) * 12.0);
            if (!level.hasChunkAt(new BlockPos(x, Mth.floor((double)camera.y), z))) continue;
            double floor = level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z);
            double y = camera.y + 10.0 - (time * (0.65 + (BossAtmosphere.noise(i * 23 + 2) + 1.0) * 0.2) + (double)i * 3.7) % 16.0;
            if (y < floor + 0.5) continue;
            Vec3 top = new Vec3((double)x + 0.5 - camera.x, y - camera.y, (double)z + 0.5 - camera.z);
            Vec3 bottom = top.add(0.13, -Math.min(1.4, y - floor), 0.05);
            PrismaticFx.coloredLine(pose, (MultiBufferSource)BUFFERS, top, bottom, 0.012f, color, alpha * 0.28f);
        }
        BUFFERS.endBatch();
    }

    private BossAtmosphere() {
    }

    static {
        nextBolt = 25;
        BOLTS = new ArrayList<Bolt>();
        BUFFERS = MultiBufferSource.immediate((BufferBuilder)new BufferBuilder(32768));
    }

    private record Bolt(Vec3 start, Vec3 end, long seed, int born) {
    }
}

