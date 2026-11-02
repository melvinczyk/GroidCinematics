package com.groid.cinematics.added.slopstrocity.content.client.renderer.projectile;

import com.mojang.blaze3d.vertex.PoseStack;
import com.groid.cinematics.added.slopstrocity.SlopstrocityMod;
import com.groid.cinematics.added.slopstrocity.content.client.model.projectile.SlopstrocitySpitModel;
import com.groid.cinematics.added.slopstrocity.content.client.renderer.base.AnimatedProjectileRenderer;
import com.groid.cinematics.added.slopstrocity.content.entity.projectile.SlopstrocitySpit;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public class SlopstrocitySpitRenderer
extends AnimatedProjectileRenderer<SlopstrocitySpit, SlopstrocitySpitModel> {
    private static final ResourceLocation TEXTURE_LOCATION = SlopstrocityMod.prefix("textures/slopstrocity/entity/projectile/slopstrocity_spit/slopstrocity_spit.png");
    private static final float ROLL_DEGREES_PER_BLOCK = 20.0f;
    private static final Vector3f LOCAL_FORWARD = new Vector3f(0.0f, 1.0f, 0.0f);

    public SlopstrocitySpitRenderer(EntityRendererProvider.Context pContext) {
        super(pContext, new SlopstrocitySpitModel(pContext.bakeLayer(SlopstrocitySpitModel.LAYER_LOCATION)));
    }

    @Override
    protected void applyModelRotation(SlopstrocitySpit pEntity, float pPartialTick, PoseStack pPoseStack, float wrappedYawRot, float pitchRot) {
        Vec3 movement = pEntity.getDeltaMovement();
        if (movement.lengthSqr() < 1.0E-7) {
            return;
        }
        float spin = (float)(movement.length() * 20.0);
        Vector3f forward = new Vector3f((float)movement.x, (float)movement.y, (float)movement.z).normalize();
        Quaternionf alignment = new Quaternionf().rotationTo((Vector3fc)LOCAL_FORWARD, (Vector3fc)forward);
        Quaternionf roll = new Quaternionf().rotationAxis((float)Math.toRadians(spin), (Vector3fc)LOCAL_FORWARD);
        pPoseStack.mulPose(alignment.mul((Quaternionfc)roll, new Quaternionf()));
    }

    @Override
    public float getYRenderOffset(SlopstrocitySpit ownerProjectile) {
        return 1.625f;
    }

    @NotNull
    public ResourceLocation getTextureLocation(SlopstrocitySpit entity) {
        return TEXTURE_LOCATION;
    }
}

