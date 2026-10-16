package com.groid.cinematics.compat.cataclysm.scylla.client;

import com.github.L_Ender.cataclysm.client.model.entity.Scylla_Model;
import com.github.L_Ender.cataclysm.entity.InternalAnimationMonster.IABossMonsters.Scylla.Scylla_Entity;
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
 * Cataclysm's Scylla model, posable by our scenes: after her own animation has posed her, {@link ScyllaStage} lays the scene's
 * performance on top (it is a {@link Performance.Sink}): bones turned and moved, and any of her own animation clips played at
 * a chosen time and strength, so a held boss moves like a character in a film. Outside our scenes it is her model, untouched.
 * Her bones are private fields of Scylla_Model, found once by name (Cataclysm's own names).
 */
public final class ScyllaPoseModel extends Scylla_Model implements Performance.Sink {
    private final Map<String, ModelPart> parts = new HashMap<>();
    private final Vector3f cache = new Vector3f();

    public ScyllaPoseModel(ModelPart root) {
        super(root);
        for (Field f : Scylla_Model.class.getDeclaredFields()) {
            if (f.getType() != ModelPart.class) continue;
            try {
                f.setAccessible(true);
                parts.put(f.getName(), (ModelPart) f.get(this));
            } catch (Throwable e) {
                GroidCinematics.LOG.warn("[cine] Scylla part {} out of reach: {}", f.getName(), e.toString());
            }
        }
    }

    public ModelPart part(String name) {
        return parts.get(name);
    }

    @Override
    public void setupAnim(Scylla_Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        ScyllaStage.pose(this, entity);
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
}
