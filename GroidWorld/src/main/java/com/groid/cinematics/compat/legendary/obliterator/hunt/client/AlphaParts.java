package com.groid.cinematics.compat.legendary.obliterator.hunt.client;

import com.groid.cinematics.GroidCinematics;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.IEventBus;

/**
 * The Annihilation Alpha's added hardware (lens housings over its eyes, a brow visor, cheek plates and vents, jaw clamps, rear fins, a neck collar): cubes
 * in the Pursuer's own texture sheet ({@code tools/host_mobs/hunt_alpha.py} paints the swatches they use), built as two bone-less sets.
 * {@link #face} hangs under the Pursuer's {@code face} bone and {@link #collar} under its neck's {@code cube_r1}; the {@link AlphaRenderer} draws each
 * after applying that real bone's own (animated) transform, so every part rides the head, the jaw and the laser pose exactly as the head does.
 * The cubes' definitions are from Blockbench ({@code AlphaPartsGenerated}, below).
 */
public final class AlphaParts {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(GroidCinematics.id("annihilation_alpha_parts"), "main");

    private AlphaParts() {}

    public static void register(IEventBus modBus) {
        modBus.addListener((EntityRenderersEvent.RegisterLayerDefinitions e) -> e.registerLayerDefinition(LAYER, AlphaParts::definition));
    }

