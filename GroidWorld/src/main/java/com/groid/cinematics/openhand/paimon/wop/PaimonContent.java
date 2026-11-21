// Ported 1:1 from "Cult of Azazel: Wrath of Paimon" by wal_bos (MIT, see NOTICE-paimon.txt); decompiled and remapped to official names. Changes are marked GROID.
package com.groid.cinematics.openhand.paimon.wop;

import com.groid.cinematics.openhand.paimon.wop.entity.PaimonEchoEntity;
import com.groid.cinematics.openhand.paimon.wop.entity.PaimonEntity;
import com.groid.cinematics.openhand.paimon.wop.network.PaimonNetwork;
import java.util.Objects;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.EntityType.Builder;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.registries.RegisterEvent;
import net.minecraftforge.registries.ForgeRegistries.Keys;

// GROID: registered by WopBoot (only with GeckoLib), not by this annotation
public final class PaimonContent {
   private static EntityType<PaimonEntity> paimon;
   private static EntityType<PaimonEchoEntity> paimonEcho;
   private static Item spawnEgg;

   private PaimonContent() {
   }

   public static ResourceLocation id(String path) {
      return ResourceLocation.fromNamespaceAndPath("groidcinematics", path);
   }

   public static EntityType<PaimonEntity> paimon() {
      return (EntityType)Objects.requireNonNull(paimon, "Paimon entity type is not registered yet");
   }

   public static EntityType<PaimonEchoEntity> paimonEcho() {
      return (EntityType)Objects.requireNonNull(paimonEcho, "Paimon echo entity type is not registered yet");
   }

   public static Item spawnEgg() {
      return (Item)Objects.requireNonNull(spawnEgg, "Paimon spawn egg is not registered yet");
   }

   @SubscribeEvent
   public static void register(RegisterEvent event) {
      event.register(Keys.ENTITY_TYPES, (h) -> {
         paimon = Builder.of(PaimonEntity::new, MobCategory.MONSTER).sized(1.04F, 3.45F).fireImmune().clientTrackingRange(12).updateInterval(1).build("groidcinematics:paimon");
         h.register(id("paimon"), paimon);
         paimonEcho = Builder.of(PaimonEchoEntity::new, MobCategory.MONSTER).sized(1.04F, 3.45F).fireImmune().clientTrackingRange(12).updateInterval(1).build("groidcinematics:paimon_echo");
         h.register(id("paimon_echo"), paimonEcho);
      });
      // GROID: no spawn egg (/groid paimon true|echo)
   }

   @SubscribeEvent
   public static void attributes(EntityAttributeCreationEvent event) {
      event.put(paimon(), PaimonEntity.attributes().build());
      event.put(paimonEcho(), PaimonEntity.attributes().build());
   }

   @SubscribeEvent
   public static void setup(FMLCommonSetupEvent event) {
      PaimonNetwork.register();
   }


}
