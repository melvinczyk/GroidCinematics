package com.groid.cinematics.compat.vzling.wraith.client.model.item;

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

public class WraithGreatswordItemModel<T extends Entity> extends EntityModel<T> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("groidcinematics", "wraith_greatsword"), "main");
    private final ModelPart wraithMace;
    private final ModelPart p2;

    public WraithGreatswordItemModel(ModelPart root) {
        this.wraithMace = root.getChild("wraithMace");
        this.p2 = this.wraithMace.getChild("p2");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();
        PartDefinition wraithMace = partdefinition.addOrReplaceChild("wraithMace", CubeListBuilder.create(), PartPose.offset(0.0F, 13.0F, 0.0F));
        PartDefinition p2 = wraithMace.addOrReplaceChild("p2", CubeListBuilder.create().texOffs(54, 63).addBox(-2.0F, -28.0F, -2.0F, 4.0F, 43.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(54, 0).addBox(-4.0F, -37.0F, -12.0F, 8.0F, 7.0F, 24.0F, new CubeDeformation(0.0F)).texOffs(70, 83).addBox(-4.0F, 15.0F, -5.0F, 8.0F, 6.0F, 10.0F, new CubeDeformation(0.0F)).texOffs(0, 0).addBox(-2.0F, -99.0F, -11.5F, 4.0F, 62.0F, 23.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition p2_r1 = p2.addOrReplaceChild("p2_r1", CubeListBuilder.create().texOffs(54, 31).addBox(-2.0F, -11.0F, -11.0F, 4.0F, 16.0F, 16.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(0.0F, -94.8F, 0.0F, -0.7854F, 0.0F, 0.0F));
        PartDefinition p2_r2 = p2.addOrReplaceChild("p2_r2", CubeListBuilder.create().texOffs(70, 63).addBox(-4.0F, -5.0F, -5.0F, 8.0F, 10.0F, 10.0F, new CubeDeformation(0.25F)), PartPose.offsetAndRotation(0.0F, -31.0F, 0.0F, -0.7854F, 0.0F, 0.0F));
        return LayerDefinition.create(meshdefinition, 128, 128);
    }

    public void setupAnim(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
    }

    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
        this.wraithMace.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
