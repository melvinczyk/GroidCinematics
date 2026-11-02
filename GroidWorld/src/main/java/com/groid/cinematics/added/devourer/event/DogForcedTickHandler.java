package com.groid.cinematics.added.devourer.event;

import com.groid.cinematics.added.devourer.entity.boss.DevourerHeadEntity;
import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

public final class DogForcedTickHandler {
    private static final Map<ResourceKey<Level>, Set<DevourerHeadEntity>> HEADS = new HashMap<ResourceKey<Level>, Set<DevourerHeadEntity>>();

    private DogForcedTickHandler() {
    }

    public static boolean hasLiveHead(ResourceKey<Level> dimension) {
        Set<DevourerHeadEntity> heads = HEADS.get(dimension);
        if (heads == null) {
            return false;
        }
        for (DevourerHeadEntity head : heads) {
            if (head.isRemoved() || !head.isAlive()) continue;
            return true;
        }
        return false;
    }

    @SubscribeEvent
    public static void onJoin(EntityJoinLevelEvent event) {
        Entity entity;
        if (event.getLevel().isClientSide || !((entity = event.getEntity()) instanceof DevourerHeadEntity)) {
            return;
        }
        DevourerHeadEntity head = (DevourerHeadEntity)entity;
        HEADS.computeIfAbsent((ResourceKey<Level>)event.getLevel().dimension(), key -> Collections.newSetFromMap(new IdentityHashMap())).add(head);
    }

    @SubscribeEvent
    public static void onLeave(EntityLeaveLevelEvent event) {
        Entity entity;
        if (event.getLevel().isClientSide || !((entity = event.getEntity()) instanceof DevourerHeadEntity)) {
            return;
        }
        DevourerHeadEntity head = (DevourerHeadEntity)entity;
        Set<DevourerHeadEntity> heads = HEADS.get(event.getLevel().dimension());
        if (heads != null) {
            heads.remove(head);
            if (heads.isEmpty()) {
                HEADS.remove(event.getLevel().dimension());
            }
        }
    }

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        Level level;
        if (event.phase != TickEvent.Phase.END || !((level = event.level) instanceof ServerLevel)) {
            return;
        }
        ServerLevel level2 = (ServerLevel)level;
        Set<DevourerHeadEntity> heads = HEADS.get(level2.dimension());
        if (heads == null || heads.isEmpty()) {
            return;
        }
        long gameTime = level2.getGameTime();
        Iterator<DevourerHeadEntity> it = heads.iterator();
        while (it.hasNext()) {
            DevourerHeadEntity head = it.next();
            if (head.isRemoved()) {
                it.remove();
                continue;
            }
            if (head.lastServerTickGameTime() == gameTime || head.isPassenger()) continue;
            level2.tickNonPassenger((Entity)head);
        }
    }
}

