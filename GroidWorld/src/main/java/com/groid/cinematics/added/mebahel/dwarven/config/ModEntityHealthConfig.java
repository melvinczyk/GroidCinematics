package com.groid.cinematics.added.mebahel.dwarven.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public final class ModEntityHealthConfig {
   private static final String CONFIG_FILE_NAME = "entity_health_config.json";
   private static final Gson GSON = (new GsonBuilder()).setPrettyPrinting().create();
   private static final int MIN = 0;
   private static final int MAX = 100000;
   public static int dwemerSphereEntityHealth = 45;
   public static int dwemerCenturionEntityHealth = 112;
   public static int dwemerSpiderEntityHealth = 35;
   public static int dwemerSpiderGuardianEntityHealth = 35;

   private ModEntityHealthConfig() {
   }

   public static void loadConfig(File configDir) {
      if (!configDir.exists()) {
         configDir.mkdirs();
      }

      File configFile = new File(configDir, "entity_health_config.json");
      if (!configFile.exists()) {
         saveConfig(configDir);
      } else {
         try {
            FileReader reader = new FileReader(configFile);

            try {
               ModEntityHealthConfig.ConfigData data = (ModEntityHealthConfig.ConfigData)GSON.fromJson(reader, ModEntityHealthConfig.ConfigData.class);
               if (data == null) {
                  data = new ModEntityHealthConfig.ConfigData();
               }

               boolean updated = false;
               if (invalid(data.dwemerSphereEntityHealth)) {
                  data.dwemerSphereEntityHealth = 45;
                  updated = true;
               }

               if (invalid(data.dwemerCenturionEntityHealth)) {
                  data.dwemerCenturionEntityHealth = 112;
                  updated = true;
               }

               if (invalid(data.dwemerSpiderEntityHealth)) {
                  data.dwemerSpiderEntityHealth = 35;
                  updated = true;
               }

               if (invalid(data.dwemerSpiderGuardianEntityHealth)) {
                  data.dwemerSpiderGuardianEntityHealth = 35;
                  updated = true;
               }

               dwemerSphereEntityHealth = data.dwemerSphereEntityHealth;
               dwemerCenturionEntityHealth = data.dwemerCenturionEntityHealth;
               dwemerSpiderEntityHealth = data.dwemerSpiderEntityHealth;
               dwemerSpiderGuardianEntityHealth = data.dwemerSpiderGuardianEntityHealth;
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
         FileWriter writer = new FileWriter(new File(configDir, "entity_health_config.json"));

         try {
            GSON.toJson(new ModEntityHealthConfig.ConfigData(dwemerSphereEntityHealth, dwemerCenturionEntityHealth, dwemerSpiderEntityHealth, dwemerSpiderGuardianEntityHealth), writer);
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
      return value == null || value < 0 || value > 100000;
   }

   private static class ConfigData {
      Integer dwemerSphereEntityHealth = 45;
      Integer dwemerCenturionEntityHealth = 112;
      Integer dwemerSpiderEntityHealth = 35;
      Integer dwemerSpiderGuardianEntityHealth = 35;

      ConfigData() {
      }

      ConfigData(int sphere, int centurion, int spider, int guardian) {
         this.dwemerSphereEntityHealth = sphere;
         this.dwemerCenturionEntityHealth = centurion;
         this.dwemerSpiderEntityHealth = spider;
         this.dwemerSpiderGuardianEntityHealth = guardian;
      }
   }
}
