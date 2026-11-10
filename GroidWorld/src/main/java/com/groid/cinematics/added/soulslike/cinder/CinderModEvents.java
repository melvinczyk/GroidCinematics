package com.groid.cinematics.added.soulslike.cinder;

import net.minecraft.world.entity.EntityType;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;

public final class CinderModEvents {
   @SubscribeEvent
   public static void attributes(EntityAttributeCreationEvent event) {
      event.put((EntityType)CinderRegistry.SOUL_OF_CINDER.get(), CinderBossEntity.createCinderAttributes().build());
      event.put((EntityType)CinderRegistry.MELKOR.get(), CinderBossEntity.createCinderAttributes().build());
      event.put((EntityType)CinderRegistry.ABYSS_WATCHER.get(), CinderBossEntity.createCinderAttributes().build());
      event.put((EntityType)CinderRegistry.LOTHRIC.get(), CinderBossEntity.createCinderAttributes().build());
   }
}
