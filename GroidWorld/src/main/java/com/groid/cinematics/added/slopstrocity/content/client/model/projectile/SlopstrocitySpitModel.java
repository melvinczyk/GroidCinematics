package com.groid.cinematics.added.slopstrocity.content.client.model.projectile;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.groid.cinematics.added.slopstrocity.SlopstrocityMod;
import com.groid.cinematics.added.slopstrocity.content.client.animation.projectile.SlopstrocitySpitAnimations;
import com.groid.cinematics.added.slopstrocity.content.client.model.base.WrappedHierarchicalModel;
import com.groid.cinematics.added.slopstrocity.content.entity.projectile.SlopstrocitySpit;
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

public class SlopstrocitySpitModel
extends WrappedHierarchicalModel<SlopstrocitySpit> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(SlopstrocityMod.prefix("slopstrocity_spit"), "main");
    private final ModelPart root;
    private final ModelPart bone;

    public SlopstrocitySpitModel(ModelPart root) {
        this.root = root;
        this.bone = root.getChild("bone");
    }

    @Override
    public void setupAnim(SlopstrocitySpit pEntity, float pLimbSwing, float pLimbSwingAmount, float pAgeInTicks, float pNetHeadYaw, float pHeadPitch) {
        super.setupAnim(pEntity, pLimbSwing, pLimbSwingAmount, pAgeInTicks, pNetHeadYaw, pHeadPitch);
        this.applyStatic(SlopstrocitySpitAnimations.STRETCHED);
        this.animate(pEntity.getSplatAnimState(), SlopstrocitySpitAnimations.HIT, pAgeInTicks);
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
        PartDefinition bone = rootPartDefinition.addOrReplaceChild("bone", CubeListBuilder.create().texOffs(0, 0).addBox(-10.0f, -10.0f, -10.0f, 20.0f, 20.0f, 20.0f, new CubeDeformation(0.0f)), PartPose.offset((float)0.0f, (float)24.0f, (float)0.0f));
        return LayerDefinition.create((MeshDefinition)meshDefinition, (int)64, (int)64);
    }
}

