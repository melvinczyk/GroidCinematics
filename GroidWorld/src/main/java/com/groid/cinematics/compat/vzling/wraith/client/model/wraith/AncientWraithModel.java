package com.groid.cinematics.compat.vzling.wraith.client.model.wraith;

import com.groid.cinematics.compat.vzling.wraith.client.animation.wraith.AncientWraithAnimation;
import com.groid.cinematics.compat.vzling.wraith.client.animation.wraith.AncientWraithLegacyAnimation;
import com.groid.cinematics.compat.vzling.wraith.client.animation.wraith.AncientWraithSkillsAnimation;
import com.groid.cinematics.compat.vzling.wraith.config.AnkaMobsConfig;
import com.groid.cinematics.compat.vzling.wraith.entity.boss.AncientWraithEntity;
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
public class AncientWraithModel<T extends AncientWraithEntity> extends AnimatableEntityModel<T> implements ArmedModel {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("groidcinematics", "ancient_wraith"), "main");
    private final ModelPart root;
    private final ModelPart entity;
    private final ModelPart body;
    private final ModelPart heart;
    private final ModelPart head;
    private final ModelPart bone;
    private final ModelPart bone2;
    private final ModelPart arms;
    private final ModelPart right_arm;
    private final ModelPart right_arm2;
    private final ModelPart right_hand;
    private final ModelPart right_item;
    private final ModelPart slash_start;
    private final ModelPart slash_end;
    private final ModelPart left_arm;
    private final ModelPart left_arm2;
    private final ModelPart left_hand;
    private final ModelPart left_item;

    public AncientWraithModel(ModelPart root) {
        this.root = root.getChild("root");
        this.entity = this.root.getChild("entity");
        this.body = this.entity.getChild("body");
        this.heart = this.body.getChild("heart");
        this.head = this.body.getChild("head");
        this.bone = this.head.getChild("bone");
        this.bone2 = this.head.getChild("bone2");
        this.arms = this.entity.getChild("arms");
        this.right_arm = this.arms.getChild("right_arm");
        this.right_arm2 = this.right_arm.getChild("right_arm2");
        this.right_hand = this.right_arm2.getChild("right_hand");
        this.right_item = this.right_hand.getChild("right_item");
        this.slash_start = this.right_item.getChild("slash_start");
        this.slash_end = this.right_item.getChild("slash_end");
        this.left_arm = this.arms.getChild("left_arm");
        this.left_arm2 = this.left_arm.getChild("left_arm2");
        this.left_hand = this.left_arm2.getChild("left_hand");
        this.left_item = this.left_hand.getChild("left_item");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();
        PartDefinition root = partdefinition.addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offset(0.0F, -5.0F, -1.5F));
        PartDefinition entity = root.addOrReplaceChild("entity", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition body = entity.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 32).addBox(-8.0F, 6.0F, -2.0F, 16.0F, 7.0F, 10.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition body_r1 = body.addOrReplaceChild("body_r1", CubeListBuilder.create().texOffs(0, 0).addBox(-11.0F, -8.0F, -7.5F, 22.0F, 16.0F, 16.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 1.0F, 0.2618F, 0.0F, 0.0F));
        PartDefinition cube_r1 = body.addOrReplaceChild("cube_r1", CubeListBuilder.create().texOffs(64, 93).addBox(-2.5F, 0.0F, -5.5F, 5.0F, 9.0F, 11.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-6.5F, 6.0F, 3.0F, 0.0F, 0.0F, 0.2182F));
        PartDefinition cube_r2 = body.addOrReplaceChild("cube_r2", CubeListBuilder.create().texOffs(0, 93).mirror().addBox(-2.5F, 0.0F, -5.5F, 5.0F, 9.0F, 11.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(6.5F, 6.0F, 3.0F, 0.0F, 0.0F, -0.2182F));
        PartDefinition heart = body.addOrReplaceChild("heart", CubeListBuilder.create(), PartPose.offset(0.0F, 11.0F, 3.0F));
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(96, 93).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(32, 97).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.5F)), PartPose.offset(0.0F, -8.0F, -0.5F));
        PartDefinition bone = head.addOrReplaceChild("bone", CubeListBuilder.create().texOffs(98, 75).addBox(-1.5F, -1.5F, -11.0F, 3.0F, 3.0F, 11.0F, new CubeDeformation(0.0F)).texOffs(66, 32).addBox(-1.1F, -9.5F, -11.0F, 2.0F, 8.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-3.5F, -5.5F, -2.0F, -0.6981F, 0.829F, 0.0F));
        PartDefinition bone2 = head.addOrReplaceChild("bone2", CubeListBuilder.create().texOffs(106, 0).addBox(-1.5F, -1.5F, -11.0F, 3.0F, 3.0F, 11.0F, new CubeDeformation(0.0F)).texOffs(90, 59).addBox(-0.9F, -9.5F, -11.0F, 2.0F, 8.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(3.5F, -5.5F, -2.0F, -0.6981F, -0.829F, 0.0F));
        PartDefinition arms = entity.addOrReplaceChild("arms", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition right_arm = arms.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(0, 74).addBox(-3.5F, -5.0F, -4.5F, 8.0F, 10.0F, 9.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-18.5F, -4.0F, 1.0F, 0.1787F, 0.2148F, 0.1257F));
        PartDefinition arm_r1 = right_arm.addOrReplaceChild("arm_r1", CubeListBuilder.create().texOffs(52, 32).addBox(-12.9015F, -7.2467F, 0.0F, 7.0F, 14.0F, 0.0F, new CubeDeformation(0.0F)).texOffs(0, 49).addBox(-5.9015F, -7.2467F, -5.5F, 8.0F, 14.0F, 11.0F, new CubeDeformation(0.25F)), PartPose.offsetAndRotation(1.191F, -4.134F, 0.0F, 0.0F, 0.0F, 0.48F));
        PartDefinition right_arm2 = right_arm.addOrReplaceChild("right_arm2", CubeListBuilder.create().texOffs(98, 59).addBox(-3.0F, 0.0F, -3.0F, 6.0F, 9.0F, 7.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.5F, 7.0F, -0.5F, -0.3054F, 0.0F, 0.0F));
        PartDefinition arm_r2 = right_arm2.addOrReplaceChild("arm_r2", CubeListBuilder.create().texOffs(110, 14).addBox(-13.6955F, -9.5307F, -0.1F, 6.0F, 14.0F, 0.0F, new CubeDeformation(0.0F)).texOffs(34, 74).addBox(-7.6955F, -9.5307F, -4.5F, 6.0F, 14.0F, 9.0F, new CubeDeformation(0.25F)), PartPose.offsetAndRotation(1.0F, 5.0F, 0.5F, 0.0F, 0.0F, -0.2618F));
        PartDefinition right_hand = right_arm2.addOrReplaceChild("right_hand", CubeListBuilder.create(), PartPose.offset(2.0F, 13.0F, -0.5F));
        PartDefinition hand_r1 = right_hand.addOrReplaceChild("hand_r1", CubeListBuilder.create().texOffs(76, 23).addBox(-4.0F, -5.0F, -5.0F, 8.0F, 9.0F, 9.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.1467F, -0.2448F, -0.5655F));
        PartDefinition right_item = right_hand.addOrReplaceChild("right_item", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition slash_start = right_item.addOrReplaceChild("slash_start", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, -24.0F));
        PartDefinition slash_end = right_item.addOrReplaceChild("slash_end", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, -58.0F));
        PartDefinition left_arm = arms.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(64, 74).mirror().addBox(-3.5F, -5.0F, -4.5F, 8.0F, 10.0F, 9.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(17.5F, -4.0F, 1.0F, 0.1787F, -0.2148F, -0.1694F));
        PartDefinition arm_r3 = left_arm.addOrReplaceChild("arm_r3", CubeListBuilder.create().texOffs(38, 49).addBox(-5.9015F, -7.2467F, -5.5F, 8.0F, 14.0F, 11.0F, new CubeDeformation(0.25F)).texOffs(76, 59).addBox(-12.9015F, -7.2467F, 0.0F, 7.0F, 14.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.191F, -4.134F, 0.0F, 3.1416F, 0.0F, 2.5744F));
        PartDefinition left_arm2 = left_arm.addOrReplaceChild("left_arm2", CubeListBuilder.create().texOffs(96, 109).addBox(-3.0F, 0.0F, -3.0F, 6.0F, 9.0F, 7.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.5F, 7.0F, -0.5F, -0.3054F, 0.0F, 0.0F));
        PartDefinition arm_r4 = left_arm2.addOrReplaceChild("arm_r4", CubeListBuilder.create().texOffs(76, 0).addBox(-7.6955F, -9.5307F, -4.5F, 6.0F, 14.0F, 9.0F, new CubeDeformation(0.25F)).texOffs(110, 28).addBox(-13.6955F, -9.5307F, -0.1F, 6.0F, 14.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-1.0F, 5.0F, 0.5F, -3.1416F, 0.0F, -2.9234F));
        PartDefinition left_hand = left_arm2.addOrReplaceChild("left_hand", CubeListBuilder.create(), PartPose.offset(-2.0F, 13.0F, -0.5F));
        PartDefinition hand_r2 = left_hand.addOrReplaceChild("hand_r2", CubeListBuilder.create().texOffs(76, 41).mirror().addBox(-4.0F, -5.0F, -5.0F, 8.0F, 9.0F, 9.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.1467F, 0.2448F, 0.5655F));
        PartDefinition left_item = left_hand.addOrReplaceChild("left_item", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
        return LayerDefinition.create(meshdefinition, 256, 256);
    }

    public void setupAnim(@NotNull T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        this.animate(entity.IDLE.getState(), AncientWraithAnimation.IDLE, ageInTicks);
        this.animate(entity.PHASE.getState(), AncientWraithAnimation.PHASE2, ageInTicks);
        this.animate(entity.DEAD.getState(), AncientWraithAnimation.DEAD, ageInTicks);
        this.animate(entity.HEART_IDLE.getState(), AncientWraithAnimation.HEART_IDLE, ageInTicks);
        this.animate(entity.HOLD_MACE.getState(), AncientWraithAnimation.HOLD_MACE, ageInTicks);
        this.animate(entity.BLOCK.getState(), AncientWraithAnimation.BLOCK, ageInTicks);
        this.animate(entity.BACK.getState(), AncientWraithAnimation.BACK, ageInTicks);
        this.animate(entity.TAKE.getState(), AncientWraithAnimation.TAKE, ageInTicks);
        if (AnkaMobsConfig.LEGACY_MODEL.get()) {
            this.animate(entity.P2HOLD_MACE.getState(), AncientWraithLegacyAnimation.HOLD_MACE_PHASE2, ageInTicks);
            this.animate(entity.P2TAKE.getState(), AncientWraithLegacyAnimation.P2TAKE, ageInTicks);
            this.animate(entity.P2BACK.getState(), AncientWraithLegacyAnimation.P2BACK, ageInTicks);
        } else {
            this.animate(entity.P2HOLD_MACE.getState(), AncientWraithAnimation.HOLD_MACE_PHASE2, ageInTicks);
            this.animate(entity.P2TAKE.getState(), AncientWraithAnimation.P2TAKE, ageInTicks);
            this.animate(entity.P2BACK.getState(), AncientWraithAnimation.P2BACK, ageInTicks);
        }

        this.animate(entity.SMASH.getState(), AncientWraithSkillsAnimation.SMASH, ageInTicks);
        this.animate(entity.SUMMON.getState(), AncientWraithSkillsAnimation.SUMMON, ageInTicks);
        this.animate(entity.DOUBLE_ATTACK.getState(), AncientWraithSkillsAnimation.DOUBLE_ATTACK, ageInTicks);
        this.animate(entity.SWING.getState(), AncientWraithSkillsAnimation.SWING, ageInTicks);
        this.animate(entity.SPIN.getState(), AncientWraithSkillsAnimation.SPIN, ageInTicks);
        this.animate(entity.GROUNDSHAKE.getState(), AncientWraithSkillsAnimation.GROUNDSHAKE, ageInTicks);
        this.animate(entity.ROAR.getState(), AncientWraithSkillsAnimation.ROAR, ageInTicks);
        this.animate(entity.JUMP_GROUNDSHAKE.getState(), AncientWraithSkillsAnimation.JUMP_GROUNDSHAKE, ageInTicks);
        this.animate(entity.JUMP_SMASH.getState(), AncientWraithSkillsAnimation.JUMP_SMASH, ageInTicks);
    }

    public ModelPart root() {
        return this.root;
    }

    public ModelPart getHead() {
        return this.head;
    }

    public void setupWalkAnimation(T entity, float limbSwing, float limbSwingAmount) {
        this.animateWalk(AncientWraithAnimation.MOVE, limbSwing, limbSwingAmount, 1.5F, 2.0F);
    }

    public void translateToHand(@NotNull HumanoidArm arm, @NotNull PoseStack stack) {
        this.root.translateAndRotate(stack);
        this.entity.translateAndRotate(stack);
        this.arms.translateAndRotate(stack);
        if (arm == HumanoidArm.LEFT) {
            this.translateArmChain(stack, this.left_arm, this.left_arm2, this.left_hand, this.left_item);
        } else {
            this.translateArmChain(stack, this.right_arm, this.right_arm2, this.right_hand, this.right_item);
        }

        stack.translate(0.0D, -0.5D, 0.0D);
    }

    public void translateToHeart(@NotNull PoseStack stack) {
        this.root.translateAndRotate(stack);
        this.entity.translateAndRotate(stack);
        this.body.translateAndRotate(stack);
        this.heart.translateAndRotate(stack);
    }

    private void translateArmChain(PoseStack stack, ModelPart... parts) {
        for(ModelPart part : parts) {
            part.translateAndRotate(stack);
        }

    }
}
