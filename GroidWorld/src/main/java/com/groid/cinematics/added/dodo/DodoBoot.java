package com.groid.cinematics.added.dodo;

import com.groid.cinematics.added.dodo.entity.InternalAnimationMonster.IABossMonsters.Dead_Horn_Entity;
import com.groid.cinematics.added.dodo.init.ModEntities;
import com.groid.cinematics.added.dodo.init.ModParticle;
import com.groid.cinematics.added.dodo.init.ModSounds;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;

/**
 * GROID: Dodo's Mobs' Dead Horn (dodosmobs 1.0.1 beta, Forge 1.20.1), the huge horned dinosaur skeleton, ported by tools/port_dodo.py with the
 * Cataclysm-style machinery it fights with. The mod's other bosses, items, structures and boss music are not ported. Nothing spawns it in the world:
 * the delve does (docs/delve/MEBAHEL.md), and {@code /summon groidcinematics:dodo_dead_horn}.
 */
public final class DodoBoot {
   private DodoBoot() {}

   public static void init(IEventBus modBus) {
      ModEntities.ENTITY_TYPE.register(modBus);
      ModSounds.SOUNDS.register(modBus);
      ModParticle.PARTICLE.register(modBus);
      modBus.addListener((EntityAttributeCreationEvent e) -> e.put(ModEntities.DEAD_HORN.get(), Dead_Horn_Entity.deadhorn().build()));
      DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> DodoClient.init(modBus));
   }
}
