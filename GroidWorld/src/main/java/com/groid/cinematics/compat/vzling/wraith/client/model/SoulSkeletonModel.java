package com.groid.cinematics.compat.vzling.wraith.client.model;

import com.groid.cinematics.compat.vzling.wraith.client.animation.SoulSkeletonAnimation;
import com.groid.cinematics.compat.vzling.wraith.client.renderer.SkeletonArmorLayer;
import com.groid.cinematics.compat.vzling.wraith.entity.SoulSkeletonEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.ArmedModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;
import vzling.lib.client.model.entity.AnimatableEntityModel;

@OnlyIn(Dist.CLIENT)
public class SoulSkeletonModel<T extends SoulSkeletonEntity> extends AnimatableEntityModel<T> implements ArmedModel {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("groidcinematics", "soul_skeleton"), "main");
    public static final ModelLayerLocation LAYER_LOCATION_O = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("groidcinematics", "soul_skeleton"), "outer");
    public static final ModelLayerLocation LAYER_LOCATION_I = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("groidcinematics", "soul_skeleton"), "inner");
    private final ModelPart root;
    private final ModelPart entity;
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart right_arm;
    private final ModelPart right_item;
    private final ModelPart slash_end;
    private final ModelPart left_arm;
    private final ModelPart left_item;
    private final ModelPart right_leg;
    private final ModelPart left_leg;

    public SoulSkeletonModel(ModelPart root) {
        this.root = root.getChild("root");
        this.entity = this.root.getChild("entity");
        this.body = this.entity.getChild("body");
        this.head = this.body.getChild("head");
        this.right_arm = this.body.getChild("right_arm");
        this.right_item = this.right_arm.getChild("right_item");
        this.slash_end = this.right_item.getChild("slash_end");
        this.left_arm = this.body.getChild("left_arm");
        this.left_item = this.left_arm.getChild("left_item");
        this.right_leg = this.entity.getChild("right_leg");
        this.left_leg = this.entity.getChild("left_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();
        PartDefinition root = partdefinition.addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition entity = root.addOrReplaceChild("entity", CubeListBuilder.create(), PartPose.offset(0.0F, 12.0F, 0.0F));
        PartDefinition body = entity.addOrReplaceChild("body", CubeListBuilder.create().texOffs(16, 16).addBox(-4.0F, -12.0F, -2.0F, 8.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.1745F, 0.0F, 0.0F));
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(32, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.5F)), PartPose.offsetAndRotation(0.0F, -12.0F, 0.0F, 0.2618F, 0.0F, -0.2618F));
        PartDefinition right_arm = body.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(40, 16).addBox(-1.0F, -2.0F, -1.0F, 2.0F, 12.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-5.0F, -10.0F, 0.0F, -0.303F, 0.0393F, 0.1249F));
        PartDefinition right_item = right_arm.addOrReplaceChild("right_item", CubeListBuilder.create(), PartPose.offset(1.0F, 8.0F, 0.0F));
        PartDefinition slash_end = right_item.addOrReplaceChild("slash_end", CubeListBuilder.create(), PartPose.offset(0.0F, 1.0F, -12.0F));
        PartDefinition left_arm = body.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(40, 16).mirror().addBox(-1.0F, -2.0F, -1.0F, 2.0F, 12.0F, 2.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(5.0F, -10.0F, 0.0F, -0.1304F, -0.0114F, -0.0865F));
        PartDefinition left_item = left_arm.addOrReplaceChild("left_item", CubeListBuilder.create(), PartPose.offset(-1.0F, 8.0F, 0.0F));
        PartDefinition right_leg = entity.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(0, 16).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 12.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(-2.0F, 0.0F, 0.0F));
        PartDefinition left_leg = entity.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(0, 16).mirror().addBox(-1.0F, 0.0F, -1.0F, 2.0F, 12.0F, 2.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(2.0F, 0.0F, 0.0F));
        return LayerDefinition.create(meshdefinition, 64, 32);
    }

    public ModelPart root() {
        return this.root;
    }

    public ModelPart getHead() {
        return this.head;
    }

    public void setupWalkAnimation(T entity, float limbSwing, float limbSwingAmount) {
        this.animateWalk(SoulSkeletonAnimation.WALK, limbSwing, limbSwingAmount, 1.5F, 2.0F);
    }

    public void setupAnim(@NotNull T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        this.animate(entity.IDLE.getState(), SoulSkeletonAnimation.IDLE, ageInTicks);
        this.animate(entity.SPIKE.getState(), SoulSkeletonAnimation.SPIKE, ageInTicks);
        this.animate(entity.SLASH.getState(), SoulSkeletonAnimation.SLASH, ageInTicks);
        this.animate(entity.SHOOT.getState(), SoulSkeletonAnimation.SHOOT, ageInTicks);
        this.animate(entity.SPAWN.getState(), SoulSkeletonAnimation.SPAWN, ageInTicks);
    }

    public void translateToHand(@NotNull HumanoidArm arm, @NotNull PoseStack stack) {
        this.root.translateAndRotate(stack);
        this.entity.translateAndRotate(stack);
        this.body.translateAndRotate(stack);
        ModelPart armPart = arm == HumanoidArm.LEFT ? this.left_arm : this.right_arm;
        armPart.translateAndRotate(stack);
        ModelPart itemPart = arm == HumanoidArm.LEFT ? this.left_item : this.right_item;
        itemPart.translateAndRotate(stack);
        stack.translate(0.0D, -0.5D, 0.0D);
    }

    public void translateArmor(SkeletonArmorLayer.ArmorModelPart part, PoseStack stack, boolean innerModel) {
        this.root.translateAndRotate(stack);
        this.entity.translateAndRotate(stack);
        switch (part) {
            case HEAD:
                this.body.translateAndRotate(stack);
                this.head.translateAndRotate(stack);
                break;
            case BODY:
                this.body.translateAndRotate(stack);
                stack.translate(0.0D, -0.75D, 0.0D);
                break;
            case LEFT_ARM:
                this.body.translateAndRotate(stack);
                this.left_arm.translateAndRotate(stack);
                stack.translate(0.0D, -0.125D, 0.0D);
                stack.translate(-0.275D, 0.0D, 0.0D);
                break;
            case RIGHT_ARM:
                this.body.translateAndRotate(stack);
                this.right_arm.translateAndRotate(stack);
                stack.translate(0.0D, -0.125D, 0.0D);
                stack.translate(0.275D, 0.0D, 0.0D);
                break;
            case LEFT_LEG:
                this.left_leg.translateAndRotate(stack);
                stack.translate(0.0D, -0.75D, 0.0D);
                stack.translate(-0.125D, 0.0D, 0.0D);
                break;
            case RIGHT_LEG:
                this.right_leg.translateAndRotate(stack);
                stack.translate(0.0D, -0.75D, 0.0D);
                stack.translate(0.125D, 0.0D, 0.0D);
        }

    }
}
