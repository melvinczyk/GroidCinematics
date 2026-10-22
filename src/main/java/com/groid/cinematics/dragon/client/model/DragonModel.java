package com.groid.cinematics.dragon.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.HierarchicalModel;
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

/** The bbv dragon's body (pinaple42's model, copied from bbv 2.03 with its permission for the pack): bones and cubes untouched. */
public class DragonModel<T extends Entity> extends HierarchicalModel<T> {
   private final ModelPart root;
   public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(new ResourceLocation("groidcinematics", "end_dragon"), "main");
   public final ModelPart Body2;
   public final ModelPart Body;
   public final ModelPart Upperleg;
   public final ModelPart Lowerleg;
   public final ModelPart Hand;
   public final ModelPart Upperleg2;
   public final ModelPart Lowerleg2;
   public final ModelPart Hand2;
   public final ModelPart Neck3;
   public final ModelPart Neck;
   public final ModelPart Neck2;
   public final ModelPart Head;
   public final ModelPart Jaw;
   public final ModelPart Wing4;
   public final ModelPart Wing5;
   public final ModelPart Wing6;
   public final ModelPart Wing;
   public final ModelPart Wing2;
   public final ModelPart Wing3;
   public final ModelPart Backupperleg;
   public final ModelPart Lowerbackleg;
   public final ModelPart Foot;
   public final ModelPart Frontupperleg;
   public final ModelPart Lowerfrontleg;
   public final ModelPart Foot2;
   public final ModelPart Tail;
   public final ModelPart Tail2;
   public final ModelPart Tail3;

