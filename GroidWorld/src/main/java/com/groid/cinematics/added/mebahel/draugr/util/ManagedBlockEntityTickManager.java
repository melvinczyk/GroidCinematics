package com.groid.cinematics.added.mebahel.draugr.util;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerBlockEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerWorldEvents;
import com.groid.cinematics.added.mebahel.draugr.block.entity.custom.DraugrAltarBlockEntity;
import com.groid.cinematics.added.mebahel.draugr.block.entity.custom.base.AbstractSpellCasterTrapBlockEntity;
import net.minecraft.server.level.ServerLevel;

public final class ManagedBlockEntityTickManager {
   private static final Map<ServerLevel, ManagedBlockEntityTickManager.WorldState> WORLD_STATES = new IdentityHashMap();
   private static boolean registered = false;

   private ManagedBlockEntityTickManager() {
   }

   public static void register() {
      if (!registered) {
         registered = true;
         ServerBlockEntityEvents.BLOCK_ENTITY_LOAD.register((ServerBlockEntityEvents.Load)(blockEntity, world) -> {
            if (blockEntity instanceof AbstractSpellCasterTrapBlockEntity trap) {
               getOrCreateState(world).queueAddTrap(trap);
            } else {
               if (blockEntity instanceof DraugrAltarBlockEntity altar) {
                  getOrCreateState(world).queueAddAltar(altar);
               }

            }
         });
         ServerBlockEntityEvents.BLOCK_ENTITY_UNLOAD.register((ServerBlockEntityEvents.Unload)(blockEntity, world) -> {
            ManagedBlockEntityTickManager.WorldState state = (ManagedBlockEntityTickManager.WorldState)WORLD_STATES.get(world);
            if (state != null) {
               if (blockEntity instanceof AbstractSpellCasterTrapBlockEntity) {
                  AbstractSpellCasterTrapBlockEntity trap = (AbstractSpellCasterTrapBlockEntity)blockEntity;
                  state.queueRemoveTrap(trap);
               } else {
                  if (blockEntity instanceof DraugrAltarBlockEntity) {
                     DraugrAltarBlockEntity altar = (DraugrAltarBlockEntity)blockEntity;
                     state.queueRemoveAltar(altar);
                  }

               }
            }
         });
         ServerTickEvents.END_WORLD_TICK.register(ManagedBlockEntityTickManager::tickWorld);
         ServerWorldEvents.UNLOAD.register((ServerWorldEvents.Unload)(server, world) -> WORLD_STATES.remove(world));
         ServerLifecycleEvents.SERVER_STOPPED.register((ServerLifecycleEvents.ServerStopped)(server) -> WORLD_STATES.clear());
      }
   }

   private static ManagedBlockEntityTickManager.WorldState getOrCreateState(ServerLevel world) {
      return (ManagedBlockEntityTickManager.WorldState)WORLD_STATES.computeIfAbsent(world, (ignored) -> new ManagedBlockEntityTickManager.WorldState());
   }

   private static void tickWorld(ServerLevel world) {
      ManagedBlockEntityTickManager.WorldState state = (ManagedBlockEntityTickManager.WorldState)WORLD_STATES.get(world);
      if (state != null) {
         state.applyPendingRemovals();
         state.applyPendingAdds(world);
         state.tickTraps(world);
         state.tickAltars(world);
         state.applyPendingRemovals();
         if (state.isEmpty()) {
            WORLD_STATES.remove(world);
         }

      }
   }

   private static <T> Set<T> createIdentitySet() {
      return Collections.newSetFromMap(new IdentityHashMap());
   }

