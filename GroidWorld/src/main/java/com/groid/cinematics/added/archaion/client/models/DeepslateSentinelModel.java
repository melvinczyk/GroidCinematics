package com.groid.cinematics.added.archaion.client.models;

import com.groid.cinematics.added.archaion.Archaion;
import com.groid.cinematics.added.archaion.client.animations.DeepslateSentinelAnimations;
import com.groid.cinematics.added.archaion.client.models.ACHierarchicalModel;
import com.groid.cinematics.added.archaion.entities.DeepslateSentinel;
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

public class DeepslateSentinelModel
extends ACHierarchicalModel<DeepslateSentinel> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Archaion.prefix("deepslatesentinelmodel"), "main");
    private final ModelPart base;
    private final ModelPart head;
    private final ModelPart lower_beak;
    private final ModelPart body;
    private final ModelPart front_left_leg;
    private final ModelPart front_right_leg;
    private final ModelPart back_left_leg;
    private final ModelPart back_right_leg;

    public DeepslateSentinelModel(ModelPart root) {
        super(root);
        this.base = root.getChild("base");
        this.head = this.base.getChild("head");
        this.lower_beak = this.base.getChild("lower_beak");
        this.body = this.base.getChild("body");
        this.front_left_leg = this.base.getChild("front_left_leg");
        this.front_right_leg = this.base.getChild("front_right_leg");
        this.back_left_leg = this.base.getChild("back_left_leg");
        this.back_right_leg = this.base.getChild("back_right_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();
        PartDefinition base = partdefinition.addOrReplaceChild("base", CubeListBuilder.create(), PartPose.offset((float)0.0f, (float)0.0f, (float)0.0f));
        PartDefinition head = base.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 82).addBox(-20.1f, -26.1f, -4.3f, 40.0f, 39.0f, 4.0f, new CubeDeformation(0.5f)).texOffs(88, 92).addBox(-6.4f, -1.4f, -9.0f, 13.0f, 22.0f, 7.0f, new CubeDeformation(0.0f)).texOffs(88, 82).addBox(-16.4f, -11.9f, -8.0f, 33.0f, 6.0f, 4.0f, new CubeDeformation(0.0f)), PartPose.offset((float)0.0f, (float)1.0f, (float)-23.4f));
        PartDefinition lower_beak = base.addOrReplaceChild("lower_beak", CubeListBuilder.create(), PartPose.offset((float)0.0f, (float)12.0f, (float)-38.4f));
        PartDefinition body = base.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-16.1f, -17.1f, -24.1f, 32.0f, 34.0f, 48.0f, new CubeDeformation(0.5f)), PartPose.offset((float)0.0f, (float)1.2f, (float)0.0f));
        PartDefinition front_left_leg = base.addOrReplaceChild("front_left_leg", CubeListBuilder.create().texOffs(88, 121).addBox(-3.8f, -1.2f, -4.8f, 8.0f, 12.0f, 10.0f, new CubeDeformation(0.0f)), PartPose.offset((float)9.0f, (float)13.2f, (float)-18.0f));
        PartDefinition front_right_leg = base.addOrReplaceChild("front_right_leg", CubeListBuilder.create().texOffs(88, 121).addBox(-3.8f, -1.2f, -4.8f, 8.0f, 12.0f, 10.0f, new CubeDeformation(0.0f)), PartPose.offset((float)-9.0f, (float)13.2f, (float)-18.0f));
        PartDefinition back_left_leg = base.addOrReplaceChild("back_left_leg", CubeListBuilder.create().texOffs(88, 121).addBox(-3.8f, -1.2f, -4.8f, 8.0f, 12.0f, 10.0f, new CubeDeformation(0.0f)), PartPose.offset((float)9.0f, (float)13.2f, (float)18.0f));
        PartDefinition back_right_leg = base.addOrReplaceChild("back_right_leg", CubeListBuilder.create().texOffs(88, 121).addBox(-3.8f, -1.2f, -4.8f, 8.0f, 12.0f, 10.0f, new CubeDeformation(0.0f)), PartPose.offset((float)-9.0f, (float)13.2f, (float)18.0f));
        return LayerDefinition.create((MeshDefinition)meshdefinition, (int)256, (int)256);
    }

    public void setupAnim(DeepslateSentinel entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.parts().forEach(ModelPart::resetPose);
        this.animateManager(entity, ageInTicks);
        this.animateWalk(DeepslateSentinelAnimations.WALK, limbSwing, limbSwingAmount, 3.0f, 2.0f);
    }

    @Override
    public ModelPart root() {
        return this.base;
    }

    public List<ModelPart> parts() {
        return new ObjectArrayList<ModelPart>(new ModelPart[]{this.base, this.head, this.lower_beak, this.body, this.front_left_leg, this.front_right_leg, this.back_left_leg, this.back_right_leg});
    }
}

