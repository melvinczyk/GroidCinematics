package com.groid.cinematics.added.dodo.util;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;

public class CMMathUtil {

   public static Quaternionf quatFromRotationXYZ(float x, float y, float z, boolean degrees) {
      if (degrees) {
         x *= ((float)Math.PI / 180F);
         y *= ((float)Math.PI / 180F);
         z *= ((float)Math.PI / 180F);
      }

      return (new Quaternionf()).rotationXYZ(x, y, z);
   }

   public static float smin(float a, float b, float k) {
      float h = Math.max(k - Math.abs(a - b), 0.0F) / k;
      return Math.min(a, b) - h * h * k * 0.25F;
   }

}
