package com.groid.cinematics.added.archaion.client.models;

import com.groid.cinematics.added.archaion.Archaion;
import com.groid.cinematics.added.archaion.client.animations.GrimorayAnimations;
import com.groid.cinematics.added.archaion.client.models.ACHierarchicalModel;
import com.groid.cinematics.added.archaion.entities.Grimoray;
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

public class GrimorayModel
extends ACHierarchicalModel<Grimoray> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Archaion.prefix("grimoraymodel"), "main");
    private final ModelPart base;
    private final ModelPart arml;
    private final ModelPart thin;
    private final ModelPart armr;
    private final ModelPart thin2;

    public GrimorayModel(ModelPart root) {
        super(root);
        this.base = root.getChild("base");
        this.arml = this.base.getChild("arml");
        this.thin = this.arml.getChild("thin");
        this.armr = this.base.getChild("armr");
        this.thin2 = this.armr.getChild("thin2");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();
        PartDefinition base = partdefinition.addOrReplaceChild("base", CubeListBuilder.create().texOffs(10, 28).addBox(-1.0f, -6.0f, 0.0f, 2.0f, 13.0f, 1.0f, new CubeDeformation(0.0f)), PartPose.offset((float)0.0f, (float)17.0f, (float)0.0f));
        PartDefinition arml = base.addOrReplaceChild("arml", CubeListBuilder.create().texOffs(0, 0).addBox(0.0f, -7.0f, -0.4f, 9.0f, 13.0f, 1.0f, new CubeDeformation(0.0f)).texOffs(20, 24).addBox(9.6f, -7.0f, -2.4f, 0.0f, 13.0f, 5.0f, new CubeDeformation(0.0f)), PartPose.offset((float)1.0f, (float)1.0f, (float)0.4f));
        PartDefinition thin = arml.addOrReplaceChild("thin", CubeListBuilder.create().texOffs(20, 0).addBox(0.0f, -6.5f, 0.2f, 9.0f, 12.0f, 0.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)-1.0f, (float)0.0f, (float)-0.6f, (float)0.0f, (float)0.0873f, (float)0.0f));
        PartDefinition armr = base.addOrReplaceChild("armr", CubeListBuilder.create().texOffs(0, 14).addBox(-9.0f, -7.0f, -0.4f, 9.0f, 13.0f, 1.0f, new CubeDeformation(0.0f)).texOffs(0, 28).addBox(-9.6f, -7.0f, -2.4f, 0.0f, 13.0f, 5.0f, new CubeDeformation(0.0f)), PartPose.offset((float)-1.0f, (float)1.0f, (float)0.4f));
        PartDefinition thin2 = armr.addOrReplaceChild("thin2", CubeListBuilder.create().texOffs(20, 12).addBox(-9.0f, -6.5f, 0.2f, 9.0f, 12.0f, 0.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)1.0f, (float)0.0f, (float)-0.6f, (float)0.0f, (float)-0.0873f, (float)0.0f));
        return LayerDefinition.create((MeshDefinition)meshdefinition, (int)64, (int)64);
    }

    public void setupAnim(Grimoray entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.parts().forEach(ModelPart::resetPose);
        this.animateScaled(GrimorayAnimations.IDLE, ageInTicks, 1.0f, 1.0f);
        this.animateManager(entity, ageInTicks);
    }

    @Override
    public ModelPart root() {
        return this.base;
    }

    public List<ModelPart> parts() {
        return new ObjectArrayList<ModelPart>(new ModelPart[]{this.base, this.arml, this.thin, this.armr, this.thin2});
    }
}

