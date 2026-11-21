package com.groid.cinematics.added.archaion.api.client.animation;

import com.groid.cinematics.added.archaion.api.client.animation.EntityAnimationManager;
import com.groid.cinematics.added.archaion.entities.ai.ACEntity;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;

public class ACAnimation {
    private int id = -1;
    private final AnimationState state = new AnimationState();
    private final EntityAnimationManager manager;

    public ACAnimation(Entity entity) {
        this.manager = ((ACEntity)entity).getAnimationManager();
        this.manager.registerAnimation(this);
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getId() {
        return this.id;
    }

    public AnimationState getState() {
        return this.state;
    }

    public void start() {
        this.manager.startAnimation(this);
    }

    public void forceStart() {
        this.manager.forceStartAnimation(this);
    }

    public void stop() {
        this.manager.stopAnimation(this);
    }
}

