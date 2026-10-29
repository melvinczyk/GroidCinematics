package com.groid.cinematics.compat.legendary.obliterator.hunt.client;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.compat.legendary.obliterator.hunt.Pursuers;
import com.mojang.blaze3d.vertex.PoseStack;
import net.miauczel.legendary_monsters.entity.AnimatedMonster.Mobs.SpaceStation.Flameborn.AnnihilationPursuer.AnnihilationPursuerEntity;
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
 * The Annihilation Pursuer as the mod draws it, except the <b>Hunt Alpha</b>: drawn {@link #SCALE} times larger, albino (the Pursuer's skin drained
 * to bone white) with red eyes, its glowing eyes included: {@code tools/host_mobs/hunt_alpha.py}. Which hound is the Alpha is read from its life
 * modifier, which the server sends with the attribute.
 */
public final class AlphaRenderer extends AnnihilationPursuerRenderer {
    public static final float SCALE = 1.35F;
    private static final ResourceLocation SKIN = GroidCinematics.id("textures/entity/hunt/hunt_alpha.png");
    private static final RenderType GLOW = RenderType.eyes(new ResourceLocation("legendary_monsters", "textures/entity/flameborn/annihilation_pursuer/annihilation_pursuer_glow.png"));
    private static final RenderType ALPHA_GLOW = RenderType.eyes(GroidCinematics.id("textures/entity/hunt/hunt_alpha_glow.png"));

    public AlphaRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        // the mod's own eye glow (always its green) gives way to one that glows red on the Alpha
        layers.replaceAll(l -> l instanceof EyesLayer ? new Eyes(this) : l);
    }

    @Override
    public ResourceLocation getTextureLocation(AnnihilationPursuerEntity e) {
        return Pursuers.isAlpha(e) && !e.isSleep() ? SKIN : super.getTextureLocation(e);
    }

    @Override
    protected void scale(AnnihilationPursuerEntity e, PoseStack pose, float partial) {
        super.scale(e, pose, partial);
        if (Pursuers.isAlpha(e)) pose.scale(SCALE, SCALE, SCALE);
    }

    private static final class Eyes extends RenderLayer<AnnihilationPursuerEntity, AnnihilationPursuerModel<AnnihilationPursuerEntity>> {
        Eyes(RenderLayerParent<AnnihilationPursuerEntity, AnnihilationPursuerModel<AnnihilationPursuerEntity>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack pose, MultiBufferSource buffers, int light, AnnihilationPursuerEntity e, float limb, float limbSpeed, float partial,
                           float age, float yaw, float pitch) {
            RenderType type = Pursuers.isAlpha(e) && !e.isSleep() ? ALPHA_GLOW : GLOW;
            getParentModel().renderToBuffer(pose, buffers.getBuffer(type), 15728640, OverlayTexture.NO_OVERLAY, 1F, 1F, 1F, 1F);
        }
    }
}
