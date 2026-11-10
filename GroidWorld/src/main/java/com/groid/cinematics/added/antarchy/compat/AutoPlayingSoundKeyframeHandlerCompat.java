package com.groid.cinematics.added.antarchy.compat;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.core.animation.AnimationController;

public final class AutoPlayingSoundKeyframeHandlerCompat {
   private AutoPlayingSoundKeyframeHandlerCompat() {
   }

   public static <A extends LivingEntity & GeoAnimatable> AnimationController.SoundKeyframeHandler<A> create() {
      return (event) -> {
         String[] parts = event.getKeyframeData().getSound().split("\\|");
         SoundEvent sound = (SoundEvent)BuiltInRegistries.SOUND_EVENT.get(new ResourceLocation(parts[0]));
         if (sound != null) {
            float volume = parts.length > 1 ? Float.parseFloat(parts[1]) : 1.0F;
            float pitch = parts.length > 2 ? Float.parseFloat(parts[2]) : 1.0F;
            A animatable = event.getAnimatable();
            animatable.level().playSound((Player)null, animatable.getX(), animatable.getY(), animatable.getZ(), sound, animatable.getSoundSource(), volume, pitch);
         }
      };
   }
}
