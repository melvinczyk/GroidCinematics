package com.groid.cinematics.added.mebahel.draugr.util;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.groid.cinematics.added.mebahel.draugr.sound.ModSounds;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.client.Minecraft;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.client.resources.sounds.SoundInstance.Attenuation;

@OnlyIn(Dist.CLIENT)
public class ClientSoundUtil {
   private ClientSoundUtil() {
   }

   public static void startFrostTrapSound(BlockPos pos) {
      Minecraft client = Minecraft.getInstance();
      if (client != null && client.getSoundManager() != null) {
         SoundEvent sound = ModSounds.FROST_SPELL_3;

         assert client.player != null;

         client.getSoundManager().play(new SimpleSoundInstance(sound.getLocation(), SoundSource.BLOCKS, 1.0F, 1.0F, client.player.getRandom(), true, 0, Attenuation.LINEAR, (double)pos.getX() + 0.5D, (double)pos.getY() + 0.5D, (double)pos.getZ() + 0.5D, false));
      }
   }

   public static void stopFrostTrapSound(BlockPos pos) {
      Minecraft client = Minecraft.getInstance();
      if (client != null && client.getSoundManager() != null) {
         client.getSoundManager().stop(ModSounds.FROST_SPELL_3.getLocation(), SoundSource.BLOCKS);
      }
   }

   public static void stopFrostSound() {
      Minecraft client = Minecraft.getInstance();
      if (client != null && client.getSoundManager() != null) {
         client.getSoundManager().stop(ModSounds.FROST_SPELL_3.getLocation(), SoundSource.PLAYERS);
      }

   }

   public static void stopSummonSound() {
      Minecraft client = Minecraft.getInstance();
      if (client != null && client.getSoundManager() != null) {
         client.getSoundManager().stop(ModSounds.FLAME_ATRONACH_SUMMON_CHARGED.getLocation(), SoundSource.PLAYERS);
      }
   }
}
