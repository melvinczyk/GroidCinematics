package com.groid.cinematics.added.infinitygolem.init;

import com.groid.cinematics.added.infinitygolem.entity.InfinityGolemEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

public class EntityAnimationFactory {
    @SubscribeEvent
    public static void onEntityTick(LivingEvent.LivingTickEvent event) {
        InfinityGolemEntity syncable;
        String animation;
        LivingEntity livingEntity;
        if (event != null && event.getEntity() != null && (livingEntity = event.getEntity()) instanceof InfinityGolemEntity && !(animation = (syncable = (InfinityGolemEntity)livingEntity).getSyncedAnimation()).equals("undefined")) {
            syncable.setAnimation("undefined");
            syncable.animationprocedure = animation;
        }
    }
}

