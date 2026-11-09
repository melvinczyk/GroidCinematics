package com.groid.cinematics.added.kotm.gumborah;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public final class GumBeamSound {
   private GumBeamSound() {
   }

   public static void fire(KingGumborahEntity var0, String var1, float var2) {
      try {
         Level var3 = var0.level();
         SoundEvent var4 = GumborahReg.sound(var1);
         if (var3 == null || var4 == null) {
            return;
         }

         int var5 = 1;

         try {
            int[] var6 = var0.beamHeads();
            if (var6 != null && var6.length > 0) {
               var5 = Math.min(3, var6.length);
            }
         } catch (RuntimeException var9) {
         }

         float[] var11 = var5 == 1 ? new float[]{1.0F} : (var5 == 2 ? new float[]{0.96F, 1.05F} : new float[]{0.93F, 1.0F, 1.07F});
         float var7 = var5 == 1 ? var2 : var2 * 0.85F;

         for(int var8 = 0; var8 < var5; ++var8) {
            var3.playSound((Player)null, var0.getX(), var0.getY(), var0.getZ(), var4, SoundSource.HOSTILE, var7, var11[var8]);
         }
      } catch (RuntimeException var10) {
      }

   }
}
