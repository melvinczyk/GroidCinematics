package com.groid.cinematics.dragon.client;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.dragon.client.model.DragonModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EndCrystalRenderer;
import net.minecraft.client.renderer.entity.EnderDragonRenderer;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import org.joml.Matrix4f;

/**
 * The Ender Dragon drawn as the bbv dragon: its model at half its own scale (bbv's 1.5 made it a 45-block wall that stuck on everything), its body, wounded (below half health) and eye textures,
 * posed by {@link DragonAnimState}. Laid out the way the game draws its own dragon (the dragon's yaw faces backwards; it pitches with
 * its climb), with the game's crystal beam and death rays kept.
 */
public final class DragonRenderer extends EntityRenderer<EnderDragon> {
    static final ResourceLocation BODY = GroidCinematics.id("textures/entity/end_dragon/body.png");
    static final ResourceLocation WOUNDED = GroidCinematics.id("textures/entity/end_dragon/awake.png");
    static final ResourceLocation EYES = GroidCinematics.id("textures/entity/end_dragon/eyes.png");
    private static final ResourceLocation EXPLODING = new ResourceLocation("textures/entity/enderdragon/dragon_exploding.png");
    private static final float SCALE = 0.75F;
    private static final float HALF_SQRT_3 = (float) (Math.sqrt(3.0D) / 2.0D);

    private final DragonModel<EnderDragon> model;

