/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.world.entity.item.ItemEntity
 *  net.minecraftforge.event.entity.living.LivingDropsEvent
 *  net.minecraftforge.eventbus.api.EventPriority
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber$Bus
 */
package com.groid.cinematics.added.exomech;

import com.groid.cinematics.added.exomech.MechEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid="groidcinematics", bus=Mod.EventBusSubscriber.Bus.FORGE)
public final class BossLootEvents {
    private BossLootEvents() {
    }

    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void glow(LivingDropsEvent event) {
        if (!(event.getEntity() instanceof MechEntity) || event.getEntity().level().isClientSide) {
            return;
        }
        for (ItemEntity drop : event.getDrops()) {
            BossLootEvents.applyGlow(drop);
        }
    }

    static void applyGlow(ItemEntity drop) {
        if (drop.level().isClientSide) {
            return;
        }
        drop.setGlowingTag(true);
    }
}

