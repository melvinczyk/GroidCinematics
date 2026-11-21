/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  com.mojang.blaze3d.vertex.VertexConsumer
 *  net.minecraft.client.model.EntityModel
 *  net.minecraft.client.model.geom.ModelLayerLocation
 *  net.minecraft.client.model.geom.ModelPart
 *  net.minecraft.client.model.geom.PartPose
 *  net.minecraft.client.model.geom.builders.CubeDeformation
 *  net.minecraft.client.model.geom.builders.CubeListBuilder
 *  net.minecraft.client.model.geom.builders.LayerDefinition
 *  net.minecraft.client.model.geom.builders.MeshDefinition
 *  net.minecraft.client.model.geom.builders.PartDefinition
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.world.entity.Entity
 */
package com.groid.cinematics.added.mechmonstrosity.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;

public class ModelSDHDF<T extends Entity>
extends EntityModel<T> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(new ResourceLocation("groidcinematics", "mech_model_sdhdf"), "main");
    public final ModelPart bone;

    public ModelSDHDF(ModelPart root) {
        this.bone = root.getChild("bone");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();
        PartDefinition bone = partdefinition.addOrReplaceChild("bone", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5f, -9.7983f, -1.5f, 3.0f, 11.0f, 3.0f, new CubeDeformation(0.0f)).texOffs(0, 0).addBox(-1.5f, 1.2017f, -1.5f, 3.0f, 5.0f, 3.0f, new CubeDeformation(0.0f)).texOffs(12, 0).addBox(-1.0f, 7.2017f, -1.0f, 2.0f, 7.0f, 2.0f, new CubeDeformation(0.0f)).texOffs(12, 39).addBox(-0.625f, -12.7983f, -0.625f, 1.25f, 1.0f, 1.25f, new CubeDeformation(0.0f)), PartPose.offset((float)0.0f, (float)-30.2017f, (float)0.0f));
        PartDefinition cube_r1 = bone.addOrReplaceChild("cube_r1", CubeListBuilder.create().texOffs(6, 30).mirror().addBox(-0.5f, 0.4194f, -1.7598f, 1.0f, 3.0f, 2.0f, new CubeDeformation(0.0f)).mirror(false), PartPose.offsetAndRotation((float)0.0f, (float)0.8318f, (float)0.0f, (float)1.1778f, (float)-0.0403f, (float)0.0167f));
        PartDefinition cube_r2 = bone.addOrReplaceChild("cube_r2", CubeListBuilder.create().texOffs(12, 14).mirror().addBox(-0.5f, -1.535f, 0.382f, 1.0f, 4.0f, 2.0f, new CubeDeformation(0.0f)).mirror(false), PartPose.offsetAndRotation((float)0.0f, (float)0.8318f, (float)0.0f, (float)0.4796f, (float)-0.0403f, (float)0.0167f));
        PartDefinition cube_r3 = bone.addOrReplaceChild("cube_r3", CubeListBuilder.create().texOffs(12, 14).addBox(-0.5f, -1.535f, 0.382f, 1.0f, 4.0f, 2.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)0.0f, (float)0.8318f, (float)0.0f, (float)-2.662f, (float)-0.0403f, (float)-3.1249f));
        PartDefinition cube_r4 = bone.addOrReplaceChild("cube_r4", CubeListBuilder.create().texOffs(6, 30).addBox(-0.5f, 0.4194f, -1.7598f, 1.0f, 3.0f, 2.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)0.0f, (float)0.8318f, (float)0.0f, (float)-1.9638f, (float)-0.0403f, (float)-3.1249f));
        PartDefinition cube_r5 = bone.addOrReplaceChild("cube_r5", CubeListBuilder.create().texOffs(12, 14).mirror().addBox(-0.5f, -1.535f, 0.382f, 1.0f, 4.0f, 2.0f, new CubeDeformation(0.0f)).mirror(false), PartPose.offsetAndRotation((float)0.0f, (float)0.8318f, (float)0.0f, (float)0.8727f, (float)1.5272f, (float)0.3927f));
        PartDefinition cube_r6 = bone.addOrReplaceChild("cube_r6", CubeListBuilder.create().texOffs(6, 30).mirror().addBox(-0.5f, 0.4194f, -1.7598f, 1.0f, 3.0f, 2.0f, new CubeDeformation(0.0f)).mirror(false), PartPose.offsetAndRotation((float)0.0f, (float)0.8318f, (float)0.0f, (float)1.5708f, (float)1.5272f, (float)0.3927f));
        PartDefinition cube_r7 = bone.addOrReplaceChild("cube_r7", CubeListBuilder.create().texOffs(6, 30).addBox(-0.5f, 0.4194f, -1.7598f, 1.0f, 3.0f, 2.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)0.0f, (float)0.8318f, (float)0.0f, (float)1.5708f, (float)-1.5272f, (float)-0.3927f));
        PartDefinition cube_r8 = bone.addOrReplaceChild("cube_r8", CubeListBuilder.create().texOffs(12, 14).addBox(-0.5f, -1.535f, 0.382f, 1.0f, 4.0f, 2.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)0.0f, (float)0.8318f, (float)0.0f, (float)0.8727f, (float)-1.5272f, (float)-0.3927f));
        PartDefinition cube_r9 = bone.addOrReplaceChild("cube_r9", CubeListBuilder.create().texOffs(4, 35).addBox(-0.548f, -0.3632f, -1.3186f, 1.0f, 3.0f, 1.25f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)0.0f, (float)13.7269f, (float)0.0f, (float)1.5708f, (float)-1.5272f, (float)-2.4435f));
        PartDefinition cube_r10 = bone.addOrReplaceChild("cube_r10", CubeListBuilder.create().texOffs(0, 39).addBox(-0.548f, -0.7111f, -1.858f, 1.0f, 3.0f, 1.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)0.0f, (float)13.7269f, (float)0.0f, (float)1.789f, (float)-1.5272f, (float)-2.4435f));
        PartDefinition cube_r11 = bone.addOrReplaceChild("cube_r11", CubeListBuilder.create().texOffs(0, 35).addBox(-0.548f, -0.3632f, 0.0686f, 1.0f, 3.0f, 1.25f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)0.0f, (float)13.7269f, (float)0.0f, (float)1.5708f, (float)-1.5272f, (float)-0.6981f));
        PartDefinition cube_r12 = bone.addOrReplaceChild("cube_r12", CubeListBuilder.create().texOffs(16, 35).addBox(-0.548f, -0.7111f, 0.858f, 1.0f, 3.0f, 1.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)0.0f, (float)13.7269f, (float)0.0f, (float)1.3526f, (float)-1.5272f, (float)-0.6981f));
        PartDefinition cube_r13 = bone.addOrReplaceChild("cube_r13", CubeListBuilder.create().texOffs(22, 38).addBox(-0.548f, -0.3632f, -1.3186f, 1.0f, 3.0f, 1.25f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)0.0f, (float)13.7269f, (float)0.0f, (float)-0.8722f, (float)-0.0334f, (float)-0.0281f));
        PartDefinition cube_r14 = bone.addOrReplaceChild("cube_r14", CubeListBuilder.create().texOffs(4, 39).addBox(-0.548f, -0.7111f, -1.858f, 1.0f, 3.0f, 1.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)0.0f, (float)13.7269f, (float)0.0f, (float)-0.654f, (float)-0.0334f, (float)-0.0281f));
        PartDefinition cube_r15 = bone.addOrReplaceChild("cube_r15", CubeListBuilder.create().texOffs(8, 35).addBox(-0.548f, -0.3632f, 0.0686f, 1.0f, 3.0f, 1.25f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)0.0f, (float)13.7269f, (float)0.0f, (float)0.8722f, (float)0.0334f, (float)-0.0281f));
        PartDefinition cube_r16 = bone.addOrReplaceChild("cube_r16", CubeListBuilder.create().texOffs(8, 39).addBox(-0.548f, -0.7111f, 0.858f, 1.0f, 3.0f, 1.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)0.0f, (float)13.7269f, (float)0.0f, (float)0.654f, (float)0.0334f, (float)-0.0281f));
        PartDefinition cube_r17 = bone.addOrReplaceChild("cube_r17", CubeListBuilder.create().texOffs(18, 20).addBox(-1.2311f, -1.6289f, -1.0f, 1.0f, 3.0f, 2.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)0.0f, (float)-10.3969f, (float)0.0f, (float)3.1416f, (float)0.0f, (float)0.1745f));
        PartDefinition cube_r18 = bone.addOrReplaceChild("cube_r18", CubeListBuilder.create().texOffs(12, 20).addBox(0.2311f, -1.6289f, -1.0f, 1.0f, 3.0f, 2.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)0.0f, (float)-10.3969f, (float)0.0f, (float)-1.5708f, (float)-1.3963f, (float)-1.5708f));
        PartDefinition cube_r19 = bone.addOrReplaceChild("cube_r19", CubeListBuilder.create().texOffs(6, 20).addBox(0.2311f, -1.6289f, -1.0f, 1.0f, 3.0f, 2.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)0.0f, (float)-10.3969f, (float)0.0f, (float)3.1416f, (float)0.0f, (float)-0.1745f));
        PartDefinition cube_r20 = bone.addOrReplaceChild("cube_r20", CubeListBuilder.create().texOffs(0, 20).addBox(-1.2311f, -1.6289f, -1.0f, 1.0f, 3.0f, 2.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)0.0f, (float)-10.3969f, (float)0.0f, (float)1.5708f, (float)-1.3963f, (float)1.5708f));
        PartDefinition cube_r21 = bone.addOrReplaceChild("cube_r21", CubeListBuilder.create().texOffs(6, 25).addBox(0.2311f, -1.6289f, -1.0f, 1.0f, 3.0f, 2.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)0.0f, (float)7.6031f, (float)0.0f, (float)1.5708f, (float)1.3963f, (float)1.5708f));
        PartDefinition cube_r22 = bone.addOrReplaceChild("cube_r22", CubeListBuilder.create().texOffs(0, 25).addBox(-1.2311f, -1.6289f, -1.0f, 1.0f, 3.0f, 2.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)0.0f, (float)7.6031f, (float)0.0f, (float)-1.5708f, (float)1.3963f, (float)-1.5708f));
        PartDefinition cube_r23 = bone.addOrReplaceChild("cube_r23", CubeListBuilder.create().texOffs(12, 25).addBox(-0.5f, -1.5f, -1.0f, 1.0f, 3.0f, 2.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)-0.7423f, (float)7.6031f, (float)0.0f, (float)0.0f, (float)0.0f, (float)-0.1745f));
        PartDefinition cube_r24 = bone.addOrReplaceChild("cube_r24", CubeListBuilder.create().texOffs(18, 25).addBox(-0.5f, -1.5f, -1.0f, 1.0f, 3.0f, 2.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)0.7423f, (float)7.6031f, (float)0.0f, (float)0.0f, (float)0.0f, (float)0.1745f));
        return LayerDefinition.create((MeshDefinition)meshdefinition, (int)48, (int)48);
    }

    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
    }

    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
        this.bone.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
    }
}

