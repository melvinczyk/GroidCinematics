package com.groid.cinematics.added.devourer.event;

import com.groid.cinematics.added.devourer.entity.boss.DevourerHeadEntity;
import com.groid.cinematics.added.devourer.world.DevourerWorldData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

public final class DogDropsHandler {
    private DogDropsHandler() {
    }

    @SubscribeEvent
    public static void onDrops(LivingDropsEvent event) {
        ServerLevel level;
        DevourerHeadEntity head;
        Object object = event.getEntity();
        if (!(object instanceof DevourerHeadEntity) || !((object = (head = (DevourerHeadEntity)(object)).level()) instanceof ServerLevel) || (level = (ServerLevel)object).getServer() == null) {
            return;
        }
        for (ItemEntity drop : event.getDrops()) {
            drop.setGlowingTag(true);
            drop.setUnlimitedLifetime();
        }
        DevourerWorldData.get(level.getServer()).recordDevourerSlain();
    }
}

