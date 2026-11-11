package com.groid.cinematics.added.mebahel.dwarven.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public final class ModSummonedEntityStatsConfig {
   private static final String CONFIG_FILE_NAME = "summoned_entity_stats_config.json";
   private static final Gson GSON = (new GsonBuilder()).setPrettyPrinting().create();
   public static int summonLifetimeTicks = 1200;
   public static float summonedSphereHealth = 45.0F;
   public static float summonedSphereArmor = 5.0F;
   public static float summonedSphereMeleeDamage = 8.0F;
   public static float summonedSphereBonusArrowDamage = 2.0F;
   public static float summonedSpiderHealth = 35.0F;
   public static float summonedSpiderArmor = 4.0F;
   public static float summonedSpiderMeleeDamage = 6.0F;

   private ModSummonedEntityStatsConfig() {
   }

   public static void loadConfig(File configDir) {
      if (!configDir.exists()) {
         configDir.mkdirs();
      }

      File configFile = new File(configDir, "summoned_entity_stats_config.json");
      if (!configFile.exists()) {
         saveConfig(configDir);
      } else {
         try {
            FileReader reader = new FileReader(configFile);

            try {
               ModSummonedEntityStatsConfig.ConfigData data = (ModSummonedEntityStatsConfig.ConfigData)GSON.fromJson(reader, ModSummonedEntityStatsConfig.ConfigData.class);
               if (data == null) {
                  data = new ModSummonedEntityStatsConfig.ConfigData();
               }

               boolean updated = false;
               if (data.summonLifetimeTicks < 1 || data.summonLifetimeTicks > 72000) {
                  data.summonLifetimeTicks = 1200;
                  updated = true;
               }

               if (invalid(data.summonedSphereHealth, 100000.0F)) {
                  data.summonedSphereHealth = 45.0F;
                  updated = true;
               }

               if (invalid(data.summonedSphereArmor, 1024.0F)) {
                  data.summonedSphereArmor = 5.0F;
                  updated = true;
               }

               if (invalid(data.summonedSphereMeleeDamage, 100.0F)) {
                  data.summonedSphereMeleeDamage = 8.0F;
                  updated = true;
               }

               if (invalid(data.summonedSphereBonusArrowDamage, 100.0F)) {
                  data.summonedSphereBonusArrowDamage = 2.0F;
                  updated = true;
               }

               if (invalid(data.summonedSpiderHealth, 100000.0F)) {
                  data.summonedSpiderHealth = 35.0F;
                  updated = true;
               }

               if (invalid(data.summonedSpiderArmor, 1024.0F)) {
                  data.summonedSpiderArmor = 4.0F;
                  updated = true;
               }

               if (invalid(data.summonedSpiderMeleeDamage, 100.0F)) {
                  data.summonedSpiderMeleeDamage = 6.0F;
                  updated = true;
               }

               summonLifetimeTicks = data.summonLifetimeTicks;
               summonedSphereHealth = data.summonedSphereHealth;
               summonedSphereArmor = data.summonedSphereArmor;
               summonedSphereMeleeDamage = data.summonedSphereMeleeDamage;
               summonedSphereBonusArrowDamage = data.summonedSphereBonusArrowDamage;
               summonedSpiderHealth = data.summonedSpiderHealth;
               summonedSpiderArmor = data.summonedSpiderArmor;
               summonedSpiderMeleeDamage = data.summonedSpiderMeleeDamage;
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
         FileWriter writer = new FileWriter(new File(configDir, "summoned_entity_stats_config.json"));

         try {
            GSON.toJson(new ModSummonedEntityStatsConfig.ConfigData(), writer);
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

   private static boolean invalid(float value, float max) {
      return value < 0.0F || value > max || Float.isNaN(value) || Float.isInfinite(value);
   }

   private static class ConfigData {
      int summonLifetimeTicks;
      float summonedSphereHealth;
      float summonedSphereArmor;
      float summonedSphereMeleeDamage;
      float summonedSphereBonusArrowDamage;
      float summonedSpiderHealth;
      float summonedSpiderArmor;
      float summonedSpiderMeleeDamage;

      private ConfigData() {
         this.summonLifetimeTicks = ModSummonedEntityStatsConfig.summonLifetimeTicks;
         this.summonedSphereHealth = ModSummonedEntityStatsConfig.summonedSphereHealth;
         this.summonedSphereArmor = ModSummonedEntityStatsConfig.summonedSphereArmor;
         this.summonedSphereMeleeDamage = ModSummonedEntityStatsConfig.summonedSphereMeleeDamage;
         this.summonedSphereBonusArrowDamage = ModSummonedEntityStatsConfig.summonedSphereBonusArrowDamage;
         this.summonedSpiderHealth = ModSummonedEntityStatsConfig.summonedSpiderHealth;
         this.summonedSpiderArmor = ModSummonedEntityStatsConfig.summonedSpiderArmor;
         this.summonedSpiderMeleeDamage = ModSummonedEntityStatsConfig.summonedSpiderMeleeDamage;
      }
   }
}
