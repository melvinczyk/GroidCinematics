package com.groid.cinematics.compat.mutantmonsters.host;

import com.groid.cinematics.helvar.client.HostReskins;
import com.groid.cinematics.compat.mutantmonsters.MutantCompat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import fuzs.mutantmonsters.client.init.ClientModRegistry;
import fuzs.mutantmonsters.client.model.MutantZombieModel;
import fuzs.mutantmonsters.client.renderer.entity.MutantZombieRenderer;
import fuzs.mutantmonsters.world.entity.mutant.MutantZombie;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.IEventBus;

/**
 * The Mutant Zombie's own renderer and model, in the soul sea's colours (textures/entity/host/mutant_soul_zombie*.png), with what Helvar
 * gave it: a <b>grave-maul</b> (a stone slab on a wooden shaft, a rune of soul-light across it) in its right fist, and a bearing of its own
 * that the mod's animations play over (head hung low, arms dragging, a slow heave in the chest).
 */
public final class MutantSoulRenderer extends MutantZombieRenderer {
    public MutantSoulRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        this.model = new SoulModel(ctx.bakeLayer(ClientModRegistry.MUTANT_ZOMBIE));
        addLayer(new HostReskins.Glow<>(this, "mutant_soul_zombie"));
        addLayer(new MaulLayer(this));
    }

    @Override
    public ResourceLocation getTextureLocation(MutantZombie e) {
        return HostReskins.tex("mutant_soul_zombie");
    }

    static final class SoulModel extends MutantZombieModel {
        private final ModelPart root;

        SoulModel(ModelPart root) {
            super(root);
            this.root = root;
        }

        ModelPart part(String... path) {
            ModelPart p = root;
            for (String n : path) {
                if (!p.hasChild(n)) return null;
                p = p.getChild(n);
            }
            return p;
        }

        @Override
        public void setupAnim(MutantZombie e, float limbSwing, float limbSwingAmount, float age, float netHeadYaw, float headPitch) {
            super.setupAnim(e, limbSwing, limbSwingAmount, age, netHeadYaw, headPitch);
            boolean still = !e.isAnimationPlaying();
            float heave = (float) Math.sin(age * 0.07F), k = still ? 1F : 0.35F;
            ModelPart chest = part("pelvis", "waist", "chest"), head = part("pelvis", "waist", "chest", "head");
            ModelPart a1 = part("pelvis", "waist", "chest", "arm1"), a2 = part("pelvis", "waist", "chest", "arm2");
            if (chest != null) chest.xRot += (0.05F + heave * 0.03F) * k;      // the slow heave of what it is full of
            if (head != null) head.xRot += 0.22F * k;                          // head hung low
            if (a1 != null) a1.zRot -= 0.08F * k;                              // arms hanging heavy and wide
            if (a2 != null) a2.zRot += 0.08F * k;
        }
    }

    /** The grave-maul in the right fist. */
    static final class MaulLayer extends RenderLayer<MutantZombie, MutantZombieModel> {
        private static final ResourceLocation TEX = HostReskins.tex("mutant_soul_maul"), GLOW = HostReskins.tex("mutant_soul_maul_glow");
        private final ModelPart maul = layer().bakeRoot().getChild("maul");

        MaulLayer(RenderLayerParent<MutantZombie, MutantZombieModel> parent) {
            super(parent);
        }

        private static LayerDefinition layer() {
            MeshDefinition mesh = new MeshDefinition();
            var root = mesh.getRoot().addOrReplaceChild("maul", CubeListBuilder.create().texOffs(0, 0).addBox(-1F, -4F, -1F, 2F, 26F, 2F)
                    .texOffs(10, 0).addBox(-6F, 20F, -4F, 12F, 8F, 8F)
                    .texOffs(10, 18).addBox(-8F, 22F, -1F, 2F, 2F, 4F).texOffs(10, 18).addBox(6F, 22F, -1F, 2F, 2F, 4F), PartPose.ZERO);
            return LayerDefinition.create(mesh, 64, 64);
        }

        @Override
        public void render(PoseStack ps, MultiBufferSource buf, int light, MutantZombie e, float limbSwing, float limbSwingAmount, float partial, float age,
                           float netHeadYaw, float headPitch) {
            if (!(getParentModel() instanceof SoulModel m) || e.isInvisible()) return;
            ps.pushPose();
            for (int i = 1; i <= PATH.length; i++) {
                ModelPart p = m.part(java.util.Arrays.copyOf(PATH, i));
                if (p != null) p.translateAndRotate(ps);
            }
            ps.translate(0F, 0.8F, -0.05F);
            ps.mulPose(Axis.XP.rotationDegrees(-70F));
            ps.scale(0.8F, 0.8F, 0.8F);
            maul.render(ps, buf.getBuffer(RenderType.entityCutoutNoCull(TEX)), light, OverlayTexture.NO_OVERLAY);
            maul.render(ps, buf.getBuffer(RenderType.eyes(GLOW)), 0xF000F0, OverlayTexture.NO_OVERLAY);
            ps.popPose();
        }

        private static final String[] PATH = {"pelvis", "waist", "chest", "arm1", "fore_arm1"};
    }

    @SuppressWarnings("unchecked")
    public static void register(IEventBus modBus) {
        modBus.addListener((EntityRenderersEvent.RegisterRenderers e) -> e.registerEntityRenderer(
                (net.minecraft.world.entity.EntityType<MutantZombie>) (Object) MutantCompat.SOUL_MUTANT.get(), MutantSoulRenderer::new));
    }
}
