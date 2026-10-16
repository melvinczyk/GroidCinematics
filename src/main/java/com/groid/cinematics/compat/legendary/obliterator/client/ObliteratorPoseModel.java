package com.groid.cinematics.compat.legendary.obliterator.client;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.cinema.perform.Performance;
import net.miauczel.legendary_monsters.entity.AnimatedMonster.IAnimatedBoss.TheObliterator.TheObliteratorEntity;
import net.miauczel.legendary_monsters.entity.client.Model.TheObliteratorModel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.KeyframeAnimations;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import org.joml.Vector3f;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

/**
 * Legendary Monsters' Obliterator model, posable by our scenes: after its own animation has posed it, {@link ObliteratorStage} lays
 * the scene's performance on top (it is a {@link Performance.Sink}): the shell opened and closed, the arms thrown wide or levelled, the
 * whole body leaned, and any of its own clips played at a chosen time and strength. Outside our scenes it is its model, untouched.
 * Its parts are private fields of the model, found once by name (the mod's own names).
 */
public final class ObliteratorPoseModel extends TheObliteratorModel<TheObliteratorEntity> implements Performance.Sink {
    private final Map<String, ModelPart> parts = new HashMap<>();
    private final Vector3f cache = new Vector3f();

    public ObliteratorPoseModel(ModelPart root) {
        super(root);
        for (Field f : TheObliteratorModel.class.getDeclaredFields()) {
            if (f.getType() != ModelPart.class) continue;
            try {
                f.setAccessible(true);
                parts.put(f.getName(), (ModelPart) f.get(this));
            } catch (Throwable e) {
                GroidCinematics.LOG.warn("[cine] Obliterator part {} out of reach: {}", f.getName(), e.toString());
            }
        }
    }

    public ModelPart part(String name) {
        return parts.get(name);
    }

    @Override
    public void setupAnim(TheObliteratorEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        ObliteratorStage.pose(this, entity);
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
