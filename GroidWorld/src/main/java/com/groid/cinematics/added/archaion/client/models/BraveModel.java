package com.groid.cinematics.added.archaion.client.models;

import com.groid.cinematics.added.archaion.Archaion;
import com.groid.cinematics.added.archaion.client.animations.BraveAnimations;
import com.groid.cinematics.added.archaion.client.models.ACHierarchicalModel;
import com.groid.cinematics.added.archaion.entities.Brave;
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
import net.minecraft.util.Mth;

public class BraveModel
extends ACHierarchicalModel<Brave> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Archaion.prefix("brave"), "main");
    public static final ModelLayerLocation CHARGED_LAYER_LOCATION = new ModelLayerLocation(Archaion.prefix("chargedbrave"), "main");
    private final ModelPart base;
    private final ModelPart head;
    private final ModelPart rods;
    private final ModelPart rod2;
    private final ModelPart rod1;
    private final ModelPart rodgroup;
    private final ModelPart rod3;
    private final ModelPart rod4;
    private final ModelPart ring;

    public BraveModel(ModelPart root) {
        super(root);
        this.base = root.getChild("base");
        this.head = this.base.getChild("head");
        this.rods = this.base.getChild("rods");
        this.rod2 = this.rods.getChild("rod2");
        this.rod1 = this.rods.getChild("rod1");
        this.rodgroup = this.rods.getChild("rodgroup");
        this.rod3 = this.rodgroup.getChild("rod3");
        this.rod4 = this.rodgroup.getChild("rod4");
        this.ring = this.base.getChild("ring");
    }

    public static LayerDefinition createBodyLayer(CubeDeformation deform) {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();
        PartDefinition base = partdefinition.addOrReplaceChild("base", CubeListBuilder.create(), PartPose.offset((float)0.0f, (float)4.0f, (float)0.0f));
        PartDefinition head = base.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 30).addBox(-6.0f, -26.0f, -6.0f, 12.0f, 26.0f, 12.0f, deform), PartPose.offset((float)0.0f, (float)18.0f, (float)0.0f));
        PartDefinition rods = base.addOrReplaceChild("rods", CubeListBuilder.create(), PartPose.offset((float)0.0f, (float)12.0f, (float)0.0f));
        PartDefinition rod2 = rods.addOrReplaceChild("rod2", CubeListBuilder.create().texOffs(48, 30).addBox(-2.6f, -5.0f, -2.6f, 5.0f, 10.0f, 5.0f, deform), PartPose.offset((float)0.0f, (float)-1.0f, (float)14.6f));
        PartDefinition rod1 = rods.addOrReplaceChild("rod1", CubeListBuilder.create().texOffs(48, 30).addBox(-2.6f, -5.0f, -2.4f, 5.0f, 10.0f, 5.0f, deform), PartPose.offset((float)0.0f, (float)-1.0f, (float)-14.6f));
        PartDefinition rodgroup = rods.addOrReplaceChild("rodgroup", CubeListBuilder.create(), PartPose.offsetAndRotation((float)0.0f, (float)-1.0f, (float)-0.4f, (float)0.0f, (float)-1.5708f, (float)0.0f));
        PartDefinition rod3 = rodgroup.addOrReplaceChild("rod3", CubeListBuilder.create().texOffs(48, 30).addBox(-2.6f, -5.0f, -2.6f, 5.0f, 10.0f, 5.0f, deform), PartPose.offset((float)0.0f, (float)0.0f, (float)15.0f));
        PartDefinition rod4 = rodgroup.addOrReplaceChild("rod4", CubeListBuilder.create().texOffs(48, 30).addBox(-2.6f, -5.0f, -2.4f, 5.0f, 10.0f, 5.0f, deform), PartPose.offset((float)0.0f, (float)0.0f, (float)-14.2f));
        PartDefinition ring = base.addOrReplaceChild("ring", CubeListBuilder.create().texOffs(1, 0).addBox(-15.0f, 0.0f, -15.0f, 30.0f, 0.0f, 30.0f, new CubeDeformation(0.0f)), PartPose.offset((float)0.0f, (float)3.0f, (float)0.0f));
        return LayerDefinition.create((MeshDefinition)meshdefinition, (int)128, (int)128);
    }

    public void setupAnim(Brave entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.parts().forEach(ModelPart::resetPose);
        this.ring.yRot = ageInTicks * 0.2f;
        this.ring.zRot = Mth.sin((float)(ageInTicks * 0.2f)) * 15.0f * ((float)Math.PI / 180);
        this.rods.yRot = -ageInTicks * 0.2f;
        this.rod1.y = -3.0f + Mth.sin((float)(ageInTicks * 0.1f)) * 3.0f;
        this.rod2.y = -3.0f + Mth.sin((float)((ageInTicks + 20.0f) * 0.1f)) * 3.0f;
        this.rod3.y = -3.0f + Mth.sin((float)((ageInTicks + 40.0f) * 0.1f)) * 3.0f;
        this.rod4.y = -3.0f + Mth.sin((float)((ageInTicks + 80.0f) * 0.1f)) * 3.0f;
        this.animateScaled(BraveAnimations.IDLE_HEAD, ageInTicks, 1.0f, 1.0f);
        this.animateManager(entity, ageInTicks);
    }

    @Override
    public ModelPart root() {
        return this.base;
    }

    public List<ModelPart> parts() {
        return new ObjectArrayList<ModelPart>(new ModelPart[]{this.base, this.head, this.rods, this.rod2, this.rodgroup, this.rod1, this.rod3, this.rod4});
    }
}

