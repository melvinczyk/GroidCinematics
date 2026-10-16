package com.groid.cinematics.compat.mutantmonsters.host;

import com.groid.cinematics.helvar.client.HostReskins;
import com.groid.cinematics.compat.mutantmonsters.MutantCompat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import fuzs.mutantmonsters.client.init.ClientModRegistry;
import fuzs.mutantmonsters.client.model.MutantArrowModel;
import fuzs.mutantmonsters.client.model.MutantSkeletonModel;
import fuzs.mutantmonsters.client.renderer.entity.MutantSkeletonRenderer;
import fuzs.mutantmonsters.world.entity.mutant.MutantSkeleton;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.IEventBus;

/**
 * The Mutant Skeleton's own renderer and model, in the castle's soul-bleached bone (textures/entity/host/mutant_soul_skeleton*.png), with
 * what Helvar added: a <b>soul crossbow</b> (its crossbow and bolts in soul-bone, cyan string) and its own bearing, a posture the mod's
 * animations are played over: head bowed, shoulders hunched, the whole frame swaying slowly as if the souls in the ribs were moving it.
 */
public final class MutantSoulSkeletonRenderer extends MutantSkeletonRenderer {
    private static final ResourceLocation CROSSBOW = HostReskins.tex("mutant_soul_crossbow"), ARROW = HostReskins.tex("mutant_soul_arrow");

    public MutantSoulSkeletonRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        this.model = new SoulModel(ctx.bakeLayer(ClientModRegistry.MUTANT_SKELETON), ctx.bakeLayer(ClientModRegistry.MUTANT_CROSSBOW));
        layers.clear();                                    // the mod's crossbow layer: ours replaces it
        addLayer(new SoulCrossbowLayer(this, ctx.getModelSet()));
        addLayer(new HostReskins.Glow<>(this, "mutant_soul_skeleton"));
    }

    @Override
    public ResourceLocation getTextureLocation(MutantSkeleton e) {
        return HostReskins.tex("mutant_soul_skeleton");
    }

    /** The mod's model with a bearing of its own laid over every animation it plays. */
    static final class SoulModel extends MutantSkeletonModel {
        private final ModelPart root;

        SoulModel(ModelPart root, ModelPart crossbow) {
            super(root, crossbow);
            this.root = root;
        }

        private ModelPart part(String... path) {
            ModelPart p = root;
            for (String n : path) {
                if (!p.hasChild(n)) return null;
                p = p.getChild(n);
            }
            return p;
        }

        @Override
        public void setupAnim(MutantSkeleton e, float limbSwing, float limbSwingAmount, float age, float netHeadYaw, float headPitch) {
            super.setupAnim(e, limbSwing, limbSwingAmount, age, netHeadYaw, headPitch);
            float sway = (float) Math.sin(age * 0.05F), slow = (float) Math.sin(age * 0.031F + 1F);
            ModelPart base = part("base"), neck = part("base", "pelvis", "waist", "middle1", "middle2", "middle3", "neck");
            ModelPart sh1 = part("base", "pelvis", "waist", "middle1", "middle2", "middle3", "shoulder1"), sh2 = part("base", "pelvis", "waist", "middle1", "middle2", "middle3", "shoulder2");
            boolean still = !e.isAnimationPlaying();
            if (base != null) base.yRot += sway * 0.06F * (still ? 1F : 0.3F);
            if (neck != null) neck.xRot += 0.2F + slow * 0.04F;                  // the head bowed under what it carries
            if (sh1 != null) sh1.zRot += 0.12F + slow * 0.03F;                   // shoulders hunched and hanging
            if (sh2 != null) sh2.zRot -= 0.12F + slow * 0.03F;
        }
    }

    /** The mod's crossbow layer (it is private to the mod), drawing our soul crossbow and bolts. */
    static final class SoulCrossbowLayer extends RenderLayer<MutantSkeleton, MutantSkeletonModel> {
        private final MutantArrowModel arrow;

        SoulCrossbowLayer(RenderLayerParent<MutantSkeleton, MutantSkeletonModel> parent, EntityModelSet set) {
            super(parent);
            this.arrow = new MutantArrowModel(set.bakeLayer(ClientModRegistry.MUTANT_ARROW));
        }

        @Override
        public void render(PoseStack ps, MultiBufferSource buf, int light, MutantSkeleton e, float limbSwing, float limbSwingAmount, float partial, float age,
                           float netHeadYaw, float headPitch) {
            boolean left = e.isLeftHanded();
            MutantSkeletonModel m = getParentModel();
            ps.pushPose();
            m.translateHand(left, ps);
            if (left) ps.scale(-1F, 1F, -1F);
            m.getCrossbow().renderToBuffer(ps, buf.getBuffer(m.getCrossbow().renderType(CROSSBOW)), light, OverlayTexture.NO_OVERLAY, 1F, 1F, 1F, 1F);
            ps.popPose();
            if (e.getAnimation() == MutantSkeleton.SHOOT_ANIMATION && e.getAnimationTick() > 10 && e.getAnimationTick() < 26
                    || e.getAnimation() == MutantSkeleton.MULTI_SHOT_ANIMATION && e.getAnimationTick() > 16 && e.getAnimationTick() < 24) {
                ps.pushPose();
                m.translateHand(left, ps);
                ps.translate(left ? 0.2 : -0.2, 0.4, -1.8);
                ps.mulPose(Axis.XP.rotationDegrees(90F));
                ps.scale(1.2F, 1.2F, 1.2F);
                VertexConsumer vc = buf.getBuffer(arrow.renderType(ARROW));
                arrow.renderToBuffer(ps, vc, light, OverlayTexture.NO_OVERLAY, 1F, 1F, 1F, 1F);
                ps.popPose();
            }
        }
    }

    @SuppressWarnings("unchecked")
    public static void register(IEventBus modBus) {
        modBus.addListener((EntityRenderersEvent.RegisterRenderers e) -> e.registerEntityRenderer(
                (net.minecraft.world.entity.EntityType<MutantSkeleton>) (Object) MutantCompat.SOUL_SKELETON.get(), MutantSoulSkeletonRenderer::new));
    }
}