   private static final class WorldState {
      private final Set<AbstractSpellCasterTrapBlockEntity> activeTraps = ManagedBlockEntityTickManager.createIdentitySet();
      private final Set<DraugrAltarBlockEntity> activeAltars = ManagedBlockEntityTickManager.createIdentitySet();
      private final Set<AbstractSpellCasterTrapBlockEntity> pendingTrapAdds = ManagedBlockEntityTickManager.createIdentitySet();
      private final Set<AbstractSpellCasterTrapBlockEntity> pendingTrapRemovals = ManagedBlockEntityTickManager.createIdentitySet();
      private final Set<DraugrAltarBlockEntity> pendingAltarAdds = ManagedBlockEntityTickManager.createIdentitySet();
      private final Set<DraugrAltarBlockEntity> pendingAltarRemovals = ManagedBlockEntityTickManager.createIdentitySet();

      private void queueAddTrap(AbstractSpellCasterTrapBlockEntity trap) {
         this.pendingTrapRemovals.remove(trap);
         this.pendingTrapAdds.add(trap);
      }

      private void queueRemoveTrap(AbstractSpellCasterTrapBlockEntity trap) {
         this.pendingTrapAdds.remove(trap);
         this.pendingTrapRemovals.add(trap);
      }

      private void queueAddAltar(DraugrAltarBlockEntity altar) {
         this.pendingAltarRemovals.remove(altar);
         this.pendingAltarAdds.add(altar);
      }

      private void queueRemoveAltar(DraugrAltarBlockEntity altar) {
         this.pendingAltarAdds.remove(altar);
         this.pendingAltarRemovals.add(altar);
      }

      private void applyPendingRemovals() {
         if (!this.pendingTrapRemovals.isEmpty()) {
            this.activeTraps.removeAll(this.pendingTrapRemovals);
            this.pendingTrapRemovals.clear();
         }

         if (!this.pendingAltarRemovals.isEmpty()) {
            this.activeAltars.removeAll(this.pendingAltarRemovals);
            this.pendingAltarRemovals.clear();
         }

      }

      private void applyPendingAdds(ServerLevel world) {
         if (!this.pendingTrapAdds.isEmpty()) {
            for(AbstractSpellCasterTrapBlockEntity trap : this.pendingTrapAdds) {
               if (!trap.isRemoved() && trap.getLevel() == world) {
                  this.activeTraps.add(trap);
               }
            }

            this.pendingTrapAdds.clear();
         }

         if (!this.pendingAltarAdds.isEmpty()) {
            for(DraugrAltarBlockEntity altar : this.pendingAltarAdds) {
               if (!altar.isRemoved() && altar.getLevel() == world) {
                  this.activeAltars.add(altar);
               }
            }

            this.pendingAltarAdds.clear();
         }

      }

      private void tickTraps(ServerLevel world) {
         Iterator<AbstractSpellCasterTrapBlockEntity> iterator = this.activeTraps.iterator();

         while(iterator.hasNext()) {
            AbstractSpellCasterTrapBlockEntity trap = (AbstractSpellCasterTrapBlockEntity)iterator.next();
            if (!trap.isRemoved() && trap.getLevel() == world) {
               AbstractSpellCasterTrapBlockEntity.tick(world, trap.getBlockPos(), trap.getBlockState(), trap);
            } else {
               iterator.remove();
            }
         }

      }

      private void tickAltars(ServerLevel world) {
         Iterator<DraugrAltarBlockEntity> iterator = this.activeAltars.iterator();

         while(iterator.hasNext()) {
            DraugrAltarBlockEntity altar = (DraugrAltarBlockEntity)iterator.next();
            if (!altar.isRemoved() && altar.getLevel() == world) {
               DraugrAltarBlockEntity.tick(world, altar.getBlockPos(), altar.getBlockState(), altar);
            } else {
               iterator.remove();
            }
         }

      }

      private boolean isEmpty() {
         return this.activeTraps.isEmpty() && this.activeAltars.isEmpty() && this.pendingTrapAdds.isEmpty() && this.pendingTrapRemovals.isEmpty() && this.pendingAltarAdds.isEmpty() && this.pendingAltarRemovals.isEmpty();
      }
   }
}