    private static LayerDefinition definition() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        face(root.addOrReplaceChild("face", CubeListBuilder.create(), PartPose.ZERO));
        collar(root.addOrReplaceChild("collar", CubeListBuilder.create(), PartPose.ZERO));
        return LayerDefinition.create(mesh, 256, 256);
    }

    /** The two sets of a baked layer. */
    public record Set(ModelPart face, ModelPart collar) {
        public static Set of(ModelPart root) {
            return new Set(root.getChild("face"), root.getChild("collar"));
        }
    }

    // ---------------------------------------------------------------- generated (tools/alpha_addons: Blockbench's own export of the C2 parts)

    private static void face(PartDefinition parent) {
    PartDefinition apCLenses = parent.addOrReplaceChild("apCLenses", CubeListBuilder.create().texOffs(50, 184).addBox(-1.5842F, -6.25F, -20.9571F, 3.0F, 6.9F, 3.3F).texOffs(0, 184).addBox(-0.7842F, -7.35F, -20.4571F, 1.4F, 1.4F, 4.9F), PartPose.offset(0.0F, 0.0F, 0.0F));
    PartDefinition apCheekBracketR = apCLenses.addOrReplaceChild("apCheekBracketR", CubeListBuilder.create().texOffs(0, 184).addBox(-1.9F, -1.9F, -1.9F, 3.8F, 3.8F, 3.8F), PartPose.offsetAndRotation(-10.6842F, -0.45F, -9.0571F, 0.0F, -0.7854F, 0.0F));
    PartDefinition apFlankFinR1 = apCLenses.addOrReplaceChild("apFlankFinR1", CubeListBuilder.create().texOffs(50, 184).addBox(-0.75F, -1.7F, 0.0F, 1.5F, 3.4F, 5.6F), PartPose.offsetAndRotation(-5.3842F, -4.95F, -3.7571F, 0.4506F, -0.6327F, 0.0F));
    PartDefinition apFlankFinR2 = apCLenses.addOrReplaceChild("apFlankFinR2", CubeListBuilder.create().texOffs(0, 184).addBox(-0.55F, -1.1F, 0.0F, 1.1F, 2.2F, 4.5F), PartPose.offsetAndRotation(-8.0458F, -7.1277F, -0.1276F, 0.5689F, -0.6202F, 0.0F));
    PartDefinition apCheekBracketL = apCLenses.addOrReplaceChild("apCheekBracketL", CubeListBuilder.create().texOffs(0, 184).addBox(-1.9F, -1.9F, -1.9F, 3.8F, 3.8F, 3.8F), PartPose.offsetAndRotation(10.5158F, -0.45F, -9.0571F, 0.0F, -0.7854F, 0.0F));
    PartDefinition apFlankFinL1 = apCLenses.addOrReplaceChild("apFlankFinL1", CubeListBuilder.create().texOffs(50, 184).addBox(-0.75F, -1.7F, 0.0F, 1.5F, 3.4F, 5.6F), PartPose.offsetAndRotation(5.2158F, -4.95F, -3.7571F, 0.4506F, 0.6327F, 0.0F));
    PartDefinition apFlankFinL2 = apCLenses.addOrReplaceChild("apFlankFinL2", CubeListBuilder.create().texOffs(0, 184).addBox(-0.55F, -1.1F, 0.0F, 1.1F, 2.2F, 4.5F), PartPose.offsetAndRotation(7.8774F, -7.1277F, -0.1276F, 0.5689F, 0.6202F, 0.0F));
    PartDefinition apRearFin1 = apCLenses.addOrReplaceChild("apRearFin1", CubeListBuilder.create().texOffs(0, 184).addBox(-0.8F, -1.8F, 0.0F, 1.6F, 3.6F, 6.1F), PartPose.offsetAndRotation(-0.0842F, -5.15F, -4.0571F, 0.4101F, 0.0F, 0.0F));
    PartDefinition apRearFin2 = apCLenses.addOrReplaceChild("apRearFin2", CubeListBuilder.create().texOffs(50, 184).addBox(-0.6F, -1.2F, 0.0F, 1.2F, 2.4F, 4.5F), PartPose.offsetAndRotation(-0.0842F, -7.343F, 0.9868F, 0.6435F, 0.0F, 0.0F));
    PartDefinition apCLensR = apCLenses.addOrReplaceChild("apCLensR", CubeListBuilder.create().texOffs(0, 184).addBox(-6.2F, -3.7F, -3.4F, 12.4F, 1.2F, 3.8F).texOffs(50, 184).addBox(-5.6F, -3.7F, -3.5F, 11.2F, 1.8F, 1.0F).texOffs(50, 184).addBox(-5.8F, 2.5F, -2.3F, 11.6F, 0.8F, 2.7F).texOffs(0, 184).addBox(5.3F, -3.7F, -2.2F, 0.9F, 6.9F, 2.6F).texOffs(0, 184).addBox(-6.2F, -3.7F, -2.2F, 0.9F, 6.9F, 2.6F).texOffs(50, 184).addBox(-7.5F, -4.9F, -2.2F, 15.0F, 1.2F, 2.6F).texOffs(0, 184).addBox(3.0F, 3.2F, -2.4F, 2.2F, 1.6F, 2.8F).texOffs(0, 184).addBox(-5.2F, 3.2F, -2.4F, 2.2F, 1.6F, 2.8F), PartPose.offsetAndRotation(-5.3842F, -1.25F, -14.3571F, 0.0F, 0.7854F, 0.0F));
    PartDefinition apCLensL = apCLenses.addOrReplaceChild("apCLensL", CubeListBuilder.create().texOffs(0, 184).addBox(-6.2F, -3.7F, -3.4F, 12.4F, 1.2F, 3.8F).texOffs(50, 184).addBox(-5.6F, -3.7F, -3.5F, 11.2F, 1.8F, 1.0F).texOffs(50, 184).addBox(-5.8F, 2.5F, -2.3F, 11.6F, 0.8F, 2.7F).texOffs(0, 184).addBox(5.3F, -3.7F, -2.2F, 0.9F, 6.9F, 2.6F).texOffs(0, 184).addBox(-6.2F, -3.7F, -2.2F, 0.9F, 6.9F, 2.6F).texOffs(50, 184).addBox(-7.5F, -4.9F, -2.2F, 15.0F, 1.2F, 2.6F).texOffs(0, 184).addBox(3.0F, 3.2F, -2.4F, 2.2F, 1.6F, 2.8F).texOffs(0, 184).addBox(-5.2F, 3.2F, -2.4F, 2.2F, 1.6F, 2.8F), PartPose.offsetAndRotation(5.2158F, -1.25F, -14.3571F, 0.0F, -0.7854F, 0.0F));
    PartDefinition apCBackR = apCLenses.addOrReplaceChild("apCBackR", CubeListBuilder.create().texOffs(0, 184).addBox(-6.0F, -3.2F, -1.4F, 12.0F, 6.2F, 1.8F).texOffs(50, 184).addBox(2.4F, -2.4F, -2.2F, 1.2F, 4.6F, 0.8F).texOffs(50, 184).addBox(-0.6F, -2.4F, -2.2F, 1.2F, 4.6F, 0.8F).texOffs(50, 184).addBox(-3.6F, -2.4F, -2.2F, 1.2F, 4.6F, 0.8F).texOffs(0, 184).addBox(-2.0F, 3.0F, -2.4F, 4.0F, 1.8F, 2.8F), PartPose.offsetAndRotation(-5.3842F, -1.25F, -3.7571F, 0.0F, 2.3562F, 0.0F));
    PartDefinition apCBackL = apCLenses.addOrReplaceChild("apCBackL", CubeListBuilder.create().texOffs(0, 184).addBox(-6.0F, -3.2F, -1.4F, 12.0F, 6.2F, 1.8F).texOffs(50, 184).addBox(2.4F, -2.4F, -2.2F, 1.2F, 4.6F, 0.8F).texOffs(50, 184).addBox(-0.6F, -2.4F, -2.2F, 1.2F, 4.6F, 0.8F).texOffs(50, 184).addBox(-3.6F, -2.4F, -2.2F, 1.2F, 4.6F, 0.8F).texOffs(0, 184).addBox(-2.0F, 3.0F, -2.4F, 4.0F, 1.8F, 2.8F), PartPose.offsetAndRotation(5.2158F, -1.25F, -3.7571F, 0.0F, -2.3562F, 0.0F));
    }

    private static void collar(PartDefinition parent) {
    PartDefinition apCNeck = parent.addOrReplaceChild("apCNeck", CubeListBuilder.create().texOffs(50, 184).addBox(-3.7F, -1.0F, -4.2F, 8.4F, 2.0F, 1.4F).texOffs(50, 184).addBox(-3.7F, -1.0F, 2.8F, 8.4F, 2.0F, 1.4F).texOffs(50, 184).addBox(3.3F, -1.0F, -2.8F, 1.4F, 2.0F, 5.6F).texOffs(50, 184).addBox(-3.7F, -1.0F, -2.8F, 1.4F, 2.0F, 5.6F).texOffs(0, 184).addBox(-3.2F, -4.0F, -3.7F, 7.4F, 1.6F, 1.4F).texOffs(0, 184).addBox(-3.2F, -4.0F, 2.3F, 7.4F, 1.6F, 1.4F).texOffs(0, 184).addBox(2.8F, -4.0F, -2.3F, 1.4F, 1.6F, 4.6F).texOffs(0, 184).addBox(-3.2F, -4.0F, -2.3F, 1.4F, 1.6F, 4.6F), PartPose.offset(0.0F, 0.0F, 0.0F));
    }
}
