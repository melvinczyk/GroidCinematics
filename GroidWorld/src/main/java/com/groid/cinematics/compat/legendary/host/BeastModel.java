package com.groid.cinematics.compat.legendary.host;

import com.groid.cinematics.GroidCinematics;
import net.miauczel.legendary_monsters.entity.animations.WitheredAbominationAnimationsNew;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/**
 * The Withered Abomination's own body and moves (Legendary Monsters' layer and AnimationDefinitions), worn by the Withered Beast:
 * walk and idle as it walks and idles, its two-arm slam for the beast's slam, its arm sweeps for the beast's sweeps, its death.
 */
public final class BeastModel extends HierarchicalModel<WitheredBeast> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(GroidCinematics.id("withered_beast"), "main");
    private final ModelPart root, head;

    public BeastModel(ModelPart part) {
        root = part.getChild("root");
        head = root.getChild("bone").getChild("body").getChild("neck").getChild("head");
    }

    @Override
    public ModelPart root() {
        return root;
    }

    @Override
    public void setupAnim(WitheredBeast e, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch) {
        root.getAllParts().forEach(ModelPart::resetPose);
        head.yRot = Mth.clamp(headYaw, -30F, 30F) * Mth.DEG_TO_RAD;
        head.xRot = -Mth.clamp(headPitch, -25F, 25F) * Mth.DEG_TO_RAD;
        if (!e.busy() && e.isAlive()) animateWalk(WitheredAbominationAnimationsNew.walk, limbSwing, limbSwingAmount, 1F, 4F);
        animate(e.idle, WitheredAbominationAnimationsNew.idle, age, 1F);
        animate(e.slam, WitheredAbominationAnimationsNew.slamattack, age, 1F);
        animate(e.sweepLeft, WitheredAbominationAnimationsNew.leftArmSweep, age, 1F);
        animate(e.sweepRight, WitheredAbominationAnimationsNew.rightArmSweep, age, 1F);
        animate(e.death, WitheredAbominationAnimationsNew.death, age, 1F);
        root.xScale = root.yScale = root.zScale = 1.5F;              // as the Abomination is drawn
    }
}
