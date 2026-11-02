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

public class WraithMaceItemModel<T extends Entity> extends EntityModel<T> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("groidcinematics", "wraith_mace"), "main");
    private final ModelPart wraithMace;
    private final ModelPart p1;
    private final ModelPart p2;

    public WraithMaceItemModel(ModelPart root) {
        this.wraithMace = root.getChild("wraithMace");
        this.p1 = this.wraithMace.getChild("p1");
        this.p2 = this.wraithMace.getChild("p2");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();
        PartDefinition wraithMace = partdefinition.addOrReplaceChild("wraithMace", CubeListBuilder.create(), PartPose.offset(0.0F, 13.0F, 0.0F));
        PartDefinition p1 = wraithMace.addOrReplaceChild("p1", CubeListBuilder.create().texOffs(5, 148).addBox(-9.0F, -57.0F, -26.0F, 18.0F, 16.0F, 41.0F, new CubeDeformation(0.0F)).texOffs(90, 148).addBox(-12.0F, -59.0F, 16.0F, 23.0F, 20.0F, 17.0F, new CubeDeformation(2.0F)), PartPose.offset(0.0F, -15.0F, 0.0F));
        PartDefinition p1_r1 = p1.addOrReplaceChild("p1_r1", CubeListBuilder.create().texOffs(7, 208).addBox(-9.0F, -5.5F, -5.5F, 18.0F, 11.0F, 11.0F, new CubeDeformation(0.1F)), PartPose.offsetAndRotation(0.0F, -48.9822F, -26.082F, 0.7854F, 0.0F, 0.0F));
        PartDefinition p2 = wraithMace.addOrReplaceChild("p2", CubeListBuilder.create().texOffs(182, 172).addBox(-2.0F, -57.0F, -2.0F, 4.0F, 62.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(80, 232).addBox(-6.0F, -56.25F, -6.0F, 12.0F, 7.0F, 12.0F, new CubeDeformation(0.0F)).texOffs(5, 237).addBox(-4.0F, 5.0F, -5.0F, 8.0F, 6.0F, 10.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));
        return LayerDefinition.create(meshdefinition, 256, 256);
    }

    public void setupAnim(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
    }

    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
        this.wraithMace.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
