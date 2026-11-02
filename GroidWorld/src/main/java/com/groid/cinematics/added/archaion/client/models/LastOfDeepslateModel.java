package com.groid.cinematics.added.archaion.client.models;

import com.groid.cinematics.added.archaion.Archaion;
import com.groid.cinematics.added.archaion.client.animations.LastOfDeepslateAnimations;
import com.groid.cinematics.added.archaion.client.models.ACHierarchicalModel;
import com.groid.cinematics.added.archaion.entities.LastOfDeepslate;
import com.groid.cinematics.added.archaion.entities.ai.SleepingState;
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

public class LastOfDeepslateModel
extends ACHierarchicalModel<LastOfDeepslate> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Archaion.prefix("lastofdeepslatemodel"), "main");
    public static final ModelLayerLocation CHARGED_LAYER_LOCATION = new ModelLayerLocation(Archaion.prefix("chargedlastofdeepslate"), "main");
    private final ModelPart root;
    private final ModelPart bod;
    private final ModelPart upperbod;
    private final ModelPart centeredbod;
    private final ModelPart core;
    private final ModelPart armr;
    private final ModelPart palmr;
    private final ModelPart arml;
    private final ModelPart palml;
    private final ModelPart legr;
    private final ModelPart legl;

    public LastOfDeepslateModel(ModelPart root) {
        super(root);
        this.root = root.getChild("root");
        this.bod = this.root.getChild("bod");
        this.upperbod = this.bod.getChild("upperbod");
        this.centeredbod = this.upperbod.getChild("centeredbod");
        this.core = this.centeredbod.getChild("core");
        this.armr = this.centeredbod.getChild("armr");
        this.palmr = this.armr.getChild("palmr");
        this.arml = this.centeredbod.getChild("arml");
        this.palml = this.arml.getChild("palml");
        this.legr = this.root.getChild("legr");
        this.legl = this.root.getChild("legl");
    }

    public static LayerDefinition createBodyLayer(CubeDeformation deform) {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();
        PartDefinition root = partdefinition.addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offset((float)3.0f, (float)-33.75f, (float)-2.4167f));
        PartDefinition bod = root.addOrReplaceChild("bod", CubeListBuilder.create().texOffs(290, 200).addBox(-19.0f, -14.0f, -10.0f, 38.0f, 15.0f, 20.0f, deform), PartPose.offset((float)-3.0f, (float)31.75f, (float)2.4167f));
        PartDefinition upperbod = bod.addOrReplaceChild("upperbod", CubeListBuilder.create(), PartPose.offset((float)0.0f, (float)-13.0f, (float)0.0f));
        PartDefinition centeredbod = upperbod.addOrReplaceChild("centeredbod", CubeListBuilder.create().texOffs(130, 0).addBox(-32.0f, -34.0f, -32.0f, 16.0f, 64.0f, 64.0f, deform).texOffs(130, 128).addBox(16.0f, -34.0f, -32.0f, 16.0f, 64.0f, 64.0f, deform).texOffs(290, 0).addBox(-16.0f, 14.0f, -32.0f, 32.0f, 16.0f, 42.0f, deform).texOffs(0, 256).addBox(-16.0f, -34.0f, -32.0f, 32.0f, 16.0f, 64.0f, deform).texOffs(0, 161).addBox(-16.0f, -18.0f, 1.0f, 32.0f, 48.0f, 31.0f, deform).texOffs(292, 335).addBox(-16.0f, -46.0f, -30.0f, 32.0f, 12.0f, 16.0f, deform), PartPose.offset((float)0.0f, (float)-30.0f, (float)0.0f));
        PartDefinition core = centeredbod.addOrReplaceChild("core", CubeListBuilder.create().texOffs(290, 58).addBox(-22.0f, -20.0f, -14.0f, 44.0f, 43.0f, 22.0f, deform), PartPose.offset((float)0.0f, (float)-3.0f, (float)-22.0f));
        PartDefinition armr = centeredbod.addOrReplaceChild("armr", CubeListBuilder.create().texOffs(192, 256).addBox(-24.0f, -20.0f, -14.0f, 22.0f, 102.0f, 28.0f, deform).texOffs(290, 123).addBox(-37.0f, -4.0f, -14.0f, 13.0f, 49.0f, 28.0f, deform), PartPose.offset((float)-38.0f, (float)-26.0f, (float)0.0f));
        PartDefinition palmr = armr.addOrReplaceChild("palmr", CubeListBuilder.create(), PartPose.offset((float)-14.0f, (float)73.0f, (float)0.0f));
        PartDefinition arml = centeredbod.addOrReplaceChild("arml", CubeListBuilder.create().texOffs(0, 0).addBox(2.0f, -34.0f, -16.0f, 33.0f, 129.0f, 32.0f, deform), PartPose.offset((float)38.0f, (float)-26.0f, (float)0.0f));
        PartDefinition palml = arml.addOrReplaceChild("palml", CubeListBuilder.create(), PartPose.offset((float)19.0f, (float)83.0f, (float)0.0f));
        PartDefinition legr = root.addOrReplaceChild("legr", CubeListBuilder.create().texOffs(292, 235).addBox(-17.0f, -2.0f, -12.0f, 22.0f, 28.0f, 22.0f, deform), PartPose.offset((float)-20.0f, (float)31.75f, (float)2.4167f));
        PartDefinition legl = root.addOrReplaceChild("legl", CubeListBuilder.create().texOffs(292, 235).addBox(-6.0f, -2.0f, -11.0f, 22.0f, 28.0f, 22.0f, deform), PartPose.offset((float)15.0f, (float)31.75f, (float)2.4167f));
        return LayerDefinition.create((MeshDefinition)meshdefinition, (int)512, (int)512);
    }

    public void setupAnim(LastOfDeepslate entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.parts().forEach(ModelPart::resetPose);
        if (entity.getSleepingState() == SleepingState.SLEEPING) {
            this.animateScaled(LastOfDeepslateAnimations.SLEEPING, ageInTicks, 1.0f, 1.0f);
        } else if (entity.getSleepingState() == SleepingState.AWAKE) {
            this.animateScaled(LastOfDeepslateAnimations.IDLE_UPPER, ageInTicks, 1.0f, 1.0f);
        }
        this.animateWalk(LastOfDeepslateAnimations.WALK_UPPER, limbSwing, limbSwingAmount, 2.0f, 2.5f);
        this.animateWalk(LastOfDeepslateAnimations.WALK_LOWER, limbSwing, limbSwingAmount, 2.0f, 2.5f);
        this.animateManager(entity, ageInTicks);
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    public List<ModelPart> parts() {
        return new ObjectArrayList<ModelPart>(new ModelPart[]{this.root, this.bod, this.upperbod, this.centeredbod, this.core, this.armr, this.palmr, this.arml, this.palml, this.legr, this.legl});
    }
}

