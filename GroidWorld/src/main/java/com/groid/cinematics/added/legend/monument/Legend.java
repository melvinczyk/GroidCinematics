package com.groid.cinematics.added.legend.monument;

import com.groid.cinematics.added.legend.LegendRules;
import com.groid.cinematics.added.legend.entity.boss.LegendBoss;
import com.groid.cinematics.added.legend.monument.domain.CorruptedServerDomain;
import com.groid.cinematics.added.legend.monument.domain.CreationDomain;
import com.groid.cinematics.added.legend.monument.domain.CrucibleDomain;
import com.groid.cinematics.added.legend.monument.domain.DeletionDomain;
import com.groid.cinematics.added.legend.monument.domain.Domain;
import com.groid.cinematics.added.legend.monument.domain.GraveyardDomain;
import com.groid.cinematics.added.legend.monument.domain.StormShrineDomain;
import com.groid.cinematics.added.legend.LbEntities;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;

public enum Legend {
   HEROBRINE("herobrine", -18.0F, ChatFormatting.RED, () -> (EntityType)LbEntities.HEROBRINE.get(), () -> LegendRules.HEROBRINE, StormShrineDomain::new, Items.GOLD_BLOCK, 4),
   ENTITY_303("entity_303", 54.0F, ChatFormatting.DARK_RED, () -> (EntityType)LbEntities.ENTITY_303.get(), () -> LegendRules.ENTITY_303, CorruptedServerDomain::new, Items.REDSTONE_BLOCK, 4),
   NULL("null", 126.0F, ChatFormatting.DARK_GRAY, () -> (EntityType)LbEntities.NULL.get(), () -> LegendRules.NULL, DeletionDomain::new, Items.NAME_TAG, 1),
   NAEUS("naeus", 198.0F, ChatFormatting.DARK_PURPLE, () -> (EntityType)LbEntities.NAEUS.get(), () -> LegendRules.NAEUS, GraveyardDomain::new, Items.BONE_BLOCK, 4),
   NOTCH("notch", -90.0F, ChatFormatting.GOLD, () -> (EntityType)LbEntities.NOTCH.get(), () -> LegendRules.NOTCH, CreationDomain::new, Items.ENCHANTED_GOLDEN_APPLE, 1),
   BLACKBONE("blackbone", 0.0F, ChatFormatting.RED, () -> (EntityType)LbEntities.BLACKBONE.get(), () -> LegendRules.BLACKBONE, CrucibleDomain::new, Items.MAGMA_BLOCK, 4);

   private final String id;
   private final float angle;
   private final ChatFormatting color;
   private final Supplier<EntityType<? extends LegendBoss>> type;
   private final Supplier<LegendRules.Boss> config;
   private final Function<MonumentTrial, Domain> domain;
   private final List<Legend.Offering> offerings;

   private Legend(String id, float angle, ChatFormatting color, Supplier<EntityType<? extends LegendBoss>> type, Supplier<LegendRules.Boss> config, Function<MonumentTrial, Domain> domain, Item key, int keyCount) {
      this.id = id;
      this.angle = angle;
      this.color = color;
      this.type = type;
      this.config = config;
      this.domain = domain;
      this.offerings = List.of(new Legend.Offering(Items.TOTEM_OF_UNDYING, 1), new Legend.Offering(Items.GOLDEN_APPLE, 2), new Legend.Offering(key, keyCount));
   }

   public String id() {
      return this.id;
   }

   public float angle() {
      return this.angle;
   }

   public ChatFormatting color() {
      return this.color;
   }

   public EntityType<? extends LegendBoss> entityType() {
      return (EntityType)this.type.get();
   }

   public boolean enabled() {
      return ((LegendRules.Boss)this.config.get()).enabled.get();
   }

   public List<Legend.Offering> offerings() {
      return this.offerings;
   }

   public Domain createDomain(MonumentTrial trial) {
      return (Domain)this.domain.apply(trial);
   }

   public MutableComponent displayName() {
      return Component.translatable("entity.legendarybosses." + this.id);
   }

   public boolean guardsTheFinal() {
      return this != NOTCH && this != BLACKBONE;
   }

   public boolean hasAlcove() {
      return this != BLACKBONE;
   }

   public static @Nullable Legend byId(String id) {
      for(Legend legend : values()) {
         if (legend.id.equals(id)) {
            return legend;
         }
      }

      return null;
   }

   // $FF: synthetic method
   private static Legend[] $values() {
      return new Legend[]{HEROBRINE, ENTITY_303, NULL, NAEUS, NOTCH, BLACKBONE};
   }

   public static record Offering(Item item, int count) {
   }
}
