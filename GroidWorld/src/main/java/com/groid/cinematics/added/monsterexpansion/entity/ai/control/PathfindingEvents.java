package com.groid.cinematics.added.monsterexpansion.entity.ai.control;

import net.minecraft.world.level.Level;
import net.minecraftforge.event.level.ChunkEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;

@EventBusSubscriber(
   bus = Bus.FORGE
)
public class PathfindingEvents {
   public PathfindingEvents() {
   }

   @SubscribeEvent
   public static void onChunkLoad(ChunkEvent.Load event) {
      if (!event.getLevel().isClientSide()) {
         PathfindingCore.getInstance().onChunkLoadOrUpdate((Level)event.getLevel(), event.getChunk());
      }

   }

   @SubscribeEvent
   public static void onChunkUnload(ChunkEvent.Unload event) {
      if (!event.getLevel().isClientSide()) {
         PathfindingCore.getInstance().onChunkUnload(event.getChunk().getPos());
      }

   }
}
