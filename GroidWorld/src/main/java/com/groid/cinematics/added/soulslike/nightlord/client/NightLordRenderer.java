package com.groid.cinematics.added.soulslike.nightlord.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.groid.cinematics.added.soulslike.nightlord.client.NightLordModel;
import com.groid.cinematics.added.soulslike.nightlord.client.SharedGlowLayer;
import com.groid.cinematics.added.soulslike.nightlord.entity.NightLordEntity;
import com.groid.cinematics.added.soulslike.nightlord.entity.TeleportVisual;
import java.util.Locale;
import java.util.Set;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.GeoRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

public class NightLordRenderer
extends GeoEntityRenderer<NightLordEntity> {
    private static final int BODY_GLOW_FLOOR = 11;
    private static final Set<String> ALWAYS_BRIGHT = Set.of("light_circle", "lightning_sword", "lightning_sword2", "lightning", "kamehameha_orb", "kamehameha_beam", "soc_orb_bone", "soc_beam_bone2");
    private static final String LIGHT_CIRCLE = "light_circle";
    private static final String LIGHTNING_SWORD = "lightning_sword";
    private static final String LIGHTNING = "lightning";
    private static final String LIGHTNING_SWORD2 = "lightning_sword2";
    private static final Set<String> SELF_EMISSIVE_BONES = Set.of("lightning_sword", "lightning_sword2", "lightning");
    private static final Set<String> ORB_BONES = Set.of("kamehameha_orb", "kamehameha_beam");
    private boolean sharedGlowPass;
    private static final int RANK_BEHIND = 0;
    private static final int RANK_MIDDLE = 1;
    private static final int RANK_FRONT = 2;
    private int renderPass = 1;

    public NightLordRenderer(EntityRendererProvider.Context context) {
        super(context, (GeoModel)new NightLordModel());
        this.shadowRadius = 0.9f;
        this.addRenderLayer((GeoRenderLayer)new SharedGlowLayer((GeoRenderer<NightLordEntity>)this));
    }

    public void renderRecursively(PoseStack poseStack, NightLordEntity animatable, GeoBone bone, RenderType renderType, MultiBufferSource bufferSource, VertexConsumer buffer, boolean isReRender, float partialTick, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
        int light;
        if (NightLordRenderer.isInvisibleHelper(animatable, bone)) {
            return;
        }
        int n = light = NightLordRenderer.isAlwaysBright(bone) ? 0xF000F0 : LightTexture.pack((int)Math.max(LightTexture.block((int)packedLight), 11), (int)Math.max(LightTexture.sky((int)packedLight), 11));
        if (!this.sharedGlowPass && NightLordRenderer.isSelfEmissive(animatable, bone)) {
            RenderType emissive;
            renderType = emissive = RenderType.entityTranslucentEmissive((ResourceLocation)this.getTextureLocation(animatable));
            buffer = bufferSource.getBuffer(emissive);
        }
        super.renderRecursively(poseStack, animatable, bone, renderType, bufferSource, buffer, isReRender, partialTick, light, packedOverlay, red, green, blue, alpha);
    }

    private static boolean hasAncestorIn(GeoBone bone, Set<String> names) {
        for (GeoBone b = bone; b != null; b = b.getParent()) {
            if (!names.contains(b.getName())) continue;
            return true;
        }
        return false;
    }

    private static boolean isSelfEmissive(NightLordEntity animatable, GeoBone bone) {
        if (NightLordRenderer.hasAncestorIn(bone, SELF_EMISSIVE_BONES)) {
            return true;
        }
        return animatable.textureSet() != 0 && NightLordRenderer.hasAncestorIn(bone, ORB_BONES);
    }

    void setSharedGlowPass(boolean active) {
        this.sharedGlowPass = active;
    }

    private static boolean isAlwaysBright(GeoBone bone) {
        for (GeoBone b = bone; b != null; b = b.getParent()) {
            if (!ALWAYS_BRIGHT.contains(b.getName())) continue;
            return true;
        }
        return false;
    }

    private static boolean isInvisibleHelper(NightLordEntity animatable, GeoBone bone) {
        TeleportVisual visual;
        String name = bone.getName();
        if (LIGHT_CIRCLE.equals(name) ? (visual = animatable.getTeleportVisual()) != TeleportVisual.LIGHT_CIRCLE && visual != TeleportVisual.TELEPORT_LIGHT_CIRCLE : (LIGHTNING_SWORD.equals(name) ? animatable.lightningBone() != 1 : (LIGHTNING.equals(name) ? animatable.lightningBone() != 2 : LIGHTNING_SWORD2.equals(name) && animatable.lightningBone() != 3))) {
            return true;
        }
        int flatAxes = 0;
        if (Math.abs(bone.getScaleX()) < 1.0E-4f) {
            ++flatAxes;
        }
        if (Math.abs(bone.getScaleY()) < 1.0E-4f) {
            ++flatAxes;
        }
        if (Math.abs(bone.getScaleZ()) < 1.0E-4f) {
            ++flatAxes;
        }
        return flatAxes >= 2;
    }

    private static int renderRank(GeoBone bone) {
        for (GeoBone b = bone; b != null; b = b.getParent()) {
            String n = b.getName().toLowerCase(Locale.ROOT);
            if (n.contains("behind")) {
                return 0;
            }
            if (!n.contains("front")) continue;
            return 2;
        }
        return 1;
    }

    public void actuallyRender(PoseStack poseStack, NightLordEntity animatable, BakedGeoModel model, RenderType renderType, MultiBufferSource bufferSource, VertexConsumer buffer, boolean isReRender, float partialTick, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
        this.renderPass = 0;
        while (this.renderPass <= 2) {
            super.actuallyRender(poseStack, animatable, model, renderType, bufferSource, buffer, isReRender || this.renderPass > 0, partialTick, packedLight, packedOverlay, red, green, blue, alpha);
            ++this.renderPass;
        }
        this.renderPass = 1;
    }

    public void renderCubesOfBone(PoseStack poseStack, GeoBone bone, VertexConsumer buffer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
        if (NightLordRenderer.renderRank(bone) != this.renderPass) {
            return;
        }
        if (this.sharedGlowPass && NightLordRenderer.isSelfEmissive((NightLordEntity)this.animatable, bone)) {
            return;
        }
        super.renderCubesOfBone(poseStack, bone, buffer, packedLight, packedOverlay, red, green, blue, alpha);
    }

    public void applyRenderLayersForBone(PoseStack poseStack, NightLordEntity animatable, GeoBone bone, RenderType renderType, MultiBufferSource bufferSource, VertexConsumer buffer, float partialTick, int packedLight, int packedOverlay) {
        if (this.renderPass != 1) {
            return;
        }
        super.applyRenderLayersForBone(poseStack, animatable, bone, renderType, bufferSource, buffer, partialTick, packedLight, packedOverlay);
    }

    protected float getDeathMaxRotation(NightLordEntity animatable) {
        return 0.0f;
    }

    public int getPackedOverlay(NightLordEntity animatable, float u, float partialTick) {
        if (animatable.isDeadOrDying()) {
            return OverlayTexture.NO_OVERLAY;
        }
        return super.getPackedOverlay(animatable, u, partialTick);
    }
}

