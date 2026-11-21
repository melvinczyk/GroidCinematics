package com.groid.cinematics.added.mebahel.dwarven.util;

import com.groid.cinematics.added.mebahel.dwarven.sound.DwemerBlockSoundClient;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;

/** GROID: the gear's looping sound, client side only (the original reached DwemerBlockSoundClient by reflection behind a Fabric environment check). */
public final class ClientSoundBridge {
   private ClientSoundBridge() {
   }

   public static void startLoopingBlockSound(ResourceKey<Level> worldKey, BlockPos pos, ResourceLocation soundId, float volume, float pitch) {
      DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> DwemerBlockSoundClient.startLoopingBlockSound(worldKey, pos, soundId, volume, pitch));
   }

   public static void stopLoopingBlockSound(ResourceKey<Level> worldKey, BlockPos pos) {
      DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> DwemerBlockSoundClient.stopLoopingBlockSound(worldKey, pos));
   }
}
