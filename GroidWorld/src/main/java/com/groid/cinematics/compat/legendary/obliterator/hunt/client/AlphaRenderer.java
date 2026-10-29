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
