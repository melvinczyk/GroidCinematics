package com.groid.cinematics.added.mebahel.draugr.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public final class ModTrapConfig {
   private static final String CONFIG_FILE_NAME = "spell_caster_trap_config.json";
   private static final Gson GSON = (new GsonBuilder()).setPrettyPrinting().create();
   public static ModTrapConfig.PlayerTrapSettings playerFirebolt = new ModTrapConfig.PlayerTrapSettings(7.0F, 24.0D, 120, 4);
   public static ModTrapConfig.PlayerTrapSettings playerFrostbite = new ModTrapConfig.PlayerTrapSettings(3.0F, 18.0D, 150, 1);
   public static ModTrapConfig.PlayerTrapSettings playerFrostSpike = new ModTrapConfig.PlayerTrapSettings(8.0F, 24.0D, 120, 5);
   public static ModTrapConfig.TrapSettings dungeonFirebolt = new ModTrapConfig.TrapSettings(7.0F, 24.0D, 80);
   public static ModTrapConfig.TrapSettings dungeonFrostbite = new ModTrapConfig.TrapSettings(3.0F, 18.0D, 100);
   public static ModTrapConfig.TrapSettings dungeonFrostSpike = new ModTrapConfig.TrapSettings(8.0F, 24.0D, 80);

   private ModTrapConfig() {
   }

   public static void loadConfig(File configDir) {
      if (!configDir.exists()) {
         configDir.mkdirs();
      }

      File configFile = new File(configDir, "spell_caster_trap_config.json");
      if (!configFile.exists()) {
         saveConfig(configDir);
      } else {
         try {
            FileReader reader = new FileReader(configFile);

            label71: {
               try {
                  ModTrapConfig.ConfigData data = (ModTrapConfig.ConfigData)GSON.fromJson(reader, ModTrapConfig.ConfigData.class);
                  if (data != null) {
                     playerFirebolt = sanitize(data.playerTraps == null ? null : data.playerTraps.firebolt, playerFirebolt);
                     playerFrostbite = sanitize(data.playerTraps == null ? null : data.playerTraps.frostbite, playerFrostbite);
                     playerFrostSpike = sanitize(data.playerTraps == null ? null : data.playerTraps.frostSpike, playerFrostSpike);
                     dungeonFirebolt = sanitize(data.dungeonTraps == null ? null : data.dungeonTraps.firebolt, dungeonFirebolt);
                     dungeonFrostbite = sanitize(data.dungeonTraps == null ? null : data.dungeonTraps.frostbite, dungeonFrostbite);
                     dungeonFrostSpike = sanitize(data.dungeonTraps == null ? null : data.dungeonTraps.frostSpike, dungeonFrostSpike);
                     saveConfig(configDir);
                     break label71;
                  }

                  saveConfig(configDir);
               } catch (Throwable var6) {
                  try {
                     reader.close();
                  } catch (Throwable var5) {
                     var6.addSuppressed(var5);
                  }

                  throw var6;
               }

               reader.close();
               return;
            }

            reader.close();
         } catch (RuntimeException | IOException var7) {
            System.err.println("Failed to load trap config file: " + var7.getMessage());
         }

      }
   }

   public static void saveConfig(File configDir) {
      File configFile = new File(configDir, "spell_caster_trap_config.json");
      ModTrapConfig.ConfigData data = new ModTrapConfig.ConfigData(new ModTrapConfig.PlayerTraps(playerFirebolt, playerFrostbite, playerFrostSpike), new ModTrapConfig.DungeonTraps(dungeonFirebolt, dungeonFrostbite, dungeonFrostSpike));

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
         System.err.println("Failed to save trap config file: " + var8.getMessage());
      }

   }

   private static ModTrapConfig.TrapSettings sanitize(ModTrapConfig.TrapSettings value, ModTrapConfig.TrapSettings defaults) {
      return value == null ? defaults : new ModTrapConfig.TrapSettings(validDamage(value.damage) ? value.damage : defaults.damage, validRange(value.range) ? value.range : defaults.range, validCooldown(value.cooldownTicks) ? value.cooldownTicks : defaults.cooldownTicks);
   }

   private static ModTrapConfig.PlayerTrapSettings sanitize(ModTrapConfig.PlayerTrapSettings value, ModTrapConfig.PlayerTrapSettings defaults) {
      return value == null ? defaults : new ModTrapConfig.PlayerTrapSettings(validDamage(value.damage) ? value.damage : defaults.damage, validRange(value.range) ? value.range : defaults.range, validCooldown(value.cooldownTicks) ? value.cooldownTicks : defaults.cooldownTicks, value.soulsPerShot >= 0 ? value.soulsPerShot : defaults.soulsPerShot);
   }

   private static boolean validDamage(float value) {
      return value >= 0.0F && value <= 100.0F && Float.isFinite(value);
   }

   private static boolean validRange(double value) {
      return value >= 1.0D && value <= 128.0D && Double.isFinite(value);
   }

   private static boolean validCooldown(int value) {
      return value >= 1 && value <= 72000;
   }

   private static final class ConfigData {
      ModTrapConfig.PlayerTraps playerTraps;
      ModTrapConfig.DungeonTraps dungeonTraps;

      ConfigData(ModTrapConfig.PlayerTraps playerTraps, ModTrapConfig.DungeonTraps dungeonTraps) {
         this.playerTraps = playerTraps;
         this.dungeonTraps = dungeonTraps;
      }
   }

   private static final class DungeonTraps {
      ModTrapConfig.TrapSettings firebolt;
      ModTrapConfig.TrapSettings frostbite;
      ModTrapConfig.TrapSettings frostSpike;

      DungeonTraps(ModTrapConfig.TrapSettings firebolt, ModTrapConfig.TrapSettings frostbite, ModTrapConfig.TrapSettings frostSpike) {
         this.firebolt = firebolt;
         this.frostbite = frostbite;
         this.frostSpike = frostSpike;
      }
   }

   public static final class PlayerTrapSettings extends ModTrapConfig.TrapSettings {
      public int soulsPerShot;

      public PlayerTrapSettings(float damage, double range, int cooldownTicks, int soulsPerShot) {
         super(damage, range, cooldownTicks);
         this.soulsPerShot = soulsPerShot;
      }
   }

   private static final class PlayerTraps {
      ModTrapConfig.PlayerTrapSettings firebolt;
      ModTrapConfig.PlayerTrapSettings frostbite;
      ModTrapConfig.PlayerTrapSettings frostSpike;

      PlayerTraps(ModTrapConfig.PlayerTrapSettings firebolt, ModTrapConfig.PlayerTrapSettings frostbite, ModTrapConfig.PlayerTrapSettings frostSpike) {
         this.firebolt = firebolt;
         this.frostbite = frostbite;
         this.frostSpike = frostSpike;
      }
   }

   public static class TrapSettings {
      public float damage;
      public double range;
      public int cooldownTicks;

      public TrapSettings(float damage, double range, int cooldownTicks) {
         this.damage = damage;
         this.range = range;
         this.cooldownTicks = cooldownTicks;
      }
   }
}
