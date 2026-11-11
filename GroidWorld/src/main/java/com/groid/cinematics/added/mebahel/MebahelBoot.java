package com.groid.cinematics.added.mebahel;

import com.groid.cinematics.added.mebahel.draugr.util.ModCombatHooks;
import com.groid.cinematics.added.mebahel.item.MbItems;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.registries.RegisterEvent;

/**
 * GROID: switches on Mebahel's Creatures (Dwarven Automatons 1.4.0, Draugr Invasion 2.2.1, and what they use of Mebahel's API and Elder Scrolls Core;
 * CC0, by Mebahel), ported from Fabric by tools/port_mebahel.py (docs/delve/MEBAHEL.md). This is what the two mods' Fabric initializers did: their
 * registries (as groidcinematics:mb_&lt;original id&gt;; sounds as groidcinematics:mb/&lt;mod&gt;/&lt;name&gt;), attributes, events and client hooks.
 * The originals register at class load, which Forge forbids, so each registry class fills its fields from the matching {@link RegisterEvent}.
 * Nothing spawns these mobs in the world: the delve sets do (Dwemer Ruin, Draugr Barrow), and {@code /summon groidcinematics:mb_*}.
 */
public final class MebahelBoot {
   private MebahelBoot() {}

   /** Adds an object to a registry under groidcinematics:mb_&lt;id&gt; and hands it back. */
   public interface Reg<T> {
      <V extends T> V add(String id, V value);
   }

   /** Every block that gets a block item (all of them: the dungeons' blocks can be picked up in creative and shown in tooltips). */
   private static final List<Block> BLOCKS = new ArrayList<>();

   public static void init(IEventBus modBus) {
      modBus.addListener(MebahelBoot::register);
      modBus.addListener(com.groid.cinematics.added.mebahel.dwarven.entity.ModEntities::attributes);
      modBus.addListener(com.groid.cinematics.added.mebahel.draugr.entity.ModEntities::attributes);
      MinecraftForge.EVENT_BUS.addListener(ModCombatHooks::onAttack);
      DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.groid.cinematics.added.mebahel.MebahelClient.init(modBus));
   }

   private static <T> void into(RegisterEvent e, ResourceKey<? extends Registry<T>> key, Consumer<Reg<T>> body) {
      e.register(key, helper -> body.accept(new Reg<T>() {
         public <V extends T> V add(String id, V value) {
            helper.register(new ResourceLocation("groidcinematics", "mb_" + id), value);
            return value;
         }
      }));
   }

   private static void register(RegisterEvent e) {
      into(e, Registries.BLOCK, r -> {
         Reg<Block> b = new Reg<>() {
            public <V extends Block> V add(String id, V value) {
               BLOCKS.add(r.add(id, value));
               return value;
            }
         };
         com.groid.cinematics.added.mebahel.dwarven.block.block.ModBlocks.register(b);
         com.groid.cinematics.added.mebahel.core.block.ModBlocks.register(b);
      });
      e.register(Registries.ITEM, helper -> {
         MbItems.register(new Reg<>() {
            public <V extends Item> V add(String id, V value) {
               helper.register(new ResourceLocation("groidcinematics", "mb_" + id), value);
               return value;
            }
         });
         for (Block b : BLOCKS) helper.register(net.minecraftforge.registries.ForgeRegistries.BLOCKS.getKey(b), new BlockItem(b, new Item.Properties()));
      });
      into(e, Registries.BLOCK_ENTITY_TYPE, r -> {
         com.groid.cinematics.added.mebahel.dwarven.block.entity.ModBlockEntities.register(r);
      });
      into(e, Registries.ENTITY_TYPE, r -> {
         com.groid.cinematics.added.mebahel.dwarven.entity.ModEntities.register(r);
         com.groid.cinematics.added.mebahel.draugr.entity.ModEntities.register(r);
      });
      into(e, Registries.PARTICLE_TYPE, r -> {
         com.groid.cinematics.added.mebahel.dwarven.particle.ModParticles.register(r);
         com.groid.cinematics.added.mebahel.draugr.particle.ModParticles.register(r);
      });
      e.register(Registries.SOUND_EVENT, helper -> {
         for (SoundEvent s : com.groid.cinematics.added.mebahel.dwarven.sound.ModSounds.ALL) helper.register(s.getLocation(), s);
         for (SoundEvent s : com.groid.cinematics.added.mebahel.draugr.sound.ModSounds.ALL) helper.register(s.getLocation(), s);
      });
   }
}
