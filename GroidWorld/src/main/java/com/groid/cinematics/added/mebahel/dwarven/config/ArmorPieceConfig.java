package com.groid.cinematics.added.mebahel.dwarven.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

public final class ArmorPieceConfig {
   private static final Gson GSON = (new GsonBuilder()).setPrettyPrinting().create();
   private static final Map<String, ArmorPieceConfig> ALL = new LinkedHashMap();
   public static final ArmorPieceConfig HELMET = add("dwarven_helmet", scaledDiamondDurability(11), 3);
   public static final ArmorPieceConfig CHESTPLATE = add("dwarven_chestplate", scaledDiamondDurability(16), 8);
   public static final ArmorPieceConfig LEGGINGS = add("dwarven_leggings", scaledDiamondDurability(15), 6);
   public static final ArmorPieceConfig BOOTS = add("dwarven_boots", scaledDiamondDurability(13), 3);
   public int durability;
   public int protection;
   public int enchantability = 20;
   public float toughness = 2.0F;
   public float knockbackResistance = 0.1F;

   private static ArmorPieceConfig add(String name, int durability, int protection) {
      ArmorPieceConfig value = new ArmorPieceConfig();
      value.durability = durability;
      value.protection = protection;
      ALL.put(name + ".json", value);
      return value;
   }

   private static int scaledDiamondDurability(int baseDurability) {
      return Math.round((float)(baseDurability * 33) * 1.25F);
   }

   public static void loadAll(File root) {
      File directory = new File(root, "armor");
      if (directory.exists() || directory.mkdirs()) {
         ALL.forEach((name, target) -> {
            File file = new File(directory, name);
            if (!file.exists()) {
               save(directory, name, target);
            } else {
               try {
                  FileReader reader = new FileReader(file);

                  label39: {
                     try {
                        ArmorPieceConfig loaded = (ArmorPieceConfig)GSON.fromJson(reader, ArmorPieceConfig.class);
                        if (loaded != null && loaded.valid()) {
                           target.durability = loaded.durability;
                           target.protection = loaded.protection;
                           target.enchantability = loaded.enchantability;
                           target.toughness = loaded.toughness;
                           target.knockbackResistance = loaded.knockbackResistance;
                           break label39;
                        }

                        save(directory, name, target);
                     } catch (Throwable var8) {
                        try {
                           reader.close();
                        } catch (Throwable var7) {
                           var8.addSuppressed(var7);
                        }

                        throw var8;
                     }

                     reader.close();
                     return;
                  }

                  reader.close();
               } catch (IOException var9) {
                  System.err.println("Failed to load armor config " + String.valueOf(file) + ": " + var9.getMessage());
               }

            }
         });
      }
   }

   public static void saveAll(File root) {
      File directory = new File(root, "armor");
      if (directory.exists() || directory.mkdirs()) {
         ALL.forEach((name, value) -> save(directory, name, value));
      }
   }

   private static void save(File directory, String name, ArmorPieceConfig value) {
      try {
         FileWriter writer = new FileWriter(new File(directory, name));

         try {
            GSON.toJson(value, writer);
         } catch (Throwable var7) {
            try {
               writer.close();
            } catch (Throwable var6) {
               var7.addSuppressed(var6);
            }

            throw var7;
         }

         writer.close();
      } catch (IOException var8) {
         System.err.println("Failed to save armor config " + name + ": " + var8.getMessage());
      }

   }

   private boolean valid() {
      return this.durability > 0 && this.protection >= 0 && this.enchantability >= 0 && Float.isFinite(this.toughness) && this.toughness >= 0.0F && Float.isFinite(this.knockbackResistance) && this.knockbackResistance >= 0.0F;
   }
}
