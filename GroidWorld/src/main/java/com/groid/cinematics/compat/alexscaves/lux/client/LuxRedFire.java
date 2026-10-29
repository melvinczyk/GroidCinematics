package com.groid.cinematics.compat.alexscaves.lux.client;

import com.github.alexmodguy.alexscaves.server.block.ACBlockRegistry;
import com.github.alexmodguy.alexscaves.server.block.PrimalMagmaBlock;
import com.github.alexmodguy.alexscaves.server.entity.living.LuxtructosaurusEntity;
import com.groid.cine.client.CineCamera;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexSorting;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.joml.Matrix4f;

/**
 * The Luxtructosaurus' fire is red. The server puts out whoever its magma or its blows set alight (vanilla's fire on them is orange: see
 * {@code LuxFight}); here, while you stand on its glowing magma or have just been hurt near it, the fire over your view is vanilla's own flames
 * ({@code ScreenEffectRenderer.renderFire}, the same sprite) drawn red, and it dies down over a second and a half once you are off it.
 */
public final class LuxRedFire {
    /** Ticks of red fire left, and how many it starts from. */
    private static int burn;
    private static final int BURN = 30;

    private LuxRedFire() {}

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        if (p == null || mc.level == null) {
            burn = 0;
            return;
        }
        if (mc.isPaused()) return;
        if (!p.isCreative() && !p.isSpectator() && (onMagma(p) || p.hurtTime > 0) && luxNear(p)) burn = BURN;        // its magma, or a blow, in its fight
        else if (burn > 0) burn--;
    }

    private static boolean onMagma(LocalPlayer p) {
        BlockPos feet = p.blockPosition();
        return glowing(p.level().getBlockState(feet)) || glowing(p.level().getBlockState(feet.below()));
    }

    private static boolean glowing(BlockState s) {
        return s.is(ACBlockRegistry.FISSURE_PRIMAL_MAGMA.get()) || s.is(ACBlockRegistry.PRIMAL_MAGMA.get()) && s.getValue(PrimalMagmaBlock.ACTIVE);
    }

    private static boolean luxNear(LocalPlayer p) {
        return !p.level().getEntitiesOfClass(LuxtructosaurusEntity.class, p.getBoundingBox().inflate(48), Entity::isAlive).isEmpty();
    }

    @SubscribeEvent
    public static void onRender(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_LEVEL || burn <= 0) return;
        Minecraft mc = Minecraft.getInstance();
        if (!mc.options.getCameraType().isFirstPerson() || CineCamera.isActive()) return;
        float alpha = 0.9F * Mth.clamp((burn - event.getPartialTick()) / 12F, 0F, 1F);
        // drawn straight over the eye, as vanilla draws it (in the hand's own projection): no camera turn, sway or hurt tilt under it
        Matrix4f projection = new Matrix4f(RenderSystem.getProjectionMatrix());
        VertexSorting sorting = RenderSystem.getVertexSorting();
        RenderSystem.setProjectionMatrix(mc.gameRenderer.getProjectionMatrix(mc.options.fov().get()), VertexSorting.DISTANCE_TO_ORIGIN);
        PoseStack view = RenderSystem.getModelViewStack();
        view.pushPose();
        view.setIdentity();
        RenderSystem.applyModelViewMatrix();
        fire(new PoseStack(), alpha);
        view.popPose();
        RenderSystem.applyModelViewMatrix();
        RenderSystem.setProjectionMatrix(projection, sorting);
    }

    /** {@code ScreenEffectRenderer.renderFire}, in red. */
    private static void fire(PoseStack pose, float alpha) {
        BufferBuilder b = Tesselator.getInstance().getBuilder();
        RenderSystem.setShader(GameRenderer::getPositionColorTexShader);
        RenderSystem.depthFunc(519);
        RenderSystem.depthMask(false);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        TextureAtlasSprite s = ModelBakery.FIRE_1.sprite();
        RenderSystem.setShaderTexture(0, s.atlasLocation());
        float u0 = s.getU0(), u1 = s.getU1(), um = (u0 + u1) / 2.0F, v0 = s.getV0(), v1 = s.getV1(), vm = (v0 + v1) / 2.0F, shrink = s.uvShrinkRatio();
        float a = Mth.lerp(shrink, u0, um), c = Mth.lerp(shrink, u1, um), d = Mth.lerp(shrink, v0, vm), e = Mth.lerp(shrink, v1, vm);
        float r = 1.0F, g = 0.16F, bl = 0.1F;                          // the magma's red over the flame's own orange
        for (int i = 0; i < 2; i++) {
            pose.pushPose();
            pose.translate(-(i * 2 - 1) * 0.24F, -0.3F, 0.0F);
            pose.mulPose(Axis.YP.rotationDegrees((i * 2 - 1) * 10.0F));
            Matrix4f m = pose.last().pose();
            b.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR_TEX);
            b.vertex(m, -0.5F, -0.5F, -0.5F).color(r, g, bl, alpha).uv(c, e).endVertex();
            b.vertex(m, 0.5F, -0.5F, -0.5F).color(r, g, bl, alpha).uv(a, e).endVertex();
            b.vertex(m, 0.5F, 0.5F, -0.5F).color(r, g, bl, alpha).uv(a, d).endVertex();
            b.vertex(m, -0.5F, 0.5F, -0.5F).color(r, g, bl, alpha).uv(c, d).endVertex();
            BufferUploader.drawWithShader(b.end());
            pose.popPose();
        }
        RenderSystem.disableBlend();
        RenderSystem.depthMask(true);
        RenderSystem.depthFunc(515);
    }
}
