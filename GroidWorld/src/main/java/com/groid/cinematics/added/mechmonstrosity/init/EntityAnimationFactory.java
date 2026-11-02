package com.groid.cinematics.added.mechmonstrosity.init;

import com.groid.cinematics.added.mechmonstrosity.entity.MechMonstrosityEntity;
import com.groid.cinematics.added.mechmonstrosity.entity.RocketEntity;
import com.groid.cinematics.added.mechmonstrosity.entity.MBA05Entity;
import com.groid.cinematics.added.mechmonstrosity.entity.MBA14Entity;
import com.groid.cinematics.added.mechmonstrosity.entity.MechMonstrosity02Entity;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class EntityAnimationFactory {
    @SubscribeEvent
    public static void onEntityTick(LivingEvent.LivingTickEvent event) {
        if (event == null || event.getEntity() == null) return;
        if (event.getEntity() instanceof MechMonstrosityEntity syncable) {
            String animation = syncable.getSyncedAnimation();
            if (!animation.equals("undefined")) {
                syncable.setAnimation("undefined");
                syncable.animationprocedure = animation;
            }
        }
        if (event.getEntity() instanceof RocketEntity syncable) {
            String animation = syncable.getSyncedAnimation();
            if (!animation.equals("undefined")) {
                syncable.setAnimation("undefined");
                syncable.animationprocedure = animation;
            }
        }
        if (event.getEntity() instanceof MBA05Entity syncable) {
            String animation = syncable.getSyncedAnimation();
            if (!animation.equals("undefined")) {
                syncable.setAnimation("undefined");
                syncable.animationprocedure = animation;
            }
        }
        if (event.getEntity() instanceof MBA14Entity syncable) {
            String animation = syncable.getSyncedAnimation();
            if (!animation.equals("undefined")) {
                syncable.setAnimation("undefined");
                syncable.animationprocedure = animation;
            }
        }
        if (event.getEntity() instanceof MechMonstrosity02Entity syncable) {
            String animation = syncable.getSyncedAnimation();
            if (!animation.equals("undefined")) {
                syncable.setAnimation("undefined");
                syncable.animationprocedure = animation;
            }
        }
    }
}
