package com.groid.cinematics.added.archaion.client.models;

import com.groid.cinematics.added.archaion.Archaion;
import com.groid.cinematics.added.archaion.client.animations.HaunterAnimations;
import com.groid.cinematics.added.archaion.client.models.ACHierarchicalModel;
import com.groid.cinematics.added.archaion.entities.Haunter;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.List;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

public class HaunterModel
extends ACHierarchicalModel<Haunter> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Archaion.prefix("hauntermodel"), "main");
    public static final ModelLayerLocation CHARGED_LAYER_LOCATION = new ModelLayerLocation(Archaion.prefix("hauntermodel"), "charged");
    private final ModelPart mob;
    private final ModelPart head;
    private final ModelPart horn2;
    private final ModelPart horn;
    private final ModelPart left_leg;
    private final ModelPart right_leg;

    public HaunterModel(ModelPart root) {
        super(root);
        this.mob = root.getChild("mob");
        this.head = this.mob.getChild("head");
        this.horn2 = this.head.getChild("horn2");
        this.horn = this.head.getChild("horn");
        this.left_leg = this.mob.getChild("left_leg");
        this.right_leg = this.mob.getChild("right_leg");
    }

    public static LayerDefinition createBodyLayer() {
        return HaunterModel.createBodyLayer(CubeDeformation.NONE);
    }

    public static LayerDefinition createBodyLayer(CubeDeformation deformation) {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();
        PartDefinition mob = partdefinition.addOrReplaceChild("mob", CubeListBuilder.create(), PartPose.offset((float)0.0f, (float)24.0f, (float)0.0f));
        PartDefinition head = mob.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-5.0f, -29.0f, -4.0f, 10.0f, 29.0f, 8.0f, deformation), PartPose.offset((float)0.0f, (float)-12.0f, (float)0.0f));
        PartDefinition horn2 = head.addOrReplaceChild("horn2", CubeListBuilder.create().texOffs(36, 15).addBox(-15.0f, -6.0f, 0.0f, 15.0f, 15.0f, 0.0f, deformation), PartPose.offset((float)-5.0f, (float)-27.0f, (float)0.0f));
        PartDefinition horn = head.addOrReplaceChild("horn", CubeListBuilder.create().texOffs(36, 0).addBox(0.0f, -6.0f, 0.0f, 15.0f, 15.0f, 0.0f, deformation), PartPose.offset((float)5.0f, (float)-27.0f, (float)0.0f));
        PartDefinition left_leg = mob.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(36, 30).addBox(-1.0f, 0.0f, -1.1f, 2.0f, 12.0f, 2.0f, deformation), PartPose.offset((float)3.0f, (float)-12.0f, (float)0.1f));
        PartDefinition right_leg = mob.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(0, 37).addBox(-1.0f, 0.0f, -1.1f, 2.0f, 12.0f, 2.0f, deformation), PartPose.offset((float)-3.0f, (float)-12.0f, (float)0.1f));
        return LayerDefinition.create((MeshDefinition)meshdefinition, (int)128, (int)128);
    }

    public void setupAnim(Haunter entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.parts().forEach(ModelPart::resetPose);
        this.animateScaled(HaunterAnimations.IDLE, ageInTicks, 1.0f, 1.0f);
        this.animateWalk(HaunterAnimations.WALK, limbSwing, limbSwingAmount, 3.0f, 100.0f);
        this.animateManager(entity, ageInTicks);
    }

    @Override
    public ModelPart root() {
        return this.mob;
    }

    public List<ModelPart> parts() {
        return new ObjectArrayList<ModelPart>(new ModelPart[]{this.mob, this.head, this.horn2, this.horn, this.left_leg, this.right_leg});
    }
}

