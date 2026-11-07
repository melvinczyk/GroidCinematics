package com.groid.cinematics.added.kotm.gumborah.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.groid.cinematics.added.kotm.gumborah.BakedModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public final class GumGlow {
   public static final ResourceLocation RED = new ResourceLocation("groidcinematics", "textures/kotm/gum/entities/king_gumborah_glow_red.png");
   public static final ResourceLocation BLUE = new ResourceLocation("groidcinematics", "textures/kotm/gum/entities/king_gumborah_glow_blue.png");
   public static final ResourceLocation EYES = new ResourceLocation("groidcinematics", "textures/kotm/gum/entities/king_gumborah_glow_eyes.png");
   static final String[] TECH_BONES = new String[]{"chest", "lower_body", "upper_body", "magnetic_ring2", "magnetic_ring3", "tail6"};
   static final String[] EYE_BONES = new String[]{"head", "left_head", "right_head"};
   static final float LIFT = 0.08F;
   private static boolean[] techMask;
   private static boolean[] eyeMask;

   private GumGlow() {
   }

   private static boolean[] mask(BakedModel var0, String[] var1) {
      boolean[] var2 = new boolean[var0.bones.length];

      for(Object var6 : var1) {
         int var7 = var0.bone((String)var6);
         if (var7 >= 0) {
            var2[var7] = true;
         }
      }

      return var2;
   }

   public static void render(BakedModel var0, Matrix4f[] var1, PoseStack var2, MultiBufferSource var3, float var4, float var5, float var6) {
      if (!(var6 <= 0.01F)) {
         if (techMask == null || techMask.length != var0.bones.length) {
            techMask = mask(var0, TECH_BONES);
            eyeMask = mask(var0, EYE_BONES);
         }

         float var7 = ((float)Math.sin((double)(var4 * 0.1F)) * 0.5F + 0.5F) * var6;
         float var8 = ((float)Math.cos((double)(var4 * 0.1F)) * 0.5F + 0.5F) * var6;
         if (var7 > 0.01F) {
            pass(var0, var1, var2, var3, BLUE, var7, techMask);
         }

         if (var8 > 0.01F) {
            pass(var0, var1, var2, var3, RED, var8, techMask);
         }

         float var9 = var5 * var6;
         if (var9 > 0.01F) {
            pass(var0, var1, var2, var3, EYES, var9, eyeMask);
         }

      }
   }

   static void pass(BakedModel var0, Matrix4f[] var1, PoseStack var2, MultiBufferSource var3, ResourceLocation var4, float var5, boolean[] var6) {
      VertexConsumer var7 = var3.getBuffer(RenderType.eyes(var4));
      Matrix4f var8 = var2.last().pose();
      Matrix3f var9 = var2.last().normal();
      Vector3f[] var10 = new Vector3f[]{new Vector3f(), new Vector3f(), new Vector3f(), new Vector3f()};
      Vector3f var11 = new Vector3f();
      Vector3f var12 = new Vector3f();

      for(int var13 = 0; var13 < var0.bones.length; ++var13) {
         if (var6[var13]) {
            BakedModel.Bone var14 = var0.bones[var13];
            float[] var15 = var14.quadData;

            for(int var16 = 0; var16 < var14.quadTex.length; ++var16) {
               int var17 = var16 * 20;

               for(int var18 = 0; var18 < 4; ++var18) {
                  var1[var13].transformPosition(var15[var17 + 5 * var18], var15[var17 + 5 * var18 + 1], var15[var17 + 5 * var18 + 2], var10[var18]);
               }

               var10[3].sub(var10[0], var11);
               var10[1].sub(var10[0], var12);
               var11.cross(var12);
               if (!(var11.lengthSquared() < 1.0E-12F)) {
                  var11.normalize();

                  for(int var25 = 0; var25 < 2; ++var25) {
                     float var19 = var25 == 0 ? -1.0F : 1.0F;
                     float var20 = var11.x * var19 * 0.08F;
                     float var21 = var11.y * var19 * 0.08F;
                     float var22 = var11.z * var19 * 0.08F;

                     for(int var23 = 0; var23 < 4; ++var23) {
                        int var24 = var25 == 0 ? var23 : 3 - var23;
                        var7.vertex(var8, var10[var24].x + var20, var10[var24].y + var21, var10[var24].z + var22).color(var5, var5, var5, 1.0F).uv(var15[var17 + 5 * var24 + 3], var15[var17 + 5 * var24 + 4]).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(15728880).normal(var9, var11.x * var19, var11.y * var19, var11.z * var19);
                        var7.endVertex();
                     }
                  }
               }
            }
         }
      }

   }
}
