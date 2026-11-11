package com.groid.cinematics.added.mebahel.dwarven.sound;

import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import com.groid.cinematics.added.mebahel.dwarven.entity.custom.DwemerSphereEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.world.phys.Vec3;
import net.minecraft.client.Minecraft;

@OnlyIn(Dist.CLIENT)
public final class DwemerSphereWalkSoundHandler {
   private static final Int2ObjectOpenHashMap<DwemerSphereWalkLoopSoundInstance> ACTIVE = new Int2ObjectOpenHashMap();

   private DwemerSphereWalkSoundHandler() {
   }

   /** GROID: was Fabric's END_CLIENT_TICK. */
   public static void onClientTick(net.minecraftforge.event.TickEvent.ClientTickEvent event) {
      if (event.phase != net.minecraftforge.event.TickEvent.Phase.END) return;
      Minecraft client = Minecraft.getInstance();
      if (client.level != null && client.player != null) {
         ACTIVE.int2ObjectEntrySet().removeIf((e) -> e.getValue() == null || ((DwemerSphereWalkLoopSoundInstance)e.getValue()).isStopped());

         for(DwemerSphereEntity entity : client.level.getEntitiesOfClass(DwemerSphereEntity.class, client.player.getBoundingBox().inflate(128.0D), (e) -> true)) {
            int id = entity.getId();
            boolean moving = isMovingHorizontally(entity) && !entity.isTransforming();
            if (moving) {
               if (!ACTIVE.containsKey(id)) {
                  DwemerSphereWalkLoopSoundInstance sound = new DwemerSphereWalkLoopSoundInstance(entity, ModSounds.DWARVEN_SPHERE_WALK);
                  ACTIVE.put(id, sound);
                  client.getSoundManager().play(sound);
               }
            } else {
               DwemerSphereWalkLoopSoundInstance sound = (DwemerSphereWalkLoopSoundInstance)ACTIVE.remove(id);
               if (sound != null) {
                  sound.halt();
               }
            }
         }

         ACTIVE.int2ObjectEntrySet().removeIf((entry) -> {
            DwemerSphereWalkLoopSoundInstance snd = (DwemerSphereWalkLoopSoundInstance)entry.getValue();
            return snd == null || snd.isStopped();
         });
      } else {
         ACTIVE.clear();
      }
   }

   private static boolean isMovingHorizontally(DwemerSphereEntity e) {
      Vec3 v = e.getDeltaMovement();
      return v.x * v.x + v.z * v.z > 4.0E-4D;
   }
}
