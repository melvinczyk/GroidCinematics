package com.groid.cinematics.added.kotm.gumborah.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.groid.cinematics.added.kotm.gumborah.BakedModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public final class ModelDraw {
   public static final int FULL_BRIGHT = 15728880;

   private ModelDraw() {
   }

   public static ResourceLocation texture(String var0) {
      return new ResourceLocation("groidcinematics", "textures/kotm/gum/entities/" + var0 + ".png");
   }

   public static void draw(BakedModel var0, Matrix4f[] var1, PoseStack var2, MultiBufferSource var3, int var4, int var5, boolean[] var6, int[] var7, int[] var8, float var9, float var10, float var11) {
      int var12 = var0.bones.length;
      boolean[] var13 = new boolean[var12];

      for(int var14 = 0; var14 < var12; ++var14) {
         BakedModel.Bone var15 = var0.bones[var14];
         var13[var14] = var6 != null && var6[var14] || var15.parent >= 0 && var13[var15.parent];
      }

      Matrix4f var29 = var2.last().pose();
      Matrix3f var30 = var2.last().normal();
      Vector3f[] var16 = new Vector3f[]{new Vector3f(), new Vector3f(), new Vector3f(), new Vector3f()};
      Vector3f var17 = new Vector3f();
      Vector3f var18 = new Vector3f();

      for(int var19 = 0; var19 < var0.textures.length; ++var19) {
         VertexConsumer var20 = null;

         for(int var21 = 0; var21 < var12; ++var21) {
            if (!var13[var21]) {
               BakedModel.Bone var22 = var0.bones[var21];
               int var23 = var8 != null && var8[var21] != 0 ? var8[var21] : var4;

               for(int var24 = 0; var24 < var22.quadTex.length; ++var24) {
                  int var25 = var7 != null && var7[var21] >= 0 ? var7[var21] : var22.quadTex[var24];
                  if (var25 == var19) {
                     if (var20 == null) {
                        var20 = var3.getBuffer(RenderType.entityCutoutNoCull(texture(var0.textures[var19])));
                     }

                     float[] var26 = var22.quadData;
                     int var27 = var24 * 20;

                     for(int var28 = 0; var28 < 4; ++var28) {
                        var1[var21].transformPosition(var26[var27 + 5 * var28], var26[var27 + 5 * var28 + 1], var26[var27 + 5 * var28 + 2], var16[var28]);
                     }

                     var16[3].sub(var16[0], var17);
                     var16[1].sub(var16[0], var18);
                     var17.cross(var18);
                     if (var17.lengthSquared() > 1.0E-12F) {
                        var17.normalize();
                     }

                     for(int var31 = 0; var31 < 4; ++var31) {
                        var20.vertex(var29, var16[var31].x, var16[var31].y, var16[var31].z).color(var9, var10, var11, 1.0F).uv(var26[var27 + 5 * var31 + 3], var26[var27 + 5 * var31 + 4]).overlayCoords(var5).uv2(var23).normal(var30, var17.x, var17.y, var17.z);
                        var20.endVertex();
                     }
                  }
               }
            }
         }
      }

   }

   public static int minBlockLight(int var0, int var1) {
      int var2 = (var0 & '\uffff') >> 4;
      return var2 >= var1 ? var0 : var0 & -65536 | var1 << 4;
   }
}
