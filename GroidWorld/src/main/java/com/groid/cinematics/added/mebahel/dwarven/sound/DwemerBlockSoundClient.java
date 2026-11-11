package com.groid.cinematics.added.mebahel.dwarven.sound;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.client.resources.sounds.AbstractSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.world.level.Level;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.Minecraft;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.client.resources.sounds.SoundInstance.Attenuation;

@OnlyIn(Dist.CLIENT)
public final class DwemerBlockSoundClient {
   private static final Map<DwemerBlockSoundClient.Key, DwemerBlockSoundClient.LoopingBlockSoundInstance> ACTIVE = new HashMap();

   private DwemerBlockSoundClient() {
   }

   public static void startLoopingBlockSound(ResourceKey<Level> worldKey, BlockPos pos, ResourceLocation soundId, float volume, float pitch) {
      Minecraft client = Minecraft.getInstance();
      if (client != null && client.level != null && client.getSoundManager() != null) {
         if (Objects.equals(client.level.dimension(), worldKey)) {
            DwemerBlockSoundClient.Key key = new DwemerBlockSoundClient.Key(worldKey, pos);
            DwemerBlockSoundClient.LoopingBlockSoundInstance existing = (DwemerBlockSoundClient.LoopingBlockSoundInstance)ACTIVE.get(key);
            if (existing != null) {
               if (!existing.isStopped()) {
                  return;
               }

               ACTIVE.remove(key);
            }

            SoundEvent soundEvent = (SoundEvent)BuiltInRegistries.SOUND_EVENT.get(soundId);
            if (soundEvent != null) {
               DwemerBlockSoundClient.LoopingBlockSoundInstance sound = new DwemerBlockSoundClient.LoopingBlockSoundInstance(soundEvent, pos, volume, pitch);
               ACTIVE.put(key, sound);
               client.getSoundManager().play(sound);
            }
         }
      }
   }

   public static void stopLoopingBlockSound(ResourceKey<Level> worldKey, BlockPos pos) {
      Minecraft client = Minecraft.getInstance();
      if (client != null && client.getSoundManager() != null) {
         DwemerBlockSoundClient.Key key = new DwemerBlockSoundClient.Key(worldKey, pos);
         DwemerBlockSoundClient.LoopingBlockSoundInstance sound = (DwemerBlockSoundClient.LoopingBlockSoundInstance)ACTIVE.remove(key);
         if (sound != null) {
            sound.stopLoop();
            client.getSoundManager().stop(sound);
         }

      }
   }

   @OnlyIn(Dist.CLIENT)
   private static record Key(ResourceKey<Level> worldKey, BlockPos pos) {
      private Key {
         pos = pos.immutable();
      }
   }

   @OnlyIn(Dist.CLIENT)
   private static class LoopingBlockSoundInstance extends AbstractSoundInstance {
      private boolean stopped = false;

      protected LoopingBlockSoundInstance(SoundEvent soundEvent, BlockPos pos, float volume, float pitch) {
         super(soundEvent, SoundSource.BLOCKS, SoundInstance.createUnseededRandom());
         this.looping = true;
         this.delay = 0;
         this.volume = volume;
         this.pitch = pitch;
         this.x = (double)pos.getX() + 0.5D;
         this.y = (double)pos.getY() + 0.5D;
         this.z = (double)pos.getZ() + 0.5D;
         this.attenuation = Attenuation.LINEAR;
         this.relative = false;
      }

      public void stopLoop() {
         this.stopped = true;
      }

      public boolean isStopped() {
         return this.stopped;
      }
   }
}
