package com.groid.cinematics.compat.legendary.obliterator.hunt.client;

import com.groid.cinematics.GroidCinematics;
import com.mojang.blaze3d.vertex.PoseStack;
import net.miauczel.legendary_monsters.entity.AnimatedMonster.Mobs.SpaceStation.Flameborn.AnnihilationPursuer.AnnihilationPursuerEntity;
import net.miauczel.legendary_monsters.entity.client.ModModelLayers;
import net.miauczel.legendary_monsters.entity.client.Model.AnnihilationPursuerModel;
import net.miauczel.legendary_monsters.entity.client.Render.AnnihilationPursuerRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

/**
 * The Annihilation Alpha: the Pursuer as the mod draws it, {@link #SCALE} times larger, albino (the Pursuer's skin drained to bone white) with red eyes,
 * its glowing eyes included ({@code tools/host_mobs/hunt_alpha.py}), on {@link AlphaModel} (its laser pose, its quicker moves).
 */
public final class AlphaRenderer extends AnnihilationPursuerRenderer {
    public static final float SCALE = 1.35F;
    private static final ResourceLocation SKIN = GroidCinematics.id("textures/entity/hunt/hunt_alpha.png");
    private static final RenderType GLOW = RenderType.eyes(GroidCinematics.id("textures/entity/hunt/hunt_alpha_glow.png"));

    public AlphaRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        this.model = new AlphaModel(ctx.bakeLayer(ModModelLayers.ANNIHILATION_PURSUER_LAYER));
        // the mod's own eye glow (always its green) gives way to one that glows red
        layers.replaceAll(l -> l instanceof EyesLayer ? new Eyes(this) : l);
        addLayer(new Hardware(this, AlphaParts.Set.of(ctx.bakeLayer(AlphaParts.LAYER))));
    }

    @Override
    public ResourceLocation getTextureLocation(AnnihilationPursuerEntity e) {
        return e.isSleep() ? super.getTextureLocation(e) : SKIN;
    }

    @Override
    protected void scale(AnnihilationPursuerEntity e, PoseStack pose, float partial) {
        super.scale(e, pose, partial);
        pose.scale(SCALE, SCALE, SCALE);
    }

    /** The housings, visor, plates, clamps, fins and collar ({@link AlphaParts}), drawn from the head's and neck's own posed bones. */
    private static final class Hardware extends RenderLayer<AnnihilationPursuerEntity, AnnihilationPursuerModel<AnnihilationPursuerEntity>> {
        private final AlphaParts.Set parts;

        Hardware(RenderLayerParent<AnnihilationPursuerEntity, AnnihilationPursuerModel<AnnihilationPursuerEntity>> parent, AlphaParts.Set parts) {
            super(parent);
            this.parts = parts;
        }

        @Override
        public void render(PoseStack pose, MultiBufferSource buffers, int light, AnnihilationPursuerEntity e, float limb, float limbSpeed, float partial,
                           float age, float yaw, float pitch) {
            if (e.isInvisible() || !(getParentModel() instanceof AlphaModel m)) return;               // gone (mid-teleport): so is the hardware
            var buffer = buffers.getBuffer(RenderType.entityCutoutNoCull(SKIN));
            int overlay = LivingEntityRenderer.getOverlayCoords(e, 0F);
            pose.pushPose();
            m.toFace(pose);
            parts.face().render(pose, buffer, light, overlay);
            pose.popPose();
            pose.pushPose();
            m.toCollar(pose);
            parts.collar().render(pose, buffer, light, overlay);
            pose.popPose();
        }
    }

    private static final class Eyes extends RenderLayer<AnnihilationPursuerEntity, AnnihilationPursuerModel<AnnihilationPursuerEntity>> {
        Eyes(RenderLayerParent<AnnihilationPursuerEntity, AnnihilationPursuerModel<AnnihilationPursuerEntity>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack pose, MultiBufferSource buffers, int light, AnnihilationPursuerEntity e, float limb, float limbSpeed, float partial,
                           float age, float yaw, float pitch) {
            if (e.isSleep()) return;
            getParentModel().renderToBuffer(pose, buffers.getBuffer(GLOW), 15728640, OverlayTexture.NO_OVERLAY, 1F, 1F, 1F, 1F);
        }
    }
}
