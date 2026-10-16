package com.groid.cinematics.compat.hadean.client;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.cinema.perform.Performance;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import org.joml.Vector3f;
import vzling.hadean.breathe.client.model.entity.HadeanEnforcerEntityModel;
import vzling.hadean.breathe.entity.mob.boss.HadeanEnforcerEntity;
import vzling.lib.client.model.animation.KeyframeAnimations;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

/**
 * Hadean Breathe's Enforcer model, posable by our scenes: after its own animation has posed it, {@link HadeanStage} clears that and lays
 * the scene's performance in its place (it is a {@link Performance.Sink}): the kneel, the lifted head, the clips of his own animations
 * (his spawn, his death) played at chosen times and strengths. Outside our scenes it is his model, untouched. His parts are private
 * fields of the model, found once by name (the mod's own names).
 */
public final class HadeanPoseModel extends HadeanEnforcerEntityModel<HadeanEnforcerEntity> implements Performance.Sink {
    private final Map<String, ModelPart> parts = new HashMap<>();
    private final Vector3f cache = new Vector3f();

    public HadeanPoseModel(ModelPart root) {
        super(root);
        for (Field f : HadeanEnforcerEntityModel.class.getDeclaredFields()) {
            if (f.getType() != ModelPart.class) continue;
            try {
                f.setAccessible(true);
                parts.put(f.getName(), (ModelPart) f.get(this));
            } catch (Throwable e) {
                GroidCinematics.LOG.warn("[cine] Enforcer part {} out of reach: {}", f.getName(), e.toString());
            }
        }
    }

    public ModelPart part(String name) {
        return parts.get(name);
    }

    @Override
    public void setupAnim(HadeanEnforcerEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        HadeanStage.pose(this, entity);
    }

    /**
     * The knight's kneel, {@code w} of the way (designed in Blockbench, tools/bb_pose.py ... hadean): one knee down, one up, the body bowed, the
     * head down. His own spawn clip keeps the upper body scaled away until its last seconds, so the kneel is ours.
     */
    public void kneel(float w) {
        if (w <= 0F) return;
        pos("entity", 0, 7F * w, 0);
        rot("left_leg", -70F * w, -4F * w, 0);
        rot("right_leg", 20F * w, 4F * w, 0);
        pos("right_leg", 0, 0, 3F * w);
        rot("body", 18F * w, 0, 0);
        rot("head", 36F * w, 0, 0);
        rot("left_arm", 30F * w, 0, 0);
        rot("right_arm", -30F * w, 0, 8F * w);
    }

    /** Back to the model's rest, whatever its own animation did. */
    void clear() {
        root().getAllParts().forEach(ModelPart::resetPose);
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

    /** Dev: the part tree and rest pose, logged once. */
    public void dump() {
        try {
            Field ch = ModelPart.class.getDeclaredField("children");
            ch.setAccessible(true);
            dump(root(), "root", "", ch);
        } catch (Throwable e) {
            GroidCinematics.LOG.warn("[cine] cannot dump the Enforcer model", e);
        }
    }

    @SuppressWarnings("unchecked")
    private void dump(ModelPart p, String name, String ind, Field ch) throws Exception {
        GroidCinematics.LOG.info("[cine] enforcer part {}{} at ({}, {}, {}) rot ({}, {}, {})", ind, name, p.x, p.y, p.z,
                Math.toDegrees(p.xRot), Math.toDegrees(p.yRot), Math.toDegrees(p.zRot));
        for (var e : ((Map<String, ModelPart>) ch.get(p)).entrySet()) dump(e.getValue(), e.getKey(), ind + "  ", ch);
    }
}
