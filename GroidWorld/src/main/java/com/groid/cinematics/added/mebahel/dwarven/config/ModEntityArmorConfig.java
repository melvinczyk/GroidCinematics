package com.groid.cinematics.added.mebahel.dwarven.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public final class ModEntityArmorConfig {
   private static final String CONFIG_FILE_NAME = "entity_armor_config.json";
   private static final Gson GSON = (new GsonBuilder()).setPrettyPrinting().create();
   private static final int MIN = 0;
   private static final int MAX = 1024;
   public static int dwemerSphereEntityArmor = 5;
   public static int dwemerCenturionEntityArmor = 8;
   public static int dwemerSpiderEntityArmor = 4;
   public static int dwemerSpiderGuardianEntityArmor = 4;

   private ModEntityArmorConfig() {
   }

   public static void loadConfig(File configDir) {
      if (!configDir.exists()) {
         configDir.mkdirs();
      }

      File configFile = new File(configDir, "entity_armor_config.json");
      if (!configFile.exists()) {
         saveConfig(configDir);
      } else {
         try {
            FileReader reader = new FileReader(configFile);

            try {
               ModEntityArmorConfig.ConfigData data = (ModEntityArmorConfig.ConfigData)GSON.fromJson(reader, ModEntityArmorConfig.ConfigData.class);
               if (data == null) {
                  data = new ModEntityArmorConfig.ConfigData();
               }

               boolean updated = false;
               if (invalid(data.dwemerSphereEntityArmor)) {
                  data.dwemerSphereEntityArmor = 5;
                  updated = true;
               }

               if (invalid(data.dwemerCenturionEntityArmor)) {
                  data.dwemerCenturionEntityArmor = 8;
                  updated = true;
               }

               if (invalid(data.dwemerSpiderEntityArmor)) {
                  data.dwemerSpiderEntityArmor = 4;
                  updated = true;
               }

               if (invalid(data.dwemerSpiderGuardianEntityArmor)) {
                  data.dwemerSpiderGuardianEntityArmor = 4;
                  updated = true;
               }

               dwemerSphereEntityArmor = data.dwemerSphereEntityArmor;
               dwemerCenturionEntityArmor = data.dwemerCenturionEntityArmor;
               dwemerSpiderEntityArmor = data.dwemerSpiderEntityArmor;
               dwemerSpiderGuardianEntityArmor = data.dwemerSpiderGuardianEntityArmor;
               if (updated) {
                  saveConfig(configDir);
               }
            } catch (Throwable var6) {
               try {
                  reader.close();
               } catch (Throwable var5) {
                  var6.addSuppressed(var5);
               }

               throw var6;
            }

            reader.close();
         } catch (IOException var7) {
            System.err.println("Failed to load config file: " + var7.getMessage());
         }

      }
   }

   public static void saveConfig(File configDir) {
      try {
         FileWriter writer = new FileWriter(new File(configDir, "entity_armor_config.json"));

         try {
            GSON.toJson(new ModEntityArmorConfig.ConfigData(dwemerSphereEntityArmor, dwemerCenturionEntityArmor, dwemerSpiderEntityArmor, dwemerSpiderGuardianEntityArmor), writer);
         } catch (Throwable var5) {
            try {
               writer.close();
            } catch (Throwable var4) {
               var5.addSuppressed(var4);
            }

            throw var5;
         }

         writer.close();
      } catch (IOException var6) {
         System.err.println("Failed to save config file: " + var6.getMessage());
      }

   }

   private static boolean invalid(Integer value) {
      return value == null || value < 0 || value > 1024;
   }

   private static class ConfigData {
      Integer dwemerSphereEntityArmor = 5;
      Integer dwemerCenturionEntityArmor = 8;
      Integer dwemerSpiderEntityArmor = 4;
      Integer dwemerSpiderGuardianEntityArmor = 4;

      ConfigData() {
      }

      ConfigData(int sphere, int centurion, int spider, int guardian) {
         this.dwemerSphereEntityArmor = sphere;
         this.dwemerCenturionEntityArmor = centurion;
         this.dwemerSpiderEntityArmor = spider;
         this.dwemerSpiderGuardianEntityArmor = guardian;
      }
   }
}
