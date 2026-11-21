package com.groid.cinematics.added.soulslike.cinder.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.groid.cinematics.added.soulslike.cinder.CinderBossEntity;
import java.io.BufferedReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public final class OriginalBossModel extends GeoModel<CinderBossEntity> {
   private final Map<String, OriginalBossModel.Atlas> atlases = new HashMap();

   private static ResourceLocation id(String path) {
      int slash = path.indexOf('/');
      return new ResourceLocation("groidcinematics", slash < 0 ? "cinder/" + path : path.substring(0, slash + 1) + "cinder/" + path.substring(slash + 1));
   }

   private OriginalBossModel.Atlas atlas(CinderBossEntity boss) {
      return (OriginalBossModel.Atlas)this.atlases.computeIfAbsent(boss.assetName(), OriginalBossModel::load);
   }

   public ResourceLocation getModelResource(CinderBossEntity boss) {
      return id("geo/" + boss.assetName() + ".geo.json");
   }

   public ResourceLocation getAnimationResource(CinderBossEntity boss) {
      return id("animations/" + boss.assetName() + ".animation.json");
   }

   public ResourceLocation getTextureResource(CinderBossEntity boss) {
      return this.atlas(boss).texture();
   }

   public float[][] fields(CinderBossEntity boss) {
      return this.atlas(boss).fields();
   }

   public float[] shifts(CinderBossEntity boss) {
      Map<String, float[][]> table = this.atlas(boss).shifts();
      float[][] ticks = (float[][])table.getOrDefault(boss.originalVariant(), (float[][])table.get("default"));
      return ticks[Math.floorMod(boss.originalFrame(), ticks.length)];
   }

   public boolean hasVisibleContent(CinderBossEntity boss, String bone) {
      Map<String, List<Set<String>>> table = this.atlas(boss).visible();
      List<Set<String>> frames = (List)table.getOrDefault(boss.originalVariant(), (List)table.get("default"));
      return frames == null || ((Set)frames.get(Math.floorMod(boss.originalFrame(), frames.size()))).contains(bone);
   }

   private static OriginalBossModel.Atlas load(String name) {
      try {
         BufferedReader reader = Minecraft.getInstance().getResourceManager().openAsReader(id(name + "_atlas.json"));

         OriginalBossModel.Atlas var28;
         try {
            JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
            JsonArray size = json.getAsJsonArray("atlas_size");
            float width = size.get(0).getAsFloat();
            float height = size.get(1).getAsFloat();
            JsonObject materials = json.getAsJsonObject("materials");
            float[][] fields = new float[materials.size()][];

            for(Map.Entry<String, JsonElement> entry : materials.entrySet()) {
               JsonObject m = ((JsonElement)entry.getValue()).getAsJsonObject();
               JsonArray xy = m.getAsJsonArray("xy");
               JsonArray wh = m.getAsJsonArray("size");
               float x = xy.get(0).getAsFloat();
               float y = xy.get(1).getAsFloat();
               fields[Integer.parseInt((String)entry.getKey())] = new float[]{x / width, y / height, (x + wh.get(0).getAsFloat()) / width, (y + wh.get(1).getAsFloat()) / height};
            }

            HashMap<String, float[][]> shifts = new HashMap();
            HashMap<String, List<Set<String>>> visible = new HashMap();

            for(Map.Entry<String, JsonElement> entry : json.getAsJsonObject("variants").entrySet()) {
               JsonObject variant = ((JsonElement)entry.getValue()).getAsJsonObject();
               JsonArray perTick = variant.getAsJsonArray("offsets_per_tick");
               float[][] ticks = new float[perTick.size()][];

               for(int t = 0; t < perTick.size(); ++t) {
                  JsonArray moved = perTick.get(t).getAsJsonArray();
                  if (!moved.isEmpty()) {
                     float[] s = new float[fields.length * 2];

                     for(JsonElement shift : moved) {
                        JsonArray a = shift.getAsJsonArray();
                        int field = a.get(0).getAsInt();
                        s[field * 2] = a.get(1).getAsFloat() / width;
                        s[field * 2 + 1] = a.get(2).getAsFloat() / height;
                     }

                     ticks[t] = s;
                  }
               }

               shifts.put((String)entry.getKey(), ticks);
               JsonElement byTick = variant.get("visible_bones_per_tick");
               if (byTick != null && byTick.isJsonArray()) {
                  ArrayList<Set<String>> list = new ArrayList();

                  for(JsonElement tick : byTick.getAsJsonArray()) {
                     HashSet<String> names = new HashSet();

                     for(JsonElement bone : tick.getAsJsonArray()) {
                        names.add(bone.getAsString());
                     }

                     list.add(Set.copyOf(names));
                  }

                  visible.put((String)entry.getKey(), List.copyOf(list));
               }
            }

            var28 = new OriginalBossModel.Atlas(id("textures/entity/" + name + "/" + name + ".png"), fields, shifts, visible);
         } catch (Throwable var23) {
            if (reader != null) {
               try {
                  reader.close();
               } catch (Throwable var22) {
                  var23.addSuppressed(var22);
               }
            }

            throw var23;
         }

         if (reader != null) {
            reader.close();
         }

         return var28;
      } catch (IOException var24) {
         throw new IllegalStateException("Missing boss atlas: " + name, var24);
      }
   }

   private static record Atlas(ResourceLocation texture, float[][] fields, Map<String, float[][]> shifts, Map<String, List<Set<String>>> visible) {
   }
}
