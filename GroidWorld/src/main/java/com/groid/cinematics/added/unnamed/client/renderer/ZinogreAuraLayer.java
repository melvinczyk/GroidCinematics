package com.groid.cinematics.added.unnamed.client.renderer;

import com.groid.cinematics.added.beast.Hunt;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

/**
 * GROID 0.256: Zinogre's lightning aura (docs/beasts/ZINOGRE.md). While it charges up (ZinogreTheme flag 2) the aura builds; supercharged (flag 1)
 * it holds: the source's own charged look (the electric veins painted in Unnamed Monster's zinogre_enraged.png, cut out as
 * zinogre_charge.png) glows full-bright and flickers, and a crackling shell of lightning (the charged creeper's swirl) wraps the whole body.
 */
public class ZinogreAuraLayer<T extends Mob & GeoEntity> extends GeoRenderLayer<T> {
    private static final ResourceLocation SWIRL = new ResourceLocation("textures/entity/creeper/creeper_armor.png");
    private final ResourceLocation veins;
    private final float r, g, b;

    /** veins: the glow mask (null: none); rgb: the shell's colour. */
    public ZinogreAuraLayer(GeoRenderer<T> renderer, ResourceLocation veins, int rgb) {
        super(renderer);
        this.veins = veins;
        this.r = ((rgb >> 16) & 255) / 255F;
        this.g = ((rgb >> 8) & 255) / 255F;
        this.b = (rgb & 255) / 255F;
    }

    @Override
    public void render(PoseStack pose, T e, BakedGeoModel model, RenderType renderType, MultiBufferSource buffers, VertexConsumer buffer, float partialTick, int packedLight, int packedOverlay) {
        Hunt.State s = Hunt.peek(e);
        if (s == null || (s.flags & 3) == 0) return;
        float t = e.tickCount + partialTick;
        float k = (s.flags & 1) != 0 ? 1F : Math.min(1F, (e.tickCount - s.actStart) / 50F);   // charging: it builds over 2.5 s
        if (k <= 0.02F) return;
        float flick = 0.75F + 0.25F * (float) Math.sin(t * 1.7) * (float) Math.sin(t * 0.63 + 1.3);
        if (veins != null) {
            RenderType glow = RenderType.eyes(veins);
            float v = k * flick;
            getRenderer().reRender(getDefaultBakedModel(e), pose, buffers, e, glow, buffers.getBuffer(glow), partialTick, 0xF000F0,
                    OverlayTexture.NO_OVERLAY, v, v, v, 1F);
        }
        RenderType shell = RenderType.energySwirl(SWIRL, (t * 0.012F) % 1F, (t * 0.008F) % 1F);
        float a = 0.55F * k * flick;
        pose.pushPose();
        pose.scale(1.035F, 1.02F, 1.035F);
        getRenderer().reRender(getDefaultBakedModel(e), pose, buffers, e, shell, buffers.getBuffer(shell), partialTick, 0xF000F0,
                OverlayTexture.NO_OVERLAY, r * a, g * a, b * a, 1F);
        pose.popPose();
    }
}
