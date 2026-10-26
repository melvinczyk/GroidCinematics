package com.groid.cinematics.compat.legendary.host;

import net.miauczel.legendary_monsters.entity.AnimatedMonster.Mobs.CollapsedKingdom.BeheadedKnight.BeheadedKnightEntity;
import net.miauczel.legendary_monsters.entity.AnimatedMonster.Mobs.CollapsedKingdom.ResurrectedKnight.ResurrectedKnightEntity;
import net.miauczel.legendary_monsters.entity.client.ModModelLayers;
import net.miauczel.legendary_monsters.entity.client.Model.BeheadedKnightModel;
import net.miauczel.legendary_monsters.entity.client.Model.ResurrectedKnightModel;
import net.miauczel.legendary_monsters.entity.client.Render.BeheadedKnightRenderer;
import net.miauczel.legendary_monsters.entity.client.Render.ResurrectedKnightRenderer;
import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

/**
 * The pose the Charred take while they draw (their own animation, added to the mod's model: arms flung up and the chest thrown back,
 * trembling), and the models/renderers that play it. Only on the client.
 */
final class CharredPoses {
    private CharredPoses() {}

    private static AnimationChannel rot(float... k) {
        // k: time, x, y, z, time, x, y, z ...
        Keyframe[] f = new Keyframe[k.length / 4];
        for (int i = 0; i < f.length; i++)
            f[i] = new Keyframe(k[i * 4], KeyframeAnimations.degreeVec(k[i * 4 + 1], k[i * 4 + 2], k[i * 4 + 3]), AnimationChannel.Interpolations.CATMULLROM);
        return new AnimationChannel(AnimationChannel.Targets.ROTATION, f);
    }

    /** Arms up, trembling; held to the end of the pose. */
    static final AnimationDefinition KNIGHT = AnimationDefinition.Builder.withLength(1.6F)
            .addAnimation("right_arm", rot(0, 0, 0, 0, 0.7F, -150, 0, -14, 1.0F, -146, 0, -18, 1.3F, -154, 0, -12, 1.6F, -150, 0, -14))
            .addAnimation("left_arm", rot(0, 0, 0, 0, 0.7F, -150, 0, 14, 1.0F, -154, 0, 18, 1.3F, -146, 0, 12, 1.6F, -150, 0, 14))
            .addAnimation("forearm", rot(0, 0, 0, 0, 0.7F, -20, 0, 0, 1.6F, -20, 0, 0))
            .addAnimation("forearm7", rot(0, 0, 0, 0, 0.7F, -20, 0, 0, 1.6F, -20, 0, 0))
            .addAnimation("upper_body", rot(0, 0, 0, 0, 0.7F, -22, 0, 0, 1.0F, -26, 2, 0, 1.3F, -20, -2, 0, 1.6F, -22, 0, 0))
            .build();

    static final AnimationDefinition REVENANT = AnimationDefinition.Builder.withLength(1.6F)
            .addAnimation("right_arm", rot(0, 0, 0, 0, 0.7F, -150, 0, -14, 1.0F, -146, 0, -18, 1.3F, -154, 0, -12, 1.6F, -150, 0, -14))
            .addAnimation("left_arm", rot(0, 0, 0, 0, 0.7F, -150, 0, 14, 1.0F, -154, 0, 18, 1.3F, -146, 0, 12, 1.6F, -150, 0, 14))
            .addAnimation("forearm", rot(0, 0, 0, 0, 0.7F, -20, 0, 0, 1.6F, -20, 0, 0))
            .addAnimation("left_forearm", rot(0, 0, 0, 0, 0.7F, -20, 0, 0, 1.6F, -20, 0, 0))
            .addAnimation("body", rot(0, 0, 0, 0, 0.7F, -22, 0, 0, 1.0F, -26, 2, 0, 1.3F, -20, -2, 0, 1.6F, -22, 0, 0))
            .build();

    static final class KnightModel extends BeheadedKnightModel<BeheadedKnightEntity> {
        KnightModel(net.minecraft.client.model.geom.ModelPart root) {
            super(root);
        }

        @Override
        public void setupAnim(BeheadedKnightEntity e, float limbSwing, float limbSwingAmount, float age, float netHeadYaw, float headPitch) {
            super.setupAnim(e, limbSwing, limbSwingAmount, age, netHeadYaw, headPitch);
            if (e instanceof CharredKnight k && k.drawing()) animate(k.drawPose, KNIGHT, age, 1F);
            if (CharredCine.actor == e && CharredCine.clip != null) {
                // a cutscene's copy of him: his own clips at the scene's clock, in place of whatever he was doing
                root().getAllParts().forEach(net.minecraft.client.model.geom.ModelPart::resetPose);
                net.minecraft.client.animation.KeyframeAnimations.animate(this, CharredCine.clip, (long) (CharredCine.seconds * 1000F), 1F, CINE_CACHE);
            }
        }

        private static final org.joml.Vector3f CINE_CACHE = new org.joml.Vector3f();
    }

    static final class RevenantModel extends ResurrectedKnightModel<ResurrectedKnightEntity> {
        RevenantModel(net.minecraft.client.model.geom.ModelPart root) {
            super(root);
        }

        @Override
        public void setupAnim(ResurrectedKnightEntity e, float limbSwing, float limbSwingAmount, float age, float netHeadYaw, float headPitch) {
            super.setupAnim(e, limbSwing, limbSwingAmount, age, netHeadYaw, headPitch);
            if (e instanceof CharredRevenant k && k.drawing()) animate(k.drawPose, REVENANT, age, 1F);
        }
    }

    static final class KnightRenderer extends BeheadedKnightRenderer {
        KnightRenderer(EntityRendererProvider.Context ctx) {
            super(ctx);
            this.model = new KnightModel(ctx.bakeLayer(ModModelLayers.BEHEADED_KNIGHT_LAYER));
        }

        @Override
        public net.minecraft.resources.ResourceLocation getTextureLocation(BeheadedKnightEntity k) {
            return com.groid.cinematics.helvar.client.HostReskins.tex("charred_knight");
        }
    }

    static final class RevenantRenderer extends ResurrectedKnightRenderer {
        RevenantRenderer(EntityRendererProvider.Context ctx) {
            super(ctx);
            this.model = new RevenantModel(ctx.bakeLayer(ModModelLayers.RESURRECTED_KNIGHT_LAYER));
        }

        @Override
        public net.minecraft.resources.ResourceLocation getTextureLocation(ResurrectedKnightEntity k) {
            return com.groid.cinematics.helvar.client.HostReskins.tex("charred_revenant");
        }
    }
}
