package com.groid.cinematics.compat.legendary.obliterator.hunt.client;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.compat.legendary.obliterator.hunt.AlphaBeam;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

/**
 * Draws the Annihilation Alpha's eye laser ({@link AlphaBeam}) from {@code entity/hunt/alpha_laser}: lit full-bright, turned along the aim, its two beams
 * stretched to the length of the shot (each is one block long in the model; the pivots are at the eyes), thickened to be seen at the range it fires from
 * ({@link #FIRE_WIDTH} while it fires, {@link #CHARGE_WIDTH} while it charges, over the model's own pulsing) and the impact flare moved out to the end.
 */
public final class AlphaBeamRenderer extends GeoEntityRenderer<AlphaBeam> {
    public static final float FIRE_WIDTH = 2.2F, CHARGE_WIDTH = 0.9F;

    public AlphaBeamRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new DefaultedEntityGeoModel<>(GroidCinematics.id("hunt/alpha_laser"), false));
    }

    @Override
    public RenderType getRenderType(AlphaBeam e, ResourceLocation texture, MultiBufferSource buffers, float partial) {
        return RenderType.entityTranslucentEmissive(texture);
    }

    /** The beam is turned along the aim the server last sent (yaw and pitch; the model looks down its -Z), not the entity's own eased rotation. */
    @Override
    protected void applyRotations(AlphaBeam e, PoseStack pose, float age, float yaw, float partial) {
        super.applyRotations(e, pose, age, e.getAimYaw(), partial);
        pose.mulPose(Axis.XP.rotationDegrees(-e.getAimPitch()));
    }

    /** Per bone, after the animations have set theirs (they run after {@code preRender}, so a stretch put there is undone). */
    @Override
    public void renderRecursively(PoseStack pose, AlphaBeam e, GeoBone bone, RenderType type, MultiBufferSource buffers, VertexConsumer buffer, boolean isReRender,
                                  float partial, int light, int overlay, float red, float green, float blue, float alpha) {
        float length = Math.max(0.05F, e.getLength());
        boolean fire = e.getPhase() == 2;
        float width = fire ? FIRE_WIDTH * (1F + 0.12F * Mth.sin((e.tickCount + partial) * 1.7F)) : CHARGE_WIDTH;
        switch (bone.getName()) {
            case "beam_left", "beam_right" -> {
                bone.setScaleX(width);
                bone.setScaleY(width);
                bone.setScaleZ(length);
            }
            case "emitter_left", "emitter_right" -> {
                bone.setScaleX(1.8F);
                bone.setScaleY(1.8F);
            }
            case "impact" -> {
                bone.setPosZ(-16F * (length - 1F));
                bone.setScaleX(fire ? 2.2F : 1F);
                bone.setScaleY(fire ? 2.2F : 1F);
            }
            default -> {}
        }
        super.renderRecursively(pose, e, bone, type, buffers, buffer, isReRender, partial, light, overlay, red, green, blue, alpha);
    }
}
