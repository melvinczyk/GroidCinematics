package com.groid.cinematics.added.mebahel.draugr.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public class ModSpawnRateConfig {
   private static final String CONFIG_FILE_NAME = "spawn_rate_config.json";
   private static final Gson GSON = (new GsonBuilder()).setPrettyPrinting().create();
   public static int draugrSpawnRate = 10;
   public static int draugrArcherSpawnRate = 10;
   public static int draugrWightSpawnRate = 10;
   public static int draugrScourgeSpawnRate = 10;
   public static int skeletonWarriorSpawnRate = 10;
   public static int flameAtronachSpawnRate = 10;
   public static int infernalDraugrSpawnRate = 10;

   public static void loadConfig(File configDir) {
      if (!configDir.exists()) {
         configDir.mkdirs();
      }

      File configFile = new File(configDir, "spawn_rate_config.json");
      if (configFile.exists()) {
         try {
            FileReader reader = new FileReader(configFile);

            try {
               ModSpawnRateConfig.ConfigData data = (ModSpawnRateConfig.ConfigData)GSON.fromJson(reader, ModSpawnRateConfig.ConfigData.class);
               boolean updated = false;
               if (data.draugrSpawnRate == null || data.draugrSpawnRate > 10 || data.draugrSpawnRate < 0) {
                  data.draugrSpawnRate = 10;
                  updated = true;
               }

               if (data.draugrArcherSpawnRate == null || data.draugrArcherSpawnRate > 10 || data.draugrArcherSpawnRate < 0) {
                  data.draugrArcherSpawnRate = 10;
                  updated = true;
               }

               if (data.draugrWightSpawnRate == null || data.draugrWightSpawnRate > 10 || data.draugrWightSpawnRate < 0) {
                  data.draugrWightSpawnRate = 10;
                  updated = true;
               }

               if (data.draugrScourgeSpawnRate == null || data.draugrScourgeSpawnRate > 10 || data.draugrScourgeSpawnRate < 0) {
                  data.draugrScourgeSpawnRate = 10;
                  updated = true;
               }

               if (data.skeletonWarriorSpawnRate == null || data.skeletonWarriorSpawnRate > 10 || data.skeletonWarriorSpawnRate < 0) {
                  data.skeletonWarriorSpawnRate = 10;
                  updated = true;
               }

               if (data.flameAtronachSpawnRate == null || data.flameAtronachSpawnRate > 10 || data.flameAtronachSpawnRate < 0) {
                  data.flameAtronachSpawnRate = 10;
                  updated = true;
               }

               if (data.infernalDraugrSpawnRate == null || data.infernalDraugrSpawnRate > 10 || data.infernalDraugrSpawnRate < 0) {
                  data.infernalDraugrSpawnRate = 10;
                  updated = true;
               }

               draugrSpawnRate = data.draugrSpawnRate;
               draugrArcherSpawnRate = data.draugrArcherSpawnRate;
               draugrWightSpawnRate = data.draugrWightSpawnRate;
               draugrScourgeSpawnRate = data.draugrScourgeSpawnRate;
               skeletonWarriorSpawnRate = data.skeletonWarriorSpawnRate;
               flameAtronachSpawnRate = data.flameAtronachSpawnRate;
               infernalDraugrSpawnRate = data.infernalDraugrSpawnRate;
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
      } else {
         saveConfig(configDir);
      }

   }

   public static void saveConfig(File configDir) {
      File configFile = new File(configDir, "spawn_rate_config.json");
      ModSpawnRateConfig.ConfigData data = new ModSpawnRateConfig.ConfigData(draugrSpawnRate, draugrArcherSpawnRate, draugrWightSpawnRate, draugrScourgeSpawnRate, skeletonWarriorSpawnRate, flameAtronachSpawnRate, infernalDraugrSpawnRate);

      try {
         FileWriter writer = new FileWriter(configFile);

         try {
            GSON.toJson(data, writer);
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
         System.err.println("Failed to save config file: " + var8.getMessage());
      }

   }

   private static class ConfigData {
      Integer draugrSpawnRate;
      Integer draugrArcherSpawnRate;
      Integer draugrWightSpawnRate;
      Integer draugrScourgeSpawnRate;
      Integer skeletonWarriorSpawnRate;
      Integer flameAtronachSpawnRate;
      Integer infernalDraugrSpawnRate;

      ConfigData(int draugrSpawnRate, int draugrArcherSpawnRate, int draugrWightSpawnRate, int draugrScourgeSpawnRate, int skeletonWarriorSpawnRate, int flameAtronachSpawnRate, int infernalDraugrSpawnRate) {
         this.draugrSpawnRate = draugrSpawnRate;
         this.draugrArcherSpawnRate = draugrArcherSpawnRate;
         this.draugrWightSpawnRate = draugrWightSpawnRate;
         this.draugrScourgeSpawnRate = draugrScourgeSpawnRate;
         this.skeletonWarriorSpawnRate = skeletonWarriorSpawnRate;
         this.flameAtronachSpawnRate = flameAtronachSpawnRate;
         this.infernalDraugrSpawnRate = infernalDraugrSpawnRate;
      }
   }
}
