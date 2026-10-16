package com.groid.cinematics.compat.legendary.paladin.client;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.cinema.perform.Performance;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.KeyframeAnimations;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

/**
 * Legendary Monsters' Possessed Paladin model, posable by our scenes: after its own animation has posed it, {@link PaladinStage} clears
 * that and lays the scene's performance in its place (it is a {@link Performance.Sink}): the sleep slump and its breathing, the head
 * lifted from the fall, his own clips (the mod's sleep, awaken, second phase and death) played at chosen times and strengths, and the
 * ghost's open arms. Outside our scenes it is his model, untouched. His parts are private fields of the model, found once by name
 * (the mod's own names).
 */
public final class PaladinPoseModel extends net.miauczel.legendary_monsters.entity.client.Model.NewPossessedPaladinModel<net.miauczel.legendary_monsters.entity.AnimatedMonster.IAnimatedBoss.PossessedPaladin.PossessedPaladinEntity>
        implements Performance.Sink {
    private final Map<String, ModelPart> parts = new HashMap<>();
    private final Vector3f cache = new Vector3f();

    public PaladinPoseModel(ModelPart root) {
        super(root);
        for (Field f : net.miauczel.legendary_monsters.entity.client.Model.NewPossessedPaladinModel.class.getDeclaredFields()) {
            if (f.getType() != ModelPart.class) continue;
            try {
                f.setAccessible(true);
                parts.put(f.getName(), (ModelPart) f.get(this));
            } catch (Throwable e) {
                GroidCinematics.LOG.warn("[cine] Paladin part {} out of reach: {}", f.getName(), e.toString());
            }
        }
    }

    public ModelPart part(String name) {
        return parts.get(name);
    }

    @Override
    public void setupAnim(net.miauczel.legendary_monsters.entity.AnimatedMonster.IAnimatedBoss.PossessedPaladin.PossessedPaladinEntity entity,
                          float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        PaladinStage.pose(this, entity);
    }

    /** Back to the model's rest, whatever its own animation did. */
    void clear() {
        root().getAllParts().forEach(ModelPart::resetPose);
    }

    /**
     * The sleep slump, {@code w} of the way (his own sleep clip does the lying down; this is the weight of it on top): the body sunk,
     * the head turned and bowed, one arm slack out, the sword still in the other hand.
     */
    public void slump(float w) {
        if (w <= 0F) return;
        rot("body", 6F * w, 0, 0);
        rot("head", 10F * w, 22F * w, 4F * w);
        rot("leftArm", 24F * w, 0, 26F * w);
        rot("rightArm", 8F * w, 0, -12F * w);
        rot("lowerarm", -34F * w, 0, 0);
        rot("lowerarm2", -18F * w, 0, 0);
    }

    /** The mod's sleep clip folds his legs under him but leaves the body where it stood: drop him onto his knees, {@code w} of the way. */
    public void ground(float w) {
        if (w <= 0F) return;
        pos("root", 0, 9F * w, 0);
    }

    /** The breath of a sleeping man, {@code k} of the way round (a slow rise and fall of the chest). */
    public void breathe(float k) {
        float b = (float) Math.sin(k * Mth.TWO_PI);
        rot("body", 1.6F * b, 0, 0);
        pos("body", 0, 0.25F * b, 0);
        rot("head", 0.8F * b, 0, 0);
    }

    /** The head lifted from the fall, {@code w} of the way: propped on one forearm, looking at whoever killed him. */
    public void lookUp(float w) {
        if (w <= 0F) return;
        rot("body", -10F * w, 0, 0);
        rot("head", -34F * w, 0, 0);
        rot("rightArm", -46F * w, 0, 14F * w);
        rot("lowerarm2", -64F * w, 0, 0);
        rot("leftArm", 18F * w, 0, -6F * w);
    }

    /** The ghost's arms opened, {@code w} of the way: the man who was finally free of the armour's weight. */
    public void armsOpen(float w) {
        if (w <= 0F) return;
        rot("rightArm", -6F * w, 0, -78F * w);
        rot("leftArm", -6F * w, 0, 78F * w);
        rot("lowerarm", -14F * w, 0, 0);
        rot("lowerarm2", -14F * w, 0, 0);
        rot("head", -16F * w, 0, 0);
        rot("body", -6F * w, 0, 0);
    }

    /** The wings unfurled, {@code w} of the way out (the mod's own wing layer draws them from these parts). */
    public void wings(float w) {
        if (w <= 0F) return;
        rot("RightWing", -10F * w, -28F * w, -34F * w);
        rot("RightWingEdge", -6F * w, -18F * w, -22F * w);
        rot("LeftWing", -10F * w, 28F * w, 34F * w);
        rot("LeftWingEdge", -6F * w, 18F * w, 22F * w);
    }

    /** The curse's strain on him, {@code w} of the way: bowed under the weight of the entry, one hand pressed to the breastplate. */
    public void strain(float w) {
        if (w <= 0F) return;
        rot("body", 14F * w, 0, 0);
        rot("head", 22F * w, -8F * w, 0);
        rot("rightArm", 30F * w, 0, 18F * w);
        rot("lowerarm2", -70F * w, 0, 0);
        rot("leftArm", 10F * w, 0, -10F * w);
    }

    /** A blade levelled at the one he is talking to, {@code w} of the way (the sword arm out and steady). */
    public void level(String arm, float w) {
        if (w <= 0F) return;
        ModelPart a = parts.get(arm);
        if (a == null) return;
        a.xRot += -82F * w * Mth.DEG_TO_RAD;
        a.zRot += (arm.startsWith("right") ? 14F : -14F) * w * Mth.DEG_TO_RAD;
    }

    @Override
    public void rot(String bone, float x, float y, float z) {
        ModelPart p = parts.get(bone);
        if (p == null) return;
        p.xRot += x * Mth.DEG_TO_RAD;
        p.yRot += y * Mth.DEG_TO_RAD;
        p.zRot += z * Mth.DEG_TO_RAD;
    }

    @Override
    public void pos(String bone, float x, float y, float z) {
        ModelPart p = parts.get(bone);
        if (p == null) return;
        p.x += x;
        p.y += y;
        p.z += z;
    }

    @Override
    public void clip(AnimationDefinition def, float seconds, float weight) {
        KeyframeAnimations.animate(this, def, (long) (seconds * 1000F), weight, cache);
    }

    /** Where a bone of this model sits in the world once {@code at} is placed (for effects hung off his body). */
    public Vec3 boneAt(String bone, Vec3 at, float yaw) {
        ModelPart p = parts.get(bone);
        if (p == null) return at;
        double ry = Math.toRadians(yaw);
        return at.add(new Vec3(p.x, -p.y, 0).yRot((float) ry).scale(1 / 16D));
    }
}
