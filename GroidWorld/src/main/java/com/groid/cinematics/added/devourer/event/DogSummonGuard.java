package com.groid.cinematics.added.devourer.event;

import com.groid.cinematics.added.devourer.entity.CosmicWormRitualEntity;
import com.groid.cinematics.added.devourer.event.DogForcedTickHandler;
import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Set;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

public final class DogSummonGuard {
    private static final Map<ResourceKey<Level>, Set<CosmicWormRitualEntity>> RITUALS = new HashMap<ResourceKey<Level>, Set<CosmicWormRitualEntity>>();

    private DogSummonGuard() {
    }

    public static boolean summonInProgress(Level level) {
        return DogForcedTickHandler.hasLiveHead((ResourceKey<Level>)level.dimension()) || DogSummonGuard.ritualRunning(level);
    }

    private static boolean ritualRunning(Level level) {
        Set<CosmicWormRitualEntity> rituals = RITUALS.get(level.dimension());
        if (rituals == null) {
            return false;
        }
        for (CosmicWormRitualEntity ritual : rituals) {
            if (ritual.isRemoved()) continue;
            return true;
        }
        return false;
    }

    @SubscribeEvent
    public static void onJoin(EntityJoinLevelEvent event) {
        Entity entity;
        if (event.getLevel().isClientSide || !((entity = event.getEntity()) instanceof CosmicWormRitualEntity)) {
            return;
        }
        CosmicWormRitualEntity ritual = (CosmicWormRitualEntity)entity;
        RITUALS.computeIfAbsent((ResourceKey<Level>)event.getLevel().dimension(), key -> Collections.newSetFromMap(new IdentityHashMap())).add(ritual);
    }

    @SubscribeEvent
    public static void onLeave(EntityLeaveLevelEvent event) {
        Entity entity;
        if (event.getLevel().isClientSide || !((entity = event.getEntity()) instanceof CosmicWormRitualEntity)) {
            return;
        }
        CosmicWormRitualEntity ritual = (CosmicWormRitualEntity)entity;
        Set<CosmicWormRitualEntity> rituals = RITUALS.get(event.getLevel().dimension());
        if (rituals != null) {
            rituals.remove(ritual);
            if (rituals.isEmpty()) {
                RITUALS.remove(event.getLevel().dimension());
            }
        }
    }
}

