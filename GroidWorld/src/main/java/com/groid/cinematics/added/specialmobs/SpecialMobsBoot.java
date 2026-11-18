package com.groid.cinematics.added.specialmobs;

import com.groid.cinematics.added.specialmobs.bestiary.MobFamily;
import com.groid.cinematics.added.specialmobs.core.register.SMBlocks;
import com.groid.cinematics.added.specialmobs.core.register.SMEffects;
import com.groid.cinematics.added.specialmobs.core.register.SMEntities;
import com.groid.cinematics.added.specialmobs.core.register.SMItems;
import com.groid.cinematics.added.specialmobs.core.register.SMSounds;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;

/**
 * GROID: switches on the ported Special Mobs (specialmobs-1.20.1-4.1.25 by FatherToast, GPLv3; tools/port_specialmobs.py, docs/delve/SPECIAL_MOBS.md):
 * the curated species as groidcinematics:sm_&lt;species&gt;, their projectiles, the melting ice, the syringe, the Vulnerability effect.
 * What the mod's constructor did, without its config (Crust), natural spawning, the vanilla-mob replacer, the bestiary's advancements and datagen:
 * nothing here ever spawns in the world. The Delve spawns them by id (and {@code /summon groidcinematics:sm_*}).
 */
public final class SpecialMobsBoot {
   private SpecialMobsBoot() {}

   public static void init(IEventBus modBus) {
      MobFamily.initBestiary();                      // loads the families: each species registers its entity type with SMEntities
      SMBlocks.REGISTRY.register(modBus);
      SMItems.REGISTRY.register(modBus);
      SMEntities.REGISTRY.register(modBus);
      SMEffects.REGISTRY.register(modBus);
      SMSounds.REGISTRY.register(modBus);
      modBus.addListener(SMEntities::createAttributes);
      MinecraftForge.EVENT_BUS.addListener(SMEffects::onLivingHurt);
      DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.groid.cinematics.added.specialmobs.client.SpecialMobsClient.init(modBus));
   }
}
