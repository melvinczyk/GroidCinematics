package com.groid.cinematics.compat.azazel.client;

import com.groid.cinematics.compat.azazel.GemCopy;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraftforge.fml.ModList;

/**
 * A {@link GemCopy}'s swings as a player's look with Better Combat: the swing its server side began ({@link GemCopy#swingAnim}), Better
 * Combat's own animation of it, played over the length of the swing; and between swings its weapon's hold pose. Player Animator poses a
 * player's model only for players, so the copy's renderer asks here for the frame ({@link #frame}) and lays it on its model
 * ({@link #parts}) and its whole body ({@link #body}), as Player Animator does for a player. As Better Combat does: the head keeps looking
 * where it looks, the legs keep walking while it moves, a left-handed copy swings mirrored. Nothing without both mods.
 */
final class CloneAnim {
    static final boolean ON = ModList.get().isLoaded("playeranimator") && ModList.get().isLoaded("bettercombat");

    private CloneAnim() {}

    /** The pose of {@code c} this frame (an opaque frame for {@link #parts} and {@link #body}), or null for the model's own. */
    static Object frame(GemCopy c, float partial) {
        if (!ON) return null;
        try {
            return Impl.frame(c, partial);
        } catch (Throwable e) {
            return null;            // an animation library that changed under us: the vanilla arm
        }
    }

    static void parts(Object frame, PlayerModel<?> m) {
        if (frame != null) Impl.parts(frame, m);
    }

    static void body(Object frame, PoseStack ps) {
        if (frame != null) Impl.body(frame, ps);
    }

    private static final class Impl {
        /** Each animation as a copy plays it: [still, moving] (moving: the legs left to its walk). */
        private static final java.util.Map<String, java.util.Optional<dev.kosmx.playerAnim.core.data.KeyframeAnimation[]>> MADE = new java.util.HashMap<>();

        static Object frame(GemCopy c, float partial) {
            boolean moving = c.walkAnimation.speed(partial) > 0.15F;
            boolean mirror = c.getMainArm() == HumanoidArm.LEFT;
            var stack = new dev.kosmx.playerAnim.api.layered.AnimationStack();
            boolean any = false;
            float delta = partial;
            String pose = c.holdPose();
            if (!pose.isEmpty() && !c.isUsingItem()) {
                var p = anim(pose, moving);
                if (p != null) {
                    stack.addAnimLayer(1, layer(new dev.kosmx.playerAnim.api.layered.KeyframeAnimationPlayer(p, Math.max(0, p.endTick)), mirror));
                    any = true;
                }
            }
            String swing = c.swingAnim();
            float age = c.swingAge(partial), len = Math.max(1F, c.swingLength());
            if (!swing.isEmpty() && age >= 0) {
                var a = anim(swing, moving);
                if (a != null) {
                    // the whole animation over the swing, as Better Combat speeds it to the attack's cooldown
                    float t = age * a.endTick / len;
                    if (t < a.stopTick) {
                        stack.addAnimLayer(2, layer(new dev.kosmx.playerAnim.api.layered.KeyframeAnimationPlayer(a, (int) t), mirror));
                        delta = t - (int) t;
                        any = true;
                    }
                }
            }
            if (!any) return null;
            var applier = new dev.kosmx.playerAnim.impl.animation.AnimationApplier(stack);
            applier.setTickDelta(delta);
            return applier;
        }

        private static dev.kosmx.playerAnim.api.layered.IAnimation layer(dev.kosmx.playerAnim.api.layered.IAnimation a, boolean mirror) {
            return mirror ? new dev.kosmx.playerAnim.api.layered.ModifierLayer<>(a, new dev.kosmx.playerAnim.api.layered.modifier.MirrorModifier(true)) : a;
        }

        private static dev.kosmx.playerAnim.core.data.KeyframeAnimation anim(String name, boolean moving) {
            var made = MADE.computeIfAbsent(name, k -> {
                var base = net.bettercombat.client.animation.AnimationRegistry.animations.get(k);
                if (base == null) return java.util.Optional.empty();
                var out = new dev.kosmx.playerAnim.core.data.KeyframeAnimation[2];
                for (int i = 0; i < 2; i++) {
                    var b = base.mutableCopy();
                    b.torso.fullyEnablePart(true);
                    b.head.pitch.setEnabled(false);
                    if (i == 1) {
                        b.rightLeg.setEnabled(false);
                        b.leftLeg.setEnabled(false);
                    }
                    out[i] = b.build();
                }
                return java.util.Optional.of(out);
            });
            return made.map(a -> a[moving ? 1 : 0]).orElse(null);
        }

        static void parts(Object frame, PlayerModel<?> m) {
            var f = (dev.kosmx.playerAnim.impl.animation.AnimationApplier) frame;
            f.updatePart("head", m.head);
            f.updatePart("leftArm", m.leftArm);
            f.updatePart("rightArm", m.rightArm);
            f.updatePart("leftLeg", m.leftLeg);
            f.updatePart("rightLeg", m.rightLeg);
            f.updatePart("torso", m.body);
            m.hat.copyFrom(m.head);
            m.jacket.copyFrom(m.body);
            m.leftSleeve.copyFrom(m.leftArm);
            m.rightSleeve.copyFrom(m.rightArm);
            m.leftPants.copyFrom(m.leftLeg);
            m.rightPants.copyFrom(m.rightLeg);
        }

        /** The whole body turned and moved (a spin, a lunge), about its middle, as Player Animator turns a player's. */
        static void body(Object frame, PoseStack ps) {
            var f = (dev.kosmx.playerAnim.impl.animation.AnimationApplier) frame;
            var pos = f.get3DTransform("body", dev.kosmx.playerAnim.api.TransformType.POSITION, dev.kosmx.playerAnim.core.util.Vec3f.ZERO);
            ps.translate(pos.getX(), pos.getY() + 0.7, pos.getZ());
            var rot = f.get3DTransform("body", dev.kosmx.playerAnim.api.TransformType.ROTATION, dev.kosmx.playerAnim.core.util.Vec3f.ZERO);
            ps.mulPose(com.mojang.math.Axis.ZP.rotation(rot.getZ()));
            ps.mulPose(com.mojang.math.Axis.YP.rotation(rot.getY()));
            ps.mulPose(com.mojang.math.Axis.XP.rotation(rot.getX()));
            ps.translate(0, -0.7, 0);
        }
    }
}
