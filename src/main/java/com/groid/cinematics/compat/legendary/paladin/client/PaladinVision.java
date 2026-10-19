package com.groid.cinematics.compat.legendary.paladin.client;

import com.groid.cinematics.cinema.fx.Ghost;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.miauczel.legendary_monsters.entity.AnimatedMonster.Animations.PossessedArmor.PossessedPaladin.PossessedPaladinAnimations4;

import java.util.function.Consumer;

import static com.groid.cinematics.compat.legendary.paladin.client.PaladinFx.col;

/**
 * Orion drawn for another mod's scene (Helvar's Warden): the man in his true skin (the mod's paladin_of_justice) and the possessed armour
 * the curse leaves of him, posed by us, translucent. Only loaded with Legendary Monsters.
 */
public final class PaladinVision {
    private PaladinVision() {}

    /** His neck over his feet (blocks): where a hand at his throat holds him from. */
    public static final double NECK = 2.35;

    /**
     * Orion with his feet at {@code p} facing {@code face}: {@code justice} how much of him is still the man (the rest is the possessed
     * armour), each in its own tint, {@code alpha} how present he is. {@code held} hung by the throat (head back, hands up at the wrist),
     * {@code squirm} how hard he fights it, {@code limp} gone slack, {@code kneel} dropped to his knees (the kneel the player found him in).
     */
    public static void draw(Vec3 p, float face, float justice, int manRgb, int armourRgb, float alpha, float held, float squirm, float limp, float kneel,
                            float time, PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, float partial) {
        if (alpha <= 0.01F) return;
        Consumer<PaladinPoseModel> pose = m -> pose(m, held, squirm, limp, kneel, time);
        if (justice > 0.01F) PaladinActors.orion("warden_man", p, face, col(manRgb, Math.min(1F, 1.2F * alpha * justice)), pose, ps, buffers, cam, partial);
        if (justice < 0.99F) {
            Entity g = Ghost.actor(PaladinActors.PALADIN, "warden_armour");
            if (g == null) return;
            if (g.hasCustomName()) g.setCustomName(null);
            PaladinStage.echo(g, pose);
            try {
                Ghost.draw(g, p, face, 1F, col(armourRgb, Math.min(1F, 1.2F * alpha * (1F - justice))), ps, buffers, cam, partial, null, false, false, 0F, true);
            } finally {
                PaladinStage.endEcho();
            }
        }
    }

    private static void pose(PaladinPoseModel m, float held, float squirm, float limp, float kneel, float time) {
        float h = held * (1F - kneel);
        float fight = squirm * h;
        float slack = limp * h;
        float s1 = Mth.sin(time * 0.95F), s2 = Mth.sin(time * 1.41F + 1.3F), s3 = Mth.sin(time * 0.63F + 2.2F);
        if (h > 0.01F) {
            // hung by the throat: head forced back, both hands up at the wrist that holds him; kicking, twisting, clawing
            float up = 1F - 0.85F * limp;
            m.rot("head", -30F * h * up + 34F * slack + 8F * fight * s2, 12F * fight * s1, 6F * fight * s3);
            m.rot("body", -6F * h * up + 6F * fight * s3, 14F * fight * s2, 7F * fight * s1);
            m.rot("rightArm", (-150F + 14F * fight * s1) * h * up + 8F * slack, 0, (18F + 10F * fight * s2) * h * up + 6F * slack);
            m.rot("leftArm", (-150F - 14F * fight * s2) * h * up + 8F * slack, 0, (-18F - 10F * fight * s1) * h * up - 6F * slack);
            m.rot("lowerarm", -40F * h * up + 18F * fight * s3, 0, 0);
            m.rot("lowerarm2", -40F * h * up - 18F * fight * s1, 0, 0);
            m.rot("rightLeg", 38F * fight * s1 + 6F * slack, 0, 4F * h);
            m.rot("leftLeg", -38F * fight * s2 + 4F * slack, 0, -4F * h);
            m.rot("lowerlegright", 34F * fight * Math.max(0F, s2) + 10F * slack, 0, 0);
            m.rot("lowerleg", 34F * fight * Math.max(0F, s1) + 8F * slack, 0, 0);
        }
        if (kneel > 0.01F) {
            m.clip(PossessedPaladinAnimations4.sleep, (time % 120F) / 20F, kneel);
            m.ground(kneel);
            m.slump(0.6F * kneel);
        }
    }
}
