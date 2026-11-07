package com.groid.cinematics.added.kotm.gumborah;

import java.util.Iterator;
import com.google.gson.JsonElement;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public final class BakedModel {
   public final String[] textures;
   public final BakedModel.Bone[] bones;
   public final Map<String, BakedModel.Anim> anims = new HashMap<>();
   private static final Map<String, BakedModel> CACHE = new HashMap();

   public static synchronized BakedModel get(String var0) {
      BakedModel var1 = (BakedModel)CACHE.get(var0);
      if (var1 == null) {
         String var2 = "assets/groidcinematics/kotm_gum_models/" + var0 + ".json";
         InputStream var3 = BakedModel.class.getResourceAsStream("/" + var2);
         if (var3 == null && BakedModel.class.getClassLoader() != null) {
            var3 = BakedModel.class.getClassLoader().getResourceAsStream(var2);
         }

         if (var3 == null) {
            var3 = Thread.currentThread().getContextClassLoader().getResourceAsStream(var2);
         }

         try {
            InputStream var4 = var3;

            try {
               if (var4 == null) {
                  throw new IllegalStateException("Missing model " + var0);
               }

               InputStreamReader var5 = new InputStreamReader(var4, StandardCharsets.UTF_8);
               var1 = new BakedModel(JsonParser.parseReader(var5).getAsJsonObject());
            } catch (Throwable var8) {
               if (var3 != null) {
                  try {
                     var4.close();
                  } catch (Throwable var7) {
                     var8.addSuppressed(var7);
                  }
               }

               throw var8;
            }

            if (var3 != null) {
               var3.close();
            }
         } catch (IOException var9) {
            throw new IllegalStateException("Could not read model " + var0, var9);
         }

         CACHE.put(var0, var1);
      }

      return var1;
   }

   private static float[] floats(JsonArray var0) {
      float[] var1 = new float[var0.size()];

      for(int var2 = 0; var2 < var1.length; ++var2) {
         var1[var2] = var0.get(var2).getAsFloat();
      }

      return var1;
   }

   private BakedModel(JsonObject var1) {
      JsonArray var2 = var1.getAsJsonArray("textures");
      this.textures = new String[var2.size()];

      for(int var3 = 0; var3 < this.textures.length; ++var3) {
         this.textures[var3] = var2.get(var3).getAsString();
      }

      JsonArray var15 = var1.getAsJsonArray("bones");
      this.bones = new Bone[var15.size()];

      for(int var4 = 0; var4 < this.bones.length; ++var4) {
         JsonObject var5 = var15.get(var4).getAsJsonObject();
         Bone var6 = new Bone();
         var6.name = var5.get("name").getAsString();
         var6.parent = var5.get("parent").getAsInt();
         var6.pivot = floats(var5.getAsJsonArray("pivot"));
         var6.rot = floats(var5.getAsJsonArray("rot"));
         var6.visible = var5.get("visible").getAsBoolean();
         JsonArray var7 = var5.getAsJsonArray("quads");
         var6.quadTex = new int[var7.size()];
         var6.quadData = new float[var7.size() * 20];

         for(int var8 = 0; var8 < var7.size(); ++var8) {
            JsonArray var9 = var7.get(var8).getAsJsonArray();
            var6.quadTex[var8] = var9.get(0).getAsInt();

            for(int var10 = 0; var10 < 20; ++var10) {
               var6.quadData[var8 * 20 + var10] = var9.get(var10 + 1).getAsFloat();
            }
         }

         this.bones[var4] = var6;
      }

      JsonObject var16 = var1.getAsJsonObject("anims");
      Iterator var17 = var16.entrySet().iterator();

      while(var17.hasNext()) {
         Object var18 = var17.next();
         Map.Entry var19 = (Map.Entry)var18;
         JsonObject var20 = ((JsonElement)var19.getValue()).getAsJsonObject();
         Anim var21 = new Anim();
         var21.name = (String)var19.getKey();
         var21.ticks = var20.get("ticks").getAsInt();
         var21.loop = "loop".equals(var20.get("loop").getAsString());
         var21.override = var20.get("override").getAsBoolean();
         var21.rot = new float[this.bones.length][];
         var21.pos = new float[this.bones.length][];
         var21.scale = new float[this.bones.length][];
         Iterator var22 = var20.getAsJsonObject("bones").entrySet().iterator();

         while(var22.hasNext()) {
            Object var11 = var22.next();
            Map.Entry var12 = (Map.Entry)var11;
            int var13 = Integer.parseInt((String)var12.getKey());
            JsonObject var14 = ((JsonElement)var12.getValue()).getAsJsonObject();
            if (var14.has("r")) {
               var21.rot[var13] = floats(var14.getAsJsonArray("r"));
            }

            if (var14.has("p")) {
               var21.pos[var13] = floats(var14.getAsJsonArray("p"));
            }

            if (var14.has("s")) {
               var21.scale[var13] = floats(var14.getAsJsonArray("s"));
            }
         }

         this.anims.put(var21.name, var21);
      }

   }

   public int bone(String var1) {
      for(int var2 = 0; var2 < this.bones.length; ++var2) {
         if (this.bones[var2].name.equals(var1)) {
            return var2;
         }
      }

      return -1;
   }

   public BakedModel.Anim anim(String var1) {
      return (BakedModel.Anim)this.anims.get(var1);
   }

   public static float animTime(BakedModel.Anim var0, float var1) {
      if (var0.ticks <= 0) {
         return 0.0F;
      } else if (var0.loop) {
         float var2 = var1 % (float)var0.ticks;
         return var2 < 0.0F ? var2 + (float)var0.ticks : var2;
      } else {
         return Math.max(0.0F, Math.min(var1, (float)var0.ticks));
      }
   }

   private static void sample(float[] var0, float var1, int var2, float[] var3) {
      int var4 = (int)Math.floor((double)var1);
      if (var4 < 0) {
         var4 = 0;
      }

      if (var4 > var2) {
         var4 = var2;
      }

      int var5 = Math.min(var4 + 1, var2);
      float var6 = var1 - (float)var4;
      if (var6 < 0.0F) {
         var6 = 0.0F;
      }

      if (var6 > 1.0F) {
         var6 = 1.0F;
      }

      for(int var7 = 0; var7 < 3; ++var7) {
         var3[var7] = var0[3 * var4 + var7] + (var0[3 * var5 + var7] - var0[3 * var4 + var7]) * var6;
      }

   }

   public Matrix4f[] pose(Layer[] var1, float[] var2, Matrix4f[] var3) {
      if (var3 == null || var3.length != this.bones.length) {
         var3 = new Matrix4f[this.bones.length];
      }

      float[] var4 = new float[3];
      float[] var5 = new float[3];
      float[] var6 = new float[3];
      float[] var7 = new float[3];

      for(int var8 = 0; var8 < this.bones.length; ++var8) {
         Bone var9 = this.bones[var8];
         var5[0] = var5[1] = var5[2] = 0.0F;
         var6[0] = var6[1] = var6[2] = 0.0F;
         var7[0] = var7[1] = var7[2] = 1.0F;
         float var10 = 0.0F;
         float var11 = 0.0F;
         float var12 = 0.0F;
         float var13 = 0.0F;
         float var14 = 0.0F;
         float var15 = 0.0F;
         float var16 = 1.0F;
         float var17 = 1.0F;
         float var18 = 1.0F;
         if (var1 != null) {
            Layer[] var19 = var1;
            int var20 = var1.length;

            for(int var21 = 0; var21 < var20; ++var21) {
               Layer var22 = var19[var21];
               if (var22 != null && var22.anim != null && !(var22.weight <= 0.0F)) {
                  Anim var23 = var22.anim;
                  float var24 = var22.weight;
                  int var25;
                  if (var23.rot[var8] != null) {
                     sample(var23.rot[var8], var22.time, var23.ticks, var4);
                     if (var22.additive) {
                        var10 += var4[0] * var24;
                        var11 += var4[1] * var24;
                        var12 += var4[2] * var24;
                     } else {
                        for(var25 = 0; var25 < 3; ++var25) {
                           var5[var25] += (var4[var25] - var5[var25]) * var24;
                        }
                     }
                  }

                  if (var23.pos[var8] != null) {
                     sample(var23.pos[var8], var22.time, var23.ticks, var4);
                     if (var22.additive) {
                        var13 += var4[0] * var24;
                        var14 += var4[1] * var24;
                        var15 += var4[2] * var24;
                     } else {
                        for(var25 = 0; var25 < 3; ++var25) {
                           var6[var25] += (var4[var25] - var6[var25]) * var24;
                        }
                     }
                  }

                  if (var23.scale[var8] != null) {
                     sample(var23.scale[var8], var22.time, var23.ticks, var4);
                     if (var22.additive) {
                        var16 *= 1.0F + (var4[0] - 1.0F) * var24;
                        var17 *= 1.0F + (var4[1] - 1.0F) * var24;
                        var18 *= 1.0F + (var4[2] - 1.0F) * var24;
                     } else {
                        for(var25 = 0; var25 < 3; ++var25) {
                           var7[var25] += (var4[var25] - var7[var25]) * var24;
                        }
                     }
                  }
               }
            }
         }

         float var26 = var9.rot[0] + var5[0] + var10;
         float var27 = var9.rot[1] + var5[1] + var11;
         float var28 = var9.rot[2] + var5[2] + var12;
         if (var2 != null) {
            var26 += var2[3 * var8];
            var27 += var2[3 * var8 + 1];
            var28 += var2[3 * var8 + 2];
         }

         float var29 = 0.017453292F;
         Matrix4f var30 = var3[var8] == null ? new Matrix4f() : var3[var8];
         if (var9.parent >= 0) {
            var30.set(var3[var9.parent]);
         } else {
            var30.identity();
         }

         var30.translate(var9.pivot[0] + var6[0] + var13, var9.pivot[1] + var6[1] + var14, var9.pivot[2] + var6[2] + var15).rotateZ(var28 * var29).rotateY(var27 * var29).rotateX(var26 * var29).scale(var7[0] * var16, var7[1] * var17, var7[2] * var18).translate(-var9.pivot[0], -var9.pivot[1], -var9.pivot[2]);
         var3[var8] = var30;
      }

      return var3;
   }

   public Vector3f pivotOf(Matrix4f[] var1, int var2) {
      BakedModel.Bone var3 = this.bones[var2];
      return var1[var2].transformPosition(new Vector3f(var3.pivot[0], var3.pivot[1], var3.pivot[2]));
   }

   public static final class Anim {
      public String name;
      public int ticks;
      public boolean loop;
      public boolean override;
      public float[][] rot;
      public float[][] pos;
      public float[][] scale;

      public Anim() {
      }
   }

   public static final class Bone {
      public String name;
      public int parent;
      public float[] pivot;
      public float[] rot;
      public boolean visible;
      public int[] quadTex;
      public float[] quadData;

      public Bone() {
      }
   }

   public static final class Layer {
      public final BakedModel.Anim anim;
      public final float time;
      public final float weight;
      public final boolean additive;

      public Layer(BakedModel.Anim var1, float var2, float var3, boolean var4) {
         this.anim = var1;
         this.time = var2;
         this.weight = var3;
         this.additive = var4;
      }
   }
}
