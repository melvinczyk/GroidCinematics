package com.groid.cinematics.added.mebahel.dwarven.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public final class ModEntityDamageConfig {
   private static final String CONFIG_FILE_NAME = "entity_damage_config.json";
   private static final Gson GSON = (new GsonBuilder()).setPrettyPrinting().create();
   private static final float MIN = 0.0F;
   private static final float MAX = 100.0F;
   public static float dwemerSphereEntityMeleeDamage = 8.0F;
   public static float dwemerSphereEntityBonusArrowDamage = 2.0F;
   public static float dwemerCenturionEntityMeleeDamage = 9.0F;
   public static float dwemerCenturionEntitySteamDamage = 5.0F;
   public static float dwemerCenturionEntityAreaDamage = 4.0F;
   public static float dwemerCenturionEntityDualAreaDamage = 8.0F;
   public static float dwemerSpiderEntityMeleeDamage = 6.0F;
   public static float dwemerSpiderGuardianEntityMeleeDamage = 6.0F;
   public static float dwemerSpiderGuardianEntityJumpDamage = 10.0F;

   private ModEntityDamageConfig() {
   }

   public static void loadConfig(File configDir) {
      if (!configDir.exists()) {
         configDir.mkdirs();
      }

      File configFile = new File(configDir, "entity_damage_config.json");
      if (!configFile.exists()) {
         saveConfig(configDir);
      } else {
         try {
            FileReader reader = new FileReader(configFile);

            try {
               ModEntityDamageConfig.ConfigData data = (ModEntityDamageConfig.ConfigData)GSON.fromJson(reader, ModEntityDamageConfig.ConfigData.class);
               if (data == null) {
                  data = new ModEntityDamageConfig.ConfigData();
               }

               boolean updated = false;
               if (invalid(data.dwemerSphereEntityMeleeDamage)) {
                  data.dwemerSphereEntityMeleeDamage = 8.0F;
                  updated = true;
               }

               if (invalid(data.dwemerSphereEntityBonusArrowDamage)) {
                  data.dwemerSphereEntityBonusArrowDamage = 2.0F;
                  updated = true;
               }

               if (invalid(data.dwemerCenturionEntityMeleeDamage)) {
                  data.dwemerCenturionEntityMeleeDamage = 9.0F;
                  updated = true;
               }

               if (invalid(data.dwemerCenturionEntitySteamDamage)) {
                  data.dwemerCenturionEntitySteamDamage = 5.0F;
                  updated = true;
               }

               if (invalid(data.dwemerCenturionEntityAreaDamage)) {
                  data.dwemerCenturionEntityAreaDamage = 4.0F;
                  updated = true;
               }

               if (invalid(data.dwemerCenturionEntityDualAreaDamage)) {
                  data.dwemerCenturionEntityDualAreaDamage = 8.0F;
                  updated = true;
               }

               if (invalid(data.dwemerSpiderEntityMeleeDamage)) {
                  data.dwemerSpiderEntityMeleeDamage = 6.0F;
                  updated = true;
               }

               if (invalid(data.dwemerSpiderGuardianEntityMeleeDamage)) {
                  data.dwemerSpiderGuardianEntityMeleeDamage = 6.0F;
                  updated = true;
               }

               if (invalid(data.dwemerSpiderGuardianEntityJumpDamage)) {
                  data.dwemerSpiderGuardianEntityJumpDamage = 10.0F;
                  updated = true;
               }

               dwemerSphereEntityMeleeDamage = data.dwemerSphereEntityMeleeDamage;
               dwemerSphereEntityBonusArrowDamage = data.dwemerSphereEntityBonusArrowDamage;
               dwemerCenturionEntityMeleeDamage = data.dwemerCenturionEntityMeleeDamage;
               dwemerCenturionEntitySteamDamage = data.dwemerCenturionEntitySteamDamage;
               dwemerCenturionEntityAreaDamage = data.dwemerCenturionEntityAreaDamage;
               dwemerCenturionEntityDualAreaDamage = data.dwemerCenturionEntityDualAreaDamage;
               dwemerSpiderEntityMeleeDamage = data.dwemerSpiderEntityMeleeDamage;
               dwemerSpiderGuardianEntityMeleeDamage = data.dwemerSpiderGuardianEntityMeleeDamage;
               dwemerSpiderGuardianEntityJumpDamage = data.dwemerSpiderGuardianEntityJumpDamage;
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
         FileWriter writer = new FileWriter(new File(configDir, "entity_damage_config.json"));

         try {
            GSON.toJson(new ModEntityDamageConfig.ConfigData(), writer);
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

   private static boolean invalid(float value) {
      return value < 0.0F || value > 100.0F || Float.isNaN(value) || Float.isInfinite(value);
   }

   private static class ConfigData {
      float dwemerSphereEntityMeleeDamage;
      float dwemerSphereEntityBonusArrowDamage;
      float dwemerCenturionEntityMeleeDamage;
      float dwemerCenturionEntitySteamDamage;
      float dwemerCenturionEntityAreaDamage;
      float dwemerCenturionEntityDualAreaDamage;
      float dwemerSpiderEntityMeleeDamage;
      float dwemerSpiderGuardianEntityMeleeDamage;
      float dwemerSpiderGuardianEntityJumpDamage;

      private ConfigData() {
         this.dwemerSphereEntityMeleeDamage = ModEntityDamageConfig.dwemerSphereEntityMeleeDamage;
         this.dwemerSphereEntityBonusArrowDamage = ModEntityDamageConfig.dwemerSphereEntityBonusArrowDamage;
         this.dwemerCenturionEntityMeleeDamage = ModEntityDamageConfig.dwemerCenturionEntityMeleeDamage;
         this.dwemerCenturionEntitySteamDamage = ModEntityDamageConfig.dwemerCenturionEntitySteamDamage;
         this.dwemerCenturionEntityAreaDamage = ModEntityDamageConfig.dwemerCenturionEntityAreaDamage;
         this.dwemerCenturionEntityDualAreaDamage = ModEntityDamageConfig.dwemerCenturionEntityDualAreaDamage;
         this.dwemerSpiderEntityMeleeDamage = ModEntityDamageConfig.dwemerSpiderEntityMeleeDamage;
         this.dwemerSpiderGuardianEntityMeleeDamage = ModEntityDamageConfig.dwemerSpiderGuardianEntityMeleeDamage;
         this.dwemerSpiderGuardianEntityJumpDamage = ModEntityDamageConfig.dwemerSpiderGuardianEntityJumpDamage;
      }
   }
}
