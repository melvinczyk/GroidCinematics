package com.groid.cinematics.compat.legendary.obliterator.hunt.client;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.compat.legendary.obliterator.hunt.Pursuers;
import com.mojang.blaze3d.vertex.PoseStack;
import net.miauczel.legendary_monsters.entity.AnimatedMonster.Mobs.SpaceStation.Flameborn.AnnihilationPursuer.AnnihilationPursuerEntity;
import net.miauczel.legendary_monsters.entity.client.Render.AnnihilationPursuerRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

/**
 * The Annihilation Pursuer as the mod draws it, except the <b>Hunt Alpha</b>: drawn {@link #SCALE} times larger, in its own skin (the Pursuer's, the bone
 * plating eased into pale glow green: {@code tools/host_mobs/hunt_alpha.py}). Which hound is the Alpha is read from its life modifier, which the
 * server sends with the attribute.
 */
public final class AlphaRenderer extends AnnihilationPursuerRenderer {
    public static final float SCALE = 1.35F;
    private static final ResourceLocation SKIN = GroidCinematics.id("textures/entity/hunt/hunt_alpha.png");

    public AlphaRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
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
}
