package com.groid.cinematics.added.mebahel.draugr.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public class ModEntityArmorConfig {
   private static final String CONFIG_FILE_NAME = "entity_armor_config.json";
   private static final Gson GSON = (new GsonBuilder()).setPrettyPrinting().create();
   public static int draugrEntityArmor = 5;
   public static int draugrArcherEntityArmor = 3;
   public static int draugrWightEntityArmor = 5;
   public static int draugrScourgeEntityArmor = 3;
   public static int draugrOverlordEntityArmor = 15;
   public static int skeletonWarriorEntityArmor = 4;
   public static int skeletonWarriorHeadEntityArmor = 2;
   public static int flameAtronachEntityArmor = 4;
   public static int infernalDraugrEntityArmor = 6;
   private static final int MIN = 0;
   private static final int MAX = 1024;

   public static void loadConfig(File configDir) {
      if (!configDir.exists()) {
         configDir.mkdirs();
      }

      File configFile = new File(configDir, "entity_armor_config.json");
      if (configFile.exists()) {
         try {
            FileReader reader = new FileReader(configFile);

            try {
               ModEntityArmorConfig.ConfigData data = (ModEntityArmorConfig.ConfigData)GSON.fromJson(reader, ModEntityArmorConfig.ConfigData.class);
               boolean updated = false;
               if (data.draugrEntityArmor == null || data.draugrEntityArmor < 0 || data.draugrEntityArmor > 1024) {
                  data.draugrEntityArmor = 0;
                  updated = true;
               }

               if (data.draugrArcherEntityArmor == null || data.draugrArcherEntityArmor < 0 || data.draugrArcherEntityArmor > 1024) {
                  data.draugrArcherEntityArmor = 0;
                  updated = true;
               }

               if (data.draugrWightEntityArmor == null || data.draugrWightEntityArmor < 0 || data.draugrWightEntityArmor > 1024) {
                  data.draugrWightEntityArmor = 0;
                  updated = true;
               }

               if (data.draugrScourgeEntityArmor == null || data.draugrScourgeEntityArmor < 0 || data.draugrScourgeEntityArmor > 1024) {
                  data.draugrScourgeEntityArmor = 0;
                  updated = true;
               }

               if (data.draugrOverlordEntityArmor == null || data.draugrOverlordEntityArmor < 0 || data.draugrOverlordEntityArmor > 1024) {
                  data.draugrOverlordEntityArmor = 0;
                  updated = true;
               }

               if (data.skeletonWarriorEntityArmor == null || data.skeletonWarriorEntityArmor < 0 || data.skeletonWarriorEntityArmor > 1024) {
                  data.skeletonWarriorEntityArmor = 0;
                  updated = true;
               }

               if (data.skeletonWarriorHeadEntityArmor == null || data.skeletonWarriorHeadEntityArmor < 0 || data.skeletonWarriorHeadEntityArmor > 1024) {
                  data.skeletonWarriorHeadEntityArmor = 0;
                  updated = true;
               }

               if (data.flameAtronachEntityArmor == null || data.flameAtronachEntityArmor < 0 || data.flameAtronachEntityArmor > 1024) {
                  data.flameAtronachEntityArmor = 0;
                  updated = true;
               }

               if (data.infernalDraugrEntityArmor == null || data.infernalDraugrEntityArmor < 0 || data.infernalDraugrEntityArmor > 1024) {
                  data.infernalDraugrEntityArmor = 0;
                  updated = true;
               }

               draugrEntityArmor = data.draugrEntityArmor;
               draugrArcherEntityArmor = data.draugrArcherEntityArmor;
               draugrWightEntityArmor = data.draugrWightEntityArmor;
               draugrScourgeEntityArmor = data.draugrScourgeEntityArmor;
               draugrOverlordEntityArmor = data.draugrOverlordEntityArmor;
               skeletonWarriorEntityArmor = data.skeletonWarriorEntityArmor;
               skeletonWarriorHeadEntityArmor = data.skeletonWarriorHeadEntityArmor;
               flameAtronachEntityArmor = data.flameAtronachEntityArmor;
               infernalDraugrEntityArmor = data.infernalDraugrEntityArmor;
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
      File configFile = new File(configDir, "entity_armor_config.json");
      ModEntityArmorConfig.ConfigData data = new ModEntityArmorConfig.ConfigData(draugrEntityArmor, draugrArcherEntityArmor, draugrWightEntityArmor, draugrScourgeEntityArmor, draugrOverlordEntityArmor, skeletonWarriorEntityArmor, skeletonWarriorHeadEntityArmor, flameAtronachEntityArmor, infernalDraugrEntityArmor);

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
      Integer draugrEntityArmor;
      Integer draugrArcherEntityArmor;
      Integer draugrWightEntityArmor;
      Integer draugrScourgeEntityArmor;
      Integer draugrOverlordEntityArmor;
      Integer skeletonWarriorEntityArmor;
      Integer skeletonWarriorHeadEntityArmor;
      Integer flameAtronachEntityArmor;
      Integer infernalDraugrEntityArmor;

      ConfigData(int draugrEntityArmor, int draugrArcherEntityArmor, int draugrWightEntityArmor, int draugrScourgeEntityArmor, int draugrOverlordEntityArmor, int skeletonWarriorEntityArmor, int skeletonWarriorHeadEntityArmor, int flameAtronachEntityArmor, int infernalDraugrEntityArmor) {
         this.draugrEntityArmor = draugrEntityArmor;
         this.draugrArcherEntityArmor = draugrArcherEntityArmor;
         this.draugrWightEntityArmor = draugrWightEntityArmor;
         this.draugrScourgeEntityArmor = draugrScourgeEntityArmor;
         this.draugrOverlordEntityArmor = draugrOverlordEntityArmor;
         this.skeletonWarriorEntityArmor = skeletonWarriorEntityArmor;
         this.skeletonWarriorHeadEntityArmor = skeletonWarriorHeadEntityArmor;
         this.flameAtronachEntityArmor = flameAtronachEntityArmor;
         this.infernalDraugrEntityArmor = infernalDraugrEntityArmor;
      }
   }
}
