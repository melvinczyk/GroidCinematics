package com.groid.cinematics.added.archaion.api.client.animation;

import com.groid.cinematics.added.archaion.api.client.animation.ACAnimation;
import com.groid.cinematics.added.archaion.network.ACNetwork;
import com.groid.cinematics.added.archaion.network.s2c.ManageAnimationStatePacket;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.world.entity.Entity;

public class EntityAnimationManager {
    public final Int2ObjectOpenHashMap<ACAnimation> animationMap = new Int2ObjectOpenHashMap();
    public final Entity entity;
    private int registeringId;

    public EntityAnimationManager(Entity entity) {
        this.entity = entity;
    }

    public void registerAnimation(ACAnimation animation) {
        animation.setId(this.registeringId++);
        if (this.entity.level().isClientSide()) {
            this.animationMap.put(animation.getId(), animation);
        }
    }

    public void startAnimation(ACAnimation animation) {
        if (!this.entity.level().isClientSide()) {
            ACNetwork.sendToAll(new ManageAnimationStatePacket(this.entity.getId(), animation.getId(), ManageAnimationStatePacket.Action.START));
        } else {
            animation.getState().startIfStopped(this.entity.tickCount);
        }
    }

    public void forceStartAnimation(ACAnimation animation) {
        if (!this.entity.level().isClientSide()) {
            ACNetwork.sendToAll(new ManageAnimationStatePacket(this.entity.getId(), animation.getId(), ManageAnimationStatePacket.Action.FORCE_START));
        } else {
            animation.getState().start(this.entity.tickCount);
        }
    }

    public void stopAnimation(ACAnimation animation) {
        if (!this.entity.level().isClientSide()) {
            ACNetwork.sendToAll(new ManageAnimationStatePacket(this.entity.getId(), animation.getId(), ManageAnimationStatePacket.Action.STOP));
        } else {
            animation.getState().stop();
        }
    }

    public ACAnimation getAnimation(int id) {
        return (ACAnimation)this.animationMap.get(id);
    }

    public Int2ObjectOpenHashMap<ACAnimation> getAnimationMap() {
        return this.animationMap;
    }
}

