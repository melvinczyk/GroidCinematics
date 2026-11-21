package com.groid.cinematics.compat.legendary.paladin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.miauczel.legendary_monsters.entity.AnimatedMonster.IAnimatedBoss.PossessedPaladin.PossessedPaladinEntity;
import net.miauczel.legendary_monsters.entity.client.ModModelLayers;
import net.miauczel.legendary_monsters.entity.client.Model.NewPossessedPaladinModel;
import net.miauczel.legendary_monsters.entity.client.Render.PossessedPaladinRenderer;

/**
 * The mod's Paladin renderer with our posable model in place of its own (its layers draw whatever model the renderer has, so the wings,
 * shield and dagger pose with him). Registered after the mod's own. While a scene films him the scene chooses the light he is lit with
 * ({@link PaladinStage#light}): the crypt's lamps gutter out over him and his soul lights him from within at the end.
 */
public final class PaladinCineRenderer extends PossessedPaladinRenderer {
    public PaladinCineRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        this.model = new PaladinPoseModel(ctx.bakeLayer(ModModelLayers.NEW_POSSESSED_PALADIN_LAYER));
    }

    @Override
    public void render(PossessedPaladinEntity e, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        if (PaladinStage.hidden(e)) return;
        int custom = PaladinStage.light(e);
        super.render(e, yaw, partial, pose, buffers, custom < 0 ? light : LightTexture.pack(custom, custom));
    }
}
