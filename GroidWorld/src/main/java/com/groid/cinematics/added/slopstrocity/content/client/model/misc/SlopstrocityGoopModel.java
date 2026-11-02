package com.groid.cinematics.added.slopstrocity.content.client.model.misc;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.groid.cinematics.added.slopstrocity.SlopstrocityMod;
import com.groid.cinematics.added.slopstrocity.content.client.model.base.WrappedHierarchicalModel;
import com.groid.cinematics.added.slopstrocity.content.entity.misc.SlopstrocityGoop;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.RenderType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class SlopstrocityGoopModel
extends WrappedHierarchicalModel<SlopstrocityGoop> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(SlopstrocityMod.prefix("slopstrocity_goop"), "main");
    private final ModelPart root;
    private final ModelPart splat;

    public SlopstrocityGoopModel(ModelPart root) {
        super(RenderType::entityTranslucent);
        this.root = root.getChild("root");
        this.splat = this.root.getChild("splat");
    }

    @Override
    public void setupAnim(SlopstrocityGoop pEntity, float pLimbSwing, float pLimbSwingAmount, float pAgeInTicks, float pNetHeadYaw, float pHeadPitch) {
        super.setupAnim(pEntity, pLimbSwing, pLimbSwingAmount, pAgeInTicks, pNetHeadYaw, pHeadPitch);
    }

    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {   // GROID: 1.20.1's float colour
        this.root.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
    }

    @Override
    @Nullable
    public ModelPart head() {
        return null;
    }

    @NotNull
    public ModelPart root() {
        return this.root;
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshDefinition = new MeshDefinition();
        PartDefinition rootPartDefinition = meshDefinition.getRoot();
        PartDefinition root = rootPartDefinition.addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offset((float)0.0f, (float)24.0f, (float)0.0f));
        PartDefinition splat = root.addOrReplaceChild("splat", CubeListBuilder.create().texOffs(0, 0).addBox(-40.0f, -0.5f, -40.0f, 80.0f, 1.0f, 80.0f, new CubeDeformation(0.0f)), PartPose.offset((float)0.0f, (float)0.0f, (float)0.0f));
        return LayerDefinition.create((MeshDefinition)meshDefinition, (int)512, (int)512);
    }
}

