package com.groid.cinematics.added.kotm.client.fx;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/**
 * GROID: Alex's Caves' mushroom cloud (AlexModGuy, LGPL-3.0: its MushroomCloudModel, ported from Citadel's boxes to vanilla model parts, the same
 * boxes, pivots and texture offsets) and its growth: the fireball first, then the plume rising, the caps spreading and the rings turning.
 */
public final class MushroomCloud {
    private static ModelPart root;
    private static ModelPart lightBall, lowerCloud, plume, plumeRing, upperCloud, upperRing, lowerRing;

    private MushroomCloud() {}

    public static ModelPart root() {
        if (root == null) build();
        return root;
    }

    private static void build() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition r = mesh.getRoot();
        PartDefinition cloud = r.addOrReplaceChild("mushroom_cloud", CubeListBuilder.create(), PartPose.offset(0, 24, 0));
        PartDefinition ball = cloud.addOrReplaceChild("lightBall", CubeListBuilder.create().texOffs(300, 0).addBox(-16, -16, -16, 32, 32, 32), PartPose.offset(0, -19, 0));
        PartDefinition lower = ball.addOrReplaceChild("lowerCloud", CubeListBuilder.create().texOffs(0, 0).addBox(-50, -9, -50, 100, 16, 100), PartPose.offset(0, 5, 0));
        PartDefinition lp = lower.addOrReplaceChild("lowerCloud_planes", CubeListBuilder.create(), PartPose.ZERO);
        float q = 0.7854F;
        lp.addOrReplaceChild("cube_r1", CubeListBuilder.create().texOffs(142, 342).mirror().addBox(-66, -13, 0, 66, 40, 0), PartPose.offsetAndRotation(-16, -20, 16, 0, q, 0));
        lp.addOrReplaceChild("cube_r2", CubeListBuilder.create().texOffs(142, 342).addBox(0, -13, 0, 66, 40, 0), PartPose.offsetAndRotation(16, -20, -16, 0, q, 0));
        lp.addOrReplaceChild("cube_r3", CubeListBuilder.create().texOffs(142, 342).addBox(0, -13, 0, 66, 40, 0), PartPose.offsetAndRotation(16, -20, 16, 0, -q, 0));
        lp.addOrReplaceChild("cube_r4", CubeListBuilder.create().texOffs(142, 342).mirror().addBox(-66, -13, 0, 66, 40, 0), PartPose.offsetAndRotation(-16, -20, -16, 0, -q, 0));
        PartDefinition pl = ball.addOrReplaceChild("plume", CubeListBuilder.create(), PartPose.offset(0, 9, 0));
        pl.addOrReplaceChild("cube_r5", CubeListBuilder.create().texOffs(256, 220).addBox(-32, -61, 0, 64, 122, 0), PartPose.offsetAndRotation(0, -44.8333F, 0, 0, -q, 0));
        pl.addOrReplaceChild("cube_r6", CubeListBuilder.create().texOffs(256, 220).addBox(-32, -61, 0, 64, 122, 0), PartPose.offsetAndRotation(0, -44.8333F, 0, 0, q, 0));
        pl.addOrReplaceChild("plumeBlast", CubeListBuilder.create().texOffs(240, 116).addBox(-18, 0, -18, 36, 29, 36), PartPose.offset(0, -80.8333F, 0));
        pl.addOrReplaceChild("plumeRing", CubeListBuilder.create().texOffs(296, 440).addBox(-36, 0, -36, 72, 0, 72), PartPose.offset(0, -35.8333F, 0));
        PartDefinition up = pl.addOrReplaceChild("upperCloud", CubeListBuilder.create().texOffs(0, 116).addBox(-40, -24, -40, 80, 24, 80), PartPose.offset(0, -80.8333F, 0));
        up.addOrReplaceChild("upperCloud1", CubeListBuilder.create().texOffs(0, 220).addBox(-32, -15, -32, 64, 15, 64), PartPose.offset(0, -24, 0));
        PartDefinition upl = up.addOrReplaceChild("upperCloud_planes", CubeListBuilder.create(), PartPose.offset(0, -12, 0));
        upl.addOrReplaceChild("cube_r7", CubeListBuilder.create().texOffs(0, 299).addBox(-23, -152, 0, 71, 69, 0), PartPose.offsetAndRotation(16, 112, -16, 0, q, 0));
        upl.addOrReplaceChild("cube_r8", CubeListBuilder.create().texOffs(0, 299).addBox(-23, -152, 0, 71, 69, 0), PartPose.offsetAndRotation(16, 112, 16, 0, -q, 0));
        upl.addOrReplaceChild("cube_r9", CubeListBuilder.create().texOffs(0, 299).mirror().addBox(-48, -152, 0, 71, 69, 0), PartPose.offsetAndRotation(-16, 112, 16, 0, q, 0));
        upl.addOrReplaceChild("cube_r10", CubeListBuilder.create().texOffs(0, 299).mirror().addBox(-48, -152, 0, 71, 69, 0), PartPose.offsetAndRotation(-16, 112, -16, 0, -q, 0));
        PartDefinition rings = up.addOrReplaceChild("rings", CubeListBuilder.create(), PartPose.offset(0, -55, 0));
        rings.addOrReplaceChild("upperRing", CubeListBuilder.create().texOffs(296, 440).addBox(-36, 0, -36, 72, 0, 72), PartPose.offset(0, -4, 0));
        rings.addOrReplaceChild("lowerRing", CubeListBuilder.create().texOffs(296, 440).addBox(-36, 0, -36, 72, 0, 72), PartPose.offset(0, 4, 0));
        root = LayerDefinition.create(mesh, 512, 512).bakeRoot();
        ModelPart c = root.getChild("mushroom_cloud");
        lightBall = c.getChild("lightBall");
        lowerCloud = lightBall.getChild("lowerCloud");
        plume = lightBall.getChild("plume");
        plumeRing = plume.getChild("plumeRing");
        upperCloud = plume.getChild("upperCloud");
        ModelPart rg = upperCloud.getChild("rings");
        upperRing = rg.getChild("upperRing");
        lowerRing = rg.getChild("lowerRing");
    }

    /** Poses it for {@code age} ticks into its life, {@code life} being 0..1 of its growth (Alex's Caves' animateParticle). */
    public static void animate(float age, float life) {
        root();
        root.getAllParts().forEach(ModelPart::resetPose);
        boolean grown = age >= 10;
        plume.visible = grown;
        lowerCloud.visible = grown;
        upperCloud.visible = grown;
        float baseExpand = life + life * life;
        float upperExpand = Mth.clamp(life + 0.3F, 0.4F, 1.5F);
        float plumeRingExpand = Mth.clamp(life, 0F, 0.5F) * 45F;
        float lowerRingExpand = Mth.clamp(life, 0.1F, 0.65F) * 20F;
        float upperRingExpand = Mth.clamp(life, 0.2F, 0.65F) * 15F;
        scale(plume, 1, life * 1.5F, 1);
        scale(upperCloud, upperExpand, 1, upperExpand);
        scale(plumeRing, plumeRingExpand, 1, plumeRingExpand);
        scale(lowerRing, lowerRingExpand, 1, lowerRingExpand);
        scale(upperRing, upperRingExpand, 1, upperRingExpand);
        scale(lowerCloud, baseExpand, baseExpand, baseExpand);
        plumeRing.yRot += age * 0.1F;
        lowerRing.yRot -= age * 0.2F;
        upperRing.yRot += age * 0.1F;
    }

    private static void scale(ModelPart p, float x, float y, float z) {
        p.xScale = x;
        p.yScale = y;
        p.zScale = z;
    }
}
