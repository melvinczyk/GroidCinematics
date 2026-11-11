package com.groid.cinematics.added.mebahel.draugr.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public class ModEntityHealthConfig {
   private static final String CONFIG_FILE_NAME = "entity_health_config.json";
   private static final Gson GSON = (new GsonBuilder()).setPrettyPrinting().create();
   public static int draugrEntityHealth = 30;
   public static int draugrArcherEntityHealth = 30;
   public static int draugrWightEntityHealth = 34;
   public static int draugrScourgeEntityHealth = 38;
   public static int draugrOverlordEntityHealth = 400;
   public static int skeletonWarriorEntityHealth = 26;
   public static int skeletonWarriorHeadEntityHealth = 8;
   public static int flameAtronachEntityHealth = 32;
   public static int infernalDraugrEntityHealth = 42;
   private static final int MIN = 0;
   private static final int MAX = 100000;

   public static void loadConfig(File configDir) {
      if (!configDir.exists()) {
         configDir.mkdirs();
      }

      File configFile = new File(configDir, "entity_health_config.json");
      if (configFile.exists()) {
         try {
            FileReader reader = new FileReader(configFile);

            try {
               ModEntityHealthConfig.ConfigData data = (ModEntityHealthConfig.ConfigData)GSON.fromJson(reader, ModEntityHealthConfig.ConfigData.class);
               boolean updated = false;
               if (data.draugrEntityHealth == null || data.draugrEntityHealth < 0 || data.draugrEntityHealth > 100000) {
                  data.draugrEntityHealth = 30;
                  updated = true;
               }

               if (data.draugrArcherEntityHealth == null || data.draugrArcherEntityHealth < 0 || data.draugrArcherEntityHealth > 100000) {
                  data.draugrArcherEntityHealth = 30;
                  updated = true;
               }

               if (data.draugrWightEntityHealth == null || data.draugrWightEntityHealth < 0 || data.draugrWightEntityHealth > 100000) {
                  data.draugrWightEntityHealth = 34;
                  updated = true;
               }

               if (data.draugrScourgeEntityHealth == null || data.draugrScourgeEntityHealth < 0 || data.draugrScourgeEntityHealth > 100000) {
                  data.draugrScourgeEntityHealth = 38;
                  updated = true;
               }

               if (data.draugrOverlordEntityHealth == null || data.draugrOverlordEntityHealth < 0 || data.draugrOverlordEntityHealth > 100000) {
                  data.draugrOverlordEntityHealth = 400;
                  updated = true;
               }

               if (data.skeletonWarriorEntityHealth == null || data.skeletonWarriorEntityHealth < 0 || data.skeletonWarriorEntityHealth > 100000) {
                  data.skeletonWarriorEntityHealth = 26;
                  updated = true;
               }

               if (data.skeletonWarriorHeadEntityHealth == null || data.skeletonWarriorHeadEntityHealth < 0 || data.skeletonWarriorHeadEntityHealth > 100000) {
                  data.skeletonWarriorHeadEntityHealth = 8;
                  updated = true;
               }

               if (data.flameAtronachEntityHealth == null || data.flameAtronachEntityHealth < 0 || data.flameAtronachEntityHealth > 100000) {
                  data.flameAtronachEntityHealth = 32;
                  updated = true;
               }

               if (data.infernalDraugrEntityHealth == null || data.infernalDraugrEntityHealth < 0 || data.infernalDraugrEntityHealth > 100000) {
                  data.infernalDraugrEntityHealth = 42;
                  updated = true;
               }

               draugrEntityHealth = data.draugrEntityHealth;
               draugrArcherEntityHealth = data.draugrArcherEntityHealth;
               draugrWightEntityHealth = data.draugrWightEntityHealth;
               draugrScourgeEntityHealth = data.draugrScourgeEntityHealth;
               draugrOverlordEntityHealth = data.draugrOverlordEntityHealth;
               skeletonWarriorEntityHealth = data.skeletonWarriorEntityHealth;
               skeletonWarriorHeadEntityHealth = data.skeletonWarriorHeadEntityHealth;
               flameAtronachEntityHealth = data.flameAtronachEntityHealth;
               infernalDraugrEntityHealth = data.infernalDraugrEntityHealth;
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
      File configFile = new File(configDir, "entity_health_config.json");
      ModEntityHealthConfig.ConfigData data = new ModEntityHealthConfig.ConfigData(draugrEntityHealth, draugrArcherEntityHealth, draugrWightEntityHealth, draugrScourgeEntityHealth, draugrOverlordEntityHealth, skeletonWarriorEntityHealth, skeletonWarriorHeadEntityHealth, flameAtronachEntityHealth, infernalDraugrEntityHealth);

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
      Integer draugrEntityHealth;
      Integer draugrArcherEntityHealth;
      Integer draugrWightEntityHealth;
      Integer draugrScourgeEntityHealth;
      Integer draugrOverlordEntityHealth;
      Integer skeletonWarriorEntityHealth;
      Integer skeletonWarriorHeadEntityHealth;
      Integer flameAtronachEntityHealth;
      Integer infernalDraugrEntityHealth;

      ConfigData(int draugrEntityHealth, int draugrArcherEntityHealth, int draugrWightEntityHealth, int draugrScourgeEntityHealth, int draugrOverlordEntityHealth, int skeletonWarriorEntityHealth, int skeletonWarriorHeadEntityHealth, int flameAtronachEntityHealth, int infernalDraugrEntityHealth) {
         this.draugrEntityHealth = draugrEntityHealth;
         this.draugrArcherEntityHealth = draugrArcherEntityHealth;
         this.draugrWightEntityHealth = draugrWightEntityHealth;
         this.draugrScourgeEntityHealth = draugrScourgeEntityHealth;
         this.draugrOverlordEntityHealth = draugrOverlordEntityHealth;
         this.skeletonWarriorEntityHealth = skeletonWarriorEntityHealth;
         this.skeletonWarriorHeadEntityHealth = skeletonWarriorHeadEntityHealth;
         this.flameAtronachEntityHealth = flameAtronachEntityHealth;
         this.infernalDraugrEntityHealth = infernalDraugrEntityHealth;
      }
   }
}
