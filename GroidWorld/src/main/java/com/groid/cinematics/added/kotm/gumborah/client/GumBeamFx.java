package com.groid.cinematics.added.kotm.gumborah.client;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public final class GumBeamFx {
   static final float BACK = 13.0F;
   static final double STRAIGHT_COS = Math.cos(Math.toRadians(18.0D));
   static final int SEGMENTS = 14;
   static int head;
   static float[][] mouthLocal;
   static Method beam;
   static Field mats;
   static Field heads;
   static boolean broken;

   private GumBeamFx() {
   }

   public static float[] mouth(int var0) {
      head = var0;

      try {
         if (mouthLocal == null) {
            Field var1 = Class.forName("com.groid.cinematics.added.kotm.gumborah.KingGumborahEntity").getField("MOUTH_LOCAL");
            mouthLocal = (float[][])var1.get((Object)null);
         }

         float[] var3 = mouthLocal[var0];
         return new float[]{var3[0], var3[1], var3[2] + 13.0F};
      } catch (Throwable var2) {
         return mouthLocal != null ? mouthLocal[var0] : new float[3];
      }
   }

   public static void beam(Object var0, Object var1, Object var2, Object var3, Vector3f var4, Vector3f var5, float var6, float var7) {
      try {
         if (beam == null) {
            setup(var0.getClass());
         }

         Vector3f var8 = facing(var0);
         Vector3f var9 = (new Vector3f(var5)).sub(var4);
         float var10 = var9.length();
         if (broken || var8 == null || var10 < 0.001F || (double)(new Vector3f(var9)).mul(1.0F / var10).dot(var8) >= STRAIGHT_COS) {
            call(var0, var1, var2, var3, var4, var5, var6, var7);
            return;
         }

         Vector3f var11 = (new Vector3f(var4)).add((new Vector3f(var8)).mul(var10 * 0.45F));
         Vector3f var12 = new Vector3f(var4);

         for(int var13 = 1; var13 <= 14; ++var13) {
            float var14 = (float)var13 / 14.0F;
            float var15 = (1.0F - var14) * (1.0F - var14);
            float var16 = 2.0F * (1.0F - var14) * var14;
            float var17 = var14 * var14;
            Vector3f var18 = (new Vector3f(var4)).mul(var15).add((new Vector3f(var11)).mul(var16)).add((new Vector3f(var5)).mul(var17));
            call(var0, var1, var2, var3, new Vector3f(var12), new Vector3f(var18), var6, var7);
            var12 = var18;
         }
      } catch (Throwable var20) {
         broken = true;

         try {
            call(var0, var1, var2, var3, var4, var5, var6, var7);
         } catch (Throwable var19) {
         }
      }

   }

   static void setup(Class<?> var0) throws Exception {
      for(Object var4 : var0.getDeclaredMethods()) {
         if (((Method)var4).getName().equals("beam") && ((Method)var4).getParameterCount() == 7) {
            ((Method)var4).setAccessible(true);
            beam = (Method)var4;
         }
      }

      mats = var0.getDeclaredField("mats");
      mats.setAccessible(true);
      heads = var0.getDeclaredField("heads");
      heads.setAccessible(true);
      if (beam == null) {
         throw new IllegalStateException("beam");
      }
   }

   static Vector3f facing(Object var0) throws Exception {
      Matrix4f[] var1 = (Matrix4f[])mats.get(var0);
      int[] var2 = (int[])heads.get(var0);
      if (var1 != null && var2 != null && head >= 0 && head < var2.length) {
         int var3 = var2[head];
         if (var3 >= 0 && var3 < var1.length && var1[var3] != null) {
            Vector3f var4 = var1[var3].transformDirection(new Vector3f(0.0F, 0.0F, -1.0F));
            return var4.length() < 1.0E-4F ? null : var4.normalize();
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   static void call(Object var0, Object var1, Object var2, Object var3, Vector3f var4, Vector3f var5, float var6, float var7) throws Exception {
      beam.invoke(var0, var1, var2, var3, var4, var5, var6, var7);
   }
}
