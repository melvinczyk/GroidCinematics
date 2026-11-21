package com.groid.cinematics.added.slopstrocity.content.client.model.boss;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.groid.cinematics.added.slopstrocity.SlopstrocityMod;
import com.groid.cinematics.added.slopstrocity.content.client.animation.boss.SlopstrocityAnimations;
import com.groid.cinematics.added.slopstrocity.content.client.model.base.WrappedHierarchicalModel;
import com.groid.cinematics.added.slopstrocity.content.entity.boss.Slopstrocity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class SlopstrocityModel
extends WrappedHierarchicalModel<Slopstrocity> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(SlopstrocityMod.prefix("slopstrocity"), "main");
    private final ModelPart root;
    private final ModelPart all;
    private final ModelPart bone;
    private final ModelPart upperbody;
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart hornR;
    private final ModelPart hornL;
    private final ModelPart eyes;
    private final ModelPart eyeL;
    private final ModelPart eyeM;
    private final ModelPart eyeR;
    private final ModelPart jaw;
    private final ModelPart armright;
    private final ModelPart shoulderright;
    private final ModelPart forearmright;
    private final ModelPart finger1right;
    private final ModelPart finger2right;
    private final ModelPart finger3right;
    private final ModelPart armleft;
    private final ModelPart shoulderleft;
    private final ModelPart forearmleft;
    private final ModelPart finger1left;
    private final ModelPart finger3left;
    private final ModelPart finger2left;
    private final ModelPart armR2;
    private final ModelPart shoulderR2;
    private final ModelPart forearmR2;
    private final ModelPart crotch;
    private final ModelPart legleft;
    private final ModelPart legright;

    public SlopstrocityModel(ModelPart root) {
        this.root = root.getChild("root");
        this.all = this.root.getChild("all");
        this.bone = this.all.getChild("bone");
        this.upperbody = this.bone.getChild("upperbody");
        this.body = this.upperbody.getChild("body");
        this.head = this.upperbody.getChild("head");
        this.hornR = this.head.getChild("hornR");
        this.hornL = this.head.getChild("hornL");
        this.eyes = this.head.getChild("eyes");
        this.eyeL = this.eyes.getChild("eyeL");
        this.eyeM = this.eyes.getChild("eyeM");
        this.eyeR = this.eyes.getChild("eyeR");
        this.jaw = this.head.getChild("jaw");
        this.armright = this.upperbody.getChild("armright");
        this.shoulderright = this.armright.getChild("shoulderright");
        this.forearmright = this.shoulderright.getChild("forearmright");
        this.finger1right = this.forearmright.getChild("finger1right");
        this.finger2right = this.forearmright.getChild("finger2right");
        this.finger3right = this.forearmright.getChild("finger3right");
        this.armleft = this.upperbody.getChild("armleft");
        this.shoulderleft = this.armleft.getChild("shoulderleft");
        this.forearmleft = this.shoulderleft.getChild("forearmleft");
        this.finger1left = this.forearmleft.getChild("finger1left");
        this.finger3left = this.forearmleft.getChild("finger3left");
        this.finger2left = this.forearmleft.getChild("finger2left");
        this.armR2 = this.upperbody.getChild("armR2");
        this.shoulderR2 = this.armR2.getChild("shoulderR2");
        this.forearmR2 = this.shoulderR2.getChild("forearmR2");
        this.crotch = this.bone.getChild("crotch");
        this.legleft = this.bone.getChild("legleft");
        this.legright = this.bone.getChild("legright");
    }

    @Override
    public void setupAnim(Slopstrocity owner, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        super.setupAnim(owner, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        float curTickRateMultiplier = 1.0f;   // GROID: 1.20.1 has no tick-rate manager: always 20 tps
        this.animate(owner.getIdleAnimState(), SlopstrocityAnimations.IDLE, ageInTicks, curTickRateMultiplier);
        this.animate(owner.getDeathAnimState(), SlopstrocityAnimations.SLOP_CHEQUE, ageInTicks, curTickRateMultiplier);
        this.animate(owner.getSlopSlamAttackAnimState(), SlopstrocityAnimations.SLAM, ageInTicks, curTickRateMultiplier);
        this.animate(owner.getSlopSpitAttackAnimState(), SlopstrocityAnimations.SPIT, ageInTicks, curTickRateMultiplier);
        this.animate(owner.getSlopStompLeftAttackAnimState(), SlopstrocityAnimations.STOMP_LEFT, ageInTicks, curTickRateMultiplier);
        this.animate(owner.getSlopStompRightAttackAnimState(), SlopstrocityAnimations.STOMP_RIGHT, ageInTicks, curTickRateMultiplier);
        this.animate(owner.getRollingBlunderAttackAnimState(), SlopstrocityAnimations.ROLL, ageInTicks, curTickRateMultiplier);
        this.animate(owner.getLeapChequeStartAttackAnimState(), SlopstrocityAnimations.LEAP_START, ageInTicks, curTickRateMultiplier);
        this.animate(owner.getLeapChequeLoopAttackAnimState(), SlopstrocityAnimations.LEAP_LOOP, ageInTicks, curTickRateMultiplier);
        this.animate(owner.getLeapChequeEndAttackAnimState(), SlopstrocityAnimations.LEAP_END, ageInTicks, curTickRateMultiplier);
        this.animate(owner.getSloppyCleanupLeftAttackAnimState(), SlopstrocityAnimations.CLEANUP_LEFT, ageInTicks, curTickRateMultiplier);
        this.animate(owner.getSloppyCleanupRightAttackAnimState(), SlopstrocityAnimations.CLEANUP_RIGHT, ageInTicks, curTickRateMultiplier);
        this.animate(owner.getDoozyAnimState(), SlopstrocityAnimations.DOOZY, ageInTicks, curTickRateMultiplier);
        this.animate(owner.getUndoozyAnimState(), SlopstrocityAnimations.UNDOOZY, ageInTicks, curTickRateMultiplier);
        if ((owner.isMoving() && !owner.isFunctionallyAnimatingAttack() || owner.hurtTime > 0) && owner.getAttackId() != 4 && owner.getAttackId() != 5) {
            this.animateWalk(SlopstrocityAnimations.WALK, limbSwing, limbSwingAmount, 1.5f * curTickRateMultiplier, 1.0f);
        }
    }

    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {   // GROID: 1.20.1's float colour
        this.root.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
    }

    @Override
    @Nullable
    public ModelPart head() {
        return this.head;
    }

    @NotNull
    public ModelPart root() {
        return this.root;
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshDefinition = new MeshDefinition();
        PartDefinition rootPartDefinition = meshDefinition.getRoot();
        PartDefinition root = rootPartDefinition.addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offset((float)0.0f, (float)24.0f, (float)0.0f));
        PartDefinition all = root.addOrReplaceChild("all", CubeListBuilder.create(), PartPose.offset((float)0.0f, (float)-55.0f, (float)0.0f));
        PartDefinition bone = all.addOrReplaceChild("bone", CubeListBuilder.create(), PartPose.offset((float)0.0f, (float)0.0f, (float)0.0f));
        PartDefinition upperbody = bone.addOrReplaceChild("upperbody", CubeListBuilder.create(), PartPose.offset((float)0.0f, (float)18.0f, (float)0.0f));
        PartDefinition body = upperbody.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-37.0f, -57.0f, -13.5f, 74.0f, 57.0f, 30.0f, new CubeDeformation(0.0f)).texOffs(162, 290).addBox(-14.0f, -51.0f, 16.0f, 28.0f, 18.0f, 12.0f, new CubeDeformation(0.0f)), PartPose.offset((float)0.0f, (float)1.0f, (float)-1.0f));
        PartDefinition head = upperbody.addOrReplaceChild("head", CubeListBuilder.create().texOffs(206, 188).addBox(-14.0909f, -8.0f, -21.25f, 28.0f, 31.0f, 21.0f, new CubeDeformation(0.0f)), PartPose.offset((float)0.0909f, (float)-44.0f, (float)-14.75f));
        PartDefinition hornR = head.addOrReplaceChild("hornR", CubeListBuilder.create().texOffs(242, 292).addBox(-19.0f, -7.0f, -8.0f, 20.0f, 13.0f, 13.0f, new CubeDeformation(0.0f)).texOffs(306, 26).addBox(-19.0f, -22.0f, -8.0f, 11.0f, 15.0f, 13.0f, new CubeDeformation(0.0f)), PartPose.offset((float)-15.0909f, (float)1.0f, (float)-8.25f));
        PartDefinition hornL = head.addOrReplaceChild("hornL", CubeListBuilder.create().texOffs(302, 0).addBox(1.0f, -6.0f, -8.0f, 20.0f, 13.0f, 13.0f, new CubeDeformation(0.0f)).texOffs(306, 54).addBox(10.0f, -21.0f, -8.0f, 11.0f, 15.0f, 13.0f, new CubeDeformation(0.0f)), PartPose.offset((float)12.9091f, (float)0.0f, (float)-8.25f));
        PartDefinition eyes = head.addOrReplaceChild("eyes", CubeListBuilder.create(), PartPose.offset((float)-13.0909f, (float)15.0f, (float)-20.25f));
        PartDefinition eyeL = eyes.addOrReplaceChild("eyeL", CubeListBuilder.create().texOffs(208, 82).addBox(-3.0f, -4.0f, -1.25f, 4.0f, 4.0f, 0.0f, new CubeDeformation(0.0f)), PartPose.offset((float)26.0f, (float)0.0f, (float)0.0f));
        PartDefinition eyeM = eyes.addOrReplaceChild("eyeM", CubeListBuilder.create().texOffs(200, 134).addBox(-3.0f, -3.0f, -3.25f, 6.0f, 3.0f, 0.0f, new CubeDeformation(0.0f)), PartPose.offset((float)14.0f, (float)-4.0f, (float)2.0f));
        PartDefinition eyeR = eyes.addOrReplaceChild("eyeR", CubeListBuilder.create().texOffs(212, 134).addBox(-1.0f, -4.0f, -1.25f, 4.0f, 4.0f, 0.0f, new CubeDeformation(0.0f)), PartPose.offset((float)0.0f, (float)0.0f, (float)0.0f));
        PartDefinition jaw = head.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(278, 240).addBox(-14.0f, 5.0f, -22.5f, 28.0f, 10.0f, 21.0f, new CubeDeformation(0.0f)).texOffs(278, 271).addBox(-14.0f, 12.0f, -22.5f, 28.0f, 0.0f, 21.0f, new CubeDeformation(0.0f)), PartPose.offset((float)-0.0909f, (float)12.0f, (float)1.25f));
        PartDefinition armright = upperbody.addOrReplaceChild("armright", CubeListBuilder.create(), PartPose.offset((float)-37.0f, (float)-51.0f, (float)0.0f));
        PartDefinition shoulderright = armright.addOrReplaceChild("shoulderright", CubeListBuilder.create().texOffs(0, 138).addBox(-36.6667f, 3.8333f, -13.5f, 38.0f, 23.0f, 27.0f, new CubeDeformation(0.0f)).texOffs(208, 0).addBox(-18.6667f, -19.1667f, -13.5f, 20.0f, 23.0f, 27.0f, new CubeDeformation(0.0f)).texOffs(188, 240).addBox(-36.6667f, -19.1667f, -13.5f, 18.0f, 23.0f, 27.0f, new CubeDeformation(0.0f)), PartPose.offset((float)-1.3333f, (float)0.1667f, (float)-0.5f));
        PartDefinition forearmright = shoulderright.addOrReplaceChild("forearmright", CubeListBuilder.create().texOffs(86, 285).addBox(-7.8333f, 1.3333f, -8.1667f, 22.0f, 21.0f, 16.0f, new CubeDeformation(0.0f)).texOffs(94, 188).addBox(-11.8333f, 22.3333f, -13.1667f, 29.0f, 20.0f, 27.0f, new CubeDeformation(0.0f)).texOffs(304, 184).addBox(-9.8333f, 1.3333f, -9.1667f, 9.0f, 13.0f, 18.0f, new CubeDeformation(0.0f)), PartPose.offset((float)-20.8333f, (float)25.5f, (float)-0.3333f));
        PartDefinition finger1right = forearmright.addOrReplaceChild("finger1right", CubeListBuilder.create().texOffs(304, 215).addBox(-1.5f, -0.5f, -2.5f, 3.0f, 11.0f, 5.0f, new CubeDeformation(0.0f)), PartPose.offset((float)-5.3333f, (float)41.8333f, (float)-4.6667f));
        PartDefinition finger2right = forearmright.addOrReplaceChild("finger2right", CubeListBuilder.create().texOffs(308, 308).addBox(-1.5f, -0.5f, -2.5f, 3.0f, 11.0f, 5.0f, new CubeDeformation(0.0f)), PartPose.offset((float)-5.3333f, (float)41.8333f, (float)4.3333f));
        PartDefinition finger3right = forearmright.addOrReplaceChild("finger3right", CubeListBuilder.create().texOffs(312, 98).addBox(-1.5f, -0.5f, -2.5f, 3.0f, 11.0f, 5.0f, new CubeDeformation(0.0f)), PartPose.offset((float)7.6667f, (float)41.8333f, (float)-0.6667f));
        PartDefinition armleft = upperbody.addOrReplaceChild("armleft", CubeListBuilder.create(), PartPose.offset((float)36.0f, (float)-51.0f, (float)0.0f));
        PartDefinition shoulderleft = armleft.addOrReplaceChild("shoulderleft", CubeListBuilder.create().texOffs(130, 138).addBox(-0.3333f, 3.8333f, -13.5f, 38.0f, 23.0f, 27.0f, new CubeDeformation(0.0f)).texOffs(94, 235).addBox(-0.3333f, -19.1667f, -13.5f, 20.0f, 23.0f, 27.0f, new CubeDeformation(0.0f)).texOffs(260, 134).addBox(19.6667f, -19.1667f, -13.5f, 18.0f, 23.0f, 27.0f, new CubeDeformation(0.0f)), PartPose.offset((float)1.3333f, (float)0.1667f, (float)-0.5f));
        PartDefinition forearmleft = shoulderleft.addOrReplaceChild("forearmleft", CubeListBuilder.create().texOffs(86, 285).mirror().addBox(-14.1667f, 1.3333f, -8.1667f, 22.0f, 21.0f, 16.0f, new CubeDeformation(0.0f)).mirror(false).texOffs(200, 87).addBox(-18.1667f, 22.3333f, -13.1667f, 29.0f, 20.0f, 27.0f, new CubeDeformation(0.0f)).texOffs(304, 184).mirror().addBox(0.8333f, 1.3333f, -9.1667f, 9.0f, 13.0f, 18.0f, new CubeDeformation(0.0f)).mirror(false), PartPose.offset((float)20.8333f, (float)25.5f, (float)-0.3333f));
        PartDefinition finger1left = forearmleft.addOrReplaceChild("finger1left", CubeListBuilder.create().texOffs(308, 292).addBox(-2.5f, -0.5f, -2.5f, 3.0f, 11.0f, 5.0f, new CubeDeformation(0.0f)), PartPose.offset((float)5.3333f, (float)41.8333f, (float)4.3333f));
        PartDefinition finger3left = forearmleft.addOrReplaceChild("finger3left", CubeListBuilder.create().texOffs(312, 82).addBox(-2.5f, -5.5f, -2.5f, 3.0f, 11.0f, 5.0f, new CubeDeformation(0.0f)), PartPose.offset((float)-7.6667f, (float)46.8333f, (float)-0.6667f));
        PartDefinition finger2left = forearmleft.addOrReplaceChild("finger2left", CubeListBuilder.create().texOffs(312, 114).addBox(-2.5f, -0.5f, -2.5f, 3.0f, 11.0f, 5.0f, new CubeDeformation(0.0f)), PartPose.offset((float)5.3333f, (float)41.8333f, (float)-4.6667f));
        PartDefinition armR2 = upperbody.addOrReplaceChild("armR2", CubeListBuilder.create(), PartPose.offset((float)37.0f, (float)-51.0f, (float)0.0f));
        PartDefinition shoulderR2 = armR2.addOrReplaceChild("shoulderR2", CubeListBuilder.create(), PartPose.offset((float)1.3333f, (float)0.1667f, (float)-0.5f));
        PartDefinition forearmR2 = shoulderR2.addOrReplaceChild("forearmR2", CubeListBuilder.create(), PartPose.offset((float)20.8333f, (float)25.5f, (float)-0.3333f));
        PartDefinition crotch = bone.addOrReplaceChild("crotch", CubeListBuilder.create().texOffs(208, 50).addBox(-15.0f, 1.0f, -11.0f, 28.0f, 11.0f, 21.0f, new CubeDeformation(0.0f)), PartPose.offset((float)1.0f, (float)18.0f, (float)1.0f));
        PartDefinition legleft = bone.addOrReplaceChild("legleft", CubeListBuilder.create().texOffs(0, 269).mirror().addBox(-11.0f, -0.5f, -10.5f, 22.0f, 29.0f, 21.0f, new CubeDeformation(0.0f)).mirror(false), PartPose.offset((float)20.0f, (float)26.5f, (float)0.5f));
        PartDefinition legright = bone.addOrReplaceChild("legright", CubeListBuilder.create().texOffs(0, 269).addBox(-11.0f, -0.5f, -10.5f, 22.0f, 29.0f, 21.0f, new CubeDeformation(0.0f)), PartPose.offset((float)-20.0f, (float)26.5f, (float)0.5f));
        return LayerDefinition.create((MeshDefinition)meshDefinition, (int)512, (int)512);
    }
}

