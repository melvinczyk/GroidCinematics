package com.groid.cinematics.compat.legendary.obliterator.hunt.client;

import com.groid.cinematics.compat.legendary.obliterator.hunt.AnnihilationAlpha;
import net.miauczel.legendary_monsters.entity.AnimatedMonster.Mobs.SpaceStation.Flameborn.AnnihilationPursuer.AnnihilationPursuerEntity;
import net.miauczel.legendary_monsters.entity.client.Model.AnnihilationPursuerModel;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/**
 * The Pursuer's own model (its animations, unchanged) for the Annihilation Alpha, with two things on top:
 * <ul>
 * <li>Its moves run {@link AnnihilationAlpha#HASTE} times as fast, as they do on the server: the clip's clock is run on by that much of the time the
 * move has been going.</li>
 * <li>A pose for its eye laser: while it charges it rears back, its arms flare wide and its head lifts; while it fires it leans into the shot, the whole
 * body trembling, the arms still spread. It eases in over the charge and snaps out when the shot ends.</li>
 * </ul>
 */
public final class AlphaModel extends AnnihilationPursuerModel<AnnihilationPursuerEntity> {
    private final ModelPart base, core, upperBody, leftArm, rightArm, neck, collarBone, jaw, face;

    public AlphaModel(ModelPart root) {
        super(root);
        base = root.getChild("root");
        core = base.getChild("coreBody");
        upperBody = core.getChild("upperBody");
        leftArm = upperBody.getChild("leftUpperArm");
        rightArm = upperBody.getChild("rightUpperArm");
        neck = upperBody.getChild("neck");
        collarBone = neck.getChild("cube_r1");
        jaw = neck.getChild("jaw");
        face = jaw.getChild("face");
    }

    /** Moves {@code pose} to the head's {@code face} bone as it is posed now (what {@link AlphaParts} hangs the head's hardware from). */
    public void toFace(PoseStack pose) {
        for (ModelPart p : new ModelPart[]{base, core, upperBody, neck, jaw, face}) p.translateAndRotate(pose);
    }

    /** Moves {@code pose} to the neck column's bone as it is posed now (the collar's). */
    public void toCollar(PoseStack pose) {
        for (ModelPart p : new ModelPart[]{base, core, upperBody, neck, collarBone}) p.translateAndRotate(pose);
    }

    @Override
    public void setupAnim(AnnihilationPursuerEntity e, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        float age = ageInTicks;
        if (e.getAttackState() > 0) {
            float partial = ageInTicks - e.tickCount;
            age += (AnnihilationAlpha.HASTE - 1F) * (e.attackTicks + partial);       // a move, from its start, at HASTE times the speed
        }
        super.setupAnim(e, limbSwing, limbSwingAmount, age, netHeadYaw, headPitch);
        if (!(e instanceof AnnihilationAlpha a) || a.getLaser() == 0) return;
        float t = a.laserAge + (ageInTicks - e.tickCount);
        if (a.getLaser() == 1) {
            float k = Mth.clamp(t / 12F, 0F, 1F);
            k = k * k * (3 - 2 * k);
            pose(-0.34F * k, 0.75F * k, -0.5F * k);
        } else {
            float shake = Mth.sin(ageInTicks * 2.6F) * 0.035F;
            pose(0.14F + shake, 0.6F, 0.12F + shake);
        }
    }

    /** {@code lean}: the upper body forward (+) or back; {@code spread}: the arms out; {@code head}: the head down (+) or lifted. */
    private void pose(float lean, float spread, float head) {
        upperBody.xRot += lean;
        leftArm.zRot += spread;
        rightArm.zRot -= spread;
        jaw.xRot += head;
    }
}