   public DragonModel(ModelPart root) {
      this.root = root;
      this.Body2 = root.getChild("Body2");
      this.Body = this.Body2.getChild("Body");
      this.Upperleg = this.Body.getChild("Upperleg");
      this.Lowerleg = this.Upperleg.getChild("Lowerleg");
      this.Hand = this.Lowerleg.getChild("Hand");
      this.Upperleg2 = this.Body.getChild("Upperleg2");
      this.Lowerleg2 = this.Upperleg2.getChild("Lowerleg2");
      this.Hand2 = this.Lowerleg2.getChild("Hand2");
      this.Neck3 = this.Body.getChild("Neck3");
      this.Neck = this.Neck3.getChild("Neck");
      this.Neck2 = this.Neck.getChild("Neck2");
      this.Head = this.Neck2.getChild("Head");
      this.Jaw = this.Head.getChild("Jaw");
      this.Wing4 = this.Body.getChild("Wing4");
      this.Wing5 = this.Wing4.getChild("Wing5");
      this.Wing6 = this.Wing5.getChild("Wing6");
      this.Wing = this.Body.getChild("Wing");
      this.Wing2 = this.Wing.getChild("Wing2");
      this.Wing3 = this.Wing2.getChild("Wing3");
      this.Backupperleg = this.Body2.getChild("Backupperleg");
      this.Lowerbackleg = this.Backupperleg.getChild("Lowerbackleg");
      this.Foot = this.Lowerbackleg.getChild("Foot");
      this.Frontupperleg = this.Body2.getChild("Frontupperleg");
      this.Lowerfrontleg = this.Frontupperleg.getChild("Lowerfrontleg");
      this.Foot2 = this.Lowerfrontleg.getChild("Foot2");
      this.Tail = this.Body2.getChild("Tail");
      this.Tail2 = this.Tail.getChild("Tail2");
      this.Tail3 = this.Tail2.getChild("Tail3");
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition meshdefinition = new MeshDefinition();
      PartDefinition partdefinition = meshdefinition.getRoot();
      PartDefinition Body2 = partdefinition.addOrReplaceChild("Body2", CubeListBuilder.create().texOffs(224, 390).addBox(-38.0F, -22.75F, -13.0F, 52.0F, 31.0F, 28.0F, new CubeDeformation(0.0F)).texOffs(186, 449).addBox(-38.0F, -49.4375F, 1.0F, 52.0F, 27.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-0.5F, -61.5313F, 0.0F, 0.0F, 1.5708F, 0.0F));
      PartDefinition Body = Body2.addOrReplaceChild("Body", CubeListBuilder.create().texOffs(386, 0).addBox(-28.0F, -23.0F, -16.0F, 50.0F, 41.0F, 34.0F, new CubeDeformation(0.0F)).texOffs(438, 323).addBox(-28.0F, -58.2188F, 1.0F, 50.0F, 35.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offset(41.7188F, 0.0F, 0.0F));
      PartDefinition Upperleg = Body.addOrReplaceChild("Upperleg", CubeListBuilder.create().texOffs(0, 470).addBox(-11.0F, -2.0F, -4.0F, 16.0F, 28.0F, 13.0F, new CubeDeformation(0.0F)), PartPose.offset(13.8125F, 0.0F, 17.4063F));
      PartDefinition Lowerleg = Upperleg.addOrReplaceChild("Lowerleg", CubeListBuilder.create().texOffs(58, 470).addBox(-9.0F, -1.7813F, -3.0F, 13.0F, 34.0F, 11.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 26.5F, 0.0F));
      PartDefinition Hand = Lowerleg.addOrReplaceChild("Hand", CubeListBuilder.create().texOffs(186, 476).addBox(-4.0F, -3.1875F, -5.0F, 8.0F, 22.0F, 14.0F, new CubeDeformation(0.0F)).texOffs(230, 493).addBox(-9.0F, 19.1563F, -4.0F, 13.0F, 5.0F, 12.0F, new CubeDeformation(0.0F)).texOffs(444, 500).addBox(-11.875F, -3.625F, 8.5938F, 8.0F, 11.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 35.375F, 0.0F));
      PartDefinition Upperleg2 = Body.addOrReplaceChild("Upperleg2", CubeListBuilder.create().texOffs(0, 470).addBox(-11.0F, -2.0F, -9.0F, 16.0F, 28.0F, 13.0F, new CubeDeformation(0.0F)), PartPose.offset(13.8125F, 0.0F, -17.4063F));
      PartDefinition Lowerleg2 = Upperleg2.addOrReplaceChild("Lowerleg2", CubeListBuilder.create().texOffs(58, 470).addBox(-9.0F, -1.7813F, -8.0F, 13.0F, 34.0F, 11.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 26.5F, 0.0F));
      PartDefinition Hand2 = Lowerleg2.addOrReplaceChild("Hand2", CubeListBuilder.create().texOffs(186, 476).addBox(-4.0F, -3.1875F, -9.0F, 8.0F, 22.0F, 14.0F, new CubeDeformation(0.0F)).texOffs(230, 493).addBox(-9.0F, 19.1563F, -8.0F, 13.0F, 5.0F, 12.0F, new CubeDeformation(0.0F)).texOffs(444, 500).addBox(-11.875F, -3.625F, -8.5938F, 8.0F, 11.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 35.375F, 0.0F));
      PartDefinition Neck3 = Body.addOrReplaceChild("Neck3", CubeListBuilder.create().texOffs(112, 395).addBox(-3.7813F, -12.75F, -12.0F, 31.0F, 24.0F, 24.0F, new CubeDeformation(0.0F)).texOffs(474, 454).addBox(-3.7813F, -19.6563F, 0.8438F, 31.0F, 7.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offset(26.1563F, -8.0625F, 0.0F));
      PartDefinition Neck = Neck3.addOrReplaceChild("Neck", CubeListBuilder.create().texOffs(446, 470).addBox(-6.3438F, -23.3125F, 0.0F, 38.0F, 13.0F, 0.0F, new CubeDeformation(0.0F)).texOffs(438, 283).addBox(-6.3438F, -9.9063F, -10.0F, 38.0F, 20.0F, 20.0F, new CubeDeformation(0.0F)), PartPose.offset(33.7813F, -0.1563F, 0.0F));
      PartDefinition Neck2 = Neck.addOrReplaceChild("Neck2", CubeListBuilder.create().texOffs(290, 449).addBox(1.3616F, -5.5904F, -7.0F, 32.0F, 14.0F, 14.0F, new CubeDeformation(0.0F)).texOffs(392, 495).addBox(2.3616F, -15.5279F, 0.0F, 26.0F, 10.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offset(27.9063F, -2.6563F, 0.0F));
      PartDefinition Head = Neck2.addOrReplaceChild("Head", CubeListBuilder.create().texOffs(382, 470).addBox(-1.2809F, -6.4249F, -8.0F, 16.0F, 9.0F, 16.0F, new CubeDeformation(0.0F)).texOffs(432, 180).addBox(-1.2809F, 2.5751F, 8.0F, 16.0F, 2.0F, 0.0F, new CubeDeformation(0.0F)).texOffs(432, 180).addBox(-1.2809F, 2.5751F, -8.0F, 16.0F, 2.0F, 0.0F, new CubeDeformation(0.0F)).texOffs(186, 443).addBox(14.7191F, 2.5751F, 4.9688F, 0.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(186, 443).addBox(14.7191F, 2.5751F, -7.9688F, 0.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(446, 483).addBox(14.6878F, -4.3312F, -5.0F, 16.0F, 7.0F, 10.0F, new CubeDeformation(0.0F)).texOffs(432, 182).addBox(14.6878F, 2.5751F, 5.0F, 16.0F, 2.0F, 0.0F, new CubeDeformation(0.0F)).texOffs(432, 182).addBox(14.6878F, 2.5751F, -5.0313F, 16.0F, 2.0F, 0.0F, new CubeDeformation(0.0F)).texOffs(432, 182).addBox(14.6878F, 2.5751F, 5.0F, 16.0F, 2.0F, 0.0F, new CubeDeformation(0.0F)).texOffs(498, 496).addBox(30.7816F, 2.5751F, -4.9688F, 0.0F, 2.0F, 10.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(29.8616F, 0.3159F, 0.0F, -0.0011F, 0.0041F, 2.0E-4F));
      PartDefinition cube_r1 = Head.addOrReplaceChild("cube_r1", CubeListBuilder.create().texOffs(474, 461).addBox(-14.0F, -6.0F, -3.0F, 20.0F, 9.0F, 0.0F, new CubeDeformation(0.0F)).texOffs(338, 477).addBox(-8.0F, 1.0625F, -5.0F, 16.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(1.3128F, -8.2687F, -5.9688F, 0.0F, -0.3054F, 0.0F));
      PartDefinition cube_r2 = Head.addOrReplaceChild("cube_r2", CubeListBuilder.create().texOffs(474, 461).addBox(-14.0F, -6.0F, 3.0F, 20.0F, 9.0F, 0.0F, new CubeDeformation(0.0F)).texOffs(338, 477).addBox(-8.0F, 1.0625F, 1.0F, 16.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(1.3128F, -8.2687F, 5.9688F, 0.0F, 0.3054F, 0.0F));
      PartDefinition cube_r3 = Head.addOrReplaceChild("cube_r3", CubeListBuilder.create().texOffs(338, 485).addBox(-6.0F, -5.0F, -8.0F, 14.0F, 9.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.5316F, 1.7001F, -3.4375F, -0.0037F, -0.7014F, -0.1616F));
      PartDefinition cube_r4 = Head.addOrReplaceChild("cube_r4", CubeListBuilder.create().texOffs(338, 485).addBox(-6.0F, -5.0F, 8.0F, 14.0F, 9.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.5316F, 1.7001F, 3.4375F, 0.0037F, 0.7014F, -0.1616F));
      PartDefinition Jaw = Head.addOrReplaceChild("Jaw", CubeListBuilder.create().texOffs(230, 476).addBox(-1.0F, 0.0F, -7.0F, 16.0F, 3.0F, 14.0F, new CubeDeformation(0.0F)).texOffs(498, 75).addBox(-1.0F, -4.8125F, -7.0F, 2.0F, 5.0F, 14.0F, new CubeDeformation(0.0F)).texOffs(192, 443).addBox(15.0938F, -2.9688F, 5.0F, 0.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(192, 443).addBox(15.0938F, -2.9688F, -7.0F, 0.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(368, 180).addBox(-1.0F, -2.9688F, 7.0F, 16.0F, 3.0F, 0.0F, new CubeDeformation(0.0F)).texOffs(368, 180).addBox(-1.0F, -2.9688F, -7.0F, 16.0F, 3.0F, 0.0F, new CubeDeformation(0.0F)).texOffs(339, 495).addBox(15.0625F, 0.0F, -5.0F, 16.0F, 3.0F, 10.0F, new CubeDeformation(0.0F)).texOffs(400, 180).addBox(15.0625F, -3.0313F, 5.0F, 16.0F, 3.0F, 0.0F, new CubeDeformation(0.0F)).texOffs(400, 180).addBox(15.0625F, -3.0313F, -5.0313F, 16.0F, 3.0F, 0.0F, new CubeDeformation(0.0F)).texOffs(498, 483).addBox(31.0625F, -3.0313F, -5.0F, 0.0F, 3.0F, 10.0F, new CubeDeformation(0.0F)), PartPose.offset(-0.2809F, 3.7313F, 0.0F));
      PartDefinition Wing4 = Body.addOrReplaceChild("Wing4", CubeListBuilder.create().texOffs(0, 283).addBox(-6.3F, -7.64F, -92.3F, 13.0F, 13.0F, 99.0F, new CubeDeformation(0.0F)), PartPose.offset(14.4688F, -16.5313F, -24.4063F));
      PartDefinition cube_r5 = Wing4.addOrReplaceChild("cube_r5", CubeListBuilder.create().texOffs(0, 184).addBox(-67.3F, -2.68F, -92.3F, 74.0F, 0.0F, 99.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-12.8556F, -5.375F, -85.375F, 3.1416F, 0.0F, 0.0F));
      PartDefinition Wing5 = Wing4.addOrReplaceChild("Wing5", CubeListBuilder.create().texOffs(224, 283).addBox(-5.64F, -6.98F, -87.5831F, 11.0F, 11.0F, 96.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, -99.2019F));
      PartDefinition cube_r6 = Wing5.addOrReplaceChild("cube_r6", CubeListBuilder.create().texOffs(0, 0).addBox(-92.3F, -2.68F, -87.3F, 99.0F, 0.0F, 94.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-12.8556F, -6.125F, -80.0313F, 3.1416F, 0.0F, 0.0F));
      PartDefinition Wing6 = Wing5.addOrReplaceChild("Wing6", CubeListBuilder.create().texOffs(396, 233).addBox(-4.32F, -5.66F, -36.2631F, 7.0F, 7.0F, 42.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, -89.1519F));
      PartDefinition cube_r7 = Wing6.addOrReplaceChild("cube_r7", CubeListBuilder.create().texOffs(0, 94).addBox(-89.98F, -3.35F, -85.98F, 94.0F, 0.0F, 90.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-7.6213F, -5.9375F, -82.875F, 3.1416F, 0.0F, 0.0F));
      PartDefinition Wing = Body.addOrReplaceChild("Wing", CubeListBuilder.create().texOffs(0, 184).addBox(-80.1556F, -2.68F, -6.7F, 74.0F, 0.0F, 99.0F, new CubeDeformation(0.0F)).texOffs(0, 283).addBox(-6.3F, -7.64F, -6.7F, 13.0F, 13.0F, 99.0F, new CubeDeformation(0.0F)), PartPose.offset(14.4688F, -16.5313F, 24.4063F));
      PartDefinition Wing2 = Wing.addOrReplaceChild("Wing2", CubeListBuilder.create().texOffs(0, 0).addBox(-105.1556F, -2.68F, -6.7F, 99.0F, 0.0F, 94.0F, new CubeDeformation(0.0F)).texOffs(224, 283).addBox(-5.64F, -6.98F, -8.4169F, 11.0F, 11.0F, 96.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 99.2019F));
      PartDefinition Wing3 = Wing2.addOrReplaceChild("Wing3", CubeListBuilder.create().texOffs(0, 94).addBox(-97.6012F, -3.35F, -4.02F, 94.0F, 0.0F, 90.0F, new CubeDeformation(0.0F)).texOffs(396, 233).addBox(-4.32F, -5.66F, -5.7369F, 7.0F, 7.0F, 42.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 89.1519F));
      PartDefinition Backupperleg = Body2.addOrReplaceChild("Backupperleg", CubeListBuilder.create().texOffs(0, 395).addBox(-15.8438F, -21.2813F, -11.9375F, 31.0F, 50.0F, 25.0F, new CubeDeformation(0.0F)), PartPose.offset(-20.5313F, 4.5313F, 12.2813F));
      PartDefinition Lowerbackleg = Backupperleg.addOrReplaceChild("Lowerbackleg", CubeListBuilder.create().texOffs(112, 443).addBox(-21.0F, 0.1563F, -6.0F, 22.0F, 46.0F, 15.0F, new CubeDeformation(0.0F)), PartPose.offset(11.0313F, 27.4375F, -3.0313F));
      PartDefinition Foot = Lowerbackleg.addOrReplaceChild("Foot", CubeListBuilder.create().texOffs(438, 358).addBox(-3.0313F, -2.2188F, -10.0F, 29.0F, 10.0F, 22.0F, new CubeDeformation(0.0F)).texOffs(290, 477).addBox(26.3438F, -2.2188F, -8.0F, 5.0F, 10.0F, 19.0F, new CubeDeformation(0.0F)), PartPose.offset(-17.9688F, 47.8438F, 0.0F));
      PartDefinition Frontupperleg = Body2.addOrReplaceChild("Frontupperleg", CubeListBuilder.create().texOffs(0, 395).addBox(-15.9688F, -12.0F, -12.5313F, 31.0F, 50.0F, 25.0F, new CubeDeformation(0.0F)), PartPose.offset(-20.4063F, -4.75F, -12.8125F));
      PartDefinition Lowerfrontleg = Frontupperleg.addOrReplaceChild("Lowerfrontleg", CubeListBuilder.create().texOffs(112, 443).addBox(-21.0F, 0.1563F, -9.0F, 22.0F, 46.0F, 15.0F, new CubeDeformation(0.0F)), PartPose.offset(10.9063F, 36.7188F, 3.5625F));
      PartDefinition Foot2 = Lowerfrontleg.addOrReplaceChild("Foot2", CubeListBuilder.create().texOffs(438, 358).addBox(-3.1563F, -2.0F, -12.0F, 29.0F, 10.0F, 22.0F, new CubeDeformation(0.0F)).texOffs(290, 477).addBox(26.2188F, -2.0F, -11.0F, 5.0F, 10.0F, 19.0F, new CubeDeformation(0.0F)), PartPose.offset(-17.8438F, 47.625F, 0.0F));
      PartDefinition Tail = Body2.addOrReplaceChild("Tail", CubeListBuilder.create().texOffs(386, 75).addBox(-45.0F, -30.7813F, -0.625F, 56.0F, 19.0F, 0.0F, new CubeDeformation(0.0F)).texOffs(368, 136).addBox(-45.0F, -12.0F, -11.0F, 56.0F, 22.0F, 22.0F, new CubeDeformation(0.0F)), PartPose.offset(-49.2188F, -7.5313F, 0.0F));
      PartDefinition Tail2 = Tail.addOrReplaceChild("Tail2", CubeListBuilder.create().texOffs(382, 454).addBox(-39.98F, -25.6606F, -0.5125F, 46.0F, 16.0F, 0.0F, new CubeDeformation(0.0F)).texOffs(384, 418).addBox(-36.98F, -9.8F, -9.02F, 46.0F, 18.0F, 18.0F, new CubeDeformation(0.0F)), PartPose.offset(-51.5938F, 0.0F, 0.0F));
      PartDefinition Tail3 = Tail2.addOrReplaceChild("Tail3", CubeListBuilder.create().texOffs(388, 114).addBox(-106.75F, -3.0F, 0.0F, 66.0F, 0.0F, 22.0F, new CubeDeformation(0.0F)).texOffs(384, 390).addBox(-67.0F, -8.0F, -7.0F, 66.0F, 14.0F, 14.0F, new CubeDeformation(0.0F)), PartPose.offset(-31.5F, 0.0F, 0.0F));
      PartDefinition cube_r8 = Tail3.addOrReplaceChild("cube_r8", CubeListBuilder.create().texOffs(388, 114).addBox(-61.0F, -3.0F, -22.0F, 66.0F, 0.0F, 22.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-45.75F, -5.9375F, -21.7188F, 3.1416F, 0.0F, 0.0F));
      return LayerDefinition.create(meshdefinition, 1024, 1024);
   }

   public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
   }

   public ModelPart root() {
      return this.root;
   }
}
