package com.groid.cinematics.added.archaion.client.models;

import com.groid.cinematics.added.archaion.client.animations.ClientAnimationRegistry;
import com.groid.cinematics.added.archaion.entities.ai.ACEntity;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.KeyframeAnimations;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Vector3f;

public abstract class ACHierarchicalModel<E extends LivingEntity>
extends HierarchicalModel<E> {
    private static final Vector3f ANIMATION_VECTOR_CACHE = new Vector3f();
    private final ModelPart root;

    protected ACHierarchicalModel(ModelPart root) {
        this.root = root;
    }

    public ModelPart root() {
        return this.root;
    }

    public void animateManager(E entity, float ageInTicks) {
        ((ACEntity)entity).getAnimationManager().getAnimationMap().forEach((id, animation) -> {
            AnimationDefinition definition = ClientAnimationRegistry.get(entity.getType(), id);
            if (definition != null) {
                AnimationState state = animation.getState();
                if (state.isStarted() && !definition.looping() && (float)state.getAccumulatedTime() / 1000.0f >= definition.lengthInSeconds()) {
                    state.stop();
                }
                this.animate(state, definition, ageInTicks);
            }
        });
    }

    protected void animateScaled(AnimationDefinition animationDefinition, float ageInTicks, float speed, float scale) {
        long i = (long)(ageInTicks * 50.0f * speed);
        float f = Math.max(0.0f, scale);
        KeyframeAnimations.animate((HierarchicalModel)this, (AnimationDefinition)animationDefinition, (long)i, (float)f, (Vector3f)ANIMATION_VECTOR_CACHE);
    }
}