    public DragonRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        this.model = new DragonModel<>(ctx.bakeLayer(DragonModel.LAYER_LOCATION));
        this.shadowRadius = 2.5F;
    }

    @Override
    public void render(EnderDragon d, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        pose.pushPose();
        float latYaw = (float) d.getLatencyPos(7, partial)[0];
        float climb = (float) (d.getLatencyPos(5, partial)[1] - d.getLatencyPos(10, partial)[1]);
        boolean grounded = DragonAnimState.get(d.getId()).ground;
        pose.mulPose(Axis.YP.rotationDegrees(-latYaw));
        if (!grounded) pose.mulPose(Axis.XP.rotationDegrees(Mth.clamp(climb * 10.0F, -40, 40)));
        pose.scale(-1.0F, -1.0F, 1.0F);
        pose.scale(SCALE, SCALE, SCALE);
        pose.translate(0.0F, -1.501F, 0.0F);
        DragonAnimState.pose(model, d, d.tickCount + partial);
        track(d, latYaw, climb, grounded, partial);
        boolean hurt = d.hurtTime > 0;
        int overlay = OverlayTexture.pack(0.0F, hurt);
        if (d.dragonDeathTime > 0) {
            float k = d.dragonDeathTime / 200.0F;
            model.renderToBuffer(pose, buffers.getBuffer(RenderType.dragonExplosionAlpha(EXPLODING)), light, OverlayTexture.NO_OVERLAY, 1, 1, 1, k);
            model.renderToBuffer(pose, buffers.getBuffer(RenderType.entityDecal(BODY)), light, overlay, 1, 1, 1, 1);
        } else {
            model.renderToBuffer(pose, buffers.getBuffer(RenderType.entityCutout(BODY)), light, overlay, 1, 1, 1, 1);
            if (d.getHealth() < d.getMaxHealth() / 2.0F)
                model.renderToBuffer(pose, buffers.getBuffer(RenderType.entityCutout(WOUNDED)), light, overlay, 1, 1, 1, 1);
        }
        if (DragonAnimState.eyes(d)) model.renderToBuffer(pose, buffers.getBuffer(RenderType.eyes(EYES)), light, OverlayTexture.NO_OVERLAY, 1, 1, 1, 1);
        pose.popPose();
        if (d.dragonDeathTime > 0) rays(d, partial, pose, buffers);
        if (d.nearestCrystal != null) {
            pose.pushPose();
            float x = (float) (d.nearestCrystal.getX() - Mth.lerp(partial, d.xo, d.getX()));
            float y = (float) (d.nearestCrystal.getY() - Mth.lerp(partial, d.yo, d.getY()));
            float z = (float) (d.nearestCrystal.getZ() - Mth.lerp(partial, d.zo, d.getZ()));
            EnderDragonRenderer.renderCrystalBeams(x, y + EndCrystalRenderer.getY(d.nearestCrystal, partial), z, partial, d.tickCount, pose, buffers, light);
            pose.popPose();
        }
        super.render(d, yaw, partial, pose, buffers, light);
    }

    /**
     * Where the posed head really is this frame (the bones walked the way the model is drawn), kept for the camera: the bbv body is so big
     * that any guess at its head is blocks off.
     */
    private void track(EnderDragon d, float latYaw, float climb, boolean grounded, float partial) {
        PoseStack p = new PoseStack();
        p.mulPose(Axis.YP.rotationDegrees(-latYaw));
        if (!grounded) p.mulPose(Axis.XP.rotationDegrees(Mth.clamp(climb * 10.0F, -40, 40)));
        p.scale(-1.0F, -1.0F, 1.0F);
        p.scale(SCALE, SCALE, SCALE);
        p.translate(0.0F, -1.501F, 0.0F);
        model.Body2.translateAndRotate(p);
        model.Body.translateAndRotate(p);
        org.joml.Vector4f body = new org.joml.Vector4f(0, 0, 0, 1).mul(p.last().pose());
        model.Neck3.translateAndRotate(p);
        model.Neck.translateAndRotate(p);
        model.Neck2.translateAndRotate(p);
        model.Head.translateAndRotate(p);
        // the middle of the skull, a little along the head bone from its pivot
        org.joml.Vector4f head = new org.joml.Vector4f(14 / 16F, 0, 0, 1).mul(p.last().pose());
        double x = Mth.lerp(partial, d.xo, d.getX()), y = Mth.lerp(partial, d.yo, d.getY()), z = Mth.lerp(partial, d.zo, d.getZ());
        DragonAnimState.track(d.getId(), new net.minecraft.world.phys.Vec3(x + head.x, y + head.y, z + head.z),
                new net.minecraft.world.phys.Vec3(x + body.x, y + body.y, z + body.z));
        if (DragonAnimState.measure) {
            var bones = DragonAnimState.bones(d.getId());
            bones.put("head", new net.minecraft.world.phys.Vec3(x + head.x, y + head.y, z + head.z));
            measure(bones, "hand", x, y, z, latYaw, model.Body2, model.Body, model.Upperleg, model.Lowerleg, model.Hand);
            measure(bones, "hand2", x, y, z, latYaw, model.Body2, model.Body, model.Upperleg2, model.Lowerleg2, model.Hand2);
            measure(bones, "foot", x, y, z, latYaw, model.Body2, model.Frontupperleg, model.Lowerfrontleg, model.Foot2);
            measure(bones, "tail", x, y, z, latYaw, model.Body2, model.Tail, model.Tail2, model.Tail3);
            measure(bones, "wing", x, y, z, latYaw, model.Body2, model.Body, model.Wing, model.Wing2, model.Wing3);
            measure(bones, "wing2", x, y, z, latYaw, model.Body2, model.Body, model.Wing4, model.Wing5, model.Wing6);
        }
    }

    /** Dev: where the end of a chain of bones is drawn (its last pivot), grounded pose. */
    private static void measure(java.util.Map<String, net.minecraft.world.phys.Vec3> out, String name, double x, double y, double z, float latYaw,
                                net.minecraft.client.model.geom.ModelPart... chain) {
        PoseStack p = new PoseStack();
        p.mulPose(Axis.YP.rotationDegrees(-latYaw));
        p.scale(-1.0F, -1.0F, 1.0F);
        p.scale(SCALE, SCALE, SCALE);
        p.translate(0.0F, -1.501F, 0.0F);
        for (var b : chain) b.translateAndRotate(p);
        org.joml.Vector4f v = new org.joml.Vector4f(0, 0, 0, 1).mul(p.last().pose());
        out.put(name, new net.minecraft.world.phys.Vec3(x + v.x, y + v.y, z + v.z));
    }

    /** The game's death rays, from the dragon's middle. */
    private static void rays(EnderDragon d, float partial, PoseStack pose, MultiBufferSource buffers) {
        float k = (d.dragonDeathTime + partial) / 200.0F;
        float fade = Math.min(k > 0.8F ? (k - 0.8F) / 0.2F : 0.0F, 1.0F);
        RandomSource r = RandomSource.create(432L);
        VertexConsumer v = buffers.getBuffer(RenderType.lightning());
        pose.pushPose();
        pose.translate(0.0F, 2.5F, 0.0F);
        for (int i = 0; i < (k + k * k) / 2.0F * 60.0F; ++i) {
            pose.mulPose(Axis.XP.rotationDegrees(r.nextFloat() * 360.0F));
            pose.mulPose(Axis.YP.rotationDegrees(r.nextFloat() * 360.0F));
            pose.mulPose(Axis.ZP.rotationDegrees(r.nextFloat() * 360.0F));
            pose.mulPose(Axis.XP.rotationDegrees(r.nextFloat() * 360.0F));
            pose.mulPose(Axis.YP.rotationDegrees(r.nextFloat() * 360.0F));
            pose.mulPose(Axis.ZP.rotationDegrees(r.nextFloat() * 360.0F + k * 90.0F));
            float len = (r.nextFloat() * 20.0F + 5.0F + fade * 10.0F) * 0.8F;
            float w = (r.nextFloat() * 2.0F + 1.0F + fade * 2.0F) * 0.8F;
            Matrix4f m = pose.last().pose();
            int a = (int) (255.0F * (1.0F - fade));
            v.vertex(m, 0, 0, 0).color(255, 255, 255, a).endVertex();
            v.vertex(m, -HALF_SQRT_3 * w, len, -0.5F * w).color(255, 0, 255, 0).endVertex();
            v.vertex(m, HALF_SQRT_3 * w, len, -0.5F * w).color(255, 0, 255, 0).endVertex();
            v.vertex(m, 0, 0, 0).color(255, 255, 255, a).endVertex();
            v.vertex(m, HALF_SQRT_3 * w, len, -0.5F * w).color(255, 0, 255, 0).endVertex();
            v.vertex(m, 0, len, w).color(255, 0, 255, 0).endVertex();
            v.vertex(m, 0, 0, 0).color(255, 255, 255, a).endVertex();
            v.vertex(m, 0, len, w).color(255, 0, 255, 0).endVertex();
            v.vertex(m, -HALF_SQRT_3 * w, len, -0.5F * w).color(255, 0, 255, 0).endVertex();
        }
        pose.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(EnderDragon d) {
        return BODY;
    }
}
