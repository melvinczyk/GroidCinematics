package com.groid.cinematics.compat.cataclysm.maledictus.client;

import com.github.L_Ender.cataclysm.client.animation.Maledictus_Animation;
import com.github.L_Ender.cataclysm.client.model.entity.Maledictus_Model;
import com.github.L_Ender.cataclysm.entity.InternalAnimationMonster.IABossMonsters.Maledictus.Maledictus_Entity;
import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.cinema.perform.Performance;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.KeyframeAnimations;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import org.joml.Vector3f;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

/**
 * Cataclysm's Maledictus model, posable by our scenes: after his own animation has posed him, {@link MaledictusStage} lets the
 * scene's {@link Performance} add to it (his own clips played at any moment, and poses keyed through the scene). Outside our
 * scenes it is his model, untouched. His parts are private fields of Maledictus_Model, found once by name.
 */
public final class MaledictusPoseModel extends Maledictus_Model {
    /** His walk with only the legs and the bob of his root kept: the arms, wings and head are the performance's. */
    private static final AnimationDefinition WALK_LEGS = only(Maledictus_Animation.WALK, "roots", "right_leg", "right_front_leg", "left_leg", "left_front_leg", "pelvis");

    private static AnimationDefinition only(AnimationDefinition def, String... bones) {
        java.util.Set<String> keep = java.util.Set.of(bones);
        Map<String, java.util.List<net.minecraft.client.animation.AnimationChannel>> m = new HashMap<>();
        def.boneAnimations().forEach((k, v) -> {
            if (keep.contains(k)) m.put(k, v);
        });
        return new AnimationDefinition(def.lengthInSeconds(), def.looping(), m);
    }

    private final Map<String, ModelPart> parts = new HashMap<>();
    private final Vector3f cache = new Vector3f();

    /** A performance's bones: each number adds to the bone; a clip is Cataclysm's own keyframes sampled where we say. */
    private final Performance.Sink sink = new Performance.Sink() {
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
            KeyframeAnimations.animate(MaledictusPoseModel.this, def, (long) (seconds * 1000F), weight, cache);
        }
    };

    public MaledictusPoseModel(ModelPart root) {
        super(root);
        for (Field f : Maledictus_Model.class.getDeclaredFields()) {
            if (f.getType() != ModelPart.class) continue;
            try {
                f.setAccessible(true);
                parts.put(f.getName(), (ModelPart) f.get(this));
            } catch (Throwable e) {
                GroidCinematics.LOG.warn("[cine] Maledictus part {} out of reach: {}", f.getName(), e.toString());
            }
        }
    }

    public ModelPart part(String name) {
        return parts.get(name);
    }

    /** Lays the performance, at scene time {@code time}, on top of his pose. */
    public void perform(Performance p, float time) {
        p.apply(time, sink);
    }

    /** Back to the rest pose: his own animation and head look dropped (a performance that supplies all of it). */
    public void rest() {
        root().getAllParts().forEach(ModelPart::resetPose);
    }

    /** His legs walking as far as he has walked (the entity's own limb swing); nothing above the hips. */
    public void walk(float limbSwing, float limbSwingAmount) {
        animateWalk(WALK_LEGS, limbSwing, limbSwingAmount, 1F, 4F);
    }

    @Override
    public void setupAnim(Maledictus_Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        MaledictusStage.pose(this, entity, limbSwing, limbSwingAmount);
    }
}
